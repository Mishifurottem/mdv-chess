# Sistema de movimiento · MDV Motion

**Estado:** BORRADOR F2 · pendiente de G2.
**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4`.
**Contexto:** Q1 sin vídeo de referencia; Q5 temas aditivos; Q7 dispositivo
disponible para QA posterior; Q10 no se toca el arranque.

**Regla:** este documento describe el movimiento que se implementará en F5.
No hay animación nueva en la app todavía.

---

## 1. Principios

1. **Propósito.** Cada animación comunica algo: jerarquía, causa-efecto, progreso
   o descanso. Si no comunica, no existe.
2. **Jerarquía.** El feedback interactivo es inmediato (< 100 ms); las
   transiciones de estructura duran 180–320 ms; el ambiente vive en 8–20 s.
3. **Interrumpible.** Ninguna animación bloquea un gesto: el estado nuevo toma
   el relevo desde el valor actual.
4. **Barato por diseño.** Solo `graphicsLayer` y `Canvas`; nunca propiedades de
   layout. Cero allocaciones dentro del dibujo.
5. **Respetuoso.** Escala de animación del sistema, preferencia propia, ahorro de
   batería y movimiento reducido mandan sobre el diseño.
6. **Stop-motion con intención.** La imperfección cuantizada se usa en lo
   ambiental y lo botánico; el feedback táctil se siente fluido, no “frameado”.

---

## 2. Tokens

| Token | Valor | Uso |
|---|---|---|
| `instant` | 80 ms | Cambio de color/alpha mínimo. |
| `fast` | 140 ms | Press, hover, salida de tooltip. |
| `base` | 220 ms | Transición estándar de panel/pestaña. |
| `slow` | 380 ms | Entrada de héroe, diálogo, reveal medio. |
| `reveal` | 520 ms | Reveal de gato / desbloqueo. |
| `ambientCycle` | 6 000–12 000 ms | Viento, respiración de planta. |
| `quantum` | 1/12 s (83,3 ms) | Paso de stop-motion ambiental. |
| `stagger` | 24 ms | Retardo entre ítems de lista (máx. 6). |

Easings:

| Token | Curva | Uso |
|---|---|---|
| `standard` | Cubic(0.2, 0, 0, 1) | Casi todo. |
| `emphasized` | Cubic(0.05, 0.7, 0.1, 1) | Entradas de héroe/diálogo. |
| `organic` | spring(damping 0.72, stiffness 320) | Selección, gato, hoja. |
| `settle` | FastOutSlowIn | Tablero y desplazamientos. |
| `linear` | Linear | Progreso determinado, reloj. |

---

## 3. Inventario de interacciones (contrato para F5)

### 3.1 Feedback

| Acción | Animación | Especificación |
|---|---|---|
| Pulsar botón | escala + capa de estado | 1 → 0.98 en `fast`; al soltar spring a 1. |
| Seleccionar pill | color + escala | color `fast`; escala 0.97 → 1 con `organic`. |
| Toggle | pulgar + color | pulgar 180 ms `standard`; color `fast`. |
| Fila de lista | fondo de estado | 140 ms; sin desplazamiento de layout. |
| Copiar / guardar | check + pulso | check se dibuja 260 ms; escala 1 → 1.03 → 1 300 ms. |
| Error de jugada | shake corto | ±4 dp, 3 ciclos, 260 ms; luego reposo. |
| Jugada legal | punto de destino | aparece 120 ms; desaparece 100 ms. |
| Deshacer | tablero | crossfade de posición 140 ms; sin slide. |

### 3.2 Navegación y estructura

| Acción | Animación | Especificación |
|---|---|---|
| Cambio de módulo | indicador | punto activo 220 ms `standard`; etiqueta crossfade 160 ms. El carrusel conserva su desplazamiento; no se añade escala a la página (costo alto). |
| Entrada de panel | fade + 6 dp | 180 ms `standard`; salida 120 ms. |
| Diálogo | scrim + superficie | scrim 180 ms; superficie 0.96 → 1 y fade 220 ms `emphasized`. |
| Onboarding | paso | slide 1/3 + fade 260 ms; respeta `welcomeAnimations`. |
| Biblioteca → Análisis | continuidad | el tablero destino conserva posición; sin transición compartida en F5 (evaluar después). |
| Aparición de lista | stagger | 24 ms por ítem, máx. 6; solo en primera composición. |

### 3.3 Arranque

- **No se toca** el calentamiento de 10 s (Q10).
- La transición boot → app existente se conserva; solo se alinea su duración a
  `slow` si G2 lo aprueba.

---

## 4. Movimiento del ajedrez

| Evento | Actual | Propuesta |
|---|---|---|
| Jugada | 220 ms FastOutSlowIn | Conservar. |
| Selección | 190 ms | Conservar; unificar easing a `settle`. |
| Destinos | 210 ms | Conservar. |
| Jaque | 320 ms | Conservar + pulso lento 1,6 s solo mientras hay jaque y la pantalla está visible. |
| Captura | — | La pieza capturada se desvanece 120 ms tras el asentamiento. |
| Promoción | — | Florecimiento de hoja 360 ms `organic` alrededor de la casilla. |
| Flecha de última jugada | instantánea | Trazo progresivo 180 ms; se puede desactivar. |
| Reloj bajo | — | Pulso de opacidad 2 s, sin movimiento de layout. |

Nunca se anima el tamaño del tablero ni las coordenadas.

---

## 5. Movimiento de gatos

| Elemento | Especificación |
|---|---|
| Reveal | 520 ms spring (damping 0.58, stiffness 380) + burst 850 ms. |
| Respiración | Ciclo propio por gato entre 3,6 y 6,4 s; amplitud 0,6 % X / 1,8 % Y. |
| Parpadeo | Intervalo determinista 3–7 s; cierre 90 ms, espera 40 ms, apertura 120 ms; doble parpadeo 25 %. |
| Orejas | Twitch 120 ms cada 6–12 s. |
| Cola | Onda con desfase 1–2 s; amplitud por gato. |
| Cambio de ánimo | Crossfade 300 ms + ajuste de postura. |
| Entrada contextual | Fade + 8 dp en 240 ms; salida 180 ms. |
| Jefe secreto | Shimmer lento 8 s + aparición única; nunca bucle rápido. |

Cada gato tiene semilla propia. No se comparte una animación genérica: se
comparte el sistema, no el resultado.

---

## 6. Movimiento botánico

- Crecimiento por scroll: se conserva el actual, cuantizado a 24 pasos.
- Viento: fase por capa (marco, tallo, hoja), amplitud 1–3°, ciclo 6–12 s,
  **cuantizado a 12 fps** (efecto stop-motion).
- Polen / partículas: máximo por tier; posiciones precalculadas; sin `sin()`
  por partícula si se puede cachear.
- Aparición de planta al entrar la página: crecimiento escalonado por segmentos.
- Movimiento reducido: planta completa y estática (no vacía).

---

## 7. Reglas de rendimiento

1. Solo `Modifier.graphicsLayer` o dibujo en `Canvas`; nunca `offset`, `size`,
   `padding` animados.
2. El estado animado se lee **en dibujo o en graphicsLayer**, no en composición.
3. Cero `Path()`, `listOf()`, `Offset` nuevos dentro del draw.
4. Una `rememberInfiniteTransition` por elemento visible animado como máximo.
5. Presupuesto por dispositivo (tier) para partículas y tarjetas animadas.
6. Pausa al salir de pantalla (`LazyListState` visible), al pasar a segundo plano
   (`Lifecycle.State.RESUMED`) y con movimiento reducido.
7. `ANIMATOR_DURATION_SCALE == 0` ⇒ duración 0, no “animación más rápida”.
8. Medición en release en dispositivo, no en debug.

---

## 8. Movimiento reducido y modo congelado

**Preferencia efectiva** = escala del sistema == 0 **o** ajuste “Movimiento
reducido” de la app **o** ahorro de batería (si G2 lo aprueba).

Con movimiento reducido:

- Sin viento, partículas, respiración ni parpadeo continuo.
- Transiciones a crossfade ≤ 120 ms.
- Tablero: jugada a 80 ms o instantánea.
- Los cambios de estado siguen siendo visibles por color/forma.

**Modo congelado (QA):** ajuste de desarrollo (`UiFeatures` o extra de intent)
que fija todas las animaciones en un instante determinista (t = 0,35 del ciclo).
Permite capturas y `uiautomator` sin “could not get idle state” (lección
2026-12-21). Nunca activo en release para el usuario.

---

## 9. Arquitectura prevista (F5)

```
ui/motion/
├── MdvMotion.kt          tokens (durations, easings, quantize)
├── MdvMotionEnabled.kt   local + preferencia + ciclo de vida
├── SteppedClock.kt       reloj cuantizado 12 fps reutilizable
├── MdvPress.kt           modifier de pulsación físico
├── MdvTransitions.kt     enter/exit de panel, diálogo, lista
└── MotionPreview.kt      catálogo estático (debug)
```

Dependencias: ninguna nueva. Todo con Compose Animation y Canvas ya presentes.

---

## 10. Criterios de aceptación (G5)

- [ ] Reduce-motion apaga ambiente y partículas; la UI sigue siendo comprensible.
- [ ] Modo congelado produce capturas estables.
- [ ] Sin allocaciones por frame en bucles de dibujo (revisión de código).
- [ ] Sin vídeos ni GIF en la app.
- [ ] 60 fps objetivo en gama media; sin frames > 32 ms en release en los recorridos críticos.
- [ ] Pausa verificada en segundo plano y fuera de pantalla.
- [ ] Cada microinteracción tiene propósito documentado en este archivo.

---

## 11. Pendiente de G2

1. Aprobar tokens y jerarquía.
2. Elegir si el arranque ajusta su transición (sin tocar el calentamiento).
3. Aprobar el set de microinteracciones (o recortar para el primer corte).
4. Aprobar el modo congelado como herramienta de QA.
