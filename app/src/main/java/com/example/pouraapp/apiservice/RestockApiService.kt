package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.RestockListResponse
import com.example.pouraapp.modeldata.RestockRequest
import com.example.pouraapp.modeldata.RestockSingleResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RestockApiService {
    @GET("restocks")
    suspend fun getAll(@Query("search") search: String? = null): RestockListResponse

    @GET("restocks/{id}")
    suspend fun getById(@Path("id") id: String): RestockSingleResponse

    @POST("restocks")
    suspend fun create(@Body request: RestockRequest): RestockSingleResponse

    @PUT("restocks/{id}")
    suspend fun update(@Path("id") id: String, @Body request: RestockRequest): RestockSingleResponse

    @DELETE("restocks/{id}")
    suspend fun delete(@Path("id") id: String): ApiMessageResponse
}
