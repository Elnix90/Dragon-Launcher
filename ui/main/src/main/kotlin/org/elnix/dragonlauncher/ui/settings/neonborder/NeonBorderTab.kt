package org.elnix.dragonlauncher.ui.settings.neonborder

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.core.objects.BooleanSettingObject
import io.github.elnix90.core.objects.ColorSettingObject
import io.github.elnix90.core.objects.EnumSettingObject
import io.github.elnix90.core.objects.IntSettingObject
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.ui.dragon.components.DragonGroupScope
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SliderWithLabel
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.shared.ui.dragon.generic.SingleSelectConnectedButtonRow
import io.github.elnix90.ui.Setting
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderEdges
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderStyle
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderTopBarAnimation
import org.elnix.dragonlauncher.base.model.serializables.serializers.ColorSerializer
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.theme.DefaultExtraColors
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.settings.stores.map.NeonBorderSettingsStore
import org.elnix.dragonlauncher.ui.components.Preset
import org.elnix.dragonlauncher.ui.components.PresetRow
import org.elnix.dragonlauncher.ui.dragon.settings.Setting
import org.elnix.dragonlauncher.ui.helpers.NeonBorder
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold

/**
 * Settings screen for the customizable neon border overlay (issue #525).
 *
 * Exposes per-bar toggles, colors, thickness, glow intensity, animation selection,
 * plus the global style / edges / segment length / spacing settings.
 */
