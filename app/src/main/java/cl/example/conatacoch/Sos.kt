package cl.example.conatacoch

import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleCoroutineScope
import cl.example.conatacoch.data.FirebaseRepo
import cl.example.conatacoch.data.UbicacionHelper
import kotlinx.coroutines.launch
import java.util.UUID

/** Flujo único de alerta SOS para conductor y pasajero. Nunca envía coordenadas inventadas. */
object Sos {
    fun confirmar(
        context: Context,
        scope: LifecycleCoroutineScope,
        ubicacion: UbicacionHelper,
        reservaId: UUID,
        descripcion: String,
        onError: (String) -> Unit
    ) {
        val coords = ubicacion.coordenadas()
        if (coords == null) {
            AlertDialog.Builder(context)
                .setTitle("Sin ubicación GPS")
                .setMessage(
                    "No podemos enviar tu ubicación todavía. " +
                            "Si estás en peligro, llama al 133 (Carabineros), 132 (Bomberos) o 131 (Ambulancia)."
                )
                .setPositiveButton("Entendido", null)
                .show()
            return
        }

        AlertDialog.Builder(context)
            .setTitle("Enviar alerta SOS")
            .setMessage("Se enviará tu ubicación actual para $descripcion. ¿Confirmar?")
            .setPositiveButton("Enviar SOS") { _, _ ->
                scope.launch {
                    FirebaseRepo.enviarAlertaSos(reservaId, coords.first, coords.second)
                        .onSuccess {
                            Toast.makeText(context, "Alerta SOS enviada", Toast.LENGTH_LONG).show()
                        }
                        .onFailure { error ->
                            onError(
                                error.localizedMessage
                                    ?: "No se pudo enviar el SOS. Llama al 133 o al 131."
                            )
                        }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}