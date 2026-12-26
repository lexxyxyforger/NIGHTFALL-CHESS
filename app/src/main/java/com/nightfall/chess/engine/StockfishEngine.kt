package com.nightfall.chess.engine

import android.content.Context
import android.os.Build
import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.PositionEval
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter

/**
 * Lifecycle-safe UCI driver for Stockfish 17.1 (`libstockfish.so`).
 */
class StockfishProcess private constructor(
    private val process: Process,
) : AutoCloseable {
    private val input = OutputStreamWriter(process.outputStream)
    private val output = BufferedReader(InputStreamReader(process.inputStream))

    @Synchronized
    private fun send(cmd: String) {
        input.write(cmd)
        input.write("\n")
        input.flush()
    }

    private fun readUntil(prefix: String, onLine: (String) -> Unit = {}): String {
        while (true) {
            val line = output.readLine() ?: throw IllegalStateException("Stockfish engine process terminated unexpectedly.")
            onLine(line)
            if (line.startsWith(prefix)) return line
        }
    }

    private var multiPv = 2

    private fun handshake(threads: Int, hashMb: Int) {
        send("uci")
        readUntil("uciok")
        send("setoption name Threads value ${threads.coerceIn(1, 8)}")
        send("setoption name Hash value ${hashMb.coerceIn(16, 512)}")
        send("setoption name MultiPV value 2")
        send("isready")
        readUntil("readyok")
    }

    fun newGame() {
        send("ucinewgame")
        send("isready")
        readUntil("readyok")
    }

    private fun setMultiPv(n: Int) {
        val clamped = n.coerceIn(1, 5)
        if (clamped == multiPv) return
        send("setoption name MultiPV value $clamped")
        multiPv = clamped
    }

    fun stop() {
        runCatching { send("stop") }
    }

    fun analyse(
        fen: String,
        depth: Int,
        lines: Int = 2,
        movetimeMs: Int = 0,
        onUpdate: ((PositionEval) -> Unit)? = null,
    ): PositionEval {
        val whiteToMove = fen.split(' ').getOrNull(1) != "b"
        setMultiPv(lines)
        val found = arrayOfNulls<EngineLine>(lines.coerceIn(1, 5))
        var reached = 0
        send("position fen $fen")
        val go =
            buildString {
                append("go depth ${depth.coerceIn(1, 30)}")
                if (movetimeMs > 0) append(" movetime ${movetimeMs.coerceIn(50, 10000)}")
            }
        send(go)
        readUntil("bestmove") { line ->
            val line = parseInfoLine(line, whiteToMove, lines) ?: return@readUntil
            val (pv, engineLine, d) = line
            found[pv] = engineLine
            reached = maxOf(reached, d)
            onUpdate?.invoke(PositionEval(found.filterNotNull(), reached))
        }
        return PositionEval(found.filterNotNull(), reached)
    }

    fun bestMove(fen: String, skill: Int, elo: Int?, movetimeMs: Int): String? {
        setMultiPv(1)
        send("setoption name Skill Level value ${skill.coerceIn(0, 20)}")
        if (elo != null) {
            send("setoption name UCI_LimitStrength value true")
            send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
        } else {
            send("setoption name UCI_LimitStrength value false")
        }
        send("position fen $fen")
        send("go movetime ${movetimeMs.coerceIn(50, 10000)}")
        return parseBestMove(readUntil("bestmove"))
    }

    fun bestMoveCandidates(
        fen: String,
        skill: Int,
        elo: Int?,
        movetimeMs: Int,
        multiPv: Int = 3,
    ): List<EngineLine> {
        val whiteToMove = fen.split(' ').getOrNull(1) != "b"
        val pvCount = multiPv.coerceIn(1, 5)
        setMultiPv(pvCount)
        send("setoption name Skill Level value ${skill.coerceIn(0, 20)}")
        if (elo != null) {
            send("setoption name UCI_LimitStrength value true")
            send("setoption name UCI_Elo value ${elo.coerceIn(1320, 3190)}")
        } else {
            send("setoption name UCI_LimitStrength value false")
        }
        val found = arrayOfNulls<EngineLine>(pvCount)
        send("position fen $fen")
        send("go movetime ${movetimeMs.coerceIn(50, 10000)}")
        val bm =
            parseBestMove(
                readUntil("bestmove") { line ->
                    val parsed = parseInfoLine(line, whiteToMove, pvCount) ?: return@readUntil
                    found[parsed.first] = parsed.second
                },
            )
        val lines = found.filterNotNull()
        return if (lines.isNotEmpty()) lines else listOfNotNull(bm?.let { EngineLine(it) })
    }

    override fun close() {
        runCatching { send("quit") }
        runCatching { process.waitFor() }
        runCatching { process.destroy() }
    }

    companion object {
        fun binary(context: Context): File = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")

        fun isBinaryAvailable(context: Context): Boolean = binary(context).exists()

        fun supportedAbisSummary(): String = Build.SUPPORTED_ABIS.joinToString()

        suspend fun start(
            context: Context,
            threads: Int = defaultThreads(),
            hashMb: Int = 64,
        ): StockfishProcess =
            withContext(Dispatchers.IO) {
                val bin = binary(context)
                require(bin.exists()) {
                    "Stockfish arm64-v8a binary not found in nativeLibraryDir (device ABIs: ${supportedAbisSummary()})."
                }
                val proc = ProcessBuilder(bin.absolutePath).redirectErrorStream(true).start()
                StockfishProcess(proc).also { it.handshake(threads, hashMb) }
            }

        fun defaultThreads(): Int = (Runtime.getRuntime().availableProcessors() - 1).coerceIn(1, 4)

        fun parseBestMove(line: String): String? =
            line.takeIf { it.startsWith("bestmove ") }?.split(' ')?.getOrNull(1)?.takeIf { it != "(none)" }

        fun parseInfoLine(
            line: String,
            whiteToMove: Boolean,
            maxMultiPv: Int = 5,
        ): Triple<Int, EngineLine, Int>? {
            if (!line.startsWith("info ") || !line.contains(" pv ")) return null
            val t = line.split(' ')
            val d = t.valueAfter("depth")?.toIntOrNull() ?: return null
            val pv = (t.valueAfter("multipv")?.toIntOrNull() ?: 1) - 1
            if (pv !in 0 until maxMultiPv.coerceIn(1, 5)) return null
            val si = t.indexOf("score")
            if (si < 0 || si + 2 >= t.size) return null
            val move = t.valueAfter("pv") ?: return null
            val v = t[si + 2].toIntOrNull() ?: return null
            val sign = if (whiteToMove) 1 else -1
            val pvMoves = t.subList(t.indexOf("pv") + 1, t.size).filter { it.length in 4..5 }
            val engineLine =
                if (t[si + 1] == "mate") {
                    EngineLine(move, mate = v * sign, pv = pvMoves)
                } else {
                    EngineLine(move, cp = v * sign, pv = pvMoves)
                }
            return Triple(pv, engineLine, d)
        }

        private fun List<String>.valueAfter(key: String): String? {
            val i = indexOf(key)
            return if (i >= 0 && i + 1 < size) this[i + 1] else null
        }
    }
}

