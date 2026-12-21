package wasmo.app

import wit.wasmo.platform.v0_1_0.Wasmo

interface WasmoAppFactory {
  suspend fun create(host: Wasmo.Host): Wasmo.Guest
}
