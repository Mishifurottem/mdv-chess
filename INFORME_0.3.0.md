# Informe técnico · MDV Chess 0.3.0-alpha

**Fecha:** 2026-12-15
**Proyecto:** MDV Chess Android (`mdv.chess.app`)
**Versión:** 0.3.0-alpha (versionCode 7), partiendo de 0.2.0-alpha
**Autores:** Mishifu
**Licencia:** Apache-2.0

---

## 1. Resumen ejecutivo

MDV Chess 0.3.0-alpha transforma la demo de interfaz en una estación de ajedrez local
con cinco áreas reales (Inicio, Jugar, Analizar, Entrenar, Biblioteca), un motor propio
mejorado con cancelación, una abstracción de motores con cliente UCI asíncrono,
motores locales (MDV Engine y Calvin MIT), un centro de análisis con PGN/FEN, gráfico de
evaluación y clasificación de jugadas, puzzles con validación de mate forzado,
estadísticas locales, biblioteca persistente y laboratorio de posiciones.

**Estado de verificación:** el APK compila (`BUILD SUCCESSFUL`), pasan 19 pruebas JUnit
y 31 comprobaciones del núcleo de ajedrez (incluido perft exacto). Además se instaló y
probó en un dispositivo físico (Android 15) por ADB: navegación de las 5 secciones, partida
contra el bot con reloj, inversión del tablero, puzzle resuelto con estadísticas,
análisis MultiPV y promoción. Las pruebas en dispositivo encontraron y corrigieron dos
bugs reales (ventana alfa-beta en MultiPV y comparación de la pieza de promoción).

---

## 2. Auditoría inicial

Problemas encontrados y priorizados al inicio:

| Gravedad | Hallazgo | Acción |
|---|---|---|
| Alta | Sin código fuente del núcleo en el proyecto (solo JAR); el PGN del núcleo descompilado fallaba con NPE | Parser PGN propio en Kotlin; núcleo empaquetado como JAR documentado |
| Alta | `BotEngine` mínimo (negamax sin quiescencia/TT) | Nuevo `MdvSearch` con TT, quiescencia, PV y ordenamiento; bot legado conservado |
| Alta | No existía abstracción de motor ni cliente UCI propio | `ChessEngine`, `UciEngineClient`, `UciChessEngine`, `EngineManager` |
| Alta | Posibles búsquedas simultáneas sobre la misma instancia | `EngineManager.search` serializa con `Mutex` |
| Media | No había inversión de tablero en Jugar/Entrenar | Botón `⇅` en ambas pantallas |
| Media | Orientación del tablero invertida (fila de rango) | Corregida en `ChessBoard` |
| Media | Estado "pensando" podía quedar colgado al cancelar | `try/finally` en la búsqueda del bot |
| Media | Solo 3 secciones y sin navegación de producto | 5 secciones + ajustes en diálogo |
| Baja | Toolchain externa incompatible (AGP 9.5/Kotlin 2.4) con el SDK local | Se fijó Gradle 8.11.1 + AGP 8.7.3 + Kotlin 2.0.21 |

---

## 3. Arquitectura

```
mdv.chess.app
├── engine
│   ├── ChessEngine          contrato: initialize/configure/setPosition/analyze/stop/reset/shutdown
│   ├── LocalSearchEngine    motores en proceso, búsqueda cancelable en Dispatchers.Default
│   ├── MdvEngine            Motor propio (MdvSearch)
│   ├── LegacyBotEngine      bot básico conservado como "Experimental"
│   ├── MdvSearch            alfa-beta + TT + quiescencia + PV + PST
│   ├── UciProtocol          parser/formateador puro y testeable
│   ├── UciEngineClient      proceso externo, lectura en IO, comandos serializados, stop al cancelar
│   ├── UciChessEngine       base UCI (usada por Calvin en ART)
│   └── EngineManager        instancia única, selección, ciclo de vida y candado de búsqueda
├── data
│   ├── AppPrefs             preferencias y última partida
│   ├── GameLibrary          PGN/FEN persistidos en filesDir/library (formato MDVLIB 1)
│   ├── StatsStore           partidas, victorias, derrotas, tablas, puzzles, racha
│   └── PuzzleLibrary        puzzles offline por categoría
└── ui
    ├── chess                modelos, estado, SAN/PGN, MateSolver, bot legado
    ├── components           ChessBoard, Panel, PillSelector, EvalGraph, comunes
    ├── screens              Inicio, Jugar, Analizar, Entrenar, Biblioteca, Ajustes
    └── theme                paleta táctil, tipografía Inter/JetBrains Mono, tema M3
```

