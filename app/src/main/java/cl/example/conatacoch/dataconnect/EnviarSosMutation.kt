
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



public interface EnviarSosMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      EnviarSosMutation.Data,
      EnviarSosMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val reservaId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val lat: Double,
  
    val lon: Double,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val alertaSos_insert: AlertaSosKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "EnviarSOS"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun EnviarSosMutation.ref(
  
    reservaId: java.util.UUID,lat: Double,lon: Double,

  
  
): com.google.firebase.dataconnect.MutationRef<
    EnviarSosMutation.Data,
    EnviarSosMutation.Variables
  > =
  ref(
    
      EnviarSosMutation.Variables(
        reservaId=reservaId,lat=lat,lon=lon,
  
      )
    
  )

public suspend fun EnviarSosMutation.execute(

  
    
      reservaId: java.util.UUID,lat: Double,lon: Double,

  

  ): com.google.firebase.dataconnect.MutationResult<
    EnviarSosMutation.Data,
    EnviarSosMutation.Variables
  > =
  ref(
    
      reservaId=reservaId,lat=lat,lon=lon,
  
    
  ).execute()


