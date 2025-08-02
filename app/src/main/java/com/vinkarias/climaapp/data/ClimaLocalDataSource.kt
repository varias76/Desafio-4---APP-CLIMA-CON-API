package com.vinkarias.climaapp.data


import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vinkarias.climaapp.model.ClimaResponse
import com.vinkarias.climaapp.model.ciudad


object ClimaLocalDataSource {

    private const val PREFS_NAME = "ClimaAppPrefs"
    private const val KEY_LAST_WEATHER = "last_weather_cache"
    private const val KEY_FAVORITES = "favorite_cities"

    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()

    fun initialize(context: Context) {
        if (!::sharedPreferences.isInitialized) {
            sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    // --- Lógica para el Modo Offline ---

    fun saveLastWeather(weather: ClimaResponse) {
        val json = gson.toJson(weather)
        sharedPreferences.edit().putString(KEY_LAST_WEATHER, json).apply()
    }

    fun getLastWeather(): ClimaResponse? {
        val json = sharedPreferences.getString(KEY_LAST_WEATHER, null)
        return if (json != null) {
            gson.fromJson(json, ClimaResponse::class.java)
        } else {
            null
        }
    }

    // --- Lógica para Guardar Ciudades Favoritas ---

    fun getFavoriteCities(): List<ciudad> {
        val json = sharedPreferences.getString(KEY_FAVORITES, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<ciudad>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    fun saveFavoriteCity(city: ciudad) {
        val favorites = getFavoriteCities().toMutableList()
        if (favorites.none { it.lat == city.lat && it.lon == city.lon }) { // Evita duplicados
            favorites.add(city)
            val json = gson.toJson(favorites)
            sharedPreferences.edit().putString(KEY_FAVORITES, json).apply()
        }
    }
}