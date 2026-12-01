package org.elnix.dragonlauncher.usagestats

import org.elnix.dragonlauncher.ktx.degrees
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Accumulates approximate path distance and turning angle for one drag.
 *
 * Turning angle is sampled every 10 px to avoid counting pointer jitter as meaningful movement.
 */
class DragTracker(
	private val startX: Float,
	private val startY: Float
) {
	private var lastX = startX
	private var lastY = startY
	private var sampleX = startX
	private var sampleY = startY
	private var previousVectorX: Float? = null
	private var previousVectorY: Float? = null
	private var firstVectorX: Float? = null
	private var firstVectorY: Float? = null
	private var isFinished = false

	var distancePx: Long = 0L
		private set

	var turnDegrees: Long = 0L
		private set

	/** Add a sampled pointer position to this drag. */
	fun addPosition(x: Float, y: Float) {
		val deltaX = x - lastX
		val deltaY = y - lastY
		distancePx += hypot(deltaX, deltaY).toLong()
		lastX = x
		lastY = y

		val vectorX = x - sampleX
		val vectorY = y - sampleY
		if (hypot(vectorX, vectorY) < MIN_SAMPLE_DISTANCE_PX) return

		val oldX = previousVectorX
		val oldY = previousVectorY
		if (oldX != null && oldY != null) {
			turnDegrees += angleBetween(oldX, oldY, vectorX, vectorY)
		} else {
			firstVectorX = vectorX
			firstVectorY = vectorY
		}

		previousVectorX = vectorX
		previousVectorY = vectorY
		sampleX = x
		sampleY = y
	}

	/** Include the closing turn when the path returns near its start. */
	fun finish() {
		if (isFinished) return
		isFinished = true

		if (hypot(lastX - startX, lastY - startY) <= MIN_SAMPLE_DISTANCE_PX) {
			val lastVectorX = previousVectorX
			val lastVectorY = previousVectorY
			val firstX = firstVectorX
			val firstY = firstVectorY
			if (lastVectorX != null && lastVectorY != null && firstX != null && firstY != null) {
				turnDegrees += angleBetween(lastVectorX, lastVectorY, firstX, firstY)
			}
		}
	}

	private fun angleBetween(
		fromX: Float,
		fromY: Float,
		toX: Float,
		toY: Float
	): Long {
		val cross = fromX * toY - fromY * toX
		val dot = fromX * toX + fromY * toY
		return abs(atan2(cross, dot).degrees).toLong()
	}

	private companion object {
		const val MIN_SAMPLE_DISTANCE_PX = 10f
	}
}
