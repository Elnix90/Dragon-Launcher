package org.elnix.dragonlauncher.ui.settings.debug

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.system.Os.kill
import androidx.activity.ComponentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.elnix90.annotations.SettingHidden
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.theme.AppObjectsColors
import io.github.elnix90.shared.ui.base.animation.Icon
import io.github.elnix90.shared.ui.base.animation.rememberAnimatedIcon
import io.github.elnix90.shared.ui.base.asState
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonGroupScope
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.expandable.ExpandableSection
import io.github.elnix90.shared.ui.dragon.expandable.rememberExpandableSection
import io.github.elnix90.shared.ui.dragon.text.TextWithDescription
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.TextRow
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.utils.CopyPasteUtils.copyToClipboard
import org.elnix.dragonlauncher.base.utils.LifecycleUtils
import org.elnix.dragonlauncher.base.utils.VersionsUtils.BuildType
import org.elnix.dragonlauncher.base.utils.VersionsUtils.getBuildType
import org.elnix.dragonlauncher.base.utils.detectSystemLauncher
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.getCurrentSignatures
import org.elnix.dragonlauncher.ktx.hashSignature
import org.elnix.dragonlauncher.ktx.showToast
import org.elnix.dragonlauncher.models.SecurityViewModel
import org.elnix.dragonlauncher.settings.AllStores
import org.elnix.dragonlauncher.settings.stores.map.DebugSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.PrivateSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.UiSettingsStore
import org.elnix.dragonlauncher.timer.AppTimerService
import org.elnix.dragonlauncher.timer.OverlayReminderService
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.dialogs.OverlayPermissionDialog
import org.elnix.dragonlauncher.ui.helpers.settings.RouteItem
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.warning.GoogleWarningManager
import org.elnix.dragonlauncher.usagestats.UsageStats

