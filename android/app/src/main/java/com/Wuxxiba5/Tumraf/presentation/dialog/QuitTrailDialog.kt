package com.Wuxxiba5.Tumraf.presentation.dialog

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.Wuxxiba5.Tumraf.R

@Composable
fun QuitTrailDialog(
    onStay: () -> Unit,
    onMenu: () -> Unit
) {
    TrailDialogShell(
        title = stringResource(R.string.leave_the_trail),
        body = stringResource(R.string.leave_the_trail_body),
        stayLabel = stringResource(R.string.stay),
        leaveLabel = stringResource(R.string.menu),
        onStay = onStay,
        onLeave = onMenu
    )
}
