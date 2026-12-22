# Revisión de movimiento · retrato integrado

**Base:** skill `motion-compose` (listón Emil Kowalski) + tokens de `MOTION.md`
**Alcance:** retrato de La camada en la pestaña Gatos y prototipo.
**Veredicto:** **APROBAR** con observaciones de calibración.

## Puerta y propósito

- Frecuencia: ambiente de colección (ocasional), no una acción de 100+/día.
  Correcto animar.
- Propósito: indicar estado (conocido/sellado), dar vida al personaje y
  *delight* en el reveal. Nombrable en una palabra.
- El estado se entiende **congelado**: forma + texto + candado, no solo color.

## Ingredientes

| Aspecto | Implementación | Veredicto |
|---|---|---|
| Herramienta | Un reloj `rememberInfiniteTransition` + drivers puros + `Animatable` para el reveal | Correcto: el reloj se pausa fuera de pantalla |
| Propiedades | Solo `graphicsLayer` y lectura en `Canvas` | Correcto: sin medidas ni colocación |
| Entrada | Escala 0,94 → 1, nunca `scale(0)` | Correcto |
| Curva | `easeInOut` por beat; pop con keyframes | Aceptable para una secuencia coreografiada |
| Duración | Reveal 1.200 ms (5 beats) | **Observación:** excede el token `reveal` (520 ms); justificado por el brief, revisable |
| Stagger | 70 ms, tope 350 ms | **Observación:** el token sugerido es 24 ms; el tope evita una cola larga |
| Springs | No se usan en el reveal; el “rebote” viene del overshoot del pop | Aceptable: es un beat, no una interacción |

## Accesibilidad y pausa

- Movimiento reducido = switch ∨ escala del sistema 0 ∨ preview estático.
- En reducido: fade de 180 ms, sin eventos, sin partículas, sin parallax.
- Fuera de pantalla: el reloj se destruye por visibilidad (`derivedStateOf`) y las
  tarjetas no animadas del presupuesto son estáticas.
- **Observación baja:** no hay pausa explícita por ciclo de vida
  (`Lifecycle.State.RESUMED`); el chorerographer de Android deja de producir
  frames en segundo plano, pero si la tarjeta se usa en más contextos conviene
  añadirla.

## Lista de revisión

| Nunca | Estado |
|---|---|
| `tween` sobre estado que se dispara rápido | No aplica |
| `scale(0)` de entrada | Cumple |
| `easeIn` en entrada | Cumple (ease-in-out) |
| Animar tamaño, padding u offset dp | Cumple |
| `rememberInfiniteTransition` sin pausa | Cumple en pantalla; falta lifecycle explícito |
| Leer estado animado en composición | Cumple |
| `listOf()`, `Path()` en draw | Cumple: memorizados; `Offset`/`Size`/`Color` son value classes sin allocación de heap |
| Todo entrando a la vez | Cumple: stagger |
| `remember` sin clave para `Animatable` | Cumple |
| Duración > 300 ms sin motivo | Justificado como secuencia de beats |
| Animación en acción de 100+/día | No aplica |
| Sin movimiento reducido | Cumple |

## Observaciones (no bloquean)

1. **Reveal largo:** si la sensación es lenta, recortar `LIFE`/`CHROME` antes que
   el bloom; el color ya está a 800 ms.
2. **Stagger:** 70 ms es expresivo; para una grilla llena puede bajar a 32–40 ms.
3. **Ciclo de vida:** añadir pausa explícita si el host deja de ser una pantalla
   activa.
4. **Medición:** la captura de rendimiento se hizo con `animator_duration_scale
   = 0,5`; la escala 0 está cubierta por lógica y tests, no por esa medición.

## Evidencia de rendimiento

Ver [`PERF_GATOS.md`](PERF_GATOS.md): 975 frames, 0 % jank moderno, frame p95
19 ms, draw p95 14,1 ms, GPU p95 5 ms. El coste está en el dibujo, no en la
composición.
