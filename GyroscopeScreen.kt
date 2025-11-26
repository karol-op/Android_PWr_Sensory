package com.example.sensorexplorer.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GyroscopeScreen() {
    val context = LocalContext.current

    //stan przechowujący wartości obrotów
    var rotX by remember { mutableStateOf(0f) }
    var rotY by remember { mutableStateOf(0f) }
    var rotZ by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    rotX = it.values[0]
                    rotY = it.values[1]
                    rotZ = it.values[2]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, gyroscope, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Żyroskop") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Żyroskop - obroty", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            Text("X: %.2f rad/s".format(rotX), style = MaterialTheme.typography.bodyLarge)
            Text("Y: %.2f rad/s".format(rotY), style = MaterialTheme.typography.bodyLarge)
            Text("Z: %.2f rad/s".format(rotZ), style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(32.dp))

            //wizualizacja obracający się kwadrat
            Canvas(modifier = Modifier.size(200.dp)) {
                rotate(degrees = rotZ * 50f) {
                    drawRect(
                        color = Color.Magenta,
                        topLeft = Offset(size.width / 4, size.height / 4),
                        size = androidx.compose.ui.geometry.Size(size.width / 2, size.height / 2)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Obróć telefon, aby zobaczyć animację", style = MaterialTheme.typography.bodySmall)
        }
    }
}
