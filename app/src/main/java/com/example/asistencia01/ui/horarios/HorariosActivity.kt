package com.example.asistencia01.ui.horarios

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asistencia01.databinding.ActivityHorariosBinding
import com.example.asistencia01.network.RetrofitClient
import com.example.asistencia01.utils.SessionManager
import kotlinx.coroutines.launch

class HorariosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHorariosBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHorariosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setSupportActionBar(binding.toolbarHorarios)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mis Horarios"
        binding.toolbarHorarios.setNavigationOnClickListener { finish() }

        binding.rvHorarios.layoutManager = LinearLayoutManager(this)

        loadHorarios()
    }

    private fun loadHorarios() {
        val token = "Bearer ${sessionManager.getAuthToken()}"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getHorarios(token)
                if (response.isSuccessful) {
                    val horarios = response.body()?.data ?: emptyList()
                    binding.rvHorarios.adapter = HorarioAdapter(horarios)
                } else {
                    Toast.makeText(this@HorariosActivity, "Error al cargar horarios", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HorariosActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
