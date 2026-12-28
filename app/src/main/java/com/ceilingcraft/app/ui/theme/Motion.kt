package com.ceilingcraft.app.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Shared animation timing constants and accessibility helper.
 * Respects the system "Remove animations" setting (ANIMATOR_DURATION_SCALE == 0f).
 */
object CeilingCraftMotion {
    const val SplashDurationMs = 1400
    const val ScreenTransitionMs = 300
    const val ShortFadeMs = 180
}

@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) { context.isAnimatorScaleEnabled() }
}

private fun Context.isAnimatorScaleEnabled(): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale > 0f
    } catch (_: Exception) {
        true
    }
}
