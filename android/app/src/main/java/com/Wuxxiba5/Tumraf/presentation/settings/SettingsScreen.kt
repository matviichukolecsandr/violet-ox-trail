package com.Wuxxiba5.Tumraf.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.theme.DuskMid
import com.Wuxxiba5.Tumraf.core.theme.Hairline
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.core.theme.SurfaceThree
import com.Wuxxiba5.Tumraf.core.theme.SurfaceTwo
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.TextSecondary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.theme.VioletPrimary
import com.Wuxxiba5.Tumraf.core.ui.GlassPanel
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop

@Composable
fun SettingsRoute(onMenu: () -> Unit) {
    val settingsViewModel: SettingsViewModel = viewModel(factory = AppViewModelFactory())
    val state by settingsViewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        onTogglePreview = settingsViewModel::onTogglePreview,
        onSelectTrailLength = settingsViewModel::onSelectTrailLength,
        onToggleHighContrast = settingsViewModel::onToggleHighContrast,
        onMenu = onMenu
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onTogglePreview: (Boolean) -> Unit,
    onSelectTrailLength: (Int) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onMenu: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        TrailBackdrop(
            veil = listOf(
                InkDeep.copy(alpha = 0.90f),
                DuskMid.copy(alpha = 0.84f),
                InkDeep.copy(alpha = 0.94f)
            )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))

            val previewDetail = if (state.gatePreview) {
                stringResource(R.string.setting_preview_on)
            } else {
                stringResource(R.string.setting_preview_off)
            }
            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { stateDescription = previewDetail },
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.setting_gate_preview),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = previewDetail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = state.gatePreview,
                        onCheckedChange = onTogglePreview,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkDeep,
                            checkedTrackColor = VioletPrimary,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SurfaceThree,
                            uncheckedBorderColor = Hairline
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.setting_trail_length),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.setting_trail_length_detail),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LengthChip(
                        label = stringResource(R.string.length_short),
                        active = state.moveBudget == GameConfig.BUDGET_SHORT,
                        onClick = { onSelectTrailLength(GameConfig.BUDGET_SHORT) },
                        modifier = Modifier.weight(1f)
                    )
                    LengthChip(
                        label = stringResource(R.string.length_standard),
                        active = state.moveBudget == GameConfig.BUDGET_STANDARD,
                        onClick = { onSelectTrailLength(GameConfig.BUDGET_STANDARD) },
                        modifier = Modifier.weight(1f)
                    )
                    LengthChip(
                        label = stringResource(R.string.length_long),
                        active = state.moveBudget == GameConfig.BUDGET_LONG,
                        onClick = { onSelectTrailLength(GameConfig.BUDGET_LONG) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            val contrastDetail = if (state.highContrast) {
                stringResource(R.string.setting_contrast_on)
            } else {
                stringResource(R.string.setting_contrast_off)
            }
            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { stateDescription = contrastDetail },
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.setting_high_contrast),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contrastDetail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    Switch(
                        checked = state.highContrast,
                        onCheckedChange = onToggleHighContrast,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = InkDeep,
                            checkedTrackColor = VioletPrimary,
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = SurfaceThree,
                            uncheckedBorderColor = Hairline
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LengthChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (active) SurfaceThree else SurfaceTwo.copy(alpha = 0.7f))
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) VioletPrimary else Hairline,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) VioletLight else TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
