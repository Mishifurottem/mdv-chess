package mdv.chess.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.StatsStore
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatEvent
import mdv.chess.app.data.characters.CatIntroDirector
import mdv.chess.app.data.characters.CatProfile
import mdv.chess.app.data.characters.CatRival
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.characters.CatStateRepository
import mdv.chess.app.ui.MdvSounds
import mdv.chess.app.data.characters.reactionFor
import mdv.chess.app.data.characters.EmotionEngine
import mdv.chess.app.data.db.LocalData
import mdv.chess.app.engine.audit.BlindSpotRegistry
import mdv.chess.app.ui.cats.model.CamadaBudget
import mdv.chess.app.ui.cats.render.CamadaPortrait
import mdv.chess.app.ui.cats.render.rememberCamadaBudget
import mdv.chess.app.ui.components.MdvBadge
import mdv.chess.app.ui.components.MdvBadgeTone
import mdv.chess.app.ui.components.MdvButton
import mdv.chess.app.ui.components.MdvProgress
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.app.ui.components.TypewriterText
import mdv.chess.app.ui.motion.mdvPressable

/** Color de cada humor: provisional, a juego con el tema oscuro. */
fun CatEmotion.uiColor(): Color = when (this) {
    CatEmotion.CALM -> Color(0xFF5E8FA8)
    CatEmotion.HAPPY -> Color(0xFF7FA85E)
    CatEmotion.EXCITED -> Color(0xFFD98A2B)
    CatEmotion.FRUSTRATED -> Color(0xFFB5453C)
    CatEmotion.SLEEPY -> Color(0xFF7A6B9E)
    CatEmotion.FOCUSED -> Color(0xFF3F8FBF)
}

/**
 * La camada, al estilo colección: los gatos aparecen poco a poco. Se muestran
 * solo los ya conocidos, el siguiente como silueta misteriosa y el rival
 * actual destacado. Tocar un gato simula un evento real del [EmotionEngine] y
 * el ánimo se persiste en Room (tablas CHARACTERS).
 */
