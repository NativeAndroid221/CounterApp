package com.example.delivery.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.delivery.data.db.model.repository.ConfigRepository
import kotlinx.coroutines.launch

class ConfigViewModel(private val repo: ConfigRepository): ViewModel() {
    var config by mutableStateOf<Map<String,Int>>(emptyMap())
        private set

    init { load() }

    fun load() = viewModelScope.launch { config = repo.getAll() }

    fun update(key: String, value: Int) = viewModelScope.launch {
        repo.update(key, value)
        load()
    }
}