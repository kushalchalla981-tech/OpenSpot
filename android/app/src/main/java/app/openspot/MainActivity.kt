package app.openspot

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import app.openspot.app.AppContainer
import app.openspot.app.EncoreApp
import app.openspot.components.ShareSheet
import app.openspot.design.OpenSpotTheme
import app.openspot.components.ComponentHooks
import app.openspot.screens.CreditsPresenter
import app.openspot.screens.ImportFlow
import app.openspot.screens.WebSession
import app.openspot.screens.confirmDeletePlaylist
import app.openspot.screens.installPodcastHooks

/** The single activity. Dark only and edge to edge, like the iPhone app. */
@OptIn(ExperimentalComposeUiApi::class)
class MainActivity : ComponentActivity() {
    private lateinit var container: AppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        ShareSheet.attach(this)
        // What the Swift layers call directly and the Kotlin ones reach through hooks (AppHooks,
        // ComponentHooks): each screen group installs itself before the core starts.
        WebSession.install()
        ImportFlow.install()
        installPodcastHooks()
        CreditsPresenter.install()
        ComponentHooks.confirmDeletePlaylist = { app, id, name -> confirmDeletePlaylist(app, id, name) }
        // EncoreApp.swift: the launch arguments (this intent's extras), the core, then the root.
        container = AppContainer(applicationContext, intent)
        setContent {
            // Test tags are the iOS accessibility identifiers: exposed as resource ids (sheets and
            // dialogs included), so uiautomator finds elements by the names the XCUITests use.
            Box(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
                OpenSpotTheme { EncoreApp(container) }
            }
        }
        // A link opened the app (iOS: `.onOpenURL`). A restored activity doesn't open it again.
        if (savedInstanceState == null) open(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        open(intent)
    }

    private fun open(intent: Intent?) {
        // A link shared to OpenSpot: the first https link in the text.
        if (intent?.action == Intent.ACTION_SEND) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
            Regex("https?://\\S+").find(text)?.value?.let { container.openUrl(it) }
            return
        }
        if (intent?.action != Intent.ACTION_VIEW) return
        intent.dataString?.let { container.openUrl(it) }
    }
}
