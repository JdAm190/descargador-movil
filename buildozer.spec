[app]

title = Descargador Movil v2.0
package.name = descargadormovil
package.domain = org.ejemplo.descargadormovil

source.dir = .
source.include_exts = py,png,jpg,kv,atlas

version = 2.0.0

requirements = python3,kivy==2.2.1,pyjnius,yt-dlp,certifi,urllib3,idna,charset-normalizer,requests

orientation = portrait
fullscreen = 0

android.permissions = INTERNET,READ_EXTERNAL_STORAGE,WRITE_EXTERNAL_STORAGE

android.api = 33
android.minapi = 21
android.ndk = 25b
android.build_tools_version = 33.0.2
android.sdk_path = /home/runner/.buildozer/android/platform/android-sdk
android.accept_sdk_license = True

p4a.branch = develop

[buildozer]

log_level = 2
warn_on_root = 1
