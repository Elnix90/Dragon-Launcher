package org.elnix.dragonlauncher.usagestats

import org.junit.Assert.assertEquals
import org.junit.Test

private const val EPSILON = 0.001f

class DragTrackerTest {
	@Test
	fun `closed square measures one turn and its path length`() {
		val tracker = DragTracker(0f, 0f)
		listOf(
			100f to 0f,
			100f to 100f,
			0f to 100f,
			0f to 0f
		).forEach { (x, y) -> tracker.addPosition(x, y) }
		tracker.finish()

		assertEquals(400f, tracker.distancePx.toFloat(), EPSILON)
		assertEquals(360f, tracker.turnDegrees.toFloat(), EPSILON)
	}

	@Test
	fun `straight drag does not accumulate turn`() {
		val tracker = DragTracker(0f, 0f)
		listOf(10f, 20f, 30f).forEach { x -> tracker.addPosition(x, 0f) }

		assertEquals(30f, tracker.distancePx.toFloat(), EPSILON)
		assertEquals(0f, tracker.turnDegrees.toFloat(), EPSILON)
	}
}
