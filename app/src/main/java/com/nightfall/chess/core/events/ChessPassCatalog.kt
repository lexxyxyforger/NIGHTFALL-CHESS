package com.nightfall.chess.core.events

enum class RewardCategory(val label: String) {
    AVATAR("Avatars"),
    FRAME("Frames"),
    CHESSBOARD("Chessboards"),
    CHESS_PIECES("Chess Pieces"),
    SOUND("Sounds"),
    EFFECT("Effects"),
    EMOJI("Emojis"),
    TITLE("Titles"),
    BADGE("Event Badges"),
    CURRENCY("Coins & Boosts"),
}

data class PassRewardDef(
    val rewardId: String,
    val title: String,
    val description: String,
    val category: RewardCategory,
    val linkedAssetId: String, // maps to BoardThemes / AvatarCatalog / ProfileBannerCatalog / CustomizationCatalog / EmojiCatalog / Sound
    val coinsGranted: Int = 0,
    val isMilestoneHeadline: Boolean = false,
)

data class PassTierDef(
    val tier: Int,
    val xpRequiredTotal: Int,
    val xpForThisTier: Int,
    val reward: PassRewardDef,
)

data class ChessPassProgress(
    val totalXp: Int,
    val currentTier: Int,
    val nextTier: Int?,
    val xpIntoCurrentTier: Int,
    val xpNeededForNextTier: Int,
    val currentTierFraction: Float,
    val unlockedTiers: Int,
    val claimedTiers: Set<Int>,
    val claimableTiers: List<Int>,
    val seasonCompleted: Boolean,
)

/**
 * 100-Tier Free Nightfall Chess Pass for PHANTOM ASCENSION.
 * All 100 tiers are completely free and unlocked purely through offline gameplay progression.
 */
object ChessPassCatalog {
    const val MAX_TIERS = 100

    /** Cumulative XP required to unlock tier N (1..100). Smooth early curve -> aspirational late tiers. */
    fun cumulativeXpForTier(tier: Int): Int {
        if (tier <= 1) return 100
        var total = 0
        for (t in 1..tier) {
            total += xpStepForTier(t)
        }
        return total
    }

    fun xpStepForTier(tier: Int): Int =
        when {
            tier <= 10 -> 100
            tier <= 30 -> 150
            tier <= 60 -> 200
            tier <= 90 -> 260
            else -> 320
        }

    val tiers: List<PassTierDef> by lazy {
        var cumulative = 0
        (1..MAX_TIERS).map { t ->
            val step = xpStepForTier(t)
            cumulative += step
            PassTierDef(
                tier = t,
                xpRequiredTotal = cumulative,
                xpForThisTier = step,
                reward = buildRewardForTier(t),
            )
        }
    }

