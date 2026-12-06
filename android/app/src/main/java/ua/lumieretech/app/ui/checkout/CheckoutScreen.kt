package ua.lumieretech.app.ui.checkout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val total = items.sumOf { it.price * it.quantity }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Оформлення замовлення", style = MaterialTheme.typography.headlineSmall)

        items.forEach { item ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${item.name}${if (item.variantLabel.isNotEmpty()) " (${item.variantLabel})" else ""} × ${item.quantity}",
                    modifier = Modifier.weight(1f),
                )
                Text("%.2f ₴".format(item.price * item.quantity))
            }
        }
        HorizontalDivider()
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Разом", style = MaterialTheme.typography.titleMedium)
            Text("%.2f ₴".format(total), style = MaterialTheme.typography.titleMedium)
        }

        OutlinedTextField(
            value = form.address,
            onValueChange = viewModel::onAddress,
            label = { Text("Адреса доставки") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.phone,
            onValueChange = viewModel::onPhone,
            label = { Text("Телефон") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = form.note,
            onValueChange = viewModel::onNote,
            label = { Text("Коментар (необовʼязково)") },
            modifier = Modifier.fillMaxWidth(),
        )

        form.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { viewModel.submit(onDone) },
            enabled = !form.loading && items.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (form.loading) "Зачекайте…" else "Підтвердити замовлення")
        }
    }
}