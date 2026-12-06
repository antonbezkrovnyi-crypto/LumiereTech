package ua.lumieretech.app.ui.checkout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.local.CartItemEntity
import ua.lumieretech.app.data.sync.SyncScheduler

data class CheckoutForm(
    val address: String = "",
    val phone: String = "",
    val note: String = "",
    val loading: Boolean = false,
    val error: String? = null,
)

class CheckoutViewModel(app: Application) : AndroidViewModel(app) {

    private val lumiere = getApplication<LumiereApp>()

    val items: StateFlow<List<CartItemEntity>> = lumiere.cartRepository.items
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _form = MutableStateFlow(CheckoutForm())
    val form: StateFlow<CheckoutForm> = _form.asStateFlow()

    fun onAddress(v: String) = _form.update { it.copy(address = v, error = null) }
    fun onPhone(v: String) = _form.update { it.copy(phone = v, error = null) }
    fun onNote(v: String) = _form.update { it.copy(note = v, error = null) }

    fun submit(onDone: () -> Unit) {
        val f = _form.value
        if (f.loading) return

        val problem = when {
            f.address.isBlank() -> "Введіть адресу доставки"
            f.phone.count { it.isDigit() } < 10 -> "Введіть коректний номер телефону"
            else -> null
        }
        if (problem != null) {
            _form.update { it.copy(error = problem) }
            return
        }

        val user = lumiere.session.user.value
        if (user == null) {
            _form.update { it.copy(error = "Потрібно увійти в акаунт") }
            return
        }

        _form.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val cart = lumiere.cartRepository.items.first()
            if (cart.isEmpty()) {
                _form.update { it.copy(loading = false, error = "Кошик порожній") }
                return@launch
            }
            lumiere.orderRepository.placeOrder(user.id, cart, f.address, f.phone, f.note)
            SyncScheduler.enqueue(lumiere)
            onDone()
        }
    }
}