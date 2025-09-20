package com.example.delivery.ui.supermarket.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.delivery.viewmodels.ConfigViewModel

// ====== PALETA "DeliveryCostComponent" (solo diseño) ======
private val cardBackground = Color(0xFFF7F7F7)
private val iconBackground = Color(0xFFE3F2FD)
private val iconColor = Color(0xFF1E88E5)
private val inputBackgroundColor = Color(0xFFEFEFEF)
private val subtitleColor = Color(0xFF888888)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigScreen(
    vm: ConfigViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val conf = vm.config
    val defaults = mapOf(
        "base" to 3700,
        "bolsa" to 40,
        "km" to 112,
        "consumo_km_l" to 10,
        "precio_litro" to 1500
    )

    // Modelo de campos (mismas keys/lógica, cambia solo el look)
    val fields = listOf(
        "base" to "Costo base (CLP)",
        "bolsa" to "Costo por bolsa (CLP)",
        "km" to "Costo por km (CLP)",
        "consumo_km_l" to "Consumo (km/l)",
        "precio_litro" to "Precio gasolina (CLP/l)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                text = "Ajusta los valores que usa el cálculo de tus carreras.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(fields) { (key, label) ->
                    val defaultVal = defaults.getValue(key)

                    // ====== ESTADO (misma lógica) ======
                    var currentSaved by remember(key) {
                        mutableStateOf((conf[key] ?: defaultVal).toString())
                    }
                    var text by rememberSaveable(key) { mutableStateOf(currentSaved) }

                    val valueInt = text.toIntOrNull()
                    val valid = when (key) {
                        "consumo_km_l" -> (valueInt ?: 0) > 0
                        else -> (valueInt ?: -1) >= 0
                    }
                    val dirty = text != currentSaved

                    // ====== DISEÑO (estilo DeliveryCostComponent) ======
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBackground),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Encabezado con icono y textos
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = iconBackground,
                                    shadowElevation = 0.dp
                                ) {
                                    Icon(
                                        imageVector = key.toIcon(),
                                        contentDescription = label,
                                        tint = iconColor,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = key.subtitleHint(),
                                        fontSize = 14.sp,
                                        color = subtitleColor
                                    )
                                }
                            }

                            // Campo numérico con contenedor gris y sin bordes
                            TextField(
                                value = text,
                                onValueChange = { text = it.onlyDigits() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(inputBackgroundColor, RoundedCornerShape(8.dp)),
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = inputBackgroundColor,
                                    focusedContainerColor = inputBackgroundColor,
                                    disabledContainerColor = inputBackgroundColor,
                                    cursorColor = MaterialTheme.colorScheme.onSurface,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = !valid,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            val v = valueInt ?: defaultVal
                                            vm.update(key, v)
                                            currentSaved = v.toString()
                                        },
                                        enabled = dirty && valid
                                    ) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Guardar",
                                            tint = if (dirty && valid)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            )

                            // Fila inferior: “Actual” y “Por defecto” con miles
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val actualFmt = currentSaved.toLongOrNull()?.let { it.formatMiles() }
                                    ?: defaultVal.toLong().formatMiles()

                                Text(
                                    text = "Actual: $actualFmt",
                                    fontSize = 12.sp,
                                    color = subtitleColor
                                )
                                Text(
                                    text = "Por defecto: ${defaultVal.toLong().formatMiles()}",
                                    fontSize = 12.sp,
                                    color = subtitleColor
                                )
                            }

                            // Chip “Modificado” y botón “Usar por defecto”
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (dirty) {
                                    AssistChip(onClick = {}, label = { Text("Modificado") })
                                } else {
                                    Spacer(Modifier)
                                }
                                TextButton(onClick = { text = defaultVal.toString() }) {
                                    Text("Usar por defecto: ${defaultVal.toLong().formatMiles()}")
                                }
                            }

                            // Mensaje de error (si aplica) manteniendo tu validación
                            if (!valid) {
                                val msg = if (key == "consumo_km_l") "Debe ser > 0" else "Debe ser ≥ 0"
                                Text(
                                    text = msg,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

/** ====== Helpers de UI (solo presentación) ====== */

// Elegimos un ícono según la key (diseño)
@Composable
private fun String.toIcon() = when (this) {
    "base" -> Icons.Default.AttachMoney
    "bolsa" -> Icons.Default.ShoppingBag
    "km" -> Icons.Default.Straighten
    "consumo_km_l" -> Icons.Default.Speed
    "precio_litro" -> Icons.Default.LocalGasStation
    else -> Icons.Default.AttachMoney
}

// Subtítulo estilo “Tarifa base por entrega…”
private fun String.subtitleHint(): String = when (this) {
    "base" -> "Tarifa base por entrega"
    "bolsa" -> "Pago por cada bolsa"
    "km" -> "Tarifa variable por kilómetro"
    "consumo_km_l" -> "Rendimiento de tu vehículo"
    "precio_litro" -> "Precio actual del combustible"
    else -> ""
}

// Solo dígitos (mantiene tu lógica de números)
private fun String.onlyDigits(): String = this.filter { it.isDigit() }

// Formatea miles con punto (4.500, 12.345, etc.)
private fun Long.formatMiles(): String = String.format("%,d", this).replace(",", ".")
