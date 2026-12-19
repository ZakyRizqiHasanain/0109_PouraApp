package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.RawMaterialApiService
import com.example.pouraapp.modeldata.RawMaterialDetailDto
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.modeldata.RawMaterialRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface RawMaterialRepository {
    suspend fun getAll(search: String? = null): Result<List<RawMaterialDto>>
    suspend fun getById(id: String): Result<RawMaterialDetailDto>
    suspend fun create(request: RawMaterialRequest): Result<RawMaterialDto>
    suspend fun update(id: String, request: RawMaterialRequest): Result<RawMaterialDto>
    suspend fun delete(id: String): Result<String>
}

class NetworkRawMaterialRepository(
    private val apiService: RawMaterialApiService
) : RawMaterialRepository {

    override suspend fun getAll(search: String?): Result<List<RawMaterialDto>> = runSafeApiCall {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        apiService.getAll(cleanSearch).data
    }

    override suspend fun getById(id: String): Result<RawMaterialDetailDto> = runSafeApiCall {
        apiService.getById(id).data
    }

    override suspend fun create(request: RawMaterialRequest): Result<RawMaterialDto> = runSafeApiCall {
        apiService.create(request).data
    }

    override suspend fun update(id: String, request: RawMaterialRequest): Result<RawMaterialDto> = runSafeApiCall {
        apiService.update(id, request).data
    }

    override suspend fun delete(id: String): Result<String> = runSafeApiCall {
        apiService.delete(id).message
    }
}
