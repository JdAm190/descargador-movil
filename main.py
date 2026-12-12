import os
import threading
import urllib.request
import flet as ft


def main(page: ft.Page):
    page.title = "Descargador Movil v2.0"
    page.theme_mode = ft.ThemeMode.DARK
    page.padding = 20
    page.scroll = ft.ScrollMode.AUTO

    url_input = ft.TextField(
        label="Enlace directo (URL)",
        hint_text="https://ejemplo.com/archivo.mp4 o .zip",
        expand=True,
    )
    nombre_input = ft.TextField(
        label="Nombre de archivo (opcional)",
        hint_text="Ej: video_descargado.mp4",
    )
    estado_texto = ft.Text("Listo para descargar.", color=ft.Colors.GREY_400)
    progreso = ft.ProgressBar(value=0, visible=False)
    btn_descargar = ft.ElevatedButton(text="Descargar archivo", icon=ft.Icons.DOWNLOAD)

    def obtener_carpeta_descargas() -> str:
        candidatas = [
            "/storage/emulated/0/Download",
            os.path.join(os.path.expanduser("~"), "Downloads"),
            os.getcwd(),
        ]
        for ruta in candidatas:
            if os.path.isdir(ruta) and os.access(ruta, os.W_OK):
                return ruta
        return os.getcwd()

    def actualizar_estado(mensaje: str, valor_barra: float | None = None, mostrar_barra: bool = False):
        estado_texto.value = mensaje
        progreso.visible = mostrar_barra
        if valor_barra is not None:
            progreso.value = max(0.0, min(1.0, valor_barra))
        page.update()

    def descargar_en_hilo(url: str, nombre_manual: str):
        try:
            actualizar_estado("Conectando con el servidor...", 0.0, True)
            req = urllib.request.Request(
                url,
                headers={"User-Agent": "Mozilla/5.0 (Android 13; Mobile)"},
            )
            with urllib.request.urlopen(req, timeout=30) as resp:
                total = resp.getheader("Content-Length")
                total_bytes = int(total) if total and total.isdigit() else 0

                nombre_limpio = nombre_manual.strip()
                if not nombre_limpio:
                    ruta_url = resp.geturl().split("?")[0]
                    nombre_limpio = os.path.basename(ruta_url) or "archivo_descargado.bin"

                carpeta_destino = obtener_carpeta_descargas()
                ruta_final = os.path.join(carpeta_destino, nombre_limpio)

                descargados = 0
                tamano_bloque = 65536
                with open(ruta_final, "wb") as salida:
                    while True:
                        bloque = resp.read(tamano_bloque)
                        if not bloque:
                            break
                        salida.write(bloque)
                        descargados += len(bloque)
                        if total_bytes > 0:
                            actualizar_estado(
                                f"Descargando... {int((descargados / total_bytes) * 100)}%",
                                descargados / total_bytes,
                                True,
                            )
                        else:
                            mb = descargados / (1024 * 1024)
                            actualizar_estado(f"Descargando... {mb:.1f} MB", None, True)

            actualizar_estado(f"Completado en: {ruta_final}", 1.0, False)
        except Exception as exc:
            actualizar_estado(f"Error al descargar: {exc}", 0.0, False)
        finally:
            btn_descargar.disabled = False
            page.update()

    def iniciar_descarga(e):
        url = (url_input.value or "").strip()
        if not url.startswith(("http://", "https://")):
            actualizar_estado("Ingresa una URL valida que comience con http:// o https://", 0.0, False)
            return
        btn_descargar.disabled = True
        threading.Thread(
            target=descargar_en_hilo,
            args=(url, nombre_input.value or ""),
            daemon=True,
        ).start()

    btn_descargar.on_click = iniciar_descarga

    page.add(
        ft.Text("Descargador Movil", size=24, weight=ft.FontWeight.BOLD),
        ft.Text("Pega un enlace directo para guardar el archivo en tu dispositivo.", size=13, color=ft.Colors.GREY_400),
        url_input,
        nombre_input,
        btn_descargar,
        progreso,
        estado_texto,
    )


ft.app(target=main)
