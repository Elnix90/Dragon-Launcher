package org.elnix.dragonlauncher.usagestats

import org.junit.Assert.assertEquals
import org.junit.Test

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

		assertEquals(400.0, tracker.distancePx, 0.001)
		assertEquals(360.0, tracker.turnDegrees, 0.001)
	}

	@Test
	fun `straight drag does not accumulate turn`() {
		val tracker = DragTracker(0f, 0f)
		listOf(10f, 20f, 30f).forEach { x -> tracker.addPosition(x, 0f) }

		assertEquals(30.0, tracker.distancePx, 0.001)
		assertEquals(0.0, tracker.turnDegrees, 0.001)
	}
}
