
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



public interface RegistrarPagoMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      RegistrarPagoMutation.Data,
      RegistrarPagoMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val reservaId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val medio: String,
  
    val token: String,
  
    val comprobante: String,
  
    val monto: Int,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val pago_insert: PagoKey,
  
    val reserva_update: ReservaKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "RegistrarPago"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun RegistrarPagoMutation.ref(
  
    reservaId: java.util.UUID,medio: String,token: String,comprobante: String,monto: Int,

  
  
): com.google.firebase.dataconnect.MutationRef<
    RegistrarPagoMutation.Data,
    RegistrarPagoMutation.Variables
  > =
  ref(
    
      RegistrarPagoMutation.Variables(
        reservaId=reservaId,medio=medio,token=token,comprobante=comprobante,monto=monto,
  
      )
    
  )

public suspend fun RegistrarPagoMutation.execute(

  
    
      reservaId: java.util.UUID,medio: String,token: String,comprobante: String,monto: Int,

  

  ): com.google.firebase.dataconnect.MutationResult<
    RegistrarPagoMutation.Data,
    RegistrarPagoMutation.Variables
  > =
  ref(
    
      reservaId=reservaId,medio=medio,token=token,comprobante=comprobante,monto=monto,
  
    
  ).execute()


