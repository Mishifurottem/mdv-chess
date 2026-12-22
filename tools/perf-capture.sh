#!/usr/bin/env sh
# Captura de rendimiento de ZYVRAX en un dispositivo conectado por ADB.
#
# Uso:
#   tools/perf-capture.sh startup [-n 5] [-i 2]
#   tools/perf-capture.sh frames ETIQUETA [--settle 1] (--manual | -- COMANDO...)
#   tools/perf-capture.sh summary ARCHIVO_FRAMESTATS
#
# Entorno:
#   ANDROID_SERIAL  dispositivo a usar si hay varios (nunca se imprime)
#   MDV_PKG         paquete (por defecto mdv.chess.app)
#   MDV_OUT         directorio de salida (por defecto build/perf)
#
# Requiere: adb, python3 (ya usado por otras herramientas del repo).
# Mide en release: en debug los números no representan la app real.
# Sin dispositivo no hace nada: sale con error claro.

set -u

PKG="${MDV_PKG:-mdv.chess.app}"
OUT="${MDV_OUT:-build/perf}"
ADB="${ADB:-adb}"
MAIN_ACTIVITY="$PKG/.MainActivity"

die() {
    echo "ERROR: $*" >&2
    exit 1
}

need_device() {
    command -v "$ADB" >/dev/null 2>&1 || die "no se encontró adb en PATH"
    count=$("$ADB" devices 2>/dev/null | awk 'NR > 1 && $2 == "device" { n++ } END { print n + 0 }')
    [ "$count" -gt 0 ] || die "no hay dispositivo ADB conectado (adb devices vacío)"
    if [ "$count" -gt 1 ] && [ -z "${ANDROID_SERIAL:-}" ]; then
        die "hay varios dispositivos: define ANDROID_SERIAL (no se imprime el serial)"
    fi
}

stamp() { date +%Y%m%d-%H%M%S; }

median_ms() {
    # Lee enteros (ms) por stdin y devuelve la mediana.
    sort -n | awk '{ a[NR] = $1 } END {
        if (NR == 0) { print "-"; exit }
        if (NR % 2) { print a[(NR + 1) / 2] } else { print (a[NR / 2] + a[NR / 2 + 1]) / 2 }
    }'
}

cmd_startup() {
    runs=5
    interval=2
    while [ $# -gt 0 ]; do
        case "$1" in
            -n) runs="$2"; shift 2 ;;
            -i) interval="$2"; shift 2 ;;
            *) die "opción desconocida en startup: $1" ;;
        esac
    done
    case "$runs" in ''|*[!0-9]*) die "-n debe ser un entero" ;; esac
    need_device
    mkdir -p "$OUT"
    file="$OUT/startup-$(stamp).txt"
    : > "$file"
    echo "Arranque en frío · $runs ejecuciones · $PKG"
    total=""
    i=1
    while [ "$i" -le "$runs" ]; do
        "$ADB" shell am force-stop "$PKG" >/dev/null 2>&1 || true
        sleep 1
        output=$("$ADB" shell am start -W -n "$MAIN_ACTIVITY" 2>&1 | tr -d '\r') || true
        total_ms=$(printf '%s\n' "$output" | awk -F': ' '/^TotalTime:/ { print $2; exit }')
        wait_ms=$(printf '%s\n' "$output" | awk -F': ' '/^WaitTime:/ { print $2; exit }')
        state=$(printf '%s\n' "$output" | awk -F': ' '/^LaunchState:/ { print $2; exit }')
        if [ -z "$total_ms" ]; then
            printf '%s\n' "$output" | sed -n '1,6p' >&2
            die "am start no devolvió TotalTime (¿la app está instalada?)"
        fi
        echo "  #$i  TotalTime ${total_ms} ms · WaitTime ${wait_ms:-?} ms · ${state:-?}"
        echo "$total_ms" >> "$file"
        total="$total $total_ms"
        i=$((i + 1))
        [ "$i" -le "$runs" ] && sleep "$interval"
    done
    med=$(printf '%s\n' $total | median_ms)
    echo "Mediana TotalTime: ${med} ms"
    {
        echo
        echo "Mediana TotalTime: ${med} ms"
        echo "Fecha: $(date -Iseconds)"
        echo "Nota: arranque en frío tras force-stop; sin caída de caché (requiere root)."
    } >> "$file"
    echo "Guardado: $file"
}

