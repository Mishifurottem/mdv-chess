# Roadmap

Hoja de ruta pública de ZYVRAX. Estados: **PLANNED** · **IN PROGRESS** ·
**IMPLEMENTED** · **VERIFIED** · **BLOCKED** · **DEFERRED**.

`IMPLEMENTED` no significa `VERIFIED`: lo implementado puede no haber sido probado
en dispositivo. El detalle técnico está en [docs/STATUS.md](docs/STATUS.md) y la
estrategia completa en [docs/VISION.md](docs/VISION.md).

## Corto plazo

| Objetivo | Estado |
|---|---|
| Verificar en dispositivo la mdv_chess_v16 gamma (onboarding, boot, temas globales, sets de piezas, Entrenar) | IN PROGRESS (build/tests locales verificados; validación manual pendiente) |
| Verificar en dispositivo reloj personalizado, 13 niveles y flujo de puzzles recomendados | IN PROGRESS (lógica/tests verificados; validación manual pendiente) |
| Ejercitar la promoción en el dispositivo | PLANNED |
| Revisión visual de la interfaz | PLANNED |
| Sincronizar avisos de licencias/atribuciones para fuentes y sets de piezas nuevos | IN PROGRESS |
| Extraer strings de UI a recursos y publicar inglés + español | PLANNED |
| Release firmada desde CI con checksum y SBOM adjunto | PLANNED (requiere decisión: keystore en secretos) |
| Subir cobertura de tests (objetivo 25 %) | IN PROGRESS (13 % actual, umbral CI 10 %) |

## Medio plazo

| Objetivo | Estado |
|---|---|
| Calibrar la fuerza del bot por nivel (Elo aproximado) | PLANNED |
| Ampliar la colección de puzzles (CC0 de Lichess) | PLANNED |
| Mostrar estadísticas por categoría de entrenamiento | PLANNED |
| Exportación cifrada opcional de biblioteca y ajustes | PLANNED |
| Accesibilidad (TalkBack, tamaños de letra) y soporte tablet | PLANNED |
| Traducciones de la interfaz | PLANNED |
| Pruebas automatizadas en CI (GitHub Actions) | VERIFIED (workflow con tests, Kover y SBOM) |
| Publicación en IzzyOnDroid | PLANNED |
| Publicación en F-Droid | BLOCKED (el JAR del núcleo es un binario precompilado sin fuente en el repo) |

## Largo plazo

| Objetivo | Estado |
|---|---|
| Historial de partidas con filtros y búsqueda | PLANNED |
| Apertura de libro / repertorio local | PLANNED |
| Auditoría externa de seguridad | PLANNED |
| Donaciones o patrocinio ético (sin ads ni telemetría) | PLANNED |

## Fuera de alcance

| Idea | Estado |
|---|---|
| Multijugador online, cuentas o nube | DEFERRED (contradice la filosofía *Privacy First* y el funcionamiento local) |
| Anuncios, telemetría o SDK con reporting | DEFERRED (prohibido por principios) |

## Bloqueos

- **F-Droid**: requiere que todo JAR binario provenga de fuente compilada o de un
  repositorio Maven confiable. `app/libs/mdv-chess-core.jar` no cumple; hace
  falta abrir su fuente (decisión del autor) o quedarse en GitHub Releases /
  IzzyOnDroid.
- **Release firmada en CI**: requiere el keystore en secretos de CI (decisión del autor).
