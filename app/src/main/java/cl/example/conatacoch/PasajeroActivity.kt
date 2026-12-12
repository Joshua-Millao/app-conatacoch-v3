package cl.example.conatacoch

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import cl.example.conatacoch.data.FirebaseRepo
import cl.example.conatacoch.data.MapaHelper
import cl.example.conatacoch.data.MarcadorMapa
import cl.example.conatacoch.data.UbicacionHelper
import cl.example.conatacoch.data.formatearPesos
import cl.example.conatacoch.dataconnect.ReservaActivaQuery
import cl.example.conatacoch.dataconnect.VehiculosDisponiblesQuery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.views.MapView

class PasajeroActivity : AppCompatActivity() {

    private var asientos = 1
    private var reserva: ReservaActivaQuery.Data.ReservasItem? = null
    private var disponibles: List<VehiculosDisponiblesQuery.Data.VehiculosItem> = emptyList()
    private var mapaCentrado = false

    private lateinit var ubicacion: UbicacionHelper
    private lateinit var mapPasajero: MapView
    private lateinit var llViajeActivo: LinearLayout
    private lateinit var tvViajeDetalle: TextView
    private lateinit var btnPagarWebpay: Button
    private lateinit var tvInfoPago: TextView
    private lateinit var llBuscarViaje: LinearLayout
    private lateinit var etDestino: EditText
    private lateinit var llDisponibles: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var tvComprobante: TextView

