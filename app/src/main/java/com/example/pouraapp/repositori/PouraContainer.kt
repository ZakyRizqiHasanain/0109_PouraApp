package com.example.pouraapp.repositori

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.pouraapp.apiservice.ApiConfig
import com.example.pouraapp.apiservice.AuthApiService
import com.example.pouraapp.apiservice.MenuApiService
import com.example.pouraapp.apiservice.OpnameApiService
import com.example.pouraapp.apiservice.OrderApiService
import com.example.pouraapp.apiservice.RawMaterialApiService
import com.example.pouraapp.apiservice.ReportApiService
import com.example.pouraapp.apiservice.RestockApiService
import com.example.pouraapp.local.FileStorageHelper
import com.example.pouraapp.local.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

interface PouraContainer {
    val sessionManager: SessionManager
    val fileStorageHelper: FileStorageHelper
    val authRepository: AuthRepository
    val rawMaterialRepository: RawMaterialRepository
    val menuRepository: MenuRepository
    val restockRepository: RestockRepository
    val orderRepository: OrderRepository
    val opnameReportRepository: OpnameReportRepository
    val sessionExpiredEvents: SharedFlow<Unit>
}

class DefaultPouraContainer(context: Context) : PouraContainer {
    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    override val sessionManager: SessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    override val fileStorageHelper: FileStorageHelper by lazy {
        FileStorageHelper(context.applicationContext)
    }

    private val isDebug: Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    private val plainRetrofit by lazy { ApiConfig.createPlainRetrofit(isDebug = isDebug) }

    private val authApiService: AuthApiService by lazy {
        plainRetrofit.create(AuthApiService::class.java)
    }

    private val authenticatedRetrofit by lazy {
        ApiConfig.createAuthenticatedRetrofit(
            sessionManager = sessionManager,
            authApiService = authApiService,
            isDebug = isDebug,
            onSessionExpired = { _sessionExpiredEvents.tryEmit(Unit) }
        )
    }

    private val rawMaterialApiService: RawMaterialApiService by lazy {
        authenticatedRetrofit.create(RawMaterialApiService::class.java)
    }

    private val menuApiService: MenuApiService by lazy {
        authenticatedRetrofit.create(MenuApiService::class.java)
    }

    private val restockApiService: RestockApiService by lazy {
        authenticatedRetrofit.create(RestockApiService::class.java)
    }

    private val orderApiService: OrderApiService by lazy {
        authenticatedRetrofit.create(OrderApiService::class.java)
    }

    private val opnameApiService: OpnameApiService by lazy {
        authenticatedRetrofit.create(OpnameApiService::class.java)
    }

    private val reportApiService: ReportApiService by lazy {
        authenticatedRetrofit.create(ReportApiService::class.java)
    }

    override val authRepository: AuthRepository by lazy {
        NetworkAuthRepository(authApiService, sessionManager)
    }

    override val rawMaterialRepository: RawMaterialRepository by lazy {
        NetworkRawMaterialRepository(rawMaterialApiService)
    }

    override val menuRepository: MenuRepository by lazy {
        NetworkMenuRepository(menuApiService)
    }

    override val restockRepository: RestockRepository by lazy {
        NetworkRestockRepository(restockApiService)
    }

    override val orderRepository: OrderRepository by lazy {
        NetworkOrderRepository(orderApiService)
    }

    override val opnameReportRepository: OpnameReportRepository by lazy {
        NetworkOpnameReportRepository(opnameApiService, reportApiService)
    }
}

class PouraApplication : Application() {
    lateinit var container: PouraContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultPouraContainer(this)
    }
}
