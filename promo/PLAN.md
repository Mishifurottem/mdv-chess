# PLAN · Video promocional ZYVRAX (MDV Chess)

**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4` · **Estado:** plan para aprobar · **Assets generados:** 0

**Formato objetivo:** 9:16 · 1080×1920 · 30 fps (60 fps opcional) · **54 s** (rango pedido 40–60 s) · texto en pantalla y voz en español.

**Regla de oro:** este es un entregable de marketing. No se toca código de la app. Las pantallas de la app solo salen de capturas reales. Nada de funciones no terminadas presentadas como listas.

---

## 0. Resumen ejecutivo

- **Concepto:** «AJEDREZ VIVO». Un herbario editorial que cobra vida: hojas, tinta y piezas de ajedrez como objetos de museo; la app aparece como ecosistema (juego, análisis, entrenamiento, biblioteca, camada felina, privacidad).
- **Identidad:** la marca visible actual es **ZYVRAX**. «MDV Chess» se mantiene solo como nombre de proyecto si el usuario lo confirma; no se inventa una tercera marca.
- **Estrategia de coste:** el plan tiene dos niveles de producción (A: stills + ffmpeg; B: clips de video generados). No se genera nada caro sin aprobación.
- **Bloqueo principal:** faltan el **video de referencia** y la **grabación más reciente de la interfaz**. Sin ellos puedo avanzar con estilo propio y capturas nuevas, pero el ritmo de montaje de referencia no se puede imitar.

---

## 1. Concepto creativo

**Título de trabajo:** `AJEDREZ VIVO`
**Tagline:** `Ajedrez que crece contigo.`

**Tratamiento:** pieza audiovisual de autor, no anuncio de app convencional.
- Material botánico real/ilustrado: helechos, monstera, hojas secas, raíces, papel de herbario, grabados.
- Piezas de ajedrez tratadas como esculturas: macro, museo, suspendidas entre ramas, emergiendo de un grabado. Nunca un tablero dominando el plano.
- Interfaz real como «láminas de herbario» en movimiento (paralaje, perspectiva, montaje editorial).
- Stop-motion botánico como textura (10–12 fps percibidos, «boil» de 2–3 frames) combinado con motion graphics fluido.
- Sonido orgánico + electrónico, sin cyberpunk.

**Paleta (tomada del código real de la app y de La camada):**

| Uso | Color |
|---|---|
| Papel cálido | `#F2F5F3` |
| Tinta suave | `#0E1712` |
| Verde botánico | `#147A4B` |
| Verde oliva (gato) | `#7D9B5C` |
| Jengibre cálido (Hyper) | `#D98A4A` |
| Pizarra nocturna | `#4A5560` |

**Tipografía:** serif editorial para títulos (DejaVu Serif / URW Bookman disponibles en el sistema) y sans humanista para texto pequeño (Lato). Todas con acentos latinos completos.

**Ritmo:** lento y táctil (0–15 s) → rápido y preciso (15–38 s) → respiración y cierre (41–54 s).

---

## 2. Verdad del producto: qué se puede decir y qué no

| Afirmación en pantalla | Respaldo real | ¿Se usa? |
|---|---|---|
| 100 % offline / sin conexión | `AndroidManifest.xml` sin permiso `INTERNET` (v12-beta) | **Sí** |
| Privacidad por diseño | Sin red, `allowBackup=false`, sin analytics en dependencias | **Sí** |
| MDV Engine y Rusha | Motores reales registrados en `EngineManager` | **Sí, como concepto** |
| Coordinación híbrida | `HybridEngineCoordinator` existe y está testeado; **no hay pantalla de UI** | **Solo metáfora visual con la etiqueta «concepto»** |
| 11 personalidades felinas | `CatRoster` con 11 gatos | **Sí, con cuidado** |
| Hyper desbloqueado | `CatIntroDirector.metCount(0) == 1` (Hyper = `rulo`) | **Sí: «Hyper, rival actual»** |
| Los 11 gatos disponibles | Falso: 1 visible al inicio, 1 nuevo cada 3 partidas | **No** |
| Jefe secreto jugable | `SecretBoss` es lógica de desbloqueo; no hay pantalla implementada | **Solo stinger «???», sin gameplay ni nombre como función** |
| Sección de motor adaptativo en la app | No existe en la UI | **No** |
| Adaptive/híbrido «terminado» | En desarrollo | **No** |

**Nota de capturas:** las 11 imágenes de `capturas/` son de `0.3.0-alpha` (740×1600 aprox.), anteriores a `v12-beta`. Si no llega material nuevo, se declaran como material de archivo en las notas del entregable (y con una nota pequeña en el cierre si el usuario lo aprueba).

