package com.Wuxxiba5.Tumraf.presentation.menu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.theme.FortuneGold
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.core.theme.JadeOpen
import com.Wuxxiba5.Tumraf.core.theme.SurfaceOne
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.core.ui.PrimaryButton
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton
import com.Wuxxiba5.Tumraf.core.ui.StatCard
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop
import com.Wuxxiba5.Tumraf.core.ui.formatCount

@Composable
fun MenuRoute(
    onPlay: (Int) -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuScreen(
        state = state,
        onPlay = { onPlay(state.nextTrailIndex) },
        onRules = onRules,
        onSettings = onSettings
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menu")
    val drift by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ox_drift"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TrailBackdrop(
            veil = listOf(
                InkDeep.copy(alpha = 0.55f),
                InkDeep.copy(alpha = 0.40f),
                InkDeep.copy(alpha = 0.95f)
            ),
            alignment = Alignment.TopCenter
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(260.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    VioletPrimary.copy(alpha = 0.16f),
                                    InkDeep.copy(alpha = 0f)
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = 18.dp, y = drift.dp)
                        .padding(bottom = 12.dp)
                        .width(196.dp),
                    contentScale = ContentScale.Fit
                )
            }
            MenuSheet(
                state = state,
                onPlay = onPlay,
                onRules = onRules,
                onSettings = onSettings
            )
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onSettings: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, shape, ambientColor = VioletPrimary, spotColor = VioletPrimary),
        shape = shape,
        color = SurfaceOne.copy(alpha = 0.95f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(TextMuted.copy(alpha = 0.5f))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.menu_title),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.menu_tagline),
                style = MaterialTheme.typography.labelSmall,
                color = VioletLight.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            MenuStats(state = state)
            Spacer(modifier = Modifier.height(20.dp))
            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = onPlay,
                modifier = Modifier.fillMaxWidth(),
                height = 60.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.rules),
                    onClick = onRules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.settings),
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MenuStats(state: MenuUiState) {
    val visible = listOf(
        state.bestFortune > 0,
        state.trailsWalked > 0,
        state.bestStreak > 0
    ).count { it }
    if (visible < 2) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, VioletLight.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.empty_no_trail),
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
        return
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.bestFortune > 0) {
            StatCard(
                label = stringResource(R.string.best_fortune),
                value = formatCount(state.bestFortune),
                accent = FortuneGold,
                modifier = Modifier.weight(1f)
            )
        }
        if (state.trailsWalked > 0) {
            StatCard(
                label = stringResource(R.string.trails_walked),
                value = formatCount(state.trailsWalked),
                accent = VioletLight,
                modifier = Modifier.weight(1f)
            )
        }
        if (state.bestStreak > 0) {
            StatCard(
                label = stringResource(R.string.best_streak),
                value = formatCount(state.bestStreak),
                accent = JadeOpen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
