package cl.example.conatacoch.data

import cl.example.conatacoch.dataconnect.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

data class DocumentoConductor(
    val id: String,
    val tipo: String,
    val nombreArchivo: String,
    val mimeType: String,
    val tamanoKb: Int,
    val subidoEn: Long
)

object FirebaseRepo {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: ExampleConnector by lazy { ExampleConnector.instance }
    private val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance("datacoch")
    }

    private suspend fun <T> enIo(bloque: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(bloque())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun haySesionActiva(): Boolean = auth.currentUser != null

    fun cerrarSesion() {
        auth.signOut()
    }

    suspend fun registrarUsuario(
        nombre: String,
        email: String,
        password: String,
        rol: String
    ): Result<MiPerfilQuery.Data.Perfil?> = enIo {
        auth.createUserWithEmailAndPassword(email.trim(), password).await()

        val rolNormalizado = rol.uppercase()
        val estadoInicial = if (rolNormalizado == "CONDUCTOR") "PENDIENTE" else null

        db.crearPerfil.execute(
            nombre = nombre.trim(),
            email = email.trim().lowercase(),
            rol = rolNormalizado
        ) {
            estadoValidacion = estadoInicial
        }

        db.miPerfil.execute().data.perfil
    }

    suspend fun iniciarSesion(
        email: String,
        password: String
    ): Result<MiPerfilQuery.Data.Perfil?> = enIo {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        db.miPerfil.execute().data.perfil
    }

    suspend fun obtenerMiPerfil(): Result<MiPerfilQuery.Data.Perfil?> = enIo {
        db.miPerfil.execute().data.perfil
    }

    suspend fun guardarVehiculo(
        patente: String,
        modelo: String,
        capacidad: Int
    ): Result<Unit> = enIo {
        db.guardarVehiculo.execute(
            patente = patente.trim().uppercase(),
            modelo = modelo.trim(),
            capacidad = capacidad
        )
    }

    suspend fun obtenerMiVehiculo(): Result<MiVehiculoQuery.Data.VehiculosItem?> = enIo {
        db.miVehiculo.execute().data.vehiculos.firstOrNull()
    }

    suspend fun actualizarEstadoVehiculo(
        vehiculoId: UUID,
        enLinea: Boolean? = null,
        cuposLibres: Int? = null,
        maletero: Boolean? = null,
        lat: Double? = null,
        lon: Double? = null
    ): Result<Unit> = enIo {
        db.actualizarEstadoVehiculo.execute(vehiculoId = vehiculoId) {
            if (enLinea != null) this.enLinea = enLinea
            if (cuposLibres != null) this.cuposLibres = cuposLibres
            if (maletero != null) this.maletero = maletero
            if (lat != null) this.lat = lat
            if (lon != null) this.lon = lon
        }
    }

    suspend fun listarVehiculosDisponibles(
        asientos: Int
    ): Result<List<VehiculosDisponiblesQuery.Data.VehiculosItem>> = enIo {
        db.vehiculosDisponibles.execute(asientos = asientos).data.vehiculos
    }

    suspend fun obtenerReservaActiva(): Result<ReservaActivaQuery.Data.ReservasItem?> = enIo {
        db.reservaActiva.execute().data.reservas.firstOrNull()
    }

    suspend fun obtenerPedidosConductor(
        vehiculoId: UUID
    ): Result<List<PedidosConductorQuery.Data.ReservasItem>> = enIo {
        db.pedidosConductor.execute(vehiculoId = vehiculoId).data.reservas
    }

    suspend fun crearReserva(
        vehiculoId: UUID,
        asientos: Int,
        destino: String,
        origenLat: Double?,
        origenLon: Double?
    ): Result<Unit> = enIo {
        db.crearReserva.execute(
            vehiculoId = vehiculoId,
            asientos = asientos,
            destino = destino.trim(),
            monto = 1000 * asientos
        ) {
            if (origenLat != null) this.origenLat = origenLat
            if (origenLon != null) this.origenLon = origenLon
        }
    }

    suspend fun finalizarReserva(
        reservaId: UUID,
        vehiculoId: UUID,
        asientos: Int
    ): Result<Unit> = enIo {
        db.finalizarReserva.execute(
            reservaId = reservaId,
            vehiculoId = vehiculoId,
            asientos = asientos
        )
    }

    suspend fun registrarPago(
        reservaId: UUID,
        medio: String,
        monto: Int
    ): Result<String> = enIo {
        val tokenUnico = UUID.randomUUID().toString()
        val comprobante = "CONA-${tokenUnico.take(8).uppercase()}"

        db.registrarPago.execute(
            reservaId = reservaId,
            medio = medio.uppercase(),
            token = tokenUnico,
            comprobante = comprobante,
            monto = monto
        )
        comprobante
    }

    suspend fun enviarAlertaSos(
        reservaId: UUID,
        lat: Double,
        lon: Double
    ): Result<Unit> = enIo {
        db.enviarSos.execute(
            reservaId = reservaId,
            lat = lat,
            lon = lon
        )
    }

    suspend fun subirDocumentoConductor(
        tipo: String,
        nombreArchivo: String,
        mimeType: String,
        bytes: ByteArray
    ): Result<DocumentoConductor> = enIo {
        val uid = auth.currentUser?.uid ?: error("No hay sesión activa")
        if (bytes.size > 800 * 1024) {
            error("El archivo supera los 800 KB permitidos por Firestore.")
        }

        val docId = "${uid}_${tipo}"
        val ahora = System.currentTimeMillis()
        val tamanoKb = (bytes.size / 1024).coerceAtLeast(1)

        val datos = hashMapOf(
            "conductorId" to uid,
            "tipo" to tipo,
            "nombreArchivo" to nombreArchivo,
            "mimeType" to mimeType,
            "tamanoKb" to tamanoKb,
            "subidoEn" to ahora,
            "archivo" to Blob.fromBytes(bytes)
        )

        firestore.collection("documentos_conductor")
            .document(docId)
            .set(datos)
            .await()

        DocumentoConductor(
            id = docId,
            tipo = tipo,
            nombreArchivo = nombreArchivo,
            mimeType = mimeType,
            tamanoKb = tamanoKb,
            subidoEn = ahora
        )
    }

    suspend fun obtenerMisDocumentos(): Result<List<DocumentoConductor>> = enIo {
        val uid = auth.currentUser?.uid ?: error("No hay sesión activa")
        val snap = firestore.collection("documentos_conductor")
            .whereEqualTo("conductorId", uid)
            .get()
            .await()

        snap.documents.map { doc ->
            DocumentoConductor(
                id = doc.id,
                tipo = doc.getString("tipo") ?: "",
                nombreArchivo = doc.getString("nombreArchivo") ?: "",
                mimeType = doc.getString("mimeType") ?: "",
                tamanoKb = (doc.getLong("tamanoKb") ?: 0L).toInt(),
                subidoEn = doc.getLong("subidoEn") ?: 0L
            )
        }.sortedByDescending { it.subidoEn }
    }
}