# Calvin 6.1.1 en MDV Chess

- Fuente: https://github.com/kelseyde/calvin-chess-engine (tag 6.1.1)
- Licencia: MIT (`LICENSE` copiado aquí y en `app/src/main/assets/calvin/LICENSE`)
- Red NNUE: `calvin1024_8b.nnue` del mismo repositorio.
- Artefacto incluido: `classes.dex` (compilado con d8, min-api 26) y la red, en
  `app/src/main/assets/calvin/`.

## Modificaciones para Android

1. `evaluation/Accumulator.java`: bucles SIMD de la Java Vector API reemplazados por
   bucles escalares equivalentes.
2. `evaluation/activation/Crelu.java` y `Screlu.java`: implementación escalar.
3. `engine/EngineConfig.java`: `defaultHashSizeMb` 256 → 16.
4. `tables/tt/TranspositionTable.java`: tamaño máximo 32 MB.
5. `evaluation/Network.java`: la red puede cargarse desde la ruta de la variable de
   entorno `CALVIN_NNUE` (usada por la app), con respaldo al recurso del classpath.

## Ejecución

La app copia el dex y la red a `filesDir/calvin` y ejecuta:

```
/system/bin/app_process /system/bin com.kelseyde.calvin.Application
CLASSPATH=<dex>  CALVIN_NNUE=<red>
```

`app_process` es un binario del sistema (permitido por SELinux); el dex se marca de
solo lectura porque ART rechaza dex escribibles. El motor habla UCI con la app.
