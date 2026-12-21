package com.example.pouraapp.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MenuRecipeDto(
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("raw_material_code") val rawMaterialCode: String = "",
    @SerialName("raw_material_name") val rawMaterialName: String = "",
    val unit: String = "",
    @SerialName("quantity_needed") val quantityNeeded: Double,
    @SerialName("current_stock") val currentStock: Double = 0.0,
    @SerialName("unit_cost") val unitCost: Double = 0.0,
    @SerialName("ingredient_cost") val ingredientCost: Double = 0.0
)

@Serializable
data class MenuDto(
    val id: String,
    val code: String,
    val name: String,
    val category: String,
    @SerialName("selling_price") val sellingPrice: Double,
    val description: String? = null,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("calculated_hpp") val calculatedHpp: Double = 0.0,
    @SerialName("profit_margin") val profitMargin: Double = 0.0,
    @SerialName("available_portions") val availablePortions: Int = 0,
    @SerialName("availability_status") val availabilityStatus: String = "Habis",
    @SerialName("limiting_material") val limitingMaterial: String? = null,
    val recipes: List<MenuRecipeDto> = emptyList()
)

@Serializable
data class RecipeInputDto(
    @SerialName("raw_material_id") val rawMaterialId: String,
    @SerialName("quantity_needed") val quantityNeeded: Double
)

@Serializable
data class MenuRequest(
    val code: String,
    val name: String,
    val category: String,
    @SerialName("selling_price") val sellingPrice: Double,
    val description: String? = null,
    val recipes: List<RecipeInputDto>
)

@Serializable
data class MenuListResponse(
    val message: String = "",
    val data: List<MenuDto> = emptyList()
)

@Serializable
data class MenuSingleResponse(
    val message: String = "",
    val data: MenuDto
)
