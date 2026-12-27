package org.elnix.dragonlauncher.ui.settings.charging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.shared.ui.dragon.components.DragonSettingsGroup
import io.github.elnix90.shared.ui.dragon.components.SwitchRow
import io.github.elnix90.ui.Setting
import io.github.elnix90.ui.SettingAction
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.settings.stores.map.ChargingAnimationSettingsStore
import org.elnix.dragonlauncher.ui.dragon.settings.Setting
import org.elnix.dragonlauncher.ui.helpers.ChargingAnimation
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.statusbar.showChargingAnimation

@SettingScreen(NavigationRoute.ChargingAnimation::class)
@Composable
fun ChargingAnimationTab() {
	val ctx = LocalContext.current
	val scope = rememberCoroutineScope()

	var showChargingAnimation by showChargingAnimation()
	var isCharging by remember { mutableStateOf(false) }

	DisposableEffect(null) {
		fun update(intent: Intent?) {
			if (intent == null) return
			val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
			isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
		}

		val receiver =
			object : BroadcastReceiver() {
				override fun onReceive(ctx: Context?, intent: Intent?) {
					update(intent)
				}
			}

		val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)

		val intent = ctx.registerReceiver(receiver, intentFilter)
		update(intent)

		onDispose {
			ctx.unregisterReceiver(receiver)
		}
	}

	Box {
		SettingsScaffold(
			title = stringResource(R.string.charging_animation),
			helpText = stringResource(R.string.charging_animation_help),
			helpUrl = SettingsDocs.CHARGING_ANIMATION,
			resetText = stringResource(R.string.charging_animation_reset),
			onReset = {
				scope.launch {
					ChargingAnimationSettingsStore.resetAll(ctx)
				}
			}
		) {
			DragonSettingsGroup {
				SettingAction(
					title = R.string.charging_animation,
					description = R.string.charging_animation_desc,
					icon = R.drawable.battery_charging
				) {
					SwitchRow(
						title = R.string.charging_animation,
						description = R.string.charging_animation_desc,
						icon = R.drawable.battery_charging,
						state = showChargingAnimation
					) { showChargingAnimation = it }
				}

				Setting(ChargingAnimationSettingsStore.color, enabled = showChargingAnimation)
				Setting(ChargingAnimationSettingsStore.amountMultiplier, enabled = showChargingAnimation)
				Setting(ChargingAnimationSettingsStore.sizeMultiplier, enabled = showChargingAnimation)
			}

			if (!isCharging) {
				Text(
					text = stringResource(R.string.charging_animation_warning_not_charging),
					style = MaterialTheme.typography.bodyMediumEmphasized
				)
			}
		}

		if (showChargingAnimation) {
			ChargingAnimation()
		}
	}
}
