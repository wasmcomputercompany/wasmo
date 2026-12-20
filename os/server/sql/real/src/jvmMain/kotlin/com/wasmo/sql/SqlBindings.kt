package com.wasmo.sql

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory

@BindingContainer
abstract class SqlBindings {
  @Binds
  abstract fun bindOsDatabaseInitializer(real: RealOsDatabaseInitializer): OsDatabaseInitializer

  @Binds
  abstract fun bindSqlDatabaseProvisioner(real: RealSqlDatabaseProvisioner): SqlDatabaseProvisioner

  @Binds
  abstract fun bindSqlDatabaseFactory(real: RealSqlDatabaseFactory): SqlDatabaseFactory
}
