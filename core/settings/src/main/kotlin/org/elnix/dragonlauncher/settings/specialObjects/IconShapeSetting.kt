package org.elnix.dragonlauncher.settings.specialObjects

import io.github.elnix90.core.settings.Setting
import io.github.elnix90.core.settings.SettingCodec
import io.github.elnix90.core.settings.custom
import io.github.elnix90.core.stores.MapSettingsStore
import org.elnix.dragonlauncher.base.model.serializables.IconShape

private object IconShapeCodec : SettingCodec<IconShape> {
	override fun encodeStorage(value: IconShape): String? =
		IconShape.Companion.IconShapeJson.encode(value)

	override fun decodeStorage(raw: String?, default: IconShape): IconShape =
		IconShape.Companion.IconShapeJson.decode(raw, default)

	override fun encodeBackup(value: IconShape): Any? =
		IconShape.Companion.IconShapeJson.encode(value)

	override fun decodeBackup(raw: Any?, default: IconShape): IconShape =
		IconShape.Companion.IconShapeJson.decode(raw, default)
}

fun MapSettingsStore.shape(
	default: IconShape,
	title: Int? = null,
	description: Int? = null,
	icon: Int? = null,
	key: String = "",
	onChanged: (() -> Unit)? = null,
	backupable: Boolean = true
): Setting<IconShape> = custom(
	default = default,
	codec = IconShapeCodec,
	title = title,
	description = description,
	icon = icon,
	key = key,
	onChanged = onChanged,
	backupable = backupable
)
