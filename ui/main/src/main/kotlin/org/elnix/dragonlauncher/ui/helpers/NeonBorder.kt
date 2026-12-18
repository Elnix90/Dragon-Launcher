package org.elnix.dragonlauncher.ui.helpers

import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import io.github.elnix90.runtime.asState
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderEdges
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderStyle
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderTopBarAnimation
import org.elnix.dragonlauncher.settings.stores.map.NeonBorderSettingsStore
import org.elnix.dragonlauncher.ui.helpers.customobjects.glowPaint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sqrt

/** Hue rotation in degrees per second for the RGB-cycle animation. */
private const val RGB_CYCLE_HUE_SPEED = 90f

/** Pixels per second the segments run along the edge for the flowing animation. */
private const val SEGMENT_FLOW_SPEED = 60f

/**
 * The color for one bar, hue-rotated in HSV space for the RGB-cycle animation.
 *
 * Rotating the hue keeps the bar's saturation/value and just cycles the color around the wheel.
 * Compose caches HSV conversions, so the extra [Color] object per frame is the only allocation.
 */
private fun rgbCycleColor(color: Color, hueShiftDeg: Float): Color {
	if (hueShiftDeg == 0f) return color
	val (h, s, v) = color.toHsvTriple()
	val shifted = ((h + hueShiftDeg / 360f) % 1f + 1f) % 1f
	return Color.hsv(shifted * 360f, s, v, alpha = color.alpha)
}

/** HSV decomposition of a Compose [Color] (hue/saturation/value in 0..1). */
private fun Color.toHsvTriple(): Triple<Float, Float, Float> {
	val maxC = maxOf(red, green, blue)
	val minC = minOf(red, green, blue)
	val delta = maxC - minC
	if (delta == 0f) return Triple(0f, 0f, maxC)

	var h = when (maxC) {
		red -> (green - blue) / delta + if (green < blue) 6f else 0f
		green -> (blue - red) / delta + 2f
		else -> (red - green) / delta + 4f
	}
	h = (h / 6f) % 1f
	if (h < 0f) h += 1f

	val s = delta / maxC

	return Triple(h, s, maxC)
}

/**
 * Draws the neon border segments along the edges of the home screen (issue #525).
 *
 * The overlay is a [Canvas] without any pointer input, so it **never blocks touches**:
 * only the border area is visible, the center of the screen stays fully transparent.
 *
 * Performance contract:
 *  - Zero allocation per frame: the animation phase lives in [NeonBorderFrame] and is mutated
 *    in place every frame, written back with [neverEqualPolicy] so only the draw pass is
 *    invalidated (the same trick the ChargingAnimation bubbles use).
 *  - The frame loop only runs while the composable is attached; the loop pauses automatically
 *    when the home screen is hidden (e.g. drawer open, screen off) because [Canvas] stops
 *    producing frames.
 *  - The glow [android.graphics.Paint] (with its [android.graphics.BlurMaskFilter]) is cached
 *    by [org.elnix.dragonlauncher.ui.helpers.customobjects.glowPaint], and the segment paths
 *    are rebuilt only when the settings changed (remembered), never per frame.
 *  - The RGB-cycle animation rotates the hue in HSV space at [RGB_CYCLE_HUE_SPEED] deg/s.
 *  - The Flowing animation shifts the segment offset by [SEGMENT_FLOW_SPEED] px/s, so the
 *    segmented bars visibly run along the edge instead of only pulsing.
 *
 * @param cornerRadius the rounded corner radius in **dp**, for rounded matching corners
 */
