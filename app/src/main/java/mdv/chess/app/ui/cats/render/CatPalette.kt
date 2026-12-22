package mdv.chess.app.ui.cats.render

import androidx.compose.ui.graphics.Color
import mdv.chess.app.ui.cats.model.CatMarking

data class CatPalette(
    val fur: Color,
    val furShade: Color,
    val furLight: Color,
    val innerEar: Color,
    val eye: Color,
    val nose: Color,
    val accent: Color,
    val marking: CatMarking,
)

object CatPalettes {

    private val Ink = Color(0xFF2A2E27)

    private val byId: Map<String, CatPalette> = mapOf(
        "rulo" to CatPalette(Color(0xFFD98A4A), Color(0xFF9B5A2B), Color(0xFFF3CBA0), Color(0xFFE9A7A0), Color(0xFF7E8C3A), Color(0xFF7A4438), Color(0xFF8FA36B), CatMarking.TABBY),
        "chismoso" to CatPalette(Color(0xFF9A958C), Color(0xFF6B675F), Color(0xFFE4DFD4), Color(0xFFD8A9A2), Color(0xFFC79A3C), Color(0xFF7C5B55), Color(0xFF7D9B5C), CatMarking.TABBY),
        "noctis" to CatPalette(Color(0xFF4A5560), Color(0xFF2C343C), Color(0xFFB9C2C8), Color(0xFF8E7C86), Color(0xFF9FC4D4), Color(0xFF3A3F44), Color(0xFF5E7F8C), CatMarking.MASK),
        "cheto" to CatPalette(Color(0xFFE3D2B4), Color(0xFFA98B63), Color(0xFFF7EEDD), Color(0xFFD9A79C), Color(0xFFD3A63F), Color(0xFF8A5D52), Color(0xFFA98B63), CatMarking.PATCH),
        "tamal" to CatPalette(Color(0xFFE8C39A), Color(0xFFC08F63), Color(0xFFFAEBD8), Color(0xFFE7A9A0), Color(0xFF3A3A32), Color(0xFF9B6759), Color(0xFFBF9A6A), CatMarking.PLAIN),
        "rubico" to CatPalette(Color(0xFFEDEAE1), Color(0xFF8C8C86), Color(0xFFFFFFFF), Color(0xFFD8B5AE), Color(0xFF7FA9B8), Color(0xFF8A6A64), Color(0xFF6F7F78), CatMarking.PATCH),
        "tostada" to CatPalette(Color(0xFFE8B48C), Color(0xFFB97D57), Color(0xFFFBE6D3), Color(0xFFE2A79C), Color(0xFFA88B4A), Color(0xFF90685C), Color(0xFFC99A6A), CatMarking.TABBY),
        "copito" to CatPalette(Color(0xFFDCDDD8), Color(0xFF9FA3A0), Color(0xFFFFFFFF), Color(0xFFD8B5B0), Color(0xFF7FA6C4), Color(0xFF8A7770), Color(0xFF8FB0A2), CatMarking.PLAIN),
        "turbo" to CatPalette(Color(0xFFE0914F), Color(0xFFA85F2C), Color(0xFFF7D2A8), Color(0xFFE5A29A), Color(0xFF6F8C45), Color(0xFF84513F), Color(0xFF9BB06B), CatMarking.TABBY),
        "sardina" to CatPalette(Color(0xFFCBB58E), Color(0xFF957C56), Color(0xFFF2E5CC), Color(0xFFD9A79C), Color(0xFF5E9A94), Color(0xFF7C6252), Color(0xFF7FA89A), CatMarking.SPOTTED),
        "mopa" to CatPalette(Color(0xFF8C8378), Color(0xFF5C554C), Color(0xFFE9DCC8), Color(0xFFD2A29A), Color(0xFFC99A4A), Color(0xFF6E554E), Color(0xFF8A9A72), CatMarking.CALICO),
    )

    fun of(catId: String): CatPalette = byId[catId] ?: CatPalette(
        fur = Color(0xFFB9B2A4),
        furShade = Color(0xFF8A8376),
        furLight = Color(0xFFEDE8DD),
        innerEar = Color(0xFFD8A9A2),
        eye = Color(0xFF7D9B5C),
        nose = Ink.copy(alpha = 0.7f),
        accent = Color(0xFF7D9B5C),
        marking = CatMarking.PLAIN,
    )
}
