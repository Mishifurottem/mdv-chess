# Sistema visual felino · La camada viva

**Estado:** BORRADOR F2 · pendiente de G2 y de coordinación con la sesión de la camada.
**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4`.

**Decisiones de G1 aplicadas:** Q2 nombres visibles actuales (los de la orden son
alias internos); Q3 doce = 11 del roster + jefe secreto; Q4 Mopa diferido con
gancho; Q8 retratos vectoriales propios.

**Límite de coordinación:** `ui/cats/**` pertenece a la sesión activa de “La
camada”. Este documento es un borrador de diseño; **no edita** esos archivos.
La integración (F6) requiere que su track cierre o un acuerdo explícito.

**Base existente:** núcleo de datos en `data/characters/` (11 gatos, 5 perillas,
6 emociones, jefe secreto, persistencia Room), prototipo de retratos y reveal en
`ui/cats/` (otra sesión), pestaña de producción `CatsSection` con retratos de
rectángulos.

---

## 1. Objetivo

Que cada gato se sienta **un individuo**, no una animación genérica repetida:

- identidad visual propia (paleta, marcas, postura);
- reposo vivo (respiración, parpadeo, orejas, cola) con ritmo propio;
- estados emocionales legibles;
- apariciones contextuales que acompañan sin estorbar;
- memoria individual aislada (ya existe en Room);
- rendimiento acotado por dispositivo.

---

## 2. Canon actual (Q2 + Q3)

| id | Nombre visible (código) | Alias en la orden | Especialidad | Marcado |
|---|---|---|---|---|
| `rulo` | Hyper | Rulo | Juguetón | Tabby |
| `chismoso` | Michis Moso | Chismoso | Charlatán | Tabby |
| `noctis` | Chucho | Noctis | Sigiloso | Máscara |
| `cheto` | Cheto | Cheto | Tramposo | Parches |
| `tamal` | Mr. Albóndiga | Tamal | Somnoliento | Liso |
| `rubico` | Pi Signo | Rúbico | Analista | Parches |
| `tostada` | Melocotón | Tostada | Relajada | Tabby |
| `copito` | Nieves | Copito | Tierno | Liso |
| `turbo` | Pin Pon | Turbo | Impulsivo | Tabby |
| `sardina` | El Babas | Sardina | Escurridiza | Moteado |
| `mopa` | Copi | Mopa | Ordenada | Calicó |
| `apocalypse` | Bola de Pelos del Apocalipsis | (jefe) | Extraordinario | Propio |

**Regla:** la UI usa el nombre visible actual; los alias de la orden solo viven
en documentación interna. Un cambio de nombres sería otra decisión del usuario.

**Doce = 11 + jefe.** El jefe no está en `CatRoster`, no se presenta en la
primera sesión y solo aparece al cumplir las condiciones de `SecretBoss`.

---

## 3. Perfil visual por gato

```
CatVisualProfile(
  id, displayName,
  palette,          // CatPalettes + paleta propia del jefe
  breathPeriodMs,   // 3600..6400, propio
  blinkCadence,     // intervalo base y variación
  earTwitch,        // probabilidad y ritmo
  tail,             // amplitud, velocidad, desfase
  poseWeights,      // reposo / curioso / atento / dormido
  presenceWeight,   // 0..1, cuánto tiende a aparecer
  anchors,          // zonas preferidas (margen, panel, nido)
  moodBias,         // qué estado visual favorece
  special,          // NONE | MIRROR (Mopa) | EXTRAORDINARY (jefe)
)
```

Reglas:

- Se comparte el **sistema**, no el resultado: semilla y perfil propios.
- Los valores concretos son `DEFAULT_TUNABLE`: se calibran con previews y QA.
- Nada de assets nuevos: se usan los retratos vectoriales (`CatPortrait`) y las
  paletas existentes; el jefe recibe una paleta propia.

---

## 4. Personalidad de movimiento (borrador)

| Gato | Ritmo | Rasgo dominante | Presencia |
|---|---|---|---|
| Hyper | Rápido, curioso | Cola muy activa; se acerca al tablero | Alta |
| Michis Moso | Medio, reactivo | Orejas y mirada; se asoma desde paneles | Alta |
| Chucho | Lento, sigiloso | Ojos entrecerrados; sombras; aparece de noche | Media |
| Cheto | Confiado | Posturas amplias; se planta en el borde | Media |
| Mr. Albóndiga | Muy lento | Respiración larga; se aplana y duerme | Baja |
| Pi Signo | Quieto | Mirada fija; casi no parpadea | Baja |
| Melocotón | Relajado | Estiramientos; se acomoda en curvas | Media |
| Nieves | Suave | Se acerca cuando hay errores; parpadeo lento | Media |
| Pin Pon | Muy rápido | Zoomies cortos; se mueve en ráfagas | Alta |
| El Babas | Esquivo | Aparece y desaparece rápido; mirada lateral | Baja |
| Copi | Ordenado | Se sienta simétrico; cola quieta | Media |
| Bola de Pelos | Extraordinario | Aparición única, shimmer lento, escala mayor | Mínima |

---

## 5. Emociones persistidas → estados visuales

No se cambia el esquema de la base: se mantienen las 6 emociones actuales
(`CALM`, `HAPPY`, `EXCITED`, `FRUSTRATED`, `SLEEPY`, `FOCUSED`). Los estados de la
orden se resuelven como **capa de presentación**:

| Emoción persistida | Estado visual | Lectura |
|---|---|---|
| `CALM` | “aburrido” / “ignorándote” | Mirada perdida, cola baja, parpadeo lento. |
| `HAPPY` | “ronroneando” | Ojos cerrados, respiración rítmica, amasar. |
| `EXCITED` | “zoomies” | Orejas altas, cola rápida, rebote corto. |
| `FRUSTRATED` | “erizado” / “a la defensiva” | Orejas atrás, pelo erizado, cola tensa. |
| `SLEEPY` | “dormido” | Acurrucado, respiración muy lenta. |
| `FOCUSED` | “alerta” | Quieto, orejas adelante, ojos abiertos. |

La personalidad modula cuál de las dos variantes se elige (p. ej. `CALM` en
Hyper = “ignorándote” con cola juguetona; en Pi Signo = “aburrido” inmóvil).

---

## 6. Director de presencia

Reglas duras:

1. **Máximo 1 gato** fuera de la colección a la vez.
2. **Nunca** en Ajustes, diálogos, onboarding, arranque ni sobre el tablero activo.
3. **Nunca** tapa un control o dato: solo anclas de margen, borde de panel o
   estados vacíos.
4. **Cooldown:** tras salir, al menos 2 cambios de módulo o 3 minutos de sesión.
5. **Tope por sesión:** máximo 6 apariciones; configuración 0..6.
6. **Sin interacción por defecto:** el gato no captura el toque (Canvas sin
   `pointerInput`); si G2 quiere reacción al toque, se diseña un área mínima de 48 dp.
7. **Peso por personalidad:** Pin Pon e Hyper aparecen más; Mr. Albóndiga y Pi Signo, menos.
8. **Memoria de solo lectura:** lee `cat_memory` y ánimo; no escribe CORE.
9. **Silencio en movimiento reducido:** sin idle continuo; solo aparece estático.
10. **Una vez por pantalla:** si ya hay gato en Inicio, no hay otro en Biblioteca.

Se implementa como `CatPresenceDirector` puro (testeable) + host Compose.

---

## 7. Colección (“La camada”)

- Pestaña de producción: usar `CatRevealCard` del sistema propio en vez del
  rectángulo actual.
- 12 entradas: 11 conocidos + jefe sellado (no visible hasta desbloquear).
- Llegada nueva: tarjeta héroe con `leafCut`, nombre, especialidad y descripción.
- Progreso de la camada: barra + “próximo en N partidas”.
- Puntos ciegos: se conserva la sección de auditoría actual.
- **Scroll:** la pestaña vive dentro de `LibrarySection` (Column con scroll). No se
  anida un `LazyColumn` (lección 2026-12-21). Opciones aprobadas: filas por
  `chunked(2)` con `scrollable = false`, o migrar Biblioteca a una sola
  `LazyColumn` en F4. Se decide en G4.

---

## 8. Jefe secreto

- Solo después de las condiciones de `SecretBoss` (nunca primera sesión).
- Aparición única de revelación, tratamiento propio: escala mayor, paleta del
  caos, shimmer lento, partículas de presupuesto HIGH únicamente.
- Después, tarjeta sellada/legendaria en la colección; no participa del director
  de presencia cotidiano.
- Sin pay-to-win, sin moneda, sin compra (regla ya existente).

---

## 9. Mopa espejo (diferido, Q4)

- Gancho reservado: `special = MIRROR`.
- **No se implementa** hasta recibir la especificación del “comportamiento espejo”
  acordado anteriormente.
- Mientras tanto, Mopa usa el perfil normal (ordenada, simétrica).
- Pregunta abierta: ¿espeja la postura del jugador, de otro gato, o del último
  movimiento? No se inventa.

---

## 10. Rendimiento

- Fuera de la colección: **1 gato animado** como máximo.
- Colección: presupuesto de tarjetas animadas por tier (LOW 1 / MID 2 / HIGH 4,
  reutilizando la lógica ya probada de presupuesto de la camada).
- Movimiento reducido: retratos estáticos.
- `LazyColumn` o lista perezosa para liberar tarjetas fuera de pantalla.
- Sin partículas en LOW; sin blur si no es nativo (API ≥ 31).
- El director de presencia no crea gatos en pantallas no visibles.

---

## 11. Archivos previstos (F6)

**Coordinados (no editar hasta acuerdo):**

- `ui/cats/render/*` (retratos, tarjetas, presupuesto).
- `ui/cats/logic/*` (ritmo, patrones).

**Propios:**

- `ui/components/cats/CatPresenceDirector.kt` (nuevo, lógica pura).
- `ui/components/cats/CatVisualProfile.kt` (nuevo).
- `ui/screens/CatsSection.kt` (retrato vectorial + jefe).
- `ui/screens/HomeSection.kt`, `PlaySection.kt`, `LibrarySection.kt` (anclas mínimas).
- `data/characters/*` solo si hace falta un campo visual (no se prevé).
- Tests: `CatPresenceDirectorTest`, `CatVisualProfileTest` (puros).

No se toca el esquema de Room en F6 salvo que el usuario lo apruebe.

---

## 12. Matriz de QA (G6)

- [ ] 11 + jefe con perfil distinguible (test determinista).
- [ ] Cada gato en sus 6 estados visuales (capturas o previews).
- [ ] Ambos temas.
- [ ] Movimiento reducido y modo congelado.
- [ ] Tiers LOW/MID/HIGH.
- [ ] Presencia: máx. 1, cooldown, sin superposición con controles.
- [ ] Memoria por gato aislada (test de aislamiento existente extendido).
- [ ] La pestaña de producción muestra el retrato vectorial.
- [ ] Sin regresiones en la partida contra el bot.

---

## 13. Pendiente de G2 / coordinación

1. Aprobar el mapeo emoción → estado visual.
2. Aprobar reglas de presencia y frecuencia.
3. Confirmar el acuerdo con la sesión de la camada para F6.
4. Recibir la especificación de Mopa.
5. Decidir si la reacción al toque del gato existe o no.
