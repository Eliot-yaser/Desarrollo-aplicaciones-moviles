package com.example.mpazpro1.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Conexion con Spring Boot desde el emulador Android
    private const val BASE_URL = "http://127.0.0.1:8080/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor { chain ->

            val request = chain.request()
            val authorization = SessionManager.obtenerAuthorization()

            val nuevaRequest = if (
                authorization != null &&
                request.header("Authorization") == null &&
                request.url.encodedPath != "/api/auth/login"
            ) {
                request.newBuilder()
                    .header("Authorization", authorization)
                    .build()
            } else {
                request
            }

            chain.proceed(nuevaRequest)
        }
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi =
        retrofit.create(AuthApi::class.java)

    val recursoApi: RecursoApi =
        retrofit.create(RecursoApi::class.java)
}
