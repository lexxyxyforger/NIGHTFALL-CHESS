package com.nightfall.chess.core.settings

import com.nightfall.chess.data.local.prefs.UserSettings

data class DeviceEngineBounds(
    val cpuCores: Int,
    val maxSafeThreads: Int,
    val maxSafeHashMb: Int,
    val minDepth: Int = 6,
    val maxDepth: Int = 22,
    val maxMultiPv: Int = 5,
    val totalRamMb: Long,
)

object EngineLimits {
    fun detect(
        cpuCores: Int = Runtime.getRuntime().availableProcessors().coerceAtLeast(1),
        maxHeapMb: Long = (Runtime.getRuntime().maxMemory() / (1024L * 1024L)).coerceAtLeast(128L),
    ): DeviceEngineBounds {
        val safeThreads = cpuCores.coerceIn(1, 4)
        val safeHash =
            when {
                maxHeapMb >= 512L -> 256
                maxHeapMb >= 256L -> 128
                else -> 64
            }
        return DeviceEngineBounds(
            cpuCores = cpuCores,
            maxSafeThreads = safeThreads,
            maxSafeHashMb = safeHash,
            totalRamMb = maxHeapMb,
        )
    }

    fun clamp(
        settings: UserSettings,
        bounds: DeviceEngineBounds = detect(),
    ): UserSettings =
        settings.copy(
            stockfishThreads = settings.stockfishThreads.coerceIn(1, bounds.maxSafeThreads),
            stockfishHashMb = settings.stockfishHashMb.coerceIn(16, bounds.maxSafeHashMb),
            stockfishDepth = settings.stockfishDepth.coerceIn(bounds.minDepth, bounds.maxDepth),
            reviewAnalysisDepth = settings.reviewAnalysisDepth.coerceIn(8, 18),
            multiPvLines = settings.multiPvLines.coerceIn(1, bounds.maxMultiPv),
            stockfishTimeMs = settings.stockfishTimeMs.coerceIn(0, 5000),
        )
}
