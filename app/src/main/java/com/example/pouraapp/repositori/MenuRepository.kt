package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.MenuApiService
import com.example.pouraapp.modeldata.MenuDto
import com.example.pouraapp.modeldata.MenuRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface MenuRepository {
    suspend fun getAll(search: String? = null): Result<List<MenuDto>>
    suspend fun getById(id: String): Result<MenuDto>
    suspend fun create(request: MenuRequest): Result<MenuDto>
    suspend fun update(id: String, request: MenuRequest): Result<MenuDto>
    suspend fun delete(id: String): Result<String>
}

class NetworkMenuRepository(
    private val apiService: MenuApiService
) : MenuRepository {

    override suspend fun getAll(search: String?): Result<List<MenuDto>> = runSafeApiCall {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        apiService.getAll(cleanSearch).data
    }

    override suspend fun getById(id: String): Result<MenuDto> = runSafeApiCall {
        apiService.getById(id).data
    }

    override suspend fun create(request: MenuRequest): Result<MenuDto> = runSafeApiCall {
        apiService.create(request).data
    }

    override suspend fun update(id: String, request: MenuRequest): Result<MenuDto> = runSafeApiCall {
        apiService.update(id, request).data
    }

    override suspend fun delete(id: String): Result<String> = runSafeApiCall {
        apiService.delete(id).message
    }
}
