package cl.example.conatacoch

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cl.example.conatacoch.data.FirebaseRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class ConductorSetupActivity : AppCompatActivity() {

    private var archivoUri: Uri? = null
    private var nombreArchivo: String = ""

    private lateinit var etPatente: EditText
    private lateinit var etModelo: EditText
    private lateinit var etCapacidad: EditText
    private lateinit var btnGuardarVehiculo: Button
    private lateinit var tvEstadoVehiculo: TextView
    private lateinit var tvArchivoSeleccionado: TextView
    private lateinit var tvEstadoDocumento: TextView
    private lateinit var tvDocsSubidos: TextView

    private val selectorArchivo = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            archivoUri = uri
            nombreArchivo = obtenerNombreArchivo(uri)
            tvArchivoSeleccionado.text = "Seleccionado: $nombreArchivo"
            tvEstadoDocumento.text = ""
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conductor_setup)

        etPatente = findViewById(R.id.etPatente)
        etModelo = findViewById(R.id.etModelo)
        etCapacidad = findViewById(R.id.etCapacidad)
        btnGuardarVehiculo = findViewById(R.id.btnGuardarVehiculo)
        tvEstadoVehiculo = findViewById(R.id.tvEstadoVehiculo)

        val spTipo = findViewById<Spinner>(R.id.spTipoDocumento)
        val btnElegirArchivo = findViewById<Button>(R.id.btnElegirArchivo)
        val btnSubirDocumento = findViewById<Button>(R.id.btnSubirDocumento)
        tvArchivoSeleccionado = findViewById(R.id.tvArchivoSeleccionado)
        tvEstadoDocumento = findViewById(R.id.tvEstadoDocumento)
        tvDocsSubidos = findViewById(R.id.tvDocsSubidos)

        findViewById<Button>(R.id.btnVolverConductor).setOnClickListener { finish() }

        val tiposDocumento = listOf(
            "LICENCIA_CONDUCIR",
            "PERMISO_CIRCULACION",
            "REVISION_TECNICA",
            "SOAP"
        )
        spTipo.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            tiposDocumento
        )

        lifecycleScope.launch { cargarDatosDesdeServidor() }

        btnGuardarVehiculo.setOnClickListener {
            val patente = etPatente.text.toString().trim().uppercase()
            val modelo = etModelo.text.toString().trim()
            val capacidad = etCapacidad.text.toString().toIntOrNull() ?: 0

            if (patente.length < 6 || modelo.isBlank() || capacidad !in 1..8) {
                tvEstadoVehiculo.setTextColor(Color.RED)
                tvEstadoVehiculo.text = "Completa patente (mín. 6 caracteres), modelo y capacidad (1 a 8)"
                return@setOnClickListener
            }

            btnGuardarVehiculo.isEnabled = false
            tvEstadoVehiculo.setTextColor(Color.DKGRAY)
            tvEstadoVehiculo.text = "Guardando vehículo..."

            lifecycleScope.launch {
                FirebaseRepo.guardarVehiculo(patente, modelo, capacidad)
                    .onSuccess {
                        tvEstadoVehiculo.setTextColor(Color.parseColor("#2E7D32"))
                        tvEstadoVehiculo.text = "Vehículo registrado: $patente · $modelo ($capacidad cupos)"
                        btnGuardarVehiculo.text = "Vehículo registrado"
                    }
                    .onFailure { error ->
                        tvEstadoVehiculo.setTextColor(Color.RED)
                        tvEstadoVehiculo.text = error.localizedMessage ?: "No se pudo guardar el vehículo"
                        btnGuardarVehiculo.isEnabled = true
                    }
            }
        }

        btnElegirArchivo.setOnClickListener {
            selectorArchivo.launch(arrayOf("image/*", "application/pdf"))
        }

        btnSubirDocumento.setOnClickListener {
            val uri = archivoUri
            if (uri == null) {
                tvEstadoDocumento.setTextColor(Color.RED)
                tvEstadoDocumento.text = "Primero selecciona una foto o PDF"
                return@setOnClickListener
            }

            val tipoTexto = spTipo.selectedItem.toString()
            btnSubirDocumento.isEnabled = false
            tvEstadoDocumento.setTextColor(Color.DKGRAY)
            tvEstadoDocumento.text = "Procesando y subiendo $tipoTexto..."

            lifecycleScope.launch {
                val mimeOriginal = contentResolver.getType(uri) ?: "application/octet-stream"
                val preparado = withContext(Dispatchers.IO) {
                    prepararBytesParaFirestore(uri, mimeOriginal)
                }

                if (preparado == null) {
                    tvEstadoDocumento.setTextColor(Color.RED)
                    tvEstadoDocumento.text = "No se pudo leer el archivo seleccionado"
                    btnSubirDocumento.isEnabled = true
                    return@launch
                }

                val (bytes, mimeFinal) = preparado
                if (bytes.size > 750 * 1024) {
                    tvEstadoDocumento.setTextColor(Color.RED)
                    tvEstadoDocumento.text = "El archivo pesa más de 750 KB. Elige uno más liviano o una foto."
                    btnSubirDocumento.isEnabled = true
                    return@launch
                }

                val nombreFinal = nombreArchivo.ifBlank { "$tipoTexto.jpg" }
                FirebaseRepo.subirDocumentoConductor(tipoTexto, nombreFinal, mimeFinal, bytes)
                    .onSuccess { doc ->
                        tvEstadoDocumento.setTextColor(Color.parseColor("#2E7D32"))
                        tvEstadoDocumento.text = "Subido: ${doc.tipo} (${doc.nombreArchivo}, ${doc.tamanoKb} KB)"
                        archivoUri = null
                        nombreArchivo = ""
                        tvArchivoSeleccionado.text = "Ningún archivo seleccionado"
                        cargarDocumentos()
                    }
                    .onFailure { error ->
                        tvEstadoDocumento.setTextColor(Color.RED)
                        tvEstadoDocumento.text = error.localizedMessage ?: "No se pudo subir el documento"
                    }

                btnSubirDocumento.isEnabled = true
            }
        }
    }

    private fun prepararBytesParaFirestore(uri: Uri, mime: String): Pair<ByteArray, String>? {
        val raw = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        if (!mime.startsWith("image/")) {
            return raw to mime
        }

        val original = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return raw to mime
        val maxLado = 1280
        val escala = minOf(
            1f,
            maxLado.toFloat() / original.width,
            maxLado.toFloat() / original.height
        )
        val bitmap = if (escala < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt().coerceAtLeast(1),
                (original.height * escala).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        var calidad = 75
        var salida: ByteArray
        do {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, stream)
            salida = stream.toByteArray()
            calidad -= 15
        } while (salida.size > 700 * 1024 && calidad >= 30)

        if (bitmap !== original) original.recycle()
        bitmap.recycle()
        return salida to "image/jpeg"
    }

    private suspend fun cargarDatosDesdeServidor() {
        FirebaseRepo.obtenerMiVehiculo().onSuccess { v ->
            if (v != null) {
                etPatente.setText(v.patente)
                etModelo.setText(v.modelo)
                etCapacidad.setText(v.capacidad.toString())
                tvEstadoVehiculo.setTextColor(Color.parseColor("#2E7D32"))
                tvEstadoVehiculo.text = "Vehículo registrado: ${v.patente} · ${v.modelo} (${v.capacidad} cupos)"
                btnGuardarVehiculo.isEnabled = false
                btnGuardarVehiculo.text = "Vehículo registrado"
            }
        }
        cargarDocumentos()
    }

    private suspend fun cargarDocumentos() {
        FirebaseRepo.obtenerMisDocumentos()
            .onSuccess { docs ->
                if (docs.isEmpty()) {
                    tvDocsSubidos.text = "Documentos registrados: ninguno todavía."
                } else {
                    val lista = docs.joinToString("\n") {
                        "• ${it.tipo}: ${it.nombreArchivo} (${it.tamanoKb} KB)"
                    }
                    tvDocsSubidos.text = "Documentos registrados (${docs.size}):\n$lista"
                }
            }
            .onFailure { error ->
                tvDocsSubidos.text = "No se pudieron cargar los documentos: ${error.localizedMessage}"
            }
    }

    private fun obtenerNombreArchivo(uri: Uri): String {
        var nombre = "documento"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx != -1 && cursor.moveToFirst()) {
                nombre = cursor.getString(idx)
            }
        }
        return nombre
    }
}