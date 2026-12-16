package com.lantern.android

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.lantern.android.ui.Hint
import com.lantern.android.ui.Hints
import com.lantern.android.ui.InfoLine
import com.lantern.android.ui.Panel
import com.lantern.android.ui.rememberMinuteClock
import com.lantern.android.ui.theme.Black
import com.lantern.android.ui.theme.Border
import com.lantern.android.ui.theme.Dim
import com.lantern.android.ui.theme.Green
import com.lantern.android.ui.theme.LanternTheme
import com.lantern.android.ui.theme.Teal
import com.lantern.android.ui.theme.White
import com.lantern.android.ui.theme.Yellow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    // Bumped on resume / HOME press so Compose reloads apps and returns to the home tab.
    private var resumeTick by mutableIntStateOf(0)
    private var homeTick by mutableIntStateOf(0)

    @OptIn(ExperimentalLayoutApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Always dark bars: the default style follows the system theme and showed a light
        // status bar strip when the keyboard brought the bar back.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        val repo = AppRepository(applicationContext)
        setContent {
            LanternTheme {
                // Surface provides the content color; without it text defaults to black.
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // With the bar hidden, this ROM paints a light strip at the top while the
                    // keyboard is up, so show the real bar for that time. Showing it as soon as a
                    // prompt gains focus (before the keyboard animates in) avoids a light flash.
                    var typing by remember { mutableStateOf(false) }
                    val imeVisible = WindowInsets.isImeVisible
                    LaunchedEffect(typing, imeVisible) { setStatusBarShown(typing || imeVisible) }
                    CompositionLocalProvider(LocalOnTyping provides { typing = it }) {
                        Launcher(repo, resumeTick, homeTick)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeTick++
    }

    // Clock and battery live in the UI, so the status bar stays hidden; swiping from the
    // top edge reveals it briefly. Re-applied on focus since dialogs/shade can restore it.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) setStatusBarShown(false)
    }

    fun setStatusBarShown(shown: Boolean) {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (shown) show(WindowInsetsCompat.Type.statusBars()) else hide(WindowInsetsCompat.Type.statusBars())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homeTick++
    }
}

// Hidden is deliberately not in the tab bar: it opens by triple-tapping the logo.
private enum class Tab(val label: String) { Home("Home"), Apps("Apps"), Hidden("Hidden") }

private val TabBar = listOf(Tab.Home, Tab.Apps)

private val Logo = listOf(
    "█  ▄▄▄  ▄▄▄  ▄█▄  ▄▄  ▄▄▄ ▄▄▄",
    "█  ▄ ▄█ █  █  █  █▀▀▀ █   █  █",
    "▀▀  ▀▀▀ ▀  ▀  ▀▀  ▀▀▀ ▀   ▀  ▀ ▀",
).joinToString("\n")

private class RowActions(
    val launch: (AppEntry) -> Unit,
    val toggleFavorite: (AppEntry) -> Unit,
    val toggleHidden: (AppEntry) -> Unit,
    val info: (AppEntry) -> Unit,
)

/** Follows the system 12/24-hour setting. */
private fun timePattern(context: Context) = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Launcher(repo: AppRepository, resumeTick: Int, homeTick: Int) {
    val context = LocalContext.current
    var apps by remember { mutableStateOf(emptyList<AppEntry>()) }
    var favorites by remember { mutableStateOf(repo.favorites()) }
    var hidden by remember { mutableStateOf(repo.hidden()) }
    var launches by remember { mutableStateOf(repo.launches()) }
    var tab by rememberSaveable { mutableStateOf(Tab.Home) }

    LaunchedEffect(resumeTick) {
        apps = repo.loadApps()
        favorites = repo.favorites()
        hidden = repo.hidden()
        launches = repo.launches()
    }
    // Only a HOME press (homeTick > 0), not the first composition after rotation.
    LaunchedEffect(homeTick) { if (homeTick > 0) tab = Tab.Home }
    BackHandler(enabled = tab != Tab.Home) { tab = Tab.Home }

    val now = rememberMinuteClock()
    // Re-read each minute and on resume, so a changed 12/24-hour setting shows up.
    val time = SimpleDateFormat(timePattern(context), Locale.getDefault()).format(now)
    val battery = rememberBatteryPercent()
    // Refreshed with the clock (each minute) and on resume.
    val system = remember(now, resumeTick) { readSystemStats(context) }
    val actions = RowActions(
        launch = { app -> if (repo.launch(app)) tab = Tab.Home },
        toggleFavorite = { favorites = repo.toggleFavorite(it) },
        toggleHidden = { hidden = repo.toggleHidden(it) },
        info = repo::openAppInfo,
    )

    Column(
        Modifier
            .fillMaxSize()
            // Reserve the status bar's height even while it is hidden, so the notch never covers UI.
            .windowInsetsPadding(
                WindowInsets.statusBarsIgnoringVisibility
                    .union(WindowInsets.navigationBars)
                    .union(WindowInsets.ime),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        // Header: tabs left, clock right, version cut into the border.
        Panel(title = "lantern-${BuildConfig.VERSION_NAME}") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TabBar.forEachIndexed { i, t ->
                    if (i > 0) Text(" │ ", color = Border, fontSize = 14.sp, modifier = Modifier.clearAndSetSemantics {})
                    Text(
                        t.label,
                        color = if (t == tab) White else Teal,
                        fontWeight = if (t == tab) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 14.sp,
                        modifier = Modifier.selectable(selected = t == tab, role = Role.Tab) { tab = t },
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(time, fontSize = 14.sp)
            }
        }
        // Only hints that do something on tap are tappable; tap/hold just describe gestures.
        val hints = if (tab == Tab.Home) {
            listOf(Hint("tap", "Open"), Hint("hold", "Menu"), Hint("Tab", "Apps") { tab = Tab.Apps })
        } else {
            listOf(Hint("tap", "Open"), Hint("hold", "Menu"), Hint("Bksp", "Back") { tab = Tab.Home })
        }
        Panel(
            modifier = Modifier.weight(1f),
            fillHeight = true,
            footer = { Hints(hints) },
        ) {
            when (tab) {
                Tab.Home -> HomeTab(
                    time = time,
                    now = now,
                    apps = apps.filter { it.key !in hidden },
                    favorites = favorites,
                    launches = launches,
                    battery = battery,
                    system = system,
                    resumeTick = resumeTick,
                    onSecret = { tab = Tab.Hidden },
                    actions = actions,
                )
                Tab.Apps, Tab.Hidden -> AppsTab(
                    apps = apps.filter { (it.key in hidden) == (tab == Tab.Hidden) },
                    title = if (tab == Tab.Hidden) "Hidden" else "Applications",
                    favorites = favorites,
                    hidden = hidden,
                    launches = launches,
                    actions = actions,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.HomeTab(
    time: String,
    now: Date,
    apps: List<AppEntry>,
    favorites: List<String>,
    launches: Map<String, Int>,
    battery: Int,
    system: SystemStats,
    resumeTick: Int,
    onSecret: () -> Unit,
    actions: RowActions,
) {
    // Triple-tap on the logo: taps more than TripleTapWindowMs apart restart the count.
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    val focusManager = LocalFocusManager.current
    var query by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(resumeTick) { query = "" }
    // While grepping, drop the logo and status boxes so results fit above the keyboard.
    val searching = focused || query.isNotEmpty()
    BackHandler(enabled = searching) {
        query = ""
        focusManager.clearFocus()
    }
    val matches = if (query.isEmpty()) emptyList() else rankMatches(apps, query, launches)
    // Centered when it fits; scrolls when it does not (landscape, large fonts, keyboard up).
    BoxWithConstraints(Modifier.weight(1f)) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (!searching) {
                // Shrinks to fit narrow screens and large font sizes instead of clipping.
                BasicText(
                    Logo,
                    style = LocalTextStyle.current.copy(color = White, lineHeight = (16f / 15f).em),
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = 15.sp, stepSize = 0.25.sp),
                    modifier = Modifier
                        .semantics { contentDescription = "Lantern" }
                        .clickable(interactionSource = null, indication = null) {
                            val t = SystemClock.uptimeMillis()
                            taps = if (t - lastTap < TripleTapWindowMs) taps + 1 else 1
                            lastTap = t
                            if (taps == 3) {
                                taps = 0
                                onSecret()
                            }
                        },
                )
                Spacer(Modifier.height(10.dp))
                // The rule is drawn, not ─ characters, so it matches the tagline at any font size.
                Column(Modifier.width(IntrinsicSize.Max)) {
                    Text(
                        buildAnnotatedString {
                            append("Launch apps ")
                            withStyle(SpanStyle(color = Yellow, fontStyle = FontStyle.Italic)) { append("without the noise.") }
                        },
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.fillMaxWidth().padding(vertical = 11.5.dp).height(1.dp).background(Border))
                }
                Spacer(Modifier.height(16.dp))
                // Equal-height boxes side by side.
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Panel(title = "Info", modifier = Modifier.weight(1f), fillHeight = true) {
                        InfoLine("Time", time)
                        InfoLine("Date", SimpleDateFormat("EEE dd MMM", Locale.getDefault()).format(now))
                        InfoLine("Batt", "$battery%")
                        InfoLine("Apps", apps.size.toString())
                    }
                    Panel(title = "System", modifier = Modifier.weight(1f), fillHeight = true) {
                        InfoLine("RAM", "${gb(system.ramUsed)}/${gb(system.ramTotal)}G")
                        InfoLine("Disk", "${gb(system.diskUsed)}/${gb(system.diskTotal)}G")
                        InfoLine("Up", system.uptime)
                        InfoLine("OS", "Android ${Build.VERSION.RELEASE}")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Panel(title = "grep") {
                FilterField(
                    query = query,
                    onQueryChange = { query = it },
                    prompt = "$ grep -i",
                    placeholder = "app…",
                    description = "Search apps",
                    onGo = { matches.firstOrNull()?.let(actions.launch) },
                    modifier = Modifier.onFocusChanged { focused = it.isFocused },
                )
            }
            Spacer(Modifier.height(8.dp))
            if (query.isEmpty()) {
                val favoriteApps = favorites.mapNotNull { key -> apps.find { it.key == key } }
                Panel(title = "Favorites") {
                    TableHeader()
                    if (favoriteApps.isEmpty()) {
                        Text("(empty) hold an app → favorite", color = Dim, fontSize = 13.sp)
                    }
                    favoriteApps.forEachIndexed { i, app ->
                        AppRow(app, isFavorite = true, isHidden = false, highlight = i == 0, actions = actions)
                    }
                }
            } else {
                Panel(title = "Matches (${matches.size})") {
                    TableHeader()
                    if (matches.isEmpty()) Text("(no match)", color = Dim, fontSize = 13.sp)
                    // Green marks what Enter would launch.
                    matches.take(MaxMatches).forEachIndexed { i, app ->
                        AppRow(app, isFavorite = app.key in favorites, isHidden = false, highlight = i == 0, actions = actions)
                    }
                    if (matches.size > MaxMatches) Text("… ${matches.size - MaxMatches} more", color = Dim, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.AppsTab(
    apps: List<AppEntry>,
    title: String,
    favorites: List<String>,
    hidden: Set<String>,
    launches: Map<String, Int>,
    actions: RowActions,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val visible = rankMatches(apps, query, launches)

    Panel(title = "$title (${visible.size})", modifier = Modifier.weight(1f), fillHeight = true) {
        // Filter prompt, like `/` search in a TUI.
        FilterField(
            query = query,
            onQueryChange = { query = it },
            prompt = "/",
            placeholder = "filter…",
            description = "Filter apps",
            onGo = { visible.firstOrNull()?.let(actions.launch) },
            modifier = Modifier.padding(bottom = 8.dp),
        )
        TableHeader()
        LazyColumn(Modifier.weight(1f)) {
            items(visible, key = { it.key }) { app ->
                AppRow(
                    app = app,
                    isFavorite = app.key in favorites,
                    isHidden = app.key in hidden,
                    // Green marks what Enter would launch.
                    highlight = query.isNotEmpty() && app == visible.first(),
                    actions = actions,
                )
            }
        }
    }
}

private const val MaxMatches = 6
private const val TripleTapWindowMs = 500L

/** Told whether a prompt has focus, so the activity can manage the status bar. */
private val LocalOnTyping = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

/** Single-line prompt; Enter (IME Go) runs [onGo], like a command line. */
@Composable
private fun FilterField(
    query: String,
    onQueryChange: (String) -> Unit,
    prompt: String,
    placeholder: String,
    description: String,
    onGo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onTyping = LocalOnTyping.current
    // Leaving composition while focused (e.g. tab switch) must not leave the bar shown.
    DisposableEffect(Unit) { onDispose { onTyping(false) } }
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = White, fontSize = 14.sp),
        cursorBrush = SolidColor(White),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
        keyboardActions = KeyboardActions(onGo = { onGo() }),
        decorationBox = { inner ->
            Row {
                // Decoration only: a screen reader would spell out "$ grep -i".
                Text(prompt, color = Yellow, fontSize = 14.sp, modifier = Modifier.clearAndSetSemantics {})
                Spacer(Modifier.width(8.dp))
                Box {
                    if (query.isEmpty()) {
                        Text(
                            placeholder, color = Dim, fontSize = 14.sp,
                            modifier = Modifier.semantics { contentDescription = description },
                        )
                    }
                    inner()
                }
            }
        },
        modifier = modifier.fillMaxWidth().onFocusChanged { onTyping(it.isFocused) },
    )
}

@Composable
private fun TableHeader() {
    Row(Modifier.fillMaxWidth().padding(bottom = 2.dp)) {
        Text("Name", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(0.45f))
        Text("Package", fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(0.55f))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRow(
    app: AppEntry,
    isFavorite: Boolean,
    isHidden: Boolean,
    highlight: Boolean,
    actions: RowActions,
) {
    var menu by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onLongClickLabel = "Menu",
                    onClick = { actions.launch(app) },
                    onLongClick = { menu = true },
                )
                // Rows sit edge to edge, so Compose cannot widen their touch area; pad instead.
                .padding(vertical = 8.dp),
        ) {
            Text(
                app.label, color = if (highlight) Green else White, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.45f).padding(end = 8.dp),
            )
            Text(
                app.packageName, color = if (highlight) Green else Dim, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(0.55f),
            )
        }
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            shape = RectangleShape,
            containerColor = Black,
            border = BorderStroke(1.dp, Border),
        ) {
            MenuItem(if (isFavorite) "unfavorite" else "favorite") { menu = false; actions.toggleFavorite(app) }
            MenuItem(if (isHidden) "unhide" else "hide") { menu = false; actions.toggleHidden(app) }
            MenuItem("app info") { menu = false; actions.info(app) }
        }
    }
}

@Composable
private fun MenuItem(text: String, onClick: () -> Unit) {
    DropdownMenuItem(text = { Text("> $text", fontSize = 14.sp) }, onClick = onClick)
}

// Previews: check layouts in Android Studio without installing, at normal and large font sizes.

private val PreviewApps = listOf(
    "Camera" to "com.android.camera2",
    "Gmail" to "com.google.android.gm",
    "Google Maps" to "com.google.android.apps.maps",
    "WhatsApp" to "com.whatsapp",
    "YouTube" to "com.google.android.youtube",
).map { (label, pkg) -> AppEntry(label, pkg, "$pkg.Main") }

private val PreviewActions = RowActions({}, {}, {}, {})

@Composable
private fun PreviewFrame(content: @Composable ColumnScope.() -> Unit) {
    LanternTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.padding(8.dp), content = content)
        }
    }
}

@Preview(name = "Home", widthDp = 360, heightDp = 780)
@Preview(name = "Home, font 1.3", widthDp = 360, heightDp = 780, fontScale = 1.3f)
@Composable
private fun HomePreview() {
    PreviewFrame {
        HomeTab(
            time = "02:51",
            now = Date(),
            apps = PreviewApps,
            favorites = PreviewApps.take(3).map { it.key },
            launches = emptyMap(),
            battery = 82,
            system = SystemStats(4_500_000_000, 7_800_000_000, 166_000_000_000, 241_000_000_000, "0h 5m"),
            resumeTick = 0,
            onSecret = {},
            actions = PreviewActions,
        )
    }
}

@Preview(name = "Apps", widthDp = 360, heightDp = 780)
@Preview(name = "Apps, font 1.3", widthDp = 360, heightDp = 780, fontScale = 1.3f)
@Composable
private fun AppsPreview() {
    PreviewFrame {
        AppsTab(
            apps = PreviewApps,
            title = "Applications",
            favorites = emptyList(),
            hidden = emptySet(),
            launches = emptyMap(),
            actions = PreviewActions,
        )
    }
}
