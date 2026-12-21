# Decisiones técnicas

Formato: `D-NNN` · fecha · estado (`ACEPTADA`, `PROPUESTA`, `BLOQUEADA`).

## D-001 · Fuente de verdad y nombres reales
**2026-12-20 · ACEPTADA.** El repositorio real manda. No se renombran motores ni
clases existentes; el mapeo del spec queda aquí:

| Spec | Repo real |
|---|---|
| `MdvEngine` | `MdvEngine` (`ChessEngine.kt`) → `MdvSearch` |
| `RushaEngine` | `RushaEngine` (`ChessEngine.kt`) → `BotEngine.bestMove` |
| `EngineManager` | `EngineManager` (candado global, 1 motor activo) |
| `HybridEngineCoordinator`, `TacticalArbiter`, `EvaluationNormalizer`, `SearchBudgetManager`, `HybridSearchResult` | No existen: se crearán en `mdv.chess.app.engine.hybrid` |

## D-002 · Rama de trabajo
**ACEPTADA.** Se trabaja en `feat/ecosystem-v4`; `main` no se reescribe ni se hace force-push.

## D-003 · Motores reales y sus capacidades
**ACEPTADA.** MDV: MultiPV ≤ 5, score/mate, cancelación cooperativa, TT en
memoria. Rusha: sin UCI, sin MultiPV, sin score, sin TT; solo `bestMove`.
El árbitro nunca promedia `cp` crudos: normaliza a WDL por motor.

## D-004 · Concurrencia del híbrido
**ACEPTADA.** `EngineManager` mantiene su candado global para el camino de UI
existente. El coordinador híbrido crea sus propias instancias y dos dispatchers
de un hilo; no reutiliza la instancia global.

## D-005 · Candidatos y `searchmoves`
**ACEPTADA.** Los motores locales no soportan `searchmoves`; con presupuesto corto
se arbitra con las líneas MultiPV de MDV, la jugada de Rusha y validación táctica
ligera (permitido por §2.2). Nunca se muta el estado interno del motor para
restringir candidatos.

## D-006 · Cancelación
**ACEPTADA.** Token `AtomicBoolean` + generación + deadline. `CancellationException`
solo se captura para limpiar y se relanza. La espera de terminación ocurre en el
hilo gestor con gracia de 250 ms; no en `Main/Default/IO`.

## D-007 · Persistencia
**ACEPTADA.** (2026-12-18, cuando aún no había Room.) Sprint 2 introduciría Room
en `:app` con una sola BD y separación lógica `CORE`/`CHARACTERS`; los datos
actuales se importarían sin borrar `SharedPreferences` ni `library/*.mdvlib`.

**IMPLEMENTADA (2026-12-20, Sprint 2):**
- Room 2.7.1 + KSP2 (`ksp.useKSP2=true`) sobre Kotlin 2.0.21. BD única
  `mdv_chess.db`, versión 1, esquema exportado y versionado en `app/schemas/`
  (sin `fallbackToDestructiveMigration`: cualquier cambio futuro exige migración).
- CORE: `games`, `recent_games`, `positions`, `position_stats`, `statistics`,
  `openings`. CHARACTERS: `characters`, `cat_memory`, `cat_preferences`,
  `cat_assets`.
- `CoreReadOnlyPort`: única lectura de CORE para el resto del sistema; su DAO no
  tiene anotaciones de escritura. Las escrituras de CORE solo existen en
  `CoreImportDao` (`@Insert(IGNORE)`, sin update ni delete).
- `canonical_epd` es la PK de `positions`; `zobrist_hash`/`zobrist_version` son
  nullable y solo índice rápido (nunca se inventa un hash).
- `games.character_id` → `characters` con `SET NULL`; satélites de personaje con
  `CASCADE` solo hacia `characters`.
- Importación: `LegacySnapshotReader` lee `SharedPreferences` y `.mdvlib` sin
  escribir; `LegacyImportPlanner` es puro y `LegacyDataImporter` inserta en una
  transacción con `IGNORE`. Reimportar no duplica ni pisa datos.
