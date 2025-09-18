package com.example.automateongooglemap.ui.home

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import androidx.lifecycle.MutableLiveData
import com.example.automateongooglemap.platform.BaseViewModel

class HomeViewModel : BaseViewModel() {

    val isServiceEnabledLiveData = MutableLiveData<Boolean>()

    fun isAccessibilityServiceEnabled(serviceClass: Class<out android.accessibilityservice.AccessibilityService>, context: Context) {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )?: ""

        val isEnabled = enabledServices
            .split(":")
            .mapNotNull { ComponentName.unflattenFromString(it) }
            .any { it.className == serviceClass.name }

        isServiceEnabledLiveData.value = isEnabled
    }
}