El núcleo `mdv.chess.core` (reglas, FEN, PGN, reloj, sesión) vive en
`app/libs/mdv-chess-core.jar`, recuperado de la APK original y verificado. Se neutralizó
su metadata Kotlin para poder compilarlo con Kotlin 2.0.21 (la metadata original era 2.5).

---

## 4. Funcionalidades implementadas

### 4.1 Navegación
- Pager horizontal con cinco secciones deslizables y pastillas de selección.
- Ajustes como diálogo a pantalla casi completa desde el engranaje.
- Navegación cruzada: Inicio→Jugar/Analizar/Entrenar, Biblioteca→Analizar/Jugar,
  Laboratorio→Analizar/Jugar.

### 4.2 Jugar
- Contra el bot o dos jugadores locales.
- Elección de color (blancas/negras/aleatorio) y dificultad (Fácil/Medio/Difícil).
- Relojes: sin reloj, 3+2, 5+3 y 10+0 con incremento y bandera.
- Deshacer, invertir tablero, rendirse y tablas.
- Promoción con diálogo (Dama/Torre/Alfil/Caballo).
- Detección de mate, ahogado, 50 movimientos, material insuficiente y repetición.
- Guardado automático de la partida en curso y PGN final en la biblioteca.
- Estadísticas de resultado contra el bot.

### 4.3 Analizar
- Importar PGN (diálogo o biblioteca) y FEN.
- Navegación por jugadas (inicio, anterior, siguiente, final) y lista de jugadas.
- Análisis bajo demanda con el motor seleccionado: evaluación, mate, profundidad,
  nodos, nodos/s, tiempo, MultiPV y variantes en SAN.
- Gráfico de evaluación navegable con marcadores de mate y errores.
- Clasificación de jugadas: Excelente/Buena/Imprecisión/Error/Error grave con umbrales
  documentados y sensibilidad ajustable (Estricta/Normal/Suave).
- Copiar FEN y guardar el análisis en la biblioteca (conserva el PGN original).

### 4.4 Entrenar
- Categorías: Mate en 1, Mate en 2, Mate en 3, Tácticas y Finales.
- Validación por **mate forzado** (`MateSolver`), no solo por la solución.
- Pista, reinicio, siguiente, colección por categoría.
- Racha actual, resueltos, precisión y mejor racha.

### 4.5 Biblioteca
- Partidas PGN y posiciones FEN con favoritos.
- Importar desde archivo (`OpenDocument`) o texto pegado.
- Exportar (`CreateDocument`) y compartir (`ACTION_SEND`).
- Abrir en el analizador.
- Laboratorio de posiciones: colocar/borrar piezas, color a mover, enroques, al paso,
  contador de 50 movimientos, FEN en vivo, validación (reyes, peones, jaques
  ilegales), copiar FEN, analizar, jugar y guardar.

### 4.6 Ajustes
- Tema (sistema/claro/oscuro), conjunto de piezas, tema del tablero.
- Coordenadas, flecha del último movimiento, vibración.
- Selección de motor (MDV Engine, Calvin, Experimental).
- Reiniciar estadísticas y borrar partida reciente.
- Acerca de con créditos y licencias.

---

## 5. Motor

