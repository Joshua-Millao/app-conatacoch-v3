
package cl.example.conatacoch.data

import com.google.gson.annotations.SerializedName

data class RegistroIn(val nombre: String, val email: String, val password: String, val rol: String)
data class LoginIn(val username: String, val password: String)
data class RefreshIn(val refresh: String)
data class TokenOut(val access: String, val refresh: String)

data class Perfil(
    val id: Long,
    val nombre: String,
    val rol: String,
    @SerializedName("estado_validacion") val estadoValidacion: String?,
    @SerializedName("motivo_rechazo") val motivoRechazo: String?
)

data class Vehiculo(
    val id: Long = 0,
    val patente: String? = null,
    val modelo: String? = null,
    val capacidad: Int? = null,
    @SerializedName("cupos_libres") val cuposLibres: Int = 0,
    val maletero: Boolean = false,
    @SerializedName("en_linea") val enLinea: Boolean = false
)

data class EstadoIn(
    @SerializedName("en_linea") val enLinea: Boolean? = null,
    @SerializedName("cupos_libres") val cuposLibres: Int? = null,
    val maletero: Boolean? = null,
    val lat: Double? = null,
    val lon: Double? = null
)

data class VehiculoPub(
    val id: Long,
    val patente: String,
    val modelo: String,
    @SerializedName("cupos_libres") val cuposLibres: Int,
    val maletero: Boolean,
    val lat: Double?,
    val lon: Double?,
    val conductor: String
)

data class ReservaIn(
    val vehiculo: Long,
    val asientos: Int,
    val destino: String,
    @SerializedName("origen_lat") val origenLat: Double? = null,
    @SerializedName("origen_lon") val origenLon: Double? = null
)

data class Reserva(
    val id: Long,
    val estado: String,
    val asientos: Int,
    val destino: String,
    val patente: String,
    val modelo: String,
    val conductor: String,
    val monto: Int,
    val pagada: Boolean,
    @SerializedName("vehiculo_lat") val vehiculoLat: Double? = null,
    @SerializedName("vehiculo_lon") val vehiculoLon: Double? = null,
    @SerializedName("origen_lat") val origenLat: Double? = null,
    @SerializedName("origen_lon") val origenLon: Double? = null
)

data class PagoIn(val medio: String, val token: String)
data class PagoOut(val comprobante: String, val monto: Int)

data class VehiculoIn(
    val patente: String,
    val modelo: String,
    val capacidad: Int
)

data class DocumentoOut(
    val id: Long,
    val tipo: String,
    @SerializedName("nombre_archivo") val nombreArchivo: String,
    @SerializedName("subido_en") val subidoEn: String
)

data class SosIn(
    val reserva: Long,
    val lat: Double,
    val lon: Double
)