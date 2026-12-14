package com.example.upfit.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Modelos de Dados (Mapeiam o JSON da API)
data class TacoFood(
    val id: Int,
    val description: String,
    val attributes: TacoAttributes?
)

data class TacoAttributes(
    val energy: TacoEnergy?
)

data class TacoEnergy(
    val kcal: Double?
)

// 2. Interface da API
interface TacoApiService {
    @GET("api/v1/food")
    suspend fun getTodosAlimentos(): List<TacoFood>
}

// 3. Cliente Retrofit (Singleton)
object RetrofitClient {
    val api: TacoApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://taco-api.onrender.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TacoApiService::class.java)
    }
}