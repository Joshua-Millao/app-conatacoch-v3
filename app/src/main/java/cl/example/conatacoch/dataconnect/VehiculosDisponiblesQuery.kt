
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


public interface VehiculosDisponiblesQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      VehiculosDisponiblesQuery.Data,
      VehiculosDisponiblesQuery.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val asientos: Int,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val vehiculos: List<VehiculosItem>,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class VehiculosItem(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val patente: String,
  
    val modelo: String,
  
    val cuposLibres: Int,
  
    val maletero: Boolean,
  
    val lat: Double?,
  
    val lon: Double?,
  
    val conductor: Conductor,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Conductor(
  
    val id: String,
  
    val nombre: String,
  
  ) {
    
    
  }
      
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "VehiculosDisponibles"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun VehiculosDisponiblesQuery.ref(
  
    asientos: Int,

  
  
): com.google.firebase.dataconnect.QueryRef<
    VehiculosDisponiblesQuery.Data,
    VehiculosDisponiblesQuery.Variables
  > =
  ref(
    
      VehiculosDisponiblesQuery.Variables(
        asientos=asientos,
  
      )
    
  )

public suspend fun VehiculosDisponiblesQuery.execute(

  
    
      asientos: Int,

  

  ): com.google.firebase.dataconnect.QueryResult<
    VehiculosDisponiblesQuery.Data,
    VehiculosDisponiblesQuery.Variables
  > =
  ref(
    
      asientos=asientos,
  
    
  ).execute()


  public fun VehiculosDisponiblesQuery.flow(
    
      asientos: Int,

  
    
    ): kotlinx.coroutines.flow.Flow<VehiculosDisponiblesQuery.Data> =
    ref(
        
          asientos=asientos,
  
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }

