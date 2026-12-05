package de.jensklingenberg.ktorfit

import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.kspSourcesDir
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ThrowsAnnotationTest {
    private fun generate(source: SourceFile): String {
        val compilation = getCompilation(listOf(source)).apply { compile() }
        return File(compilation.kspSourcesDir, "/kotlin/com/example/api/_TestServiceImpl.kt").readText()
    }

    @Test
    fun `when Throws annotation is used it should be added to the generated implementation`() {
        val source =
            SourceFile.kotlin(
                "Source.kt",
                """package com.example.api
import de.jensklingenberg.ktorfit.http.GET

interface TestService {
    @GET("posts")
    @Throws(Exception::class)
    suspend fun test(): String
}
    """,
            )

        val actualSource = generate(source)

        assertTrue(
            actualSource,
            actualSource.contains(
                """
  @Throws(Exception::class)
  override suspend fun test(): String {""",
            ),
        )
        // It must not be passed on as a request attribute
        assertFalse(actualSource, actualSource.contains("annotationsAttributeKey"))
    }

    @Test
    fun `when Throws annotation has multiple exception classes all of them should be kept`() {
        val source =
            SourceFile.kotlin(
                "Source.kt",
                """package com.example.api
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import java.io.IOException

interface TestService {
    @GET("posts")
    @Throws(IOException::class, IllegalArgumentException::class)
    suspend fun test1(): String

    @POST("posts")
    fun test2(): String
}
    """,
            )

        val actualSource = generate(source)

        assertTrue(
            actualSource,
            actualSource.contains(
                """
  @Throws(
    IOException::class,
    IllegalArgumentException::class,
  )
  override suspend fun test1(): String {""",
            ) ||
                actualSource.contains(
                    """
  @Throws(IOException::class, IllegalArgumentException::class)
  override suspend fun test1(): String {""",
                ),
        )
        assertTrue(actualSource, actualSource.contains("import java.io.IOException"))
        assertTrue(actualSource, actualSource.contains("\n  override fun test2(): String {"))
    }

    @Test
    fun `when Throws annotation is used with other annotations only the others become attributes`() {
        val source =
            SourceFile.kotlin(
                "Source.kt",
                """package com.example.api
import de.jensklingenberg.ktorfit.http.GET

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class CustomThrows

interface TestService {
    @GET("posts")
    @CustomThrows
    @Throws(Exception::class)
    suspend fun test(): String
}
    """,
            )

        val actualSource = generate(source)

        val attributes = actualSource.substringAfter("attributes.put(annotationsAttributeKey, listOf(").substringBefore("))")
        assertTrue(actualSource, attributes.contains("CustomThrows()"))
        assertFalse(actualSource, attributes.contains("Throws(Exception::class)"))
        assertTrue(actualSource, actualSource.contains("@Throws(Exception::class)\n  override suspend fun test()"))
    }
}
