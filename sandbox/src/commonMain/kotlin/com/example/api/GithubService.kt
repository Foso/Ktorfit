package com.example.api

import com.example.model.github.GithubFollowerResponseItem
import com.example.model.github.Issuedata
import com.example.model.github.TestReeeItem
import de.jensklingenberg.ktorfit.Call
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.Header
import de.jensklingenberg.ktorfit.http.Headers
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.cancellation.CancellationException

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class CustomThrows

interface GithubService {
    companion object {
        const val baseUrl = "https://api.github.com/"
    }

    @Headers(
        "Accept: application/vnd.github.v3+json",
        "Authorization: token ghp_abcdefgh",
        "Content-Type: application/json"
    )
    @Throws(Exception::class)
    @POST("repos/foso/experimental/issues")
    suspend fun createIssue(
        @Body body: Map<*, String>,
        @Header("Acci") headi: String?
    ): String

    @Throws(IllegalStateException::class, CancellationException::class)
    @POST("repos/foso/experimental/issues")
    suspend fun createIssue2(
        @Body body: Issuedata,
        @Header("Acci") headi: String?
    ): Call<Map<String?, Int>>

    @Headers(
        "Accept: application/vnd.github.v3+json",
        "Authorization: token ghp_abcdefgh",
        "Content-Type: application/json"
    )
    @GET("user/followers")
    fun getFollowers(): Flow<List<GithubFollowerResponseItem>>

    @Headers(
        "Accept: application/vnd.github.v3+json",
        "Authorization: token ghp_abcdefgh",
        "Content-Type: application/json"
    )
    @GET("repos/{owner}/{repo}/commits")
    fun listCommits(
        @Path owner: String,
        @Path repo: String
    ): Flow<List<TestReeeItem>>
}
