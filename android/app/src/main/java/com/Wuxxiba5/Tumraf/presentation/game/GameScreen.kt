package com.Wuxxiba5.Tumraf.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.theme.DangerHeld
import com.Wuxxiba5.Tumraf.core.theme.DuskMid
import com.Wuxxiba5.Tumraf.core.theme.FortuneGold
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.core.theme.JadeOpen
import com.Wuxxiba5.Tumraf.core.theme.PastureBand
import com.Wuxxiba5.Tumraf.core.theme.SurfaceOne
import com.Wuxxiba5.Tumraf.core.theme.SurfaceTwo
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.core.ui.GateTile
import com.Wuxxiba5.Tumraf.core.ui.HoofCharges
import com.Wuxxiba5.Tumraf.core.ui.PrimaryButton
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton
import com.Wuxxiba5.Tumraf.core.ui.StampTrack
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop
import com.Wuxxiba5.Tumraf.core.ui.formatCount
import com.Wuxxiba5.Tumraf.core.ui.formatMultiplier
import com.Wuxxiba5.Tumraf.core.ui.stampNameRes
import com.Wuxxiba5.Tumraf.domain.model.GateVerdict
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome
import com.Wuxxiba5.Tumraf.presentation.dialog.PauseDialog
import com.Wuxxiba5.Tumraf.presentation.dialog.QuitTrailDialog
import kotlin.math.floor

