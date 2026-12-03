package org.elnix.dragonlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastRoundToInt
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import io.github.elnix90.shared.ui.animation.bouncySpec
import io.github.elnix90.shared.ui.base.animation.MorphPolygonShape
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.base.remember.rememberInteractionSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.usagestats.UsageStats
import kotlin.math.exp
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun UsageStatsCard(
	stats: UsageStats,
	currentPoints: Int,
	currentNests: Int
) {
// 	val items =
// 		listOf(
// 			R.string.usage_stats_apps_launched to stats.appLaunches.toString(),
// 			R.string.usage_stats_apps_dragged to stats.appLaunchesFromDrag.toString(),
// 			R.string.usage_stats_nests_opened to stats.nestOpens.toString(),
// 			R.string.usage_stats_live_nests to stats.liveNestEntries.toString(),
// 			R.string.usage_stats_deepest_live_nest to stats.deepestLiveNestDepth.toString(),
// 			R.string.usage_stats_drawer_opens to stats.appDrawerOpens.toString(),
// 			R.string.usage_stats_completed_drags to stats.completedDrags.toString(),
// 			R.string.usage_stats_drag_distance to stringResource(
// 				R.string.usage_stats_drag_distance_value,
// 				stats.totalDragDistanceDp.toLong()
// 			),
// 			R.string.usage_stats_turn_degrees to stringResource(
// 				R.string.usage_stats_turn_degrees_value,
// 				stats.totalDragTurnDegrees.toLong()
// 			),
// 			R.string.usage_stats_estimated_turns to stringResource(
// 				R.string.usage_stats_estimated_turns_value,
// 				stats.totalDragTurnDegrees / 360.0
// 			),
// 			R.string.usage_stats_current_nests to currentNests.toString(),
// 			R.string.usage_stats_current_points to currentPoints.toString()
// 		)

	Card(shape = MaterialTheme.shapes.extraLarge) {
		Column(
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			RevolutionCountBox(stats.totalDragTurnDegrees)
			Spacer(20.dp)
			TotalDragDistance(stats)
			Spacer(5.dp)
			OtherVariousInfosExpandable(currentPoints, currentNests, stats)
		}
	}
}

private fun newShape(current: RoundedPolygon?): RoundedPolygon = if (current != null) {
	randomShapesSelection.filterNot { it == current }.random()
} else {
	randomShapesSelection.random()
}

@Composable
private fun RevolutionCountBox(totalDragTurnDegrees: Long) {
	val scope = rememberCoroutineScope()
	val haptic = LocalHapticFeedback.current

	val revolutionCountAnimation = remember { Animatable(0f) }
	LaunchedEffect(Unit) {
		revolutionCountAnimation.animateTo(1f, tween(3000))
	}

	var currentShape by remember { mutableStateOf(newShape(null)) }
	var nextShape by remember { mutableStateOf(newShape(currentShape)) }

	val morphProgress = remember { Animatable(0f) }
	val morph = remember(currentShape, nextShape) { Morph(currentShape.normalized(), nextShape.normalized()) }

	val shape = remember(morph, morphProgress.value) {
		MorphPolygonShape(morph, morphProgress.value)
	}

	val interactionSource = rememberInteractionSource()
	val isPressed by interactionSource.collectIsPressedAsState()
	val rotationSpeedModifier = remember { Animatable(1f) }
	val scaleModifier = remember { Animatable(1f) }
	LaunchedEffect(isPressed) {
		if (isPressed) {
			launch { rotationSpeedModifier.animateTo(3f, tween(2000)) }
			launch { scaleModifier.animateTo(0.8f, bouncySpec()) }
		} else {
			launch { rotationSpeedModifier.animateTo(1f, tween(2000)) }
			launch { scaleModifier.animateTo(1f, bouncySpec()) }
		}
	}

	val boxScale = remember { Animatable(0f) }
	LaunchedEffect(Unit) {
		boxScale.animateTo(1f, tween(500))
	}

	var rotation by remember { mutableFloatStateOf(0f) }
	LaunchedEffect(Unit) {
		while (isActive) {
			rotation = (rotation + 1) % 360
			delay((16 * rotationSpeedModifier.value).toInt().milliseconds)
		}
	}

	Text(
		text = stringResource(R.string.usage_stats_revolutions_count),
		style = MaterialTheme.typography.titleMediumEmphasized,
		textAlign = TextAlign.Center
	)

	fun rotateShapes() {
		currentShape = nextShape
		nextShape = newShape(nextShape)
	}

	fun animateShape() {
		scope.launch {
			if (morphProgress.value > 0f) {
				rotateShapes()
				morphProgress.snapTo(0f)
			}
			morphProgress.animateTo(1f, bouncySpec())
			rotateShapes()
			morphProgress.snapTo(0f)
		}
	}

	val revolutions = (totalDragTurnDegrees / 360.0 * revolutionCountAnimation.value).fastRoundToInt()

	Box(
		modifier = Modifier
			.size(170.dp)
			.scale(boxScale.value),
		contentAlignment = Alignment.Center
	) {
		Box(
			modifier = Modifier
				.fillMaxSize()
				.rotate(rotation)
				.scale(scaleModifier.value)
				.clip(shape)
				.background(MaterialTheme.colorScheme.secondary)
				.clickable(interactionSource = interactionSource, indication = null) {
					haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
					animateShape()
				}.padding(5.dp)
		)

		Text(
			text = revolutions.toString(),
			style = MaterialTheme.typography.titleLargeEmphasized,
			fontSize = 30.sp,
			maxLines = 1,
			softWrap = false,
			overflow = TextOverflow.Visible,
			textAlign = TextAlign.Center
		)
	}

	MasterOf(
		visible = revolutions >= 10000L,
		text = "\uD83D\uDC51 MASTER OF SPINNING",
		id = "nVP96BANnF"
	)
}

