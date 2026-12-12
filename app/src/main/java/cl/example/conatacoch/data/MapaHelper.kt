package cl.example.conatacoch.data

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import cl.example.conatacoch.R
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

data class MarcadorMapa(
    val lat: Double,
    val lon: Double,
    val titulo: String,
    val detalle: String = "",
    val iconoRes: Int = R.drawable.pin_colectivo
)

object MapaHelper {

    // Solo para encuadre inicial de cámara cuando aún no hay fix GPS
    private const val LAT_CAMARA_INICIAL = -33.610
    private const val LON_CAMARA_INICIAL = -70.575

    fun init(context: Context) {
        val ctx = context.applicationContext
        val cfg = Configuration.getInstance()
        cfg.load(ctx, ctx.getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE))
        cfg.userAgentValue = ctx.packageName
        cfg.osmdroidBasePath = File(ctx.cacheDir, "osmdroid")
        cfg.osmdroidTileCache = File(cfg.osmdroidBasePath, "tiles")
    }

    @SuppressLint("ClickableViewAccessibility")
    fun configurar(map: MapView, coordsIniciales: Pair<Double, Double>?, zoom: Double = 15.0) {
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)
        map.controller.setZoom(zoom)
        val lat = coordsIniciales?.first ?: LAT_CAMARA_INICIAL
        val lon = coordsIniciales?.second ?: LON_CAMARA_INICIAL
        map.controller.setCenter(GeoPoint(lat, lon))

        // Permite mover y hacer zoom en el mapa sin que el ScrollView intercepte el gesto
        map.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                    v.parent?.requestDisallowInterceptTouchEvent(true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    v.parent?.requestDisallowInterceptTouchEvent(false)
            }
            false
        }
    }

    fun centrar(map: MapView, lat: Double, lon: Double, zoom: Double = 16.0) {
        map.controller.setZoom(zoom)
        map.controller.animateTo(GeoPoint(lat, lon))
    }

    fun actualizarMarcadores(
        map: MapView,
        miUbicacion: Pair<Double, Double>?,
        miTitulo: String,
        miIconoRes: Int = R.drawable.pin_usuario,
        autos: List<MarcadorMapa> = emptyList()
    ) {
        map.overlays.clear()

        autos.forEach { a ->
            val m = Marker(map).apply {
                position = GeoPoint(a.lat, a.lon)
                title = a.titulo
                snippet = a.detalle
                icon = ContextCompat.getDrawable(map.context, a.iconoRes)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            }
            map.overlays.add(m)
        }

        miUbicacion?.let { (lat, lon) ->
            val mio = Marker(map).apply {
                position = GeoPoint(lat, lon)
                title = miTitulo
                icon = ContextCompat.getDrawable(map.context, miIconoRes)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            }
            map.overlays.add(mio)
        }

        map.invalidate()
    }
}