/** Serializes UCI access across ViewModels and exposes Flow-based analysis. */
class StockfishEngineManager(private val context: Context) {
    private val mutex = Mutex()
    private var engine: StockfishProcess? = null
    private var startedThreads: Int = -1
    private var startedHashMb: Int = -1

    fun isAvailable(): Boolean = StockfishProcess.isBinaryAvailable(context)

    fun isReady(
        threads: Int,
        hashMb: Int,
    ): Boolean = engine != null && startedThreads == threads && startedHashMb == hashMb

    suspend fun pingDiagnostics(threads: Int = 2, hashMb: Int = 64): Result<Long> =
        withContext(Dispatchers.IO) {
            runCatching {
                mutex.withLock {
                    val start = System.currentTimeMillis()
                    withRecoveredEngine(threads, hashMb) { sf ->
                        sf.newGame()
                    }
                    (System.currentTimeMillis() - start).coerceAtLeast(1L)
                }
            }
        }

    private suspend fun ensureStarted(threads: Int, hashMb: Int): StockfishProcess {
        val safeThreads = threads.coerceIn(1, 8)
        val safeHashMb = hashMb.coerceIn(16, 512)
        val existing = engine
        if (existing != null && startedThreads == safeThreads && startedHashMb == safeHashMb) return existing
        existing?.close()
        return StockfishProcess.start(context, safeThreads, safeHashMb).also {
            engine = it
            startedThreads = safeThreads
            startedHashMb = safeHashMb
        }
    }

    private suspend fun <T> withRecoveredEngine(
        threads: Int,
        hashMb: Int,
        block: (StockfishProcess) -> T,
    ): T {
        return try {
            val sf = ensureStarted(threads, hashMb)
            block(sf)
        } catch (_: Throwable) {
            runCatching { engine?.close() }
            engine = null
            startedThreads = -1
            startedHashMb = -1
            val fresh = ensureStarted(threads, hashMb)
            block(fresh)
        }
    }

    fun streamAnalysis(
        fen: String,
        depth: Int = 15,
        lines: Int = 3,
        threads: Int = StockfishProcess.defaultThreads(),
        hashMb: Int = 64,
        movetimeMs: Int = 0,
    ): Flow<PositionEval> =
        flow {
            mutex.withLock {
                var lastEmit = PositionEval(emptyList(), 0)
                val finalEval =
                    withRecoveredEngine(threads, hashMb) { sf ->
                        lastEmit = PositionEval(emptyList(), 0)
                        sf.analyse(fen, depth, lines, movetimeMs) { partial ->
                            lastEmit = partial
                        }
                    }
                if (lastEmit.lines.isNotEmpty()) emit(lastEmit)
                emit(finalEval)
            }
        }.flowOn(Dispatchers.IO)

    suspend fun analyseOnce(
        fen: String,
        depth: Int = 15,
        lines: Int = 2,
        threads: Int = StockfishProcess.defaultThreads(),
        hashMb: Int = 64,
        movetimeMs: Int = 0,
    ): PositionEval =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                withRecoveredEngine(threads, hashMb) { sf ->
                    sf.analyse(fen, depth, lines, movetimeMs)
                }
            }
        }

    suspend fun botMove(
        fen: String,
        skill: Int,
        elo: Int?,
        movetimeMs: Int,
        threads: Int = StockfishProcess.defaultThreads(),
        hashMb: Int = 64,
    ): String? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                withRecoveredEngine(threads, hashMb) { sf ->
                    sf.bestMove(fen, skill, elo, movetimeMs)
                }
            }
        }

    suspend fun botMoveCandidates(
        fen: String,
        skill: Int,
        elo: Int?,
        movetimeMs: Int,
        multiPv: Int = 3,
        threads: Int = StockfishProcess.defaultThreads(),
        hashMb: Int = 64,
    ): List<EngineLine> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                withRecoveredEngine(threads, hashMb) { sf ->
                    sf.bestMoveCandidates(fen, skill, elo, movetimeMs, multiPv)
                }
            }
        }

    suspend fun resetGame() {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                engine?.newGame()
            }
        }
    }

    fun stopCurrent() {
        engine?.stop()
    }

    fun shutdown() {
        engine?.close()
        engine = null
        startedThreads = -1
        startedHashMb = -1
    }
}
