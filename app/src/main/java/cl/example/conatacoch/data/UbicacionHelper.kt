package cl.example.conatacoch.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat

class UbicacionHelper(private val context: Context) {

    var lat: Double = 0.0
        private set
    var lon: Double = 0.0
        private set
    var tieneGpsReal: Boolean = false
        private set

    private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var alActualizar: (() -> Unit)? = null

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            actualizarUbicacion(location)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    private fun actualizarUbicacion(location: Location) {
        val cambio = !tieneGpsReal || lat != location.latitude || lon != location.longitude
        lat = location.latitude
        lon = location.longitude
        tieneGpsReal = true
        if (cambio) alActualizar?.invoke()
    }

    fun tienePermiso(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun iniciar(onUpdate: (() -> Unit)? = null) {
        alActualizar = onUpdate
        if (!tienePermiso()) return

        val proveedores = mutableListOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            proveedores.add(0, LocationManager.FUSED_PROVIDER)
        }

        var mejor: Location? = null

        for (p in proveedores) {
            try {
                val ultima = manager.getLastKnownLocation(p)
                if (ultima != null && (mejor == null || ultima.time > mejor.time)) {
                    mejor = ultima
                }
                if (manager.isProviderEnabled(p)) {
                    manager.requestLocationUpdates(p, 2000L, 0f, listener)
                }
            } catch (_: Exception) {
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val proveedorActivo = when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        manager.isProviderEnabled(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }
            if (proveedorActivo != null) {
                try {
                    manager.getCurrentLocation(
                        proveedorActivo,
                        null,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        if (loc != null) actualizarUbicacion(loc)
                    }
                } catch (_: Exception) {
                }
            }
        }

        mejor?.let {
            lat = it.latitude
            lon = it.longitude
            tieneGpsReal = true
        }
    }

    fun detener() {
        alActualizar = null
        try {
            manager.removeUpdates(listener)
        } catch (_: Exception) {
        }
    }

    /** Coordenadas reales del dispositivo, o null si no hay GPS. Nunca devuelve valores por defecto. */
    fun coordenadas(): Pair<Double, Double>? =
        if (tieneGpsReal) Pair(lat, lon) else null

    fun distanciaMetrosHasta(destLat: Double, destLon: Double): Float {
        val resultado = FloatArray(1)
        Location.distanceBetween(lat, lon, destLat, destLon, resultado)
        return resultado[0]
    }
}