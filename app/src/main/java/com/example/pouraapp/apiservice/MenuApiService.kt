package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ApiMessageResponse
import com.example.pouraapp.modeldata.MenuListResponse
import com.example.pouraapp.modeldata.MenuRequest
import com.example.pouraapp.modeldata.MenuSingleResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MenuApiService {
    @GET("menus")
    suspend fun getAll(@Query("search") search: String? = null): MenuListResponse

    @GET("menus/{id}")
    suspend fun getById(@Path("id") id: String): MenuSingleResponse

    @POST("menus")
    suspend fun create(@Body request: MenuRequest): MenuSingleResponse

    @PUT("menus/{id}")
    suspend fun update(@Path("id") id: String, @Body request: MenuRequest): MenuSingleResponse

    @DELETE("menus/{id}")
    suspend fun delete(@Path("id") id: String): ApiMessageResponse
}