@SettingScreen(NavigationRoute.Debug::class)
@SettingHidden
@Composable
fun DebugTab(
	viewModel: DebugTabViewModel,
	securityViewModel: SecurityViewModel = activityViewModel()
) {
	val ctx = LocalContext.current
	val focusManager = LocalFocusManager.current

	val scope = rememberCoroutineScope()

	val storeResetSectionState =
		rememberExpandableSection(
			R.string.store_reset,
			description = R.string.store_reset,
			icon = R.drawable.delete_forever
		)

	var packageResult by viewModel.packageResult
	var showOverlayPermissionDialog by viewModel.showOverlayPermissionDialog
	var packageQuery by viewModel.packageQuery
	var customSystemPackage by viewModel.customSystemPackage
	val usageStats by viewModel.usageStats.collectAsState()

	SettingsScaffold(
		title = stringResource(R.string.debug),
		helpText = stringResource(R.string.debug_help),
		helpUrl = SettingsDocs.DEBUG,
		onReset = null,
		resetText = null
	) {
		DragonSettingsGroup { Setting(DebugSettingsStore.debugEnabled) }

		DragonSettingsGroup(R.string.more) {
			RouteItem(NavigationRoute.Logs)
			RouteItem(NavigationRoute.SettingsJson)
		}

		DragonSettingsGroup(R.string.ui_flow_and_debug) {
			DragonButton(
				onClick = {
					scope.launch {
						PrivateSettingsStore.lastSeenVersionCodeWhatsNew.set(ctx, 1)
					}
				}
			) {
				Text(text = "Show What's New sheet")
			}

			Setting(PrivateSettingsStore.hasSeenWelcomeScreen)

			Setting(DebugSettingsStore.forceAppLanguageSelector)
			Setting(PrivateSettingsStore.hideBetaVersionWarning)
			Setting(PrivateSettingsStore.showSetDefaultLauncherBanner)
			Setting(PrivateSettingsStore.showReselectBackupBanner)
			Setting(DebugSettingsStore.showFps)

			DragonButton(
				onClick = {
					scope.launch {
						PrivateSettingsStore.lastSeenVersionCodeGoogleLockdownWarning.set(ctx, 0)
						DebugSettingsStore.showGoogleLockDownWarning.reset(ctx)
					}
					GoogleWarningManager.updateWarningDialog(true)
				}
			) {
				Text(text = "Show Google lockdown warning")
			}
			Setting(DebugSettingsStore.showGoogleLockDownWarning)
			Setting(DebugSettingsStore.showSpecialActions)
			Setting(UiSettingsStore.doNotRemindMeAgainPinLockWarning)
		}

		DragonSettingsGroup(R.string.debug_infos) {
			Setting(DebugSettingsStore.mainScreenDebugInfos)
			Setting(DebugSettingsStore.nestDebugInfo)
			Setting(DebugSettingsStore.nestDebugOverlay)
//            Setting(DebugSettingsStore.cachesDebugOverlay)
			Setting(DebugSettingsStore.settingsDebugInfo)
			Setting(DebugSettingsStore.widgetsDebugInfo)
			Setting(DebugSettingsStore.workspacesDebugInfo)
		}

		DragonSettingsGroup(R.string.package_search) {
			val animatedIcon = rememberAnimatedIcon()

			fun searchPackage() {
				packageResult =
					try {
						val info = ctx.packageManager.getPackageInfo(packageQuery.trim(), 0)
						animatedIcon.setSuccess()
						buildString {
							appendLine("Package: ${info.packageName}")

							val versionCode =
								if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
									info.longVersionCode
								} else {
									@Suppress("DEPRECATION")
									info.versionCode
								}
							appendLine("Version: ${info.versionName} ($versionCode)")

							appendLine("Enabled: ${info.applicationInfo?.enabled ?: "unknown"}")
							appendLine("Data Dir: ${info.applicationInfo?.dataDir ?: "unknown"}")
						}
					} catch (e: Exception) {
						animatedIcon.setError()
						"Not found or error: $e"
					}
			}

			TextField(
				value = packageQuery,
				onValueChange = { packageQuery = it },
				placeholder = { Text("Search package") },
				colors =
					AppObjectsColors.outlinedTextFieldColors(
						removeBorder = true
					),
				shape = CircleShape,
				modifier = Modifier.dragonSettingGroup(),
				singleLine = true,
				keyboardOptions =
					KeyboardOptions(
						imeAction = ImeAction.Done
					),
				keyboardActions =
					KeyboardActions(
						onDone = {
							searchPackage()
							focusManager.clearFocus()
						}
					),
				trailingIcon = {
					animatedIcon.Icon(
						defaultIcon = R.drawable.search,
						enabled = packageQuery.isNotEmpty()
					) {
						focusManager.clearFocus()
						searchPackage()
					}
				}
			)

			packageResult?.let {
				Text(
					text = it,
					style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.dragonSettingGroup()
				)
			}
		}

		DragonSettingsGroup(R.string.accessibility) {
			Setting(DebugSettingsStore.useAccessibilityInsteadOfContextToExpandActionPanel)
			Setting(DebugSettingsStore.autoRaiseDragonOnSystemLauncher)
		}

		DragonSettingsGroup(R.string.system) {
			val animatedIcon = rememberAnimatedIcon()

			fun setSystemPackage() {
				scope.launch {
					DebugSettingsStore.systemLauncherPackageName.set(ctx, customSystemPackage)
				}
				animatedIcon.setSuccess()
			}

			val systemLauncherPackageNameSetting by DebugSettingsStore.systemLauncherPackageName.asState()
			val systemLauncherPackageName = remember { ctx.detectSystemLauncher() }

			val setButtonEnabled = systemLauncherPackageName != systemLauncherPackageNameSetting
			DragonButton(
				onClick = {
					scope.launch {
						DebugSettingsStore.systemLauncherPackageName.set(ctx, systemLauncherPackageName)
					}
				},
				enabled = setButtonEnabled
			) {
				AnimatedContent(setButtonEnabled) {
					Row(
						verticalAlignment = Alignment.CenterVertically
					) {
						if (it) {
							Icon(
								painter = painterResource(R.drawable.save),
								contentDescription = null,
								tint = MaterialTheme.colorScheme.onPrimary
							)
							Spacer(5.dp)
							Text("Set Detected Launcher")
						} else {
							Icon(
								painter = painterResource(R.drawable.check),
								contentDescription = null,
								tint = MaterialTheme.colorScheme.primary
							)
							Spacer(5.dp)
							Text("Detected In use!")
						}
					}
				}
			}

			TextWithDescription(
				text = "Detected system launcher:",
				description = systemLauncherPackageName ?: "unknown",
				modifier = Modifier.dragonSettingGroup()
			)

			TextField(
				value = customSystemPackage,
				onValueChange = { customSystemPackage = it },
				placeholder = { Text("System launcher package") },
				colors =
					AppObjectsColors.outlinedTextFieldColors(
						removeBorder = true
					),
				shape = CircleShape,
				modifier = Modifier.dragonSettingGroup(),
				singleLine = true,
				keyboardOptions =
					KeyboardOptions(
						imeAction = ImeAction.Done
					),
				keyboardActions =
					KeyboardActions(
						onDone = {
							setSystemPackage()
							focusManager.clearFocus()
						}
					),
				trailingIcon = {
					animatedIcon.Icon(
						defaultIcon = R.drawable.search,
						enabled = customSystemPackage.isNotEmpty()
					) {
						setSystemPackage()
						focusManager.clearFocus()
					}
				}
			)
		}

		DragonSettingsGroup(R.string.test_overlays) {
			DragonButton(
				onClick = {
					if (!Settings.canDrawOverlays(ctx)) {
						showOverlayPermissionDialog = true
						ctx.showToast("Overlay permission not granted")
						return@DragonButton
					}
					OverlayReminderService.show(
						ctx = ctx,
						appName = "(Fuck) TikTok",
						sessionTime = "15 min",
						todayTime = "42 min",
						remainingTime = "10 min",
						hasLimit = true,
						mode = "reminder"
					)
				}
			) {
				Text(text = "Test: Reminder overlay")
			}

			DragonButton(
				onClick = {
					if (!Settings.canDrawOverlays(ctx)) {
						showOverlayPermissionDialog = true
						ctx.showToast("Overlay permission not granted")
						return@DragonButton
					}
					OverlayReminderService.show(
						ctx = ctx,
						appName = "(Fuck) TikTok",
						sessionTime = "25 min",
						todayTime = "58 min",
						remainingTime = "5 min",
						hasLimit = true,
						mode = "time_warning"
					)
				}
			) {
				Text(text = "Test: Limit overlay")
			}

			val hasNotificationsPermission by viewModel.notificationsPermissions.collectAsState()
			DragonButton(
				onClick = {
					if (hasNotificationsPermission) {
						AppTimerService.sendTestReminderNotification(ctx)
					} else {
						viewModel.requestNotificationsPermission()
					}
				}
			) {
				Text(text = "Test: Reminder notification")
			}
		}

		DragonSettingsGroup(R.string.signatures) {
			CompositionLocalProvider(
				LocalTextStyle provides MaterialTheme.typography.labelMediumEmphasized.copy(
					fontFamily = FontFamily.Monospace
				)
			) {
				Signature(Constants.Signatures.DRAGON_LAUNCHER_SIGNATURE_HASH, "Expected")

				val signatures = ctx.getCurrentSignatures()
				signatures.forEachIndexed { idx, chunk ->
					val hash = hashSignature(chunk)
					Signature(hash, "N°${idx + 1}")
				}
			}
		}

		DragonSettingsGroup(R.string.usage_stats_title) {
			Button(
				onClick = viewModel::resetUsageStats
			) {
				Text("Reset usage stats")
			}
			val signatureMatched by securityViewModel.signatureMatched.asState()

			// Only display the editor on the version I only can build, to make it harder for cheaters.
			// Still have that data on the backups, but it will maybe reduce a bit, and I want to keep
			// it from there to allow people to easily switch phones
			if (signatureMatched && ctx.getBuildType() == BuildType.debug) {
				UsageStatsEditor(
					stats = usageStats,
					onUpdate = viewModel::replaceUsageStats
				)
			}
		}

		DragonSettingsGroup(R.string.risky) {
			DragonButton(
				onClick = {
					@Suppress("DIVISION_BY_ZERO")
					5 / 0
				}
			) { Text(text = "What is 5 / 0? \uD83E\uDD2F") }

			DragonButton(onClick = { LifecycleUtils.closeApp(ctx as ComponentActivity) }) { Text("Close app (gently)") }
			DragonButton(onClick = { kill(9, 9) }) { Text("☠\uFE0F Kill Process") }
		}

		DragonSettingsGroup(R.string.dangerous_actions) {
			DragonButton(
				onClick = {
					ctx.startActivity(
						Intent(Intent.ACTION_DELETE).apply {
							data = "package:${ctx.packageName}".toUri()
						}
					)
				}
			) { Text("☠\uFE0F Uninstall Launcher") }

			Setting(DebugSettingsStore.useAppEvenIfSignatureIsNotMatched)

			ExpandableSection(storeResetSectionState) {
				AllStores.forEach { store ->
					DragonButton(
						onClick = { scope.launch { store.resetAll(ctx) } },
						isCancel = true
					) {
						Text("Reset ${store.name}")
					}
				}
			}
		}
	}

	if (showOverlayPermissionDialog) {
		OverlayPermissionDialog { showOverlayPermissionDialog = false }
	}
}