@Composable
fun GameRoute(
    trailIndex: Int,
    onGameOver: (TrailOutcome) -> Unit,
    onQuit: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = "trail_" + trailIndex,
        factory = AppViewModelFactory(trailIndex = trailIndex)
    )
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        gameViewModel.outcomes.collect { outcome -> onGameOver(outcome) }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onGateTap = gameViewModel::onGateTap,
        onGo = gameViewModel::onGo,
        onRewind = gameViewModel::onRewind,
        onPauseOpen = gameViewModel::onPauseOpen,
        onPauseClose = gameViewModel::onPauseClose,
        onQuitAsk = gameViewModel::onQuitAsk,
        onQuitCancel = gameViewModel::onQuitCancel,
        onQuitConfirm = onQuit
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onGateTap: (Int) -> Unit,
    onGo: () -> Unit,
    onRewind: () -> Unit,
    onPauseOpen: () -> Unit,
    onPauseClose: () -> Unit,
    onQuitAsk: () -> Unit,
    onQuitCancel: () -> Unit,
    onQuitConfirm: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        TrailBackdrop(
            veil = listOf(
                InkDeep.copy(alpha = 0.85f),
                DuskMid.copy(alpha = 0.70f),
                InkDeep.copy(alpha = 0.90f)
            )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                GameHeader(
                    state = state,
                    onQuitAsk = onQuitAsk,
                    onPauseOpen = onPauseOpen
                )
                Text(
                    text = stringResource(R.string.hint_tap_gate),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                StatusStrip(state = state)
                BoardPlate(
                    state = state,
                    onGateTap = onGateTap,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 190.dp)
                )
            }
            ControlBar(
                state = state,
                onGo = onGo,
                onRewind = onRewind,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            )
        }
        if (state.paused) {
            PauseDialog(
                movesUsed = state.movesUsed,
                moveBudget = state.board?.moveBudget ?: state.settings.moveBudget,
                fortune = formatCount(state.fortune),
                onResume = onPauseClose,
                onMenu = onQuitConfirm
            )
        }
        if (state.quitAsked) {
            QuitTrailDialog(
                onStay = onQuitCancel,
                onMenu = onQuitConfirm
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onQuitAsk: () -> Unit,
    onPauseOpen: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onQuitAsk, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_quit_trail),
                modifier = Modifier.size(26.dp),
                contentScale = ContentScale.Fit
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.target_pattern),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceTwo)
                    .border(1.dp, FortuneGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                StampTrack(
                    stamps = state.board?.target.orEmpty(),
                    window = GameConfig.TOKEN_WINDOW,
                    slotSize = 32.dp,
                    highContrast = state.settings.highContrast,
                    gap = 6.dp
                )
            }
        }
        IconButton(onClick = onPauseOpen, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                modifier = Modifier.size(26.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun StatusStrip(state: GameUiState) {
    val budget = state.board?.moveBudget ?: state.settings.moveBudget
    val fortuneText = formatCount(state.fortune)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusPill(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.moves_format, state.movesUsed, budget),
                style = MaterialTheme.typography.labelMedium,
                color = VioletLight,
                maxLines = 1
            )
        }
        StatusPill(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.charges),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.width(7.dp))
            HoofCharges(left = state.charges.coerceAtLeast(0), total = GameConfig.MAX_CHARGES)
        }
        StatusPill(modifier = Modifier.weight(1f)) {
            Text(
                text = fortuneText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Black,
                color = FortuneGold,
                maxLines = 1,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            if (state.multiplier > 1f) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.multiplier_format,
                        formatMultiplier(state.multiplier)
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = FortuneGold.copy(alpha = 0.8f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StatusPill(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceTwo.copy(alpha = 0.8f))
            .border(1.dp, VioletLight.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

@Composable
private fun BoardPlate(
    state: GameUiState,
    onGateTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val frame = 10.dp
        val gap = 6.dp
        val strip = 64.dp
        val widest = minOf(maxWidth, 380.dp)
        val byWidth = (widest - frame * 2 - gap * (GameConfig.COLS - 1)) / GameConfig.COLS
        val byHeight = (maxHeight - frame * 2 - gap * GameConfig.ROWS - strip) / GameConfig.ROWS
        val tile = Dp(floor(minOf(byWidth, byHeight).value)).coerceAtLeast(38.dp)
        val boardWidth = tile * GameConfig.COLS + gap * (GameConfig.COLS - 1) + frame * 2
        val boardHeight = tile * GameConfig.ROWS + gap * GameConfig.ROWS + strip + frame * 2
        val shape = RoundedCornerShape(22.dp)
        val board = state.board

        Box(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
                .shadow(18.dp, shape, ambientColor = VioletPrimary, spotColor = VioletPrimary)
                .clip(shape)
                .background(SurfaceOne.copy(alpha = 0.88f))
                .border(2.dp, VioletPrimary.copy(alpha = 0.30f), shape)
        ) {
            if (board != null) {
                Column(modifier = Modifier.padding(8.dp)) {
                    repeat(GameConfig.ROWS) { rowIndex ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            repeat(GameConfig.COLS) { colIndex ->
                                val index = rowIndex * GameConfig.COLS + colIndex
                                GateTile(
                                    gate = board.gates[index],
                                    visual = state.visualOf(index),
                                    tileSize = tile,
                                    onClick = { onGateTap(index) },
                                    selected = state.selected == index,
                                    shaking = state.shakingGate == index,
                                    flashing = state.flashingGate == index,
                                    highContrast = state.settings.highContrast
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(gap))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(strip)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PastureBand),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.pasture),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                OxOnTrail(state = state, tile = tile, gap = gap, frame = frame, strip = strip)
                if (state.phase == GamePhase.WON) {
                    WinRing()
                }
            }
            if (state.phase == GamePhase.GENERATING || board == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(InkDeep.copy(alpha = 0.88f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.laying_the_trail),
                        style = MaterialTheme.typography.labelMedium,
                        color = VioletLight
                    )
                }
            }
        }
    }
}

@Composable
private fun OxOnTrail(
    state: GameUiState,
    tile: Dp,
    gap: Dp,
    frame: Dp,
    strip: Dp
) {
    val targetX = frame + (tile + gap) * state.oxCol
    val targetY = if (state.oxRow >= GameConfig.ROWS) {
        frame + (tile + gap) * GameConfig.ROWS + (strip - tile) / 2
    } else {
        frame + (tile + gap) * state.oxRow
    }
    val oxX by animateDpAsState(
        targetValue = targetX,
        animationSpec = tween(
            durationMillis = GameConfig.MOVE_ANIMATION_MS.toInt(),
            easing = FastOutSlowInEasing
        )
    )
    val oxY by animateDpAsState(
        targetValue = targetY,
        animationSpec = tween(
            durationMillis = GameConfig.MOVE_ANIMATION_MS.toInt(),
            easing = FastOutSlowInEasing
        )
    )
    Box(
        modifier = Modifier
            .offset(x = oxX, y = oxY)
            .size(tile),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_1),
            contentDescription = stringResource(R.string.cd_ox),
            modifier = Modifier
                .size(tile * 0.78f)
                .graphicsLayer { scaleX = if (state.facingLeft) -1f else 1f },
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun WinRing() {
    val grow by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 700)
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            color = FortuneGold.copy(alpha = 0.5f * (1f - grow)),
            radius = size.minDimension * 0.6f * grow,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onGo: () -> Unit,
    onRewind: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(22.dp, shape, ambientColor = VioletPrimary, spotColor = VioletPrimary)
            .clip(shape)
            .background(SurfaceOne.copy(alpha = 0.95f))
            .border(1.dp, VioletLight.copy(alpha = 0.2f), shape)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.last_three_stamps),
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(7.dp))
        StampTrack(
            stamps = state.hoofprint,
            window = GameConfig.TOKEN_WINDOW,
            slotSize = 40.dp,
            incoming = if (state.settings.gatePreview) state.incomingStamp else null,
            highContrast = state.settings.highContrast
        )
        Spacer(modifier = Modifier.height(10.dp))
        VerdictLine(state = state)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.rewind),
                onClick = onRewind,
                modifier = Modifier.weight(1f),
                enabled = state.rewindAvailable && state.interactive,
                height = 50.dp
            )
            PrimaryButton(
                text = stringResource(R.string.go),
                onClick = onGo,
                modifier = Modifier.weight(1.4f),
                enabled = state.interactive,
                height = 50.dp
            )
        }
    }
}

