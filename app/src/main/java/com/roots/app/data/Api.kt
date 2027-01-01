package com.roots.app.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object Api {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

    val roots: RootsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://roots-server-48cz.onrender.com/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RootsApi::class.java)
    }
}