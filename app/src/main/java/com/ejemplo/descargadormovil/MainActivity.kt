package com.ejemplo.descargadormovil

import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.text.InputType
import android.view.Gravity
import android.webkit.URLUtil
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#121212"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 72, 56, 56)
        }

        val titulo = TextView(this).apply {
            text = "Descargador Movil"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }

        val subtitulo = TextView(this).apply {
            text = "Pega cualquier enlace directo (MP4, MP3, PDF, ZIP, APK) para guardarlo en tu carpeta Descargas."
            textSize = 14f
            setTextColor(Color.parseColor("#B0B0B0"))
            setPadding(0, 12, 0, 40)
        }

        val inputUrl = EditText(this).apply {
            hint = "https://ejemplo.com/archivo.mp4"
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(36, 36, 36, 36)
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }

        val inputNombre = EditText(this).apply {
            hint = "Nombre del archivo (opcional)"
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(36, 36, 36, 36)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 28 }
            layoutParams = params
        }

        val btnPegar = Button(this).apply {
            text = "Pegar desde portapapeles"
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setTextColor(Color.WHITE)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 28 }
            layoutParams = params
        }

        val btnDescargar = Button(this).apply {
            text = "Descargar ahora"
            setBackgroundColor(Color.parseColor("#1E88E5"))
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
            layoutParams = params
        }

        val estado = TextView(this).apply {
            text = "Listo para descargar."
            textSize = 14f
            gravity = Gravity.START
            setTextColor(Color.parseColor("#81C784"))
            setPadding(0, 36, 0, 0)
        }

        btnPegar.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val texto = clipboard.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
            if (!texto.isNullOrEmpty()) {
                inputUrl.setText(texto)
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Enlace pegado correctamente."
            } else {
                estado.setTextColor(Color.parseColor("#FFB74D"))
                estado.text = "El portapapeles esta vacio."
            }
        }

        btnDescargar.setOnClickListener {
            val url = inputUrl.text.toString().trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "Ingresa un enlace valido que empiece con http:// o https://"
                return@setOnClickListener
            }

            try {
                val nombreManual = inputNombre.text.toString().trim()
                val nombreArchivo = if (nombreManual.isNotEmpty()) {
                    nombreManual
                } else {
                    URLUtil.guessFileName(url, null, null)
                }

                val request = DownloadManager.Request(Uri.parse(url)).apply {
                    setTitle(nombreArchivo)
                    setDescription("Descargando con Descargador Movil")
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, nombreArchivo)
                    allowScanningByMediaScanner()
                }

                val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                manager.enqueue(request)

                estado.setTextColor(Color.parseColor("#81C784"))
                estado.text = "Descarga iniciada: $nombreArchivo\nRevisa la barra de notificaciones o tu carpeta Descargas."
            } catch (e: Exception) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "Error al iniciar descarga: ${e.message}"
            }
        }

        root.addView(titulo)
        root.addView(subtitulo)
        root.addView(inputUrl)
        root.addView(inputNombre)
        root.addView(btnPegar)
        root.addView(btnDescargar)
        root.addView(estado)

        scroll.addView(root)
        setContentView(scroll)
    }
}
