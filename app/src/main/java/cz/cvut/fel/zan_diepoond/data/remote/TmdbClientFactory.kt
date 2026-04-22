package cz.cvut.fel.zan_diepoond.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import cz.cvut.fel.zan_diepoond.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Továrna pro vytvoření Retrofit klienta pro TMDB API.
 *
 * Konfigurace:
 * - Base URL z BuildConfig (TMDB_BASE_URL)
 * - API klíč se automaticky přidává do každého requestu přes Interceptor
 * - OkHttp logging interceptor logguje request/response do Logcat (jen v Debug)
 * - Moshi s KotlinJsonAdapterFactory pro reflection-based JSON parsing
 */
object TmdbClientFactory {

    /**
     * Vytvoří a vrátí nakonfigurovaný TmdbApi klient.
     * Volá se jednou z AppContainer.
     */
    fun create(): TmdbApi {
        val okHttpClient = buildOkHttpClient()
        val moshi = buildMoshi()

        val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(TmdbApi::class.java)
    }

    /**
     * - 30s timeouty
     */
    private fun buildOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(ApiKeyInterceptor(BuildConfig.TMDB_API_KEY))
            .addInterceptor(buildLoggingInterceptor())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private fun buildLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    /**
     * Moshi s Kotlin reflection adapter.
     */
    private fun buildMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }
}

/**
 * Interceptor, který přidává api_key query parameter do každého requestu.
 */
private class ApiKeyInterceptor(private val apiKey: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val originalRequest = chain.request()
        val newUrl = originalRequest.url.newBuilder()
            .addQueryParameter("api_key", apiKey)
            .build()
        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()
        return chain.proceed(newRequest)
    }
}