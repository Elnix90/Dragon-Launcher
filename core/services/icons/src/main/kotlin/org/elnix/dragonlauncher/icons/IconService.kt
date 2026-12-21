package org.elnix.dragonlauncher.icons

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import io.github.elnix90.logging.logW
import io.github.elnix90.shared.base.SettingFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.elnix.dragonlauncher.ICONS_TAG
import org.elnix.dragonlauncher.applications.AppRepository
import org.elnix.dragonlauncher.appoverrides.AppOverridesManager
import org.elnix.dragonlauncher.appshortcuts.AppShortcutRepository
import org.elnix.dragonlauncher.base.DragonCache
import org.elnix.dragonlauncher.base.icons.LauncherIcon
import org.elnix.dragonlauncher.base.icons.StaticLauncherIcon
import org.elnix.dragonlauncher.base.icons.TransparentLayer
import org.elnix.dragonlauncher.base.model.models.Application
import org.elnix.dragonlauncher.base.model.serializables.Action
import org.elnix.dragonlauncher.base.model.serializables.AdaptifiedLegacyIcon
import org.elnix.dragonlauncher.base.model.serializables.CacheKey
import org.elnix.dragonlauncher.base.model.serializables.CustomIcon
import org.elnix.dragonlauncher.base.model.serializables.CustomIcon.Companion.getProperties
import org.elnix.dragonlauncher.base.model.serializables.CustomIconPackIcon
import org.elnix.dragonlauncher.base.model.serializables.CustomIconProperties
import org.elnix.dragonlauncher.base.model.serializables.CustomTextIcon
import org.elnix.dragonlauncher.base.model.serializables.DefaultPlaceholderIcon
import org.elnix.dragonlauncher.base.model.serializables.ForceThemedIcon
import org.elnix.dragonlauncher.base.model.serializables.Point
import org.elnix.dragonlauncher.base.model.serializables.UnmodifiedSystemDefaultIcon
import org.elnix.dragonlauncher.colors.ColorService
import org.elnix.dragonlauncher.icons.providers.ActionIconProvider
import org.elnix.dragonlauncher.icons.providers.ActivityIconProvider
import org.elnix.dragonlauncher.icons.providers.CalendarIconProvider
import org.elnix.dragonlauncher.icons.providers.CompatIconProvider
import org.elnix.dragonlauncher.icons.providers.CustomIconPackIconProvider
import org.elnix.dragonlauncher.icons.providers.CustomTextIconProvider
import org.elnix.dragonlauncher.icons.providers.DynamicClockIconProvider
import org.elnix.dragonlauncher.icons.providers.IconPackIconProvider
import org.elnix.dragonlauncher.icons.providers.IconProvider
import org.elnix.dragonlauncher.icons.providers.PlaceholderIconProvider
import org.elnix.dragonlauncher.icons.providers.ShortcutIconProvider
import org.elnix.dragonlauncher.icons.providers.SystemIconProvider
import org.elnix.dragonlauncher.icons.providers.ThemedPlaceholderIconProvider
import org.elnix.dragonlauncher.icons.providers.getFirstIcon
import org.elnix.dragonlauncher.icons.transformations.ForceThemedIconTransformation
import org.elnix.dragonlauncher.icons.transformations.LauncherIconTransformation
import org.elnix.dragonlauncher.icons.transformations.LegacyToAdaptiveTransformation
import org.elnix.dragonlauncher.icons.transformations.transform
import org.elnix.dragonlauncher.ktx.dp
import org.elnix.dragonlauncher.ktx.isAtLeastApiLevel
import org.elnix.dragonlauncher.points.PointsService
import org.elnix.dragonlauncher.settings.stores.map.DrawerSettingsStore

private object PointIconCache : DragonCache<CacheKey, LauncherIcon>(200)

private object ActionIconCache : DragonCache<CacheKey, LauncherIcon>(Action.actionsNumber)

private object ShortcutIconCache : DragonCache<CacheKey, LauncherIcon>(50)

private object ActivityIconCache : DragonCache<CacheKey, LauncherIcon>(50)

