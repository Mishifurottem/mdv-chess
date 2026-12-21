package mdv.chess.app.ui.cats.render

import kotlin.math.min

/**
 * Geometría pura del retrato en un espacio de 100×100.
 *
 * Vive en su propio archivo sin imports de Compose Graphics para poder probarse
 * en la JVM: cargar `CatPortraitKt` inicializa `Path` y compañía, que no existen
 * fuera de Android/Robolectric.
 */

/** Escala uniforme: usa el lado menor para no deformar al gato. */
internal fun portraitScale(width: Float, height: Float): Float =
    min(width, height).coerceAtLeast(0f) / 100f

/** Centrado horizontal (letterbox). */
internal fun portraitOffsetX(width: Float, height: Float): Float =
    (width - 100f * portraitScale(width, height)) / 2f

/** Centrado vertical (letterbox). */
internal fun portraitOffsetY(width: Float, height: Float): Float =
    (height - 100f * portraitScale(width, height)) / 2f
