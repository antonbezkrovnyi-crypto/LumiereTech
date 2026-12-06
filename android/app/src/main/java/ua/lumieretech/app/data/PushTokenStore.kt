package ua.lumieretech.app.data

import android.content.Context

class PushTokenStore(context: Context) {

    private val prefs = context.getSharedPreferences("push", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)
        set(value) = prefs.edit().putString("token", value).apply()

    var registeredKey: String?
        get() = prefs.getString("registeredKey", null)
        set(value) = prefs.edit().putString("registeredKey", value).apply()
}