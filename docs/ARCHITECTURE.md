# Arquitectura

> **(OBSOLETO: 2026-12-24)** Este documento describe el estado del repo antes de
> la integración de Room, el ecosistema felino y la capa de privacidad.
> El estado actual incluye Room (`MdvDatabase`), 23 archivos en `data/characters/`,
> `privacy/PrivacyController`, temas Botanical y 436 tests.
> Se conserva como referencia histórica.

## Subsistemas objetivo (desacoplados)

```
UI Compose
 ├─ HybridEngineCoordinator ── MdvSearchWorker ── MdvSearch (LOCAL)
 │                           ├─ RushaSearchWorker ── BotEngine (LOCAL)
 │                           ├─ TacticalArbiter ── EvaluationNormalizer
 │                           └─ SearchBudgetManager
 ├─ LocalDataManager / carátula de personajes ── CoreReadOnlyPort ── Room (CORE)
 │                                             └─ Room (CHARACTERS)
 └─ PrivacyController + NotificationDispatcher
```

### Reglas de dependencia

- `HybridEngineCoordinator` (paquete `engine/`): no importa Android UI, Room,
  personajes ni `PrivacyController`. Solo reglas del núcleo y motores.
- `LocalDataManager` / personajes: no tiene DAOs de escritura de `CORE`; solo
  `CoreReadOnlyPort`.
- `PrivacyController` / `NotificationDispatcher`: no bloquean el arranque ni la
  búsqueda del motor; son la única fuente de estado de privacidad.

## Concurrencia (diseño)

- Dos dispatchers dedicados de **1 hilo** (uno por motor) creados una vez:
  `Executors.newSingleThreadExecutor().asCoroutineDispatcher()`.
- Nunca se bloquea `Dispatchers.Main/Default/IO` esperando a un motor.
- Cada búsqueda: `CancellationToken` (`AtomicBoolean` + generación) y deadline.
- `MdvSearch` ya acepta un predicado cooperativo `() -> Boolean`; Rusha solo
  comprueba antes de publicar. Espera de terminación con gracia (250 ms
  `DEFAULT_TUNABLE`) en hilo gestor; si no termina → `DEGRADED` y se usa el otro.
- Las instancias del motor y sus TT persisten durante la partida; lo efímero se
  limpia en `finally`.

## Persistencia (Sprint 2)

Implementado en `app/src/main/java/mdv/chess/app/data/db/` (Room 2.7.1 + KSP2,
esquema exportado en `app/schemas/`):

- Una BD Room con separación lógica:
  - `CORE`: `games`, `recent_games`, `positions`, `position_stats`, `statistics`, `openings`.
  - `CHARACTERS`: `characters`, `cat_memory`, `cat_preferences`, `cat_assets`.
- `games.character_id` nullable `ON DELETE SET NULL`; `CASCADE` solo de
  satélites de personaje a `characters`.
- `canonical_epd` (4 campos) es la identidad exacta; `zobrist_hash` +
  `zobrist_version` solo como índice rápido (nullable).
- Migración de datos actuales: importación de solo lectura de
  `SharedPreferences` y `filesDir/library/*.mdvlib`; los originales no se
  borran.
- CORE se expone solo por `CoreReadOnlyPort`; la escritura vive en
  `CoreImportDao` (INSERT IGNORE, sin update/delete).
- Todavía no está conectada al arranque ni a la UI: se integrará cuando sus
  pruebas de migración estén completas.

### Respaldo SAF (ZIP + JSON)

Implementado en `data/db/backup/`:

- Contenedor ZIP con `manifest.json`, `database/*.json`, `characters/*.json` y
  `checksums.sha256` (SHA-256 de cada entrada). Sin assets de solo lectura.
- Modos `full` (CORE + CHARACTERS) y `characters` (solo personajes/memorias).
  La restauración selectiva no borra personajes ni dispara `SET NULL` en CORE.
- Defensa anti zip-slip (nombres de entrada en lista blanca fija; nunca se
  escribe una entrada en disco por su nombre) y anti zip-bomb
  (`SAF_MAX_ENTRIES`, `SAF_MAX_UNCOMPRESSED_MB`, `SAF_MAX_COMPRESSION_RATIO`).
- `room_schema_version`: igual → restauración directa; menor → se migra en una
  BD temporal desde el esquema exportado y solo después se aplica; mayor →
  rechazo sin tocar la BD real.
- La aplicación en la BD real es una única transacción con `ABORT`: cualquier
  error revierte por completo (incluidos los borrados previos).
- Entrada de usuario: Ajustes → Datos → Exportar/Importar respaldo (SAF).

### Personajes (Sprint 3)

Implementado en `data/characters/` sobre las tablas CHARACTERS:

- 11 gatos base con 5 perillas de personalidad y `tactical_floor` explícito
  (la precisión efectiva nunca baja del suelo).
- 6 estados emocionales con máquina de estados determinista
  (`EmotionEngine`) disparada por eventos de juego.
- `CatEventDirector`: 3 compuertas sin pay-to-win, máximo 2 llegadas por
  semana y 2 en cola.
- Jefe secreto `Bola de Pelos del Apocalipsis`, fuera del roster y nunca en la
  primera sesión.
- `CatStateRepository` persiste perillas, ánimo y memoria en
  `cat_preferences`/`cat_memory`; no tiene acceso a CORE.
- La interfaz no cambia en este sprint: falta la integración visual y con la
  partida.

### Privacidad y multimedia

- `privacy/PrivacyController`: única fuente del estado de privacidad; todo
  apagado (red, telemetría, analítica, anuncios, respaldo).
- `privacy/NotificationDispatcher`: por defecto silencioso; no se solicita
  `POST_NOTIFICATIONS`. Una implementación con notificaciones del sistema sería
  opcional y degradable.
- Manifiesto: `allowBackup=false` + `fullBackupContent` (API 26-30) +
  `dataExtractionRules` (API 31-36).
- `cats_manifest.json` + `LazyMediaCache`: decodificación perezosa con LRU
  acotada; rutas relativas a assets y licencia obligatoria; recurso pendiente =
  marcador.
- Auditoría automatizada en tests: `OfflineIntegrityTest` (imports de red,
  manifiesto y catálogo de dependencias) y `PrivacyManifestTest` (permisos y
  componentes reales del APK). `tools/verify-apk.sh` comprueba además tamaño,
  hash, permisos, firma y alineación de 16 KB.

## Integración no destructiva

1. Añadir los subsistemas nuevos junto a `EngineManager` (que conserva el camino
   actual de la UI).
2. La UI cambia al coordinador híbrido cuando sus pruebas pasen.
3. Room se añade en paralelo a la biblioteca de archivos y se migra una vez con
   respaldo previo.
