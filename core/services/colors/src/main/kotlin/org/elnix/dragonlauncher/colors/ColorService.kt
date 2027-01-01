package org.elnix.dragonlauncher.colors

import androidx.compose.material3.ColorScheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.elnix.dragonlauncher.base.theme.AmoledDragonColorScheme
import org.elnix.dragonlauncher.base.theme.DefaultExtraColors
import org.elnix.dragonlauncher.base.theme.ExtraColors
import org.elnix.dragonlauncher.settings.stores.map.ColorSettingsStore

interface ColorService {
	val extraColors: StateFlow<ExtraColors>
	val colors: StateFlow<ColorScheme>
}

internal class ColorServiceImpl : ColorService {
	private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

	private val angleLineColor = ColorSettingsStore.angleLineColor.flow()
	private val shapesColor = ColorSettingsStore.shapesColor.flow()
	private val launchAppColor = ColorSettingsStore.launchAppColor.flow()
	private val openUrlColor = ColorSettingsStore.openUrlColor.flow()
	private val notificationShadeColor = ColorSettingsStore.notificationShadeColor.flow()
	private val controlPanelColor = ColorSettingsStore.controlPanelColor.flow()
	private val openAppDrawerColor = ColorSettingsStore.openAppDrawerColor.flow()
	private val launcherSettingsColor = ColorSettingsStore.launcherSettingsColor.flow()
	private val lockColor = ColorSettingsStore.lockColor.flow()
	private val openFileColor = ColorSettingsStore.openFileColor.flow()
	private val reloadAppsColor = ColorSettingsStore.reloadColor.flow()
	private val openRecentAppsColor = ColorSettingsStore.openRecentAppsColor.flow()
	private val openCircleNestColor = ColorSettingsStore.openCircleNestColor.flow()
	private val goParentNestColor = ColorSettingsStore.goParentNestColor.flow()
	private val toggleBluetooth = ColorSettingsStore.toggleBluetooth.flow()
	private val toggleData = ColorSettingsStore.toggleData.flow()
	private val toggleWifi = ColorSettingsStore.toggleWifi.flow()
	private val runAdbCommand = ColorSettingsStore.runAdbCommand.flow()
	private val launchActivityColor = ColorSettingsStore.launchActivityColor.flow()
	private val holdToActivateColor = ColorSettingsStore.holdToActivateColor.flow()

	override val extraColors: StateFlow<ExtraColors> =
		combine(
			angleLineColor,
			shapesColor,
			launchAppColor,
			openUrlColor,
			notificationShadeColor,
			controlPanelColor,
			openAppDrawerColor,
			launcherSettingsColor,
			lockColor,
			openFileColor,
			reloadAppsColor,
			openRecentAppsColor,
			openCircleNestColor,
			goParentNestColor,
			toggleBluetooth,
			toggleData,
			toggleWifi,
			runAdbCommand,
			launchActivityColor,
			holdToActivateColor
		) { extraColors ->
			ExtraColors(
				angleLine = extraColors[0],
				shapes = extraColors[1],
				launchApp = extraColors[2],
				openUrl = extraColors[3],
				notificationShade = extraColors[4],
				controlPanel = extraColors[5],
				openAppDrawer = extraColors[6],
				launcherSettings = extraColors[7],
				lock = extraColors[8],
				openFile = extraColors[9],
				reload = extraColors[10],
				openRecentApps = extraColors[11],
				openCircleNest = extraColors[12],
				goParentNest = extraColors[13],
				toggleBluetooth = extraColors[14],
				toggleData = extraColors[15],
				toggleWifi = extraColors[16],
				runAdbCommand = extraColors[17],
				launchActivity = extraColors[18],
				holdToActivate = extraColors[19]
			)
		}.stateIn(
			scope = scope,
			started = SharingStarted.Eagerly,
			initialValue = DefaultExtraColors
		)

	private val primary = ColorSettingsStore.primaryColor.flow()
	private val onPrimary = ColorSettingsStore.onPrimaryColor.flow()
	private val primaryContainer = ColorSettingsStore.primaryContainerColor.flow()
	private val onPrimaryContainer = ColorSettingsStore.onPrimaryContainerColor.flow()
	private val inversePrimary = ColorSettingsStore.inversePrimaryColor.flow()
	private val primaryFixed = ColorSettingsStore.primaryFixedColor.flow()
	private val primaryFixedDim = ColorSettingsStore.primaryFixedDimColor.flow()
	private val onPrimaryFixed = ColorSettingsStore.onPrimaryFixedColor.flow()
	private val onPrimaryFixedVariant = ColorSettingsStore.onPrimaryFixedVariantColor.flow()

	private val secondary = ColorSettingsStore.secondaryColor.flow()
	private val onSecondary = ColorSettingsStore.onSecondaryColor.flow()
	private val secondaryContainer = ColorSettingsStore.secondaryContainerColor.flow()
	private val onSecondaryContainer = ColorSettingsStore.onSecondaryContainerColor.flow()
	private val secondaryFixed = ColorSettingsStore.secondaryFixedColor.flow()
	private val secondaryFixedDim = ColorSettingsStore.secondaryFixedDimColor.flow()
	private val onSecondaryFixed = ColorSettingsStore.onSecondaryFixedColor.flow()
	private val onSecondaryFixedVariant = ColorSettingsStore.onSecondaryFixedVariantColor.flow()

