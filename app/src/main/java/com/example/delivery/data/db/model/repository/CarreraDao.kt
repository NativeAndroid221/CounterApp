package com.example.delivery.data.db.model.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface CarreraDao {

    @Query("SELECT * FROM carreras WHERE fecha BETWEEN :inicio AND :fin ORDER BY fecha DESC")
    suspend fun getCarrerasBetween(inicio: Long, fin: Long): List<CarreraEntity>

    @Insert
    suspend fun insert(carrera: CarreraEntity)

    @Query("SELECT * FROM carreras WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CarreraEntity?

    // @Update debe devolver Int (filas afectadas)
    @Update
    suspend fun update(carrera: CarreraEntity): Int

    // ✅ CORREGIDO: tipos y orden coherentes con la tabla
    @Query(
        "UPDATE carreras " +
                "SET kilometros = :km, bolsas = :bolsas, monto = :monto " +
                "WHERE id = :id"
    )
    suspend fun updateCampos(
        id: Long,
        km: Double,     // <- Double
        bolsas: Int,    // <- Int
        monto: Int      // <- Int
    ): Int

    @Query("SELECT SUM(monto) FROM carreras WHERE fecha BETWEEN :inicio AND :fin")
    suspend fun getTotalBetween(inicio: Long, fin: Long): Int?
}
