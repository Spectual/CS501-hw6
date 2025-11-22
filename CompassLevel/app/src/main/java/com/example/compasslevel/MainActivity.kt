package com.example.compasslevel

import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.hardware.*
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import com.example.compasslevel.ui.theme.CompassLevelTheme

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager

    private var accel = FloatArray(3)
    private var magnet = FloatArray(3)

    private val azimuthDeg = mutableStateOf(0f)
    private val pitchDeg = mutableStateOf(0f)
    private val rollDeg = mutableStateOf(0f)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.parseColor("#111111")))

        setContent {
            CompassLevelTheme(darkTheme = true, dynamicColor = false) {
                CompassAndLevelUI(
                    azimuth = azimuthDeg.value,
                    pitch = pitchDeg.value,
                    roll = rollDeg.value
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_GAME
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD),
            SensorManager.SENSOR_DELAY_GAME
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
            SensorManager.SENSOR_DELAY_GAME
        )
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // ---------------------------------------------
    // Handle sensors
    // ---------------------------------------------
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> accel = event.values.clone()
            Sensor.TYPE_MAGNETIC_FIELD -> magnet = event.values.clone()

            // Gyroscope → roll / pitch
            Sensor.TYPE_GYROSCOPE -> {
                pitchDeg.value = event.values[1] * 57.2958f  // rad → deg
                rollDeg.value = event.values[0] * 57.2958f
            }
        }

        // Compute compass heading
        val R = FloatArray(9)
        val I = FloatArray(9)

        if (SensorManager.getRotationMatrix(R, I, accel, magnet)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(R, orientation)

            // Convert rad → deg
            val azimuthRad = orientation[0]
            var deg = Math.toDegrees(azimuthRad.toDouble()).toFloat()

            if (deg < 0) deg += 360f
            azimuthDeg.value = deg
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}


// --------------------------------------------------------
// UI
// --------------------------------------------------------

@Composable
fun CompassAndLevelUI(
    azimuth: Float,
    pitch: Float,
    roll: Float
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF111111) // Dark background
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF111111))
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // -------- Compass --------
            Text(
                text = "Compass",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            CompassCanvas(rotation = azimuth)

            Text(
                text = "Heading: ${azimuth.toInt()}°",
                color = Color.White,
                fontSize = 20.sp
            )

            // -------- Digital Level --------
            Text(
                text = "Digital Level",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Pitch: ${pitch.toInt()}°",
                color = Color(0xFF00C8FF),
                fontSize = 22.sp
            )

            Text(
                text = "Roll: ${roll.toInt()}°",
                color = Color(0xFFFFD500),
                fontSize = 22.sp
            )
        }
    }
}


// --------------------------------------------------------
// Canvas for compass needle
// --------------------------------------------------------
@Composable
fun CompassCanvas(rotation: Float) {
    Canvas(
        modifier = Modifier
            .size(200.dp)
            .padding(10.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)

        // Outer circle
        drawCircle(
            color = Color.Gray,
            center = center,
            radius = size.minDimension / 2,
            alpha = 0.2f
        )

        // Needle (rotate around center)
        rotate(degrees = -rotation, pivot = center) {

            // Red needle (north)
            drawLine(
                color = Color.Red,
                start = center,
                end = Offset(center.x, center.y - 80),
                strokeWidth = 10f
            )

            // White needle (south)
            drawLine(
                color = Color.White,
                start = center,
                end = Offset(center.x, center.y + 80),
                strokeWidth = 6f
            )
        }
    }
}
