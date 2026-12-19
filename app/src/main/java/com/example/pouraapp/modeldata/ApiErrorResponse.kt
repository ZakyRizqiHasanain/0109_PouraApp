package com.example.pouraapp.modeldata

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

@Serializable
data class ApiMessageResponse(
    val message: String = ""
)

class ApiException(
    val code: Int,
    override val message: String
) : Exception(message)

private val errorJson = Json { ignoreUnknownKeys = true }

/**
 * Menjalankan pemanggilan API Retrofit secara aman dan mengekstrak pesan error JSON dari server.
 */
suspend fun <T> runSafeApiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: HttpException) {
        val rawBody = e.response()?.errorBody()?.string()
        val parsedMsg = if (!rawBody.isNullOrBlank()) {
            try {
                errorJson.decodeFromString<ApiMessageResponse>(rawBody).message
            } catch (_: Exception) {
                ""
            }
        } else {
            ""
        }
        val finalMsg = parsedMsg.ifBlank { "Permintaan gagal (kode ${e.code()})" }
        Result.failure(ApiException(e.code(), finalMsg))
    } catch (_: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server Poura. Pastikan backend aktif."))
    } catch (e: Exception) {
        Result.failure(Exception(e.localizedMessage ?: "Terjadi kesalahan tidak terduga"))
    }
}
