package ua.lumieretech.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import retrofit2.HttpException
import ua.lumieretech.app.data.remote.RegisterDeviceRequest
import ua.lumieretech.app.data.remote.ShopApi
import java.io.IOException

class DeviceRegistrar(
    private val api: ShopApi,
    private val session: SessionStore,
    private val tokens: PushTokenStore,
) {
    suspend fun register(): Boolean {
        val token = tokens.token ?: return true
        val user = session.user.value ?: return true
        val key = "${user.id}:$token"
        if (tokens.registeredKey == key) return true

        return try {
            api.registerDevice(RegisterDeviceRequest(token))
            tokens.registeredKey = key
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            false
        } catch (e: HttpException) {
            e.code() !in 500..599
        }
    }

    suspend fun unregister() {
        val token = tokens.token ?: return
        withTimeoutOrNull(3_000) {
            try {
                api.unregisterDevice(token)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
        tokens.registeredKey = null
    }
}