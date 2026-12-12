package cl.example.conatacoch

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cl.example.conatacoch.data.FirebaseRepo
import cl.example.conatacoch.dataconnect.MiPerfilQuery
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvEstado: TextView
    private lateinit var btnIngresar: Button
    private lateinit var btnIrRegistro: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tvEstado = findViewById(R.id.tvEstado)
        btnIngresar = findViewById(R.id.btnIngresar)
        btnIrRegistro = findViewById(R.id.btnIrRegistro)

        btnIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        btnIngresar.setOnClickListener { iniciarSesion() }

        if (FirebaseRepo.haySesionActiva()) {
            verificarSesionGuardada()
        }
    }

    private fun verificarSesionGuardada() {
        bloquearFormulario(true, "Verificando sesión...")
        lifecycleScope.launch {
            FirebaseRepo.obtenerMiPerfil()
                .onSuccess { perfil ->
                    if (perfil != null) {
                        irSegunRol(perfil)
                    } else {
                        FirebaseRepo.cerrarSesion()
                        tvEstado.text = ""
                        bloquearFormulario(false)
                    }
                }
                .onFailure { error ->
                    FirebaseRepo.cerrarSesion()
                    tvEstado.setTextColor(Color.RED)
                    tvEstado.text = error.localizedMessage ?: "No se pudo restaurar la sesión"
                    bloquearFormulario(false)
                }
        }
    }

    private fun iniciarSesion() {
        val email = etEmail.text.toString().trim().lowercase()
        val clave = etPassword.text.toString()

        if (email.isBlank() || clave.isBlank()) {
            tvEstado.setTextColor(Color.RED)
            tvEstado.text = "Completa correo y contraseña"
            return
        }

        bloquearFormulario(true, "Conectando...")

        lifecycleScope.launch {
            FirebaseRepo.iniciarSesion(email, clave)
                .onSuccess { perfil ->
                    if (perfil != null) {
                        irSegunRol(perfil)
                    } else {
                        FirebaseRepo.cerrarSesion()
                        tvEstado.setTextColor(Color.RED)
                        tvEstado.text = "No se encontró tu perfil en la base de datos"
                        bloquearFormulario(false)
                    }
                }
                .onFailure { error ->
                    tvEstado.setTextColor(Color.RED)
                    tvEstado.text = error.localizedMessage ?: "Correo o contraseña incorrectos"
                    bloquearFormulario(false)
                }
        }
    }

    private fun irSegunRol(perfil: MiPerfilQuery.Data.Perfil) {
        val destino = if (perfil.rol == "CONDUCTOR") {
            ConductorActivity::class.java
        } else {
            PasajeroActivity::class.java
        }
        startActivity(Intent(this, destino))
        finish()
    }

    private fun bloquearFormulario(bloquear: Boolean, mensaje: String? = null) {
        etEmail.isEnabled = !bloquear
        etPassword.isEnabled = !bloquear
        btnIngresar.isEnabled = !bloquear
        btnIrRegistro.isEnabled = !bloquear
        if (mensaje != null) {
            tvEstado.setTextColor(Color.DKGRAY)
            tvEstado.text = mensaje
        }
    }
}