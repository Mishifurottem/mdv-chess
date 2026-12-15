package mdv.chess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.LibraryType
import mdv.chess.app.data.StatsStore
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.ui.components.PillSelector
import mdv.chess.app.ui.components.TacticalBackdrop
import mdv.chess.app.ui.screens.AnalysisSeed
import mdv.chess.app.ui.screens.AnalyzeSection
import mdv.chess.app.ui.screens.HomeSection
import mdv.chess.app.ui.screens.LibrarySection
import mdv.chess.app.ui.screens.PlaySection
import mdv.chess.app.ui.screens.SettingsDialog
import mdv.chess.app.ui.screens.TrainSection
import mdv.chess.app.ui.theme.MdvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { AppPrefs.of(this) }
            val dark = when (prefs.themeMode) {
                1 -> false
                2, 3 -> true
                else -> isSystemInDarkTheme()
            }
            MdvTheme(darkTheme = dark, gothic = prefs.themeMode == 3) {
                AppRoot(prefs)
            }
        }
    }
}

@Composable
private fun AppRoot(prefs: AppPrefs) {
    val sections = listOf("Inicio", "Jugar", "Analizar", "Entrenar", "Biblioteca")
    val pagerState = rememberPagerState { sections.size }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val stats = remember { StatsStore.of(context.applicationContext) }
    val library = remember { GameLibrary(context) }
    val engineManager = remember { EngineManager.of(context) }

    var showSettings by remember { mutableStateOf(false) }
    var continueRequest by remember { mutableIntStateOf(0) }
    var analysisSeed by remember { mutableStateOf<AnalysisSeed?>(null) }
    var playSeed by remember { mutableStateOf<String?>(null) }

    fun navigate(index: Int) {
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    Box(Modifier.fillMaxSize()) {
        TacticalBackdrop()
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            AppHeader(onSettings = { showSettings = true })
            PillSelector(
                options = sections,
                selectedIndex = pagerState.currentPage,
                onSelect = { navigate(it) },
            )
            Spacer(Modifier.height(8.dp))
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
            ) { page ->
                val pageModifier = Modifier.graphicsLayer {
                    val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    val distance = kotlin.math.abs(offset).coerceAtMost(1f)
                    alpha = 1f - distance * 0.35f
                    scaleX = 1f - distance * 0.04f
                    scaleY = 1f - distance * 0.04f
                }
                when (page) {
                    0 -> HomeSection(
                        prefs = prefs,
                        stats = stats,
                        engineManager = engineManager,
                        libraryItems = remember(pagerState.settledPage) { library.list() },
                        onNavigate = { navigate(it) },
                        onContinue = {
                            continueRequest++
                            navigate(1)
                        },
                        onOpenItem = { item ->
                            analysisSeed = AnalysisSeed(item.type, item.content)
                            navigate(2)
                        },
                        modifier = pageModifier,
                    )
                    1 -> PlaySection(
                        prefs = prefs,
                        stats = stats,
                        library = library,
                        engineManager = engineManager,
                        continueGame = continueRequest > 0,
                        onContinueConsumed = { continueRequest = (continueRequest - 1).coerceAtLeast(0) },
                        seedFen = playSeed,
                        onSeedConsumed = { playSeed = null },
                        modifier = pageModifier,
                    )
                    2 -> AnalyzeSection(
                        prefs = prefs,
                        library = library,
                        engineManager = engineManager,
                        seed = analysisSeed,
                        onSeedConsumed = { analysisSeed = null },
                        modifier = pageModifier,
                    )
                    3 -> TrainSection(prefs = prefs, stats = stats, modifier = pageModifier)
                    else -> LibrarySection(
                        prefs = prefs,
                        library = library,
                        onOpenInAnalyze = { seed ->
                            analysisSeed = seed
                            navigate(2)
                        },
                        onPlayFen = { fen ->
                            playSeed = fen
                            navigate(1)
                        },
                        modifier = pageModifier,
                    )
                }
            }
        }
        if (showSettings) {
            SettingsDialog(
                prefs = prefs,
                stats = stats,
                engineManager = engineManager,
                onDismiss = { showSettings = false },
            )
        }
    }
}

@Composable
private fun AppHeader(onSettings: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "MDV Chess",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp,
                color = cs.onBackground,
            )
            Text(
                "Mishifu",
                fontSize = 10.sp,
                color = cs.onBackground.copy(alpha = 0.55f),
            )
        }
        Text(
            "0.3.0-alpha",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
        )
        Image(
            painter = painterResource(R.drawable.ic_launcher_photo),
            contentDescription = "MDV Chess",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, cs.outline.copy(alpha = 0.7f), CircleShape),
        )
        TextButton(onClick = onSettings, contentPadding = androidx.compose.foundation.layout.PaddingValues(6.dp)) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.dp, cs.outline.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text("⚙", fontSize = 18.sp, color = cs.onBackground)
            }
        }
    }
}
