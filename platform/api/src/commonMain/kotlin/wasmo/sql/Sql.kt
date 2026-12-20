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

fun SqlRow.getBool(index: Int) = (value[index] as? SqlValue.Bool)?.value

fun SqlRow.getS32(index: Int) = (value[index] as? SqlValue.S32)?.value

fun SqlRow.getS64(index: Int) = (value[index] as? SqlValue.S64)?.value

fun SqlRow.getF32(index: Int) = (value[index] as? SqlValue.F32)?.value

fun SqlRow.getF64(index: Int) = (value[index] as? SqlValue.F64)?.value

fun SqlRow.getInstant(index: Int) = (value[index] as? SqlValue.Instant)?.value

fun SqlRow.getString(index: Int) = (value[index] as? SqlValue.String)?.value

fun SqlRow.getBytes(index: Int) = (value[index] as? SqlValue.Bytes)?.value

fun SqlRow.getUuid(index: Int) = (value[index] as? SqlValue.Uuid)?.value

fun SqlRow.getJson(index: Int): JsonLiteral? {
  val value = (value[index] as? SqlValue.Json)?.value ?: return null
  return JsonLiteral(value.value)
}

fun sqlBool(index: Int, value: Boolean?): SqlValue? = value?.let { SqlValue.Bool(it) }
fun sqlS32(index: Int, value: Int?): SqlValue? = value?.let { SqlValue.S32(it) }
fun sqlS64(index: Int, value: Long?): SqlValue? = value?.let { SqlValue.S64(it) }
fun sqlF32(index: Int, value: Float?): SqlValue? = value?.let { SqlValue.F32(it) }
fun sqlF64(index: Int, value: Double?): SqlValue? = value?.let { SqlValue.F64(it) }
fun sqlInstant(index: Int, value: Instant?): SqlValue? = value?.let { SqlValue.Instant(it) }
fun sqlString(index: Int, value: String?): SqlValue? = value?.let { SqlValue.String(it) }
fun sqlBytes(index: Int, value: ByteString?): SqlValue? = value?.let { SqlValue.Bytes(it) }
fun sqlUuid(index: Int, value: Uuid?): SqlValue? = value?.let { SqlValue.Uuid(it) }
fun sqlJson(index: Int, value: JsonLiteral?): SqlValue? = value?.let { SqlValue.Json(it) }

/** We use `@Language` to get syntax highlighting for SQL in IntelliJ. */
internal expect annotation class Language(
  val value: String,
  val prefix: String = "",
  val suffix: String = "",
)
