package com.wasmo.wasi.cli

import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import wit.wasi.cli.v0_3_0.Environment
import wit.wasi.cli.v0_3_0.Stderr
import wit.wasi.cli.v0_3_0.Stdin
import wit.wasi.cli.v0_3_0.Stdout

@BindingContainer
abstract class WasiCliBindings {
  @Binds abstract fun bindEnvironment(real: RealAppWasiEnvironment): Environment

  @Binds abstract fun bindStderr(real: AppStderr): Stderr
  @Binds abstract fun bindStdout(real: AppStdout): Stdout
  @Binds abstract fun bindStdin(real: AppStdin): Stdin
}

@Inject
@SingleIn(InstalledAppScope::class)
class AppStderr(
  @ForInstalledApp scope: CoroutineScope,
  stdio: AppStdio,
) : Stderr by SystemStream(scope, stdio.stderr)

@Inject
@SingleIn(InstalledAppScope::class)
class AppStdout(
  @ForInstalledApp scope: CoroutineScope,
  stdio: AppStdio,
) : Stdout by SystemStream(scope, stdio.stdout)

@Inject
@SingleIn(InstalledAppScope::class)
class AppStdin(
  @ForInstalledApp scope: CoroutineScope,
) : Stdin by AutoClosingStdin(scope)
