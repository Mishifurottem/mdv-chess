# Contribuir

Gracias por querer ayudar con ZYVRAX. El proyecto lo mantiene una sola persona,
ZYVRAX (Osis), y las colaboraciones son voluntarias y bienvenidas.

## Reportar un error

Abre un [Issue](https://github.com/Mishifurottem/mdv-chess/issues) con la plantilla
de error e incluye:

- Versión de la app (`Ajustes → Acerca de` o el nombre del APK, p. ej. `v9`).
- Modelo de dispositivo y versión de Android.
- Pasos para reproducirlo.
- Qué esperabas y qué ocurrió.
- Log o captura si es posible.

## Proponer una funcionalidad

Abre un Issue describiendo:

- El problema que resuelve.
- Cómo te imaginas la solución.
- Alternativas consideradas.

Ten en cuenta la filosofía del proyecto (ver [docs/ABOUT.md](docs/ABOUT.md)):
funcionamiento local, sin cuentas y sin servicios remotos.

## Enviar sugerencias

Los comentarios cortos también son bienvenidos en Issues. Las críticas
constructivas ayudan a mejorar.

## Pull requests

1. Haz un fork y crea una rama descriptiva.
2. Mantén el cambio enfocado (un tema por PR).
3. Ejecuta las pruebas:
   ```sh
   ./gradlew :app:testDebugUnitTest
   ```
4. Añade pruebas cuando cambies lógica.
5. No incluyas keystores, contraseñas, APKs ni datos personales.
6. Describe el cambio y su motivación en el PR.

Revisaré los PRs cuando pueda; la respuesta puede tardar.

## Licencias

ZYVRAX se distribuye bajo **Apache-2.0** ([LICENSE](LICENSE)). Al contribuir,
aceptas que tu aporte se distribuya bajo la misma licencia. Si añades código o
recursos de terceros, indica su licencia y actualiza
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) si corresponde.

## Compilar (desarrollo)

Requisitos: JDK 17+, Android SDK 36 y una conexión de red solo para descargar dependencias de Gradle la primera vez.

```sh
./gradlew :app:assembleDebug        # APK de depuración
./gradlew :app:testDebugUnitTest    # pruebas unitarias
```

La app resultante está en `app/build/outputs/apk/debug/app-debug.apk`.

## Código de conducta

Sé respetuoso. Los Issues y PRs ofensivos, spam o con acoso se cerrarán.
