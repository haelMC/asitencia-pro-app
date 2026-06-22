package com.example.asistencia01.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.GravityCompat
import androidx.lifecycle.lifecycleScope
import com.example.asistencia01.R
import com.example.asistencia01.databinding.ActivityMainBinding
import com.example.asistencia01.network.AsistenciaRequest
import com.example.asistencia01.network.RetrofitClient
import com.example.asistencia01.ui.horarios.HorariosActivity
import com.example.asistencia01.ui.justificacion.JustificacionActivity
import com.example.asistencia01.ui.login.LoginActivity
import com.example.asistencia01.ui.sedes.SedesActivity
import com.example.asistencia01.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager
    private var proximoTipo: String? = "ENTRADA" 
    private var sedeIdPrincipal: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        if (!sessionManager.isLoggedIn()) {
            startLoginActivity()
            return
        }

        // Configurar Toolbar y Menú Lateral
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }

        binding.navigationView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    // Ya estamos aquí
                }
                R.id.nav_sedes -> {
                    startActivity(Intent(this, SedesActivity::class.java))
                }
                R.id.nav_horarios -> {
                    startActivity(Intent(this, HorariosActivity::class.java))
                }
                R.id.nav_justificaciones -> {
                    startActivity(Intent(this, JustificacionActivity::class.java))
                }
                R.id.nav_logout -> {
                    sessionManager.clearSession()
                    startLoginActivity()
                }
            }
            binding.drawerLayout.closeDrawer(GravityCompat.START)
            true
        }

        binding.btnRegisterAttendance.setOnClickListener {
            if (sedeIdPrincipal == null) {
                Toast.makeText(this, "No tienes una sede asignada", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkPermissionsAndRegister()
        }

        loadData()
    }

    private fun startLoginActivity() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun loadData() {
        val token = "Bearer ${sessionManager.getAuthToken()}"
        lifecycleScope.launch {
            try {
                // 1. Obtener Perfil
                val userResponse = RetrofitClient.instance.getPerfil(token)
                if (userResponse.isSuccessful) {
                    val userData = userResponse.body()?.data
                    val nombreStr = userData?.nombres ?: userData?.email ?: "Usuario"
                    binding.tvWelcome.text = "Hola, $nombreStr"
                    
                    // Actualizar Header del Menú
                    val headerView = binding.navigationView.getHeaderView(0)
                    headerView.findViewById<TextView>(R.id.navHeaderName).text = nombreStr
                    headerView.findViewById<TextView>(R.id.navHeaderEmail).text = userData?.email ?: userData?.codigo_empleado
                }

                // 2. Obtener Sedes asignadas
                val sedesResponse = RetrofitClient.instance.getSedes(token)
                if (sedesResponse.isSuccessful) {
                    val sedes = sedesResponse.body()?.data
                    if (!sedes.isNullOrEmpty()) {
                        sedeIdPrincipal = sedes[0].id // Usamos la primera sede por defecto
                        obtenerEstadoDelDia(token, sedeIdPrincipal!!)
                    } else {
                        binding.tvStatus.text = "No tienes sedes asignadas"
                        binding.btnRegisterAttendance.isEnabled = false
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun obtenerEstadoDelDia(token: String, sedeId: Int) {
        try {
            val statusResponse = RetrofitClient.instance.getEstadoDia(token, sedeId)
            if (statusResponse.isSuccessful) {
                val status = statusResponse.body()?.data
                proximoTipo = status?.next_action
                
                binding.tvStatus.text = "Estado: ${status?.estado ?: "Sin registro"}"
                
                if (proximoTipo != null) {
                    binding.btnRegisterAttendance.isEnabled = true
                    binding.btnRegisterAttendance.text = "MARCAR $proximoTipo"
                } else {
                    binding.btnRegisterAttendance.isEnabled = false
                    binding.btnRegisterAttendance.text = "JORNADA COMPLETADA"
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this@MainActivity, "Error al obtener estado", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkPermissionsAndRegister() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
        } else {
            registerAttendance()
        }
    }

    private fun registerAttendance() {
        val tipo = proximoTipo ?: return
        val sedeId = sedeIdPrincipal ?: return
        
        val lat = -12.046374 
        val lon = -77.042793
        val token = "Bearer ${sessionManager.getAuthToken()}"

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.registrarAsistencia(
                    token, 
                    AsistenciaRequest(sedeId, tipo, lat, lon)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, response.body()?.message ?: "¡Éxito!", Toast.LENGTH_LONG).show()
                    loadData()
                } else {
                    Toast.makeText(this@MainActivity, "Error al registrar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
