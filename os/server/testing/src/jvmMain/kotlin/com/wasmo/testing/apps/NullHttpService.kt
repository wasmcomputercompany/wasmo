package com.wasmo.testing.apps

import com.wasmo.framework.NotFoundUserException
import wit.wasmo.http.v0_1_0.HttpRequest
import wit.wasmo.http.v0_1_0.HttpService

// TODO: return a 404 status code instead of throwing.
object NullHttpService : HttpService {
  override suspend fun execute(request: HttpRequest) = throw NotFoundUserException()
}