cmd_frames() {
    [ $# -ge 1 ] || die "falta la etiqueta: frames ETIQUETA [-- COMANDO...]"
    label="$1"; shift
    manual=0
    settle=1
    while [ $# -gt 0 ]; do
        case "$1" in
            --manual) manual=1; shift ;;
            --settle) settle="$2"; shift 2 ;;
            --) shift; break ;;
            *) die "opción desconocida en frames: $1" ;;
        esac
    done
    if [ "$manual" -eq 0 ] && [ $# -eq 0 ]; then
        die "indica --manual o un comando tras -- (p. ej. -- adb shell input swipe ...)"
    fi
    need_device
    mkdir -p "$OUT"
    name="$OUT/frames-$label-$(stamp)"
    "$ADB" shell dumpsys gfxinfo "$PKG" reset >/dev/null 2>&1 ||
        die "no se pudo reiniciar gfxinfo (¿la app está abierta?)"
    if [ "$manual" -eq 1 ]; then
        echo "Interactúa con la app (etiqueta: $label)."
        echo "Pulsa Enter aquí cuando termines el gesto o la partida…"
        # shellcheck disable=SC2034
        read -r _ || true
    else
        echo "Escenario: $*"
        "$@" || die "el comando del escenario falló"
    fi
    case "$settle" in ''|*[!0-9]*) die "--settle debe ser un entero (segundos)" ;; esac
    [ "$settle" -gt 0 ] && sleep "$settle"
    raw="$name.framestats.txt"
    "$ADB" exec-out dumpsys gfxinfo "$PKG" framestats > "$raw" 2>/dev/null ||
        die "no se pudo leer gfxinfo framestats"
    echo "Crudo: $raw"
    parse_framestats "$raw" "$name"
}

parse_framestats() {
    raw="$1"
    name="$2"
    python3 - "$raw" "$name" <<'PY'
import sys
from pathlib import Path

raw, name = sys.argv[1], sys.argv[2]
lines = Path(raw).read_text(errors="replace").splitlines()

header = None
rows = []
inside = False
for line in lines:
    stripped = line.strip()
    if stripped.startswith("---PROFILEDATA---"):
        if not inside:
            inside = True
            continue
        break
    if not inside:
        continue
    parts = [p.strip() for p in stripped.split(",")]
    if header is None:
        if "IntendedVsync" in parts:
            header = parts
        continue
    if len(parts) < len(header) or not parts[0].lstrip("-").isdigit():
        continue
    rows.append(parts)

if header is None or not rows:
    print("ERROR: el archivo no contiene ---PROFILEDATA--- con IntendedVsync", file=sys.stderr)
    sys.exit(1)

idx = {name: i for i, name in enumerate(header)}

def col(row, key):
    i = idx.get(key)
    if i is None or i >= len(row):
        return 0
    try:
        return int(row[i])
    except ValueError:
        return 0

frames = []
intended = []
ui = []
for row in rows:
    iv = col(row, "IntendedVsync")
    fc = col(row, "FrameCompleted")
    pt = col(row, "PerformTraversalsStart")
    sq = col(row, "SyncQueued")
    if iv <= 0 or fc <= 0:
        continue
    total = fc - iv
    frames.append(total)
    intended.append(iv)
    if pt > 0 and sq >= pt:
        ui.append(sq - pt)

if not frames:
    print("ERROR: no hay frames completos en la captura", file=sys.stderr)
    sys.exit(1)

# Periodo de vsync: mediana de las diferencias entre vsyncs consecutivos.
deltas = sorted(b - a for a, b in zip(intended, intended[1:]) if 0 < b - a < 100_000_000)
period = deltas[len(deltas) // 2] if deltas else 16_666_667

def pct(values, p):
    values = sorted(values)
    k = max(0, min(len(values) - 1, int(round((p / 100.0) * (len(values) - 1)))))
    return values[k]

def ms(ns):
    return ns / 1e6

def line(label, values):
    if not values:
        print(f"{label:6s} sin datos")
        return
    print(
        f"{label:6s} p50 {ms(pct(values, 50)):7.2f} ms · "
        f"p95 {ms(pct(values, 95)):7.2f} ms · "
        f"p99 {ms(pct(values, 99)):7.2f} ms · "
        f"peor {ms(max(values)):7.2f} ms"
    )

jank = sum(1 for f in frames if f > period * 1.5)
print(f"frames: {len(frames)}")
print(f"vsync:  {ms(period):.2f} ms ({1000.0 / ms(period):.1f} Hz)")
line("total", frames)
line("ui", ui)
print(f"jank:   {jank} ({100.0 * jank / len(frames):.1f} %) · frames > 1.5 vsync")

csv = Path(name + ".csv")
with csv.open("w") as fh:
    fh.write("frame,total_ms,ui_ms,jank\n")
    for i, total in enumerate(frames):
        u = ui[i] if i < len(ui) else 0
        fh.write(f"{i},{total / 1e6:.3f},{u / 1e6:.3f},{1 if total > period * 1.5 else 0}\n")
print(f"CSV:   {csv}")
PY
}

cmd_summary() {
    [ $# -eq 1 ] || die "uso: summary ARCHIVO_FRAMESTATS"
    [ -f "$1" ] || die "no existe: $1"
    parse_framestats "$1" "${1%.framestats.txt}.resumen"
}

main() {
    [ $# -ge 1 ] || {
        sed -n '2,16p' "$0"
        exit 2
    }
    sub="$1"; shift
    case "$sub" in
        startup) cmd_startup "$@" ;;
        frames) cmd_frames "$@" ;;
        summary) cmd_summary "$@" ;;
        -h|--help|help) sed -n '2,16p' "$0" ;;
        *) die "subcomando desconocido: $sub (usa help)" ;;
    esac
}

main "$@"