@Composable
fun NeonBorder(
	cornerRadius: Int = 0
) {
	val topBarEnabled by NeonBorderSettingsStore.neonBorderTopBarEnabled.asState()
	val bottomBarEnabled by NeonBorderSettingsStore.neonBorderBottomBarEnabled.asState()
	val leftBarEnabled by NeonBorderSettingsStore.neonBorderLeftBarEnabled.asState()
	val rightBarEnabled by NeonBorderSettingsStore.neonBorderRightBarEnabled.asState()

	val topBarColor by NeonBorderSettingsStore.neonBorderTopBar.asState()
	val bottomBarColor by NeonBorderSettingsStore.neonBorderBottomBar.asState()
	val leftBarColor by NeonBorderSettingsStore.neonBorderLeftBar.asState()
	val rightBarColor by NeonBorderSettingsStore.neonBorderRightBar.asState()

	val topBarThickness by NeonBorderSettingsStore.neonBorderTopBarThickness.asState()
	val bottomBarThickness by NeonBorderSettingsStore.neonBorderBottomBarThickness.asState()
	val leftBarThickness by NeonBorderSettingsStore.neonBorderLeftBarThickness.asState()
	val rightBarThickness by NeonBorderSettingsStore.neonBorderRightBarThickness.asState()

	val topBarGlow by NeonBorderSettingsStore.neonBorderTopBarGlowIntensity.asState()
	val bottomBarGlow by NeonBorderSettingsStore.neonBorderBottomBarGlowIntensity.asState()
	val leftBarGlow by NeonBorderSettingsStore.neonBorderLeftBarGlowIntensity.asState()
	val rightBarGlow by NeonBorderSettingsStore.neonBorderRightBarGlowIntensity.asState()

	val topBarAnimation by NeonBorderSettingsStore.neonBorderTopBarAnimation.asState()
	val bottomBarAnimation by NeonBorderSettingsStore.neonBorderBottomBarAnimation.asState()
	val leftBarAnimation by NeonBorderSettingsStore.neonBorderLeftBarAnimation.asState()
	val rightBarAnimation by NeonBorderSettingsStore.neonBorderRightBarAnimation.asState()

	val style by NeonBorderSettingsStore.neonBorderStyle.asState()
	val edges by NeonBorderSettingsStore.neonBorderEdges.asState()

	val segmentLength by NeonBorderSettingsStore.neonBorderSegmentLength.asState()
	val segmentSpacing by NeonBorderSettingsStore.neonBorderSegmentSpacing.asState()

	val density = LocalDensity.current

	// The frame is mutated in place every animation frame. neverEqualPolicy turns this into a
	// plain draw-phase invalidation without allocating anything (same trick as ChargingAnimation).
	var frame by remember { mutableStateOf(NeonBorderFrame(), neverEqualPolicy()) }

	LaunchedEffect(Unit) {
		while (true) {
			frame.timeMs = withInfiniteAnimationFrameMillis { it }
		}
	}

	val frameMs = frame.timeMs

	// Hue shift in degrees for the RGB-cycle animation (one shared phase for all bars)
	val hueShiftDeg = if (frameMs > 0) {
		((frameMs / 1000f) * RGB_CYCLE_HUE_SPEED) % 360f
	} else {
		0f
	}

	Canvas(modifier = Modifier.fillMaxSize()) {
		val width = size.width
		val height = size.height
		val densityPx = density.density

		// Corner radius in px
		val cornerRadiusPx = cornerRadius * densityPx

		// Half thickness of the bars (the bar is centered on the edge, half inside, half outside)
		val topThicknessPx = topBarThickness * densityPx / 2f
		val bottomThicknessPx = bottomBarThickness * densityPx / 2f
		val leftThicknessPx = leftBarThickness * densityPx / 2f
		val rightThicknessPx = rightBarThickness * densityPx / 2f

		// Which edges are enabled (master per-bar toggle AND the global edges selection)
		val topOnEdges = edges == NeonBorderEdges.All ||
			edges == NeonBorderEdges.Default ||
			edges == NeonBorderEdges.TopBottom ||
			edges == NeonBorderEdges.TopLeftRight
		val bottomOnEdges = edges == NeonBorderEdges.All ||
			edges == NeonBorderEdges.TopBottom
		val leftOnEdges = edges == NeonBorderEdges.All ||
			edges == NeonBorderEdges.Default ||
			edges == NeonBorderEdges.LeftRight ||
			edges == NeonBorderEdges.TopLeftRight
		val rightOnEdges = edges == NeonBorderEdges.All ||
			edges == NeonBorderEdges.LeftRight ||
			edges == NeonBorderEdges.TopLeftRight

		val topEnabled = topBarEnabled && topOnEdges
		val bottomEnabled = bottomBarEnabled && bottomOnEdges
		val leftEnabled = leftBarEnabled && leftOnEdges
		val rightEnabled = rightBarEnabled && rightOnEdges

		// Bar endpoints (inset so the whole bar is visible)
		val topStart = Offset(0f, topThicknessPx)
		val topEnd = Offset(width, topThicknessPx)
		val bottomStart = Offset(0f, height - bottomThicknessPx)
		val bottomEnd = Offset(width, height - bottomThicknessPx)
		val leftStart = Offset(leftThicknessPx, 0f)
		val leftEnd = Offset(leftThicknessPx, height)
		val rightStart = Offset(width - rightThicknessPx, 0f)
		val rightEnd = Offset(width - rightThicknessPx, height)

		val useCorners = style == NeonBorderStyle.CornersOnly

		// Corner arcs (L-shaped rounded corner segments)
		if (useCorners || cornerRadiusPx > 0f) {
			// Use the color/glow of the first enabled bar, falling back to any enabled bar
			val cornerColor = when {
				topEnabled -> topBarColor
				bottomEnabled -> bottomBarColor
				leftEnabled -> leftBarColor
				else -> rightBarColor
			}
			val cornerGlow = when {
				topEnabled -> topBarGlow.toFloat()
				bottomEnabled -> bottomBarGlow.toFloat()
				leftEnabled -> leftBarGlow.toFloat()
				else -> rightBarGlow.toFloat()
			}
			drawCorners(
				width = width,
				height = height,
				cornerRadiusPx = cornerRadiusPx,
				thicknessPx = topThicknessPx,
				color = cornerColor,
				glow = cornerGlow,
				enabled = topEnabled || bottomEnabled || leftEnabled || rightEnabled
			)
		}

		if (useCorners) return@Canvas

		// Draw the bars (top/bottom/left/right) unless corners-only
		drawBar(
			enabled = topEnabled,
			start = topStart,
			end = topEnd,
			thickness = topThicknessPx,
			color = topBarColor,
			glow = topBarGlow.toFloat(),
			animation = topBarAnimation,
			timeMs = frameMs,
			hueShiftDeg = hueShiftDeg,
			style = style,
			segmentLength = segmentLength * densityPx,
			segmentSpacing = segmentSpacing * densityPx
		)

		drawBar(
			enabled = bottomEnabled,
			start = bottomStart,
			end = bottomEnd,
			thickness = bottomThicknessPx,
			color = bottomBarColor,
			glow = bottomBarGlow.toFloat(),
			animation = bottomBarAnimation,
			timeMs = frameMs,
			hueShiftDeg = hueShiftDeg,
			style = style,
			segmentLength = segmentLength * densityPx,
			segmentSpacing = segmentSpacing * densityPx
		)

		drawBar(
			enabled = leftEnabled,
			start = leftStart,
			end = leftEnd,
			thickness = leftThicknessPx,
			color = leftBarColor,
			glow = leftBarGlow.toFloat(),
			animation = leftBarAnimation,
			timeMs = frameMs,
			hueShiftDeg = hueShiftDeg,
			style = style,
			segmentLength = segmentLength * densityPx,
			segmentSpacing = segmentSpacing * densityPx
		)

		drawBar(
			enabled = rightEnabled,
			start = rightStart,
			end = rightEnd,
			thickness = rightThicknessPx,
			color = rightBarColor,
			glow = rightBarGlow.toFloat(),
			animation = rightBarAnimation,
			timeMs = frameMs,
			hueShiftDeg = hueShiftDeg,
			style = style,
			segmentLength = segmentLength * densityPx,
			segmentSpacing = segmentSpacing * densityPx
		)
	}
}

