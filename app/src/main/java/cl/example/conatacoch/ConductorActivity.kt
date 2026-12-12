package cl.example.conatacoch

import android.Manifest
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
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
import cl.example.conatacoch.dataconnect.MiPerfilQuery
import cl.example.conatacoch.dataconnect.MiVehiculoQuery
import cl.example.conatacoch.dataconnect.PedidosConductorQuery
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.views.MapView

class ConductorActivity : AppCompatActivity() {

    private var perfil: MiPerfilQuery.Data.Perfil? = null
    private var vehiculo: MiVehiculoQuery.Data.VehiculosItem? = null
    private var pedidos: List<PedidosConductorQuery.Data.ReservasItem> = emptyList()
    private var documentosCount = 0
    private var actualizandoUi = false
    private var mapaCentrado = false

    private lateinit var ubicacion: UbicacionHelper
    private lateinit var mapConductor: MapView
    private lateinit var tvAviso: TextView
    private lateinit var llPanelCupos: LinearLayout
    private lateinit var tvInfoVehiculo: TextView
    private lateinit var tvEstadoLinea: TextView
    private lateinit var swEnLinea: Switch
    private lateinit var tvCupos: TextView
    private lateinit var swMaletero: Switch
    private lateinit var llPedidos: LinearLayout
    private lateinit var tvError: TextView

