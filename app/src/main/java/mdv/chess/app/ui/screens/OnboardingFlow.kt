package mdv.chess.app.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import mdv.chess.app.BuildConfig
import mdv.chess.app.data.AppPrefs
import mdv.chess.app.data.ThemeFamily
import mdv.chess.app.data.ThemePolicy
import mdv.chess.app.engine.BotLevels
import mdv.chess.app.ui.components.Mono
import mdv.chess.app.ui.motion.MdvMotion
import mdv.chess.app.ui.components.PrimaryThemeSelector
import mdv.chess.app.ui.theme.GlobalThemeId
import mdv.chess.app.ui.theme.globalThemeSpec
import mdv.chess.app.ui.chess.BoardPalettes
import mdv.chess.app.ui.chess.PieceSets
import mdv.chess.app.ui.chess.pieceGlyph

private data class OnbPalette(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val line: Color,
    val white: Color,
    val gray: Color,
    val dim: Color,
)

private fun onbPaletteFor(variant: Int): OnbPalette = when (variant) {
    1 -> OnbPalette(Color(0xFF121212), Color(0xFF1C1C1C), Color(0xFF242424), Color(0xFF3A3A3A), Color(0xFFF0F0F0), Color(0xFFBDBDBD), Color(0xFF8A8A8A))
    2 -> OnbPalette(Color(0xFF000000), Color(0xFF0A0A0A), Color(0xFF141414), Color(0xFF4A4A4A), Color(0xFFFFFFFF), Color(0xFFD0D0D0), Color(0xFF9A9A9A))
    else -> OnbPalette(Color(0xFF050505), Color(0xFF101010), Color(0xFF161616), Color(0xFF2E2E2E), Color(0xFFF2F2F2), Color(0xFFB8B8B8), Color(0xFF7A7A7A))
}

private val LocalOnb = androidx.compose.runtime.staticCompositionLocalOf { onbPaletteFor(0) }
private object OnbColors {
    val bg: Color @Composable get() = LocalOnb.current.bg
    val surface: Color @Composable get() = LocalOnb.current.surface
    val surface2: Color @Composable get() = LocalOnb.current.surface2
    val line: Color @Composable get() = LocalOnb.current.line
    val white: Color @Composable get() = LocalOnb.current.white
    val gray: Color @Composable get() = LocalOnb.current.gray
    val dim: Color @Composable get() = LocalOnb.current.dim
}

private enum class OnboardingStep { WELCOME, THEME, TOUR, DONE }

data class TourStop(val title: String, val body: String, val pagerIndex: Int)

private val tourStops = listOf(
    TourStop("Jugar", "Partidas locales contra MDV Engine o Rusha. ${BotLevels.MAX} niveles y reloj.", 1),
    TourStop("Entrenar", "Puzzles tácticos offline de la base local, con dificultad recomendada.", 3),
    TourStop("Analizar", "Evaluación en tiempo real, gráfico de ventaja e importación PGN/FEN.", 2),
    TourStop("Biblioteca", "Tus partidas y posiciones guardadas localmente.", 4),
    TourStop("Ajustes", "Cambio rápido de identidad visual y configuración del motor.", 0),
)

