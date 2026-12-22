# Análisis de FPS y fluidez de UI

**Sesión:** Rendimiento y Fluidez de UI · **Fecha:** 2026-12-21/22 · **Rama:** `feat/ecosystem-v4`
**Dispositivo:** Z2464N, APK release firmado con clave debug, datos conservados
(**serial omitido**; conexión ADB inalámbrica, intermitente durante el turno).
**Entrada:** `build/perf/*.framestats.txt` y capturas de sonda propias.

---

## 0. Resumen

- La lectura del usuario se **confirma en lo esencial**: en régimen el hilo de
  UI va sobrado; el `total` está inflado por el pacing (pantalla de 120 Hz con
  frames emitidos a ~60), no por trabajo de la app.
- Se **corrige un matiz**: el pico no está repartido por el gesto. En la prueba
  controlada, el pico de UI (28-32 ms) cae en el **último frame del fling**, al
  asentarse la página entrante. Con swipes encadenados tras arrancar se ven
  además picos de 57-81 ms al **inicio** de cada swipe tras una pausa.
- **Causa raíz encontrada**: al sustituir la estrategia de prefetch por defecto
  de `LazyRow` por `IdleNeighborPrefetchStrategy`, se perdió el prefetch que
  Compose hace **durante el scroll**. Solo quedaba el anillo en reposo. La
  página entrante se compone al final del gesto.
- Se implementó la unidad: **prefetch de la página entrante durante el scroll**
  (más el anillo en reposo). Tests JVM en verde.
- **Medición después: hecha** con el dispositivo reconectado. El pico de UI de
  asentado baja de 27-32 ms a 7,6-11,0 ms en 6/6 ejecuciones. **Se mantiene**
  el commit `838f7d1`.

---

## 1. Método

- Capturas con `tools/perf-capture.sh`, que resetea `dumpsys gfxinfo`, ejecuta
  el escenario y resume `framestats`.
- Fases calculadas por frame:
  - `ui` = `SyncQueued − PerformTraversalsStart` (medida, layout y dibujo en el
    hilo de UI).
  - `sync` = `SyncStart − SyncQueued`.
  - `draw` = `IssueDrawCommandsStart − SyncStart`.
  - `swap` = `SwapBuffers − IssueDrawCommandsStart`.
  - `present` = `FrameCompleted − SwapBuffers`.
  - `total` = `FrameCompleted − IntendedVsync`.
- El periodo de vsync se infiere de las diferencias entre `IntendedVsync`
  consecutivos. Es una heurística: si la app emite a 60 Hz en un panel de
  120 Hz, la mediana da 16,6 ms aunque la pantalla sea de 120. En `swipe-largo`
  la mediana fue 8,31 ms (120 Hz); en las demás, 16,6 ms por el pacing.
- La definición de jank del script (`total > 1,5 × vsync`) **no sirve** para
  juzgar pacing: a 120 Hz, un frame normal emitido a 60 fps (16,6 ms) se cuenta
  como jank. Para este análisis se usa el tiempo de UI y los frames perdidos.

---

## 2. Lectura de las capturas del usuario

| Captura | Frames | UI p50 | UI p95 | UI peor | Fases (p95) | Lectura |
|---|---:|---:|---:|---:|---|---|
| `swipe-rapido` (3 swipes, primeros tras arrancar) | 26 | 1,76 | **57,06** | **80,89** | sync 0,18 · draw 0,41 · swap 9,37 · present 2,15 | Picos reales de UI. 3 de 26 frames >10 ms (11,5 %). |
| `swipe-largo` (8 swipes después) | 120 | 1,13 | 3,87 | 31,82 | sync 8,12 · draw 0,42 · swap 13,81 · present 14,90 | Régimen bueno. 1 de 120 frames >10 ms. |
| `gatos-idle` (4 s quieto) | 120 | 0,53 | 1,13 | 1,20 | sync 16,03 · swap 17,01 · present 4,37 | Sin trabajo de app: es la cadencia de 60 fps. |

### Confirmado

- **El `total` no mide trabajo de la app.** En `gatos-idle`, con UI ≤1,2 ms,
  el total es ~49 ms: espera de vsync + presentación. En `swipe-largo`,
  UI+sync+draw es de pocos ms mientras el total p50 es 28,9 ms. Es pacing y
  encolado de GPU, no composición.
- **El hilo de UI va sobrado en régimen**: p95 3,87 ms en `swipe-largo`.
- **Los peores frames se concentran al principio**: tras cada pausa de ~1,8 s,
  el primer frame del swipe siguiente paga 57-81 ms de UI; después baja a
  1,5-3,8 ms.

### Corregido

- **"Picos en los primeros swipes tras arranque"**: es más preciso decir
  "al inicio de cada swipe tras una pausa". La prueba controlada (§3) muestra
  que, aun con el anillo de prefetch caliente y 3 s de espera, queda un pico de
  ~30 ms en el frame de asentado. No es un problema del gesto completo.
- **La captura `swipe-rapido` tiene solo 26 frames** para 3 swipes: la mayoría
  de frames se emiten a 60 Hz y hay huecos de 1,7-1,8 s entre gestos. Los
  porcentajes de esa captura pesan mucho pocos frames; conviene repetirla.

---

## 3. Prueba controlada "antes"

