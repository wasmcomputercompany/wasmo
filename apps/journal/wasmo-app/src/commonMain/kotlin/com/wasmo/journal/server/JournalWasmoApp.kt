package com.wasmo.journal.server

import com.wasmo.journal.db.JournalDb
import com.wasmo.journal.db.JournalDbService
import com.wasmo.journal.server.attachments.AttachmentStore
import com.wasmo.journal.server.publishing.PublishTracker
import com.wasmo.journal.server.publishing.SitePublisher
import com.wasmo.journal.server.publishing.SiteRenderer
import com.wasmo.journal.server.publishing.SiteStore
import okio.Closeable
import wasmo.app.WasmoAppFactory
import wasmo.sql.get
import wasmox.sqldelight.driver
import wit.wasmo.platform.v0_1_0.Wasmo

class JournalWasmoApp(
  private val journalDb: JournalDbService,
  private val publishTracker: PublishTracker,
  override val httpService: JournalHttpService,
  override val jobHandlerFactory: JournalJobHandlerFactory,
) : Closeable, Wasmo.Guest {
  override suspend fun afterInstall(
    oldVersion: Long,
    newVersion: Long,
  ) {
    journalDb.migrate(
      oldVersion = appVersionToSchemaVersion(oldVersion),
      newVersion = appVersionToSchemaVersion(newVersion),
    )

    publishTracker.migrate(oldVersion, newVersion)
  }

  private fun appVersionToSchemaVersion(appVersion: Long): Long {
    return when (appVersion) {
      0L -> 0L
      1L -> JournalDb.Schema.version
      else -> error("unexpected app version: $appVersion")
    }
  }

  override fun close() {
    journalDb.close()
  }

  class Factory(
    private val prettyPrint: Boolean = false,
  ) : WasmoAppFactory {
    override suspend fun create(host: Wasmo.Host): JournalWasmoApp {
      val clock = host.systemClock
      val journalDb = JournalDbService(
        clock = clock,
        driver = host.sqlDatabaseFactory.get().driver(),
      )
      val attachmentStore = AttachmentStore(
        objectStore = host.objectStore,
      )
      val siteStore = SiteStore(
        objectStore = host.objectStore,
        attachmentStore = attachmentStore,
      )
      val publishTracker = PublishTracker(
        clock = clock,
        journalDb = journalDb,
      )
      val sitePublisher = SitePublisher(
        clock = clock,
        siteRenderer = SiteRenderer(
          prettyPrint = prettyPrint,
        ),
        siteStore = siteStore,
        journalDb = journalDb,
      )
      val httpService = JournalHttpService(
        clock = clock,
        attachmentStore = attachmentStore,
        journalDb = journalDb,
        publishSiteJobQueue = host.jobQueueFactory.get(SitePublisher.QueueName),
        publishTracker = publishTracker,
      )
      val jobHandlerFactory = JournalJobHandlerFactory(
        sitePublisher = sitePublisher,
      )
      return JournalWasmoApp(
        journalDb = journalDb,
        publishTracker = publishTracker,
        httpService = httpService,
        jobHandlerFactory = jobHandlerFactory,
      )
    }
  }
}