@SettingScreen(NavigationRoute.NeonBorderEdit::class)
@Composable
fun NeonBorderTab() {
	val ctx = LocalContext.current
	val scope = rememberCoroutineScope()

	var showPreview by remember { mutableStateOf(true) }

	val style by NeonBorderSettingsStore.neonBorderStyle.asState()
	val edges by NeonBorderSettingsStore.neonBorderEdges.asState()
	val segmentLength by NeonBorderSettingsStore.neonBorderSegmentLength.asState()
	val segmentSpacing by NeonBorderSettingsStore.neonBorderSegmentSpacing.asState()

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

	Box {
		if (showPreview) {
			NeonBorder()
		}

		SettingsScaffold(
			title = stringResource(R.string.neon_border),
			helpText = stringResource(R.string.neon_border_help),
			resetText = stringResource(R.string.reset_neon_border),
			onReset = {
				scope.launch { NeonBorderSettingsStore.resetAll(ctx) }
			}
		) {
			DragonSettingsGroup {
				SwitchRow(
					state = showPreview,
					title = R.string.neon_border_preview,
					description = R.string.neon_border_preview_help
				) { showPreview = it }
			}

			DragonSettingsGroup(R.string.neon_border_style) {
				Row(
					Modifier
						.dragonSettingGroup()
						.horizontalScroll(rememberScrollState())
				) {
					SingleSelectConnectedButtonRow(
						entries = NeonBorderStyle.entries,
						checked = { style == it },
						onCheck = { scope.launch { NeonBorderSettingsStore.neonBorderStyle.set(ctx, it) } }
					)
				}

				Row(
					Modifier
						.dragonSettingGroup()
						.horizontalScroll(rememberScrollState())
				) {
					SingleSelectConnectedButtonRow(
						entries = NeonBorderEdges.entries,
						checked = { edges == it },
						onCheck = { scope.launch { NeonBorderSettingsStore.neonBorderEdges.set(ctx, it) } }
					)
				}
			}

			PresetRow(
				presets = NeonBorderPresets.presets,
				get = {
					NeonBorderPreset(
						name = "Default",
						topBarEnabled = topBarEnabled,
						bottomBarEnabled = bottomBarEnabled,
						leftBarEnabled = leftBarEnabled,
						rightBarEnabled = rightBarEnabled,
						topBar = topBarColor,
						bottomBar = bottomBarColor,
						leftBar = leftBarColor,
						rightBar = rightBarColor,
						topBarThickness = topBarThickness,
						bottomBarThickness = bottomBarThickness,
						leftBarThickness = leftBarThickness,
						rightBarThickness = rightBarThickness,
						topBarGlow = topBarGlow,
						bottomBarGlow = bottomBarGlow,
						leftBarGlow = leftBarGlow,
						rightBarGlow = rightBarGlow,
						topBarAnimation = topBarAnimation,
						bottomBarAnimation = bottomBarAnimation,
						leftBarAnimation = leftBarAnimation,
						rightBarAnimation = rightBarAnimation,
						style = style,
						edges = edges,
						segmentLength = segmentLength,
						segmentSpacing = segmentSpacing
					)
				},
				set = { preset ->
					scope.launch {
						NeonBorderSettingsStore.neonBorderTopBarEnabled.set(ctx, preset.topBarEnabled)
						NeonBorderSettingsStore.neonBorderBottomBarEnabled.set(ctx, preset.bottomBarEnabled)
						NeonBorderSettingsStore.neonBorderLeftBarEnabled.set(ctx, preset.leftBarEnabled)
						NeonBorderSettingsStore.neonBorderRightBarEnabled.set(ctx, preset.rightBarEnabled)

						NeonBorderSettingsStore.neonBorderTopBar.set(ctx, preset.topBar)
						NeonBorderSettingsStore.neonBorderBottomBar.set(ctx, preset.bottomBar)
						NeonBorderSettingsStore.neonBorderLeftBar.set(ctx, preset.leftBar)
						NeonBorderSettingsStore.neonBorderRightBar.set(ctx, preset.rightBar)

						NeonBorderSettingsStore.neonBorderTopBarThickness.set(ctx, preset.topBarThickness)
						NeonBorderSettingsStore.neonBorderBottomBarThickness.set(ctx, preset.bottomBarThickness)
						NeonBorderSettingsStore.neonBorderLeftBarThickness.set(ctx, preset.leftBarThickness)
						NeonBorderSettingsStore.neonBorderRightBarThickness.set(ctx, preset.rightBarThickness)

						NeonBorderSettingsStore.neonBorderTopBarGlowIntensity.set(ctx, preset.topBarGlow)
						NeonBorderSettingsStore.neonBorderBottomBarGlowIntensity.set(ctx, preset.bottomBarGlow)
						NeonBorderSettingsStore.neonBorderLeftBarGlowIntensity.set(ctx, preset.leftBarGlow)
						NeonBorderSettingsStore.neonBorderRightBarGlowIntensity.set(ctx, preset.rightBarGlow)

						NeonBorderSettingsStore.neonBorderTopBarAnimation.set(ctx, preset.topBarAnimation)
						NeonBorderSettingsStore.neonBorderBottomBarAnimation.set(ctx, preset.bottomBarAnimation)
						NeonBorderSettingsStore.neonBorderLeftBarAnimation.set(ctx, preset.leftBarAnimation)
						NeonBorderSettingsStore.neonBorderRightBarAnimation.set(ctx, preset.rightBarAnimation)

						NeonBorderSettingsStore.neonBorderStyle.set(ctx, preset.style)
						NeonBorderSettingsStore.neonBorderEdges.set(ctx, preset.edges)
						NeonBorderSettingsStore.neonBorderSegmentLength.set(ctx, preset.segmentLength)
						NeonBorderSettingsStore.neonBorderSegmentSpacing.set(ctx, preset.segmentSpacing)
					}
				}
			)

			DragonSettingsGroup(R.string.segments) {
				Setting(NeonBorderSettingsStore.neonBorderSegmentLength)
				Setting(NeonBorderSettingsStore.neonBorderSegmentSpacing)
			}

			DragonSettingsGroup(R.string.neon_border_top_bar) {
				this.BarSettingsBlock(
					enabled = NeonBorderSettingsStore.neonBorderTopBarEnabled,
					enabledTitle = R.string.neon_border_top_bar_enabled,
					color = NeonBorderSettingsStore.neonBorderTopBar,
					thickness = NeonBorderSettingsStore.neonBorderTopBarThickness,
					glowIntensity = NeonBorderSettingsStore.neonBorderTopBarGlowIntensity,
					animation = NeonBorderSettingsStore.neonBorderTopBarAnimation
				)
			}

			DragonSettingsGroup(R.string.neon_border_bottom_bar) {
				this.BarSettingsBlock(
					enabled = NeonBorderSettingsStore.neonBorderBottomBarEnabled,
					enabledTitle = R.string.neon_border_bottom_bar_enabled,
					color = NeonBorderSettingsStore.neonBorderBottomBar,
					thickness = NeonBorderSettingsStore.neonBorderBottomBarThickness,
					glowIntensity = NeonBorderSettingsStore.neonBorderBottomBarGlowIntensity,
					animation = NeonBorderSettingsStore.neonBorderBottomBarAnimation
				)
			}

			DragonSettingsGroup(R.string.neon_border_left_bar) {
				this.BarSettingsBlock(
					enabled = NeonBorderSettingsStore.neonBorderLeftBarEnabled,
					enabledTitle = R.string.neon_border_left_bar_enabled,
					color = NeonBorderSettingsStore.neonBorderLeftBar,
					thickness = NeonBorderSettingsStore.neonBorderLeftBarThickness,
					glowIntensity = NeonBorderSettingsStore.neonBorderLeftBarGlowIntensity,
					animation = NeonBorderSettingsStore.neonBorderLeftBarAnimation
				)
			}

			DragonSettingsGroup(R.string.neon_border_right_bar) {
				this.BarSettingsBlock(
					enabled = NeonBorderSettingsStore.neonBorderRightBarEnabled,
					enabledTitle = R.string.neon_border_right_bar_enabled,
					color = NeonBorderSettingsStore.neonBorderRightBar,
					thickness = NeonBorderSettingsStore.neonBorderRightBarThickness,
					glowIntensity = NeonBorderSettingsStore.neonBorderRightBarGlowIntensity,
					animation = NeonBorderSettingsStore.neonBorderRightBarAnimation
				)
			}
		}
	}
}

