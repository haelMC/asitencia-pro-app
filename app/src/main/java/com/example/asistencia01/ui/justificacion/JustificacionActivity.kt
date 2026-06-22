package com.example.asistencia01.ui.justificacion

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.asistencia01.databinding.ActivityJustificacionBinding
import com.example.asistencia01.network.JustificacionRequest
import com.example.asistencia01.network.RetrofitClient
import com.example.asistencia01.utils.SessionManager
import kotlinx.coroutines.launch

class JustificacionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJustificacionBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJustificacionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.btnEnviarJustificacion.setOnClickListener {
            enviarJustificacion()
        }
    }

    private fun enviarJustificacion() {
        val fInicio = binding.etFechaInicio.text.toString().trim()
        val fFin = binding.etFechaFin.text.toString().trim()
        val motivo = binding.etMotivo.text.toString().trim()

        if (fInicio.isEmpty() || fFin.isEmpty() || motivo.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val token = "Bearer ${sessionManager.getAuthToken()}"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.storeJustificacion(
                    token,
                    JustificacionRequest(fInicio, fFin, motivo)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@JustificacionActivity, "Justificación enviada correctamente", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    Toast.makeText(this@JustificacionActivity, "Error al enviar justificación", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@JustificacionActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
