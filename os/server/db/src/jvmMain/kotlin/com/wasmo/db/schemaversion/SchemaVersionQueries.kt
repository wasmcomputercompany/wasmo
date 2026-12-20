package com.wasmo.db.schemaversion

import com.wasmo.db.schemaVersionId
import okio.ByteString
import wasmo.sql.bytes
import wasmo.sql.execute
import wasmo.sql.get
import wasmo.sql.s64
import wasmo.sql.sql
import wasmox.sql.SqlTransaction
import wasmox.sql.single
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlRow

// id (primary key) of the one and only row that's ever in the table
private const val DB_SCHEMA_VERSION_ID = 1

context(sqlTransaction: SqlTransaction)
suspend fun getOrCreateSchemaVersion(versionZeroMigrationHash: ByteString): DbSchemaVersion {
  ensureSchemaVersionStored(versionZeroMigrationHash)
  return getSchemaVersion()
}

context(connection: SqlConnection)
suspend fun getSchemaVersion(): DbSchemaVersion {
  val rowIterator = connection.executeQuery(
    "SELECT id, version, migration_hash FROM DatabaseSchemaVersion WHERE id=$1",
    listOf(
      DB_SCHEMA_VERSION_ID.sql,
    ),
  )
  return rowIterator.single() {
    getSchemaVersion()
  }
}

context(connection: SqlConnection)
suspend fun setSchemaVersion(version: Long, migrationHash: ByteString) {
  connection.execute(
    "UPDATE DatabaseSchemaVersion SET version=$1, migration_hash=$2 WHERE id=$3",
    listOf(
      version.sql,
      migrationHash.sql,
      DB_SCHEMA_VERSION_ID.sql,
    ),
  )
}

context(transaction: SqlTransaction)
private suspend fun ensureSchemaVersionStored(versionZeroMigrationHash: ByteString) {
  // execute() each statement individually for finer-grained errors and to not
  // depend on driver support for multiple statements per execute().
  transaction.execute(
    // Use String interpolation because $1 arg placeholders aren't supported for CREATE TABLE.
    // https://www.postgresql.org/docs/current/sql-prepare.html
    """
    CREATE TABLE IF NOT EXISTS DatabaseSchemaVersion (
      id BIGINT NOT NULL PRIMARY KEY DEFAULT $DB_SCHEMA_VERSION_ID,
      version BIGINT NOT NULL,
      -- hash of the Map of migration SQLs up to and including version.
      migration_hash BYTEA NOT NULL
    )
    """,
  )
  transaction.execute("ALTER TABLE DatabaseSchemaVersion DROP CONSTRAINT IF EXISTS only_one_row")
  // Use String interpolation because $1 arg placeholders aren't supported for ALTER TABLE.
  // https://www.postgresql.org/docs/current/sql-prepare.html
  transaction.execute("ALTER TABLE DatabaseSchemaVersion ADD CONSTRAINT only_one_row CHECK (id = $DB_SCHEMA_VERSION_ID)")
  transaction.execute(
    """
    INSERT INTO DatabaseSchemaVersion (id, version, migration_hash)
      VALUES ($1, $2, $3)
      ON CONFLICT (id) DO NOTHING;
    """,
    listOf(
      DB_SCHEMA_VERSION_ID.sql, // id
      0.sql, // version
      versionZeroMigrationHash.sql, // migration_hash
    ),
  )
}

private fun SqlRow.getSchemaVersion(): DbSchemaVersion = DbSchemaVersion(
  id = this[0]!!.schemaVersionId,
  version = this[1]!!.s64,
  migrationHash = this[2]!!.bytes,
)
