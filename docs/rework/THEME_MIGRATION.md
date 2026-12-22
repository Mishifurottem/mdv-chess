# Migración del sistema de temas

**Estado:** contrato para F3 · 2026-12-21 · rama `feat/ecosystem-v4`.
**Decisión de origen:** Product Owner, 2026-12-21 (sustituye a Q5 del plan).

---

## 1. Decisión

| Regla | Valor |
|---|---|
| Selector principal | **Sistema · White Botanical · Dark Botanical** |
| Default de instalación nueva | **White Botanical** |
| Temas heredados | 23 presets + personalizado, **ocultos** en “Avanzado · temas heredados” |
| Borrado de presets | **Nunca** |
| Persistencia | `SharedPreferences` (`mdv_chess_prefs`), sin cambios automáticos |
| Identidad persistida | `global_theme = "botanical"` + `theme_mode` (0/1/2) |

No se renombran claves existentes. Un usuario puede volver a un tema heredado y
regresar a botánico sin perder su elección anterior de luz.

---

## 2. Modelo de estado

```
Family = BOTANICAL | LEGACY | CUSTOM

PrimaryChoice = SYSTEM | WHITE | DARK

derive(globalThemeKey, themeMode):
  globalThemeKey == "botanical"  -> BOTANICAL
      themeMode 0 -> SYSTEM
      themeMode 2 -> DARK
      themeMode 3 -> DARK   (Gótico no aplica: se degrada a oscuro)
      else        -> WHITE
  globalThemeKey == "custom_hud" -> CUSTOM   (sin elección principal)
  otro                          -> LEGACY   (sin elección principal)
```

`applyPrimary(choice)` escribe:

| Elección | `global_theme` | `theme_mode` |
|---|---|---|
| Sistema | `botanical` | 0 |
| White Botanical | `botanical` | 1 |
| Dark Botanical | `botanical` | 2 |

Seleccionar un tema heredado escribe su clave (y deja `theme_mode` como está,
porque los presets lo ignoran salvo `custom_hud`).

---

## 3. Matriz de migración

| Estado guardado antes | Apariencia antes | Después de actualizar | Motivo |
|---|---|---|---|
| Sin `global_theme` | `mdv_terminal` (oscuro) | `botanical` + `theme_mode 1` (White) | Nuevo default pedido. |
| `botanical` + sin `theme_mode` | Claro botánico | `botanical` + `1` | Conservar la apariencia clara. |
| `botanical` + `theme_mode 0` | Claro botánico (el 0 no se aplicaba) | `botanical` + `1` (una vez) | Conservar la apariencia; el usuario puede elegir Sistema después. |
| `botanical` + `theme_mode 1` | Claro | Igual | Sin cambio. |
| `botanical` + `theme_mode 2` | Claro botánico (el 2 no se aplicaba) | `botanical` + `2` (Dark) | El usuario ya había pedido oscuro; ahora sí existe. |
| `botanical` + `theme_mode 3` | Claro botánico | `botanical` + `2` | Gótico no aplica a botánico; se degrada a oscuro. |
| `mdv_terminal`, `gothic_mate`, etc. | Su tema | **Igual** | No romper preferencias; se muestra aviso de “tema heredado activo”. |
| `custom_hud` + `theme_mode` | Personalizado | **Igual** | Se mantiene en avanzado. |

La migración de `botanical + 0 → 1` se hace **una sola vez** con una marca
(`theme_migration_botanical_v1 = true`). Si el usuario elige Sistema después, se
respeta (no se vuelve a migrar).

---

## 4. Reglas de interfaz

### 4.1 Selector principal (Ajustes y Onboarding)

- Tres opciones visibles: **Sistema**, **White Botanical**, **Dark Botanical**.
- Cada una con una miniatura real de su paleta (fondo + hoja + texto).
- Solo hay una marcada si la familia activa es `BOTANICAL`.
- Si la familia activa es `LEGACY` o `CUSTOM`:
  - ninguna opción principal aparece marcada;
  - aviso: “Tema heredado activo: <título>”;
  - acción “Volver a botánico” que aplica White (o la última elección
    botánica recordada; ver §5).
- “Sistema” sigue al ajuste del sistema **solo mientras está seleccionado**.

### 4.2 Avanzado · temas heredados

- Sección colapsable (cerrada por defecto).
- Lista los 23 presets con su nombre, subtítulo y marca de activo.
- Incluye el tema personalizado con sus controles actuales.
- No incluye la pareja botánica (ya está arriba).

### 4.3 Onboarding

- Paso de tema: misma pareja principal + acceso a “Avanzado”.
- No se muestra la lista completa de 23 por defecto.
- El tour no cambia.

---

## 5. Memoria de la última elección botánica

Para “Volver a botánico” y para el onboarding:

- `theme_mode` conserva la última elección (0/1/2) mientras un tema heredado está
  activo, porque seleccionar un heredado no lo modifica.
- Por tanto, volver a `botanical` restaura automáticamente la última luz elegida.
- Excepción: la migración inicial puede escribir 1 una vez.

---

## 6. Persistencia y reinicio

- Todo vive en `AppPrefs` (`SharedPreferences`).
- No hay cambios de tema por tiempo, batería ni sistema salvo `Sistema`.
- Proceso muerto y reabierto: se lee el mismo estado.
- Test JVM (Robolectric) previsto: default, preservación de heredado, migración
  única, ida y vuelta botánico → heredado → botánico.

---

## 7. Compatibilidad

- `GlobalThemeId.fromKey` debe seguir resolviendo las 24 claves actuales.
- `globalThemeSpec` no se elimina: es la fuente de las miniaturas heredadas,
  paletas de tablero y tipografías de los presets.
- `CUSTOM_HUD` conserva su esquema, formas y tipografía.
- `MdvTheme` gana la rama botánica (clara/oscura) sin alterar las demás.

---

## 8. Criterios de aceptación (G3)

- [ ] Selector principal con solo las 3 opciones.
- [ ] White Botanical por defecto en instalación limpia.
- [ ] Los 23 presets + personalizado accesibles en avanzado.
- [ ] Si había un heredado guardado, sigue aplicado tras actualizar.
- [ ] Si había `botanical + 0/3`, se conserva la apariencia clara una vez.
- [ ] La elección persiste tras reiniciar.
- [ ] La pareja botánica se ve coherente en las 9 superficies.
- [ ] Tests de migración y contraste en verde.

---

## 9. Rollback

Como no se borra ninguna clave, volver atrás es seleccionar el tema heredado
anterior. La migración única no bloquea: si el usuario ya eligió, no se repite.
