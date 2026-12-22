# Sistema de diseño · Jardín de cristal

**Estado:** BORRADOR F2 · pendiente de aprobación en G2.
**Fecha:** 2026-12-21 · **Rama:** `feat/ecosystem-v4`.
**Decisiones de G1 aplicadas:** sin vídeo de referencia (Q1); nombres visibles
actuales (Q2); 12 gatos = 11 + jefe (Q3); Mopa diferido (Q4); temas aditivos (Q5);
5 módulos actuales (Q6); retratos vectoriales (Q8); no borrar el MP4 (Q9); no tocar
el calentamiento de arranque (Q10).

**Alcance:** este documento define tokens y contratos. No modifica la app.
La implementación es F3/F4. Nada aquí se considera aprobado hasta G2.

---

## 1. Concepto

**“Jardín de cristal”: un invernadero de datos.** La naturaleza aporta la forma
(curvas, crecimiento, asimetría, reposo); la tecnología aporta la profundidad
(cristal, retícula, luz medida, precisión de datos). Los gatos aportan
personalidad y escala humana.

La misma composición existe en dos luces:

- **Dark Botanical** · invernadero nocturno: negro verdoso, grafito, hojas que
  atrapan luz fría, cristal translúcido, datos en verde claro.
- **White Botanical** · herbario de día: marfil cálido, salvia, musgo, papel
  prensado, sombras suaves, tinta verde.

Regla de identidad: si se cambia el tema y una pantalla “parece otra app”, el
diseño está mal. Cambia la luz, no la estructura.

---

## 2. Principios

1. **Un sistema, dos luces.** Mismos componentes, mismos roles, misma jerarquía.
2. **La botánica es composición, no stickers.** Márgenes, marcos, crecimiento y
   reposo; nunca hojas sueltas tapando contenido.
3. **Cristal sin mentira.** Translucidez con borde y profundidad; sin blur caro
   por defecto.
4. **Datos legibles.** El texto monoespaciado y las cifras tienen prioridad sobre
   la decoración.
5. **Asimetría controlada.** Formas orgánicas en héroes y paneles; grillas
   rectas para datos.
6. **Nada de Material crudo.** Todo componente visible pasa por el sistema
   propio (o está justificado).
7. **Accesible por defecto.** Contraste, tamaño táctil, escala de fuente,
   semántica y movimiento reducido.

---

## 3. Tokens de color

Los tokens son **roles semánticos**, no nombres de planta suelta. Los valores
viven en un solo archivo (`ui/theme/BotanicalTokens.kt` en F3) y los componentes
nunca escriben hexadecimales.

### 3.1 Núcleo · Dark Botanical

| Token | Hex | Uso |
|---|---|---|
| `background` | `#070B08` | Fondo de app. |
| `surface` | `#0E1510` | Paneles base. |
| `surfaceElevated` | `#162019` | Paneles elevados, diálogos. |
| `glass` | `#121C15` al 70 % | Superficie translúcida (sin blur). |
| `glassBorder` | `#A9C3A2` al 12 % | Borde de cristal. |
| `outline` | `#27352B` | Bordes y separadores (no texto). |
| `text` | `#E9EFE5` | Texto principal. |
| `textMuted` | `#9AAE96` | Texto secundario. |
| `textFaint` | `#6C7A69` | Texto terciario / metadatos. |
| `leaf` | `#8FC47A` | Acento primario (acción, foco, crecimiento). |
| `moss` | `#5F7F52` | Acento secundario profundo. |
| `sage` | `#A9C3A2` | Acento suave / decoración legible. |
| `crystal` | `#9FD8C4` | Acento tecnológico / datos. |
| `amber` | `#D8A751` | Advertencia seria, marcadores de mate. |
| `success` | `#7FA85E` | Éxito. |
| `warning` | `#D8A751` | Advertencia. |
| `error` | `#D96A76` | Error. |
| `onLeaf` | `#0B1508` | Texto sobre `leaf`. |
| `focusRing` | `leaf` | Foco de teclado/accesibilidad. |

