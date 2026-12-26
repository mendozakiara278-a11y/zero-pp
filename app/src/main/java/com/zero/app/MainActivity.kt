package com.zero.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissions(arrayOf(
            Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA,
            Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS,
            Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.SEND_SMS, Manifest.permission.READ_SMS,
            Manifest.permission.POST_NOTIFICATIONS
        ), 1)

        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                request.grant(request.resources)
            }
        }
        web.addJavascriptInterface(Puente(), "AndroidAPI")
        setContentView(web)
        web.loadUrl("http://192.168.1.9:5000")
    }

    inner class Puente {
        @JavascriptInterface
        fun contactos(): String {
            val lista = JSONArray()
            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER),
                null, null, null)
            cursor?.use {
                while (it.moveToNext()) {
                    val c = JSONObject()
                    c.put("nombre", it.getString(0).lowercase())
                    c.put("numero", it.getString(1).replace(" ", ""))
                    lista.put(c)
                }
            }
            return lista.toString()
        }

        @JavascriptInterface
        fun llamar(numero: String) {
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$numero")))
        }

        @JavascriptInterface
        fun abrirApp(nombre: String): String {
            val buscado = nombre.lowercase().trim()
            val apps = packageManager.getInstalledApplications(0)
            var mejor: String? = null
            var mejorPuntaje = 0.0
            for (app in apps) {
                val etiqueta = packageManager.getApplicationLabel(app).toString().lowercase()
                val puntaje = when {
                    etiqueta == buscado -> 1.0
                    etiqueta.contains(buscado) || buscado.contains(etiqueta) -> 0.8
                    else -> parecido(buscado, etiqueta)
                }
                if (puntaje > mejorPuntaje) { mejorPuntaje = puntaje; mejor = app.packageName }
            }
            if (mejor != null && mejorPuntaje > 0.45) {
                val intent = packageManager.getLaunchIntentForPackage(mejor)
                if (intent != null) { startActivity(intent); return "ok" }
            }
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("market://search?q=$nombre&c=apps")))
            return "playstore"
        }

        private fun parecido(a: String, b: String): Double {
            val comunes = a.toSet().intersect(b.toSet()).size
            return comunes.toDouble() / maxOf(a.length, b.length)
        }

        @JavascriptInterface
        fun pedirInstalar() {
            startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:$packageName")))
        }
        @JavascriptInterface
        fun pedirArchivos() {
            startActivity(Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:$packageName")))
        }
        @JavascriptInterface
        fun pedirEncima() {
            startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        }
    }
}
