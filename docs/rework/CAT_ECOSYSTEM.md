# Ecosistema felino en producción

**Estado:** plan aprobado para ejecución por unidades · 2026-12-23 · rama `feat/ecosystem-v4`.
**Problema del PO:** las emociones de los gatos no significan nada visible; no hay
reacciones, textos ni selección del gato como rival en Jugar → contra bot.

**Regla base:** el gato acompaña, no estorba (PLAN §3.1). Presencia máxima 1 por
pantalla fuera de la colección, frecuencia acotada y nunca sobre controles.

---

## 1. Selección de oponente (Jugar → contra bot)

- Fila de selección con los gatos del roster **respetando el desbloqueo real**
  (`CatIntroDirector`): en v12 solo Hyper está desbloqueado.
- Los sellados **no se pueden elegir**: se muestran como silueta y etiqueta
  “Sellado · se conocerá jugando”, nunca 11 disponibles.
- El gato elegido decide el rival de la partida; se conserva la elección en
  `AppPrefs` (clave nueva, sin tocar las existentes).
- `CatRival.snapshot(stats)` sigue modulando profundidad/tiempo; el elegido manda
  sobre el rostro y el nombre.

## 2. Emociones con consecuencia

Cada una de las 6 emociones persistidas se traduce en una reacción visible con
**cuatro canales**: pose/expresión del retrato, aura concéntrica, línea de texto y
sonido semántico (resuelto a los SFX existentes; nunca solo color).

| Emoción | Pose | Aura | Sonido |
|---|---|---|---|
| CALM | Relajado | Suave | Ronroneo |
| HAPPY | Juguetón | Cálida | Gorjeo |
| EXCITED | Juguetón | Chispa | Gorjeo |
| FRUSTRATED | Erizado | Tensa | Siseo |
| SLEEPY | Adormilado | Tenue | Suspiro |
| FOCUSED | Concentrado | Fría | Hum |

## 3. Reacciones de partida

Eventos: captura, jaque, mate, tablas, victoria, derrota, promoción y error del
bot. Cada uno dispara reacción + frase corta. Un `MatchReactionDirector` puro
acota la frecuencia (por defecto una reacción cada 4 s) para no molestar.

## 4. Textos

Frases cortas en español como constantes del módulo de datos felino
(`data/characters`), agrupadas y fáciles de reemplazar. Sin lore extenso: una
línea por emoción y una por evento.

## 5. Unidades

1. **F6a · datos puros:** `CatPresence.kt` con emoción → reacción, evento → línea
   y director con enfriamiento + tests JVM. *(esta unidad)*
2. **F6b · Jugar:** selector de rival con desbloqueo real y reacciones en partida
   (texto + retrato). Requiere revisar `git status` de `PlaySection.kt` antes de
   editar y commitear solo esos archivos.
3. **F6c · Biblioteca/Gatos:** mostrar la reacción de la emoción persistida con
   el retrato integrado en `CatsSection.kt` (no en `ui/cats/**`).

## 6. Fuera de alcance

- `ui/cats/**`, `ChessBoard.kt` y `LegalMoves.kt`: son de otras sesiones.
- Nuevos assets de audio o imagen: se reutiliza lo existente.
- Mopa espejo y nombres canónicos: siguen en Q2/Q4.

---

## 7. Variantes de expresión (48 por gato) y especiales (6)

**Estado:** pendiente de confirmación del PO. Propuesta técnica para no bloquear.

### 7.1 Las 48 variantes

Se interpretan como **estados visuales del retrato** (rig), no como 48 dibujos distintos.
Cada gato comparte el mismo rig de La camada; lo que cambia por gato es la
modulación de personalidad (amplitud de gesto, velocidad, paleta de aura).

El rig se compone de **6 ejes** × **8 niveles** = 48 combinaciones nombradas:

| Eje | Niveles |
|---|---|
| Párpado (apertura) | cerrado · entrecerrado · neutro · abierto · sorprendido · guiño · parpadeo · dormido |
| Pupila (dirección) | centro · izquierda · derecha · arriba · abajo · dilatada · contraída · errante |
| Oreja (postura) | relajada · erguida · hacia atrás · aplanada · una arriba · ambas arriba · temblorosa · rotada |
| Inclinación (cabeza) | centrada · ligera izq · ligera der · inclinada · alta · baja · girada · erguida |
| Cola (estado) | quieta · ondulante · erizada · envuelta · extendida · vibrante · caída · levantada |
| Respiración (ritmo) | lenta · normal · rápida · profunda · contenida · entrecortada · ronroneo · jadeo |

Las 48 variantes son **nombres de combinación** (ej. "guiño + pupila dilatada +
orejas erguidas + inclinación ligera + cola ondulante + respiración ronroneo")
que el rig compone a partir de los ejes. Por gato solo cambia la modulación de
personalidad (qué variantes usa más, con qué intensidad).

### 7.2 Los 6 especiales

Estados raros con tratamiento único (prioridad sobre las 48 normales, animación
propia, frase exclusiva):

| # | Especial | Cuándo |
|---|---|---|
| 1 | Zoomies | Racha de 3 capturas seguidas del jugador |
| 2 | Erizado total | El gato recibe jaque mate |
| 3 | Ronroneo profundo | Partida de más de 40 jugadas sin capturas |
| 4 | Defensivo | El jugador come una pieza del gato |
| 5 | Ignorándote | El jugador tarda más de 60 s en mover |
| 6 | Slow blink | El gato gana la partida |

### 7.3 Diálogos

Pendiente de envío del PO. Cuando lleguen, se integran como constantes en
`data/characters` (una línea por emoción, una por evento, una por especial),
sin inventar lore extenso. Los textos de §2 y §3 de este plan son placeholders
reemplazables.

### 7.4 Decisión abierta

- ¿Las 48 son visuales (rig) o diálogos (texto)? Esta propuesta asume visual.
- ¿Los 6 especiales son por gato o compartidos? Esta propuesta asume compartidos.
- Confirmar o corregir antes de implementar F6b/F6c.
