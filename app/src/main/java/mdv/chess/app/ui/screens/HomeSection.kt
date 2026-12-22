package mdv.chess.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.BuildConfig
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.LibraryItem
import mdv.chess.app.data.StatsStore
import mdv.chess.app.engine.EngineManager
import mdv.chess.app.ui.components.MdvButton
import mdv.chess.app.ui.components.MdvButtonVariant
import mdv.chess.app.ui.components.MetricTile
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.components.Panel
import mdv.chess.app.ui.components.SectionHeader
import mdv.chess.app.ui.components.TagChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Índices de las secciones principales. */
object Sections {
    const val HOME = 0
    const val PLAY = 1
    const val ANALYZE = 2
    const val TRAIN = 3
    const val LIBRARY = 4
}

@Composable
fun HomeSection(
    prefs: AppPrefs,
    stats: StatsStore,
    engineManager: EngineManager,
    libraryItems: List<LibraryItem>,
    onNavigate: (Int) -> Unit,
    onContinue: () -> Unit,
    onOpenItem: (LibraryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    // Derivado: no se reconstruye en cada recomposición por cambios ajenos.
    val recent = remember { derivedStateOf { prefs.recentGame() } }.value

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionHeader(
            kicker = "MDVchess · ${BuildConfig.VERSION_NAME}",
            title = "Estación de ajedrez",
            subtitle = "Juego · análisis · entrenamiento · biblioteca. Todo local.",
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            accent = cs.primary,
            hero = true,
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MdvButton("Jugar", onClick = { onNavigate(Sections.PLAY) }, modifier = Modifier.weight(1f))
                MdvButton(
                    "Analizar",
                    onClick = { onNavigate(Sections.ANALYZE) },
                    modifier = Modifier.weight(1f),
                    variant = MdvButtonVariant.Outline,
                )
                MdvButton(
                    "Entrenar",
                    onClick = { onNavigate(Sections.TRAIN) },
                    modifier = Modifier.weight(1f),
                    variant = MdvButtonVariant.Outline,
                )
            }
        }

        if (recent != null) {
            Panel(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                title = "Continuar partida",
                subtitle = when {
                    recent.mode == "2p" -> "Dos jugadores"
                    recent.mode == "bot|b" -> "Contra el bot · jugás con negras"
                    else -> "Contra el bot · jugás con blancas"
                },
                contentPadding = PaddingValues(14.dp),
            ) {
                Mono(
                    "${recent.moves.size} jugadas · ${formatWhen(recent.savedAt)}",
                    size = 11.sp,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MdvButton("Continuar", onClick = onContinue, modifier = Modifier.weight(1f))
                    MdvButton(
                        "Descartar",
                        onClick = { prefs.clearLastGame() },
                        variant = MdvButtonVariant.Outline,
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricTile("Partidas", "${stats.gamesPlayed}", Modifier.weight(1f))
            MetricTile("Victorias", "${stats.wins}", Modifier.weight(1f))
            MetricTile("Puzzles", "${stats.puzzlesSolved}", Modifier.weight(1f))
            MetricTile("Precisión", "${stats.puzzleAccuracy}%", Modifier.weight(1f))
        }

        Panel(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            title = "Motor",
            subtitle = engineManager.selectedEngineId().name,
            contentPadding = PaddingValues(14.dp),
        ) {
            Text(
                "Juego local, sin conexión.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }

        if (libraryItems.isNotEmpty()) {
            Panel(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                title = "Biblioteca reciente",
                contentPadding = PaddingValues(12.dp),
            ) {
                libraryItems.take(3).forEach { item ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenItem(item) }
                            .padding(vertical = 6.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.bodyMedium)
                            Mono(
                                "${item.type.name} · ${formatWhen(item.createdAt)}",
                                size = 10.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        TagChip(item.type.name, accent = true)
                    }
                }
                MdvButton(
                    "Ver toda la biblioteca",
                    onClick = { onNavigate(Sections.LIBRARY) },
                    variant = MdvButtonVariant.Ghost,
                )
            }
        }

        Text(
            "MDVchess · Osis",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
    }
}

private fun formatWhen(timestamp: Long): String {
    if (timestamp <= 0) return "—"
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "ahora"
        diff < 3_600_000 -> "hace ${diff / 60_000} min"
        diff < 86_400_000 -> "hace ${diff / 3_600_000} h"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
    }
}
