package com.music.bitchord

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.ui.components.LocalLiquidGlassEnabled
import com.music.bitchord.ui.components.isGlassSupported
import com.music.bitchord.ui.components.liquidGlass
import com.music.bitchord.ui.components.topBarHeight
import kotlinx.coroutines.delay

@Composable
internal fun FreedomLaunch(show: Boolean, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(show) }
    var ready by remember { mutableStateOf(!show) }
    LaunchedEffect(Unit) {
        if (!AppSettings.onboardingComplete.value) AppSettings.setOnboardingComplete()
        if (show) {
            withFrameNanos { }
            ready = true
            delay(850)
            visible = false
        }
    }
    Box(Modifier.fillMaxSize()) {
        if (ready) content()
        if (visible) {
            Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) {
                awaitEachGesture {
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                    } while (event.changes.any { it.pressed })
                }
            }, contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.freedom_launcher), null,
                    Modifier.size(104.dp).clip(RoundedCornerShape(26.dp)))
                Text(stringResource(R.string.app_name), modifier = Modifier.offset(y = 87.dp),
                    color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1)
            }
        }
    }
}

@Composable
internal fun FreedomHomeBar() {
    val glass = LocalLiquidGlassEnabled.current && isGlassSupported()
    val shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
    val tint = MaterialTheme.colorScheme.surface
    Box(Modifier.fillMaxWidth().height(topBarHeight()).then(
        if (glass) Modifier.liquidGlass(shape, surfaceTint = tint.copy(alpha = 0.52f))
        else Modifier.background(tint, shape)
    ), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 60.dp),
            contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold,
                fontSize = 21.sp, letterSpacing = (-0.45).sp, color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
