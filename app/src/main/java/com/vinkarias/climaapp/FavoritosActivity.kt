package com.vinkarias.climaapp


import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.vinkarias.climaapp.adapter.CiudadAdapter
import com.vinkarias.climaapp.api.RetrofitClient
import com.vinkarias.climaapp.data.ClimaLocalDataSource
import com.vinkarias.climaapp.databinding.ActivityFavoritosBinding
import com.vinkarias.climaapp.repository.ClimaRepository

class FavoritosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritosBinding
    private lateinit var climaRepository: ClimaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializamos el repositorio para acceder a los favoritos
        climaRepository = ClimaRepository(RetrofitClient.apiService, ClimaLocalDataSource)

        // Cargamos la lista de ciudades favoritas
        val favoriteCities = climaRepository.getFavoriteCities()

        // Configuramos el RecyclerView con el adaptador de ciudades
        val ciudadAdapter = CiudadAdapter(favoriteCities) { ciudadSeleccionada ->
            // Al hacer clic en una ciudad, la devolvemos a la MainActivity
            val resultIntent = Intent().apply {
                putExtra("lat", ciudadSeleccionada.lat)
                putExtra("lon", ciudadSeleccionada.lon)
                putExtra("city_name", ciudadSeleccionada.name)
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish() // Cierra la Activity
        }

        binding.recyclerViewFavorites.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewFavorites.adapter = ciudadAdapter
    }
}