package com.example.delivery.uiux.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.delivery.data.db.model.repository.CarreraEntity
import kotlin.math.abs

// ===== Paleta del diseño de referencia (solo UI) =====
private val itemBackground = Color(0xFFF7F7F7) // tarjeta del item
private val iconBackground = Color(0xFFEFEFEF)  // fondo del bloque de ícono
private val iconColor = Color(0xFF555555)       // color del ícono
private val primaryTextColor = Color(0xFF333333)
private val secondaryTextColor = Color(0xFF888888)
private val priceGreen = Color(0xFF28A745)

@Composable
fun RunItem(
    c: CarreraEntity,
    onEdit: ((CarreraEntity) -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .let { base -> if (onEdit != null) base.clickable { onEdit(c) } else base },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = itemBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Bloque de ícono (estilo referencia)
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = iconBackground,
                shadowElevation = 0.dp
            ) {
                Icon(
                    imageVector = Icons.Default.Archive,
                    contentDescription = "Entrega",
                    tint = iconColor,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            // Detalles (izquierda)
            Column(Modifier.weight(1f)) {
                // Línea principal
                Text(
                    text = "Entrega",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = primaryTextColor
                )
                // Línea secundaria: bolsas • km (una cifra decimal)
                val bolsasTxt = "${c.bolsas} ${if (abs(c.bolsas) == 1) "bolsa" else "bolsas"}"
                val kmTxt = "${"%.1f".format(c.kilometros)} km"
                Text(
                    text = "$bolsasTxt • $kmTxt",
                    fontSize = 13.sp,
                    color = secondaryTextColor
                )
            }

            // Precio + (opcional) botón editar (derecha)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$" + c.monto.toLong().formatMiles(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = priceGreen
                )
                if (onEdit != null) {
                    Spacer(Modifier.height(4.dp))
                    IconButton(onClick = { onEdit(c) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                }
            }
        }
    }
}

// ===== Helpers de formato (solo UI) =====
private fun Long.formatMiles(): String =
    String.format("%,d", this).replace(",", ".")
