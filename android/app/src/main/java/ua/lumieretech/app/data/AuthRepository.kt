package ua.lumieretech.app.data

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import ua.lumieretech.app.data.remote.ApiError
import ua.lumieretech.app.data.remote.AuthResponse
import ua.lumieretech.app.data.remote.LoginRequest
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.remote.RegisterRequest
import ua.lumieretech.app.data.remote.ShopApi
import java.io.IOException

class AuthRepository(
    private val api: ShopApi,
    private val session: SessionStore,
    private val devices: DeviceRegistrar,
) {
    suspend fun login(email: String, password: String): Result<Unit> =
        call { api.login(LoginRequest(email.trim(), password)) }

    suspend fun register(email: String, password: String, name: String): Result<Unit> =
        call { api.register(RegisterRequest(email.trim(), password, name.trim())) }

    suspend fun logout() {
        devices.unregister()
        session.clear()
    }

    private suspend fun call(block: suspend () -> AuthResponse): Result<Unit> =
        try {
            session.save(block())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Result.failure(Exception(errorText(e)))
        } catch (e: IOException) {
            Result.failure(Exception("Немає зʼєднання з сервером"))
        }

    private fun errorText(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val parsed = body?.let {
            runCatching { Network.json.decodeFromString<ApiError>(it) }.getOrNull()
        }
        return parsed?.message?.takeIf { it.isNotBlank() } ?: "Помилка сервера (${e.code()})"
    }
}