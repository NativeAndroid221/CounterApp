package com.example.delivery.uiux

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.delivery.viewmodels.CarreraViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRunScreen(
    vm: CarreraViewModel,
    onDone: () -> Unit,
    onBack: () -> Unit = {} // compat con tu NavHost (puedes ignorarlo si no lo usas)
) {
    var bolsas by remember { mutableStateOf("") }
    var km by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva entrega") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // Atajos de bolsas (opcional)
            Text("Bolsas", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15).forEach { n ->
                    AssistChip(onClick = { bolsas = n.toString() }, label = { Text("$n") })
                }
            }
            Spacer(Modifier.height(8.dp))

            // Entrada manual de bolsas
            OutlinedTextField(
                value = bolsas,
                onValueChange = { bolsas = it.filterDigits() },
                label = { Text("Número de bolsas") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // Entrada manual de kilómetros (SIN +/-)
            Text("Kilómetros", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = km,
                onValueChange = { km = it.filterDecimal() },
                label = { Text("Km") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    vm.agregarCarrera(bolsas.toInt(), km.toDouble())
                    onDone()
                },
                enabled = bolsas.isNotBlank() && km.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}