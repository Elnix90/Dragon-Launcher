package org.elnix.dragonlauncher.icons

import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.elnix.dragonlauncher.base.model.models.IconSettings
import org.elnix.dragonlauncher.settings.stores.map.IconsSettingsStore

class IconSettingsRepository internal constructor() {
	val defaultSettings =
		IconSettings(
			foregroundScale = IconsSettingsStore.foregroundScale.default,
			backgroundScale = IconsSettingsStore.backgroundScale.default,
			onlyScaleIconPacks = IconsSettingsStore.onlyScaleIconPacks.default
		)

	private val selectedIconPack: Flow<String> = IconsSettingsStore.selectedIconPack.flow()
	private val useIconTint: Flow<Boolean> = IconsSettingsStore.useIconTint.flow()
	private val iconTint: Flow<Color> = IconsSettingsStore.iconsTint.flow()
	private val onlyTintIconPack: Flow<Boolean> = IconsSettingsStore.onlyTintIconPack.flow()
	private val themedIcons: Flow<Boolean> = IconsSettingsStore.themedIcons.flow()

	private val renderForeground: Flow<Boolean> = IconsSettingsStore.renderForeground.flow()
	private val renderBackground: Flow<Boolean> = IconsSettingsStore.renderBackground.flow()
	private val foregroundScale: Flow<Float> = IconsSettingsStore.foregroundScale.flow()
	private val backgroundScale: Flow<Float> = IconsSettingsStore.backgroundScale.flow()
	private val onlyScaleIconPacks: Flow<Boolean> = IconsSettingsStore.onlyScaleIconPacks.flow()
	private val forceThemed: Flow<Boolean> = IconsSettingsStore.forceThemed.flow()
	private val adaptify: Flow<Boolean> = IconsSettingsStore.adaptify.flow()

	private val tintFlow: Flow<Color?> =
		combine(useIconTint, iconTint) { use, tint ->
			if (use) {
				tint
			} else {
				null
			}
		}

	val settings: Flow<IconSettings> =
		combine(
			selectedIconPack,
			tintFlow,
			themedIcons,
			forceThemed,
			adaptify,
			onlyTintIconPack,
			renderForeground,
			renderBackground,
			foregroundScale,
			backgroundScale,
			onlyScaleIconPacks
		) { flows ->
			IconSettings(
				iconPack = flows[0] as String?,
				iconsTint = flows[1] as Color?,
				themedIcons = flows[2] as Boolean,
				forceThemed = flows[3] as Boolean,
				adaptify = flows[4] as Boolean,
				onlyTintIconPacks = flows[5] as Boolean,
				renderForeground = flows[6] as Boolean,
				renderBackground = flows[7] as Boolean,
				foregroundScale = flows[8] as Float,
				backgroundScale = flows[9] as Float,
				onlyScaleIconPacks = flows[10] as Boolean
			)
		}
}
