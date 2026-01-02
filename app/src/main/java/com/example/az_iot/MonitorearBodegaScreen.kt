package com.example.az_iot

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.az_iot.firebase.ControlState
import com.example.az_iot.firebase.setLuz
import com.example.az_iot.firebase.setPuerta
import com.example.az_iot.firebase.setupControlListener

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorearBodegaScreen(navController: NavController) {
    val deepBlue = Color(0xFF0F172A)
    val violet = Color(0xFF8B5CF6)

    // Estado inicial
    var controlState by remember { mutableStateOf(ControlState()) }

    // Conexión automática al iniciar la pantalla
    LaunchedEffect(Unit) {
        setupControlListener { state ->
            controlState = state
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monitorear Bodega", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = violet
                )
            )
        },
        containerColor = deepBlue
    ) { paddingValues ->
        Surface(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues), color = deepBlue) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // 1. Lecturas de Sensores
                SensorReadings(controlState)

                Spacer(modifier = Modifier.height(40.dp))

                // 2. Botones de Control
                ControlButtons(controlState)
            }
        }
    }
}

@Composable
fun SensorReadings(controlState: ControlState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val tempImage = if (controlState.temperatura < 30) R.drawable.temp_1 else R.drawable.temp_2
        val humImage = if (controlState.humedad < 60) R.drawable.clima_1 else R.drawable.clima_2

        // Columna Humedad
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = humImage), contentDescription = "Humedad", modifier = Modifier.size(60.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Humedad", color = Color.Gray, fontSize = 14.sp)
            Text(text = "${controlState.humedad}%", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        // Columna Temperatura
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = tempImage), contentDescription = "Temperatura", modifier = Modifier.size(60.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Temp.", color = Color.Gray, fontSize = 14.sp)
            Text(text = "${controlState.temperatura}°C", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ControlButtons(controlState: ControlState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Tarjeta LUCES
        ControlCard(
            title = "LUCES",
            isOn = controlState.luz,
            onToggle = { setLuz(!controlState.luz) },
            onImage = R.drawable.luz_on,
            offImage = R.drawable.luz_off,
            activeColor = Color(0xFFEAB308), // Amarillo
            textOn = "APAGAR",    // <-- Texto específico para luces ON
            textOff = "ENCENDER"  // <-- Texto específico para luces OFF
        )

        // Tarjeta PUERTA
        ControlCard(
            title = "PUERTA",
            isOn = controlState.puerta,
            onToggle = { setPuerta(!controlState.puerta) },
            onImage = R.drawable.puerta_on,
            offImage = R.drawable.puerta_off,
            activeColor = Color(0xFF22C55E), // Verde
            textOn = "CERRAR",    // <-- Texto específico para puerta ABIERTA (estado true)
            textOff = "ABRIR"     // <-- Texto específico para puerta CERRADA (estado false)
        )
    }
}

@Composable
fun ControlCard(
    title: String,
    isOn: Boolean,
    onToggle: () -> Unit,
    onImage: Int,
    offImage: Int,
    activeColor: Color,
    textOn: String,  // Nuevo parámetro para el texto encendido
    textOff: String  // Nuevo parámetro para el texto apagado
) {
    Card(
        modifier = Modifier
            .width(160.dp)
            .height(220.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)

            Image(
                painter = painterResource(id = if (isOn) onImage else offImage),
                contentDescription = title,
                modifier = Modifier.size(70.dp)
            )

            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isOn) activeColor else Color(0xFF475569)
                )
            ) {
                // Usamos los nuevos parámetros aquí
                Text(text = if (isOn) textOn else textOff, fontSize = 12.sp, color = Color.White)
            }
        }
    }
}