### 3.2 Núcleo · White Botanical

| Token | Hex | Uso |
|---|---|---|
| `background` | `#F4F1E8` | Papel cálido. |
| `surface` | `#FBF9F2` | Paneles base. |
| `surfaceElevated` | `#ECE7DA` | Elevados, diálogos. |
| `glass` | `#FFFFFF` al 55 % | Cristal claro (sin blur). |
| `glassBorder` | `#3F6B46` al 14 % | Borde de cristal. |
| `outline` | `#C7CBB4` | Bordes (no texto). |
| `text` | `#23291F` | Tinta verde. |
| `textMuted` | `#5E6656` | Texto secundario. |
| `textFaint` | `#7A8172` | Texto terciario. |
| `leaf` | `#3F6B46` | Acento primario. |
| `moss` | `#5E7F4F` | Acento secundario. |
| `sage` | `#8FA982` | **Solo decoración / formas** (no texto). |
| `crystal` | `#3F6B60` | Acento tecnológico / datos. |
| `amber` | `#8A6414` | Advertencia / mate. |
| `success` | `#4E7A45` | Éxito. |
| `warning` | `#8A6414` | Advertencia. |
| `error` | `#B3263B` | Error. |
| `onLeaf` | `#FFFFFF` | Texto sobre `leaf`. |
| `focusRing` | `leaf` | Foco. |

> `sage` y `outline` del modo claro **no** son colores de texto: no alcanzan
> contraste AA. Se usan en formas, bordes y decoration.

### 3.3 Contraste medido (fórmula WCAG 2.x)

Calculado con la luminancia relativa de los hex anteriores:

| Par | Dark | White | Mínimo |
|---|---:|---:|---|
| `text` / `background` | 16,92:1 | 13,20:1 | AAA |
| `text` / `surface` | 15,83:1 | 14,15:1 | AAA |
| `textMuted` / `background` | 8,36:1 | 5,30:1 | AA (texto normal) |
| `textMuted` / `surface` | 7,82:1 | 4,90:1 | AA |
| `leaf` / `background` | 9,76:1 | 5,46:1 | AA / AAA grande |
| `crystal` / `background` | 12,35:1 | 5,34:1 | AA |
| `amber` / `background` | 9,02:1 | 4,75:1 | AA |
| `error` / `background` | 5,92:1 | 5,71:1 | AA |
| `onLeaf` / `leaf` | 9,20:1 | 6,17:1 | AA / AAA grande |
| `outline` / `background` | 1,54:1 | 1,47:1 | **solo forma** |

En F3 un test JVM recalcula estos pares desde los tokens y falla si bajan de AA.

### 3.4 Capas de estado

Sin colores nuevos: se derivan del rol con alpha.

| Estado | Fórmula |
|---|---|
| pressed | rol al 12 % sobre la superficie |
| hover / focus | rol al 8 % + borde `focusRing` |
| selected | rol al 14 % + borde 1 dp `leaf` |
| disabled | contenido `textFaint` al 55 %; sin acento |
| error | `error` al 10 % de fondo + texto `error` |
| glass | superficie al 70 % (oscuro) / 55 % (claro) + borde de cristal |

---

## 4. Tipografía

Familias **ya presentes** en el repo (OFL), sin fuentes nuevas:

| Rol | Familia | Uso |
|---|---|---|
| Display | Cinzel SemiBold | Títulos de sección y cifras hero. Aporta lectura de herbario. |
| UI / cuerpo | Inter | Todo el texto de interfaz. |
| Datos | JetBrains Mono | Evaluación, reloj, profundidad, nodos, FEN/PGN. |

Escala (sp; respeta la escala del sistema):

