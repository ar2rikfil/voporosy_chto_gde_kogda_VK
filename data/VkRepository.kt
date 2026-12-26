package ru.example.cards.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@Serializable
data class Post(
    val id: Long,
    @SerialName("owner_id")
    val ownerId: Long,
    val text: String = ""
)

@Serializable
data class WallPage(
    val count: Int = 0,
    val items: List<Post> = emptyList()
)

@Serializable
data class VkError(
    @SerialName("error_code")
    val code: Int,
    @SerialName("error_msg")
    val message: String = ""
)

@Serializable
data class WallResponse(
    val response: WallPage? = null,
    val error: VkError? = null
)

interface VkApi {
    @FormUrlEncoded
    @POST("wall.get")
    suspend fun wallGet(
        @Field("domain") domain: String,
        @Field("count") count: Int,
        @Field("access_token") token: String,
        @Field("v") version: String = "5.199"
    ): WallResponse
}

class VkApiException(val code: Int) : Exception("VK API error $code")
class EmptyVkResponseException : Exception()

class VkRepository(private val api: VkApi) {
    suspend fun getPosts(
        domain: String,
        count: Int,
        token: String
    ): List<Post> {
        require(domain.matches(Regex("[A-Za-z0-9_.-]+"))) {
            "Введите короткое имя сообщества, а не URL"
        }
        require(count in 1..100) { "Количество должно быть от 1 до 100" }
        require(token.isNotBlank()) { "Введите access token VK" }

        val result = api.wallGet(domain, count, token)

        result.error?.let { throw VkApiException(it.code) }

        return result.response?.items
            ?.takeIf { it.isNotEmpty() }
            ?: throw EmptyVkResponseException()
    }
}

fun createVkApi(
    baseUrl: String = "https://api.vk.com/method/",
    client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        // Никаких logging interceptors: запрос содержит токен.
        .build()
): VkApi {
    val json = Json {
        ignoreUnknownKeys = true
    }

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(VkApi::class.java)
}