@Composable
private fun VerdictLine(state: GameUiState) {
    val warning = state.idleWarning
    val previewOn = state.settings.gatePreview
    val message = when {
        warning -> stringResource(R.string.warn_losing_scent)
        !previewOn -> stringResource(R.string.hint_tap_gate)
        else -> verdictMessage(state.verdict)
    }
    val tint = when {
        warning -> FortuneGold
        !previewOn -> TextMuted
        else -> verdictTint(state.verdict)
    }
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = tint,
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun verdictMessage(verdict: GateVerdict): String = when (verdict) {
    is GateVerdict.Idle -> stringResource(R.string.verdict_idle)
    is GateVerdict.Unreachable -> stringResource(R.string.verdict_too_far)
    is GateVerdict.AlreadyWalked -> stringResource(R.string.verdict_walked)
    is GateVerdict.Opens -> stringResource(
        R.string.verdict_opens_format,
        stringResource(stampNameRes(verdict.stamp))
    )

    is GateVerdict.CompletesTarget -> stringResource(R.string.verdict_matches_target)
    is GateVerdict.NeedsStamp -> stringResource(
        R.string.verdict_needs_format,
        stringResource(stampNameRes(verdict.stamp))
    )

    is GateVerdict.ForbidsStamp -> stringResource(
        R.string.verdict_forbids_format,
        stringResource(stampNameRes(verdict.stamp))
    )

    is GateVerdict.NeedsTwice -> stringResource(
        R.string.verdict_pair_format,
        stringResource(stampNameRes(verdict.stamp))
    )
}

private fun verdictTint(verdict: GateVerdict): Color = when (verdict) {
    is GateVerdict.Opens -> JadeOpen
    is GateVerdict.CompletesTarget -> FortuneGold
    is GateVerdict.NeedsStamp -> DangerHeld
    is GateVerdict.ForbidsStamp -> DangerHeld
    is GateVerdict.NeedsTwice -> DangerHeld
    is GateVerdict.Unreachable -> TextMuted
    is GateVerdict.AlreadyWalked -> TextMuted
    is GateVerdict.Idle -> TextMuted
}
