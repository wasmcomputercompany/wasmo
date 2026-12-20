package wasmo.sql

import com.wasmo.identifiers.Secret
import com.wasmo.sql.PostgresqlClient
import com.wasmo.sql.RealOsDatabaseInitializer
import com.wasmo.sql.VertxRowMetadataHack
import com.wasmo.sql.WasmoPostgresqlConfig
import com.wasmo.sql.asSqlDatabase
import dev.wasmo.brevity.testing.TestHostThread
import kotlinx.coroutines.test.TestScope
import wit.wasmo.sql.v0_1_0.SqlDatabase
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory

class FakeSqlDatabaseFactory(
  val databaseName: String,
  val testScope: TestScope,
) : SqlDatabaseFactory, AutoCloseable {
  /** Cached instance so [get] is idempotent. */
  private var sqlDatabase: SqlDatabase? = null

  override suspend fun get(name: String): SqlDatabase {
    require(name.isEmpty()) { "unexpected database name: $name" }

    val existing = sqlDatabase
    if (existing != null) return existing

    val config = WasmoPostgresqlConfig(
      hostname = System.getenv("POSTGRESQL_HOSTNAME") ?: "localhost",
      ssl = false,
      adminUser = "postgres",
      adminPassword = Secret("password"),
      adminDatabaseName = "postgres",
      osUser = databaseName,
      osPassword = Secret("password"),
      osDatabaseName = databaseName,
      appPrefix = "fake_sql_service",
    )

    val clientFactory = PostgresqlClient.Factory(
      vertxRowMetadataHack = VertxRowMetadataHack(),
      eventListener = { },
    )
    RealOsDatabaseInitializer(clientFactory, config).apply {
      initialize()
      dangerouslyClearSchema()
    }

    val client = clientFactory
      .connect(config.os)

    val result = client.asSqlDatabase(
      coroutineScope = testScope,
      dispatcher = context(testScope) { TestHostThread().dispatcher },
    )
    sqlDatabase = result
    return result
  }

  override fun close() {
    sqlDatabase?.close()
  }
}
