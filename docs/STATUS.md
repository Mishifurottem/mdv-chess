# Estado del proyecto

> **(OBSOLETO: 2026-12-24)** Este documento refleja el estado a fecha 2026-12-19 (v12-beta).
> El estado actual es `mdv_chess_v16 gamma` (versionCode 16) con 436 tests, cat ecosystem F6 completo,
> diálogos integrados y sonidos 8-bit. Se conserva como referencia histórica.

Estado técnico real de MDVchess a fecha 2026-12-19. La evidencia de esta auditoría se recogió sobre `v12-beta` (`versionCode 12`); la versión en preparación es `mdv_chess_v16 gamma`.

Notas de versionado:
- `versionCode` Android: identificador entero de build (`16` para `mdv_chess_v16 gamma`; `12` en la evidencia histórica).
- Versión en preparación: `mdv_chess_v16 gamma` (`versionName "mdv_chess_v16 gamma"`), sustituye a `v12-beta` (pre-release publicada en GitHub).

Estados: **VERIFIED** · **IMPLEMENTED** · **PARTIAL** · **KNOWN ISSUE** · **BLOCKED**.

## Verificado en esta auditoría (código/configuración/ejecución local/APK/ADB metadatos)

| Área | Estado | Evidencia |
|---|---|---|
| Compilación debug + tests unitarios | VERIFIED | Ejecución local 2026-12-18: `:app:assembleDebug :app:testDebugUnitTest` en verde (88 tests). |
| Compilación release (APK) | VERIFIED | Ejecución local 2026-12-16: `:app:assembleRelease` en verde; APK firmado localmente para publicación. |
| Pruebas unitarias (88) | VERIFIED | `app/src/test/java`: 88 métodos `@Test` = 41 previos (MdvSearch, Rusha, UCI, puzzles, training, PGN, mate, promoción, niveles) + 19 de reglas/perft (`ChessRulesTest`) + 5 de regresión PGN (`PgnRegressionTest`) + 23 de biblioteca, laboratorio, fuzz y flujo de puzzles (`GameLibraryTest`, `PositionEditorTest`, `PgnFuzzTest`, `PuzzleFlowTest`). |
| Permiso de red ausente | VERIFIED | `app/src/main/AndroidManifest.xml` declara solo `android.permission.VIBRATE`; no permiso `INTERNET`. |
| Backup deshabilitado | VERIFIED | `app/src/main/AndroidManifest.xml`: `android:allowBackup="false"`. |
| Red endurecida (sin INTERNET + sin tráfico en claro) | VERIFIED | `res/xml/network_security_config.xml` con `cleartextTrafficPermitted="false"` aplicado vía `android:networkSecurityConfig`; APK debug inspeccionado con `aapt2 dump permissions` (2026-12-18): solo `VIBRATE` + permiso interno AndroidX, sin `INTERNET`. |
| Auditoría de dependencias | VERIFIED | `:app:dependencies --configuration releaseRuntimeClasspath` (2026-12-18): solo AndroidX/Compose/Kotlin/coroutines; sin Firebase, Crashlytics, Analytics ni clientes HTTP. |
| SBOM CycloneDX | VERIFIED | `:app:cyclonedxDirectBom` (plugin 3.6.1) genera `bom.json`/`bom.xml` con 95 componentes y sin SDK de red/telemetría. |
| Build + tests tras endurecimiento | VERIFIED | 2026-12-18: `:app:assembleDebug :app:testDebugUnitTest :app:cyclonedxDirectBom` en verde. |
| Escritura atómica de biblioteca | VERIFIED | `GameLibraryTest`: temporal + `fsync` + rename, sin `.tmp`, archivo truncado no rompe el listado. |
| Validación del Laboratorio | VERIFIED | `PositionEditorTest` (2000 tableros aleatorios) + Z2464N: tablero vacío y al paso `a1` sin crash tras corregir `ChessBoard` (crash `Position has no white king` reproducido y arreglado). |
| Flujo de puzzles (JVM) | VERIFIED | `PuzzleFlowTest` + Z2464N: 15 avances de puzzle seguidos sin crash. Guardas de corrutina en `TrainSection`. |
| Fuzz del parser PGN | VERIFIED | `PgnFuzzTest`: PGN gigante, truncado, FEN ilegal, variantes sin cerrar y basura aleatoria sin excepción. |
| Release con R8/ProGuard | PARTIAL | R8 opt-in (`-Pmdv.enableR8=true`): APK 9,3 MB → 3,3 MB. Smoke test en Z2464N (2026-12-20, firmado con clave debug): arranque 657 ms y recorrido Entrenar/Laboratorio/Analizar/Ajustes sin crash. Falta una partida completa; sigue opt-in. |
| Arranque en frío sin espera artificial | VERIFIED | Z2464N (2026-12-19): `am start -W` en frío → `TotalTime 1162 ms` (antes ~17 s de ritmo artificial). |
| Animación de piezas | IMPLEMENTED | 220 ms configurable y escala de animación del sistema; revisión visual pendiente. |
| CI con cuatro candados | VERIFIED | Workflow: tests+fuzz, release (R8 opt-in, no activado), verificación de APKs y `check-docs.py`; ejecución en GitHub en verde (2026-12-19). |
| Inspección de paquete instalado (ADB, metadatos) | VERIFIED | Z2464N (serial `324651…`): `dumpsys package mdv.chess.app` consultado (versionName/versionCode/flags/permisos solicitados); sin inspección de datos privados. |
| Motores presentes en código | VERIFIED | `EngineManager` registra `MdvChessEngine` y `RushaChessEngine`; no hay assets de motor en `app/src/main/assets/engines/`. |
| Calvin/Stockfish no empaquetados (APK v9 y v12-beta) | VERIFIED | Inspección de APKs (`dist/MDV-Chess-v9.apk`, APK v12-beta firmado): sin coincidencias `calvin`/`stockfish`; sin `assets/engines/`. |
| Puzzles curados | VERIFIED | `app/src/main/java/mdv/chess/app/data/PuzzleLibrary.kt`: 17 entradas `ChessPuzzle`. |
| Puzzles Lichess CC0 empaquetados | VERIFIED | `app/src/main/assets/puzzles/lichess_puzzles.csv`: 140 filas de datos (+ cabecera). |
| Paletas de tablero en código | VERIFIED | `app/src/main/java/mdv/chess/app/ui/chess/ChessModels.kt`: 20 entradas en `BoardPalettes`. |
| Sets de piezas en código | VERIFIED | `ChessModels.kt`: 12 entradas en `PieceSets` (8 glifos + 4 sets por assets: sashite, livius, meridian, meridian_shaded). |
| Licencias de piezas en fuente | VERIFIED | `app/src/main/assets/pieces/licenses/` contiene licencias para sashite (CC0 1.0), livius, meridian, meridian_shaded (dominio público/CC0 dedication). Se renombró desde `_licenses/` para que AGP no la excluya del APK. |

