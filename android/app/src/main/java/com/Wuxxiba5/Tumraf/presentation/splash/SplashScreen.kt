package com.Wuxxiba5.Tumraf.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.theme.DuskBottom
import com.Wuxxiba5.Tumraf.core.theme.DuskMid
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.core.theme.SurfaceThree
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory())
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()

    SplashScreen()

    LaunchedEffect(finished) {
        if (finished) onFinished()
    }
}

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash")
    val ringOne by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_one"
    )
    val ringTwo by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_two"
    )
    val ringThree by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 34000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_three"
    )
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        TrailBackdrop(
            veil = listOf(
                InkDeep.copy(alpha = 0.90f),
                DuskMid.copy(alpha = 0.95f),
                DuskBottom.copy(alpha = 0.98f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(248.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val base = size.minDimension / 2f
                    drawCircle(
                        color = VioletPrimary.copy(alpha = 0.28f),
                        radius = base * 0.56f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = VioletPrimary.copy(alpha = 0.18f),
                        radius = base * 0.78f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawCircle(
                        color = VioletPrimary.copy(alpha = 0.10f),
                        radius = base * 0.98f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = ringOne }
                ) {
                    val base = size.minDimension / 2f
                    drawArc(
                        color = VioletLight.copy(alpha = 0.55f),
                        startAngle = 0f,
                        sweepAngle = 46f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx()),
                        topLeft = androidx.compose.ui.geometry.Offset(
                            size.width / 2f - base * 0.56f,
                            size.height / 2f - base * 0.56f
                        ),
                        size = androidx.compose.ui.geometry.Size(base * 1.12f, base * 1.12f)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = ringTwo }
                ) {
                    val base = size.minDimension / 2f
                    drawArc(
                        color = VioletPrimary.copy(alpha = 0.45f),
                        startAngle = 120f,
                        sweepAngle = 32f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx()),
                        topLeft = androidx.compose.ui.geometry.Offset(
                            size.width / 2f - base * 0.78f,
                            size.height / 2f - base * 0.78f
                        ),
                        size = androidx.compose.ui.geometry.Size(base * 1.56f, base * 1.56f)
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = ringThree }
                ) {
                    val base = size.minDimension / 2f
                    drawArc(
                        color = VioletLight.copy(alpha = 0.30f),
                        startAngle = 240f,
                        sweepAngle = 24f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx()),
                        topLeft = androidx.compose.ui.geometry.Offset(
                            size.width / 2f - base * 0.98f,
                            size.height / 2f - base * 0.98f
                        ),
                        size = androidx.compose.ui.geometry.Size(base * 1.96f, base * 1.96f)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    VioletPrimary.copy(alpha = 0.22f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    modifier = Modifier
                        .size(148.dp)
                        .graphicsLayer {
                            scaleX = breathe
                            scaleY = breathe
                        },
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = stringResource(R.string.title_line_one),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.title_line_two),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = VioletLight.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = VioletLight,
                trackColor = SurfaceThree
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
