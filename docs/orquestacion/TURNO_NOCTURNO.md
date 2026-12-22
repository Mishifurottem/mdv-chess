# Turno nocturno · 2026-12-21 → 2026-12-22

**Ventana:** 23:25 → 04:25 (5 h). El usuario duerme; trabajo autónomo **sin push a GitHub**.

## Reglas de convivencia

- **Builds serializados:** todo `./gradlew` se ejecuta dentro de
  `flock -w 900 /tmp/opencode/gradle.lock ./gradlew …` con `JAVA_HOME` al JDK 21.
  Nunca dos builds a la vez (máquina de 7,5 GB compartida).
- **Propiedad de archivos:** rework → `ui/theme`, `ui/components`, `ui/screens`,
  `res/`; camada → `ui/cats` y `CatsSection`; rendimiento → `MainActivity` y
  prefetch; motor C++ → `mdv-chess-engine-lab/`.
- Un commit por unidad, en español. Sin push.
- Si un agente se bloquea, se declara y se sigue con otra unidad.

## Frentes activos

| Frente | Sesión | Misión de la noche |
|---|---|---|
| Rework botánico | `ses_d6520c…` | Cerrar F2 (docs + tokens) y pasar a F3 (Dark/White Botanical) |
| La camada | `ses_d657…` | Deuda de Room en `CatsSection` + medición de animaciones en release |
| Rendimiento UI | `ses_d646…` | Análisis de framestats + una unidad con medición antes/después |
| Motor C++ | `ses_d63b86…` | Baseline compilable, perft exacto, benchmark y experimentos PSEE/taint |
| Video promocional | `ses_d6523…` | Pendiente por decisión del usuario (sin material) |

## Automatizaciones

- `aut_29c45f4470016rBi8eOo794TQ4` — supervisión cada 30 min.
- `aut_29c45f44f001wjsRJetqVwrvA2` — cierre a las ~03:42.

## Entregable del cierre

APK release firmado e instalado, suite instrumentada y mediciones de
arranque/frames, más `INFORME_NOCTURNO.md` con commits, resultados y pendientes.
