package com.nightfall.chess.engine

import com.nightfall.chess.core.customization.AvatarCatalog
import com.nightfall.chess.core.customization.AvatarProfileDef
import com.nightfall.chess.core.customization.ProfileBannerCatalog
import com.nightfall.chess.core.customization.ProfileBannerDef
import com.nightfall.chess.core.rating.LeagueDef
import com.nightfall.chess.core.rating.LeagueEngine
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random

data class RotatedOpponent(
    val slotId: String,
    val bot: NightfallBot,
    val avatar: AvatarProfileDef,
    val banner: ProfileBannerDef,
    val league: LeagueDef,
    val difficultyTag: String,
    val isDailyFeatured: Boolean = false,
)

/**
 * Offline dynamic ranked matchmaking & persistent 24-hour opponent rotation engine.
 * Opponents combine engine-calibrated Stockfish strength with deterministic daily pools.
 */
object MatchmakingEngine {
    private val firstNames = listOf(
        "Julian", "Elena", "Marcus", "Sora", "Viktor", "Amara", "Kenji", "Nadia",
        "Henrik", "Camila", "Tariq", "Freya", "Mateo", "Yuna", "Arjun", "Claire",
        "Roman", "Lin", "Kofi", "Valeria", "Dorian", "Akane", "Kaspar", "Zara",
    )
    private val callsigns = listOf(
        "Valkyrie", "Gambit", "Citadel", "Tempest", "Bastion", "Mirage", "Eclipse", "Prism",
        "Solstice", "Knightfall", "Vanguard", "Horizon", "Catalyst", "Zephyr", "Apex", "Nocturne",
    )
    private val styles = listOf(
        BotArchetype.AGGRESSIVE to "Sharp Initiative",
        BotArchetype.POSITIONAL to "Positional Squeeze",
        BotArchetype.TACTICAL to "Tactical Vision",
        BotArchetype.ENDGAME_SPECIALIST to "Endgame Precision",
        BotArchetype.GAMBIT_PLAYER to "Romantic Gambit",
        BotArchetype.DEFENSIVE to "Solid Counterpunch",
        BotArchetype.CALCULATING to "Deep Calculation",
        BotArchetype.SPEED_PLAYER to "Fast Practical Pressure",
    )
    private val openings = listOf(
        "Sicilian Najdorf", "Ruy Lopez", "Queen's Gambit", "Italian Game",
        "Caro-Kann Defense", "French Winawer", "London System", "King's Indian",
        "Catalan Opening", "Scotch Gambit", "English Opening", "Grünfeld Defense",
    )

    private val bandOffsets = listOf(-150, -70, -15, +50, +130, +210)

    /**
     * Generates a deterministic 6-opponent daily pool for [epochDay].
     * Ensures varied unique Elo steps around [playerElo] calibrated to real Stockfish settings.
     */
    fun dailyPool(
        playerElo: Int,
        epochDay: Long = LocalDate.now().toEpochDay(),
    ): List<RotatedOpponent> {
        val rng = Random(epochDay * 1_000_003L + 313L)
        val avatarsShuffled = AvatarCatalog.all.shuffled(rng)
        val bannersShuffled = ProfileBannerCatalog.all.shuffled(rng)
        val usedRatings = HashSet<Int>()

        return bandOffsets.mapIndexed { idx, offset ->
            val jitter = rng.nextInt(-22, 23)
            var rating = (playerElo + offset + jitter).coerceIn(350, 3150)
            while (!usedRatings.add(rating)) {
                rating = (rating + 15).coerceAtMost(3180)
            }
            val baseBot = BotCatalog.customBot(rating)
            val fname = firstNames[(epochDay.toInt().and(0x7fffffff) + idx * 5 + rng.nextInt(3)) % firstNames.size]
            val cname = callsigns[(epochDay.toInt().and(0x7fffffff) + idx * 3 + rng.nextInt(4)) % callsigns.size]
            val (arch, styleLabel) = styles[(idx + rng.nextInt(styles.size)) % styles.size]
            val opening = openings[(idx * 2 + rng.nextInt(openings.size)) % openings.size]
            val avatar = avatarsShuffled[idx % avatarsShuffled.size]
            val banner = bannersShuffled[idx % bannersShuffled.size]
            val league = LeagueEngine.leagueFor(rating)
            val diffTag =
                when {
                    rating <= playerElo - 75 -> "Favorable"
                    rating >= playerElo + 100 -> "High Stakes"
                    else -> "Even Match"
                }
            val calibratedBot =
                baseBot.copy(
                    id = "rot_${epochDay}_$idx",
                    name = "$fname $cname",
                    title = league.name,
                    rating = rating,
                    archetype = arch,
                    playingStyle = styleLabel,
                    preferredOpenings = listOf(opening),
                    tagline = "$styleLabel specialist · Calibrated ~$rating Elo",
                    accentHex = league.colorHex,
                    emblemTag = "${fname.first()}${cname.first()}".uppercase(),
                    badgeEmoji = league.emblem,
                    introduction = "Daily rotation challenger (${league.name}). Preferred line: $opening.",
                )
            RotatedOpponent(
                slotId = calibratedBot.id,
                bot = calibratedBot,
                avatar = avatar,
                banner = banner,
                league = league,
                difficultyTag = diffTag,
                isDailyFeatured = idx == 4,
            )
        }
    }

    /** Selects a ranked matchmaking opponent dynamically, avoiding repeating the last opponent where possible. */
    fun matchOpponent(
        playerElo: Int,
        epochDay: Long = LocalDate.now().toEpochDay(),
        recentOpponentNames: List<String> = emptyList(),
        rollSeed: Long = System.currentTimeMillis(),
    ): RotatedOpponent {
        val pool = dailyPool(playerElo, epochDay)
        val nonRecent = pool.filter { it.bot.name !in recentOpponentNames.take(2) }.ifEmpty { pool }
        val rng = Random(rollSeed)
        // Weighted toward balanced & slightly stronger matches
        val weights = nonRecent.map {
            val delta = kotlin.math.abs(it.bot.rating - playerElo)
            when {
                delta <= 65 -> 4
                delta <= 140 -> 3
                else -> 2
            }
        }
        val totalW = weights.sum().coerceAtLeast(1)
        var pick = rng.nextInt(totalW)
        for (i in nonRecent.indices) {
            pick -= weights[i]
            if (pick < 0) return nonRecent[i]
        }
        return nonRecent.first()
    }

    /** Remaining hours, minutes, seconds until next local 24h midnight rotation. */
    fun rotationCountdown(
        nowMs: Long = System.currentTimeMillis(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): Triple<Int, Int, Int> {
        val nowDt = java.time.Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDateTime()
        val nextMidnight = nowDt.toLocalDate().plusDays(1).atStartOfDay()
        val sec = Duration.between(nowDt, nextMidnight).seconds.coerceAtLeast(0L)
        val h = (sec / 3600L).toInt()
        val m = ((sec % 3600L) / 60L).toInt()
        val s = (sec % 60L).toInt()
        return Triple(h, m, s)
    }
}
