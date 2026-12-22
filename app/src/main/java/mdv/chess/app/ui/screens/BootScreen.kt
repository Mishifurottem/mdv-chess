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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mdv.chess.app.ui.motion.MdvMotion
import mdv.chess.app.ui.motion.rememberMdvMotionEnabled
import kotlin.math.sin

/**
 * Pantalla de carga con el estilo Botánico: papel cálido, tinta verde y un
 * brote que crece en pasos de stop-motion con el progreso. Se muestra antes del
 * tema global, así que lleva su propia paleta.
 */
@Composable
fun BootScreen(
    progress: Float,
    currentLabel: String,
    status: String,
    error: String?,
    animate: Boolean,
    onRetry: () -> Unit = {},
) {
    val paper = Color(0xFFF5F3EA)
    val panel = Color(0xFFFCFAF3)
    val ink = Color(0xFF2A2E27)
    val leaf = Color(0xFF3F6B46)
    val lime = Color(0xFF7D9B5C)
    val soft = Color(0xFF6B7264)
    val line = Color(0xFFC9CCB6)
    val mono = FontFamily.Monospace

    val animated = remember { Animatable(0f) }
    // Movimiento reducido / modo congelado de QA: sin viento y con progreso instantáneo.
    val motionEnabled = rememberMdvMotionEnabled(enabled = animate)
    LaunchedEffect(progress, animate, motionEnabled) {
        if (animate) animated.animateTo(
            progress.coerceIn(0f, 1f),
            tween(if (motionEnabled) MdvMotion.SLOW else 0, easing = LinearEasing),
        )
        else animated.snapTo(progress.coerceIn(0f, 1f))
    }
    // Viento ambiental: un único Animatable, congelado con movimiento reducido.
    val wind = remember { Animatable(0.5f) }
    LaunchedEffect(motionEnabled) {
        if (!motionEnabled) {
            wind.snapTo(0.5f)
            return@LaunchedEffect
        }
        while (true) {
            wind.animateTo(1f, tween(MdvMotion.AMBIENT_CYCLE_MS, easing = LinearEasing))
            wind.animateTo(0f, tween(MdvMotion.AMBIENT_CYCLE_MS, easing = LinearEasing))
        }
    }
    // Stop-motion: las plantas avanzan en pasos discretos, no en cada frame.
    val stepped by remember { derivedStateOf { MdvMotion.quantize(animated.value) } }

    Box(
        Modifier
            .fillMaxSize()
            .background(paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawBootGarden(stepped, leaf, lime, phase = wind.value)
        }

        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(
                    "OSIS · BROTE LOCAL",
                    color = soft,
                    fontSize = 10.sp,
                    fontFamily = mono,
                    letterSpacing = 1.5.sp,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (error == null) leaf else Color(0xFFB3263B)),
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "ZYVRAX // CHESS",
                        color = ink,
                        fontSize = 14.sp,
                        fontFamily = mono,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                    )
                }
            }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                BootSeed(progress = stepped, leaf = leaf, lime = lime, paper = paper, line = line, phase = { wind.value })
                Spacer(Modifier.height(22.dp))
                Text("ZYVRAX", color = ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text(
                    "ZYVRAX · PRIVACY FIRST",
                    color = soft,
                    fontSize = 10.sp,
                    fontFamily = mono,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(panel)
                        .border(1.dp, line.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                ) {
                    BootLine("SEMILLERO", "LOCAL / KOTLIN", mono, soft, ink)
                    SoilValue({ animated.value }, mono, soft, ink)
                    BootLine("MOTOR", "BAJO DEMANDA", mono, soft, ink)
                    BootLine("RED", "DESACTIVADA", mono, soft, ink)
                    BootLine("ESTADO", if (error != null) "ERROR" else status, mono, soft, if (error != null) Color(0xFFB3263B) else leaf)
                }
            }

            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(currentLabel, color = soft, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
                    PercentText({ animated.value }, leaf, mono)
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFE4E1D2)),
                ) {
                    // Lectura en fase de dibujo: la barra no recompone la pantalla.
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(
                            leaf,
                            size = Size(size.width * animated.value.coerceIn(0f, 1f), size.height),
                        )
                    }
                }
                if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    Text("ERROR: $error", color = Color(0xFFB3263B), fontSize = 10.sp, fontFamily = mono)
                    Spacer(Modifier.height(4.dp))
                    TextButton(onClick = onRetry) {
                        Text("[ REINTENTAR ]", color = leaf, fontSize = 10.sp, fontFamily = mono)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "local-first · sin red · sin telemetría",
                    color = soft,
                    fontSize = 9.sp,
                    fontFamily = mono,
                    letterSpacing = 1.sp,
                )
            }
        }
    }
}

/** Semilla que abre hojas alrededor a medida que avanza la carga. */
@Composable
private fun BootSeed(progress: Float, leaf: Color, lime: Color, paper: Color, line: Color, phase: () -> Float) {
    Box(Modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val p = phase()
            val c = Offset(size.width / 2f, size.height / 2f)
            // Respiración leve: el sello se abre y cierra sin mover el layout.
            val r = size.width * 0.45f * (1f + MdvMotion.sway(p, 0f, 0.02f))
            drawCircle(paper, r, c)
            drawCircle(line.copy(alpha = 0.9f), r, c, style = Stroke(width = 1.5f))
            val total = 12
            for (i in 1..total) {
                if (i / total.toFloat() > progress) break
                rotate(i * 360f / total, pivot = c) {
                    drawOval(
                        lime.copy(alpha = (0.55f + MdvMotion.sway(p, i * 0.08f, 0.12f)).coerceIn(0.2f, 0.8f)),
                        topLeft = Offset(c.x - r * 0.10f, c.y - r * 1.02f),
                        size = Size(r * 0.20f, r * 0.34f),
                    )
                }
            }
        }
        Text("♞", color = leaf, fontSize = 52.sp)
    }
}