    private val pedirPermisoGps = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (ubicacion.tienePermiso()) {
            ubicacion.iniciar { alRecibirGps() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapaHelper.init(applicationContext)
        ubicacion = UbicacionHelper(this)
        setContentView(R.layout.activity_conductor)

        mapConductor = findViewById(R.id.mapConductor)
        tvAviso = findViewById(R.id.tvAvisoConductor)
        llPanelCupos = findViewById(R.id.llPanelCupos)
        tvInfoVehiculo = findViewById(R.id.tvInfoVehiculo)
        tvEstadoLinea = findViewById(R.id.tvEstadoLinea)
        swEnLinea = findViewById(R.id.swEnLinea)
        tvCupos = findViewById(R.id.tvCupos)
        swMaletero = findViewById(R.id.swMaletero)
        llPedidos = findViewById(R.id.llPedidos)
        tvError = findViewById(R.id.tvErrorConductor)

        MapaHelper.configurar(mapConductor, ubicacion.coordenadas())
        findViewById<Button>(R.id.btnCentrarConductor).setOnClickListener {
            val c = ubicacion.coordenadas()
            if (c != null) {
                MapaHelper.centrar(mapConductor, c.first, c.second)
            } else {
                Toast.makeText(this, "Esperando señal GPS...", Toast.LENGTH_SHORT).show()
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

        findViewById<Button>(R.id.btnSalirConductor).setOnClickListener {
            FirebaseRepo.cerrarSesion()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnGestionarVehiculo).setOnClickListener {
            startActivity(Intent(this, ConductorSetupActivity::class.java))
        }

        swEnLinea.setOnCheckedChangeListener { _, isChecked ->
            if (actualizandoUi) return@setOnCheckedChangeListener
            if (isChecked && !ubicacion.tieneGpsReal) {
                Toast.makeText(
                    this,
                    "Sin GPS: los pasajeros no verán tu ubicación hasta que se active.",
                    Toast.LENGTH_LONG
                ).show()
            }
            enviarEstado(enLinea = isChecked, incluirGps = true)
        }

        swMaletero.setOnCheckedChangeListener { _, isChecked ->
            if (!actualizandoUi) enviarEstado(maletero = isChecked)
        }

        findViewById<Button>(R.id.btnMenos).setOnClickListener {
            val v = vehiculo ?: return@setOnClickListener
            val nuevo = (v.cuposLibres - 1).coerceIn(0, v.capacidad)
            enviarEstado(cuposLibres = nuevo)
        }

        findViewById<Button>(R.id.btnMas).setOnClickListener {
            val v = vehiculo ?: return@setOnClickListener
            val nuevo = (v.cuposLibres + 1).coerceIn(0, v.capacidad)
            enviarEstado(cuposLibres = nuevo)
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
        mapConductor.onResume()
        ubicacion.iniciar { alRecibirGps() }
    }

    override fun onPause() {
        super.onPause()
        mapConductor.onPause()
        ubicacion.detener()
    }

    private fun alRecibirGps() {
        pintar()
        if (perfil?.estadoValidacion == "VALIDADO" && vehiculo?.enLinea == true) {
            lifecycleScope.launch { enviarUbicacion() }
        }
    }

    private suspend fun enviarUbicacion() {
        val v = vehiculo ?: return
        val c = ubicacion.coordenadas() ?: return
        FirebaseRepo.actualizarEstadoVehiculo(
            vehiculoId = v.id,
            lat = c.first,
            lon = c.second
        ).onSuccess {
            tvError.text = ""
        }.onFailure { error ->
            tvError.text = error.localizedMessage ?: "Error al actualizar ubicación"
        }
    }

    private suspend fun refrescar() {
        FirebaseRepo.obtenerMiPerfil().onSuccess { perfil = it }
        FirebaseRepo.obtenerMiVehiculo().onSuccess { vehiculo = it }
        FirebaseRepo.obtenerMisDocumentos().onSuccess { documentosCount = it.size }

        val v = vehiculo
        if (perfil?.estadoValidacion == "VALIDADO" && v != null) {
            if (v.enLinea) enviarUbicacion()
            FirebaseRepo.obtenerPedidosConductor(v.id).onSuccess { pedidos = it }
        }
        pintar()
    }

    private fun enviarEstado(
        enLinea: Boolean? = null,
        cuposLibres: Int? = null,
        maletero: Boolean? = null,
        incluirGps: Boolean = false
    ) {
        val v = vehiculo ?: return
        val coords = if (incluirGps) ubicacion.coordenadas() else null
        lifecycleScope.launch {
            FirebaseRepo.actualizarEstadoVehiculo(
                vehiculoId = v.id,
                enLinea = enLinea,
                cuposLibres = cuposLibres,
                maletero = maletero,
                lat = coords?.first,
                lon = coords?.second
            ).onSuccess {
                tvError.text = ""
                refrescar()
            }.onFailure { error ->
                tvError.text = error.localizedMessage ?: "No se pudo actualizar el estado"
            }
        }
    }

    private fun actualizarMapa() {
        val coords = ubicacion.coordenadas()
        val estado = if (vehiculo?.enLinea == true) "En línea" else "Fuera de línea"
        val marcadoresPasajeros = pedidos.mapNotNull { r ->
            if (r.origenLat != null && r.origenLon != null) {
                MarcadorMapa(
                    lat = r.origenLat,
                    lon = r.origenLon,
                    titulo = "${r.pasajero.nombre} · ${r.asientos} asiento(s)",
                    detalle = "Destino: ${r.destino}",
                    iconoRes = R.drawable.pin_usuario
                )
            } else null
        }

        MapaHelper.actualizarMarcadores(
            map = mapConductor,
            miUbicacion = coords,
            miTitulo = "Mi colectivo ($estado)",
            miIconoRes = R.drawable.pin_colectivo,
            autos = marcadoresPasajeros
        )
        if (!mapaCentrado && coords != null) {
            MapaHelper.centrar(mapConductor, coords.first, coords.second)
            mapaCentrado = true
        }
    }

    private fun confirmar(titulo: String, mensaje: String, accion: String, alConfirmar: () -> Unit) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton(accion) { _, _ -> alConfirmar() }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun finalizarViaje(r: PedidosConductorQuery.Data.ReservasItem) {
        val v = vehiculo ?: return
        lifecycleScope.launch {
            FirebaseRepo.finalizarReserva(r.id, v.id, r.asientos)
                .onSuccess { tvError.text = "" }
                .onFailure { tvError.text = it.localizedMessage ?: "No se pudo finalizar el viaje" }
            refrescar()
        }
    }

    private fun registrarEfectivo(r: PedidosConductorQuery.Data.ReservasItem) {
        lifecycleScope.launch {
            FirebaseRepo.registrarPago(r.id, "EFECTIVO", r.monto)
                .onSuccess { tvError.text = "" }
                .onFailure { tvError.text = it.localizedMessage ?: "No se pudo registrar el cobro" }
            refrescar()
        }
    }

    private fun pintar() {
        val p = perfil
        val v = vehiculo

        if (p == null) {
            tvAviso.visibility = View.VISIBLE
            tvAviso.text = "Cargando perfil..."
            llPanelCupos.visibility = View.GONE
            return
        }

        if (v == null) {
            tvAviso.visibility = View.VISIBLE
            tvAviso.text = "Aún no tienes vehículo registrado.\nDocumentos cargados: $documentosCount"
            llPanelCupos.visibility = View.GONE
            return
        }

        when (p.estadoValidacion) {
            "PENDIENTE" -> {
                tvAviso.visibility = View.VISIBLE
                tvAviso.text = "Vehículo: ${v.patente} (${v.modelo})\n" +
                        "Documentos cargados: $documentosCount\n\n" +
                        "Tu cuenta está en revisión por un administrador."
                llPanelCupos.visibility = View.GONE
                return
            }
            "RECHAZADO" -> {
                tvAviso.visibility = View.VISIBLE
                tvAviso.text = "Cuenta rechazada: ${p.motivoRechazo ?: ""}\n" +
                        "Vehículo: ${v.patente} · Documentos cargados: $documentosCount"
                llPanelCupos.visibility = View.GONE
                return
            }
        }

        tvAviso.visibility = View.GONE
        llPanelCupos.visibility = View.VISIBLE

        val gpsTexto = if (ubicacion.tieneGpsReal) {
            "GPS activo (${"%.4f".format(ubicacion.lat)}, ${"%.4f".format(ubicacion.lon)})"
        } else {
            "GPS en espera"
        }

        actualizandoUi = true
        tvInfoVehiculo.text = "${p.nombre} · ${v.patente} (${v.modelo})\nDocs: $documentosCount · $gpsTexto"
        tvEstadoLinea.text = if (v.enLinea) "En línea" else "Fuera de línea"
        swEnLinea.isChecked = v.enLinea
        tvCupos.text = v.cuposLibres.toString()
        swMaletero.isChecked = v.maletero
        actualizandoUi = false

        actualizarMapa()

        llPedidos.removeAllViews()
        if (pedidos.isEmpty()) {
            llPedidos.addView(TextView(this).apply { text = "No hay reservas activas en este momento." })
            return
        }

        val colorTarjeta = ContextCompat.getColor(this, R.color.brand_blanco)
        val colorTexto = ContextCompat.getColor(this, R.color.brand_negro)
        val colorRojo = ContextCompat.getColor(this, R.color.brand_rojo)

        pedidos.forEach { r ->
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
                text = "Destino: ${r.destino} · Pasajero: ${r.pasajero.nombre}"
                textSize = 16f
                setTextColor(colorTexto)
            })
            tarjeta.addView(TextView(this).apply {
                text = "Asientos: ${r.asientos} · Monto: ${formatearPesos(r.monto)} " +
                        if (r.pagada) "(Pagado)" else "(Por cobrar)"
                setTextColor(colorTexto)
            })

            val botones = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 16, 0, 0)
            }

            botones.addView(Button(this).apply {
                text = "Finalizar"
                setOnClickListener {
                    confirmar(
                        "Finalizar viaje",
                        "¿Confirmas que llegaste al destino (${r.destino})?",
                        "Finalizar"
                    ) { finalizarViaje(r) }
                }
            })

            if (!r.pagada) {
                botones.addView(Button(this).apply {
                    text = "Cobré efectivo"
                    setOnClickListener {
                        confirmar(
                            "Registrar cobro",
                            "¿Confirmas que recibiste ${formatearPesos(r.monto)} en efectivo?",
                            "Confirmar cobro"
                        ) { registrarEfectivo(r) }
                    }
                })
            }

            tarjeta.addView(botones)

            tarjeta.addView(Button(this).apply {
                text = "ALERTA SOS"
                setTextColor(android.graphics.Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(colorRojo)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.topMargin = 12
                layoutParams = params
                setOnClickListener {
                    Sos.confirmar(
                        context = this@ConductorActivity,
                        scope = lifecycleScope,
                        ubicacion = ubicacion,
                        reservaId = r.id,
                        descripcion = "la reserva de ${r.pasajero.nombre} (${r.destino})",
                        onError = { tvError.text = it }
                    )
                }
            })

            llPedidos.addView(tarjeta)
        }
    }
}