@Composable
fun CatsSection(
    prefs: AppPrefs,
    stats: StatsStore,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    sounds: MdvSounds? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Room se abre en IO: nunca en composición. Mientras carga, la UI muestra
    // el ánimo base de cada gato (el mismo estado visible que antes).
    var repository by remember { mutableStateOf<CatStateRepository?>(null) }
    var loading by remember { mutableStateOf(true) }
    var moods by remember { mutableStateOf<Map<String, CatEmotion>>(emptyMap()) }
    var taps by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var busy by remember { mutableStateOf(false) }

    val games = stats.gamesPlayed
    val metCount = CatIntroDirector.metCount(games)
    val introduced = prefs.catsIntroduced.coerceAtMost(metCount)
    val visible = remember(games, introduced) { CatIntroDirector.introducedCats(games, introduced) }
    val pending = remember(games, introduced) { CatIntroDirector.pendingIntroductions(games, introduced) }
    val arriving = remember(games, introduced) { CatIntroDirector.metCats(games).getOrNull(introduced) }
    val teaser = remember(games) { CatIntroDirector.nextTeaser(games) }
    val featured = remember(games) {
        CatIntroDirector.featured(games, CatRival.snapshot(stats))
    }
    val budget = rememberCamadaBudget()
    val animatedIds = remember(visible, arriving, pending, budget.animatedCards) {
        val ordered = buildList {
            if (pending > 0 && arriving != null) add(arriving.id)
            visible.forEach { add(it.id) }
        }
        ordered.distinct().take(budget.animatedCards).toSet()
    }

    LaunchedEffect(Unit) {
        val loaded = withContext(Dispatchers.IO) {
            val repo = CatStateRepository(LocalData.database(context).characterDao())
            repo.ensureRoster()
            repo to CatRoster.all.associate { it.id to repo.emotion(it.id) }
        }
        repository = loaded.first
        moods = loaded.second
        loading = false
    }

    val events = remember {
        listOf<CatEvent>(
            CatEvent.GameWon(brilliant = true),
            CatEvent.GameLost(blunder = true),
            CatEvent.PuzzleSolved(EmotionEngine.EXCITED_STREAK),
            CatEvent.PuzzleFailed(EmotionEngine.FRUSTRATED_STREAK),
            CatEvent.ProbeTriggered,
            CatEvent.Idle(EmotionEngine.SLEEPY_IDLE_MINUTES),
            CatEvent.LongSession(EmotionEngine.LONG_SESSION_MINUTES),
        )
    }

    fun simulate(cat: CatProfile) {
        val repo = repository ?: return
        if (busy || loading) return
        val index = taps[cat.id] ?: 0
        val event = events[index % events.size]
        taps = taps + (cat.id to index + 1)
        busy = true
        scope.launch {
            val next = withContext(Dispatchers.IO) { repo.applyEvent(cat.id, event) }
            moods = moods + (cat.id to next)
            busy = false
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Gatos",
            title = "La camada",
            subtitle = "Conocidos ${introduced}/${CatRoster.all.size} · uno nuevo cada ${CatIntroDirector.GAMES_PER_INTRODUCTION} partidas · el rival rota cada ${CatIntroDirector.ROTATION_GAMES}",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        if (pending > 0 && arriving != null) {
            CatArrivalCard(
                cat = arriving,
                emotion = moods[arriving.id] ?: arriving.baseEmotion,
                pending = pending,
                budget = budget,
                animate = arriving.id in animatedIds,
                onMeet = { prefs.updateCatsIntroduced(introduced + 1) },
            )
        }
        MdvProgress(
            progress = introduced / CatRoster.all.size.toFloat(),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            height = 6.dp,
        )
        visible.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { cat ->
                    CatCard(
                        cat = cat,
                        emotion = moods[cat.id] ?: cat.baseEmotion,
                        featured = cat.id == featured.id,
                        budget = budget,
                        animate = cat.id in animatedIds,
                        sounds = sounds,
                        modifier = Modifier.weight(1f),
                        onClick = { simulate(cat) },
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (teaser != null && pending == 0) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TeaserCard(modifier = Modifier.weight(1f))
                Spacer(Modifier.weight(1f))
            }
        }

        SectionHeader(
            kicker = "Auditoría",
            title = "Puntos ciegos",
            subtitle = "Detectados al jugar contra el bot · agrupados solos por familia",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        val families = BlindSpotRegistry.families()
        if (families.isEmpty()) {
            Text(
                "Aún no hay puntos ciegos registrados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        } else {
            families.take(8).forEach { family ->
                Panel(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Text(
                        "Familia ${family.id.takeLast(8)} · ${family.members.size} variante(s)",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    family.members.take(3).forEach { member ->
                        Text(
                            "d${member.anomaly.depth} · ${member.anomaly.deltaCp} cp · ${member.anomaly.kind.name.lowercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatCard(
    cat: CatProfile,
    emotion: CatEmotion,
    budget: CamadaBudget,
    animate: Boolean,
    featured: Boolean = false,
    sounds: MdvSounds? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val color = emotion.uiColor()
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, if (featured) color else color.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .mdvPressable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CatPortraitBadge(catId = cat.id, emotion = emotion, budget = budget, animate = animate)
        Spacer(Modifier.height(6.dp))
        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            cat.specialty,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(emotion.label, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
        if (featured && sounds != null) {
            TypewriterText(
                text = reactionFor(emotion).line,
                catId = cat.id,
                sounds = sounds,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                charDelayMs = 40,
            )
        } else {
            Text(
                reactionFor(emotion).line,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
            )
        }
        if (featured) {
            MdvBadge("RIVAL ACTUAL", tone = MdvBadgeTone.Accent)
        }
    }
}

/** Gato aún no conocido: silueta con signos de interrogación. */@Composable
private fun TeaserCard(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(54.dp), contentAlignment = Alignment.Center) {
            Text("?", color = color.copy(alpha = 0.6f), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
        Text("???", style = MaterialTheme.typography.titleSmall, color = color)
        Text(
            "Próximo encuentro",
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.8f),
        )
    }
}

/**
 * Momento de ingreso del gato nuevo: se presenta antes de quedarse en la
 * colección. El texto es el hueco donde luego entrarán los diálogos.
 */
@Composable
private fun CatArrivalCard(
    cat: CatProfile,
    emotion: CatEmotion,
    pending: Int,
    budget: CamadaBudget,
    animate: Boolean,
    onMeet: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val color = emotion.uiColor()
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "NUEVO EN LA CAMADA",
            fontSize = 10.sp,
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Spacer(Modifier.height(10.dp))
        CatPortraitBadge(catId = cat.id, emotion = emotion, budget = budget, animate = animate)
        Spacer(Modifier.height(8.dp))
        Text(cat.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
        Text(cat.specialty, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Text(
            cat.description,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurface,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        MdvButton(
            text = if (pending > 1) "Conocer · quedan ${pending - 1}" else "Conocer",
            onClick = onMeet,
        )
    }
}

/** Retrato vectorial del gato, con presupuesto por tier y sin loops fuera de pantalla. */
@Composable
private fun CatPortraitBadge(
    catId: String,
    emotion: CatEmotion,
    budget: CamadaBudget,
    animate: Boolean,
) {
    CamadaPortrait(
        catId = catId,
        mood = emotion,
        budget = budget,
        animate = animate,
        modifier = Modifier.fillMaxWidth().height(54.dp),
    )
}
