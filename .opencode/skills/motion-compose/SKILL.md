---
name: Movimiento Compose
description: Decide, implementa y revisa movimiento de UI en Jetpack Compose (springs, transiciones, microinteracciones) con el listón de Emil Kowalski y los tokens de docs/rework/MOTION.md. Usar al añadir, tocar o revisar animaciones de ZYVRAX.
---

# Movimiento Compose

## Origen y alcance

Adaptado de **emilkowalski/skills**: las skills `animate` y `review-animations`
(https://github.com/emilkowalski/skills), basadas en la filosofía de animación de
Emil Kowalski. La traducción es de CSS/React/Motion a Jetpack Compose.

Lo que conserva: la secuencia de decisión (¿anima? → propósito → herramienta →
propiedades → curva → interrupción → accesibilidad), la tabla de frecuencias y el
listón de revisión.

Lo que descarta: recetas web concretas (WAAPI, `@starting-style`, media queries
de hover, Base UI), APIs de Motion/React Native y el catálogo de componentes web.
Queda el criterio, no la enciclopedia.

**Fuente de verdad local**: `docs/rework/MOTION.md` (tokens, inventario,
presupuesto, movimiento reducido, modo congelado). Si este archivo y MOTION.md
discrepan en un token, manda MOTION.md.

## 1. Puerta: ¿debe animarse?

| Frecuencia | Decisión |
|---|---|
| 100+ veces/día (abrir menú, tecla, toggle de ajuste) | **Nada**. Cambio instantáneo. |
| Decenas/día (hover en desktop, fila de lista) | Imperceptible o nada |
| Ocasional (diálogo, panel, toast, cambio de pestaña) | Animación normal |
| Raro o primera vez (onboarding, victoria, desbloqueo) | Aquí vive el “delight” |

Iniciado por teclado = descalificador, no un juicio. Si falla la puerta, dilo y
ofrece el cambio sin movimiento.

## 2. Propósito (una palabra)

Feedback · consistencia espacial · indicación de estado · evitar salto brusco ·
explicación · delight (solo raro/primera vez).

Si no puedes nombrarlo, no lo construyas. Los datos que el usuario está leyendo
no se mueven por estética.

## 3. La herramienta más barata que funcione

| Necesidad | En Compose |
|---|---|
| Color, alpha o escala por estado | `animateColorAsState` / `animateFloatAsState` |
| Entrada/salida de un composable | `AnimatedVisibility` con `enter`/`exit` explícitos |
| Cambio de contenido con identidad | `AnimatedContent` + `transitionSpec` |
| Varios valores coordinados | `updateTransition` |
| Gesto interrumpible o arrastre | `Animatable` + `spring`, `anchoredDraggable` |
| Altura de un acordeón | `animateContentSize` (excepción tolerada) |
| Bucle ambiente | `rememberInfiniteTransition` (máx. 1 por elemento, pausado fuera de pantalla) |
| Reloj propio (stop-motion, cinta) | `withFrameNanos` o `Animatable` leído en dibujo |
| Lista que inserta o reordena | la API `animateItem` de tu versión de foundation |

Empieza por la primera fila que encaje. Baja a `Animatable` solo si el estado debe
sobrevivir a la interrupción o llevar velocidad.

## 4. Propiedades: solo dibujo

- Anima `Modifier.graphicsLayer { translationX/Y, scaleX/Y, rotationZ, alpha }`
  o valores leídos dentro de `Canvas`/draw. Eso corre en fase de dibujo.
- No animes `size`, `padding`, `width/height`, `Arrangement.spacedBy` ni
  `Modifier.offset(dp)`: disparan medida y colocación.
- Nunca `scale(0)`: entra desde 0.9–0.97 + alpha 0.
- `transformOrigin` en el ancla del disparador para popovers; los diálogos van
  centrados.
- Un `State` animado se pasa como `State<Float>` o lambda y se lee en dibujo, no
  en composición (lección del repo).

## 5. Curva y duración

Usa los tokens de `docs/rework/MOTION.md`:

| Token | Valor | Uso |
|---|---|---|
| `instant` | 80 ms | color/alpha mínimo |
| `fast` | 140 ms | press, salida de tooltip |
| `base` | 220 ms | panel/pestaña estándar |
| `slow` | 380 ms | héroe, diálogo |
| `reveal` | 520 ms | reveal de gato |

Easings:

```kotlin
val standard   = CubicBezierEasing(0.2f, 0f, 0f, 1f)
val emphasized = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
val organic    = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)
val settle     = FastOutSlowInEasing
val linear     = LinearEasing
```

Reglas que no cambian al pasar a Compose:

- Entradas con ease-out; **nunca ease-in** en una entrada de UI (retrasa justo el
  momento que el usuario mira). En Material la salida se acelera
  (`LinearOutSlowInEasing`): úsala solo si la salida no se puede interrumpir; si
  se puede, spring.
- Movimiento en pantalla o morfología: ease-in-out (`standard`).
- Progreso determinado y relojes: linear.
- UI por debajo de 300 ms. Excepciones: modales, drawers, sheets, toasts y
  reveals.
- Springs cuando hay gesto, momentum, interrupción o “vida”: `dampingRatio`
  0.7–0.9 (rebote bajo), `stiffness` según masa. Sin rebote en feedback
  frecuente.

## 6. Interrupción y salida

- Para algo que se dispara rápido (toast, toggle): `Animatable` o transición que
  recoloca desde el valor actual, no keyframes que reinician.
- Gesto: spring con velocidad; `Animatable.animateTo` conserva la velocidad.
- La salida recorre el mismo camino que la entrada.
- Tiempo asimétrico: lento en la fase deliberada (mantener pulsado), rápido en
  la respuesta del sistema.

## 7. Movimiento reducido y táctil

Preferencia efectiva = escala del sistema 0 **o** ajuste de la app **o** ahorro
de batería (MOTION.md §8).

- `ANIMATOR_DURATION_SCALE == 0` ⇒ duración 0, no “animación más rápida”.
- Reducido significa menos y más suave, no cero: conserva fade/color, quita
  desplazamiento y posición.
- Pausa al salir de pantalla (`LazyListState`) y en segundo plano
  (`Lifecycle.State.RESUMED`).
- En Android no hay hover real: no condiciones feedback a `hoverable` sin
  comprobar el modo de entrada.

## 8. Lista de revisión (por defecto, objeta)

| Nunca | En su lugar |
|---|---|
| `tween` sobre estado que se dispara rápido | `Animatable`/spring que recoloca |
| `scale(0)` de entrada | 0.95 + alpha 0 |
| `easeIn` en entrada | `FastOutSlowInEasing` o curva custom |
| Animar tamaño, padding u offset dp | `graphicsLayer` |
| `rememberInfiniteTransition` sin pausa | pausa por visibilidad y ciclo de vida |
| Leer el estado animado en composición | `graphicsLayer`/draw |
| `listOf()`, `Path()` u `Offset` en draw | memorizar fuera del draw |
| Todo entrando a la vez | stagger 24 ms, máx. 6 |
| `remember` sin clave para `Animatable` | `remember(subject)` |
| Duración > 300 ms sin motivo | 140–220 ms |
| Animación en acción de 100+/día | sin animación |
| Sin movimiento reducido | variante suave, no cero |

Cierra la revisión con **Bloquear** o **Aprobar**, no con “se ve bien”.

## 9. Verificación en dispositivo (ADB)

Sin dispositivo conectado no se declara una UI verificada: dilo explícitamente.

```bash
adb devices
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell am start -W -n mdv.chess.app/.MainActivity
adb exec-out screencap -p > /tmp/opencode/motion.png
adb shell screenrecord --time-limit 5 /sdcard/motion.mp4
adb pull /sdcard/motion.mp4 /tmp/opencode/
adb shell dumpsys gfxinfo mdv.chess.app reset
# ...gesto...
adb shell dumpsys gfxinfo mdv.chess.app framestats > /tmp/opencode/frames.txt
adb shell settings put global animator_duration_scale 0   # probar el camino de duración 0
adb shell settings put global animator_duration_scale 1   # restaurar siempre
```

- La sensación se juzga en **release**, no en debug (lección del repo).
- `uiautomator dump` no llega a idle con animaciones infinitas: usa el modo
  congelado de QA (MOTION.md §8) o el ajuste estático antes de automatizar.
- Reproduce el vídeo a 2–5× o frame a frame; a velocidad real no se ven los
  errores de curva.
- Un agente no puede juzgar “se siente bien”: entrega capturas y números, y pide
  al usuario la decisión de sensación.

## 10. Build y entrega

- Primero `./gradlew :app:assembleDebug`; después
  `./gradlew :app:testDebugUnitTest` (en esta máquina, una tarea pesada a la vez).
- Entrega el código y, en pocas líneas: puerta (frecuencia y propósito),
  ingredientes (herramienta, propiedades, curva, duración o spring) y qué debe
  comprobar el ojo.
- Nada de push ni release sin decisión del usuario.
