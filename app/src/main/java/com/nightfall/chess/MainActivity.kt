package com.nightfall.chess

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nightfall.chess.data.local.prefs.ThemeMode
import com.nightfall.chess.ui.NightfallViewModel
import com.nightfall.chess.ui.navigation.NightfallNavHost
import com.nightfall.chess.ui.notifications.UpdateNotificationManager
import com.nightfall.chess.ui.theme.NightfallTheme

class MainActivity : ComponentActivity() {
    private var incomingPgn by mutableStateOf<String?>(null)
    private var openUpdateCenter by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) extractIncoming(intent)

        val container = (application as NightfallApp).container
        setContent {
            val vm: NightfallViewModel = viewModel(factory = NightfallViewModel.Factory(container))
            val settings by vm.settings.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer =
                    LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_START) {
                            vm.checkUpdatesOnForeground()
                        }
                    }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }
            val isDark =
                when (settings.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.DARK, ThemeMode.AMOLED -> true
                    ThemeMode.LIGHT -> false
                }
            val barColor = if (settings.themeMode == ThemeMode.AMOLED) Color.Black else Color(0xFF0E0F14)
            LaunchedEffect(isDark, settings.themeMode) {
                enableEdgeToEdge(
                    statusBarStyle =
                        if (isDark) SystemBarStyle.dark(barColor.toArgb())
                        else SystemBarStyle.light(Color(0xFFF5F6FA).toArgb(), Color(0xFF12141F).toArgb()),
                    navigationBarStyle =
                        if (isDark) SystemBarStyle.dark(if (settings.themeMode == ThemeMode.AMOLED) Color.Black.toArgb() else Color(0xFF151720).toArgb())
                        else SystemBarStyle.light(Color(0xFFFFFFFF).toArgb(), Color(0xFF12141F).toArgb()),
                )
            }
            NightfallTheme(settings = settings) {
                NightfallNavHost(
                    vm = vm,
                    incomingPgn = incomingPgn,
                    onClearIncomingPgn = { incomingPgn = null },
                    openUpdateCenter = openUpdateCenter,
                    onClearOpenUpdateCenter = { openUpdateCenter = false },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractIncoming(intent)
    }

    private fun extractIncoming(intent: Intent?) {
        intent ?: return
        if (intent.getBooleanExtra(UpdateNotificationManager.EXTRA_OPEN_UPDATE_CENTER, false)) {
            openUpdateCenter = true
        }
        val text: String? =
            when (intent.action) {
                Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT) ?: streamUri(intent)?.let { readUri(it) }
                Intent.ACTION_VIEW -> intent.data?.let { u -> if (u.scheme == "content" || u.scheme == "file") readUri(u) else null }
                else -> null
            }
        if (!text.isNullOrBlank()) incomingPgn = text
    }

    @Suppress("DEPRECATION")
    private fun streamUri(intent: Intent): Uri? =
        if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

    private fun readUri(uri: Uri): String? =
        runCatching {
            contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText().take(2_000_000) }
        }.getOrNull()
}
