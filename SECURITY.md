# Seguridad

ZYVRAX es una app local (`mdv.chess.app`) que no declara el permiso
`INTERNET` y no procesa datos en servidores. Aun así, cualquier fallo de
seguridad (por ejemplo, en el manejo de archivos PGN/FEN importados, en la
biblioteca local o en el empaquetado del APK) se toma en serio.

## Versiones soportadas

Solo la **última versión publicada** recibe parches. Las versiones anteriores no
se actualizan.

| Versión | Soporte |
|---|---|
| Última release publicada (`v12-beta`) | ✅ Recibe parches |
| `mdv_chess_v16 gamma` (en preparación) | 🚧 Recibirá parches al publicarse |
| Releases anteriores (`v0.3.0-alpha`, APKs `v9` e inferiores) | ❌ Sin soporte; actualiza |

## Cómo reportar una vulnerabilidad

**No abras un issue público** para un fallo de seguridad explotable.

Usa el reporte privado de GitHub:

1. Entra en <https://github.com/Mishifurottem/mdv-chess/security>.
2. Pulsa **Report a vulnerability** (pestaña *Advisories*).
3. Describe el problema con el mayor detalle posible.

Si esa opción no estuviera disponible, abre un issue indicando solo que
necesitas un canal privado, sin detalles del fallo.

### Qué incluir

- Versión afectada (`versionCode`/`versionName`) y dispositivo/Android.
- Pasos para reproducirlo, o una prueba de concepto.
- Impacto que crees que tiene.
- Si quieres, sugerencia de arreglo.

No envíes datos personales, partidas privadas ni tus claves de firma.

## Compromiso de respuesta

| Fase | Plazo objetivo |
|---|---|
| Acuse de recibo | ≤ 7 días |
| Evaluación inicial (severidad/alcance) | ≤ 14 días |
| Arreglo en la última versión | según severidad; se informa en el advisory |

Es un proyecto individual mantenido en tiempo libre; los plazos son objetivos,
no garantías contractuales.

## Divulgación

Coordinada: se publica el advisory de GitHub cuando hay versión con el arreglo
(o pasado un plazo razonable acordado contigo). Se te acredita si lo deseas.

## Fuera de alcance

- Fallos del sistema operativo, del fabricante del dispositivo o de la cadena de
  herramientas de Android (repórtalos a quien corresponda).
- Problemas que exijan un dispositivo ya comprometido o datos ya accesibles por
  otro medio.
- Falta de funciones que no son fallos de seguridad.

## Verificar lo que descargas

Comprueba la integridad (contra el `.sha256` de la release) y la firma:

```sh
sha256sum -c MDV-Chess-<versión>.apk.sha256
apksigner verify --print-certs MDV-Chess-<versión>.apk
```

Si la verificación falla, no instales el archivo.
