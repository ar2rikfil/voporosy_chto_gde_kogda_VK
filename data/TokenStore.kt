package ru.example.cards.data

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class TokenStore(context: Context) {
    private val appContext = context.applicationContext

    private val preferences by lazy {
        val key = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            "vk_credentials",
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    suspend fun read(): String = withContext(Dispatchers.IO) {
        preferences.getString("access_token", "").orEmpty()
    }

    suspend fun save(token: String) = withContext(Dispatchers.IO) {
        val editor = preferences.edit()
        if (token.isBlank()) editor.remove("access_token")
        else editor.putString("access_token", token)

        check(editor.commit()) { "Не удалось сохранить токен" }
    }
}