private fun asymptoticProgress(value: Long, scale: Double = 500_000.0): Float {
	if (value <= 0L) return 0f
	return (1.0 - exp(-value / scale)).toFloat().coerceIn(0f, 0.9999f)
}

@Composable
private fun TotalDragDistance(stats: UsageStats) {
	val dragAnimation = remember { Animatable(0f) }
	LaunchedEffect(Unit) {
		dragAnimation.animateTo(1f, tween(3000))
	}

	val animProgress = dragAnimation.value
	val targetProgress = asymptoticProgress(stats.totalDragDistanceDp)

	val value = (stats.totalDragDistanceDp * animProgress).toLong()
	Row(
		modifier = Modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		Column(
			verticalArrangement = Arrangement.spacedBy(8.dp),
			modifier = Modifier.weight(1f)
		) {
			Text(
				text = stringResource(R.string.usage_stats_drag_distance),
				style = MaterialTheme.typography.labelMedium
			)
			LinearWavyProgressIndicator(
				progress = { targetProgress * animProgress }
			)
		}

		StylizedNUmber(value)
	}

	MasterOf(
		visible = targetProgress >= 0.99f,
		text = "\uD83D\uDC51 MASTER OF DRAGGING",
		id = "5cxDJrZdWD"
	)
}

@Composable
private fun OtherVariousInfosExpandable(
	currentPoints: Int,
	currentNests: Int,
	stats: UsageStats
) {
	Row(Modifier.fillMaxWidth()) {
		Column(
			verticalArrangement = Arrangement.spacedBy(5.dp),
			modifier = Modifier.weight(1f)
		) {
			CurrentThing(R.string.usage_stats_current_nests, currentNests)
			CurrentThing(R.string.usage_stats_current_points, currentPoints)
			CurrentThing(R.string.usage_stats_apps_launched, stats.appLaunches)
		}
		Column(
			verticalArrangement = Arrangement.spacedBy(5.dp),
			modifier = Modifier.weight(1f)
		) {
			CurrentThing(R.string.usage_stats_nests_opened, stats.nestOpens)
			CurrentThing(R.string.usage_stats_drawer_opens, stats.appDrawerOpens)
			CurrentThing(R.string.usage_stats_completed_drags, stats.completedDrags)
		}
	}
}

@Composable
private fun CurrentThing(title: Int, value: Number) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(5.dp)
	) {
		StylizedNUmber(value)

		Text(
			text = stringResource(title),
			style = MaterialTheme.typography.labelMedium
		)
	}
}

@Composable
private fun StylizedNUmber(
	value: Number,
	modifier: Modifier = Modifier
) {
	Box(
		modifier = modifier
			.clip(MaterialTheme.shapes.medium)
			.background(MaterialTheme.colorScheme.primaryContainer)
			.padding(horizontal = 10.dp, vertical = 6.dp),
		contentAlignment = Alignment.Center
	) {
		Text(
			text = value.toString(),
			style = MaterialTheme.typography.labelLargeEmphasized,
			color = MaterialTheme.colorScheme.onPrimaryContainer,
			fontSize = 18.sp,
			maxLines = 1,
			softWrap = false,
			overflow = TextOverflow.Visible
		)
	}
}

@Composable
fun MasterOf(
	visible: Boolean,
	text: String,
	id: String
) {
	AnimatedVisibility(visible = visible) {
		val uriHandler = LocalUriHandler.current

		Row(
			modifier = Modifier
				.fillMaxWidth()
				.clip(MaterialTheme.shapes.medium)
				.clickable {
					uriHandler.openUri("https://dis" + "cord" + ".gg/$id")
				}.padding(horizontal = 12.dp, vertical = 6.dp),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.spacedBy(10.dp)
		) {
			Text(
				text = text,
				style = MaterialTheme.typography.titleLargeEmphasized,
				color = MaterialTheme.colorScheme.onPrimaryContainer,
				fontSize = 20.sp,
				textAlign = TextAlign.Center
			)
			Image(
				painter = painterResource(R.drawable.discord_symbol_blurple),
				contentDescription = null
			)
		}
	}
}
