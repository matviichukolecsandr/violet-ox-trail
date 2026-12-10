package com.Wuxxiba5.Tumraf.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.Wuxxiba5.Tumraf.core.theme.SurfaceTwo
import com.Wuxxiba5.Tumraf.core.theme.TextPrimary
import com.Wuxxiba5.Tumraf.core.theme.TextSecondary
import com.Wuxxiba5.Tumraf.core.ui.PrimaryButton
import com.Wuxxiba5.Tumraf.core.ui.SecondaryButton

@Composable
fun TrailDialogShell(
    title: String,
    body: String,
    stayLabel: String,
    leaveLabel: String,
    onStay: () -> Unit,
    onLeave: () -> Unit
) {
    Dialog(onDismissRequest = onStay) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = SurfaceTwo,
            tonalElevation = 0.dp,
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryButton(
                        text = stayLabel,
                        onClick = onStay,
                        modifier = Modifier.weight(1f),
                        height = 48.dp
                    )
                    SecondaryButton(
                        text = leaveLabel,
                        onClick = onLeave,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
