package org.elnix.dragonlauncher.migration

/**
 * Outcome of a settings migration.
 */
data class MigrationResult(
	val success: Boolean,
	val migratedKeys: Int = 0,
	val skippedKeys: Int = 0,
	val errors: List<String> = emptyList(),
	val message: String = ""
) {
	companion object {
		fun success(migrated: Int, skipped: Int = 0): MigrationResult =
			MigrationResult(
				success = true,
				migratedKeys = migrated,
				skippedKeys = skipped,
				message = "Migrated: $migrated keys, skipped: $skipped"
			)

		fun failure(error: String, errors: List<String> = listOf(error)): MigrationResult =
			MigrationResult(
				success = false,
				errors = errors,
				message = "Migration failed: $error"
			)
	}
}
