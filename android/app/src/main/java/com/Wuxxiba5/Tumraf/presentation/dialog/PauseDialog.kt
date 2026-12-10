package com.Wuxxiba5.Tumraf.presentation.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.Wuxxiba5.Tumraf.R

@Composable
fun PauseDialog(
    movesUsed: Int,
    moveBudget: Int,
    fortune: String,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    TrailDialogShell(
        title = stringResource(R.string.trail_paused),
        body = stringResource(R.string.pause_body_format, movesUsed, moveBudget, fortune),
        stayLabel = stringResource(R.string.resume),
        leaveLabel = stringResource(R.string.menu),
        onStay = onResume,
        onLeave = onMenu
    )
}
