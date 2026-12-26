package com.nightfall.chess.ui.screens.update

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nightfall.chess.core.update.ApkDownloadStatus
import com.nightfall.chess.core.update.ReleaseHistoryEntry
import com.nightfall.chess.core.update.ResolvedUpdateInfo
import com.nightfall.chess.core.update.UpdateSourceConfig
import com.nightfall.chess.core.update.UpdateStatus
import com.nightfall.chess.core.update.UpdateUiState
import com.nightfall.chess.ui.theme.NfColors
import com.nightfall.chess.ui.theme.NightfallCard
import com.nightfall.chess.ui.theme.NightfallPill
import com.nightfall.chess.ui.theme.NightfallPrimaryButton
import com.nightfall.chess.ui.theme.NightfallSecondaryButton
import com.nightfall.chess.ui.theme.NightfallTag
import com.nightfall.chess.ui.theme.NightfallTopBar
import com.nightfall.chess.ui.theme.nfBody
import com.nightfall.chess.ui.theme.nfDisplay
import com.nightfall.chess.ui.theme.nightfallBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UpdateCenterScreen(
    updateState: UpdateUiState,
    onCheckNow: () -> Unit,
    onDownloadApk: () -> Unit,
    onInstallApk: () -> Unit,
    onRemindLater: (Long) -> Unit,
    onLoadHistory: () -> Unit,
    onOpenUpdateSettings: () -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showHistory by remember { mutableStateOf(false) }

    fun openExternalUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { onNotify("No browser available to open GitHub link") }
    }

    val statusColor =
        when (updateState.status) {
            UpdateStatus.UPDATE_AVAILABLE -> NfColors.ElectricPurple
            UpdateStatus.MANDATORY_UPDATE -> NfColors.Crimson
            UpdateStatus.UP_TO_DATE -> NfColors.Emerald
            UpdateStatus.CHECKING -> NfColors.Cyan
            UpdateStatus.OFFLINE -> NfColors.Amber
            UpdateStatus.FAILED -> NfColors.Crimson
            UpdateStatus.IDLE -> NfColors.TextSecondary
        }

    val available = updateState.availableUpdate

    Column(Modifier.fillMaxSize().nightfallBackground()) {
        NightfallTopBar(
            title = "Nightfall Update Center",
            subtitle = "GitHub Release Delivery · Offline-First",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // A & C. Current Version + Status Hero
            item {
                NightfallCard(highlighted = updateState.hasNewerVersion) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor.copy(alpha = 0.18f))
                                    .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector =
                                        when (updateState.status) {
                                            UpdateStatus.UP_TO_DATE -> Icons.Rounded.CheckCircle
                                            UpdateStatus.OFFLINE -> Icons.Rounded.CloudOff
                                            UpdateStatus.FAILED -> Icons.Rounded.ErrorOutline
                                            UpdateStatus.UPDATE_AVAILABLE, UpdateStatus.MANDATORY_UPDATE -> Icons.Rounded.NewReleases
                                            else -> Icons.Rounded.SystemUpdate
                                        },
                                    contentDescription = updateState.status.label,
                                    tint = statusColor,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("NIGHTFALL CHESS", style = nfDisplay(16))
                                Text(
                                    "Installed: v${updateState.installedVersionName} (Code ${updateState.installedVersionCode})",
                                    style = nfBody(12, color = NfColors.TextSecondary),
                                )
                            }
                        }
                        NightfallTag(updateState.status.label, statusColor)
                    }

                    if (updateState.status == UpdateStatus.CHECKING) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)),
                            color = NfColors.ElectricPurple,
                            trackColor = NfColors.SurfaceHigh,
                        )
                    }

                    updateState.lastErrorMessage?.let { msg ->
                        Spacer(Modifier.height(10.dp))
                        Text(msg, style = nfBody(12, color = if (updateState.status == UpdateStatus.OFFLINE) NfColors.Amber else NfColors.Crimson))
                    }

                    if (updateState.mandatoryWarning) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Mandatory release notice: updating is strongly recommended for compatibility. Offline chess features continue working uninterrupted.",
                            style = nfBody(12, FontWeight.SemiBold, NfColors.Crimson),
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NightfallPrimaryButton(
                            text = if (updateState.status == UpdateStatus.CHECKING) "Checking…" else "Check for Updates",
                            onClick = onCheckNow,
                            enabled = updateState.status != UpdateStatus.CHECKING,
                            modifier = Modifier.weight(1.2f),
                            height = 42.dp,
                        )
                        NightfallSecondaryButton(
                            text = "Preferences",
                            onClick = onOpenUpdateSettings,
                            modifier = Modifier.weight(0.8f),
                            height = 42.dp,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Last check: ${formatEpoch(updateState.lastCheckMs)} · Last verified: ${formatEpoch(updateState.lastSuccessMs)}",
                        style = nfBody(11, color = NfColors.TextSecondary),
                    )
                }
            }

            // B, D, E, F. Latest Release Details + Download & Verification
            if (available != null) {
                item {
                    val m = available.manifest
                    NightfallCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(m.title, style = nfDisplay(16))
                                Text(
                                    "Version ${m.versionName} (Code ${m.versionCode}) · ${m.publishedAt.take(10).ifBlank { "Published" }}",
                                    style = nfBody(12, color = NfColors.Lavender),
                                )
                            }
                            if (updateState.hasNewerVersion) {
                                NightfallTag("Newer", NfColors.Emerald)
                            } else {
                                NightfallTag("Current", NfColors.Cyan)
                            }
                        }

                        if (m.releaseNotes.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text("What's New", style = nfDisplay(13, NfColors.Lavender))
                            Spacer(Modifier.height(4.dp))
                            for (note in m.releaseNotes) {
                                Text("• $note", style = nfBody(12, color = NfColors.TextSecondary))
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NfColors.Obsidian)
                                .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = NfColors.Emerald, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "${available.effectiveApkName} · ${formatBytes(available.effectiveApkSizeBytes)}",
                                    style = nfBody(12, FontWeight.Bold),
                                )
                                Text(
                                    "SHA-256: ${m.apkSha256.take(20)}… (tap to copy full hash)",
                                    style = nfBody(10, color = NfColors.TextSecondary).copy(fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.clickable {
                                        clipboard.setText(AnnotatedString(m.apkSha256))
                                        onNotify("SHA-256 checksum copied")
                                    },
                                )
                                Text(
                                    buildString {
                                        append(if (available.crossVerifiedWithRelease) "Release & manifest cross-verified" else "Cached manifest")
                                        append(
                                            when (available.signatureVerified) {
                                                true -> " · Signature verified"
                                                false -> " · Signature INVALID"
                                                null -> " · Signing cert checked before install"
                                            },
                                        )
                                    },
                                    style = nfBody(10, color = NfColors.Lavender),
                                )
                            }
                        }

                        // Download progress
                        val dl = updateState.downloadState
                        if (dl.status == ApkDownloadStatus.DOWNLOADING || dl.status == ApkDownloadStatus.VERIFYING) {
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { (dl.percent.coerceIn(0, 100)) / 100f },
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)),
                                color = NfColors.Emerald,
                                trackColor = NfColors.SurfaceHigh,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (dl.status == ApkDownloadStatus.VERIFYING) "Verifying SHA-256 checksum and signing certificate…"
                                else "Downloading APK… ${dl.percent}% (${formatBytes(dl.bytesDownloaded)})",
                                style = nfBody(11, color = NfColors.Cyan),
                            )
                        } else if (dl.status == ApkDownloadStatus.FAILED && !dl.errorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(dl.errorMessage, style = nfBody(11, color = NfColors.Crimson))
                        }

                        Spacer(Modifier.height(12.dp))
                        if (updateState.hasNewerVersion) {
                            if (dl.status == ApkDownloadStatus.READY_TO_INSTALL) {
                                NightfallPrimaryButton(
                                    text = "Install Verified APK (${m.versionName})",
                                    onClick = onInstallApk,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else {
                                NightfallPrimaryButton(
                                    text = if (dl.status == ApkDownloadStatus.DOWNLOADING) "Downloading…" else "Download Official APK (${m.versionName})",
                                    onClick = onDownloadApk,
                                    enabled = dl.status != ApkDownloadStatus.DOWNLOADING && dl.status != ApkDownloadStatus.VERIFYING,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NightfallSecondaryButton(
                                    text = "View GitHub Release",
                                    onClick = { openExternalUrl(m.releaseUrl) },
                                    modifier = Modifier.weight(1f),
                                    height = 40.dp,
                                )
                                NightfallSecondaryButton(
                                    text = "Remind Later",
                                    onClick = {
                                        onRemindLater(m.versionCode)
                                        onNotify("Update prompt muted until next release")
                                    },
                                    modifier = Modifier.weight(1f),
                                    height = 40.dp,
                                )
                            }
                        } else {
                            NightfallSecondaryButton(
                                text = "View Official GitHub Repository",
                                onClick = { openExternalUrl(UpdateSourceConfig.REPOSITORY_URL) },
                                modifier = Modifier.fillMaxWidth(),
                                height = 40.dp,
                            )
                        }
                    }
                }
            } else {
                item {
                    NightfallCard {
                        Text("No Cached Release Metadata Yet", style = nfDisplay(15))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Connect to the internet and tap Check for Updates to fetch the verified GitHub release metadata and SHA-256 checksum from lexxyxyforger/NIGHTFALL-CHESS.",
                            style = nfBody(12, color = NfColors.TextSecondary),
                        )
                        Spacer(Modifier.height(10.dp))
                        NightfallSecondaryButton(
                            text = "Open GitHub Releases Page",
                            onClick = { openExternalUrl("${UpdateSourceConfig.REPOSITORY_URL}/releases") },
                            modifier = Modifier.fillMaxWidth(),
                            height = 40.dp,
                        )
                    }
                }
            }

            // Trust & Security Explanation Card
            item {
                NightfallCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = NfColors.ElectricPurple)
                        Spacer(Modifier.width(8.dp))
                        Text("Verification & Data Preservation", style = nfDisplay(14))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Updates download strictly over HTTPS from github.com/lexxyxyforger/NIGHTFALL-CHESS. Before Android's Package Installer opens, Nightfall verifies the APK SHA-256 digest (transfer integrity), package ID (com.nightfall.chess), versionCode monotonicity (downgrade protection), and signing certificate continuity so your local games, ELO, and Room database stay intact.",
                        style = nfBody(12, color = NfColors.TextSecondary),
                    )
                }
            }

            // G. Release History (loaded lazily on expand)
            item {
                NightfallCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, contentDescription = null, tint = NfColors.Lavender)
                            Spacer(Modifier.width(8.dp))
                            Text("GitHub Release History", style = nfDisplay(15))
                        }
                        NightfallPill(
                            text = if (showHistory) "Hide" else "View History",
                            selected = showHistory,
                            onClick = {
                                showHistory = !showHistory
                                if (showHistory && updateState.releaseHistory.isEmpty() && !updateState.historyLoading) {
                                    onLoadHistory()
                                }
                            },
                        )
                    }

                    if (showHistory) {
                        Spacer(Modifier.height(10.dp))
                        if (updateState.historyLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = NfColors.ElectricPurple)
                                Text("Loading releases from GitHub…", style = nfBody(12, color = NfColors.TextSecondary))
                            }
                        } else if (!updateState.historyError.isNullOrBlank()) {
                            Text(updateState.historyError, style = nfBody(12, color = NfColors.Amber))
                        } else if (updateState.releaseHistory.isEmpty()) {
                            Text("No published releases returned yet.", style = nfBody(12, color = NfColors.TextSecondary))
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                updateState.releaseHistory.forEach { rel ->
                                    ReleaseHistoryRow(rel = rel, onOpenRelease = { openExternalUrl(rel.htmlUrl) })
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun ReleaseHistoryRow(
    rel: ReleaseHistoryEntry,
    onOpenRelease: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NfColors.Obsidian)
            .border(1.dp, NfColors.Border, RoundedCornerShape(10.dp))
            .clickable(onClick = onOpenRelease)
            .padding(10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("${rel.title} (${rel.tagName})", style = nfBody(13, FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.OpenInNew, contentDescription = "Open Release", tint = NfColors.TextSecondary, modifier = Modifier.size(16.dp))
        }
        Text(
            buildString {
                append(rel.publishedAt.take(10).ifBlank { "Published" })
                rel.apkSizeBytes?.let { append(" · ${formatBytes(it)}") }
            },
            style = nfBody(11, color = NfColors.Lavender),
        )
        for (note in rel.notes.take(3)) {
            Text("• $note", style = nfBody(11, color = NfColors.TextSecondary), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun UpdateAvailableAlertDialog(
    update: ResolvedUpdateInfo,
    onDownloadUpdate: () -> Unit,
    onWhatsNew: () -> Unit,
    onRemindLater: () -> Unit,
) {
    val m = update.manifest
    AlertDialog(
        onDismissRequest = onRemindLater,
        containerColor = NfColors.Charcoal,
        titleContentColor = NfColors.TextPrimary,
        textContentColor = NfColors.TextSecondary,
        icon = { Icon(Icons.Rounded.NewReleases, contentDescription = null, tint = NfColors.ElectricPurple) },
        title = { Text("NIGHTFALL CHESS UPDATE", style = nfDisplay(17)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("A new version has arrived: ${m.versionName} (Code ${m.versionCode})", style = nfBody(13, FontWeight.Bold, NfColors.Lavender))
                if (m.releaseNotes.isNotEmpty()) {
                    Text("What's New:", style = nfBody(12, FontWeight.SemiBold, NfColors.TextPrimary))
                    m.releaseNotes.take(5).forEach { note ->
                        Text("• $note", style = nfBody(12, color = NfColors.TextSecondary))
                    }
                }
                Text(
                    "${update.effectiveApkName} · ${formatBytes(update.effectiveApkSizeBytes)}",
                    style = nfBody(11, color = NfColors.TextSecondary),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDownloadUpdate) {
                Text("Download Update", color = NfColors.Emerald, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onWhatsNew) {
                    Text("What's New", color = NfColors.Lavender)
                }
                TextButton(onClick = onRemindLater) {
                    Text("Remind Me Later", color = NfColors.TextSecondary)
                }
            }
        },
    )
}

@Composable
fun UpdateCompactBanner(
    versionName: String,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(NfColors.ElectricPurple.copy(alpha = 0.22f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = NfColors.Lavender, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "NIGHTFALL CHESS $versionName update available · tap to review after match",
                style = nfBody(11, FontWeight.Bold, NfColors.TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(Icons.Rounded.Refresh, contentDescription = "Open Update Center", tint = NfColors.Lavender, modifier = Modifier.size(16.dp))
    }
}

internal fun formatEpoch(epochMs: Long): String {
    if (epochMs <= 0L) return "Never"
    return runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(epochMs))
    }.getOrDefault("Unknown")
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "Size pending"
    val mb = bytes / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}
