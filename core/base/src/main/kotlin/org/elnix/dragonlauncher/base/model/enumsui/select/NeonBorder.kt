package org.elnix.dragonlauncher.base.model.enumsui.select

import androidx.annotation.StringRes
import io.github.elnix90.shared.ui.base.model.SelectButtonOption
import org.elnix.dragonlauncher.i18n.R

enum class NeonBorderStyle(
	override val resId: Int,
	override val iconResId: Int? = null
) : SelectButtonOption {
	Default(R.string.neon_border_style_solid),
	Solid(R.string.neon_border_style_solid),
	Segmented(R.string.neon_border_style_segmented),
	CornersOnly(R.string.neon_border_style_corners_only),
	Custom(R.string.neon_border_style_custom)
}

enum class NeonBorderEdges(
	override val resId: Int,
	override val iconResId: Int? = null
) : SelectButtonOption {
	Default(R.string.neon_border_style_all),
	TopBottom(R.string.neon_border_style_top_bottom),
	LeftRight(R.string.neon_border_style_left_right),
	TopLeftRight(R.string.neon_border_style_top_left_right),
	All(R.string.neon_border_style_all)
}

enum class NeonBorderTopBarAnimation(
	override val resId: Int,
	override val iconResId: Int? = null
) : SelectButtonOption {
	Default(R.string.neon_border_style_default),
	DefaultAnimation(R.string.neon_border_style_default),
	Pulse(R.string.neon_border_style_pulse),
	Breathe(R.string.neon_border_style_breathe),
	RgbCycle(R.string.neon_border_style_rgb_cycle),
	Flowing(R.string.neon_border_style_flow)
}
