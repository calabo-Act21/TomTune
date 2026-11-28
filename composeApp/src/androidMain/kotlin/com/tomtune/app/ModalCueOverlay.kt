package com.tomtune.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tomtune.app.resources.*
import org.jetbrains.compose.resources.stringResource

internal data class ModalCue(val block: String, val ordinal: Int, val serial: Long, val total: Int = 10)

/** Render-frame timestamp on the device clock, not an optical proof of screen presentation. */
@Composable
internal fun ModalCueOverlay(cue: ModalCue?, presented: (ModalCue, Long) -> Unit) {
    if (cue == null) return
    var visible by remember(cue.serial) { mutableStateOf(true) }
    LaunchedEffect(cue.serial) {
        withFrameNanos { presented(cue, it) }
        if (cue.ordinal > 0) { kotlinx.coroutines.delay(600); visible = false }
    }
    if (visible) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .8f)), contentAlignment = Alignment.Center) {
        Text(if (cue.ordinal == 0) stringResource(Res.string.modal_silence) else stringResource(Res.string.modal_top, cue.ordinal, cue.total),
            color = Color.White, style = MaterialTheme.typography.displayLarge, modifier = Modifier.padding(24.dp))
    }
}
