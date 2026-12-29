package com.wasmo.journal.db

import app.cash.sqldelight.ColumnAdapter
import app.cash.sqldelight.EnumColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import com.wasmo.journal.api.Visibility
import kotlin.time.Instant
import okio.Closeable
import wit.wasi.clocks.v0_3_0.SystemClock

class JournalDbService(
  private val clock: SystemClock,
  private val driver: SqlDriver,
) : JournalDb by JournalDb.Companion(
  driver,
  AttachmentAdapter,
  EntryAdapter,
  PublishStateAdapter,
), Closeable {

  suspend fun migrate(oldVersion: Long, newVersion: Long) {
    require(newVersion == JournalDb.Schema.version)
    JournalDb.Schema.migrate(driver, oldVersion, newVersion).await()
  }

  companion object {
    private object InstantAdapter : ColumnAdapter<Instant, String> {
      override fun decode(databaseValue: String) = Instant.parse(databaseValue)
      override fun encode(value: Instant) = value.toString()
    }

    private object AttachmentIdAdapter : ColumnAdapter<AttachmentId, Long> {
      override fun decode(databaseValue: Long) = AttachmentId(databaseValue)
      override fun encode(value: AttachmentId) = value.id
    }

    private object EntryIdAdapter : ColumnAdapter<EntryId, Long> {
      override fun decode(databaseValue: Long) = EntryId(databaseValue)
      override fun encode(value: EntryId) = value.id
    }

    private val AttachmentAdapter = Attachment.Adapter(
      idAdapter = AttachmentIdAdapter,
      posted_atAdapter = InstantAdapter,
    )

    private val EntryAdapter = Entry.Adapter(
      idAdapter = EntryIdAdapter,
      visibilityAdapter = EnumColumnAdapter<Visibility>(),
      publish_needed_atAdapter = InstantAdapter,
      dateAdapter = InstantAdapter,
    )

    private val PublishStateAdapter = PublishState.Adapter(
      publish_needed_atAdapter = InstantAdapter,
      last_published_atAdapter = InstantAdapter,
    )
  }

  override fun close() {
    driver.close()
  }
}
