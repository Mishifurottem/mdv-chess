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
**ACEPTADA.** Hoy no hay Room. Sprint 2 introducirá Room en `:app` con una sola
BD y separación lógica `CORE`/`CHARACTERS`; los datos actuales se importarán sin
borrar `SharedPreferences` ni `library/*.mdvlib`.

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
`SAF_MAX_UNCOMPRESSED_MB=64`, `SAF_MAX_COMPRESSION_RATIO=20`.

## D-010 · R8
**ACEPTADA.** Sigue opt-in hasta probar una partida completa en dispositivo; el
smoke test ya pasó.

## D-011 · Invariantes de privacidad
**ACEPTADA.** Sin `INTERNET`, telemetría, cuentas ni servidores. Cualquier
cambio que los introduzca se rechaza.
