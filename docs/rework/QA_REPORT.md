# QA del rework · parcial (sin dispositivo)

**Fecha:** 2026-12-22 · **Rama:** `feat/ecosystem-v4` · **Alcance:** F8 sin dispositivo.
No sustituye a G8/G9: la matriz visual y las mediciones de fluidez necesitan hardware.

---

## 1. Comandos ejecutados

Todas las tareas Gradle bajo `flock -w 900 /tmp/opencode/gradle.lock` con
`JAVA_HOME=~/.jdks/jdk-21.0.13.1+2` y una tarea pesada a la vez:

| Comando | Resultado |
|---|---|
| `:app:assembleDebug :app:testDebugUnitTest` (por unidad) | Verde en todas las unidades de F4/F5/F7 |
| `:app:assembleRelease` | Verde |

## 2. Evidencia

| Métrica | Valor |
|---|---|
| Tests JVM (`testDebugUnitTest`) | **417 tests · 0 fallos · 0 errores · 1 omitido** (71 suites) |
| APK debug | 13 476 884 B (13 MB) |
| APK release (sin firmar) | 10 020 740 B (9,6 MB) |
| Permiso `INTERNET` | Ausente |
| Dependencias nuevas en el rework | Ninguna (no se tocó `build.gradle.kts` ni el catálogo) |
| Emojis usados como icono fuera de `ui/cats` | 0 (set `MdvIcons`) |
| Colores literales en primitivas compartidas | 2, ambos sombra del tablero en `ChessBoard.kt` (arte del tablero, allowlist) |
| Vídeos/GIF en la app | Solo `res/raw/mdv_boot_intro.mp4`, sin referencia en código; se conserva por decisión Q9 |

Verificación final repetida sobre el árbol estabilizado (HEAD `ab7c09b` + este
informe): `assembleDebug`, `testDebugUnitTest` y `assembleRelease` en verde, con
las cifras de arriba.

## 2.1 Contraste y tokens

`BotanicalTokensTest` (dentro de la suite) verifica:

- Dark Botanical cumple **AA en todos los roles de texto**.
- White Botanical cumple **AA en todos los roles de texto**.
- El esquema Material se deriva de los roles botánicos (sin colores sueltos).

Regla pendiente de la matriz de dispositivo: comprobar el resultado real en
pantalla con ambos temas y escala de fuente hasta 200 %.

## 3. Estado por fase

- **F4:** primitivas `MdvButton`, `MdvIconButton`, `MdvIcon`, `MdvSwitch`,
  `MdvToggleRow`, `MdvBadge`, `MdvProgress`, `MdvListRow`, `MdvDialog`; migrados
  Inicio, Ajustes, Biblioteca (acciones/pegado) y los iconos de Jugar/Analizar/
  Entrenar/cabecera. Pendiente: `MdvHeader`, `MdvPill`, `MdvNav`, `MdvMetric`,
  `MdvEmpty`, `MdvBoardShell`, `MdvToast` y migración completa de las pantallas.
- **F5:** tokens, presión física, modo congelado por intent, entrada de diálogo,
  indicador de navegación, arranque y asistente. Pendiente: captura/promoción/
  flecha del tablero, pulso de reloj y pausa en segundo plano.
- **F7:** marco y hojas con `Path` reutilizado (`drawWithCache`), sin `listOf`/`Pair`
  en el camino caliente, viento stop-motion con fase ambiental y spec por módulo
  (viento, “boil” y umbral del gato). Pendiente: degradación por tier (no existe
  fuente de tier en producción fuera de `ui/cats`) y medición en dispositivo.
- **F6:** detenida por coordinación con la sesión de `ui/cats`.

## 4. Pendiente de dispositivo (no verificable aquí)

- Instalar la release y recorrer las 9 superficies × 2 temas botánicos.
- Capturas antes/después y matriz visual de G4.
- Perfil de frames y batería en release (G5/G7), `uiautomator` con modo congelado.
- Pruebas instrumentadas de base de datos y respaldo.