- Prueba real de la BD en JVM con Robolectric (SQLite real): idempotencia,
  exclusión de sondas y unicidad de `source_key`.

## D-008 · Multimedia
**ACEPTADA PARCIAL.** Solo CC0/PD verificado sobre el archivo.
- 7 memes de gatos CC0/PDM descargados y registrados (`ASSET_LICENSES.csv`,
  `docs/ASSET_PROVENANCE.md`).
- 11 JPEG de WhatsApp → `BLOCKED` y excluidas: el autor confirmó que no son suyas.
- 24 WAV → `BLOCKED` (sin procedencia declarada).

## D-009 · Parámetros ajustables
**ACEPTADA.** Centralizados en `EcosystemDefaults.kt` (Sprint 1), etiquetados
`DEFAULT_TUNABLE`:
`ARBITER_TOP_K_PER_ENGINE=3`, `ARBITER_MAX_EXTENSION_RATIO=0.35`,
`ENGINE_STOP_GRACE_MS=250`, `CONFIDENCE_PROVISIONAL_MIN_SAMPLES=5`,
`CONFIDENCE_CONFIRMED_MIN_SAMPLES=20`, `PROBE_MAX_PER_GAME=1`,
`PROBE_MIN_GAME_COOLDOWN=3`, `SECRET_BOSS_MIN_VALID_GAMES=25`,
`SECRET_BOSS_MIN_STREAK=5`, `SECRET_BOSS_MAX_ACPL=45`, `SAF_MAX_ENTRIES=500`,
`SAF_MAX_UNCOMPRESSED_MB=64`, `SAF_MAX_COMPRESSION_RATIO=20`,
`CAT_ARRIVAL_MAX_PER_WEEK=2`, `CAT_ARRIVAL_MAX_QUEUE=2`,
`CAT_ARRIVAL_MIN_NEW_GAMES=3`, `CAT_EMOTION_EXCITED_STREAK=3`,
`CAT_EMOTION_FRUSTRATED_STREAK=5`, `CAT_EMOTION_DECAY_MINUTES=10`,
`CAT_SLEEPY_IDLE_MINUTES=30`, `CAT_LONG_SESSION_MINUTES=90`,
`SECRET_BOSS_MIN_SESSIONS=2`.

## D-010 · R8
**ACEPTADA.** Sigue opt-in hasta probar una partida completa en dispositivo; el
smoke test ya pasó.

## D-011 · Invariantes de privacidad
**ACEPTADA.** Sin `INTERNET`, telemetría, cuentas ni servidores. Cualquier
cambio que los introduzca se rechaza.

