package com.example.delivery.uiux.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SummaryCard(total: Int, fuelCost: Int, netTotal: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation=4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Total bruto", style = MaterialTheme.typography.titleMedium)
            Text("$total CLP", style = MaterialTheme.typography.headlineSmall)

            Spacer(Modifier.height(8.dp))

            Text("Combustible", style = MaterialTheme.typography.bodyMedium)
            Text("- $fuelCost CLP", style = MaterialTheme.typography.bodyLarge)

            Spacer(Modifier.height(8.dp))

            Text("Total neto", style = MaterialTheme.typography.titleMedium)
            Text("$netTotal CLP", style = MaterialTheme.typography.headlineSmall)
        }
    }
}