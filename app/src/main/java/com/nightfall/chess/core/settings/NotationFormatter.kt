package com.nightfall.chess.core.settings

import com.nightfall.chess.core.chess.Move
import com.nightfall.chess.data.local.prefs.ChessNotationFormat
import com.nightfall.chess.data.local.prefs.CoordinateFormat
import com.nightfall.chess.data.local.prefs.NumberFormatStyle
import com.nightfall.chess.data.local.prefs.TimeFormatStyle
import com.nightfall.chess.data.local.prefs.UserSettings
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NotationFormatter {
    fun formatMove(san: String, move: Move?, settings: UserSettings): String =
        when (settings.chessNotation) {
            ChessNotationFormat.SAN_LETTER -> san
            ChessNotationFormat.UCI -> move?.uci ?: san
            ChessNotationFormat.FIGURINE ->
                san
                    .replace("K", "♔")
                    .replace("Q", "♕")
                    .replace("R", "♖")
                    .replace("B", "♗")
                    .replace("N", "♘")
        }

    fun formatSquare(square: String, format: CoordinateFormat): String =
        when (format) {
            CoordinateFormat.LOWERCASE -> square.lowercase()
            CoordinateFormat.UPPERCASE -> square.uppercase()
        }

    fun formatNumber(value: Int, style: NumberFormatStyle): String = formatNumber(value.toLong(), style)

    fun formatNumber(value: Long, style: NumberFormatStyle): String =
        when (style) {
            NumberFormatStyle.LOCALE_COMMA -> NumberFormat.getIntegerInstance(Locale.US).format(value)
            NumberFormatStyle.PLAIN -> value.toString()
            NumberFormatStyle.SPACE_GROUPED ->
                NumberFormat.getIntegerInstance(Locale.US).format(value).replace(',', ' ')
        }

    fun formatClockTimestamp(epochMs: Long, timeFormat: TimeFormatStyle): String {
        val pattern = if (timeFormat == TimeFormatStyle.HOUR_12) "MMM d, h:mm a" else "MMM d, HH:mm"
        return SimpleDateFormat(pattern, Locale.US).format(Date(epochMs))
    }

    fun formatBytes(bytes: Long): String =
        when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
            else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
        }
}
