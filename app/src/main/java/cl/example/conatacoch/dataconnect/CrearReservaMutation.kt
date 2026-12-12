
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



public interface CrearReservaMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CrearReservaMutation.Data,
      CrearReservaMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val vehiculoId: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val asientos: Int,
  
    val destino: String,
  
    val monto: Int,
  
    val origenLat: com.google.firebase.dataconnect.OptionalVariable<Double?>,
  
    val origenLon: com.google.firebase.dataconnect.OptionalVariable<Double?>,
  
  ) {
    
    
      
      @kotlin.DslMarker public annotation class BuilderDsl

      
      @BuilderDsl
      public interface Builder {
        public var vehiculoId: java.util.UUID
        public var asientos: Int
        public var destino: String
        public var monto: Int
        public var origenLat: Double?
        public var origenLon: Double?
        
      }

      public companion object {
        
        @Suppress("NAME_SHADOWING")
        public fun build(
          vehiculoId: java.util.UUID,asientos: Int,destino: String,monto: Int,
          block_: Builder.() -> Unit
        ): Variables {
          var vehiculoId= vehiculoId
            var asientos= asientos
            var destino= destino
            var monto= monto
            var origenLat: com.google.firebase.dataconnect.OptionalVariable<Double?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            var origenLon: com.google.firebase.dataconnect.OptionalVariable<Double?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            

          return object : Builder {
            override var vehiculoId: java.util.UUID
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { vehiculoId = value_ }
              
            override var asientos: Int
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { asientos = value_ }
              
            override var destino: String
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { destino = value_ }
              
            override var monto: Int
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { monto = value_ }
              
            override var origenLat: Double?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { origenLat = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            override var origenLon: Double?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { origenLon = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            
          }.apply(block_)
          .let {
            Variables(
              vehiculoId=vehiculoId,asientos=asientos,destino=destino,monto=monto,origenLat=origenLat,origenLon=origenLon,
            )
          }
        }
      }
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val query: Query?,
  
    val vehiculo_update: VehiculoKey?,
  
    val reserva_insert: ReservaKey,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Query(
  
    val vehiculo: Vehiculo?,
  
  ) {
    
      
        @kotlinx.serialization.Serializable
  public data class Vehiculo(
  
    val id: @kotlinx.serialization.Serializable(with = com.google.firebase.dataconnect.serializers.UUIDSerializer::class) java.util.UUID,
  
    val enLinea: Boolean,
  
    val cuposLibres: Int,
  
  ) {
    
    
  }
      
    
    
  }
      
    
    
  }
  

  public companion object {
    public val operationName: String = "CrearReserva"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CrearReservaMutation.ref(
  
    vehiculoId: java.util.UUID,asientos: Int,destino: String,monto: Int,

  
    block_: CrearReservaMutation.Variables.Builder.() -> Unit = {}
  
): com.google.firebase.dataconnect.MutationRef<
    CrearReservaMutation.Data,
    CrearReservaMutation.Variables
  > =
  ref(
    
      CrearReservaMutation.Variables.build(
        vehiculoId=vehiculoId,asientos=asientos,destino=destino,monto=monto,
  
    block_
      )
    
  )

public suspend fun CrearReservaMutation.execute(

  
    
      vehiculoId: java.util.UUID,asientos: Int,destino: String,monto: Int,

  
    block_: CrearReservaMutation.Variables.Builder.() -> Unit = {}

  ): com.google.firebase.dataconnect.MutationResult<
    CrearReservaMutation.Data,
    CrearReservaMutation.Variables
  > =
  ref(
    
      vehiculoId=vehiculoId,asientos=asientos,destino=destino,monto=monto,
  
    block_
    
  ).execute()


