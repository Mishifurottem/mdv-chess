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
