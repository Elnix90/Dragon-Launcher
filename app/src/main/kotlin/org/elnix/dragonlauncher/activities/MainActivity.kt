package org.elnix.dragonlauncher.activities

import android.annotation.SuppressLint
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.elnix90.logging.logD
import io.github.elnix90.logging.logE
import io.github.elnix90.logging.logI
import io.github.elnix90.logging.logW
import io.github.elnix90.runtime.asState
import io.github.elnix90.shared.ui.base.compositionlocals.LocalDisableHapticFeedbackGlobally
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import org.elnix.dragonlauncher.TAG
import org.elnix.dragonlauncher.WIDGET_TAG
import org.elnix.dragonlauncher.base.WidgetHostProvider
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.theme.AmoledDragonColorScheme
import org.elnix.dragonlauncher.base.utils.VersionsUtils.getVersionCode
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.showToast
import org.elnix.dragonlauncher.models.AppLifecycleViewModel
import org.elnix.dragonlauncher.models.BackupViewModel
import org.elnix.dragonlauncher.models.DragonLogViewModel
import org.elnix.dragonlauncher.models.SettingsMigrationViewModel
import org.elnix.dragonlauncher.models.WidgetsViewModel
import org.elnix.dragonlauncher.settings.AllStores
import org.elnix.dragonlauncher.settings.stores.map.BehaviorSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.LanguageSettingsStore
import org.elnix.dragonlauncher.settings.stores.map.PrivateSettingsStore
import org.elnix.dragonlauncher.theme.DragonLauncherTheme
import org.elnix.dragonlauncher.ui.MainAppUi
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.dialogs.CrashScreen
import org.elnix.dragonlauncher.ui.dialogs.MigrationDialog
import org.elnix.dragonlauncher.ui.widgets.LauncherWidgetHolder
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainActivity :
	FragmentActivity(),
	WidgetHostProvider {
	// Loads the logging system, do not remove, or you won't have any logs!
	@Suppress("unused")
	val dragonLogViewModel: DragonLogViewModel by viewModels()

	val widgetsViewModel: WidgetsViewModel by viewModels()

	val appLifecycleViewModel: AppLifecycleViewModel by viewModels()

	companion object {
		private var appWidgetsHost: AppWidgetHost? = null
		private const val REQUEST_WIDGET_CONFIG = 1001

		private var offScreenTimeout: Int? = null
	}

	val appWidgetHost: AppWidgetHost by lazy {
		appWidgetsHost ?: AppWidgetHost(this, R.id.appwidget_host_id).also {
			appWidgetsHost = it
		}
	}

	private val widgetHolder by lazy { LauncherWidgetHolder.getInstance(this) }

	override fun createAppWidgetView(widgetId: Int): AppWidgetHostView? {
		val info = getAppWidgetInfo(widgetId) ?: return null
		return widgetHolder.createView(widgetId, info)
	}

	override fun getAppWidgetInfo(widgetId: Int): AppWidgetProviderInfo? = widgetHolder.getAppWidgetInfo(widgetId)

	private val appWidgetManager by lazy {
		AppWidgetManager.getInstance(this)
	}

	private var pendingBindWidgetId: Int? = null
	private var pendingAddNestId: Int? = null
	private var pendingBindProvider: ComponentName? = null
	private var pendingConfigWidgetId: Int = -1

	fun bindWidgetFromCustomPicker(
		widgetId: Int,
		provider: ComponentName
	) {
		logD(WIDGET_TAG) { "DRAGON_FLOW: Starting bind process from picker for ID $widgetId" }
		lifecycleScope.launch {
			pendingBindWidgetId = widgetId
			pendingBindProvider = provider
			val intent =
				Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
					putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
					putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
				}
			widgetBindLauncher.launch(intent)
		}
	}

	private val widgetBindLauncher =
		registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
			val widgetId = pendingBindWidgetId
			val provider = pendingBindProvider

			logD(WIDGET_TAG) {
				"DRAGON_FLOW: ActionBind finished with resultCode=${result.resultCode} for ID $widgetId"
			}

			if (widgetId == null || provider == null) {
				logW(WIDGET_TAG) { "DRAGON_FLOW: Pending data lost during activity transition!" }
				return@registerForActivityResult
			}

			pendingBindWidgetId = null
			pendingBindProvider = null

			lifecycleScope.launch {
				logD(WIDGET_TAG) { "DRAGON_FLOW: Waiting for OS to sync bind state..." }
				// Wait a short time for system to finish binding
				var bound = false
				repeat(5) { attempt ->
					val info =
						try {
							widgetHolder.getAppWidgetInfo(widgetId)
						} catch (e: SecurityException) {
							logE(WIDGET_TAG, e) {
								"DRAGON_FLOW: SecurityException on attempt $attempt for ID $widgetId"
							}
							null
						}

					if (info != null) {
						logD(WIDGET_TAG) { "DRAGON_FLOW: Sync successful on attempt $attempt! Info found." }
						bound = true
						return@repeat
					}

					delay(300.milliseconds)
				}

				if (bound) {
					logD(WIDGET_TAG) { "DRAGON_FLOW: Widget bound after consent. Proceeding..." }
					widgetHolder.getAppWidgetInfo(widgetId)?.let { info ->
						proceedAfterBind(widgetId, info)
					} ?: run {
						logW(WIDGET_TAG) { "DRAGON_FLOW: Critical - Info missing for bound ID $widgetId" }
						widgetHolder.deleteAppWidgetId(widgetId)
					}
				} else {
					logW(WIDGET_TAG) {
						"DRAGON_FLOW: Bind FAILED after consent. ID $widgetId was not blessed by system."
					}
					showToast("Binding failed. Check Xiaomi 'Add Shortcut' permission.")
					widgetHolder.deleteAppWidgetId(widgetId)
				}
			}
		}

	/**
	 * I struggled so much to achieve to something that works in most cases I don't want to change that
	 */
	private fun proceedAfterBind(widgetId: Int, info: AppWidgetProviderInfo) {
		logD(WIDGET_TAG) { "DRAGON_FLOW: proceedAfterBind for ID $widgetId, provider=${info.provider}" }

		if (info.configure != null) {
			logD(WIDGET_TAG) { "DRAGON_FLOW: Provider requires configuration. Launching via Host Proxy..." }
			pendingConfigWidgetId = widgetId
			try {
				// Use the official AppWidgetHost proxy to launch configuration.
				// This is REQUIRED for widgets with non-exported configuration activities (like GitHub).
				appWidgetHost.startAppWidgetConfigureActivityForResult(
					this,
					widgetId,
					0,
					REQUEST_WIDGET_CONFIG,
					null
				)
			} catch (e: Exception) {
				logE(WIDGET_TAG, e) { "DRAGON_FLOW: Proxy launch failed" }
				showToast("Failed to launch configuration")
				// Add it anyway if config fails to launch
				widgetsViewModel.widgetsService.addWidget(
					action =
						Action.OpenWidget(
							widgetId,
							info.provider.packageName,
							info.provider.className
						),
					info = info,
					nestId = pendingAddNestId ?: 0
				)
				pendingAddNestId = null
			}
		} else {
			logD(WIDGET_TAG) { "DRAGON_FLOW: No configuration needed, adding widget" }
			widgetsViewModel.widgetsService.addWidget(
				action =
					Action.OpenWidget(
						widgetId,
						info.provider.packageName,
						info.provider.className
					),
				info = info,
				nestId = pendingAddNestId ?: 0
			)
			pendingAddNestId = null
		}
	}

	override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
		super.onActivityResult(requestCode, resultCode, data)
		if (requestCode == REQUEST_WIDGET_CONFIG) {
			val widgetId =
				data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingConfigWidgetId)
					?: pendingConfigWidgetId
			logD(WIDGET_TAG) { "DRAGON_FLOW: Proxy config finished for ID $widgetId, result=$resultCode" }

			if (resultCode == RESULT_OK && widgetId != -1) {
				val info = widgetHolder.getAppWidgetInfo(widgetId)
				if (info != null) {
					widgetsViewModel.widgetsService.addWidget(
						action =
							Action.OpenWidget(
								widgetId,
								info.provider.packageName,
								info.provider.className
							),
						info = info,
						nestId = pendingAddNestId ?: 0
					)
				}
			} else if (widgetId != -1) {
				// User canceled or config failed, clean up the ID
				widgetHolder.deleteAppWidgetId(widgetId)
			}
			pendingConfigWidgetId = -1
			pendingAddNestId = null
		}
	}

	/**
	 * Deletes a widget ID and removes it from the host.
	 */
	fun deleteWidget(widgetId: Int?) {
		if (widgetId != null) {
			widgetHolder.deleteAppWidgetId(widgetId)
		}
	}

	@SuppressLint("SourceLockedOrientationActivity")
	override fun onCreate(savedInstanceState: Bundle?) {
		val startTime = System.currentTimeMillis()
		// Use hardware acceleration ASAP
		window.setFlags(
			WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
			WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
		)

		super.onCreate(savedInstanceState)
		logI(TAG) { "MainActivity.onCreate started, hash=${System.identityHashCode(this)}" }

		appWidgetHost.startListening()

		enableEdgeToEdge()

		WindowInsetsControllerCompat(window, window.decorView).let { controller ->
			controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
			controller.hide(WindowInsetsCompat.Type.systemBars())
		}

		setContent {
			val ctx = LocalContext.current
			val scope = rememberCoroutineScope()

			var isCrashStackLoading by retain { mutableStateOf(true) }
			var lastStackTrace by retain { mutableStateOf<String?>(null) }

			LaunchedEffect(Unit) {
				lastStackTrace = PrivateSettingsStore.lastCrashStackTrace.getOrNull()
				isCrashStackLoading = false
			}

			LaunchedEffect(Unit) {
				val installVersionCode = PrivateSettingsStore.installVersionCode.getOrNull()
				if (installVersionCode == null) {
					PrivateSettingsStore.installVersionCode.set(ctx.getVersionCode())
				}
			}

			if (isCrashStackLoading) {
				return@setContent
			}

			if (lastStackTrace.isNullOrBlank()) {
				val migrationViewModel: SettingsMigrationViewModel = activityViewModel()
				var isMigrationNeeded by remember { mutableStateOf<Boolean?>(null) }
				LaunchedEffect(Unit) {
					isMigrationNeeded = migrationViewModel.isMigrationNeeded()
				}

				if (isMigrationNeeded == null) {
					return@setContent
				}

				if (isMigrationNeeded == true) {
					MaterialExpressiveTheme(
						colorScheme = AmoledDragonColorScheme,
						motionScheme = MotionScheme.expressive()
					) {
						CompositionLocalProvider(LocalDisableHapticFeedbackGlobally provides false) {
							MigrationDialog(
								migrate = migrationViewModel::attemptAutoMigration,
								onDismiss = {
									isMigrationNeeded = false
									val tag = LanguageSettingsStore.keyLang.get()
									if (tag.isNotEmpty()) {
										AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
									}
								},
								canDisagree = false
							)
						}
					}
					return@setContent
				}

				val backupViewModel: BackupViewModel = activityViewModel()

				DragonLauncherTheme {
					// Force launch of full viewmodel after first frame for performance
					// This avoids layout & loading overlap
					LaunchedEffect(Unit) {
						lifecycleScope.launch(Dispatchers.Default) {
							yield() // Wait for first frame
							logI(TAG) { "First frame rendered in ${System.currentTimeMillis() - startTime}ms." }

							// All stores excepted the non-backupable ones, cause they trigger updates constantly (e.g., last backup time)
							AllStores.forEach { store ->
								store.onAnySettingChanged = {
									backupViewModel.backupService.commandBackup()
								}
							}
						}
					}

					val keepScreenOn by BehaviorSettingsStore.keepScreenOn.asState()

					val offScreenTimeout by BehaviorSettingsStore.offScreenTimeout.asState()
					LaunchedEffect(offScreenTimeout) {
						Companion.offScreenTimeout = offScreenTimeout
					}

					val window = this@MainActivity.window

					LaunchedEffect(keepScreenOn) {
						if (keepScreenOn) {
							window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
						} else {
							window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
						}
					}

					val lockOrientation by BehaviorSettingsStore.lockOrientation.asState()
					LaunchedEffect(lockOrientation) {
						requestedOrientation = if (lockOrientation) {
							ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
						} else {
							ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
						}
					}

					MainAppUi(
						onBindCustomWidget = { widgetId, provider, nestId ->
							pendingAddNestId = nestId
							(ctx as MainActivity).bindWidgetFromCustomPicker(widgetId, provider)
						},
						onResetWidgetSize = { id, widgetId ->
							val info = appWidgetManager.getAppWidgetInfo(widgetId)
							widgetsViewModel.widgetsService.resetWidgetSize(id, info)
						},
						onRemoveWidget = { widgetObject ->
							widgetsViewModel.widgetsService.removeWidget(widgetObject) {
								(ctx as MainActivity).deleteWidget(widgetObject.appWidgetId)
							}
						}
					)
				}
			} else {
				MaterialTheme {
					CrashScreen(
						stackTrace = lastStackTrace ?: "Unable to recover last stackTrace",
						onDismiss = {
							scope.launch {
								PrivateSettingsStore.lastCrashStackTrace.reset()
							}
							lastStackTrace = null
						}
					)
				}
			}
		}
	}

	override fun onNewIntent(intent: Intent) {
		super.onNewIntent(intent)
		setIntent(intent)

		// Detects if the new Intent is the launcher one, and set the pending value to true
		if (
			intent.action == Intent.ACTION_MAIN &&
			intent.hasCategory(Intent.CATEGORY_HOME)
		) {
			appLifecycleViewModel.lifecycleService.onHomeAction()
			logD(TAG) { "HOME intent received (pending)" }
		}
	}

	override fun onStart() {
		super.onStart()
		appWidgetHost.startListening()
	}

	override fun onStop() {
		super.onStop()
		appWidgetHost.stopListening()
	}

	override fun onDestroy() {
		super.onDestroy()
		window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

		// Widgets
		appWidgetsHost = null
	}
}
