package ua.lumieretech.app.ui.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.lumieretech.app.data.items
import ua.lumieretech.app.data.local.LocalOrderEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
fun OrdersScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = viewModel(),
) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onBack) { Text("← Назад") }
            TextButton(onClick = viewModel::syncNow) { Text("Синхронізувати") }
        }
        Text(
            "Мої замовлення",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Замовлень поки немає")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(orders, key = { it.clientOrderId }) { OrderCard(it) }
            }
        }
    }
}

@Composable
private fun OrderCard(order: LocalOrderEntity) {
    val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("uk"))
        .format(Date(order.createdAt))

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(date, style = MaterialTheme.typography.labelMedium)
            Text(stateLabel(order), style = MaterialTheme.typography.titleSmall)
            order.items().forEach {
                Text("${it.name}${if (it.variantLabel.isNotEmpty()) " (${it.variantLabel})" else ""} × ${it.quantity}")
            }
            Text("Сума: %.2f ₴".format(order.total), style = MaterialTheme.typography.titleSmall)
            Text("Адреса: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
            order.lastError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun stateLabel(o: LocalOrderEntity): String = when (o.syncState) {
    "PENDING" -> "⏳ Очікує відправки на сервер"
    "FAILED" -> "❌ Сервер відхилив замовлення"
    else -> "✅ Прийнято · №${o.serverId} · ${serverStatus(o.serverStatus)}"
}

private fun serverStatus(s: String?): String = when (s) {
    "NEW" -> "нове"
    "CONFIRMED" -> "підтверджено"
    "SHIPPED" -> "відправлено"
    "DELIVERED" -> "доставлено"
    "CANCELLED" -> "скасовано"
    else -> s ?: ""
}