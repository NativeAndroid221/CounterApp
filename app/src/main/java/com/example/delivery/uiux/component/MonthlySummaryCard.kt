package com.example.delivery.uiux.component

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun MonthlySummaryCard(
    bruto: Int,
    bolsas: Int,
    km: Double,
    count: Int,
    combustible: Int,
    neto: Int,
    retencion: Int,
    depositado: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(Modifier.padding(12.dp)) {

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Resumen del mes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("Carreras: $count", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(6.dp))

            // Línea 1: Bruto / Retención / Depositado
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Bruto", "$bruto CLP")
                Stat("Retención", "$retencion CLP")
                Stat("Depositado", "$depositado CLP")
            }

            Spacer(Modifier.height(6.dp))

            // Línea 2: Combustible / Neto Estimado
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Combustible", "$combustible CLP")
                Stat("Neto", "$neto CLP")
            }

            Spacer(Modifier.height(6.dp))

            // Línea 3: Bolsas / Km
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("Bolsas", "$bolsas")
                Stat("Km", String.format("%.1f km", km))
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
