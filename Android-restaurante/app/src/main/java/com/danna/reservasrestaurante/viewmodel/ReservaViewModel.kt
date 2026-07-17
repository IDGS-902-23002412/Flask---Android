package com.danna.reservasrestaurante.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.danna.reservasrestaurante.data.ReservaRepository
import com.danna.reservasrestaurante.model.Reserva
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed class EstadoUi {
    object Inactivo : EstadoUi()
    object Cargando : EstadoUi()
    object Exito : EstadoUi()
    data class Error(val mensaje: String) : EstadoUi()
}

class ReservaViewModel : ViewModel() {

    private val repositorio = ReservaRepository()

    var reservas by mutableStateOf<List<Reserva>>(emptyList())
        private set

    var estado by mutableStateOf<EstadoUi>(EstadoUi.Inactivo)
        private set

    fun cargarReservas() {
        viewModelScope.launch {
            estado = EstadoUi.Cargando
            try {
                reservas = repositorio.obtenerReservas()
                estado = EstadoUi.Exito
            } catch (e: IOException) {
                estado = EstadoUi.Error("No hay conexión a Internet o el servidor no responde")
            } catch (e: HttpException) {
                estado = EstadoUi.Error("Error del servidor (${e.code()})")
            } catch (e: Exception) {
                estado = EstadoUi.Error("Ocurrió un error al leer los datos")
            }
        }
    }

    fun crearReserva(reserva: Reserva, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            estado = EstadoUi.Cargando
            try {
                val respuesta = repositorio.crearReserva(reserva)
                if (respuesta.isSuccessful) {
                    cargarReservas()
                    alTerminar(true)
                } else {
                    estado = EstadoUi.Error("No se pudo guardar la reservación")
                    alTerminar(false)
                }
            } catch (e: IOException) {
                estado = EstadoUi.Error("No hay conexión con el servidor")
                alTerminar(false)
            } catch (e: Exception) {
                estado = EstadoUi.Error("Ocurrió un error al guardar")
                alTerminar(false)
            }
        }
    }

    fun actualizarReserva(id: Int, reserva: Reserva, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            estado = EstadoUi.Cargando
            try {
                val respuesta = repositorio.actualizarReserva(id, reserva)
                if (respuesta.isSuccessful) {
                    cargarReservas()
                    alTerminar(true)
                } else {
                    estado = EstadoUi.Error("No se pudo actualizar la reservación")
                    alTerminar(false)
                }
            } catch (e: IOException) {
                estado = EstadoUi.Error("No hay conexión con el servidor")
                alTerminar(false)
            } catch (e: Exception) {
                estado = EstadoUi.Error("Ocurrió un error al actualizar")
                alTerminar(false)
            }
        }
    }

    fun eliminarReserva(id: Int) {
        viewModelScope.launch {
            try {
                repositorio.eliminarReserva(id)
                cargarReservas()
            } catch (e: Exception) {
                estado = EstadoUi.Error("No se pudo eliminar la reservación")
            }
        }
    }

    suspend fun obtenerReservaPorId(id: Int): Reserva? {
        return try {
            repositorio.obtenerReserva(id)
        } catch (e: Exception) {
            null
        }
    }
}
