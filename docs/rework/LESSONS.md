# Lecciones · rework

Registro local de errores corregidos durante este rework. La regla del proyecto
pide `docs/agent-lessons.md`; ese archivo está siendo modificado por otra sesión
activa, así que estas entradas se guardan aquí y se fusionarán cuando el árbol
esté libre (no se toca el archivo compartido sin coordinación).

## 2026-12-22 — `const val` no acepta propiedades de enum
- Síntoma: `Const 'val' initializer should be a constant value` en
  `ThemePolicy.DEFAULT_MODE = PrimaryThemeChoice.WHITE.mode`.
- Causa: el valor de un enum no es una constante de compilación.
- Corrección: `const val DEFAULT_MODE = 1` con comentario que lo ata a `WHITE`.
- Regla: en `const val` solo literales; si el valor depende de otro tipo, usar
  `val` o un literal documentado.

## 2026-12-22 — Un import faltante solo se ve al compilar
- Síntoma: `Unresolved reference 'sp'` en `BotanicalTokens.kt`.
- Causa: se importó `dp` pero no `sp` al escribir la tipografía.
- Corrección: `import androidx.compose.ui.unit.sp`.
- Regla: al usar unidades tipográficas, comprobar `sp` además de `dp`.

## 2026-12-22 — Los conteos se derivan del código, no de la memoria
- Síntoma: el primer plan decía “24 presets” cuando eran 23 + `CUSTOM_HUD`.
- Causa: se contaron todas las entradas del enum como presets.
- Corrección: `presets = entries.filter { it != CUSTOM_HUD }` y revisión cruzada.
- Regla: todo conteo de inventario se verifica con una consulta al código antes
  de escribirlo en un documento.
