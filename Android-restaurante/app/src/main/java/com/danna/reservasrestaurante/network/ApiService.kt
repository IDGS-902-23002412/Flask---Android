package com.danna.reservasrestaurante.network

import com.danna.reservasrestaurante.model.Reserva
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @GET("reservaciones")
    suspend fun obtenerReservas(): List<Reserva>

    @GET("reservaciones/{id}")
    suspend fun obtenerReserva(@Path("id") id: Int): Reserva

    @POST("reservaciones")
    suspend fun crearReserva(@Body reserva: Reserva): Response<Map<String, Any>>

    @PUT("reservaciones/{id}")
    suspend fun actualizarReserva(@Path("id") id: Int, @Body reserva: Reserva): Response<Map<String, Any>>

    @DELETE("reservaciones/{id}")
    suspend fun eliminarReserva(@Path("id") id: Int): Response<Map<String, Any>>
}
