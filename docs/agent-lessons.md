# Lecciones aprendidas

Registro acumulativo de errores corregidos y reglas para no repetirlos.
La regla de mantenimiento está en `AGENTS.md`. Añade entradas al final.

## 2026-12-19 — Crash por llamar `isInCheck` sin reyes en el tablero
- Síntoma: excepción `Position has no white king` al usar `ChessBoard` con una posición vacía.
- Causa: `isInCheck` se ejecutaba sin validar que la posición tuviera ambos reyes.
- Corrección: validación previa de la posición en `ChessBoard`.
- Regla: nunca asumir que una `Position` es completa; validar antes de consultar jaque.

## 2026-12-20 — Gradle falla con el Java del sistema
- Síntoma: build roto con Gradle 8.11.1 usando el Java del sistema (25).
- Causa: Gradle 8.11.1 no soporta esa versión de JVM.
- Corrección: usar JDK 21 (`~/.jdks/jdk-21.0.13.1+2`) exportando `JAVA_HOME`.
- Regla: fijar `JAVA_HOME` a un JDK 17-21 antes de invocar `./gradlew`.

## 2026-12-20 — OOM al lanzar varias tareas Gradle
- Síntoma: procesos Gradle muertos por falta de memoria (RAM 7.5 GB).
- Causa: varias tareas/daemons en paralelo.
- Corrección: ejecutar tareas de una en una y limitar el heap si hace falta.
- Regla: en esta máquina, una tarea Gradle pesada a la vez.

## 2026-12-20 — Versión de la UI hardcodeada
- Síntoma: la app mostraba `0.3.0-alpha` aunque el build era otro.
- Causa: texto de versión escrito a mano en la UI.
- Corrección: usar `BuildConfig.VERSION_NAME`.
- Regla: nunca hardcodear versión/nombre de build en la UI o docs generadas.

## 2026-12-20 — KDoc con `/*` dentro deja un comentario sin cerrar
- Síntoma: `Syntax error: Unclosed comment` en `LegacySnapshots.kt` y referencias no resueltas en cascada.
- Causa: el texto `library/*.mdvlib` dentro de un KDoc abre un comentario anidado (Kotlin los permite).
- Corrección: escribir `library/` + extensión `.mdvlib` sin la secuencia `/*`.
- Regla: nunca escribir `/*` dentro de un comentario; revisar patrones de rutas con asterisco.

## 2026-12-20 — `runInTransaction` resuelve a la sobrecarga `Runnable`
- Síntoma: `Return type mismatch: expected LegacyImportResult, actual Unit`.
- Causa: con un lambda cuyo último valor se espera como retorno, Kotlin eligió `runInTransaction(Runnable)`.
- Corrección: capturar el resultado en una variable y devolverlo después del bloque.
- Regla: con lambdas SAM ambiguas, tipar explícitamente o capturar el resultado.

## 2026-12-20 — `android.test.mock.MockContext` no existe en el android.jar de tests
- Síntoma: `Unresolved reference 'test'` al intentar usar `MockContext` en un test JVM.
- Causa: esa API opcional ya no está en el SDK actual.
- Corrección: usar Robolectric (`ApplicationProvider.getApplicationContext()`).
- Regla: para APIs Android en tests JVM, Robolectric en vez de mocks del SDK.

## 2026-12-20 — `pkill -f` mató mi propio shell
- Síntoma: el comando terminó con `Killed by SIGTERM` sin ejecutar el resto.
- Causa: el patrón `GradleDaemon` coincidía con la línea de comandos del propio shell que lo ejecutaba.
- Corrección: usar `./gradlew --stop` o matar por PID (`jps`) en vez de `pkill -f`.
- Regla: nunca usar `pkill -f` con un patrón que aparezca en el propio comando; preferir PID.

## 2026-12-20 — Robolectric sin assets de la app
- Síntoma: `FileNotFoundException: mdv.chess.app.data.db.MdvDatabase/1.json` en un test JVM, aunque el asset existía en `app/build/intermediates/assets`.
- Causa: sin `testOptions.unitTests.includeAndroidResources = true`, Robolectric cae a los recursos del sistema operativo y no ve los assets fusionados.
- Corrección: activar `isIncludeAndroidResources` en `app/build.gradle.kts`.
- Regla: si un test Robolectric necesita assets/recursos del proyecto, activar `includeAndroidResources`.