---

## 3. Storyboard por escenas

### Acto I · El herbario despierta (0:00–0:15)
- **A. Semilla.** Macro de tinta y fibra de papel; un tallo brota y dibuja la primera línea. Aparece `ZYVRAX`.
- **B. Herbario.** Hojas prensadas se acomodan alrededor de letras recortadas: `AJEDREZ VIVO`.
- **C. Reina entre helechos.** La pieza flota, gira lenta, luz de museo. Sin tablero.
- **D. Caballo grabado.** El caballo emerge de un grabado botánico; la tinta se convierte en volumen.

### Acto II · El ecosistema real (0:15–0:28)
- **E. Paneles.** Capturas reales como láminas en 3D (inicio, jugar, analizar). Paralaje y foco.
- **F. Jugar.** Push-in a la partida real.
- **G. Analizar.** Gráfico de evaluación y biblioteca reales.

### Acto III · La mente adaptable (0:28–0:33)
- **H. Dos motores, una raíz.** Dos sistemas orgánicos se entrelazan alrededor de un núcleo de papel: enredadera verde (MDV) y rama seca (Rusha); partículas de análisis. Texto pequeño y honesto: `concepto`.

### Acto IV · La camada y el misterio (0:33–0:41)
- **I. La camada.** Captura real de la pantalla de gatos: Hyper revelado, teaser `???` y siluetas selladas. 1 de 11, nunca 11 disponibles.
- **J. Stinger.** Bola de pelos rueda; un ojo abre. Solo `???`. Sin nombre de función ni gameplay.

### Acto V · Privacidad y cierre (0:41–0:54)
- **K. Privacidad.** Sobre de papel y una enredadera que ata un cable/conector: `100 % local. Sin conexión.`
- **L. Herbario del ecosistema.** Collage de láminas reales + gato + pieza.
- **M. Cierre.** Logo, tagline, `v12-beta`, `Android 8.0+`.

---

## 4. Shot list (54 s)

| # | Entrada | Dur. | Escena | Imagen / acción | Fuente del material | Herramienta | Estado |
|---|---|---|---|---|---|---|---|
| 01 | 00:00 | 3.0 | Semilla | Macro papel + tallo de tinta; fundido a título `ZYVRAX` | Generado (botánico) | `generate_video` o still + ffmpeg | Pendiente de aprobación |
| 02 | 00:03 | 4.0 | Herbario | Hojas prensadas alrededor de `AJEDREZ VIVO` | Generado (botánico) | still + ffmpeg (paralaje) | Pendiente |
| 03 | 00:07 | 4.0 | Reina entre helechos | Pieza flotante, órbita lenta, luz de museo | Generado (objeto) | `generate_video` (img→video) | Pendiente |
| 04 | 00:11 | 4.0 | Caballo grabado | Grabado que se vuelve volumen | Generado (objeto) | still + ffmpeg | Pendiente |
| 05 | 00:15 | 5.0 | Paneles de interfaz | 3 capturas reales en capas 3D con paralaje | `capturas/01-inicio`, `02-jugar`, `03-analizar` | ffmpeg (perspectiva/zoompan/overlay) | Disponible (material antiguo) |
| 06 | 00:20 | 4.0 | Jugar | Push-in al tablero real | `capturas/02-jugar.jpeg` | ffmpeg | Disponible (material antiguo) |
| 07 | 00:24 | 4.0 | Analizar | Gráfico de evaluación + biblioteca | `capturas/05-biblioteca-1.jpeg`, `03-analizar.jpeg` | ffmpeg | Disponible (material antiguo) |
| 08 | 00:28 | 5.0 | Dos motores, una raíz | Enredadera + rama + núcleo; partículas; etiqueta `concepto` | Generado (abstracto) | `generate_video` | Pendiente |
| 09 | 00:33 | 5.0 | La camada | Hyper revelado + `???` + sellados; paneo | **Captura nueva necesaria** (emulador/dispositivo) | ffmpeg | **Bloqueado** hasta captura |
| 10 | 00:38 | 3.0 | Stinger `???` | Bola de pelos rueda; ojo abre | Generado (abstracto) | still + ffmpeg | Pendiente |
| 11 | 00:41 | 5.0 | Privacidad | Sobre de papel; enredadera ata el conector | Generado (metáfora) | `generate_video` o still + ffmpeg | Pendiente |
| 12 | 00:46 | 5.0 | Herbario del ecosistema | Collage de láminas reales + gato + pieza | Capturas reales + assets de piezas | ffmpeg + PIL | Disponible |
| 13 | 00:51 | 3.0 | Cierre | Logo + tagline + `v12-beta` + `Android 8.0+` | `ic_launcher_photo.jpg` + diseño propio | PIL + ffmpeg | Disponible |