/** Solo este texto se recompone con el porcentaje, no la pantalla entera. */
@Composable
private fun SoilValue(progress: () -> Float, mono: FontFamily, soft: Color, ink: Color) {
    val pct by remember { derivedStateOf { (progress() * 100).toInt().coerceIn(0, 100) } }
    BootLine("SUELO", if (pct >= 40) "LISTO" else "PREPARANDO", mono, soft, ink)
}

/** Porcentaje aislado en su propio ámbito de recomposición. */
@Composable
private fun PercentText(progress: () -> Float, leaf: Color, mono: FontFamily) {
    val pct by remember { derivedStateOf { (progress() * 100).toInt().coerceIn(0, 100) } }
    Text("$pct%", color = leaf, fontSize = 10.sp, fontFamily = mono)
}

@Composable
private fun BootLine(key: String, value: String, mono: FontFamily, keyColor: Color, valueColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(key, color = keyColor, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
        Text(value, color = valueColor, fontSize = 10.sp, fontFamily = mono, letterSpacing = 1.sp)
    }
}

/** Jardín de fondo: helecho que brota arriba y enredadera que crece con el progreso. */
private fun DrawScope.drawBootGarden(progress: Float, leaf: Color, lime: Color, phase: Float) {
    val w = size.width
    val h = size.height

    // Helecho en la esquina superior derecha: crece y se mece con el viento.
    val fernBase = Offset(w * 0.98f, h * 0.04f)
    val fernLen = w * 0.30f * (0.35f + 0.65f * progress)
    rotate(200f + MdvMotion.sway(phase, 0f, 2f), pivot = fernBase) {
        drawLine(lime.copy(alpha = 0.20f), fernBase, Offset(fernBase.x, fernBase.y - fernLen), strokeWidth = 2f, cap = StrokeCap.Round)
        for (i in 1..7) {
            val t = i / 8f
            if (t > 0.15f + progress * 0.85f) break
            val y = fernBase.y - fernLen * t
            val leaflet = w * 0.08f * (1f - t * 0.5f)
            rotate(-30f + MdvMotion.sway(phase, t, 2.5f), pivot = Offset(fernBase.x, y)) {
                drawOval(lime.copy(alpha = 0.16f), topLeft = Offset(fernBase.x, y - leaflet * 0.18f), size = Size(leaflet, leaflet * 0.36f))
            }
            rotate(30f + MdvMotion.sway(phase, t + 0.3f, 2.5f), pivot = Offset(fernBase.x, y)) {
                drawOval(lime.copy(alpha = 0.16f), topLeft = Offset(fernBase.x - leaflet, y - leaflet * 0.18f), size = Size(leaflet, leaflet * 0.36f))
            }
        }
    }

    // Enredadera que se enrosca con la carga, en el margen izquierdo (por
    // encima del pie de texto) y sin longitud inicial.
    val len = w * 0.34f * progress
    val base = Offset(w * 0.04f, h * 0.90f)
    if (len > 1f) {
        val p1 = Offset(base.x + len * 0.35f, base.y - len * 0.20f)
        val p2 = Offset(base.x - len * 0.05f, base.y - len * 0.60f)
        val p3 = Offset(base.x + len * 0.40f, base.y - len)
        var prev = base
        val steps = 18
        for (i in 1..steps) {
            val t = i / steps.toFloat()
            val u = 1f - t
            val pt = Offset(
                u * u * u * base.x + 3f * u * u * t * p1.x + 3f * u * t * t * p2.x + t * t * t * p3.x,
                u * u * u * base.y + 3f * u * u * t * p1.y + 3f * u * t * t * p2.y + t * t * t * p3.y,
            )
            drawLine(leaf.copy(alpha = 0.20f), prev, pt, strokeWidth = 2f, cap = StrokeCap.Round)
            prev = pt
            if (i % 3 == 0) {
                rotate(MdvMotion.sway(phase, i * 0.11f, 4f), pivot = pt) {
                    drawOval(leaf.copy(alpha = 0.16f), topLeft = Offset(pt.x - 6f, pt.y - 3f), size = Size(14f, 7f))
                }
            }
        }
    }

    // Polen determinista: aparece con la carga y deriva con el viento.
    for (i in 0..5) {
        val reveal = 0.15f + i * 0.05f
        if (progress < reveal) continue
        val x = w * (0.15f + 0.14f * i) + sin(i * 12.9898f) * 8f + MdvMotion.sway(phase, i * 0.17f, 5f)
        val y = h * (0.55f + 0.08f * sin(i * 4.7f)) + MdvMotion.sway(phase, i * 0.23f, 3f)
        drawCircle(lime.copy(alpha = 0.10f), radius = 2.5f, center = Offset(x, y))
    }
}
