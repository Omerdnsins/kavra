package com.kavra.app

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object KeyVault {
    private fun prefs(c: Context): SharedPreferences {
        val app = c.applicationContext
        val mk = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            app, "vault", mk,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun save(c: Context, key: String) {
        prefs(c).edit().putString("k", key.trim()).commit()
    }

    fun has(c: Context): Boolean = prefs(c).contains("k")

    fun clear(c: Context) {
        prefs(c).edit().remove("k").commit()
    }

    internal fun <T> use(c: Context, block: (String) -> T): T? {
        val k = prefs(c).getString("k", null) ?: return null
        return block(k)
    }
}
