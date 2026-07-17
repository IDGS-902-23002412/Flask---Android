package com.danna.reservasrestaurante.model

data class Reserva(
    val id: Int = 0,
    val cliente: String,
    val telefono: String,
    val fecha: String,
    val hora: String,
    val personas: Int,
    val mesa: Int? = null,
    val notas: String? = null
)