/**
 * The neon border design as one shareable JSON object
 *
 * Mirrors every setting of [org.elnix.dragonlauncher.settings.stores.map.NeonBorderSettingsStore]
 * so an exported file fully round-trips a border design.
 */
@Stable
@Serializable
data class NeonBorderPreset(
	override val name: String,
	val topBarEnabled: Boolean,
	val bottomBarEnabled: Boolean,
	val leftBarEnabled: Boolean,
	val rightBarEnabled: Boolean,
	@Serializable(with = ColorSerializer::class)
	val topBar: Color,
	@Serializable(with = ColorSerializer::class)
	val bottomBar: Color,
	@Serializable(with = ColorSerializer::class)
	val leftBar: Color,
	@Serializable(with = ColorSerializer::class)
	val rightBar: Color,
	val topBarThickness: Int,
	val bottomBarThickness: Int,
	val leftBarThickness: Int,
	val rightBarThickness: Int,
	val topBarGlow: Int,
	val bottomBarGlow: Int,
	val leftBarGlow: Int,
	val rightBarGlow: Int,
	val topBarAnimation: NeonBorderTopBarAnimation,
	val bottomBarAnimation: NeonBorderTopBarAnimation,
	val leftBarAnimation: NeonBorderTopBarAnimation,
	val rightBarAnimation: NeonBorderTopBarAnimation,
	val style: NeonBorderStyle,
	val edges: NeonBorderEdges,
	val segmentLength: Int,
	val segmentSpacing: Int
) : Preset

object NeonBorderPresets {
	val presets: List<NeonBorderPreset> = listOf(
		NeonBorderPreset(
			name = "Default",
			topBarEnabled = true,
			bottomBarEnabled = true,
			leftBarEnabled = true,
			rightBarEnabled = true,
			topBar = DefaultExtraColors.neonBorderTopBar,
			bottomBar = DefaultExtraColors.neonBorderBottomBar,
			leftBar = DefaultExtraColors.neonBorderLeftBar,
			rightBar = DefaultExtraColors.neonBorderRightBar,
			topBarThickness = 4,
			bottomBarThickness = 4,
			leftBarThickness = 4,
			rightBarThickness = 4,
			topBarGlow = 50,
			bottomBarGlow = 50,
			leftBarGlow = 50,
			rightBarGlow = 50,
			topBarAnimation = NeonBorderTopBarAnimation.Default,
			bottomBarAnimation = NeonBorderTopBarAnimation.Default,
			leftBarAnimation = NeonBorderTopBarAnimation.Default,
			rightBarAnimation = NeonBorderTopBarAnimation.Default,
			style = NeonBorderStyle.Default,
			edges = NeonBorderEdges.Default,
			segmentLength = 40,
			segmentSpacing = 20
		),
		NeonBorderPreset(
			name = "Cyberpunk",
			topBarEnabled = false,
			bottomBarEnabled = false,
			leftBarEnabled = true,
			rightBarEnabled = true,
			topBar = Color(0xFFFF2ED2),
			bottomBar = Color(0xFFFF2ED2),
			leftBar = Color(0xFF00F0FF),
			rightBar = Color(0xFF00F0FF),
			topBarThickness = 4,
			bottomBarThickness = 4,
			leftBarThickness = 4,
			rightBarThickness = 4,
			topBarGlow = 90,
			bottomBarGlow = 90,
			leftBarGlow = 90,
			rightBarGlow = 90,
			topBarAnimation = NeonBorderTopBarAnimation.Default,
			bottomBarAnimation = NeonBorderTopBarAnimation.Default,
			leftBarAnimation = NeonBorderTopBarAnimation.RgbCycle,
			rightBarAnimation = NeonBorderTopBarAnimation.RgbCycle,
			style = NeonBorderStyle.Segmented,
			edges = NeonBorderEdges.LeftRight,
			segmentLength = 30,
			segmentSpacing = 25
		),
		NeonBorderPreset(
			name = "Synthwave",
			topBarEnabled = true,
			bottomBarEnabled = true,
			leftBarEnabled = false,
			rightBarEnabled = false,
			topBar = Color(0xFFFF6EC7),
			bottomBar = Color(0xFFFF6EC7),
			leftBar = Color(0xFF7B2FFE),
			rightBar = Color(0xFF7B2FFE),
			topBarThickness = 6,
			bottomBarThickness = 6,
			leftBarThickness = 6,
			rightBarThickness = 6,
			topBarGlow = 80,
			bottomBarGlow = 80,
			leftBarGlow = 80,
			rightBarGlow = 80,
			topBarAnimation = NeonBorderTopBarAnimation.Breathe,
			bottomBarAnimation = NeonBorderTopBarAnimation.Breathe,
			leftBarAnimation = NeonBorderTopBarAnimation.Default,
			rightBarAnimation = NeonBorderTopBarAnimation.Default,
			style = NeonBorderStyle.Solid,
			edges = NeonBorderEdges.TopBottom,
			segmentLength = 40,
			segmentSpacing = 20
		),
		NeonBorderPreset(
			name = "Minimal",
			topBarEnabled = true,
			bottomBarEnabled = true,
			leftBarEnabled = true,
			rightBarEnabled = true,
			topBar = Color.White,
			bottomBar = Color.White,
			leftBar = Color.White,
			rightBar = Color.White,
			topBarThickness = 2,
			bottomBarThickness = 2,
			leftBarThickness = 2,
			rightBarThickness = 2,
			topBarGlow = 0,
			bottomBarGlow = 0,
			leftBarGlow = 0,
			rightBarGlow = 0,
			topBarAnimation = NeonBorderTopBarAnimation.Default,
			bottomBarAnimation = NeonBorderTopBarAnimation.Default,
			leftBarAnimation = NeonBorderTopBarAnimation.Default,
			rightBarAnimation = NeonBorderTopBarAnimation.Default,
			style = NeonBorderStyle.Solid,
			edges = NeonBorderEdges.Default,
			segmentLength = 40,
			segmentSpacing = 20
		)
	)
}

