package com.vinkarias.climaapp.repository

import com.vinkarias.climaapp.api.ClimaApiService
import com.vinkarias.climaapp.data.ClimaLocalDataSource // Importamos la clase de datos local
import com.vinkarias.climaapp.model.ClimaResponse
import com.vinkarias.climaapp.model.PronosticoResponse
import com.vinkarias.climaapp.model.ciudad // Importamos la clase Ciudad


/**
 * Repositorio que maneja la lógica de negocio para obtener datos del clima.
 * Actúa como una fuente de datos única para la aplicación.
 * @param climaApiService La interfaz de servicio de Retrofit.
 * @param localDataSource El gestor de datos locales para la cache y favoritos.
 */
class ClimaRepository(
    private val climaApiService: ClimaApiService,
    private val localDataSource: ClimaLocalDataSource // <-- ¡Nuevo! Añadimos la dependencia de datos locales
) {

    private val API_KEY = "e0f07dbba262cc27aca42e8f137073f3" // <-- ¡IMPORTANTE! Reemplaza con tu API Key

    /**
     * Obtiene el clima actual de forma asíncrona.
     * Implementa la lógica para el Modo Offline.
     */
    suspend fun getClimaActual(lat: Double, lon: Double): ClimaResponse? {
        // Intentamos obtener datos de la red primero
        return try {
            val response = climaApiService.getClimaActual(lat, lon, API_KEY)
            if (response.isSuccessful) {
                val weather = response.body()
                if (weather != null) {
                    // Si la llamada es exitosa, guardamos los datos en la caché local
                    localDataSource.saveLastWeather(weather)
                }
                weather
            } else {
                // Si la llamada falla, devolvemos los últimos datos guardados
                localDataSource.getLastWeather()
            }
        } catch (e: Exception) {
            // Si hay una excepción (ej. no hay conexión), devolvemos los datos de la caché
            localDataSource.getLastWeather()
        }
    }

    /**
     * Obtiene el pronóstico de 5 días de forma asíncrona.
     * Implementa la lógica para el Modo Offline (similar al clima actual).
     */
    suspend fun getPronostico5Dias(lat: Double, lon: Double): PronosticoResponse? {
        return try {
            val response = climaApiService.getPronostico5Dias(lat, lon, API_KEY)
            if (response.isSuccessful) {
                val forecast = response.body()
                // Aquí podrías guardar el pronóstico en la caché también
                forecast
            } else {
                // Devolvemos datos de la caché si la llamada falla
                null // Por ahora, la cache de pronóstico no está implementada
            }
        } catch (e: Exception) {
            // Devolvemos datos de la caché si la llamada falla
            null
        }
    }

    /**
     * Obtiene una lista de ciudades de forma asíncrona para la búsqueda.
     */
    suspend fun getCiudades(cityName: String, limit: Int = 5): List<ciudad>? {
        return try {
            val response = climaApiService.getCiudades(cityName, limit, API_KEY)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- ¡Nuevas funciones para manejar las ciudades favoritas! ---

    fun getFavoriteCities(): List<ciudad> {
        return localDataSource.getFavoriteCities()
    }

    fun saveFavoriteCity(city: ciudad) {
        localDataSource.saveFavoriteCity(city)
    }

    fun isCityFavorite(city: ciudad): Boolean {
        val favorites = localDataSource.getFavoriteCities()
        return favorites.any { it.lat == city.lat && it.lon == city.lon }
    }
}