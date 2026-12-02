package com.Nexus.build

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject

/** Janela transparente por cima de outros apps que hospeda a bolinha do site. A página controla mover/redimensionar via window.NexusOverlay. */
class OverlayBubbleService : Service() {
    private var wm: WindowManager? = null
    private var web: WebView? = null
    private var lp: WindowManager.LayoutParams? = null
    private val main = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val i = intent ?: run { stopSelf(); return START_NOT_STICKY }
        val url = i.getStringExtra("url")
        if (url == null || (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this))) { stopSelf(); return START_NOT_STICKY }
        val w = i.getIntExtra("w", 80); val h = i.getIntExtra("h", 80)
        if (web == null) build(url, w, h) else { web?.loadUrl(url); resize(w.toDouble(), h.toDouble()) }
        instance = this
        return START_NOT_STICKY
    }

    private fun density() = resources.displayMetrics.density
    private fun px(v: Double) = (v * density()).toInt()

    private fun apply() { val v = web ?: return; val p = lp ?: return; try { wm?.updateViewLayout(v, p) } catch (_: Exception) {} }
    private fun resize(w: Double, h: Double) { val p = lp ?: return; p.width = Math.max(px(24.0), Math.min(px(w), resources.displayMetrics.widthPixels)); p.height = Math.max(px(24.0), Math.min(px(h), resources.displayMetrics.heightPixels)); apply() }

    inner class Js {
        @JavascriptInterface fun moveBy(dx: Double, dy: Double) { main.post { val p = lp ?: return@post; p.x += px(dx); p.y += px(dy); apply() } }
        @JavascriptInterface fun moveTo(x: Double, y: Double) { main.post { val p = lp ?: return@post; p.x = px(x); p.y = px(y); apply() } }
        @JavascriptInterface fun resizeTo(w: Double, h: Double) { main.post { resize(w, h) } }
        @JavascriptInterface fun send(json: String?) { if (json != null) toApp?.invoke(json) }
        @JavascriptInterface fun close() { main.post { stopSelf() } }
    }

    fun deliver(json: String) {
        main.post { web?.evaluateJavascript("(function(){try{var d=" + JSONObject.quote(json) + ";if(typeof window.onNexusMessage==='function')window.onNexusMessage(d);window.dispatchEvent(new CustomEvent('nexus-message',{detail:d}))}catch(e){}})()", null) }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun build(url: String, w: Int, h: Int) {
        val manager = getSystemService(WINDOW_SERVICE) as WindowManager
        wm = manager
        @Suppress("DEPRECATION") val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(px(w.toDouble()), px(h.toDouble()), type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT)
        params.gravity = Gravity.TOP or Gravity.START; params.x = px(16.0); params.y = px(160.0)
        lp = params

        val host = Uri.parse(url).host
        val browser = WebView(this)
        browser.setBackgroundColor(Color.TRANSPARENT)
        browser.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        browser.settings.javaScriptEnabled = true
        browser.settings.domStorageEnabled = true
        browser.settings.allowFileAccess = false
        browser.settings.mediaPlaybackRequiresUserGesture = false
        browser.addJavascriptInterface(Js(), "NexusOverlay")
        browser.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = request?.url?.host != host
        }
        browser.loadUrl(url)
        manager.addView(browser, params)
        web = browser
    }

    override fun onDestroy() {
        try { web?.let { wm?.removeView(it) } } catch (_: Exception) {}
        web?.destroy(); web = null
        instance = null
        toApp?.invoke(JSONObject().put("type", "bubble-closed").toString())
        super.onDestroy()
    }

    companion object {
        @Volatile var instance: OverlayBubbleService? = null
        @Volatile var toApp: ((String) -> Unit)? = null
    }
}
