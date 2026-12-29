package com.example.pouraapp.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RestockDto(
    val id: String,
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("created_by") val createdBy: String = "",
    @SerialName("invoice_number") val invoiceNumber: String,
    @SerialName("supplier_name") val supplierName: String,
    @SerialName("quantity_added") val quantityAdded: Double,
    @SerialName("purchase_unit_cost") val purchaseUnitCost: Double,
    @SerialName("total_cost") val totalCost: Double,
    val notes: String? = null,
    @SerialName("restock_date") val restockDate: String = "",
    @SerialName("raw_material_code") val rawMaterialCode: String = "",
    @SerialName("raw_material_name") val rawMaterialName: String = "",
    val unit: String = "",
    @SerialName("current_material_stock") val currentMaterialStock: Double = 0.0,
    @SerialName("current_material_unit_cost") val currentMaterialUnitCost: Double = 0.0,
    @SerialName("created_by_name") val createdByName: String = ""
)

@Serializable
data class RestockRequest(
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("invoice_number") val invoiceNumber: String,
    @SerialName("supplier_name") val supplierName: String,
    @SerialName("quantity_added") val quantityAdded: Double,
    @SerialName("purchase_unit_cost") val purchaseUnitCost: Double? = null,
    @SerialName("total_cost") val totalCost: Double? = null,
    val notes: String? = null
)

@Serializable
data class RestockListResponse(
    val message: String = "",
    val data: List<RestockDto> = emptyList()
)

@Serializable
data class RestockSingleResponse(
    val message: String = "",
    val data: RestockDto
)
