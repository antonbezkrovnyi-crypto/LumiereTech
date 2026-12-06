package ua.lumieretech.app.ui.product

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.remote.ProductDto
import ua.lumieretech.app.ui.navigation.ProductRoute
import java.io.IOException

sealed interface ProductState {
    data object Loading : ProductState
    data class Error(val message: String) : ProductState
    data class Success(val product: ProductDto, val fromCache: Boolean = false) : ProductState
}

class ProductViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(app) {

    private val id: Long = savedStateHandle.toRoute<ProductRoute>().id
    private val repo = getApplication<LumiereApp>().productRepository

    private val _state = MutableStateFlow<ProductState>(ProductState.Loading)
    val state: StateFlow<ProductState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = ProductState.Loading
            try {
                val product = Network.api.product(id)
                runCatching { repo.cache(product) }
                _state.value = ProductState.Success(product)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val cached = repo.cached(id)
                _state.value = if (cached != null) {
                    ProductState.Success(cached, fromCache = true)
                } else if (e is IOException) {
                    ProductState.Error("Немає зʼєднання з сервером, а цей товар ще не збережений на пристрої")
                } else {
                    ProductState.Error(e.message ?: "Не вдалося завантажити товар")
                }
            }
        }
    }
}