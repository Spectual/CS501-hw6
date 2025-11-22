package com.example.ballmaze

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

// Ball position and maze are stored in fractional coordinates (0..1)
object BallState {
    var x by mutableStateOf(0.1f)      // 0..1 (left to right)
    var y by mutableStateOf(0.1f)      // 0..1 (top to bottom)
    const val radiusFrac = 0.03f       // ball radius relative to min(width, height)
}

// Simple wall description in fractional coordinates
data class Wall(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

// A tiny maze: few walls and obstacles
val walls = listOf(
    Wall(0.15f, 0.25f, 0.85f, 0.30f),
    Wall(0.15f, 0.50f, 0.85f, 0.55f),
    Wall(0.15f, 0.75f, 0.85f, 0.80f),
    // vertical blockers
    Wall(0.40f, 0.30f, 0.45f, 0.50f),
    Wall(0.55f, 0.55f, 0.60f, 0.75f)
)

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var gyroSensor: Sensor? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        setContent {
            BallMazeGame()
        }
    }

    override fun onResume() {
        super.onResume()
        gyroSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    // Handle gyroscope updates
    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        if (event.sensor.type != Sensor.TYPE_GYROSCOPE) return


        val tiltX = event.values[1]   // tilt left/right
        val tiltY = event.values[0]   // tilt forward/back

        val speed = 0.01f             // movement scale factor

        val dx = -tiltX * speed
        val dy = tiltY * speed

        val r = BallState.radiusFrac

        var newX = (BallState.x + dx).coerceIn(r, 1f - r)
        var newY = (BallState.y + dy).coerceIn(r, 1f - r)

        // Collision check with walls
        if (collides(newX, BallState.y, r)) {
            newX = BallState.x
        }
        if (collides(BallState.x, newY, r)) {
            newY = BallState.y
        }

        BallState.x = newX
        BallState.y = newY
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun collides(cx: Float, cy: Float, r: Float): Boolean {
        return walls.any { w ->
            cx in (w.left - r)..(w.right + r) &&
                    cy in (w.top - r)..(w.bottom + r)
        }
    }
}

// -----------------------------
// Composable Game UI
// -----------------------------
@Composable
fun BallMazeGame() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111)), // dark background
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Ball Maze",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Canvas for maze and ball
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw maze background
                    drawRect(
                        color = Color(0xFF222222),
                        size = size
                    )

                    val width = size.width
                    val height = size.height

                    // Draw walls
                    walls.forEach { w ->
                        val left = w.left * width
                        val top = w.top * height
                        val wallWidth = (w.right - w.left) * width
                        val wallHeight = (w.bottom - w.top) * height

                        drawRect(
                            color = Color(0xFF555555),
                            topLeft = Offset(left, top),
                            size = Size(wallWidth, wallHeight)
                        )
                    }

                    // Draw start and goal for fun
                    val startSize = 40f
                    drawRect(
                        color = Color(0xFF1B5E20),
                        topLeft = Offset(10f, 10f),
                        size = Size(startSize, startSize)
                    )
                    drawRect(
                        color = Color(0xFFB71C1C),
                        topLeft = Offset(width - startSize - 10f, height - startSize - 10f),
                        size = Size(startSize, startSize)
                    )

                    // Draw ball
                    val minSide = min(width, height)
                    val radius = BallState.radiusFrac * minSide
                    val cx = BallState.x * width
                    val cy = BallState.y * height

                    drawCircle(
                        color = Color.Cyan,
                        radius = radius,
                        center = Offset(cx, cy)
                    )
                }
            }

            Text(
                text = "Tilt your phone to roll the ball",
                color = Color.LightGray,
                fontSize = 16.sp,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}