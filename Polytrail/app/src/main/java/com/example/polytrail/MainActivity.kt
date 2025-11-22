package com.example.polytrail

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.maps.android.compose.*
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.CameraPosition

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Q6MapUI() }
    }
}

@Composable
fun Q6MapUI() {

    // -------------------------------
    // Polyline & Polygon UI Controls
    // -------------------------------
    var polylineColor by remember { mutableStateOf(Color.Blue) }
    var polygonColor by remember { mutableStateOf(Color(0x6600FF00)) }
    var polyWidth by remember { mutableStateOf(8f) }
    var polyInfo by remember { mutableStateOf("Tap a trail or area for info") }

    // Example hiking trail path
    val trail = listOf(
        LatLng(37.4239, -122.0910),
        LatLng(37.4248, -122.0921),
        LatLng(37.4254, -122.0935),
        LatLng(37.4262, -122.0947),
        LatLng(37.4270, -122.0952)
    )

    // Example polygon (a park area)
    val park = listOf(
        LatLng(37.4275, -122.0890),
        LatLng(37.4285, -122.0898),
        LatLng(37.4281, -122.0915),
        LatLng(37.4269, -122.0910)
    )

    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(trail.first(), 16f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
    ) {

        Column {

            // ---------------------------
            // Title + Info Text
            // ---------------------------
            Text(
                "Q6 Polyline & Polygon",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )

            Text(
                text = polyInfo,
                color = Color.LightGray,
                modifier = Modifier.padding(start = 16.dp, bottom = 10.dp)
            )

            // ---------------------------
            // Color & Width Controls
            // ---------------------------
            Row(Modifier.padding(16.dp)) {
                Button(
                    onClick = { polylineColor = Color.Red },
                    modifier = Modifier.padding(end = 8.dp)
                ) { Text("Red Line") }

                Button(
                    onClick = { polylineColor = Color.Green },
                    modifier = Modifier.padding(end = 8.dp)
                ) { Text("Green Line") }
            }

            Row(Modifier.padding(start = 16.dp, bottom = 16.dp)) {
                Button(
                    onClick = { polygonColor = Color(0x55FF0000) },
                    modifier = Modifier.padding(end = 8.dp)
                ) { Text("Red Area") }

                Button(
                    onClick = { polygonColor = Color(0x5500FF00) }
                ) { Text("Green Area") }
            }

            Text(
                text = "Polyline Width: ${polyWidth.toInt()}",
                modifier = Modifier.padding(start = 16.dp),
                color = Color.White
            )

            Slider(
                value = polyWidth,
                onValueChange = { polyWidth = it },
                valueRange = 3f..20f,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // ---------------------------
            // Google Map
            // ---------------------------
            GoogleMap(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                cameraPositionState = camera,
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {

                // Hiking Trail — Polyline
                Polyline(
                    points = trail,
                    color = polylineColor,
                    width = polyWidth,
                    clickable = true,
                    onClick = {
                        polyInfo = "Trail: Simple hiking route (${trail.size} points)"
                    }
                )

                // Park Area — Polygon
                Polygon(
                    points = park,
                    fillColor = polygonColor,
                    strokeColor = Color.White,
                    strokeWidth = 3f,
                    clickable = true,
                    onClick = {
                        polyInfo = "Park: Protected area of interest"
                    }
                )
            }
        }
    }
}