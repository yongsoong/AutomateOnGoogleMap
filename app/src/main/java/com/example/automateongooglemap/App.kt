package com.example.automateongooglemap

import android.app.Application
import org.koin.android.ext.koin.androidContext
import com.example.automateongooglemap.ui.home.HomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.core.context.startKoin
import org.koin.dsl.module

class App: Application() {

    companion object {
        lateinit var INSTANCE: App
    }

    val viewModelModule = module {
        viewModelOf(::HomeViewModel)
    }

    override fun onCreate() {
        INSTANCE = this
        super.onCreate()
        startKoin {
            androidContext(applicationContext)
            modules(
                viewModelModule,
            )
        }
    }
}