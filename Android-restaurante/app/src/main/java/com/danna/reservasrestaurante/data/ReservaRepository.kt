package com.danna.reservasrestaurante.data

import com.danna.reservasrestaurante.model.Reserva
import com.danna.reservasrestaurante.network.RetrofitClient

class ReservaRepository {

    private val api = RetrofitClient.api

    suspend fun obtenerReservas(): List<Reserva> = api.obtenerReservas()

    suspend fun obtenerReserva(id: Int): Reserva = api.obtenerReserva(id)

    suspend fun crearReserva(reserva: Reserva) = api.crearReserva(reserva)

    suspend fun actualizarReserva(id: Int, reserva: Reserva) = api.actualizarReserva(id, reserva)

    suspend fun eliminarReserva(id: Int) = api.eliminarReserva(id)
}
