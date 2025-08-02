package com.vinkarias.climaapp.adapter


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vinkarias.climaapp.R
import com.vinkarias.climaapp.model.ForecastItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PronosticoAdapter(private var forecastList: List<ForecastItem>) :
    RecyclerView.Adapter<PronosticoAdapter.PronosticoViewHolder>() {

    private val dateFormatter = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    inner class PronosticoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val dateTextView: TextView = itemView.findViewById(R.id.textViewForecastDate)
        val tempTextView: TextView = itemView.findViewById(R.id.textViewForecastTemp)
        val iconImageView: ImageView = itemView.findViewById(R.id.imageViewForecastIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PronosticoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dia_pronostico, parent, false)
        return PronosticoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PronosticoViewHolder, position: Int) {
        val forecast = forecastList[position]
        holder.dateTextView.text = dateFormatter.format(Date(forecast.dt * 1000))
        holder.tempTextView.text = "${forecast.main.temp.toInt()}°C"
        // Lógica para cargar la imagen del ícono del clima (por ahora, una imagen por defecto)
        // Aquí se usaría una librería como Picasso o Coil para descargar el icono desde la URL de la API.
        // holder.iconImageView.setImageResource(R.drawable.ic_default_weather)
    }

    override fun getItemCount(): Int {
        return forecastList.size
    }

    fun updateForecast(newForecast: List<ForecastItem>) {
        forecastList = newForecast
        notifyDataSetChanged()
    }
}