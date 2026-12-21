package mdv.chess.app.privacy

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Auditoría del manifiesto fusionado del APK: permisos y respaldo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PrivacyManifestTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `no pide INTERNET ni POST_NOTIFICATIONS`() {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS,
        )
        val permissions = info.requestedPermissions?.toSet().orEmpty()
        assertFalse(Manifest.permission.INTERNET in permissions)
        assertFalse("android.permission.POST_NOTIFICATIONS" in permissions)
        assertTrue(Manifest.permission.VIBRATE in permissions)
        // Solo el permiso interno que genera AndroidX.
        assertEquals(
            setOf(
                Manifest.permission.VIBRATE,
                "mdv.chess.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            ),
            permissions,
        )
    }

    @Test
    fun `el respaldo del sistema esta desactivado`() {
        val app = context.applicationInfo
        assertEquals(0, app.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }

    @Test
    fun `los componentes son exactamente los esperados`() {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or
                PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS,
        )
        // Solo MainActivity es propio; el resto son componentes internos de AndroidX.
        assertEquals(listOf("mdv.chess.app.MainActivity"), info.activities?.map { it.name })
        assertEquals(listOf("androidx.room.MultiInstanceInvalidationService"), info.services?.map { it.name })
        assertEquals(listOf("androidx.profileinstaller.ProfileInstallReceiver"), info.receivers?.map { it.name })
        assertEquals(listOf("androidx.startup.InitializationProvider"), info.providers?.map { it.name })
    }
}
