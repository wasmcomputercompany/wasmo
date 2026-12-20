package wit.wasmo.sql.v0_1_0

import dev.wasmo.brevity.WitAdapter
import wasmo.sql.SqlError
import wasmo.sql.SqlException

internal object RealAdapters : Adapters {
  override val typesSqlError = object : WitAdapter<SqlError, Exception> {
    override fun fromWit(wit: SqlError) = SqlException(wit)

    override fun toWit(value: Exception): SqlError {
      return when (value) {
        is SqlException -> value.error
        else -> SqlError(message = value.toString())
      }
    }
  }
}
