# Plan de lanzamiento · MDVchess / ZYVRAX

**Fecha:** 2026-12-23 · **Rama:** `feat/ecosystem-v4` · **HEAD:** `4afb07a`
**Versión objetivo (decisión del Product Owner):** `mdv_chess_v16 gamma` · `versionCode 16`
(sustituye a `v12-beta`).
**Decisión sobre el MP4 de arranque:** no se borra. Se marcará como **reemplazable**; el
nuevo vídeo (propio, limpio, sin cortes genéricos) sustituirá al actual y traerá su
procedencia/licencia declarada, aunque no se integre en código (la pantalla de arranque
real es animación Compose).

---

## 1. Inventario de lo no commiteado

`git status` en el momento de la auditoría (sin contar este documento):

| Ruta | Clasificación | Motivo |
|---|---|---|
| `.opencode/commands/{leccion,motor,planta}.md` | **PUBLICAR** | Flujo de trabajo del agente para el repo; sin datos personales. |
| `.opencode/skills/{engine-dev,motion-compose,plant-ui,sfx-procedural}/…` | **PUBLICAR** | Skills del proyecto, genéricas y reutilizables. |
| `AGENTS.md` | **PUBLICAR** | Instrucciones del repo para agentes de código. |
| `docs/engine-log.md` | **PUBLICAR** | Registro de experimentos del motor, referenciado por `AGENTS.md`. |
| `AGENT_CONTEXT.md` | **NO PUBLICAR** | Notas de sesión (ruta local con usuario, último commit, rediseño pendiente). Se conserva en disco y queda en `.gitignore`. |
| `MDV_CHESS_COMPLETO.md` | **NO PUBLICAR** | Documento consolidado antiguo (2026-12-14) con ruta de otra máquina y estado desactualizado. Se conserva y se ignora. |
| `MDV_CONTROL_CENTER.md` | **NO PUBLICAR** | Notas de gobernanza de trabajo. Se conserva y se ignora. |
| `imagenes_gatos_mascotas/tamal_mascot.png` | **HOLD** | Sin procedencia/licencia declarada. No se publica hasta confirmarla. |
| `imagenes_gatos_mascotas/tamal_mascot_alt.png` | **HOLD** | Ídem. |
| `imagenes_gatos_mascotas/tamal_cartoon_cafe_beige.png` | **HOLD** | Ídem (parece salida del script `…_draw.py`). |
| `imagenes_gatos_mascotas/tamal_cartoon_cafe_beige_draw.py` | **HOLD** | Trabajo propio (script generativo), pero ligado a la imagen en hold; se decide junto. |

## 2. Inventario de lo ignorado

| Patrón | Qué oculta | Destino |
|---|---|---|
| `.gradle/`, `.kotlin/`, `build/`, `app/build/` | Caché y artefactos de build | No se publica |
| `local.properties` | Ruta del SDK local | No se publica (nunca) |
| `*.apk`, `*.idsig`, `*.sha256`, `dist/` | APKs y checksums locales (≈100 MB en `dist/`) | GitHub Releases, no repo |
| `*.jks`, `*.keystore`, `*.pepk`, `keystore.properties` | Firma | Nunca al repo |
| `backup-run-keys*.txt` | Respaldo local sensible | Nunca al repo |
| `imagenes_gatos_mascotas/*.jpeg`, `*.jpg` | 11 fotos de gatos de terceros (WhatsApp) | **BLOCKED**: no se empaquetan ni commitean |
| `imagenes_gatos_mascotas/tamal_*.png` | Mascotas en hold | No se publican |
| `AGENT_CONTEXT.md`, `MDV_CHESS_COMPLETO.md`, `MDV_CONTROL_CENTER.md` | Notas personales | Se quedan en disco |
| `*.hprof`, `captures/`, `__pycache__/`, `*.pyc` | Artefactos varios | No se publican |

No hay keystores, `local.properties`, `.env` ni claves privadas en el repo ni en su
historial (`git log --all --diff-filter=A` revisado).

