package com.nightfall.chess.data.repository

import com.nightfall.chess.core.review.EngineLine
import com.nightfall.chess.core.review.PositionEval
import org.json.JSONArray
import org.json.JSONObject

object EvalSerializer {
    fun encode(evals: List<PositionEval>): String =
        JSONArray().apply {
            for (e in evals) {
                put(JSONObject().apply {
                    put("d", e.depth)
                    put("l", JSONArray().apply {
                        for (l in e.lines) {
                            put(JSONObject().apply {
                                put("m", l.move)
                                l.cp?.let { put("cp", it) }
                                l.mate?.let { put("mate", it) }
                            })
                        }
                    })
                })
            }
        }.toString()

    fun decode(json: String): List<PositionEval> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val e = arr.getJSONObject(i)
            val lines = e.getJSONArray("l")
            PositionEval(
                lines = (0 until lines.length()).map { j ->
                    val x = lines.getJSONObject(j)
                    EngineLine(
                        move = x.getString("m"),
                        cp = if (x.has("cp")) x.getInt("cp") else null,
                        mate = if (x.has("mate")) x.getInt("mate") else null,
                    )
                },
                depth = e.optInt("d", 15),
            )
        }
    }
}
