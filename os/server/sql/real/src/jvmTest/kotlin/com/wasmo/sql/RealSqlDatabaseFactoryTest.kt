package com.wasmo.sql

import app.cash.burst.InterceptTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import com.wasmo.api.SqlExecuteStartedEvent
import com.wasmo.sql.testing.AllTypes
import com.wasmo.sql.testing.Balance
import com.wasmo.sql.testing.KeyValue
import com.wasmo.sql.testing.PostgresqlTester
import com.wasmo.sql.testing.allBalances
import com.wasmo.sql.testing.createTableAllTypes
import com.wasmo.sql.testing.createTableBalances
import com.wasmo.sql.testing.createTableKeyValues
import com.wasmo.sql.testing.insertBalances
import com.wasmo.sql.testing.insertIntoAllTypes
import com.wasmo.sql.testing.insertKeyValue
import com.wasmo.sql.testing.selectFromAllTypes
import com.wasmo.sql.testing.updateBalances
import dev.wasmo.brevity.receiveOrNull
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.test.runTest
import okio.ByteString
import okio.ByteString.Companion.encodeUtf8
import wasmo.sql.execute
import wasmo.sql.executeQuery
import wasmo.sql.get
import wasmo.sql.json
import wasmo.sql.sql
import wasmo.sql.string
import wit.wasmo.json.v0_1_0.JsonLiteral

class RealSqlDatabaseFactoryTest {
  @InterceptTest
  private val tester = PostgresqlTester()

