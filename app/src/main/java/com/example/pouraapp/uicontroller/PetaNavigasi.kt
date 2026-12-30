package com.example.pouraapp.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pouraapp.repositori.PouraApplication
import com.example.pouraapp.uicontroller.route.DestinasiBahanBaku
import com.example.pouraapp.uicontroller.route.DestinasiDashboard
import com.example.pouraapp.uicontroller.route.DestinasiFileStorage
import com.example.pouraapp.uicontroller.route.DestinasiFormBahanBaku
import com.example.pouraapp.uicontroller.route.DestinasiFormMenu
import com.example.pouraapp.uicontroller.route.DestinasiFormOpname
import com.example.pouraapp.uicontroller.route.DestinasiFormRestock
import com.example.pouraapp.uicontroller.route.DestinasiLogin
import com.example.pouraapp.uicontroller.route.DestinasiMenu
import com.example.pouraapp.uicontroller.route.DestinasiOpnamePnl
import com.example.pouraapp.uicontroller.route.DestinasiOrderHistory
import com.example.pouraapp.uicontroller.route.DestinasiPosOrder
import com.example.pouraapp.uicontroller.route.DestinasiRegister
import com.example.pouraapp.uicontroller.route.DestinasiRestock
import com.example.pouraapp.view.auth.LoginScreen
import com.example.pouraapp.view.auth.RegisterScreen
import com.example.pouraapp.view.dashboard.DashboardScreen
import com.example.pouraapp.view.filestorage.FileStorageScreen
import com.example.pouraapp.view.menu.MenuFormScreen
import com.example.pouraapp.view.menu.MenuListScreen
import com.example.pouraapp.view.opname.OpnameFormScreen
import com.example.pouraapp.view.opname.OpnameProfitLossScreen
import com.example.pouraapp.view.order.OrderHistoryScreen
import com.example.pouraapp.view.order.PosOrderScreen
import com.example.pouraapp.view.rawmaterial.RawMaterialFormScreen
import com.example.pouraapp.view.rawmaterial.RawMaterialListScreen
import com.example.pouraapp.view.restock.RestockFormScreen
import com.example.pouraapp.view.restock.RestockListScreen
import com.example.pouraapp.viewmodel.AuthViewModel
import com.example.pouraapp.viewmodel.FileStorageViewModel
import com.example.pouraapp.viewmodel.MenuViewModel
import com.example.pouraapp.viewmodel.OpnameReportViewModel
import com.example.pouraapp.viewmodel.OrderViewModel
import com.example.pouraapp.viewmodel.PenyediaViewModel
import com.example.pouraapp.viewmodel.RawMaterialViewModel
import com.example.pouraapp.viewmodel.RestockViewModel

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val rawMaterialViewModel: RawMaterialViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val menuViewModel: MenuViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val restockViewModel: RestockViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val orderViewModel: OrderViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val opnameReportViewModel: OpnameReportViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val fileStorageViewModel: FileStorageViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    val app = LocalContext.current.applicationContext as PouraApplication
    LaunchedEffect(Unit) {
        app.container.sessionExpiredEvents.collect {
            authViewModel.forceLogoutOnExpiredSession()
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val startDestination = if (authState.isLoggedIn) {
        DestinasiDashboard.route
    } else {
        DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiDashboard.route) {
            DashboardScreen(
                authState = authState,
                onOpenRawMaterials = {
                    navController.navigate(DestinasiBahanBaku.route)
                },
                onOpenMenus = {
                    navController.navigate(DestinasiMenu.route)
                },
                onOpenPosOrder = {
                    navController.navigate(DestinasiPosOrder.route)
                },
                onOpenOrderHistory = {
                    navController.navigate(DestinasiOrderHistory.route)
                },
                onOpenRestocks = {
                    navController.navigate(DestinasiRestock.route)
                },
                onOpenOpnamePnl = {
                    navController.navigate(DestinasiOpnamePnl.route)
                },
                onOpenFileStorage = {
                    navController.navigate(DestinasiFileStorage.route)
                },
                onLogoutConfirmed = {
                    authViewModel.logout {
                        navController.navigate(DestinasiLogin.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(DestinasiBahanBaku.route) {
            RawMaterialListScreen(
                viewModel = rawMaterialViewModel,
                isOwner = authState.isOwner,
                onNavigateBack = { navController.popBackStack() },
                onAddClick = {
                    navController.navigate(DestinasiFormBahanBaku.createRoute())
                },
                onEditClick = { id ->
                    navController.navigate(DestinasiFormBahanBaku.createRoute(id))
                }
            )
        }

        composable(
            route = DestinasiFormBahanBaku.routeWithOptionalArg,
            arguments = listOf(
                navArgument(DestinasiFormBahanBaku.argId) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                val materialId = backStackEntry.arguments?.getString(DestinasiFormBahanBaku.argId)
                RawMaterialFormScreen(
                    viewModel = rawMaterialViewModel,
                    materialId = materialId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(DestinasiMenu.route) {
            MenuListScreen(
                viewModel = menuViewModel,
                isOwner = authState.isOwner,
                onNavigateBack = { navController.popBackStack() },
                onAddClick = {
                    navController.navigate(DestinasiFormMenu.createRoute())
                },
                onEditClick = { id ->
                    navController.navigate(DestinasiFormMenu.createRoute(id))
                }
            )
        }

        composable(
            route = DestinasiFormMenu.routeWithOptionalArg,
            arguments = listOf(
                navArgument(DestinasiFormMenu.argId) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                val menuId = backStackEntry.arguments?.getString(DestinasiFormMenu.argId)
                MenuFormScreen(
                    viewModel = menuViewModel,
                    menuId = menuId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(DestinasiRestock.route) {
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                RestockListScreen(
                    viewModel = restockViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onAddClick = {
                        navController.navigate(DestinasiFormRestock.createRoute())
                    },
                    onEditClick = { id ->
                        navController.navigate(DestinasiFormRestock.createRoute(id))
                    }
                )
            }
        }

        composable(
            route = DestinasiFormRestock.routeWithOptionalArg,
            arguments = listOf(
                navArgument(DestinasiFormRestock.argId) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                val restockId = backStackEntry.arguments?.getString(DestinasiFormRestock.argId)
                RestockFormScreen(
                    viewModel = restockViewModel,
                    restockId = restockId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(DestinasiPosOrder.route) {
            PosOrderScreen(
                viewModel = orderViewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenHistory = {
                    navController.navigate(DestinasiOrderHistory.route)
                },
                onSaveReceipt = { order, onDone ->
                    fileStorageViewModel.saveOrderReceipt(order, onDone)
                }
            )
        }

        composable(DestinasiOrderHistory.route) {
            OrderHistoryScreen(
                viewModel = orderViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaveReceipt = { order, onDone ->
                    fileStorageViewModel.saveOrderReceipt(order, onDone)
                }
            )
        }

        composable(DestinasiOpnamePnl.route) {
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                OpnameProfitLossScreen(
                    viewModel = opnameReportViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onAddOpnameClick = {
                        navController.navigate(DestinasiFormOpname.createRoute())
                    },
                    onEditOpnameClick = { id ->
                        navController.navigate(DestinasiFormOpname.createRoute(id))
                    },
                    onOpenFileStorage = {
                        navController.navigate(DestinasiFileStorage.route)
                    }
                )
            }
        }

        composable(
            route = DestinasiFormOpname.routeWithOptionalArg,
            arguments = listOf(
                navArgument(DestinasiFormOpname.argId) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            OwnerRouteGuard(isOwner = authState.isOwner, onDenied = { navController.popBackStack() }) {
                val opnameId = backStackEntry.arguments?.getString(DestinasiFormOpname.argId)
                OpnameFormScreen(
                    viewModel = opnameReportViewModel,
                    opnameId = opnameId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable(DestinasiFileStorage.route) {
            FileStorageScreen(
                viewModel = fileStorageViewModel,
                isOwner = authState.isOwner,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun OwnerRouteGuard(
    isOwner: Boolean,
    onDenied: () -> Unit,
    content: @Composable () -> Unit
) {
    LaunchedEffect(isOwner) {
        if (!isOwner) {
            onDenied()
        }
    }
    if (isOwner) {
        content()
    }
}
