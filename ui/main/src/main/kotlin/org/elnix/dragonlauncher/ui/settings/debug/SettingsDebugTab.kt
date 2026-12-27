package org.elnix.dragonlauncher.ui.settings.debug

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.elnix90.annotations.SettingHidden
import io.github.elnix90.annotations.SettingScreen
import io.github.elnix90.core.SettingsBackupManager
import io.github.elnix90.shared.ui.base.components.Spacer
import io.github.elnix90.shared.ui.dragon.components.DragonButton
import io.github.elnix90.shared.ui.dragon.components.DragonIconButton
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.base.navigation.NavigationRoute
import org.elnix.dragonlauncher.base.utils.CopyPasteUtils.copyToClipboard
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.settings.AllStores
import org.elnix.dragonlauncher.ui.dialogs.importexport.DebugJsonStoresDialog
import org.elnix.dragonlauncher.ui.helpers.MonospaceScrollableText
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.json.JSONObject

@SettingScreen(NavigationRoute.SettingsJson::class)
@SettingHidden
@Composable
fun SettingsDebugTab() {
	val scope = rememberCoroutineScope()
	val ctx = LocalContext.current

	var settingsJson by remember { mutableStateOf<JSONObject?>(null) }

	var selectedStores by remember { mutableStateOf(AllStores) }
	var showStoresDialog by remember { mutableStateOf(false) }

	var forceAllKeys by remember { mutableStateOf(false) }

	fun loadSettings() {
		settingsJson = null
		scope.launch {
			settingsJson = SettingsBackupManager.createJsonToExport(ctx, selectedStores, forceAllKeys)
		}
	}

	val jsonLines by remember(settingsJson) {
		derivedStateOf {
			settingsJson?.toString(2)?.lines().orEmpty()
		}
	}

	LaunchedEffect(Unit, forceAllKeys) {
		loadSettings()
	}

	SettingsScaffold(
		title = "Settings debug json",
		helpText = stringResource(R.string.settings_json_help),
		helpUrl = SettingsDocs.SETTINGS_JSON,
		onReset = null,
		resetText = null,
		scrollableContent = false,
		lazyListState = rememberLazyListState(),
		topContent = {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(5.dp)
			) {
				DragonButton(
					onClick = { showStoresDialog = true }
				) {
					Text("Select visibles stores")
				}

				Spacer()

				DragonIconButton(
					onClick = { forceAllKeys = !forceAllKeys },
					icon = if (forceAllKeys) R.drawable.add_circle else R.drawable.remove_circle,
					contentDescription = R.string.copy // Flemme d'ajouter un string
				)

				DragonIconButton(
					onClick = { settingsJson?.let { ctx.copyToClipboard(it.toString(2)) } },
					icon = R.drawable.copy,
					contentDescription = R.string.copy
				)

				DragonIconButton(
					onClick = ::loadSettings,
					icon = R.drawable.refresh,
					contentDescription = R.string.loading // here too
				)
			}
		}
	) {
		MonospaceScrollableText(jsonLines)
	}

	if (showStoresDialog) {
		DebugJsonStoresDialog(
			onDismiss = { showStoresDialog = false },
			defaultStores = selectedStores
		) {
			selectedStores = it
			showStoresDialog = false
			loadSettings()
		}
	}
}