### 5.1 MDV Engine (`MdvSearch`)
- Negamax alfa-beta con profundización iterativa.
- Tabla de transposición con flags exacta/límite inferior/superior.
- Quiescencia con evasiones si hay jaque y ordenamiento de capturas.
- Ordenamiento MVV-LVA, promociones, killers e historial.
- Tabla de PV triangular y conversión a centipeones/mate.
- Evaluación material + tablas de posición (peón, caballo, alfil, torre, dama, rey),
  par de alfiles.
- Cancelación por tiempo o por el llamador, comprobada cada 512 nodos.
- MultiPV en raíz (ventana completa cuando se piden varias líneas).
- Los niveles de dificultad limitan profundidad y tiempo; **no se atribuye Elo**.

### 5.2 UCI
- Cliente asíncrono sobre proceso externo, lectura en hilo IO, comandos serializados.
- Handshake `uci/uciok`, `isready/readyok`, `setoption`, `ucinewgame`, `position`, `go`,
  `stop` y `quit`.
- `go` como Flow: emite `info` (cp/mate, profundidad, nodos, nps, tiempo, MultiPV, PV)
  y termina en `bestmove`.
- Al cancelar la recolección se envía `stop` en contexto `NonCancellable`.
- Nunca se ejecutan dos búsquedas a la vez (`EngineManager` con `Mutex`).

### 5.3 Stockfish
- Se evaluó Stockfish 19 (binario oficial ARM64). Desde el data dir la app no puede
  ejecutarlo (SELinux `execute_no_trans`); empaquetarlo como librería nativa funcionaba
  pero sumaba 97 MB y obligaba a GPL-3.0.
- **Decisión final del autor: se retiró Stockfish por completo.** La app vuelve a
  Apache-2.0 y el motor fuerte incluido es Calvin (MIT). El APK baja de ~95 MB a
  ~15-18 MB. Stockfish no se distribuye.

### 5.4 Calvin (incluido)
- Calvin 6.1.1 (MIT, Java, NNUE) se ejecuta en ART mediante `app_process` (binario del
  sistema) con el dex y la red en `filesDir`, marcados de solo lectura.
- Para Android se modificaron 3 clases con Vector API (Accumulator, Crelu, Screlu) a
  bucles escalares, se redujo el Hash por defecto (16 MB, tope 32 MB) y se agregó la
  ruta externa de la red `CALVIN_NNUE`.
- Verificado en el teléfono: análisis a **profundidad 15**, 110.592 nodos, ~51 kN/s,
  +0.23 y variantes SAN; también juega como bot (`1. e4 e5`).
- El dex y la red viajan en `assets/calvin` (~12,5 MB); el APK resultante pesa ~15-18 MB.

---

## 6. Interfaz

- Paleta de la directiva: `#080D12` fondo, `#101820` superficie, `#17232C` elevada,
  `#56F0A5` verde, `#45C8E8` cian, `#E6EDF3` texto, `#82919E` secundario,
  `#FF657A` error, `#F5C66B` advertencia.
- Inter para texto y JetBrains Mono para datos (fuentes variables OFL en `res/font`).
- Fondo táctico con retícula sutil y resplandores contenidos; paneles planos con borde
  fino; sin neón excesivo.
- Microinteracciones: animaciones de pastillas de 180 ms, transiciones del pager,
  estados de carga, vacíos y mensajes de error.
- Tablero adaptable, coordenadas, último movimiento, destinos legales, jaque,
  flecha opcional, dos conjuntos de piezas y seis temas.
- Identidad de imagen: la foto provista por el creador se usa como icono adaptativo
  (capa de fondo) y en la cabecera/Acerca de. El glifo de alfil anterior queda como
  capa `monochrome` para iconos temáticos (Android 13+).

### 6.1 Rendimiento y animaciones (medidos en dispositivo físico con `dumpsys gfxinfo`)

Deslizando entre secciones (3 idas y vueltas):

