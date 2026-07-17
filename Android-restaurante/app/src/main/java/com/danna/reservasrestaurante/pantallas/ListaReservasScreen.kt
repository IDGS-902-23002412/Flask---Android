package com.danna.reservasrestaurante.pantallas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.TableRestaurant
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.danna.reservasrestaurante.model.Reserva
import com.danna.reservasrestaurante.ui.theme.*
import com.danna.reservasrestaurante.viewmodel.EstadoUi
import com.danna.reservasrestaurante.viewmodel.ReservaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaReservasScreen(
    viewModel: ReservaViewModel,
    alAgregar: () -> Unit,
    alEditar: (Int) -> Unit
) {
    LaunchedEffect(Unit) { viewModel.cargarReservas() }

    var reservaAEliminar by remember { mutableStateOf<Reserva?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Reservaciones", style = MaterialTheme.typography.titleLarge)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Fondo,
                    titleContentColor = TextoPrincipal
                )
            )
        },
        containerColor = Fondo,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = alAgregar,
                containerColor = Primario,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva reservación") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val estadoActual = viewModel.estado) {
                is EstadoUi.Cargando -> {
                    CircularProgressIndicator(
                        color = Primario,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is EstadoUi.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.CloudOff,
                            contentDescription = null,
                            tint = TextoSecundario,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            estadoActual.mensaje,
                            color = TextoSecundario,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { viewModel.cargarReservas() },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Primario)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                else -> {
                    if (viewModel.reservas.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center).padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.EventBusy,
                                contentDescription = null,
                                tint = Divisor,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Aún no hay reservaciones",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Toca \"Nueva reservación\" para agregar la primera",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextoSecundario
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(viewModel.reservas) { reserva ->
                                TarjetaReserva(
                                    reserva = reserva,
                                    alEditar = { alEditar(reserva.id) },
                                    alEliminar = { reservaAEliminar = reserva }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (reservaAEliminar != null) {
        val reserva = reservaAEliminar!!
        AlertDialog(
            onDismissRequest = { reservaAEliminar = null },
            title = { Text("Eliminar reservación") },
            text = { Text("¿Seguro que deseas eliminar la reservación de ${reserva.cliente}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarReserva(reserva.id)
                    reservaAEliminar = null
                }) {
                    Text("Eliminar", color = ColorError)
                }
            },
            dismissButton = {
                TextButton(onClick = { reservaAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun TarjetaReserva(
    reserva: Reserva,
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    Card(
        onClick = alEditar,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        border = BorderStroke(1.dp, Divisor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    reserva.cliente,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = alEliminar) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Eliminar reservación",
                        tint = TextoSecundario
                    )
                }
            }

            Text(
                "${reserva.fecha} · ${reserva.hora.take(5)} h",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = Divisor)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InsigniaDato(icono = Icons.Default.Groups, texto = "${reserva.personas}")
                if (reserva.mesa != null) {
                    InsigniaDato(icono = Icons.Default.TableRestaurant, texto = "Mesa ${reserva.mesa}")
                }
            }

            if (!reserva.notas.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    reserva.notas,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun InsigniaDato(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(icono, contentDescription = null, tint = Acento, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.labelMedium, color = TextoPrincipal)
    }
}