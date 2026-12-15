# MDV Chess

Ajedrez para Android, **100 % local**: sin cuentas, sin conexión y sin telemetría.

- **Paquete:** `mdv.chess.app`
- **Versión:** 0.3.0-alpha
- **Licencia:** Apache-2.0 (`LICENSE`)
- **Autor:** Mishifu

## Funciones

- **Jugar:** contra el motor o dos jugadores, con reloj opcional.
- **Analizar:** importar PGN/FEN, navegar jugadas y evaluar con el motor.
- **Entrenar:** puzzles offline con validación de solución.
- **Biblioteca:** guardar y abrir partidas (PGN) y posiciones (FEN).
- **Ajustes:** tema, piezas, tablero y preferencias.

## Capturas

<p align="center">
  <img src="screenshots/imagen_1.jpeg" width="32%" />
  <img src="screenshots/imagen_2.jpeg" width="32%" />
  <img src="screenshots/imagen_3.jpeg" width="32%" />
</p>
<p align="center">
  <img src="screenshots/imagen_4.jpeg" width="32%" />
  <img src="screenshots/imagen_5.jpeg" width="32%" />
  <img src="screenshots/imagen_6.jpeg" width="32%" />
</p>

## Instalar

Descarga el APK desde [Releases](https://github.com/Mishifurottem/mdv-chess/releases/tag/v0.3.0-alpha) e instálalo en tu dispositivo Android.

## Verificar descarga

```sh
# Integridad (el archivo es idéntico al publicado)
sha256sum -c MDV-Chess-0.3.0-alpha-release.apk.sha256

# Autenticidad (firma del APK)
apksigner verify --print-certs MDV-Chess-0.3.0-alpha-release.apk
```

Si el SHA-256 no coincide o la firma no es válida, no instales el APK.

## Licencia

MDV Chess se distribuye bajo **Apache-2.0**. Los avisos de terceros están en `THIRD_PARTY_NOTICES.md` y dentro del APK en `assets/legal/`.

## Créditos

Mishifu
