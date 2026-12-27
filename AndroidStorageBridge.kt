package com.jang.sms

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import android.webkit.JavascriptInterface
import java.io.File

class AndroidStorageBridge(private val context: Context) {

    private fun dataDir(): File {
        val dir = File(context.getExternalFilesDir(null), "JangSchool")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    @JavascriptInterface
    fun saveJson(filename: String, jsonText: String): String {
        return try {
            val safeName = filename.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            File(dataDir(), safeName).writeText(jsonText)
            "OK"
        } catch (e: Exception) {
            "ERR: ${e.message}"
        }
    }

    @JavascriptInterface
    fun loadJson(filename: String): String {
        return try {
            val safeName = filename.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(dataDir(), safeName)
            if (file.exists()) file.readText() else ""
        } catch (e: Exception) {
            ""
        }
    }

    @JavascriptInterface
    fun saveLogoBase64(dataUrl: String): String {
        return try {
            val base64Part = dataUrl.substringAfter(",", dataUrl)
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            val logoFile = File(dataDir(), "school_logo.png")
            logoFile.writeBytes(bytes)
            logoFile.absolutePath
        } catch (e: Exception) {
            "ERR: ${e.message}"
        }
    }

    @JavascriptInterface
    fun openWhatsApp(phoneE164: String, message: String): String {
        return try {
            val digits = phoneE164.replace(Regex("[^0-9]"), "")
            val url = "https://wa.me/$digits?text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            "OK"
        } catch (e: Exception) {
            "ERR: ${e.message}"
        }
    }
}
