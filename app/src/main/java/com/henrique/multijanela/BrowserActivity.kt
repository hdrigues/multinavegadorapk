package com.henrique.multijanela

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"

/**
 * Classe base para cada janela. As subclasses (BrowserActivitySlot1..4, em
 * slots/) só definem o número do slot — cada uma roda em um processo Android
 * separado (ver AndroidManifest.xml), o que garante o isolamento de dados.
 */
abstract class BrowserActivity : AppCompatActivity() {

    abstract val slotNumber: Int

    private lateinit var webView: WebView
    private lateinit var etUrl: EditText
    private lateinit var progressBar: ProgressBar

    private var desktopMode = false
    private var defaultUserAgent: String = ""
    private var startUrl: String = "https://www.google.com"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)
        title = "Janela $slotNumber"

        startUrl = intent.getStringExtra("start_url") ?: startUrl

        webView = findViewById(R.id.webview)
        etUrl = findViewById(R.id.etUrl)
        progressBar = findViewById(R.id.progressBar)

        setupWebView()

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
        }
        findViewById<Button>(R.id.btnForward).setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }
        findViewById<Button>(R.id.btnGo).setOnClickListener { navigateFromInput() }
        findViewById<Button>(R.id.btnMenu).setOnClickListener { showMenu(it) }

        etUrl.setOnEditorActionListener { _, actionId, event ->
            val isGo = actionId == EditorInfo.IME_ACTION_GO
            val isEnter = event != null && event.keyCode == KeyEvent.KEYCODE_ENTER
            if (isGo || isEnter) {
                navigateFromInput()
                true
            } else {
                false
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        webView.loadUrl(startUrl)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.javaScriptCanOpenWindowsAutomatically = true
        settings.setSupportMultipleWindows(true)
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        defaultUserAgent = settings.userAgentString

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                url?.let { etUrl.setText(it) }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                url?.let { etUrl.setText(it) }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            // Lida com links que tentam abrir em nova janela (target="_blank"),
            // comuns em jogos de navegador — carregamos na mesma WebView da
            // janela, mantendo tudo dentro do isolamento desse slot.
            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean {
                val popupWebView = WebView(this@BrowserActivity)
                popupWebView.webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        request?.url?.toString()?.let { webView.loadUrl(it) }
                        return true
                    }
                }
                val transport = resultMsg?.obj as? WebView.WebViewTransport
                transport?.webView = popupWebView
                resultMsg?.sendToTarget()
                return true
            }
        }
    }

    private fun navigateFromInput() {
        var url = etUrl.text.toString().trim()
        if (url.isBlank()) return
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        webView.loadUrl(url)
        currentFocus?.let {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(it.windowToken, 0)
        }
    }

    private fun showMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add("Modo Desktop: ${if (desktopMode) "Ligado (toque p/ desligar)" else "Desligado (toque p/ ligar)"}")
        popup.menu.add("Recarregar")
        popup.menu.add("Ir para início")
        popup.menu.add("Limpar dados desta janela")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Recarregar" -> webView.reload()
                "Ir para início" -> webView.loadUrl(startUrl)
                "Limpar dados desta janela" -> clearSlotData()
                else -> toggleDesktopMode()
            }
            true
        }
        popup.show()
    }

    private fun toggleDesktopMode() {
        desktopMode = !desktopMode
        webView.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUserAgent
        webView.reload()
        Toast.makeText(
            this,
            if (desktopMode) "Modo Desktop ativado" else "Modo Desktop desativado",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Só afeta ESTA janela: como cada slot roda no seu próprio processo com
    // diretório de dados isolado (ver MultiApp.kt), limpar aqui nunca afeta
    // as outras 3 janelas.
    private fun clearSlotData() {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
        webView.clearCache(true)
        webView.clearHistory()
        webView.loadUrl(startUrl)
        Toast.makeText(this, "Dados da Janela $slotNumber foram limpos", Toast.LENGTH_SHORT).show()
    }
}
