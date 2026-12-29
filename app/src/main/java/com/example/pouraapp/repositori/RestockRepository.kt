package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.RestockApiService
import com.example.pouraapp.modeldata.RestockDto
import com.example.pouraapp.modeldata.RestockRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface RestockRepository {
    suspend fun getAll(search: String? = null): Result<List<RestockDto>>
    suspend fun getById(id: String): Result<RestockDto>
    suspend fun create(request: RestockRequest): Result<RestockDto>
    suspend fun update(id: String, request: RestockRequest): Result<RestockDto>
    suspend fun delete(id: String): Result<String>
}

class NetworkRestockRepository(
    private val apiService: RestockApiService
) : RestockRepository {

    override suspend fun getAll(search: String?): Result<List<RestockDto>> = runSafeApiCall {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        apiService.getAll(cleanSearch).data
    }

    override suspend fun getById(id: String): Result<RestockDto> = runSafeApiCall {
        apiService.getById(id).data
    }

    override suspend fun create(request: RestockRequest): Result<RestockDto> = runSafeApiCall {
        apiService.create(request).data
    }

    override suspend fun update(id: String, request: RestockRequest): Result<RestockDto> = runSafeApiCall {
        apiService.update(id, request).data
    }

    override suspend fun delete(id: String): Result<String> = runSafeApiCall {
        apiService.delete(id).message
    }
}
