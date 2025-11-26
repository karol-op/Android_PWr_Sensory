package com.example.sensorexplorer.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightScreen() {
    val context = LocalContext.current

    //stan przechowujący wartość natężenia światła (lux)
    var lightLevel by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    lightLevel = it.values[0]
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_UI)

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    //kolor tła zależny od poziomu światła (im więcej światła tym jaśniejsze tło)
    val backgroundColor = Color(
        red = (lightLevel / 1000f).coerceIn(0f, 1f),
        green = (lightLevel / 1000f).coerceIn(0f, 1f),
        blue = (lightLevel / 500f).coerceIn(0f, 1f)
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Czujnik Światła") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Natężenie światła",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "%.2f lux".format(lightLevel),
                style = MaterialTheme.typography.displayLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Tło zmienia kolor w zależności od natężenia",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}