## 2026-12-20 — `connectedAndroidTest` desinstaló la app del dispositivo
- Síntoma: tras ejecutar `:app:connectedDebugAndroidTest`, la app desapareció del teléfono de pruebas con todos sus datos.
- Causa: Gradle/AGP desinstala los APK de app y test al terminar la tarea (comportamiento por defecto).
- Corrección: reinstalar el APK y restaurar la copia de datos hecha con `run-as` + `adb exec-out tar`.
- Regla: antes de correr tests instrumentados, copiar los datos del dispositivo; después, usar `-Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true` para que no desinstale.

## 2026-12-20 — Test de cancelación sensible al tiempo de la máquina
- Síntoma: `HybridEngineTest.cancela por deadline y marca degradado` falló con "tardó 6073ms" (límite 2000 ms) sin ningún cambio en el motor.
- Causa: el límite medía latencia de la máquina (JIT/GC/carga), no la corrección de la cancelación.
- Corrección: límite a 5 s (sigue detectando cuelgues: deadline 100 ms + gracia 250 ms).
- Regla: en tests de concurrencia, acotar generosamente el tiempo y no usarlo como criterio de rendimiento.


## 2026-12-21 — Test nuevo no encontrado por el filtro de Gradle
- Síntoma: `No tests found for given includes: [mdv.chess.app.ui.BoundedFlingBehaviorTest]` aunque el test acababa de compilar.
- Causa: la clase declaraba `package mdv.chess.app.ui.components` pero el archivo estaba en `src/test/java/mdv/chess/app/ui/`; el nombre cualificado no coincidía con el filtro.
- Corrección: mover el archivo a `ui/components/`.
- Regla: que el paquete declarado coincida con el directorio y usar el FQN exacto en `--tests`.

## 2026-12-21 — `splineBasedDecay` no está en `animation.core`
- Síntoma: `Unresolved reference 'splineBasedDecay'` al importarlo de `androidx.compose.animation.core`.
- Causa: esa API vive en el paquete `androidx.compose.animation` (módulo animation), no en `animation.core`.
- Corrección: importar `androidx.compose.animation.splineBasedDecay`.
- Regla: para animaciones de plataforma (spline), comprobar el módulo `animation` antes de asumir `animation.core`.

## 2026-12-21 — `LazyListPrefetchStrategy` usa receptores de extensión
- Síntoma: `Class ... is not abstract and does not implement abstract member 'onScroll'` y `'onScroll' overrides nothing` al implementar la interfaz con parámetros normales.
- Causa: sus miembros son `fun LazyListPrefetchScope.onScroll(...)`: el ámbito es receptor de extensión, no un parámetro más.
- Corrección: declarar `override fun LazyListPrefetchScope.onScroll(scrollDelta: Float, layoutInfo: LazyListLayoutInfo)`.
- Regla: si `javap` enseña un primer parámetro repetido en todos los métodos de una interfaz de Compose, probar receptor de extensión antes de dar la firma por buena.

## 2026-12-21 — La fluidez se mide en release, no en debug
- Síntoma: micro-trabas constantes al deslizar lento con el build debug, aunque por frame el hilo de UI era ligero (p50 1,7 ms) y solo había esperas de vsync.
- Causa: sobrecarga del build debug (sin optimizaciones y checks de Compose), no trabajo real de la app.
- Corrección: medir con `assembleRelease` firmado con la clave de debug (misma firma, conserva datos del dispositivo); en release el gesto se sintió fluido.
- Regla: validar rendimiento y sensación siempre en release; usar debug solo para desarrollo y tests.

## 2026-12-21 — Falsos fallos de suite por daemons residuales
- Síntoma: runs de la suite en segundo plano "fallaban" sin XML de tests y con `output.bin` vacío.
- Causa: daemons de Kotlin/Gradle residuales de runs anteriores consumían la RAM (quedaba 1 GB libre) y el proceso moría antes de ejecutar tests.
- Corrección: localizar daemons con `jps -l`, matarlos por PID y repetir la suite: en verde.
- Regla: si la suite falla sin resultados de test, revisar RAM y daemons antes de sospechar de los tests.

