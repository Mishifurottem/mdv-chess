# MDV Chess — Documento único del proyecto

**Consolidado:** 2026-12-14  
**Documento rector:** `MDV_Chess_Especificacion_v2.4.md`  
**Estado:** muestra Android funcional compilada y verificada.

> **Actualización 2026-12-15 · MDV Chess 0.3.0-alpha (estación Linux):**
> se reconstruyó el proyecto desde la APK original y se amplió con la MDV Tactical
> Interface, motor propio mejorado, cliente UCI (Calvin MIT), centro de
> análisis, entrenamiento con validación de mate, biblioteca PGN/FEN y laboratorio de
> posiciones. Ver `INFORME_0.3.0.md` y `README.md`. Este documento conserva el estado
> histórico 0.1.0-demo verificado.

Este archivo reúne en un solo lugar el README, el estado (`docs/STATUS.md`), las licencias
(`docs/LICENSES.md`), la auditoría de reutilización (`docs/REUSE_AUDIT.md`), los avisos de
terceros (`THIRD_PARTY_NOTICES.md`) y los créditos. Los archivos individuales se conservan
porque la especificación los exige como archivos vivos.

---

## 1. Identidad y créditos

- **Nombre:** MDV Chess
- **Paquete Android:** `mdv.chess.app`
- **Creador:** Mishifu
- **Licencia del código propio:** Apache-2.0 (`LICENSE`, `NOTICE`)

---

## 2. Resumen ejecutivo

MDV Chess es una aplicación Android de ajedrez **100 % local**, sin cuentas, red,
telemetría ni anuncios. El proyecto tiene dos módulos:

- `:chess-core` — Kotlin/JVM puro: reglas, FEN, PGN, reloj, tablas, sesión, guardado,
  cliente UCI y activación Ed25519.
- `:app` — Android (Java + `View` personalizada): tablero 2D, partida local de dos
  jugadores, reloj 5+3, deshacer, promoción y persistencia básica.

El APK debug está compilado, firmado, instalado y probado en un dispositivo Android (API 36). No usa `android.permission.INTERNET`.

---

## 3. Entorno y toolchain

| Elemento | Valor |
|---|---|
| Kotlin | 2.5.0 |
| Gradle | 9.9.4 (wrapper) |
| Android Gradle Plugin | 9.5.3 |
| Android SDK | platform-tools 37.0.3, platform 36, build-tools 37.0.0 |
| NDK | No instalado (no necesario todavía) |
| JUnit | 6.1.3 (consola standalone) y JUnit 4.13.2 para Robolectric |


---

## 4. Estructura del proyecto

```text
MDV_Chess_Especificacion_v2.4.md   Especificación rectora
MDV_CHESS_COMPLETO.md              Este documento consolidado
README.md                          Guía breve
LICENSE / NOTICE                   Apache-2.0 y créditos
THIRD_PARTY_NOTICES.md             Avisos de terceros
docs/
  STATUS.md                        Estado por capacidad y evidencia
  LICENSES.md                      Inventario de licencias
  REUSE_AUDIT.md                   Auditoría de código externo
settings.gradle.kts                Módulos :app y :chess-core
build.gradle.kts                   Plugins AGP y Kotlin
gradle.properties / local.properties
gradlew / gradlew.bat / gradle/     Gradle Wrapper 9.9.4
app/
  build.gradle.kts
  src/main/AndroidManifest.xml
  src/main/java/mdv/chess/app/MainActivity.java
  src/main/java/mdv/chess/app/ChessBoardView.java
  src/main/res/layout/activity_main.xml
  src/main/res/values/{strings,colors,themes}.xml
  src/main/res/drawable/{ic_launcher_foreground,button_primary,button_secondary,status_card}.xml
  src/main/res/mipmap-anydpi-v26/ic_launcher.xml
  src/test/java/mdv/chess/app/ChessBoardViewTest.java
chess-core/
  build.gradle.kts
  src/main/kotlin/mdv/chess/core/      Position, FEN, reglas, perft, PGN, reloj, tablas, sesión, guardado
  src/main/kotlin/mdv/chess/engine/    Cliente UCI y canal de proceso
  src/main/kotlin/mdv/chess/board/     BoardInteraction (lógica de tablero)
  src/main/kotlin/mdv/activation/      Núcleo de activación Ed25519
  src/test/kotlin/                    Pruebas JUnit 5/6
tools/                                Scripts y utilidades locales de build
```

---

## 5. APK entregado

