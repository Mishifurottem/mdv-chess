# Plan de rendimiento y fluidez de UI

**Sesión:** Rendimiento y Fluidez de UI · **Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4`
**Estado:** FASE 1 entregada (auditoría y plan). **No se ha editado código.**
**Ámbito:** arranque, carga de secciones, animaciones, tablero, listas y trabajo en el hilo principal.

---

## 0. Resumen ejecutivo

La app no tiene un problema de "pocos FPS" por una animación concreta: tiene un
**coste estructural** que se paga en el arranque y en cada gesto de la cinta.

1. **El arranque espera 10 s deliberados** (5 secciones × 2 s) para precomponer
   todo antes de mostrar la app (`MainActivity.kt:161-167`). Es el mayor coste
   fijo y se repite entero si la Activity se recrea (rotación, cambio de modo
   oscuro, muerte de proceso).
2. **Hasta 5 secciones completas viven a la vez** (la visible + 4 vecinas del
   prefetch con `keepRadius = 2`), cada una con su tablero, su `SoundPool`, su
   apertura de Room y su lista de la biblioteca.
3. **Trabajo de disco y de cómputo pesado en el hilo principal** en los momentos
   que más se notan: apertura de Room en composición, `GameLibrary.list()` en
   cada página de Inicio, guardado con `fsync` por partida, e importación de PGN
   (parseo + `deriveUcis` + evaluación de todas las posiciones).
4. **El tablero se redibuja entero en cada frame de animación** con 32 piezas
   dibujadas como texto nativo con sombra, más asignaciones por frame.

La buena noticia: el repositorio ya tiene lecciones aplicadas (lectura de estados
animados en fase de dibujo, listas perezosas en la camada, fling acotado, capas
por página) y un histórico medido en el dispositivo Z2464N. El plan aprovecha eso
y propone **medir primero, cambiar por unidades pequeñas y volver a medir**.

---

## 1. Coordinación con otras sesiones

| Área | Otra sesión | Regla para este trabajo |
|---|---|---|
| `app/src/main/java/mdv/chess/app/ui/cats/**` | La camada | **No se toca.** Las animaciones infinitas del prototipo (`CamadaCards.kt:177,318`) se reportan en este plan, pero las corrige su dueña. |
| `CatsSection.kt` (pestaña Gatos de producción) | La camada (zona funcional) | Solo se toca si la unidad de I/O lo exige **y** hay acuerdo explícito; si no, se deja anotada la deuda. |
| `docs/rework/**`, `BootScreen.kt`, tema, `BotanicalDecor.kt` | Rework botánico | Comparto estos archivos con su rediseño visual. La parte de rendimiento (lectura en dibujo, asignaciones, timing de arranque) se coordina antes de editar; la parte estética es suya. |
| `promo/**` | Video promocional | Sin solape. |
| `ui/screens/*`, `ui/components/*`, `data/*`, `MainActivity.kt` | Sin dueño declarado | Dentro de mi alcance. |

**Declaración de solape:** mis unidades U1 (arranque/boot), U2 (ciclo de vida de
la cinta) y U7 (decoración botánica) tocan archivos del rework. No deshago sus
commits: si el plan se aprueba, cada cambio irá en commits pequeños y en
coordinación, nunca reescribiendo su diseño visual.

---

## 2. Regla de oro y límites de medición

- **Medir antes de optimizar.** Ninguna de las propuestas de este plan se da por
  buena hasta que una medición en release confirme la mejora o al menos la no
  regresión.
- **La fluidez se mide en release**, no en debug (`docs/agent-lessons.md`,
  2026-12-21). El build debug añade checks y trabas que no existen en producción.
- **No hay dispositivo hoy:** `adb devices` devuelve una lista vacía; no hay
  emulador. Por tanto **no hay baseline de FPS/arranque re-medido en esta
  sesión**. Lo que sigue es: (a) histórico del proyecto en Z2464N, y (b)
  evidencia estática del código actual.
- **La máquina es compartida y tiene 7,5 GB de RAM.** En la auditoría no había
  daemons de Gradle (`jps -l` solo mostraba el propio `jps`) y había 5,8 GiB
  disponibles. Cualquier build de la fase de implementación se lanzará de uno en
  uno, con `JAVA_HOME` al JDK 21, y sin builds si hay otra sesión compilando.

---

## 3. Baseline y evidencia

### 3.1 Histórico del proyecto (medido en Z2464N, **no re-medido hoy**)

| Fecha | Dato | Fuente | Comentario |
|---|---|---|---|
| 2026-12-19 | Arranque en frío `am start -W` → **1162 ms** | `docs/STATUS.md:29` | Medido **antes** de la espera artificial de calentamiento actual. No representa el código de hoy. |
| 2026-12-20 | Arranque con R8 → **657 ms** | `docs/STATUS.md:28` | R8 opt-in, firmado con clave debug. Falta partida completa para activarlo por defecto. |
| 2026-12-20 | APK release 9,3 MB → **3,3 MB** con R8 | `docs/STATUS.md:28` | Muy por debajo del límite de 200 MB. |
| 2026-12-21 | 120 frames reales: **p50 7,6 ms · p95 16 ms · peor 56,8 ms** | `AGENT_CONTEXT.md` | Deslizando la cinta; los picos eran esperas de vsync, no composición. |
| 2026-12-21 | Release: gesto p50 **11,4 ms** con UI < 7 ms | `AGENT_CONTEXT.md` | En debug el mismo gesto mostraba trabas. |
| 2026-12-21 | **PSS del proceso 104–127 MB** | `AGENT_CONTEXT.md` | Equipo de gama media-alta; en gama baja el margen es menor. |

Estos números sirven de referencia, no de baseline: la pantalla de carga de 10 s
se añadió después del arranque de 1162 ms y el estado actual del árbol incluye
trabajo de otras sesiones.

### 3.2 Hallazgos estáticos de hoy (código en el workspace)

| ID | Hallazgo | Evidencia | Impacto esperado | Confianza |
|---|---|---|---|---|
| E1 | Espera fija de **10 s** en el arranque para calentar 5 secciones | `MainActivity.kt:161-167` | Arranque | Alta (cierto) |
| E2 | El calentamiento **compone y ejecuta efectos** de cada sección: abre Room, crea `SoundPool`, lista la biblioteca, carga puzzles | `MainActivity.kt:202-219`, `PlaySection.kt:153,117`, `TrainSection.kt:84,89-91`, `MainActivity.kt:464` | Arranque / I/O main | Alta |
| E3 | Prefetch de **±2 vecinos** = hasta 4 secciones completas extra retenidas | `IdleNeighborPrefetchStrategy.kt:21`, `MainActivity.kt:273-284,344-399` | Memoria / composición | Alta |
| E4 | El estado del boot es `remember`, no `rememberSaveable`/ViewModel; no hay `configChanges` en el manifest | `MainActivity.kt:112-123`, `AndroidManifest.xml` | Arranque repetido | Alta |
| E5 | **Room se abre en composición** (hilo principal) | `PlaySection.kt:153`, `CatsSection.kt:83`, `SettingsDialog.kt:89`, `LocalData.kt:20-29` | Hitch / ANR | Alta |
| E6 | **Disco en el hilo principal**: listar y guardar la biblioteca (con `fsync`), leer/escribir import/export | `MainActivity.kt:464`, `LibrarySection.kt:85,92,97,109`, `PlaySection.kt:203,269`, `AnalyzeSection.kt:484`, `GameLibrary.kt:33-57,92-116` | Hitch / ANR | Alta |
| E7 | Importación de PGN en el hilo principal: parseo SAN, `deriveUcis` (genera movimientos por ply) y evaluación de todas las posiciones | `AnalyzeSection.kt:141-185,205-213,552-559` | Hitch / ANR | Alta |
| E8 | El tablero redibuja todo el Canvas por frame durante animaciones: texto nativo con sombra por pieza y asignaciones (`mutableSetOf`, `mutableListOf`, `Path()`) dentro del dibujo | `ChessBoard.kt:294,304-362,366,472` | FPS del tablero | Alta |
| E9 | **Tres `SoundPool`** independientes cargan los 19 efectos | `MainActivity.kt:305`, `PlaySection.kt:117`, `TrainSection.kt:84`, `Sounds.kt:38-63` | Memoria / arranque | Alta |
| E10 | Los bitmaps de piezas se decodifican **por instancia** de tablero, sin caché compartida | `ChessBoard.kt:113-125` | Memoria / GC | Media |
| E11 | Listas **no perezosas** dentro de `verticalScroll`: tarjetas de biblioteca, 24 temas de Ajustes, 24 tarjetas del onboarding | `LibrarySection.kt:114-206`, `SettingsDialog.kt:170-189`, `OnboardingFlow.kt:259-267` | Scroll largo | Media-alta |
| E12 | En Análisis, marcadores de mate y error se recalculan en cada recomposición; el texto SAN de cada PV se recalcula al llegar cada `info` del motor | `AnalyzeSection.kt:400-404,371-373` | FPS de Análisis | Media |
| E13 | Decoración botánica con listas y `Path()` nuevos en cada dibujo; el marco crea un `Path` por frame de dibujo | `BotanicalDecor.kt:107-111,175,222,420,449,480` | FPS (tema botánico) | Media |
| E14 | `BootScreen` lee el valor animado durante la composición: toda la pantalla se recompone en cada frame del tween de 220 ms | `BootScreen.kt:70-77,165` | Arranque visual | Baja-media |
| E15 | Cada `PillSelector` crea su `LazyListState`, su efecto de auto-scroll y 3 animaciones por pastilla | `PillSelector.kt:49-79` | Micro-jank | Baja |
| E16 | `legalMoves` se regenera varias veces por interacción (tablero, selección, validación de estado, "jugada brillante") | `PlaySection.kt:472,481,485,928`; `TrainSection.kt:241`; `ChessBoard.kt:100-104` | FPS por toque | Media |
| E17 | `Mono` construye un `TextStyle` por defecto en cada llamada | `GlassSurface.kt:80-85` | Recomp. / GC | Baja |
| E18 | `PanoramaIndicator` escribe en un mapa de estado desde la fase de layout en cada posicionamiento | `PanoramaIndicator.kt:55-57` | Frames extra | Baja |
| E19 | Inicio lee `prefs.recentGame()` en cada recomposición y la lista de biblioteca se recuerda **sin clave** por instancia de página (queda obsoleta y se re-lee en cada instancia) | `HomeSection.kt:59`, `MainActivity.kt:464` | Recomp. / I/O repetido | Media |
| E20 | Animaciones infinitas en el prototipo de la camada | `ui/cats/render/CamadaCards.kt:177,318` | FPS / batería | Media (ajena) |
| E21 | Sin Baseline Profile ni `profileinstaller`; R8 opt-in; sin métricas del compilador de Compose | `app/build.gradle.kts`, `gradle/libs.versions.toml` | Arranque / infra | Alta |

### 3.3 Infraestructura de medición disponible

| Pieza | Estado |
|---|---|
| `dumpsys gfxinfo` / `am start -W` | Disponibles si hay dispositivo; no ahora. |
| Perfetto / FrameMetrics | Disponible por ADB; no ahora. |
| Macrobenchmark `androidx.benchmark` | **No configurado** (módulo nuevo + dependencia de test). |
| Métricas del compilador de Compose | **No configuradas** (se pueden activar por propiedad de Gradle en U0). |
| Baseline Profile | No existe `baseline-prof.txt` ni `profileinstaller`. |
| Tests JVM | 269 tests + 1 saltado (histórico en `AGENT_CONTEXT.md`); no miden UI. |

---

## 4. Hotspots ordenados por impacto esperado

| # | Hotspot | Qué lo causa | Por qué duele en gama baja |
|---|---|---|---|
| H1 | **Arranque fijo de ~10 s** | E1, E2, E4 | Espera percibida, no trabajo útil: al disponerse la composición del arranque solo quedan cachés de proceso (JIT, Room, prefs); el estado compuesto se pierde. Se repite en cada recreación. |
| H2 | **Exceso de secciones vivas** | E3, E9, E10 | Hasta 5 secciones completas a la vez, cada una con su tablero; 3 `SoundPool` duplicados; estado y efectos por instancia = memoria, GC y composición/medición invisible. |
| H3 | **I/O y cómputo en el hilo principal** | E5, E6, E7, E19 | Un frame de 16 ms no perdona un `fsync`, una apertura de SQLite o 120 plies de generación de movimientos. Es la causa típica de trabas puntuales y ANR. |
| H4 | **Coste por frame del tablero** | E8, E16 | Durante 220 ms de animación se redibujan 32 glifos con sombra y se asignan objetos por frame; en un SoC lento se cae frames justo cuando el usuario mira el tablero. |
| H5 | **Listas no perezosas** | E11 | El coste crece con los datos: 200 partidas = 200 tarjetas compuestas y medidas de golpe. |
| H6 | **Trabajo repetido en Análisis** | E12, E7 | El motor emite `info` muchas veces por segundo y cada emisión puede arrastrar trabajo que no cambia. |
| H7 | **Dibujo botánico con asignaciones** | E13 | Solo con el tema botánico, pero es el tema en rework y el usuario lo está probando. |
| H8 | **Micro-recomposiciones** | E14, E15, E17, E18 | Suman en pantallas con muchas pastillas y en el arranque animado. |
| H9 | **Memoria y GC** | E9, E10, E3 | En un móvil de 2-4 GB, el GC se cobra frames enteros. |
| H10 | **Infra de medición ausente** | E21 | Sin métricas ni Baseline Profile no se puede demostrar mejora ni evitar regresiones. |

---

## 5. Unidades de trabajo propuestas

Cada unidad es un commit en español (`feat|fix|perf|test|chore`) con build y tests
en verde. El orden propuesto es el de la tabla; U0 no cambia comportamiento.

### U0 · Medición e infraestructura (primero)
- **Objetivo:** poder demostrar cada cambio.
- **Propuesta:**
  - Activar métricas del compilador de Compose por propiedad de Gradle
    (`-Pmdv.compose.metrics=true`) sin dejar los reports en el árbol.
  - Script `tools/perf-capture.sh`: exige dispositivo, hace `force-stop`,
    arranque en frío ×5 (`am start -W`), `dumpsys gfxinfo reset` + escenario +
    `framestats` y guarda un CSV con p50/p95/p99/peor y frames perdidos.
  - Documento `docs/perf/MEASURE.md` con los escenarios reproducibles (swipe
    lento, swipe rápido, tablero con jugada, importar PGN, abrir Biblioteca con
    200 elementos).
  - Opcional y justificado: módulo `:benchmark` con `androidx.benchmark` y
    Macrobenchmark (dependencia oficial, solo test, sin red). Se decide después
    de ver si el script llega para comparar.
- **Riesgo:** bajo (no toca producción).
- **Aceptación:** cualquiera puede repetir una medición y obtener el mismo CSV.

### U1 · Arranque
- **Objetivo:** volver a un arranque percibido de ≤2 s sin recuperar el tirón del primer gesto.
- **Propuesta:**
  - Sustituir el bucle fijo 5×2 s por: carga real mínima + **un solo** warmup del
    módulo enfocado, con presupuesto adaptativo (p. ej. ≤250 ms o hasta el primer
    frame interactivo) y el resto después de que el usuario vea la UI.
  - Mover todo calentamiento pesado (Room, listas, puzzles, sonidos) fuera de la
    composición y fuera del arranque bloqueante: `Application`/IO + perezoso.
  - Mantener el boot visual solo como marca (600–800 ms) o mientras dure trabajo
    real; nunca 10 s.
  - Hacer el arranque **una vez por proceso**: estado en ViewModel/objeto de
    proceso o `rememberSaveable`, y declarar `configChanges`/manejar recreación
    para que rotar no repita la carga.
  - R8 por defecto tras una partida completa en dispositivo; añadir Baseline
    Profile + `androidx.profileinstaller` (dependencia oficial, pequeña, local;
    justificar tamaño y mantenimiento en el commit).
- **Archivos:** `MainActivity.kt`, `BootScreen.kt` (coordinar con rework),
  `app/build.gradle.kts`, manifest, `libs.versions.toml`.
- **Riesgo:** alto para la "sensación": quitar warmup puede devolver tirón en el
  primer swipe. Se mitiga con U2 y se valida con las mediciones de U0.
- **Aceptación:** arranque en frío ≤2 s en Z2464N; primer swipe sin frame >32 ms;
  ninguna regresión en los tests.

### U1b · Recreación
- **Incluida en U1:** rotar, cambiar de modo oscuro o volver del fondo no debe
  repetir el arranque ni reabrir la base de datos.

### U2 · Ciclo de vida de la cinta y secciones
- **Objetivo:** que el coste dependa de lo visible, no del anillo completo.
- **Propuesta:**
  - Bajar `keepRadius` a 1 (o 0) y medir el tradeoff "primer swipe vs memoria".
  - Separar la página en **cáscara ligera** (cabecera + fondo) y **contenido
    pesado**: tableros, motores, `SoundPool`, Room y efectos se activan solo
    cuando la página está enfocada/asentada, no en una prefetch.
  - Un único `MdvSounds` de proceso (no tres), un único repositorio de gatos y una
    caché compartida de bitmaps de piezas.
  - Subir el estado compartido de biblioteca a `AppRoot` (o repositorio con
    `StateFlow`) en vez de `library.list()` por instancia de página.
  - Revisar que los `LaunchedEffect` de una página no enfocada no corran reloj,
    bot, temporizadores ni animaciones.
- **Riesgo:** medio-alto (puede cambiar el primer frame al deslizar).
- **Aceptación:** p95 ≤16,7 ms y ningún frame >32 ms deslizando; PSS sin
  crecimiento tras 10 vueltas; mismas pantallas funcionales.

### U3 · Fuera del hilo principal
- **Objetivo:** eliminar el I/O y el cómputo pesado del main thread.
- **Propuesta:**
  - `GameLibrary` con API suspend/`Flow` y caché en memoria: listar, guardar,
    importar y exportar siempre en `Dispatchers.IO`. El guardado con `fsync` no
    puede vivir en `onDispose` del hilo principal.
  - Room: abrir e inicializar en IO una sola vez (`Application`/`LocalData`
    perezoso y thread-safe); los composables reciben el repositorio ya creado o
    lo piden con estado de carga.
  - Análisis: parseo PGN, `deriveUcis` y evaluación en `Dispatchers.Default`,
    con estado de progreso y resultados parciales; cancelable al cambiar de
    semilla.
  - Jugar: `positionsAfter`/`sansForMoves` fuera del main al continuar partida o
    iniciar desde FEN.
- **Riesgo:** medio (concurrencia y estados de carga; hay que evitar pantallas
  en blanco: ya existe boot, añadir progreso donde haga falta).
- **Aceptación:** ningún frame >32 ms al importar un PGN de 120 plies, abrir
  Biblioteca o guardar partida; sin ANR.

### U4 · Tablero
- **Objetivo:** que la animación de una pieza no redibuje todo el tablero con sombras de texto.
- **Propuesta:**
  - Cachear la capa estática del tablero (casillas, piezas, coordenadas) con
    `drawWithCache`/capa propia y animar solo la pieza en movimiento.
  - Sacar del dibujo las asignaciones (`mutableSetOf`, `mutableListOf`, `Path()`)
    y reutilizarlas o precalcularlas.
  - Pintura de piezas por color/estilo cacheada; medir si conviene pre-renderizar
    glifos a bitmap por tamaño.
  - Una sola generación de movimientos legales por posición, compartida entre
    tablero, estado de partida y selección.
- **Riesgo:** medio (regresión visual; requiere screenshots en dispositivo).
- **Aceptación:** animación de 220 ms con todos los frames <16,7 ms y UI <8 ms;
  mismo dibujo píxel a píxel salvo animación.

### U5 · Listas perezosas
- **Objetivo:** que la Biblioteca no componga todas las tarjetas.
- **Propuesta:** convertir el contenedor de Biblioteca en una sola `LazyColumn`
  (cabecera, pestañas y tarjetas como `items` con clave), respetando la lección de
  no anidar scroll vertical. Ajustes y onboarding pueden quedarse para después
  (se abren poco), pero se anotan.
- **Riesgo:** bajo-medio (estructura de pantalla).
- **Aceptación:** con 200 elementos, primer frame <200 ms y scroll p95 ≤16,7 ms.

### U6 · Análisis
- **Objetivo:** quitar trabajo repetido mientras el motor emite información.
- **Propuesta:**
  - `mateMarkers`/`errorMarkers` con `remember(positions, classification)`.
  - Texto SAN de las PVs en un estado derivado por línea, no en cada `info`.
  - Evaluación por lotes fuera del main (U3) con progreso.
- **Riesgo:** bajo.
- **Aceptación:** analizar una posición con MultiPV 3 no sube de 16,7 ms por frame.

### U7 · Decoración botánica (coordinar con Rework botánico)
- **Objetivo:** dibujar igual con menos asignaciones.
- **Propuesta:** `drawWithCache` para el marco (depende solo de tamaño/sección),
  listas de geometría precalculadas, `Path`s reutilizados y lectura del progreso
  en fase de dibujo (ya está el `derivedStateOf` de 24 pasos).
- **Riesgo:** bajo (mismo resultado visual, verificar capturas).
- **Aceptación:** swipe en tema botánico sin frame >16,7 ms.

### U8 · Micro-fluidez
- **Propuesta:** `BootScreen` con progreso leído en dibujo/`derivedStateOf`;
  `PillSelector` sin animaciones redundantes cuando no hay cambio; `Mono` con
  `TextStyle` recordado; `PanoramaIndicator` sin escrituras de estado en layout;
  `HomeSection` con `recentGame` derivado.
- **Riesgo:** bajo.
- **Aceptación:** microbench del escenario sin regresión y menos recomposiciones
  en las métricas del compilador.

---

## 6. Criterios de aceptación (FPS / jank)

Se validan **en release**, en dispositivo, con el CSV de U0. Objetivo para el
dispositivo de prueba a 60 Hz (presupuesto 16,7 ms); en pantallas de 90/120 Hz se
exige además no empeorar el p99.

| Escenario | Criterio |
|---|---|
| Arranque en frío (`am start -W`) | `TotalTime` ≤ 2,0 s (ideal ≤1,5 s) y app interactiva en ese tiempo. |
| Recreación (rotar / modo oscuro) | No repite carga completa; ≤300 ms de trabajo extra. |
| Swipe lento y rápido de la cinta | p95 ≤16,7 ms · p99 ≤32 ms · 0 frames >50 ms · UI thread p95 ≤8 ms. |
| Animación de jugada en tablero (220 ms) | Todos los frames ≤16,7 ms; UI <8 ms. |
| Bot pensando + auditoría en vivo | p95 ≤16,7 ms durante la búsqueda. |
| Importar PGN de 120 plies | Ningún frame >32 ms en main; progreso visible <100 ms; total fuera de main <500 ms en Default. |
| Abrir Biblioteca con 200 elementos | Sin disco en main; primer frame <200 ms; scroll p95 ≤16,7 ms. |
| Navegación 10 vueltas completas | PSS estable (sin crecimiento monótono); ≤150 MB en el equipo de prueba. |
| Funcional | Suite JVM completa en verde (último registro: 269 tests + 1 saltado); build debug/release en verde; sin ANR en el recorrido manual. |

**Definición de jank:** frame con tiempo de hilo de UI por encima del presupuesto
de refresco, o frame perdido (FrameCompleted − IntendedVsync > 1,5 × periodo).
El script de U0 lo calcula desde `framestats`.

---

## 7. Lo que no se puede medir sin dispositivo

- FPS reales, tiempos por frame, jank y latencia de entrada.
- Tiempo de arranque en frío y en caliente; primer frame dibujado.
- Memoria real (PSS/RSS), presión de GC y comportamiento en gama baja.
- Coste real de I/O (apertura de SQLite, `fsync` de la biblioteca, lectura de assets).
- Térmica y throttling sostenido.
- Suavidad percibida de animaciones y transiciones (incluido el modo de movimiento reducido).
- Capturas/QA visual (`uiautomator dump` con animaciones infinitas requiere modo estático).
- Generación y validación de un Baseline Profile.

Lo que **sí** se puede medir en esta máquina sin dispositivo: métricas del
compilador de Compose (tras U0), tamaño/método del APK, y tiempos de tests JVM de
funciones puras (no representan la UI).

---

## 8. Riesgos y decisiones abiertas

1. **Quitar el warmup de 10 s** es el cambio de mayor impacto y el de mayor riesgo
   de "sensación". ¿Se acepta un arranque de ≤2 s con posibilidad de un primer
   swipe algo más cargado, o se prefiere un warmup adaptativo corto? Recomiendo lo
   primero, medido, con U2 como red de seguridad.
2. **`keepRadius`:** 2 da primer swipe suave a cambio de 4 secciones vivas. En
   gama baja probablemente 1 sea mejor. Decidir con PSS + frames, no por intuición.
3. **R8 por defecto:** ya hay smoke test y arranque de 657 ms; falta una partida
   completa en dispositivo. Si se aprueba, es una victoria grande de arranque y tamaño.
4. **Baseline Profile + `profileinstaller`:** única dependencia nueva propuesta.
   Justificación: oficial de AndroidX, local, pequeña y con impacto directo en
   arranque. Alternativa: seguir sin ella y medir solo con R8.
5. **Coordinación:** U1/U2/U7 tocan archivos del rework; U2 toca territorio de la
   camada. Sin acuerdo, se implementa el resto y se dejan esas unidades como
   pendientes.
6. **Firma para medir en release:** usar APK release firmado con la clave de
   debug en el equipo de pruebas para conservar datos (ya documentado en la lección
   correspondiente).
7. **Assets sin uso** (`raw/mdv_boot_intro.mp4`, `drawable-nodpi/scan_grid.png`):
   limpieza menor de tamaño, fuera de este plan hasta confirmar que no se van a usar.

---

## 9. Próximo paso

Este plan termina la FASE 1. **No se ha editado código.** QA y el usuario lo
revisan y deciden:

- qué unidades se aprueban y en qué orden;
- si se autoriza U0/U3 (medición e I/O) aunque no haya dispositivo;
- cómo se coordina U1/U2/U7 con las sesiones del rework y de la camada.

Cuando se apruebe, la implementación empieza por U0 y U3 (sin cambios visibles),
y el arranque (U1) solo se toca con la red de seguridad de la medición.
