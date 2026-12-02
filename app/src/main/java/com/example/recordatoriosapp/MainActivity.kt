
package com.example.recordatoriosapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.recordatoriosapp.screens.*
import com.example.recordatoriosapp.ui.theme.RecordatoriosAppTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializa la base de datos Room
        RepositorioRoom.iniciar(applicationContext)

        setContent {
            val preferenciasViewModel: PreferenciasViewModel =
                viewModel()

            val preferencias by preferenciasViewModel
                .preferencias.collectAsStateWithLifecycle()


            RecordatoriosAppTheme(
                darkTheme = preferencias.temaOscuro
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AplicacionRecordatorios(
                        preferencias = preferencias,
                        preferenciasViewModel = preferenciasViewModel
                    )
                }
            }

        }
    }
}

// Controla la navegacion entre las pantallas
@Composable
fun AplicacionRecordatorios(
    preferencias: PreferenciasApp,
    preferenciasViewModel: PreferenciasViewModel,
    formularioViewModel: FormularioViewModel = viewModel(),
    listadoViewModel: ListadoViewModel = viewModel()
) {
    val navController = rememberNavController()

    val estado by formularioViewModel.uiState
        .collectAsStateWithLifecycle()

    val estadoListado by listadoViewModel.uiState
        .collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "listado",
        modifier = Modifier.fillMaxSize()
    ) {

        // Pantalla principal de recordatorios
        composable("listado") {


            val scope = rememberCoroutineScope()

            var sincronizando by remember {
                mutableStateOf(false)
            }

            var mensajeSincronizacion by remember {
                mutableStateOf("")
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {

                // Boton para abrir las preferencias
                Button(
                    onClick = {
                        navController.navigate("preferencias")
                    },
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text("Preferencias")
                }

// Boton para sincronizar con el servicio remoto
                Button(
                    onClick = {
                        scope.launch {
                            sincronizando = true
                            mensajeSincronizacion = "Sincronizando..."

                            try {
                                val enviados =
                                    RepositorioRoom.sincronizarPendientes()

                                mensajeSincronizacion =
                                    if (enviados > 0) {
                                        "$enviados envio(s) aceptado(s) por el servicio de prueba"
                                    } else {
                                        "Ningun envio confirmado. Puede no haber pendientes o existir un error de conexion."
                                    }

                            } catch (e: Exception) {
                                mensajeSincronizacion =
                                    "No se pudo sincronizar. Los datos locales se conservan."
                            } finally {
                                sincronizando = false
                            }
                        }
                    },
                    enabled = !sincronizando,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        if (sincronizando) "Sincronizando..."
                        else "Sincronizar"
                    )
                }

// Muestra el resultado de la sincronizacion
                if (mensajeSincronizacion.isNotEmpty()) {
                    Text(
                        text = mensajeSincronizacion,
                        modifier = Modifier.padding(12.dp)
                    )
                }


                Box(modifier = Modifier.weight(1f)) {

                    when (val pantalla = estadoListado) {

                        is ListadoUiState.ConDatos -> {

                            // Aplica el filtro de completados
                            val filtrados = pantalla.recordatorios
                                .filter { recordatorio ->
                                    preferencias.mostrarCompletados ||
                                            recordatorio.estado !=
                                            EstadoRecordatorio.Completado
                                }

                            // Aplica el orden seleccionado
                            val ordenados = when (
                                preferencias.ordenamiento
                            ) {
                                "PRIORIDAD" -> filtrados.sortedWith(
                                    compareBy<Recordatorio> {
                                        when (it.prioridad) {
                                            Prioridad.Alta -> 0
                                            Prioridad.Media -> 1
                                            Prioridad.Baja -> 2
                                        }
                                    }.thenBy { it.fechaVencimiento }
                                )

                                "TITULO" -> filtrados.sortedBy {
                                    it.titulo.lowercase()
                                }

                                else -> filtrados.sortedBy {
                                    it.fechaVencimiento
                                }
                            }

                            if (ordenados.isEmpty()) {
                                EstadoListadoScreen(
                                    estado = ListadoUiState.Vacio,
                                    onReintentar = {
                                        listadoViewModel.reintentar()
                                    },
                                    onCrear = {
                                        navController.navigate("crear")
                                    }
                                )
                            } else {
                                ListadoScreen(
                                    recordatorios = ordenados,
                                    onCrearRecordatorio = {
                                        navController.navigate("crear")
                                    },
                                    onRecordatorioClick = { id ->
                                        navController.navigate(
                                            "detalle/$id"
                                        )
                                    }
                                )
                            }
                        }

                        else -> {
                            EstadoListadoScreen(
                                estado = pantalla,
                                onReintentar = {
                                    listadoViewModel.reintentar()
                                },
                                onCrear = {
                                    navController.navigate("crear")
                                }
                            )
                        }
                    }
                }
            }
        }


        // Pantalla de detalle: editar y eliminar
        composable("detalle/{id}") { entrada ->

            val scope = rememberCoroutineScope()

            val id = entrada.arguments
                ?.getString("id")
                ?.toIntOrNull()

            var mensajeError by remember(id) {
                mutableStateOf("")
            }

            val recordatorio = id?.let {
                RepositorioRoom.buscarPorId(it)
            }

            DetalleScreen(
                recordatorio = recordatorio,

                onVolver = {
                    navController.popBackStack()
                },

                // Guarda las modificaciones en Room
                onGuardarCambios = { actualizado ->
                    scope.launch {
                        try {
                            RepositorioRoom.actualizar(actualizado)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            mensajeError =
                                "No se pudieron guardar los cambios"
                        }
                    }
                },

                // Marca el recordatorio como eliminado
                onEliminar = { idEliminar ->
                    scope.launch {
                        try {
                            RepositorioRoom.eliminar(idEliminar)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            mensajeError =
                                "No se pudo eliminar el recordatorio"
                        }
                    }
                },

                mensajeError = mensajeError
            )
        }


        // Pantalla de creacion
        composable("crear") {

            LaunchedEffect(estado.guardadoExitoso) {
                if (estado.guardadoExitoso) {
                    formularioViewModel.reiniciarFormulario()
                    navController.popBackStack()
                }
            }

            Scaffold { innerPadding ->

                CrearRecordatorioScreen(
                    titulo = estado.titulo,
                    descripcion = estado.descripcion,
                    categoria = estado.categoria,
                    prioridad = estado.prioridad,

                    onTituloChange =
                        formularioViewModel::onTituloChange,

                    onDescripcionChange =
                        formularioViewModel::onDescripcionChange,

                    onCategoriaChange =
                        formularioViewModel::onCategoriaChange,

                    onPrioridadChange =
                        formularioViewModel::onPrioridadChange,

                    puedeGuardar = estado.puedeGuardar,
                    guardando = estado.guardando,

                    onGuardar = {
                        formularioViewModel.guardar()
                    },

                    onCancelar = {
                        formularioViewModel.reiniciarFormulario()
                        navController.popBackStack()
                    },

                    errorTitulo = estado.errorTitulo,
                    errorDescripcion = estado.errorDescripcion,
                    errorCategoria = estado.errorCategoria,
                    errorPrioridad = estado.errorPrioridad,

                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        // Nueva pantalla de preferencias DataStore
        composable("preferencias") {

            PreferenciasScreen(
                preferencias = preferencias,

                onTemaOscuroChange =
                    preferenciasViewModel::cambiarTemaOscuro,

                onMostrarCompletadosChange =
                    preferenciasViewModel::cambiarMostrarCompletados,

                onOrdenamientoChange =
                    preferenciasViewModel::cambiarOrdenamiento,

                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
