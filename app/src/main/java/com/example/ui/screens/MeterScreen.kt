package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BilwiLandmark
import com.example.model.BilwiLocations
import com.example.ui.TaxiViewModel
import com.example.ui.components.BilwiMapCanvas
import com.example.ui.components.DigitalMeterCard

@Composable
fun MeterScreen(
    viewModel: TaxiViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tripState by viewModel.tripState.collectAsState()
    val tariffConfig by viewModel.tariffConfig.collectAsState()
    val origin by viewModel.selectedOrigin.collectAsState()
    val dest by viewModel.selectedDestination.collectAsState()
    val lastTrip by viewModel.lastCompletedTrip.collectAsState()

    var showOriginMenu by remember { mutableStateOf(false) }
    var showDestMenu by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Show Receipt Dialog when trip finishes
    lastTrip?.let { completedTrip ->
        ReceiptDialog(
            trip = completedTrip,
            onDismiss = { viewModel.dismissReceipt() }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Hero Coastal Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Box(modifier = Modifier.height(110.dp)) {
                Image(
                    painter = painterResource(id = com.example.R.drawable.bilwi_taxi_hero_1785380669120),
                    contentDescription = "Bilwi Taxi Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "TAXI BILWI - RACCN",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF59E0B),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Puerto Cabezas, Nicaragua",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Origin and Destination Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "RUTA DE CARRERA",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Origin Dropdown Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                            .clickable { if (!tripState.isRunning) showOriginMenu = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Origen",
                            tint = Color(0xFF10B981)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ORIGEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                            Text(
                                text = origin.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showOriginMenu,
                        onDismissRequest = { showOriginMenu = false }
                    ) {
                        BilwiLocations.LANDMARKS.forEach { landmark ->
                            DropdownMenuItem(
                                text = { Text("${landmark.name} (${landmark.zoneName})") },
                                onClick = {
                                    viewModel.setOrigin(landmark)
                                    showOriginMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Destination Dropdown Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                            .clickable { if (!tripState.isRunning) showDestMenu = true }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "Destino",
                            tint = Color(0xFFEF4444)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "DESTINO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                            Text(
                                text = dest.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showDestMenu,
                        onDismissRequest = { showDestMenu = false }
                    ) {
                        BilwiLocations.LANDMARKS.forEach { landmark ->
                            DropdownMenuItem(
                                text = { Text("${landmark.name} (${landmark.zoneName})") },
                                onClick = {
                                    viewModel.setDestination(landmark)
                                    showDestMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Interactive GPS Map Canvas
        BilwiMapCanvas(
            locationHistory = tripState.locationHistory,
            originLandmark = origin,
            destLandmark = dest,
            isTracking = tripState.isRunning && !tripState.isPaused
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Digital Taxi Meter Card
        DigitalMeterCard(
            tripState = tripState,
            exchangeRateUsd = tariffConfig.exchangeRateUsd,
            onPassengerChange = { count -> viewModel.setPassengerCount(count) },
            onNightToggle = { viewModel.toggleNightFare() },
            onLuggageToggle = { viewModel.toggleLuggage() },
            onRainToggle = { viewModel.toggleRainSurcharge() }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // GPS Simulator Switch & Emergency SOS
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "GPS Sim",
                        tint = Color(0xFF0EA5E9),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Simulador GPS Bilwi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (tripState.isSimulatorActive) "Ruta simulada activa" else "GPS Sensor Real",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                Switch(
                    checked = tripState.isSimulatorActive,
                    onCheckedChange = { viewModel.toggleSimulator(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = Color(0xFFF59E0B)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Primary Meter Control Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!tripState.isRunning) {
                Button(
                    onClick = { viewModel.startTrip() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF59E0B),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Iniciar",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INICIAR CARRERA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                // Pause / Resume
                Button(
                    onClick = {
                        if (tripState.isPaused) viewModel.resumeTrip() else viewModel.pauseTrip()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tripState.isPaused) Color(0xFF10B981) else Color(0xFFF59E0B),
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (tripState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        contentDescription = "Pausa",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (tripState.isPaused) "REANUDAR" else "PAUSAR",
                        fontWeight = FontWeight.Bold
                    )
                }

                // Finish Trip
                Button(
                    onClick = { viewModel.finishTrip() },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Terminar",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TERMINAR",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Secondary SOS Share Location button
        OutlinedButton(
            onClick = {
                val sosMsg = "🚕 TAXI BILWI SOS / RASTREO EN VIVO\nUnidad: ${tripState.taxiCode}\nOrigen: ${origin.name}\nDestino: ${dest.name}\nTarifa actual: C$ ${String.format("%.2f", tripState.currentFareNio)}\nEnviado desde Taxi Bilwi Puerto Cabezas."
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, sosMsg)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir Ubicación Taxi Bilwi"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0EA5E9)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0EA5E9))
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Compartir SOS", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Compartir Estado / SOS de Carrera", style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
