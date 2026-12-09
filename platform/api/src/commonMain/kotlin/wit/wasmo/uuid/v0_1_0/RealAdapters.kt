package wit.wasmo.uuid.v0_1_0

import dev.wasmo.brevity.WitAdapter
import kotlin.uuid.Uuid as KotlinUuid
import wit.wasmo.uuid.v0_1_0.Adapters.TypesUuid

internal object RealAdapters : Adapters {
  override val typesUuid = object : WitAdapter<TypesUuid, KotlinUuid> {
    override fun fromWit(wit: TypesUuid) =
      KotlinUuid.fromLongs(wit.value.first.toLong(), wit.value.second.toLong())

    override fun toWit(value: KotlinUuid) =
      value.toLongs { mostSignificantBits, leastSignificantBits ->
        TypesUuid(mostSignificantBits.toULong() to leastSignificantBits.toULong())
      }
  }
}
