package com.nightfall.chess.data.local.backup

import com.nightfall.chess.data.local.db.AchievementEntity
import com.nightfall.chess.data.local.db.GameEntity
import com.nightfall.chess.data.local.db.NightfallDatabase
import com.nightfall.chess.data.local.db.ProfileEntity
import com.nightfall.chess.data.local.db.PuzzleAttemptEntity
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    suspend fun exportJson(db: NightfallDatabase, profileId: String = "local_player"): String {
        val profile = db.profileDao().getProfile(profileId)
        val games = db.gameDao().getAllGames(profileId)
        val attempts = db.puzzleAttemptDao().getAllAttempts(profileId)
        val achievements = db.achievementDao().getUnlockedIds(profileId)
        return JSONObject().apply {
            put("app", "NightfallChess")
            put("schemaVersion", 3)
            put("exportedAt", System.currentTimeMillis())
            profile?.let { p ->
                put("profile", JSONObject().apply {
                    put("id", p.id)
                    put("username", p.username)
                    put("displayName", p.displayName)
                    put("title", p.title)
                    put("bio", p.bio)
                    put("countryCode", p.countryCode)
                    put("avatarKey", p.avatarKey)
                    put("xp", p.xp)
                    put("createdAt", p.createdAt)
                    put("bulletRating", p.bulletRating)
                    put("blitzRating", p.blitzRating)
                    put("rapidRating", p.rapidRating)
                    put("classicalRating", p.classicalRating)
                    put("puzzleRating", p.puzzleRating)
                    put("trainingRating", p.trainingRating)
                    put("variantRating", p.variantRating)
                    put("bestBullet", p.bestBullet)
                    put("bestBlitz", p.bestBlitz)
                    put("bestRapid", p.bestRapid)
                    put("bestClassical", p.bestClassical)
                    put("bestPuzzle", p.bestPuzzle)
                    put("bestTraining", p.bestTraining)
                    put("bestVariant", p.bestVariant)
                    put("puzzleStreak", p.puzzleStreak)
                    put("bestPuzzleStreak", p.bestPuzzleStreak)
                    put("bestRushScore", p.bestRushScore)
                    put("openingsStudied", p.openingsStudied)
                    put("endgamesCompleted", p.endgamesCompleted)
                    put("profileBackgroundId", p.profileBackgroundId)
                    put("profileFrameId", p.profileFrameId)
                    put("profileBadgeId", p.profileBadgeId)
                    put("profileAccentHex", p.profileAccentHex)
                    put("profileLayout", p.profileLayout)
                    put("profileEmojisCsv", p.profileEmojisCsv)
                    put("customAvatarUri", p.customAvatarUri)
                    put("favoriteTimeMode", p.favoriteTimeMode)
                })
            }
            put("games", JSONArray().apply {
                for (g in games) {
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("profileId", g.profileId)
                        put("whiteName", g.whiteName)
                        put("blackName", g.blackName)
                        g.whiteElo?.let { put("whiteElo", it) }
                        g.blackElo?.let { put("blackElo", it) }
                        put("playerIsWhite", g.playerIsWhite)
                        put("mode", g.mode)
                        put("variantId", g.variantId)
                        put("oddsId", g.oddsId)
                        put("timeCategory", g.timeCategory)
                        g.timeControlHeader?.let { put("timeControlHeader", it) }
                        put("result", g.result)
                        put("termination", g.termination)
                        put("pgn", g.pgn)
                        put("startFen", g.startFen)
                        g.eco?.let { put("eco", it) }
                        g.openingName?.let { put("openingName", it) }
                        put("playedAt", g.playedAt)
                        put("durationSeconds", g.durationSeconds)
                        put("hasReview", g.hasReview)
                        put("reviewDepth", g.reviewDepth)
                        put("accuracyWhite", g.accuracyWhite)
                        put("accuracyBlack", g.accuracyBlack)
                        put("brilliantCount", g.brilliantCount)
                        put("mistakeCount", g.mistakeCount)
                        put("blunderCount", g.blunderCount)
                        put("isFavorite", g.isFavorite)
                        put("notes", g.notes)
                        g.evalJson?.let { put("evalJson", it) }
                    })
                }
            })
            put("puzzleAttempts", JSONArray().apply {
                for (a in attempts) {
                    put(JSONObject().apply {
                        put("puzzleId", a.puzzleId)
                        put("puzzleRating", a.puzzleRating)
                        put("ratingAfter", a.ratingAfter)
                        put("themes", a.themes)
                        put("solvedClean", a.solvedClean)
                        put("mode", a.mode)
                        put("attemptedAt", a.attemptedAt)
                    })
                }
            })
            put("achievements", JSONArray(achievements))
        }.toString(2)
    }

    suspend fun importJson(db: NightfallDatabase, raw: String, targetProfileId: String = "local_player"): Result<Int> =
        runCatching {
            val root = JSONObject(raw)
            require(root.optString("app") == "NightfallChess") { "Not a valid Nightfall Chess backup file." }
            root.optJSONObject("profile")?.let { p ->
                val uname = p.getString("username")
                db.profileDao().upsert(
                    ProfileEntity(
                        id = targetProfileId,
                        username = uname,
                        displayName = p.optString("displayName", uname),
                        title = p.optString("title", "Initiate"),
                        bio = p.optString("bio", ""),
                        countryCode = p.optString("countryCode", "US"),
                        avatarKey = p.optString("avatarKey", "knight_violet"),
                        xp = p.optInt("xp", 0),
                        createdAt = p.optLong("createdAt", System.currentTimeMillis()),
                        bulletRating = p.optInt("bulletRating", 1200),
                        blitzRating = p.optInt("blitzRating", 1200),
                        rapidRating = p.optInt("rapidRating", 1200),
                        classicalRating = p.optInt("classicalRating", 1200),
                        puzzleRating = p.optInt("puzzleRating", 1200),
                        trainingRating = p.optInt("trainingRating", 1200),
                        variantRating = p.optInt("variantRating", 1200),
                        bestBullet = p.optInt("bestBullet", 1200),
                        bestBlitz = p.optInt("bestBlitz", 1200),
                        bestRapid = p.optInt("bestRapid", 1200),
                        bestClassical = p.optInt("bestClassical", 1200),
                        bestPuzzle = p.optInt("bestPuzzle", 1200),
                        bestTraining = p.optInt("bestTraining", 1200),
                        bestVariant = p.optInt("bestVariant", 1200),
                        puzzleStreak = p.optInt("puzzleStreak", 0),
                        bestPuzzleStreak = p.optInt("bestPuzzleStreak", 0),
                        bestRushScore = p.optInt("bestRushScore", 0),
                        openingsStudied = p.optInt("openingsStudied", 0),
                        endgamesCompleted = p.optInt("endgamesCompleted", 0),
                        profileBackgroundId = p.optString("profileBackgroundId", "obsidian_gradient"),
                        profileFrameId = p.optString("profileFrameId", "obsidian_edge"),
                        profileBadgeId = p.optString("profileBadgeId", "initiate"),
                        profileAccentHex = p.optLong("profileAccentHex", 0xFF8B5CF6L),
                        profileLayout = p.optString("profileLayout", "SHOWCASE"),
                        profileEmojisCsv = p.optString("profileEmojisCsv", "♞,⚡,👑"),
                        customAvatarUri = p.optString("customAvatarUri", ""),
                        favoriteTimeMode = p.optString("favoriteTimeMode", "RAPID"),
                    ),
                )
            }
            var importedGames = 0
            root.optJSONArray("games")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val g = arr.getJSONObject(i)
                    db.gameDao().upsert(
                        GameEntity(
                            id = g.getString("id"),
                            profileId = targetProfileId,
                            whiteName = g.getString("whiteName"),
                            blackName = g.getString("blackName"),
                            whiteElo = if (g.has("whiteElo")) g.getInt("whiteElo") else null,
                            blackElo = if (g.has("blackElo")) g.getInt("blackElo") else null,
                            playerIsWhite = g.optBoolean("playerIsWhite", true),
                            mode = g.optString("mode", "IMPORTED"),
                            variantId = g.optString("variantId", "standard"),
                            oddsId = g.optString("oddsId", "none"),
                            timeCategory = g.optString("timeCategory", "RAPID"),
                            timeControlHeader = g.optString("timeControlHeader").ifBlank { null },
                            result = g.optString("result", "*"),
                            termination = g.optString("termination", ""),
                            pgn = g.getString("pgn"),
                            startFen = g.getString("startFen"),
                            eco = g.optString("eco").ifBlank { null },
                            openingName = g.optString("openingName").ifBlank { null },
                            playedAt = g.optLong("playedAt", System.currentTimeMillis()),
                            durationSeconds = g.optInt("durationSeconds", 0),
                            hasReview = g.optBoolean("hasReview", false),
                            reviewDepth = g.optInt("reviewDepth", 0),
                            accuracyWhite = g.optDouble("accuracyWhite", 0.0),
                            accuracyBlack = g.optDouble("accuracyBlack", 0.0),
                            brilliantCount = g.optInt("brilliantCount", 0),
                            mistakeCount = g.optInt("mistakeCount", 0),
                            blunderCount = g.optInt("blunderCount", 0),
                            isFavorite = g.optBoolean("isFavorite", false),
                            notes = g.optString("notes", ""),
                            evalJson = g.optString("evalJson").ifBlank { null },
                        ),
                    )
                    importedGames++
                }
            }
            root.optJSONArray("achievements")?.let { ach ->
                val list = (0 until ach.length()).map { AchievementEntity(profileId = targetProfileId, id = ach.getString(it)) }
                db.achievementDao().insertAll(list)
            }
            importedGames
        }
}