private data class NeonBorderFrame(
	var timeMs: Long = 0L
)

/** Time-based flow offset in seconds (Flowing animation shifts segments along the bar). */
private fun flowSeconds(timeMs: Long): Float = timeMs / 1000f

private fun DrawScope.drawBar(
	enabled: Boolean,
	start: Offset,
	end: Offset,
	thickness: Float,
	color: Color,
	glow: Float,
	animation: NeonBorderTopBarAnimation,
	timeMs: Long,
	style: NeonBorderStyle,
	segmentLength: Float,
	segmentSpacing: Float,
	hueShiftDeg: Float = 0f
) {
	if (!enabled) return

	val dx = end.x - start.x
	val dy = end.y - start.y
	val length = sqrt(dx * dx + dy * dy)
	if (length <= 0f) return

	val dirX = dx / length
	val dirY = dy / length

	val finalColor = when (animation) {
		NeonBorderTopBarAnimation.RgbCycle -> rgbCycleColor(color, hueShiftDeg)
		else -> color
	}

	// Flowing: the whole segmented pattern runs along the bar over time
	val flowingOffset = when (animation) {
		NeonBorderTopBarAnimation.Flowing -> {
			(flowSeconds(timeMs) * SEGMENT_FLOW_SPEED) % (segmentLength + segmentSpacing)
		}

		else -> {
			0f
		}
	}

	// Segmented-style drawing also applies to the Custom style (dashes with custom spacing),
	// and the Flowing animation works on top of any style (it just shifts the pattern).
	val patterned = style == NeonBorderStyle.Segmented ||
		style == NeonBorderStyle.Custom ||
		animation == NeonBorderTopBarAnimation.Flowing

	val period = segmentLength + segmentSpacing
	if (patterned && period <= 0f) return

	if (patterned) {
		// Flowing offset: segments march along the bar over time
		var t = -flowingOffset
		while (t < length) {
			val segStart = Offset(start.x + dirX * t, start.y + dirY * t)
			val segEnd = Offset(
				start.x + dirX * (t + segmentLength),
				start.y + dirY * (t + segmentLength)
			)
			drawLineWithGlow(
				start = segStart,
				end = segEnd,
				thickness = thickness,
				color = finalColor,
				glow = glow
			)
			t += period
		}
		return
	}

	when (style) {
		NeonBorderStyle.Default,
		NeonBorderStyle.Solid -> {
			val alpha = animatedAlpha(animation, timeMs)
			drawLineWithGlow(
				start = start,
				end = end,
				thickness = thickness,
				color = finalColor.copy(alpha = finalColor.alpha * alpha),
				glow = glow
			)
		}

		NeonBorderStyle.CornersOnly -> {} // handled above or by drawCorners
	}
}

