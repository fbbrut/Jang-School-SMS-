package com.jang.sms

import android.content.Context
import android.os.Environment
import android.webkit.JavascriptInterface
import java.io.File

class AndroidStorageBridge(private val context: Context) {

    private fun dataFile(): File {
        val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        val folder = File(docs, "JangSchool")
        if (!folder.exists()) folder.mkdirs()
        return File(folder, "jang-school-db.json")
    }

    @JavascriptInterface
    fun saveDb(json: String): Boolean {
        return try {
            val file = dataFile()
            file.writeText(json, Charsets.UTF_8)
            true
        } catch (e: Exception) {
            false
        }
    }

    @JavascriptInterface
    fun loadDb(): String {
        return try {
            val file = dataFile()
            if (file.exists()) file.readText(Charsets.UTF_8) else ""
        } catch (e: Exception) {
            ""
        }
    }
}
