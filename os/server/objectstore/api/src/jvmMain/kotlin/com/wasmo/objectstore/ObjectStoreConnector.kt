package com.wasmo.objectstore

import wit.wasmo.objectstore.v0_1_0.ObjectStore

interface ObjectStoreConnector {
  fun tryConnect(address: ObjectStoreAddress): ObjectStore?
}
