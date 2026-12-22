package mdv.chess.app.data

/**
 * Reglas puras de selección y migración de temas.
 *
 * No dependen de Android ni de Compose: se prueban en JVM y las usan tanto
 * `AppPrefs` (persistencia) como los selectores de Ajustes y Onboarding.
 *
 * Contrato vigente (2026-12-21): el selector principal ofrece Sistema,
 * White Botanical y Dark Botanical; los 23 temas heredados y el personalizado
 * viven en “Avanzado · temas heredados”; White Botanical es el default.
 */
enum class ThemeFamily { BOTANICAL, LEGACY, CUSTOM }

enum class PrimaryThemeChoice(val mode: Int, val label: String) {
    SYSTEM(0, "Sistema"),
    WHITE(1, "White Botanical"),
    DARK(2, "Dark Botanical"),
}

/** Estado de tema resuelto al arrancar (clave persistida + modo). */
data class ThemeResolution(val key: String, val mode: Int)

object ThemePolicy {

    const val BOTANICAL_KEY = "botanical"
    const val CUSTOM_KEY = "custom_hud"
    /** Modo por defecto: White Botanical (1). Debe coincidir con WHITE.mode. */
    const val DEFAULT_MODE = 1

    /** Marca de migración única 0 → 1 para quien ya tenía botánico claro. */
    const val MIGRATION_FLAG = "theme_migration_botanical_v1"

    fun familyOf(key: String): ThemeFamily = when (key) {
        BOTANICAL_KEY -> ThemeFamily.BOTANICAL
        CUSTOM_KEY -> ThemeFamily.CUSTOM
        else -> ThemeFamily.LEGACY
    }

    /**
     * Elección principal activa, o `null` si manda un tema heredado/personalizado.
     * El modo 3 (Gótico) no aplica a botánico: se presenta como oscuro.
     */
    fun primaryChoice(key: String, mode: Int): PrimaryThemeChoice? =
        if (key != BOTANICAL_KEY) {
            null
        } else {
            when (mode) {
                0 -> PrimaryThemeChoice.SYSTEM
                2, 3 -> PrimaryThemeChoice.DARK
                else -> PrimaryThemeChoice.WHITE
            }
        }

    /** Clave y modo que se guardan al elegir una opción principal. */
    fun applyPrimary(choice: PrimaryThemeChoice): ThemeResolution =
        ThemeResolution(BOTANICAL_KEY, choice.mode)

    /**
     * Modo oscuro efectivo, idéntico a la regla histórica de la app:
     * 0 = sistema, 1 = claro, 2 = oscuro, 3 = gótico (oscuro).
     */
    fun effectiveDark(themeMode: Int, systemDark: Boolean): Boolean = when (themeMode) {
        1 -> false
        2, 3 -> true
        else -> systemDark
    }

    /**
     * Resolución inicial de las preferencias guardadas.
     *
     * - Sin clave: White Botanical (nuevo default).
     * - Clave heredada o personalizada: se respeta tal cual.
     * - `botanical` sin modo: White (conserva la apariencia clara anterior).
     * - `botanical` + 0: White una sola vez (la 0 no tenía efecto antes); luego
     *   el usuario puede elegir Sistema y se respeta.
     * - `botanical` + 3 (Gótico): Dark, porque Gótico no aplica a botánico.
     */
    fun resolveInitial(storedKey: String?, storedMode: Int?): ThemeResolution = when {
        storedKey == null -> ThemeResolution(BOTANICAL_KEY, DEFAULT_MODE)
        storedKey != BOTANICAL_KEY -> ThemeResolution(storedKey, storedMode ?: 0)
        storedMode == null -> ThemeResolution(BOTANICAL_KEY, DEFAULT_MODE)
        storedMode == 0 -> ThemeResolution(BOTANICAL_KEY, PrimaryThemeChoice.WHITE.mode)
        storedMode == 3 -> ThemeResolution(BOTANICAL_KEY, PrimaryThemeChoice.DARK.mode)
        else -> ThemeResolution(BOTANICAL_KEY, storedMode)
    }
}
