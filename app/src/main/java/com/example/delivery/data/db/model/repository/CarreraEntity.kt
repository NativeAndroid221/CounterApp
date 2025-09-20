package com.example.delivery.data.db.model.repository

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carreras")
data class CarreraEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "fecha")
    val fecha: Long,

    @ColumnInfo(name = "bolsas")
    val bolsas: Int,

    @ColumnInfo(name = "kilometros")
    val kilometros: Double,

    @ColumnInfo(name = "monto")
    val monto: Int
)