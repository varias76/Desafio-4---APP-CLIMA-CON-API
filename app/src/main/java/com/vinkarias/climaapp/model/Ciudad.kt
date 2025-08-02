package com.vinkarias.climaapp.model


// Clase de datos simple para representar una ciudad que el usuario podría buscar/guardar.
data class ciudad(
    val name: String,
    val country: String,
    val lat: Double,
    val lon: Double
)
