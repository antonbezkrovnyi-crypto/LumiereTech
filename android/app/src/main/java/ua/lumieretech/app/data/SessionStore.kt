package ua.lumieretech.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ua.lumieretech.app.data.remote.AuthResponse

data class SessionUser(val id: Long, val email: String, val name: String)

class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _user = MutableStateFlow(readUser())
    val user: StateFlow<SessionUser?> = _user.asStateFlow()

    val token: String? get() = prefs.getString("token", null)

    fun save(auth: AuthResponse) {
        prefs.edit()
            .putString("token", auth.token)
            .putLong("userId", auth.user.id)
            .putString("email", auth.user.email)
            .putString("name", auth.user.name)
            .apply()
        _user.value = SessionUser(auth.user.id, auth.user.email, auth.user.name)
    }

    fun clear() {
        prefs.edit().clear().apply()
        _user.value = null
    }

    private fun readUser(): SessionUser? {
        val token = prefs.getString("token", null) ?: return null
        if (token.isEmpty()) return null
        return SessionUser(
            id = prefs.getLong("userId", 0),
            email = prefs.getString("email", "") ?: "",
            name = prefs.getString("name", "") ?: "",
        )
    }
}