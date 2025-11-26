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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccelerometerScreen() {
    val context = LocalContext.current

    //stan przechowujący wartości osi X, Y, Z
    var x by remember { mutableStateOf(0f) }
    var y by remember { mutableStateOf(0f) }
    var z by remember { mutableStateOf(0f) }

    //inicjalizacja sensora i nasłuchiwanie zmian
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    x = it.values[0]
                    y = it.values[1]
                    z = it.values[2]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)

        //wyrejestrowanie przy wyjściu z ekranu
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Akcelerometr") })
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
            Text("Dane z akcelerometru", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(32.dp))

            Text("X: %.2f m/s²".format(x), style = MaterialTheme.typography.bodyLarge)
            Text("Y: %.2f m/s²".format(y), style = MaterialTheme.typography.bodyLarge)
            Text("Z: %.2f m/s²".format(z), style = MaterialTheme.typography.bodyLarge)

            Spacer(modifier = Modifier.height(32.dp))

            //wizualizacja paski
            Canvas(modifier = Modifier.size(300.dp, 200.dp)) {
                val maxVal = 10f
                val centerY = size.height / 2

                //os X czerwony
                drawLine(
                    color = Color.Red,
                    start = Offset(size.width / 2, centerY),
                    end = Offset(size.width / 2 + (x / maxVal) * 100, centerY),
                    strokeWidth = 10f
                )
                //os Y zielony
                drawLine(
                    color = Color.Green,
                    start = Offset(size.width / 2, centerY + 20),
                    end = Offset(size.width / 2 + (y / maxVal) * 100, centerY + 20),
                    strokeWidth = 10f
                )
                //os Z - niebieski
                drawLine(
                    color = Color.Blue,
                    start = Offset(size.width / 2, centerY + 40),
                    end = Offset(size.width / 2 + (z / maxVal) * 100, centerY + 40),
                    strokeWidth = 10f
                )
            }
        }
    }
}
