# AGENTS.md — ZYVRAX

Instrucciones para agentes de código (OpenCode y similares) que trabajen en este repo.

## Contexto

- App Android offline/privacy-first en Kotlin + Compose. Paquete `mdv.chess.app`.
- Build con Gradle 8.11.1 (wrapper) y JDK 17+ (`JAVA_HOME`; probado 21). Toolchain exacto en `docs/BUILD.md`.
- El repo es `Mishifurottem/mdv-chess`. Rama de trabajo actual: `feat/ecosystem-v4`.

## Reglas del proyecto

- Verificar con `./gradlew :app:assembleDebug :app:testDebugUnitTest` antes de dar algo por terminado.
- Probar en el dispositivo físico (ADB) antes de declarar una UI verificada; si no hay dispositivo, decirlo explícitamente.
- No hacer push ni publicar releases sin decisión explícita del usuario.
- No commitear secretos, keystores, `local.properties` ni APKs (ver `.gitignore`).
- Un commit por unidad de trabajo, mensaje en español con prefijo `feat|fix|docs|test|chore`.
- Ejecutar tareas Gradle de una en una en máquinas con poca RAM.

## Herramientas del agente

- Skill `engine-dev`: flujo medido para mejorar el motor (`.opencode/skills/engine-dev/SKILL.md`).
- `/motor <objetivo>`: inicia una iteración de mejora del motor.
- `/leccion <texto>`: registra una lección en `docs/agent-lessons.md`.
- `docs/engine-log.md`: registro de experimentos del motor (base, resultado, decisión).

## Aprender de los errores (obligatorio)

Al empezar cada sesión, **lee** `docs/agent-lessons.md`.

Cuando cometas un error y lo corrijas (un test que fallaba, un build roto, una API
mal usada, un supuesto equivocado del usuario o del código), **antes de seguir**
añade una entrada al final de `docs/agent-lessons.md` con este formato:

```md
## AAAA-MM-DD — Título corto
- Síntoma: qué falló y cómo se notó.
- Causa: por qué pasó.
- Corrección: qué se hizo.
- Regla: qué hacer siempre a partir de ahora.
```

No borres lecciones antiguas; si una deja de aplicar, márcala como
`(obsoleta: motivo)`.
