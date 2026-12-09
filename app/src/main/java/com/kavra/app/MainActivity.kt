package com.kavra.app

import android.app.Activity
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var chat: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private lateinit var send: Button
    private lateinit var level: TextView
    private val history = ArrayList<Pair<String, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContentView(R.layout.activity_main)
        chat = findViewById(R.id.chat)
        scroll = findViewById(R.id.scroll)
        input = findViewById(R.id.input)
        send = findViewById(R.id.send)
        level = findViewById(R.id.level)
        findViewById<Button>(R.id.btnKey).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<Button>(R.id.btnMirror).setOnClickListener {
            startActivity(Intent(this, MirrorActivity::class.java))
        }
        send.setOnClickListener { sendMsg() }
        addBubble("Merhaba! Ben Kavra AI. Bir konu ya da soru yaz. Seviyeyi değiştirmek için \"15 yaş seviyesine çık\" yazabilirsin. Önce sağ üstteki Anahtar'dan Gemini API anahtarını kaydet.", false)
    }

    override fun onResume() {
        super.onResume()
        level.text = "Anlatım seviyesi: ${Store.age(this)} yaş"
    }

    private fun sendMsg() {
        val t = input.text.toString().trim()
        if (t.isEmpty()) return
        input.setText("")
        Brain.detectAge(t)?.let {
            Store.setAge(this, it)
            level.text = "Anlatım seviyesi: $it yaş"
            addBubble("Seviye $it yaş olarak güncellendi.", false)
        }
        addBubble(t, true)
        history.add("user" to t)
        send.isEnabled = false
        val sys = Brain.system(this)
        val snap = ArrayList(history.takeLast(20))
        Thread {
            val r = runCatching { Gemini.chat(this, sys, snap) }
            runOnUiThread {
                send.isEnabled = true
                r.onSuccess {
                    history.add("model" to it)
                    addBubble(it, false)
                }.onFailure {
                    history.removeAt(history.size - 1)
                    addBubble("⚠ ${it.message}", false)
                }
            }
        }.start()
    }

    private fun addBubble(text: String, mine: Boolean) {
        val d = resources.displayMetrics.density
        val tv = TextView(this)
        tv.text = text.replace("**", "")
        tv.textSize = 16f
        tv.setTextIsSelectable(true)
        val pad = (10 * d).toInt()
        tv.setPadding(pad, pad, pad, pad)
        val bg = GradientDrawable()
        bg.cornerRadius = 16 * d
        bg.setColor(if (mine) 0xFFDCEBFF.toInt() else 0xFFFFFFFF.toInt())
        bg.setStroke(1, 0xFFDDDDDD.toInt())
        tv.background = bg
        val lp = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        val m = (6 * d).toInt()
        lp.setMargins(m, m, m, m)
        lp.gravity = if (mine) Gravity.END else Gravity.START
        tv.layoutParams = lp
        chat.addView(tv)
        scroll.post { scroll.fullScroll(View.FOCUS_DOWN) }
    }
}
