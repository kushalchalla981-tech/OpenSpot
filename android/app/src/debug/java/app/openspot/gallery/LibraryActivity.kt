// Debug builds only: the `library` group's screens over the mock core, one per `-e page <name>`,
// to hold against the iOS snapshots (android/PORTING.md).
//
//   android/scripts/shot.sh out.png -n app.openspotmusic.android.library/app.openspot.gallery.LibraryActivity -e page library
//   pages: library | library-grid | library-playing | home | home-loading | home-error | home-empty |
//          folder | folder-menu | name-folder | name-playlist | history | history-top |
//          add-to-playlist | edit-playlist | add-songs | recover
//   -e link "encore://library?filter=Playlists encore://sort": deep links to run first (space separated).
package app.openspot.gallery

import android.graphics.Color as PlatformColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.openspot.app.AppModel
import app.openspot.app.ProvideApp
import app.openspot.app.Route
import app.openspot.app.SheetSubject
import app.openspot.app.Tab
import app.openspot.components.ActionSheet
import app.openspot.components.FittedActionSheet
import app.openspot.components.Marquee
import app.openspot.core.FixtureSource
import app.openspot.core.MockCoreClient
import app.openspot.design.Alert
import app.openspot.design.ArtworkCache
import app.openspot.design.ButtonRole
import app.openspot.design.Detent
import app.openspot.design.DialogButton
import app.openspot.design.NavigationStack
import app.openspot.design.Palette
import app.openspot.design.PresentationBackground
import app.openspot.design.PresentationCornerRadius
import app.openspot.design.PresentationDetents
import app.openspot.design.PresentationDragIndicator
import app.openspot.design.Radius
import app.openspot.design.ScrollView
import app.openspot.design.Sheet
import app.openspot.design.Space
import app.openspot.design.OpenSpotTheme
import app.openspot.design.Text
import app.openspot.design.Typo
import app.openspot.screens.AddSongsSheet
import app.openspot.screens.AddToPlaylistSheet
import app.openspot.screens.EditPlaylistSheet
import app.openspot.screens.FolderView
import app.openspot.screens.HistoryView
import app.openspot.screens.HomeView
import app.openspot.screens.LibraryView
import app.openspot.screens.NameSheet
import app.openspot.screens.NameSheetKind
import app.openspot.screens.RecoverPlaylistsSettings
import app.openspot.shell.SheetGlass
import kotlinx.coroutines.delay

class LibraryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(PlatformColor.TRANSPARENT), SystemBarStyle.dark(PlatformColor.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Deterministic covers and titles at rest, as in the iOS snapshot tests.
        ArtworkCache.stubbed = intent.getStringExtra("art") != "live"
        Marquee.atRest = true
        val page = intent.getStringExtra("page") ?: "library"
        val links = intent.getStringExtra("link")?.split(" ")?.filter { it.isNotEmpty() } ?: emptyList()
        val app = AppModel(MockCoreClient(FixtureSource.assets(this)))
        setContent {
            OpenSpotTheme {
                ProvideApp(app) {
                    var ready by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        app.start()
                        setup(page, app)
                        for (l in links) { app.router.handle(l, app); delay(300) }
                        app.toast = null
                        ready = true
                    }
                    Box(Modifier.fillMaxSize().background(Palette.base)) {
                        if (ready) Page(page, app)
                    }
                    Sheets(app)
                }
            }
        }
    }
}

/** The state each page's iOS snapshot test sets up before it opens the screen. */
private suspend fun setup(page: String, app: AppModel) {
    when (page) {
        "library-grid" -> app.libraryGrid = true
        "library-playing" -> { app.router.handle("encore://play/LOCALPLAYLIST:1?index=0&pause=1", app); delay(800) }
        "home-loading" -> { app.home.shelves = emptyList(); app.home.loaded = false; app.home.failed = false }
        "folder", "folder-menu" -> app.router.setPath(Tab.library, listOf(Route.Folder("FOLDER:1")))
        "name-folder" -> app.sheet = SheetSubject.NewFolder
        "name-playlist" -> app.sheet = SheetSubject.NewPlaylist
        "add-to-playlist" -> app.sheet = SheetSubject.AddToPlaylist(listOf((app.core as MockCoreClient).pool[1]))
        "edit-playlist" -> app.sheet = SheetSubject.EditPlaylist("LOCALPLAYLIST:1")
        "add-songs" -> app.sheet = SheetSubject.AddSongs("LOCALPLAYLIST:1", "Late Night Drive")
        "recover" -> { runCatching { app.core.deletePlaylist(id = "LOCALPLAYLIST:2") }; app.library.refresh() }
    }
    if (page.startsWith("library") || page.startsWith("folder") || page.startsWith("name") || page == "edit-playlist" || page == "add-songs") app.router.tab = Tab.library
}

@Composable
private fun Page(page: String, app: AppModel) {
    when {
        page.startsWith("home") -> HomeView()
        page == "history" -> HistoryView()
        page == "history-top" -> HistoryView(tab = HistoryView.Tab.top)
        page == "recover" -> ScrollView(Modifier.fillMaxSize().statusBarsPadding()) {
            Column {
                Text("Recover playlists", Modifier.padding(horizontal = Space.gutter).padding(top = 52.dp), font = Typo.pageTitle)
                RecoverPlaylistsSettings()
            }
        }
        else -> NavigationStack(path = app.router.path(app.router.tab), onPop = { app.router.pop() }, root = {
            if (app.router.tab == Tab.home) HomeView() else LibraryView()
        }) { route ->
            when (route) {
                is Route.Folder -> FolderView(id = route.id)
                Route.History -> HistoryView()
                else -> Box(Modifier.fillMaxSize().background(Palette.base), contentAlignment = Alignment.Center) { Text("$route", font = Typo.rowSubtitle, color = Palette.subdued) }
            }
        }
    }
}

/** What the Shell's RootView does with `app.sheet` and `app.confirm`. */
@Composable
private fun Sheets(app: AppModel) {
    Sheet(item = app.sheet, onDismiss = { app.sheet = null }) { s ->
        when (s) {
            SheetSubject.Create, SheetSubject.Sort -> {}
            SheetSubject.NewFolder, SheetSubject.NewPlaylist, is SheetSubject.AddToPlaylist, is SheetSubject.EditPlaylist, is SheetSubject.AddSongs -> PresentationDetents(Detent.large)
            else -> PresentationDetents(Detent.medium, Detent.large)
        }
        PresentationDragIndicator(true)
        PresentationBackground { SheetGlass() }
        PresentationCornerRadius(Radius.glassSheet)
        when (s) {
            SheetSubject.NewFolder -> NameSheet(kind = NameSheetKind.folder)
            SheetSubject.NewPlaylist -> NameSheet(kind = NameSheetKind.playlist)
            is SheetSubject.EditPlaylist -> EditPlaylistSheet(id = s.playlistId)
            is SheetSubject.AddSongs -> AddSongsSheet(id = s.playlistId, name = s.name)
            SheetSubject.Create, SheetSubject.Sort -> FittedActionSheet(subject = s)
            is SheetSubject.AddToPlaylist -> AddToPlaylistSheet(songs = s.songs)
            else -> ActionSheet(subject = s)
        }
    }
    val c = app.confirm
    var last by remember { mutableStateOf(c) }
    if (c != null) last = c
    Alert(last?.title ?: "", isPresented = c != null, onDismiss = { app.confirm = null }, message = last?.message,
        buttons = listOf(DialogButton("Cancel", ButtonRole.cancel), DialogButton(last?.action ?: "", ButtonRole.destructive) { last?.run?.invoke() }))
}
