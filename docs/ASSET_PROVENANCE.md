# Procedencia de assets multimedia

Registro de licencia por archivo. Regla del proyecto: solo **CC0 1.0** o
**dominio público verificado sobre el archivo concreto**; nada con estado
`BLOCKED` entra al APK.

## Inventario actual

| Origen | Archivos | Licencia | Estado |
|---|---|---|---|
| `imagenes_gatos_mascotas/*.jpeg` (WhatsApp) | 11 | **De terceros** (el autor confirmó que no son suyas) | `BLOCKED` · excluidas de Git y del APK |
| `imagenes_gatos_mascotas/cc0/*.jpg` | 7 | **CC0 1.0 / Public Domain Mark** vía Openverse | `VERIFIED` |
| `app/src/main/assets/sfx/*.wav` | 24 | **Propia** (síntesis procedural del autor, `own-work`) | `VERIFIED` |
| `app/src/main/res/raw/mdv_boot_intro.mp4` | 1 | **Sin procedencia declarada** (recurso sin referencia en código; la pantalla de arranque es animación Compose) | `REPLACED` · el arranque ahora es procedural (Compose + boot_chime.wav 8-bit). El MP4 queda sin referencia en código y se puede retirar en la próxima limpieza |
| `app/src/main/assets/sfx/boot_chime.wav` | 1 | **Propia** (síntesis procedural 8-bit, trabajo propio) | `VERIFIED` · sonido de arranque lineal y suave (arpegio C-E-G-C, volumen bajo) |

Registro máquina-legible: [`../ASSET_LICENSES.csv`](../ASSET_LICENSES.csv).

## Método de búsqueda (2026-12-20)

1. Consulta a la API de Openverse:
   `GET https://api.openverse.org/v1/images/?q=cat%20meme&license=cc0,pdm&page_size=20`
   (240 resultados disponibles).
2. Selección de 8 candidatos tipo meme; 7 descargados correctamente.
3. Cada archivo descargado se validó como JPEG (cabecera `FF D8`) y se registró
   su SHA-256.
4. El candidato de Wikimedia no se pudo descargar (error HTTP) y **no** se
   registró.

## Archivos verificados

Los 7 archivos están en `imagenes_gatos_mascotas/cc0/`. La columna `source_url`
del CSV apunta a la página original del autor; `license` es `cc0` (dedicación) o
`pdm` (Public Domain Mark declarado por la fuente). La evidencia es el metadato
de Openverse más la página de origen.

## Cómo re-verificar

```sh
# Hashes de todos los assets registrados
python3 - <<'EOF'
import csv, hashlib
for row in csv.DictReader(open('ASSET_LICENSES.csv')):
    try:
        h = hashlib.sha256(open(row['asset'],'rb').read()).hexdigest()
        print('OK ' if h == row['sha256'] else 'MISMATCH ', row['asset'])
    except FileNotFoundError:
        print('FALTA', row['asset'])
EOF

# Que no haya BLOCKED empaquetados en el APK
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep -i cats
```

## Limitaciones

- `pdm` es una declaración de la fuente, no una licencia formal; se acepta por
  ser dominio público declarado, igual que los sets de piezas.
- Las 11 imágenes de WhatsApp son de terceros (confirmado 2026-12-20): no se
  empaquetan ni se commitean; quedan en disco solo hasta que el autor las archive
  o borre.
- El MP4 `mdv_boot_intro.mp4` no tiene procedencia declarada ni uso en código. Decisión del Product Owner (2026-12-23): se conserva hasta sustituirlo por uno propio y limpio; entonces se actualiza este registro.
- Los WAV de `assets/sfx` fueron `BLOCKED` hasta el 2026-12-22; se sustituyeron
  por un set propio sintetizado con `tools/generate_sfx.py` (sin samples de
  terceros). El catálogo está en `docs/sonido/CATALOGO.md` y los hashes en
  `ASSET_LICENSES.csv`. Los archivos antiguos quedan solo en el historial de Git.
