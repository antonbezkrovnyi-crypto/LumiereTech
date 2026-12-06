package ua.lumieretech.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.lumieretech.app.data.ThemeMode

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onBack) { Text("← Назад") }
        Text("Налаштування", style = MaterialTheme.typography.headlineSmall)

        Text("Тема оформлення", style = MaterialTheme.typography.titleMedium)
        ThemeOption("Як у системі", ThemeMode.SYSTEM, settings.themeMode, viewModel::setTheme)
        ThemeOption("Світла", ThemeMode.LIGHT, settings.themeMode, viewModel::setTheme)
        ThemeOption("Темна", ThemeMode.DARK, settings.themeMode, viewModel::setTheme)

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Сповіщення про замовлення", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Показувати сповіщення, коли змінюється статус замовлення",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(
                checked = settings.notificationsEnabled,
                onCheckedChange = viewModel::setNotifications,
            )
        }
    }
}

@Composable
private fun ThemeOption(
    label: String,
    mode: ThemeMode,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(mode) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected == mode, onClick = null)
        Text(label, modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp))
    }
}