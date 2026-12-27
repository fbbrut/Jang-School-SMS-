package com.jang.sms

import android.annotation.SuppressLint
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    view?.evaluateJavascript(
                        """
                        window.jangPrintPdf = function(title) {
                            if (window.AndroidPrint && window.AndroidPrint.printCurrentPage) {
                                window.AndroidPrint.printCurrentPage(title || 'Jang_School_Slips');
                            } else {
                                window.print();
                            }
                        };
                        """.trimIndent(),
                        null
                    )
                }
            }
            webChromeClient = WebChromeClient()
            addJavascriptInterface(AndroidStorageBridge(this@MainActivity), "AndroidStorageBridge")
            addJavascriptInterface(PrintBridge(), "AndroidPrint")
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
    }

    inner class PrintBridge {
        @android.webkit.JavascriptInterface
        fun printCurrentPage(jobName: String) {
            runOnUiThread {
                val printManager = getSystemService(PRINT_SERVICE) as PrintManager
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(
                    jobName,
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
