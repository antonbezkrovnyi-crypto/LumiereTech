package ua.lumieretech.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AuthScreen(
    onBack: () -> Unit,
    onOrdersClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(),
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = onBack) { Text("← Назад") }
            TextButton(onClick = onSettingsClick) { Text("Налаштування") }
        }

        val current = user
        if (current != null) {
            Text("Профіль", style = MaterialTheme.typography.headlineSmall)
            Text("Імʼя: ${current.name}")
            Text("Email: ${current.email}")
            Button(onClick = onOrdersClick, modifier = Modifier.fillMaxWidth()) {
                Text("Мої замовлення")
            }
            OutlinedButton(
                onClick = { viewModel.logout() },
                modifier = Modifier.fillMaxWidth(),

            ) { Text("Вийти") }
        } else {
            Text(
                if (form.registerMode) "Реєстрація" else "Вхід",
                style = MaterialTheme.typography.headlineSmall,
            )

            if (form.registerMode) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = viewModel::onName,
                    label = { Text("Імʼя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = form.email,
                onValueChange = viewModel::onEmail,
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = form.password,
                onValueChange = viewModel::onPassword,
                label = { Text("Пароль") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )

            form.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.submit(onDone = onBack) },
                enabled = !form.loading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        form.loading -> "Зачекайте…"
                        form.registerMode -> "Зареєструватися"
                        else -> "Увійти"
                    }
                )
            }

            TextButton(onClick = viewModel::toggleMode, modifier = Modifier.fillMaxWidth()) {
                Text(if (form.registerMode) "Уже є акаунт? Увійти" else "Немає акаунта? Зареєструватися")
            }
        }
    }
}