  @Test
  fun `read and write all types`() = runTest {
    val value = AllTypes(
      valueBool = true,
      valueS32 = 1234567890,
      valueS64 = 1234567890123456789L,
      valueF32 = 3.4028235E38f,
      valueF64 = 1.7976931348623157E308,
      valueInstant = Instant.parse("2026-02-01T14:00:00Z"),
      valueString = "Wasmo!",
      valueBytes = "some bytes".encodeUtf8(),
      valueUuid = Uuid.parse("00000000-0000-4000-8000-000000000000"),
      valueJson = JsonLiteral("""{"a":1,"b":2}"""), // Must be in canonical form.
    )
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableAllTypes()
      connection.insertIntoAllTypes(value)
      assertThat(connection.selectFromAllTypes()).containsExactly(value)
    }
  }

  /**
   * This is similar in structure to the previous test, but the value of [AllTypes.valueJson] does
   * not tell us what its type is - it could be [JsonLiteral] or [Double]. Unambiguously extracting
   * the type information is necessary to correctly convert row instances to values.
   */
  @Test
  fun `read and write all types with ambiguous value`() = runTest {
    val value = AllTypes(
      valueBool = false,
      valueS32 = 0,
      valueS64 = 0L,
      valueF32 = 0f,
      valueF64 = 0.0,
      valueInstant = Instant.parse("1979-01-01T00:00:00Z"),
      valueString = "",
      valueBytes = ByteString.EMPTY,
      valueUuid = Uuid.parse("00000000-0000-0000-0000-000000000000"),
      valueJson = JsonLiteral("""0.0"""), // Must be in canonical form.
    )
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableAllTypes()
      connection.insertIntoAllTypes(value)
      assertThat(connection.selectFromAllTypes()).containsExactly(value)
    }
  }

  @Test
  fun `read and write all types as null`() = runTest {
    val value = AllTypes()
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableAllTypes()
      connection.insertIntoAllTypes(value)
      assertThat(connection.selectFromAllTypes()).containsExactly(value)
    }
  }

  @Test
  fun `json values are json`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableKeyValues()
      connection.insertKeyValue(
        KeyValue(
          key = "breakfast",
          value = JsonLiteral(
            """{"b":{"fruit":"banana"},"a":{"fruit":"apple"}}""",
          ),
        ),
        KeyValue(
          key = "transportation",
          value = JsonLiteral(
            """{"c":{"vehicle":"car"},"b":{"vehicle":"boat"}}""",
          ),
        ),
      )
      val jsonValues = connection.executeQuery(
        """SELECT jsonb_path_query(value, '$.b') FROM KeyValues""",
      ).use {
        buildList {
          while (true) {
            val row = it.receiveOrNull() ?: break
            add(row[0]?.json)
          }
        }
      }
      assertThat(jsonValues).containsExactly(
        JsonLiteral("""{"fruit":"banana"}"""),
        JsonLiteral("""{"vehicle":"boat"}"""),
      )
    }
  }

  @Test
  fun `transaction commits`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableBalances()
      connection.insertBalances(
        Balance("mike", 200_00L),
        Balance("jesse", 100_00L),
      )

      connection.execute("""BEGIN""")
      connection.updateBalances(
        Balance("mike", 220_00L),
        Balance("jesse", 80_00L),
      )
      connection.execute("""COMMIT""")

      assertThat(connection.allBalances()).containsExactly(
        Balance("mike", 220_00L),
        Balance("jesse", 80_00L),
      )
    }
  }

  @Test
  fun `transaction rollback`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableBalances()
      connection.insertBalances(
        Balance("mike", 200_00L),
        Balance("jesse", 100_00L),
      )

      connection.execute("""BEGIN""")
      connection.updateBalances(
        Balance("mike", 220_00L),
        Balance("jesse", 80_00L),
      )
      connection.execute("""ROLLBACK""")

      assertThat(connection.allBalances()).containsExactly(
        Balance("mike", 200_00L),
        Balance("jesse", 100_00L),
      )
    }
  }

  @Test
  fun `execute and executeQuery fire events`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      val createDinnerTable = "CREATE TABLE Dinner (location TEXT, seats BIGINT)"
      connection.execute(createDinnerTable)
      val createStarted = tester.events.removeLast().assertIsInstanceOf<SqlExecuteStartedEvent>()
      assertThat(createStarted.query).isEqualTo(createDinnerTable)
      assertThat(createStarted.params).isEmpty()

      val queryDinnerTable = "SELECT * FROM Dinner WHERE location = $1"
      val location = "Dining room"
      connection.executeQuery(
        queryDinnerTable,
        listOf(
          location.sql,
        ),
      )

      val queryStarted = tester.events.removeLast().assertIsInstanceOf<SqlExecuteStartedEvent>()
      assertThat(queryStarted.query).isEqualTo(queryDinnerTable)
      assertThat(queryStarted.params).isEqualTo(listOf(location))
    }
  }


  @Test
  @Ignore("our connection pool leaks connection state, ugh")
  fun `transaction scoped settings are isolated`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      connection.executeQuery("SELECT current_setting('TIMEZONE')").use { rowIterator ->
        val row = rowIterator.receiveOrNull()!!
        assertThat(row[0]?.string).isEqualTo("Etc/UTC")
      }
    }
    tester.sqlDatabase.newConnection().use { connection ->
      connection.execute("SET TIME ZONE 'America/Toronto'")
    }
    tester.sqlDatabase.newConnection().use { connection ->
      connection.executeQuery("SELECT current_setting('TIMEZONE')").use { rowIterator ->
        val row = rowIterator.receiveOrNull()!!
        assertThat(row[0]?.string).isEqualTo("Etc/UTC")
      }
    }
  }

  @Test
  @Ignore("our connection pool leaks connection state, ugh")
  fun `dangling commit is rolled back`() = runTest {
    tester.sqlDatabase.newConnection().use { connection ->
      connection.createTableBalances()
      connection.insertBalances(
        Balance("mike", 200_00L),
        Balance("jesse", 100_00L),
      )

      connection.execute("""BEGIN""")
      connection.updateBalances(
        Balance("mike", 220_00L),
        Balance("jesse", 80_00L),
      )
    }

    tester.sqlDatabase.newConnection().use { connection ->
      assertThat(connection.allBalances()).containsExactly(
        Balance("mike", 200_00L),
        Balance("jesse", 100_00L),
      )
    }
  }
}

inline fun <reified T : Any> Any.assertIsInstanceOf(): T {
  assertThat(this).isInstanceOf<T>()
  return this as T
}
