package ua.lumieretech.app.ui.orders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.local.LocalOrderEntity
import ua.lumieretech.app.data.sync.SyncScheduler

class OrdersViewModel(app: Application) : AndroidViewModel(app) {

    private val lumiere = getApplication<LumiereApp>()

    @OptIn(ExperimentalCoroutinesApi::class)
    val orders: StateFlow<List<LocalOrderEntity>> = lumiere.session.user
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else lumiere.orderRepository.observe(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun refresh() {
        viewModelScope.launch { lumiere.orderRepository.refreshFromServer() }
    }

    fun syncNow() {
        SyncScheduler.enqueue(lumiere)
        refresh()
    }
}