| Build | Frames con jank | p50 | p90 |
|---|---|---|---|
| Debug antes de optimizar | 95,4 % | 46 ms | 150 ms |
| Release optimizado | **9,0 %** | **10 ms** | **21 ms** |

El APK debug de Compose es mucho más lento que el release; las cifras representativas
son las de release (artefacto `MDV-Chess-0.3.0-alpha-release.apk`).

Optimizaciones aplicadas:
- **Tablero**: de cientos de nodos (64 textos + cajas anidadas) a un único `Canvas`
  con texto nativo; el cálculo de jaque se memoriza por posición.
- **Reloj**: la lectura del estado se hace dentro de `ClockTile`, así el tick solo
  recompone la pastilla, y el intervalo pasó a 200 ms.
- **MateSolver** fuera del hilo principal, con estado “Verificando mate forzado…”.
- **SAN de variantes** cacheado; lista de biblioteca memorizada por página asentada.
- **Pager** sin precomposición extra; transición de página por `graphicsLayer`
  (sin recomposición).
- **Animaciones**: pieza del tablero 160 ms, pastillas 180 ms, transición de página.

---

## 7. Persistencia

- `SharedPreferences`: ajustes, estadísticas y última partida.
- `filesDir/library/*.mdvlib`: partidas y posiciones con cabecera explícita y longitud
  de contenido (no se pierde información al leer/escribir).
- **Decisión sobre Room:** no se migró. El almacenamiento actual es estable, offline y
  sin dependencias nuevas; Room añadiría KSP y peso sin una necesidad de consultas
  complejas todavía. Se revisará cuando crezcan estudios/repertorios. Queda documentado.

---

## 8. Pruebas ejecutadas

| Prueba | Resultado |
|---|---|
| `./gradlew :app:assembleDebug` | **BUILD SUCCESSFUL** → `MDV-Chess-0.3.0-alpha-debug.apk` |
| `./gradlew :app:testDebugUnitTest` | **18/18 pruebas JUnit OK** |
| `sh tools/core-check.sh` | **31/31 comprobaciones OK** |
| Instalación y prueba en dispositivo físico (Android 15, `adb install -r`) | **OK** (ver 8.1) |

Cobertura de las pruebas JUnit:
- `MdvSearchTest`: evaluación inicial, mate en 1, mate forzado en 2, cancelación,
  jugada legal a profundidad 2.
- `UciProtocolTest`: info cp, info mate, `info string`, bestmove con ponder,
  bestmove none, formato de `go`.
- `UciEngineClientTest`: cliente UCI real contra un motor falso en shell (handshake,
  ready, posición, búsqueda y bestmove).
- `PgnToolsTest`: PGN ida y vuelta, PGN desde FEN con negras, PV UCI→SAN.
- `MateSolverTest`: mate en 1/2 forzado y posición inicial sin mate.

Cobertura del núcleo (`CoreTest`):
- Perft: inicio d2/d3/d4 (400/8902/197281) y Kiwipete d1/d2/d3 (48/2039/97862).
- Mate del loco, material insuficiente/suficiente.
- SAN e4/e5/Nf3, clave de repetición.
- Enroque corto y largo (rey y torre en destino), captura al paso, promoción a dama.
- Ahogado vs mate, repetición triple, FEN ida y vuelta, SAN ida y vuelta.

Evidencia adicional de desarrollo (sesión previa): 3.954 posiciones de partidas
aleatorias comparadas con python-chess, 0 discrepancias.

### 8.1 Prueba en dispositivo físico (Android 15)

- Instalación `Success` y arranque sin crashes (`logcat` sin FATAL).
- Icono: reinstalación conservando datos (`cmd package uninstall -k` + install) para
  refrescar la caché del launcher ZTE; la imagen nueva es el icono adaptativo.
- Inicio: cinco secciones, métricas y estado del motor.
- Jugar: partida contra el bot con reloj 3+2; respuesta del bot (`Nc6`), incremento de
  reloj, inversión del tablero (rangos y columnas correctos) y deshacer.