**Total: 54.0 s.** UI real: 26 s. Generado: 28 s (7 clips si se hace el Tier B; en Tier A son stills animados).

---

## 5. Inventario de assets

### Disponibles en el repo
- `capturas/01…11-*.jpeg` (11 capturas reales, ~740×1600, **de `0.3.0-alpha`**: pueden no reflejar la UI actual).
- `app/src/main/res/raw/mdv_boot_intro.mp4`: intro de arranque real, 3.5 s, 720×1280, 60 fps (**por debajo del mínimo 1080×1920: requiere upscale o se descarta**).
- `app/src/main/res/drawable-nodpi/ic_launcher_photo.jpg`: icono/logo.
- Sets de piezas reales en `app/src/main/assets/pieces/`: `meridian`, `meridian_shaded`, `livius`, `sashite` (PNG/SVG con licencias CC0/dominio público registradas).
- Paleta real de temas en `app/src/main/java/mdv/chess/app/ui/theme/Color.kt`.
- Retratos de gatos: **existen solo como código Compose** (`CatPortrait.kt`), no como archivos de imagen exportados.
- Captura reciente de «La camada» en `/tmp/opencode/capturas-gatos/` (otra sesión, 2026-12-21): **requiere autorización del usuario para usarla**.

### Faltan
- Video de referencia audiovisual del usuario.
- Grabación reciente de la interfaz (`v12-beta`).
- Captura fresca de «La camada» en calidad ≥1080 px de ancho.
- Música con licencia clara.
- Voz en off (no hay TTS disponible).
- Retratos vectoriales exportados de los gatos (solo se obtienen capturando la app real).

### Bloqueados / prohibidos
- Las 11 fotos de `imagenes_gatos_mascotas/` (WhatsApp y CC0/PDM): **BLOCKED por licencia, nunca se usan**, ni en frames ni como referencia de estilo.
- Cualquier gato «generado» con IA que se parezca a un retrato aprobado: **no**, no es artwork aprobado.
- Cualquier pantalla de app inventada o redibujada.

---

## 6. Realidad de herramientas (comprobado en esta máquina)

| Capacidad | ¿Disponible? | Detalle |
|---|---|---|
| **Generación de video** | **Sí** | Herramienta del agente (`generate_video`): 9:16, 1080p/4k, inicio/fin por imagen, audio opcional. Lenta y costosa: no se usa sin aprobación. Duración máxima real por confirmar con un clip corto. |
| **Generación de imagen** | **Sí** | Herramienta del agente (`generate_image`): hasta 4K, cualquier aspecto, edición con referencias. Se usa para b-roll botánico/objetos, **nunca** para UI ni gatos. |
| **ffmpeg** | **Sí, fuera de PATH** | `/home/<usuario>/android-dev/toolchain/ffmpeg/ffmpeg` (7.0.2-static). Tiene `zoompan`, `xfade`, `overlay`, `maskedmerge`, libass (`ass`, `subtitles`), libx264, aac, mp3lame. **No tiene `drawtext`** → los textos se hacen con ASS/libass o placas PNG renderizadas con PIL. |
| **ffprobe** | **No** | Se inspecciona con `ffmpeg -i`. |
| **Edición / retoque** | **Parcial** | Python 3 + Pillow 12.3 + numpy 2.4. No hay ImageMagick, GIMP, Inkscape, Blender ni Sox. |
| **Generación de audio / música** | **No** | No hay herramienta de audio en esta sesión. Solo mezcla/edición con ffmpeg. |
| **TTS / voz en off** | **No** | Guion escrito; la voz la graba el usuario o se opta por solo texto. |
| **Capturas en vivo** | **Sí, con fricción** | `adb` existe y **no hay dispositivo conectado**. Hay emulador + AVD `AuraApi35` (1080×2340, 420 dpi) y `/dev/kvm` disponible: se puede arrancar el emulador, instalar el build actual y capturar la UI real. Requiere aprobación (es lento y ocupa RAM). |
| **Build Android** | **Sí** | Gradle 8.11.1 wrapper; requiere `JAVA_HOME` JDK 17–21. No se toca código: solo se compila/instala si hay que capturar. |

---

## 7. Ensamblaje y postproducción

