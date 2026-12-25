package de.jensklingenberg.ktorfit

import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import java.lang.reflect.Proxy
import java.util.concurrent.Callable
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class ConcurrentProcessingTest {
    @Test
    fun `when processors run concurrently each one only uses its own resolver`() {
        val threadCount = 4
        val rounds = 100_000
        val barrier = CyclicBarrier(threadCount)
        val executor = Executors.newFixedThreadPool(threadCount)
        val environment =
            SymbolProcessorEnvironment(
                options = emptyMap(),
                kotlinVersion = KotlinVersion.CURRENT,
                codeGenerator = mock(),
                logger = mock()
            )

        try {
            val roundsWithWrongResolver =
                executor
                    .invokeAll(
                        List(threadCount) {
                            Callable {
                                (1..rounds).count {
                                    val lookups = AtomicInteger()
                                    val resolver = countingResolver(lookups)
                                    val processor = KtorfitProcessorProvider().create(environment)
                                    barrier.await()
                                    processor.process(resolver)
                                    barrier.await()
                                    lookups.get() != HTTP_ANNOTATION_COUNT
                                }
                            }
                        }
                    ).sumOf { it.get() }

            assertEquals(0, roundsWithWrongResolver)
        } finally {
            executor.shutdownNow()
        }
    }

    private fun countingResolver(lookups: AtomicInteger): Resolver =
        Proxy.newProxyInstance(
            Resolver::class.java.classLoader,
            arrayOf(Resolver::class.java)
        ) { _, method, _ ->
            check(method.name == "getSymbolsWithAnnotation") { "Unexpected call to ${method.name}" }
            lookups.incrementAndGet()
            emptySequence<Any>()
        } as Resolver

    private companion object {
        const val HTTP_ANNOTATION_COUNT = 8
    }
}