- Entrenar: "Mate del loco" resuelto → “¡Resuelto! Mate en 1”, racha 1, precisión 100 %.
- Analizar: MultiPV 3 a profundidad 5, 151.552 nodos, 68 kN/s, 2.204 ms,
  evaluación +0.40 y tres variantes en SAN.
- Promoción: posición sembrada (peón a7) → diálogo → Dama → `1. a8=Q+ Kf7`.
- Copiar FEN: verificado pegando el portapapeles en el diálogo FEN
  (`rnbqkbnr/... w KQkq - 0 1`).
- Copiar PGN: botón presente y habilitado con jugadas; el contenido se cubre con la
  prueba unitaria de `buildPgn` (el pegado repetido fue difícil de automatizar por
  tiempos de navegación, no por fallo de la app).
- Calvin integrado: análisis MultiPV en la app (prof. 15, 110.592 nodos, 51 kN/s,
  2.157 ms) y respuesta como bot en partida.
- Stockfish 19 ARM64: UCI correcto desde `adb shell`; se retiró del proyecto por
  tamaño y licencia (decisión del autor).

---

## 9. Errores corregidos

1. Orientación del tablero invertida (rango mostrado al revés).
2. Falta de inversión manual del tablero en Jugar y Entrenar.
3. `PgnKt.parsePgn` del núcleo fallaba con NPE → parser PGN propio.
4. Riesgo de búsquedas simultáneas sobre el mismo motor → candado global.
5. Estado "pensando" colgado al cancelar la búsqueda del bot → `finally`.
6. Rendición con resultado incorrecto según el color → se usa el lado que mueve.
7. Metadata Kotlin 2.5 incompatible con Kotlin 2.0.21 → JAR del núcleo neutralizado.
8. Toolchain AGP/Kotlin/Gradle incompatible con el SDK local → versiones compatibles.
9. (Sesión previa, verificados) `break` perdidos en movimientos deslizantes y en
   `isAttacked`, topes de archivo de peones negros, getters duplicados, `Position.parse`
   y `repetitionKey` reimplementados.
10. **MultiPV en raíz** pasaba una ventana alfa-beta invertida al hijo → evaluación
    disparatada (`#-484999`). Detectado en el teléfono, corregido y cubierto por
    `MdvSearchTest.multipv devuelve lineas con puntajes acotados`.
11. **Promoción**: la UI comparaba `'q'` pero el núcleo devuelve `'Q'` → la pieza elegida
    no se aplicaba. Corregido con comparación sin distinguir mayúsculas y respaldo a la
    primera candidata; cubierto por `PromotionLookupTest`.
12. Tras abrir el diálogo de promoción, la casilla de origen quedaba seleccionada;
    ahora se limpia. Se agregaron botones **Copiar PGN** y **Copiar FEN** junto a la
    lista de jugadas.
13. Calvin en ART: heap insuficiente por la tabla de transposición (corregido con Hash
    por defecto 16 MB), dex escribible rechazado (se marca 0444) y Vector API ausente
    (implementación escalar).
14. Háptica: faltaba el permiso `VIBRATE` y se usaban tipos poco soportados; ahora usa
    `CLOCK_TICK`/`CONFIRM`/`REJECT` y respeta el ajuste del sistema. Verificado en el
    dispositivo con el historial de `vibrator_manager`.

---

## 10. Limitaciones y problemas pendientes

- **Calvin** usa NNUE escalar (sin SIMD): ~51 kN/s en el teléfono, suficiente para
  análisis, pero más lento que en escritorio.
- **Observación sin reproducir**: en una prueba manual la partida contra el bot avanzó
  por ambos bandos; las pruebas controladas posteriores (con y sin reloj) no la
  reprodujeron y no hubo excepción en `logcat`. Queda en observación.
- Copia de PGN al portapapeles: botón y generación cubiertos por pruebas; no se
  completó la verificación de pegado en el teléfono.
- Sonidos por evento, animaciones configurables, arrastre de piezas y casillas de
  análisis en el tablero: pendientes.
