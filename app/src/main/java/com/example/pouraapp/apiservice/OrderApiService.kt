package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.CreateOrderRequest
import com.example.pouraapp.modeldata.OrderListResponse
import com.example.pouraapp.modeldata.OrderSingleResponse
import com.example.pouraapp.modeldata.UpdateOrderRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OrderApiService {
    @GET("orders")
    suspend fun getAll(@Query("search") search: String? = null): OrderListResponse

    @GET("orders/{id}")
    suspend fun getById(@Path("id") id: String): OrderSingleResponse

    @POST("orders")
    suspend fun create(@Body request: CreateOrderRequest): OrderSingleResponse

    @PUT("orders/{id}")
    suspend fun update(@Path("id") id: String, @Body request: UpdateOrderRequest): OrderSingleResponse

    @DELETE("orders/{id}")
    suspend fun delete(@Path("id") id: String): ApiMessageResponse
}
