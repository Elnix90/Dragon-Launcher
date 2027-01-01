package org.elnix.dragonlauncher.settings.specialObjects

import io.github.elnix90.core.settings.Setting
import io.github.elnix90.core.settings.SettingCodec
import io.github.elnix90.core.settings.custom
import io.github.elnix90.core.stores.MapSettingsStore
import org.elnix.dragonlauncher.base.model.serializables.Action

private object ActionCodec : SettingCodec<Action> {
	override fun encodeStorage(value: Action): String? = Action.Companion.ActionJson.encode(value)

	override fun decodeStorage(raw: String?, default: Action): Action =
		Action.Companion.ActionJson.decode(raw, default)

	override fun encodeBackup(value: Action): Any? = Action.Companion.ActionJson.encode(value)

	override fun decodeBackup(raw: Any?, default: Action): Action =
		Action.Companion.ActionJson.decode(raw, default)
}

fun MapSettingsStore.action(
	default: Action,
	title: Int? = null,
	description: Int? = null,
	icon: Int? = null,
	key: String = "",
	onChanged: (() -> Unit)? = null,
	backupable: Boolean = true
): Setting<Action> = custom(
	default = default,
	codec = ActionCodec,
	title = title,
	description = description,
	icon = icon,
	key = key,
	onChanged = onChanged,
	backupable = backupable
)
