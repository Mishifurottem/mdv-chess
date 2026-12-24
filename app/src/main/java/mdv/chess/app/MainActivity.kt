package mdv.chess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.GameLibrary
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.StatsStore
import mdv.chess.app.data.ThemePolicy
import mdv.chess.app.data.db.LocalData
import mdv.chess.app.data.db.LegacyMigration
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.ui.components.PanoramaIndicator
import mdv.chess.app.ui.components.TacticalBackdrop
import mdv.chess.app.ui.components.BotanicalPageDecor
import mdv.chess.app.ui.components.BotanicalPageFrame
import mdv.chess.app.ui.components.IdleNeighborPrefetchStrategy
import mdv.chess.app.ui.components.rememberBoundedFlingBehavior
import mdv.chess.app.ui.motion.MdvMotion
import mdv.chess.app.ui.motion.rememberMdvMotionEnabled
import mdv.chess.app.ui.screens.AnalysisSeed
import mdv.chess.app.ui.screens.AnalyzeSection
import mdv.chess.app.ui.screens.HomeSection
import mdv.chess.app.ui.screens.LibrarySection
import mdv.chess.app.ui.screens.BootScreen
import mdv.chess.app.ui.screens.OnboardingFlow
import mdv.chess.app.ui.screens.PlaySection
import mdv.chess.app.ui.screens.SettingsDialog
import mdv.chess.app.ui.screens.TrainSection
import mdv.chess.app.ui.rememberMdvSounds
import mdv.chess.app.ui.MdvSounds
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.MdvTheme
import mdv.chess.app.ui.components.MdvIcon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Páginas virtuales de la cinta infinita (se mapean al módulo real). */
private const val VIRTUAL_PAGES = 50_000

