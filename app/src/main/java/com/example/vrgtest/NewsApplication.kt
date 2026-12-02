package com.example.vrgtest

import android.app.Application
import com.example.vrgtest.data.AppContainer
import com.example.vrgtest.data.DefaultAppContainer

class NewsApplication : Application() {
    lateinit var container: AppContainer
    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}