- **Máster:** 1080×1920, 30 fps, H.264 High, `yuv420p`, ~16 Mbps, AAC 192 kbps. Opción 60 fps si el usuario la pide.
- **Seguridad de márgenes:** UI y texto dentro del 80 % central; nada crítico en los bordes (barras de Shorts/TikTok).
- **Textos:** ASS con estilo propio (libass) o placas PNG con PIL. Español con acentos verificados.
- **Privacidad:** recortar barra de estado; enmascarar seriales, rutas y credenciales con placas color papel o hojas botánicas. Revisión frame a frame antes de exportar.
- **Entregables:** `promo/PLAN.md`, `promo/STORYBOARD.md`, `promo/EDIT_PLAN.md`, máster MP4, portada 1080×1920 y subtítulos. Videos y media pesada solo en `/tmp/opencode/promo/`.

---

## 8. Sonido

No hay generación de audio disponible. Tres caminos, en orden de preferencia:

1. El usuario aporta una pista (o la referencia incluye audio claro).
2. El usuario autoriza buscar/descargar una pista CC0 concreta y la aprueba.
3. Solo especificación escrita de sound design (entrega en `EDIT_PLAN.md`).

**Especificación tentativa:**

| Tramo | Sonido |
|---|---|
| 0–15 s | Texturas orgánicas: papel, hojas, madera; pulso suave que crece |
| 15–28 s | Ritmo mecánico sutil sincronizado con los cortes de UI |
| 28–33 s | Dos capas rítmicas en paralelo (60/40 percibido) que se funden en una |
| 33–41 s | Campanillas mínimas, respiración, un impacto seco en el `???` |
| 41–54 s | Resolución cálida, aire, nota final sostenida |

---

## 9. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Material de interfaz desactualizado | Captura fresca por emulador/dispositivo; si no, declararlo en las notas |
| Retratos felinos sin archivo exportado | Capturar la pantalla real; si no hay captura, recortar la escena felina |
| Deriva visual en imágenes generadas (texto, manos, piezas raras) | Generar solo material abstracto/botánico; el texto y el logo siempre se superponen con assets reales |
| 28 s de video generado = coste alto | Tier A: stills animados con ffmpeg; solo 1–2 clips hero en Tier B |
| Intro de arranque en 720×1280 | Upscale con ffmpeg solo si se aprueba; si no, se descarta |
| Datos personales en capturas | Recorte y enmascarado sistemático + revisión final |
| Poca RAM para emulador + Gradle | Una tarea pesada a la vez; emulador sin Gradle en paralelo |

---

## 10. Preguntas abiertas

### Bloquean la producción
1. **¿Me pasás el video de referencia?** (ruta local o enlace). Si no llega, avanzo con el estilo descripto, pero sin imitar su ritmo.
2. **¿Tenés la grabación más reciente de la interfaz?** (ruta local). Si no llega:
   - ¿Autorizás que arranque el emulador `AuraApi35` (1080×2340) e instale el build actual para capturar la UI real? ¿O preferís que use las capturas viejas de `capturas/` declarándolas como archivo?
3. **¿Puedo usar las capturas recientes de `/tmp/opencode/capturas-gatos/`** (sesión de La camada, de hoy)? Son de otra sesión y necesito tu OK explícito.

### Decisiones de contenido
4. **Marca en pantalla:** ¿`ZYVRAX` (marca visible actual), `MDV Chess` o `ZYVRAX · MDV Chess`?
5. **Tone:** ¿tuteo (`juega`), voseo (`jugá`) o neutro (`juega`)? La UI usa formas neutras.
6. **Nivel de producción:** ¿Tier A (stills + ffmpeg, económico), Tier B (clips de video generados, premium) o mixto?
7. **Música:** ¿la aportás vos, autorizás una CC0, o solo especificación?
8. **Voz en off:** ¿solo texto en pantalla, o grabás una locución que yo escribo?
9. **Destino:** GitHub Releases/README, YouTube Shorts, Instagram/TikTok… (define CTA y duración segura).
10. **FPS:** ¿30 o 60?
11. ¿Uso la intro real `mdv_boot_intro.mp4` (720×1280, requiere upscale)?
12. ¿Incluyo el stinger del jefe secreto solo como `???`, sin nombre ni gameplay?

---

## 11. Próximo paso

Respondidas (o no) las preguntas 1–3, escribo `promo/STORYBOARD.md` con el detalle escena por escena, textos finales en español y la guía de estilo visual. Después, y solo con aprobación, genero un primer still de prueba y un clip corto para validar la herramienta de video antes de producir el resto.
