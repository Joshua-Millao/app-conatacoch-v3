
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

import com.google.firebase.dataconnect.getInstance as _fdcGetInstance
import kotlin.time.Duration.Companion.milliseconds as _milliseconds

public interface ExampleConnector : com.google.firebase.dataconnect.generated.GeneratedConnector<ExampleConnector> {
  override val dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect

  
    public val actualizarEstadoVehiculo: ActualizarEstadoVehiculoMutation
  
    public val crearPerfil: CrearPerfilMutation
  
    public val crearReserva: CrearReservaMutation
  
    public val enviarSos: EnviarSosMutation
  
    public val finalizarReserva: FinalizarReservaMutation
  
    public val guardarVehiculo: GuardarVehiculoMutation
  
    public val miPerfil: MiPerfilQuery
  
    public val miVehiculo: MiVehiculoQuery
  
    public val pedidosConductor: PedidosConductorQuery
  
    public val registrarPago: RegistrarPagoMutation
  
    public val reservaActiva: ReservaActivaQuery
  
    public val vehiculosDisponibles: VehiculosDisponiblesQuery
  

  public companion object {
    @Suppress("MemberVisibilityCanBePrivate")
    public val config: com.google.firebase.dataconnect.ConnectorConfig = com.google.firebase.dataconnect.ConnectorConfig(
      connector = "example",
      location = "southamerica-west1",
      serviceId = "conatacoch-db-e357f-service",
    )

    public fun getInstance(
      dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect
    ):ExampleConnector = synchronized(instances) {
      instances.getOrPut(dataConnect) {
        ExampleConnectorImpl(dataConnect)
      }
    }

    private val instances = java.util.WeakHashMap<com.google.firebase.dataconnect.FirebaseDataConnect, ExampleConnectorImpl>()

    
  }
}

public val ExampleConnector.Companion.instance:ExampleConnector
  get() = getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(
    config
  ))

public fun ExampleConnector.Companion.getInstance(
  settings: com.google.firebase.dataconnect.DataConnectSettings = com.google.firebase.dataconnect.DataConnectSettings()
):ExampleConnector =
  getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(config, settings))

public fun ExampleConnector.Companion.getInstance(
  app: com.google.firebase.FirebaseApp,
  settings: com.google.firebase.dataconnect.DataConnectSettings = com.google.firebase.dataconnect.DataConnectSettings()
):ExampleConnector =
  getInstance(com.google.firebase.dataconnect.FirebaseDataConnect._fdcGetInstance(app, config, settings))

private class ExampleConnectorImpl(
  override val dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect
) : ExampleConnector {
  
    override val actualizarEstadoVehiculo by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ActualizarEstadoVehiculoMutationImpl(this)
    }
  
    override val crearPerfil by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CrearPerfilMutationImpl(this)
    }
  
    override val crearReserva by lazy(LazyThreadSafetyMode.PUBLICATION) {
      CrearReservaMutationImpl(this)
    }
  
    override val enviarSos by lazy(LazyThreadSafetyMode.PUBLICATION) {
      EnviarSosMutationImpl(this)
    }
  
    override val finalizarReserva by lazy(LazyThreadSafetyMode.PUBLICATION) {
      FinalizarReservaMutationImpl(this)
    }
  
    override val guardarVehiculo by lazy(LazyThreadSafetyMode.PUBLICATION) {
      GuardarVehiculoMutationImpl(this)
    }
  
    override val miPerfil by lazy(LazyThreadSafetyMode.PUBLICATION) {
      MiPerfilQueryImpl(this)
    }
  
    override val miVehiculo by lazy(LazyThreadSafetyMode.PUBLICATION) {
      MiVehiculoQueryImpl(this)
    }
  
    override val pedidosConductor by lazy(LazyThreadSafetyMode.PUBLICATION) {
      PedidosConductorQueryImpl(this)
    }
  
    override val registrarPago by lazy(LazyThreadSafetyMode.PUBLICATION) {
      RegistrarPagoMutationImpl(this)
    }
  
    override val reservaActiva by lazy(LazyThreadSafetyMode.PUBLICATION) {
      ReservaActivaQueryImpl(this)
    }
  
    override val vehiculosDisponibles by lazy(LazyThreadSafetyMode.PUBLICATION) {
      VehiculosDisponiblesQueryImpl(this)
    }
  

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun operations(): List<com.google.firebase.dataconnect.generated.GeneratedOperation<ExampleConnector, *, *>> =
    queries() + mutations()

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun mutations(): List<com.google.firebase.dataconnect.generated.GeneratedMutation<ExampleConnector, *, *>> =
    listOf(
      actualizarEstadoVehiculo,
        crearPerfil,
        crearReserva,
        enviarSos,
        finalizarReserva,
        guardarVehiculo,
        registrarPago,
        
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun queries(): List<com.google.firebase.dataconnect.generated.GeneratedQuery<ExampleConnector, *, *>> =
    listOf(
      miPerfil,
        miVehiculo,
        pedidosConductor,
        reservaActiva,
        vehiculosDisponibles,
        
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(dataConnect: com.google.firebase.dataconnect.FirebaseDataConnect) =
    ExampleConnectorImpl(dataConnect)

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorImpl &&
    other.dataConnect == dataConnect

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorImpl",
      dataConnect,
    )

  override fun toString(): String =
    "ExampleConnectorImpl(dataConnect=$dataConnect)"
}



