package org.elnix.dragonlauncher.activities

import android.content.pm.LauncherApps
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import io.github.elnix90.logging.logD
import io.github.elnix90.logging.logW
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.PINNED_SHORTCUTS
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.Action.LaunchShortcut.Companion.toAction
import org.elnix.dragonlauncher.base.model.serializables.Point
import org.elnix.dragonlauncher.i18n.R
import org.elnix.dragonlauncher.ktx.showToast
import org.elnix.dragonlauncher.points.PointsService
import javax.inject.Inject

/**
 * Activity that receives pinned shortcut requests from other apps.
 *
 * When an app calls [android.content.pm.ShortcutManager.requestPinShortcut],
 * the system forwards the request to the default launcher. This activity handles
 * that request, accepts the shortcut, and adds it as a new swipe point on the
 * first circle (circle 0, nest 0).
 *
 * The Android system sends an intent with action
 * [LauncherApps.ACTION_CONFIRM_PIN_SHORTCUT] to this activity.
 */
@AndroidEntryPoint
class PinnedShortcutActivity : ComponentActivity() {
	@Inject
	lateinit var pointsService: PointsService

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)

		val launcherApps = getSystemService(LauncherApps::class.java)
		if (launcherApps == null) {
			logW(PINNED_SHORTCUTS) { "LauncherApps service not available" }
			finish()
			return
		}

		val request = launcherApps.getPinItemRequest(intent)
		if (request == null) {
			logW(PINNED_SHORTCUTS) { "No pin item request found in intent" }
			finish()
			return
		}

		val shortcutInfo = request.shortcutInfo
		if (shortcutInfo == null) {
			logW(PINNED_SHORTCUTS) { "Pin request does not contain a shortcut (maybe a widget?)" }
			// For now, we don't handle widget pin requests
			finish()
			return
		}

		val packageName = shortcutInfo.`package`
		val shortcutId = shortcutInfo.id
		val shortLabel = shortcutInfo.shortLabel?.toString() ?: shortcutId

		logD(PINNED_SHORTCUTS) { "Received pin request: $packageName / $shortcutId ($shortLabel)" }

		// Accept the pin request - this tells the system the shortcut is pinned
		val accepted = request.accept()
		if (!accepted) {
			logW(PINNED_SHORTCUTS) { "Failed to accept pin request for $packageName / $shortcutId" }
			showToast(getString(R.string.pinned_shortcut_failed))
			finish()
			return
		}

		logD(PINNED_SHORTCUTS) { "Pin request accepted for $packageName / $shortcutId" }

		// Add the shortcut as a new swipe point on circle 0, nest 0
		lifecycleScope.launch {
			// PointsServiceImpl kicks off load() on a background dispatcher in init, so wait until it
			// finished before mutating, otherwise the loaded points would overwrite this new point
			pointsService.allDecodeSuccessful.flow.first { it != null }

			val action = shortcutInfo.toAction()
			val alreadyExists =
				pointsService.points.value.values.any { existing ->
					val existingAction = existing.action
					existingAction is Action.LaunchShortcut &&
						existingAction.packageName == packageName
				}

			if (alreadyExists) {
				logW(PINNED_SHORTCUTS) { "Shortcut $packageName / $shortcutId ($shortLabel) is already a point" }
				showToast(getString(R.string.pinned_shortcut_already_exists))
			} else {
				pointsService.addPoint(false) { id ->
					Point(
						id = id,
						offset = Offset.Zero,
						action = action,
						nestId = 0,
						shapeId = null
					)
				}
				pointsService.persist()

				logD(PINNED_SHORTCUTS) { "Shortcut $packageName / $shortcutId ($shortLabel) added as a point" }
				showToast(getString(R.string.pinned_shortcut_added))
			}

			finish()
		}
	}
}
