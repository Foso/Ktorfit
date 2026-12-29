# RequestParameterConverter

```kotlin
@GET("posts/{postId}/comments")
suspend fun getCommentsById(@RequestType(Int::class) @Path("postId") postId: String): List<Comment>
```

You can set RequestType at a parameter with a type to which the parameter should be converted.

For a nullable parameter, Ktorfit calls the converter only when the value is non-null.
For example, `@RequestType(Int::class) @Query("id") id: String?` omits the query parameter when `id` is null.

Then you need to implement a Converter factory with a RequestParameterConverter. 

```kotlin
class StringToIntRequestConverterFactory : Converter.Factory {
    override fun requestParameterConverter(
        parameterType: KClass<*>,
        requestType: KClass<*>
    ): Converter.RequestParameterConverter? {
        return object : Converter.RequestParameterConverter {
            override fun convert(data: Any): Any {
                //convert the data
            }
        }
    }
}
```

```kotlin
ktorfit.converterFactories(StringToIntRequestConverterFactory())
```
