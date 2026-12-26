package com.nightfall.chess.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.graphics.vector.ImageVector
import com.nightfall.chess.core.review.Label

/**
 * Unified NIGHTFALL CHESS vector icon system built cleanly on Material Symbols Rounded (Apache 2.0).
 * Every category avoids mixing unmatched stroke weights or random icon packs.
 */
object NightfallIcons {
    object Gameplay {
        val Move: ImageVector = Icons.Rounded.SwapHoriz
        val Capture: ImageVector = Icons.Rounded.Gavel
        val Check: ImageVector = Icons.Rounded.WarningAmber
        val Checkmate: ImageVector = Icons.Rounded.EmojiEvents
        val Draw: ImageVector = Icons.Rounded.Handshake
        val Resign: ImageVector = Icons.Rounded.Flag
        val Takeback: ImageVector = Icons.AutoMirrored.Rounded.Undo
        val FlipBoard: ImageVector = Icons.Rounded.FlipCameraAndroid
        val Timer: ImageVector = Icons.Rounded.Timer
        val MoveHistory: ImageVector = Icons.Rounded.History
        val FirstMove: ImageVector = Icons.Rounded.SkipPrevious
        val PrevMove: ImageVector = Icons.Rounded.FastRewind
        val NextMove: ImageVector = Icons.Rounded.FastForward
        val LastMove: ImageVector = Icons.Rounded.SkipNext
        val Rematch: ImageVector = Icons.Rounded.Refresh
        val More: ImageVector = Icons.Rounded.MoreVert
    }

    object Analysis {
        val Brilliant: ImageVector = Icons.Rounded.AutoAwesome
        val Great: ImageVector = Icons.Rounded.PriorityHigh
        val Best: ImageVector = Icons.Rounded.Star
        val Excellent: ImageVector = Icons.Rounded.DoneAll
        val Good: ImageVector = Icons.Rounded.ThumbUp
        val BookMove: ImageVector = Icons.AutoMirrored.Rounded.MenuBook
        val Inaccuracy: ImageVector = Icons.AutoMirrored.Rounded.HelpOutline
        val Mistake: ImageVector = Icons.Rounded.ErrorOutline
        val Blunder: ImageVector = Icons.Rounded.Cancel
        val Miss: ImageVector = Icons.Rounded.Close
        val ForcedMove: ImageVector = Icons.Rounded.Check
        val Evaluation: ImageVector = Icons.Rounded.Analytics
        val Engine: ImageVector = Icons.Rounded.Memory
        val Variation: ImageVector = Icons.AutoMirrored.Rounded.AltRoute
    }

    object Training {
        val Puzzle: ImageVector = Icons.Rounded.Extension
        val PuzzleStreak: ImageVector = Icons.Rounded.LocalFireDepartment
        val PuzzleRush: ImageVector = Icons.Rounded.Bolt
        val Opening: ImageVector = Icons.AutoMirrored.Rounded.MenuBook
        val Endgame: ImageVector = Icons.Rounded.Shield
        val Coordinates: ImageVector = Icons.Rounded.CenterFocusStrong
        val Vision: ImageVector = Icons.Rounded.Visibility
        val Coach: ImageVector = Icons.Rounded.Psychology
        val Progress: ImageVector = Icons.AutoMirrored.Rounded.TrendingUp
        val Lessons: ImageVector = Icons.Rounded.School
    }

    object Player {
        val Rating: ImageVector = Icons.Rounded.AutoGraph
        val League: ImageVector = Icons.Rounded.MilitaryTech
        val Achievement: ImageVector = Icons.Rounded.Star
        val Xp: ImageVector = Icons.Rounded.Speed
        val Streak: ImageVector = Icons.Rounded.LocalFireDepartment
        val Trophy: ImageVector = Icons.Rounded.EmojiEvents
        val Statistics: ImageVector = Icons.Rounded.QueryStats
        val Profile: ImageVector = Icons.Rounded.Person
        val Play: ImageVector = Icons.Rounded.SportsEsports
    }

    object App {
        val Settings: ImageVector = Icons.Rounded.Settings
        val SoundOn: ImageVector = Icons.AutoMirrored.Rounded.VolumeUp
        val SoundOff: ImageVector = Icons.AutoMirrored.Rounded.VolumeOff
        val Accessibility: ImageVector = Icons.Rounded.AccessibilityNew
        val Notifications: ImageVector = Icons.Rounded.Notifications
        val Theme: ImageVector = Icons.Rounded.Palette
        val Board: ImageVector = Icons.Rounded.GridOn
        val Pieces: ImageVector = Icons.Rounded.Category
        val Storage: ImageVector = Icons.Rounded.Storage
        val Import: ImageVector = Icons.Rounded.Download
        val Export: ImageVector = Icons.Rounded.Upload
        val Share: ImageVector = Icons.Rounded.Share
        val Copy: ImageVector = Icons.Rounded.ContentCopy
    }

    fun forClassification(label: Label): ImageVector =
        when (label) {
            Label.Brilliant -> Analysis.Brilliant
            Label.Great -> Analysis.Great
            Label.Tricky -> Training.Puzzle
            Label.Best -> Analysis.Best
            Label.Excellent -> Analysis.Excellent
            Label.Good -> Analysis.Good
            Label.Book -> Analysis.BookMove
            Label.Inaccuracy -> Analysis.Inaccuracy
            Label.Mistake -> Analysis.Mistake
            Label.Miss -> Analysis.Miss
            Label.Blunder -> Analysis.Blunder
        }
}
