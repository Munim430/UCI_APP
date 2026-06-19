package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// ==========================================
// 1. GEMINI REST API DEFINITION
// ==========================================

@JsonClass(generateAdapter = true)
data class PpqMessage(
    val role: String,
    val content: String
)

@JsonClass(generateAdapter = true)
data class PpqRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<PpqMessage>,
    val temperature: Double = 0.7
)

@JsonClass(generateAdapter = true)
data class PpqChoice(
    val message: PpqMessage
)

@JsonClass(generateAdapter = true)
data class PpqResponse(
    val choices: List<PpqChoice>
)

interface PpqApi {
    @POST("chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: PpqRequest
    ): PpqResponse
}

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// ==========================================
// 2. SUPABASE REST API DEFINITION
// ==========================================

@JsonClass(generateAdapter = true)
data class SupabaseAuthRequest(
    val email: String,
    val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    val id: String,
    val email: String?
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    val access_token: String?,
    val token_type: String?,
    val user: SupabaseUser?
)

@JsonClass(generateAdapter = true)
data class SupabaseSignedUploadRequest(
    val expiresIn: Int = 3600
)

@JsonClass(generateAdapter = true)
data class SupabaseSignedUploadResponse(
    val url: String
)

@JsonClass(generateAdapter = true)
data class SupabaseSignedDownloadRequest(
    val expiresIn: Int = 3600
)

@JsonClass(generateAdapter = true)
data class SupabaseSignedDownloadResponse(
    val signedURL: String
)

interface SupabaseApi {
    // Auth: Sign In with Password
    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body body: SupabaseAuthRequest
    ): SupabaseAuthResponse

    // Auth: Sign Up
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body body: SupabaseAuthRequest
    ): SupabaseAuthResponse

    // Profiles table (GET and PUT/POST)
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("limit") limit: Int = 1
    ): List<Map<String, Any>>

    @POST("rest/v1/profiles")
    suspend fun insertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body profile: Map<String, Any>
    ): List<Map<String, Any>>

    // Chat History table (GET and POST)
    @GET("rest/v1/chat_history")
    suspend fun getChatHistory(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("email") emailFilter: String,
        @Query("select") select: String = "*"
    ): List<Map<String, Any>>

    @POST("rest/v1/chat_history")
    suspend fun insertChatHistory(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body chatMessage: Map<String, Any>
    ): List<Map<String, Any>>

    // Verified Programs table
    @GET("rest/v1/verified_programmes")
    suspend fun getVerifiedPrograms(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*"
    ): List<Map<String, Any>>

    @POST("rest/v1/verified_programmes")
    suspend fun insertVerifiedProgram(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body program: Map<String, Any>
    ): List<Map<String, Any>>

    // Get Signed Upload URL
    @POST("storage/v1/object/upload/sign/{bucket}/{path}")
    suspend fun getSignedUploadUrl(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @retrofit2.http.Path("bucket") bucket: String,
        @retrofit2.http.Path(value = "path", encoded = true) path: String,
        @Body request: SupabaseSignedUploadRequest
    ): SupabaseSignedUploadResponse

    // Get Signed Download URL
    @POST("storage/v1/object/sign/{bucket}/{path}")
    suspend fun getSignedDownloadUrl(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @retrofit2.http.Path("bucket") bucket: String,
        @retrofit2.http.Path(value = "path", encoded = true) path: String,
        @Body request: SupabaseSignedDownloadRequest
    ): SupabaseSignedDownloadResponse

    // Payment submissions table (GET, POST, PATCH)
    @GET("rest/v1/payment_submissions")
    suspend fun getPaymentSubmissions(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("select") select: String = "*",
        @Query("student_id") studentIdFilter: String? = null
    ): List<Map<String, Any>>

    @POST("rest/v1/payment_submissions")
    suspend fun insertPaymentSubmission(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Header("Prefer") prefer: String = "return=representation",
        @Body submission: Map<String, Any>
    ): List<Map<String, Any>>

    @PATCH("rest/v1/payment_submissions")
    suspend fun updatePaymentSubmission(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String,
        @Query("id") idFilter: String,
        @Body updates: Map<String, Any>
    ): List<Map<String, Any>>
}

// ==========================================
// 3. NETWORKING CLIENT PROVIDER
// ==========================================

object NetworkClient {
    private const val DEFAULT_SUPABASE_URL = "https://svymyknvftxthtuieimy.supabase.co/"
    private const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    val geminiService: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(GEMINI_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    val ppqService: PpqApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.ppq.ai/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PpqApi::class.java)
    }

    fun getSupabaseService(customUrl: String? = null): SupabaseApi {
        val url = if (customUrl.isNullOrBlank() || customUrl.contains("YOUR_SUPABASE")) {
            DEFAULT_SUPABASE_URL
        } else {
            if (customUrl.endsWith("/")) customUrl else "$customUrl/"
        }
        return Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SupabaseApi::class.java)
    }

    // Checking if Internet connection is present
    fun isInternetAvailable(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
    }
}
