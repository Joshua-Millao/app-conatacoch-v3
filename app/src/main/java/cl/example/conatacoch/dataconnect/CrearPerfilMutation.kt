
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



public interface CrearPerfilMutation :
    com.google.firebase.dataconnect.generated.GeneratedMutation<
      ExampleConnector,
      CrearPerfilMutation.Data,
      CrearPerfilMutation.Variables
    >
{
  
    @kotlinx.serialization.Serializable
  public data class Variables(
  
    val nombre: String,
  
    val email: String,
  
    val rol: String,
  
    val estadoValidacion: com.google.firebase.dataconnect.OptionalVariable<String?>,
  
  ) {
    
    
      
      @kotlin.DslMarker public annotation class BuilderDsl

      
      @BuilderDsl
      public interface Builder {
        public var nombre: String
        public var email: String
        public var rol: String
        public var estadoValidacion: String?
        
      }

      public companion object {
        
        @Suppress("NAME_SHADOWING")
        public fun build(
          nombre: String,email: String,rol: String,
          block_: Builder.() -> Unit
        ): Variables {
          var nombre= nombre
            var email= email
            var rol= rol
            var estadoValidacion: com.google.firebase.dataconnect.OptionalVariable<String?> =
                com.google.firebase.dataconnect.OptionalVariable.Undefined
            

          return object : Builder {
            override var nombre: String
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { nombre = value_ }
              
            override var email: String
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { email = value_ }
              
            override var rol: String
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { rol = value_ }
              
            override var estadoValidacion: String?
              get() = throw UnsupportedOperationException("getting builder values is not supported")
              set(value_) { estadoValidacion = com.google.firebase.dataconnect.OptionalVariable.Value(value_) }
              
            
          }.apply(block_)
          .let {
            Variables(
              nombre=nombre,email=email,rol=rol,estadoValidacion=estadoValidacion,
            )
          }
        }
      }
    
  }
  

  
    @kotlinx.serialization.Serializable
  public data class Data(
  
    val perfil_upsert: PerfilKey,
  
  ) {
    
    
  }
  

  public companion object {
    public val operationName: String = "CrearPerfil"

    public val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data> =
      kotlinx.serialization.serializer()

    public val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables> =
      kotlinx.serialization.serializer()
  }
}

public fun CrearPerfilMutation.ref(
  
    nombre: String,email: String,rol: String,

  
    block_: CrearPerfilMutation.Variables.Builder.() -> Unit = {}
  
): com.google.firebase.dataconnect.MutationRef<
    CrearPerfilMutation.Data,
    CrearPerfilMutation.Variables
  > =
  ref(
    
      CrearPerfilMutation.Variables.build(
        nombre=nombre,email=email,rol=rol,
  
    block_
      )
    
  )

public suspend fun CrearPerfilMutation.execute(

  
    
      nombre: String,email: String,rol: String,

  
    block_: CrearPerfilMutation.Variables.Builder.() -> Unit = {}

  ): com.google.firebase.dataconnect.MutationResult<
    CrearPerfilMutation.Data,
    CrearPerfilMutation.Variables
  > =
  ref(
    
      nombre=nombre,email=email,rol=rol,
  
    block_
    
  ).execute()