## Verificado históricamente (0.3.0-alpha, evidencia previa)

Estas comprobaciones provienen de la validación registrada para `0.3.0-alpha` (2026-12-15) y no se reejecutaron completas en dispositivo durante esta auditoría.

| Área | Estado | Evidencia previa |
|---|---|---|
| Reglas y núcleo (perft, FEN, PGN, mate) | VERIFIED (histórico) | `tools/core-check.sh` + `app/libs/mdv-chess-core.jar` (registro 0.3.0-alpha). |
| Instalación en dispositivo | VERIFIED (histórico) | Z2464N (Android 15) por ADB (registro 0.3.0-alpha). |
| Puzzle resuelto por toques | VERIFIED (histórico) | Mate en 1 resuelto en dispositivo (registro 0.3.0-alpha). |
| Jugada incorrecta en puzzle | VERIFIED (histórico) | Se revierte y muestra aviso (registro 0.3.0-alpha). |

## Implementado (sin verificación manual completa en dispositivo en v12-beta)

| Área | Estado | Nota |
|---|---|---|
| Onboarding de primera ejecución | IMPLEMENTED | Flujo en código (`OnboardingFlow.kt`, `AppPrefs`); falta validación visual/manual completa en dispositivo. |
| Boot de arranque en frío | IMPLEMENTED | `BootScreen.kt`/`MainActivity.kt`; falta validación manual completa (sonido, timing, transición) en dispositivo. |
| Temas globales/personalización | IMPLEMENTED | `GlobalTheme.kt`, `SettingsDialog.kt`; falta revisión visual completa. |
| Nuevos sets de piezas por assets | IMPLEMENTED | Assets/licencias en fuente (`assets/pieces/licenses/`, empaquetadas en el APK release verificado el 2026-12-23); falta confirmar render/selección completa en dispositivo. |
| Reloj personalizado (minutos + incremento) | IMPLEMENTED | Compila/tests pasan; pendiente prueba manual en dispositivo. |
| Selector de dificultad 1–13 | IMPLEMENTED | Compila/tests pasan; pendiente prueba manual en dispositivo. |
| Flujo de puzzles recomendados | IMPLEMENTED | Lógica con tests; pendiente revisión manual en dispositivo. |

## Parcial

| Área | Estado | Limitación |
|---|---|---|
| Promoción (UI) | PARTIAL | Cobertura de tests limitada; falta ejercitarla en dispositivo. |
| Revisión visual de la interfaz | PARTIAL | No revisada píxel a píxel. |
| Fuerza del bot | PARTIAL | Elo no calibrado; niveles limitan profundidad/tiempo. |
| Análisis MultiPV | PARTIAL | Implementado; sin verificación exhaustiva. |
| Atribuciones/licencias en APK para nuevos assets | PARTIAL | `assets/licenses/` incluye OFL para fuentes y `assets/pieces/licenses/` para piezas (verificado en el APK release del 2026-12-23); `third_party/` solo cubre Inter y JetBrains Mono. Falta revisión legal externa. |

## Problemas conocidos

- El solver de mate en 3 puede tardar en dispositivos lentos.
- Hay FEN repetidos entre categorías curadas (p. ej. finales y mate en 2).
- El texto de créditos usa el idioma del sistema.
- Las capturas del README pueden no reflejar todos los cambios visuales de v12-beta.

## Bloqueos

Ninguno para compilar o publicar en GitHub Releases. Siguen bloqueados la
distribución en F-Droid (JAR del núcleo sin fuente) y la release firmada en CI
(keystore en secretos); detalle en [ROADMAP.md](../ROADMAP.md#bloqueos).

## Pendiente

- Validación manual en dispositivo Z2464N para v12-beta (onboarding, boot, temas, piezas, Entrenar, reloj/2J).
- Sincronizar `THIRD_PARTY_NOTICES.md` (fuente + `assets/legal/`) con fuentes/piezas realmente distribuidas.
- Confirmar empaquetado de licencias de piezas en APK.
- Calibrar fuerza del bot por niveles.
