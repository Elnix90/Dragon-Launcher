---
title: Getting Started
---

# Getting Started

This section covers everything you need to install and set up Dragon Launcher for the first time.

<p align="center">
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/getting-started-welcome.png" width="22%" alt="getting-started-welcome"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/getting-started-default-launcher.png" width="22%" alt="getting-started-default-launcher"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/getting-started-welcome-2.png" width="22%" alt="getting-started-welcome-2"/>
</p>

Dragon Launcher is a gesture-based Android launcher. Instead of a grid of app icons, you drag toward points on the home screen and the launcher resolves the app you want from the direction and distance of your swipe. This page walks you through installing it, passing the first-run wizard, making it your default launcher, and understanding the first screen.

## Quick start

1. Install Dragon Launcher from one of the sources below.
2. Open the app. The welcome wizard runs once. Swipe up through the three pages (intro, tutorial grid, permissions and settings).
3. On the last page, pull down slowly to finish the wizard. This exits to the home screen.
4. Tap the "Default Launcher" row and pick Dragon Launcher from the system picker.
5. Press the home button. Dragon Launcher is now your launcher.

## Install sources

Dragon Launcher ships as a single APK. Pick whichever source you prefer:

- **F-Droid**: <https://f-droid.org/en/packages/org.elnix.dragonlauncher/>
- **IzzyOnDroid**: <https://apt.izzysoft.de/fdroid/index/apk/org.elnix.dragonlauncher>
- **GitHub releases**: <https://github.com/Elnix90/Dragon-Launcher/releases/latest>
- **OpenAPK**: <https://www.openapk.net/dragon-launcher/org.elnix.dragonlauncher/>
- **PlayStore**: <https://play.google.com/store/apps/details?id=org.elnix.dragonlauncher>

All 5 serve the same app. F-Droid and IzzyOnDroid sign with their own certificate, GitHub and OpenAPK serve the release build. Play store signs with its own certificate.

## Setting Dragon Launcher as your default launcher

Android routes the home button to whichever app holds the home role. Dragon Launcher needs that role to act as your launcher.

1. Open the app and go to the last welcome page, or open the settings and tap "Permissions".
2. Tap the "Default Launcher" row. A system picker opens listing every launcher installed on the device.
3. Tap "Dragon Launcher".
4. If the app is a debug or self-signed build, Android shows a "Signature does not match" dialog. Tap "Use anyways", then confirm with "OK". This is expected on debug builds and is not a security problem.
5. Press the home button. Dragon Launcher now opens.

## The Play Protect warning

Because Play Protect is shit, it might flag Dragon Launcher and warn that the app is blocked. This is a false positive caused by the app not being on Play, not by anything wrong with the build.

To install anyway:

1. When Play Protect blocks the install, open the notification or the prompt and choose to install anyway.
2. On some devices you must disable Play Protect scanning in the Play Store settings.

## The gesture-based home screen

The home screen is not a grid. It is a set of points arranged around the center of the screen. Each point maps to an app or an action.

- Drag from the center toward a point to launch the app or trigger the action bound to it.
- Swipe up from the bottom to open the app drawer.
- Long-press on the home screen to open the settings.

The first run asks how many apps to import. You can let it import your most-used apps automatically, or start fresh and add points yourself.

## Advanced

- **Welcome wizard pages.** Three pages: an intro with the version and a "Fast, Powerful gestures, Infinite customization" tagline, a tutorial grid explaining long-click, swipe, hold settings, angle line, and sharing your config, and a permissions and settings page with Default Launcher, Accessibility Service, Usage Access, and backup options.
- **Import on first run.** The "Let's begin" dialog offers "Auto import apps" (picks your most-used apps, needs Usage Statistics Access) or "Start fresh" (empty home screen, you add points manually).
- **Point settings.** After the wizard, the point settings sheet opens so you can configure what each point does. Press back to dismiss it and land on the home screen.
- **Debug builds.** Debug builds use the `org.elnix.dragonlauncher.debug` package id. When GitHub releases them in the betas builds, they are signed, but if you build the app yourself, they won't be signed and they will have a debug signature.

## Related pages

- [Gestures and Fast Access](Gestures-and-Fast-Access.html): how points, nests, and gestures work.
- [Accessibility and Permissions](Accessibility-and-Permissions.html): why a launcher needs each permission.
- [FAQ and Troubleshooting](FAQ-and-Troubleshooting.html): Play Protect, default launcher, and other common issues.
