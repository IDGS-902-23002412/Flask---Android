package com.danna.reservasrestaurante.pantallas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.danna.reservasrestaurante.model.Reserva
import com.danna.reservasrestaurante.ui.theme.*
import com.danna.reservasrestaurante.viewmodel.EstadoUi
import com.danna.reservasrestaurante.viewmodel.ReservaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditarReservaScreen(
    reservaId: Int,
    viewModel: ReservaViewModel,
    alTerminar: () -> Unit
) {
    var cargado by remember { mutableStateOf(false) }
    var cliente by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var hora by remember { mutableStateOf("") }
    var personas by remember { mutableStateOf("") }
    var mesa by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    var errorCliente by remember { mutableStateOf<String?>(null) }
    var errorTelefono by remember { mutableStateOf<String?>(null) }
    var errorFecha by remember { mutableStateOf<String?>(null) }
    var errorHora by remember { mutableStateOf<String?>(null) }
    var errorPersonas by remember { mutableStateOf<String?>(null) }
    var errorMesa by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(reservaId) {
        viewModel.obtenerReservaPorId(reservaId)?.let { reserva ->
            cliente = reserva.cliente
            telefono = reserva.telefono
            fecha = reserva.fecha
            hora = reserva.hora.take(5)
            personas = reserva.personas.toString()
            mesa = reserva.mesa?.toString() ?: ""
            notas = reserva.notas ?: ""
        }
        cargado = true
    }

    val camposCampo = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Primario,
        focusedLabelColor = Primario,
        cursorColor = Primario
    )

    fun validarCampos(): Boolean {
        var esValido = true
        errorCliente = if (cliente.trim().length < 3) { esValido = false; "El nombre debe tener al menos 3 letras" } else null
        errorTelefono = if (telefono.trim().length != 10 || !telefono.all { it.isDigit() }) { esValido = false; "Ingresa un teléfono válido a 10 dígitos" } else null
        errorFecha = if (fecha.trim().isEmpty()) { esValido = false; "La fecha es obligatoria" } else null
        errorHora = if (hora.trim().isEmpty()) { esValido = false; "La hora es obligatoria" } else null
        errorPersonas = if (personas.toIntOrNull() == null || personas.toInt() <= 0) { esValido = false; "Ingresa un número de personas válido" } else null
        errorMesa = if (mesa.isNotBlank() && mesa.toIntOrNull() == null) { esValido = false; "La mesa debe ser un número" } else null
        return esValido
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar reservación", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Fondo, titleContentColor = TextoPrincipal)
            )
        },
        containerColor = Fondo
    ) { padding ->
        if (!cargado) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                CircularProgressIndicator(color = Primario, modifier = Modifier.align(Alignment.Center))
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 20.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Datos del cliente", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = cliente, onValueChange = { cliente = it },
                    label = { Text("Nombre del cliente") },
                    isError = errorCliente != null,
                    supportingText = { errorCliente?.let { Text(it) } },
                    shape = RoundedCornerShape(12.dp), colors = camposCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = telefono, onValueChange = { telefono = it },
                    label = { Text("Teléfono") },
                    isError = errorTelefono != null,
                    supportingText = { errorTelefono?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp), colors = camposCampo,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))
                Text("Detalles de la reserva", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = fecha, onValueChange = { fecha = it },
                        label = { Text("Fecha") }, placeholder = { Text("AAAA-MM-DD") },
                        isError = errorFecha != null,
                        supportingText = { errorFecha?.let { Text(it) } },
                        shape = RoundedCornerShape(12.dp), colors = camposCampo,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hora, onValueChange = { hora = it },
                        label = { Text("Hora") }, placeholder = { Text("HH:MM") },
                        isError = errorHora != null,
                        supportingText = { errorHora?.let { Text(it) } },
                        shape = RoundedCornerShape(12.dp), colors = camposCampo,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = personas, onValueChange = { personas = it },
                        label = { Text("Personas") },
                        isError = errorPersonas != null,
                        supportingText = { errorPersonas?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp), colors = camposCampo,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mesa, onValueChange = { mesa = it },
                        label = { Text("Mesa (opcional)") },
                        isError = errorMesa != null,
                        supportingText = { errorMesa?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp), colors = camposCampo,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notas, onValueChange = { notas = it },
                    label = { Text("Notas (opcional)") },
                    shape = RoundedCornerShape(12.dp), colors = camposCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                if (viewModel.estado is EstadoUi.Error) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF6E6E3), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ColorError)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            (viewModel.estado as EstadoUi.Error).mensaje,
                            color = ColorError,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Button(
                    onClick = {
                        if (validarCampos()) {
                            val reservaActualizada = Reserva(
                                id = reservaId,
                                cliente = cliente.trim(),
                                telefono = telefono.trim(),
                                fecha = fecha.trim(),
                                hora = hora.trim(),
                                personas = personas.toInt(),
                                mesa = mesa.trim().toIntOrNull(),
                                notas = notas.trim().ifEmpty { null }
                            )
                            viewModel.actualizarReserva(reservaId, reservaActualizada) { exito -> if (exito) alTerminar() }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primario, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Guardar cambios", fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}