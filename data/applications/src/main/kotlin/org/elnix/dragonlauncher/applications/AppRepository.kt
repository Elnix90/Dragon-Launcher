package org.elnix.dragonlauncher.applications

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.UserHandle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.elnix.dragonlauncher.StringNormalizer
import org.elnix.dragonlauncher.appoverrides.AppOverridesManager
import org.elnix.dragonlauncher.base.model.enumsui.select.WorkspaceViewMode
import org.elnix.dragonlauncher.base.model.models.AppCategory.Companion.mapAppToSection
import org.elnix.dragonlauncher.base.model.models.Application
import org.elnix.dragonlauncher.base.model.models.LauncherApp
import org.elnix.dragonlauncher.base.model.models.ResultScore
import org.elnix.dragonlauncher.base.model.models.SystemApp
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.CacheKey
import org.elnix.dragonlauncher.base.model.serializables.Profile
import org.elnix.dragonlauncher.base.model.serializables.Workspace
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.All
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.Custom
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.NotInNests
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.Private
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.System
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.User
import org.elnix.dragonlauncher.base.model.serializables.WorkspaceType.Work
import org.elnix.dragonlauncher.compat.PackageManagerCompat
import org.elnix.dragonlauncher.points.PointsService
import org.elnix.dragonlauncher.profiles.ProfileManager
import org.elnix.dragonlauncher.settings.stores.map.DrawerSettingsStore
import org.elnix.dragonlauncher.workspaces.WorkspacesManager
import kotlin.time.Duration.Companion.milliseconds

interface AppRepository {
	fun getAllApps(): Flow<ImmutableList<Application>>

	/**
	 * Monotonic revision of the installed-app snapshot.
	 *
	 * Starts at `0` (no app list published yet) and is bumped exactly when the *set* of installed
	 * apps changes - a package added/removed, or the very first successful load. A no-op refresh
	 * never bumps it.
	 *
	 * Combine on this to re-resolve anything derived from an [Application] (icons, badges, …) the
	 * moment the app list becomes available or changes, instead of sampling a possibly-empty list
	 * once and caching the `null` forever.
	 */
	val appsRevision: StateFlow<Int>

	/**
	 * Number of currently known apps, including system-only ones.
	 *
	 * Exists so app-derived caches can be sized from the real app list instead of a fixed
	 * capacity.
	 */
	val appsCount: StateFlow<Int>

	fun search(
		query: String,
		workspace: Workspace,
		workspaceViewMode: WorkspaceViewMode
	): Flow<ImmutableList<Application>>

	suspend fun refreshApps()

	/**
	 * Finds an app from a [Action.LaunchApp].
	 *
	 * The package name and the profile are compared.
	 * The profile if passed through [ProfileManager.resolveProfile] in order to correct any profile serialization issues
	 * After correction, both package name and profile must match exactly
	 *
	 * @param action the requested action to convert to application
	 * @return A flow of the nullable app
	 */
	fun findOne(action: Action.LaunchApp): Flow<Application?>

	/**
	 * Retrieve the actual app from a [Action.LaunchApp].
	 * Same function as findOne but returns an instant [Application] not a [Flow]
	 * @see findOne
	 *
	 * @param action the requested action to convert to application
	 * @return the found corresponding application or null if none matches     *
	 */
	suspend fun fromAction(action: Action.LaunchApp): Application?

	fun queryAppShortcuts(packageName: String): List<ShortcutInfo>

	fun loadShortcutIcon(packageName: String, shortcutId: String, sizePx: Int = 48): Bitmap?
}

