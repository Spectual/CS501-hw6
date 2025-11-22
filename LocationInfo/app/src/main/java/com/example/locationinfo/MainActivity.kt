package com.example.locationinfo

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

class MainActivity : ComponentActivity() {

    private var locationPermissionGranted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val requestPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                locationPermissionGranted = granted
                setContent { Q5LocationUI(locationPermissionGranted) }
            }

        // Ask for fine location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            locationPermissionGranted = true
        }

        setContent { Q5LocationUI(locationPermissionGranted) }
    }
}

@Composable
fun Q5LocationUI(permissionGranted: Boolean) {

    val context = LocalContext.current
    val fused = LocationServices.getFusedLocationProviderClient(context)
    val scope = rememberCoroutineScope()

    var userLat by remember { mutableStateOf(0.0) }
    var userLng by remember { mutableStateOf(0.0) }
    var address by remember { mutableStateOf("No address yet") }

    // Custom markers from user taps
    var markers by remember { mutableStateOf<List<LatLng>>(emptyList()) }

    // Get user location (once)
    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            val loc = fused.lastLocation.await()
            if (loc != null) {
                userLat = loc.latitude
                userLng = loc.longitude

                // Reverse geocode
                scope.launch(Dispatchers.IO) {
                    val geo = Geocoder(context, Locale.getDefault())
                    val result = geo.getFromLocation(userLat, userLng, 1)
                    if (!result.isNullOrEmpty()) {
                        address = result[0].getAddressLine(0)
                    }
                }
            }
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(userLat, userLng), 16f)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
    ) {

        Column {
            Text(
                text = "Q5 - Location Information",
                color = Color.White,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = "Address: $address",
                color = Color.LightGray,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Google Map
            if (permissionGranted && userLat != 0.0) {
                GoogleMap(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    cameraPositionState = cameraPositionState,
                    properties = MapProperties(isMyLocationEnabled = true),
                    uiSettings = MapUiSettings(zoomControlsEnabled = true),
                    onMapClick = { latLng ->
                        markers = markers + latLng
                    }
                ) {
                    // Marker for user's location
                    Marker(
                        state = MarkerState(position = LatLng(userLat, userLng)),
                        title = "Your Location"
                    )

                    // Custom user markers
                    markers.forEach { point ->
                        Marker(
                            state = MarkerState(position = point),
                            title = "Custom Marker"
                        )
                    }
                }
            } else {
                Text(
                    "Waiting for location permission...",
                    color = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}
