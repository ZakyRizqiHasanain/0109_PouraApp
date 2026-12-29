package com.example.pouraapp.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OrderItemDto(
    @SerialName("menu_id") val menuId: String,
    @SerialName("menu_code") val menuCode: String = "",
    @SerialName("menu_name") val menuName: String = "",
    val quantity: Int,
    @SerialName("unit_selling_price") val unitSellingPrice: Double,
    @SerialName("unit_hpp_snapshot") val unitHppSnapshot: Double,
    @SerialName("subtotal_selling_price") val subtotalSellingPrice: Double = 0.0,
    @SerialName("subtotal_hpp_cost") val subtotalHppCost: Double = 0.0
)

@Serializable
data class OrderDto(
    val id: String,
    @SerialName("cashier_id") val cashierId: String = "",
    @SerialName("cashier_name") val cashierName: String = "",
    @SerialName("receipt_number") val receiptNumber: String,
    @SerialName("customer_name") val customerName: String,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("total_selling_price") val totalSellingPrice: Double,
    @SerialName("total_hpp_cost") val totalHppCost: Double,
    @SerialName("gross_profit") val grossProfit: Double,
    @SerialName("payment_amount") val paymentAmount: Double,
    @SerialName("change_amount") val changeAmount: Double,
    @SerialName("order_date") val orderDate: String = "",
    val items: List<OrderItemDto> = emptyList()
)

@Serializable
data class OrderSummaryDto(
    @SerialName("total_transactions") val totalTransactions: Int = 0,
    @SerialName("total_revenue") val totalRevenue: Double = 0.0,
    @SerialName("total_hpp") val totalHpp: Double = 0.0,
    @SerialName("total_gross_profit") val totalGrossProfit: Double = 0.0
)

@Serializable
data class OrderCartItemInput(
    @SerialName("menu_id") val menuId: String,
    val quantity: Int
)

@Serializable
data class CreateOrderRequest(
    @SerialName("customer_name") val customerName: String,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("payment_amount") val paymentAmount: Double,
    val items: List<OrderCartItemInput>
)

@Serializable
data class UpdateOrderRequest(
    @SerialName("customer_name") val customerName: String,
    @SerialName("payment_method") val paymentMethod: String,
    @SerialName("payment_amount") val paymentAmount: Double
)

@Serializable
data class OrderListResponse(
    val message: String = "",
    val summary: OrderSummaryDto = OrderSummaryDto(),
    val data: List<OrderDto> = emptyList()
)

@Serializable
data class OrderSingleResponse(
    val message: String = "",
    val data: OrderDto
)
