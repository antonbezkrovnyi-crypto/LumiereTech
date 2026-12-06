package ua.lumieretech.app.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.remote.CategoryDto
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.remote.ProductDto

data class CatalogUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val products: List<ProductDto> = emptyList(),
    val categories: List<CategoryDto> = emptyList(),
    val query: String = "",
    val selectedCategoryId: Long? = null,
    val offline: Boolean = false,
)

class CatalogViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = getApplication<LumiereApp>().productRepository

    private val _state = MutableStateFlow(CatalogUiState())
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadCategories()
        refresh()
    }

    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        refresh(debounce = true)
    }

    fun onCategorySelected(categoryId: Long?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
        refresh()
    }

    fun refreshSilently() {
        if (searchJob?.isActive == true) return
        refresh(silent = true)
    }

    fun refresh(debounce: Boolean = false, silent: Boolean = false) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounce) delay(300)

            val knownOffline = _state.value.offline
            if (knownOffline) {
                showCached()
            } else if (!silent) {
                _state.update { it.copy(loading = true, error = null) }
            }

            try {
                val s = _state.value
                val page = Network.api.products(
                    query = s.query.trim().ifBlank { null },
                    categoryId = s.selectedCategoryId,
                )
                runCatching { repo.cacheAll(page.items) }
                _state.update {
                    it.copy(loading = false, error = null, products = page.items, offline = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                when {
                    knownOffline -> _state.update { it.copy(loading = false) }

                    silent && _state.value.products.isNotEmpty() ->
                        _state.update { it.copy(loading = false, offline = true) }

                    else -> if (!showCached()) {
                        _state.update {
                            it.copy(
                                loading = false,
                                error = e.message ?: "Не вдалося завантажити каталог",
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun showCached(): Boolean {
        val all = repo.cachedAll()
        if (all.isEmpty()) return false

        val s = _state.value
        val q = s.query.trim()
        val categoryName = s.selectedCategoryId?.let { id ->
            s.categories.firstOrNull { it.id == id }?.name
        }
        val found = all.filter {
            (q.isEmpty() || it.name.contains(q, ignoreCase = true)) &&
                    (categoryName == null || it.categoryName == categoryName)
        }
        _state.update {
            it.copy(loading = false, error = null, products = found, offline = true)
        }
        return true
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                val categories = Network.api.categories()
                _state.update { it.copy(categories = categories) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }
}