@Composable
private fun DragonGroupScope.UsageStatsEditor(
	stats: UsageStats,
	onUpdate: (UsageStats) -> Unit
) {
	fun update(
		value: String?,
		update: (UsageStats, Long) -> UsageStats
	) {
		val parsed = value?.toLongOrNull()?.takeIf { it >= 0 } ?: if (value.isNullOrBlank()) 0L else return
		onUpdate(update(stats, parsed))
	}

	TextRow(
		currentValue = stats.appLaunches.toString(),
		defaultValue = "0",
		label = "Apps opened",
		placeHolder = "0",
		onFinish = { value ->
			update(value) { current, parsed ->
				if (parsed >= current.appLaunchesFromDrag) current.copy(appLaunches = parsed) else current
			}
		}
	)
	TextRow(
		currentValue = stats.appLaunchesFromDrag.toString(),
		defaultValue = "0",
		label = "Apps opened by drag",
		placeHolder = "0",
		onFinish = { value ->
			update(value) { current, parsed ->
				if (parsed <= current.appLaunches) current.copy(appLaunchesFromDrag = parsed) else current
			}
		}
	)
	TextRow(
		currentValue = stats.nestOpens.toString(),
		defaultValue = "0",
		label = "Nests opened",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(nestOpens = parsed) } }
	)
	TextRow(
		currentValue = stats.liveNestEntries.toString(),
		defaultValue = "0",
		label = "Live nest entries",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(liveNestEntries = parsed) } }
	)
	TextRow(
		currentValue = stats.deepestLiveNestDepth.toString(),
		defaultValue = "0",
		label = "Deepest live nest",
		placeHolder = "0",
		onFinish = {
			val parsed = it?.toIntOrNull()?.takeIf { value -> value >= 0 } ?: if (it.isNullOrBlank()) 0 else return@TextRow
			onUpdate(stats.copy(deepestLiveNestDepth = parsed))
		}
	)
	TextRow(
		currentValue = stats.appDrawerOpens.toString(),
		defaultValue = "0",
		label = "App drawer opens",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(appDrawerOpens = parsed) } }
	)
	TextRow(
		currentValue = stats.completedDrags.toString(),
		defaultValue = "0",
		label = "Completed drags",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(completedDrags = parsed) } }
	)
	TextRow(
		currentValue = stats.totalDragDistanceDp.toString(),
		defaultValue = "0",
		label = "Drag distance (dp)",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(totalDragDistanceDp = parsed) } }
	)
	TextRow(
		currentValue = stats.totalDragTurnDegrees.toString(),
		defaultValue = "0",
		label = "Turn degrees",
		placeHolder = "0",
		onFinish = { update(it) { current, parsed -> current.copy(totalDragTurnDegrees = parsed) } }
	)
}

@Composable
private fun DragonGroupScope.Signature(
	hash: String,
	leftText: String? = null
) {
	val ctx = LocalContext.current

	Row(
		modifier = Modifier.dragonSettingGroup {
			clickable { ctx.copyToClipboard(hash) }
		},
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(5.dp)
	) {
		leftText?.let {
			Text(
				text = leftText,
				modifier = Modifier.weight(1f)
			)
		}

		CompositionLocalProvider(
			LocalTextStyle provides MaterialTheme.typography.labelMediumEmphasized.copy(
				fontFamily = FontFamily.Monospace
			)
		) {
			val upper = hash.uppercase()
			val hashSize = hash.length
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier.weight(2f)
			) {
				upper.chunked(hashSize / 4).forEach {
					Text(it.chunked(2).joinToString(":"))
				}
			}
		}
	}
}
