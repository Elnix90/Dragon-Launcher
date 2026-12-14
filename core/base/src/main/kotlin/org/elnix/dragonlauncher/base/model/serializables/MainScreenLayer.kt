@file:Suppress("ConstPropertyName")

package org.elnix.dragonlauncher.base.model.serializables

import androidx.annotation.FloatRange
import androidx.annotation.IntRange
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.elnix.dragonlauncher.base.model.DragonJson
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderEdges
import org.elnix.dragonlauncher.base.model.enumsui.select.NeonBorderStyle
import org.elnix.dragonlauncher.i18n.R

@Immutable
@Serializable
@SerialName("MainScreenLayer")
sealed class MainScreenLayer {
	abstract val enabled: Boolean

	@Immutable
	@Serializable
	@SerialName("ChargingAnimation")
	data class ChargingAnimation(
		override val enabled: Boolean = true
	) : MainScreenLayer()

	@Immutable
	@Serializable
	@SerialName("Widgets")
	data class Widgets(
		override val enabled: Boolean = true
	) : MainScreenLayer()

	@Immutable
	@Serializable
	@SerialName("StatusBar")
	data class StatusBar(
		override val enabled: Boolean = false
	) : MainScreenLayer()

	@Immutable
	@Serializable
	@SerialName("DragOverlay")
	data class DragOverlay(
		override val enabled: Boolean = true,
		val lineBeforeNests: Boolean = defaultLineBeforeNests
	) : MainScreenLayer() {
		companion object {
			const val defaultLineBeforeNests: Boolean = false
		}
	}

	@Immutable
	@Serializable
	@SerialName("HoldToActivate")
	data class HoldToActivate(
		override val enabled: Boolean = true
	) : MainScreenLayer()

	/**
	 * Neon glow segments drawn along the edges of the home screen.
	 * The center of the screen stays fully transparent and never blocks touches.
	 *
	 * @property edges which edges the neon segments appear on
	 * @property style the border style: solid, segmented, or corners only
	 * @property cornerRadius the rounded corner radius, for rounded matching corners
	 */
	@Immutable
	@Serializable
	@SerialName("NeonBorder")
	data class NeonBorder(
		override val enabled: Boolean = true,
		val edges: NeonBorderEdges = NeonBorderEdges.Default,
		val style: NeonBorderStyle = NeonBorderStyle.Default,
		@IntRange(from = 0, to = 200)
		val cornerRadius: Int = defaultCornerRadius
	) : MainScreenLayer() {
		companion object {
			@IntRange(from = 0, to = 200)
			const val defaultCornerRadius: Int = 0
		}
	}

	@Immutable
	@Serializable
	@SerialName("CustomDim")
	data class CustomDim(
		override val enabled: Boolean = true,
		/** How powerful the fim is */
		@FloatRange(from = 0.0, to = 1.0)
		val dimAmount: Float = defaultDimAmount,
		/** After how long to hold the overlay shows up*/
		@IntRange(from = 0, to = 5000)
		val showAfterMs: Int = defaultShowAfterMs
	) : MainScreenLayer() {
		companion object {
			const val defaultDimAmount: Float = .5f
			const val defaultShowAfterMs: Int = 1000
		}
	}

	companion object {
		val defaultMainScreenLayers: List<MainScreenLayer> =
			listOf(
				ChargingAnimation(),
				StatusBar(),
				Widgets(),
				CustomDim(),
				DragOverlay(),
				HoldToActivate(),
				NeonBorder()
			)

		val MainScreenLayer.label: String
			@Composable
			get() =
				stringResource(
					when (this) {
						is ChargingAnimation -> R.string.charging_animation
						is Widgets -> R.string.widgets
						is StatusBar -> R.string.status_bar
						is DragOverlay -> R.string.drag_overlay
						is HoldToActivate -> R.string.hold_to_activate
						is CustomDim -> R.string.custom_dim
						is NeonBorder -> R.string.neon_border
					}
				)

		fun MainScreenLayer.copyWithEnabled(enabled: Boolean): MainScreenLayer =
			when (this) {
				is ChargingAnimation -> copy(enabled = enabled)
				is DragOverlay -> copy(enabled = enabled)
				is HoldToActivate -> copy(enabled = enabled)
				is StatusBar -> copy(enabled = enabled)
				is Widgets -> copy(enabled = enabled)
				is CustomDim -> copy(enabled = enabled)
				is NeonBorder -> copy(enabled = enabled)
			}

		object MainScreenLayerJson : DragonJson<List<MainScreenLayer>>()
	}
}
