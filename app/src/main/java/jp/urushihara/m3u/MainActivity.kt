package jp.urushihara.m3u

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import java.io.ByteArrayInputStream
import java.io.IOException

/** 画面は assets/www（iPhone 版と同じ作り）。ここは、それを出す枠とコピーだけを受け持つ。 */
class MainActivity : Activity() {
    private var web: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val frame = FrameLayout(this)
        val w = WebView(this)
        web = w
        w.setBackgroundColor(getColor(R.color.background))
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true   // 前回の一覧と「見た物」を端末に覚える
        w.settings.allowFileAccess = false
        w.settings.allowContentAccess = false
        w.overScrollMode = View.OVER_SCROLL_NEVER
        w.webViewClient = Client()
        w.addJavascriptInterface(Bridge(), "M3UAndroid")
        frame.addView(w, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        if (Build.VERSION.SDK_INT >= 35) {
            // Android 15 からは画面の端まで広がるので、時計・操作バー・カメラ穴をよける
            frame.setOnApplyWindowInsetsListener { v, i ->
                val b = i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                v.setPadding(b.left, b.top, b.right, b.bottom)
                WindowInsets.CONSUMED
            }
        }
        setContentView(frame)
        w.loadUrl(HOME + "index.html")
    }

    override fun onDestroy() {
        web?.let { (it.parent as? ViewGroup)?.removeView(it); it.destroy() }
        web = null
        super.onDestroy()
    }

    private inner class Bridge {
        /** 住所をコピーする。出来たら空の文字、出来なければ理由を返す */
        @JavascriptInterface
        fun copy(text: String): String = try {
            (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("M3U", text))
            ""
        } catch (e: Exception) {
            e.toString()
        }
    }

    private inner class Client : WebViewClient() {
        // アプリの中のファイルを https の住所として見せる（端末に覚える・GitHub を読むのに要る）
        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
            val u = request.url
            if (u.host != HOST) return null
            val path = u.path.orEmpty().removePrefix("/")
            return try {
                val type = when (path.substringAfterLast('.')) {
                    "html" -> "text/html"
                    "js" -> "text/javascript"
                    "css" -> "text/css"
                    "json" -> "application/json"
                    else -> "application/octet-stream"
                }
                WebResourceResponse(type, "utf-8", assets.open("www/$path"))
            } catch (e: IOException) {
                WebResourceResponse("text/plain", "utf-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(e.toString().toByteArray()))
            }
        }

        // このアプリの画面以外は開かない
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = request.url.host != HOST

        // メモリ不足などで画面の部品が止まった時は、作り直す
        override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
            if (view === web) recreate()
            return true
        }
    }

    private companion object {
        /** 実在しない住所（.invalid）なので、よその所につながることはない */
        const val HOST = "m3u.invalid"
        const val HOME = "https://$HOST/"
    }
}
