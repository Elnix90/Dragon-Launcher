package org.elnix.dragonlauncher.ui.welcome

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.runtime.asState
import io.github.elnix90.runtime.asStateNull
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.SettingAction
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.permissions.PermissionGroup
import org.elnix.dragonlauncher.settings.stores.map.BackupSettingsStore
import org.elnix.dragonlauncher.ui.remembers.rememberAutoBackupLauncher
import org.elnix.dragonlauncher.ui.settings.permissions.AccessibilityDisclosureDialog

@SettingScreen(NavigationRoute.Welcome::class)
@Composable
fun WelcomePageSettings(viewModel: WelcomeViewModel) {
	val ctx = LocalContext.current
	var showAccessibilityDialog by viewModel.showAccessibilityDialog

	WelcomePagerHeader {
		DragonSettingsGroup(
			title = R.string.permissions,
			icon = R.drawable.encrypted
		) {
			viewModel.states.forEach { (group, state) ->
				val granted by state.collectAsState()

				SettingAction(
					title = group.title,
					description = group.description,
					icon = group.icon
				) {
					SwitchRow(
						state = granted,
						title = group.title,
						description = group.description,
						icon = group.icon
					) {
						when (group) {
							PermissionGroup.Accessibility -> {
								showAccessibilityDialog = true
							}

							else -> {
								viewModel.requestPermission(group)
							}
						}
					}
				}
			}
		}

		Spacer(60.dp)

		DragonSettingsGroup(
			title = R.string.backup,
			icon = R.drawable.cloud_upload
		) {
			val scope = rememberCoroutineScope()

			Setting(BackupSettingsStore.autoBackupEnabled) {
				// If the user disabled the backup, also remove the uri
				if (!it) {
					scope.launch {
						BackupSettingsStore.autoBackupUri.reset(ctx)
					}
				}
			}

			val autoBackupEnabled by BackupSettingsStore.autoBackupEnabled.asState()
			val autoBackupUriString by BackupSettingsStore.autoBackupUri.asStateNull()
			val autoBackupUri = autoBackupUriString?.toUri()

			val autoBackupLauncher = rememberAutoBackupLauncher()

			DragonButton(
				enabled = autoBackupEnabled,
				onClick = {
					autoBackupLauncher.launch("dragonlauncher-auto-backup.json")
				}
			) {
				Text(
					text =
						if (autoBackupUri != null) {
							stringResource(R.string.choose_a_auto_backup_file)
						} else {
							stringResource(R.string.open_default_launcher_settings)
						}
				)
			}
		}
	}

	if (showAccessibilityDialog) {
		AccessibilityDisclosureDialog({
			viewModel.requestPermission(PermissionGroup.Accessibility)
		}) { showAccessibilityDialog = false }
	}
}
