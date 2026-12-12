package wit.wasmo.objectstore.v0_1_0

import dev.wasmo.brevity.WitAdapter
import wasmo.objectstore.Key
import wasmo.objectstore.ObjectStoreException
import wit.wasmo.objectstore.v0_1_0.Adapters.TypesKey as WitKey

internal object RealAdapters : Adapters {
  override val typesErrorCode = object : WitAdapter<ErrorCode, Exception> {
    override fun fromWit(wit: ErrorCode) =
      ObjectStoreException(wit)

    override fun toWit(value: Exception) =
      ErrorCode.InternalError(value.toString())
  }

  override val typesKey = object : WitAdapter<Adapters.TypesKey, Key> {
    override fun fromWit(wit: Adapters.TypesKey) = Key(wit.value)

    override fun toWit(value: Key) = WitKey(value.value)
  }
}
