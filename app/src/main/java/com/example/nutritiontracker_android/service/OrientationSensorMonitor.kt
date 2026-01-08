package com.example.nutritiontracker_android.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

/**
 * Sealed class representing different phone orientations detected by accelerometer sensor
 */
sealed class PhoneOrientation {
    object FlatHorizontal : PhoneOrientation()  // Phone parallel to ground
    object PortraitVertical : PhoneOrientation() // Phone vertical
    object LandscapeHorizontal : PhoneOrientation() // Phone horizontal (landscape)
    object Unknown : PhoneOrientation()
    
    fun getDescription(): String = when (this) {
        FlatHorizontal -> "Telefonul este paralel cu solul"
        PortraitVertical -> "Telefonul este vertical"
        LandscapeHorizontal -> "Telefonul este orizontal"
        Unknown -> "Orientare necunoscuta"
    }
}

/**
 * Monitors phone orientation using the accelerometer sensor
 * Detects three main states:
 * - FlatHorizontal: Phone face-up on table (Z-axis dominant)
 * - PortraitVertical: Phone held vertically (Y-axis dominant)
 * - LandscapeHorizontal: Phone rotated 90 degrees (X-axis dominant)
 */
class OrientationSensorMonitor(private val context: Context) : SensorEventListener {
    
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    
    private val _orientationState = MutableStateFlow<PhoneOrientation>(PhoneOrientation.Unknown)
    val orientationState: StateFlow<PhoneOrientation> = _orientationState.asStateFlow()
    
    private val THRESHOLD = 5f // Sensibilitate pentru detectia orientarii
    
    companion object {
        private const val TAG = "OrientationSensor"
    }
    
    /**
     * Start listening to accelerometer events
     */
    fun startListening() {
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
            Log.d(TAG, "Accelerometer listener started")
        } else {
            Log.w(TAG, "Accelerometer sensor not available")
        }
    }
    
    /**
     * Stop listening to accelerometer events
     */
    fun stopListening() {
        sensorManager.unregisterListener(this)
        Log.d(TAG, "Accelerometer listener stopped")
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        
        val orientation = detectOrientation(x, y, z)
        _orientationState.value = orientation
        
        Log.d(TAG, "Orientation: ${orientation.getDescription()} | X:%.2f Y:%.2f Z:%.2f".format(x, y, z))
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }
    
    /**
     * Detect orientation based on accelerometer values
     * - Z-axis dominant (>THRESHOLD): Phone flat/parallel with ground
     * - Y-axis dominant (>THRESHOLD): Phone vertical (portrait)
     * - X-axis dominant (>THRESHOLD): Phone horizontal (landscape)
     */
    private fun detectOrientation(x: Float, y: Float, z: Float): PhoneOrientation {
        val absX = abs(x)
        val absY = abs(y)
        val absZ = abs(z)
        
        return when {
            // Phone flat on table (Z-axis up/down)
            absZ > absX + THRESHOLD && absZ > absY + THRESHOLD -> {
                PhoneOrientation.FlatHorizontal
            }
            // Phone vertical (Y-axis dominant)
            absY > absX + THRESHOLD && absY > absZ + THRESHOLD -> {
                PhoneOrientation.PortraitVertical
            }
            // Phone landscape (X-axis dominant)
            absX > absY + THRESHOLD && absX > absZ + THRESHOLD -> {
                PhoneOrientation.LandscapeHorizontal
            }
            else -> PhoneOrientation.Unknown
        }
    }
}
