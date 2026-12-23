---
name: Plant UI
description: Estilo visual botánico y animación stop-motion para la interfaz de ZYVRAX. Usar al diseñar pantallas, transiciones, hojas/plantas o al pedir conceptos creativos para la UI.
---

# Plant UI: estilo botánico + stop-motion

## Principios visuales

- **Orgánico y asimétrico**: nada perfectamente centrado ni simétrico; tallos con
  curvas, hojas a distinta escala y rotación.
- **Crecimiento**: los elementos brotan (tallo se alarga, hoja se despliega) en
  lugar de aparecer.
- **Reposo vivo**: siempre hay una oscilación sutil (viento), incluso en idle.
- **Stop-motion**: imperfección deliberada. 10-12 fps percibidos, "boil" de 2-3
  frames, pequeños saltos sin interpolación perfecta.
- **Emoción**: hojas y plantas comunican estado (contento, curioso, alerta,
  dormido, orgulloso tras una buena jugada).

## Creatividad "fuera de lo lógico"

Cada petición creativa entrega **tres conceptos**:

1. **Seguro**: lo esperable, bien ejecutado (una enredadera que crece).
2. **Atrevido**: mezcla inesperada pero legible (una hoja que se convierte en peón).
3. **Surrealista**: rompe la lógica (raíces que conectan pantallas, planta
   carnívora que "muestra" la jugada, flor que parpadea como el gato).

Ideas de partida: monstera que abre un panel, helecho que se enrolla al cerrar,
suculenta que rebota al tocar, bonsái que reacciona a la partida, hoja que se
marchita cuando pierdes una pieza.

## Animación en Compose, sin librerías nuevas

- `animateFloatAsState` / `Animatable` para estados; `spring(dampingRatio alto)`
  para amortiguación orgánica.
- `rememberInfiniteTransition` + `keyframes` para idle (viento).
- Crecimiento escalonado con `keyframes` (segmentos discretos, no lineal).
- **Efecto stop-motion**: cuantizar el tiempo:
  `val stepped = floor(t * 12f) / 12f` dentro de un `Easing { f -> ... }`
  personalizado o al calcular la fase en `graphicsLayer`.
- Dibujo de hojas con `Canvas` + `Path`; rotación/escala por segmento.
- Animar solo `graphicsLayer` (scale, translation, alpha, rotation): nunca
  propiedades de layout.
- Sin allocaciones por frame: reutilizar `Path` y buffers en el `draw`.

## Pipeline de assets

1. Boceto del concepto (papel o SVG).
2. Preferir **vector** (Compose/Canvas o drawable) antes que secuencias de frames.
3. Si hace falta secuencia: WebP/PNG optimizado, pocos frames, reutilizados.
4. Probar en dispositivo: fluidez, batería y peso del APK.

## Recursos

Leer `references/recursos.md` (herramientas, assets y referencias con su licencia).

## Checklist de entrega

- [ ] ¿Respeta "reducir movimiento" (accesibilidad)?
- [ ] ¿Es vectorial o ligero (sin engordar el APK)?
- [ ] ¿Fluido en dispositivo físico?
- [ ] ¿Encaja con el gato, las piezas y el tono de ZYVRAX?
- [ ] ¿Incluye variante de reposo (idle)?
- [ ] ¿Se puede implementar sin dependencias nuevas de runtime?
