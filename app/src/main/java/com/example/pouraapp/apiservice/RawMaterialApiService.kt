package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.RawMaterialDetailResponse
import com.example.pouraapp.modeldata.RawMaterialListResponse
import com.example.pouraapp.modeldata.RawMaterialRequest
import com.example.pouraapp.modeldata.RawMaterialSingleResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface RawMaterialApiService {
    @GET("raw-materials")
    suspend fun getAll(@Query("search") search: String? = null): RawMaterialListResponse

    @GET("raw-materials/{id}")
    suspend fun getById(@Path("id") id: String): RawMaterialDetailResponse

    @POST("raw-materials")
    suspend fun create(@Body request: RawMaterialRequest): RawMaterialSingleResponse

    @PUT("raw-materials/{id}")
    suspend fun update(@Path("id") id: String, @Body request: RawMaterialRequest): RawMaterialSingleResponse

    @DELETE("raw-materials/{id}")
    suspend fun delete(@Path("id") id: String): ApiMessageResponse
}
