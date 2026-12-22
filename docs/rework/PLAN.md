# PLAN DE REWORK · MDV Chess / MDVchess

**Estado:** PROPUESTO · fase de auditoría y planificación (sin cambios de código).
**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4` · **Entrada:** [`ORDEN_MAESTRA.md`](ORDEN_MAESTRA.md).
**Regla de esta fase:** solo se escriben documentos en `docs/rework/`; no se toca código hasta que el plan pase el gate G1.

---

## 0. Resumen ejecutivo

El repo ya tiene una base sólida: una app Android local (sin `INTERNET`), un carrusel
propio de 5 módulos, un sistema de 23 temas + personalizado, un tablero Canvas con animaciones de
jugada, decoración botánica procedural y un núcleo felino de datos (11 gatos + jefe
secreto) integrado en la partida. También existe un prototipo aislado de “La camada”
con retratos vectoriales y animaciones por capas, desarrollado en paralelo por otra
sesión.

Lo que falta respecto a la orden maestra no es “empezar de cero”, sino **unificar**:
hoy la botánica es *un tema entre 23* y una decoración de fondo, no el lenguaje de la
app; no hay un modo botánico oscuro; hay 126 colores literales repartidos en 11
archivos de UI; las animaciones de producción son escasas; y los gatos de producción
siguen dibujados como rectángulos mientras el prototipo vive fuera de la navegación.

Este plan recorta la orden en 9 fases con gates verificables, declara qué NO se hará
(3D, vídeos, dependencias nuevas) y qué decisiones del usuario bloquean el arranque.

---

## 1. Coordinación, límites y condiciones reales

| Tema | Estado | Regla para este trabajo |
|---|---|---|
| `ui/cats/**` | Otra sesión activa en “La camada” | No se edita sin coordinación. La fase de gatos (F6) depende de su cierre o de un acuerdo explícito. |
| `promo/` | Otra sesión activa en material promocional | Fuera de alcance. No se toca. |
| Vídeo de referencia | **No está en el workspace** | Bloqueante para la dirección artística. Se pide al usuario (Q1). |
| Dispositivo ADB | **Ninguno conectado ahora** (`adb devices` vacío) | La validación visual, capturas y tests instrumentados no pueden hacerse en esta fase ni en F8 hasta que haya dispositivo. |
| RAM de la máquina | 7,5 GB totales, ~180 MB libres + ~1,1 GB de caché en el momento de la auditoría | Gradle de una tarea en vez, sin daemons en paralelo (`AGENTS.md`, lecciones 2026-12-20/21). |
| `JAVA_HOME` | Vacío en esta shell; existe `~/.jdks/jdk-21.0.13.1+2` | Exportar JDK 21 antes de cualquier `./gradlew`. |
| Datos sensibles | Seriales, rutas personales, credenciales | Enmascarados en documentos y capturas; nunca se registran. |

**Consecuencia:** este plan es entregable y revisable sin dispositivo ni vídeo, pero
**no puede aprobar arte ni cerrar QA visual** hasta resolver Q1 y Q7.

---

## 2. Auditoría del estado actual

> Fuente: código real del repo a fecha 2026-12-21. Nada de esta sección asume
> funcionalidades que no estén en archivos del workspace.

### 2.1 Arquitectura real

- Un solo módulo Gradle `:app`; Kotlin 2.0.21, AGP 8.7.3, Compose BOM 2024.12.01,
  `minSdk 26`, `compileSdk`/`targetSdk 36`, Room 2.7.1, KSP2, single Activity
  (`MainActivity`).
- Núcleo de reglas en `app/libs/mdv-chess-core.jar` (sin fuente).
- UI en `mdv.chess.app.ui`: 5 pantallas de módulo, componentes compartidos, tema,
  gatos y ajedrez auxiliar.
- Persistencia: `SharedPreferences` (`AppPrefs`, `StatsStore`) + biblioteca de
  archivos (`GameLibrary`) + Room para personajes y respaldo.
- Sin permission `INTERNET`; `allowBackup=false`; sin telemetría. La orden maestra
  mantiene la app local y este plan no introduce red ni servicios.

### 2.2 Navegación e información

- **Navegación real:** `MainActivity` → `AppRoot` → un `LazyRow` infinito (50 000
  páginas virtuales mapeadas con `floorMod`) con 5 módulos: `Inicio`, `Jugar`,
  `Analizar`, `Entrenar`, `Biblioteca`. Abajo, `PanoramaIndicator` (puntos +
  etiqueta). Arriba, cabecera `MDVchess / Osis / versión / icono / ajustes`.
- **Ajustes** es un diálogo a pantalla casi completa, no una sección.
- **Onboarding** es un overlay de 4 pasos (`OnboardingFlow`).
- **Arranque:** `BootScreen` + precomposición de las 5 secciones durante ~2 s cada
  una (≈10 s de calentamiento intencional antes de entrar).
- **Partículas/Puzzles/Perfil/Estadísticas/Sistema de personajes** no existen como
  secciones propias: los puzzles viven en `Entrenar`, los gatos y el laboratorio en
  `Biblioteca`, y las estadísticas son tiles en `Inicio` y en `Gatos`. La orden
  maestra los nombra como secciones → decisión de IA pendiente (Q6).

### 2.3 Inventario de pantallas

| Pantalla / pieza | Archivo | Líneas | Estado | Notas |
|---|---|---:|---|---|
| Inicio | `ui/screens/HomeSection.kt` | 186 | IMPLEMENTED | Cabecera, accesos rápidos, continuar partida, 4 métricas, motor, biblioteca reciente. |
| Jugar | `ui/screens/PlaySection.kt` | 1020 | IMPLEMENTED | Setup, partida vs bot/2 jugadores, reloj, inmersivo, herramientas, rendición/tablas, promoción. |
| Analizar | `ui/screens/AnalyzeSection.kt` | 559 | IMPLEMENTED | Importar PGN/FEN, tablero, navegación, motor MultiPV, gráfico de evaluación, jugadas, guardar. |
| Entrenar | `ui/screens/TrainSection.kt` | 526 | IMPLEMENTED | Puzzles offline, recomendación, pista, validación de mate, promoción, métricas. |
| Biblioteca | `ui/screens/LibrarySection.kt` | 444 | IMPLEMENTED | Pestañas Partidas/Posiciones/Gatos/(Laboratorio oculto), importar/pegar/exportar/compartir/borrar. |
| Gatos (producción) | `ui/screens/CatsSection.kt` | 369 | IMPLEMENTED | Roster en tarjetas con retrato de rectángulos, llegada, ánimo persistido, puntos ciegos. |
| Ajustes | `ui/screens/SettingsDialog.kt` | 451 | IMPLEMENTED | 23 temas + personalizado, piezas, tableros, toggles, motor, bienvenida, respaldo, acerca de. |
| Onboarding | `ui/screens/OnboardingFlow.kt` | 596 | IMPLEMENTED | Bienvenida, tema, tour anclado a pestañas/ajustes, cierre. Paleta monocroma propia, independiente del tema elegido. |
| Arranque | `ui/screens/BootScreen.kt` | 278 | IMPLEMENTED | Jardín botánico fijo, semilla, progreso, error y reintento. |
| Camada (prototipo) | `ui/cats/render/CamadaPrototypeScreen.kt` + `CamadaCards.kt` + `CatPortrait.kt` | 372 + 538 + 426 | IMPLEMENTED (aislado) | Otra sesión. Fuera de la navegación de producción. |

### 2.4 Componentes y lenguaje visual actual

| Componente | Archivo | Uso |
|---|---|---|
| `Panel` | `ui/components/GlassSurface.kt` | Tarjeta base: superficie plana + borde + padding. |
| `GlassSurface` | idem | Compatibilidad; mismo panel. |
| `TacticalBackdrop` / `LiquidBackdrop` | idem | Fondo con retícula, resplandores y viñeta. |
| `Mono` | idem | Texto monoespaciado para datos. |
| `SectionHeader`, `MetricTile`, `KeyValueRow`, `EmptyState`, `TagChip` | `ui/components/Common.kt` | Cabeceras, métricas, estados vacíos, etiquetas. |
| `PillSelector` | `ui/components/PillSelector.kt` | Selector horizontal animado (color + escala). |
| `PanoramaIndicator` | `ui/components/PanoramaIndicator.kt` | Navegación por puntos. |
| `ChessBoard` | `ui/components/ChessBoard.kt` | Tablero 8×8 en un Canvas, animaciones de jugada/selección/destinos/jaque. |
| `EvalGraph` | `ui/components/EvalGraph.kt` | Gráfico de evaluación táctil. |
| `BotanicalPageDecor`, `BotanicalPageFrame` | `ui/components/BotanicalDecor.kt` | Plantas procedimentales por página y marco vegetal. |
| `BoundedFlingBehavior`, `IdleNeighborPrefetchStrategy` | `ui/components/` | Rendimiento del carrusel. |

**Diagnóstico:** hay un buen esqueleto de design system (`Panel` + tipografía + pills),
pero el lenguaje sigue siendo el de Material 3 por defecto: botones `OutlinedButton`/
`TextButton`, glifos emoji (`⚙ 🔧 ⛶ 🏳 ⇅ ½ ◇ ★`), tarjetas rectangulares repetidas y
radios uniformes. No hay primitivas propias para botón, toggle, diálogo, lista, badge,
progreso ni estado de carga. La orden maestra pide evitar justamente eso.

### 2.5 Sistema de temas

- **23 presets + `CUSTOM_HUD`** (24 entradas) en `ui/theme/GlobalTheme.kt`: terminal, ámbar,
  fósforo, papel, crimson, cobalto, grafito, arena, gótico, pastel, jumpstyle, JDK,
  eDEX, clásico, gamer RGB, 3 monocromos + contraste, claro clásico, **BOTANICAL**,
  oscuro clásico, gótico clásico y personalizado.
- **5 presets claros**: `PURE_PAPER`, `KUTE_PASTEL`, `MONO_WHITE`, `LIGHT_CLASSIC`,
  `BOTANICAL`. El resto son oscuros (o `CUSTOM_HUD`, que puede ser claro por
  `themeMode`). **No existe un modo botánico oscuro.**
- `BOTANICAL` es solo claro (`GlobalTheme.kt:141`) y además es el único tema que activa
  la decoración botánica de `BotanicalDecor.kt` y la enredadera del tablero.
- Persistencia: `AppPrefs.globalThemeKey` (`global_theme`) + `themeMode`
  (`theme_mode`, 0=sistema, 1=claro, 2=oscuro, 3=gótico). **Persistencia ya resuelta.**
- `MdvTheme` convierte `GlobalThemeSpec` en `MaterialTheme` (color, formas, tipografía).
  La sobrecarga `MdvTheme(darkTheme, gothic)` siempre elige `CUSTOM_HUD` (las dos ramas
  del `when` son iguales, `Theme.kt:236-239`): redundancia inofensiva pero confusa.
- **Colores fuera de tokens:** 126 literales `Color(0x…)` en 11 archivos de UI
  (`CatPortrait`, `ChessModels`, `ChessBoard`, `AnalyzeSection`, `BootScreen`,
  `CatsSection`, `LibrarySection`, `OnboardingFlow`, `Color`, `GlobalTheme`, `Theme`).
  La regla “sin colores arbitrarios por componente” **no se cumple hoy**.
- **Pantallas con paleta propia e independiente del tema:** `BootScreen` (papel cálido
  fijo) y `OnboardingFlow` (3 variantes monocromas). Es deliberado en el arranque,
  pero rompe la coherencia pedida.
- **Cromo del sistema desacoplado del tema:** `res/values/themes.xml` hereda de
  `android:Theme.Material.Light.NoActionBar`, fija `windowLightStatusBar=true` y un
  `windowBackground` claro (`#F4F1EC`) para cualquier tema. En un tema oscuro eso
  puede dejar iconos de estado oscuros sobre fondo oscuro y un destello claro antes
  de que Compose pinte. Entra en el rework del sistema de temas.

### 2.6 Animaciones existentes

| Dónde | Qué hay | Evaluación |
|---|---|---|
| `ChessBoard` | 4 `Animatable` (jugada 220 ms, selección 190, destinos 210, jaque 320) + escala del sistema | Buena base; respeta `ANIMATOR_DURATION_SCALE`. |
| `PillSelector` | `animateColorAsState` + `animateFloatAsState` (180 ms) | Única microinteracción de componente. |
| `BootScreen` | `Animatable` del progreso + jardín por pasos | Funciona, pero es una pantalla aislada. |
| `MainActivity` | `AnimatedContent` boot → app | Transición única. |
| `TrainSection`, `SettingsDialog` | `AnimatedVisibility` | Aparición de mensajes/colapsables. |
| `OnboardingFlow` | `AnimatedContent` entre pasos | Básico. |
| Camada (prototipo) | reveal con spring, burst, parpadeo, respiración infinita, teaser; presupuesto por tier | Otra sesión; la mejor referencia técnica del repo. |
| Botánica | Crecimiento ligado al scroll, cuantizado a 24 pasos | No hay animación temporal de reposo (viento) en producción. |

**No hay** `updateTransition`, transiciones compartidas, animaciones de gesto propias,
respuesta física al pulsar, transiciones de panel/sección más allá del scroll, ni un
sistema de motion con tokens. Tampoco hay Lottie/Rive (no se necesitan para empezar).

### 2.7 Botánica actual

- `BotanicalDecor.kt` (504 líneas) dibuja 5 especies (`MONSTERA`, `FERN`, `VINE`,
  `MOSS`, `SANSEVIERIA`) asignadas por módulo, un marco de hiedra/musgo/trébol y una
  rama conectora; el crecimiento sigue la posición de la página en el visor.
- Todo es Canvas procedural: **no hay imágenes botánicas** en assets. Buen punto de
  partida para una identidad propia y sin licencias.
- Solo se dibuja si el tema activo es `BOTANICAL`; en el resto de temas la app es
  táctica/oscura sin vegetación.
- **Deuda técnica:** el dibujo crea `Path`, listas y otros objetos por frame
  (`drawMonstera`, `drawSansevieria`, `drawPlant`, `corners = listOf(...)`), lo que
  contradice la lección “nada de allocaciones dentro del dibujo”. También hay
  `drawOval` repetidos sin caché. Antes de añadir más vegetación hay que refactorizar.
- `BootScreen` tiene su propio jardín independiente (helecho + enredadera + polen).

### 2.8 Ecosistema felino

- **Datos (implementado y probado):** `CatRoster` con 11 gatos, 5 perillas,
  `tacticalFloor`, 6 emociones (`CALM`, `HAPPY`, `EXCITED`, `FRUSTRATED`, `SLEEPY`,
  `FOCUSED`), `EmotionEngine`, `CatEventDirector`, `CatStateRepository` (Room
  CHARACTERS), jefe secreto `Bola de Pelos del Apocalipsis` (`SecretBoss`).
- **Integración en partida:** el rival rota, modula profundidad/tiempo y riesgo de
  error; la auditoría corre en vivo; el ánimo se actualiza al terminar.
- **UI de producción:** `CatsSection` dibuja a cada gato como rectángulo con orejas,
  ojos y hocico (`CatRectangle`), coloreado por emoción. No usa los retratos
  vectoriales del prototipo.
- **Prototipo `ui/cats` (otra sesión):** retratos vectoriales por capas para los 11
  gatos, reveal, parpadeo, respiración, partículas, teaser con blur y presupuesto por
  dispositivo. **No está integrado en la navegación de producción.**
- **Nombres:** la orden maestra usa Rulo, Chismoso, Noctis, Cheto, Tamal, Rúbico,
  Tostada, Copito, Turbo, Sardina, Mopa. El código muestra Hyper, Michis Moso, Chucho,
  Cheto, Mr. Albóndiga, Pi Signo, Melocotón, Nieves, Pin Pon, El Babas, Copi. Los
  `id` internos sí coinciden (`rulo`, `chismoso`, …). **Discrepancia bloqueante (Q2).**
- **“Doce personajes”**: el repo tiene 11 en el roster + 1 jefe secreto = 12. La orden
  dice “doce personajes” incluyendo al jefe → interpretación a confirmar (Q3).
- **Mopa espejo:** no existe especificación en el repo de ese “comportamiento espejo
  especificado anteriormente” (Q4).
- **Assets:** `cats_manifest.json` tiene `image: null` en los 11; las 11 fotos JPEG
  de `imagenes_gatos_mascotas/` están `BLOCKED` por licencia; hay 7 memes CC0/PDM
  verificados en `cc0/`, pero no son retratos de los personajes.

### 2.9 Recursos gráficos

| Recurso | Cantidad | Estado |
|---|---:|---|
| Fuentes en `res/font` | 9 archivos / 6 familias (Inter, JetBrains Mono, Orbitron, VT323, Cinzel, Fredoka) | OFL; declaradas en Ajustes. |
| Sets de piezas | 12 (8 glifos + 4 por assets: sashite, livius, meridian, meridian_shaded) | Licencias en `assets/pieces/_licenses`. |
| Paletas de tablero | 20 | En `ui/chess/ChessModels.kt`. |
| SFX WAV | 24 | Procedencia no declarada → `BLOCKED` según `docs/ASSET_PROVENANCE.md`. El código busca `.ogg` con fallback a `.wav`; solo se empaquetan WAV. |
| Puzzles | 17 curados + 140 de Lichess | CC0. |
| Imágenes botánicas | 0 | Todo es Canvas. |
| Imágenes de gatos | 11 JPEG bloqueadas + 7 memes CC0 | No empaquetables como retratos. |
| Vídeo `res/raw/mdv_boot_intro.mp4` | 1 (67 KB) | **Sin referencia en el código**; además la orden prohíbe vídeos decorativos. |

### 2.10 Rendimiento

- Base ya cuidada: `LazyRow` con páginas virtuales, `BoundedFlingBehavior`, prefetch
  de vecinos cuando la cinta está quieta, capas `graphicsLayer` para reutilizar display
  lists, `LazyColumn` en la camada, lecturas de estado en fase de dibujo en las partes
  nuevas.
- Riesgos actuales: precomposición de arranque de ~10 s; hasta 5 secciones compuestas
  a la vez (`IdleNeighborPrefetchStrategy` usa `keepRadius = 2`: la visible + 4 vecinas); decoración botánica que asigna objetos por frame; animaciones infinitas
  por tarjeta si se integran sin presupuesto; memoria baja de la máquina de build.
- APK: ~13 MB debug, ~3,3 MB release con R8 (R8 sigue opt-in). Sin baseline profiles
  ni módulo de macrobenchmark. Sin Compose UI test en dependencias.
- `docs/STATUS.md` afirma “arranque en frío 1162 ms”; el código actual añade 2 s por
  sección de calentamiento. Hay que reconciliar la cifra con el comportamiento actual.

### 2.11 Pruebas

- **330 métodos `@Test`** en 60 archivos JVM (JUnit 4 + Robolectric) y 2 archivos instrumentados
  (`MdvDatabaseDeviceTest`, `SafBackupDeviceTest`).
- Cobertura Kover con umbral mínimo del 10 %.
- Hay tests de lógica de camada, del puerto de datos, del motor y de privacidad.
- **No hay** tests de UI Compose (falta `ui-test-junit4`), ni golden screenshots, ni
  tests de contraste/tokens. La validación visual es manual por dispositivo.

### 2.12 Documentación existente

`docs/ARCHITECTURE.md`, `DECISIONS.md`, `STATUS.md`, `ECOSYSTEM_STATUS.md`,
`VISION.md`, `REPO_AUDIT.md`, `BUILD.md`, `PRIVACY.md`, `ASSET_PROVENANCE.md`,
`agent-lessons.md` y el track completo `docs/camada/`. No existe `docs/rework/` (se
crea con este plan).

### 2.13 Diferencias orden maestra ↔ repo (sin inventar nada)

| Punto de la orden | Realidad del repo | Brecha |
|---|---|---|
| Botánica como lenguaje principal | Es 1 de 23 temas y una decoración de fondo, solo en claro | **Alta** |
| Dark Botanical + White Botanical | Solo `BOTANICAL` claro | **Alta** |
| Colores centralizados en tokens | 126 literales en 11 archivos | **Alta** |
| Tema persiste entre reinicios | Ya implementado (`AppPrefs`) | Cumple |
| Sin cambios automáticos de tema | `themeMode` respeta la selección | Cumple (revisar `isSystemInDarkTheme` en modos “sistema”) |
| Animaciones nativas prioritarias | Producción: pocas; prototipo de camada: varias | **Media** |
| Sin vídeos decorativos | No se usan; queda un MP4 sin referencia | Limpieza pendiente |
| Vegetación con comportamiento por sección | Solo especie distinta por módulo | **Media** |
| 12 gatos integrados | 11 + jefe, con retratos de prototipo no integrados | **Media** |
| Animación individual por gato | El prototipo comparte un sistema por capas con semillas | **Media** |
| Estados “aburrido/erizado/ronroneando…” | 6 emociones distintas | Mapeo pendiente |
| Mopa espejo | Sin especificación en el repo | **Bloqueante** |
| Secciones Perfil/Estadísticas/Sistema de personajes | No existen como secciones | **Decisión de IA** |
| Sin dependencias externas sin justificar | Hoy no hay Lottie/Rive | Se mantiene |

---

## 3. Dirección propuesta (sujeta a aprobación en G2)

No se implementa nada de esta sección hasta que el usuario y QA la aprueben.

### 3.1 Principios

1. **Una identidad, dos luces:** misma estructura, misma vegetación, mismos componentes;
   solo cambia la paleta y la profundidad. Nada de “dos apps”.
2. **Botánica con intención:** cada planta tiene función (guía, progreso, descanso,
   foco), no relleno. En Ajustes y en zonas de lectura no hay decoración que compita.
3. **Movimiento con propósito:** feedback interactivo < 100 ms; transiciones 180–320 ms;
   ambiente 8–20 s. Nada se mueve si el usuario apagó animaciones o la pantalla no se ve.
4. **Sin vídeos, sin GIF, sin 3D:** vector y Canvas propio; sin dependencias nuevas.
5. **Gato que acompaña, no que estorba:** presencia máxima 1 por pantalla fuera de la
   colección, nunca sobre controles, con frecuencia y memoria acotadas.
6. **Rendimiento primero en gama baja:** presupuesto por dispositivo, estilos de dibujo
   cacheados, cero allocaciones por frame, pausa fuera de pantalla/segundo plano.
7. **No destructivo:** se conservan los 23 temas y el personalizado, la navegación y todas las funciones;
   lo nuevo se suma y lo viejo se migra con mapeo.

### 3.2 Tokens semánticos (propuesta)

Un archivo `ui/theme/BotanicalTokens.kt` con roles, no colores sueltos:

```
color:  background, surface, surfaceElevated, glass, glassBorder, outline,
        text, textMuted, textInverse, leaf, moss, sage, crystal, amber,
        success, warning, error, boardLight, boardDark, catFur… (estos dos
        últimos solo como referencias, no como paleta de componentes)
space:  4, 8, 12, 16, 20, 24, 32
radii:  4 (datum), 8 (control), 12 (panel), 18 (hero), leafCut (forma asimétrica)
type:   display, title, body, label, data (Inter + JetBrains Mono)
motion: fast 140, base 220, slow 380, ambient 8–20 s, quantum 1/12 s
depth:  flat, raised, floating, glass (con borde y sin sombras grandes)
```

- `DARK_BOTANICAL`: negro verdoso profundo, grafito, verde botánico, cristal translúcido.
- `WHITE_BOTANICAL`: marfil cálido, salvia, musgo, sombras suaves.
- Ambas comparten estructura, radios, tipografía y composición.
- Los 23 presets heredados y el personalizado se conservan; se mapean a los mismos componentes. El tema
  personalizado sigue funcionando.

### 3.3 Motion propuesto

- Paquete `ui/motion/`: `MdvMotion` (tokens), `rememberMdvMotionEnabled()` (escala del
  sistema + preferencia de usuario + ahorro de batería opcional), `SteppedClock`
  (tiempo cuantizado 12 fps para stop-motion), `rememberBreathPhase(seed)`.
- Microinteracciones: presión (escala 0.98 + tinte, 90 ms), selección (spring),
  pestaña/indicador (fade + desplazamiento 220 ms), panel (fade + 8 dp), lista
  (stagger 30 ms), error (shake corto), éxito (pulso), promo/desbloqueo (bloom).
- Tablero: conservar jugada; añadir asentamiento de captura, pulso de jaque ya
  existente, floración de promoción y trazo progresivo de la flecha.
- Gatos: respiración (periodo propio), parpadeo determinista, orejas/cola, posturas
  y reacciones; cada gato con semilla y perfil propios.
- **Modo congelado para QA:** un interruptor (ajuste de desarrollo o extra de intent)
  que detiene todas las animaciones infinitas para que `uiautomator` y las capturas
  sean estables (lección 2026-12-21).

### 3.4 Vegetación por sección (propuesta)

| Sección | Comportamiento | Densidad |
|---|---|---|
| Inicio | Invernadero de bienvenida: crecimiento suave, hojas que respiran | Media |
| Jugar | Calma y foco: vegetación baja, casi estática | Baja |
| Analizar | Composición oscura y precisa: cristales, helechos finos, sin floritura | Baja-media |
| Entrenar | Crecimiento ligado a racha/aciertos: brotes que suben | Media |
| Biblioteca | Archivo vivo: hiedra lenta, hojas que se hojean | Media |
| Gatos | Nido: musgo, cojines, gatos descansando | Media |
| Ajustes | Sin decoración | Nula |

Si el usuario confirma Perfil y Estadísticas (Q6), recibirán vegetación de “progreso”
(medida, no ornamental).

### 3.5 Gatos (propuesta)

- `CatVisualProfile` por id: paleta, periodo de respiración, intervalos de parpadeo,
  orejas, cola, posturas, anclajes preferidos, peso de aparición y rasgo especial.
- `CatPresenceDirector`: elige 0 o 1 gato por pantalla (fuera de la colección), con
  cooldown, sin aparecer en Ajustes ni sobre controles; se apoya en superficies o se
  asoma detrás de paneles.
- **Emociones persistidas:** se mantienen las 6 actuales (sin migración de BD); los
  estados de la orden se resuelven como capa de presentación:
  `aburrido/ignorándote → CALM/SLEEPY`, `ronroneando → HAPPY`, `zoomies → EXCITED`,
  `erizado/a la defensiva → FRUSTRATED`, `alerta → FOCUSED`.
- **Jefe secreto:** tratamiento visual propio y raro, solo cuando `SecretBoss` lo habilite.
- **Mopa:** se implementará su espejo cuando exista la especificación (Q4); por ahora
  solo se reserva el gancho `special = MIRROR`.
- Reutilizar el presupuesto por tier de la camada (API/RAM/pantalla) y el movimiento
  reducido ya probados.

---

## 4. Fases, gates y entregables

Cada fase termina en un gate verificable. No se salta por “compila”.
Los “archivos afectados” son una previsión; se confirman en el gate anterior.

### F1 · Auditoría y plan (esta entrega)

- **Objetivo:** documentar la interfaz existente y cortar la orden en fases.
- **Entregables:** `docs/rework/ORDEN_MAESTRA.md`, `docs/rework/PLAN.md`.
- **Archivos:** solo esos dos documentos.
- **Gate G1:** QA del plan + usuario.
  - [ ] El usuario aporta el vídeo de referencia o renuncia explícitamente a él (Q1).
  - [ ] Respondidas Q2–Q7 (o diferidas con una decisión escrita).
  - [ ] QA del plan aprueba fases, alcance y criterios.
- **Verificación:** lectura y contraste con el código; sin Gradle (no hay código tocado).

### F2 · Dirección artística, tokens y documentación de diseño

- **Objetivo:** definir el sistema visual y de movimiento antes de tocar pantallas.
- **Trabajo:** paletas Dark/White Botanical; roles semánticos; tipografía; formas;
  profundidad; tokens de motion; sistema de plantas; fichas de gatos; matriz de
  contraste; guía de qué no se anima.
- **Entregables:** `docs/rework/DESIGN_SYSTEM.md`, `MOTION.md`, `PLANT_SYSTEM.md`,
  `CAT_SYSTEM.md` (borrador); maqueta estática de tokens (preview debug o documento).
- **Archivos previstos:** `docs/rework/*`; como máximo un archivo de preview en
  `app/src/debug/` (sin tocar producción).
- **Dependencias:** G1.
- **Gate G2:** QA visual del sistema en ambos modos; contraste AA para texto normal
  y AAA para títulos grandes; aprobación explícita antes de implementar.

### F3 · Sistema de temas oscuro y blanco

- **Objetivo:** implementar la identidad botánica en oscuro y claro, persistente.
- **Trabajo:** tokens reales; esquema Material mapeado; temas `DARK_BOTANICAL` y
  `WHITE_BOTANICAL` (o un `BOTANICAL` con variante); migración del `BOTANICAL` claro
  existente; selector de Ajustes/Onboarding; sin colores literales en primitivas.
- **Archivos previstos:** `ui/theme/Color.kt`, `Theme.kt`, `GlobalTheme.kt`,
  `BotanicalTokens.kt` (nuevo), `SettingsDialog.kt`, `OnboardingFlow.kt`,
  `data/AppPrefs.kt` (solo si hace falta default o preferencia nueva), tests de token.
- **Dependencias:** G2.
- **Gate G3:**
  - [ ] Ambos temas aplicados en las 9 superficies (Inicio, Jugar, Analizar, Entrenar,
        Biblioteca, Gatos, Ajustes, Onboarding, Arranque) sin componentes “de otro tema”.
  - [ ] Persistencia tras reinicio y tras muerte de proceso (test JVM de `AppPrefs`).
  - [ ] Los 23 temas heredados y el personalizado siguen seleccionables y legibles.
  - [ ] `grep` de `Color(0x` en primitivas compartidas: solo allowlist justificada
        (paletas de tablero, retratos de gatos, assets).
  - [ ] `:app:assembleDebug` + `:app:testDebugUnitTest` en verde (de a una tarea).
- **Riesgo:** explosión de temas. Mitigación: no borrar presets; los nuevos son la
  identidad de producto y los viejos son compatibilidad.

### F4 · Rediseño de componentes y navegación

- **Objetivo:** sustituir el Material genérico por un lenguaje propio coherente.
- **Trabajo:** primitivas `MdvButton` (filled/outline/ghost/danger), `MdvToggle`,
  `MdvDialog`, `MdvListRow`, `MdvBadge`, `MdvProgress`, `MdvEmptyState`, `MdvHeader`,
  `MdvPanel` (glass/leaf-cut), `MdvPill`, `MdvNavIndicator`; migrar pantallas una a
  una; estados vacíos/error/confirmación; iconografía propia (Canvas o vector mínimo,
  sin emojis como iconos finales).
- **Archivos previstos:** `ui/components/GlassSurface.kt`, `Common.kt`,
  `PillSelector.kt`, `PanoramaIndicator.kt`, `BotanicalDecor.kt`, `ChessBoard.kt`,
  `EvalGraph.kt`; `ui/screens/*.kt`; `MainActivity.kt`; `res/values/*`; tests de
  componentes puros.
- **Dependencias:** G3.
- **Gate G4:**
  - [ ] Matriz visual por pantalla × tema (capturas en dispositivo o emulador).
  - [ ] Ninguna función eliminada (checklist de acciones por pantalla).
  - [ ] Navegación y scroll sin regresiones; ambos temas sin mezclas.
  - [ ] Tests verdes; sin dependencias nuevas.
  - [ ] QA visual firma la matriz.

### F5 · Animaciones nativas y microinteracciones

- **Objetivo:** que la app se sienta viva sin bloquear ni gastar batería.
- **Trabajo:** tokens de motion; feedback de presión/selección; transiciones de
  pestaña/panel/lista/diálogo; animaciones del tablero; modo congelado de QA;
  respeto de escala de animación del sistema y de una preferencia propia; pausa en
  segundo plano.
- **Archivos previstos:** `ui/motion/*` (nuevo), primitivas de F4, `ChessBoard.kt`,
  `MainActivity.kt`, `AppPrefs.kt` (preferencia de movimiento, si se aprueba), tests.
- **Dependencias:** G4.
- **Gate G5:**
  - [ ] Reduce-motion desactiva ambiente y acorta transiciones; los cambios de estado
        siguen siendo legibles.
  - [ ] Modo congelado permite capturas y `uiautomator` sin “could not get idle state”.
  - [ ] Sin allocaciones por frame en bucles de dibujo (revisión de código).
  - [ ] Sin vídeos ni GIF en la app.
  - [ ] Perfil de rendimiento en release en dispositivo: sin frames > 32 ms en los
        recorridos críticos (carrusel, tablero, reveal de gato).

### F6 · Integración visual y funcional de los gatos

- **Objetivo:** llevar el ecosistema felino del prototipo a la app, con identidad
  individual y sin estorbar.
- **Trabajo:** `CatVisualProfile` por gato + jefe; director de presencia; mapeo de
  emociones persistidas a estados visuales; integración en Inicio/Jugar/Biblioteca/
  Gatos; Mopa espejo (si se especifica); modo congelado y presupuesto por tier.
- **Archivos previstos:** `ui/cats/**` (coordinado con la otra sesión),
  `ui/screens/CatsSection.kt`, `ui/screens/PlaySection.kt` (solo ganchos visuales no
  invasivos), `data/characters/*` (solo si hace falta perfil visual), tests de lógica.
- **Dependencias:** G4 + G5 + cierre/acuerdo de la sesión de la camada + Q2/Q3/Q4.
- **Gate G6:**
  - [ ] Los 11 del roster + jefe tienen perfil distinguible (test determinista).
  - [ ] Máximo 1 aparición fuera de la colección, con cooldown y sin tapar botones
        (prueba de bounds o matriz manual).
  - [ ] Memorias por gato aisladas (test existente extendido).
  - [ ] Ambos temas; movimiento reducido; presupuesto bajo/medio/alto.
  - [ ] La pestaña Gatos de producción usa el retrato vectorial, no el rectángulo.

### F7 · Ambientación botánica dinámica por sección

- **Objetivo:** que cada sección tenga una vegetación con carácter propio y costo acotado.
- **Trabajo:** refactor de `BotanicalDecor` en capas con `Path` cacheados por tamaño
  (cero allocaciones por frame); `PlantSpec` por sección; viento en pasos
  stop-motion; interacción con la página (settle, tap); degradación por tier; pausa
  fuera de pantalla y en segundo plano.
- **Archivos previstos:** `BotanicalDecor.kt`, `ui/theme` (tokens de plantado),
  `MainActivity.kt` (integración por página), tests de geometría pura y presupuesto.
- **Dependencias:** G5 (motion) + G4 (shell).
- **Gate G7:**
  - [ ] Comportamiento distinto por sección (matriz de 6–7 filas).
  - [ ] `Path`/objetos creados fuera del draw; revisión de código.
  - [ ] Tier bajo degrada a estático/escaso sin desaparecer la identidad.
  - [ ] Sin caídas de frames en gama media en release; consumo de batería razonable.
  - [ ] Movimiento reducido = versión estática bella (no pantalla vacía).

### F8 · Optimización, pruebas y corrección de regresiones

- **Objetivo:** demostrar que el rework no rompió nada y que pesa lo razonable.
- **Trabajo:** build debug + suite completa; release; medición en dispositivo;
  memoria; APK size; corrección de regresiones; documentación de números.
- **Archivos previstos:** los de F3–F7 + `docs/rework/QA_REPORT.md`.
- **Dependencias:** G4–G7.
- **Gate G8:**
  - [ ] `:app:assembleDebug :app:testDebugUnitTest` en verde (tareas de a una).
  - [ ] Release instalable verificada en dispositivo (cuando exista).
  - [ ] 0 regresiones P0/P1; P2 documentadas.
  - [ ] Crecimiento de APK justificado y registrado.
  - [ ] Sin permisos nuevos, sin red, sin telemetría, sin dependencias sin licencia.

### F9 · Auditoría visual final y documentación

- **Objetivo:** cerrar con evidencia y no con una impresión.
- **Trabajo:** capturas antes/después por pantalla y tema; comparación de composición
  y jerarquía; navegación; animaciones; superposiciones y errores; informe y
  actualización de docs.
- **Entregables:** `docs/rework/QA_REPORT.md`, capturas, actualización de
  `docs/STATUS.md`, `docs/ECOSYSTEM_STATUS.md`, `README.md`, `CHANGELOG.md` y
  `docs/agent-lessons.md`.
- **Dependencias:** G8.
- **Gate G9:** QA independiente firma; el usuario acepta el resultado. Sin capturas en
  dispositivo, este gate **no se puede cerrar**.

---

## 5. Recorte de alcance y no-objetivos

Para no inflar la promesa:

- **No 3D** (ni modelos ni runtime): el APK, la RAM y los dispositivos modestos no lo
  justifican; Canvas vectorial da la identidad.
- **No Lottie/Rive** por defecto: no hay necesidad demostrada; si un efecto concreto
  no se puede hacer nativo, se propone aparte con licencia, tamaño y alternativa.
- **No vídeos ni GIF** en la app (el MP4 sin uso no se integra; se decide si se borra).
- **No nuevas imágenes de gatos** salvo que el usuario aporte assets licenciados; los
  retratos vectoriales son la ruta propia y ya están en marcha.
- **No nuevas secciones de navegación** (Perfil, Estadísticas, Sistema de personajes)
  hasta que el usuario decida la IA (Q6).
- **No se toca el motor de ajedrez** en este rework.
- **No se toca `promo/` ni `ui/cats` sin coordinación.**
- **No promoción de release ni push.**

---

## 6. Matriz de riesgos

| # | Riesgo | Prob. | Impacto | Mitigación |
|---|---|---|---|---|
| R1 | RAM agotada → Gradle OOM o tests falsos | Alta | Alto | Una tarea a la vez, `--stop` por PID, builds en segundo plano, no lanzar Gradle mientras otra sesión compila. |
| R2 | Sin dispositivo ADB → QA visual imposible | Alta | Alto | Pedir dispositivo/emulador; si no, cerrar F2–F5 con previews estáticos y dejar F8/F9 bloqueadas. |
| R3 | Vídeo de referencia ausente → dirección artística a ciegas | Alta | Medio | Pedirlo (Q1); si no llega, trabajar con la orden escrita y aprobar en G2. |
| R4 | Colisión con la sesión de la camada en `ui/cats` | Media | Alto | No editar; F6 espera acuerdo/cierre; commits separados; declarar archivos. |
| R5 | Nombres de gatos y “Mopa espejo” sin especificar | Alta | Medio | Q2/Q4; no implementar hasta respuesta; dejar ganchos. |
| R6 | 23 temas + personalizado vs 2 botánicos → expansión | Alta | Medio | Estrategia aditiva: nuevos temas de identidad + compatibilidad de los viejos; no borrar. |
| R7 | Demasiada animación → jank/batería | Media | Alto | Tokens, presupuesto por tier, pausa, stop-motion, medición en release. |
| R8 | `BotanicalDecor` asigna por frame | Alta | Medio | Refactor de paths cacheados antes de F7; test de presupuesto. |
| R9 | Arranque de ~10 s por calentamiento | Media | Medio | Revisar con el usuario (Q10); medir; no añadir más costo en boot. |
| R10 | Sin tests de UI → regresiones visuales | Alta | Medio | Matriz manual + capturas; evaluar `ui-test-junit4` (Apache 2.0) solo si se justifica. |
| R11 | Alcance enorme y expectativa de “todo ya” | Alta | Alto | Gates por fase y primer corte defendible (ver §7). |
| R12 | Fuentes/SFX con licencias incompletas | Media | Medio | No añadir assets; registrar cada uno; mantener `BLOCKED` fuera del APK. |
| R13 | Accesibilidad (fuente grande, TalkBack, contraste) | Media | Medio | Matriz de accesibilidad en G3/G4; semántica en componentes nuevos. |
| R14 | R8 opt-in y rendimiento no medido en release | Media | Medio | Medir release firmado con clave debug (lección 2026-12-21), no debug. |

---

## 7. Primer corte defendible (si se quiere valor pronto)

Un corte mínimo que ya cambia la app de forma visible y segura, sin esperar al rework
completo:

1. F2 + F3: dos modos botánicos completos y persistentes (tokenizados).
2. F4 solo en las primitivas compartidas + Inicio, Ajustes y Biblioteca.
3. F5 solo microinteracciones de las primitivas y modo congelado.
4. F6 solo retrato vectorial en la pestaña Gatos (sin apariciones contextuales).
5. F7 solo Inicio (invernadero) con degradación.

El resto sigue en fases posteriores. El plan completo no se recorta: se entrega por
partes verificables.

---

## 8. Preguntas bloqueantes

| # | Pregunta | Por qué bloquea | Qué necesito |
|---|---|---|---|
| Q1 | ¿Dónde está el vídeo de referencia? | La orden pide usarlo como inspección visual y no está en el workspace. | Archivo local o enlace descargable; si no habrá vídeo, confirmación escrita. |
| Q2 | ¿Los nombres canónicos son los de la orden (Rulo, Chismoso…) o los del código (Hyper, Michis Moso…)? | Cambia UI, tests, documentación y memoria del usuario. | Lista oficial id → nombre. |
| Q3 | ¿“Doce personajes” = 11 del roster + Bola de Pelos del Apocalipsis, o falta un gato base? | Cambia el diseño del sistema y los tests. | Confirmación. |
| Q4 | ¿Dónde está la especificación del “comportamiento espejo” de Mopa? | No existe en el repo; no se puede implementar sin inventarla. | Documento o descripción textual. |
| Q5 | ¿Se conservan los 23 temas y el personalizado, o la app debe quedarse solo con Dark/White Botanical? ¿Cuál es el tema por defecto? | Define la arquitectura de temas y el riesgo de romper preferencias. | Decisión. |
| Q6 | ¿Se crean secciones Perfil, Estadísticas y Sistema de personajes, o se reworkea la navegación actual de 5 módulos? | Define la IA y el alcance de F4. | Decisión. |
| Q7 | ¿Cuándo habrá dispositivo ADB (o emulador) para QA visual? | Sin él no se puede firmar G4/G5/G7/G9. | Fecha o alternativa aceptada. |
| Q8 | ¿Los retratos de gatos serán vectoriales procedurales (como la camada) o el usuario aportará imágenes licenciadas? | Define F6 y los assets. | Preferencia. |
| Q9 | ¿Se puede borrar `res/raw/mdv_boot_intro.mp4` (sin referencia en código)? | Es un recurso no usado y la orden prohíbe vídeos decorativos. | Sí/No. |
| Q10 | ¿Se mantiene el calentamiento de arranque de ~10 s? | Es una decisión de UX/rendimiento que choca con “sentirse vivo”. | Confirmar o recortar. |

**Supuestos no bloqueantes mientras no se responda:** se usan los nombres del código
en documentos internos; no se implementa Mopa; no se borran presets ni el MP4; no se
añaden secciones de navegación; no se integran los gatos del prototipo en producción.

---

## 9. Verificación y evidencias

**En esta fase (F1) se puede hacer:**

- [x] Auditoría de código completa por lectura.
- [x] Documento de plan y orden maestra.
- [x] Contraste con `docs/agent-lessons.md` y `AGENTS.md`.
- [ ] `assembleDebug`/tests: **no ejecutados** en esta fase porque no hay cambio de
  código y la RAM está ocupada por otras sesiones. Cada fase de implementación los
  exige en su gate.

**No se puede hacer ahora (se declara explícitamente):**

- Capturas antes/después, comparación visual con el vídeo o con el diseño aprobado.
- Pruebas instrumentadas y validación en dispositivo.
- Medición de jank/batería en release.
- Confirmar que los 23 temas y el personalizado se ven bien en pantalla (solo lectura de código).

**Cuando haya dispositivo, la matriz mínima de QA visual será:**

- 9 superficies × 2 temas (oscuro/claro botánico) × estados (vacío, con datos, error).
- Animaciones: normal, movimiento reducido, congelado.
- Tamaño de fuente normal y grande; pantalla pequeña (360 dp) y tablet.
- Superposiciones: onboarding, ajustes, promociones, diálogos, gato contextual.

---

## 10. Archivos que el plan afectaría (resumen)

**Ahora (F1):** `docs/rework/ORDEN_MAESTRA.md`, `docs/rework/PLAN.md`.

**Previstos en fases posteriores (a confirmar en cada gate):**

- Tema y tokens: `ui/theme/{Color,Theme,GlobalTheme}.kt`, `ui/theme/BotanicalTokens.kt` (nuevo), `ui/theme/BotanicalTheme.kt` (nuevo).
- Motion: `ui/motion/*` (nuevo), `AppPrefs.kt`.
- Primitivas: `ui/components/{GlassSurface,Common,PillSelector,PanoramaIndicator,BotanicalDecor,ChessBoard,EvalGraph}.kt`.
- Pantallas: `ui/screens/*.kt`, `MainActivity.kt`, `res/values/*`, `res/drawable*`.
- Gatos: `ui/cats/**` (coordinado), `ui/screens/CatsSection.kt`, `data/characters/*` (solo si hace falta).
- Documentación: `docs/rework/*.md`, `docs/STATUS.md`, `docs/ECOSYSTEM_STATUS.md`, `README.md`, `CHANGELOG.md`, `docs/agent-lessons.md`.
- Tests: `app/src/test/java/mdv/chess/app/ui/**` (tokens, motion, geometría, presupuesto), `data/AppPrefsTest` (nuevo).

**Nunca en este rework:** `promo/`, el motor de ajedrez, `local.properties`, keystores,
APKs, secretos, ni los archivos de la sesión de la camada sin acuerdo.
