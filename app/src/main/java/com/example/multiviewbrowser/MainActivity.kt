package com.example.multiviewbrowser

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.view.Gravity
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.widget.*
import android.text.InputType
import androidx.webkit.ProxyConfig
import androidx.webkit.ProxyController
import java.util.concurrent.Executor

class MainActivity : Activity() {
    private lateinit var root: LinearLayout
    private lateinit var grid: GridLayout
    private val browsers = mutableListOf<WebView>()
    private var count = 4
    private val executor = Executor { it.run() }
    private lateinit var urlInput: EditText
    private lateinit var countInput: EditText
    private lateinit var proxyInput: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(248, 250, 252)
        window.navigationBarColor = Color.rgb(248, 250, 252)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        buildUi()
        createViews()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun field(hint: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText =
        EditText(this).apply {
            this.hint = hint
            inputType = type
            setSingleLine(true)
            setTextColor(Color.rgb(15, 23, 42))
            setHintTextColor(Color.GRAY)
            setPadding(dp(10), 0, dp(10), 0)
            background = roundedBg(Color.WHITE, Color.rgb(203, 213, 225))
        }

    private fun roundedBg(fill: Int, stroke: Int): android.graphics.drawable.GradientDrawable =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(fill); cornerRadius = dp(10).toFloat()
            setStroke(dp(1), stroke)
        }

    private fun button(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(248, 250, 252))
            setPadding(dp(12), dp(10), dp(12), dp(8))
        }
        val title = TextView(this).apply {
            text = "Multi View Browser"
            textSize = 22f; setTextColor(Color.rgb(15, 23, 42))
            setPadding(0, 0, 0, dp(8))
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(title)
        urlInput = field("URL awal, contoh https://example.com")
        root.addView(urlInput, LinearLayout.LayoutParams(-1, dp(48)))
        val urlRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        urlRow.addView(button("Buka semua") { loadAll() }, LinearLayout.LayoutParams(0, dp(46), 1f))
        urlRow.addView(button("Muat ulang") { browsers.forEach { it.reload() } }, LinearLayout.LayoutParams(0, dp(46), 1f))
        root.addView(urlRow)

        val settingsTitle = TextView(this).apply {
            text = "Pengaturan"; textSize = 16f; setTextColor(Color.rgb(30, 41, 59))
            setPadding(0, dp(8), 0, dp(4)); typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        root.addView(settingsTitle)
        val settings = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        countInput = field("Jumlah view", InputType.TYPE_CLASS_NUMBER)
        countInput.setText("4")
        settings.addView(countInput, LinearLayout.LayoutParams(0, dp(46), 1f))
        settings.addView(button("Terapkan") { applyCount() }, LinearLayout.LayoutParams(0, dp(46), 1f))
        root.addView(settings)

        proxyInput = field("Proxy bersama: host:port (opsional)")
        root.addView(proxyInput, LinearLayout.LayoutParams(-1, dp(46)))
        root.addView(button("Terapkan proxy untuk semua view") { applyProxy() },
            LinearLayout.LayoutParams(-1, dp(44)))
        status = TextView(this).apply {
            text = "Proxy belum diatur. Semua view memakai koneksi perangkat."
            textSize = 12f; setTextColor(Color.DKGRAY); setPadding(2, dp(4), 2, dp(6))
        }
        root.addView(status)
        val scroll = ScrollView(this)
        grid = GridLayout(this).apply { columnCount = 2; useDefaultMargins = true }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun createViews() {
        browsers.forEach { it.stopLoading(); it.destroy() }
        browsers.clear()
        grid.removeAllViews()
        val cols = when {
            count == 1 -> 1
            count <= 4 -> 2
            count <= 9 -> 3
            else -> 4
        }
        grid.columnCount = cols
        for (i in 0 until count) {
            val panel = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(Color.WHITE, Color.rgb(203, 213, 225))
                clipToOutline = true
            }
            val bar = TextView(this).apply {
                text = "VIEW ${i + 1}"
                textSize = 12f; setTextColor(Color.rgb(51, 65, 85))
                setPadding(dp(8), dp(5), dp(8), dp(5))
                setBackgroundColor(Color.rgb(226, 232, 240))
            }
            val web = WebView(this)
            web.settings.javaScriptEnabled = true
            web.settings.domStorageEnabled = true
            web.settings.loadsImagesAutomatically = true
            web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            web.webViewClient = WebViewClient()
            web.webChromeClient = WebChromeClient()
            web.loadUrl(normalizeUrl(urlInput.text.toString().ifBlank { "https://example.com" }))
            browsers.add(web)
            panel.addView(bar)
            panel.addView(web, LinearLayout.LayoutParams(-1, dp(220)))
            val params = GridLayout.LayoutParams().apply {
                width = 0; height = ViewGroup.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(i % cols, 1f)
                setMargins(dp(3), dp(3), dp(3), dp(3))
            }
            grid.addView(panel, params)
        }
    }

    private fun normalizeUrl(raw: String): String {
        val value = raw.trim()
        if (value.isEmpty()) return "https://example.com"
        return if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
    }

    private fun loadAll() {
        val url = normalizeUrl(urlInput.text.toString())
        browsers.forEach { it.loadUrl(url) }
    }

    private fun applyCount() {
        val requested = countInput.text.toString().toIntOrNull() ?: 4
        count = requested.coerceIn(1, 16)
        countInput.setText(count.toString())
        createViews()
    }

    private fun applyProxy() {
        val value = proxyInput.text.toString().trim()
        if (value.isEmpty()) {
            status.text = "Kolom proxy kosong. Koneksi langsung tetap digunakan."
            return
        }
        val parts = value.split(":")
        if (parts.size != 2 || parts[0].isBlank() || parts[1].toIntOrNull() == null) {
            status.text = "Format salah. Gunakan host:port, misalnya 192.0.2.10:8080"
            return
        }
        try {
            val proxy = ProxyConfig.Builder()
                .addProxyRule("http://${parts[0]}:${parts[1]}")
                .addBypassRule("<local>")
                .build()
            ProxyController.getInstance().setProxyOverride(proxy, executor) {
                runOnUiThread { status.text = "Proxy bersama diterapkan. Semua WebView menggunakan proxy yang sama." }
            }
        } catch (e: Exception) {
            status.text = "Proxy tidak didukung oleh versi Android System WebView ini: ${e.message ?: "gagal"}"
        }
    }

    override fun onDestroy() {
        browsers.forEach { it.stopLoading(); it.destroy() }
        browsers.clear()
        super.onDestroy()
    }
}
