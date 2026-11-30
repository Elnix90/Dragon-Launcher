package org.elnix.dragonlauncher.models

import android.content.pm.ShortcutInfo
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.elnix.dragonlauncher.StringNormalizer
import org.elnix.dragonlauncher.applications.AppRepository
import org.elnix.dragonlauncher.appoverrides.AppOverridesManager
import org.elnix.dragonlauncher.appshortcuts.AppShortcutRepository
import org.elnix.dragonlauncher.base.model.enumsui.select.WorkspaceViewMode
import org.elnix.dragonlauncher.base.model.models.Application
import org.elnix.dragonlauncher.base.model.models.AutoLaunchResolver
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.Profile
import org.elnix.dragonlauncher.base.model.serializables.Workspace
import org.elnix.dragonlauncher.compat.LauncherActivity
import org.elnix.dragonlauncher.compat.PackageManagerCompat
import org.elnix.dragonlauncher.icons.IconPack
import org.elnix.dragonlauncher.icons.IconPackManager
import org.elnix.dragonlauncher.models.utils.viewModelInitialized
import org.elnix.dragonlauncher.notifications.NotificationService
import org.elnix.dragonlauncher.permissions.PermissionGroup
import org.elnix.dragonlauncher.permissions.PermissionsManager
import org.elnix.dragonlauncher.recents.RecentsService
import org.elnix.dragonlauncher.workspaces.WorkspacesManager
import javax.inject.Inject

@Stable
@HiltViewModel
class DrawerViewModel
	@Inject
	constructor(
		private val appsRepository: AppRepository,
		private val shortcutRepository: AppShortcutRepository,
		private val recentsService: RecentsService,
		private val permissionsManager: PermissionsManager,
		private val iconPackManager: IconPackManager,
		private val packageManagerCompat: PackageManagerCompat,
		val appOverrideManager: AppOverridesManager,
		val workspaceManager: WorkspacesManager,
		stringNormalizer: StringNormalizer
	) : ViewModel() {
		private val autoLaunchResolver = AutoLaunchResolver(stringNormalizer)
		var drawerHomeHandler: MutableState<(() -> Unit)?> = mutableStateOf(null)

		val allApps: StateFlow<List<Application>> =
			appsRepository.getAllApps().stateIn(
				viewModelScope,
				SharingStarted.Eagerly,
				emptyList()
			)

		// Only used for preview, the real user apps getter are using the appsForWorkspace function
		val userApps: StateFlow<List<Application>> =
			allApps
				.map { list ->
					list.filter { it.isLaunchable && !it.isWork && !it.isSystem && !it.isPrivate }
				}.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

		val notifications: Array<out StatusBarNotification?>?
			get() = NotificationService.getInstance()?.activeNotifications

		fun isAppInstalled(packageName: String): StateFlow<Boolean> =
			allApps
				.map { apps ->
					apps.any { it.packageName == packageName }
				}.stateIn(
					viewModelScope,
					SharingStarted.Lazily,
					false
				)

		val searchQuery: MutableState<String> = mutableStateOf("")

		fun clearSearchQuery() {
			searchQuery.value = ""
		}

		fun findOne(action: Action.LaunchApp): Flow<Application?> = appsRepository.findOne(action)

		suspend fun fromAction(action: Action.LaunchApp): Application? = appsRepository.fromAction(action)

		fun search(
			workspace: Workspace,
			workspaceViewMode: WorkspaceViewMode = WorkspaceViewMode.Default
		): StateFlow<List<Application>> =
			appsRepository
				.search(
					searchQuery.value.trim(),
					workspace = workspace,
					workspaceViewMode = workspaceViewMode
				).stateIn(
					viewModelScope,
					SharingStarted.Eagerly,
					emptyList()
				)

		fun resolveAutoLaunchTarget(
			query: String,
			results: List<Application>,
			autoOpenSingleMatch: Boolean,
			disableAutoLaunchWhenFirstCharIs: String
		): Application? =
			autoLaunchResolver.resolve(
				query = query,
				results = results,
				autoOpenSingleMatch = autoOpenSingleMatch,
				disableAutoLaunchWhenFirstCharIs = disableAutoLaunchWhenFirstCharIs,
				labelOf = { it.label },
				aliasesOf = { app ->
					appOverrideManager.appOverrides.value[app.key]
						?.aliases
						.orEmpty()
				}
			)

		fun reloadApps(): Job =
			viewModelScope.launch {
				appsRepository.refreshApps()
			}

		fun getRecentApps(count: Int): StateFlow<List<Application>> = recentsService.getRecentApps(count)

		val selectedWorkspaceId: StateFlow<String> =
			workspaceManager.selectedWorkspaceId.stateIn(
				scope = viewModelScope,
				started = SharingStarted.Lazily,
				initialValue = "User"
			)

		/**
		 * Returns a flow containing only the active workspaces.
		 * It shares the flow using [SharingStarted.Eagerly] and its really important,
		 * so that the flow always receives the correct workspaces, and not an emptyList when it starts to collect it
		 */
		val activeWorkspaces: StateFlow<List<Workspace>> =
			workspaceManager.workspaces.flow
				.map { workspaces ->
					workspaces.filter { it.enabled }
				}.stateIn(
					scope = viewModelScope,
					started = SharingStarted.Eagerly,
					initialValue = emptyList()
				)

		fun queryAppShortcuts(packageName: String): List<ShortcutInfo> =
			appsRepository.queryAppShortcuts(
				packageName
			)

		/**
		 * Lists every launcher activity of every app for the given [profiles]
		 */
		suspend fun getLauncherActivities(profiles: List<Profile>): List<LauncherActivity> =
			withContext(Dispatchers.IO) {
				packageManagerCompat.getLauncherActivities(profiles)
			}

		fun hasNotificationsPermission(): StateFlow<Boolean> = permissionsManager.hasPermission(PermissionGroup.NotificationsAccess)

		fun requestNotificationsPermission() {
			permissionsManager.requestPermission(PermissionGroup.NotificationsAccess)
		}

		fun getInstalledIconPacks(): Flow<List<IconPack>> = iconPackManager.getInstalledIconPacks()

		fun searchShortcuts(searchQuery: String): Flow<ImmutableList<ShortcutInfo>> = shortcutRepository.search(searchQuery)

		init {
			viewModelInitialized()
		}
	}