@Composable
fun OnboardingFlow(
    prefs: AppPrefs,
    onNavigateTo: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onFinished: () -> Unit,
    tabBounds: Map<Int, Rect> = emptyMap(),
    settingsBounds: Rect? = null,
) {
    val palette = remember(prefs.welcomeVariant) { onbPaletteFor(prefs.welcomeVariant) }
    androidx.compose.runtime.CompositionLocalProvider(LocalOnb provides palette) {
    var step by remember { mutableStateOf(OnboardingStep.WELCOME) }
    var tourIndex by remember { mutableIntStateOf(0) }
    val animate = prefs.welcomeAnimations

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (animate) {
                    // Tokens de MDV Motion: entrada por la derecha y salida por la
                    // izquierda, con la curva estándar del sistema.
                    (slideInHorizontally(tween(MdvMotion.SLOW, easing = MdvMotion.Emphasized)) { it / 3 } +
                        fadeIn(tween(MdvMotion.BASE))) togetherWith
                        (slideOutHorizontally(tween(MdvMotion.BASE, easing = MdvMotion.Standard)) { -it / 3 } +
                            fadeOut(tween(MdvMotion.FAST)))
                } else {
                    fadeIn(androidx.compose.animation.core.tween(0)) togetherWith fadeOut(androidx.compose.animation.core.tween(0))
                }
            },
            label = "onboarding",
        ) { s ->
            when (s) {
                OnboardingStep.WELCOME -> WelcomeStep(onContinue = { step = OnboardingStep.THEME })
                OnboardingStep.THEME -> ThemeStep(
                    prefs = prefs,
                    onContinue = {
                        tourIndex = 0
                        onNavigateTo(tourStops[0].pagerIndex)
                        step = OnboardingStep.TOUR
                    },
                )
                OnboardingStep.TOUR -> Box(Modifier.fillMaxSize())
                OnboardingStep.DONE -> DoneStep(onStart = {
                    prefs.updateOnboardingCompleted(true)
                    onFinished()
                })
            }
        }

        if (step == OnboardingStep.TOUR) {
            val stop = tourStops[tourIndex]
            LaunchedEffect(tourIndex) { onNavigateTo(stop.pagerIndex) }
            val targetRect = if (stop.title == "Ajustes") settingsBounds else tabBounds[stop.pagerIndex]
            TourOverlay(
                stop = stop,
                index = tourIndex,
                total = tourStops.size,
                targetRect = targetRect,
                onBack = { if (tourIndex > 0) tourIndex-- },
                onNext = {
                    if (tourIndex < tourStops.lastIndex) tourIndex++ else step = OnboardingStep.DONE
                },
                onSkip = {
                    prefs.updateOnboardingCompleted(true)
                    onFinished()
                },
            )
        }
    }
    }
}

