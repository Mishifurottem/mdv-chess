# Auditoría del repositorio base

**Fecha:** 2026-12-20 · **Rama:** `feat/ecosystem-v4` · **Base:** `main` (`463c3a8`)

> **(OBSOLETO: 2026-12-24)** Las cifras de esta auditoría están desactualizadas:
> el repo tiene 2 tests instrumentados (`androidTest/`) y 436 tests unitarios.
> Se conserva como referencia histórica.

Fuente de verdad: el repositorio real. Nada de este documento asume APKs de
referencia ni archivos ausentes.

## Toolchain real

| Elemento | Valor |
|---|---|
| Gradle | 8.11.1 (wrapper) |
| AGP / Kotlin | 8.7.3 / 2.0.21 |
| JDK de build | 21 (probado `21.0.13.1+2`); bytecode Java 17 |
| SDK | compileSdk 36, targetSdk 36, minSdk 26 |
| R8 | opt-in (`-Pmdv.enableR8=true`), no activo por defecto |
| Módulos Gradle | solo `:app` (sin módulo de núcleo) |

## Estructura real

| Ruta | Contenido |
|---|---|
| `app/src/main/java/mdv/chess/app/engine/` | `ChessEngine.kt` (contrato + `MdvEngine` + `RushaEngine`), `EngineManager.kt`, `EngineTypes.kt`, `MdvSearch.kt`, `UciChessEngine.kt`, `UciEngineClient.kt`, `UciProtocol.kt` |
| `app/src/main/java/mdv/chess/app/ui/` | Secciones Compose, tablero, temas, sonidos |
| `app/src/main/java/mdv/chess/app/data/` | `AppPrefs`, `StatsStore`, `GameLibrary`, `PuzzleLibrary`, `LichessPuzzles`, `Training` |
| `app/libs/mdv-chess-core.jar` | Núcleo de reglas/estado (Kotlin+Java, sin fuente en el repo) |
| `app/src/main/assets/` | puzzles, piezas (PNG/SVG), sfx (24 WAV), fuentes/licencias |
| `app/src/test/java/` | 88 tests JVM (JUnit 4) |
| `app/src/androidTest/` | **no existe** |
| `docs/`, `tools/` | Documentación y scripts (`core-check`, `verify-apk`, `check-docs`, import de puzzles, despliegue ADB) |

## Motores: capacidades verificadas

| Capacidad | MDV Engine (`MdvEngine` → `MdvSearch`) | Rusha (`RushaEngine`) |
|---|---|---|
| Tipo | LOCAL en proceso | LOCAL en proceso |
| UCI | No (no es proceso UCI) | No |
| MultiPV | **Sí**, hasta 5 (`MdvSearch.kt:238`) | **No** (una sola jugada) |
| `searchmoves` | **No** | **No** |
| Score/CP | Sí (`EngineLine.scoreCp/mateIn`) | **No** (solo `bestMove`) |
| Cancelación | Booleana cooperativa `() -> Boolean` | Solo comprueba antes de publicar |
| TT/hash | `HashMap` de la búsqueda | Sin TT |
| Hilo | `Dispatchers.Default` vía `LocalSearchEngine` | `Dispatchers.Default` |

`RushaEngine` no implementa un motor propio: adapta `ui.chess.BotEngine.bestMove`.
`EngineManager` mantiene **un único motor activo** y un **candado global**, de modo
que hoy nunca hay dos búsquedas simultáneas. El motor híbrido necesita dos
instancias independientes y dos hilos dedicados: se implementará en
`HybridEngineCoordinator` sin romper el camino de la UI existente.

## Persistencia real

- **No hay Room**: `SharedPreferences` (`mdv_chess_prefs`, `mdv_stats`) +
  archivos `filesDir/library/*.mdvlib` (formato propio de texto).
- No existen `characters`, `cat_*`, `is_probe`, `zobrist_hash` ni migraciones.
- Sprint 2 introducirá Room **en paralelo**, importando los datos existentes sin
  borrar los archivos/prefs originales.

## Privacidad y empaquetado

- Sin permiso `INTERNET`; `network_security_config` con tráfico en claro
  prohibido; `allowBackup=false`; sin telemetría.
- No existen `data_extraction_rules.xml` ni `full_backup_content.xml`.
- APK con `libandroidx.graphics.path.so` en 4 ABIs; no hay `.so` propios.
- SBOM CycloneDX operativo (`:app:cyclonedxDirectBom`).

## Multimedia disponible

- `app/src/main/assets/sfx/`: 24 WAV; no hay procedencia/licencia declarada por
  archivo (pendiente `ASSET_LICENSES.csv`).
- `imagenes_gatos_mascotas/`: 11 JPEG de WhatsApp de terceros (confirmado por el
  autor) → `BLOCKED`, excluidos de Git y del APK; 7 memes CC0/PDM en `cc0/`.
- Sets de piezas: Sashité CC0; Livius/Meridian/Shaded dominio público declarado.

## Diferencias spec ↔ repo (sin destruir nada)

| Spec | Repo real | Decisión |
|---|---|---|
| `MdvEngine`, `RushaEngine` UCI | `MdvEngine`/`RushaEngine` locales, sin UCI | Conservar nombres y adaptar |
| 2 motores en paralelo | 1 candado global | El coordinador híbrido usa sus propias instancias |
| Room con CORE/CHARACTERS | Sin Room | Añadir en Sprint 2 e importar datos |
| `PRIV-02` assets CC0 | WAV sin evidencia; gatos sin licencia | `BLOCKED` hasta verificar |
| `docs/DECISIONS.md` | No existía | Creado en esta fase |

## Riesgos abiertos

1. Núcleo en JAR sin fuente (límite para F-Droid y para probar reglas en JVM).
2. Sin assets de gatos licenciados y sin `cats_manifest.json`.
3. Sin Room ni capa de personajes: Sprint 2 parte casi de cero.
4. R8 validado solo en smoke test.
5. El dispositivo de prueba es externo a la sesión (ADB inalámbrico).
