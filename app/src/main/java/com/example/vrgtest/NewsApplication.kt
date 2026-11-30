package com.example.vrgtest

import android.app.Application
import com.example.vrgtest.data.AppContainer

class NewsApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = AppContainer.DefaultAppContainer()
    }
}