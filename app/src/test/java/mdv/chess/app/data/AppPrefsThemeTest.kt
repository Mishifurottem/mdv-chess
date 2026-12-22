package mdv.chess.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Persistencia real del tema: default White Botanical, respeto de un tema
 * heredado y migración única de la apariencia botánica clara.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppPrefsThemeTest {

    private lateinit var context: Context
    private lateinit var prefs: SharedPreferences

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        prefs = context.getSharedPreferences("mdv_chess_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        AppPrefs.resetForTests()
    }

    @After
    fun tearDown() {
        AppPrefs.resetForTests()
    }

    @Test
    fun `instalacion nueva arranca en White Botanical`() {
        val appPrefs = AppPrefs.of(context)
        assertEquals("botanical", appPrefs.globalThemeKey)
        assertEquals(1, appPrefs.themeMode)
        assertEquals(true, prefs.getBoolean(ThemePolicy.MIGRATION_FLAG, false))
    }

    @Test
    fun `un tema heredado guardado se conserva`() {
        prefs.edit().putString("global_theme", "mdv_terminal").putInt("theme_mode", 2).commit()
        val appPrefs = AppPrefs.of(context)
        assertEquals("mdv_terminal", appPrefs.globalThemeKey)
        assertEquals(2, appPrefs.themeMode)
    }

    @Test
    fun `botanico claro previo se migra una vez y luego se respeta Sistema`() {
        prefs.edit().putString("global_theme", "botanical").putInt("theme_mode", 0).commit()
        val first = AppPrefs.of(context)
        assertEquals(1, first.themeMode)

        first.updatePrimaryTheme(PrimaryThemeChoice.SYSTEM)
        AppPrefs.resetForTests()
        val second = AppPrefs.of(context)
        assertEquals(0, second.themeMode)
    }

    @Test
    fun `la seleccion persiste entre instancias`() {
        val first = AppPrefs.of(context)
        first.updatePrimaryTheme(PrimaryThemeChoice.DARK)
        AppPrefs.resetForTests()

        val second = AppPrefs.of(context)
        assertEquals("botanical", second.globalThemeKey)
        assertEquals(2, second.themeMode)
    }

    @Test
    fun `volver de un heredado conserva la ultima luz botanica`() {
        prefs.edit().putString("global_theme", "botanical").putInt("theme_mode", 2).commit()
        val appPrefs = AppPrefs.of(context)
        appPrefs.updateGlobalThemeKey("gothic_mate")
        assertEquals("gothic_mate", appPrefs.globalThemeKey)

        appPrefs.updateGlobalThemeKey("botanical")
        assertEquals(2, appPrefs.themeMode)
    }
}
