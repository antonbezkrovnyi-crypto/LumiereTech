package ua.lumieretech.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ua.lumieretech.app.data.local.SettingsDao
import ua.lumieretech.app.data.local.SettingsEntity

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationsEnabled: Boolean = true,
)

class SettingsRepository(private val dao: SettingsDao) {

    val settings: Flow<AppSettings> = dao.observe().map { it.toSettings() }

    suspend fun current(): AppSettings = dao.get().toSettings()

    suspend fun setTheme(mode: ThemeMode) {
        val c = current()
        dao.upsert(SettingsEntity(1, mode.name, c.notificationsEnabled))
    }

    suspend fun setNotifications(enabled: Boolean) {
        val c = current()
        dao.upsert(SettingsEntity(1, c.themeMode.name, enabled))
    }

    private fun SettingsEntity?.toSettings(): AppSettings =
        if (this == null) {
            AppSettings()
        } else {
            AppSettings(
                themeMode = runCatching { ThemeMode.valueOf(themeMode) }.getOrDefault(ThemeMode.SYSTEM),
                notificationsEnabled = notificationsEnabled,
            )
        }
}