## 3. Datos sensibles encontrados

| Dónde | Qué | Acción |
|---|---|---|
| `docs/STATUS.md` (rastreado) | Serial completo del dispositivo de pruebas | **Enmascarado** a `324651…` |
| `promo/PLAN.md` (rastreado) | Ruta personal `/home/<usuario>/…` | **Enmascarada** a `/home/<usuario>/…` |
| Historial `fdc59fe` (ya en `origin/main`) | Serial completo del dispositivo | Ya publicado; no se puede borrar sin reescribir historial (decisión del usuario) |
| Historial `c88a77d` (local, sin push) | Ruta personal | Decidir si se reescribe antes de publicar la rama (decisión del usuario) |
| `AGENT_CONTEXT.md` (no rastreado) | Ruta personal | No se publicará (ignorado) |
| `local.properties` | `sdk.dir` | Ignorado; nunca se publica |
| `.github/workflows/android-release.yml` | Nombres de secretos (`MDV_KEYSTORE_*`) | Correcto: solo referencias, sin valores |

No se encontraron tokens, contraseñas, correos privados ni claves en archivos
rastreados. El único correo en el repo es el de copyright de la licencia OFL de VT323.
Las 68 imágenes rastreadas (JPEG/PNG) se revisaron con PIL: **sin EXIF**, es decir,
sin GPS, modelo de dispositivo ni fecha ocultos.

## 4. Procedencia de assets

| Asset | Estado | Evidencia |
|---|---|---|
| Fuentes (`res/font/*.ttf`) | **VERIFIED** | SIL OFL 1.1; textos en `assets/licenses/` y `third_party/fonts/`. |
| Sets de piezas (`assets/pieces/{sashite,livius,meridian,meridian_shaded}`) | **VERIFIED** | CC0/dominio público; licencias en `assets/pieces/_licenses/`. |
| SFX (`assets/sfx/*.wav`) | **VERIFIED** | Síntesis propia (`tools/generate_sfx.py`), hashes en `ASSET_LICENSES.csv`. |
| Puzzles (`assets/puzzles/lichess_puzzles.csv`) | **VERIFIED** | Lichess Open Database, CC0 1.0 (cabecera del CSV). |
| 7 fotos de gatos CC0 (`imagenes_gatos_mascotas/cc0/*.jpg`) | **VERIFIED** | Openverse CC0/PDM, hashes en `ASSET_LICENSES.csv`. |
| 11 fotos de gatos de WhatsApp | **BLOCKED** | Sin licencia; ignoradas y fuera del APK. |
| `res/raw/mdv_boot_intro.mp4` (67 KB, 720×1280, 3.5 s, x264) | **SIN PROCEDENCIA DECLARADA** | Sin referencia en código. **Reemplazable**: el PO lo sustituirá por uno propio; no se borra. |
| `drawable-nodpi/scan_grid.png` | **SIN PROCEDENCIA DECLARADA** | Sin uso en código (ver `docs/perf/PLAN.md`). No se toca en este lanzamiento. |
| `tamal_*.png` | **HOLD** | Sin licencia declarada; no se publican. |
| `drawable-nodpi/ic_launcher_photo.jpg` | Propia (icono de la app) | Uso interno del proyecto. |

## 5. Qué iría a GitHub y qué no

**Sí (en este repo):** código `app/`, tests, `docs/`, `tools/`, `.github/`, `gradle/`,
`capturas/` (capturas de la app), `third_party/`, `ASSET_LICENSES.csv`, `LICENSE`,
`NOTICE`, `THIRD_PARTY_NOTICES.md`, `README.md`, `CHANGELOG.md`, `SECURITY.md`,
`CONTRIBUTING.md`, `ROADMAP.md`, `AGENTS.md`, `.opencode/` y `docs/engine-log.md`
(estos últimos al commitearlos).

**No:** `dist/*.apk`, keystores, `local.properties`, builds, las fotos BLOCKED, las
mascotas en hold, las notas personales (`AGENT_CONTEXT.md`, `MDV_CHESS_COMPLETO.md`,
`MDV_CONTROL_CENTER.md`) y cualquier APK (van a Releases).

