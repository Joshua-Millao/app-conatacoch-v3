package cl.example.conatacoch

import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cl.example.conatacoch.data.FirebaseRepo
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val etNombre = findViewById<EditText>(R.id.etRegNombre)
        val etEmail = findViewById<EditText>(R.id.etRegEmail)
        val etPassword = findViewById<EditText>(R.id.etRegPassword)
        val rgRol = findViewById<RadioGroup>(R.id.rgRol)
        val tvEstado = findViewById<TextView>(R.id.tvRegEstado)
        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnVolver = findViewById<Button>(R.id.btnVolverLogin)

        btnVolver.setOnClickListener { finish() }

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim().lowercase()
            val clave = etPassword.text.toString()
            val rol = if (rgRol.checkedRadioButtonId == R.id.rbConductor) "CONDUCTOR" else "PASAJERO"

            if (nombre.isBlank() || email.isBlank()) {
                tvEstado.setTextColor(Color.RED)
                tvEstado.text = "Completa nombre y correo"
                return@setOnClickListener
            }
            if (clave.length < 10) {
                tvEstado.setTextColor(Color.RED)
                tvEstado.text = "La contraseña debe tener al menos 10 caracteres"
                return@setOnClickListener
            }

            btnRegistrar.isEnabled = false
            tvEstado.setTextColor(Color.DKGRAY)
            tvEstado.text = "Creando cuenta..."

            lifecycleScope.launch {
                FirebaseRepo.registrarUsuario(nombre, email, clave, rol)
                    .onSuccess {
                        FirebaseRepo.cerrarSesion()
                        Toast.makeText(
                            this@RegistroActivity,
                            "Cuenta creada. Inicia sesión con tu correo.",
                            Toast.LENGTH_LONG
                        ).show()
                        finish()
                    }
                    .onFailure { error ->
                        tvEstado.setTextColor(Color.RED)
                        tvEstado.text = error.localizedMessage ?: "No se pudo crear la cuenta"
                        btnRegistrar.isEnabled = true
                    }
            }
        }
    }
}