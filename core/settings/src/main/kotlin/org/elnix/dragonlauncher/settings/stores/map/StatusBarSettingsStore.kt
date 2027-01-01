package org.elnix.dragonlauncher.settings.stores.map

import androidx.compose.ui.graphics.Color
import io.github.elnix90.annotations.SettingKey
import io.github.elnix90.annotations.SettingsStore
import io.github.elnix90.core.settings.color
import io.github.elnix90.core.settings.int
import io.github.elnix90.core.stores.MapSettingsStore
import org.elnix.dragonlauncher.i18n.R

@SettingsStore
object StatusBarSettingsStore : MapSettingsStore() {
	@SettingKey
	val barBackgroundColor =
		color(
			title = R.string.status_bar_background,
			icon = R.drawable.format_paint,
			default = Color.Transparent
		)

	@SettingKey
	val barTextColor =
		color(
			title = R.string.status_bar_text_color,
			icon = R.drawable.format_paint,
			default = Color.White
		)

	@SettingKey
	val leftPadding =
		int(
			title = R.string.left_padding,
			description = R.string.left_padding_status_bar_desc,
			icon = R.drawable.format_align_left,
			default = 5,
			allowedRange = 0..300
		)

	@SettingKey
	val rightPadding =
		int(
			title = R.string.right_padding,
			description = R.string.right_padding_status_bar_desc,
			icon = R.drawable.format_align_right,
			default = 5,
			allowedRange = 0..300
		)

	@SettingKey
	val topPadding =
		int(
			title = R.string.top_padding,
			description = R.string.top_padding_status_bar_desc,
			icon = R.drawable.arrow_drop_up,
			default = 2,
			allowedRange = 0..300
		)

	@SettingKey
	val bottomPadding =
		int(
			title = R.string.bottom_padding,
			description = R.string.bottom_padding_status_bar_desc,
			icon = R.drawable.arrow_drop_down,
			default = 2,
			allowedRange = 0..300
		)
}
