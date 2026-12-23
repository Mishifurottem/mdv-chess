# Visión y camino de MDVchess

**Fecha:** 2026-12-18 · **Base:** estado verificado en [STATUS.md](STATUS.md)

Este documento fija la dirección del proyecto: qué aprendemos de otros
proyectos de privacidad, en qué nos diferenciamos y qué hacemos después. Las
decisiones que dependen del autor se marcan como **[DECISIÓN]**.

## 1. Principios no negociables

1. **Local por defecto**: nada del usuario sale del dispositivo.
2. **Verificable, no prometido**: sin permiso `INTERNET`, APK comprobable,
   SBOM y build reproducible. La confianza se demuestra con evidencia.
3. **Los datos son del usuario**: exportar/importar siempre; sin cuentas.
4. **Sin vigilancia ni adicción**: sin anuncios, telemetría, rastreo ni
   mecánicas oscuras.
5. **Independencia**: proyecto individual, Apache-2.0, sin depender de
   infraestructura propietaria.

## 2. Qué hacen bien otros proyectos de privacidad (panorama)

| Proyecto | Fortaleza de confianza | Lección para MDV |
|---|---|---|
| **Signal** | Sin anuncios, cifrado extremo a extremo, fundación sin ánimo de lucro | Una causa clara y una gobernanza honesta generan confianza masiva |
| **Briar** | Funciona sin servidores (Wi-Fi/Bluetooth), diseñado para censura y apagones | "Offline de verdad" es un argumento fuerte y poco común |
| **Aegis / KeePassDX** | Bóveda local cifrada, sin nube, exportación controlada | Los datos sensibles locales exigen cifrado y exportación segura |
| **Organic Maps** | Mapas offline, sin rastreo, en F-Droid | Offline + F-Droid = usuarios de privacidad reales |
| **Mullvad** | Cuenta por número, sin correo, auditorías públicas | Minimizar datos de identidad es una señal de coherencia |
| **Ente** | Cifrado E2E, código abierto, auditorías publicadas | Las auditorías externas son el siguiente escalón de credibilidad |
| **Fossify** | Fork comunitario tras una adquisición | La confianza se pierde si el control del proyecto se vende |

