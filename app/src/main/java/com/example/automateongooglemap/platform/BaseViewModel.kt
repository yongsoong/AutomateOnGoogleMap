package com.example.automateongooglemap.platform

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import org.koin.core.component.KoinComponent

abstract class BaseViewModel : ViewModel(), KoinComponent {

    var application: Application? = null

    fun setApplicationViewModel(application: Application) {
        this.application = application
    }

    fun handleError(error: Error) {
        Log.e("ERROR", error.message.toString())
    }
}