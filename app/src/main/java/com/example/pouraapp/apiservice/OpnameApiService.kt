package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.StockOpnameListResponse
import com.example.pouraapp.modeldata.StockOpnameRequest
import com.example.pouraapp.modeldata.StockOpnameSingleResponse
import com.example.pouraapp.modeldata.StockOpnameUpdateRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface OpnameApiService {
    @GET("stock-opnames")
    suspend fun getAll(@Query("search") search: String? = null): StockOpnameListResponse

    @GET("stock-opnames/{id}")
    suspend fun getById(@Path("id") id: String): StockOpnameSingleResponse

    @POST("stock-opnames")
    suspend fun create(@Body request: StockOpnameRequest): StockOpnameSingleResponse

    @PUT("stock-opnames/{id}")
    suspend fun update(@Path("id") id: String, @Body request: StockOpnameUpdateRequest): StockOpnameSingleResponse

    @DELETE("stock-opnames/{id}")
    suspend fun delete(@Path("id") id: String): ApiMessageResponse
}
