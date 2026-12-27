package org.elnix.dragonlauncher.base

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Constants {
	object PackageNameLists {
		val systemLaunchers: List<String> =
			listOf(
				// Xiaomi/RedMagic/HyperOS/MIUI
				"com.miui.home",
				"com.miui.home.launcher",
				"com.zui.launcher",
				"com.redmagic.launcher",
				// Samsung OneUI
				"com.sec.android.app.launcher",
				"com.samsung.android.app.launcher",
				// ZTE/Nubia
				"com.zte.mifavor.launcher",
				"com.android.nubialauncher",
				// OnePlus OxygenOS/ColorOS
				"com.oneplus.launcher",
				"com.oplus.launcher",
				// OPPO/Realme
				"com.oppo.launcher",
				"com.coloros.safecenter.launcher",
				// Huawei EMUI/HarmonyOS
				"com.huawei.android.launcher",
				"com.huawei.android.home",
				// Google Pixel/Stock Android
				"com.google.android.apps.nexuslauncher",
				"com.android.launcher3",
				// Sony
				"com.sonymobile.home",
				// LG
				"com.lge.launcher2",
				"com.lge.launcher3",
				// HTC
				"com.htc.launcher",
				// Motorola
				"com.motorola.blur.launcher",
				// Vivo FuntouchOS
				"com.iuni.launcher",
				// Nothing OS
				"com.nothing.launcher",
				// Fairphone
				"ch.fairphone.launcher"
			)

		/**
		 * Known social media package names for auto-detection
		 */
		val knownSocialMediaApps: Set<String> =
			setOf(
				// Meta
				"com.instagram.android",
				"com.facebook.katana",
				"com.facebook.orca", // Messenger
				"com.whatsapp",
				"com.facebook.lite",
				// ByteDance
				"com.zhiliaoapp.musically", // TikTok
				"com.ss.android.ugc.trill", // TikTok (alternate)
				// Snap
				"com.snapchat.android",
				// Twitter/X
				"com.twitter.android",
				"com.twitter.android.lite",
				// Reddit
				"com.reddit.frontpage",
				// Pinterest
				"com.pinterest",
				// LinkedIn
				"com.linkedin.android",
				// Telegram
				"org.telegram.messenger",
				"org.telegram.messenger.web",
				// Discord
				"com.discord",
				"com.aliucord",
				// BeReal
				"com.bereal.ft",
				// Threads
				"com.instagram.barcelona",
				// YouTube (can be considered social)
				"com.google.android.youtube",
				// Twitch
				"tv.twitch.android.app",
				// Tumblr
				"com.tumblr",
				// WeChat
				"com.tencent.mm"
			)

		val knownClockPackages: List<String> =
			listOf(
				"com.google.android.deskclock",
				"com.android.deskclock",
				"com.samsung.android.clockpackage",
				"com.htc.android.worldclock"
			)
	}

	object Signatures {
		const val DRAGON_LAUNCHER_SIGNATURE_HASH: String = "63068d94e01eeae50efcb2a0c43dfa8ac503a421cdeaf353d45b69ab933c0a06"
		const val PLAYSTORE_SIGNATURE_HASH: String = "ffd055ae0b7c648528bfc15e938da8bbf0cc2a18fb01d8ece9bd1c968e497e79"
	}

	object PackageNames {
		const val SHIZUKU_PACKAGE_NAME: String = "moe.shizuku.privileged.api"
	}

	object Paths {
		const val THEMES_DIR: String = "themes"
		val imageExts: List<String> = listOf("png", "jpg", "jpeg", "webp")
	}

	object URLs {
		const val ELNIX90_GITHUB_PROFILE_LINK: String = "https://github.com/Elnix90"
		const val ELNIX90_BUY_ME_A_COFFEE: String = "https://buymeacoffee.com/elnix90"
		const val GITHUB_REPO_LINK: String = "https://github.com/Elnix90/Dragon-Launcher"
		const val GITLAB_REPO_LINK: String = "https://gitlab.com/Elnix91/Dragon-Launcher"
		const val CODEBERG_REPO_LINK: String = "https://codeberg.org/Elnix90/Dragon-Launcher"
		const val GITHUB_REPO_RELEASES_LINK: String = "$GITHUB_REPO_LINK/releases/latest"
		const val GITHUB_REPO_ISSUES_LINK: String = "$GITHUB_REPO_LINK/issues/new"
		const val DISCORD_INVITE_LINK: String = "https://discord.gg/6UyuP8EBWS"
		const val REDDIT_LINK: String = "https://www.reddit.com/r/dragonlauncher/"
		const val MAILTO_LINK: String = "mailto:elnix91@proton.me"
		const val TELEGRAM_LINK: String = "https://t.me/elnix90"
		const val DRAGON_WEBSITE: String = "https://dragonlauncher.lthb.fr/"
		const val DOCUMENTATION_LINK: String = "https://elnix90.github.io/Dragon-Launcher/"
		const val URL_SHIZUKU_SITE: String = "https://shizuku.rikka.app"
		const val WEBLATE_LINK: String = "https://hosted.weblate.org/engage/dragon-launcher/"
	}

	/**
	 * Documentation page of every settings tab, opened from the help dialog.
	 * One constant per [org.elnix.dragonlauncher.base.navigation.NavigationRoute] settings screen.
	 */
	object SettingsDocs {
		private const val BASE = URLs.DOCUMENTATION_LINK

		const val SETTINGS: String = "${BASE}Settings.html"
		const val APPEARANCE: String = "${BASE}Appearance-and-Theming.html"
		const val APP_DISPLAY: String = "${BASE}App-Display.html"
		const val CHARGING_ANIMATION: String = "${BASE}Charging-Animation.html"
		const val COLORS: String = "${BASE}Colors.html"
		const val WALLPAPER: String = "${BASE}Wallpaper.html"
		const val WIDGETS: String = "${BASE}Widgets.html"
		const val ICONS: String = "${BASE}Icons.html"
		const val STATUS_BAR: String = "${BASE}Status-Bar.html"
		const val FONTS: String = "${BASE}Fonts.html"
		const val THEMES: String = "${BASE}Themes.html"
		const val ANGLE_LINE: String = "${BASE}Angle-Line.html"
		const val HOLD_TO_ACTIVATE: String = "${BASE}Hold-to-Activate.html"
		const val MAIN_SCREEN_LAYERS: String = "${BASE}Main-Screen-Layers.html"
		const val BEHAVIOR: String = "${BASE}Behavior.html"
		const val GLOBAL_DRAGGING_MODE: String = "${BASE}Global-Dragging-Mode.html"
		const val DRAWER: String = "${BASE}App-Drawer.html"
		const val DRAWER_APPEARANCE: String = "${BASE}Drawer-Appearance.html"
		const val DRAWER_BEHAVIOR: String = "${BASE}Drawer-Behavior.html"
		const val DRAWER_ACTIONS: String = "${BASE}Drawer-Actions.html"
		const val WORKSPACES: String = "${BASE}Workspaces.html"
		const val WORKSPACE_DETAIL: String = "${BASE}Workspace-Detail.html"
		const val BACKUP: String = "${BASE}Backup-and-Data.html"
		const val WELLBEING: String = "${BASE}Wellbeing.html"
		const val CHANGELOGS: String = "${BASE}Changelogs.html"
		const val DEBUG: String = "${BASE}Debug-Mode.html"
		const val LOGS: String = "${BASE}Logs.html"
		const val SETTINGS_JSON: String = "${BASE}Settings-JSON.html"
		const val PERMISSIONS: String = "${BASE}Accessibility-and-Permissions.html"
		const val POINTS_SETTINGS: String = "${BASE}Points-Settings.html"
		const val NEST_EDITOR: String = "${BASE}Nest-Editor.html"
	}

	object Settings {
		const val TOUCH_THRESHOLD_PX: Float = 100f
		const val COLLIDING_SHAPE_THRESHOLD_PX: Float = 50f
		const val HOVER_POINT_DURATION: Long = 500L
		val HOVER_GRADIENT_RADIUS: Dp = 75.dp

		/**
		 * Max items allowed in the settings drop down menu, for UX reasons, otherwise it would be a scrolling thing, and I don't like it that much.
		 *
		 *
		 * TODO This SHOULD be removed one day, maybe next time I read this, and implement a scrolling menu with maximum size.
		 *
		 * For now, I'll only increase it a bit. from 5 to
		 */
		const val MAX_ITEMS_ALLOWED: Int = 8

		const val DOUBLE_CLICK_ACTION_DELAY: Int = 500
	}

	object Drawer {
		const val DRAWER_DRAG_DOWN_THRESHOLD: Int = 50
		const val DRAWER_MAX_DRAG_DOWN: Int = 70
	}
}
