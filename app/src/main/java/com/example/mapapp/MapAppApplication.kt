package com.example.mapapp

import android.app.Application

class MapAppApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer() }
}
