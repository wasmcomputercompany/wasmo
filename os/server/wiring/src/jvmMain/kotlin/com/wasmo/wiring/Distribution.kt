package com.wasmo.wiring

import com.wasmo.common.logging.Logger
import com.wasmo.events.EventListener
import com.wasmo.events.LoggingEventListener
import com.wasmo.ktor.KtorLogger
import com.wasmo.ktor.WasmoKtorConfig
import com.wasmo.sql.PostgresqlClient
import com.wasmo.sql.ProvisioningDb
import com.wasmo.sql.VertxRowMetadataHack
import com.wasmo.sql.WasmoPostgresqlConfig
import com.wasmo.sql.asSqlDatabase
import io.ktor.server.engine.CommandLineConfig
import io.ktor.server.engine.EmbeddedServer
import io.ktor.server.netty.Netty
import kotlin.coroutines.ContinuationInterceptor
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import wit.wasmo.sql.v0_1_0.SqlDatabase

/**
 * Each subclass is its own particular distribution of Wasmo OS.
 */
abstract class Distribution {
  /**
   * Created as part of bootstrapping the service.
   * Guaranteed to be available upon call to [createService].
   */
  protected lateinit var eventListener: EventListener
  /**
   * Created as part of bootstrapping the service.
   * Guaranteed to be available upon call to [createService].
   */
  protected lateinit var logger: Logger
  protected abstract val postgresqlConfig: WasmoPostgresqlConfig
  protected abstract val ktorConfig: WasmoKtorConfig

  protected abstract fun createService(
    server: EmbeddedServer<*, *>,
    provisioningDb: ProvisioningDb,
    wasmoDb: SqlDatabase,
  ): WasmoService

  context(scope: CoroutineScope)
  suspend fun run() {
    val dispatcher = scope.coroutineContext[ContinuationInterceptor.Key] as CoroutineDispatcher
    val config = ktorConfig.toCommandLineConfig()
    val server = EmbeddedServer(config.rootConfig, Netty) {
      takeFrom(config.engineConfig)
    }

    logger = KtorLogger(server)
    eventListener = LoggingEventListener(logger)

    val postgresqlClientFactory = PostgresqlClient.Factory(
      VertxRowMetadataHack(),
      eventListener,
    )
    val osPostgresqlClient = postgresqlClientFactory.connect(postgresqlConfig.os)
    val provisioningDb = ProvisioningDb(
      provisioningDb = postgresqlClientFactory.connect(postgresqlConfig.admin)
        .asSqlDatabase(
          coroutineScope = scope,
          dispatcher = dispatcher,
        ),
    )
    val wasmoDb = osPostgresqlClient.asSqlDatabase(
      coroutineScope = scope,
      dispatcher = dispatcher,
    )
    val wasmoService = createService(
      server = server,
      provisioningDb = provisioningDb,
      wasmoDb = wasmoDb,
    )

    wasmoService.run()
  }

  private fun WasmoKtorConfig.toCommandLineConfig() = CommandLineConfig(
    arrayOf(
      "-port=$port",
    ),
  )
}
