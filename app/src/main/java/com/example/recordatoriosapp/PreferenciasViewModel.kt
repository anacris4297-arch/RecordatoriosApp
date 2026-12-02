
package com.example.recordatoriosapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Conecta las preferencias guardadas con las pantallas
class PreferenciasViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repositorio = PreferenciasRepository(
        application.applicationContext
    )

    // Observa las preferencias almacenadas
    val preferencias = repositorio.preferencias.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PreferenciasApp()
    )

    // Cambia y guarda el tema visual
    fun cambiarTemaOscuro(activado: Boolean) {
        viewModelScope.launch {
            repositorio.cambiarTemaOscuro(activado)
        }
    }

    // Guarda la visibilidad de tareas completadas
    fun cambiarMostrarCompletados(mostrar: Boolean) {
        viewModelScope.launch {
            repositorio.cambiarMostrarCompletados(mostrar)
        }
    }

    // Guarda el orden seleccionado
    fun cambiarOrdenamiento(orden: String) {
        viewModelScope.launch {
            repositorio.cambiarOrdenamiento(orden)
        }
    }
}


