package com.example.delivery.uiux

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.* // Keep this for Material 3 components
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.delivery.uiux.component.EditRunDialog
import com.example.delivery.uiux.component.RunItem
import com.example.delivery.uiux.component.SummaryCard
import com.example.delivery.viewmodels.CarreraViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: CarreraViewModel,
    navToAdd: () -> Unit,
    navToConfig: () -> Unit,
    navToCalendar: () -> Unit,
    navToUserProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis entregas") },
                navigationIcon = {
                    IconButton(onClick = navToUserProfile) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Perfil de usuario"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Ajustes") },
                    label = { Text("Ajustes") },
                    selected = false,
                    onClick = navToConfig
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Calendario") },
                    label = { Text("Calendario") },
                    selected = false,
                    onClick = navToCalendar
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = navToAdd) {
                Icon(Icons.Default.Add, contentDescription = "Agregar entrega")
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Resumen del día (total, combustible, neto)
            SummaryCard(total = vm.total, fuelCost = vm.fuelCost, netTotal = vm.netTotal)

            // Lista de carreras del día
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(vm.carreras) { carrera ->
                    // NUEVO: pasamos el callback de edición al item
                    RunItem(
                        c = carrera,
                        onEdit = { vm.startEdit(it) } // abre el diálogo con datos precargados
                    )
                }
            }
        }

        // NUEVO: diálogo de edición cuando el VM lo indique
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

