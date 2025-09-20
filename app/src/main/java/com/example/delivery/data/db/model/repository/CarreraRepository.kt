package com.example.delivery.data.db.model.repository

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.time.LocalDate
import java.time.ZoneId

class CarreraRepository(private val dao: CarreraDao) {

    // 🔔 NUEVO: flujo de cambios para notificar a los ViewModels (Home/Calendar)
    private val _changes = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val changes = _changes.asSharedFlow()

    suspend fun getCarrerasDelDia(): List<CarreraEntity> {
        val zone = ZoneId.systemDefault()
        val hoyInicio = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val hoyFin = LocalDate.now().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        return dao.getCarrerasBetween(hoyInicio, hoyFin)
    }

    suspend fun getTotalDelDia(): Int {
        val zone = ZoneId.systemDefault()
        val hoyInicio = LocalDate.now().atStartOfDay(zone).toInstant().toEpochMilli()
        val hoyFin = LocalDate.now().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1
        return dao.getTotalBetween(hoyInicio, hoyFin) ?: 0
    }

    suspend fun add(c: CarreraEntity) {
        dao.insert(c)
        _changes.tryEmit(Unit) // 🔔 Notificar que hubo cambio en DB
    }

    /** Devuelve el total de CLP en inicio..fin, o 0 si no hay carreras */
    suspend fun getTotalBetween(inicio: Long, fin: Long): Int {
        return dao.getTotalBetween(inicio, fin) ?: 0
    }

    suspend fun getCarrerasBetween(inicio: Long, fin: Long): List<CarreraEntity> =
        dao.getCarrerasBetween(inicio, fin)

    suspend fun getById(id: Long): CarreraEntity? = dao.getById(id)

    // ⬇️ IMPORTANTE: que el Dao @Update devuelva Int (filas afectadas)
    suspend fun update(carrera: CarreraEntity): Int {
        val rows = dao.update(carrera)
        if (rows > 0) _changes.tryEmit(Unit) // 🔔 avisar a los VMs para refrescar
        return rows
    }

    /**
     * ⬇️ FIRMA CORRECTA para update parcial:
     * Orden y tipos: (id, bolsas:Int, km:Double, monto:Int)
     * Esto debe coincidir exactamente con el Dao.
     */
    suspend fun updateCampos(id: Long, bolsas: Int, km: Double, monto: Int): Int {
        val rows = dao.updateCampos(id, km, bolsas, monto)
        if (rows > 0) _changes.tryEmit(Unit) // 🔔 avisar
        return rows
    }
}