	private val tertiary = ColorSettingsStore.tertiaryColor.flow()
	private val onTertiary = ColorSettingsStore.onTertiaryColor.flow()
	private val tertiaryContainer = ColorSettingsStore.tertiaryContainerColor.flow()
	private val onTertiaryContainer = ColorSettingsStore.onTertiaryContainerColor.flow()
	private val tertiaryFixed = ColorSettingsStore.tertiaryFixedColor.flow()
	private val tertiaryFixedDim = ColorSettingsStore.tertiaryFixedDimColor.flow()
	private val onTertiaryFixed = ColorSettingsStore.onTertiaryFixedColor.flow()
	private val onTertiaryFixedVariant = ColorSettingsStore.onTertiaryFixedVariantColor.flow()

	private val background = ColorSettingsStore.backgroundColor.flow()
	private val onBackground = ColorSettingsStore.onBackgroundColor.flow()
	private val surface = ColorSettingsStore.surfaceColor.flow()
	private val onSurface = ColorSettingsStore.onSurfaceColor.flow()
	private val surfaceVariant = ColorSettingsStore.surfaceVariantColor.flow()
	private val onSurfaceVariant = ColorSettingsStore.onSurfaceVariantColor.flow()
	private val surfaceTint = ColorSettingsStore.surfaceTintColor.flow()
	private val inverseSurface = ColorSettingsStore.inverseSurfaceColor.flow()
	private val inverseOnSurface = ColorSettingsStore.inverseOnSurfaceColor.flow()

	private val surfaceBright = ColorSettingsStore.surfaceBrightColor.flow()
	private val surfaceDim = ColorSettingsStore.surfaceDimColor.flow()
	private val surfaceContainer = ColorSettingsStore.surfaceContainerColor.flow()
	private val surfaceContainerLow = ColorSettingsStore.surfaceContainerLowColor.flow()
	private val surfaceContainerLowest = ColorSettingsStore.surfaceContainerLowestColor.flow()
	private val surfaceContainerHigh = ColorSettingsStore.surfaceContainerHighColor.flow()
	private val surfaceContainerHighest = ColorSettingsStore.surfaceContainerHighestColor.flow()

	private val error = ColorSettingsStore.errorColor.flow()
	private val onError = ColorSettingsStore.onErrorColor.flow()
	private val errorContainer = ColorSettingsStore.errorContainerColor.flow()
	private val onErrorContainer = ColorSettingsStore.onErrorContainerColor.flow()

	private val outline = ColorSettingsStore.outlineColor.flow()
	private val outlineVariant = ColorSettingsStore.outlineVariantColor.flow()
	private val scrim = ColorSettingsStore.scrimColor.flow()

	override val colors: StateFlow<ColorScheme> =
		combine(
			primary,
			onPrimary,
			primaryContainer,
			onPrimaryContainer,
			inversePrimary,
			primaryFixed,
			primaryFixedDim,
			onPrimaryFixed,
			onPrimaryFixedVariant,
			secondary,
			onSecondary,
			secondaryContainer,
			onSecondaryContainer,
			secondaryFixed,
			secondaryFixedDim,
			onSecondaryFixed,
			onSecondaryFixedVariant,
			tertiary,
			onTertiary,
			tertiaryContainer,
			onTertiaryContainer,
			tertiaryFixed,
			tertiaryFixedDim,
			onTertiaryFixed,
			onTertiaryFixedVariant,
			background,
			onBackground,
			surface,
			onSurface,
			surfaceVariant,
			onSurfaceVariant,
			surfaceTint,
			inverseSurface,
			inverseOnSurface,
			surfaceBright,
			surfaceDim,
			surfaceContainer,
			surfaceContainerLow,
			surfaceContainerLowest,
			surfaceContainerHigh,
			surfaceContainerHighest,
			error,
			onError,
			errorContainer,
			onErrorContainer,
			outline,
			outlineVariant,
			scrim
		) { colors ->
			ColorScheme(
				primary = colors[0],
				onPrimary = colors[1],
				primaryContainer = colors[2],
				onPrimaryContainer = colors[3],
				inversePrimary = colors[4],
				primaryFixed = colors[5],
				primaryFixedDim = colors[6],
				onPrimaryFixed = colors[7],
				onPrimaryFixedVariant = colors[8],
				secondary = colors[9],
				onSecondary = colors[10],
				secondaryContainer = colors[11],
				onSecondaryContainer = colors[12],
				secondaryFixed = colors[13],
				secondaryFixedDim = colors[14],
				onSecondaryFixed = colors[15],
				onSecondaryFixedVariant = colors[16],
				tertiary = colors[17],
				onTertiary = colors[18],
				tertiaryContainer = colors[19],
				onTertiaryContainer = colors[20],
				tertiaryFixed = colors[21],
				tertiaryFixedDim = colors[22],
				onTertiaryFixed = colors[23],
				onTertiaryFixedVariant = colors[24],
				background = colors[25],
				onBackground = colors[26],
				surface = colors[27],
				onSurface = colors[28],
				surfaceVariant = colors[29],
				onSurfaceVariant = colors[30],
				surfaceTint = colors[31],
				inverseSurface = colors[32],
				inverseOnSurface = colors[33],
				surfaceBright = colors[34],
				surfaceDim = colors[35],
				surfaceContainer = colors[36],
				surfaceContainerLow = colors[37],
				surfaceContainerLowest = colors[38],
				surfaceContainerHigh = colors[39],
				surfaceContainerHighest = colors[40],
				error = colors[41],
				onError = colors[42],
				errorContainer = colors[43],
				onErrorContainer = colors[44],
				outline = colors[45],
				outlineVariant = colors[46],
				scrim = colors[47]
			)
		}.stateIn(
			scope = scope,
			started = SharingStarted.Eagerly,
			initialValue = AmoledDragonColorScheme
		)
}
