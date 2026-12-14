package de.thm.mni.boardloggd_frontend.api


import com.russhwolf.settings.Settings

class TokenStorage(private val settings: Settings = Settings()) {
    var refreshToken: String?
        get() = settings.getStringOrNull(KEY)
        set(value) {
            if (value == null) settings.remove(KEY) else settings.putString(KEY, value)
        }

    private companion object {
        const val KEY = "refresh_token"
    }
}