package mdv.chess.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BootScreen(
    progress: Float,
    currentLabel: String,
    status: String,
    error: String?,
    animate: Boolean,
    onRetry: () -> Unit = {},
) {
    val bg = Color(0xFF050505)
    val panel = Color(0xFF0D0D0D)
    val line = Color(0xFF2A2A2A)
    val white = Color(0xFFF2F2F2)
    val gray = Color(0xFF9A9A9A)
    val dim = Color(0xFF666666)
    val mono = FontFamily.Monospace

    val hour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val messages = remember(hour) {
        val picks = when (hour) {
            in 5..11 -> listOf(
                "Buenos días. El tablero ya está listo.",
                "Una jugada tranquila para empezar el día."
            )
            in 12..18 -> listOf(
                "Buena tarde. Tu próxima jugada te espera.",
                "Sin red. Sin ruido. Solo ajedrez."
            )
            else -> listOf(
                "Buenas noches. Silencio, tablero y enfoque.",
                "La paciencia también es táctica."
            )
        }
        picks
    }
    val message = if (progress < 0.55f) messages[0] else messages[1]
    val animated = remember { Animatable(0f) }
    LaunchedEffect(progress, animate) {
        if (animate) animated.animateTo(progress.coerceIn(0f, 1f), tween(220, easing = LinearEasing))
        else animated.snapTo(progress.coerceIn(0f, 1f))
    }
    val pct = (animated.value * 100).toInt().coerceIn(0, 100)

    Box(
        Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0xFF101010), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color(0xFF101010), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("MDV SOFTWARE // SYSTEM INITIALIZATION", color = dim, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(if (error == null) white else Color(0xFFB0B0B0)))
                    Spacer(Modifier.size(8.dp))
                    Text("MDV // CHESS", color = white, fontSize = 14.sp, fontFamily = mono, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                }
            }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(panel)
                        .border(1.dp, line, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text("♞", color = white, fontSize = 56.sp) }
                Spacer(Modifier.height(20.dp))
                Text("MDV CHESS", color = white, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("MISHIFU · PRIVACY FIRST", color = gray, fontSize = 10.sp, fontFamily = mono, letterSpacing = 2.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))

                val box1 = ((progress - 0.05f) / 0.20f).coerceIn(0f, 1f)
                val box2 = ((progress - 0.35f) / 0.20f).coerceIn(0f, 1f)
                val box3 = ((progress - 0.68f) / 0.20f).coerceIn(0f, 1f)

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BootInfoBox(
                        modifier = Modifier.weight(1f),
                        title = "SISTEMA",
                        value = if (pct >= 20) "LOCAL" else "INICIO",
                        alpha = box1,
                        panel = panel, line = line, white = white, dim = dim, mono = mono
                    )
                    BootInfoBox(
                        modifier = Modifier.weight(1f),
                        title = "CARGA",
                        value = "$pct%",
                        alpha = box2,
                        panel = panel, line = line, white = white, dim = dim, mono = mono
                    )
                    BootInfoBox(
                        modifier = Modifier.weight(1f),
                        title = "ESTADO",
                        value = if (pct >= 95) "LISTO" else "ACTIVO",
                        alpha = box3,
                        panel = panel, line = line, white = white, dim = dim, mono = mono
                    )
                }

                Spacer(Modifier.height(14.dp))

                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(panel)
                        .border(1.dp, line, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    BootLine("CORE", "LOCAL / KOTLIN", mono, dim, gray)
                    BootLine("STORAGE", if (pct >= 40) "READY" else "CHECKING", mono, dim, gray)
                    BootLine("ENGINE", "ON DEMAND", mono, dim, gray)
                    BootLine("NETWORK", "DISABLED", mono, dim, gray)
                    BootLine("STATUS", if (error != null) "ERROR" else status, mono, dim, if (error != null) white else gray)
                }

                Spacer(Modifier.height(18.dp))
                Text(message, color = gray, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(currentLabel, color = dim, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
                    Text("$pct%", color = white, fontSize = 10.sp, fontFamily = mono)
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Color(0xFF1A1A1A))) {
                    Box(Modifier.fillMaxWidth(animated.value.coerceIn(0f, 1f)).height(6.dp).clip(RoundedCornerShape(3.dp)).background(white))
                }
                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("ERROR: $error", color = Color(0xFFE0E0E0), fontSize = 10.sp, fontFamily = mono)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.TextButton(onClick = onRetry) {
                        Text("[ REINTENTAR ]", color = Color(0xFFF2F2F2), fontSize = 10.sp, fontFamily = mono)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("local-first · sin red · sin telemetría", color = dim, fontSize = 9.sp, fontFamily = mono, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun BootLine(key: String, value: String, mono: FontFamily, keyColor: Color, valueColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(key, color = keyColor, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
        Text(value, color = valueColor, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
    }
}


@Composable
private fun BootInfoBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    alpha: Float,
    panel: Color,
    line: Color,
    white: Color,
    dim: Color,
    mono: FontFamily,
) {
    val a = alpha.coerceIn(0f, 1f)
    val offsetY = (1f - a) * 40f
    Column(
        modifier
            .graphicsLayer {
                this.alpha = 0.15f + 0.85f * a
                translationY = offsetY
                scaleX = 0.96f + 0.04f * a
                scaleY = 0.96f + 0.04f * a
            }
            .clip(RoundedCornerShape(10.dp))
            .background(panel.copy(alpha = 0.6f + 0.4f * a))
            .border(1.dp, line.copy(alpha = 0.4f + 0.6f * a), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = dim.copy(alpha = 0.4f + 0.6f * a), fontSize = 9.sp, fontFamily = mono, letterSpacing = 1.sp)
        Spacer(Modifier.height(6.dp))
        Text(value, color = white.copy(alpha = 0.25f + 0.75f * a), fontSize = 14.sp, fontFamily = mono, fontWeight = FontWeight.SemiBold)
    }
}
