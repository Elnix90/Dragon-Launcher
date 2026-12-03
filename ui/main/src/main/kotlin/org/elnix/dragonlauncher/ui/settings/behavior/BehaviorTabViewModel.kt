package org.elnix.dragonlauncher.ui.settings.behavior

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.elnix90.shared.base.SettingFlow
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.model.serializables.GlobalDraggingMode
import org.elnix.dragonlauncher.swipe.SwipeService
import org.elnix.dragonlauncher.usagestats.UsageStatsService
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
@Stable
class BehaviorTabViewModel
	@Inject
	constructor(
		private val swipeService: SwipeService,
		private val usageStatsService: UsageStatsService
	) : ViewModel() {
		val showPaddingBox = SettingFlow(false)
		val showSecretButtonBox = SettingFlow(false)
		var showLockMethodPicker = mutableStateOf(false)

		val globalDraggingMode = swipeService.globalDraggingMode

		fun setDraggingMode(draggingMode: GlobalDraggingMode?) {
			globalDraggingMode.update { draggingMode }

			if (draggingMode is GlobalDraggingMode.Fixed) {
				swipeService.setFixedOffset(draggingMode)
			}
			swipeService.saveGlobalDraggingMode()
		}

		fun enableSecretButton() {
			viewModelScope.launch {
				showSecretButtonBox.value = true
				delay(1.seconds)
				showSecretButtonBox.value = false
			}
		}

		fun onDisableUsageState() = usageStatsService.resetStats()
	}