- Árbol de variantes PGN en la UI y editor de variantes: pendiente (el importador usa
  la línea principal y descarta comentarios/variantes).
- Estudios, repertorios, ECO y estadísticas por apertura: pendiente.
- Estadísticas avanzadas (colores, aperturas, precisión estimada): solo contadores
  básicos.
- El reloj no se restaura al "Continuar" y deshacer no devuelve tiempo al reloj.
- La clasificación usa evaluación estática (umbrales documentados y ajustables), no
  análisis completo a gran profundidad.
- El gráfico de evaluación usa evaluación estática; el análisis del motor es bajo
  demanda.
- Laboratorio: el al paso no se cruza con la existencia de peón; los enroques no se
  validan contra la posición de rey/torre.
- `MultiPV` del motor local usa ventana completa en raíz (más lento que PV único).
- No hay Room; decisión documentada arriba.

---

## 11. Dependencias y licencias

Detalle completo en `THIRD_PARTY_NOTICES.md`.

| Nombre | Versión | Titular | Licencia | Ubicación |
|---|---|---|---|---|
| Inter | variable | Rasmus Andersson | OFL-1.1 | `res/font/inter.ttf` |
| JetBrains Mono | variable | JetBrains | OFL-1.1 | `res/font/jetbrains_mono.ttf` |
| AndroidX Compose/Activity/AppCompat | BOM 2024.12.01, activity 1.9.3, appcompat 1.7.0 | Google/AOSP | Apache-2.0 | Gradle |
| Kotlin stdlib | 2.0.21 | JetBrains | Apache-2.0 | Gradle |
| JUnit | 4.13.2 | JUnit Team | EPL-1.0 | Solo pruebas |
| Calvin (motor + red NNUE) | 6.1.1 | Dan Kelsey | MIT | Incluido en `assets/calvin`, modificado para Android |

Sin dependencias de licencia desconocida. Stockfish no se distribuye.

---

## 12. Próximas tareas

1. Probar 0.3.0-alpha en el teléfono por ADB (instalar, orientación, inversión,
   promoción, relojes, puzzles, importar/exportar, laboratorio). Hecho en su mayoría.
2. Optimizar aún más la fluidez del pager y del tablero.
3. Añadir sonidos por evento y animaciones configurables.
4. Árbol de variantes PGN y estudio de aperturas con ECO offline.
5. Estadísticas por apertura/color/precisión y migración a Room si crece la consulta.
6. Persistir relojes en "Continuar" y deshacer con tiempo.
7. Validaciones adicionales del laboratorio y más paquetes de puzzles.

---

## 13. Entrega

| Artefacto | Ruta |
|---|---|
| APK 0.3.0-alpha (debug) | `dist/MDV-Chess-0.3.0-alpha-debug.apk` |
| APK 0.3.0-alpha (release firmado, recomendado) | `dist/MDV-Chess-0.3.0-alpha-release.apk` |
| APK de build | `app/build/outputs/apk/debug/app-debug.apk` |
| Código fuente | `app/src/main`, `app/src/test`, `tools/` |
| Informe | `INFORME_0.3.0.md` |
| README | `README.md` |
| Licencias | `LICENSE`, `THIRD_PARTY_NOTICES.md` |

El APK compila correctamente (`BUILD SUCCESSFUL`) y los flujos principales quedaron
verificados en dispositivo físico. Algunos flujos secundarios siguen pendientes de
prueba.

## 14. Historial de versiones

- **0.3.0-alpha** (este informe): estación completa local, 5 secciones, motor propio
  mejorado, UCI con Calvin (MIT), análisis, entrenamiento, biblioteca y laboratorio.
- **0.2.0-alpha**: interfaz liquid glass inicial de 3 secciones, núcleo recuperado y
  verificado, cliente de bot básico.
- **0.1.0-demo**: APK original del proyecto (documento `MDV_CHESS_COMPLETO.md`).
