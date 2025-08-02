package com.vinkarias.climaapp.api



import com.vinkarias.climaapp.model.ClimaResponse
import com.vinkarias.climaapp.model.PronosticoResponse
import com.vinkarias.climaapp.model.ciudad
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interfaz de servicio para las peticiones a la API de OpenWeatherMap.
 * Retrofit creará una implementación de esta interfaz en tiempo de ejecución.
 */
interface ClimaApiService {

    // Endpoint para obtener el clima actual por coordenadas
    // 'suspend' indica que esta es una función de Corrutina que se puede pausar y reanudar.
    @GET("weather")
    suspend fun getClimaActual(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric", // Unidades métricas (Celsius) por defecto
        @Query("lang") lang: String = "es" // Idioma español por defecto
    ): Response<ClimaResponse>

    // Endpoint para obtener el pronóstico de 5 días por coordenadas
    @GET("forecast")
    suspend fun getPronostico5Dias(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "es"
    ): Response<PronosticoResponse>

    // Endpoint para buscar ciudades por nombre
    @GET("geo/1.0/direct")
    suspend fun getCiudades(
        @Query("q") cityName: String,
        @Query("limit") limit: Int = 5,
        @Query("appid") apiKey: String
    ): Response<List<ciudad>>
}