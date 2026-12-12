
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



public interface ActualizarEstadoVehiculoMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      ActualizarEstadoVehiculoMutation.Data,
      ActualizarEstadoVehiculoMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val vehiculoId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val enLinea: com.google.firebase.dataconnect.OptionalVariable<Boolean?>,
  
    val cuposLibres: com.google.firebase.dataconnect.OptionalVariable<Int?>,
  
    val maletero: com.google.firebase.dataconnect.OptionalVariable<Boolean?>,
  
    val lat: com.google.firebase.dataconnect.OptionalVariable<Double?>,
  
    val lon: com.google.firebase.dataconnect.OptionalVariable<Double?>,
  
  ) {
    
    
      
      @kotlin.DslMarker public annotation class BuilderDsl

      
      @BuilderDsl
      public interface Builder {
        public var vehiculoId: java.util.UUID
        public var enLinea: Boolean?
        public var cuposLibres: Int?
        public var maletero: Boolean?
        public var lat: Double?
        public var lon: Double?
        
      }

      public companion object {
        
        @Suppress("NAME_SHADOWING")
        public fun build(
          vehiculoId: java.util.UUID,
          block_: Builder.() -> Unit
        ): Variables {
          var vehiculoId= vehiculoId
            var enLinea: com.google.firebase.dataconnect.OptionalVariable<Boolean?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var cuposLibres: com.google.firebase.dataconnect.OptionalVariable<Int?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var maletero: com.google.firebase.dataconnect.OptionalVariable<Boolean?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var lat: com.google.firebase.dataconnect.OptionalVariable<Double?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var lon: com.google.firebase.dataconnect.OptionalVariable<Double?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            

          return object : Builder {
            override var vehiculoId: java.util.UUID
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { vehiculoId = value_ }
              
            override var enLinea: Boolean?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { enLinea = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var cuposLibres: Int?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { cuposLibres = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var maletero: Boolean?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { maletero = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var lat: Double?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { lat = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var lon: Double?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { lon = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            
          }.apply(block_)
          .let {
            Variables(
              vehiculoId=vehiculoId,enLinea=enLinea,cuposLibres=cuposLibres,maletero=maletero,lat=lat,lon=lon,
            )
          }
        }
      }
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val vehiculo_update: VehiculoKey?,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "ActualizarEstadoVehiculo"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun ActualizarEstadoVehiculoMutation.ref(
  
    vehiculoId: java.util.UUID,

  
    block_: ActualizarEstadoVehiculoMutation.Variables.Builder.() -> Unit = {}
  
): com.google.firebase.dataconnect.MutationRef<
    ActualizarEstadoVehiculoMutation.Data,
    ActualizarEstadoVehiculoMutation.Variables
  > =
  ref(
    
      ActualizarEstadoVehiculoMutation.Variables.build(
        vehiculoId=vehiculoId,
  
    block_
      )
    
  )

public suspend fun ActualizarEstadoVehiculoMutation.execute(

  
    
      vehiculoId: java.util.UUID,

  
    block_: ActualizarEstadoVehiculoMutation.Variables.Builder.() -> Unit = {}

  ): com.google.firebase.dataconnect.MutationResult<
    ActualizarEstadoVehiculoMutation.Data,
    ActualizarEstadoVehiculoMutation.Variables
  > =
  ref(
    
      vehiculoId=vehiculoId,
  
    block_
    
  ).execute()


