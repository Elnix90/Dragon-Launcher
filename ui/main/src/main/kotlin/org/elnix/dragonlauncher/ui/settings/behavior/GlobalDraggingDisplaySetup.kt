package org.elnix.dragonlauncher.ui.settings.behavior

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import io.github.elnix90.shared.ui.base.asState
import org.elnix.dragonlauncher.base.Constants.SettingsDocs
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.models.PointsViewModel
import org.elnix.dragonlauncher.ui.base.activityViewModel
import org.elnix.dragonlauncher.ui.helpers.settings.SettingsScaffold
import org.elnix.dragonlauncher.ui.helpers.swipe.NestOverlay

@Composable
fun GlobalDraggingModeSetup(
	viewModel: GlobalDraggingModeSetupViewModel,
	pointsViewModel: PointsViewModel = activityViewModel()
) {
	val offset by viewModel.offset.asState()

	val nestId by pointsViewModel.nestsNavigationService.currentNestId.collectAsState()
	val currentNest = pointsViewModel.pointsService.findNestById(nestId)

	SettingsScaffold(
		title = stringResource(R.string.global_dragging_mode_setup),
		helpText = stringResource(R.string.global_dragging_mode_setup_help),
		helpUrl = SettingsDocs.GLOBAL_DRAGGING_MODE,
		resetText = stringResource(R.string.global_dragging_mode_setup_reset),
		onReset = null,
		scrollableContent = false,
		onExit = viewModel::save
	) {
		Box(
			modifier = Modifier
				.fillMaxSize()
				.pointerInput(Unit) {
					with(viewModel) { draggingGesture() }
				}
		) {
			NestOverlay(
				nest = currentNest,
				center = offset,
				eraseColor = MaterialTheme.colorScheme.background,
				allowShowPointCenter = false,
				showCancelZone = false,
				hideShapes = false,
				skipSelected = false
			)
		}
	}
}