## 2026-12-21 — Crash por anidar dos scroll vertical
- Síntoma: `IllegalStateException: Vertically scrollable component was measured with an infinity maximum height constraints` al abrir la pestaña Gatos.
- Causa: `CatsSection` tenía su propio `verticalScroll` y se embebía dentro del `verticalScroll` de `LibrarySection`.
- Corrección: parámetro `scrollable`; embebida no scrollea y delega en el contenedor padre.
- Regla: un contenedor con scroll vertical no debe anidar otro; los hijos reciben `scrollable = false` o se usa una sola lista con items.

## 2026-12-21 — `uiautomator dump` falla con animaciones infinitas
- Síntoma: `ERROR: could not get idle state` al automatizar una pantalla Compose.
- Causa: `rememberInfiniteTransition` mantiene la UI en movimiento y el servicio espera idle.
- Corrección: modo de movimiento reducido/estático para las capturas.
- Regla: toda pantalla animada debe poder congelarse para QA.

## 2026-12-21 — Un host debug en el manifest rompe tests de privacidad
- Síntoma: `PrivacyManifestTest` esperaba solo `MainActivity`.
- Causa: la actividad de prototipo se declaró en `src/debug/AndroidManifest.xml`.
- Corrección: retirar el host tras usarlo; no debilitar el test.
- Regla: antes de añadir componentes debug, revisar qué test audita el manifest.

## 2026-12-21 — Nada de allocaciones dentro del dibujo
- Síntoma: `listOf(...)`/`Path()` dentro de funciones de `DrawScope`.
- Causa: código de dibujo escrito como si corriera una sola vez.
- Corrección: offsets, paths y strokes memorizados; partículas por índice.
- Regla: en un frame de dibujo no se crean listas, paths ni objetos.

## 2026-12-21 — Los estados animados se leen en dibujo, no en composición
- Síntoma: riesgo de recomponer una tarjeta en cada parpadeo o respiración.
- Causa: delegar el `State` a un `Float` durante la composición.
- Corrección: pasar `State`/lambdas y leerlos dentro de `graphicsLayer`/`Canvas`.
- Regla: una animación no debe invalidar composición si solo cambia el dibujo.

## 2026-12-21 — Estado estático de Compose rompe tests JVM de helpers puros
- Síntoma: `ExceptionInInitializerError` al probar una función pura del archivo del retrato.
- Causa: el archivo inicializa `Path()` (Compose Graphics) y en JVM sin Robolectric no carga.
- Corrección: mover la geometría pura a su propio archivo sin imports de Compose.
- Regla: separar la lógica testeable de los archivos con inicialización gráfica.

## 2026-12-21 — Los tests de escala deben afirmar su semántica
- Síntoma: un test fijaba que el bitmap preblureado crecía con el blur.
- Causa: se escribió mirando la implementación, no el significado.
- Corrección: “más blur = menos resolución”, con monotonía explícita.
- Regla: testear la intención de la escala, no el valor que hoy devuelve.

## 2026-12-21 — `remember` sin clave hereda el sujeto anterior
- Síntoma: el héroe podía conservar el estado del gato previo.
- Causa: `Animatable` recordado sin identidad.
- Corrección: `remember(revealKey)` y snap del estado al iniciar.
- Regla: recordar por identidad del sujeto, no por posición de composición.

## 2026-12-21 — Composición perezosa como pausa
- Síntoma: loops de tarjetas fuera de pantalla seguían vivos.
- Causa: `Column` + scroll mantiene todo compuesto.
- Corrección: `LazyColumn`, que libera y cancela lo que sale de pantalla.
- Regla: usar composición perezosa antes que cálculos manuales de visibilidad.

## 2026-12-21 — Dato inválido en un `object` = `ExceptionInInitializerError`
- Síntoma: toda una suite falla con `ExceptionInInitializerError` y luego `NoClassDefFoundError`.
- Causa: un `require` del `init` de un `object` se disparó con datos fuera de rango.
- Corrección: corregir los datos en la tabla que los define.
- Regla: leer el primer `require` de la inicialización antes de sospechar del test.

