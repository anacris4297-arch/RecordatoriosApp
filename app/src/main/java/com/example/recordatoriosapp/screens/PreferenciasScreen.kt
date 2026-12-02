
package com.example.recordatoriosapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recordatoriosapp.PreferenciasApp

// Pantalla para modificar las preferencias de DataStore
@Composable
fun PreferenciasScreen(
    preferencias: PreferenciasApp,
    onTemaOscuroChange: (Boolean) -> Unit,
    onMostrarCompletadosChange: (Boolean) -> Unit,
    onOrdenamientoChange: (String) -> Unit,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text(
            text = "Preferencias",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Primera preferencia: tema visual
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {
            Text("Tema oscuro")

            Switch(
                checked = preferencias.temaOscuro,
                onCheckedChange = onTemaOscuroChange
            )
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(16.dp))

        // Segunda preferencia: tareas completadas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {
            Text("Mostrar completados")

            Switch(
                checked = preferencias.mostrarCompletados,
                onCheckedChange = onMostrarCompletadosChange
            )
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // Tercera preferencia: ordenamiento
        Text(
            text = "Ordenar recordatorios por:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        listOf(
            "FECHA" to "Fecha",
            "PRIORIDAD" to "Prioridad",
            "TITULO" to "Titulo"
        ).forEach { (valor, etiqueta) ->

            OutlinedButton(
                onClick = {
                    onOrdenamientoChange(valor)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (
                        preferencias.ordenamiento == valor
                    ) {
                        "✓ $etiqueta"
                    } else {
                        etiqueta
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Regresa a la pantalla anterior
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}


