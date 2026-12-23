# Privacidad

Política técnica de privacidad de MDVchess (`mdv.chess.app`); aplica a `v12-beta` y a la versión en preparación `mdv_chess_v16 gamma`.
Cada afirmación se verifica en el código y en el APK compilado; lo no
comprobable se marca como **UNKNOWN**.

## Resumen

- 100 % local: sin cuentas, sin servidores, sin red.
- Sin anuncios, sin telemetría, sin analítica, sin rastreo.
- Los datos del usuario (preferencias, estadísticas, partidas) se guardan solo
  en el almacenamiento privado de la app en el dispositivo.

## Conectividad y red

- **Permiso `android.permission.INTERNET`: no declarado.**
  Verificado en `app/src/main/AndroidManifest.xml` y en el APK con
  `aapt2 dump permissions` (solo aparecen `VIBRATE` y el permiso interno de
  AndroidX `mdv.chess.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- **Tráfico en claro prohibido**: `app/src/main/res/xml/network_security_config.xml`
  define `cleartextTrafficPermitted="false"` para toda la app y el manifest lo
  aplica con `android:networkSecurityConfig`. Es defensa en profundidad: aunque
  una dependencia futura añadiera red, HTTP en claro seguiría bloqueado.
- **Sin APIs de red en el código**: no hay referencias a `java.net`, `Socket`,
  OkHttp, Retrofit, Firebase ni analítica (búsqueda en `app/src`).
- **Sin SDK de terceros con comportamiento remoto**: las dependencias son
  AndroidX, Jetpack Compose, Kotlin y coroutines (ver
  [../THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md) y el SBOM CycloneDX).
- Sin permiso de Internet, el sistema operativo impide conexiones de red de la
  app.

Verificación manual:

```sh
aapt2 dump permissions app/build/outputs/apk/debug/app-debug.apk
```

## Permisos Android

| Permiso | Origen | Motivo |
|---|---|---|
| `android.permission.VIBRATE` | Declarado en el manifest | Respuesta háptica (configurable en Ajustes) |
| `mdv.chess.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` | Generado por AndroidX | Permiso interno de la librería, no da acceso a datos ni a red |

No se piden cámara, micrófono, ubicación, contactos, almacenamiento externo,
teléfono ni notificaciones. `POST_NOTIFICATIONS` no está declarado: el
`NotificationDispatcher` por defecto es silencioso y la app no muestra
notificaciones del sistema.

## Información almacenada

Todo queda en el almacenamiento privado de la app
(`/data/data/mdv.chess.app/`, inaccesible para otras apps sin root).

| Dato | Ubicación | Contenido |
|---|---|---|
| Preferencias | `SharedPreferences` `mdv_chess_prefs` | Tema, piezas, tablero, nivel, motor, última partida |
| Estadísticas | `SharedPreferences` `mdv_stats` | Partidas, victorias, derrotas, tablas, puzzles |
| Biblioteca | `filesDir/library/*.mdvlib` | Partidas (PGN) y posiciones (FEN) guardadas por el usuario |
| Base local Room | `databases/mdv_chess.db` | Espejo normalizado de biblioteca, estadísticas, posiciones y personajes |
| Respaldo local previo a la migración | `filesDir/backups/room-import-v1/` | Copia de `.mdvlib` y XML de prefs; nunca se sube a ningún sitio |

- El usuario puede borrar la biblioteca desde la app y todos los datos
  desinstalando la app o limpiando su almacenamiento.
- No se escriben datos en almacenamiento externo.
- `android:allowBackup="false"`: la app no participa en copias de seguridad del
  sistema ni en transferencias entre dispositivos.

## Respaldo, exportación y continuidad

- `allowBackup=false`: Android no respalda ni transfiere los datos de la app.
- Además se declaran `fullBackupContent` (API 26-30) y `dataExtractionRules`
  (API 31-36) excluyendo todo: el opt-out es explícito en todas las versiones.
- Exportación actual: por elemento de biblioteca (texto PGN/FEN) e importación de PGN/FEN o texto pegado. Respaldo de la base local (ZIP+JSON) desde Ajustes → Datos: completo o solo personajes. Ajustes y biblioteca de archivos **no** entran todavía en ese respaldo.
- Riesgo: desinstalar, cambiar de firma de APK o cambiar de dispositivo borra biblioteca, estadísticas y ajustes.
- Diseño recomendado (parcial): respaldo único versionado de ajustes + estadísticas + biblioteca, por el selector del sistema y con cifrado opcional con contraseña. Implementado por ahora el de la BD Room; pendiente el de `SharedPreferences` y `library/`. Nunca subida automática.

## Qué NO se recolecta

- Identidad, nombre, cuenta, correo o teléfono.
- Ubicación, contactos, calendario, mensajes, fotos o micrófono.
- Identificadores de publicidad ni device fingerprint.
- Historial de uso, eventos, crashes ni métricas (no hay SDK de reporting).
- Partidas o datos del usuario fuera del dispositivo.

## Telemetría y analítica

Ninguna. No hay servicios externos, anuncios ni rastreo.

## Servicios externos

Ninguno. Compartir o exportar una partida usa el diálogo del sistema Android y
solo ocurre cuando el usuario lo solicita; la app no recibe el contenido
compartido de vuelta.

## Dependencias que puedan afectar la privacidad

- AndroidX / Jetpack Compose / Kotlin / coroutines: sin bibliotecas de red o
  analítica conocidas en el grafo resuelto (`./gradlew :app:dependencies`).
- El inventario exacto de versiones se genera con
  `./gradlew :app:cyclonedxDirectBom` (SBOM CycloneDX).
- **UNKNOWN**: no se ha auditado línea a línea el comportamiento interno de cada
  componente transitivo de AndroidX; sin permiso de Internet no pueden abrir
  conexiones de todos modos.

## Limitaciones de esta política

- No se puede garantizar nada sobre la recolección que el propio sistema
  operativo o el fabricante del dispositivo realicen fuera de la app.
- Sin copias de seguridad del sistema, la pérdida del dispositivo implica la
  pérdida de los datos locales.

## Contacto

Para fallos de seguridad, ver [../SECURITY.md](../SECURITY.md).

La app se distribuye bajo Apache-2.0 (ver [../LICENSE](../LICENSE)).
