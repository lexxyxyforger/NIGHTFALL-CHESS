package com.nightfall.chess.di

import android.content.Context
import com.nightfall.chess.data.local.db.NightfallDatabase
import com.nightfall.chess.data.local.prefs.SettingsDataStore
import com.nightfall.chess.data.repository.NightfallRepository
import com.nightfall.chess.data.update.UpdateRepository
import com.nightfall.chess.engine.StockfishEngineManager
import com.nightfall.chess.ui.audio.SoundPlayer

class AppContainer(context: Context) {
    val appContext = context.applicationContext
    val database: NightfallDatabase = NightfallDatabase.getInstance(appContext)
    val settingsDataStore: SettingsDataStore = SettingsDataStore(appContext)
    val repository: NightfallRepository = NightfallRepository(appContext, database, settingsDataStore)
    val updateRepository: UpdateRepository = UpdateRepository(appContext, settingsDataStore)
    val stockfish: StockfishEngineManager = StockfishEngineManager(appContext)
    val soundPlayer: SoundPlayer = SoundPlayer(appContext)
}
