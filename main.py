import os
import re
import threading
from kivy.app import App
from kivy.clock import Clock
from kivy.uix.boxlayout import BoxLayout
from kivy.uix.button import Button
from kivy.uix.label import Label
from kivy.uix.spinner import Spinner
from kivy.uix.textinput import TextInput
from kivy.utils import platform
import yt_dlp


def limpiar_ansi(texto):
    return re.sub(r"\x1b\[[0-9;]*m", "", str(texto))


def carpeta_descargas():
    if platform == "android":
        from android.storage import primary_external_storage_path
        ruta = os.path.join(primary_external_storage_path(), "Download", "DescargadorApp")
    else:
        ruta = os.path.join(os.path.expanduser("~"), "Downloads", "DescargadorApp")
    os.makedirs(ruta, exist_ok=True)
    return ruta


class DescargadorUI(BoxLayout):
    def __init__(self, **kwargs):
        super().__init__(orientation="vertical", padding=16, spacing=10, **kwargs)
        self.info_actual = None

        self.add_widget(Label(
            text="Descargador Movil v2.0",
            font_size="22sp",
            size_hint_y=None,
            height=44,
        ))

        self.url_input = TextInput(
            hint_text="Pega aqui el enlace del video...",
            multiline=False,
            size_hint_y=None,
            height=48,
        )
        self.add_widget(self.url_input)

        btn_analizar = Button(
            text="Buscar calidades disponibles",
            size_hint_y=None,
            height=48,
        )
        btn_analizar.bind(on_press=self.iniciar_analisis)
        self.add_widget(btn_analizar)

        self.lbl_titulo = Label(
            text="Sin analizar",
            size_hint_y=None,
            height=44,
        )
        self.add_widget(self.lbl_titulo)

        self.spinner_formato = Spinner(
            text="mp4",
            values=("mp4", "mp3", "m4a", "flac", "wav"),
            size_hint_y=None,
            height=46,
        )
        self.spinner_formato.bind(text=self.actualizar_calidades)
        self.add_widget(self.spinner_formato)

        self.spinner_calidad = Spinner(
            text="max",
            values=("max", "1080", "720", "480", "360"),
            size_hint_y=None,
            height=46,
        )
        self.add_widget(self.spinner_calidad)

        self.btn_descargar = Button(
            text="Descargar archivo",
            size_hint_y=None,
            height=52,
        )
        self.btn_descargar.bind(on_press=self.iniciar_descarga)
        self.add_widget(self.btn_descargar)

        self.lbl_estado = Label(
            text="Listo.",
            size_hint_y=None,
            height=60,
        )
        self.add_widget(self.lbl_estado)

    def actualizar_calidades(self, spinner, texto):
        if texto == "mp4":
            self.spinner_calidad.values = ("max", "1080", "720", "480", "360")
            self.spinner_calidad.text = "max"
        elif texto == "mp3":
            self.spinner_calidad.values = ("320", "256", "192", "128")
            self.spinner_calidad.text = "320"
        else:
            self.spinner_calidad.values = ("original",)
            self.spinner_calidad.text = "original"

    def set_estado(self, msg):
        Clock.schedule_once(lambda dt: setattr(self.lbl_estado, "text", msg))

    def iniciar_analisis(self, instance):
        url = self.url_input.text.strip()
        if not url:
            self.set_estado("Pega un enlace primero.")
            return
        self.set_estado("Analizando enlace...")
        threading.Thread(target=self._analizar_worker, args=(url,), daemon=True).start()

    def _analizar_worker(self, url):
        try:
            opts = {
                "quiet": True,
                "no_warnings": True,
                "noplaylist": True,
                "nocheckcertificate": True,
                "extractor_args": {"youtube": {"player_client": ["tv_embedded", "android", "mweb"]}},
            }
            with yt_dlp.YoutubeDL(opts) as ydl:
                info = ydl.extract_info(url, download=False)
            titulo = info.get("title", "Video")
            Clock.schedule_once(lambda dt: setattr(self.lbl_titulo, "text", titulo))
            self.set_estado("Listo para descargar.")
        except Exception as e:
            self.set_estado("Error: " + limpiar_ansi(e))

    def iniciar_descarga(self, instance):
        url = self.url_input.text.strip()
        if not url:
            self.set_estado("Pega un enlace primero.")
            return
        tipo = self.spinner_formato.text
        calidad = self.spinner_calidad.text
        self.set_estado("Descargando en el celular...")
        threading.Thread(target=self._descargar_worker, args=(url, tipo, calidad), daemon=True).start()

    def _descargar_worker(self, url, tipo, calidad):
        try:
            out_dir = carpeta_descargas()
            opts = {
                "quiet": True,
                "no_warnings": True,
                "noplaylist": True,
                "nocheckcertificate": True,
                "outtmpl": os.path.join(out_dir, "%(title)s.%(ext)s"),
                "extractor_args": {"youtube": {"player_client": ["tv_embedded", "android", "mweb"]}},
            }
            if tipo == "mp4":
                fmt = (
                    "bestvideo*+bestaudio/best"
                    if calidad == "max"
                    else f"bestvideo*[height<={calidad}]+bestaudio/best[height<={calidad}]/bestvideo*+bestaudio/best"
                )
                opts.update({"format": fmt, "merge_output_format": "mp4"})
            elif tipo in ("mp3", "m4a", "flac", "wav"):
                pp = {"key": "FFmpegExtractAudio", "preferredcodec": tipo}
                if tipo == "mp3":
                    pp["preferredquality"] = calidad
                opts.update({"format": "bestaudio/best", "postprocessors": [pp]})

            with yt_dlp.YoutubeDL(opts) as ydl:
                ydl.extract_info(url, download=True)

            self.set_estado("Guardado en Descargas/DescargadorApp.")
        except Exception as e:
            self.set_estado("Error: " + limpiar_ansi(e))


class DescargadorAPKApp(App):
    def build(self):
        if platform == "android":
            from android.permissions import Permission, request_permissions
            request_permissions([
                Permission.INTERNET,
                Permission.READ_EXTERNAL_STORAGE,
                Permission.WRITE_EXTERNAL_STORAGE,
            ])
        return DescargadorUI()


if __name__ == "__main__":
    DescargadorAPKApp().run()
