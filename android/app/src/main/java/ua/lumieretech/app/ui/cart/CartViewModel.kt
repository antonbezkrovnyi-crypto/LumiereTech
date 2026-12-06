package ua.lumieretech.app.ui.cart

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.local.CartItemEntity
import ua.lumieretech.app.data.remote.ProductDto
import ua.lumieretech.app.data.remote.VariantDto

class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as LumiereApp).cartRepository

    val items: StateFlow<List<CartItemEntity>> = repository.items
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalCount: StateFlow<Int> = items
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val totalPrice: StateFlow<Double> = items
        .map { list -> list.sumOf { it.price * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    fun add(product: ProductDto, variant: VariantDto? = null) {
        viewModelScope.launch { repository.add(product, variant) }
    }

    fun setQuantity(productId: Long, variantId: Long, quantity: Int) {
        viewModelScope.launch { repository.setQuantity(productId, variantId, quantity) }
    }

    fun remove(productId: Long, variantId: Long) {
        viewModelScope.launch { repository.remove(productId, variantId) }
    }

    fun clear() {
        viewModelScope.launch { repository.clear() }
    }
}