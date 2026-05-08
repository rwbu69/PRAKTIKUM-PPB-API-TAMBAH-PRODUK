package com.example.k2_latihanapi.api

import com.example.k2_latihanapi.model.LoginBody
import com.example.k2_latihanapi.model.LoginResponse
import com.example.k2_latihanapi.model.Product
import com.example.k2_latihanapi.model.ProductBody
import com.example.k2_latihanapi.model.ProductResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @POST("login")
    suspend fun login(@Body body: LoginBody) : Response<LoginResponse>

    @POST("logout")
    suspend fun logout() : Response<Unit>


    @GET("products")
    suspend fun getProducts() : Response<ProductResponse>

    @POST("products")
    suspend fun createProduct(@Body body: ProductBody):Response<Product>
}