package org.elnix.dragonlauncher.ui.components

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.elnix90.shared.ui.dragon.generic.MultiSelectConnectedButtonRow
import org.elnix.dragonlauncher.base.model.enumsui.toggle.SelectedPointEditTools
import org.elnix.dragonlauncher.base.model.serializables.Point
import kotlin.math.roundToInt

/**
 * Floating context popup anchored near a single selected point in screen coordinates.
 */
@Composable
fun SelectedPointPopup(
	pointCenter: Offset,
	point: Point,
	defaultPoint: Point,
	onEdit: () -> Unit,
	onDuplicate: () -> Unit,
	onDelete: () -> Unit
) {
	val density = LocalDensity.current
	val verticalOffsetPx = with(density) { (point.getSize(defaultPoint, false)).roundToPx() }
	val horizontalOffsetPx = with(density) { 80.dp.roundToPx() }

	MultiSelectConnectedButtonRow(
		entries = SelectedPointEditTools.entries,
		checked = { true },
		enabled = { true },
		modifier = Modifier
			.offset {
				IntOffset(
					x = pointCenter.x.roundToInt() - horizontalOffsetPx,
					y = pointCenter.y.roundToInt() + verticalOffsetPx
				)
			}
	) { option ->
		when (option) {
			SelectedPointEditTools.Edit -> onEdit()
			SelectedPointEditTools.Remove -> onDelete()
			SelectedPointEditTools.Copy -> onDuplicate()
		}
	}
}