private open class ExampleConnectorGeneratedQueryImpl<Data, Variables>(
  override val connector: ExampleConnector,
  override val operationName: String,
  override val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
  override val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
) : com.google.firebase.dataconnect.generated.GeneratedQuery<ExampleConnector, Data, Variables> {

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(
    connector: ExampleConnector,
    operationName: String,
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
    variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewVariables> withVariablesSerializer(
    variablesSerializer: kotlinx.serialization.SerializationStrategy<NewVariables>
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewData> withDataDeserializer(
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<NewData>
  ) =
    ExampleConnectorGeneratedQueryImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorGeneratedQueryImpl<*,*> &&
    other.connector == connector &&
    other.operationName == operationName &&
    other.dataDeserializer == dataDeserializer &&
    other.variablesSerializer == variablesSerializer

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorGeneratedQueryImpl",
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun toString(): String =
    "ExampleConnectorGeneratedQueryImpl(" +
    "operationName=$operationName, " +
    "dataDeserializer=$dataDeserializer, " +
    "variablesSerializer=$variablesSerializer, " +
    "connector=$connector)"
}

private open class ExampleConnectorGeneratedMutationImpl<Data, Variables>(
  override val connector: ExampleConnector,
  override val operationName: String,
  override val dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
  override val variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
) : com.google.firebase.dataconnect.generated.GeneratedMutation<ExampleConnector, Data, Variables> {

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun copy(
    connector: ExampleConnector,
    operationName: String,
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<Data>,
    variablesSerializer: kotlinx.serialization.SerializationStrategy<Variables>,
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewVariables> withVariablesSerializer(
    variablesSerializer: kotlinx.serialization.SerializationStrategy<NewVariables>
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  @com.google.firebase.dataconnect.ExperimentalFirebaseDataConnect
  override fun <NewData> withDataDeserializer(
    dataDeserializer: kotlinx.serialization.DeserializationStrategy<NewData>
  ) =
    ExampleConnectorGeneratedMutationImpl(
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun equals(other: Any?): Boolean =
    other is ExampleConnectorGeneratedMutationImpl<*,*> &&
    other.connector == connector &&
    other.operationName == operationName &&
    other.dataDeserializer == dataDeserializer &&
    other.variablesSerializer == variablesSerializer

  override fun hashCode(): Int =
    java.util.Objects.hash(
      "ExampleConnectorGeneratedMutationImpl",
      connector, operationName, dataDeserializer, variablesSerializer
    )

  override fun toString(): String =
    "ExampleConnectorGeneratedMutationImpl(" +
    "operationName=$operationName, " +
    "dataDeserializer=$dataDeserializer, " +
    "variablesSerializer=$variablesSerializer, " +
    "connector=$connector)"
}



private class ActualizarEstadoVehiculoMutationImpl(
  connector: ExampleConnector
):
  ActualizarEstadoVehiculoMutation,
  ExampleConnectorGeneratedMutationImpl<
      ActualizarEstadoVehiculoMutation.Data,
      ActualizarEstadoVehiculoMutation.Variables
  >(
    connector,
    ActualizarEstadoVehiculoMutation.Companion.operationName,
    ActualizarEstadoVehiculoMutation.Companion.dataDeserializer,
    ActualizarEstadoVehiculoMutation.Companion.variablesSerializer,
  )


private class CrearPerfilMutationImpl(
  connector: ExampleConnector
):
  CrearPerfilMutation,
  ExampleConnectorGeneratedMutationImpl<
      CrearPerfilMutation.Data,
      CrearPerfilMutation.Variables
  >(
    connector,
    CrearPerfilMutation.Companion.operationName,
    CrearPerfilMutation.Companion.dataDeserializer,
    CrearPerfilMutation.Companion.variablesSerializer,
  )


private class CrearReservaMutationImpl(
  connector: ExampleConnector
):
  CrearReservaMutation,
  ExampleConnectorGeneratedMutationImpl<
      CrearReservaMutation.Data,
      CrearReservaMutation.Variables
  >(
    connector,
    CrearReservaMutation.Companion.operationName,
    CrearReservaMutation.Companion.dataDeserializer,
    CrearReservaMutation.Companion.variablesSerializer,
  )


private class EnviarSosMutationImpl(
  connector: ExampleConnector
):
  EnviarSosMutation,
  ExampleConnectorGeneratedMutationImpl<
      EnviarSosMutation.Data,
      EnviarSosMutation.Variables
  >(
    connector,
    EnviarSosMutation.Companion.operationName,
    EnviarSosMutation.Companion.dataDeserializer,
    EnviarSosMutation.Companion.variablesSerializer,
  )


private class FinalizarReservaMutationImpl(
  connector: ExampleConnector
):
  FinalizarReservaMutation,
  ExampleConnectorGeneratedMutationImpl<
      FinalizarReservaMutation.Data,
      FinalizarReservaMutation.Variables
  >(
    connector,
    FinalizarReservaMutation.Companion.operationName,
    FinalizarReservaMutation.Companion.dataDeserializer,
    FinalizarReservaMutation.Companion.variablesSerializer,
  )


private class GuardarVehiculoMutationImpl(
  connector: ExampleConnector
):
  GuardarVehiculoMutation,
  ExampleConnectorGeneratedMutationImpl<
      GuardarVehiculoMutation.Data,
      GuardarVehiculoMutation.Variables
  >(
    connector,
    GuardarVehiculoMutation.Companion.operationName,
    GuardarVehiculoMutation.Companion.dataDeserializer,
    GuardarVehiculoMutation.Companion.variablesSerializer,
  )


private class MiPerfilQueryImpl(
  connector: ExampleConnector
):
  MiPerfilQuery,
  ExampleConnectorGeneratedQueryImpl<
      MiPerfilQuery.Data,
      Unit
  >(
    connector,
    MiPerfilQuery.Companion.operationName,
    MiPerfilQuery.Companion.dataDeserializer,
    MiPerfilQuery.Companion.variablesSerializer,
  )


private class MiVehiculoQueryImpl(
  connector: ExampleConnector
):
  MiVehiculoQuery,
  ExampleConnectorGeneratedQueryImpl<
      MiVehiculoQuery.Data,
      Unit
  >(
    connector,
    MiVehiculoQuery.Companion.operationName,
    MiVehiculoQuery.Companion.dataDeserializer,
    MiVehiculoQuery.Companion.variablesSerializer,
  )


private class PedidosConductorQueryImpl(
  connector: ExampleConnector
):
  PedidosConductorQuery,
  ExampleConnectorGeneratedQueryImpl<
      PedidosConductorQuery.Data,
      PedidosConductorQuery.Variables
  >(
    connector,
    PedidosConductorQuery.Companion.operationName,
    PedidosConductorQuery.Companion.dataDeserializer,
    PedidosConductorQuery.Companion.variablesSerializer,
  )


private class RegistrarPagoMutationImpl(
  connector: ExampleConnector
):
  RegistrarPagoMutation,
  ExampleConnectorGeneratedMutationImpl<
      RegistrarPagoMutation.Data,
      RegistrarPagoMutation.Variables
  >(
    connector,
    RegistrarPagoMutation.Companion.operationName,
    RegistrarPagoMutation.Companion.dataDeserializer,
    RegistrarPagoMutation.Companion.variablesSerializer,
  )


private class ReservaActivaQueryImpl(
  connector: ExampleConnector
):
  ReservaActivaQuery,
  ExampleConnectorGeneratedQueryImpl<
      ReservaActivaQuery.Data,
      Unit
  >(
    connector,
    ReservaActivaQuery.Companion.operationName,
    ReservaActivaQuery.Companion.dataDeserializer,
    ReservaActivaQuery.Companion.variablesSerializer,
  )


private class VehiculosDisponiblesQueryImpl(
  connector: ExampleConnector
):
  VehiculosDisponiblesQuery,
  ExampleConnectorGeneratedQueryImpl<
      VehiculosDisponiblesQuery.Data,
      VehiculosDisponiblesQuery.Variables
  >(
    connector,
    VehiculosDisponiblesQuery.Companion.operationName,
    VehiculosDisponiblesQuery.Companion.dataDeserializer,
    VehiculosDisponiblesQuery.Companion.variablesSerializer,
  )


