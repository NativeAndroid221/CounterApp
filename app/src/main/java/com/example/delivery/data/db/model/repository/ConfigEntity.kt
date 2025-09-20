package com.example.delivery.data.db.model.repository

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "configuracion")
data class ConfigEntity(
    @PrimaryKey
    @ColumnInfo(name = "clave")
    val clave: String,          // ej. "base", "bolsa", "km"

    @ColumnInfo(name = "valor")
    val valor: Int              // ej. 3700, 40, 112
)