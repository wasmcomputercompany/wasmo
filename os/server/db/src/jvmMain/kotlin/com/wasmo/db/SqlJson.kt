package com.wasmo.db

import com.wasmo.api.WasmoJson
import wasmo.sql.getString
import wasmo.sql.sqlString
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue


inline fun <reified T> SqlRow.decodeJson(index: Int): T {
  val string = getString(index)!!
  return WasmoJson.decodeFromString<T>(string)
}

inline fun <reified T> sqlJson(index: Int, value: T): SqlValue? {
  return sqlString(index, WasmoJson.encodeToString(value))
}
