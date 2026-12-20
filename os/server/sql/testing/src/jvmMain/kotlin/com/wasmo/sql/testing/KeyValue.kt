package com.wasmo.sql.testing

import wasmo.sql.execute
import wasmo.sql.sql
import wit.wasmo.json.v0_1_0.JsonLiteral
import wit.wasmo.sql.v0_1_0.SqlConnection

suspend fun SqlConnection.createTableKeyValues() {
  execute(
    """
    CREATE TABLE KeyValues (
      key TEXT,
      value JSONB
    )
    """,
  )
}

suspend fun SqlConnection.insertKeyValue(vararg keyValues: KeyValue) {
  for ((key, value) in keyValues) {
    execute(
      """INSERT INTO KeyValues (key, value) VALUES ($1, $2)""",
      listOf(
        key.sql,
        value.sql,
      ),
    )
  }
}

data class KeyValue(
  val key: String,
  val value: JsonLiteral,
)
