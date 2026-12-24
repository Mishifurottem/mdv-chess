# Changelog

Todos los cambios notables de ZYVRAX. Formato basado en
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/).

## [mdv_chess_v16 gamma] - En preparación

`versionCode 16`, `versionName "mdv_chess_v16 gamma"` (sustituye a `v12-beta`).

### Added

- CI de GitHub Actions (`.github/workflows/android-build.yml`): build debug y release, tests, cobertura, SBOM, verificación de APKs y documentación.
- Cobertura con Kover (umbral: 10 % de líneas en debug).
- SBOM CycloneDX (`:app:cyclonedxDirectBom`, plugin 3.6.1).
- `SECURITY.md` (divulgación responsable) y `docs/BUILD.md` (compilación fijada y verificación de APK).
- `docs/VISION.md`: análisis de proyectos de privacidad, posicionamiento y camino estratégico; `ROADMAP.md` realineado.
- Tests nuevos: perft de la suite estándar, casos borde de reglas (enroque, captura al paso, promoción, jaque descubierto, clavadas), regresión PGN con partidas reales, fuzz de PGN, Laboratorio y flujo de puzzles, y biblioteca (88 tests en total).
- `tools/verify-apk.sh` (hash, permisos sin INTERNET y firma) y `tools/check-docs.py` (enlaces, anclas y paridad legal).
- Tarea `:app:sha256Release` para generar el `.sha256` del APK release.
- Textos OFL reales de Orbitron, VT323, Cinzel y Fredoka en `assets/licenses/`.
- Room 2.7.1 + KSP2: esquema CORE/CHARACTERS (10 entidades con índices y claves foráneas, v1 exportado en `app/schemas/`), `CoreReadOnlyPort` de solo lectura e importación idempotente y no destructiva de `.mdvlib` y `SharedPreferences`; pruebas de BD real en JVM con Robolectric (132 tests en total).
- Migración única al arranque de los datos actuales a Room, en segundo plano y con respaldo local previo; la marca de completada solo se escribe tras importar bien.
- Respaldo y restauración de la base local por el selector del sistema (SAF): ZIP+JSON con `checksums.sha256`, límites anti zip-bomb/zip-slip, modos completo/personajes, restauración transaccional con rollback y migración de respaldos antiguos en una BD temporal.
- Esquema Room v2 con índices compuestos y migración `1→2` probada.
- Ecosistema felino (núcleo): 11 gatos con 5 perillas y suelo táctico, 6 emociones, Cat Event Director con 3 compuertas sin pay-to-win y jefe secreto; persistencia en las tablas CHARACTERS (194 tests en total).
- Privacidad centralizada (`PrivacyController`) y avisos silenciosos por defecto (sin `POST_NOTIFICATIONS`); respaldo del sistema excluido también con `fullBackupContent`/`dataExtractionRules`.
- Multimedia felina preparada como degradación limpia: `cats_manifest.json` con licencias verificables y caché LRU perezosa (sin assets `BLOCKED`).
- Auditoría offline automatizada (`OfflineIntegrityTest`, `PrivacyManifestTest`) y verificación de alineación de 16 KB en `tools/verify-apk.sh`.
- Suite de tests instrumentados (`app/src/androidTest`) con `AndroidJUnitRunner`: esquema Room real y respaldo/restauración en dispositivo, incluida la migración v1→v2 (7 tests).
- Auto-auditoría del motor en vivo (saltos de evaluación entre profundidades y cambios de mate) con agrupación de puntos ciegos por similitud (familias/variantes).
- Patrones del jugador (aperturas repetidas, motivos de error, respuesta a amenazas) y ajuste de gatos en solo lectura.
- Pestaña Gatos: roster visual provisional de rectángulos con color según el humor, persistido en Room y probado en dispositivo.
- Partida contra el gato rival: rota por partidas, modula profundidad/tiempo y riesgo de error del bot (MultiPV), audita su propia búsqueda en vivo y registra los puntos ciegos agrupados; el ánimo del gato se actualiza al terminar.
- Ventanas de aspiración en la búsqueda del motor MDV: −13 %, −48 % y −26 % de nodos a profundidad 5 en tres posiciones de referencia (misma calidad táctica).
- Extensión de jaque en la búsqueda del motor MDV: +1 solución táctica y mejor coincidencia con Stockfish máximo (70→72/75) con ~16 % más nodos en la posición táctica de referencia.
- Banco de ajuste del motor: parámetros de búsqueda configurables (`SearchTuning`) y barrido medido con retroalimentación `¿funcionó?` para elegir configuración.
- Corpus auto-enriquecedor de posiciones difíciles (`HardPositionCorpus`) y reaprendizaje medido (`SelfEnrichment`): MDV se mide contra posiciones donde fallan motores fuertes y la mejor configuración se elige por aciertos y nodos.
- Match de Elo opcional (`-Pmdv.elo.match=1`): línea base medida de MDV de **≈1577 ±124 Elo** contra Stockfish limitado a 1600 (30 partidas, 100 ms/jugada, aperturas aleatorias y colores alternos).
- Autoguardado en la biblioteca de partidas abandonadas sin terminarlas (PGN abierto), también al salir de la pantalla.
- Regresión de la captura al paso en el flujo de la UI: ya funcionaba; verificada en JVM y en dispositivo.

