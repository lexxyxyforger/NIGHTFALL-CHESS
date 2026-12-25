package com.nightfall.chess.core.rating

import com.nightfall.chess.engine.BotCatalog
import com.nightfall.chess.engine.NightfallBot
import kotlin.random.Random

enum class TournamentFormat(val title: String) {
    SWISS("Swiss (4 Rounds)"),
    ROUND_ROBIN("Round-Robin"),
    KNOCKOUT("Knockout Bracket"),
    ARENA("Local Arena (5R)"),
    BOT_CHAMPIONSHIP("Anime & Masters Championship"),
    CUSTOM("Custom Tournament"),
}

data class TournamentCompetitor(
    val id: String,
    val name: String,
    val rating: Int,
    val isHuman: Boolean,
    val botId: String? = null,
    val points: Double = 0.0,
    val wins: Int = 0,
    val draws: Int = 0,
    val losses: Int = 0,
    val eliminated: Boolean = false,
)

data class TournamentPairing(
    val whiteId: String,
    val blackId: String,
    val result: String? = null, // "1-0", "0-1", "1/2-1/2"
)

data class LocalTournamentState(
    val id: String,
    val title: String,
    val format: TournamentFormat,
    val round: Int,
    val totalRounds: Int,
    val finished: Boolean,
    val competitors: List<TournamentCompetitor>,
    val currentRoundPairings: List<TournamentPairing>,
)

object TournamentEngine {
    /** Builds an offline local AI tournament around the player's current rating or custom lineup. */
    fun createTournament(
        id: String,
        playerName: String,
        playerRating: Int,
        format: TournamentFormat,
        customBotIds: List<String> = emptyList(),
        customTitle: String? = null,
    ): LocalTournamentState {
        val selectedBots: List<NightfallBot> =
            when {
                customBotIds.isNotEmpty() -> customBotIds.map { BotCatalog.botById(it) }.take(7)
                format == TournamentFormat.BOT_CHAMPIONSHIP -> {
                    val topAnime = BotCatalog.bots.filter { it.category.isAnime }.sortedByDescending { it.rating }.take(4)
                    val topOrig = BotCatalog.bots.filter { !it.category.isAnime }.sortedBy { kotlin.math.abs(it.rating - playerRating) }.take(3)
                    (topAnime + topOrig).distinctBy { it.id }.take(7)
                }
                else -> {
                    val count =
                        when (format) {
                            TournamentFormat.ROUND_ROBIN -> 3
                            TournamentFormat.KNOCKOUT -> 7 // 8 players = 3 knockout rounds
                            else -> 5
                        }
                    BotCatalog.bots.sortedBy { kotlin.math.abs(it.rating - playerRating) }.take(count)
                }
        }
        val competitors =
            listOf(
                TournamentCompetitor(
                    id = "human",
                    name = playerName,
                    rating = playerRating,
                    isHuman = true,
                ),
            ) + selectedBots.map { b ->
                TournamentCompetitor(
                    id = b.id,
                    name = b.name,
                    rating = b.rating,
                    isHuman = false,
                    botId = b.id,
                )
            }
        val totalRounds =
            when (format) {
                TournamentFormat.ROUND_ROBIN -> competitors.size - 1
                TournamentFormat.KNOCKOUT -> {
                    var n = competitors.size
                    var r = 0
                    while (n > 1) {
                        n /= 2
                        r++
                    }
                    r.coerceAtLeast(2)
                }
                TournamentFormat.ARENA -> 5
                TournamentFormat.BOT_CHAMPIONSHIP -> 4
                else -> 4
            }
        val pairings = generateRoundPairings(competitors, round = 1, format = format)
        val title = customTitle?.takeIf { it.isNotBlank() } ?: "Nightfall Local ${format.title}"
        return LocalTournamentState(
            id = id,
            title = title,
            format = format,
            round = 1,
            totalRounds = totalRounds,
            finished = false,
            competitors = competitors,
            currentRoundPairings = pairings,
        )
    }

