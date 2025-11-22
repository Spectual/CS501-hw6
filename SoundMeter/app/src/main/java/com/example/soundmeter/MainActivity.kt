package com.example.soundmeter

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.log10
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {

    private var audioRecord: AudioRecord? = null
    private var isRecording = false

    private val sampleRate = 44100
    private val thresholdDb = 75                 // noise alert threshold

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request microphone permission
        val requestPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) startRecording()
            }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermission.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            startRecording()
        }

        setContent {
            SoundMeterUI()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
    }

    // -----------------------------------------------------
    // Start the AudioRecord
    // -----------------------------------------------------
    private fun startRecording() {
        val bufSize = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufSize
        )

        audioRecord?.startRecording()
        isRecording = true

        // Launch a thread to read audio amplitude continuously
        Thread {
            val buffer = ShortArray(bufSize)
            while (isRecording) {
                val read = audioRecord?.read(buffer, 0, bufSize) ?: 0
                if (read > 0) {
                    val rms = sqrt(buffer.map { it * it }.average())
                    val db = 20 * log10(rms / 32767.0 + 1e-6)

                    SoundState.decibel = db.toFloat()
                }
            }
        }.start()
    }

    private fun stopRecording() {
        isRecording = false
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
    }
}

// -----------------------------------------------------
// A simple global state holder for Compose updates
// -----------------------------------------------------
object SoundState {
    var decibel by mutableStateOf(0f)
}

// -----------------------------------------------------
// UI
// -----------------------------------------------------
@Composable
fun SoundMeterUI() {

    val dB = SoundState.decibel
    val clamped = dB.coerceIn(0f, 100f)
    val progress = clamped / 100f

    val danger = dB > 75f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111))   // <<<<< TRUE DARK BACKGROUND
    ) {

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {

            Text(
                text = "Sound Meter",
                color = Color.White,
                fontSize = 28.sp
            )

            Text(
                text = "dB: ${"%.1f".format(dB)}",
                color = if (danger) Color.Red else Color.White,
                fontSize = 32.sp
            )

            Box(
                modifier = Modifier
                    .width(250.dp)
                    .height(30.dp)
                    .background(Color.DarkGray, RoundedCornerShape(8.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(
                            if (danger) Color.Red else Color(0xFF00C853),
                            RoundedCornerShape(8.dp)
                        )
                )
            }

            Text(
                text = if (danger) "Too Loud!" else "Safe Level",
                color = if (danger) Color.Red else Color(0xFF00C853),
                fontSize = 26.sp
            )
        }
    }
}