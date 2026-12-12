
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


public interface PedidosConductorQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      PedidosConductorQuery.Data,
      PedidosConductorQuery.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val vehiculoId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
  ) {
    
    
  }
  

  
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
  
    val pasajero: Pasajero,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Pasajero(
  
    val nombre: String,
  
  ) {
    
    
  }
      
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "PedidosConductor"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun PedidosConductorQuery.ref(
  
    vehiculoId: java.util.UUID,

  
  
): com.google.firebase.dataconnect.QueryRef<
    PedidosConductorQuery.Data,
    PedidosConductorQuery.Variables
  > =
  ref(
    
      PedidosConductorQuery.Variables(
        vehiculoId=vehiculoId,
  
      )
    
  )

public suspend fun PedidosConductorQuery.execute(

  
    
      vehiculoId: java.util.UUID,

  

  ): com.google.firebase.dataconnect.QueryResult<
    PedidosConductorQuery.Data,
    PedidosConductorQuery.Variables
  > =
  ref(
    
      vehiculoId=vehiculoId,
  
    
  ).execute()


  public fun PedidosConductorQuery.flow(
    
      vehiculoId: java.util.UUID,

  
    
    ): kotlinx.coroutines.flow.Flow<PedidosConductorQuery.Data> =
    ref(
        
          vehiculoId=vehiculoId,
  
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }

