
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


public interface MiPerfilQuery :
    com.google.firebase.dataconnect.generated.GeneratedQuery<
      ExampleConnector,
      MiPerfilQuery.Data,
      Unit
    >
{
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val perfil: Perfil?,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Perfil(
  
    val id: String,
  
    val nombre: String,
  
    val email: String,
  
    val rol: String,
  
    val estadoValidacion: String?,
  
    val motivoRechazo: String?,
  
  ) {
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "MiPerfil"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Unit> =
      kotlinx.serialization.serializer()
  }
}

public fun MiPerfilQuery.ref(
  
): com.google.firebase.dataconnect.QueryRef<
    MiPerfilQuery.Data,
    Unit
  > =
  ref(
    
      Unit
    
  )

public suspend fun MiPerfilQuery.execute(

  

  ): com.google.firebase.dataconnect.QueryResult<
    MiPerfilQuery.Data,
    Unit
  > =
  ref(
    
  ).execute()


  public fun MiPerfilQuery.flow(
    
    ): kotlinx.coroutines.flow.Flow<MiPerfilQuery.Data> =
    ref(
        
      ).subscribe()
      .flow
      ._flow_map { querySubscriptionResult -> querySubscriptionResult.result.getOrNull() }
      ._flow_filterNotNull()
      ._flow_map { it.data }

