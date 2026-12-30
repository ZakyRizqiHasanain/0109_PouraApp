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

object DestinasiRestock : DestinasiNavigasi {
    override val route = "restocks"
    override val title = "Pengadaan / Restock Bahan"
}

object DestinasiFormRestock : DestinasiNavigasi {
    override val route = "restock_form"
    const val argId = "restockId"
    val routeWithOptionalArg = "$route?$argId={$argId}"
    override val title = "Form Restock Bahan"

    fun createRoute(restockId: String? = null): String {
        return if (restockId.isNullOrBlank()) route else "$route?$argId=$restockId"
    }
}

object DestinasiPosOrder : DestinasiNavigasi {
    override val route = "pos_order"
    override val title = "Pemesanan Kasir (POS)"
}

object DestinasiOrderHistory : DestinasiNavigasi {
    override val route = "order_history"
    override val title = "Riwayat Transaksi"
}

object DestinasiOpnamePnl : DestinasiNavigasi {
    override val route = "opnames_pnl"
    override val title = "Audit Opname & Laba-Rugi"
}

object DestinasiFormOpname : DestinasiNavigasi {
    override val route = "opname_form"
    const val argId = "opnameId"
    val routeWithOptionalArg = "$route?$argId={$argId}"
    override val title = "Form Audit Stock Opname"

    fun createRoute(opnameId: String? = null): String {
        return if (opnameId.isNullOrBlank()) route else "$route?$argId=$opnameId"
    }
}

object DestinasiFileStorage : DestinasiNavigasi {
    override val route = "file_storage"
    override val title = "Arsip File Lokal (.txt)"
}
