package org.elnix.dragonlauncher.migration

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.elnix.dragonlauncher.settings.AllStores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DataStoreMigratorTest {
	@get:Rule
	val tempFolder = TemporaryFolder()

	private val migrator = DataStoreMigrator()

	@Test
	fun migratesPointsAndNestsJsonArrays(): Unit = runBlocking {
		val file = tempFolder.newFile("AppDatastore.preferences_pb")
		val points = """[{"offset":"1.0,2.0"}]"""
		val nests = """[{"id":1}]"""
		val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
		PreferenceDataStoreFactory.create(scope = scope) { file }.edit { prefs ->
			prefs[stringPreferencesKey("points_points")] = points
			prefs[stringPreferencesKey("nests_nests")] = nests
			prefs[stringPreferencesKey("dead_unknown")] = "ignored"
		}
		scope.cancel()

		val result = migrator.readLegacyRows(file, AllStores)

		assertEquals(emptyList<String>(), result.errors)
		assertEquals(listOf("dead_unknown"), result.skippedKeys)
		val rows = result.rows.associate { it.fullKey to it.value }
		assertEquals(points, rows["points_points"])
		assertEquals(nests, rows["nests_nests"])
	}

	@Test
	fun emptyFileReturnsNoRows(): Unit = runBlocking {
		val result = migrator.readLegacyRows(tempFolder.newFile("empty.preferences_pb"), AllStores)
		assertTrue(result.rows.isEmpty())
		assertTrue(result.errors.isEmpty())
		assertTrue(result.skippedKeys.isEmpty())
	}
}
