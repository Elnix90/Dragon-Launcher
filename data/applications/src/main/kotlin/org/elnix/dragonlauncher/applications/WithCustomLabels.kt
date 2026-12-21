package org.elnix.dragonlauncher.applications

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.elnix.dragonlauncher.appoverrides.AppOverridesManager
import org.elnix.dragonlauncher.base.model.models.Application
import org.elnix.dragonlauncher.base.model.serializables.AppOverride

/**
 * Returns this app with the user overrides of [override] applied.
 *
 * Shared by the whole-list mapping and by the single-app lookups of the repository, so a lookup
 * returns the same object shape as the matching entry of the published list.
 */
fun Application.withCustomLabel(override: AppOverride?): Application {
	if (override == null) return this
	val labelled = override.customName?.let { overrideLabel(it) } ?: this
	return override.customCategory?.let { labelled.overrideCategory(it) } ?: labelled
}

fun Flow<ImmutableList<Application>>.withCustomLabels(
	appOverridesManager: AppOverridesManager
): Flow<ImmutableList<Application>> =
	combine(appOverridesManager.appOverrides.flow) { items, state ->
		items.map { it.withCustomLabel(state[it.key]) }.toImmutableList()
	}