/** Nombres y orden de los módulos de la cinta. */
private val SECTION_NAMES = listOf("Inicio", "Jugar", "Analizar", "Entrenar", "Biblioteca")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appContext = applicationContext
            var bootDone by remember { mutableStateOf(false) }
            var bootProgress by remember { mutableStateOf(0f) }
            var bootLabel by remember { mutableStateOf("Inicializando") }
            var bootStatus by remember { mutableStateOf("BOOTING") }
            var bootError by remember { mutableStateOf<String?>(null) }
            var bootKey by remember { mutableIntStateOf(0) }
            var prefsState by remember { mutableStateOf<AppPrefs?>(null) }
            var statsState by remember { mutableStateOf<StatsStore?>(null) }
            var libraryState by remember { mutableStateOf<GameLibrary?>(null) }
            var engineState by remember { mutableStateOf<EngineManager?>(null) }
            // Sección que se precompone en segundo plano durante la carga.
            var warmupIndex by remember { mutableIntStateOf(-1) }

            LaunchedEffect(bootKey) {
                val bootPool = android.media.SoundPool.Builder().setMaxStreams(2).build()
                var doneId = 0
                val loopPlayer = android.media.MediaPlayer()
                try {
                    runCatching {
                        appContext.assets.openFd("sfx/boot_done.wav").use { doneId = bootPool.load(it, 1) }
                    }
                    var chimeId = 0
                    runCatching {
                        appContext.assets.openFd("sfx/boot_chime.wav").use { chimeId = bootPool.load(it, 1) }
                    }
                    runCatching {
                        val afd = appContext.assets.openFd("sfx/boot_tick.wav")
                        loopPlayer.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                        loopPlayer.isLooping = true
                        loopPlayer.setVolume(0.55f, 0.55f)
                        withContext(Dispatchers.IO) { loopPlayer.prepare() }
                    }
                    bootStatus = "BOOTING"
                    bootLabel = "Inicializando sistema..."
                    if (chimeId != 0) runCatching { bootPool.play(chimeId, 0.40f, 0.40f, 1, 0, 1f) }
                    // Carga real
                    val loaded = withContext(Dispatchers.IO) {
                        val p = AppPrefs.of(appContext)
                        val s = StatsStore.of(appContext)
                        val l = GameLibrary(appContext)
                        val e = EngineManager.of(appContext)
                        // Abre Room una vez, fuera del hilo principal: las
                        // pantallas que la usan solo leen el singleton.
                        LocalData.database(appContext)
                        object { val prefs=p; val stats=s; val library=l; val engine=e }
                    }

                    runCatching { loopPlayer.start() }

                    // La carga real ya terminó. Mientras se ve esta pantalla se
                    // precompone cada sección y se deja asentar (~2 s cada una):
                    // así el primer gesto tras el arranque no paga composición
                    // en frío ni cargas diferidas.
                    val p = loaded.prefs; val s = loaded.stats; val l = loaded.library; val e = loaded.engine
                    prefsState = p; statsState = s; libraryState = l; engineState = e
                    bootStatus = "BOOTING"
                    val total = SECTION_NAMES.size
                    for (i in SECTION_NAMES.indices) {
                        warmupIndex = i
                        bootLabel = "Preparando ${SECTION_NAMES[i]}..."
                        bootProgress = ((i + 0.5f) / total).coerceIn(0f, 1f)
                        kotlinx.coroutines.delay(2000L)
                    }
                    warmupIndex = -1
                    bootProgress = 1f
                    bootStatus = "READY"
                    runCatching { if (loopPlayer.isPlaying) loopPlayer.stop() }
                    if (doneId != 0) runCatching { bootPool.play(doneId, 0.60f, 0.60f, 1, 0, 1f) }
                    kotlinx.coroutines.delay(120)
                    bootDone = true
                } catch (t: Throwable) {
                    bootError = t.message ?: "Error de inicialización"
                    bootStatus = "ERROR"
                } finally {
                    runCatching { if (loopPlayer.isPlaying) loopPlayer.stop() }
                    runCatching { loopPlayer.release() }
                    runCatching { bootPool.release() }
                }
            }

            val prefs = prefsState
            val stats = statsState
            val library = libraryState
            val engine = engineState
            val motionEnabled = rememberMdvMotionEnabled()
            AnimatedContent(
                targetState = (!bootDone || prefs == null || stats == null || library == null || engine == null),
                transitionSpec = {
                    if (motionEnabled) {
                        (fadeIn(tween(MdvMotion.SLOW, easing = MdvMotion.Emphasized)) +
                            scaleIn(tween(MdvMotion.SLOW, easing = MdvMotion.Emphasized), initialScale = 0.985f)) togetherWith
                            (fadeOut(tween(MdvMotion.BASE)) +
                                scaleOut(tween(MdvMotion.BASE), targetScale = 1.012f))
                    } else {
                        fadeIn(tween(MdvMotion.FAST)) togetherWith fadeOut(tween(MdvMotion.FAST))
                    }
                },
                label = "boot"
            ) { loading ->
                if (loading) {
                    Box(Modifier.fillMaxSize()) {
                        // Calentamiento invisible: se compone cada sección una vez
                        // bajo la pantalla de carga para que el primer gesto no
                        // pague la composición en frío.
                        if (warmupIndex >= 0 && prefs != null && stats != null && library != null && engine != null) {
                            MdvTheme(
                                globalThemeId = GlobalThemeId.fromKey(prefs.globalThemeKey),
                                customDark = ThemePolicy.effectiveDark(prefs.themeMode, isSystemInDarkTheme()),
                                customGothic = prefs.themeMode == 3,
                            ) {
                                Box(Modifier.fillMaxSize().graphicsLayer { alpha = 0f }) {
                                    SectionPage(
                                        index = warmupIndex,
                                        prefs = prefs,
                                        stats = stats,
                                        library = library,
                                        engineManager = engine,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                        BootScreen(
                            progress = bootProgress,
                            currentLabel = bootLabel,
                            status = bootStatus,
                            error = bootError,
                            animate = prefs?.bootAnimations ?: true,
                            onRetry = {
                                bootError = null
                                bootProgress = 0f
                                bootLabel = "Inicializando"
                                bootStatus = "BOOTING"
                                bootDone = false
                                warmupIndex = -1
                                prefsState = null; statsState = null; libraryState = null; engineState = null
                                bootKey++
                            },
                        )
                    }
                } else {
                    val p = prefs ?: return@AnimatedContent
                    val s = stats ?: return@AnimatedContent
                    val l = library ?: return@AnimatedContent
                    val e = engine ?: return@AnimatedContent
                    MdvTheme(
                        globalThemeId = GlobalThemeId.fromKey(p.globalThemeKey),
                        customDark = ThemePolicy.effectiveDark(p.themeMode, isSystemInDarkTheme()),
                        customGothic = p.themeMode == 3,
                    ) {
                        AppRoot(p, s, l, e)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppRoot(prefs: AppPrefs, stats: StatsStore, library: GameLibrary, engineManager: EngineManager) {
    val sections = SECTION_NAMES
    // Cinta infinita: páginas virtuales mapeadas al módulo real con floorMod.
    val virtualPages = VIRTUAL_PAGES
    val startPage = (virtualPages / 2 / sections.size) * sections.size
    val prefetchStrategy = remember { IdleNeighborPrefetchStrategy() }
    val stripState = rememberLazyListState(
        initialFirstVisibleItemIndex = startPage,
        prefetchStrategy = prefetchStrategy,
    )
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Con la cinta quieta, deja compuestas las páginas contiguas: cuando el
    // gesto empieza ya no hay que componer una sección entera en el primer frame.
    LaunchedEffect(stripState) {
        snapshotFlow { stripState.isScrollInProgress }
            .collect { scrolling ->
                if (scrolling) return@collect
                // Espera y luego una página por vez: la precomposición se
                // reparte entre frames ociosos en lugar de bloquear un frame.
                delay(400)
                while (!stripState.isScrollInProgress && prefetchStrategy.prefetchNeighbors()) {
                    delay(250)
                }
            }
    }
    DisposableEffect(prefetchStrategy) {
        onDispose { prefetchStrategy.cancelAll() }
    }

    // Migración única a Room, en segundo plano y con respaldo previo:
    // nunca bloquea el arranque ni la UI; si falla, se reintenta al abrir.
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching { LegacyMigration.forContext(context).runIfPending() }
        }
    }

    var showSettings by remember { mutableStateOf(false) }
    var continueRequest by remember { mutableIntStateOf(0) }
    var analysisSeed by remember { mutableStateOf<AnalysisSeed?>(null) }
    var playSeed by remember { mutableStateOf<String?>(null) }
    val showOnboarding by remember { derivedStateOf { prefs.welcomeEnabled && !prefs.onboardingCompleted } }
    val tabBounds = remember { mutableStateMapOf<Int, Rect>() }
    var settingsBounds by remember { mutableStateOf<Rect?>(null) }

    val sounds = rememberMdvSounds(prefs.sounds)

    // El foco es el módulo más cercano al centro del visor: la UI se acomoda sola.
    // Se guarda como State y solo lo lee quien lo necesita (indicador y callbacks),
    // para no recomponer toda la pantalla en cada cambio de página.
    val focusedPage = remember(stripState) {
        derivedStateOf {
            val info = stripState.layoutInfo
            val center = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo
                .minByOrNull { kotlin.math.abs(it.offset + it.size / 2 - center) }
                ?.index ?: stripState.firstVisibleItemIndex
        }
    }

    fun realIndex(page: Int): Int = Math.floorMod(page, sections.size)

    fun navigate(index: Int) {
        sounds.uiTap()
        val current = focusedPage.value
        // Ruta más corta sobre la cinta infinita.
        var delta = Math.floorMod(index - realIndex(current), sections.size)
        if (delta > sections.size / 2) delta -= sections.size
        scope.launch { stripState.animateScrollToItem(current + delta) }
    }

    Box(Modifier.fillMaxSize()) {
        TacticalBackdrop()
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars),
        ) {
            AppHeader(
                onSettings = { sounds.uiTap(); showSettings = true },
                // Solo se escribe estado si el rect cambió: evita invalidar en
                // cada pase de layout con el mismo valor.
                onSettingsBounds = { if (settingsBounds != it) settingsBounds = it },
            )
            // Una sola cinta continua: sin snap y con fling acotado a ~1 módulo
            // para que la composición de secciones pesadas no se quede atrás.
            LazyRow(
                state = stripState,
                flingBehavior = rememberBoundedFlingBehavior(stripState),
                modifier = Modifier.weight(1f),
            ) {
                items(count = virtualPages) { page ->
                    Box(Modifier.fillParentMaxSize()) {
                        BotanicalPageDecor(
                            page = page,
                            section = realIndex(page),
                            stripState = stripState,
                            modifier = Modifier.fillMaxSize(),
                        )
                        // Capa propia para el contenido del módulo: al deslizar solo
                        // cambia su posición, así que su display list se reutiliza
                        // en vez de re-registrarse en cada frame.
                        Box(Modifier.fillMaxSize().graphicsLayer { }) {
                            SectionPage(
                                index = realIndex(page),
                                prefs = prefs,
                                stats = stats,
                                library = library,
                                engineManager = engineManager,
                                modifier = Modifier.fillMaxSize(),
                                continueGame = continueRequest > 0,
                                onContinueConsumed = { continueRequest = (continueRequest - 1).coerceAtLeast(0) },
                                seedFen = playSeed,
                                onSeedConsumed = { playSeed = null },
                                analysisSeed = analysisSeed,
                                onAnalysisSeedConsumed = { analysisSeed = null },
                                onNavigate = { navigate(it) },
                                onContinue = {
                                    continueRequest++
                                    navigate(1)
                                },
                                onOpenItem = { item ->
                                    analysisSeed = AnalysisSeed(item.type, item.content)
                                    navigate(2)
                                },
                                onOpenSeedInAnalyze = { seed ->
                                    analysisSeed = seed
                                    navigate(2)
                                },
                                onPlayFen = { fen ->
                                    playSeed = fen
                                    navigate(1)
                                },
                                sounds = sounds,
                            )
                        }
                        BotanicalPageFrame(
                            section = realIndex(page),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            PanoramaBar(
                focusedPage = focusedPage,
                sections = sections,
                onSelect = { navigate(it) },
                onItemBounds = { index, rect ->
                    if (tabBounds[index] != rect) tabBounds[index] = rect
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 6.dp),
            )
        }
        if (showSettings) {
            SettingsDialog(
                prefs = prefs,
                stats = stats,
                engineManager = engineManager,
                onDismiss = { showSettings = false },
                onRepeatTour = {
                    showSettings = false
                    prefs.updateOnboardingCompleted(false)
                },
            )
        }
        if (showOnboarding) {
            OnboardingFlow(
                prefs = prefs,
                onNavigateTo = { index -> navigate(index) },
                onOpenSettings = { showSettings = true },
                onFinished = { },
                tabBounds = tabBounds,
                settingsBounds = settingsBounds,
            )
        }
    }
}

/**
 * Contenido de un módulo de la cinta. Se reutiliza igual para navegar y para la
 * precomposición de arranque (esta última con callbacks vacíos).
 */
@Composable
private fun SectionPage(
    index: Int,
    prefs: AppPrefs,
    stats: StatsStore,
    library: GameLibrary,
    engineManager: EngineManager,
    sounds: MdvSounds? = null,
    modifier: Modifier = Modifier,
    continueGame: Boolean = false,
    onContinueConsumed: () -> Unit = {},
    seedFen: String? = null,
    onSeedConsumed: () -> Unit = {},
    analysisSeed: AnalysisSeed? = null,
    onAnalysisSeedConsumed: () -> Unit = {},
    onNavigate: (Int) -> Unit = {},
    onContinue: () -> Unit = {},
    onOpenItem: (LibraryItem) -> Unit = {},
    onOpenSeedInAnalyze: (AnalysisSeed) -> Unit = {},
    onPlayFen: (String) -> Unit = {},
) {
    when (index) {
        0 -> {
            // El disco va en IO: la composición nunca espera a los archivos.
            @Suppress("ProduceStateDoesNotAssignValue")
            val libraryItems by produceState(initialValue = emptyList<LibraryItem>(), library) {
                value = library.listAsync()
            }
            HomeSection(
                prefs = prefs,
                stats = stats,
                engineManager = engineManager,
                libraryItems = libraryItems,
                onNavigate = onNavigate,
                onContinue = onContinue,
                onOpenItem = onOpenItem,
                modifier = modifier,
            )
        }
        1 -> PlaySection(
            prefs = prefs,
            stats = stats,
            library = library,
            engineManager = engineManager,
            continueGame = continueGame,
            onContinueConsumed = onContinueConsumed,
            seedFen = seedFen,
            onSeedConsumed = onSeedConsumed,
            modifier = modifier,
        )
        2 -> AnalyzeSection(
            prefs = prefs,
            library = library,
            engineManager = engineManager,
            seed = analysisSeed,
            onSeedConsumed = onAnalysisSeedConsumed,
            modifier = modifier,
        )
        3 -> TrainSection(prefs = prefs, stats = stats, modifier = modifier)
        else -> LibrarySection(
            prefs = prefs,
            library = library,
            stats = stats,
            onOpenInAnalyze = onOpenSeedInAnalyze,
            onPlayFen = onPlayFen,
            modifier = modifier,
            sounds = sounds,
        )
    }
}

@Composable
private fun PanoramaBar(
    focusedPage: State<Int>,
    sections: List<String>,
    onSelect: (Int) -> Unit,
    onItemBounds: (Int, Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Lee el foco dentro de este composable: así el cambio de página solo
    // recompone el indicador, no toda la pantalla.
    val selected = Math.floorMod(focusedPage.value, sections.size)
    PanoramaIndicator(
        labels = sections,
        selectedIndex = selected,
        onSelect = onSelect,
        onItemBounds = onItemBounds,
        modifier = modifier,
    )
}

@Composable
private fun AppHeader(onSettings: () -> Unit, onSettingsBounds: ((Rect) -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "MDVchess",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.6).sp,
                color = cs.onBackground,
            )
            Text(
                "Osis",
                fontSize = 10.sp,
                color = cs.onBackground.copy(alpha = 0.55f),
            )
        }
        Text(
            BuildConfig.VERSION_NAME,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(end = 8.dp),
        )
        Image(
            painter = painterResource(R.drawable.ic_launcher_photo),
            contentDescription = "MDVchess",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, cs.outline.copy(alpha = 0.7f), CircleShape),
        )
        TextButton(
            onClick = onSettings,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(6.dp),
            modifier = Modifier.onGloballyPositioned { onSettingsBounds?.invoke(it.boundsInRoot()) },
        ) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.dp, cs.outline.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MdvIcon(MdvIcon.Settings, tint = cs.onBackground, size = 18.dp)
            }
        }
    }
}
