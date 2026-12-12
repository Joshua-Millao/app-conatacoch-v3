
@file:Suppress(
  "KotlinRedundantDiagnosticSuppress",
  "PropertyName",
  "MayBeConstant",
  "RedundantVisibilityModifier",
  "RedundantCompanionReference",
  "RemoveEmptyClassBody",
  "SpellCheckingInspection",
  "unused",
)

package cl.example.conatacoch.dataconnect



public interface FinalizarReservaMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      FinalizarReservaMutation.Data,
      FinalizarReservaMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val reservaId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val vehiculoId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val asientos: Int,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val reserva_update: ReservaKey?,
  
    val vehiculo_update: VehiculoKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "FinalizarReserva"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun FinalizarReservaMutation.ref(
  
    reservaId: java.util.UUID,vehiculoId: java.util.UUID,asientos: Int,

  
  
): com.google.firebase.dataconnect.MutationRef<
    FinalizarReservaMutation.Data,
    FinalizarReservaMutation.Variables
  > =
  ref(
    
      FinalizarReservaMutation.Variables(
        reservaId=reservaId,vehiculoId=vehiculoId,asientos=asientos,
  
      )
    
  )

public suspend fun FinalizarReservaMutation.execute(

  
    
      reservaId: java.util.UUID,vehiculoId: java.util.UUID,asientos: Int,

  

  ): com.google.firebase.dataconnect.MutationResult<
    FinalizarReservaMutation.Data,
    FinalizarReservaMutation.Variables
  > =
  ref(
    
      reservaId=reservaId,vehiculoId=vehiculoId,asientos=asientos,
  
    
  ).execute()


