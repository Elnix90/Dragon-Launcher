package org.elnix.dragonlauncher.settings.stores.map

import io.github.elnix90.annotations.SettingKey
import io.github.elnix90.annotations.SettingsStore
import io.github.elnix90.core.objects.boolean
import io.github.elnix90.core.objects.color
import io.github.elnix90.core.objects.enum
import io.github.elnix90.core.objects.int
import io.github.elnix90.core.stores.MapSettingsStore
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderEdges
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderStyle
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderTopBarAnimation
import org.elnix.dragonlauncher.base.theme.DefaultExtraColors
import org.elnix.dragonlauncher.i18n.R

/**
 * Settings for the customizable neon border that is drawn along the edges of the home screen
 *
 * The border is made of four **bars** (top, bottom, left, right), each with its own on/off switch,
 * color, thickness and glow intensity. Each bar can animate independently. The center of the screen
 * is never painted and the overlay has no pointer input, so it never blocks touches.
 */
@SettingsStore
object NeonBorderSettingsStore : MapSettingsStore() {
	@SettingKey
	val neonBorderTopBarEnabled = boolean(
		title = R.string.neon_border_top_bar_enabled,
		icon = R.drawable.format_paint,
		default = false
	)

	@SettingKey
	val neonBorderTopBar = color(
		title = R.string.neon_border_top_bar_color,
		icon = R.drawable.format_paint,
		default = DefaultExtraColors.neonBorderTopBar
	)

	@SettingKey
	val neonBorderTopBarThickness = int(
		title = R.string.neon_border_thickness,
		icon = R.drawable.format_paint,
		default = 4,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderTopBarGlowIntensity = int(
		title = R.string.neon_border_glow_intensity,
		icon = R.drawable.format_paint,
		default = 50,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderTopBarAnimation = enum(
		title = R.string.neon_border_top_bar_animation,
		icon = R.drawable.format_paint,
		default = NeonBorderTopBarAnimation.Default
	)

	@SettingKey
	val neonBorderBottomBarEnabled = boolean(
		title = R.string.neon_border_bottom_bar_enabled,
		icon = R.drawable.format_paint,
		default = false
	)

	@SettingKey
	val neonBorderBottomBar = color(
		title = R.string.neon_border_bottom_bar_color,
		icon = R.drawable.format_paint,
		default = DefaultExtraColors.neonBorderBottomBar
	)

	@SettingKey
	val neonBorderBottomBarThickness = int(
		title = R.string.neon_border_thickness,
		icon = R.drawable.format_paint,
		default = 4,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderBottomBarGlowIntensity = int(
		title = R.string.neon_border_glow_intensity,
		icon = R.drawable.format_paint,
		default = 50,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderBottomBarAnimation = enum(
		title = R.string.neon_border_bottom_bar_animation,
		icon = R.drawable.format_paint,
		default = NeonBorderTopBarAnimation.Default
	)

	@SettingKey
	val neonBorderLeftBarEnabled = boolean(
		title = R.string.neon_border_left_bar_enabled,
		icon = R.drawable.format_paint,
		default = false
	)

	@SettingKey
	val neonBorderLeftBar = color(
		title = R.string.neon_border_left_bar_color,
		icon = R.drawable.format_paint,
		default = DefaultExtraColors.neonBorderLeftBar
	)

	@SettingKey
	val neonBorderLeftBarThickness = int(
		title = R.string.neon_border_thickness,
		icon = R.drawable.format_paint,
		default = 4,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderLeftBarGlowIntensity = int(
		title = R.string.neon_border_glow_intensity,
		icon = R.drawable.format_paint,
		default = 50,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderLeftBarAnimation = enum(
		title = R.string.neon_border_left_bar_animation,
		icon = R.drawable.format_paint,
		default = NeonBorderTopBarAnimation.Default
	)

	@SettingKey
	val neonBorderRightBarEnabled = boolean(
		title = R.string.neon_border_right_bar_enabled,
		icon = R.drawable.format_paint,
		default = false
	)

	@SettingKey
	val neonBorderRightBar = color(
		title = R.string.neon_border_right_bar_color,
		icon = R.drawable.format_paint,
		default = DefaultExtraColors.neonBorderRightBar
	)

	@SettingKey
	val neonBorderRightBarThickness = int(
		title = R.string.neon_border_thickness,
		icon = R.drawable.format_paint,
		default = 4,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderRightBarGlowIntensity = int(
		title = R.string.neon_border_glow_intensity,
		icon = R.drawable.format_paint,
		default = 50,
		allowedRange = 0..100
	)

	@SettingKey
	val neonBorderRightBarAnimation = enum(
		title = R.string.neon_border_right_bar_animation,
		icon = R.drawable.format_paint,
		default = NeonBorderTopBarAnimation.Default
	)

	@SettingKey
	val neonBorderStyle = enum(
		title = R.string.neon_border_style,
		icon = R.drawable.format_paint,
		default = NeonBorderStyle.Default
	)

	@SettingKey
	val neonBorderEdges = enum(
		title = R.string.neon_border_edges,
		icon = R.drawable.format_paint,
		default = NeonBorderEdges.Default
	)

	@SettingKey
	val neonBorderSegmentLength = int(
		title = R.string.neon_border_segment_length,
		description = R.string.neon_border_segment_length_desc,
		icon = R.drawable.format_paint,
		default = 40,
		allowedRange = 5..400
	)

	@SettingKey
	val neonBorderSegmentSpacing = int(
		title = R.string.neon_border_segment_spacing,
		description = R.string.neon_border_segment_spacing_desc,
		icon = R.drawable.format_paint,
		default = 20,
		allowedRange = 0..200
	)
}
