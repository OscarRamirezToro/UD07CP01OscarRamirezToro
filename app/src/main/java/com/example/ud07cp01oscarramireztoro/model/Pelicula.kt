package com.example.ud07cp01oscarramireztoro.model

import java.io.Serializable

data class Pelicula(
    val id: Int,
    var titulo: String,
    val descripcion: String,
    val imagen: Int,
    val duracion: Int,
    val anho: Int,
    val nacionalidad: String
) : Serializable
