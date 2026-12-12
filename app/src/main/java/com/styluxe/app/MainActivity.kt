package com.styluxe.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.widget.Toast
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.core.content.FileProvider
import java.io.File

/**
 * Thin native wrapper: shows the bundled STYLUXE web app full-screen in a WebView
 * and bridges PDF export to the Android share sheet. The web app itself (in
 * assets/index.html) contains all the logic, so both iPhone and Android run
 * identical code.
 */
class MainActivity : Activity() {

    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = true
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = true   // let the bundled page call Firestore
        }
        // Without a WebChromeClient, JavaScript alert()/confirm() dialogs never show.
        web.webChromeClient = WebChromeClient()
        web.addJavascriptInterface(Bridge(), "Native")
        web.loadUrl("file:///android_asset/index.html")
    }

    /**
     * Back closes whatever is open in the web app (dialog, editor, settings) first;
     * the editor asks before throwing away unsaved changes. Only on the main list
     * does Back leave the app.
     */
    @Deprecated("Back navigation inside the web app")
    override fun onBackPressed() {
        web.evaluateJavascript("(window.handleBack&&window.handleBack())?'1':'0'") { r ->
            if (r != "\"1\"") finish()
        }
    }

    inner class Bridge {
        /** Called from JS: base64 PDF bytes + filename -> save to cache, open share sheet. */
        @JavascriptInterface
        fun sharePdf(base64: String, filename: String) {
            try {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                val dir = File(cacheDir, "pdfs").apply { mkdirs() }
                val safe = filename.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "STYLUXE.pdf" }
                val file = File(dir, safe)
                file.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(
                    this@MainActivity, "$packageName.fileprovider", file
                )
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                runOnUiThread { startActivity(Intent.createChooser(send, "Share PDF")) }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Couldn't share the PDF: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
