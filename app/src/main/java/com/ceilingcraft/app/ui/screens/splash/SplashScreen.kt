package com.ceilingcraft.app.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ceilingcraft.app.R
import com.ceilingcraft.app.ui.theme.CeilingCraftMotion
import com.ceilingcraft.app.ui.theme.rememberAnimationsEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated splash screen showing architectural drywall ceiling layers assembling into place.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val layer1 = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val layer2 = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val layer3 = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val titleAlpha = remember { Animatable(if (animationsEnabled) 0f else 1f) }

    LaunchedEffect(Unit) {
        if (animationsEnabled) {
            launch {
                layer1.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
            }
            launch {
                delay(180)
                layer2.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
            }
            launch {
                delay(340)
                layer3.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
            }
            launch {
                delay(480)
                titleAlpha.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
            }
            delay(CeilingCraftMotion.SplashDurationMs.toLong())
        } else {
            delay(350)
        }
        onFinished()
    }

    val logoDesc = stringResource(R.string.splash_logo_desc)
    val slabColor = MaterialTheme.colorScheme.onBackground
    val amberCoveColor = MaterialTheme.colorScheme.primary
    val innerLayerColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .size(132.dp)
                .semantics { contentDescription = logoDesc }
        ) {
            val w = size.width
            val h = size.height
            val layerHeight = h * 0.14f
            val corner = CornerRadius(8.dp.toPx(), 8.dp.toPx())

            // Top outer ceiling slab
            val p1 = layer1.value
            drawRoundRect(
                color = slabColor.copy(alpha = p1),
                topLeft = Offset(w * 0.08f, h * 0.22f - (1f - p1) * 28.dp.toPx()),
                size = Size(w * 0.84f, layerHeight),
                cornerRadius = corner
            )

            // Middle LED cove tray accent
            val p2 = layer2.value
            drawRoundRect(
                color = amberCoveColor.copy(alpha = p2),
                topLeft = Offset(w * 0.16f, h * 0.43f - (1f - p2) * 22.dp.toPx()),
                size = Size(w * 0.68f, layerHeight),
                cornerRadius = corner
            )

            // Inner stepped gypsum layer
            val p3 = layer3.value
            drawRoundRect(
                color = innerLayerColor.copy(alpha = p3),
                topLeft = Offset(w * 0.26f, h * 0.64f - (1f - p3) * 16.dp.toPx()),
                size = Size(w * 0.48f, layerHeight),
                cornerRadius = corner
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer { alpha = titleAlpha.value }
        )
    }
}
