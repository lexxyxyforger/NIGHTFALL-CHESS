package com.nightfall.chess.core.events

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

enum class SeasonPhase { UPCOMING, LIVE, ARCHIVED }

data class SeasonDef(
    val id: String,
    val number: Int,
    val title: String,
    val subtitle: String,
    val durationDays: Int,
    val startDateUtc: LocalDate,
    val endDateUtc: LocalDate,
    val themeAccentHex: Long,
) {
    val startEpochDay: Long get() = startDateUtc.toEpochDay()
    val endEpochDay: Long get() = endDateUtc.toEpochDay()
}

data class SeasonProgressSummary(
    val season: SeasonDef,
    val phase: SeasonPhase,
    val currentSeasonDay: Int,
    val daysRemaining: Int,
    val hoursRemainingToday: Int,
    val progressFraction: Float,
    val effectiveEpochDay: Long,
    val clockRollbackDetected: Boolean,
) {
    fun countdownLabel(): String =
        when (phase) {
            SeasonPhase.UPCOMING -> "Starts in ${daysRemaining}d"
            SeasonPhase.ARCHIVED -> "Season Ended · Archived"
            SeasonPhase.LIVE -> "Day $currentSeasonDay/${season.durationDays} · ${daysRemaining}d ${hoursRemainingToday}h left"
        }
}

/**
 * Centralized deterministic 50-day calendar for PHANTOM ASCENSION using UTC epoch days.
 * Note: monotonic `highestObservedEpochDay` helps preserve deterministic local state across
 * accidental clock rollbacks, and is explicitly treated as local tamper detection rather than cryptographic anti-cheat.
 */
object SeasonManager {
    const val SEASON_DAYS = 50

    val phantomAscension =
        SeasonDef(
            id = "season_phantom_ascension",
            number = 1,
            title = "PHANTOM ASCENSION",
            subtitle = "50 DAYS OF CHESS",
            durationDays = SEASON_DAYS,
            startDateUtc = LocalDate.of(2026, 12, 1),
            endDateUtc = LocalDate.of(2026, 12, 1).plusDays((SEASON_DAYS - 1).toLong()),
            themeAccentHex = 0xFF8B5CF6,
        )

    val archivedAutumnPreSeason =
        SeasonDef(
            id = "season_autumn_trial",
            number = 0,
            title = "OBSIDIAN PROLOGUE",
            subtitle = "PRE-SEASON ARCHIVE",
            durationDays = 30,
            startDateUtc = LocalDate.of(2026, 11, 1),
            endDateUtc = LocalDate.of(2026, 11, 30),
            themeAccentHex = 0xFF64748B,
        )

    val allSeasons: List<SeasonDef> = listOf(phantomAscension, archivedAutumnPreSeason)

    fun activeSeason(): SeasonDef = phantomAscension

    fun archivedSeasons(nowMs: Long = System.currentTimeMillis(), highestSeenMs: Long = 0L): List<SeasonDef> =
        allSeasons.filter { evaluate(it, nowMs, highestSeenMs).phase == SeasonPhase.ARCHIVED }

    fun currentUtcDate(nowMs: Long = System.currentTimeMillis()): LocalDate =
        Instant.ofEpochMilli(nowMs).atZone(ZoneOffset.UTC).toLocalDate()

    fun evaluate(
        season: SeasonDef = phantomAscension,
        nowMs: Long = System.currentTimeMillis(),
        highestSeenMs: Long = 0L,
    ): SeasonProgressSummary {
        val rawDate = currentUtcDate(nowMs)
        val highDate = if (highestSeenMs > 0L) currentUtcDate(highestSeenMs) else rawDate
        val rollback = nowMs in 1 until highestSeenMs
        val effectiveMs = maxOf(nowMs, highestSeenMs)
        val effectiveDate = Instant.ofEpochMilli(effectiveMs).atZone(ZoneOffset.UTC).toLocalDate()
        val effectiveDay = effectiveDate.toEpochDay()

        val startDay = season.startEpochDay
        val endDay = season.endEpochDay
        val seasonEndInstant = season.endDateUtc.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()

        return when {
            effectiveDay < startDay -> {
                val untilStart = (startDay - effectiveDay).toInt().coerceAtLeast(1)
                SeasonProgressSummary(
                    season = season,
                    phase = SeasonPhase.UPCOMING,
                    currentSeasonDay = 0,
                    daysRemaining = untilStart,
                    hoursRemainingToday = 0,
                    progressFraction = 0f,
                    effectiveEpochDay = effectiveDay,
                    clockRollbackDetected = rollback,
                )
            }
            effectiveDay > endDay -> SeasonProgressSummary(
                season = season,
                phase = SeasonPhase.ARCHIVED,
                currentSeasonDay = season.durationDays,
                daysRemaining = 0,
                hoursRemainingToday = 0,
                progressFraction = 1f,
                effectiveEpochDay = effectiveDay,
                clockRollbackDetected = rollback,
            )
            else -> {
                val dayNum = (effectiveDay - startDay).toInt() + 1
                val remDur = Duration.between(Instant.ofEpochMilli(effectiveMs), seasonEndInstant)
                val totalHours = remDur.toHours().coerceAtLeast(0L)
                val remDays = (totalHours / 24L).toInt()
                val remHours = (totalHours % 24L).toInt()
                SeasonProgressSummary(
                    season = season,
                    phase = SeasonPhase.LIVE,
                    currentSeasonDay = dayNum,
                    daysRemaining = remDays,
                    hoursRemainingToday = remHours,
                    progressFraction = (dayNum.toFloat() / season.durationDays.toFloat()).coerceIn(0f, 1f),
                    effectiveEpochDay = effectiveDay,
                    clockRollbackDetected = rollback,
                )
            }
        }
    }

    /** Deterministic UTC week index for weekly challenge reset boundaries. */
    fun weekNumberUtc(epochDay: Long): Long = Math.floorDiv(epochDay + 3L, 7L)

    fun dayMillisUtc(date: LocalDate): Long = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun endOfDayMillisUtc(date: LocalDate): Long = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() - 1L
}
