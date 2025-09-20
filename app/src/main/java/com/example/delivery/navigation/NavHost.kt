package com.example.delivery.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.delivery.data.db.model.repository.AppDatabase
import com.example.delivery.data.db.model.repository.CarreraRepository
import com.example.delivery.data.db.model.repository.ConfigRepository
import com.example.delivery.ui.supermarket.screens.ConfigScreen
import com.example.delivery.uiux.AddRunScreen
import com.example.delivery.uiux.CalendarScreen
import com.example.delivery.uiux.HomeScreen
import com.example.delivery.viewmodels.CalendarViewModel
import com.example.delivery.viewmodels.CarreraViewModel
import com.example.delivery.viewmodels.ConfigViewModel



@Composable
fun AppNavHost() {
    // Contexto y base de datos
    val context: Context = LocalContext.current
    val db = remember { AppDatabase.getInstance(context) }

    // Repositorios
    val carreraRepo = remember { CarreraRepository(db.carreraDao()) }
    val configRepo = remember { ConfigRepository(db.configDao()) }

    // ViewModels
    val carreraVm = remember { CarreraViewModel(carreraRepo, configRepo) }
    val configVm = remember { ConfigViewModel(configRepo) }
    val calendarVm = remember { CalendarViewModel(carreraRepo, configRepo) }

    // NavController
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // Pantalla de perfil/login (placeholder)
        composable("profile") {
            // TODO: Implementar pantalla de perfil o login
        }

        // Pantalla principal
        composable("home") {
            HomeScreen(
                vm = carreraVm,
                navToAdd = { navController.navigate("add") },
                navToConfig = { navController.navigate("config") },
                navToCalendar = { navController.navigate("calendar") },
                navToUserProfile = { navController.navigate("profile") }
            )
        }

        // Agregar nueva carrera
        composable("add") {
            AddRunScreen(
                vm = carreraVm,
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }

        // Configuración de valores
        composable("config") {
            ConfigScreen(
                vm = configVm,
                onBack = { navController.popBackStack() }
            )
        }

        // Vista de calendario y cierre mensual
        composable("calendar") {
            CalendarScreen(vm = calendarVm, onBack = { navController.popBackStack() })
        }
    }
}