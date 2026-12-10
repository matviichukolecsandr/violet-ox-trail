package com.Wuxxiba5.Tumraf.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.theme.BellVermilion
import com.Wuxxiba5.Tumraf.core.theme.FortuneGold
import com.Wuxxiba5.Tumraf.core.theme.Hairline
import com.Wuxxiba5.Tumraf.core.theme.JadeOpen
import com.Wuxxiba5.Tumraf.core.theme.SurfaceTwo
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.domain.model.Stamp

fun stampDrawable(stamp: Stamp): Int = when (stamp) {
    Stamp.SUN -> R.drawable.sprite_2
    Stamp.MOON -> R.drawable.sprite_3
    Stamp.LEAF -> R.drawable.sprite_4
    Stamp.BELL -> R.drawable.sprite_5
}

fun stampAccent(stamp: Stamp): Color = when (stamp) {
    Stamp.SUN -> FortuneGold
    Stamp.MOON -> VioletLight
    Stamp.LEAF -> JadeOpen
    Stamp.BELL -> BellVermilion
}

fun stampNameRes(stamp: Stamp): Int = when (stamp) {
    Stamp.SUN -> R.string.stamp_sun
    Stamp.MOON -> R.string.stamp_moon
    Stamp.LEAF -> R.string.stamp_leaf
    Stamp.BELL -> R.string.stamp_bell
}

fun stampTagRes(stamp: Stamp): Int = when (stamp) {
    Stamp.SUN -> R.string.stamp_tag_sun
    Stamp.MOON -> R.string.stamp_tag_moon
    Stamp.LEAF -> R.string.stamp_tag_leaf
    Stamp.BELL -> R.string.stamp_tag_bell
}

@Composable
fun StampChip(
    stamp: Stamp?,
    size: Dp,
    modifier: Modifier = Modifier,
    contentAlpha: Float = 1f,
    highContrast: Boolean = false,
    ghostRing: Boolean = false
) {
    val shape = RoundedCornerShape(size / 4)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(SurfaceTwo.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        if (stamp == null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = Hairline,
                    cornerRadius = CornerRadius(size.toPx() / 4f, size.toPx() / 4f),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f))
                    )
                )
            }
        } else {
            Image(
                painter = painterResource(stampDrawable(stamp)),
                contentDescription = stringResource(
                    R.string.cd_stamp_format,
                    stringResource(stampNameRes(stamp))
                ),
                modifier = Modifier
                    .size(size * 0.68f)
                    .alpha(contentAlpha),
                contentScale = ContentScale.Fit
            )
            if (highContrast) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(2.dp, TextPrimary.copy(alpha = 0.8f), shape)
                )
                Text(
                    text = stringResource(stampTagRes(stamp)),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = TextPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 1.dp)
                )
            }
        }
        if (ghostRing) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = VioletLight,
                    cornerRadius = CornerRadius(size.toPx() / 4f, size.toPx() / 4f),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f))
                    )
                )
            }
        }
    }
}

@Composable
fun StampTrack(
    stamps: List<Stamp>,
    window: Int,
    slotSize: Dp,
    modifier: Modifier = Modifier,
    incoming: Stamp? = null,
    highContrast: Boolean = false,
    gap: Dp = 8.dp
) {
    val shown = if (incoming == null) stamps.takeLast(window) else (stamps + incoming).takeLast(window)
    val padded: List<Stamp?> = List(window - shown.size) { null } + shown
    val outgoing = if (incoming != null && stamps.size >= window) stamps[stamps.size - window] else null
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (outgoing != null) {
            StampChip(
                stamp = outgoing,
                size = slotSize * 0.72f,
                contentAlpha = 0.25f,
                highContrast = highContrast
            )
        }
        padded.forEachIndexed { index, stamp ->
            val isGhost = incoming != null && index == padded.lastIndex
            StampChip(
                stamp = stamp,
                size = slotSize,
                contentAlpha = if (isGhost) 0.55f else 1f,
                highContrast = highContrast,
                ghostRing = isGhost
            )
        }
    }
}
