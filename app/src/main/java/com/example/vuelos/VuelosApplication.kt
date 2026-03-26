package com.example.vuelos

import android.app.Application
import com.example.vuelos.data.AppContainer
import com.example.vuelos.data.AppDataContainer

class VuelosApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}