- **Ubicación del build debug:** `app/build/outputs/apk/debug/app-debug.apk`
- **Tamaño:** 3 698 841 bytes (≈ 3,5 MiB)
- **SHA-256:** `10965934a876a819c4891a3e26c08309e8aef7e9721490a8dd93c0d044954313`
- **Firma:** certificado Android Debug (esquema V2)
- **minSdk / targetSdk / compileSdk:** 26 / 36 / 36
- **Permisos:** sin permisos de usuario; solo el permiso interno
  `mdv.chess.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` generado por AndroidX.
  **No declara `android.permission.INTERNET`.**
- **Icono:** alfil negro sobre fondo claro (icono adaptativo).

¿Por qué pesa ~4 MB? Incluye AndroidX AppCompat, Kotlin stdlib y recursos; no incluye
motor de ajedrez, libros, bases de datos, imágenes ni librerías nativas. Es una build
debug sin R8 ni reducción de recursos; un release minificado pesaría menos.

---

## 6. Estado por capacidad

Estados: PLANNED · IMPLEMENTED · VERIFIED · PARTIAL · BLOCKED · DEPRECATED.

| Capacidad | Estado | Evidencia / limitación |
|---|---|---|
| Representación de posición y FEN | VERIFIED | Round-trip inicial y Kiwipete; 10 FEN inválidas rechazadas |
| Generación de movimientos legales | VERIFIED | Perft inicial d1–d5 y Kiwipete d1–d2 |
| Jaque, mate y ahogado | VERIFIED | Mate del loco y ahogado de esquina |
| Enroque (permitido, bloqueado, atacado, en jaque) | VERIFIED | Pruebas de reglas |
| Captura al paso (válida y caducada) | VERIFIED | Pruebas de reglas |
| Promoción (Q, R, B, N) | VERIFIED | Núcleo y BoardInteraction; UI en dispositivo pendiente |
| Perft inicial d5 | VERIFIED | 4 865 609 nodos |
| Kiwipete d3 | PLANNED | Solo d1–d2 (48 / 2 039) |
| Regla de 50 movimientos | VERIFIED | Umbral 100 halfmoves; mate prioritario |
| Repetición triple | VERIFIED | Identidad por posición, turno, enroque y ep legal |
| Material insuficiente | VERIFIED | Regla conservadora documentada |
| PGN básico | VERIFIED | Partida de la Ópera hasta mate y round-trip |
| PGN completo | VERIFIED | Variantes anidadas, NAG y comentarios |
| Reloj (tiempo inicial + incremento) | VERIFIED | Descuento, incremento, bandera y parada |
| Sesión de partida | VERIFIED | SAN/UCI, resultados automáticos y bandera |
| Guardado y reanudación | VERIFIED | Formato MDVSAVE1 + FileGameStore atómico |
| Historial local básico | VERIFIED | Listar y borrar; sin filtros |
| Lógica de tablero | VERIFIED | Toque/arrastre, selección, captura y promoción |
| App Android jugable | VERIFIED | Dispositivo: e2e4, reinicio, deshacer; Robolectric 3/3 |
| Reloj en la interfaz | VERIFIED | 5+3, incremento y congelación al terminar |
| Jaque y mate en dispositivo | VERIFIED | Mate del loco por toques reales |
| Marca y créditos | VERIFIED | Mishifu |
| Icono de app | PARTIAL | Empaquetado y referenciado; sin revisión visual |
| Apariencia general | PARTIAL | Jerarquía UI verificada; sin revisión de píxeles |
| Promoción en dispositivo | PLANNED | Verificada solo en pruebas |
| Cliente UCI | VERIFIED | Handshake, go, info, bestmove, stop, proceso real falso |
| Integración UCI con motor real | PARTIAL | Canal probado; falta binario de motor |
| Activación en la app | PLANNED | Núcleo criptográfico listo; UI/Keystore pendientes |
| Activación privada (6B) | PARTIAL | Falta CLI del propietario, Keystore y UI |
| Cifrado de respaldos MDVKEY1 | BLOCKED | Requiere Argon2id + XChaCha20-Poly1305 auditados |

---

## 7. Funcionalidad de la app Android

- Tablero 8×8 dibujado con coordenadas, resaltado de selección y último movimiento,
  indicador de jaque y puntos de jugadas legales.
- Movimiento por toque y por arrastre.
- Validación completa de reglas por `:chess-core` (incluidas promociones).
- Partida local de dos jugadores (pass-and-play).
- Reloj 5 minutos + 3 segundos por jugada, visible y congelado al terminar.
- Deshacer y nueva partida.
- Estado: turno, jaque, mate, ahogado, 50 movimientos, material insuficiente y
  repetición triple.