Patrones comunes de los que crecen: distribución FOSS (F-Droid), licencia
permisiva, inglés como idioma principal, documentación de modelo de amenaza,
releases frecuentes y respuesta rápida a issues. F-Droid exige: licencia
FLOSS, **ningún SDK propietario de rastreo/anuncios**, toolchain FLOSS y
dependencias binarias desde fuente o repos Maven confiables
([política oficial](https://f-droid.org/docs/Inclusion_Policy/)).

## 3. El nicho del ajedrez

| App | Modelo | Hueco que deja |
|---|---|---|
| Chess.com / similares | Propietarias, cuentas, anuncios/suscripción | Privacidad nula; entrenamiento y biblioteca en la nube |
| Lichess | Código abierto, sin anuncios, pero **online-first** | Offline real no es su centro |
| DroidFish | FOSS offline con Stockfish, en F-Droid | Interfaz antigua; sin entrenamiento/biblioteca modernos |
| Apps offline genéricas | Muchas con anuncios/SDK | Sin garantías de privacidad |

**Posicionamiento elegido:** *la app de ajedrez que funciona sin red y sin
permiso de Internet, con entrenamiento, análisis y biblioteca local.* Es el
único cruce real entre "ajedrez serio" y "privacidad verificable".

## 4. Dónde está MDVchess hoy

**Fortalezas:** red sin `INTERNET` verificada en APK, `allowBackup=false`,
SBOM CycloneDX, CI con tests (88), cobertura con umbral, build reproducible
documentado, `SECURITY.md`/`PRIVACY.md`, 157 puzzles, 20 tableros, 12 sets de
piezas, dos motores propios, Apache-2.0.

**Deudas honestas:** sin validación manual en dispositivo; sin release firmada
desde CI; documentación mayormente en español; strings de UI dentro del código
(dificulta traducir); cobertura de 13 %; núcleo en JAR precompilado **sin
fuente en el repo**; un solo mantenedor; distribución solo por GitHub Releases.

**Riesgo principal:** el JAR `app/libs/mdv-chess-core.jar` es un binario
precompilado recuperado del APK original. F-Droid exige que los JAR salgan de
fuente compilada o de un repo Maven confiable → **hoy F-Droid nos rechazaría**.
IzzyOnDroid y GitHub Releases son el camino posible mientras tanto.

## 5. Decisiones tomadas (camino)

### Horizonte 1 · 0–3 meses: credibilidad y base

1. Cerrar la validación manual de `mdv_chess_v16 gamma` en el Z2464N.
2. Extraer strings de UI a `strings.xml` y publicar **inglés + español**
   (mayor multiplicador de alcance; F-Droid es mayoritariamente no hispanohablante).
3. Release firmada desde CI con verificación de checksum y SBOM adjunto
   **[DECISIÓN: guardar keystore en secretos de CI]**.
4. Ampliar `README` con "Por qué MDVchess" y modelo de amenaza breve.
5. Mantener el rumbo de tests: cubrir `GameLibrary`, `AppPrefs`, `PgnTools`
   y subir el umbral de cobertura cuando sea estable (objetivo 25 %).
6. Devlog corto por feature en Discussions.

### Horizonte 2 · 3–12 meses: distribución y comunidad

7. Publicar en **IzzyOnDroid** (realista con JAR precompilado) y luego evaluar
   F-Droid **[DECISIÓN: abrir fuente del núcleo o renunciar a F-Droid]**.
8. Presencia en r/chess, r/chessprogramming, foro/Discord de Lichess,
   Hacker News ("Show HN") y listas `awesome-*`; medir qué canal trae usuarios.
9. Roadmap en GitHub Projects + Discussions para feedback.
10. Exportación cifrada opcional de la biblioteca y de todos los ajustes
    (portabilidad sin nube).
11. Accesibilidad (TalkBack, tamaños de letra) y soporte tablet.
12. Más puzzles CC0 y estadísticas por categoría de entrenamiento.

### Horizonte 3 · 12+ meses: producto y sostenibilidad

13. Repertorio/apertura local, historial con filtros y búsqueda.
14. Traducciones de la comunidad (Crowdin/Weblate si hay interés).
15. Auditoría externa de seguridad (cuando haya usuarios y fondos).
16. Donaciones o patrocinio ético sin ads ni telemetría.

## 6. Anti-roadmap (lo que MDV no hará)

- Online multijugador, cuentas, nube o sincronización obligatoria.
- Anuncios, compras, telemetría o SDK de terceros con reporting.
- Pedir permisos que no sean estrictamente funcionales.
- Cerrar el código del núcleo o de la app.

## 7. Métricas (sin telemetría propia)

| Señal | Fuente |
|---|---|
| Estrellas/forks/issues/tiempo de respuesta | GitHub |
| Descargas por release | GitHub Releases |
| Instalaciones | F-Droid / IzzyOnDroid (cuando aplique) |
| Participación | Discussions, PRs |
| Retención | Cualitativa (issues reportados) |

## 8. Riesgos y mitigaciones

- **Bus factor 1** → documentación, CI, tests y `AGENT_CONTEXT` para traspaso.
- **Núcleo sin fuente** → decisión de abrir fuente o limitar distribución.
- **F-Droid rechazo** → IzzyOnDroid + GitHub Releases como plan B.
- **Burnout** → hitos pequeños, sin compromisos de cadencia imposibles.
- **Forks/competencia** → la licencia Apache-2.0 ya lo permite; ganar por confianza y comunidad.

## 9. Siguiente acción inmediata

Validar `mdv_chess_v16 gamma` en el dispositivo, extraer strings para inglés y preparar la
release firmada en CI. Todo lo demás tiene menos valor hasta que exista una
versión instalable y verificable que los usuarios puedan usar sin fricción.
