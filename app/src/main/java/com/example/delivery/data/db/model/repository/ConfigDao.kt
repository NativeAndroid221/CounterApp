package com.example.delivery.data.db.model.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ConfigDao {
    @Query("SELECT * FROM configuracion")
    suspend fun getAll(): List<ConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: ConfigEntity)

    @Query("SELECT valor FROM configuracion WHERE clave = :clave")
    suspend fun getValue(clave: String): Int?
}