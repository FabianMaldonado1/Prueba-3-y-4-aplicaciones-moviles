package com.example.workgps

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button

    private lateinit var btnRegister: Button

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnRegister = findViewById(R.id.btnRegister)

        auth = FirebaseAuth.getInstance()

        // 🔹 Verificar si ya hay usuario logueado
        val currentUser = auth.currentUser
        currentUser?.email?.let { email ->
            redirigirSegunRol(email)
        }

        // 🔹 Botón de Login
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        redirigirSegunRol(email)
                    } else {
                        Toast.makeText(
                            this,
                            "Error al iniciar sesión: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        // 🔹 Botón de Registro
        btnRegister.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Usuario registrado", Toast.LENGTH_SHORT).show()
                        redirigirSegunRol(email)
                    } else {
                        Toast.makeText(
                            this,
                            "Error al registrar: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    // 🔹 Función para redirigir según el rol
    private fun redirigirSegunRol(email: String) {
        val role = if (email.equals("admin@dominio.com", ignoreCase = true)) {
            "admin"
        } else {
            "trabajador"
        }

        if (role == "admin") {
            startActivity(
                Intent(this, EmployerActivity::class.java)
                    .putExtra("usuario", email)
            )
        } else {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .putExtra("usuario", email)
            )
        }
        finish()
    }
}
