package com.Wuxxiba5.Tumraf.presentation.rules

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Wuxxiba5.Tumraf.R
import com.Wuxxiba5.Tumraf.core.config.GameConfig
import com.Wuxxiba5.Tumraf.core.di.AppViewModelFactory
import com.Wuxxiba5.Tumraf.core.theme.DuskMid
import com.Wuxxiba5.Tumraf.core.theme.InkDeep
import com.Wuxxiba5.Tumraf.core.theme.TextMuted
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.TextSecondary
import com.Wuxxiba5.Tumraf.core.theme.VioletLight
import com.Wuxxiba5.Tumraf.core.ui.GlassPanel
import com.Wuxxiba5.Tumraf.core.ui.HoofCharges
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton
import com.Wuxxiba5.Tumraf.core.ui.StampChip
import com.Wuxxiba5.Tumraf.core.ui.StampTrack
import com.Wuxxiba5.Tumraf.core.ui.TrailBackdrop
import com.Wuxxiba5.Tumraf.data.sample.SampleData
import com.Wuxxiba5.Tumraf.domain.model.GameSettings
import com.Wuxxiba5.Tumraf.domain.model.GateLock

@Composable
fun RulesRoute(onMenu: () -> Unit) {
    val rulesViewModel: RulesViewModel = viewModel(factory = AppViewModelFactory())
    val settings by rulesViewModel.state.collectAsStateWithLifecycle()

    RulesScreen(settings = settings, onMenu = onMenu)
}

@Composable
fun RulesScreen(
    settings: GameSettings,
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
                text = stringResource(R.string.rules_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                RuleTitle(text = stringResource(R.string.rule_hoofprint_title))
                Spacer(modifier = Modifier.height(8.dp))
                StampTrack(
                    stamps = SampleData.ruleHoofprint,
                    window = GameConfig.TOKEN_WINDOW,
                    slotSize = 34.dp,
                    highContrast = settings.highContrast,
                    gap = 7.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                RuleBody(text = stringResource(R.string.rule_hoofprint_body))
            }
            Spacer(modifier = Modifier.height(10.dp))

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                RuleTitle(text = stringResource(R.string.rule_gates_title))
                Spacer(modifier = Modifier.height(8.dp))
                SampleData.ruleGates.forEach { gate ->
                    val line = when (gate.lock) {
                        is GateLock.Open -> stringResource(R.string.lock_open)
                        is GateLock.Requires -> stringResource(R.string.lock_requires)
                        is GateLock.Forbids -> stringResource(R.string.lock_forbids)
                        is GateLock.Twice -> stringResource(R.string.lock_twice)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StampChip(
                            stamp = gate.stamp,
                            size = 26.dp,
                            highContrast = settings.highContrast
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                RuleTitle(text = stringResource(R.string.rule_target_title))
                Spacer(modifier = Modifier.height(8.dp))
                StampTrack(
                    stamps = SampleData.ruleTarget,
                    window = GameConfig.TOKEN_WINDOW,
                    slotSize = 30.dp,
                    highContrast = settings.highContrast,
                    gap = 7.dp
                )
                Spacer(modifier = Modifier.height(8.dp))
                RuleBody(text = stringResource(R.string.rule_target_body))
            }
            Spacer(modifier = Modifier.height(10.dp))

            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(14.dp)
            ) {
                RuleTitle(text = stringResource(R.string.rule_charges_title))
                Spacer(modifier = Modifier.height(8.dp))
                HoofCharges(left = 2, total = GameConfig.MAX_CHARGES)
                Spacer(modifier = Modifier.height(8.dp))
                RuleBody(text = stringResource(R.string.rule_charges_body))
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
private fun RuleTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = VioletLight
    )
}

@Composable
private fun RuleBody(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextMuted
    )
}
