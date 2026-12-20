package com.wasmo.sql

import io.vertx.sqlclient.SqlClient
import wit.wasmo.sql.v0_1_0.SqlConnection

/**
 * Punch through our tidy abstractions to expose the underlying [SqlClient] when that's what we
 * need.
 *
 * This is used to share a SQL transaction with our Absurd job queue.
 */
abstract class OsSqlConnection : SqlConnection() {
  abstract val sqlClient: SqlClient
}
