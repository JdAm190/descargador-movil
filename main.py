name: Compilar APK Android

on:
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - name: Descargar codigo
        uses: actions/checkout@v4

      - name: Instalar dependencias de Buildozer
        run: |
          sudo apt-get update
          sudo apt-get install -y python3-pip python3-setuptools git zip unzip openjdk-17-jdk autoconf libtool pkg-config zlib1g-dev libncurses-dev cmake libffi-dev libssl-dev expect
          pip3 install --break-system-packages --upgrade pip wheel setuptools cython buildozer

      - name: Compilar APK debug
        env:
          BUILDOZER_WARN_ON_ROOT: "1"
        run: yes | buildozer -v android debug

      - name: Subir APK como archivo descargable
        if: success()
        uses: actions/upload-artifact@v4
        with:
          name: Descargador-Movil-APK
          path: bin/*.apk