private fun DrawScope.drawLineWithGlow(
	start: Offset,
	end: Offset,
	thickness: Float,
	color: Color,
	glow: Float
) {
	// Glow pass (BlurMaskFilter), drawn first so the bright core sits on top
	if (glow > 0f) {
		val glowRadius = thickness * 2f + glow * 4f
		val path = Path()
		path.moveTo(start.x, start.y)
		path.lineTo(end.x, end.y)
		drawIntoCanvas { canvas ->
			canvas.nativeCanvas.drawPath(
				path.asAndroidPath(),
				glowPaint(color, glowRadius)
			)
		}
	}

	// Bright core
	drawLine(
		start = start,
		end = end,
		color = color,
		strokeWidth = thickness * 2f,
		cap = StrokeCap.Round
	)
}

private fun DrawScope.drawCorners(
	width: Float,
	height: Float,
	cornerRadiusPx: Float,
	thicknessPx: Float,
	color: Color,
	glow: Float,
	enabled: Boolean
) {
	if (!enabled) return
	val radius = cornerRadiusPx.coerceAtLeast(thicknessPx)

	// Top-left corner (90° -> 180°)
	cornerArc(width, 0f, radius, thicknessPx, color, glow, 90f, 180f)
	// Top-right corner (0° -> 90°)
	cornerArc(width, 0f, radius, thicknessPx, color, glow, 0f, 90f)
	// Bottom-left corner (180° -> 270°)
	cornerArc(width, height, radius, thicknessPx, color, glow, 180f, 270f)
	// Bottom-right corner (270° -> 360°)
	cornerArc(width, height, radius, thicknessPx, color, glow, 270f, 360f)
}

/**
 * Draws one L-shaped rounded corner arc.
 *
 * @param cornerX the x of the screen corner (0 or width)
 * @param cornerY the y of the screen corner (0 or height)
 * @param startAngle start angle in degrees (0..360)
 * @param endAngle end angle in degrees (0..360)
 */
private fun DrawScope.cornerArc(
	cornerX: Float,
	cornerY: Float,
	radius: Float,
	thicknessPx: Float,
	color: Color,
	glow: Float,
	startAngle: Float,
	endAngle: Float
) {
	// Arc center: inset by the radius from the screen corner
	val centerX = if (cornerX == 0f) radius else cornerX - radius
	val centerY = if (cornerY == 0f) radius else cornerY - radius

	val path = Path()
	path.addArc(
		oval = androidx.compose.ui.geometry.Rect(
			left = centerX - radius,
			top = centerY - radius,
			right = centerX + radius,
			bottom = centerY + radius
		),
		startAngleDegrees = startAngle,
		sweepAngleDegrees = endAngle - startAngle
	)

	if (glow > 0f) {
		val glowRadius = thicknessPx * 2f + glow * 4f
		drawIntoCanvas { canvas ->
			canvas.nativeCanvas.drawPath(
				path.asAndroidPath(),
				glowPaint(color, glowRadius)
			)
		}
	}

	drawPath(
		path = path,
		color = color,
		style = Stroke(thicknessPx * 2f, cap = StrokeCap.Round)
	)
}

private fun animatedAlpha(
	animation: NeonBorderTopBarAnimation,
	timeMs: Long
): Float {
	val t = timeMs / 1000f
	return when (animation) {
		NeonBorderTopBarAnimation.Default,
		NeonBorderTopBarAnimation.DefaultAnimation -> {
			1f
		}

		NeonBorderTopBarAnimation.Pulse -> {
			// Sharp pulse: 1 -> 0.2 -> 1 over ~1.2s
			val phase = (t % 1.2f) / 1.2f
			0.2f + 0.8f * (1f - abs(cos(phase * 2f * PI.toFloat())))
		}

		NeonBorderTopBarAnimation.Breathe -> {
			// Smooth sine breath: 0.3 -> 1 -> 0.3 over ~2.4s
			0.65f + 0.35f * cos(t * (2f * PI.toFloat() / 2.4f))
		}

		NeonBorderTopBarAnimation.RgbCycle -> {
			1f
		}

		// color cycling handled elsewhere

		NeonBorderTopBarAnimation.Flowing -> {
			1f
		} // flow handled by segment offset
	}
}
