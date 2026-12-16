# Privacidad

Política técnica de privacidad de MDV Chess (`mdv.chess.app`). Cada afirmación se
verifica en el código y en el APK compilado; lo no comprobable se marca como
**UNKNOWN**.

## Procesamiento local

Toda la lógica (reglas, motores, puzzles, análisis) se ejecuta en el dispositivo.
La app no requiere cuenta ni inicio de sesión.

## Conectividad y red

- **Permiso `android.permission.INTERNET`: no declarado.** Verificado en
  `app/src/main/AndroidManifest.xml` y en el APK con `aapt2 dump permissions`
  (solo aparecen `VIBRATE` y el permiso interno de AndroidX
  `mdv.chess.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- **Sin APIs de red en el código**: no hay referencias a `java.net`, `Socket`,
  OkHttp, Retrofit, Firebase ni analítica (búsqueda en `app/src`).
- **Sin SDK de terceros con comportamiento remoto**: las dependencias son
  AndroidX, Jetpack Compose y Kotlin (ver [../THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md)).
- Sin permiso de Internet, el sistema operativo impide conexiones de red de la app.

## Información almacenada

| Dato | Ubicación | Contenido |
|---|---|---|
| Preferencias | `SharedPreferences` `mdv_chess_prefs` | Tema, piezas, tablero, nivel, motor, última partida |
| Estadísticas | `SharedPreferences` `mdv_stats` | Partidas, victorias, derrotas, tablas, puzzles |
| Biblioteca | `filesDir/library/*.mdvlib` | Partidas (PGN) y posiciones (FEN) guardadas por el usuario |

No se guardan datos de identidad, ubicación, contactos ni registro de uso.

## Permisos Android

- `android.permission.VIBRATE` — respuesta háptica (configurable en Ajustes).

## Telemetría y analítica

Ninguna. No hay servicios externos, anuncios ni rastreo.

## Servicios externos

Ninguno. Compartir o exportar una partida usa el diálogo del sistema Android y
solo ocurre cuando el usuario lo solicita.

## Copias de seguridad del sistema

`android:allowBackup="true"`: Android puede incluir los datos de la app en la copia
de seguridad o transferencia entre dispositivos del propio usuario, según su
configuración. Esto lo gestiona el sistema operativo, no la app.

## Dependencias que puedan afectar la privacidad

- AndroidX / Jetpack Compose / Kotlin: sin bibliotecas de red o analítica conocidas.
- **UNKNOWN**: no se ha auditado línea a línea el comportamiento interno de cada
  componente transitivo de AndroidX; sin permiso de Internet no pueden abrir
  conexiones de todos modos.

## Limitaciones de esta política

- No se puede garantizar nada sobre la recolección que el propio sistema operativo
  o el fabricante del dispositivo realicen fuera de la app.
- **UNKNOWN**: políticas de retención de las copias de seguridad gestionadas por el
  sistema.

La app se distribuye bajo Apache-2.0 (ver [../LICENSE](../LICENSE)).