## 2026-12-21 — Escala uniforme para arte de proporción fija
- Síntoma: retrato deformado en todas las tarjetas.
- Causa: escalar ancho y alto con factores distintos.
- Corrección: lado menor + letterbox.
- Regla: si el arte tiene proporción fija, una sola escala.

## 2026-12-21 — Un reloj para muchos movimientos
- Síntoma: riesgo de recomposición por frame con varios `Animatable`.
- Causa: derivar cada driver en composición.
- Corrección: un reloj lineal y drivers puros leídos en `Canvas`/`graphicsLayer`.
- Regla: los movimientos derivados se calculan en fase de dibujo.

## 2026-12-21 — El presupuesto de animación es global
- Síntoma: más tarjetas animadas que las presupuestadas.
- Causa: contar solo una parte de la UI.
- Corrección: contador único sobre todas las superficies + composición perezosa.
- Regla: un presupuesto que no cubre todo no es un presupuesto.

## 2026-12-22 — El árbol compartido puede no compilar por WIP ajeno
- Síntoma: falla de compilación en archivos de otra sesión.
- Causa: varios agentes en el mismo workspace.
- Corrección: verificar en un git worktree aislado sobre HEAD con solo los archivos propios.
- Regla: no tocar el trabajo ajeno para poder compilar.

## 2026-12-22 — I/O de disco fuera de composición
- Síntoma: Room abierto en el cuerpo composable.
- Causa: describir la UI y hacer efectos secundarios en el mismo lugar.
- Corrección: LaunchedEffect en IO + estado de carga.
- Regla: la composición no abre bases de datos ni lee archivos.

## 2026-12-22 — Los SFX viven en assets/sfx, no en res/raw
- Síntoma: se buscó el audio en `app/src/main/res/raw/` y solo había un MP4.
- Causa: el briefing hablaba de `res/raw`, pero `Sounds.kt` carga `assets/sfx/*` con `assets.openFd`.
- Corrección: trabajar en `app/src/main/assets/sfx/` conservando los nombres del enum `Sfx`.
- Regla: seguir la ruta que abre el código, no la que sugiere el briefing.

## 2026-12-22 — Medir la envolvente contra su propio máximo
- Síntoma: el analizador de SFX daba ataque 0 ms y t-20 0 ms en casi todos los archivos.
- Causa: el umbral (90 %/10 %) se comparaba con el pico de muestra, pero la envolvente suavizada nunca alcanza ese pico en señales tonales.
- Corrección: normalizar la envolvente por su propio máximo antes de buscar ataque y caída.
- Regla: para medir ataque/decaimiento usar la envolvente normalizada; el pico de muestra no sirve de referencia.

## 2026-12-22 — Callback no final rompe la lambda de cola
- Síntoma: `No value passed for parameter 'onCheckedChange'` al llamar `MdvToggleRow(...) { ... }`.
- Causa: la lambda de cola solo se asocia al último parámetro si este es de tipo función; `enabled: Boolean` iba después del callback.
- Corrección: pasar `onCheckedChange = { ... }` con nombre.
- Regla: en APIs de Compose, el callback principal va al final si se quiere usar sintaxis de lambda de cola.

## 2026-12-22 — Acortar un nombre cualificado exige su import
- Síntoma: `Unresolved reference 'tween'` tras cambiar `androidx.compose.animation.core.tween(0)` por `tween(...)`.
- Causa: el nombre corto necesita el import explícito; antes funcionaba por el nombre cualificado.
- Corrección: añadir `import androidx.compose.animation.core.tween`.
- Regla: al acortar nombres cualificados, añadir el import en el mismo cambio.

## 2026-12-23 — `git mv` en un workspace compartido se cuela en el commit de otra sesión
- Síntoma: el renombrado de `pieces/_licenses` → `pieces/licenses` apareció dentro de un commit `feat(cats)` de otra sesión.
- Causa: varias sesiones comparten el mismo índice de git; `git mv` deja el cambio staged y otro `git commit` lo arrastra.
- Corrección: se asumió el resultado (los archivos quedaron correctos); no se reescribió historial compartido.
- Regla: en workspaces compartidos no dejar cambios staged: agrupar `git add` + `git commit` en un solo paso o usar un worktree aislado.
