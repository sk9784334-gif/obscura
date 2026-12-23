package com.obscura.agenthub

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.File

class MainActivity : Activity() {
    private lateinit var web: WebView

    inner class Bridge {
        @JavascriptInterface
        fun startEngine() {
            val i = Intent(this@MainActivity, EngineService::class.java)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        }

        @JavascriptInterface
        fun stopEngine() {
            val i = Intent(this@MainActivity, EngineService::class.java)
            i.action = EngineService.ACTION_STOP
            startService(i)
        }

        @JavascriptInterface
        fun restartEngine() {
            val i = Intent(this@MainActivity, EngineService::class.java)
            i.action = EngineService.ACTION_RESTART
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        }

        @JavascriptInterface
        fun engineStatus(): String {
            val f = File(filesDir, "engine.status")
            return if (f.exists()) f.readText() else "not started"
        }

        @JavascriptInterface
        fun engineLog(): String {
            val f = File(filesDir, "engine.log")
            return if (f.exists()) f.readText().takeLast(8000) else ""
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(Bridge(), "ObscuraNative")
        setContentView(web)
        web.loadUrl("file:///android_asset/www/index.html")
        Bridge().startEngine()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
