package org.elnix.dragonlauncher.base.theme

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class ExtraColors(
	val holdToActivate: Color,
	val angleLine: Color,
	val shapes: Color,
	val launchApp: Color,
	val openUrl: Color,
	val notificationShade: Color,
	val controlPanel: Color,
	val openAppDrawer: Color,
	val launcherSettings: Color,
	val lock: Color,
	val openFile: Color,
	val reload: Color,
	val openRecentApps: Color,
	val openCircleNest: Color,
	val goParentNest: Color,
	val toggleWifi: Color,
	val toggleBluetooth: Color,
	val toggleData: Color,
	val runAdbCommand: Color,
	val launchActivity: Color,
	val neonBorderTopBar: Color,
	val neonBorderBottomBar: Color,
	val neonBorderLeftBar: Color,
	val neonBorderRightBar: Color
)

val DefaultExtraColors: ExtraColors =
	ExtraColors(
		holdToActivate = Color(0xFF59007A),
		angleLine = Color(0xFFFF0000),
		shapes = Color.White,
		launchApp = Color(0xFF55AAFF),
		openUrl = Color(0xFF66DD77),
		notificationShade = Color(0xFFFFBB44),
		controlPanel = Color(0xFFFF6688),
		openAppDrawer = Color(0xFFDD55FF),
		launcherSettings = Color(0xFFFF0000),
		lock = Color(0xFF555555),
		openFile = Color(0xFF00FFF7),
		reload = Color(0xFF886300),
		openRecentApps = Color(0xFF880081),
		openCircleNest = Color(0xFF1BEE14),
		goParentNest = Color(0xFF1BEE14),
		toggleWifi = Color(0xFF0FFFFF),
		toggleData = Color(0xFF806E00),
		toggleBluetooth = Color(0xFF2196F3),
		runAdbCommand = Color(0xFF1BEE14),
		launchActivity = Color(0xFFFF9944),
		neonBorderTopBar = Color(0xFF00FFCC),
		neonBorderBottomBar = Color(0xFF00FFCC),
		neonBorderLeftBar = Color(0xFF00FFCC),
		neonBorderRightBar = Color(0xFF00FFCC)
	)

val LocalExtraColors: ProvidableCompositionLocal<ExtraColors> = staticCompositionLocalOf { DefaultExtraColors }
