# Lecciones · La camada

Registro de errores corregidos durante el prototipo. Las reglas generales se
copian también a `docs/agent-lessons.md`.

## 2026-12-21 — `uiautomator dump` no llega a idle con animaciones infinitas
- **Síntoma:** `ERROR: could not get idle state` al intentar automatizar la pantalla del prototipo.
- **Causa:** `rememberInfiniteTransition` (respiración) mantiene la UI en movimiento continuo; el servicio de accesibilidad espera un estado estable.
- **Corrección:** se añadió un modo de movimiento reducido que detiene las animaciones y se usó para las capturas automatizadas.
- **Regla:** toda pantalla animada debe ofrecer un estado estático (reduced motion o preview) para poder automatizarla.

## 2026-12-21 — Un host debug en el manifest rompe el test de privacidad
- **Síntoma:** `PrivacyManifestTest.los componentes son exactamente los esperados` falló con `[CamadaPrototypeActivity, MainActivity]`.
- **Causa:** el test audita el manifest fusionado debug; la actividad de prototipo se declaró ahí.
- **Corrección:** se retiró el host tras usarlo y se documentó cómo reponerlo; no se tocó el test.
- **Regla:** antes de añadir componentes debug, comprobar qué test audita el manifest; no debilitar tests de privacidad para meter herramientas de desarrollo.

## 2026-12-21 — `matchParentSize` no se importa
- **Síntoma:** riesgo de `unresolved reference` al importar `androidx.compose.foundation.layout.matchParentSize`.
- **Causa:** es un miembro de `BoxScope`, no una función de paquete.
- **Corrección:** se quitó el import y se usó dentro del `Box`.
- **Regla:** las extensiones miembro de un scope se usan dentro de él, sin import.

## 2026-12-21 — Allocaciones escondidas dentro del dibujo
- **Síntoma:** revisión de `drawMarkings`/partículas: `listOf(...)` y `Path()` dentro de funciones que corren cada frame.
- **Causa:** código de dibujo escrito como si fuera de una sola ejecución.
- **Corrección:** offsets, paths y strokes a nivel de archivo o memorizados; partículas recorridas por índice.
- **Regla:** en `DrawScope`, nada de crear listas, paths, strokes ni objetos por frame; todo se memoriza.

## 2026-12-21 — Leer el estado de animación en composición fuerza recomposición por frame
- **Síntoma:** la tarjeta entera podía recomponerse con cada parpadeo o respiración.
- **Causa:** `val x by animatable` o `breath` calculado durante la composición y pasado como `Float`.
- **Corrección:** el aliento y el progreso se pasan como `State`/lambdas y se leen dentro de `graphicsLayer` o `Canvas`.
- **Regla:** los valores animados se leen en la fase de dibujo, nunca en composición.

## 2026-12-21 — Las coordenadas del dispositivo mienten si el layout se movió
- **Síntoma:** taps por ADB sin efecto o sobre otro control tras cambiar el estado de la pantalla.
- **Causa:** la captura anterior ya no reflejaba la posición actual; además el dump no era fresco.
- **Corrección:** se añadieron extras de intent para fijar el estado (partidas, presentados, tier, SDK, movimiento reducido) en vez de encadenar taps.
- **Regla:** para QA en dispositivo, preferir estados deterministas por intent/flag antes que taps sobre coordenadas.

## 2026-12-21 — Literales hexadecimales mayores que `Int.MAX_VALUE`
- **Síntoma:** error de tipo al usar `0x9E3779B9` como semilla `Int`.
- **Causa:** en Kotlin el literal es `Long` si no cabe en `Int`.
- **Corrección:** `.toInt()` explícito en la constante.
- **Regla:** los hex de 32 bits con el bit alto encendido se escriben con `.toInt()`.

## 2026-12-21 — Un helper puro en un archivo con estado estático de Compose no se puede testear en JVM
- **Síntoma:** `ExceptionInInitializerError` al llamar `portraitScale` desde un test JVM.
- **Causa:** `CatPortraitKt` inicializa `PatchEarPath = Path()`; `Path` en la JVM sin Robolectric no existe.
- **Corrección:** mover la geometría pura a `CatPortraitGeometry.kt`, sin imports de Compose Graphics.
- **Regla:** la lógica que se prueba en JVM vive en archivos sin inicialización de tipos Android/Compose.

