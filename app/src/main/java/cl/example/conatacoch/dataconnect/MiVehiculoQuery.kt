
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


import kotlinx.coroutines.flow.filterNotNull as _flow_filterNotNull
import kotlinx.coroutines.flow.map as _flow_map


public interface MiVehiculoQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      MiVehiculoQuery.Data,
      Unit
    >
{
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val vehiculos: List<VehiculosItem>,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class VehiculosItem(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val patente: String,
  
    val modelo: String,
  
    val capacidad: Int,
  
    val cuposLibres: Int,
  
    val maletero: Boolean,
  
    val enLinea: Boolean,
  
    val lat: Double?,
  
    val lon: Double?,
  
  ) {
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "MiVehiculo"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Unit> =
      kotlinx.serialization.serializer()
  }
}

public fun MiVehiculoQuery.ref(
  
): com.google.firebase.dataconnect.QueryRef<
    MiVehiculoQuery.Data,
    Unit
  > =
  ref(
    
      Unit
    
  )

public suspend fun MiVehiculoQuery.execute(

  

  ): com.google.firebase.dataconnect.QueryResult<
    MiVehiculoQuery.Data,
    Unit
  > =
  ref(
    
  ).execute()


  public fun MiVehiculoQuery.flow(
    
    ): kotlinx.coroutines.flow.Flow<MiVehiculoQuery.Data> =
    ref(
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }

