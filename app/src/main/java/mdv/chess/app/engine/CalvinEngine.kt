package mdv.chess.app.engine

import java.io.File

/**
 * Calvin (MIT) ejecutado en ART mediante `app_process`.
 *
 * El dex y la red NNUE se copian de assets a filesDir. Como `app_process` es un binario
 * del sistema, Android permite ejecutarlo (no así un binario propio en el data dir) y
 * carga el dex por classpath. Calvin fue modificado para Android: bucles escalares en
 * lugar de la Java Vector API, Hash por defecto reducido y ruta externa de la red.
 */
val CalvinEngineId = EngineId(
    key = "calvin",
    name = "Calvin (Java)",
    kind = EngineKind.UCI,
    description = "Calvin 6.1.1 (MIT) en ART vía app_process. NNUE escalar adaptado a Android.",
)

class CalvinEngine(
    dex: File,
    nnue: File,
    workingDirectory: File,
) : UciChessEngine(
    CalvinEngineId,
    UciEngineClient(
        command = listOf("/system/bin/app_process", "/system/bin", "com.kelseyde.calvin.Application"),
        environment = mapOf(
            "CLASSPATH" to dex.absolutePath,
            "CALVIN_NNUE" to nnue.absolutePath,
        ),
        workingDirectory = workingDirectory,
    ),
)
