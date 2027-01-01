package org.elnix.dragonlauncher.migration

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.elnix90.core.settings.Settings
import io.github.elnix90.core.settings.SettingsRepository
import io.github.elnix90.logging.logE
import io.github.elnix90.logging.logI
import io.github.elnix90.logging.logW
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.elnix.dragonlauncher.BACKUP_TAG
import org.elnix.dragonlauncher.settings.AllStores
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsMigrationService
	@Inject
	constructor(
		@ApplicationContext private val ctx: Context,
		private val repository: SettingsRepository
	) {
		private val migrator = DataStoreMigrator()

		suspend fun isMigrationNeeded(): Boolean = withContext(Dispatchers.IO) {
			migrator.hasLegacyDataStore(ctx)
		}

		suspend fun attemptAutoMigration(): MigrationResult = withContext(Dispatchers.IO) {
			try {
				if (!migrator.hasLegacyDataStore(ctx)) {
					return@withContext MigrationResult(success = true, message = "No migration needed")
				}

				val read = migrator.readLegacyRows(ctx, AllStores)
				if (read.errors.isNotEmpty()) {
					logW(BACKUP_TAG) { "Migration decode errors: ${read.errors.take(10)}" }
				}
				if (read.skippedKeys.isNotEmpty()) {
					logW(BACKUP_TAG) { "Migration skipped keys: ${read.skippedKeys.take(20)}" }
				}

				val values = read.rows.associate { it.fullKey to it.value }
				val inserted = if (values.isEmpty()) 0 else repository.writeMissing(values)
				if (inserted == null) {
					return@withContext MigrationResult.failure(
						"Could not save migrated settings. The legacy file was kept for retry."
					)
				}

				Settings.reload()

				val ok = read.errors.isEmpty()
				if (ok) archiveLegacyFile()

				val msg = buildString {
					append("Migrated: ")
					append(inserted)
					append(" keys")
					if (read.skippedKeys.isNotEmpty()) {
						append(", skipped: ")
						append(read.skippedKeys.size)
					}
					if (read.errors.isNotEmpty()) {
						append(", errors: ")
						append(read.errors.size)
					}
					if (!ok) append(". Legacy file kept for retry.")
				}
				logI(BACKUP_TAG) { "DataStore migration inserted $inserted, skipped ${read.skippedKeys.size}, errors ${read.errors.size}, ok=$ok" }
				MigrationResult(
					success = ok,
					migratedKeys = inserted,
					skippedKeys = read.skippedKeys.size,
					errors = read.errors,
					message = msg
				)
			} catch (e: Exception) {
				logE(BACKUP_TAG, e) { "DataStore migration failed" }
				MigrationResult.failure(e.message ?: "Unknown error")
			}
		}

		private fun archiveLegacyFile() {
			val file = migrator.legacyFile(ctx)
			if (!file.exists()) return
			val backup = File(file.parentFile, file.name + ".migrated")
			val renamed = !backup.exists() && file.renameTo(backup)
			if (!renamed && !backup.exists()) {
				logW(BACKUP_TAG) { "Could not rename legacy datastore file: ${file.absolutePath}" }
			}
		}
	}
