<div align="center">

# MDV Chess

**Ajedrez para Android, local y sin distracciones.**

<p>
  <a href="https://github.com/Mishifurottem/mdv-chess/releases/tag/v0.3.0-alpha">
    <img src="https://img.shields.io/badge/Release-v0.3.0--alpha-2ea44f?style=for-the-badge" alt="Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-Apache--2.0-blue?style=for-the-badge" alt="License Apache-2.0" />
  </a>
</p>

</div>

---

## Capturas

<div align="center">

![MDV Chess - Home](capturas/imagen_1.jpeg)
![MDV Chess - Play](capturas/imagen_2.jpeg)
![MDV Chess - Analyze](capturas/imagen_3.jpeg)
![MDV Chess - Train](capturas/imagen_4.jpeg)
![MDV Chess - Library](capturas/imagen_5.jpeg)
![MDV Chess - Settings](capturas/imagen_6.jpeg)
![MDV Chess - Puzzle](capturas/imagen_7.jpeg)
![MDV Chess - Puzzle](capturas/imagen_8.jpeg)
![MDV Chess - Library list](capturas/imagen_8.jpeg)
![MDV Chess - Menu](capturas/imagen_10.jpeg)
![MDV Chess - End](capturas/imagen_11.jpeg)

</div>

<p align="center">
  <sub>11 capturas ordenadas cronológicamente</sub>
</p>

---

## Descripción

MDV Chess es una aplicación de ajedrez para Android diseñada para funcionar de forma completamente local. Permite jugar partidas, analizar posiciones, resolver ejercicios y gestionar una biblioteca personal, con una experiencia simple y cuidada.

## Características

- **Juego local** — partida contra el motor o entre dos jugadores, con reloj opcional.
- **Análisis** — importación de PGN/FEN, navegación de jugadas y evaluación con motor.
- **Entrenamiento** — ejercicios offline con validación de solución.
- **Biblioteca** — guardado y apertura de partidas (PGN) y posiciones (FEN).
- **Personalización** — temas, piezas, tablero y preferencias.
- **Privacidad** — sin cuentas, sin conexión a internet y sin telemetría.

## Requisitos

- Android **8.0 (Oreo)** o superior (API 26+).

## Descarga

<p>
  <a href="https://github.com/Mishifurottem/mdv-chess/releases/tag/v0.3.0-alpha">
    <img src="https://img.shields.io/badge/Descargar-APK-2ea44f?style=for-the-badge&logo=android&logoColor=white" alt="Descargar APK" />
  </a>
</p>

Descarga el APK desde la página de [Releases](https://github.com/Mishifurottem/mdv-chess/releases/tag/v0.3.0-alpha) e instálalo en tu dispositivo.

## Verificar descarga

```sh
# Integridad (el archivo debe coincidir con el publicado)
sha256sum -c MDV-Chess-0.3.0-alpha-release.apk.sha256

# Autenticidad (firma del APK)
apksigner verify --print-certs MDV-Chess-0.3.0-alpha-release.apk
```

Si la verificación falla, no instales el archivo.

## Licencia

Distribuido bajo la licencia [Apache-2.0](LICENSE).  
Los avisos de terceros se encuentran en [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) y dentro del APK en `assets/legal/`.

---

<div align="center">
  <sub>Desarrollado por <strong>Mishifu</strong></sub>
</div>