### Changed

- Marca visible renombrada a **ZYVRAX** (estudio: **Osis**): nombre de la app, textos de interfaz, metadatos PGN y documentación. Se mantienen el package `mdv.chess.app`, el `applicationId`, el repositorio y los nombres de los motores (MDV Engine, Rusha).
- Navegación principal convertida en **cinta panorámica infinita** a pantalla completa, con desplazamiento libre (sin snap por sección), indicador de puntos por apartado (tocable para saltar) y sin efecto de escala/desvanecido: solo el movimiento de la cinta. Se retira el selector de pastillas y el módulo Gatos del recorrido (el Laboratorio sigue oculto).
- Los tableros consumen el arrastre horizontal para que la cinta no se mueva al tocar el tablero.
- El Laboratorio de posiciones se oculta temporalmente (`UiFeatures.LABORATORY_ENABLED = false`) mientras se corrigen los errores detectados; su código y tests permanecen.

### Fixed

- `CanonicalPosition.epd` rechaza tableros que no tienen 8 filas o un turno válido (antes aceptaba cuatro tokens cualesquiera como posición).
- Biblioteca: `GameLibrary.save` ahora escribe temporal + `fsync` + rename atómico (antes `writeText` directo, con riesgo de corrupción).
- Laboratorio: la validación ya no lanza con tableros vacíos, reyes duplicados o casillas al paso incoherentes.
- Entrenar: comparación de jugadas UCI sin `StringIndexOutOfBounds`, timeout en la búsqueda de defensa del bot y guardas para que respuestas asíncronas no escriban sobre el puzzle siguiente.
- Arranque en frío: eliminada la espera artificial de ~17 s tras la carga real.
- Animación de piezas: 1000 ms → 220 ms, respetando la escala de animación del sistema.
- README: anclas, orden, tabla de contenido, etiquetas de capturas duplicadas y paridad ES/EN.
- Icono adaptativo: bitmap movido a `drawable-nodpi` para evitar reescalado por densidad.
- Laboratorio: crash real reproducido en dispositivo (`Position has no white king`) corregido en `ChessBoard`.
- UI: la versión mostrada sale de `BuildConfig.VERSION_NAME` (antes `0.3.0-alpha` hardcodeado en tres sitios).

### Changed

- Red endurecida: `network_security_config.xml` con `cleartextTrafficPermitted="false"` aplicado en el manifest.
- `docs/PRIVACY.md` actualizada: `allowBackup=false`, permisos reales, almacenamiento local y qué NO se recolecta.
- `THIRD_PARTY_NOTICES.md`: auditoría del grafo de dependencias y de las licencias empaquetadas.
- Gradle heap 4g → 2g para evitar caídas del daemon en máquinas de 8 GB.
- R8/ProGuard disponible como opt-in (`-Pmdv.enableR8=true`; APK 9,3 MB → 3,3 MB), desactivado por defecto hasta validarlo en dispositivo.

### Security

- Sin permiso `INTERNET` (verificado en el APK); sin tráfico en claro.
- Sin SDK de telemetría, analítica ni publicidad en el grafo resuelto.

