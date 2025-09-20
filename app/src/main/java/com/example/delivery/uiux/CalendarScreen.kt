package com.example.delivery.uiux

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.delivery.uiux.component.EditRunDialog
import com.example.delivery.uiux.component.MonthlySummaryCard
import com.example.delivery.uiux.component.RunItem
import com.example.delivery.viewmodels.CalendarViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CalendarScreen(
    vm: CalendarViewModel,
    onBack: () -> Unit
) {
    val locale = Locale.getDefault()
    val month: YearMonth = vm.currentMonth
    val selectedDate: LocalDate = vm.selectedDate
    val dailyTotals = vm.dailyTotals
    val dayRuns = vm.dayRuns

    // Resumen mensual colapsable (por defecto oculto)
    var showMonthly by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->

        // Un único LazyColumn que contiene TODO (scroll general)
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {

            // ===== Encabezado del mes con navegación =====
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { vm.prevMonth() }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Mes anterior")
                    }

                    Text(
                        text = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() } +
                                " ${month.year}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )

                    IconButton(onClick = { vm.nextMonth() }) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Mes siguiente")
                    }
                }
            }

            // ===== Toggle “Mostrar resumen” alineado a la izquierda =====
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    AssistChip(
                        onClick = { showMonthly = !showMonthly },
                        label = { Text(if (showMonthly) "Ocultar resumen" else "Mostrar resumen") }
                    )
                }
            }

            // ===== Resumen mensual (colapsable) =====
            if (showMonthly) {
                item {
                    MonthlySummaryCard(
                        bruto = vm.monthlyTotal,
                        bolsas = vm.monthlyBags,
                        km = vm.monthlyKm,
                        count = vm.monthlyCount,
                        combustible = vm.monthlyFuelEstimated,
                        neto = vm.monthlyNetEstimated,
                        retencion = vm.monthlyRetention,
                        depositado = vm.monthlyTakeHome
                    )
                }
            }

            // ===== Encabezado días de semana (L-M-M-J-V-S-D) =====
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val days = listOf(
                        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
                    )
                    days.forEach { dow ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Text(
                                text = dow.getDisplayName(TextStyle.SHORT, locale).replace(".", ""),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ===== Grilla del mes (7 columnas) — alto fijo (scroll general la incluye) =====
            item {
                val firstOfMonth = month.atDay(1)
                val lengthOfMonth = month.lengthOfMonth()
                val firstDayIndex = ((firstOfMonth.dayOfWeek.value + 6) % 7) // Lunes=0 ... Domingo=6

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp) // alto suficiente para ver toda la grilla
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    userScrollEnabled = false // la grilla no scrollea; el contenedor sí
                ) {
                    // Espacios vacíos antes del día 1
                    items(firstDayIndex) { Box(Modifier.height(46.dp)) }

                    // Días del mes
                    items(lengthOfMonth) { index ->
                        val day = index + 1
                        val date = month.atDay(day)
                        val isSelected = date == selectedDate
                        val totalDia = dailyTotals[date] ?: 0

                        DayCell(
                            date = date,
                            total = totalDia,
                            selected = isSelected,
                            onClick = { vm.loadDay(date) }
                        )
                    }
                }
            }

            // ===== Separador compacto entre grilla y detalle =====
            item {
                Divider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            // ===== Resumen del día seleccionado =====
            item {
                DayHeader(
                    date = selectedDate,
                    total = dailyTotals[selectedDate] ?: 0
                )
            }

            // ===== Lista de carreras del día (en el mismo LazyColumn) =====
            items(dayRuns) { carrera ->
                RunItem(
                    c = carrera,
                    onEdit = { vm.startEdit(it) }
                )
            }

            if (dayRuns.isEmpty()) {
                item {
                    Text(
                        text = "Sin carreras en este día",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // ===== Diálogo de edición =====
        if (vm.showEditDialog) {
            EditRunDialog(
                bolsas = vm.editBolsas,
                km = vm.editKm,
                monto = vm.editMonto,
                error = vm.editError,
                onBolsasChange = vm::onEditBolsasChange,
                onKmChange = vm::onEditKmChange,
                onMontoChange = vm::onEditMontoChange,
                onDismiss = vm::cancelEdit,
                onConfirm = vm::saveEdit
            )
        }
    }
}

/* ===================== helpers UI ===================== */

@Composable
private fun DayCell(
    date: LocalDate,
    total: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    val txt = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = MaterialTheme.shapes.medium,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = Modifier
            .height(46.dp) // celdas compactas
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bg)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = txt,
                fontWeight = FontWeight.Bold
            )
            if (total > 0) {
                Text(
                    text = "$total CLP",
                    style = MaterialTheme.typography.labelSmall,
                    color = txt
                )
            } else {
                Spacer(Modifier.height(0.dp))
            }
        }
    }
}

@Composable
private fun DayHeader(date: LocalDate, total: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 4.dp), // compacto
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val locale = Locale.getDefault()
        val title = "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.SHORT, locale)} ${date.year}"
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Bruto: $total CLP",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
