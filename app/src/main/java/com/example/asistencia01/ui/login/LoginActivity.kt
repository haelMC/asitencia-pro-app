package com.example.asistencia01.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.asistencia01.databinding.ActivityLoginBinding
import com.example.asistencia01.network.LoginRequest
import com.example.asistencia01.network.RetrofitClient
import com.example.asistencia01.ui.main.MainActivity
import com.example.asistencia01.utils.SessionManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        if (sessionManager.isLoggedIn()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.btnLogin.setOnClickListener {
            // Leemos del nuevo ID etCodigoEmpleado definido en el layout
            val codigo = binding.etCodigoEmpleado.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (codigo.isNotEmpty() && password.isNotEmpty()) {
                login(codigo, password)
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun login(codigo: String, password: String) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnLogin.isEnabled = false

        lifecycleScope.launch {
            try {
                // Enviamos el código y password al servidor
                val response = RetrofitClient.instance.login(LoginRequest(codigo, password))

                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    
                    // Según tu AuthAppController, el token está dentro de un objeto 'data'
                    val token = loginResponse.data?.token
                    
                    if (!token.isNullOrEmpty()) {
                        sessionManager.saveAuthToken(token)
                        startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, loginResponse.message ?: "No se recibió el token", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error de validación"
                    Toast.makeText(this@LoginActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error de conexión: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }
}