| Token | Tamaño / línea | Peso | Uso |
|---|---|---|---|
| `display` | 32 / 38 | 600 | Título de pantalla. |
| `headline` | 24 / 30 | 600 | Cabecera de panel. |
| `title` | 18 / 24 | 600 | Título de tarjeta. |
| `body` | 15 / 22 | 400 | Texto. |
| `bodyStrong` | 15 / 22 | 500 | Énfasis. |
| `label` | 12 / 16 | 500 | Etiquetas, chips. |
| `micro` | 10 / 14 | 600 | Kickers en mayúsculas con tracking 0,8 sp. |
| `data` | 13 / 18 | 400 | Monoespaciado. |
| `dataHero` | 26 / 30 | 600 | Evaluación / reloj. |

Reglas: máximo 3 pesos por pantalla; cifras siempre en mono; títulos en
oración, no en mayúsculas salvo `micro`; nada de textos por debajo de 10 sp.

---

## 5. Forma y profundidad

| Token | Valor | Uso |
|---|---|---|
| `radiusDatum` | 4 dp | Chips de datos, barras. |
| `radiusControl` | 10 dp | Botones, campos, pills. |
| `radiusPanel` | 14 dp | Paneles y tarjetas. |
| `radiusHero` | 20 dp | Un solo elemento héroe por pantalla. |
| `leafCut` | 4 / 18 / 4 / 18 | Forma asimétrica para héroes y llegadas. |
| `border` | 1 dp | Todos los contenedores. |
| `borderAccent` | 1,5 dp | Solo foco o héroe activo. |

Profundidad:

- **Dark:** sin sombras. Borde + resplandor radial muy suave + capas de superficie.
- **White:** sombra ambiental solo en elementos flotantes (diálogo, gato que se
  asoma): `y=6, blur=18, alpha=0.10`.
- **Cristal:** relleno translúcido + borde; **sin `Modifier.blur`** por defecto
  (caro en API < 31 y en gama baja). Si G2 lo aprueba, blur solo en diálogo y
  con fallback.

---

## 6. Espaciado y composición

Base 4 dp.

| Token | Valor | Uso |
|---|---|---|
| `xs` | 4 | Separación interna mínima. |
| `sm` | 8 | Entre elementos relacionados. |
| `md` | 12 | Gap entre tarjetas. |
| `lg` | 16 | Padding de panel. |
| `xl` | 20 | Margen de pantalla. |
| `xxl` | 32 | Separación de bloques. |
| `touch` | 48 | Objetivo táctil mínimo. |
| `contentMax` | 720 dp | Ancho máximo en tablet. |

Composición: cabecera → contenido con scroll → navegación inferior. El héroe va
primero, los datos después, las acciones al final del bloque. Estados vacíos con
la misma estructura que un panel, nunca como texto suelto.

---

## 7. Iconografía

Set propio `MdvIcons` (línea 24 dp, trazo 1,5, `Path` reutilizado):

`inicio`, `jugar`, `analizar`, `entrenar`, `biblioteca`, `ajustes`, `reloj`,
`deshacer`, `girar`, `rendirse`, `tablas`, `pista`, `siguiente`, `atras`,
`gato`, `planta`, `sonido`, `vibracion`, `tema`, `respaldo`, `check`, `cerrar`,
`chevron`, `mas`, `menos`, `alerta`.

Mientras no existan, los emojis actuales (`⚙ 🔧 ⛶ 🏳 ⇅ ½ ◇ ★`) se sustituyen por
estos iconos; no se mezclan ambos lenguajes.

---

## 8. Contratos de componentes (para F4)

Todos: estados `default · pressed · focus · selected · disabled · loading ·
error` cuando aplique; altura mínima táctil 48 dp; semántica descriptiva.

