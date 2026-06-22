package com.example.asistencia01.ui.sedes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.asistencia01.databinding.ItemSedeBinding
import com.example.asistencia01.network.Sede

class SedeAdapter(private val sedes: List<Sede>) : RecyclerView.Adapter<SedeAdapter.SedeViewHolder>() {

    class SedeViewHolder(val binding: ItemSedeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SedeViewHolder {
        val binding = ItemSedeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SedeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SedeViewHolder, position: Int) {
        val sede = sedes[position]
        holder.binding.tvSedeNombre.text = sede.nombre
        holder.binding.tvSedeDireccion.text = sede.direccion ?: "Sin dirección"
        holder.binding.tvSedeHorario.text = "Turno: ${sede.nombre_turno ?: "No asignado"}"
    }

    override fun getItemCount() = sedes.size
}