    private val pedirPermisoGps = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (ubicacion.tienePermiso()) {
            ubicacion.iniciar { lifecycleScope.launch { refrescar() } }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapaHelper.init(applicationContext)
        ubicacion = UbicacionHelper(this)
        setContentView(R.layout.activity_pasajero)

        mapPasajero = findViewById(R.id.mapPasajero)
        llViajeActivo = findViewById(R.id.llViajeActivo)
        tvViajeDetalle = findViewById(R.id.tvViajeDetalle)
        btnPagarWebpay = findViewById(R.id.btnPagarWebpay)
        tvInfoPago = findViewById(R.id.tvInfoPago)
        llBuscarViaje = findViewById(R.id.llBuscarViaje)
        etDestino = findViewById(R.id.etDestino)
        llDisponibles = findViewById(R.id.llDisponibles)
        tvError = findViewById(R.id.tvErrorPasajero)
        tvComprobante = findViewById(R.id.tvComprobante)

        MapaHelper.configurar(mapPasajero, ubicacion.coordenadas())
        findViewById<Button>(R.id.btnCentrarPasajero).setOnClickListener {
            val c = ubicacion.coordenadas()
            val r = reserva
            val vLat = r?.vehiculo?.lat
            val vLon = r?.vehiculo?.lon
            when {
                c != null -> MapaHelper.centrar(mapPasajero, c.first, c.second)
                enCurso && vLat != null && vLon != null -> MapaHelper.centrar(mapPasajero, vLat, vLon)
                else -> Toast.makeText(this, "Esperando señal GPS...", Toast.LENGTH_SHORT).show()
            }
        }

        if (!ubicacion.tienePermiso()) {
            pedirPermisoGps.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        findViewById<Button>(R.id.btnSalirPasajero).setOnClickListener {
            FirebaseRepo.cerrarSesion()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<RadioGroup>(R.id.rgAsientos).setOnCheckedChangeListener { _, checkedId ->
            asientos = when (checkedId) {
                R.id.rb2 -> 2
                R.id.rb3 -> 3
                R.id.rb4 -> 4
                else -> 1
            }
            lifecycleScope.launch { refrescar() }
        }

        btnPagarWebpay.setOnClickListener {
            val r = reserva ?: return@setOnClickListener
            lifecycleScope.launch {
                FirebaseRepo.registrarPago(r.id, "WEBPAY", r.monto)
                    .onSuccess { comprobante ->
                        tvComprobante.text = "Pago exitoso. Comprobante: $comprobante"
                        tvError.text = ""
                    }
                    .onFailure { error ->
                        tvError.text = error.localizedMessage ?: "No se pudo registrar el pago"
                    }
                refrescar()
            }
        }

        findViewById<Button>(R.id.btnSosPasajero).setOnClickListener {
            val r = reserva ?: run {
                tvError.text = "No tienes un viaje activo para enviar SOS."
                return@setOnClickListener
            }
            Sos.confirmar(
                context = this,
                scope = lifecycleScope,
                ubicacion = ubicacion,
                reservaId = r.id,
                descripcion = "tu viaje en ${r.vehiculo.patente}",
                onError = { tvError.text = it }
            )
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    refrescar()
                    delay(5000)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapPasajero.onResume()
        ubicacion.iniciar { pintar() }
    }

    override fun onPause() {
        super.onPause()
        mapPasajero.onPause()
        ubicacion.detener()
    }

    private val enCurso: Boolean
        get() = reserva?.let { !(it.estado == "FINALIZADA" && it.pagada) } == true

    private suspend fun refrescar() {
        FirebaseRepo.obtenerReservaActiva().onSuccess { reserva = it }
        if (!enCurso) {
            FirebaseRepo.listarVehiculosDisponibles(asientos).onSuccess { lista ->
                disponibles = lista.sortedBy { v -> distanciaMetros(v) ?: Float.MAX_VALUE }
            }
        }
        pintar()
    }

    private fun distanciaMetros(v: VehiculosDisponiblesQuery.Data.VehiculosItem): Float? {
        val lat = v.lat ?: return null
        val lon = v.lon ?: return null
        if (!ubicacion.tieneGpsReal) return null
        return ubicacion.distanciaMetrosHasta(lat, lon)
    }

    private fun formatearDistanciaCoords(lat: Double?, lon: Double?): String {
        if (lat == null || lon == null || !ubicacion.tieneGpsReal) return "Distancia no disponible"
        val metros = ubicacion.distanciaMetrosHasta(lat, lon)
        return if (metros < 1000f) {
            "A ${metros.toInt()} m"
        } else {
            "A ${"%.1f".format(metros / 1000f)} km"
        }
    }

    private fun pedirViaje(v: VehiculosDisponiblesQuery.Data.VehiculosItem) {
        val destino = etDestino.text.toString().trim()
        if (destino.isBlank()) {
            tvError.text = "Escribe tu destino"
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Confirmar solicitud")
            .setMessage(
                "Vehículo ${v.patente} (${v.modelo})\n" +
                        "Conductor: ${v.conductor.nombre}\n" +
                        "Asientos: $asientos · Destino: $destino\n\n" +
                        "¿Enviar la solicitud?"
            )
            .setPositiveButton("Pedir viaje") { _, _ -> enviarSolicitud(v, destino) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun enviarSolicitud(v: VehiculosDisponiblesQuery.Data.VehiculosItem, destino: String) {
        val origen = ubicacion.coordenadas()
        lifecycleScope.launch {
            FirebaseRepo.crearReserva(
                vehiculoId = v.id,
                asientos = asientos,
                destino = destino,
                origenLat = origen?.first,
                origenLon = origen?.second
            ).onSuccess {
                tvError.text = ""
                tvComprobante.text = ""
                refrescar()
            }.onFailure { error ->
                tvError.text = error.localizedMessage ?: "No se pudo solicitar el viaje"
                refrescar()
            }
        }
    }

    private fun formatearDistancia(v: VehiculosDisponiblesQuery.Data.VehiculosItem): String =
        formatearDistanciaCoords(v.lat, v.lon)

    private fun actualizarMapa() {
        val coords = ubicacion.coordenadas()
        val r = reserva
        val marcadoresAutos = if (enCurso && r != null) {
            val vLat = r.vehiculo.lat
            val vLon = r.vehiculo.lon
            if (vLat != null && vLon != null) {
                listOf(
                    MarcadorMapa(
                        lat = vLat,
                        lon = vLon,
                        titulo = "Tu colectivo · ${r.vehiculo.patente}",
                        detalle = "${r.vehiculo.conductor.nombre} · ${formatearDistanciaCoords(vLat, vLon)}"
                    )
                )
            } else {
                emptyList()
            }
        } else {
            disponibles.mapNotNull { v ->
                if (v.lat != null && v.lon != null) {
                    MarcadorMapa(
                        lat = v.lat,
                        lon = v.lon,
                        titulo = "${v.patente} · ${v.modelo}",
                        detalle = "${v.conductor.nombre} · ${v.cuposLibres} cupo(s)"
                    )
                } else null
            }
        }

        MapaHelper.actualizarMarcadores(
            map = mapPasajero,
            miUbicacion = coords,
            miTitulo = "Mi ubicación",
            miIconoRes = R.drawable.pin_usuario,
            autos = marcadoresAutos
        )

        if (!mapaCentrado && coords != null) {
            MapaHelper.centrar(mapPasajero, coords.first, coords.second)
            mapaCentrado = true
        }
    }

    private fun pintar() {
        actualizarMapa()

        val colorTexto = ContextCompat.getColor(this, R.color.brand_negro)
        val r = reserva
        if (enCurso && r != null) {
            llViajeActivo.visibility = View.VISIBLE
            llBuscarViaje.visibility = View.GONE

            tvViajeDetalle.setTextColor(colorTexto)
            tvInfoPago.setTextColor(colorTexto)

            tvViajeDetalle.text = """
                Patente: ${r.vehiculo.patente}
                Vehículo: ${r.vehiculo.modelo} · Conductor: ${r.vehiculo.conductor.nombre}
                Destino: ${r.destino} · Asientos: ${r.asientos}
                Ubicación colectivo: ${formatearDistanciaCoords(r.vehiculo.lat, r.vehiculo.lon)}
                Monto: ${formatearPesos(r.monto)}
            """.trimIndent()

            if (r.estado == "FINALIZADA" && !r.pagada) {
                btnPagarWebpay.visibility = View.VISIBLE
                tvInfoPago.text = ""
            } else if (!r.pagada) {
                btnPagarWebpay.visibility = View.GONE
                tvInfoPago.text = "Viaje en curso. Si pagas en efectivo, el conductor lo registrará al finalizar."
            } else {
                btnPagarWebpay.visibility = View.GONE
                tvInfoPago.text = ""
            }
            return
        }

        llViajeActivo.visibility = View.GONE
        llBuscarViaje.visibility = View.VISIBLE
        llDisponibles.removeAllViews()

        if (disponibles.isEmpty()) {
            llDisponibles.addView(TextView(this).apply {
                text = "No hay colectivos disponibles por ahora. La lista se actualiza sola."
            })
            return
        }

        val colorTarjeta = ContextCompat.getColor(this, R.color.brand_blanco)

        disponibles.forEach { v ->
            val tarjeta = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(colorTarjeta)
                setPadding(28, 24, 28, 24)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 20
                layoutParams = params
            }

            tarjeta.addView(TextView(this).apply {
                text = "${v.patente} · ${v.modelo}"
                textSize = 17f
                setTextColor(colorTexto)
            })
            tarjeta.addView(TextView(this).apply {
                text = "Conductor: ${v.conductor.nombre} · ${formatearDistancia(v)}"
                setTextColor(colorTexto)
            })
            tarjeta.addView(TextView(this).apply {
                text = "${v.cuposLibres} cupo(s) disponible(s)" +
                        if (v.maletero) " · Tiene maletero" else ""
                setTextColor(colorTexto)
            })
            tarjeta.addView(Button(this).apply {
                text = "Pedir viaje"
                setOnClickListener { pedirViaje(v) }
            })

            llDisponibles.addView(tarjeta)
        }
    }
}