package com.example.asistencia01.ui.sedes

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.asistencia01.databinding.ActivitySedesBinding
import com.example.asistencia01.network.RetrofitClient
import com.example.asistencia01.utils.SessionManager
import kotlinx.coroutines.launch

class SedesActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySedesBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySedesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setSupportActionBar(binding.toolbarSedes)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mis Sedes"
        binding.toolbarSedes.setNavigationOnClickListener { finish() }

        binding.rvSedes.layoutManager = LinearLayoutManager(this)
        
        loadSedes()
    }

    private fun loadSedes() {
        val token = "Bearer ${sessionManager.getAuthToken()}"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getSedes(token)
                if (response.isSuccessful) {
                    val sedes = response.body()?.data ?: emptyList()
                    binding.rvSedes.adapter = SedeAdapter(sedes)
                } else {
                    Toast.makeText(this@SedesActivity, "Error al cargar sedes", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@SedesActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
