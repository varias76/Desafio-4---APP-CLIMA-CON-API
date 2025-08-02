package com.vinkarias.climaapp.model



import com.google.gson.annotations.SerializedName

// Modelo principal para la respuesta del pronóstico [cite: 54]
data class PronosticoResponse(
    val cod: String,
    val message: Int,
    val cnt: Int,
    val list: List<ForecastItem>, // Lista de ítems de pronóstico ]
val city: ForecastCity // Información de la ciudad [cite: 54]
)

// Cada ítem de pronóstico (para cada 3 horas) [cite: 54]
data class ForecastItem(
    val dt: Long, // Fecha y hora del pronóstico en segundos Unix
val main: Main, // Reutilizamos la clase Main de ClimaResponse
val weather: List<Weather>, // Reutilizamos la clase Weather de ClimaResponse
val clouds: Clouds, // Reutilizamos la clase Clouds de ClimaResponse
val wind: Wind, // Reutilizamos la clase Wind de ClimaResponse
val visibility: Int,
val pop: Double, // Probability of precipitation
val sys: ForecastSys,
@SerializedName("dt_txt") val dtTxt: String // Fecha y hora en formato texto
)

// Información del sistema para el pronóstico (diferente a Sys de ClimaResponse)
data class ForecastSys(
    val pod: String // Part of day ('d' for day, 'n' for night)
)

// Información de la ciudad para el pronóstico
data class ForecastCity(
    val id: Long,
    val name: String,
    val coord: Coord, // Reutilizamos la clase Coord
val country: String,
val population: Long,
val timezone: Long,
val sunrise: Long,
val sunset: Long
)