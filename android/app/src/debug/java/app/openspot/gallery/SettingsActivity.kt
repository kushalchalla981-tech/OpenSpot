// Debug builds only: the settings group's screens (Settings and its pages, Devices and the linking
// sheet, the YouTube sign-in sheet, the side menu, the sleep timer) over the mock core, one per
// `-e page <name>`, to hold against ios/Encore/EncoreTests/__Snapshots__/{Settings,DeviceSync}SnapshotTests.
//
//   android/scripts/shot.sh out.png -n app.openspotmusic.android.settings/app.openspot.gallery.SettingsActivity -e page playback
//   pages: settings | account | account-signed-in | content | playback | privacy | quality | storage |
//          datasaver | about | eq | eq-rock | podcasts | recover | side-menu | side-menu-linked | sleep |
//          devices-linked | devices-error | link-intro | link-show | link-show-expired | link-show-tries |
//          link-enter | link-linked | link-scan | error-wrong | error-expired | error-unreachable |
//          error-network | welcome | hint | signin
package app.openspot.gallery

import android.graphics.Color as PlatformColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.openspot.app.AppEnvironment
import app.openspot.app.AppModel
import app.openspot.app.ProvideApp
import app.openspot.app.SettingsPage
import app.openspot.app.SheetSubject
import app.openspot.components.Marquee
import app.openspot.components.ShareSheet
import app.openspot.core.FixtureSource
import app.openspot.core.MockCoreClient
import app.openspot.design.Alert
import app.openspot.design.ArtworkCache
import app.openspot.design.ButtonRole
import app.openspot.design.Detent
import app.openspot.design.DialogButton
import app.openspot.design.FullScreenCover
import app.openspot.design.LocalOverlayBackdrop
import app.openspot.design.Material
import app.openspot.design.Palette
import app.openspot.design.PresentationBackground
import app.openspot.design.PresentationCornerRadius
import app.openspot.design.PresentationDetents
import app.openspot.design.PresentationDragIndicator
import app.openspot.design.Radius
import app.openspot.design.Sheet
import app.openspot.design.Space
import app.openspot.design.OpenSpotTheme
import app.openspot.design.material
import app.openspot.screens.DeviceLinkHint
import app.openspot.screens.DeviceLinkWelcome
import app.openspot.screens.LinkDeviceSheet
import app.openspot.screens.SettingsPageView
import app.openspot.screens.SettingsView
import app.openspot.screens.SideMenu
import app.openspot.screens.SleepTimerSheet
import app.openspot.screens.WebSession
import app.openspot.screens.linkCodeAutoFocus
import kotlinx.coroutines.delay
import java.net.HttpCookie

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(PlatformColor.TRANSPARENT), SystemBarStyle.dark(PlatformColor.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Deterministic covers and titles at rest, no keyboard, as in the iOS snapshot tests.
        ArtworkCache.stubbed = true
        Marquee.atRest = true
        linkCodeAutoFocus = intent.getStringExtra("keyboard") == "1"
        ShareSheet.attach(this)
        AppEnvironment.context = applicationContext
        WebSession.install()
        val page = intent.getStringExtra("page") ?: "settings"
        val mock = MockCoreClient(FixtureSource.assets(this))
        val app = AppModel(mock)
        setContent {
            OpenSpotTheme {
                ProvideApp(app) {
                    var ready by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        app.start()
                        app.toast = null
                        val d = app.devices
                        fun link(s: String) = app.router.handle("openspot://$s", app)
                        when (page) {
                            "account-signed-in" -> app.account.complete(with = listOf(HttpCookie("SAPISID", "s").apply { domain = ".youtube.com"; path = "/" }))
                            "eq-rock" -> { app.settings.refresh(); app.settings.setEqPreset("Rock"); delay(200) }
                            "devices-linked", "side-menu-linked", "link-linked" -> { mock.mockSyncLink(lastSyncAgo = if (page == "devices-linked") 120.0 else 5.0); d.refresh() }
                            "devices-error" -> { mock.mockSyncLink(pending = 12, error = "relay: timeout", lastSyncAgo = 600.0); d.refresh() }
                        }
                        when (page) {
                            "side-menu", "side-menu-linked" -> app.router.sideMenuOpen = true
                            "sleep" -> app.sheet = SheetSubject.SleepTimer
                            "link-intro" -> link("link-device")
                            "link-show" -> { link("link-device?step=show"); delay(200); d.nowOverride = (d.shown?.expiresAt ?: 0.0) - 299 }
                            "link-show-expired" -> link("link-device?step=show&end=expired")
                            "link-show-tries" -> link("link-device?step=show&end=tries")
                            "link-enter" -> link("link-device?step=enter&code=482")
                            "link-scan" -> link("link-device?step=scan")
                            "link-linked" -> link("link-device?step=success")
                            "error-wrong" -> link("link-device?step=enter&error=wrong_code:2")
                            "error-expired" -> link("link-device?step=enter&error=not_pairing")
                            "error-unreachable" -> link("link-device?step=enter&code=482913&error=no_host")
                            "error-network" -> link("link-device?step=enter&code=482913&error=local_network")
                            "welcome" -> d.welcomeOpen = true
                            "hint" -> d.forceHint = true
                            "signin" -> app.account.signInOpen = true
                        }
                        ready = true
                    }
                    Box(Modifier.fillMaxSize().background(Palette.base)) {
                        if (ready) {
                            val sub = SettingsPage.entries.firstOrNull { it.rawValue == page.removeSuffix("-signed-in").removeSuffix("-rock") }
                            when {
                                page == "signin" -> SettingsPageView(SettingsPage.account)
                                page == "hint" -> Box(Modifier.statusBarsPadding().padding(Space.gutter)) { if (app.devices.showsHint) DeviceLinkHint() }
                                sub != null -> SettingsPageView(sub)
                                else -> SettingsView()
                            }
                            // What Shell/RootView puts around the screens.
                            SideMenu()
                            Sheet(item = app.sheet, onDismiss = { app.sheet = null }) { s ->
                                PresentationDragIndicator(true)
                                PresentationBackground { SheetGlass() }
                                PresentationCornerRadius(Radius.glassSheet)
                                if (s == SheetSubject.SleepTimer) { PresentationDetents(Detent.height(470.dp)); SleepTimerSheet() }
                            }
                            Sheet(isPresented = app.devices.sheetOpen, onDismiss = { app.devices.closed() }) {
                                PresentationDetents(Detent.large)
                                PresentationDragIndicator(true)
                                PresentationBackground { SheetGlass() }
                                PresentationCornerRadius(Radius.glassSheet)
                                LinkDeviceSheet()
                            }
                            FullScreenCover(isPresented = app.devices.welcomeOpen, onDismiss = { app.devices.welcomeOpen = false }) { DeviceLinkWelcome() }
                            val c = app.confirm
                            var last by remember { mutableStateOf(c) }
                            if (c != null) last = c
                            Alert(last?.title ?: "", isPresented = c != null, onDismiss = { app.confirm = null }, message = last?.message,
                                buttons = listOf(DialogButton("Cancel", ButtonRole.cancel), DialogButton(last?.action ?: "", ButtonRole.destructive) { last?.run?.invoke() }))
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun SheetGlass() {
    Box(Modifier.fillMaxSize().material(LocalOverlayBackdrop.current, Material.ultraThin).background(Color(0xFF1C1C1C).copy(alpha = 0.78f)))
}
