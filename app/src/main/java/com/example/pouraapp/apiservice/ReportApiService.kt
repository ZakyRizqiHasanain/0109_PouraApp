package com.example.pouraapp.apiservice

import com.example.pouraapp.modeldata.ProfitLossResponse
import retrofit2.http.GET

interface ReportApiService {
    @GET("reports/pnl")
    suspend fun getProfitLoss(): ProfitLossResponse
}
