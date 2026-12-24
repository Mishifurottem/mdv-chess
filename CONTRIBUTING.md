# Contribuir a MDV Chess

¡Gracias por tu interés! MDV Chess es un proyecto local-first, offline y privacy-first. Antes de contribuir, lee este documento.

## Requisitos

- JDK 17–21 (probado con 21)
- Android SDK (compileSdk 36, targetSdk 36)
- Gradle 8.11.1 (wrapper incluido)

Consulta `docs/BUILD.md` para instrucciones detalladas.

## Flujo de trabajo

1. **Fork** del repositorio y crea una rama desde `feat/ecosystem-v4` (o la rama activa).
2. **Un commit por unidad de trabajo**, mensaje en español con prefijo: `feat|fix|docs|test|chore`.
3. **Ejecuta Gradle de una tarea a la vez** (máquina con 7.5 GB RAM):
   ```sh
   JAVA_HOME=~/.jdks/jdk-21.0.13.1+2 ./gradlew :app:assembleDebug :app:testDebugUnitTest
   ```
4. **Abre un PR** contra la rama activa. El CI ejecutará los tests automáticamente.

## Reglas del proyecto

- **No tocar** el package `mdv.chess.app`, `applicationId` ni URLs de GitHub.
- **No commitear** secretos, keystores, `local.properties`, APKs ni imágenes sin licencia.
- **No inventar** nombres de personas para la sección "En memoria".
- **No añadir** dependencias de red, analítica ni telemetría.
- **Un commit por unidad de trabajo** — no agrupar cambios no relacionados.
- **Verificar con tests** antes de dar algo por terminado.

## Estilo de código

- Kotlin + Jetpack Compose.
- Seguir los patrones existentes (Mdv primitives, tokens de tema).
- Animaciones: leer `docs/rework/MOTION.md` antes de tocar movimiento.
- Motor de ajedrez: usar el skill `engine-dev` y medir con perft/bench.

## Tests

- Tests unitarios en `app/src/test/`.
- Tests instrumentados en `app/src/androidTest/`.
- Cobertura con Kover: `./gradlew :app:koverHtmlReportDebug`.
- PrivacyManifestTest debe estar en verde (sin INTERNET, sin telemetría).

## Reportar bugs

Usa la plantilla de issue "Bug report". Incluye:
- Versión de la app (nombre + versionCode).
- Dispositivo y versión de Android.
- Pasos para reproducir.
- Comportamiento esperado vs observado.

## Licencia

Al contribuir, aceptas que tu código se licencie bajo Apache-2.0.