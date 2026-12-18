---
title: Accessibility and Permissions
---

# Accessibility and Permissions

Understanding the special permissions Dragon Launcher may ask for and how to grant them.

<p align="center">
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/permissions-screen.png" width="22%" alt="permissions-screen"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/assets/wikis/accessibility-disclosure.png" width="22%" alt="settings-screen"/>
</p>

A launcher is not an ordinary app. It has to observe the apps you open, draw over other apps, read
notifications, and own the home role. Dragon Launcher asks for a few special permissions, and this
page explains what each one does, why it is needed, and how to grant it.

## Why a launcher needs permissions

Most apps run in a box. A launcher sits outside that box. It must see what you do across apps, draw
its overlay on top of whatever is on screen, and react to the home button. Android gates those
abilities behind special permissions that you grant from the system settings, not from a runtime
dialog.

Dragon Launcher groups the permissions it cares about into seven categories. The first-run wizard
asks for three of them (Default Launcher, Accessibility, Usage Access); the rest are optional and
depend on which features you use.

## The permission groups

### Notifications

Lets Dragon Launcher send you notifications. Used for things like backup reminders and the wellbeing
features that notify you.

### Notification Access

Allows Dragon Launcher to read your notifications, so they can be displayed in the status bar
alongside your apps. This is what powers the notification icons in the status bar.

Grant it from Settings, Apps, Notification access, or from the permission row in the Permissions
tab.

### Accessibility Service

Allows Dragon Launcher to open the notification shade, the quick settings panel, and your recent
apps. The accessibility service is what lets a point gesture pull down the notification shade or
switch apps without a dedicated system action.

Grant it from Settings, Accessibility, and then pick Dragon Launcher from the installed services
list.

A disclosure dialog explains what the service does before you accept it. Read it the first time.

### App Shortcuts

Allows Dragon Launcher to read the shortcuts published by your apps, so they appear in the app
drawer and in search results. Without this, only the top-level app icons show.

### Default Launcher (Manage profiles)

Lets Dragon Launcher manage your work and private profiles, so you can pause, lock, and switch
between them. This is also the row that opens the system picker to make Dragon Launcher your default
home app.

Grant it by tapping the Default Launcher row in the Permissions tab and picking Dragon Launcher from
the system launcher picker.

### Usage Access

Allows Dragon Launcher to read app usage data, so screen time, app timers, and digital wellbeing
features can work. This is also what the first-run "Auto import apps" uses to pick your most-used
apps.

Grant it from Settings, Apps, Usage access, or the special-access screen.

### Display over other apps

Allows Dragon Launcher to display an overlay on top of other apps, for the wellbeing features. This
is the `SYSTEM_ALERT_WINDOW` permission.

Grant it from Settings, Apps, Display over other apps, or the overlay row in the Permissions tab.

## The welcome permissions

The first-run wizard asks for three permissions up front, because they are the ones a launcher needs
immediately:

- **Default Launcher**: to own the home role.
- **Accessibility Service**: to draw the gesture overlay and pull down system panels.
- **Usage Access**: to auto-import your most-used apps on first run.

The other four (Notifications, Notification Access, App Shortcuts, Display over other apps) are
optional and unlock as you enable the matching features.

## How to grant them

1. Open Dragon Launcher and long-press the home screen to open the gesture overlay.
2. Tap a point, then tap the gear button to open the Settings screen.
3. Tap the Permissions row to open the Permissions tab.
4. Each permission is a row with a switch and a description. Tap the row to open the matching system
   screen, or use the in-app request where available.

Some permissions open a system settings screen (Usage Access, Notification Access, Display over
other apps). Others open the system picker (Default Launcher) or the accessibility services list
(Accessibility Service).

## Full permission list from the manifest

These are the permissions Dragon Launcher declares in its manifest:

- `POST_NOTIFICATIONS`: send notifications.
- `QUERY_ALL_PACKAGES`: list installed apps for the drawer and points.
- `EXPAND_STATUS_BAR`: pull down the notification shade.
- `REQUEST_DELETE_PACKAGES`: uninstall or disable apps from the drawer.
- `SET_WALLPAPER`: set the home wallpaper.
- `SCHEDULE_EXACT_ALARM` and `SET_ALARM`: schedule alarms for timers and wellbeing.
- `RECEIVE_BOOT_COMPLETED`: restore the launcher after a reboot.
- `BIND_APPWIDGET`: host home-screen widgets.
- `INTERACT_ACROSS_USERS` and `INTERACT_ACROSS_USERS_FULL`: manage work and private profiles.
- `ACCESS_HIDDEN_PROFILES`: read hidden profiles.
- `VIBRATE`: haptic feedback.
- `PACKAGE_USAGE_STATS`: read usage stats (Usage Access).
- `SYSTEM_ALERT_WINDOW`: display over other apps (the overlay).

## Advanced

- **Why Accessibility and not a system action.** Pulling down the notification shade or opening
  recent apps needs either a system action bound to a point or the accessibility service. The
  service covers both with one grant.
- **Work profiles.** `INTERACT_ACROSS_USERS` lets Dragon Launcher pause, lock, and switch between a
  work profile and a private profile. This is the "manage profiles" part of the Default Launcher
  permission.
- **Debug builds.** Debug builds are signed with a debug certificate, so the default launcher picker
  shows a signature mismatch. Tap "Use anyways".

## Related pages

- [Getting Started](Getting-Started.html): the first-run wizard and default launcher setup.
- [Gestures and Fast Access](Gestures-and-Fast-Access.html): what the points do and why the
  accessibility service is needed.
- [Wellbeing](Wellbeing.html): the features that use Usage Access and Display over other apps.
- [FAQ and Troubleshooting](FAQ-and-Troubleshooting.html): Play Protect and permission issues.