@Composable
private fun WelcomeStep(onContinue: () -> Unit) {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(800); ready = true }
    Box(
        Modifier
            .fillMaxSize()
            .background(OnbColors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(OnbColors.surface)
                    .border(1.dp, OnbColors.line, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center,
            ) { Text("♞", color = OnbColors.white, fontSize = 44.sp) }
            Spacer(Modifier.height(20.dp))
            Mono("SYSTEM // WELCOME", size = 11.sp, color = OnbColors.white)
            Spacer(Modifier.height(10.dp))
            Text("Bienvenido a ZYVRAX.", fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = OnbColors.white, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("Un espacio tranquilo, privado y 100% tuyo para pensar cada jugada.", style = MaterialTheme.typography.bodyMedium, color = OnbColors.gray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Mono("LOCAL ENGINE: ON DEMAND", size = 9.sp, color = OnbColors.dim)
            Mono("NETWORK: DISABLED · PRIVACY: LOCAL", size = 9.sp, color = OnbColors.dim)
            Spacer(Modifier.height(24.dp))
            ActionButton("[ CONTINUAR >> ]", primary = true, onClick = { if (ready) onContinue() })
            Spacer(Modifier.height(8.dp))
            Text("Toca continuar para seguir", style = MaterialTheme.typography.labelSmall, color = OnbColors.dim)
        }
    }
}

@Composable
private fun ThemeStep(prefs: AppPrefs, onContinue: () -> Unit) {
    val selected = GlobalThemeId.fromKey(prefs.globalThemeKey)
    val showCustom = selected == GlobalThemeId.CUSTOM_HUD
    var advanced by remember {
        mutableStateOf(ThemePolicy.familyOf(prefs.globalThemeKey) != ThemeFamily.BOTANICAL)
    }

    fun applyTheme(id: GlobalThemeId) {
        prefs.updateGlobalThemeKey(id.key)
        val spec = globalThemeSpec(id)
        if (id != GlobalThemeId.CUSTOM_HUD) {
            prefs.updateBoardPalette(spec.boardPaletteIndex)
            prefs.updatePieceSet(spec.pieceSetIndex)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(OnbColors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Mono("PASO 2 / 4", size = 10.sp, color = OnbColors.white)
        Spacer(Modifier.height(8.dp))
        Text("Elige tu identidad visual", style = MaterialTheme.typography.headlineSmall, color = OnbColors.white, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("Toda la interfaz cambia en tiempo real. Puedes cambiarlo luego en Ajustes.", style = MaterialTheme.typography.bodySmall, color = OnbColors.gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))

        PrimaryThemeSelector(
            prefs = prefs,
            labelColor = OnbColors.white,
            mutedColor = OnbColors.gray,
            borderColor = OnbColors.line,
            surfaceColor = OnbColors.surface,
            accentColor = OnbColors.white,
        )

        if (BuildConfig.DEBUG) {
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { advanced = !advanced }) {
            Mono(
                if (advanced) "▾ Avanzado · temas heredados" else "▸ Avanzado · temas heredados",
                size = 10.sp,
                color = OnbColors.gray,
            )
        }
        AnimatedVisibility(visible = advanced) {
            Column(Modifier.fillMaxWidth()) {
                val legacy = GlobalThemeId.presets.filterNot { it == GlobalThemeId.BOTANICAL } + GlobalThemeId.CUSTOM_HUD
                legacy.chunked(2).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowItems.forEach { id ->
                            ThemeCard(id = id, selected = selected == id, onClick = { applyTheme(id) }, modifier = Modifier.weight(1f))
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
        }

        if (showCustom) {
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, OnbColors.white.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Mono("PERSONALIZADO", size = 10.sp, color = OnbColors.white)
                Text("Base visual", style = MaterialTheme.typography.titleSmall, color = OnbColors.white)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Sistema" to 0, "Claro" to 1, "Oscuro" to 2, "Gótico" to 3).forEach { (label, v) ->
                        MiniChoice(label, prefs.themeMode == v) { prefs.updateThemeMode(v) }
                    }
                }

                Text("Estilo de piezas", style = MaterialTheme.typography.titleSmall, color = OnbColors.white)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PieceSets.forEachIndexed { i, ps ->
                        val selectedPs = prefs.pieceSet == i
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (selectedPs) OnbColors.white else OnbColors.line.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .background(if (selectedPs) OnbColors.white.copy(alpha = 0.06f) else Color.Transparent)
                                .clickable { prefs.updatePieceSet(i) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(ps.name, style = MaterialTheme.typography.bodySmall, color = OnbColors.white, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (ps.assetFolder != null) {
                                    val ctx = androidx.compose.ui.platform.LocalContext.current
                                    val preview = remember(ps.assetFolder) {
                                        listOf("wk","wq","bk","bq").mapNotNull { name ->
                                            runCatching {
                                                ctx.assets.open("pieces/${ps.assetFolder}/$name.png").use {
                                                    android.graphics.BitmapFactory.decodeStream(it)?.asImageBitmap()
                                                }
                                            }.getOrNull()
                                        }
                                    }
                                    preview.forEach { bmp ->
                                        androidx.compose.foundation.Image(bitmap = bmp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    listOf('K','Q','R','N').forEach { pch ->
                                        Text(pieceGlyph(pch, ps), color = OnbColors.white, fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Text("Tablero (vista previa)", style = MaterialTheme.typography.titleSmall, color = OnbColors.white)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BoardPalettes.forEachIndexed { i, pal ->
                        val selectedPal = prefs.boardPalette == i
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (selectedPal) OnbColors.white else OnbColors.line.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .background(if (selectedPal) OnbColors.white.copy(alpha = 0.06f) else Color.Transparent)
                                .clickable { prefs.updateBoardPalette(i) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(pal.name, style = MaterialTheme.typography.bodySmall, color = if (selectedPal) OnbColors.white else OnbColors.white, modifier = Modifier.weight(1f))
                            Row {
                                listOf(pal.light, pal.dark, pal.light, pal.dark).forEach { c ->
                                    Box(Modifier.size(18.dp).background(c))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        ActionButton("[ CONTINUAR >> ]", primary = true, onClick = onContinue, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ThemeCard(id: GlobalThemeId, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val spec = globalThemeSpec(id)
    val cs = MaterialTheme.colorScheme
    val radius = 16.dp
    val borderW = if (selected) 2.dp else 1.dp
    val borderCol = if (selected) OnbColors.white else OnbColors.line
    val bg = if (selected) OnbColors.white.copy(alpha = 0.06f) else OnbColors.surface
    Column(
        modifier
            .clip(RoundedCornerShape(radius))
            .border(borderW, borderCol, RoundedCornerShape(radius))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Mini preview real del tema (colores + pieza).
        val pal = BoardPalettes[spec.boardPaletteIndex.coerceIn(0, BoardPalettes.lastIndex)]
        Row(
            Modifier
                .fillMaxWidth()
                .height(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, OnbColors.line, RoundedCornerShape(10.dp)),
        ) {
            Box(
                Modifier.weight(1f).fillMaxSize().background(pal.light),
                contentAlignment = Alignment.Center,
            ) {
                Text("♞", color = Color(0xFF1A1A1A), fontSize = 18.sp)
            }
            Box(
                Modifier.weight(1f).fillMaxSize().background(pal.dark),
                contentAlignment = Alignment.Center,
            ) {
                Text(if (id == GlobalThemeId.CUSTOM_HUD) "+" else "♔", color = Color(0xFFF5F5F5), fontSize = 18.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(id.title, style = MaterialTheme.typography.labelMedium, color = if (selected) OnbColors.white else OnbColors.white, maxLines = 1, textAlign = TextAlign.Center)
        Text(id.subtitle, style = MaterialTheme.typography.labelSmall, color = OnbColors.gray, maxLines = 1, textAlign = TextAlign.Center)
    }
}

@Composable
private fun TourOverlay(
    stop: TourStop,
    index: Int,
    total: Int,
    targetRect: Rect?,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val density = LocalDensity.current
    val scrim = Color(0xCC050505)
    val line = Color(0xFFFFFFFF)
    val dim = Color(0xFFB8B8B8)
    var cardTopPx by remember { mutableStateOf<Float?>(null) }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val pad = 8.dp.toPx()
            val fallback = Rect(
                Offset(16.dp.toPx(), 120.dp.toPx()),
                Size(size.width - 32.dp.toPx(), 52.dp.toPx()),
            )
            val hole = (targetRect ?: fallback).let {
                Rect(
                    left = (it.left - pad).coerceAtLeast(8.dp.toPx()),
                    top = (it.top - pad).coerceAtLeast(8.dp.toPx()),
                    right = (it.right + pad).coerceAtMost(size.width - 8.dp.toPx()),
                    bottom = (it.bottom + pad).coerceAtMost(size.height - 8.dp.toPx()),
                )
            }
            val radius = CornerRadius(14.dp.toPx(), 14.dp.toPx())

            // Scrim alrededor del hueco real: la interfaz queda visible dentro.
            drawRect(scrim, topLeft = Offset.Zero, size = Size(size.width, hole.top))
            drawRect(scrim, topLeft = Offset(0f, hole.bottom), size = Size(size.width, (size.height - hole.bottom).coerceAtLeast(0f)))
            drawRect(scrim, topLeft = Offset(0f, hole.top), size = Size(hole.left, hole.height))
            drawRect(scrim, topLeft = Offset(hole.right, hole.top), size = Size((size.width - hole.right).coerceAtLeast(0f), hole.height))

            // Borde del spotlight (señalización clara de la sección).
            drawRoundRect(
                color = Color.White,
                topLeft = hole.topLeft,
                size = hole.size,
                cornerRadius = radius,
                style = Stroke(width = 3.dp.toPx()),
            )
            // Marco exterior gris para contraste sobre fondos claros/oscuros.
            val outer = Rect(hole.left - 3.dp.toPx(), hole.top - 3.dp.toPx(), hole.right + 3.dp.toPx(), hole.bottom + 3.dp.toPx())
            drawRoundRect(
                color = Color(0xFFB0B0B0),
                topLeft = outer.topLeft,
                size = outer.size,
                cornerRadius = CornerRadius(radius.x + 3.dp.toPx(), radius.y + 3.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Conector: línea vertical punteada + flecha apuntando a la tarjeta.
            val anchorX = hole.center.x.coerceIn(40.dp.toPx(), size.width - 40.dp.toPx())
            val lineStart = hole.bottom + 10.dp.toPx()
            val lineEnd = (cardTopPx?.minus(10.dp.toPx()) ?: (hole.bottom + 90.dp.toPx()))
                .coerceAtLeast(lineStart + 18.dp.toPx())
            val dash = 7.dp.toPx()
            val gap = 6.dp.toPx()
            var y = lineStart
            while (y + dash < lineEnd) {
                drawLine(
                    color = line.copy(alpha = 0.9f),
                    start = Offset(anchorX, y),
                    end = Offset(anchorX, y + dash),
                    strokeWidth = 2.dp.toPx(),
                )
                y += dash + gap
            }
            val tipY = lineEnd
            drawPath(
                Path().apply {
                    moveTo(anchorX - 8.dp.toPx(), tipY - 10.dp.toPx())
                    lineTo(anchorX + 8.dp.toPx(), tipY - 10.dp.toPx())
                    lineTo(anchorX, tipY)
                    close()
                },
                color = line,
            )
        }

        TextButton(
            onClick = onSkip,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 8.dp, start = 12.dp),
        ) { Text("[ OMITIR ]", style = MaterialTheme.typography.labelSmall, color = dim) }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .onGloballyPositioned { cardTopPx = it.boundsInRoot().top }
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0A0A0A))
                .border(1.dp, line.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("PASO ${index + 1} / $total", style = MaterialTheme.typography.labelMedium, color = dim, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(stop.title, fontSize = 24.sp, fontWeight = FontWeight.W700, color = Color.White, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(stop.body, style = MaterialTheme.typography.bodyMedium, color = dim, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                if (index > 0) {
                    TextButton(onClick = onBack) { Text("[ << ATRÁS ]", style = MaterialTheme.typography.labelMedium, color = dim) }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                TextButton(onClick = onNext) {
                    Text(if (index == total - 1) "[ FINALIZAR >> ]" else "[ SIGUIENTE >> ]", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DoneStep(onStart: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(OnbColors.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .padding(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, OnbColors.line, RoundedCornerShape(14.dp))
                .background(OnbColors.surface)
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Mono("ZYVRAX // CHESS", size = 12.sp, color = OnbColors.white)
            Spacer(Modifier.height(16.dp))
            Text("Todo listo.", fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = OnbColors.white, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text("Gracias por usar ZYVRAX. El tablero es tuyo.", style = MaterialTheme.typography.bodyMedium, color = OnbColors.gray, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            ActionButton("[ EMPEZAR A JUGAR ]", primary = true, onClick = onStart)
        }
    }
}

@Composable
private fun MiniChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, if (selected) OnbColors.white.copy(alpha = 0.8f) else OnbColors.line, RoundedCornerShape(6.dp))
            .background(if (selected) OnbColors.white.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) OnbColors.white else OnbColors.gray)
    }
}

@Composable
private fun ActionButton(
    text: String,
    primary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val border = if (primary) OnbColors.white.copy(alpha = 0.85f) else OnbColors.line
    val bg = if (primary) OnbColors.white.copy(alpha = 0.10f) else Color.Transparent
    val fg = if (primary) OnbColors.white else OnbColors.gray
    Box(
        modifier
            .clip(RoundedCornerShape(6.dp))
            .border(1.dp, border, RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Mono(text, size = 12.sp, color = fg)
    }
}
