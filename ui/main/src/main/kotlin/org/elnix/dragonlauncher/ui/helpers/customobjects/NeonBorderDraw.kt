package org.elnix.dragonlauncher.ui.helpers.customobjects

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.elnix.dragonlauncher.base.DragonCache

/**
 * Cached blur paints, keyed by `(color, radius)`.
 * The same idea as the `PaintCache` in [GlowOverlay], but module-wide so the neon border can share the cache.
 *
 * The cache is sized for ~360 RGB-cycle hues * a handful of radii, which covers a full
 * animated rainbow without ever evicting a border paint mid-animation.
 */
internal object NeonBorderPaintCache : DragonCache<Pair<Color, Float>, Paint>(1500)

/**
 * Returns a cached [Paint] that draws [glowColor] as a stroke with a [BlurMaskFilter] halo of
 * [glowRadius] px.
 *
 * Zero allocations per frame once the paint is cached: the neon border reuses the same [Paint]
 * instance for every frame of an animation.
 *
 * @param glowColor the halo color
 * @param glowRadius the halo radius in pixels
 */
internal fun glowPaint(
	glowColor: Color,
	glowRadius: Float
): Paint =
	NeonBorderPaintCache.getOrCompute(glowColor to glowRadius) {
		Paint().apply {
			color = glowColor.toArgb()
			style = Paint.Style.STROKE
			strokeWidth = glowRadius
			maskFilter = BlurMaskFilter(glowRadius, BlurMaskFilter.Blur.NORMAL)
			isAntiAlias = true
		}
	}
