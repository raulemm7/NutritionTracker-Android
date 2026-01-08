package com.example.nutritiontracker_android.ui.sensor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.nutritiontracker_android.service.OrientationSensorMonitor
import com.example.nutritiontracker_android.service.PhoneOrientation
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SensorViewModel(application: Application) : AndroidViewModel(application) {
    
    private val orientationMonitor = OrientationSensorMonitor(application.applicationContext)
    
    val orientationState: StateFlow<PhoneOrientation> = orientationMonitor.orientationState
    
    init {
        startMonitoring()
    }
    
    private fun startMonitoring() {
        viewModelScope.launch {
            orientationMonitor.startListening()
        }
    }
    
    fun stopMonitoring() {
        orientationMonitor.stopListening()
    }
    
    override fun onCleared() {
        super.onCleared()
        stopMonitoring()
    }
}
