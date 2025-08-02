package com.vinkarias.climaapp.model


import com.google.gson.annotations.SerializedName
// Este es el modelo principal para la respuesta del clima actual
data class ClimaResponse(
    val coord: Coord,
    val weather: List<Weather>,
    val main: Main,
    val wind: Wind,
    val clouds: Clouds,
    val sys: Sys,
    val timezone: Long,
    val id: Long,
    val name: String, // Nombre de la ciudad
val cod: Int,
val dt: Long // Fecha y hora de la lectura, en segundos Unix
)

// Clases anidadas para partes específicas de la respuesta JSON
data class Coord(
    val lon: Double,
    val lat: Double
)

data class Weather(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class Main(
    val temp: Double,
    @SerializedName("feels_like") val feelsLike: Double, // Mapea 'feels_like' de JSON a 'feelsLike' en Kotlin
@SerializedName("temp_min") val tempMin: Double,     // Mapea 'temp_min' de JSON a 'tempMin' en Kotlin
@SerializedName("temp_max") val tempMax: Double,     // Mapea 'temp_max' de JSON a 'tempMax' en Kotlin
val pressure: Int,
val humidity: Int
)

data class Wind(
    val speed: Double,
    val deg: Int
)

data class Clouds(
    val all: Int // Porcentaje de nubosidad
)

data class Sys(
    val type: Int?, // Puede ser nulo en la respuesta de la API
val id: Long?,  // Puede ser nulo en la respuesta de la API
val country: String,
val sunrise: Long, // Unix timestamp del amanecer
val sunset: Long   // Unix timestamp del atardecer
)