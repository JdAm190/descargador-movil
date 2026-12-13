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
        "Audio M4A - Original YouTube (Ideal Moises)",
        "Audio OPUS - Original YouTube (Alta fidelidad)",
        "Audio MP3 - 320 kbps (Maxima calidad)",
        "Audio FLAC - Sin perdida",
        "Audio WAV - Sin compresion",
        "Video MP4 - Mejor calidad disponible",
        "Video MP4 - 2160p (4K Ultra HD)",
        "Video MP4 - 1440p (2K QHD)",
        "Video MP4 - 1080p (Full HD)",
        "Video MP4 - 720p (HD)",
        "Video MP4 - 480p (SD)",
        "Video MP4 - 360p (Ahorro datos)"
    )

    private fun esEnlaceYouTube(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("youtube.com") || lower.contains("youtu.be")
    }

    private fun filtroVideoPorAltura(alturaMax: Int?, usarFallbackProgresivo: Boolean): String {
        if (alturaMax == null) {
            return if (usarFallbackProgresivo) {
                "best[ext=mp4]/18/best"
            } else {
                "bestvideo[ext=mp4]+bestaudio[ext=m4a]/bestvideo+bestaudio/best[ext=mp4]/best"
            }
        }
        return if (usarFallbackProgresivo) {
            "best[height<=$alturaMax][ext=mp4]/18/best[height<=$alturaMax]"
        } else {
            "bestvideo[height<=$alturaMax][ext=mp4]+bestaudio[ext=m4a]/bestvideo[height<=$alturaMax]+bestaudio/best[height<=$alturaMax]"
        }
    }

    private fun construirRequest(
        url: String,
        seleccion: String,
        salidaPlantilla: String,
        playerClientArg: String?,
        usarFallbackProgresivo: Boolean
    ): YoutubeDLRequest {
        return YoutubeDLRequest(url).apply {
            addOption("--no-mtime")
            addOption("--no-playlist")
            addOption("--force-ipv4")
            addOption("--retries", "5")
            addOption("--fragment-retries", "5")
            addOption("-o", salidaPlantilla)

            if (esEnlaceYouTube(url) && !playerClientArg.isNullOrBlank()) {
                addOption("--extractor-args", "youtube:player_client=$playerClientArg")
            }

            when (seleccion) {
                "Audio M4A - Original YouTube (Ideal Moises)" -> {
                    val formato = if (usarFallbackProgresivo) {
                        "bestaudio[ext=m4a]/bestaudio/18/best"
                    } else {
                        "bestaudio[ext=m4a]/bestaudio[acodec^=mp4a]/bestaudio/best"
                    }
                    addOption("-f", formato)
                    addOption("-x")
                    addOption("--audio-format", "m4a")
                    addOption("--audio-quality", "0")
                }
                "Audio OPUS - Original YouTube (Alta fidelidad)" -> {
                    val formato = if (usarFallbackProgresivo) {
                        "bestaudio/18/best"
                    } else {
                        "bestaudio[acodec=opus]/bestaudio[ext=webm]/bestaudio/best"
                    }
                    addOption("-f", formato)
                }
                "Audio MP3 - 320 kbps (Maxima calidad)" -> {
                    val formato = if (usarFallbackProgresivo) {
                        "bestaudio/18/best"
                    } else {
                        "bestaudio[ext=m4a]/bestaudio[ext=webm]/bestaudio/best"
                    }
                    addOption("-f", formato)
                    addOption("-x")
                    addOption("--audio-format", "mp3")
                    addOption("--audio-quality", "0")
                }
                "Audio FLAC - Sin perdida" -> {
                    val formato = if (usarFallbackProgresivo) {
                        "bestaudio/18/best"
                    } else {
                        "bestaudio[ext=m4a]/bestaudio[ext=webm]/bestaudio/best"
                    }
                    addOption("-f", formato)
                    addOption("-x")
                    addOption("--audio-format", "flac")
                }
                "Audio WAV - Sin compresion" -> {
                    val formato = if (usarFallbackProgresivo) {
                        "bestaudio/18/best"
                    } else {
                        "bestaudio[ext=m4a]/bestaudio[ext=webm]/bestaudio/best"
                    }
                    addOption("-f", formato)
                    addOption("-x")
                    addOption("--audio-format", "wav")
                }
                "Video MP4 - Mejor calidad disponible" -> {
                    addOption("-f", filtroVideoPorAltura(null, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 2160p (4K Ultra HD)" -> {
                    addOption("-f", filtroVideoPorAltura(2160, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 1440p (2K QHD)" -> {
                    addOption("-f", filtroVideoPorAltura(1440, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 1080p (Full HD)" -> {
                    addOption("-f", filtroVideoPorAltura(1080, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 720p (HD)" -> {
                    addOption("-f", filtroVideoPorAltura(720, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 480p (SD)" -> {
                    addOption("-f", filtroVideoPorAltura(480, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
                "Video MP4 - 360p (Ahorro datos)" -> {
                    addOption("-f", filtroVideoPorAltura(360, usarFallbackProgresivo))
                    addOption("--merge-output-format", "mp4")
                }
            }
        }
    }

    private suspend fun actualizarYtDlp(forzado: Boolean): String = withContext(Dispatchers.IO) {
        val canales = listOf(
            YoutubeDL.UpdateChannel._NIGHTLY to "Nightly",
            YoutubeDL.UpdateChannel._STABLE to "Stable"
        )
        for ((canal, nombreCanal) in canales) {
            try {
                val status = YoutubeDL.getInstance().updateYoutubeDL(applicationContext, canal)
                return@withContext "Motor listo ($nombreCanal: ${status?.name ?: "OK"})."
            } catch (_: Exception) {
                // Intenta el siguiente canal disponible
            }
        }
        if (forzado) {
            "No se pudo descargar actualizacion ahora (revisa conexion o reintenta)."
        } else {
            "Motor listo (actualizacion en espera; modo multi-cliente activo)."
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
            text = "Audio original M4A/OPUS, MP3 320k, FLAC/WAV y Video MP4 hasta 4K."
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
            text = "Forzar actualizacion yt-dlp"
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
            text = "Iniciando motor y actualizacion automatica..."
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
            val inicio = withContext(Dispatchers.IO) {
                try {
                    YoutubeDL.getInstance().init(applicationContext)
                    FFmpeg.getInstance().init(applicationContext)
                    true to ""
                } catch (e: Exception) {
                    false to "Error al iniciar motor: ${e.message}"
                }
            }

            if (inicio.first) {
                motorListo = true
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Buscando actualizacion automatica de yt-dlp..."
                val msgUpdate = actualizarYtDlp(forzado = false)
                estado.setTextColor(Color.parseColor("#81C784"))
                estado.text = msgUpdate
                setOcupado(false, false)
            } else {
                motorListo = false
                estado.setTextColor(Color.parseColor("#E57373"))
                estado.text = inicio.second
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

                val clientesAnalisis = if (esEnlaceYouTube(url)) {
                    listOf("tv_embedded,web_safari,android", "default", null)
                } else {
                    listOf(null)
                }

                var ultimoError = "No se pudo leer la informacion del enlace."
                var fichaTexto: String? = null

                for (cliente in clientesAnalisis) {
                    val res = withContext(Dispatchers.IO) {
                        try {
                            val req = YoutubeDLRequest(url).apply {
                                addOption("--no-playlist")
                                addOption("--force-ipv4")
                                if (cliente != null) {
                                    addOption("--extractor-args", "youtube:player_client=$cliente")
                                }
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
                                ?.joinToString(", ") { "${it}p" }
                                .orEmpty()
                            val calidadesTexto = alturas.ifEmpty { "Auto / Audio" }
                            Result.success(
                                "Titulo: ${info.title ?: "Sin titulo"}\nFuente: ${info.extractor ?: "Web"}\nDuracion: $duracionFmt\nCalidades detectadas: $calidadesTexto"
                            )
                        } catch (e: Exception) {
                            Result.failure<String>(e)
                        }
                    }

                    if (res.isSuccess) {
                        fichaTexto = res.getOrNull()
                        break
                    } else {
                        ultimoError = res.exceptionOrNull()?.message ?: ultimoError
                    }
                }

                if (fichaTexto != null) {
                    infoMedia.text = fichaTexto
                    infoMedia.visibility = View.VISIBLE
                    estado.setTextColor(Color.parseColor("#81C784"))
                    estado.text = "Analisis completo. Elige formato y pulsa Descargar ahora."
                } else {
                    estado.setTextColor(Color.parseColor("#E57373"))
                    estado.text = "No se pudo analizar: $ultimoError"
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

            data class Estrategia(val cliente: String?, val progresivo: Boolean, val etiqueta: String)

            val estrategias = if (esEnlaceYouTube(url)) {
                listOf(
                    Estrategia("tv_embedded,web_safari,android", false, "Cliente TV/WebSafari/Android"),
                    Estrategia("default", false, "Cliente por defecto"),
                    Estrategia("web_safari,android", true, "Modo respaldo progresivo"),
                    Estrategia(null, true, "Modo compatible universal")
                )
            } else {
                listOf(
                    Estrategia(null, false, "Descarga directa"),
                    Estrategia(null, true, "Modo respaldo")
                )
            }

            lifecycleScope.launch {
                setOcupado(true, true)
                barraProgreso.progress = 0
                estado.setTextColor(Color.parseColor("#64B5F6"))

                val salidaPlantilla = "${carpetaDestino.absolutePath}/%(title)s.%(ext)s"
                var descargaOk = false
                var mensajeFinal = ""

                for ((indice, estrategia) in estrategias.withIndex()) {
                    if (indice > 0) {
                        runOnUiThread {
                            barraProgreso.progress = 0
                            estado.text = "Reintentando con ${estrategia.etiqueta}..."
                        }
                    } else {
                        runOnUiThread {
                            estado.text = "Preparando descarga ($seleccion)..."
                        }
                    }

                    val resultadoIntento = withContext(Dispatchers.IO) {
                        try {
                            val req = construirRequest(
                                url = url,
                                seleccion = seleccion,
                                salidaPlantilla = salidaPlantilla,
                                playerClientArg = estrategia.cliente,
                                usarFallbackProgresivo = estrategia.progresivo
                            )
                            YoutubeDL.getInstance().execute(req, "descarga_actual") { progreso, _, linea ->
                                runOnUiThread {
                                    val pct = progreso.toInt().coerceIn(0, 100)
                                    barraProgreso.progress = pct
                                    estado.text = "Descargando ($pct%): ${linea ?: seleccion}"
                                }
                            }
                            Result.success(Unit)
                        } catch (e: Exception) {
                            Result.failure<Unit>(e)
                        }
                    }

                    if (resultadoIntento.isSuccess) {
                        descargaOk = true
                        mensajeFinal = "Descarga finalizada en: ${carpetaDestino.absolutePath}"
                        break
                    } else {
                        val detalleErr = resultadoIntento.exceptionOrNull()?.message ?: "Error desconocido"
                        mensajeFinal = "Error en descarga: $detalleErr"
                    }
                }

                setOcupado(false, false)
                estado.setTextColor(
                    if (descargaOk) Color.parseColor("#81C784") else Color.parseColor("#E57373")
                )
                estado.text = mensajeFinal
            }
        }

        btnActualizarMotor.setOnClickListener {
            if (!motorListo) return@setOnClickListener
            lifecycleScope.launch {
                setOcupado(true, false)
                estado.setTextColor(Color.parseColor("#64B5F6"))
                estado.text = "Forzando actualizacion de yt-dlp..."
                val msg = actualizarYtDlp(forzado = true)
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
