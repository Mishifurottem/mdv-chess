package mdv.chess.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mdv.chess.app.data.characters.CatEmotion
import mdv.chess.app.data.characters.CatEvent
import mdv.chess.app.data.characters.CatProfile
import mdv.chess.app.data.characters.CatRoster
import mdv.chess.app.data.characters.CatStateRepository
import mdv.chess.app.data.characters.EmotionEngine
import mdv.chess.app.data.db.LocalData
import mdv.chess.app.engine.audit.BlindSpotRegistry
import mdv.chess.app.ui.components.SectionHeader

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
 * Roster visual provisional: cada gato es un rectángulo y su humor se pinta
 * de color. Tocar un gato simula un evento real del [EmotionEngine] y el
 * ánimo se persiste en Room (tablas CHARACTERS).
 */
@Composable
fun CatsSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { CatStateRepository(LocalData.database(context).characterDao()) }
    var moods by remember { mutableStateOf<Map<String, CatEmotion>>(emptyMap()) }
    var taps by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var busy by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        moods = withContext(Dispatchers.IO) {
            repository.ensureRoster()
            CatRoster.all.associate { it.id to repository.emotion(it.id) }
        }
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
        if (busy) return
        val index = taps[cat.id] ?: 0
        val event = events[index % events.size]
        taps = taps + (cat.id to index + 1)
        busy = true
        scope.launch {
            val next = withContext(Dispatchers.IO) { repository.applyEvent(cat.id, event) }
            moods = moods + (cat.id to next)
            busy = false
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "Gatos",
            title = "La camada",
            subtitle = "Rectángulos provisionales · el ánimo se pinta de color · toca para simular un evento",
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        CatRoster.all.chunked(2).forEach { pair ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                pair.forEach { cat ->
                    CatCard(
                        cat = cat,
                        emotion = moods[cat.id] ?: cat.baseEmotion,
                        modifier = Modifier.weight(1f),
                        onClick = { simulate(cat) },
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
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
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(10.dp),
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val color = emotion.uiColor()
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CatRectangle(color = color)
        Spacer(Modifier.height(6.dp))
        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Text(
            cat.specialty,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(emotion.label, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

/** Gato mínimo hecho de rectángulos: cuerpo, orejas, ojos y hocico. */
@Composable
private fun CatRectangle(color: Color) {
    Canvas(Modifier.fillMaxWidth().height(54.dp)) {
        val bodyWidth = 72.dp.toPx()
        val bodyHeight = 40.dp.toPx()
        val left = (size.width - bodyWidth) / 2f
        val top = size.height - bodyHeight
        val corner = CornerRadius(12.dp.toPx())

        // Orejas (rectángulos) detrás del cuerpo.
        drawRect(color, Offset(left + 8.dp.toPx(), top - 9.dp.toPx()), Size(14.dp.toPx(), 12.dp.toPx()))
        drawRect(color, Offset(left + bodyWidth - 22.dp.toPx(), top - 9.dp.toPx()), Size(14.dp.toPx(), 12.dp.toPx()))

        // Cuerpo.
        drawRoundRect(color, Offset(left, top), Size(bodyWidth, bodyHeight), corner)

        // Ojos.
        val eyeY = top + 15.dp.toPx()
        drawCircle(Color(0xFF10161A), radius = 3.5.dp.toPx(), center = Offset(left + 22.dp.toPx(), eyeY))
        drawCircle(Color(0xFF10161A), radius = 3.5.dp.toPx(), center = Offset(left + bodyWidth - 22.dp.toPx(), eyeY))

        // Hocico.
        drawRect(
            Color(0xFF10161A).copy(alpha = 0.7f),
            Offset(left + bodyWidth / 2f - 4.dp.toPx(), top + 24.dp.toPx()),
            Size(8.dp.toPx(), 3.dp.toPx()),
        )
    }
}
