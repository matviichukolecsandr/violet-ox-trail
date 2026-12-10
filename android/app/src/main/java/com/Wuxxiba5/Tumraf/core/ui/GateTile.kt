package com.Wuxxiba5.Tumraf.core.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.theme.DangerHeld
import com.Wuxxiba5.Tumraf.core.theme.FortuneGold
import com.Wuxxiba5.Tumraf.core.theme.Hairline
import com.Wuxxiba5.Tumraf.core.theme.JadeOpen
import com.Wuxxiba5.Tumraf.core.theme.SurfaceSunken
import com.Wuxxiba5.Tumraf.core.theme.SurfaceThree
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TileDim
import com.Wuxxiba5.Tumraf.core.theme.TileOpen
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.domain.model.Gate
import com.Wuxxiba5.Tumraf.domain.model.GateLock

enum class GateVisual {
    OPEN,
    HELD,
    UNREACHABLE,
    WALKED
}

@Composable
fun GateTile(
    gate: Gate,
    visual: GateVisual,
    tileSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    shaking: Boolean = false,
    flashing: Boolean = false,
    highContrast: Boolean = false
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = when (visual) {
        GateVisual.OPEN -> JadeOpen.copy(alpha = 0.75f)
        GateVisual.HELD -> DangerHeld.copy(alpha = 0.5f)
        GateVisual.UNREACHABLE -> Hairline
        GateVisual.WALKED -> VioletPrimary.copy(alpha = 0.35f)
    }
    val fillColor = when (visual) {
        GateVisual.OPEN -> TileOpen
        GateVisual.HELD -> SurfaceSunken
        GateVisual.UNREACHABLE -> TileDim
        GateVisual.WALKED -> SurfaceThree
    }
    val stampAlpha = when (visual) {
        GateVisual.OPEN -> 1f
        GateVisual.HELD -> 0.42f
        GateVisual.UNREACHABLE -> 0.22f
        GateVisual.WALKED -> 0.5f
    }
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shaking) {
        if (shaking) {
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0f at 0
                    -6f at 60
                    6f at 130
                    -6f at 200
                    5f at 270
                    -3f at 340
                    0f at 420
                }
            )
        }
    }
    val flashScale by animateFloatAsState(
        targetValue = if (flashing) 1.22f else 1f,
        animationSpec = tween(durationMillis = 160)
    )
    val selectScale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium)
    )
    val stateLabel = when (visual) {
        GateVisual.OPEN -> stringResource(R.string.state_gate_open)
        GateVisual.HELD -> stringResource(R.string.state_gate_held)
        GateVisual.UNREACHABLE -> stringResource(R.string.state_gate_far)
        GateVisual.WALKED -> stringResource(R.string.state_gate_walked)
    }
    Box(
        modifier = modifier
            .size(tileSize)
            .graphicsLayer {
                translationX = shakeOffset.value * density
                scaleX = selectScale
                scaleY = selectScale
            }
            .clip(shape)
            .background(fillColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) VioletLight else borderColor,
                shape = shape
            )
            .clickable(onClick = onClick)
            .semantics { stateDescription = stateLabel },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.graphicsLayer {
                scaleX = flashScale
                scaleY = flashScale
            }
        ) {
            StampChip(
                stamp = gate.stamp,
                size = tileSize * 0.52f,
                contentAlpha = stampAlpha,
                highContrast = highContrast
            )
        }
        if (visual == GateVisual.OPEN) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(JadeOpen)
            )
        }
        if (visual == GateVisual.HELD) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = size.minDimension * 0.12f
                drawLine(
                    color = DangerHeld,
                    start = Offset(size.width * 0.52f, size.height - inset),
                    end = Offset(size.width - inset, size.height * 0.52f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        if (visual == GateVisual.WALKED) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(VioletLight)
            )
        }
        if (gate.hasLantern) {
            val pulse = rememberInfiniteTransition()
            val glow by pulse.animateFloat(
                initialValue = 0.6f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .border(2.dp, FortuneGold.copy(alpha = glow), CircleShape)
            )
        }
        LockBadge(
            lock = gate.lock,
            tileSize = tileSize,
            highContrast = highContrast,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
        )
    }
}

@Composable
private fun LockBadge(
    lock: GateLock,
    tileSize: Dp,
    highContrast: Boolean,
    modifier: Modifier = Modifier
) {
    if (lock is GateLock.Open) return
    val code = when (lock) {
        is GateLock.Requires -> stringResource(R.string.lock_code_requires)
        is GateLock.Forbids -> stringResource(R.string.lock_code_forbids)
        is GateLock.Twice -> stringResource(R.string.lock_code_twice)
        is GateLock.Open -> stringResource(R.string.lock_code_requires)
    }
    val stamp = when (lock) {
        is GateLock.Requires -> lock.stamp
        is GateLock.Forbids -> lock.stamp
        is GateLock.Twice -> lock.stamp
        is GateLock.Open -> null
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            color = TextMuted
        )
        Spacer(modifier = Modifier.width(3.dp))
        if (stamp != null) {
            StampChip(
                stamp = stamp,
                size = tileSize * 0.24f,
                contentAlpha = 0.8f,
                highContrast = false
            )
        }
    }
}
