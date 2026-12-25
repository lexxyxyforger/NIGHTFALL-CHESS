package com.nightfall.chess.data.repository

import com.nightfall.chess.core.rating.LocalTournamentState
import com.nightfall.chess.core.rating.TournamentCompetitor
import com.nightfall.chess.core.rating.TournamentFormat
import com.nightfall.chess.core.rating.TournamentPairing
import org.json.JSONArray
import org.json.JSONObject

object TournamentSerializer {
    fun encode(state: LocalTournamentState): String =
        JSONObject().apply {
            put("id", state.id)
            put("title", state.title)
            put("format", state.format.name)
            put("round", state.round)
            put("totalRounds", state.totalRounds)
            put("finished", state.finished)
            put("competitors", JSONArray().apply {
                for (c in state.competitors) {
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("rating", c.rating)
                        put("isHuman", c.isHuman)
                        c.botId?.let { put("botId", it) }
                        put("points", c.points)
                        put("wins", c.wins)
                        put("draws", c.draws)
                        put("losses", c.losses)
                    })
                }
            })
            put("pairings", JSONArray().apply {
                for (p in state.currentRoundPairings) {
                    put(JSONObject().apply {
                        put("whiteId", p.whiteId)
                        put("blackId", p.blackId)
                        p.result?.let { put("result", it) }
                    })
                }
            })
        }.toString()

    fun decode(json: String): LocalTournamentState {
        val o = JSONObject(json)
        val comps = o.getJSONArray("competitors").let { arr ->
            (0 until arr.length()).map { i ->
                val c = arr.getJSONObject(i)
                TournamentCompetitor(
                    id = c.getString("id"),
                    name = c.getString("name"),
                    rating = c.getInt("rating"),
                    isHuman = c.getBoolean("isHuman"),
                    botId = c.optString("botId").ifBlank { null },
                    points = c.getDouble("points"),
                    wins = c.getInt("wins"),
                    draws = c.getInt("draws"),
                    losses = c.getInt("losses"),
                )
            }
        }
        val pairs = o.getJSONArray("pairings").let { arr ->
            (0 until arr.length()).map { i ->
                val p = arr.getJSONObject(i)
                TournamentPairing(
                    whiteId = p.getString("whiteId"),
                    blackId = p.getString("blackId"),
                    result = p.optString("result").ifBlank { null },
                )
            }
        }
        return LocalTournamentState(
            id = o.getString("id"),
            title = o.getString("title"),
            format = TournamentFormat.valueOf(o.getString("format")),
            round = o.getInt("round"),
            totalRounds = o.getInt("totalRounds"),
            finished = o.getBoolean("finished"),
            competitors = comps,
            currentRoundPairings = pairs,
        )
    }
}
