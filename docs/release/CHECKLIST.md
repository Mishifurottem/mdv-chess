# Checklist de lanzamiento · MDVchess / ZYVRAX

**Versión objetivo:** `mdv_chess_v16 gamma` · `versionCode 16` (sustituye a `v12-beta`).
**Rama:** `feat/ecosystem-v4` · **Fecha del documento:** 2026-12-23.
**Regla:** sin push ni tag hasta decisión explícita del usuario.

---

## 1. Verificación local hecha (antes de publicar)

- [ ] `./gradlew :app:assembleDebug :app:testDebugUnitTest` en verde.
- [ ] `PrivacyManifestTest` en verde (sin `INTERNET`, sin `POST_NOTIFICATIONS`,
      `allowBackup=false`, componentes esperados).
- [ ] `./gradlew :app:assembleRelease` en verde y APK release inspeccionado.
- [ ] `tools/verify-apk.sh <apk>`: hash, permisos sin INTERNET, firma y alineación.
- [ ] `python3 tools/check-docs.py` en verde.
- [ ] APK de release firmado con clave **debug** solo para prueba local (nunca se publica).

Resultado de esta sesión (2026-12-23):

- `:app:assembleDebug :app:assembleRelease :app:testDebugUnitTest :app:koverVerifyDebug :app:cyclonedxDirectBom` → **BUILD SUCCESSFUL** (3m 43s).
- Suite: **429 tests, 0 fallos, 1 saltado**; `PrivacyManifestTest` **3/3** en verde.
- APK release: **10 041 419 bytes (9,6 MiB)**, `versionCode 16`, `versionName "mdv_chess_v16 gamma"`, targetSdk 36, no depurable.
- Permisos: solo `VIBRATE` + permiso interno de AndroidX; **sin `INTERNET`**. SBOM: 105 componentes, ninguno de red, analítica o publicidad.
- Contenido: `assets/pieces/licenses/` presente, `raw/mdv_boot_intro` presente (reemplazable), 0 imágenes de gatos empaquetadas.
- Firma de prueba con clave debug: OK (`CN=Android Debug`); alineación 16 KB OK. Hash del APK firmado de prueba `5fdfcb45…` (no se publica).
- Dependencias actualizadas una a una con suite en verde: Robolectric 4.18.1, androidx.test 1.7.0/1.3.0, AppCompat 1.8.0.

## 2. Falta antes de publicar

- [ ] **MP4 de arranque:** `app/src/main/res/raw/mdv_boot_intro.mp4` no tiene
      procedencia declarada. El PO lo reemplazará por uno propio y limpio; **no se
      borra**. Al reemplazarlo: actualizar `docs/ASSET_PROVENANCE.md`,
      `ASSET_LICENSES.csv` (hash) y licencia si aplica. El vídeo no está referenciado
      en código (el arranque es animación Compose), pero debe quedar limpio.
- [ ] **Tag de la versión:** `mdv_chess_v16 gamma` no puede ser tag de git (los refs no
      admiten espacios). Propuesta: `mdv_chess_v16-gamma`. El workflow ya acepta tags
      `mdv_chess_*` y normaliza espacios a guiones al comprobar `appVersionName`.
- [ ] **Capturas del README:** las de `capturas/` son de `0.3.0-alpha`; regenerarlas o
      declararlas material de archivo.
- [ ] **Validación manual en dispositivo** (Z2464N, Android 15): onboarding, boot,
      temas, sets de piezas, Entrenar, reloj personalizado, partida de 2 jugadores.
- [ ] **Keystore de release y secretos de CI:** existen fuera del repo
      (`MDV_KEYSTORE_BASE64`, `MDV_KEYSTORE_PASSWORD`, `MDV_KEY_ALIAS`,
      `MDV_KEY_PASSWORD`). Nunca se commitean.
- [ ] **R8:** decidir si el release sale con R8 (opt-in) o como está. Smoke test en
      dispositivo antes de activarlo.

## 3. Requiere decisión del usuario

1. **Tag final** (recomendado `mdv_chess_v16-gamma`) y si se publica como
   pre-release o release normal.
2. **Qué se publica del árbol de trabajo:** este plan asume que sí `AGENTS.md`,
   `.opencode/` y `docs/engine-log.md`; y que no las notas personales ni las
   mascotas sin procedencia.
3. **MP4 sin procedencia:** confirmar que se mantiene hasta el reemplazo (hecho)
   o retirarlo del APK mientras tanto.
4. **Historial:** el serial del dispositivo está en commits ya publicados en
   `origin/main` y una ruta personal en `c88a77d` (local). Reescribir historial
   requiere force-push y coordinación; si no, se acepta y se sanea solo hacia delante.
5. **R8 on/off** para esta release.

## 4. Comandos exactos para el día del lanzamiento

```sh
cd ~/Documentos/mdv_chess
export JAVA_HOME=~/.jdks/jdk-21.0.13.1+2
SDK=$(sed -n 's/^sdk.dir=//p' local.properties)
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)

# 1. Verificación completa (una tarea pesada a la vez)
flock -w 900 /tmp/opencode/gradle.lock ./gradlew \
  :app:assembleDebug :app:testDebugUnitTest :app:assembleRelease :app:cyclonedxDirectBom
python3 tools/check-docs.py

# 2. APK release firmado con clave debug SOLO para prueba local
"$BT/apksigner" sign \
  --ks ~/.config/.android/debug.keystore --ks-key-alias androiddebugkey \
  --ks-pass pass:android --key-pass pass:android \
  --out /tmp/opencode/MDVchess-v16-gamma-debug-signed.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
./tools/verify-apk.sh /tmp/opencode/MDVchess-v16-gamma-debug-signed.apk

# 3. Commit final y tag (solo con autorización)
git status
git tag mdv_chess_v16-gamma
git push origin feat/ecosystem-v4
git push origin mdv_chess_v16-gamma   # dispara el workflow de release

# 4. Seguimiento
gh run list --workflow android-release.yml
gh release view mdv_chess_v16-gamma
```

> El workflow `android-release.yml` firma con el keystore de release de los
> secretos, verifica el APK, genera `.sha256` y sube APK + checksum + SBOM a la
> release. El APK firmado con debug **no** se sube nunca.

## 5. Verificación del APK publicado

```sh
sha256sum -c MDV-Chess-mdv_chess_v16-gamma.apk.sha256
apksigner verify --print-certs MDV-Chess-mdv_chess_v16-gamma.apk
aapt2 dump permissions MDV-Chess-mdv_chess_v16-gamma.apk   # solo VIBRATE + permiso AndroidX
```

## 6. Si algo falla

- Build/tests: no se publica; se corrige en un commit nuevo (nunca se reescribe el tag).
- Release mal subida: borrar la release y el tag en GitHub **solo** con autorización;
  volver a taggear tras el arreglo.
- Firma distinta: no se puede actualizar sobre la instalación existente; avisar al
  usuario antes de desinstalar (se pierden biblioteca y estadísticas).
