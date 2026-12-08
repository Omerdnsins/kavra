package com.kavra.app

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        val title = TextView(this).apply {
            text = "Gemini API Anahtarı"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
        }
        root.addView(title)

        val status = TextView(this).apply { textSize = 14f }
        root.addView(status, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = 20 })

        fun refresh() {
            status.text = if (KeyVault.has(this)) "Durum: API anahtarı şifreli olarak kayıtlı." else "Durum: Henüz anahtar kayıtlı değil."
        }
        refresh()

        val keyInput = EditText(this).apply {
            hint = "AIzaSy..."
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        root.addView(keyInput, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = 24 })

        val btnSave = Button(this).apply {
            text = "Şifreli Kaydet"
            setOnClickListener {
                val k = keyInput.text.toString().trim()
                if (k.isNotEmpty()) {
                    KeyVault.save(this@SettingsActivity, k)
                    keyInput.setText("")
                    refresh()
                }
            }
        }
        root.addView(btnSave, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = 20 })

        val btnClear = Button(this).apply {
            text = "Anahtarı Sil"
            setOnClickListener {
                KeyVault.clear(this@SettingsActivity)
                refresh()
            }
        }
        root.addView(btnClear, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = 12 })

        val btnBack = Button(this).apply {
            text = "Geri Dön"
            setOnClickListener { finish() }
        }
        root.addView(btnBack, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = 24 })

        setContentView(root)
    }
}