@Composable
private fun DragonGroupScope.BarSettingsBlock(
	enabled: BooleanSettingObject,
	enabledTitle: Int,
	color: ColorSettingObject,
	thickness: IntSettingObject,
	glowIntensity: IntSettingObject,
	animation: EnumSettingObject<NeonBorderTopBarAnimation>
) {
	val ctx = LocalContext.current
	val coroutineScope = rememberCoroutineScope()

	val enabledState by enabled.asState()
	val thicknessState by thickness.asState()
	val glowState by glowIntensity.asState()
	val animationState by animation.asState()

	var tempThickness by remember(thicknessState) { mutableIntStateOf(thicknessState) }
	var tempGlow by remember(glowState) { mutableIntStateOf(glowState) }

	SwitchRow(
		state = enabledState,
		title = enabledTitle,
		resetEnabled = enabledState != enabled.default,
		onReset = { coroutineScope.launch { enabled.reset(ctx) } }
	) { newValue ->
		coroutineScope.launch { enabled.set(ctx, newValue) }
	}

	Setting(color, enabled = enabledState)

	SliderWithLabel(
		label = stringResource(R.string.neon_border_thickness),
		description = stringResource(R.string.neon_border_thickness_help),
		value = tempThickness,
		valueRange = thickness.allowedRange,
		resetEnabled = tempThickness != thickness.default,
		onReset = {
			tempThickness = thickness.default
			coroutineScope.launch { thickness.reset(ctx) }
		},
		onDragStateChange = { isDragging ->
			if (!isDragging) {
				coroutineScope.launch { thickness.set(ctx, tempThickness) }
			}
		}
	) { tempThickness = it }

	SliderWithLabel(
		label = stringResource(R.string.neon_border_glow_intensity),
		description = stringResource(R.string.neon_border_glow_intensity_help),
		value = tempGlow,
		valueRange = glowIntensity.allowedRange,
		resetEnabled = tempGlow != glowIntensity.default,
		onReset = {
			tempGlow = glowIntensity.default
			coroutineScope.launch { glowIntensity.reset(ctx) }
		},
		onDragStateChange = { isDragging ->
			if (!isDragging) {
				coroutineScope.launch { glowIntensity.set(ctx, tempGlow) }
			}
		}
	) { tempGlow = it }

	Text(
		text = stringResource(R.string.neon_border_animation),
		style = MaterialTheme.typography.bodyLarge,
		modifier = Modifier.padding(vertical = 4.dp)
	)
	SingleSelectConnectedButtonRow(
		entries = NeonBorderTopBarAnimation.entries,
		checked = { animationState == it },
		onCheck = { coroutineScope.launch { animation.set(ctx, it) } }
	)
}
