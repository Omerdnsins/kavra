package com.kavra.app

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MirrorActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mirror)
        findViewById<TextView>(R.id.promptText).text = Brain.MIRROR_PROMPT
        val report = findViewById<EditText>(R.id.reportInput)
        val result = findViewById<TextView>(R.id.result)
        val btn = findViewById<Button>(R.id.btnAnalyze)

        findViewById<Button>(R.id.btnCopy).setOnClickListener {
            val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("ayna", Brain.MIRROR_PROMPT))
            Toast.makeText(this, "Kopyalandı", Toast.LENGTH_SHORT).show()
        }

        btn.setOnClickListener {
            val raw = report.text.toString().trim()
            if (Brain.isCleanStart(raw)) {
                Store.setProfile(this, Brain.CLEAN_PROFILE)
                result.text = "Sen en temiz başlangıç yapan öğrencisin. Profil kaydedildi."
                return@setOnClickListener
            }
            btn.isEnabled = false
            result.text = "Analiz ediliyor…"
            Thread {
                val r = runCatching { Gemini.chat(this, Brain.ANALYZE_SYS, listOf("user" to raw.take(8000))) }
                runOnUiThread {
                    btn.isEnabled = true
                    r.onSuccess {
                        Store.setProfile(this, it.trim())
                        result.text = "Profil kaydedildi:\n\n" + it.replace("**", "")
                    }.onFailure {
                        Store.setProfile(this, raw.take(1500))
                        result.text = "Yapay zekâ analizi yapılamadı (${it.message}). Ham rapor profil olarak kaydedildi."
                    }
                }
            }.start()
        }
    }
}
