---
title: Gestures and Fast Access
---

# Gestures and Fast Access

The core of Dragon Launcher: launch apps by dragging toward points placed on the home screen.

<p align="center">
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/gestures-shocase-1.png" width="22%" alt="gestures-showcase-1"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/gestures-shocase-2.png" width="22%" alt="gestures-showcase-2"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/gestures-shocase-3.png" width="22%" alt="gestures-showcase-3"/>
</p>

Instead of tapping an icon, anywhere in home screen and drag toward a point. The launcher resolves
which point you are aiming at from the direction and distance of your drag, then launches the app or
fires the action bound to that point. Points are grouped into nests, and nests can nest inside each
other, so a small number of gestures can reach a large catalog of apps.

## Understanding points and nests

A **point** is an interactive unit placed at an offset from the center of a nest. It carries an
icon, a shape, and an action. When you drag from the center and your finger passes over a point's
hit area, the launcher resolves the closest point and launches its action when you release.

A **nest** is a radial group of points arranged around a center. The **Main Nest** (id 0) is the
nest that owns the home screen. Every other nest is a **sub-nest**, reached by assigning an "open
nest" action to a point, or by entering a nest from inside another nest.

- Points live at offsets (vectors) from the nest center.
- A point can launch an app, open a sub-nest, or fire a system action.
- Nests can be entered or opened using the **live nests** feature, which allow to perform deep
  actions without lifting the finger.

## Creating and moving points

Points are created in the Settings screen, on the Points tab.

1. Long-press the home screen to open the gesture overlay.
2. Tap a point to open its settings sheet.
3. Tap the gear button in the title bar to open the full Settings screen.
4. On the Points tab, create a new point, pick its shape, drag it to an offset, and assign an
   action.

To move an existing point, open the settings and drag it wherever you want.

## Main Nest and sub-nests

The Main Nest is the nest shown on the home screen. Sub-nests are reached from it.

- Assign an "Open nest" action to a point and the point opens that sub-nest when triggered.
- From inside a sub-nest, a point can go back to the parent nest ("Go parent nest" action) or open a
  deeper nest.
- Sub-nests let you group related apps. A "Utilities" nest might hold Settings, Calculator, and a
  file manager as points. Think of them as folders.

The Main Nest always has id 0. Sub-nests get their own ids and can be shared between homes and
workspaces.

The real power of dragon is that everything is shared and fully customizable. You can open a
specific nest from a ton of different positions; and after some tweaking, you will achieve anything
you like in terms of personalization.

## Assigning actions to points

Each point carries one action. The action types are:

- **Launch app**: open an installed app.
- **Launch shortcut**: open an app shortcut (a specific in-app destination).
- **Launch activity**: launch a raw Android activity.
- **Open URL**: open a web address in the default browser.
- **Open file**: open a file or document.
- **Open app drawer**: jump to the app drawer.
- **Open Dragon Launcher settings**: open the Dragon Launcher settings.
- **Open nest**: open a sub-nest.
- **Open widget**: open a home-screen widget.
- **Toggle Wi-Fi / Bluetooth / Mobile data**: flip a connectivity toggle. (needs adb permission)
- **Run ADB command**: run a shell command (debug builds). (needs adb permission)
- **Lock**: lock the screen. (needs accessibility permission)
- **Reload apps**: rescan the installed app list.
- **Open recent apps**: open the system recent-apps view. (needs accessibility permission)
- **Notification shade / Control panel**: pull down the notification shade or quick settings.
- **Go parent nest**: return to the parent nest.
- **Kill launcher**: restart the launcher process.
- **None**: no action (a decorative or placeholder point).

## Live Nest

The Live Nest is a hold-to-preview overlay. When you long-press a point instead of releasing on it,
the launcher opens the nest in place.

- A plain hold shows the target nest preview.
- A multi-stage hold (cycle actions) lets you step through several actions bound to the same point
  without committing each one.
- Live Nest can be enabled per point when creating or editing it.
- Not only nest-opening points can be live; any point can be configured to be a live nest and open
  any sub-nest.

## Hold-to-activate

Hold-to-activate is the long-press gesture on the home screen. It opens the gesture overlay and,
depending on configuration, the settings menu.

- Pretty much self-explanatory.
- You can configure the hold duration.

## The angle line and gesture visuals

During a drag, the launcher can draw an **angle line** from the center toward your finger, showing
which point you are aiming at.

- The line is constituted of 4 objects
	- start
	- angle
	- line
	- end
- The line can snap to the closest point's action (line preview snap to action).
- Opacity of the line and the live nest can be multiplied or subtracted when they overlap.
- All of these are visual guides; they do not change which point resolves.
- 100% customizable

<p align="center">
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/line-1.png" width="22%" alt="gestures-gesture-overlay"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/line-2.png" width="22%" alt="gestures-point-settings"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/line-3.png" width="22%" alt="gestures-settings-screen"/>
</p>

## Advanced

- **Cancel zone.** Each nest has a cancel zone (default 50dp) around its center. Dragging inside the
  cancel zone cancels the gesture instead of launching a point.
- **Sharing a config.** A nest and its points can be shared as a config file, so another user can
  import the same layout.
- **Workspaces.** A workspace can point at a different nest, so the same gesture screen can present
  a different set of points.

## Related pages

- [Getting Started](Getting-Started.html): install and first-run setup.
- [App Drawer](App-Drawer.html): the app drawer and how it relates to points.
- [Widgets](Widgets.html): home-screen widgets as points.
- [Workspaces](Workspaces.html): swapping nests per workspace.
