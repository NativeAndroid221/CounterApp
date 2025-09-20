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
import kotlin.math.max

class CarreraViewModel(
    private val repo: CarreraRepository,
    private val configRepo: ConfigRepository
) : ViewModel() {

    // ---------- Estado principal ----------
    var carreras by mutableStateOf<List<CarreraEntity>>(emptyList())
        private set

    var total by mutableStateOf(0)
        private set

    // Gasto acumulado de gasolina en CLP
    var fuelCost by mutableStateOf(0)
        private set

    // Ganancia neta acumulada (total - fuelCost)
    var netTotal by mutableStateOf(0)
        private set

    // ---------- Estado de edición ----------
    var editingCarrera by mutableStateOf<CarreraEntity?>(null)
        private set

    var editBolsas by mutableStateOf("")       // bolsas (texto)
        private set
    var editKm by mutableStateOf("")           // km (texto)
        private set
    var editMonto by mutableStateOf("")        // SOLO DISPLAY (monto calculado)
        private set

    var editError by mutableStateOf<String?>(null)
        private set

    var showEditDialog by mutableStateOf(false)
        private set

    // (Opcional) Suscripción a cambios globales del repositorio
    private var changesJob: Job? = null

    // ---------- NUEVO: cache de configuración (evita llamar suspend fuera de corutinas) ----------
    private var baseTarifa by mutableStateOf(3700)
    private var bolsaTarifa by mutableStateOf(40)
    private var kmTarifa by mutableStateOf(112)
    private var consumoKmLConf by mutableStateOf(10)
    private var precioLitroConf by mutableStateOf(1500)

    init {
        // Cargar config inicial y luego datos del día
        viewModelScope.launch {
            refreshConfig()
            loadDelDia()
        }

        // 🔔 Si tu CarreraRepository expone `changes`, nos suscribimos para refrescar al editar/agregar desde cualquier pantalla
        runCatching {
            changesJob = repo.changes
                .onEach {
                    // Ante cualquier cambio en DB, recarga el día (y recalcula fuel/neto)
                    loadDelDia()
                }
                .launchIn(viewModelScope)
        }
    }

    override fun onCleared() {
        super.onCleared()
        changesJob?.cancel()
    }

    // ===== Config =====
    private suspend fun refreshConfig() {
        baseTarifa      = configRepo.getValue("base", 3700)
        bolsaTarifa     = configRepo.getValue("bolsa", 40)
        kmTarifa        = configRepo.getValue("km", 112)
        consumoKmLConf  = configRepo.getValue("consumo_km_l", 10)
        precioLitroConf = configRepo.getValue("precio_litro", 1500)
    }

    /**
     * Carga la lista y el total del día
     * + recalcula combustible y neto desde la DB y config actual.
     */
    fun loadDelDia() = viewModelScope.launch {
        // (opcional) Si la config puede cambiar desde otra pantalla, podrías refrescarla aquí:
        // refreshConfig()

        carreras = repo.getCarrerasDelDia()
        total = repo.getTotalDelDia()

        // ✅ Recalcular combustible y neto del día (para reflejar ediciones)
        val sumKm = carreras.sumOf { it.kilometros }
        val litros = if (consumoKmLConf > 0) sumKm / consumoKmLConf else 0.0
        fuelCost = (litros * precioLitroConf).toInt()
        netTotal = total - fuelCost
    }

    /**
     * Agrega una nueva entrega, calcula su combustible y ganancia neta,
     * acumula esos valores y recarga la lista y el total bruto.
     */
    fun agregarCarrera(bolsas: Int, km: Double) = viewModelScope.launch {
        // Asegura config fresca por si se cambió antes de agregar
        refreshConfig()

        // Cálculo de monto bruto usando config cacheada
        val monto = baseTarifa + bolsas * bolsaTarifa + (km * kmTarifa).toInt()

        // Cálculo de combustible para esta carrera (usando cache)
        val litros = if (consumoKmLConf > 0) km / consumoKmLConf else 0.0
        val gasCost = (litros * precioLitroConf).toInt()

        // Ganancia neta de esta entrega
        val netGain = monto - gasCost

        // Acumular combustible y neto (estado en memoria)
        fuelCost += gasCost
        netTotal += netGain

        // Guardar la nueva carrera
        val nueva = CarreraEntity(
            fecha = System.currentTimeMillis(),
            bolsas = bolsas,
            kilometros = km,
            monto = monto
        )
        repo.add(nueva) // si tu repo emite changes, Home y Calendar se refrescan

        // Recargar lista y totales del día
        loadDelDia()
    }

    // =========================
    // ======= EDICIÓN
    // =========================

    /** Helper: calcular monto con la tarifa actual (base + bolsas + km). */
    private fun calcMonto(bolsas: Int, km: Double): Int {
        return max(0, baseTarifa + max(0, bolsas) * bolsaTarifa + (max(0.0, km) * kmTarifa).toInt())
    }

    /**
     * Abre el diálogo de edición con datos precargados.
     * El campo "Monto" se muestra CALCULADO (read-only en UI).
     */
    fun startEdit(carrera: CarreraEntity) {
        editingCarrera = carrera
        editBolsas = carrera.bolsas.toString()
        editKm = carrera.kilometros.toString()
        // Mostrar monto calculado con la tarifa actual (no el guardado)
        editMonto = calcMonto(carrera.bolsas, carrera.kilometros).toString()
        editError = null
        showEditDialog = true
    }

    /** Cierra el diálogo y limpia estado. */
    fun cancelEdit() {
        showEditDialog = false
        editingCarrera = null
        editBolsas = ""
        editKm = ""
        editMonto = ""
        editError = null
    }

    /**
     * Guarda los cambios de la carrera editada.
     * Recalcula SIEMPRE el monto con la tarifa actual (ignora lo tipeado en "Monto").
     * Intenta @Update completo; si devuelve 0 filas, hace fallback a updateCampos(id,...).
     * Luego recarga el día para que Home se refresque; Calendar se refrescará por changes o por navegación.
     */
    fun saveEdit() = viewModelScope.launch {
        val original = editingCarrera ?: return@launch

        // Aseguramos config fresca por si cambió desde Ajustes
        refreshConfig()

        // Validaciones
        val bolsasInt = editBolsas.toIntOrNull()
        val kmDouble = editKm.replace(",", ".").toDoubleOrNull()

        when {
            bolsasInt == null || bolsasInt < 0 -> {
                editError = "Bolsas inválidas"; return@launch
            }
            kmDouble == null || kmDouble < 0.0 -> {
                editError = "Kilómetros inválidos"; return@launch
            }
        }

        // Recalcular MONTO con la tarifa actual (desde cache)
        val montoCalc = calcMonto(bolsasInt, kmDouble)

        // Construir objeto actualizado (mantiene id y fecha)
        val actualizado = original.copy(
            bolsas = bolsasInt,
            kilometros = kmDouble,
            monto = montoCalc
        )

        // Persistir (@Update devuelve Int si el Dao está correcto)
        val rows = repo.update(actualizado)
        if (rows == 0) {
            val id = original.id ?: error("El id de la carrera no puede ser nulo para editar.")
            // Orden/tipos correctos: (id, bolsas:Int, km:Double, monto:Int)
            repo.updateCampos(id, bolsasInt, kmDouble, montoCalc)
        }

        // Recargar lista + totales del día (recalcula fuelCost/netTotal)
        loadDelDia()

        // Cerrar diálogo
        cancelEdit()
    }

    // Setters con recálculo en vivo del monto (para mostrar)
    fun onEditBolsasChange(value: String) {
        editBolsas = value
        val b = value.toIntOrNull()
        val k = editKm.replace(",", ".").toDoubleOrNull()
        if (b != null && b >= 0 && k != null && k >= 0.0) {
            editMonto = calcMonto(b, k).toString()
        }
    }

    fun onEditKmChange(value: String) {
        editKm = value
        val b = editBolsas.toIntOrNull()
        val k = value.replace(",", ".").toDoubleOrNull()
        if (b != null && b >= 0 && k != null && k >= 0.0) {
            editMonto = calcMonto(b, k).toString()
        }
    }

    // Este setter no impacta el guardado (monto se recalcula siempre en saveEdit)
    fun onEditMontoChange(value: String) { editMonto = value }
}
