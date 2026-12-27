package org.elnix.dragonlauncher.ui.settings.behavior

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.ui.base.asState
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.shared.ui.dragon.expandable.ExpandableSection
import io.github.elnix90.shared.ui.dragon.expandable.rememberExpandableSection
import io.github.elnix90.shared.ui.dragon.generic.ActionSelectorRow
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.SettingAction
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.model.enumsui.toggle.LockMethod.Device
import org.elnix.dragonlauncher.base.model.enumsui.toggle.LockMethod.None
import org.elnix.dragonlauncher.base.model.enumsui.toggle.LockMethod.Pattern
import org.elnix.dragonlauncher.base.model.enumsui.toggle.LockMethod.Pin
import org.elnix.dragonlauncher.base.model.serializables.GlobalDraggingMode
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.settings.stores.map.BehaviorSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.PrivateSettingsStore
import org.elnix.dragonlauncher.ui.components.BetaVersionType
import org.elnix.dragonlauncher.ui.components.BetaVersionWarning
import org.elnix.dragonlauncher.ui.compositionslocals.LocalNavigator
import org.elnix.dragonlauncher.ui.dialogs.security.LockMethodDialog
import org.elnix.dragonlauncher.ui.dialogs.security.SecretUnlockButton
import org.elnix.dragonlauncher.ui.helpers.SettingActionSelector
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsItem
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold

