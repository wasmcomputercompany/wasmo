package com.wasmo.db

import com.wasmo.api.WasmoJson
import wasmo.sql.get
import wasmo.sql.sql
import wasmo.sql.string
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue

inline fun <reified T> SqlRow.decodeJson(index: Int): T {
  val string = this[index]!!.string
  return WasmoJson.decodeFromString<T>(string)
}

inline fun <reified T> sqlJson(index: Int, value: T): SqlValue? {
  return WasmoJson.encodeToString(value).sql
}
