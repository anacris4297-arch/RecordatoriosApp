
package com.example.recordatoriosapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recordatoriosapp.Recordatorio
import com.example.recordatoriosapp.EstadoRecordatorio

// Muestra, edita y permite eliminar un recordatorio
@Composable
fun DetalleScreen(
    recordatorio: Recordatorio?,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    onGuardarCambios: ((Recordatorio) -> Unit)? = null,
    onEliminar: ((Int) -> Unit)? = null,
    mensajeError: String = ""
) {
    var editando by remember(recordatorio?.id) {
        mutableStateOf(false)
    }

    var titulo by remember(recordatorio?.id) {
        mutableStateOf(recordatorio?.titulo.orEmpty())
    }

    var descripcion by remember(recordatorio?.id) {
        mutableStateOf(recordatorio?.descripcion.orEmpty())
    }

    var estado by remember(recordatorio?.id) {
        mutableStateOf(
            recordatorio?.estado ?: EstadoRecordatorio.Pendiente
        )
    }

    var confirmarEliminacion by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Detalle del recordatorio",
            style = MaterialTheme.typography.headlineSmall
        )

        if (recordatorio == null) {
            Text("No se encontró el recordatorio")
        } else if (editando) {

            // Campos para modificar el recordatorio
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Completado")

                Spacer(Modifier.width(16.dp))

                Switch(
                    checked = estado ==
                            EstadoRecordatorio.Completado,
                    onCheckedChange = { marcado ->
                        estado = if (marcado) {
                            EstadoRecordatorio.Completado
                        } else {
                            EstadoRecordatorio.Pendiente
                        }
                    }
                )
            }

            Button(
                enabled = titulo.trim().length >= 4 &&
                        descripcion.length <= 200,
                onClick = {
                    onGuardarCambios?.invoke(
                        recordatorio.copy(
                            titulo = titulo.trim(),
                            descripcion = descripcion.trim(),
                            estado = estado
                        )
                    )
                }
            ) {
                Text("Guardar cambios")
            }

            OutlinedButton(
                onClick = { editando = false }
            ) {
                Text("Cancelar edición")
            }

        } else {

            Text("Título: ${recordatorio.titulo}")
            Text("Descripción: ${recordatorio.descripcion}")
            Text("Categoría: ${recordatorio.categoria.etiqueta}")
            Text("Prioridad: ${recordatorio.prioridad.etiqueta}")
            Text("Estado: ${recordatorio.estado.etiqueta}")

            if (onGuardarCambios != null) {
                Button(
                    onClick = { editando = true }
                ) {
                    Text("Editar")
                }
            }

            if (onEliminar != null) {
                OutlinedButton(
                    onClick = {
                        confirmarEliminacion = true
                    }
                ) {
                    Text("Eliminar")
                }
            }
        }

        if (mensajeError.isNotEmpty()) {
            Text(
                mensajeError,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(onClick = onVolver) {
            Text("Volver al listado")
        }
    }

    // Solicita confirmacion antes de eliminar
    if (confirmarEliminacion && recordatorio != null) {
        AlertDialog(
            onDismissRequest = {
                confirmarEliminacion = false
            },
            title = { Text("Eliminar recordatorio") },
            text = {
                Text("¿Querés eliminar este recordatorio?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarEliminacion = false
                        onEliminar?.invoke(recordatorio.id)
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmarEliminacion = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