## 5. QA en dispositivo (Z2464N · Android 15 · 900×2030 @ 340 dpi)

**Fecha:** 2026-12-22 · APK debug instalado con `adb install -r` (misma firma que la
release del PO, conserva datos).

Verificado:
- `uiautomator dump` funciona con `am start … --ez mdv.freeze_motion true` una vez
  asentado el carrusel: el modo congelado cumple su función de QA.
- **Contraste invertido (reporte del PO):** causa raíz encontrada. Al retirar los
  `Surface` de Material, el contenido sin color explícito heredaba
  `LocalContentColor` por defecto (negro) y se ocultaba en Dark Botanical.
  Corregido en el tema (provee `onBackground`), en `Panel` (`onSurface`) y en
  `MdvDialog` (`onSurface`). Verificado en captura de Ajustes en Dark Botanical:
  títulos y filas legibles.
- **Cromo del sistema:** la hora y los iconos de la barra de estado siguen la
  luminosidad del tema (`WindowCompat` en `MdvTheme`). Verificado durante el
  arranque en White Botanical (iconos oscuros sobre papel claro).
- **Temas heredados:** la sección “Avanzado · temas heredados” ya no aparece en la
  vista normal; se desbloquea con 7 toques en la versión dentro de “Acerca de”.
  En el asistente solo se muestra en builds `debug`.

Matriz aún pendiente de dispositivo (no firmada): las 9 superficies × 2 temas ×
estados, fuente grande (200 %), movimiento reducido y capturas antes/después de
cada pantalla. Lo verificado son las capturas de Inicio, Jugar, Biblioteca y
Ajustes en Dark Botanical, e Inicio en White Botanical.

## 6. Marca y Entrenar (2026-12-22)

- **Marca visible:** MDVchess (MDVCHESS en contextos todo-mayúsculas), estudio
  Osis, autor mishifu. Verificado en dispositivo: cabecera “MDVchess / Osis”,
  arranque, asistente y “Acerca de”. No se tocaron package, ids, rutas ni URLs de
  GitHub.
- **Entrenar en negro:** era el mismo bug de `LocalContentColor` (contenido negro
  por defecto sobre fondo oscuro), no un cuelgue. Tras el arreglo del tema:
  - Dark Botanical: verificado en captura, toda la pantalla legible.
  - White Botanical: capturado; brillo medio 218/255 (pantalla clara, no negra).
    Entrenar ya no queda en negro en ninguno de los dos temas.

## 7. QA de dispositivo preparada (sin teléfono conectado)

`tools/qa-device-matrix.sh [carpeta]` deja lista la matriz mínima:
- Requiere APK **debug** instalado (`run-as` para fijar el tema sin UI).
- Fija White/Dark Botanical en `mdv_chess_prefs.xml`, relanza con
  `--ez mdv.freeze_motion true` y captura Inicio, Jugar, Analizar, Entrenar,
  Biblioteca, Gatos y Ajustes.
- Guarda PNG + jerarquía `uiautomator` por pantalla y revisa solapes de texto y
  texto fuera de pantalla al final.
- Piezas ya validadas manualmente en el Z2464N: cambio de prefs, navegación por
  `content-desc`, captura y dump congelado. El script completo no se ha podido
  ejecutar de una vez porque el teléfono no está conectado ahora.

## 8. Créditos y memoria (2026-12-23)

- Sección “Créditos y memoria” al final de Ajustes, tras “Acerca de”.
- Datos: `Memorial` en `ui/components/Memorial.kt`, lista vacía por defecto con
  comentario de cómo añadir entradas; “En memoria” no se muestra si está vacía.
- QA en Z2464N: captura en Dark y White Botanical. Dark revisado a ojo (texto
  legible, sin ruido). White medido sobre la captura: tinta (35,41,31) sobre
  superficie (251,249,242) ≈ 14:1. Sin emojis ni animación.
