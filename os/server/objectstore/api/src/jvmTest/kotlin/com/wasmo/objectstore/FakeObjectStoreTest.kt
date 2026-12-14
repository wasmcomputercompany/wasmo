package com.wasmo.objectstore

import wasmo.objectstore.FakeObjectStore
import wit.wasmo.objectstore.v0_1_0.ObjectStore

class FakeObjectStoreTest : AbstractObjectStoreTest() {
  override val store: ObjectStore = FakeObjectStore()
}