## D-012 · Respaldo SAF (ZIP + JSON)
**ACEPTADA.** El respaldo de la BD local se exporta/importa por el selector del
sistema (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`), sin red.
- Contenedor ZIP con `manifest.json`, `database/*.json`, `characters/*.json` y
  `checksums.sha256`. Se excluyen assets de solo lectura.
- Modos `full` y `characters`; la restauración selectiva no borra personajes
  (un `DELETE` dispararía `SET NULL` en CORE): actualiza o inserta y reemplaza
  solo los satélites de los personajes respaldados.
- Entradas en lista blanca fija (anti zip-slip; nunca se extraen a disco por
  nombre) y límites `SAF_MAX_ENTRIES=500`, `SAF_MAX_UNCOMPRESSED_MB=64`,
  `SAF_MAX_COMPRESSION_RATIO=20` (anti zip-bomb), con corte durante la lectura.
- `room_schema_version`: igual → restaurar; menor → crear el esquema antiguo
  desde `app/schemas/` en una BD temporal, migrar allí con las migraciones Room
  y solo después aplicar; mayor → rechazar sin abrir la BD real.
- La aplicación es una única transacción con `ABORT`: los borrados previos
  también se revierten si algo falla.
- Motivo de JSON por tabla: auditable a mano, independiente del orden binario
  de SQLite y restaurable por partes; los checksums detectan manipulación.

## D-013 · Ecosistema felino (Sprint 3)
**ACEPTADA.** Núcleo puro en `data/characters/`, persistido en las tablas
CHARACTERS; sin cambios de interfaz en esta orden.
- 11 gatos base con id estable en minúsculas (`rulo`, `chismoso`, `noctis`,
  `cheto`, `tamal`, `rubico`, `tostada`, `copito`, `turbo`, `sardina`, `mopa`).
- 5 perillas (0..100): agresividad, precisión, paciencia, juguetonería y
  empatía. Modulan profundidad, tiempo, riesgo de error y sesgo agresivo.
- `tactical_floor` explícito por gato: la precisión efectiva es
  `max(perilla, suelo)`, así que la personalidad nunca puede producir un error
  táctico grosero.
- 6 emociones (`CALM`, `HAPPY`, `EXCITED`, `FRUSTRATED`, `SLEEPY`, `FOCUSED`) con
  una máquina de estados determinista por eventos y decaimiento temporal.
- Cat Event Director: 3 compuertas (`PROGRESS`, `VARIETY`, `COOLDOWN`), máx. 2
  llegadas por ventana de 7 días y máx. 2 en cola. Ninguna compuerta usa dinero,
  moneda ni compras (pay-to-win prohibido).
- Jefe secreto `Bola de Pelos del Apocalipsis`: nunca en la primera sesión
  (`SECRET_BOSS_MIN_SESSIONS=2`) y requiere 25 partidas válidas, racha 5 y
  ACPL ≤ 45. No forma parte del roster visible.

## D-013b · Auto-auditoría, agrupación difusa y patrones del jugador
**ACEPTADA.** Todo el procesamiento es local y puro Kotlin:
- La auditoría consume las iteraciones que el motor **ya** emite
  (`SearchInfo`: profundidad, score/mate, mejor jugada); no cambia la búsqueda.
  Un salto ≥ `AUDIT_MIN_DELTA_CP` entre profundidades consecutivas o un cambio
  de mate es una anomalía (señal de efecto horizonte).
- Las anomalías se agrupan por similitud de Jaccard de rasgos discretizados
  (profundidad, magnitud del salto, dirección, cambio de jugada, fase). Sin
  clasificación manual: un umbral
  (`BLIND_SPOT_SIMILARITY_THRESHOLD`) decide familia nueva o variante.
- Los patrones del jugador (aperturas repetidas, motivos de error y respuesta a
  amenazas) reutilizan `PatternAnalyzer` para la confianza.
- Los gatos los consumen en solo lectura (`CatPatternAdapter` recibe una
  instantánea inmutable y devuelve ajustes acotados); nunca escriben CORE.

## D-013c · Gatos en la partida
**ACEPTADA.** La integración usa solo lo que ya existe:
- Rival determinista por rotación del roster según partidas jugadas.
- Sus perillas modulan los límites del nivel (profundidad y tiempo) y, con
  MultiPV 3, el riesgo de error elige a veces una línea no óptima
  (`CatMoveChooser`); siempre entre jugadas propuestas por el motor.
- La auditoría de búsqueda corre en cada turno del bot; las anomalías se
  agrupan en familias y se registran en memoria acotada y en `cat_memory`.
- Al terminar la partida se actualiza el ánimo del rival en CHARACTERS; CORE
  no se modifica desde la capa de personajes.
- Si faltan datos del jugador, los patrones quedan neutros (nunca se inventan).

## D-014 · Privacidad centralizada y multimedia degradada
**ACEPTADA.**
- `PrivacyController` es la única fuente del estado de privacidad (red,
  telemetría, analítica, anuncios y respaldo): todo apagado (D-011).
- `NotificationDispatcher` por defecto es silencioso y **no** se pide
  `POST_NOTIFICATIONS` (API 33+). Si algún día se añaden notificaciones del
  sistema, el permiso será opcional y la app seguirá funcionando sin él.
- `allowBackup=false` se refuerza con `fullBackupContent` (API 26-30) y
  `dataExtractionRules` (API 31-36): nada sale por respaldo del sistema.
- `cats_manifest.json` solo admite rutas relativas a assets con licencia
  verificable (`UNKNOWN`/`BLOCKED` se rechazan) y decodifica con una caché LRU
  acotada: recurso ausente = marcador, nunca crash.
