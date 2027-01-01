package org.elnix.dragonlauncher.settings.specialObjects

import io.github.elnix90.core.settings.Setting
import io.github.elnix90.core.settings.SettingCodec
import io.github.elnix90.core.settings.custom
import io.github.elnix90.core.stores.MapSettingsStore
import org.elnix.dragonlauncher.base.model.serializables.Point

private object PointCodec : SettingCodec<Point> {
	override fun encodeStorage(value: Point): String? = Point.Companion.DefaultPointJson.encode(value)

	override fun decodeStorage(raw: String?, default: Point): Point =
		Point.Companion.DefaultPointJson.decode(raw, default)

	override fun encodeBackup(value: Point): Any? = Point.Companion.DefaultPointJson.encode(value)

	override fun decodeBackup(raw: Any?, default: Point): Point =
		Point.Companion.DefaultPointJson.decode(raw, default)
}

fun MapSettingsStore.point(
	default: Point,
	title: Int? = null,
	description: Int? = null,
	icon: Int? = null,
	key: String = "",
	onChanged: (() -> Unit)? = null,
	backupable: Boolean = true
): Setting<Point> = custom(
	default = default,
	codec = PointCodec,
	title = title,
	description = description,
	icon = icon,
	key = key,
	onChanged = onChanged,
	backupable = backupable
)
