package de.jensklingenberg.ktorfit

import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Query
import de.jensklingenberg.ktorfit.http.RequestType
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

interface NullableRequestTypeApi {
    @GET("posts")
    suspend fun posts(
        @RequestType(Int::class) @Query("id") id: String?,
    ): String
}

class NullableRequestTypeTest {
    @Test
    fun omitNullAndConvertPresentQueryParameter() =
        runTest {
            val engine = MockEngine { respond("ok") }
            HttpClient(engine).use { client ->
                val ktorfit =
                    Ktorfit
                        .Builder()
                        .baseUrl("https://example.com/")
                        .httpClient(client)
                        .converterFactories(TestStringToIntRequestConverter())
                        .build()
                val api = _NullableRequestTypeApiProvider().create(ktorfit)

                api.posts(null)
                api.posts("007")

                assertFalse("id" in engine.requestHistory[0].url.parameters)
                assertEquals("7", engine.requestHistory[1].url.parameters["id"])
            }
        }
}
