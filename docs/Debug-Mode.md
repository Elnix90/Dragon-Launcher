---
title: Debug Mode
---

# Debug Mode

Dragon Launcher has a hidden debug mode with developer tools, diagnostics overlays and system overrides.

## Enabling debug mode

1. Open Settings and scroll to the About section.
2. Tap the version label eight times.
3. A *Debug* entry appears in the Advanced group, and debug-only pages such as [Logs](Logs.html) and [Settings JSON](Settings-JSON.html) become reachable.

To leave debug mode, turn off **Activate Debug Mode** at the top of this page; it returns you to the settings screen.

## Main switches

- **Activate Debug Mode**
- **Force app language selector**: always show the in-app language picker.
- **Show FPS**
- **Show Special actions**: reveal experimental actions in action pickers.
- **Show Google lockdown warning** and a button to show that warning again.
- **Hide beta version warning**, **Show set default launcher banner**, **Show reselect backup banner**.
- **Do not remind me again about the pin lock warning**

## Debug overlays

- **Main screen debug infos**
- **Nest debug info** and **Nest debug overlay**
- **Settings debug info**
- **Widgets debug info**
- **Workspaces debug info**

## Package search

Search a package name to see its version, enabled state and data directory. Useful to check whether a package is installed for the current user.

## Accessibility

- **Use accessibility instead of context to expand the action panel**
- **Auto raise Dragon on system launcher**: requires the accessibility service.

Both are workarounds for devices where the context-based path does not work. See [Accessibility and Permissions](Accessibility-and-Permissions.html).

## System

- **System launcher package name**: read, set or reset the detected system launcher. Some devices report an unexpected package; overriding it fixes detection.
- **Overlay permission**: request the *Display over other apps* permission directly.
- **Store reset**: an expandable section with a reset action per settings store.

## Related pages

- [Logs](Logs.html)
- [Settings JSON](Settings-JSON.html)
- [How to Enable Debug Mode in Dragon Launcher](Access-Debug-mode.html)
