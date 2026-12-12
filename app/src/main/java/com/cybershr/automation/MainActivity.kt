
package com.cybershr.automation

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import android.view.ViewGroup
import java.net.URI

class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var urlInput: EditText
    private lateinit var hostInput: EditText
    private lateinit var status: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var pageLoaded = false
    private var scrollStarted = 0L

    private val scrollTask = object : Runnable {
        override fun run() {
            if (!running || !pageLoaded) return
            if (System.currentTimeMillis() - scrollStarted >= 15000) return

            webView.evaluateJavascript("window.scrollBy(0, 500);", null)
            handler.postDelayed(this, 1000)
        }
    }

    private val refreshTask = object : Runnable {
        override fun run() {
            if (!running) return
            webView.reload()
            handler.postDelayed(this, 60000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        fun addField(hintText: String): EditText {
            return EditText(this).also {
                it.hint = hintText
                layout.addView(it, ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        urlInput = addField("HTTPS website URL")
        hostInput = addField("Approved hostname (example.com)")

        val loadButton = Button(this).apply { text = "LOAD WEBSITE" }
        val startButton = Button(this).apply { text = "START TEST" }
        val stopButton = Button(this).apply { text = "STOP" }

        status = TextView(this).apply {
            text = "Ready - Enter an authorized website"
            textSize = 15f
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    pageLoaded = true
                    status.text = "Website loaded"
                    if (running) beginScroll()
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    url: String?
                ): Boolean {
                    if (url == null) return true
                    return !isApproved(url)
                }
            }
        }

        layout.addView(loadButton)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(status)
        layout.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        setContentView(layout)

        loadButton.setOnClickListener {
            val url = urlInput.text.toString().trim()
            if (url.startsWith("https://") && isApproved(url)) {
                pageLoaded = false
                webView.loadUrl(url)
                status.text = "Loading website..."
            } else {
                status.text = "Enter HTTPS URL and matching approved hostname"
            }
        }

        startButton.setOnClickListener {
            if (!pageLoaded) {
                status.text = "Load the website first"
                return@setOnClickListener
            }
            running = true
            beginScroll()
            handler.removeCallbacks(refreshTask)
            handler.postDelayed(refreshTask, 60000)
            status.text = "Testing started"
        }

        stopButton.setOnClickListener {
            stopTesting()
            status.text = "Testing stopped"
        }
    }

    private fun normalized(host: String): String {
        return host.trim().lowercase().removePrefix("www.")
    }

    private fun isApproved(url: String): Boolean {
        return try {
            val uri = URI(url)
            val approved = normalized(hostInput.text.toString())
            val actual = normalized(uri.host ?: "")
            uri.scheme == "https" &&
                approved.isNotBlank() &&
                actual == approved
        } catch (_: Exception) {
            false
        }
    }

    private fun beginScroll() {
        handler.removeCallbacks(scrollTask)
        scrollStarted = System.currentTimeMillis()
        handler.post(scrollTask)
    }

    private fun stopTesting() {
        running = false
        handler.removeCallbacks(scrollTask)
        handler.removeCallbacks(refreshTask)
    }

    override fun onPause() {
        stopTesting()
        super.onPause()
    }

    override fun onDestroy() {
        stopTesting()
        webView.destroy()
        super.onDestroy()
    }
}