- Persistencia de jugadas en SharedPreferences y restauración al reabrir.
- Créditos visibles en la interfaz.

Limitaciones conocidas:

- Promoción no ejercitada aún en dispositivo.
- Apariencia no revisada píxel a píxel.
- El reloj se reinicia al deshacer o restaurar la app (decisión de la muestra).
- La activación privada no está integrada en la UI.

---

## 8. Comandos

```bash
# Build (requiere JDK 21+ y Android SDK configurados en local.properties)
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew test

# Instalar en dispositivo conectado por ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n mdv.chess.app/.MainActivity
```

---

## 9. Evidencia de pruebas

```text
tools\test.ps1                       exit 0; 75 tests found, 75 successful, 0 failed
gradle test                          BUILD SUCCESSFUL
gradle :app:testDebugUnitTest         BUILD SUCCESSFUL; Robolectric 3/3
gradle :app:assembleDebug             BUILD SUCCESSFUL (~21 s incremental)
Perft inicial                        d1=20 d2=400 d3=8902 d4=197281 d5=4865609
Kiwipete                             d1=48 d2=2039
Dispositivo Android (API 36)           e2e4 por toque, persistencia tras force-stop, deshacer
Mate del loco en dispositivo           f2f3,e7e5,g2g4,d8h4 -> "Jaque mate - Ganan negras"
Reloj tras el mate                     congelado (mismos tiempos a +2s y +7s)
Créditos en dispositivo                "Mishifu"
```

---

## 10. Licencias

### Código propio

MDV Chess — Apache-2.0. Texto en `LICENSE`; créditos en `NOTICE`; SPDX en los `.kt`.

### Empaquetado en el APK

| Artefacto | Versión | Licencia |
|---|---|---|
| androidx.appcompat:appcompat | 1.7.0 | Apache-2.0 |
| kotlin-stdlib | 2.5.0 | Apache-2.0 |

### Herramientas de desarrollo (no distribuidas)

Kotlin compiler 2.5.0 (Apache-2.0), JUnit 6.1.3 (EPL-2.0), Temurin JDK 25
(GPL-2.0 con Classpath Exception), Gradle 9.9.4 (Apache-2.0), Android SDK
(Android SDK License), AGP 9.5.3 (Apache-2.0), Kotlin Gradle Plugin 2.5.0
(Apache-2.0).

### Pruebas Android (no empaquetadas)

Robolectric 4.18.1 (MIT), androidx.test:core 1.7.0 (Apache-2.0), JUnit 4.13.2
(EPL-1.0).

### Datasets

Ninguno.

### Política y obligaciones

Solo se aceptan Apache-2.0, MIT, BSD-2-Clause o BSD-3-Clause tras auditoría.
Antes de un release hay que completar `THIRD_PARTY_NOTICES.md`; si se integra
Stockfish (GPL) deben cumplirse las obligaciones de código fuente.

---

## 10a. Auditoría de reutilización

No se incorporó código externo al proyecto. Las únicas descargas son herramientas
oficiales de desarrollo (Kotlin, Gradle, Android SDK, JUnit, Robolectric), registradas
en la sección de licencias. Ningún candidato queda en estado CANDIDATE/PENDING/APPROVED.

---

## 11. Seguridad

- La app **no** solicita `android.permission.INTERNET`.
- Núcleo de activación Ed25519 implementado y probado: desafío canónico con nonce,
  autorización firmada ligada a producto, protocolo, instalación y nonce, caducidad y
  prueba de posesión.
- La clave privada de emisión **nunca** debe estar en el APK ni en el repositorio; no
  se ha generado ninguna clave de producción.
- El cifrado de respaldos del emisor (MDVKEY1) sigue bloqueado hasta auditar
  Argon2id y XChaCha20-Poly1305.
- No se muestran sistemas de seguridad simulados en la app.

---

## 12. Bloqueos y riesgos

- **Promoción en dispositivo:** pendiente de ejercitar en dispositivo.
- **Revisión visual:** requiere revisión humana.

- **Motor UCI real:** no hay binario de motor.
- **Cifrado de respaldos:** dependencia criptográfica pendiente de auditoría.
- **Rendimiento:** `legalMoves()` copia el tablero; optimizable.

---

## 13. Siguiente paso

Verificar la promoción en dispositivo (diálogo y elección de pieza) y revisar
visualmente el tablero. Después: integrar la pantalla de activación privada en la app.
