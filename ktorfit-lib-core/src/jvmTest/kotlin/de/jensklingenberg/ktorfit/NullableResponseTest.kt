package de.jensklingenberg.ktorfit

import de.jensklingenberg.ktorfit.converter.Converter
import de.jensklingenberg.ktorfit.converter.builtin.DontSwallowExceptionsConverterFactory
import de.jensklingenberg.ktorfit.internal.InternalKtorfitApi
import de.jensklingenberg.ktorfit.internal.KtorfitConverterHelper
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.reflect.typeInfo
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertNull

class NullableResponseTest {
    @Test
    fun defaultConverterAcceptsNullBody() =
        runTest {
            assertNullBody()
        }

    @Test
    fun dontSwallowExceptionsConverterAcceptsNullBody() =
        runTest {
            assertNullBody(DontSwallowExceptionsConverterFactory())
        }

    @OptIn(InternalKtorfitApi::class)
    private suspend fun assertNullBody(vararg factories: Converter.Factory) {
        val engine =
            MockEngine {
                respond("null", headers = headersOf(HttpHeaders.ContentType, "application/json"))
            }
        HttpClient(engine) { install(ContentNegotiation) { json() } }.use { client ->
            val ktorfit =
                Ktorfit
                    .Builder()
                    .httpClient(client)
                    .converterFactories(*factories)
                    .build()
            val tags =
                KtorfitConverterHelper(ktorfit).suspendRequest<List<String>?>(
                    client,
                    { url("https://example.com/tags") },
                    typeInfo<List<String>?>(),
                )
            assertNull(tags)
        }
    }
}
