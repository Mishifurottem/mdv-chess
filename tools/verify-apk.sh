#!/usr/bin/env sh
# Verifica un APK de MDV Chess: hash, permisos (sin INTERNET) y firma si existe.
# Uso: tools/verify-apk.sh [ruta/al.apk]
set -u

APK="${1:-app/build/outputs/apk/debug/app-debug.apk}"

if [ ! -f "$APK" ]; then
    echo "No existe el APK: $APK" >&2
    echo "Compila primero: ./gradlew :app:assembleDebug" >&2
    exit 1
fi

# Localiza aapt2/apksigner en PATH o en el build-tools más reciente del SDK.
find_tool() {
    if command -v "$1" >/dev/null 2>&1; then
        command -v "$1"
        return 0
    fi
    if [ -n "${ANDROID_HOME:-}" ]; then
        ls -d "$ANDROID_HOME"/build-tools/*/"$1" 2>/dev/null | sort -V | tail -1
    fi
}

AAPT2="$(find_tool aapt2 || true)"
APKSIGNER="$(find_tool apksigner || true)"

echo "APK: $APK"
sha256sum "$APK"

if [ -n "$AAPT2" ]; then
    echo
    echo "Permisos declarados:"
    "$AAPT2" dump permissions "$APK"
    if "$AAPT2" dump permissions "$APK" | grep -q 'android.permission.INTERNET'; then
        echo "ERROR: el APK declara android.permission.INTERNET" >&2
        exit 1
    fi
    echo "OK: sin permiso INTERNET"
else
    echo "aapt2 no encontrado; se omite la comprobación de permisos." >&2
fi

if [ -n "$APKSIGNER" ]; then
    echo
    if "$APKSIGNER" verify "$APK" >/dev/null 2>&1; then
        echo "Firma:"
        "$APKSIGNER" verify --print-certs "$APK"
    else
        echo "APK sin firmar o firma inválida; se omite --print-certs." >&2
    fi
else
    echo "apksigner no encontrado; se omite la comprobación de firma." >&2
fi
