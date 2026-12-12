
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


public interface ReservaActivaQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      ReservaActivaQuery.Data,
      Unit
    >
{
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val reservas: List<ReservasItem>,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class ReservasItem(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val estado: String,
  
    val asientos: Int,
  
    val destino: String,
  
    val monto: Int,
  
    val pagada: Boolean,
  
    val origenLat: Double?,
  
    val origenLon: Double?,
  
    val vehiculo: Vehiculo,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Vehiculo(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val patente: String,
  
    val modelo: String,
  
    val lat: Double?,
  
    val lon: Double?,
  
    val conductor: Conductor,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Conductor(
  
    val nombre: String,
  
  ) {
    
    
  }
      
    
    
  }
      
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "ReservaActiva"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Unit> =
      kotlinx.serialization.serializer()
  }
}

public fun ReservaActivaQuery.ref(
  
): com.google.firebase.dataconnect.QueryRef<
    ReservaActivaQuery.Data,
    Unit
  > =
  ref(
    
      Unit
    
  )

public suspend fun ReservaActivaQuery.execute(

  

  ): com.google.firebase.dataconnect.QueryResult<
    ReservaActivaQuery.Data,
    Unit
  > =
  ref(
    
  ).execute()


  public fun ReservaActivaQuery.flow(
    
    ): kotlinx.coroutines.flow.Flow<ReservaActivaQuery.Data> =
    ref(
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }

