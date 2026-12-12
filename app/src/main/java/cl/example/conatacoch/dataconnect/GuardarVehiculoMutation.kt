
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



public interface GuardarVehiculoMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      GuardarVehiculoMutation.Data,
      GuardarVehiculoMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val patente: String,
  
    val modelo: String,
  
    val capacidad: Int,
  
  ) {
    
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val vehiculo_insert: VehiculoKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "GuardarVehiculo"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun GuardarVehiculoMutation.ref(
  
    patente: String,modelo: String,capacidad: Int,

  
  
): com.google.firebase.dataconnect.MutationRef<
    GuardarVehiculoMutation.Data,
    GuardarVehiculoMutation.Variables
  > =
  ref(
    
      GuardarVehiculoMutation.Variables(
        patente=patente,modelo=modelo,capacidad=capacidad,
  
      )
    
  )

public suspend fun GuardarVehiculoMutation.execute(

  
    
      patente: String,modelo: String,capacidad: Int,

  

  ): com.google.firebase.dataconnect.MutationResult<
    GuardarVehiculoMutation.Data,
    GuardarVehiculoMutation.Variables
  > =
  ref(
    
      patente=patente,modelo=modelo,capacidad=capacidad,
  
    
  ).execute()