    private fun buildRewardForTier(t: Int): PassRewardDef =
        when (t) {
            1 -> PassRewardDef("pass_t1", "Starter Pouch & Spark Emoji", "100 Nightfall Coins + Spark emoji reaction", RewardCategory.EMOJI, "spark", coinsGranted = 100, isMilestoneHeadline = true)
            5 -> PassRewardDef("avatar_phantom_apprentice", "Phantom Apprentice Avatar", "Exclusive dark-violet season portrait", RewardCategory.AVATAR, "av_005", isMilestoneHeadline = true)
            10 -> PassRewardDef("frame_violet_halo", "Violet Halo Frame", "Glowing electric violet avatar frame", RewardCategory.FRAME, "violet_halo", isMilestoneHeadline = true)
            20 -> PassRewardDef("board_obsidian_violet", "Obsidian Violet Board", "Nightfall deep violet tournament squares", RewardCategory.CHESSBOARD, "obsidian_violet", isMilestoneHeadline = true)
            30 -> PassRewardDef("pieces_staunton", "Staunton Sculpted Pieces", "Crisp ivory & walnut 12-piece vector set", RewardCategory.CHESS_PIECES, "staunton", isMilestoneHeadline = true)
            40 -> PassRewardDef("sound_marble", "Marble Acoustic Pack", "Tactile stone capture & check sound pack", RewardCategory.SOUND, "marble", isMilestoneHeadline = true)
            50 -> PassRewardDef("avatar_phantom_tactician", "Mid-Season Phantom Tactician Avatar", "Tier 50 Ascendant strategist portrait", RewardCategory.AVATAR, "av_050", coinsGranted = 250, isMilestoneHeadline = true)
            60 -> PassRewardDef("effect_victory_confetti", "Champion Confetti Victory", "Animated celebration banner on checkmate", RewardCategory.EFFECT, "CONFETTI", isMilestoneHeadline = true)
            70 -> PassRewardDef("title_phantom_tactician", "Title: Phantom Tactician", "Displayable competitive profile title", RewardCategory.TITLE, "Phantom Tactician", isMilestoneHeadline = true)
            80 -> PassRewardDef("board_galaxy", "Galaxy Nebula Board", "Deep cosmic board texture + neon hints", RewardCategory.CHESSBOARD, "galaxy", isMilestoneHeadline = true)
            90 -> PassRewardDef("frame_gold_crown", "Championship Crown Frame", "Gilded championship border for your avatar", RewardCategory.FRAME, "gold_crown", coinsGranted = 300, isMilestoneHeadline = true)
            100 -> PassRewardDef("bundle_phantom_ascendant", "PHANTOM ASCENDANT Collection", "Phantom Ascendant Title + Royal Pieces + Nightfall Signature Board + 1,000 Coins", RewardCategory.CHESS_PIECES, "nightfall", coinsGranted = 1000, isMilestoneHeadline = true)
            else -> when (t % 9) {
                0 -> PassRewardDef("pass_badge_$t", "Season Tier $t Crest", "Milestone progression emblem + 120 Coins", RewardCategory.BADGE, "initiate", coinsGranted = 120)
                2 -> PassRewardDef("pass_coins_$t", "${75 + (t / 2) * 5} Nightfall Coins", "Earned purely from season gameplay", RewardCategory.CURRENCY, "coins", coinsGranted = 75 + (t / 2) * 5)
                3 -> PassRewardDef("pass_emoji_$t", "Tactical Reaction (Tier $t)", "Unlock extra emote + 40 Coins", RewardCategory.EMOJI, "brilliant", coinsGranted = 40)
                4 -> PassRewardDef("pass_board_$t", "Board Coords & Slate Highlight ($t)", "Enhanced coordinate styling + 50 Coins", RewardCategory.CHESSBOARD, if (t > 55) "midnight_slate" else "dusk_amethyst", coinsGranted = 50)
                6 -> PassRewardDef("pass_pieces_$t", if (t > 50) "Crystal Glass Vectors" else "Minimalist Bauhaus Set", "Piece style cosmetic reward", RewardCategory.CHESS_PIECES, if (t > 50) "glass" else "minimal")
                7 -> PassRewardDef("pass_frame_$t", "Obsidian Edge Variant ($t)", "Profile border & decoration + 60 Coins", RewardCategory.FRAME, "obsidian_edge", coinsGranted = 60)
                8 -> PassRewardDef("pass_effect_$t", "Royal Crown Checkmate FX ($t)", "Victory / capture accent FX + 80 Coins", RewardCategory.EFFECT, "CROWN", coinsGranted = 80)
                else -> PassRewardDef("pass_avatar_$t", "Challenger Portrait #$t", "Unlocked portrait + 50 Coins", RewardCategory.AVATAR, "av_${(t % 99 + 1).toString().padStart(3, '0')}", coinsGranted = 50)
            }
        }

    fun progressForXp(totalXp: Int, claimedTiers: Set<Int>): ChessPassProgress {
        val safeXp = totalXp.coerceAtLeast(0)
        var unlocked = 0
        for (tierDef in tiers) {
            if (safeXp >= tierDef.xpRequiredTotal) unlocked = tierDef.tier else break
        }
        val current = unlocked.coerceIn(0, MAX_TIERS)
        val nextDef = tiers.getOrNull(current) // tier current + 1
        val prevTotal = if (current == 0) 0 else tiers[current - 1].xpRequiredTotal
        val xpInto = (safeXp - prevTotal).coerceAtLeast(0)
        val needed = nextDef?.xpForThisTier ?: 0
        val fraction = if (needed > 0) (xpInto.toFloat() / needed.toFloat()).coerceIn(0f, 1f) else 1f
        val claimable = (1..unlocked).filter { it !in claimedTiers }

        return ChessPassProgress(
            totalXp = safeXp,
            currentTier = current,
            nextTier = nextDef?.tier,
            xpIntoCurrentTier = xpInto,
            xpNeededForNextTier = needed,
            currentTierFraction = fraction,
            unlockedTiers = unlocked,
            claimedTiers = claimedTiers,
            claimableTiers = claimable,
            seasonCompleted = unlocked >= MAX_TIERS,
        )
    }

    fun tierClaimKey(seasonId: String, tier: Int): String = "pass_tier_${seasonId}_$tier"

    /**
     * Anti-exploit XP validation: trivial abandoned 1-ply games never grant Pass XP.
     */
    fun validatedMatchPassXp(plyCount: Int, won: Boolean, draw: Boolean): Int {
        if (plyCount < 4) return 0
        val base = when {
            won -> 45
            draw -> 30
            else -> 18
        }
        return (base + (plyCount / 10).coerceAtMost(20)).coerceAtMost(65)
    }
}
