// Debug builds only: the shell over the mock core, driven to a state by deep links (as the iOS
// snapshot tests drive RootView), so each can be screenshotted and held against the iOS snapshots.
//
//   adb shell am start -n app.openspotmusic.android.shell/app.openspot.gallery.ShellActivity -e page nowplaying
//   pages: home | home-loading | home-error | home-empty | mini | mini-long | mini-device | offline | nowplaying | np-device | queue | lyrics |
//          toast | episode | video | core-failed
//   or any links: -e links "openspot://play/LOCALPLAYLIST:1?index=1&pause=1 openspot://queue"
//   extras: -e route "Kitchen Speaker" (a fake output device), -e art live (real covers)
//   -e setup <name>: what an iOS snapshot test's `setup:` closure does after the links (ShellSetups.kt)
//   standalone views (VideoTests / SyncActionsSnapshotTests): credits-card | video-inline | video-peek
package app.openspot.gallery

import android.graphics.Color as PlatformColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import app.openspot.app.AppModel
import app.openspot.app.CoreStartFailedView
import app.openspot.app.CoreStartFailure
import app.openspot.app.ProvideApp
import app.openspot.components.Marquee
import app.openspot.components.ShareSheet
import app.openspot.core.FixtureSource
import app.openspot.core.MockCoreClient
import app.openspot.design.ArtworkCache
import app.openspot.design.OpenSpotTheme
import app.openspot.playback.AudioRoute
import app.openspot.playback.OrientationLock
import app.openspot.shell.RootView
import kotlinx.coroutines.delay

class ShellActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(PlatformColor.TRANSPARENT), SystemBarStyle.dark(PlatformColor.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Deterministic covers and titles at rest, as in the iOS snapshot tests.
        ArtworkCache.stubbed = intent.getStringExtra("art") != "live"
        Marquee.atRest = true
        ShareSheet.attach(this)
        // The hooks MainActivity installs.
        app.openspot.app.AppEnvironment.context = applicationContext
        app.openspot.screens.WebSession.install()
        app.openspot.screens.ImportFlow.install()
        app.openspot.screens.installPodcastHooks()
        app.openspot.screens.CreditsPresenter.install()
        app.openspot.components.ComponentHooks.confirmDeletePlaylist = { a, id, name -> app.openspot.screens.confirmDeletePlaylist(a, id, name) }
        AudioRoute.shared.fake = intent.getStringExtra("route")
        val play = "openspot://play/LOCALPLAYLIST:1?index=1&pause=1"
        val lateNightDrive = "openspot://play/LOCALPLAYLIST:1?index=3&pause=1"
        val longTitle = "openspot://play/LOCALPLAYLIST:1?index=9&pause=1"
        val page = intent.getStringExtra("page") ?: "home"
        val links: List<String> = intent.getStringExtra("links")?.split(" ") ?: when (page) {
            "mini" -> listOf(lateNightDrive)
            "mini-long" -> listOf(longTitle)
            "mini-device" -> { AudioRoute.shared.fake = "Kitchen Speaker"; listOf(lateNightDrive) }
            "offline" -> listOf(lateNightDrive, "openspot://offline?on=1")
            "nowplaying" -> listOf(play, "openspot://nowplaying")
            "np-device" -> { AudioRoute.shared.fake = "Living Room"; listOf(longTitle, "openspot://nowplaying") }
            "np-cards" -> listOf(play, "openspot://nowplaying", "openspot://nowplaying?cards=1")
            "queue" -> listOf(play, "openspot://queue")
            "lyrics" -> listOf(play, "openspot://lyrics")
            "toast" -> listOf(play, "openspot://toast")
            "episode" -> listOf("openspot://play-episode/1rn_Clc-MM0?open=1&pause=1")
            "smart" -> listOf("openspot://play/LOCALPLAYLIST:1?index=0&pause=1&smart=1&open=1")
            else -> emptyList()
        }
        if (page == "core-failed") {
            setContent { OpenSpotTheme { CoreStartFailedView(CoreStartFailure(raw = "database: unable to open database file (code 14)")) {} } }
            return
        }
        val app = AppModel(MockCoreClient(FixtureSource.assets(this)))
        OrientationLock.attach(this)
        val setup = intent.getStringExtra("setup")
        if (page in standalonePages) {
            setContent { OpenSpotTheme { ProvideApp(app) { Standalone(page, app) } } }
            return
        }
        setContent {
            OpenSpotTheme {
                ProvideApp(app) {
                    LaunchedEffect(Unit) {
                        app.start()
                        for (l in links) { app.router.handle(l, app); delay(450) }
                        if (setup != null) shellSetup(setup, app)
                        // The Home states ParityGaps2Tests sets after Home has loaded.
                        if (page.startsWith("home-")) {
                            delay(700)
                            if (page == "home-empty") app.settings.madeForYou = emptyList()
                            app.home.shelves = emptyList()
                            app.home.loaded = page == "home-empty"
                            app.home.failed = page == "home-error"
                        }
                    }
                    RootView()
                }
            }
        }
    }
}