@SuppressLint("LocalContextGetResourceValueCall")
@SettingScreen(NavigationRoute.Behavior::class)
@Composable
fun BehaviorTab(
	viewModel: BehaviorTabViewModel
) {
	val ctx = LocalContext.current
	val navigator = LocalNavigator.current
	val scope = rememberCoroutineScope()

	val leftPadding by BehaviorSettingsStore.leftPadding.asState()
	val rightPadding by BehaviorSettingsStore.rightPadding.asState()
	val topPadding by BehaviorSettingsStore.topPadding.asState()
	val bottomPadding by BehaviorSettingsStore.bottomPadding.asState()

	val lockMethod by PrivateSettingsStore.lockMethod.asState()
	val superWarningModeEnabled = lockMethod != None

	val superWarningState =
		rememberExpandableSection(
			title = R.string.super_warning_mode,
			description = R.string.super_warning_mode_desc,
			icon = R.drawable.lock,
			enabled = superWarningModeEnabled
		)

	val globalDraggingMode by viewModel.globalDraggingMode.asState()
	val showPaddingBox by viewModel.showPaddingBox.asState()
	val showSecretButtonBox by viewModel.showSecretButtonBox.asState()
	var showLockMethodPicker by viewModel.showLockMethodPicker

	Box {
		SettingsScaffold(
			title = stringResource(R.string.behavior),
			helpText = stringResource(R.string.behavior_help),
			helpUrl = SettingsDocs.BEHAVIOR,
			resetText = stringResource(R.string.reset_behavior_tab),
			onReset = {
				scope.launch {
					BehaviorSettingsStore.resetAll(ctx)
				}
			}
		) {
			DragonSettingsGroup(R.string.action_settings) {
				SettingAction(
					title = R.string.back_action,
					description = R.string.back_action_desc,
					icon = R.drawable.back
				) {
					SettingActionSelector(BehaviorSettingsStore.backAction)
				}
				SettingAction(
					title = R.string.double_click_action,
					description = R.string.double_click_action_desc,
					icon = R.drawable.animation
				) {
					SettingActionSelector(BehaviorSettingsStore.doubleClickAction)
				}
				SettingAction(
					title = R.string.home_action,
					description = R.string.home_action_desc,
					icon = R.drawable.home
				) {
					SettingActionSelector(BehaviorSettingsStore.homeAction)
				}
			}

			BetaVersionWarning(BetaVersionType.Feature)
			DragonSettingsGroup(R.string.nests_settings) {
				SettingAction(
					title = R.string.global_dragging_mode,
					description = R.string.global_dragging_mode_desc,
					icon = R.drawable.nest_icon
				) {
					ActionSelectorRow(
						options = GlobalDraggingMode.DraggingModeList,
						selected = globalDraggingMode,
						label = stringResource(R.string.global_dragging_mode),
						icon = R.drawable.nest_icon,
						optionLabel = { stringResource(it.title) },
						optionDesc = { stringResource(it.description) },
						switchEnabled = false,
						resetEnabled = globalDraggingMode != GlobalDraggingMode.Normal,
						toggled = null,
						onReset = { viewModel.setDraggingMode(null) }
					) { viewModel.setDraggingMode(it) }
				}

				SettingsItem(
					title = R.string.configure_dragging_mode,
					icon = R.drawable.settings,
					enabled = globalDraggingMode is GlobalDraggingMode.Fixed
				) {
					navigator.navigate(NavigationRoute.GlobalDraggingModeSetup)
				}
			}

			DragonSettingsGroup(R.string.common_settings) {
				Setting(BehaviorSettingsStore.keepScreenOn)
				Setting(BehaviorSettingsStore.lockOrientation)
				Setting(BehaviorSettingsStore.disableHapticFeedbackGlobally)
				Setting(BehaviorSettingsStore.promptForShortcutsWhenAddingApp)
				Setting(BehaviorSettingsStore.openRootNestEachTime)
				Setting(BehaviorSettingsStore.createLiveNestByDefaultWhenCreatingOpenCircleNestPoint)
				Setting(BehaviorSettingsStore.offScreenTimeout)
				Setting(BehaviorSettingsStore.enableUsageStats) {
					if (!it) viewModel.onDisableUsageState()
				}
			}

			DragonSettingsGroup(R.string.padding) {
				SwitchRow(
					state = showPaddingBox,
					title = R.string.show_padding_box,
					icon = R.drawable.visibility
				) { viewModel.showPaddingBox.value = it }

				Setting(BehaviorSettingsStore.rightPadding)
				Setting(BehaviorSettingsStore.leftPadding)
				Setting(BehaviorSettingsStore.topPadding)
				Setting(BehaviorSettingsStore.bottomPadding)
			}

			DragonSettingsGroup(R.string.security) {
				SettingsItem(
					title = R.string.lock_method,
					description =
						when (lockMethod) {
							None -> R.string.lock_none
							Pin -> R.string.lock_pin
							Device -> R.string.lock_device_unlock
							Pattern -> R.string.pattern
						},
					icon = R.drawable.lock
				) { showLockMethodPicker = true }

				Setting(BehaviorSettingsStore.secretUnlockButton, enabled = lockMethod != None) { viewModel.enableSecretButton() }

				ExpandableSection(superWarningState) {
					Setting(
						setting = BehaviorSettingsStore.superWarningMode,
						enabled = superWarningModeEnabled
					)

					Setting(
						setting = BehaviorSettingsStore.vibrateOnError,
						enabled = superWarningModeEnabled
					)

					Setting(
						setting = BehaviorSettingsStore.alarmSound,
						enabled = superWarningModeEnabled
					)

					Setting(
						setting = BehaviorSettingsStore.metalPipesSound,
						enabled = superWarningModeEnabled
					)

					Setting(
						setting = BehaviorSettingsStore.superWarningModeSound,
						enabled = superWarningModeEnabled
					)
				}
			}
		}

		if (showSecretButtonBox) {
			SecretUnlockButton(false)
		}
	}

	if (showPaddingBox) {
		Canvas(Modifier.fillMaxSize()) {
			drawRect(
				color = Color(0x40FF0000),
				topLeft =
					Offset(
						leftPadding.toFloat(),
						topPadding.toFloat()
					),
				size =
					Size(
						size.width - leftPadding - rightPadding.toFloat(),
						size.height - topPadding - bottomPadding.toFloat()
					)
			)
		}
	}

	if (showLockMethodPicker) {
		LockMethodDialog { showLockMethodPicker = false }
	}
}
