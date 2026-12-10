package com.wasmo.installedapps

import wit.wasi.cli.v0_3_0.Environment
import wit.wasi.cli.v0_3_0.Stderr
import wit.wasi.cli.v0_3_0.Stdin
import wit.wasi.cli.v0_3_0.Stdout
import wit.wasi.cli.v0_3_0.Types as CliTypes
import wit.wasi.clocks.v0_3_0.MonotonicClock
import wit.wasi.clocks.v0_3_0.SystemClock
import wit.wasi.random.v0_3_0.Insecure
import wit.wasi.random.v0_3_0.InsecureSeed
import wit.wasi.random.v0_3_0.Random
import wit.wasmo.contenttype.v0_1_0.Types as ContentTypeTypes
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.http.v0_1_0.Types as HttpTypes
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.jobs.v0_1_0.Types as JobsTypes
import wit.wasmo.json.v0_1_0.Types as JsonTypes
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.objectstore.v0_1_0.Types as ObjectStoreTypes
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory
import wit.wasmo.sql.v0_1_0.Types as SqlTypes
import wit.wasmo.transferservice.v0_1_0.TransferService
import wit.wasmo.transferservice.v0_1_0.Types as TransferServiceTypes
import wit.wasmo.uuid.v0_1_0.Types as UuidTypes

class RealWasmoHost(
  override val stderr: Stderr,
  override val stdout: Stdout,
) : Wasmo.Host {
  override val environment: Environment
    get() = TODO("Not yet implemented")
  override val stdin: Stdin
    get() = TODO("Not yet implemented")
  override val monotonicClock: MonotonicClock
    get() = TODO("Not yet implemented")
  override val systemClock: SystemClock
    get() = TODO("Not yet implemented")
  override val insecureSeed: InsecureSeed
    get() = TODO("Not yet implemented")
  override val insecure: Insecure
    get() = TODO("Not yet implemented")
  override val random: Random
    get() = TODO("Not yet implemented")

  override val httpService: HttpService
    get() = TODO("Not yet implemented")
  override val objectStore: ObjectStore
    get() = TODO("Not yet implemented")
  override val jobQueueFactory: JobQueueFactory
    get() = TODO("Not yet implemented")
  override val sqlDatabaseFactory: SqlDatabaseFactory
    get() = TODO("Not yet implemented")
  override val transferService: TransferService
    get() = TODO("Not yet implemented")

  override val httpTypes = object : HttpTypes {}
  override val jobsTypes = object : JobsTypes {}
  override val cliTypes = object : CliTypes {}
  override val objectStoreTypes = object : ObjectStoreTypes {}
  override val sqlTypes = object : SqlTypes {}
  override val transferServiceTypes = object : TransferServiceTypes {}
  override val contentTypeTypes = object : ContentTypeTypes {}
  override val jsonTypes = object : JsonTypes {}
  override val uuidTypes = object : UuidTypes {}
}
