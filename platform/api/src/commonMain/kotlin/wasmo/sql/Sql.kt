package wasmo.sql

import dev.wasmo.brevity.Stream
import kotlin.time.Instant
import kotlin.uuid.Uuid
import okio.ByteString
import okio.Closeable
import wit.wasmo.json.v0_1_0.JsonLiteral
import wit.wasmo.sql.v0_1_0.SqlError as WitSqlError
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue

/**
 * Creates PostgreSQL databases and executes writes and reads on them.
 */
interface SqlService : Closeable {
  /**
   * Connect to the named database, creating it if necessary. Use '""' for the application's
   * default database.
   */
  suspend fun getOrCreate(name: String = ""): SqlDatabase
}

/**
 * Closing a database cancels all in-flight calls.
 */
interface SqlDatabase : Closeable {
  suspend fun newConnection(): SqlConnection
}

interface SqlConnection : Closeable {
  /** Return the number of rows in an UPDATE, INSERT, or DELETE clause. */
  suspend fun execute(
    @Language("SQL") sql: String,
    parameters: List<SqlValue?> = listOf(),
  ): ULong

  /** Return the rows in a SELECT clause. */
  suspend fun executeQuery(
    @Language("SQL") sql: String,
    parameters: List<SqlValue?> = listOf(),
  ): Stream.Receiver<SqlRow>
}

open class SqlException(
  val error: WitSqlError,
) : Exception(error.message)

fun SqlError(
  message: String? = null,
  sqlState: String? = null,
  detail: String? = null,
  hint: String? = null,
  position: String? = null,
  where: String? = null,
  schema: String? = null,
  table: String? = null,
  column: String? = null,
  dataType: String? = null,
  constraint: String? = null,
  file: String? = null,
  line: String? = null,
  routine: String? = null,
) = WitSqlError(
  message = message,
  sqlState = sqlState,
  detail = detail,
  hint = hint,
  position = position,
  `where` = where,
  schema = schema,
  table = table,
  column = column,
  dataType = dataType,
  constraint = constraint,
  `file` = file,
  line = line,
  routine = routine,
)

operator fun SqlRow.get(index: Int): SqlValue? = value[index]

val SqlValue.bool: Boolean
  get() = (this as SqlValue.Bool).value
val SqlValue.s32: Int
  get() = (this as SqlValue.S32).value
val SqlValue.s64: Long
  get() = (this as SqlValue.S64).value
val SqlValue.f32: Float
  get() = (this as SqlValue.F32).value
val SqlValue.f64: Double
  get() = (this as SqlValue.F64).value
val SqlValue.instant: Instant
  get() = (this as SqlValue.Instant).value
val SqlValue.string: String
  get() = (this as SqlValue.String).value
val SqlValue.bytes: ByteString
  get() = (this as SqlValue.Bytes).value
val SqlValue.uuid: Uuid
  get() = (this as SqlValue.Uuid).value
val SqlValue.json: JsonLiteral
  get() = JsonLiteral((this as SqlValue.Json).value.value)

val Boolean.sql: SqlValue
  get() = SqlValue.Bool(this)
val Int.sql: SqlValue
  get() = SqlValue.S32(this)
val Long.sql: SqlValue
  get() = SqlValue.S64(this)
val Float.sql: SqlValue
  get() = SqlValue.F32(this)
val Double.sql: SqlValue
  get() = SqlValue.F64(this)
val Instant.sql: SqlValue
  get() = SqlValue.Instant(this)
val String.sql: SqlValue
  get() = SqlValue.String(this)
val ByteString.sql: SqlValue
  get() = SqlValue.Bytes(this)
val Uuid.sql: SqlValue
  get() = SqlValue.Uuid(this)
val JsonLiteral.sql: SqlValue
  get() = SqlValue.Json(this)

/** We use `@Language` to get syntax highlighting for SQL in IntelliJ. */
internal expect annotation class Language(
  val value: String,
  val prefix: String = "",
  val suffix: String = "",
)
