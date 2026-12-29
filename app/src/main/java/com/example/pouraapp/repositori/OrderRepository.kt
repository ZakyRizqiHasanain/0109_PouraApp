package com.example.pouraapp.repositori

import com.example.pouraapp.apiservice.OrderApiService
import com.example.pouraapp.modeldata.CreateOrderRequest
import com.example.pouraapp.modeldata.OrderDto
import com.example.pouraapp.modeldata.OrderListResponse
import com.example.pouraapp.modeldata.UpdateOrderRequest
import com.example.pouraapp.modeldata.runSafeApiCall

interface OrderRepository {
    suspend fun getAll(search: String? = null): Result<OrderListResponse>
    suspend fun getById(id: String): Result<OrderDto>
    suspend fun create(request: CreateOrderRequest): Result<OrderDto>
    suspend fun update(id: String, request: UpdateOrderRequest): Result<OrderDto>
    suspend fun delete(id: String): Result<String>
}

class NetworkOrderRepository(
    private val apiService: OrderApiService
) : OrderRepository {

    override suspend fun getAll(search: String?): Result<OrderListResponse> = runSafeApiCall {
        val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
        apiService.getAll(cleanSearch)
    }

    override suspend fun getById(id: String): Result<OrderDto> = runSafeApiCall {
        apiService.getById(id).data
    }

    override suspend fun create(request: CreateOrderRequest): Result<OrderDto> = runSafeApiCall {
        apiService.create(request).data
    }

    override suspend fun update(id: String, request: UpdateOrderRequest): Result<OrderDto> = runSafeApiCall {
        apiService.update(id, request).data
    }

    override suspend fun delete(id: String): Result<String> = runSafeApiCall {
        apiService.delete(id).message
    }
}