@OptIn(FlowPreview::class)
internal class AppRepositoryImpl(
	private val ctx: Context,
	private val profileManager: ProfileManager,
	private val pointService: PointsService,
	private val packageManagerCompat: PackageManagerCompat,
	private val appOverridesManager: AppOverridesManager,
	private val workspacesManager: WorkspacesManager,
	private val stringNormalizer: StringNormalizer
) : AppRepository {
	private val scope = CoroutineScope(Dispatchers.Default + Job())

	private val launcherApps =
		ctx.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps

	private val installedApps = MutableStateFlow<List<Application>>(emptyList())
	private val launchableApps = MutableStateFlow<List<Application>>(emptyList())
	private val systemApps = MutableStateFlow<List<Application>>(emptyList())

	private val _appsRevision = MutableStateFlow(0)
	override val appsRevision: StateFlow<Int> = _appsRevision.asStateFlow()

	private val _appsCount = MutableStateFlow(0)
	override val appsCount: StateFlow<Int> = _appsCount.asStateFlow()

	/**
	 * Installed apps indexed by `(packageName, profile)`, rebuilt on every refresh.
	 *
	 * Icon resolution used to walk the whole app list to find the [Application] behind an action,
	 * once per provider and once per drawer row. The index makes those lookups O(1).
	 */
	private val appsIndex = MutableStateFlow<Map<Pair<String, Profile>, Application>>(emptyMap())

	/**
	 * Keys of the last published app set. Only ever touched while holding [mutex], so it needs
	 * no synchronization of its own.
	 */
	private var lastAppKeys: Set<CacheKey> = emptySet()

	private val profiles = profileManager.activeProfiles

	private val mutex = Mutex()

	/**
	 * Refresh trigger shared by every [LauncherApps.Callback] and the profile listener.
	 * [refreshRequests] is debounced, so a burst of package events yields one rebuild.
	 */
	private val refreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

	private fun requestRefresh() {
		refreshRequests.tryEmit(Unit)
	}

	init {
		launcherApps.registerCallback(
			object : LauncherApps.Callback() {
				override fun onShortcutsChanged(packageName: String, shortcuts: MutableList<ShortcutInfo>, user: UserHandle) {
					requestRefresh()
				}

				override fun onPackagesSuspended(packageNames: Array<out String>?, user: UserHandle?) {
					requestRefresh()
				}

				override fun onPackagesUnsuspended(packageNames: Array<out String>?, user: UserHandle?) {
					requestRefresh()
				}

				override fun onPackageAdded(packageName: String, user: UserHandle) {
					requestRefresh()
				}

				override fun onPackageRemoved(packageName: String, user: UserHandle) {
					requestRefresh()
				}

				override fun onPackageChanged(packageName: String, user: UserHandle) {
					requestRefresh()
				}

				override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
					requestRefresh()
				}

				override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
					requestRefresh()
				}
			},
			Handler(Looper.getMainLooper())
		)

		// Initial load
		scope.launch {
			refreshApps()
		}

		// Android fires several callbacks per install/update, so collapse a burst of package events
		// into a single rebuild instead of running one full refresh per event.
		scope.launch {
			refreshRequests
				.debounce(REFRESH_COALESCE_MS.milliseconds)
				.collect { refreshApps() }
		}

		// Listen for profile changes, but only rebuild when the profile set actually changes: the
		// flow re-emits on unrelated profile state updates (lock state, quiet mode, ...).
		scope.launch {
			profiles
				.map { it.toSet() }
				.distinctUntilChanged()
				.drop(1)
				.collect { requestRefresh() }
		}
	}

	override suspend fun refreshApps() {
		mutex.withLock {
			val allApps = mutableListOf<Application>()
			val launchable = mutableListOf<Application>()
			val system = mutableListOf<Application>()

			val launchableActivityInfos = packageManagerCompat.getLaunchableApps()
			val allApplicationInfos = packageManagerCompat.getAllApplications()
			// One bulk query instead of a getPackageInfo binder call per app.
			val versionNames = packageManagerCompat.getVersionNames()

			val profileMap = profiles.first().associateBy { it.userHandle.hashCode() }

			launchableActivityInfos.forEach { activityInfo ->
				val app = createLauncherApp(activityInfo, profileMap, versionNames)
				if (app != null) {
					allApps.add(app)
					launchable.add(app)
				}
			}

			val launchablePackages =
				launchableActivityInfos.mapTo(mutableSetOf()) { it.componentName.packageName }

			allApplicationInfos.forEach { appInfo ->
				val isLaunchable = appInfo.packageName in launchablePackages

				if (!isLaunchable && appInfo.packageName != ctx.packageName) {
					val app = createSystemApp(appInfo, profileMap, versionNames)
					if (app != null) {
						allApps.add(app)
						system.add(app)
					}
				}
			}

			// Published before the lists so a reader woken by them never sees a stale index.
			appsIndex.value = allApps.associateBy { it.packageName to it.profile }

			installedApps.value = allApps
			launchableApps.value = launchable
			systemApps.value = system
			_appsCount.value = allApps.size

			// Publish a new revision only when the set of apps actually changed, so app-derived
			// consumers (icons, badges) re-resolve on real add/remove events without thrashing
			// on no-op refreshes. Running under [mutex] keeps the compare-and-set race-free.
			val newAppKeys = allApps.mapTo(mutableSetOf()) { it.key }
			if (newAppKeys != lastAppKeys) {
				lastAppKeys = newAppKeys
				_appsRevision.update { it + 1 }
			}
		}
	}

	private fun createLauncherApp(
		activityInfo: LauncherActivityInfo,
		profileMap: Map<Int, Profile>,
		versionNames: Map<String, String?>
	): Application? {
		val applicationInfo = activityInfo.applicationInfo ?: return null

		try {
			activityInfo.componentName.packageName
		} catch (_: Exception) {
			return null
		}

		if (applicationInfo.packageName == ctx.packageName && !ctx.packageName.endsWith(".debug")) {
			return null
		}

		val profile = profileMap[activityInfo.user.hashCode()] ?: return null
		val versionName = versionNames[applicationInfo.packageName]
		val category = mapAppToSection(applicationInfo)

		return LauncherApp(
			launcherActivityInfo = activityInfo,
			versionName = versionName,
			profile = profile,
			category = category,
			isSuspended = activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SUSPENDED != 0,
			installTime = activityInfo.firstInstallTime
		)
	}

	private fun createSystemApp(
		appInfo: ApplicationInfo,
		profileMap: Map<Int, Profile>,
		versionNames: Map<String, String?>
	): Application? {
		if (appInfo.packageName == ctx.packageName) return null

		val profile = profileMap.values.firstOrNull() ?: return null
		val versionName = versionNames[appInfo.packageName]

		return SystemApp(
			ctx = ctx,
			applicationInfo = appInfo,
			versionName = versionName,
			profile = profile,
			isSuspended = appInfo.flags and ApplicationInfo.FLAG_SUSPENDED != 0
		)
	}

	override fun getAllApps(): Flow<ImmutableList<Application>> =
		installedApps
			.map {
				it.toImmutableList()
			}.withCustomLabels(appOverridesManager)

	override fun findOne(
		action: Action.LaunchApp
	): Flow<Application?> =
		combine(appsIndex, appOverridesManager.appOverrides.flow) { _, _ -> findCurrent(action) }

	override suspend fun fromAction(action: Action.LaunchApp): Application? = findCurrent(action)

	/**
	 * Looks [action] up in the current snapshot.
	 *
	 * Icon providers call this once per icon they build, so it must not allocate a flow chain: reading the
	 * two state holders directly is equivalent to the first emission of [findOne].
	 */
	private suspend fun findCurrent(action: Action.LaunchApp): Application? {
		// Resolve the stored profile to the live one, as the persisted userHandle
		// may have been serialized incorrectly (e.g. by older versions).
		val profile = profileManager.resolveProfile(action.profile) ?: return null
		val app = appsIndex.value[action.packageName to profile] ?: return null
		return app.withCustomLabel(appOverridesManager.appOverrides.value[app.key])
	}

	/**
	 * Returns a filtered and sorted list of apps for the specified workspace as a reactive Flow.
	 *
	 * @param workspaces The target workspaces to search in
	 * @param workspaceViewMode To pick what kind of apps are shown (All, Only Added or Only Removed), used in the Workspace details screen.
	 * @return Flow of filtered, sorted, and resolved [Application] list
	 *
	 * @see WorkspaceType for base filtering behavior
	 */
	private fun appsForWorkspaces(
		workspaces: Array<Workspace>,
		workspaceViewMode: WorkspaceViewMode
	): Flow<List<Application>> =
		getAllApps().map { apps ->
			val allFinal = mutableSetOf<Application>()

			for ((_, type, appIds1, removedAppIds1) in workspaces) {
				val appIds = appIds1 ?: emptySet()
				val removedAppIds = removedAppIds1 ?: emptySet()

				val workspaceFiltered =
					when (workspaceViewMode) {
						WorkspaceViewMode.Added -> {
							apps.filter { it.key in appIds }
						}

						WorkspaceViewMode.Removed -> {
							apps.filter { it.key in removedAppIds }
						}

						WorkspaceViewMode.Default -> {
							val base =
								when (type) {
									All -> {
										apps
									}

									Custom -> {
										emptyList()
									}

									User -> {
										apps.filter { !it.isWork && !it.isPrivate && it.isLaunchable }
									}

									System -> {
										apps.filter { it.isSystem }
									}

									Work -> {
										apps.filter { it.isWork && it.isLaunchable }
									}

									Private -> {
										apps.filter { it.isPrivate && it.isLaunchable }
									}

									NotInNests -> {
										val pointsApps =
											pointService.points.value.values
												.filter { it.action is Action.LaunchApp }
												.mapTo(mutableSetOf()) {
													it.action
												}
										apps.filter {
											!it.isWork &&
												!it.isPrivate &&
												it.isLaunchable &&
												it.action !in pointsApps
										}
									}
								}

							val added = apps.filter { it.key in appIds }

							// Use the base list, and add the filtered manually-added apps, then remove explicitly removed ones
							(base + added)
								.distinctBy { it.key }
								.filter { it.key !in removedAppIds }
								.sortedBy { it.label.lowercase() }
						}
					}
				allFinal.addAll(workspaceFiltered)
			}
			allFinal.toList()
		}

	private val searchAllWorkspacesOnlyWhenFirstCharIs =
		DrawerSettingsStore.searchAllWorkspacesOnlyWhenFirstCharIs.flow(
			ctx
		)
	private val disableAutoLaunchWhenFirstCharIs = DrawerSettingsStore.disableAutoLaunchWhenFirstCharIs.flow(ctx)

	@OptIn(ExperimentalCoroutinesApi::class)
	override fun search(
		query: String,
		workspace: Workspace,
		workspaceViewMode: WorkspaceViewMode
	): Flow<ImmutableList<Application>> {
		return combine(
			searchAllWorkspacesOnlyWhenFirstCharIs,
			disableAutoLaunchWhenFirstCharIs,
			workspacesManager.workspaces.flow
		) { workspaceFirstChar, disableFirstChar, workspaces ->

			val workspaces =
				if (workspaceFirstChar.isNotEmpty() &&
					query.isNotEmpty() &&
					workspaceFirstChar.first() == query.first()
				) {
					workspaces.filter { it.enabled }.toTypedArray()
				} else {
					arrayOf(workspace)
				}

			var normalizedQuery = stringNormalizer.normalize(query)

			if (workspaceFirstChar.isNotEmpty() && normalizedQuery.startsWith(workspaceFirstChar)) {
				normalizedQuery = normalizedQuery.drop(1)
			}

			if (disableFirstChar.isNotEmpty() && normalizedQuery.startsWith(disableFirstChar)) {
				normalizedQuery = normalizedQuery.drop(1)
			}

			workspaces to normalizedQuery
		}.flatMapLatest { pair ->
			val workspace = pair.first
			val normalizedQuery = pair.second

			appsForWorkspaces(workspace, workspaceViewMode)
				.map { apps ->
					val normalizerId = stringNormalizer.id
					val appResults = mutableListOf<Application>()

					if (query.isEmpty()) {
						appResults.addAll(apps)
					} else {
						appResults.addAll(
							apps.mapNotNull { app ->
								val cachedLabel = app.cachedNormalizerResult
								val score =
									ResultScore.from(
										query = normalizedQuery,
										primaryFields =
											listOf(
												if (cachedLabel?.first == normalizerId) {
													cachedLabel.second
												} else {
													stringNormalizer.normalize(app.label).also {
														app.cachedNormalizerResult = normalizerId to it
													}
												}
											),
										secondaryFields = appOverridesManager.getAliasesForApp(app).first()
									)
								if (score.score < 0.8f) return@mapNotNull null
								app
							}
						)
					}
					appResults.sort()
					appResults.toImmutableList()
				}.withCustomLabels(appOverridesManager)
		}
	}

	override fun queryAppShortcuts(packageName: String): List<ShortcutInfo> =
		packageManagerCompat.queryAppShortcuts(packageName)

	override fun loadShortcutIcon(packageName: String, shortcutId: String, sizePx: Int): Bitmap? =
		packageManagerCompat.loadShortcutIcon(packageName, shortcutId, sizePx)
}

/**
 * How long a burst of package events is coalesced before rebuilding the app list. Kept short
 * enough that an installation shows up almost immediately, long enough to swallow the several
 * callbacks a single install/update emits.
 */
private const val REFRESH_COALESCE_MS = 300L
