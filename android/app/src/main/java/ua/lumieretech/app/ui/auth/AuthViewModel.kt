package ua.lumieretech.app.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.SessionUser
import ua.lumieretech.app.data.sync.SyncScheduler
import ua.lumieretech.app.data.sync.DeviceScheduler

data class AuthForm(
    val registerMode: Boolean = false,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val lumiere = getApplication<LumiereApp>()
    private val repo = lumiere.authRepository

    val user: StateFlow<SessionUser?> = lumiere.session.user

    private val _form = MutableStateFlow(AuthForm())
    val form: StateFlow<AuthForm> = _form.asStateFlow()

    fun onEmail(v: String) = _form.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _form.update { it.copy(password = v, error = null) }
    fun onName(v: String) = _form.update { it.copy(name = v, error = null) }
    fun toggleMode() = _form.update { it.copy(registerMode = !it.registerMode, error = null) }

    fun submit(onDone: () -> Unit) {
        val f = _form.value
        if (f.loading) return

        val problem = when {
            !f.email.contains("@") || f.email.trim().length < 5 -> "Введіть коректний email"
            f.registerMode && f.name.isBlank() -> "Введіть імʼя"
            f.registerMode && f.password.length < 6 -> "Пароль має містити щонайменше 6 символів"
            f.password.isEmpty() -> "Введіть пароль"
            else -> null
        }
        if (problem != null) {
            _form.update { it.copy(error = problem) }
            return
        }

        _form.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = if (f.registerMode) {
                repo.register(f.email, f.password, f.name)
            } else {
                repo.login(f.email, f.password)
            }
            result
                .onSuccess {
                    SyncScheduler.enqueue(lumiere)
                    DeviceScheduler.enqueue(lumiere)
                    _form.value = AuthForm()
                    onDone()
                }
                .onFailure { e ->
                    _form.update { it.copy(loading = false, error = e.message ?: "Помилка") }
                }
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}