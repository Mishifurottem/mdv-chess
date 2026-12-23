#!/bin/sh
# Matriz mínima de QA visual en dispositivo (Z2464N u otro Android 15).
#
# Requisitos: adb con un dispositivo conectado y un APK DEBUG instalado (es el
# único que permite `run-as` para fijar el tema sin tocar la UI).
#
# Uso: tools/qa-device-matrix.sh [carpeta-salida]
#   por defecto /tmp/opencode/qa-device
#
# Captura Inicio, Jugar, Analizar, Entrenar, Biblioteca, Gatos y Ajustes en
# White y Dark Botanical con movimiento congelado (intent extra), y guarda la
# jerarquía de uiautomator de cada pantalla para revisar solapes fuera de línea.
set -e
PKG=mdv.chess.app
OUT=${1:-/tmp/opencode/qa-device}
mkdir -p "$OUT"

if ! adb shell getprop ro.product.model >/dev/null 2>&1; then
    echo "No hay dispositivo adb conectado." >&2
    exit 1
fi
echo "Dispositivo: $(adb shell getprop ro.product.model | tr -d '\r')"

# --- utilidades -------------------------------------------------------------
dump() {
    tries=0
    while [ $tries -lt 4 ]; do
        adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
        adb exec-out cat /sdcard/ui.xml > "$OUT/current.xml" 2>/dev/null || true
        if grep -q "<hierarchy" "$OUT/current.xml" 2>/dev/null; then return 0; fi
        tries=$((tries + 1))
        sleep 1
    done
    echo "aviso: dump vacío" >&2
}

# Centro de un nodo por content-desc exacto.
center_desc() {
    dump
    python3 - "$1" < "$OUT/current.xml" <<'PY'
import sys, re, xml.etree.ElementTree as ET
want = sys.argv[1]
for n in ET.fromstring(sys.stdin.read()).iter('node'):
    if n.get('content-desc') == want:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
PY
}

# Centro de un nodo por texto exacto.
center_text() {
    dump
    python3 - "$1" < "$OUT/current.xml" <<'PY'
import sys, re, xml.etree.ElementTree as ET
want = sys.argv[1]
for n in ET.fromstring(sys.stdin.read()).iter('node'):
    if (n.get('text') or '') == want:
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        break
PY
}

capture() {
    adb exec-out screencap -p > "$OUT/$1.png"
    dump
    cp "$OUT/current.xml" "$OUT/$1.xml"
}

set_theme() { # 1 = White, 2 = Dark
    adb shell am force-stop $PKG
    adb exec-out run-as $PKG cat shared_prefs/mdv_chess_prefs.xml > "$OUT/prefs.xml"
    python3 - "$1" "$OUT/prefs.xml" <<'PY'
import pathlib, re, sys
mode, path = sys.argv[1], pathlib.Path(sys.argv[2])
s = path.read_text()
s = re.sub(r'<string name="global_theme">[^<]*</string>',
           '<string name="global_theme">botanical</string>', s)
if '<int name="theme_mode"' in s:
    s = re.sub(r'<int name="theme_mode" value="\d+" />',
               f'<int name="theme_mode" value="{mode}" />', s)
else:
    s = s.replace('</map>', f'    <int name="theme_mode" value="{mode}" />\n</map>')
path.write_text(s)
PY
    adb push "$OUT/prefs.xml" /data/local/tmp/prefs.xml >/dev/null
    adb shell run-as $PKG cp /data/local/tmp/prefs.xml shared_prefs/mdv_chess_prefs.xml
    adb shell am start -n $PKG/.MainActivity --ez mdv.freeze_motion true >/dev/null
    sleep 14
}

# --- matriz ----------------------------------------------------------------
for pair in white:1 dark:2; do
    theme=${pair%%:*}
    mode=${pair##*:}
    echo "== $theme =="
    set_theme "$mode"
    for entry in Inicio:inicio Jugar:jugar Analizar:analizar Entrenar:entrenar Biblioteca:biblioteca; do
        label=${entry%%:*}
        name=${entry##*:}
        xy=$(center_desc "Ir a $label")
        [ -n "$xy" ] && adb shell input tap $xy
        sleep 2
        capture "$theme-$name"
    done
    gatos=$(center_text "Gatos")
    if [ -n "$gatos" ]; then
        adb shell input tap $gatos
        sleep 2
        capture "$theme-gatos"
    fi
    # Ajustes: botón superior derecho (cabecera de la app).
    dump
    gear=$(python3 - "$OUT/current.xml" <<'PY'
import sys, re, xml.etree.ElementTree as ET
root = ET.fromstring(open(sys.argv[1]).read())
screen = root.find('node')
w, h = map(int, re.findall(r'\d+', screen.get('bounds'))[2:])
best = None
for n in root.iter('node'):
    if n.get('clickable') != 'true':
        continue
    x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
    if x1 > w * 0.7 and y2 < h * 0.2:
        best = ((x1 + x2) // 2, (y1 + y2) // 2)
print(*best) if best else None
PY
)
    if [ -n "$gear" ]; then
        adb shell input tap $gear
        sleep 2
        capture "$theme-ajustes"
        cerrar=$(center_text "Cerrar")
        [ -n "$cerrar" ] && adb shell input tap $cerrar
    fi
done

# --- revisión de solapes y texto fuera de pantalla ---------------------------
echo "== revisión de jerarquías =="
python3 - "$OUT" <<'PY'
import glob, re, sys, xml.etree.ElementTree as ET
out = sys.argv[1]
issues = 0
for path in sorted(glob.glob(out + '/*.xml')):
    if path.endswith('current.xml') or path.endswith('prefs.xml'):
        continue
    root = ET.fromstring(open(path).read())
    screen = root.find('node')
    w, h = map(int, re.findall(r'\d+', screen.get('bounds'))[2:])
    texts = []
    for n in root.iter('node'):
        t = n.get('text') or ''
        if not t.strip():
            continue
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        if x1 < 0 or y1 < 0 or x2 > w or y2 > h:
            print(f"{path}: texto fuera de pantalla {t!r} {(x1, y1, x2, y2)}")
            issues += 1
        texts.append((x1, y1, x2, y2, t))
    for i in range(len(texts)):
        for j in range(i + 1, len(texts)):
            a, b = texts[i], texts[j]
            ix = max(0, min(a[2], b[2]) - max(a[0], b[0]))
            iy = max(0, min(a[3], b[3]) - max(a[1], b[1]))
            if ix * iy > 0:
                print(f"{path}: solape {a[4]!r} / {b[4]!r}")
                issues += 1
print(f"incidencias: {issues}")
PY
echo "Capturas y jerarquías en $OUT"