    fun generateRoundPairings(
        competitors: List<TournamentCompetitor>,
        round: Int,
        format: TournamentFormat = TournamentFormat.SWISS,
    ): List<TournamentPairing> {
        val active =
            if (format == TournamentFormat.KNOCKOUT) {
                competitors.filter { !it.eliminated }
            } else {
                competitors
            }
        val ordered = active.sortedWith(compareByDescending<TournamentCompetitor> { it.points }.thenByDescending { it.rating })
        val rotated =
            if (ordered.size <= 2 || format == TournamentFormat.KNOCKOUT) {
                ordered
            } else {
                val fixed = ordered.first()
                val rest = ordered.drop(1)
                val shift = (round - 1) % rest.size
                listOf(fixed) + rest.drop(shift) + rest.take(shift)
            }
        val pairs = ArrayList<TournamentPairing>()
        val n = rotated.size
        for (i in 0 until n / 2) {
            val a = rotated[i]
            val b = rotated[n - 1 - i]
            val swapColors = (i + round) % 2 == 0
            pairs.add(if (swapColors) TournamentPairing(b.id, a.id) else TournamentPairing(a.id, b.id))
        }
        return pairs
    }

    fun findHumanOpponentBot(state: LocalTournamentState): Pair<NightfallBot, Boolean>? {
        val pairing = state.currentRoundPairings.firstOrNull { it.whiteId == "human" || it.blackId == "human" } ?: return null
        val humanWhite = pairing.whiteId == "human"
        val oppId = if (humanWhite) pairing.blackId else pairing.whiteId
        val bot = BotCatalog.bots.firstOrNull { it.id == oppId } ?: return null
        return bot to humanWhite
    }

    /** Records the human round result and simulates all bot-vs-bot matches in the round via Elo expected score. */
    fun completeHumanRound(
        state: LocalTournamentState,
        humanMatchResult: String,
        seed: Long = System.currentTimeMillis(),
    ): LocalTournamentState {
        val rng = Random(seed)
        val byId = state.competitors.associateBy { it.id }.toMutableMap()
        val updatedPairings =
            state.currentRoundPairings.map { p ->
                val rawRes =
                    if (p.whiteId == "human" || p.blackId == "human") {
                        humanMatchResult
                    } else {
                        val w = byId[p.whiteId]!!
                        val b = byId[p.blackId]!!
                        val expW = EloCalculator.expectedScore(w.rating, b.rating)
                        val roll = rng.nextDouble()
                        when {
                            roll < expW * 0.85 -> "1-0"
                            roll < expW * 0.85 + 0.15 -> "1/2-1/2"
                            else -> "0-1"
                        }
                    }
                // Knockout rounds cannot stay tied: tiebreak goes to white/higher-rated simulation.
                val res =
                    if (state.format == TournamentFormat.KNOCKOUT && rawRes == "1/2-1/2") {
                        if (p.whiteId == "human") "1-0" else if (p.blackId == "human") "0-1" else "1-0"
                    } else {
                        rawRes
                    }
                val (wDelta, bDelta) =
                    when (res) {
                        "1-0" -> 1.0 to 0.0
                        "0-1" -> 0.0 to 1.0
                        else -> 0.5 to 0.5
                    }
                val wCur = byId[p.whiteId]!!
                val bCur = byId[p.blackId]!!
                byId[p.whiteId] = wCur.copy(
                    points = wCur.points + wDelta,
                    wins = wCur.wins + if (wDelta == 1.0) 1 else 0,
                    draws = wCur.draws + if (wDelta == 0.5) 1 else 0,
                    losses = wCur.losses + if (wDelta == 0.0) 1 else 0,
                    eliminated = wCur.eliminated || (state.format == TournamentFormat.KNOCKOUT && wDelta == 0.0),
                )
                byId[p.blackId] = bCur.copy(
                    points = bCur.points + bDelta,
                    wins = bCur.wins + if (bDelta == 1.0) 1 else 0,
                    draws = bCur.draws + if (bDelta == 0.5) 1 else 0,
                    losses = bCur.losses + if (bDelta == 0.0) 1 else 0,
                    eliminated = bCur.eliminated || (state.format == TournamentFormat.KNOCKOUT && bDelta == 0.0),
                )
                p.copy(result = res)
            }

        val sorted = byId.values.sortedWith(compareByDescending<TournamentCompetitor> { it.points }.thenByDescending { it.rating })
        val nextRound = state.round + 1
        val humanEliminated = state.format == TournamentFormat.KNOCKOUT && (byId["human"]?.eliminated == true)
        val remainingActive = sorted.count { !it.eliminated }
        val done = state.round >= state.totalRounds || humanEliminated || (state.format == TournamentFormat.KNOCKOUT && remainingActive <= 1)
        return state.copy(
            round = if (done) state.round else nextRound,
            finished = done,
            competitors = sorted,
            currentRoundPairings = if (done) updatedPairings else generateRoundPairings(sorted, nextRound, state.format),
        )
    }
}
