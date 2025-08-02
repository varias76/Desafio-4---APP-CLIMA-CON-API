package com.vinkarias.climaapp


import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager // <-- Nueva importación
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.textfield.TextInputEditText
import com.vinkarias.climaapp.adapter.CiudadAdapter
import com.vinkarias.climaapp.api.RetrofitClient
import com.vinkarias.climaapp.data.ClimaLocalDataSource
import com.vinkarias.climaapp.databinding.ActivityMainBinding
import com.vinkarias.climaapp.databinding.DialogBuscarCiudadBinding
import com.vinkarias.climaapp.model.ClimaResponse
import com.vinkarias.climaapp.model.ciudad
import com.vinkarias.climaapp.repository.ClimaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var climaRepository: ClimaRepository
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var currentLat: Double = 0.0
    private var currentLon: Double = 0.0

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    private val favoritosLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            val lat = data?.getDoubleExtra("lat", 0.0) ?: 0.0
            val lon = data?.getDoubleExtra("lon", 0.0) ?: 0.0
            if (lat != 0.0 && lon != 0.0) {
                fetchCurrentWeather(lat, lon)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar la Toolbar
        setSupportActionBar(binding.toolbar)

        // Inicializar las dependencias
        ClimaLocalDataSource.initialize(applicationContext)
        val apiService = RetrofitClient.apiService
        climaRepository = ClimaRepository(apiService, ClimaLocalDataSource)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        binding.buttonForecast.setOnClickListener {
            if (currentLat != 0.0 && currentLon != 0.0) {
                val intent = Intent(this, PronosticoActivity::class.java).apply {
                    putExtra("lat", currentLat)
                    putExtra("lon", currentLon)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Aún no se ha cargado una ubicación", Toast.LENGTH_SHORT).show()
            }
        }

        // Configurar el click para abrir el diálogo de búsqueda
        binding.buttonSearchCity.setOnClickListener {
            showSearchDialog()
        }

        // Iniciar el proceso de geolocalización y carga del clima
        checkLocationPermission()
    }

    // --- Lógica del Menú de la Toolbar ---
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_favorites -> {
                val intent = Intent(this, FavoritosActivity::class.java)
                favoritosLauncher.launch(intent)
                true
            }
            R.id.action_search -> {
                showSearchDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    // --- Fin Lógica del Menú ---

    // --- Lógica de Geolocalización ---
    private fun checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado. No se puede obtener el clima actual.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
            if (location != null) {
                currentLat = location.latitude
                currentLon = location.longitude
                fetchCurrentWeather(currentLat, currentLon)
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación actual.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    // --- Fin Lógica de Geolocalización ---

    // --- Lógica de Llamada a la API ---
    private fun fetchCurrentWeather(lat: Double, lon: Double) {
        binding.progressBar.visibility = View.VISIBLE
        binding.buttonFavorite.visibility = View.GONE // Oculta el botón mientras carga
        binding.buttonSearchCity.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            val weatherResponse = climaRepository.getClimaActual(lat, lon)

            withContext(Dispatchers.Main) {
                binding.progressBar.visibility = View.GONE
                binding.buttonSearchCity.visibility = View.VISIBLE
                if (weatherResponse != null) {
                    updateUI(weatherResponse)
                } else {
                    Toast.makeText(this@MainActivity, "Error al obtener el clima.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // --- Lógica de Actualización de la UI ---
    // --- Lógica de Actualización de la UI ---
    private fun updateUI(weatherResponse: ClimaResponse) {
        binding.textViewCityName.text = weatherResponse.name
        binding.textViewTemperature.text = "${weatherResponse.main.temp.toInt()}°C" // <-- Corregido
        binding.textViewWeatherDescription.text = weatherResponse.weather.first().description // <-- Corregido

        val currentCity = ciudad(
            name = weatherResponse.name,
            country = weatherResponse.sys.country,
            lat = weatherResponse.coord.lat,
            lon = weatherResponse.coord.lon
        )

        binding.buttonFavorite.visibility = View.VISIBLE
        val isFavorite = climaRepository.isCityFavorite(currentCity)
        if (isFavorite) {
            binding.buttonFavorite.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            binding.buttonFavorite.setImageResource(android.R.drawable.btn_star_big_off)
        }

        binding.buttonFavorite.setOnClickListener {
            if (isFavorite) {
                // Lógica para eliminar de favoritos (no implementada)
                Toast.makeText(this, "${currentCity.name} ya es favorita.", Toast.LENGTH_SHORT).show()
            } else {
                climaRepository.saveFavoriteCity(currentCity)
                Toast.makeText(this, "${currentCity.name} guardada como favorita.", Toast.LENGTH_SHORT).show()
                binding.buttonFavorite.setImageResource(android.R.drawable.btn_star_big_on)
            }
        }
    }
    // --- Lógica del Diálogo de Búsqueda ---
    private fun showSearchDialog() {
        // Usa el binding para el diálogo
        val dialogBinding = DialogBuscarCiudadBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        val ciudadAdapter = CiudadAdapter(emptyList()) { ciudadSeleccionada ->
            Toast.makeText(this, "Seleccionaste ${ciudadSeleccionada.name}", Toast.LENGTH_SHORT).show()
            currentLat = ciudadSeleccionada.lat
            currentLon = ciudadSeleccionada.lon
            fetchCurrentWeather(currentLat, currentLon)
            dialog.dismiss()
        }

        dialogBinding.recyclerViewCityResults.layoutManager = LinearLayoutManager(this)
        dialogBinding.recyclerViewCityResults.adapter = ciudadAdapter

        dialogBinding.editTextSearchCity.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.toString().length >= 3) {
                    dialogBinding.progressBarSearch.visibility = View.VISIBLE
                    CoroutineScope(Dispatchers.IO).launch {
                        val cityResponse = climaRepository.getCiudades(s.toString())
                        withContext(Dispatchers.Main) {
                            dialogBinding.progressBarSearch.visibility = View.GONE
                            if (cityResponse != null && cityResponse.isNotEmpty()) {
                                ciudadAdapter.updateCities(cityResponse)
                            } else {
                                ciudadAdapter.updateCities(emptyList())
                                Toast.makeText(this@MainActivity, "No se encontraron ciudades", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                } else {
                    ciudadAdapter.updateCities(emptyList())
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        dialog.show()
    }
    // --- Fin Lógica del Diálogo ---
}