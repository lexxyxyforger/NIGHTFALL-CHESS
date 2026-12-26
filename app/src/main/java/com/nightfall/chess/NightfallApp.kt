package com.nightfall.chess

import android.app.Application
import com.nightfall.chess.di.AppContainer

class NightfallApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.updateRepository.initialize()
    }
}
