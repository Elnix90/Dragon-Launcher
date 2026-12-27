package org.elnix.dragonlauncher.ui.settings.backup

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.core.stores.SettingsStore
import io.github.elnix90.logging.logE
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.text.TextWithDescription
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.SettingAction
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.BACKUP_TAG
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.utils.DateUtils
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.getFilePathFromUri
import org.elnix.dragonlauncher.ktx.showToast
import org.elnix.dragonlauncher.models.BackupViewModel
import org.elnix.dragonlauncher.settings.backupableStores
import org.elnix.dragonlauncher.settings.stores.map.BackupSettingsStore
import org.elnix.dragonlauncher.settings.toSettingsStoreList
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.dialogs.importexport.ExportDialog
import org.elnix.dragonlauncher.ui.dialogs.importexport.SelectedActionRow
import org.elnix.dragonlauncher.ui.dialogs.importexport.StoreItemsNotScrollable
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsItem
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.remembers.rememberAutoBackupLauncher
import org.elnix.dragonlauncher.ui.remembers.rememberSettingsExportLauncher
import kotlin.time.Duration.Companion.seconds

@SuppressLint("LocalContextGetResourceValueCall")
@SettingScreen(NavigationRoute.Backup::class)
@Composable
fun BackupTab(backupViewModel: BackupViewModel = activityViewModel()) {
	val ctx = LocalContext.current
	val scope = rememberCoroutineScope()

	val autoBackupEnabled by BackupSettingsStore.autoBackupEnabled.asState()
	val autoBackupUriString by BackupSettingsStore.autoBackupUri.asState()
	val backupStores by BackupSettingsStore.backupStores.asState()

	val snapshotStateMapStores =
		remember(backupStores) {
			val settingStoreList = backupStores.toSettingsStoreList()
			mutableStateMapOf<SettingsStore<*, *>, Boolean>().apply {
				backupableStores.forEach { put(it, backupStores.isEmpty() || it in settingStoreList) }
			}
		}

	val autoBackupUri: Uri? = autoBackupUriString.takeIf { it.isNotEmpty() }?.toUri()

	val backupPath: String? =
		autoBackupUri?.let { uri ->
			ctx.getFilePathFromUri(uri)
		}

	var selectedStoresForExport by remember { mutableStateOf(setOf<SettingsStore<*, *>>()) }
	var showExportDialog by remember { mutableStateOf(false) }

	val settingsExportLauncher = rememberSettingsExportLauncher(selectedStoresForExport)
	val autoBackupLauncher = rememberAutoBackupLauncher()

	SettingsScaffold(
		title = ctx.getString(R.string.backup),
		onExit = {
			val allSelected = snapshotStateMapStores.count { it.value } == backupableStores.size
			val final =
				if (allSelected) {
					null
				} else {
					snapshotStateMapStores
						.filter { it.value }
						.keys
						.mapTo(mutableSetOf()) { it.name }
				}
			backupViewModel.backupService.saveBackupStores(final)
		},
		helpText = ctx.getString(R.string.backup_restore_text),
		helpUrl = SettingsDocs.BACKUP,
		resetText = stringResource(R.string.reset_backup_tab),
		onReset = { backupViewModel.backupService.resetBackupStores() }
	) {
		Row(
			Modifier.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(20.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			SettingAction(
				title = R.string.export_settings,
				description = R.string.export_settings_desc,
				icon = R.drawable.cloud_upload
			) {
				BackupButton(
					icon = icon!!,
					text = title,
					color = MaterialTheme.colorScheme.secondary
				) { showExportDialog = true }
			}

			SettingAction(
				title = R.string.import_settings,
				description = R.string.import_settings_desc,
				icon = R.drawable.download
			) {
				ImportBackupButton {
					BackupButton(
						icon = R.drawable.download,
						text = R.string.import_settings,
						color = MaterialTheme.colorScheme.tertiary,
						onClick = it
					)
				}
			}
		}

		DragonSettingsGroup(R.string.automatic_backups) {
			Setting(BackupSettingsStore.autoBackupEnabled) {
				// If the user disabled the backup, also remove the uri
				if (!it) {
					scope.launch {
						BackupSettingsStore.autoBackupUri.reset(ctx)
					}
				}
			}

			TextWithDescription(
				text = stringResource(R.string.backup_location),
				description = backupPath ?: stringResource(R.string.backup_location_unset),
				modifier = Modifier.dragonSettingGroup()
			)
			SettingAction(
				title = R.string.backup_location,
				description = R.string.backup_location_desc,
				icon = R.drawable.folder_open
			) {
				DragonButton(
					onClick = { autoBackupLauncher.launch("dragonlauncher-auto-backup.json") }
				) {
					Text(stringResource(R.string.backup_location_desc))
				}
			}

			SettingsItem(
				title = R.string.open_backup_file,
				icon = R.drawable.open_in_new,
				enabled = autoBackupEnabled && backupPath != null,
				onClick = {
					autoBackupUri.let { uri ->
						val intent =
							Intent(Intent.ACTION_VIEW).apply {
								setDataAndType(uri, "application/json")
								flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
							}
						try {
							ctx.startActivity(
								Intent.createChooser(
									intent,
									"Open backup file"
								)
							)
						} catch (e: Exception) {
							ctx.showToast("Failed to open backup (probably no app available)")
							logE(BACKUP_TAG, e) { "Failed to open backup (probably no app available)" }
						}
					}
				}
			)

			var hasTriggeredManualAutoBackup by remember { mutableStateOf(false) }
			LaunchedEffect(hasTriggeredManualAutoBackup) {
				if (hasTriggeredManualAutoBackup) {
					delay(10.seconds)
					hasTriggeredManualAutoBackup = false
				}
			}

			SettingsItem(
				title = R.string.trigger_backup,
				icon = R.drawable.reset,
				enabled = autoBackupEnabled && backupPath != null && !hasTriggeredManualAutoBackup,
				onClick = {
					backupViewModel.backupService.commandBackup()
					ctx.showToast(ctx.getString(R.string.backup_triggered))
					hasTriggeredManualAutoBackup = true
				}
			)
		}

		AnimatedVisibility(autoBackupEnabled) {
			DragonSettingsGroup(R.string.auto_backup_stores) {
				SelectedActionRow(snapshotStateMapStores)
				StoreItemsNotScrollable(snapshotStateMapStores)
			}
		}
	}

	if (showExportDialog) {
		ExportDialog(
			onDismiss = { showExportDialog = false },
			onConfirm = { selectedStores ->
				showExportDialog = false
				selectedStoresForExport = selectedStores
				settingsExportLauncher.launch("backup-${DateUtils.nowFormattedDateTime()}.json")
			}
		)
	}
}

@Composable
private fun RowScope.BackupButton(
	@DrawableRes
	icon: Int,
	@StringRes
	text: Int,
	color: Color,
	onClick: () -> Unit
) {
	Column(
		modifier = Modifier
			.weight(1f)
			.aspectRatio(1f)
			.padding(12.dp)
			.clip(MaterialTheme.shapes.large)
			.background(color)
			.clickable(onClick = onClick),
		verticalArrangement = Arrangement.Center,
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Icon(
			painter = painterResource(icon),
			contentDescription = stringResource(text),
			modifier = Modifier
				.size(40.dp)
		)

		Spacer(5.dp)
		Text(
			text = stringResource(text),
			style = MaterialTheme.typography.labelLargeEmphasized
		)
	}
}
