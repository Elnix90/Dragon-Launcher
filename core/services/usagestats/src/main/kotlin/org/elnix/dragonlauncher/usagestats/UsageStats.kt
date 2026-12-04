package org.elnix.dragonlauncher.usagestats

import kotlinx.serialization.Serializable

@Serializable
data class UsageStats(
	val appLaunches: Long = 0,
	val appLaunchesFromDrag: Long = 0,
	val nestOpens: Long = 0,
	val liveNestEntries: Long = 0,
	val deepestLiveNestDepth: Int = 0,
	val appDrawerOpens: Long = 0,
	val completedDrags: Long = 0,
	val totalDragDistanceDp: Long = 0,
	val totalDragTurnDegrees: Long = 0
)