## 6. Riesgos

1. **Historial ya público:** el serial del dispositivo y una ruta personal están en
   commits antiguos de `origin/main`. Solo se arregla reescribiendo historial y
   forzando push: decisión del usuario.
2. **Commit local con ruta personal:** `c88a77d` no está en `origin/main`; si se
   publica la rama tal cual, la ruta viaja en el historial.
3. **Versión con espacio:** `mdv_chess_v16 gamma` no puede ser un tag de git (los refs
   no admiten espacios) y rompe nombres de archivo del APK. Hay que decidir el tag
   real (p. ej. `mdv_chess_v16-gamma`) y ajustar el check del workflow o el nombre.
4. **MP4 de arranque:** recurso sin uso y sin procedencia; se mantiene hasta el
   reemplazo. Un lanzamiento no debería publicar el actual como si fuera propio.
5. **APK de release:** sin keystore real, solo se puede firmar con la clave debug
   para pruebas locales; el APK de producción lo firma CI con sus secretos.
6. **Licencias de piezas fuera del APK:** `assets/pieces/_licenses/` no se empaqueta
   porque AGP ignora por defecto los directorios que empiezan por `_`. Se renombra
   a `assets/pieces/licenses/` y se actualizan las referencias.
7. **Trabajo compartido:** otras sesiones tienen cambios abiertos (p. ej.
   `CHANGELOG.md`); este plan evita tocar `ui/cats`, `promo/`, `docs/rework` y
   `docs/perf` (la única excepción es enmascarar la ruta en `promo/PLAN.md`).

## 7. Ejecución prevista

1. `.gitignore` endurecido (hecho) y enmascarado de datos (hecho).
2. Dependencias: una a la vez, build + suite tras cada cambio, con
   `flock -w 900 /tmp/opencode/gradle.lock` y JDK 21; revertir si rompe.
3. Documentación de producto: README, CHANGELOG, STATUS y ECOSYSTEM_STATUS,
   NOTICE/THIRD_PARTY_NOTICES si aplica; licencia Apache-2.0 intacta.
4. Paquete de release: `assembleRelease`, APK firmado con clave debug solo para
   pruebas locales, tamaño, ausencia de INTERNET/telemetría, `PrivacyManifestTest`.
5. `docs/release/CHECKLIST.md` con pendientes, decisiones y comandos del día D.

## 8. Dependencias (resultado)

Método: una unidad a la vez, `flock -w 900 /tmp/opencode/gradle.lock`, JDK 21 y
`:app:assembleDebug :app:testDebugUnitTest` tras cada cambio (línea base: 424 tests,
1 saltado, 0 fallos).

| Dependencia | Antes | Después | Resultado | Decisión |
|---|---|---|---|---|
| Robolectric | 4.14.1 | 4.18.1 | build + suite en verde | mantener |
| androidx.test core / runner / ext:junit | 1.6.1 / 1.6.2 / 1.2.1 | 1.7.0 / 1.7.0 / 1.3.0 | build + suite en verde | mantener |
| AppCompat | 1.7.0 | 1.8.0 | build + suite en verde | mantener |
| Room / KSP | 2.7.1 / 2.0.21-1.0.28 | 2.8.5 / actual disponible | no intentado | **diferido**: salto mayor del motor de BD en plena release |
| Compose BOM / Activity | 2024.12.01 / 1.9.3 | 2026.12.00 / 1.13.1 disponible | no intentado | **diferido**: exige alinear Kotlin/AGP |
| Kotlin / AGP / KSP / Gradle | 2.0.21 / 8.7.3 / 2.0.21-1.0.28 / 8.11.1 | hay versiones nuevas | no intentado | **diferido**: iteración dedicada |

Además se fijó `distributionSha256Sum` del wrapper de Gradle
(`f397b287…151c6`) para no ejecutar una distribución manipulada.