### Release (2026-12-23)

- Versión de producto renombrada a **mdv_chess_v16 gamma** (`versionCode 16`), sustituye a `v12-beta`.
- Endurecimiento de publicación: `.gitignore` cubre notas personales, mascotas sin procedencia y `dist/`; serial de dispositivo y ruta local enmascarados en la documentación.
- Licencias de piezas movidas a `assets/pieces/licenses/` para que AGP no las excluya del APK (ignoraba los directorios `_*`).
- Dependencias actualizadas una a una con build + suite en verde: Robolectric 4.18.1, androidx.test 1.7.0/1.3.0 y AppCompat 1.8.0.
- Checksum SHA-256 fijado para la distribución del wrapper de Gradle.

## [v12-beta] - 2026-12-16

Pre-release beta (`versionCode 12`, `versionName "v12-beta"`).

### Added

- Onboarding de primera ejecución (persistente) con opción de repetir desde Ajustes.
- Pantalla de arranque en frío con carga real en segundo plano, mensajes por hora y animación.
- Temas globales adicionales (Negro/Blanco/Gris/Alto contraste, Claro/Oscuro/Gótico clásico) y modo Personalizado con secciones colapsables.
- Nuevos sets de piezas locales por assets: Sashité, Livius, Meridian, Meridian sombreado (licencias en `app/src/main/assets/pieces/_licenses/`).
- Recursos de audio/visual locales para boot/UI (WAV en `assets/sfx`, recursos de bienvenida).

### Changed

- Animación de movimiento de piezas ajustada a 1s.
- README/estado de release actualizado para v12-beta.

### Fixed

- Entrenar: corrección del toque que seleccionaba pero no movía (callback/legales al tocar).
- Carga de puzzles Lichess en segundo plano para evitar bloqueo de UI.
- Endurecimiento de arranque: null-safety en estado de boot, preparación de audio en IO y liberación segura.
- Motor UCI: limpieza segura ante fallo de handshake/inicialización.
- Guardado de biblioteca: escritura temporal + rename.

### Security

- `android:allowBackup=false`.

### Documentation

- Auditoría documental: se alinean STATUS/ROADMAP/README/THIRD_PARTY_NOTICES con evidencia de código/configuración/APK.
- Nota de discrepancia histórica: el conteo de paletas de tablero en código es 20 (`BoardPalettes`); entradas previas mencionaban 14/8.

## [0.3.0-alpha] - 2026-12-15

Primera versión pública (pre-release).

### Added

- Interfaz con cinco secciones: Inicio, Jugar, Analizar, Entrenar y Biblioteca, más Ajustes.
- Juego local contra el motor o entre dos jugadores, con reloj opcional.
- Análisis de posiciones con importación PGN/FEN, navegación y evaluación del motor.
- Entrenamiento con puzzles offline y validación de mate forzado.
- Biblioteca local de partidas (PGN) y posiciones (FEN).
- Motores **MDV Engine** (propio) y **Rusha** (ligero).
- Reloj personalizado (minutos e incremento) y dificultad del bot en 13 niveles.
- Puzzles recomendados según las partidas contra el bot y la precisión por categoría.
- 14 paletas de tablero (combinaciones HEX sin derechos) y 140 puzzles CC0 de Lichess.
- Textos de licencias dentro del APK (`assets/legal/`).
- Firma de release y verificación SHA-256 publicada.

### Changed

- Identidad del desarrollador documentada: MDV Software / Mishifu, desarrollador independiente.
- Repositorio reorganizado con descripción, topics y documentación pública.

### Fixed

- Apartado de puzzles: selección de casillas vacías, movimientos de promoción, estado
  pegado entre puzzles con el mismo FEN y bloqueo del tablero si el validador de mate
  se cancelaba.
- Motor Calvin: el dex escribible hacía que ART abortara el proceso.

### Removed

- Stockfish y el motor Calvin, junto con sus recursos, para reducir dependencias y avisos.

### Security

- Keystore de release y contraseñas fuera del repositorio.
- Sin permiso de Internet (solo `VIBRATE`).
- Revisión de datos sensibles: sin claves, rutas personales ni secretos en el historial.