private object DrawerIconCache : DragonCache<CacheKey, LauncherIcon>(200)

/**
 * Upper bound for the drawer icon cache.
 *
 * It covers several full drawer pages plus scroll slack, so scrolling stays warm, while keeping the
 * retained icon layers bounded on devices with a large app list.
 */
private const val MAX_DRAWER_ICON_CACHE_SIZE = 96

class IconService internal constructor(
	private val ctx: Context,
	private val iconPackManager: IconPackManager,
	private val iconSettingsRepository: IconSettingsRepository,
	private val appRepository: AppRepository,
	private val shortcutRepository: AppShortcutRepository,
	private val appOverrideManager: AppOverridesManager,
	private val pointService: PointsService,
	colorService: ColorService
) {
	private val density = Density(ctx.dp)

	private val appReceiver =
		object : BroadcastReceiver() {
			override fun onReceive(context: Context?, intent: Intent?) {
				requestIconPackListUpdate()
			}
		}

	private val iconSettings = iconSettingsRepository.settings
	private val extraColors = colorService.extraColors

	private val scope = CoroutineScope(Job() + Dispatchers.Default)

	private val defaultPoint: SettingFlow<Point> = pointService.defaultPoint

	private val iconSize = DrawerSettingsStore.iconSize.flow(ctx)

	private val iconProviders: MutableStateFlow<List<IconProvider>> = MutableStateFlow(listOf())

	/**
	 * Identity of everything that can change a rendered icon: the icon settings, the extra colors and
	 * the installed icon packs.
	 *
	 * The provider and transformation lists are rebuilt into brand-new objects on every setting or icon
	 * pack emission, so their identity hash codes change even when the rendered result would be the same.
	 * Using them in a cache key orphaned every cached icon on each rebuild. This signature only changes
	 * when the inputs that actually affect rendering change.
	 */
	@Volatile
	private var providersSignature: Int = 0

	/** Bumped whenever the installed icon packs are (re)loaded, since that can change their content. */
	private var iconPacksRevision: Int = 0

	/** Whether [providersSignature] already describes a published provider list. */
	private var providersSignaturePublished: Boolean = false

	/**
	 * Signal that installed icon packs have been updated. Force a reload of all icons.
	 */
	private val iconPacksUpdated = MutableSharedFlow<Unit>(1)

	private val transformations: MutableStateFlow<List<LauncherIconTransformation>> =
		MutableStateFlow(
			listOf()
		)

	private var settingsTint: Int? = null
	private var iconPackForegroundScale = iconSettingsRepository.defaultSettings.foregroundScale
	private var iconPackBackgroundScale = iconSettingsRepository.defaultSettings.backgroundScale
	private var otherForegroundScale: Float? = null
	private var otherBackgroundScale: Float? = null

	init {
		requestIconPackListUpdate()
		ctx.registerReceiver(
			appReceiver,
			IntentFilter().apply {
				addAction(Intent.ACTION_PACKAGE_REPLACED)
				addAction(Intent.ACTION_PACKAGE_ADDED)
				addAction(Intent.ACTION_PACKAGE_REMOVED)
				addAction(Intent.ACTION_MY_PACKAGE_REPLACED)
				addAction(Intent.ACTION_PACKAGE_CHANGED)
				addDataScheme("package")
			}
		)

		iconPacksUpdated.tryEmit(Unit)

		// Size the drawer cache from the real app list instead of a fixed capacity, but never let it
		// grow to one entry per installed app: only a screen or two is ever visible at once, and each
		// entry keeps the app's icon layers (and their drawables) alive.
		scope.launch {
			appRepository.appsCount.collect { count ->
				DrawerIconCache.updateMaxCacheSize(count.coerceAtMost(MAX_DRAWER_ICON_CACHE_SIZE))
			}
		}

		// Icon Settings reactive update to keep providers up-to-date
		scope.launch {
			combine(
				iconSettingsRepository.settings.distinctUntilChanged(),
				extraColors
			) { settings, colors ->
				settingsTint = settings.iconsTint?.toArgb()
				iconPackForegroundScale = settings.foregroundScale
				iconPackBackgroundScale = settings.backgroundScale
				otherForegroundScale = settings.foregroundScale.takeUnless { settings.onlyScaleIconPacks }
				otherBackgroundScale = settings.backgroundScale.takeUnless { settings.onlyScaleIconPacks }
				Pair(settings, colors)
			}.collectLatest { (settings, extraColors) ->
				iconPacksUpdated.collectLatest {

					fun tint(): Int? = if (!settings.onlyTintIconPacks) settings.iconsTint?.toArgb() else null

					val providers = mutableListOf<IconProvider>()

					// the most important provider, the first one, returns null to let the other providers compute
					providers.add(
						ActionIconProvider(
							ctx = ctx,
							extraColors = extraColors,
							foregroundScale = otherForegroundScale
						)
					)

					providers.add(
						ShortcutIconProvider(
							ctx,
							shortcutRepository,
							themed = settings.themedIcons,
							tint = tint(),
							foregroundScale = otherForegroundScale,
							backgroundScale = otherBackgroundScale
						)
					)

					providers.add(
						ActivityIconProvider(
							ctx = ctx,
							themed = settings.themedIcons,
							tint = tint(),
							foregroundScale = otherForegroundScale,
							backgroundScale = otherBackgroundScale
						)
					)

					if (!settings.iconPack.isNullOrBlank()) {
						val pack = iconPackManager.getIconPack(settings.iconPack!!)
						if (pack != null) {
							providers.add(
								IconPackIconProvider(
									ctx = ctx,
									appRepository = appRepository,
									iconPack = pack,
									tint = settings.iconsTint?.toArgb(),
									iconPackManager = iconPackManager,
									allowThemed = settings.themedIcons,
									foregroundScale = iconPackForegroundScale,
									backgroundScale = iconPackBackgroundScale
								)
							)
						} else {
							logW(ICONS_TAG) { "Icon pack ${settings.iconPack} not found" }
						}
					}

					providers.add(
						DynamicClockIconProvider(
							ctx = ctx,
							appRepository = appRepository,
							themed = settings.themedIcons,
							tint = tint(),
							foregroundScale = otherForegroundScale,
							backgroundScale = otherBackgroundScale
						)
					)

					providers.add(
						CalendarIconProvider(
							ctx = ctx,
							appRepository = appRepository,
							themed = settings.themedIcons,
							tint = tint(),
							foregroundScale = otherForegroundScale,
							backgroundScale = otherBackgroundScale
						)
					)
					if (!isAtLeastApiLevel(33)) {
						providers.add(
							CompatIconProvider(
								appRepository = appRepository,
								ctx = ctx,
								themed = settings.themedIcons,
								tint = tint(),
								foregroundScale = otherForegroundScale,
								backgroundScale = otherBackgroundScale
							)
						)
					}
					providers.add(
						SystemIconProvider(
							appRepository = appRepository,
							themedIcons = settings.themedIcons,
							tint = tint(),
							foregroundScale = otherForegroundScale,
							backgroundScale = otherBackgroundScale
						)
					)

					val fallbackProvider =
						if (settings.themedIcons) {
							ThemedPlaceholderIconProvider(
								appRepository = appRepository,
								ctx = ctx,
								foregroundScale = otherForegroundScale,
								backgroundScale = otherBackgroundScale
							)
						} else {
							PlaceholderIconProvider(
								ctx = ctx,
								appRepository = appRepository,
								foregroundScale = otherForegroundScale,
								backgroundScale = otherBackgroundScale
							)
						}
					providers.add(fallbackProvider)

					val transformations = mutableListOf<LauncherIconTransformation>()

					if (settings.adaptify) {
						transformations.add(
							LegacyToAdaptiveTransformation(
								baseForegroundScale = 0.7f,
								foregroundScaleFactor = otherForegroundScale,
								backgroundScale = otherBackgroundScale
							)
						)
					}
					if (settings.themedIcons && settings.forceThemed) {
						transformations.add(
							ForceThemedIconTransformation(otherBackgroundScale)
						)
					}

					val newSignature = listOf(settings, extraColors, iconPacksRevision).hashCode()
					if (providersSignaturePublished && newSignature != providersSignature) {
						// Every existing key is unreachable from now on: reclaim the entries immediately
						// instead of holding two generations of icons until LRU pressure evicts them.
						evictIconCaches()
					}

					// Set before publishing the new lists so a resolution woken by them reads the new signature.
					providersSignature = newSignature
					providersSignaturePublished = true

					this@IconService.iconProviders.value = providers
					this@IconService.transformations.value = transformations
				}
			}
		}
	}

	private fun evictIconCaches() {
		PointIconCache.evictAll()
		ActionIconCache.evictAll()
		ShortcutIconCache.evictAll()
		ActivityIconCache.evictAll()
		DrawerIconCache.evictAll()
	}

	fun getCustomAppIcon(application: Application): Flow<CustomIcon?> =
		appOverrideManager.appOverrides.flow.map {
			it[application.key]?.customIcon
		}

	fun getCustomIconProperties(application: Application): Flow<CustomIconProperties?> =
		appOverrideManager.appOverrides.flow.map {
			it[application.key]?.iconProperties
		}

	/**
	 * Overrides attached to the app [action] launches, exposed as a flow so callers can stay
	 * reactive to drawer edits.
	 *
	 * Resolution goes through [AppRepository.findOne], which performs the profile correction, so the
	 * very same [Application] the drawer keys its overrides with is the one used here.
	 */
	@OptIn(ExperimentalCoroutinesApi::class)
	private fun appOverridesFlow(action: Action): Flow<Pair<CustomIcon?, CustomIconProperties?>> =
		if (action is Action.LaunchApp) {
			appRepository.findOne(action).flatMapLatest { app ->
				if (app != null) {
					combine(getCustomAppIcon(app), getCustomIconProperties(app)) { icon, properties ->
						icon to properties
					}
				} else {
					flowOf(null to null)
				}
			}
		} else {
			flowOf(null to null)
		}

	fun updateMaxPointsCacheSize(newSize: Int) {
		PointIconCache.updateMaxCacheSize(newSize)
	}

	@OptIn(ExperimentalCoroutinesApi::class)
	fun getAppIcon(
		application: Application,
		reload: Boolean = false
	): Flow<LauncherIcon?> {
		val customIcon = getCustomAppIcon(application)
		val iconProperties = getCustomIconProperties(application)

		return combine(customIcon, iconProperties) { customIcon, properties ->
			Pair(customIcon, properties)
		}.flatMapLatest { (customIcon, properties) ->
			val iconSize = iconSize.first()
			val size = (iconSize.value * density.density).toInt()

			resolveCustomAppIcon(application, size, reload, customIcon, properties)
		}
	}

	fun getActionIcon(
		action: Action,
		reload: Boolean = false
	): Flow<LauncherIcon?> {
		return combine(
			iconSize,
			iconProviders,
			transformations,
			appRepository.appsRevision
		) { iconSize, providers, transformations, revision ->
			val size = (iconSize * density.density).value.toInt()

			val cacheKey =
				CacheKey(
					subject = action::class,
					appsRevision = revision,
					customIconHashCode = 0,
					providersHashCode = providersSignature,
					transformationsHashcode = providersSignature
				)

			var icon =
				if (!reload) {
					ActionIconCache[cacheKey]
				} else {
					null
				}

			if (!reload && icon != null) {
				return@combine icon
			}

			icon = providers.getFirstIcon(action, size)

			if (icon != null) {
				icon = icon.transform(transformations)
				ActionIconCache.compute(cacheKey) { icon }
			}
			return@combine icon
		}
	}

//    fun reloadPointIcon(point: Point) {
//        scope.launch {
//            getPointIcon(point, true).first()
//        }
//    }

	fun reloadAllPointIcons() {
		PointIconCache.evictAll()
		pointService.recompose()
	}

	@OptIn(ExperimentalCoroutinesApi::class)
	fun getPointIcon(
		point: Point,
		reload: Boolean = false
	): Flow<LauncherIcon?> =
		defaultPoint.flow.flatMapLatest { defaultPoint ->
			val size = point.getSize(defaultPoint, false)
			resolveCustomPointIcon(point, size, reload)
		}

	fun getShortcutIcon(
		shortcut: Action.LaunchShortcut,
		reload: Boolean = false
	): Flow<LauncherIcon?> {
		return combine(
			iconSize,
			iconProviders,
			transformations,
			appRepository.appsRevision
		) { iconSize, providers, transformations, revision ->
			val size = (iconSize * density.density).value.toInt()

			val cacheKey =
				CacheKey(
					subject = shortcut,
					appsRevision = revision,
					customIconHashCode = 0,
					providersHashCode = providersSignature,
					transformationsHashcode = providersSignature
				)

			var icon =
				if (!reload) {
					ShortcutIconCache[cacheKey]
				} else {
					null
				}

			if (!reload && icon != null) {
				return@combine icon
			}

			icon = providers.getFirstIcon(shortcut, size)

			if (icon != null) {
				icon = icon.transform(transformations)
				ShortcutIconCache.compute(cacheKey) { icon }
			}
			return@combine icon
		}
	}

	/**
	 * Icon of a single launcher activity from an [Action.LaunchActivity].
	 *
	 * Unlike [getActionIcon], the cache is keyed by the action *instance*: apps exposing more
	 * than one launcher activity (e.g. the MIUI dialer) must not share a single class-keyed icon.
	 */
	fun getActivityIcon(
		activity: Action.LaunchActivity,
		reload: Boolean = false
	): Flow<LauncherIcon?> {
		return combine(
			iconSize,
			iconProviders,
			transformations,
			appRepository.appsRevision
		) { iconSize, providers, transformations, revision ->
			val size = (iconSize * density.density).value.toInt()

			val cacheKey =
				CacheKey(
					subject = activity,
					appsRevision = revision,
					customIconHashCode = 0,
					providersHashCode = providersSignature,
					transformationsHashcode = providersSignature
				)

			var icon =
				if (!reload) {
					ActivityIconCache[cacheKey]
				} else {
					null
				}

			if (!reload && icon != null) {
				return@combine icon
			}

			icon = providers.getFirstIcon(activity, size)

			if (icon != null) {
				icon = icon.transform(transformations)
				ActivityIconCache.compute(cacheKey) { icon }
			}
			return@combine icon
		}
	}

	private fun resolveCustomAppIcon(
		application: Application,
		size: Int,
		reload: Boolean,
		customIcon: CustomIcon?,
		iconProperties: CustomIconProperties?
	): Flow<LauncherIcon?> {
		return combine(
			iconProviders,
			transformations,
			appRepository.appsRevision
		) { providers, transformations, revision ->

			val cacheKey =
				CacheKey(
					subject = application.key,
					appsRevision = revision,
					customIconHashCode = 31 * customIcon.hashCode() + providersSignature,
					providersHashCode = providersSignature,
					transformationsHashcode = providersSignature
				)

			var icon =
				if (!reload) {
					DrawerIconCache[cacheKey]
				} else {
					null
				}

			if (!reload && icon != null) {
				return@combine icon
			}

			val provs = if (customIcon != null) getProviders(customIcon) + providers else providers
			val transforms = getTransformations(customIcon) ?: transformations

			icon = provs.getFirstIcon(Action.LaunchApp(application), size)

			if (icon != null) {
				icon = icon.transform(transforms)
				if (iconProperties != null && icon is StaticLauncherIcon) {
					icon = icon.copy(properties = iconProperties)
				}
				DrawerIconCache.compute(cacheKey) { icon }
			}
			return@combine icon
		}
	}

	private fun resolveCustomPointIcon(
		point: Point,
		size: Dp,
		reload: Boolean
	): Flow<LauncherIcon?> {
		// A point that launches an app must track that app's overrides, so editing the app's icon in
		// the drawer propagates here. A point-level custom icon always wins over the app's.
		val appOverrides = appOverridesFlow(point.action)

		return combine(
			iconProviders,
			transformations,
			extraColors,
			appRepository.appsRevision,
			appOverrides
		) { providers, transformations, _, revision, overrides ->
			val (appCustomIcon, appProperties) = overrides

			val pointCustomIcon = point.customIcon
			val customIcon = pointCustomIcon ?: appCustomIcon

			// Mirror the icon that is actually in effect: a point icon carries the point's own
			// properties, an icon inherited from the app carries the app's.
			val effectiveProperties =
				(
					if (pointCustomIcon != null) {
						pointCustomIcon.getProperties().takeIf { it.isNotEmpty } ?: point.iconProperties
					} else {
						point.iconProperties?.takeIf { it.isNotEmpty }
							?: appCustomIcon?.getProperties()?.takeIf { it.isNotEmpty }
							?: appProperties
					}
				).takeIf { it?.isNotEmpty == true }

			val cacheKey =
				CacheKey(
					subject = point.key,
					appsRevision = revision,
					customIconHashCode = 31 * customIcon.hashCode() + effectiveProperties.hashCode(),
					providersHashCode = providersSignature,
					transformationsHashcode = providersSignature
				)

			/**
			 * Tries to find the icon in the point cache, and if not found, create a new one, by searching in the
			 */
			var icon =
				if (!reload) {
					PointIconCache[cacheKey] ?: run {
						when (point.action) {
							is Action.LaunchApp -> {
								DrawerIconCache[cacheKey]
							}

							is Action.LaunchShortcut -> {
								ShortcutIconCache[cacheKey]
							}

							is Action.LaunchActivity -> {
								ActivityIconCache[cacheKey]
							}

							else -> {
								null
							}
						}
					}
				} else {
					null
				}

			if (icon != null) {
				return@combine icon
			}

			val provs = if (customIcon != null) getProviders(customIcon) + providers else providers
			val transforms = getTransformations(customIcon) ?: transformations

			icon = provs.getFirstIcon(point.action, (size.value * density.density).toInt())

			if (icon != null) {
				icon = icon.transform(transforms)
				if (effectiveProperties != null && icon is StaticLauncherIcon) {
					icon = icon.copy(properties = effectiveProperties)
				}
				PointIconCache.compute(cacheKey) { icon }
			}
			return@combine icon
		}
	}

	/**
	 * One-shot resolution of a single app icon with [customIcon] and [properties] applied,
	 * bypassing the store and the override manager. Used by the icon editor to preview
	 * changes live without touching the database.
	 */
	suspend fun getAppIconOnce(
		application: Application,
		size: Int,
		customIcon: CustomIcon?,
		properties: CustomIconProperties?
	): LauncherIcon? = resolveIconOnce(Action.LaunchApp(application), size, customIcon, properties)

	/**
	 * One-shot resolution of a single point icon with [customIcon] and [properties] applied,
	 * bypassing the icon caches. Used by the icon editor to preview changes live.
	 *
	 * A point that launches an app inherits that app's overrides, so the preview matches what the
	 * point actually renders on screen. Whatever the caller passes explicitly still wins.
	 */
	suspend fun getPointIconOnce(
		point: Point,
		size: Int,
		customIcon: CustomIcon?,
		properties: CustomIconProperties?
	): LauncherIcon? {
		val (appIcon, appProperties) = appOverridesFlow(point.action).first()

		return resolveIconOnce(
			action = point.action,
			size = size,
			customIcon = customIcon ?: appIcon,
			properties = properties?.takeIf { it.isNotEmpty } ?: appProperties ?: properties
		)
	}

	private suspend fun resolveIconOnce(
		action: Action,
		size: Int,
		customIcon: CustomIcon?,
		properties: CustomIconProperties?
	): LauncherIcon? {
		val providers = iconProviders.value
		val transforms = transformations.value

		val provs = if (customIcon != null) getProviders(customIcon) + providers else providers
		val effectiveTransforms = getTransformations(customIcon) ?: transforms

		val icon = provs.getFirstIcon(action, size) ?: return null
		val transformed = icon.transform(effectiveTransforms)

		val effectiveProperties =
			(
				properties.takeIf { it?.isNotEmpty == true }
					?: customIcon?.getProperties()
			).takeIf { it?.isNotEmpty == true }

		return if (effectiveProperties != null && transformed is StaticLauncherIcon) {
			transformed.copy(properties = effectiveProperties)
		} else {
			transformed
		}
	}

	private fun getProviders(
		customIcon: CustomIcon?
	): List<IconProvider> {
		if (customIcon is UnmodifiedSystemDefaultIcon) {
			return listOf(
				SystemIconProvider(
					appRepository = appRepository,
					themedIcons = false,
					tint = customIcon.getProperties().tint?.toArgb() ?: settingsTint,
					foregroundScale = otherForegroundScale,
					backgroundScale = otherBackgroundScale
				)
			)
		}
		if (customIcon is CustomIconPackIcon) {
			return listOf(
				CustomIconPackIconProvider(
					customIcon = customIcon,
					tint = customIcon.getProperties().tint?.toArgb() ?: settingsTint,
					iconPackManager = iconPackManager,
					foregroundScale = iconPackForegroundScale,
					backgroundScale = iconPackBackgroundScale
				)
			)
		}

		if (customIcon is DefaultPlaceholderIcon) {
			return iconProviders.value.lastOrNull()?.let { listOf(it) } ?: emptyList()
		}
		if (customIcon is CustomTextIcon) {
			return listOf(
				CustomTextIconProvider(
					customIcon = customIcon,
					foregroundScale = otherForegroundScale,
					backgroundScale = otherBackgroundScale
				)
			)
		}
		return emptyList()
	}

	private fun getTransformations(customIcon: CustomIcon?): List<LauncherIconTransformation>? {
		customIcon ?: return null
		if (customIcon is AdaptifiedLegacyIcon) {
			return listOf(
				LegacyToAdaptiveTransformation(
					baseForegroundScale = customIcon.fgScale,
					foregroundScaleFactor = otherForegroundScale,
					backgroundScale = otherBackgroundScale,
					backgroundColor = customIcon.bgColor
				)
			)
		}
		if (customIcon is ForceThemedIcon) {
			return listOf(
				ForceThemedIconTransformation(otherBackgroundScale)
			)
		}
		if (customIcon is UnmodifiedSystemDefaultIcon) {
			return emptyList()
		}
		return null
	}

	fun requestIconPackListUpdate() {
		scope.launch {
			iconPackManager.updateIconPacks().also {
				if (it) {
					iconPacksRevision++
					iconPacksUpdated.tryEmit(Unit)
				}
			}
		}
	}

	fun reinstallAllIconPacks() {
		scope.launch {
			iconPackManager.updateIconPacks(forceReinstall = true)
			iconPacksRevision++
			iconPacksUpdated.tryEmit(Unit)
		}
	}

	fun getInstalledIconPacks(): Flow<List<IconPack>> = iconPackManager.getInstalledIconPacks()

	suspend fun getCustomIconSuggestions(
		action: Action,
		size: Int
	): List<CustomIconWithPreview> {
		val suggestions = mutableListOf<CustomIconWithPreview>()

		val rawIcon = iconProviders.value.getFirstIcon(action, size) ?: return emptyList()

		val defaultTransformations = transformations.first()

		val transformationOptions = mutableListOf<CustomIcon>()

		transformationOptions.add(UnmodifiedSystemDefaultIcon())

		if (rawIcon is StaticLauncherIcon && rawIcon.backgroundLayer is TransparentLayer) {
			// Legacy icons that simply fill the entire canvas
			transformationOptions.add(
				AdaptifiedLegacyIcon(
					fgScale = 1f,
					bgColor = 1
				)
			)
			// 48x48 with 5px padding used to be the default icon size for icons generated by
			// the Android Studio asset generator. Upscale these icons to remove that padding.

			transformationOptions.add(
				AdaptifiedLegacyIcon(
					fgScale = 48f / 38f,
					bgColor = 1
				)
			)

			// Android 7.1 round icons (48x48 circle with 1px padding)
			transformationOptions.add(
				AdaptifiedLegacyIcon(
					fgScale = 48f / 44f,
					bgColor = 1
				)
			)
			transformationOptions.add(
				AdaptifiedLegacyIcon(
					fgScale = 0.7f,
					bgColor = 0
				)
			)
			transformationOptions.add(
				AdaptifiedLegacyIcon(
					fgScale = 0.7f,
					bgColor = Color.White.toArgb()
				)
			)
		}

		val providerOptions = mutableListOf<CustomIcon>()

		if (action is Action.LaunchApp) {
			appRepository.fromAction(action)?.let { app ->
				val iconPackIcons = iconPackManager.getAllIconPackIcons(app.componentName)

				providerOptions.addAll(
					iconPackIcons.map {
						val ent = it.toDatabaseEntity()
						CustomIconPackIcon(
							iconPackPackage = it.iconPack,
							packType = ent.type,
							drawable = ent.drawable,
							extras = ent.extras,
							allowThemed = it.themed
						)
					}
				)
			}
		}

		transformationOptions.add(
			ForceThemedIcon()
		)

		providerOptions.add(DefaultPlaceholderIcon())

		suggestions.addAll(
			transformationOptions.map {
				val transformations = getTransformations(it) ?: defaultTransformations
				val providers = getProviders(it)

				val icon = providers.getFirstIcon(action, size) ?: rawIcon

				CustomIconWithPreview(
					preview = icon.transform(transformations),
					customIcon = it
				)
			}
		)

		suggestions.addAll(
			providerOptions.mapNotNull {
				val providers = getProviders(it)

				val icon = providers.getFirstIcon(action, size) ?: return@mapNotNull null

				CustomIconWithPreview(
					preview = icon.transform(defaultTransformations),
					customIcon = it
				)
			}
		)

		return suggestions
	}

	suspend fun getUncustomizedDefaultIcon(
		action: Action,
		size: Int
	): CustomIconWithPreview? {
		val icon =
			iconProviders.value
				.getFirstIcon(action, size)
				?.transform(transformations.value) ?: return null
		return CustomIconWithPreview(
			customIcon = null,
			preview = icon
		)
	}

	suspend fun searchCustomIcons(query: String, iconPack: IconPack?): List<CustomIconWithPreview> {
		val transformations = this.transformations.first()
		val settings = iconSettings.first()
		val tint: Color? = settings.iconsTint
		val tintArgb = tint?.toArgb()
		val foregroundScale = settings.foregroundScale
		val backgroundScale = settings.backgroundScale
		return iconPackManager.searchIconPackIcon(query, iconPack).flatMap {
			val themedIcon =
				if (it.themed) {
					iconPackManager
						.getIcon(it.iconPack, it, tintArgb, true, foregroundScale, backgroundScale)
						?.transform(transformations)
				} else {
					null
				}
			val unthemedIcon =
				iconPackManager
					.getIcon(it.iconPack, it, tintArgb, false, foregroundScale, backgroundScale)
					?.transform(transformations)

			buildList {
				val ent = it.toDatabaseEntity()
				if (unthemedIcon != null) {
					add(
						CustomIconWithPreview(
							customIcon =
								CustomIconPackIcon(
									iconPackPackage = it.iconPack,
									packType = ent.type,
									drawable = ent.drawable,
									extras = ent.extras,
									allowThemed = false,
									properties = CustomIconProperties(tint = tint)
								),
							preview = unthemedIcon
						)
					)
				}
				if (themedIcon != null) {
					add(
						CustomIconWithPreview(
							customIcon =
								CustomIconPackIcon(
									iconPackPackage = it.iconPack,
									packType = ent.type,
									drawable = ent.drawable,
									extras = ent.extras,
									allowThemed = true,
									properties = CustomIconProperties(tint = tint)
								),
							preview = themedIcon
						)
					)
				}
			}
		}
	}
}

data class CustomIconWithPreview(
	val preview: LauncherIcon,
	val customIcon: CustomIcon?
)
