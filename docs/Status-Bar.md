---
title: Status Bar
---

# Status Bar

Dragon Launcher can draw its own status bar inside the launcher. This page controls whether it is shown and what it contains.

## Show Status bar

The switch enables the *Status bar* [main screen layer](Main-Screen-Layers.html). When it is off, nothing is displayed.

> The custom status bar is only visible while the app is in fullscreen. If *Fullscreen app* is disabled in [App Display](App-Display.html), a warning explains this.

## Elements

The element editor lets you add, duplicate, reorder and remove these widgets:

- **Time**: a `HH:mm:ss` clock with an optional tap action that opens the alarm clock, plus font size, bold and color.
- **Date**: a `MMM dd` date with the same options.
- **Battery**: icon and percentage, font size and color.
- **Notifications**: maximum number of notification icons (8 by default) and their icon size (18 dp by default).
- **Connectivity**: airplane mode, Wi-Fi, Bluetooth, VPN, mobile data, hotspot and USB, with an update frequency (5 s by default) and icon size.
- **Bandwidth**: download and upload speed, optionally merged into one value, with font size and color.
- **Next alarm**
- **Spacer**: width and mode (*Width*, *Fill* or *Cutout*).

## Colors and padding

- **Status Bar Background** (transparent by default)
- **Status Bar Text Color** (white by default)
- **Left / Right / Top / Bottom Padding** (5 / 5 / 2 / 2 by default)

## Reset

The reset button clears both the color/padding settings and the saved element list, then turns the status bar layer off.

## Related pages

- [Main Screen Layers](Main-Screen-Layers.html)
- [App Display](App-Display.html)
