package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.TariffConfig
import com.example.ui.TaxiViewModel

@Composable
fun TariffConfigScreen(
    viewModel: TaxiViewModel,
    modifier: Modifier = Modifier
) {
    val currentConfig by viewModel.tariffConfig.collectAsState()

    var baseRate by remember(currentConfig) { mutableStateOf(currentConfig.baseRateNio.toString()) }
    var rateKm by remember(currentConfig) { mutableStateOf(currentConfig.ratePerKmNio.toString()) }
    var rateMin by remember(currentConfig) { mutableStateOf(currentConfig.ratePerMinuteNio.toString()) }
    var nightMult by remember(currentConfig) { mutableStateOf(currentConfig.nightMultiplier.toString()) }
    var extraPass by remember(currentConfig) { mutableStateOf(currentConfig.extraPassengerFeeNio.toString()) }
    var luggageFee by remember(currentConfig) { mutableStateOf(currentConfig.luggageFeeNio.toString()) }
    var rainFee by remember(currentConfig) { mutableStateOf(currentConfig.rainFeeNio.toString()) }
    var exchangeRate by remember(currentConfig) { mutableStateOf(currentConfig.exchangeRateUsd.toString()) }

    var saveMessage by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Configuración de Tarifas Bilwi",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Ajusta los parámetros oficiales de tarifas de taxi municipal en Puerto Cabezas.",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                TariffInputField(
                    label = "Tarifa Base Urbana (C$ NIO)",
                    value = baseRate,
                    onValueChange = { baseRate = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Costo por Kilómetro (C$/km)",
                    value = rateKm,
                    onValueChange = { rateKm = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Costo por Minuto (C$/min)",
                    value = rateMin,
                    onValueChange = { rateMin = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Factor Nocturno (Ej: 1.3 para +30%)",
                    value = nightMult,
                    onValueChange = { nightMult = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Pasajero Adicional (C$ / pas)",
                    value = extraPass,
                    onValueChange = { extraPass = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Recargo por Equipaje / Carga (C$)",
                    value = luggageFee,
                    onValueChange = { luggageFee = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Recargo por Lluvia Costera (C$)",
                    value = rainFee,
                    onValueChange = { rainFee = it }
                )

                Spacer(modifier = Modifier.height(10.dp))

                TariffInputField(
                    label = "Tipo de Cambio (C$ a 1.00 USD)",
                    value = exchangeRate,
                    onValueChange = { exchangeRate = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (saveMessage.isNotEmpty()) {
            Text(
                text = saveMessage,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF10B981),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    val defaultConfig = TariffConfig()
                    viewModel.updateTariffConfig(defaultConfig)
                    saveMessage = "Tarifas restablecidas a valores oficiales de Bilwi."
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Icon(imageVector = Icons.Default.Restore, contentDescription = "Restablecer")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Restablecer")
            }

            Button(
                onClick = {
                    val newConfig = TariffConfig(
                        baseRateNio = baseRate.toDoubleOrNull() ?: 25.0,
                        ratePerKmNio = rateKm.toDoubleOrNull() ?: 15.0,
                        ratePerMinuteNio = rateMin.toDoubleOrNull() ?: 2.0,
                        nightMultiplier = nightMult.toDoubleOrNull() ?: 1.3,
                        extraPassengerFeeNio = extraPass.toDoubleOrNull() ?: 10.0,
                        luggageFeeNio = luggageFee.toDoubleOrNull() ?: 15.0,
                        rainFeeNio = rainFee.toDoubleOrNull() ?: 10.0,
                        exchangeRateUsd = exchangeRate.toDoubleOrNull() ?: 36.65
                    )
                    viewModel.updateTariffConfig(newConfig)
                    saveMessage = "¡Tarifas guardadas exitosamente!"
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = Color.Black)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = "Guardar")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Guardar", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun TariffInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color(0xFF94A3B8)) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFFF59E0B),
            unfocusedBorderColor = Color(0xFF334155),
            focusedContainerColor = Color(0xFF0F172A),
            unfocusedContainerColor = Color(0xFF0F172A)
        ),
        singleLine = true
    )
}
