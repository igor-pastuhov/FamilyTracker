
package com.familytracker.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                LocationScreen()
            }
        }
    }
}

@Composable
fun LocationScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    var status by remember {
        mutableStateOf("Ожидание")
    }

    var latitude by remember {
        mutableStateOf("—")
    }

    var longitude by remember {
        mutableStateOf("—")
    }

    var accuracy by remember {
        mutableStateOf("—")
    }

    var lastUpdate by remember {
        mutableStateOf("—")
    }

    val fusedClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun getLocation() {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            status = "Нет разрешения на геолокацию"
            return
        }

        status = "Получение координат..."

        try {
            val tokenSource = CancellationTokenSource()

            val priority = if (fineGranted) {
                Priority.PRIORITY_HIGH_ACCURACY
            } else {
                Priority.PRIORITY_BALANCED_POWER_ACCURACY
            }

            fusedClient.getCurrentLocation(
                priority,
                tokenSource.token
            ).addOnSuccessListener { location ->

                if (location != null) {
                    latitude = location.latitude.toString()
                    longitude = location.longitude.toString()
                    accuracy = "${location.accuracy.toInt()} м"

                    lastUpdate = java.text.SimpleDateFormat(
                        "HH:mm:ss",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date())

                    status = "Координаты получены"
                } else {
                    status = "Местоположение пока недоступно"
                }

            }.addOnFailureListener { error ->
                status = "Ошибка: ${error.localizedMessage}"
            }

        } catch (e: SecurityException) {
            status = "Нет разрешения на геолокацию"
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getLocation()
            } else {
                status = "Разрешение отклонено"
            }
        }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "FamilyTracker",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("Статус: $status")

            Spacer(modifier = Modifier.height(24.dp))

            Text("Широта: $latitude")
            Text("Долгота: $longitude")
            Text("Точность: $accuracy")
            Text("Последнее обновление: $lastUpdate")

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val fineGranted =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                    val coarseGranted =
                        ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                    if (fineGranted || coarseGranted) {
                        getLocation()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            ) {
                Text("Получить координаты")
            }
        }
    }
}
