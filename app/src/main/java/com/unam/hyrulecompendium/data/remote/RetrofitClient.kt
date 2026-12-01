package com.unam.hyrulecompendium.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Cliente Retrofit apuntando a la API oficial v3 de Hyrule Compendium
object RetrofitClient {

    private const val BASE_COMPENDIUM_URL = "https://api.hyrule-compendium.com/v3/compendium/"
    private const val BASE_ROOT_URL = "https://api.hyrule-compendium.com/v3/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private fun <T> createService(baseUrl: String, serviceClass: Class<T>): T {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(serviceClass)
    }

    val apiService: CompendiumApiService by lazy {
        createService(BASE_COMPENDIUM_URL, CompendiumApiService::class.java)
    }

    val regionsApiService: HyruleRegionsApiService by lazy {
        createService(BASE_ROOT_URL, HyruleRegionsApiService::class.java)
    }
}
