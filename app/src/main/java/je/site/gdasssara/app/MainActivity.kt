package je.site.gdasssara.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import android.webkit.WebSettings

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var fileCallback: ValueCallback<Array<Uri>>? = null
    private val portalUrl = "https://gdass-sara.site.je/gdass-sara.site.je/school-portal/"
    private val siteHost = "gdass-sara.site.je"
    private val filePickerRequest = 4102

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(23, 107, 67)
        window.navigationBarColor = android.graphics.Color.rgb(23, 107, 67)
        webView = WebView(this)
        setContentView(webView)

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            userAgentString = WebSettings.getDefaultUserAgent(this@MainActivity)
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                if (uri.scheme == "https" && (uri.host == siteHost || uri.host?.endsWith(".site.je") == true)) return false
                if (uri.scheme == "http" || uri.scheme == "https") {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                    return true
                }
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val pageUrl = url ?: return
                // App-only presentation layer: the website files and backend are never modified.
                val isPortalHomeOrLogin = pageUrl.contains("/school-portal", ignoreCase = true) &&
                    (pageUrl.trimEnd('/').endsWith("school-portal", ignoreCase = true) ||
                     pageUrl.contains("login", ignoreCase = true) ||
                     pageUrl.contains("signin", ignoreCase = true) ||
                     pageUrl.contains("sign-in", ignoreCase = true))
                if (!isPortalHomeOrLogin) return
                val css = """
                    :root { color-scheme: light; }
                    html, body { min-height:100%; background:#f3f6f3 !important; }
                    body {
                      margin:0 !important; color:#18251f !important;
                      font-family:system-ui,-apple-system,"Segoe UI",sans-serif !important;
                    }
                    /* GDASS green school identity, scoped to the portal entry/login screen. */
                    header, .site-header, .portal-header, .login-header, .auth-header,
                    .school-header, .school-brand, .portal-brand, .login-brand {
                      background:#0d4f32 !important; color:#fff !important;
                    }
                    h1,h2,h3 { color:#145b3b !important; letter-spacing:-.02em; }
                    a { color:#145b3b; }
                    img { max-width:100%; height:auto; }
                    input:not([type=checkbox]):not([type=radio]):not([type=submit]),
                    select, textarea {
                      box-sizing:border-box; width:100%; max-width:100%; min-height:48px;
                      border:1px solid #d4ded8 !important; border-radius:12px !important;
                      background:#fff !important; padding:12px 14px !important;
                      color:#18352a !important; outline:none; font-size:16px !important;
                    }
                    input:focus, select:focus, textarea:focus {
                      border-color:#238457 !important;
                      box-shadow:0 0 0 3px rgba(35,132,87,.13) !important;
                    }
                    button, input[type=submit], input[type=button], .button, .btn,
                    [role=button] {
                      min-height:48px; border-radius:12px !important;
                      font-weight:650 !important; background-color:#0d5637;
                      box-shadow:0 4px 12px rgba(20,91,59,.12);
                    }
                    form:has(input[type=password]) {
                      box-sizing:border-box; width:100%; max-width:100%;
                      background:#fff !important; padding:24px !important;
                      border-radius:0 0 20px 20px !important;
                    }
                    .login, .login-form, .login-container, .card, .portal-card,
                    .auth-card, .form-container {
                      border-radius:18px !important;
                    }
                    @media (max-width:600px) {
                      body { font-size:15px !important; }
                      h1 { font-size:1.65rem !important; }
                      form:has(input[type=password]) { padding:20px !important; }
                      input:not([type=checkbox]):not([type=radio]):not([type=submit]),
                      select, textarea { font-size:16px !important; }
                    }
                """.trimIndent()
                val encoded = android.util.Base64.encodeToString(css.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
                view?.evaluateJavascript(
                    "(function(){if(document.getElementById('gdass-app-style'))return;var s=document.createElement('style');s.id='gdass-app-style';s.textContent=atob('$encoded');document.head.appendChild(s);var f=Array.from(document.forms).find(function(x){return x.querySelector('input[type=password]');});if(f)f.classList.add('gdass-app-login-form');})();",
                    null
                )
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowFileChooser(view: WebView?, callback: ValueCallback<Array<Uri>>?, params: FileChooserParams?): Boolean {
                fileCallback?.onReceiveValue(null)
                fileCallback = callback
                return try {
                    val intent = params?.createIntent() ?: return false
                    startActivityForResult(intent, filePickerRequest)
                    true
                } catch (_: Exception) {
                    fileCallback = null
                    false
                }
            }
        }
        webView.setDownloadListener(DownloadListener { url, _, _, _, _ ->
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            catch (_: Exception) { Toast.makeText(this, "Ba a iya buɗe wannan fayil ɗin ba", Toast.LENGTH_SHORT).show() }
        })
        webView.loadUrl(portalUrl)


    }

    @Deprecated("Deprecated in Android, retained for WebView file chooser compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == filePickerRequest) {
            val result = if (resultCode == RESULT_OK) WebChromeClient.FileChooserParams.parseResult(resultCode, data) else null
            fileCallback?.onReceiveValue(result)
            fileCallback = null
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        fileCallback?.onReceiveValue(null)
        webView.destroy()
        super.onDestroy()
    }
}
