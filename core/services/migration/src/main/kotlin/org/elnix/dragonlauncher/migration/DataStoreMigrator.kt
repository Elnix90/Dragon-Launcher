package org.elnix.dragonlauncher.migration

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.elnix90.core.settings.Setting
import io.github.elnix90.core.settings.SettingEntity
import io.github.elnix90.core.stores.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

private const val LEGACY_DATASTORE_FILE = "AppDatastore.preferences_pb"

/**
 * Reads the legacy single DataStore preferences file and converts known keys
 * to Room setting rows. Unknown/dead keys are reported, not silently dropped.
 */
class DataStoreMigrator {
	fun legacyFile(ctx: Context): File =
		File(ctx.filesDir, "datastore/$LEGACY_DATASTORE_FILE")

	fun hasLegacyDataStore(ctx: Context): Boolean = legacyFile(ctx).exists()

	suspend fun readLegacyRows(
		ctx: Context,
		stores: Set<SettingsStore<*, *>>
	): LegacyReadResult = readLegacyRows(legacyFile(ctx), stores)

	suspend fun readLegacyRows(
		file: File,
		stores: Set<SettingsStore<*, *>>
	): LegacyReadResult = withContext(Dispatchers.IO) {
		if (!file.exists() || file.length() == 0L) {
			return@withContext LegacyReadResult(emptyList(), emptyList(), emptyList())
		}

		val prefs =
			try {
				PreferenceDataStoreFactory.create { file }.data.first()
			} catch (e: Exception) {
				throw IllegalStateException("Could not read legacy settings file: ${file.name}", e)
			}

		val byFullKey = LinkedHashMap<String, Setting<*>>(512)
		stores.forEach { store ->
			store.ALL.forEach { byFullKey[it.fullKey] = it }
		}

		val rows = ArrayList<SettingEntity>(prefs.asMap().size)
		val errors = ArrayList<String>()
		val skipped = ArrayList<String>()

		for ((key, value) in prefs.asMap()) {
			val setting = byFullKey[key.name]
			if (setting == null) {
				skipped += key.name
				continue
			}
			try {
				val encoded = convert(setting, value)
				if (encoded != null) {
					rows += SettingEntity(setting.fullKey, encoded)
				} else {
					skipped += "${key.name}(null)"
				}
			} catch (e: Exception) {
				errors += "${key.name}: ${e.message}"
			}
		}

		LegacyReadResult(rows, skipped, errors)
	}

	@Suppress("UNCHECKED_CAST")
	private fun convert(setting: Setting<*>, raw: Any?): String? {
		val typed = setting as Setting<Any?>
		val decoded = typed.type.decodeLegacyPreference(raw, typed.default)
		return typed.type.encodeStorage(decoded)
	}
}

data class LegacyReadResult(
	val rows: List<SettingEntity>,
	val skippedKeys: List<String>,
	val errors: List<String>
)
