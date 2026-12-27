package org.elnix.dragonlauncher.ui.settings.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.shared.ui.dragon.components.ValidateCancelButtons
import io.github.elnix90.ui.SettingAction
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.permissions.PermissionGroup
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold

@SettingScreen(NavigationRoute.Permissions::class)
@Composable
fun PermissionsTab(
	viewModel: PermissionsViewModel
) {
	var showAccessibilityDialog by viewModel.showAccessibilityDialog

	SettingsScaffold(
		title = stringResource(R.string.permissions),
		helpText = stringResource(R.string.permissions_help),
		helpUrl = SettingsDocs.PERMISSIONS,
		onReset = null,
		resetText = null
	) {
		DragonSettingsGroup {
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
	}

	if (showAccessibilityDialog) {
		AccessibilityDisclosureDialog({
			viewModel.requestPermission(PermissionGroup.Accessibility)
		}) { showAccessibilityDialog = false }
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AccessibilityDisclosureDialog(
	onAccept: () -> Unit,
	onDismiss: () -> Unit
) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = {
			Text(
				text = stringResource(id = R.string.accessibility),
				style = MaterialTheme.typography.titleLargeEmphasized
			)
		},
		icon = {
			Box(
				contentAlignment = Alignment.Center,
				modifier =
					Modifier
						.size(48.dp)
						.background(
							color = MaterialTheme.colorScheme.errorContainer,
							shape = MaterialShapes.Pill.toShape()
						)
			) {
				Icon(
					painter = painterResource(R.drawable.warning),
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onErrorContainer
				)
			}
		},
		text = {
			Text(stringResource(R.string.accessibility_service_disclosure))
		},
		confirmButton = {
			ValidateCancelButtons(
				confirmText = stringResource(R.string.accept),
				cancelText = stringResource(R.string.cancel),
				onCancel = onDismiss
			) {
				onAccept()
				onDismiss()
			}
		}
	)
}
