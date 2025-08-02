package com.vinkarias.climaapp.adapter

import com.vinkarias.climaapp.model.ciudad


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.vinkarias.climaapp.R

import com.vinkarias.climaapp.model.Weather

class CiudadAdapter(
    private var cityList: List<ciudad>,
    private val onCityClick: (ciudad) -> Unit
) : RecyclerView.Adapter<CiudadAdapter.CiudadViewHolder>() {

    inner class CiudadViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cityNameTextView: TextView = itemView.findViewById(android.R.id.text1)

        init {
            itemView.setOnClickListener {
                onCityClick(cityList[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CiudadViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return CiudadViewHolder(view)
    }

    override fun onBindViewHolder(holder: CiudadViewHolder, position: Int) {
        val city = cityList[position]
        holder.cityNameTextView.text = "${city.name}, ${city.country}"
    }

    override fun getItemCount(): Int {
        return cityList.size
    }

    fun updateCities(newCities: List<ciudad>) {
        cityList = newCities
        notifyDataSetChanged()
    }
}