package com.vinkarias.climaapp.api


import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton para configurar y proveer la instancia de Retrofit.
 */
object RetrofitClient {

    // Base URL de la API de OpenWeatherMap
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"

    // Interceptor para ver los logs de las peticiones HTTP (muy útil para depurar)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY // Nivel de log: muestra el cuerpo de la petición/respuesta
    }

    // Cliente HTTP que usará Retrofit. Le añadimos el interceptor.
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS) // Tiempo de espera para la conexión
        .readTimeout(30, TimeUnit.SECONDS)    // Tiempo de espera para la lectura de la respuesta
        .build()

    // Construye y provee la instancia de Retrofit
    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Convierte JSON a objetos Kotlin con Gson
            .client(client) // Usa nuestro cliente HTTP configurado
            .build()
    }

    // Un método de conveniencia para obtener el servicio de la API directamente
    val apiService: ClimaApiService by lazy {
        retrofit.create(ClimaApiService::class.java)
    }
}