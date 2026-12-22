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