| Componente | Variantes | Notas |
|---|---|---|
| `MdvPanel` | `flat`, `glass`, `hero` | `leafCut` opcional; acento solo si hay jerarquía real. |
| `MdvButton` | `filled`, `outline`, `ghost`, `danger`; `md`, `sm` | Icono líder opcional; `loading` reemplaza el texto por puntos. |
| `MdvPill` | `segmented` | Selección con spring; no usar para todo. |
| `MdvHeader` | `screen`, `panel` | Kicker + título + acción opcional. |
| `MdvNav` | `dots` | Puntos + etiqueta; área táctil 48 dp por punto. |
| `MdvDialog` | `info`, `confirm`, `danger` | Superficie elevada, sin bordes redondeados excesivos. |
| `MdvToggleRow` | — | Título, subtítulo y switch propio. |
| `MdvListRow` | `compact`, `full` | Título, metadatos, acción final. |
| `MdvMetric` | `tile`, `inline` | Dato mono + etiqueta. |
| `MdvBadge` | `tag`, `status` | Color de rol, nunca literal. |
| `MdvProgress` | `line`, `ring` | Determinado / indeterminado. |
| `MdvEmpty` | — | Icono, título, mensaje y acción opcional. |
| `MdvBoardShell` | — | Marco del tablero + coordenadas + estado del motor. |
| `MdvToast` | `info`, `success`, `error` | Sustituto local de mensajes efímeros. |

Los nombres son contrato; la implementación puede ajustarlos en F4 con revisión.

---

## 9. Arquitectura de temas y selector principal

**Decisión vigente del Product Owner (2026-12-21; sustituye a Q5):**

- El **selector principal** muestra solo: **Sistema**, **White Botanical** y
  **Dark Botanical**.
- **White Botanical es el default** de una instalación nueva.
- Los **23 temas heredados y el personalizado no se borran**: se ocultan en una
  sección secundaria “Avanzado · temas heredados”.
- El **tema personalizado** sigue accesible en esa sección avanzada, con sus
  controles actuales (base visual, piezas, tablero).
- La selección **persiste entre reinicios** y nunca cambia sola.
- Los dos modos botánicos comparten estructura, formas, tipografía y
  componentes; solo cambian los valores de color y la profundidad.

**Modelo de implementación (una identidad, tres elecciones):**

- `GlobalThemeId.BOTANICAL` es la identidad persistida (`global_theme =
  "botanical"`). La variante se guarda en `theme_mode`: `0 = Sistema`,
  `1 = White Botanical`, `2 = Dark Botanical`.
- No se añaden dos entradas duplicadas al enum: la pareja se presenta en el
  selector principal y no aparece repetida en la lista heredada.
- Las claves de los 23 presets y de `custom_hud` **no cambian**.
- Si el usuario tenía un tema heredado guardado, **se respeta**: se sigue
  aplicando y el selector principal muestra un aviso “Tema heredado activo”
  con la acción de volver a botánico.
- Si el usuario tenía `botanical` guardado, conserva su apariencia clara
  (migración de `theme_mode` descrita en `THEME_MIGRATION.md`).

El detalle de estados, migración y tests vive en
[`THEME_MIGRATION.md`](THEME_MIGRATION.md).

---

## 10. Accesibilidad

- Contraste AA mínimo para texto normal; AAA en títulos cuando el token lo permite.
- No usar color como único estado: siempre forma, texto o icono.
- Escala de fuente del sistema hasta 200 %: sin textos cortados; los paneles crecen.
- Semántica en cada componente; el tablero expone casillas y piezas (pendiente actual).
- Movimiento reducido: ver `MOTION.md`.
- Objetivos táctiles ≥ 48 dp; separación ≥ 8 dp.
- Un solo foco visible por pantalla.

---

## 11. Lo que NO es este sistema

- No es Material 3 con otros colores: no se usan `Button`, `Card`, `AlertDialog`
  crudos como lenguaje final.
- No es “todo redondeado”: la forma por defecto es sobria; el `leafCut` se reserva.
- No es un catálogo de gradientes: el color viene de tokens y capas, no de recetas.
- No es una app distinta en claro: la misma composición con otra luz.

---

## 12. Pendiente de G2

1. Aprobar la dirección “jardín de cristal” y las dos paletas.
2. Elegir display: Cinzel (propuesta) vs Inter SemiBold (alternativa conservadora).
3. Aprobar la forma `leafCut` o descartarla.
4. Aprobar que los 23 presets se conserven con la nueva capa de componentes.
5. Revisar el preview estático `docs/rework/preview/tokens.html`.
