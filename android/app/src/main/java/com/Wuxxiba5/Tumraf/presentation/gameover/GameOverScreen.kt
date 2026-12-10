package com.Wuxxiba5.Tumraf.presentation.gameover

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
import com.Wuxxiba5.Tumraf.core.theme.SurfaceTwo
import com.Wuxxiba5.Tumraf.core.theme.TextDisabled
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TextSecondary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.core.ui.PrimaryButton
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton
import com.Wuxxiba5.Tumraf.core.ui.StampTrack
import com.Wuxxiba5.Tumraf.core.ui.StatCard
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop
import com.Wuxxiba5.Tumraf.core.ui.formatCount
import com.Wuxxiba5.Tumraf.domain.model.TrailEnding
import com.Wuxxiba5.Tumraf.domain.model.TrailOutcome

@Composable
fun GameOverRoute(
    outcome: TrailOutcome,
    onPlayAgain: (Int) -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(
        key = "result_" + outcome.trailIndex + "_" + outcome.seed,
        factory = AppViewModelFactory(outcome = outcome)
    )
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    GameOverScreen(
        state = state,
        onPlayAgain = { onPlayAgain(outcome.trailIndex + 1) },
        onMenu = onMenu
    )
}

@Composable
fun GameOverScreen(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val outcome = state.outcome
    val accent = when (outcome.ending) {
        TrailEnding.WIN -> FortuneGold
        else -> DangerHeld
    }
    val headline = when (outcome.ending) {
        TrailEnding.WIN -> stringResource(R.string.result_win)
        TrailEnding.OUT_OF_CHARGES -> stringResource(R.string.result_out_of_charges)
        TrailEnding.OUT_OF_MOVES -> stringResource(R.string.result_out_of_moves)
        TrailEnding.OUT_OF_ROUTE -> stringResource(R.string.result_out_of_route)
    }
    val detail = when (outcome.ending) {
        TrailEnding.WIN -> stringResource(R.string.result_win_detail)
        TrailEnding.OUT_OF_CHARGES -> stringResource(R.string.result_charges_detail)
        TrailEnding.OUT_OF_MOVES -> stringResource(R.string.result_moves_detail)
        TrailEnding.OUT_OF_ROUTE -> stringResource(R.string.result_route_detail)
    }
    val appear by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TrailBackdrop(
            veil = listOf(
                InkDeep.copy(alpha = 0.92f),
                DuskMid.copy(alpha = 0.88f),
                InkDeep.copy(alpha = 0.96f)
            )
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardWidth = minOf(maxWidth, 340.dp)
            val shape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .width(cardWidth)
                    .graphicsLayer {
                        scaleX = 0.9f + 0.1f * appear
                        scaleY = 0.9f + 0.1f * appear
                        alpha = appear
                    }
                    .shadow(26.dp, shape, ambientColor = VioletPrimary, spotColor = VioletPrimary)
                    .clip(shape)
                    .background(SurfaceTwo.copy(alpha = 0.96f))
                    .border(1.dp, accent.copy(alpha = 0.45f), shape)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutcomeArc(color = accent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutcomeArc(color = accent)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.last_three_stamps),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(7.dp))
                StampTrack(
                    stamps = outcome.finalToken,
                    window = GameConfig.TOKEN_WINDOW,
                    slotSize = 40.dp,
                    highContrast = state.highContrast
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.target_pattern),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                StampTrack(
                    stamps = outcome.target,
                    window = GameConfig.TOKEN_WINDOW,
                    slotSize = 26.dp,
                    highContrast = state.highContrast,
                    gap = 6.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (outcome.matched) {
                        stringResource(R.string.matched)
                    } else {
                        stringResource(R.string.not_matched)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (outcome.matched) JadeOpen else TextMuted
                )

                Spacer(modifier = Modifier.height(18.dp))
                ResultStats(outcome = outcome)

                if (outcome.newBest) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(FortuneGold.copy(alpha = 0.18f))
                            .border(1.dp, FortuneGold, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.new_best_fortune),
                            style = MaterialTheme.typography.labelSmall,
                            color = FortuneGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.trail_seed_format, outcome.seed),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextDisabled
                )

                Spacer(modifier = Modifier.height(18.dp))
                PrimaryButton(
                    text = stringResource(R.string.walk_again),
                    onClick = onPlayAgain,
                    modifier = Modifier.fillMaxWidth(),
                    height = 56.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ResultStats(outcome: TrailOutcome) {
    val showFortune = outcome.fortune > 0
    val showMoves = outcome.movesUsed > 0
    val showStreak = outcome.bestStreak > 0
    val visible = listOf(showFortune, showMoves, showStreak).count { it }
    if (visible < 2) {
        Text(
            text = stringResource(R.string.empty_no_fortune),
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showFortune) {
            StatCard(
                label = stringResource(R.string.fortune),
                value = formatCount(outcome.fortune),
                accent = FortuneGold,
                modifier = Modifier.weight(1f)
            )
        }
        if (showMoves) {
            StatCard(
                label = stringResource(R.string.moves_used),
                value = formatCount(outcome.movesUsed),
                accent = VioletLight,
                modifier = Modifier.weight(1f)
            )
        }
        if (showStreak) {
            StatCard(
                label = stringResource(R.string.best_streak),
                value = formatCount(outcome.bestStreak),
                accent = JadeOpen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OutcomeArc(color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        drawArc(
            color = color.copy(alpha = 0.7f),
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}
