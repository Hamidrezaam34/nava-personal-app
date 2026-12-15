package com.nava.app

import android.app.Application
import com.nava.app.data.AppContainer

class NavaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
