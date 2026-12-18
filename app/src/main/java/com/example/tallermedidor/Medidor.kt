package com.example.tallermedidor

data class Medidor(
    val id: Long = 0,
    val codigo: String,
    val numero: String,
    val barrio: String,
    val latitud: Double,
    val longitud: Double,
    val fecha: String
)
