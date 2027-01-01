package org.elnix.dragonlauncher.models

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.migration.MigrationResult
import org.elnix.dragonlauncher.migration.SettingsMigrationService
import javax.inject.Inject

@Stable
@HiltViewModel
class SettingsMigrationViewModel
	@Inject
	constructor(
		private val migrationService: SettingsMigrationService
	) : ViewModel() {
		val migrationResult = mutableStateOf<MigrationResult?>(null)

		suspend fun isMigrationNeeded(): Boolean = migrationService.isMigrationNeeded()

		fun attemptAutoMigration() {
			viewModelScope.launch {
				migrationResult.value = migrationService.attemptAutoMigration()
			}
		}

		fun clearResult() {
			migrationResult.value = null
		}
	}
