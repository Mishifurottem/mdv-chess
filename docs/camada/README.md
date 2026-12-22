# La camada · documentación

Sistema de revelación progresiva de los 11 gatos de MDV Chess/MDVchess
(`mdv.chess.app`), en Jetpack Compose y por capas.

## Estado

- **Prototipo:** implementado y verificado en el dispositivo de pruebas
  (blur nativo y fallback preblureado).
- **Producción:** intacta. La pestaña Gatos actual no se modificó.
- **Assets:** ninguno nuevo; las fotos de gatos existentes están `BLOCKED`.

## Orden de lectura

1. [`PLAN.md`](PLAN.md) — objetivo, alcance, fases y criterios de aceptación.
2. [`ROLES.md`](ROLES.md) — quién hace qué y la regla de planificar antes.
3. [`DESIGN.md`](DESIGN.md) — estados, capas, tiempos, accesibilidad, paletas.
4. [`ARCHITECTURE.md`](ARCHITECTURE.md) — carpetas, flujo, integración, assets,
   fallback de blur, presupuesto y decisiones.
5. [`QA_PLAN_REVIEW.md`](QA_PLAN_REVIEW.md) — revisión independiente del plan.
6. [`ACTIVITY_LOG.md`](ACTIVITY_LOG.md) — track cronológico.
7. [`LESSONS.md`](LESSONS.md) — errores corregidos y reglas.
8. [`QA_REPORT.md`](QA_REPORT.md) — revisión de implementación y evidencia final.

## Caracterización (fase siguiente)

- [`BRIEF_CARACTER.md`](BRIEF_CARACTER.md) — brief creativo v0.1.
- [`PLAN_CARACTER.md`](PLAN_CARACTER.md) — plan v2 por fases (pendiente de QA).
- [`QA_PLAN_CARACTER.md`](QA_PLAN_CARACTER.md) — revisión del plan y Fase 0.

## Dónde está el código

```
app/src/main/java/mdv/chess/app/ui/cats/
├── model/    CamadaModels.kt
├── logic/    CamadaRhythm.kt · CamadaPatternLink.kt · CamadaSystems.kt
└── render/   CatPortrait.kt · CamadaCards.kt · CamadaPrototypeScreen.kt

app/src/debug/java/mdv/chess/app/ui/cats/preview/CamadaPreviews.kt
app/src/test/java/mdv/chess/app/ui/cats/logic/*Test.kt
```

## Cómo verlo

- **Android Studio:** abrir `CamadaPreviews.kt`; hay previews de pantalla
  completa (claro/oscuro), gato revelado a 0/0,4/1, teaser lejos/cerca, gato
  sellado, tier bajo API 26, movimiento reducido, fuente grande e inspector de
  capas. El render interactivo necesita `ui-tooling` (no se añadió porque no
  está en la caché offline; el proyecto ya tiene `ui-tooling-preview`).
- **Tests:** `./gradlew :app:testDebugUnitTest --tests "mdv.chess.app.ui.cats.logic.*"`
- **Dispositivo (opcional):** añadir temporalmente
  `<activity android:name=".CamadaPrototypeActivity" android:exported="true"/>`
  a `src/debug/AndroidManifest.xml` con el host documentado en el track; se
  retiró para no romper `PrivacyManifestTest`.

## Datos enmascarados

Rutas personales como `<WORKSPACE>` o `~/…`; seriales como `324651…`; nunca se
registran credenciales, keystores ni `local.properties`.
