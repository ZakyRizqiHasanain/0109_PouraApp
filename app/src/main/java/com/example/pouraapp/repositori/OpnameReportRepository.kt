package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.OpnameApiService
import com.example.pouraapp.apiservice.ReportApiService
import com.example.pouraapp.modeldata.ProfitLossDto
import com.example.pouraapp.modeldata.StockOpnameDto
import com.example.pouraapp.modeldata.StockOpnameRequest
import com.example.pouraapp.modeldata.StockOpnameUpdateRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface OpnameReportRepository {
    suspend fun getProfitLoss(): Result<ProfitLossDto>
    suspend fun getAllOpnames(search: String? = null): Result<List<StockOpnameDto>>
    suspend fun getOpnameById(id: String): Result<StockOpnameDto>
    suspend fun createOpname(request: StockOpnameRequest): Result<StockOpnameDto>
    suspend fun updateOpname(id: String, request: StockOpnameUpdateRequest): Result<StockOpnameDto>
    suspend fun deleteOpname(id: String): Result<String>
}

class NetworkOpnameReportRepository(
    private val opnameApiService: OpnameApiService,
    private val reportApiService: ReportApiService
) : OpnameReportRepository {

    override suspend fun getProfitLoss(): Result<ProfitLossDto> = runSafeApiCall {
        reportApiService.getProfitLoss().data
    }

    override suspend fun getAllOpnames(search: String?): Result<List<StockOpnameDto>> = runSafeApiCall {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        opnameApiService.getAll(cleanSearch).data
    }

    override suspend fun getOpnameById(id: String): Result<StockOpnameDto> = runSafeApiCall {
        opnameApiService.getById(id).data
    }

    override suspend fun createOpname(request: StockOpnameRequest): Result<StockOpnameDto> = runSafeApiCall {
        opnameApiService.create(request).data
    }

    override suspend fun updateOpname(
        id: String,
        request: StockOpnameUpdateRequest
    ): Result<StockOpnameDto> = runSafeApiCall {
        opnameApiService.update(id, request).data
    }

    override suspend fun deleteOpname(id: String): Result<String> = runSafeApiCall {
        opnameApiService.delete(id).message
    }
}
