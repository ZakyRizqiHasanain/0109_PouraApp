package com.example.pouraapp.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StockOpnameDto(
    val id: String,
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("user_id") val userId: String = "",
    @SerialName("opname_code") val opnameCode: String,
    @SerialName("system_stock") val systemStock: Double,
    @SerialName("physical_stock") val physicalStock: Double,
    @SerialName("discrepancy_qty") val discrepancyQty: Double,
    @SerialName("discrepancy_status") val discrepancyStatus: String = "Sesuai",
    @SerialName("unit_cost_snapshot") val unitCostSnapshot: Double,
    @SerialName("financial_impact") val financialImpact: Double,
    val reason: String,
    @SerialName("opname_date") val opnameDate: String = "",
    @SerialName("raw_material_code") val rawMaterialCode: String = "",
    @SerialName("raw_material_name") val rawMaterialName: String = "",
    val unit: String = "",
    @SerialName("user_name") val userName: String = ""
)

@Serializable
data class StockOpnameRequest(
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("opname_code") val opnameCode: String? = null,
    @SerialName("physical_stock") val physicalStock: Double,
    val reason: String
)

@Serializable
data class StockOpnameUpdateRequest(
    @SerialName("physical_stock") val physicalStock: Double,
    val reason: String
)

@Serializable
data class StockOpnameListResponse(
    val message: String = "",
    val data: List<StockOpnameDto> = emptyList()
)

@Serializable
data class StockOpnameSingleResponse(
    val message: String = "",
    val data: StockOpnameDto
)

@Serializable
data class ProfitLossDto(
    @SerialName("total_transactions") val totalTransactions: Int = 0,
    @SerialName("total_revenue") val totalRevenue: Double = 0.0,
    @SerialName("total_hpp") val totalHpp: Double = 0.0,
    @SerialName("gross_profit") val grossProfit: Double = 0.0,
    @SerialName("total_opnames") val totalOpnames: Int = 0,
    @SerialName("opname_loss") val opnameLoss: Double = 0.0,
    @SerialName("opname_surplus") val opnameSurplus: Double = 0.0,
    @SerialName("total_opname_impact") val totalOpnameImpact: Double = 0.0,
    @SerialName("net_profit") val netProfit: Double = 0.0,
    @SerialName("total_inventory_valuation") val totalInventoryValuation: Double = 0.0
)

@Serializable
data class ProfitLossResponse(
    val message: String = "",
    val data: ProfitLossDto
)
