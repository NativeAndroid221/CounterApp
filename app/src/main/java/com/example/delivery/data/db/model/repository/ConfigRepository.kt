package com.example.delivery.data.db.model.repository

class ConfigRepository(private val dao: ConfigDao) {
    suspend fun getAll(): Map<String,Int> =
        dao.getAll().associate { it.clave to it.valor }

    suspend fun update(key: String, value: Int) =
        dao.upsert(ConfigEntity(key, value))

    suspend fun getValue(key: String, default: Int): Int =
        dao.getValue(key) ?: default
}