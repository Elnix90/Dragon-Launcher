package org.elnix.dragonlauncher.usagestats

import android.content.Context
import io.github.elnix90.logging.LogTag
import io.github.elnix90.logging.logE
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.base.model.DragonJson
import org.elnix.dragonlauncher.settings.stores.map.BehaviorSettingsStore
import org.elnix.dragonlauncher.settings.stores.objects.UsageStatsSettingsStore

private val USAGE_STATS_TAG = LogTag("UsageStats")

interface UsageStatsService {
	val stats: StateFlow<UsageStats>

	fun recordAppLaunch(fromDrag: Boolean = false)

	fun recordNestOpened()

	fun recordLiveNestEntry(depth: Int)

	fun recordAppDrawerOpened()

	fun recordDrag(distanceDp: Long, turnDegrees: Long)

	fun replaceStats(stats: UsageStats)

	fun resetStats()
}

internal class UsageStatsServiceImpl(
	private val ctx: Context
) : UsageStatsService {
	private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
	private val events = Channel<UsageStatsEvent>(Channel.UNLIMITED)
	private val _stats = MutableStateFlow(UsageStats())

	override val stats: StateFlow<UsageStats> = _stats.asStateFlow()

	private val enableUsageStatsCollection = BehaviorSettingsStore.enableUsageStats.stateFlow(ctx, scope, SharingStarted.Eagerly)

	init {
		scope.launch {
			_stats.value = UsageStatsJson.decode(
				UsageStatsSettingsStore.jsonSetting.get(ctx),
				UsageStats()
			)

			for (event in events) {
				val updatedStats = event.applyTo(_stats.value)
				_stats.value = updatedStats

				try {
					UsageStatsJson.encode(updatedStats)?.let { encoded ->
						UsageStatsSettingsStore.jsonSetting.set(ctx, encoded)
					}
				} catch (e: CancellationException) {
					throw e
				} catch (e: Exception) {
					logE(USAGE_STATS_TAG, e) { "Failed to persist usage stats" }
				}
			}
		}
	}

	override fun recordAppLaunch(fromDrag: Boolean) {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.AppLaunch(fromDrag))
	}

	override fun recordNestOpened() {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.NestOpened)
	}

	override fun recordLiveNestEntry(depth: Int) {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.LiveNestEntered(depth))
	}

	override fun recordAppDrawerOpened() {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.AppDrawerOpened)
	}

	override fun recordDrag(distanceDp: Long, turnDegrees: Long) {
		if (!enableUsageStatsCollection.value) return
		if (distanceDp > 0L && turnDegrees >= 0L) {
			events.trySend(UsageStatsEvent.DragCompleted(distanceDp, turnDegrees))
		}
	}

	override fun replaceStats(stats: UsageStats) {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.Replace(stats.sanitized()))
	}

	override fun resetStats() {
		if (!enableUsageStatsCollection.value) return
		events.trySend(UsageStatsEvent.Replace(UsageStats()))
	}

	private fun UsageStats.sanitized() =
		copy(
			appLaunches = appLaunches.coerceAtLeast(0),
			appLaunchesFromDrag = appLaunchesFromDrag.coerceIn(0, appLaunches.coerceAtLeast(0)),
			nestOpens = nestOpens.coerceAtLeast(0),
			liveNestEntries = liveNestEntries.coerceAtLeast(0),
			deepestLiveNestDepth = deepestLiveNestDepth.coerceAtLeast(0),
			appDrawerOpens = appDrawerOpens.coerceAtLeast(0),
			completedDrags = completedDrags.coerceAtLeast(0),
			totalDragDistanceDp = totalDragDistanceDp.coerceAtLeast(0),
			totalDragTurnDegrees = totalDragTurnDegrees.coerceAtLeast(0)
		)

	private sealed interface UsageStatsEvent {
		fun applyTo(stats: UsageStats): UsageStats

		data class AppLaunch(
			val fromDrag: Boolean
		) : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) =
				stats.copy(
					appLaunches = stats.appLaunches + 1,
					appLaunchesFromDrag = stats.appLaunchesFromDrag + if (fromDrag) 1 else 0
				)
		}

		data object NestOpened : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) = stats.copy(nestOpens = stats.nestOpens + 1)
		}

		data class LiveNestEntered(
			val depth: Int
		) : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) =
				stats.copy(
					liveNestEntries = stats.liveNestEntries + 1,
					deepestLiveNestDepth = maxOf(stats.deepestLiveNestDepth, depth.coerceAtLeast(1))
				)
		}

		data object AppDrawerOpened : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) = stats.copy(appDrawerOpens = stats.appDrawerOpens + 1)
		}

		data class Replace(
			val stats: UsageStats
		) : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) = this.stats
		}

		data class DragCompleted(
			val distanceDp: Long,
			val turnDegrees: Long
		) : UsageStatsEvent {
			override fun applyTo(stats: UsageStats) =
				stats.copy(
					completedDrags = stats.completedDrags + 1,
					totalDragDistanceDp = stats.totalDragDistanceDp + distanceDp,
					totalDragTurnDegrees = stats.totalDragTurnDegrees + turnDegrees
				)
		}
	}

	private object UsageStatsJson : DragonJson<UsageStats>()
}
