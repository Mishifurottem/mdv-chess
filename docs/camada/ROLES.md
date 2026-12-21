# Roles · La camada

Regla común: **nadie empieza una tarea sin un plan escrito** (aunque sean 3 líneas
en `ACTIVITY_LOG.md`). Los planes de diseño e implementación pasan por QA antes
de tocar código.

| Rol | Perfil | Responsabilidades | Entregables | No puede |
|---|---|---|---|---|
| **Orquestador** | Agente principal de OpenCode | Descompone, delega, integra, mantiene el track y decide lo reversible | `PLAN.md`, `ACTIVITY_LOG.md`, código integrado | Cambiar la UI de producción sin aprobación; tocar datos del usuario |
| **Diseño de experiencia** | UX/visual felino-botánico | Estados, capas, paletas, tiempos, accesibilidad, tono | `DESIGN.md`, previews de referencia | Aprobar assets sin licencia |
| **Ingeniería Compose** | Animación y render | Componibles, primitivas de animación, geometría vectorial, previews | Código en `ui/cats/render/` | Añadir dependencias de runtime |
| **Rendimiento y assets** | Perfil de gama baja | Tiers, presupuesto de partículas, fallback de blur, peso del APK, licencias | `ASSETS.md`, funciones puras de tier | Empaquetar material `BLOCKED` |
| **QA de plan** | Revisor independiente | Comprueba que el plan sea el mínimo valioso: alcance, riesgo, testabilidad, criterios de aceptación | `QA_PLAN_REVIEW.md` | Implementar o editar código |
| **QA de implementación** | Revisor independiente | Tests, previews, build, dispositivo, regresión, accesibilidad | `QA_REPORT.md` | Cambiar el diseño para “hacerlo pasar” |
| **Registro y documentación** | Cronista | Decisiones, lecciones, enmascarado de datos, trazabilidad | `DECISIONS.md`, `LESSONS.md`, entradas en `docs/agent-lessons.md` | Borrar lecciones previas |
| **Product Owner** | Usuario | Aprueba alcance y las decisiones abiertas de `DECISIONS.md` | Respuestas | — |

## Flujo de handoff

```
Product Owner → Orquestador → (Diseño ∥ Rendimiento) → QA plan → Ingeniería → QA implementación → Orquestador → Product Owner
```

## Enmascarado de datos (obligatorio)

- Rutas personales: `<WORKSPACE>` o `~/…`, nunca el nombre de usuario completo.
- Seriales de dispositivo: prefijo corto + `…` (`324651…`).
- Nunca se leen ni registran `local.properties`, keystores, contraseñas ni APKs firmados.
- En capturas: se recortan o difuminan datos personales antes de commitearlas.
