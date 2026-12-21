package com.example.pouraapp.uicontroller.route

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val title = "Masuk Poura"
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val title = "Daftar Akun"
}

object DestinasiDashboard : DestinasiNavigasi {
    override val route = "dashboard"
    override val title = "Poura POS & Inventaris"
}

object DestinasiBahanBaku : DestinasiNavigasi {
    override val route = "raw_materials"
    override val title = "Stok Bahan Baku"
}

object DestinasiFormBahanBaku : DestinasiNavigasi {
    override val route = "raw_material_form"
    const val argId = "materialId"
    val routeWithOptionalArg = "$route?$argId={$argId}"
    override val title = "Form Bahan Baku"

    fun createRoute(materialId: String? = null): String {
        return if (materialId.isNullOrBlank()) route else "$route?$argId=$materialId"
    }
}

object DestinasiMenu : DestinasiNavigasi {
    override val route = "menus"
    override val title = "Katalog Menu & Resep HPP"
}

object DestinasiFormMenu : DestinasiNavigasi {
    override val route = "menu_form"
    const val argId = "menuId"
    val routeWithOptionalArg = "$route?$argId={$argId}"
    override val title = "Form Menu & Resep"

    fun createRoute(menuId: String? = null): String {
        return if (menuId.isNullOrBlank()) route else "$route?$argId=$menuId"
    }
}