Protocolo: `force-stop` → `am start -W` → esperar 11 s (warmup + transición) →
esperar T → **un** swipe (`input swipe 780 1000 120 1000 250`) → capturar.
Tres repeticiones por T.

| Espera T | Max UI (3 repeticiones) | Observación |
|---|---:|---|
| 0,5 s | 32,3 · 28,6 · 29,5 ms | Pico en el último frame |
| 3 s | 27,4 · 8,0 · 27,7 ms | El 8,0 es una captura de 17 frames que terminó antes del asentado |

En los cinco picos de ~28-32 ms, el frame culpable es el **último**, tras un
hueco de vsync de ~424 ms: el fling terminó y la página nueva se terminó de
componer/medir ahí. El primer frame del gesto solo cuesta 1-8 ms.

Dato adicional importante: `am start -W` mide el **primer frame** (la pantalla
de carga). Con el warmup fijo de 10 s, la app no es interactiva hasta ~11 s
después de lanzar. El "startup 628 ms" no es el arranque percibido. (U1 sigue en
espera por coordinación; aquí solo se documenta.)

---

## 4. Causa raíz

`IdleNeighborPrefetchStrategy` sustituye a la estrategia por defecto de
`LazyRow`. Al inspeccionar el bytecode de Compose Foundation 1.7.6
(`androidx.compose.foundation.lazy.DefaultLazyListPrefetchStrategy`):

- `onScroll` calcula la página siguiente en la dirección del gesto
  (`scrollDelta < 0` = hacia delante), agenda su prefetch, lo marca urgente
  cuando está a punto de asomarse y cancela el handle al cambiar de dirección.
- `onVisibleItemsUpdated` cancela el prefetch cuando la página ya entró.

Nuestra implementación solo guardaba `scope`, `info` y el último delta en
`onScroll`; el trabajo de prefetch durante el gesto, sencillamente, ya no
ocurría. El anillo en reposo no lo cubre: durante un fling la ventana se mueve y
la página entrante no estaba pedida.

---

## 5. Unidad implementada

**Nombre:** prefetch de la página entrante durante el scroll (U2 derivada).

**Archivos:**
- `app/src/main/java/mdv/chess/app/ui/components/IdleNeighborPrefetchStrategy.kt`
- `app/src/test/java/mdv/chess/app/ui/components/IdleNeighborPrefetchStrategyTest.kt`

**Cambio:** además del anillo en reposo, `onScroll` agenda la página entrante en
la dirección del gesto (índice puro `scrollPrefetchIndex`), la marca urgente al
acercarse al viewport, cancela el handle al cambiar de dirección o al entrar en
pantalla y evita duplicar el prefetch del anillo. Sin dependencias nuevas.

**Verificación:** `:app:assembleDebug` y `:app:testDebugUnitTest` en verde,
incluidos los tests nuevos de dirección y límites.

**Riesgo:** bajo; es el comportamiento estándar de Compose más el anillo extra.
Si el prefetch durante el gesto compite con el frame, el tiempo de UI podría
subir durante el swipe aunque baje el pico de asentado. La medición (§6) no
muestra ese empeoramiento.

---

## 6. Medición después

Mismo dispositivo, mismo protocolo y misma sonda que §3, con el APK release que
incluye `838f7d1`, firmado con la clave debug e instalado con `install -r`
(datos conservados). Build bajo `flock`.

| Espera T | Max UI antes (3 reps) | Max UI después (3 reps) |
|---|---|---|
| 0,5 s | 32,3 · 28,6 · 29,5 ms | **9,3 · 7,6 · 11,0 ms** |
| 3 s | 27,4 · 8,0\* · 27,7 ms | **7,8 · 8,0 · 7,6 ms** |

\* Captura truncada antes del frame de asentado; no cuenta como ausencia de pico.

Global de las 6 ejecuciones:

| Métrica | Antes | Después |
|---|---:|---:|
| Frames | 213 | 162 |
| UI p50 | 1,52 ms | 1,40 ms |
| UI p95 | 6,74 ms | 7,52 ms |
| UI peor | **32,3 ms** | **11,0 ms** |
| Frames con UI >10 ms | 5 | 1 |

**Conclusión:** el pico de asentado baja de ~30 ms a ≤11 ms en las 6 ejecuciones.
El p95 global no mejora (7,5 vs 6,7 ms) porque el cambio afecta a un único frame
por gesto y el p95 mide toda la distribución; el coste no se trasladó al gesto de
forma apreciable. Los recuentos de frames después son menores (26-29 vs 35-41):
no se explica del todo y se anota como cautela, pero el frame de asentado está
incluido en todas las capturas después (el pico cae en f13-14 de 26-29).

**Arranque:** `startup -n 5` después → 325/368/402/398/383 ms, mediana **383 ms**
(antes 628 ms). `am start -W` mide el primer frame y esta unidad no toca el
arranque: la diferencia se atribuye al estado del equipo, **no** a `838f7d1`.

**Decisión: se mantiene `838f7d1`.**

---

## 7. Pendientes

- Repetir `swipe-rapido` con más frames para reducir el ruido.
- Mejorar la inferencia de Hz del script: aceptar el periodo real de la pantalla
  o leerlo de `dumpsys display`, para no etiquetar pacing de 60 como jank a 120.
- Valorar `keepRadius` (U2) solo con la medición de memoria y frames delante.
- U1 (warmup de 10 s) y U7 (decoración botánica): siguen en espera de
  coordinación.
