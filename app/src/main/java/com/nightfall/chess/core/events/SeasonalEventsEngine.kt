package com.nightfall.chess.core.events

import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

enum class EventStatus { UPCOMING, ACTIVE, EXPIRED }

data class EventMissionDef(
    val id: String,
    val eventId: String,
    val title: String,
    val target: Int,
    val xpReward: Int,
    val coinReward: Int,
    val cosmeticLabel: String? = null,
)

data class SeasonalEventDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val themeTag: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val featuredBannerId: String,
    val featuredAvatarId: String,
    val featuredBoardId: String,
    val startDateTime: LocalDateTime,
    val endDateTime: LocalDateTime,
    val missions: List<EventMissionDef>,
)

data class EventCountdown(
    val status: EventStatus,
    val days: Long,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
) {
    fun formatted(): String =
        when (status) {
            EventStatus.EXPIRED -> "Event Ended · Archived"
            EventStatus.UPCOMING -> "Upcoming · Starts in ${days}d ${hours}h"
            EventStatus.ACTIVE -> "Ends in ${days}d ${"%02d".format(hours)}h ${"%02d".format(minutes)}m ${"%02d".format(seconds)}s"
        }
}

data class EventActivityStats(
    val matchesInWindow: Int,
    val winsInWindow: Int,
    val puzzlesInWindow: Int,
    val beatStrongerInWindow: Boolean,
    val rankedMovesInWindow: Int,
)

data class EventMissionProgress(
    val mission: EventMissionDef,
    val progress: Int,
    val complete: Boolean,
    val claimed: Boolean,
    val claimableNow: Boolean,
)

object SeasonalEventsEngine {
    val DEADLINE_2027: LocalDateTime = LocalDateTime.of(2027, 1, 4, 23, 59, 59)

    val christmas2026 =
        SeasonalEventDef(
            id = "xmas_2026",
            title = "Christmas Festival 2026",
            subtitle = "Snowfall Winter Tactics · Red, Frost Green & Gold Rewards",
            themeTag = "Winter Holiday",
            primaryHex = 0xFF0F3D2E,
            secondaryHex = 0xFF7F1D1D,
            accentHex = 0xFFFDE047,
            featuredBannerId = "event_xmas_2026",
            featuredAvatarId = "event_winter_elf",
            featuredBoardId = "christmas_frost",
            startDateTime = LocalDateTime.of(2026, 12, 1, 0, 0, 0),
            endDateTime = DEADLINE_2027,
            missions = listOf(
                EventMissionDef("xm_play3", "xmas_2026", "Play 3 matches during Christmas Festival", 3, 150, 80, "Winter Frost Banner"),
                EventMissionDef("xm_win2", "xmas_2026", "Win 2 matches during the festival", 2, 220, 120, "Holly Crest Avatar"),
                EventMissionDef("xm_puz5", "xmas_2026", "Complete 5 puzzles cleanly", 5, 180, 100),
                EventMissionDef("xm_upset", "xmas_2026", "Win against a stronger rated opponent", 1, 280, 160, "Frost Baize Board Theme"),
                EventMissionDef("xm_moves10", "xmas_2026", "Play 10+ total moves in ranked matches", 10, 140, 70),
            ),
        )

    val newYear2027 =
        SeasonalEventDef(
            id = "ny_2027",
            title = "New Year 2027 Celebration",
            subtitle = "Midnight Fireworks · Gilded Obsidian Championship Event",
            themeTag = "New Year 2027",
            primaryHex = 0xFF0F1021,
            secondaryHex = 0xFF311B4F,
            accentHex = 0xFFF59E0B,
            featuredBannerId = "event_ny_2027",
            featuredAvatarId = "event_gilded_2027",
            featuredBoardId = "newyear_gold",
            startDateTime = LocalDateTime.of(2026, 12, 20, 0, 0, 0),
            endDateTime = DEADLINE_2027,
            missions = listOf(
                EventMissionDef("ny_play3", "ny_2027", "Play 3 matches in the New Year event", 3, 160, 90, "2027 Fireworks Banner"),
                EventMissionDef("ny_win2", "ny_2027", "Win 2 matches before Jan 4, 2027", 2, 240, 140, "Gilded Sovereign Frame"),
                EventMissionDef("ny_puz5", "ny_2027", "Complete 5 tactical puzzles", 5, 200, 110),
                EventMissionDef("ny_upset", "ny_2027", "Defeat a higher-rated ranked bot", 1, 300, 180, "Obsidian Gold Board Theme"),
                EventMissionDef("ny_moves10", "ny_2027", "Play 10+ moves in ranked games", 10, 150, 80),
            ),
        )

    val allEvents: List<SeasonalEventDef> = listOf(christmas2026, newYear2027)

    fun startMillis(event: SeasonalEventDef, zone: ZoneId = ZoneId.systemDefault()): Long =
        event.startDateTime.atZone(zone).toInstant().toEpochMilli()

    fun endMillis(event: SeasonalEventDef, zone: ZoneId = ZoneId.systemDefault()): Long =
        event.endDateTime.atZone(zone).toInstant().toEpochMilli()

    fun evaluateStatus(
        event: SeasonalEventDef,
        nowMs: Long = System.currentTimeMillis(),
        highestSeenMs: Long = 0L,
        zone: ZoneId = ZoneId.systemDefault(),
    ): EventCountdown {
        val effectiveNow = maxOf(nowMs, highestSeenMs)
        val cur = Instant.ofEpochMilli(effectiveNow).atZone(zone).toLocalDateTime()
        return when {
            cur.isBefore(event.startDateTime) -> {
                val sec = Duration.between(cur, event.startDateTime).seconds.coerceAtLeast(0L)
                EventCountdown(EventStatus.UPCOMING, sec / 86400, ((sec % 86400) / 3600).toInt(), ((sec % 3600) / 60).toInt(), (sec % 60).toInt())
            }
            cur.isAfter(event.endDateTime) -> {
                EventCountdown(EventStatus.EXPIRED, 0L, 0, 0, 0)
            }
            else -> {
                val sec = Duration.between(cur, event.endDateTime).seconds.coerceAtLeast(0L)
                EventCountdown(EventStatus.ACTIVE, sec / 86400, ((sec % 86400) / 3600).toInt(), ((sec % 3600) / 60).toInt(), (sec % 60).toInt())
            }
        }
    }

    fun missionClaimKey(missionId: String): String = "event_mission_$missionId"

    fun progressFor(
        event: SeasonalEventDef,
        stats: EventActivityStats,
        countdown: EventCountdown,
        claimedKeys: Set<String>,
    ): List<EventMissionProgress> {
        val isActive = countdown.status == EventStatus.ACTIVE
        return event.missions.map { m ->
            val raw =
                when {
                    m.id.endsWith("play3") -> stats.matchesInWindow
                    m.id.endsWith("win2") -> stats.winsInWindow
                    m.id.endsWith("puz5") -> stats.puzzlesInWindow
                    m.id.endsWith("upset") -> if (stats.beatStrongerInWindow) 1 else 0
                    m.id.endsWith("moves10") -> stats.rankedMovesInWindow
                    else -> 0
                }
            val prog = raw.coerceAtMost(m.target)
            val complete = prog >= m.target
            val claimed = missionClaimKey(m.id) in claimedKeys
            EventMissionProgress(
                mission = m,
                progress = prog,
                complete = complete,
                claimed = claimed,
                claimableNow = isActive && complete && !claimed,
            )
        }
    }
}
