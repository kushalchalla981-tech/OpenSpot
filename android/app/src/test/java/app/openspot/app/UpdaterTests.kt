// The update check's pure parts (app/Updater.kt): version order as `ui/src/lib/version.check.ts`,
// the asset picked for a phone, and the checksum line read from SHA256SUMS.
package app.openspot.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdaterTests {
    @Test fun versionOrder() {
        assertTrue(AppVersion.isNewer("1.0.5", "1.0.4"))
        assertTrue(AppVersion.isNewer("1.1.0", "1.0.9"))
        assertTrue(AppVersion.isNewer("1.1.0", "1.1.0-rc.2"))
        assertTrue(AppVersion.isNewer("1.1.0-rc.10", "1.1.0-rc.9"))
        assertFalse(AppVersion.isNewer("1.1.0-rc.2", "1.1.0"))
        assertFalse(AppVersion.isNewer("1.0.4", "1.0.4"))
        assertFalse(AppVersion.isNewer("1.0.3", "1.0.4"))
        assertFalse(AppVersion.isNewer("banana", "1.0.4"))
        assertTrue(AppVersion.isPrerelease("1.0.4-rc.12"))
    }

    private val release = """{"tag_name":"v1.0.5","assets":[
        {"name":"OpenSpot-android.apk","browser_download_url":"https://x/OpenSpot-android.apk"},
        {"name":"OpenSpot-1.0.5-android-arm64.apk","browser_download_url":"https://x/arm64.apk"},
        {"name":"OpenSpot-1.0.5-android-universal.apk","browser_download_url":"https://x/universal.apk"},
        {"name":"SHA256SUMS","browser_download_url":"https://x/SHA256SUMS"}]}"""

    @Test fun sameVersionRequiresANewerRevision() {
        val refreshed = release.replaceFirst("{", """{"revision":2,""")
        val abis = listOf("arm64-v8a")
        assertEquals("1.0.5", AppUpdater.pick(refreshed, "1.0.5", abis, 1)?.version)
        assertNull(AppUpdater.pick(refreshed, "1.0.5", abis, 2))
        assertNull(AppUpdater.pick(refreshed, "1.0.5", abis, 3))
        assertNull(AppUpdater.pick(refreshed, "1.0.6", abis, 1))
    }

    @Test fun picksTheAbiThenUniversal() {
        assertEquals("https://x/arm64.apk", AppUpdater.pick(release, "1.0.4", listOf("arm64-v8a", "armeabi-v7a"))?.apkUrl)
        val u = AppUpdater.pick(release, "1.0.4", listOf("x86_64"))
        assertEquals("OpenSpot-1.0.5-android-universal.apk", u?.apkName)
        assertEquals("1.0.5", u?.version)
        assertEquals("https://x/SHA256SUMS", u?.sumsUrl)
    }

    @Test fun onlyNewerAndOnlyWithAnAndroidBuildAndChecksums() {
        assertNull(AppUpdater.pick(release, "1.0.5", listOf("arm64-v8a")))
        assertNull(AppUpdater.pick(release, "1.0.6-rc.1", listOf("arm64-v8a")))
        assertNull(AppUpdater.pick("""{"tag_name":"v1.0.5","assets":[{"name":"OpenSpot.dmg","browser_download_url":"https://x/d"},{"name":"SHA256SUMS","browser_download_url":"https://x/s"}]}""", "1.0.4", listOf("arm64-v8a")))
        assertNull(AppUpdater.pick(release.replace("SHA256SUMS", "sums.txt"), "1.0.4", listOf("arm64-v8a")))
    }

    @Test fun checksumLine() {
        val sums = "aa11  OpenSpot.dmg\nBB22  OpenSpot-1.0.5-android-arm64.apk\ncc33 *dist/OpenSpot-1.0.5-android-universal.apk\n"
        assertEquals("bb22", AppUpdater.checksum(sums, "OpenSpot-1.0.5-android-arm64.apk"))
        assertEquals("cc33", AppUpdater.checksum(sums, "OpenSpot-1.0.5-android-universal.apk"))
        assertNull(AppUpdater.checksum(sums, "OpenSpot-android.apk"))
    }
}