## 2026-12-21 — Un test puede fijar la dirección equivocada
- **Síntoma:** el test afirmaba que `preblurSidePx` crecía con el bucket; un bucket alto significa más blur y debe dar un bitmap más pequeño.
- **Causa:** el test se escribió desde la implementación, no desde la semántica.
- **Corrección:** invertir el mapeo y el test; añadir la monotonía explícita.
- **Regla:** los tests de una escala deben afirmar su significado (“más blur = menos resolución”), no solo el valor actual.

## 2026-12-21 — `remember` sin clave hereda estado al cambiar el sujeto
- **Síntoma:** el héroe podía mostrar el progreso del gato anterior.
- **Causa:** `Animatable` recordado sin `revealKey`.
- **Corrección:** `remember(revealKey)` y snap del ojo al iniciar.
- **Regla:** si un composable representa un sujeto que puede cambiar, sus `Animatable` se recuerdan por identidad del sujeto.

## 2026-12-21 — Una lista perezosa es una pausa de animaciones
- **Síntoma:** las tarjetas fuera de pantalla seguían animándose en una `Column` con scroll.
- **Causa:** todo el contenido permanece compuesto.
- **Corrección:** `LazyColumn`: lo que sale de pantalla se libera y sus `LaunchedEffect` se cancelan.
- **Regla:** para pausar loops fuera de pantalla, usar composición perezosa antes que cálculos de visibilidad manuales.

## 2026-12-21 — Un dato fuera de rango en un `object` rompe la suite con `ExceptionInInitializerError`
- **Síntoma:** todos los tests de personalidad y drivers fallaban con `ExceptionInInitializerError` y luego `NoClassDefFoundError`.
- **Causa:** el perfil `SLEEPY` tenía `breathScale`, `tailSpeed` y `blinkScale` fuera de los rangos que exige `CatPersonality`; el `init` del `object` lanzó y la clase quedó en error.
- **Corrección:** ajustar los valores a los límites.
- **Regla:** ante `ExceptionInInitializerError`, buscar el primer `require` que falla en la inicialización, no culpar al test.

## 2026-12-21 — Escalar un retrato por ancho y alto separados lo deforma
- **Síntoma:** el gato se veía estirado en todas las tarjetas.
- **Causa:** `scale(size.width / 100f, size.height / 100f)`.
- **Corrección:** escala uniforme con el lado menor y letterbox centrado.
- **Regla:** el arte con proporción fija se escala por el lado menor y se centra.

## 2026-12-21 — Un solo reloj y lecturas en fase de dibujo
- **Síntoma:** riesgo de recomponer cada tarjeta por frame al sumar respiración, parpadeo, mirada y eventos.
- **Causa:** derivar cada movimiento como valor de composición.
- **Corrección:** un reloj lineal por tarjeta y drivers puros evaluados dentro de `Canvas`/`graphicsLayer`.
- **Regla:** varios movimientos derivados = un reloj + funciones puras leídas en dibujo.

## 2026-12-21 — El presupuesto de animación es global o no es presupuesto
- **Síntoma:** en tier LOW se animaban héroe, teaser y una tarjeta cuando el presupuesto decía 1.
- **Causa:** el contador solo miraba la grilla.
- **Corrección:** ids animados únicos en orden de aparición y `LazyColumn` para liberar lo que sale de pantalla.
- **Regla:** todo presupuesto se cuenta sobre todas las superficies que animan.

## 2026-12-22 — El árbol compartido puede no compilar por WIP de otra sesión
- **Síntoma:** `compileDebugKotlin` falló en `ui/theme` por cambios sin commitear de otra sesión, ajenos a la camada.
- **Causa:** varios agentes trabajan en el mismo workspace.
- **Corrección:** se verificó en un `git worktree` aislado sobre HEAD, copiando solo los archivos propios; el WIP ajeno no se tocó.
- **Regla:** ante un build bloqueado por trabajo ajeno, aislar la verificación, nunca “arreglar” lo de otra sesión.

## 2026-12-22 — Abrir Room en composición
- **Síntoma:** `LocalData.database(context)` se ejecutaba en el cuerpo composable de `CatsSection`.
- **Causa:** abrir la base de datos donde se describe la UI.
- **Corrección:** `LaunchedEffect` + `Dispatchers.IO`, con estado de carga y la UI mostrando el ánimo base mientras tanto.
- **Regla:** el I/O de disco nunca ocurre en composición.
