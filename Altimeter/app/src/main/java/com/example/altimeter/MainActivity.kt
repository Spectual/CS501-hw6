package com.example.altimeter

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.pow

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var pressureSensor: Sensor? = null

    // Live pressure value (from sensor OR simulated)
    private var _pressure = mutableStateOf(1013.25f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        setContent {
            AltimeterUI(
                pressure = _pressure.value,
                onPressureChange = { _pressure.value = it }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        pressureSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val value = event?.values?.get(0) ?: return
        _pressure.value = value
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

// -------------------------------
// UI
// -------------------------------

@Composable
fun AltimeterUI(
    pressure: Float,
    onPressureChange: (Float) -> Unit
) {
    val P0 = 1013.25f
    val altitude = 44330f * (1f - (pressure / P0).toDouble().pow(1 / 5.255)).toFloat()

    // Background 0–2000m 之间从浅到深
    val dark = (altitude / 2000f).coerceIn(0f, 1f)
    val bgColor = Color(
        red = (1 - dark),
        green = (1 - dark),
        blue = (1 - dark)
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(20.dp)
        ) {

            Text(
                text = "Pressure: ${pressure} hPa",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Altitude: ${"%.2f".format(altitude)} m",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Simulate Pressure",
                color = Color.White
            )

            Slider(
                value = pressure,
                onValueChange = onPressureChange,
                valueRange = 800f..1050f
            )
        }
    }
}