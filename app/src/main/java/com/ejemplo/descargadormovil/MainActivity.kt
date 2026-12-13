package com.ejemplo.descargadormovil

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Environment
import android.text.InputType
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private var motorListo = false

    private val opcionesFormato = listOf(
        "Audio MP3 - 320 kbps",
        "Audio FLAC - Sin perdida",
        "Audio WAV - Sin compresion",
        "Video MP4 - Mejor calidad",
        "Video MP4 - Hasta 1080p",
        "Video MP4 - Hasta 720p",
        "Video MP4 - Hasta 480p"
    )

    private fun aplicarOpcionesAntiBloqueo(request: YoutubeDLRequest, url: String) {
        request.addOption("--no-mtime")
        request.addOption("--no-playlist")
        request.addOption("--no-check-certificates")
        request.addOption("--force-ipv4")
        request.addOption("--retries", "5")
        request.addOption("--fragment-retries", "5")
        val lower = url.lowercase()
        if (lower.contains("youtube.com") || lower.contains("youtu.be")) {
            request.addOption("--extractor-args", "youtube:player_client=android_vr,android,web")
        }
    }

    private suspend fun actualizarYtDlpSilencioso(): String = withContext(Dispatchers.IO) {
        try {
            val status = YoutubeDL.getInstance()
                .updateYoutubeDL(applicationContext, YoutubeDL.UpdateChannel._NIGHTLY)
            "Motor listo (yt-dlp actualizado: ${status?.name ?: "OK"})."
        } catch (_: Exception) {
            try {
                val statusStable = YoutubeDL.getInstance()
                    .updateYoutubeDL(applicationContext, YoutubeDL.UpdateChannel._STABLE)
                "Motor listo (yt-dlp stable: ${statusStable?.name ?: "OK"})."
            } catch (_: Exception) {
                "Motor listo (modo local con anti-bloqueo activo)."
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#121212"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 56)
        }

        val titulo = TextView(this).apply {
            text = "Descargador Movil Pro"
            textSize = 25f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
        }

        val subtitulo = TextView(this).apply {
            text = "Analiza enlaces y descarga en MP3 (320k), FLAC, WAV o Video MP4."
            textSize = 14f
            setTextColor(Color.parseColor("#B0B0B0"))
            setPadding(0, 10, 0, 28)
        }

        val inputUrl = EditText(this).apply {
            hint = "Pega aqui el enlace (YouTube, TikTok, IG, FB...)"
            setHintTextColor(Color.parseColor("#757575"))
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(32, 32, 32, 32)
            inputType = InputType.TYPE_TEXT_VARIATION_URI
        }

        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { compartido ->
                val linkExtraido = Regex("https?://\\S+").find(compartido)?.value ?: compartido.trim()
                inputUrl.setText(linkExtraido)
            }
        }

        val filaBotonesUrl = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 20 }
            layoutParams = params
        }

        val btnPegar = Button(this).apply {
            text = "Pegar enlace"
            setBackgroundColor(Color.parseColor("#2C2C2C"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = 12
            }
        }

        val btnAnalizar = Button(this).apply {
            text = "Analizar enlace"
            setBackgroundColor(Color.parseColor("#3949AB"))
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 12
            }
        }

        filaBotonesUrl.addView(btnPegar)
        filaBotonesUrl.addView(btnAnalizar)

        val infoMedia = TextView(this).apply {
            text = ""
            textSize = 14f
            setTextColor(Color.parseColor("#90CAF9"))
            visibility = View.GONE
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
            layoutParams = params
        }

        val etiquetaFormato = TextView(this).apply {
            text = "Selecciona formato y calidad:"
            textSize = 14f
            setTextColor(Color.parseColor("#E0E0E0"))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24; bottomMargin = 8 }
            layoutParams = params
        }

        val spinnerFormato = Spinner(this).apply {
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            setPadding(24, 24, 24, 24)
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                opcionesFormato
            )
        }

        val btnDescargar = Button(this).apply {
            text = "Descargar ahora"
            setBackgroundColor(Color.parseColor("#1E88E5"))
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 28 }
            layoutParams = params
        }

        val btnActualizarMotor = Button(this).apply {
            text = "Forzar actualizacion yt-dlp (Nightly)"
            setBackgroundColor(Color.parseColor("#263238"))
            setTextColor(Color.parseColor("#CFD8DC"))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
            layoutParams = params
        }

        val barraProgreso = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
            visibility = View.GONE
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 24 }
            layoutParams = params
        }

        val estado = TextView(this).apply {
            text = "Iniciando motor y buscando actualizacion automatica..."
            textSize = 14f
            setTextColor(Color.parseColor("#FFB74D"))
            setPadding(0, 20, 0, 0)
        }

        fun setOcupado(ocupado: Boolean, mostrarBarra: Boolean = false) {
            btnAnalizar.isEnabled = !ocupado
            btnDescargar.isEnabled = !ocupado
            btnActualizarMotor.isEnabled = !ocupado
            barraProgreso.visibility = if (mostrarBarra) View.VISIBLE else View.GONE
        }

        lifecycleScope.launch {
            setOcupado(true, false)
            val inicioOk = withContext(Dispatchers.IO) {
                try {
                    YoutubeDL.getInstance().init(applicationContext)
                    FFmpeg.getInstance().init(applicationContext)
                    true to ""
                } catch (e: Exception) {
                    false to "Error al iniciar motor: ${e.message}"
                }
            }

            if (inicioOk.first) {
                motorListo = true
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Actualizando yt-dlp automaticamente..."
                val msgActualizacion = actualizarYtDlpSilencioso()
                estado.setTextColor(Color.parseColor("#81C784"))
                estado.text = msgActualizacion
                setOcupado(false, false)
            } else {
                motorListo = false
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = inicioOk.second
                setOcupado(true, false)
            }
        }

        btnPegar.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val texto = clipboard.primaryClip?.getItemAt(0)?.text?.toString()?.trim()
            if (!texto.isNullOrEmpty()) {
                val linkExtraido = Regex("https?://\\S+").find(texto)?.value ?: texto
                inputUrl.setText(linkExtraido)
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Enlace pegado."
            } else {
                estado.setTextColor(Color.parseColor("#FFB74D"))
                estado.text = "El portapapeles esta vacio."
            }
        }

        btnAnalizar.setOnClickListener {
            val url = inputUrl.text.toString().trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "Ingresa un enlace valido (http:// o https://)."
                return@setOnClickListener
            }
            if (!motorListo) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "El motor aun no esta listo."
                return@setOnClickListener
            }

            lifecycleScope.launch {
                setOcupado(true, false)
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Analizando enlace y calidades disponibles..."
                infoMedia.visibility = View.GONE

                val infoTexto = withContext(Dispatchers.IO) {
                    try {
                        val req = YoutubeDLRequest(url).apply {
                            aplicarOpcionesAntiBloqueo(this, url)
                        }
                        val info = YoutubeDL.getInstance().getInfo(req)
                        val duracionSeg = info.duration
                        val duracionFmt = if (duracionSeg > 0) {
                            "${duracionSeg / 60}:${String.format("%02d", duracionSeg % 60)}"
                        } else {
                            "N/D"
                        }
                        val alturas = info.formats
                            ?.map { it.height }
                            ?.filter { it > 0 }
                            ?.distinct()
                            ?.sorted()
                            ?.takeLast(5)
                            ?.joinToString(", ") { "${it}p" }
                            .orEmpty()
                        val calidadesTexto = alturas.ifEmpty { "Auto / Audio" }
                        "Titulo: ${info.title ?: "Sin titulo"}\nFuente: ${info.extractor ?: "Web"}\nDuracion: $duracionFmt\nCalidades detectadas: $calidadesTexto"
                    } catch (e: Exception) {
                        "ERROR:${e.message}"
                    }
                }

                if (infoTexto.startsWith("ERROR:")) {
                    estado.setTextColor(Color.parseColor("#E57373"))
                    estado.text = "No se pudo analizar: ${infoTexto.removePrefix("ERROR:")}"
                } else {
                    infoMedia.text = infoTexto
                    infoMedia.visibility = View.VISIBLE
                    estado.setTextColor(Color.parseColor("#81C784"))
                    estado.text = "Analisis completo. Elige formato y pulsa Descargar ahora."
                }
                setOcupado(false, false)
            }
        }

        btnDescargar.setOnClickListener {
            val url = inputUrl.text.toString().trim()
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "Ingresa un enlace valido (http:// o https://)."
                return@setOnClickListener
            }
            if (!motorListo) {
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = "El motor aun no esta listo."
                return@setOnClickListener
            }

            val seleccion = opcionesFormato[spinnerFormato.selectedItemPosition]
            val carpetaDestino = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "DescargadorMovil"
            )
            if (!carpetaDestino.exists()) {
                carpetaDestino.mkdirs()
            }

            lifecycleScope.launch {
                setOcupado(true, true)
                barraProgreso.progress = 0
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Preparando descarga ($seleccion)..."

                val resultado = withContext(Dispatchers.IO) {
                    try {
                        val salidaPlantilla = "${carpetaDestino.absolutePath}/%(title)s.%(ext)s"
                        val request = YoutubeDLRequest(url).apply {
                            aplicarOpcionesAntiBloqueo(this, url)
                            addOption("-o", salidaPlantilla)

                            when (seleccion) {
                                "Audio MP3 - 320 kbps" -> {
                                    addOption("-f", "bestaudio/best")
                                    addOption("-x")
                                    addOption("--audio-format", "mp3")
                                    addOption("--audio-quality", "320K")
                                }
                                "Audio FLAC - Sin perdida" -> {
                                    addOption("-f", "bestaudio/best")
                                    addOption("-x")
                                    addOption("--audio-format", "flac")
                                }
                                "Audio WAV - Sin compresion" -> {
                                    addOption("-f", "bestaudio/best")
                                    addOption("-x")
                                    addOption("--audio-format", "wav")
                                }
                                "Video MP4 - Mejor calidad" -> {
                                    addOption("-f", "bestvideo[ext=mp4]+bestaudio[ext=m4a]/bestvideo+bestaudio/best")
                                    addOption("--merge-output-format", "mp4")
                                }
                                "Video MP4 - Hasta 1080p" -> {
                                    addOption("-f", "bestvideo[height<=1080][ext=mp4]+bestaudio[ext=m4a]/bestvideo[height<=1080]+bestaudio/best[height<=1080]")
                                    addOption("--merge-output-format", "mp4")
                                }
                                "Video MP4 - Hasta 720p" -> {
                                    addOption("-f", "bestvideo[height<=720][ext=mp4]+bestaudio[ext=m4a]/bestvideo[height<=720]+bestaudio/best[height<=720]")
                                    addOption("--merge-output-format", "mp4")
                                }
                                "Video MP4 - Hasta 480p" -> {
                                    addOption("-f", "bestvideo[height<=480][ext=mp4]+bestaudio[ext=m4a]/bestvideo[height<=480]+bestaudio/best[height<=480]")
                                    addOption("--merge-output-format", "mp4")
                                }
                            }
                        }

                        YoutubeDL.getInstance().execute(request, "descarga_actual") { progreso, _, linea ->
                            runOnUiThread {
                                val pct = progreso.toInt().coerceIn(0, 100)
                                barraProgreso.progress = pct
                                estado.text = "Descargando ($pct%): ${linea ?: seleccion}"
                            }
                        }
                        true to "Descarga finalizada en: ${carpetaDestino.absolutePath}"
                    } catch (e: Exception) {
                        false to "Error en descarga: ${e.message}"
                    }
                }

                setOcupado(false, false)
                if (resultado.first) {
                    estado.setTextColor(Color.parseColor("#81C784"))
                } else {
                    estado.setTextColor(Color.parseColor("#E57373"))
                }
                estado.text = resultado.second
            }
        }

        btnActualizarMotor.setOnClickListener {
            if (!motorListo) return@setOnClickListener
            lifecycleScope.launch {
                setOcupado(true, false)
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Descargando ultima version Nightly de yt-dlp..."
                val msg = actualizarYtDlpSilencioso()
                estado.setTextColor(Color.parseColor("#81C784"))
                estado.text = msg
                setOcupado(false, false)
            }
        }

        root.addView(titulo)
        root.addView(subtitulo)
        root.addView(inputUrl)
        root.addView(filaBotonesUrl)
        root.addView(infoMedia)
        root.addView(etiquetaFormato)
        root.addView(spinnerFormato)
        root.addView(btnDescargar)
        root.addView(btnActualizarMotor)
        root.addView(barraProgreso)
        root.addView(estado)

        scroll.addView(root)
        setContentView(scroll)
    }
}
