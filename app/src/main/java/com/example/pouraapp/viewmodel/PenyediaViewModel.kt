package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pouraapp.repositori.PouraApplication

fun CreationExtras.pouraApplication(): PouraApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PouraApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(pouraApplication().container.authRepository)
        }
        initializer {
            RawMaterialViewModel(pouraApplication().container.rawMaterialRepository)
        }
        initializer {
            MenuViewModel(
                pouraApplication().container.menuRepository,
                pouraApplication().container.rawMaterialRepository
            )
        }
        initializer {
            RestockViewModel(
                pouraApplication().container.restockRepository,
                pouraApplication().container.rawMaterialRepository
            )
        }
        initializer {
            OrderViewModel(
                pouraApplication().container.orderRepository,
                pouraApplication().container.menuRepository,
                pouraApplication().container.fileStorageHelper
            )
        }
        initializer {
            OpnameReportViewModel(
                pouraApplication().container.opnameReportRepository,
                pouraApplication().container.rawMaterialRepository,
                pouraApplication().container.fileStorageHelper
            )
        }
        initializer {
            FileStorageViewModel(pouraApplication().container.fileStorageHelper)
        }
    }
}
