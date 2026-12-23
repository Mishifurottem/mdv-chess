# Recursos: animación botánica y stop-motion

Todo lo de esta lista es para el agente/desarrollo. Nada se empaqueta en el APK,
así que **ninguna licencia exige menciones en el proyecto**.

## Herramientas de animación (solo desarrollo)

| Repo / herramienta | Licencia | Uso |
|---|---|---|
| [KDE/krita](https://github.com/KDE/krita) | GPL-3.0 | Frame a frame manual, onion skin, hojas pintadas |
| [opentoonz/opentoonz](https://github.com/opentoonz/opentoonz) | BSD propia | Animación 2D tradicional, escaneo de bocetos |
| [pencil2d/pencil](https://github.com/pencil2d/pencil) | GPL-2.0 | Stop-motion ligero, capas vector/bitmap |
| [ManimCommunity/manim](https://github.com/ManimCommunity/manim) | MIT | Animaciones programáticas para explicar mecánicas |
| [motion-canvas/motion-canvas](https://github.com/motion-canvas/motion-canvas) | MIT | Motion graphics declarativo (mockups de UI) |
| [processing/p5.js](https://github.com/processing/p5.js) | LGPL-2.1 | Bocetos generativos de hojas/crecimiento |
| [Blender](https://www.blender.org/) | GPL | Grease Pencil 2D, maquetas 3D de plantas |
| ffmpeg (ya instalado en el toolchain local) | LGPL/GPL | Convertir secuencias de frames a WebP/GIF/MP4 |

GPL aquí es irrelevante: son herramientas, no código distribuido.

## Runtimes (solo si algún día se empaqueta: entonces MIT/Apache exigen aviso)

| Repo | Licencia | Nota |
|---|---|---|
| [rive-app/rive-android](https://github.com/rive-app/rive-android) | MIT | Interactivo y ligero; requiere aviso si se distribuye |
| [airbnb/lottie-android](https://github.com/airbnb/lottie-android) | Apache-2.0 | Requiere aviso si se distribuye |

Si no quieres menciones: dibujar la animación con Compose/Canvas propio.

## Assets con licencia que no exige menciones (CC0 / dominio público)

- [Kenney](https://kenney.nl/assets) (CC0): UI Pack, Nature Kit, Platformer Pack.
- [OpenGameArt](https://opengameart.org/) filtrando CC0.
- Ilustraciones botánicas de dominio público en Wikimedia Commons:
  Köhler's Medizinal-Pflanzen, Curtis's Botanical Magazine, Flora de Filipinas.
- [Biodiversity Heritage Library](https://www.biodiversitylibrary.org/) (obras
  antiguas en dominio público).
- Generar formas propias con Canvas/manim/p5.js: el resultado es tuyo.

## Referencias de estilo y técnica

- Los 12 principios de la animación (squash & stretch, anticipación, staging).
- Efecto "boil" del stop-motion: variar ligeramente a mano cada 2-3 frames.
- Ilustración botánica histórica: morfología de hojas, nervaduras, tallos.
- Movimiento vegetal real: heliotropismo, precipitación de la hoja de drosera,
  zarcillos de enredadera para curvas de crecimiento.

## Regla de licencias

- Herramienta de desarrollo (no distribuida): cualquier licencia vale, sin mención.
- Asset o código dentro del APK: propio o CC0; si no, conservar el aviso
  correspondiente en `THIRD_PARTY_NOTICES.md`.
- Nunca copiar código GPL/AGPL al proyecto (contagiaría la app).
