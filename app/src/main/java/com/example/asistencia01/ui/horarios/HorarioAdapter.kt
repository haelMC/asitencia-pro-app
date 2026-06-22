package com.example.asistencia01.ui.horarios

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.asistencia01.databinding.ItemHorarioBinding
import com.example.asistencia01.network.Horario

class HorarioAdapter(private val horarios: List<Horario>) : RecyclerView.Adapter<HorarioAdapter.HorarioViewHolder>() {

    class HorarioViewHolder(val binding: ItemHorarioBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HorarioViewHolder {
        val binding = ItemHorarioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HorarioViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HorarioViewHolder, position: Int) {
        val horario = horarios[position]
        holder.binding.tvHorarioNombre.text = horario.nombre
        holder.binding.tvHoraEntrada.text = "Entrada: ${horario.hora_entrada}"
        holder.binding.tvHoraSalida.text = "Salida: ${horario.hora_salida}"
        holder.binding.tvTolerancia.text = "Tolerancia: ${horario.tolerancia_entrada} min"
    }

    override fun getItemCount() = horarios.size
}
