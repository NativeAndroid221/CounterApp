package com.example.delivery.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.delivery.data.db.model.repository.CarreraEntity
import com.example.delivery.data.db.model.repository.CarreraRepository
import com.example.delivery.data.db.model.repository.ConfigRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import kotlin.math.max

class CalendarViewModel(
    private val repo: CarreraRepository,
    private val configRepo: ConfigRepository
) : ViewModel() {

    companion object { private const val TAX_RATE = 0.145 }

    // ======= Estado de mes =======
    var currentMonth by mutableStateOf(YearMonth.now()); private set
    var dailyTotals by mutableStateOf<Map<LocalDate, Int>>(emptyMap()); private set
    var monthlyTotal by mutableStateOf(0); private set
    var monthlyBags by mutableStateOf(0); private set
    var monthlyKm by mutableStateOf(0.0); private set
    var monthlyCount by mutableStateOf(0); private set
    var monthlyFuelEstimated by mutableStateOf(0); private set
    var monthlyNetEstimated by mutableStateOf(0); private set
    var monthlyRetention by mutableStateOf(0); private set
    var monthlyTakeHome by mutableStateOf(0); private set

    // ======= Estado de día =======
    var selectedDate by mutableStateOf(LocalDate.now()); private set
    var dayRuns by mutableStateOf<List<CarreraEntity>>(emptyList()); private set

    // ======= Estado de edición (UI) =======
    var showEditDialog by mutableStateOf(false); private set
    var editingCarrera by mutableStateOf<CarreraEntity?>(null); private set
    var editBolsas by mutableStateOf(""); private set
    var editKm by mutableStateOf(""); private set
    var editMonto by mutableStateOf(""); private set // solo display
    var editError by mutableStateOf<String?>(null); private set

    // ======= NUEVO: cache de configuración (para evitar llamar suspend fuera de corutinas) =======
    private var baseTarifa by mutableStateOf(3700)
    private var bolsaTarifa by mutableStateOf(40)
    private var kmTarifa by mutableStateOf(112)
    private var consumoKmLConf by mutableStateOf(10)
    private var precioLitroConf by mutableStateOf(1500)

    private var changesJob: Job? = null

    init {
        // Cargar config + datos iniciales
        viewModelScope.launch {
            refreshConfig()
            loadMonth()
            loadDay(selectedDate)
        }

        // 🔔 Suscribirse a cambios globales del repo (add/update) para refrescar automáticamente
        changesJob = repo.changes
            .onEach {
                val day = selectedDate
                // Si la tarifa puede cambiar en otra parte, puedes refrescar config aquí también:
                // refreshConfig()
                loadMonth()
                loadDay(day)
            }
            .launchIn(viewModelScope)
    }

    override fun onCleared() {
        super.onCleared()
        changesJob?.cancel()
    }

    // ======= NUEVO: cargar configuración desde el repo (suspend) =======
    private suspend fun refreshConfig() {
        baseTarifa      = configRepo.getValue("base", 3700)
        bolsaTarifa     = configRepo.getValue("bolsa", 40)
        kmTarifa        = configRepo.getValue("km", 112)
        consumoKmLConf  = configRepo.getValue("consumo_km_l", 10)
        precioLitroConf = configRepo.getValue("precio_litro", 1500)
    }

    fun prevMonth() {
        currentMonth = currentMonth.minusMonths(1)
        viewModelScope.launch { loadMonth(); loadDay(selectedDate) }
    }
    fun nextMonth() {
        currentMonth = currentMonth.plusMonths(1)
        viewModelScope.launch { loadMonth(); loadDay(selectedDate) }
    }

    fun loadMonth() = viewModelScope.launch {
        val zone = ZoneId.systemDefault()
        val startMonth = currentMonth.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val endMonth = currentMonth.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1

        val monthRuns = repo.getCarrerasBetween(startMonth, endMonth)
        monthlyBags  = monthRuns.sumOf { it.bolsas }
        monthlyKm    = monthRuns.sumOf { it.kilometros }
        monthlyCount = monthRuns.size

        val days = currentMonth.lengthOfMonth()
        val totals = mutableMapOf<LocalDate, Int>()
        for (d in 1..days) {
            val date = currentMonth.atDay(d)
            val s = date.atStartOfDay(zone).toInstant().toEpochMilli()
            val e = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
            totals[date] = repo.getTotalBetween(s, e)
        }
        dailyTotals = totals
        monthlyTotal = totals.values.sum()

        // Estimaciones con config cacheada
        val litros = if (consumoKmLConf > 0) monthlyKm / consumoKmLConf else 0.0
        monthlyFuelEstimated = (litros * precioLitroConf).toInt()
        monthlyNetEstimated  = monthlyTotal - monthlyFuelEstimated
        monthlyRetention     = (monthlyTotal * TAX_RATE).toInt()
        monthlyTakeHome      = (monthlyTotal - monthlyRetention) - monthlyFuelEstimated
    }

    fun loadDay(date: LocalDate) = viewModelScope.launch {
        selectedDate = date
        dayRuns = getCarrerasDe(date)
    }

    private suspend fun getCarrerasDe(fecha: LocalDate): List<CarreraEntity> {
        val zone = ZoneId.systemDefault()
        val start = fecha.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = fecha.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        return repo.getCarrerasBetween(start, end)
    }

    // ===== Cálculo de monto usando cache de configuración (NO suspend) =====
    private fun calcMonto(bolsas: Int, km: Double): Int {
        return max(0, baseTarifa + max(0, bolsas) * bolsaTarifa + (max(0.0, km) * kmTarifa).toInt())
    }

    // ===== Edición =====
    fun startEdit(c: CarreraEntity) {
        editingCarrera = c
        editBolsas = c.bolsas.toString()
        editKm = c.kilometros.toString()
        editMonto = calcMonto(c.bolsas, c.kilometros).toString()
        editError = null
        showEditDialog = true
    }

    fun cancelEdit() {
        showEditDialog = false
        editingCarrera = null
        editBolsas = ""
        editKm = ""
        editMonto = ""
        editError = null
    }

    fun saveEdit() = viewModelScope.launch {
        val original = editingCarrera ?: return@launch

        val bolsasInt = editBolsas.toIntOrNull()
        val kmDouble  = editKm.replace(",", ".").toDoubleOrNull()

        when {
            bolsasInt == null || bolsasInt < 0 -> { editError = "Bolsas inválidas"; return@launch }
            kmDouble  == null || kmDouble < 0  -> { editError = "Kilómetros inválidos"; return@launch }
        }

        // 💡 Aseguramos tener config fresca antes de calcular
        refreshConfig()

        // 💡 Recalcular SIEMPRE el monto con la tarifa actual
        val montoCalc = calcMonto(bolsasInt, kmDouble)

        val actualizado = original.copy(
            bolsas = bolsasInt,
            kilometros = kmDouble,
            monto = montoCalc
        )

        val rows = repo.update(actualizado)
        if (rows == 0) {
            val id = original.id ?: error("El id de la carrera no puede ser nulo para editar.")
            // Orden/tipos correctos: (id, bolsas:Int, km:Double, monto:Int)
            repo.updateCampos(id, bolsasInt, kmDouble, montoCalc)
        }

        // Refrescar UI (mes + día)
        val day = selectedDate
        loadMonth()
        loadDay(day)

        cancelEdit()
    }

    // recálculo en vivo del monto mostrado
    fun onEditBolsasChange(v: String) {
        editBolsas = v
        val b = v.toIntOrNull()
        val k = editKm.replace(",", ".").toDoubleOrNull()
        if (b != null && b >= 0 && k != null && k >= 0.0) editMonto = calcMonto(b, k).toString()
    }

    fun onEditKmChange(v: String) {
        editKm = v
        val b = editBolsas.toIntOrNull()
        val k = v.replace(",", ".").toDoubleOrNull()
        if (b != null && b >= 0 && k != null && k >= 0.0) editMonto = calcMonto(b, k).toString()
    }

    fun onEditMontoChange(v: String) { editMonto = v /* solo display, no se persiste */ }
}
