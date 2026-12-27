---
title: App Display
---

# App Display

Global appearance settings that are not colors: fullscreen mode, the preview overlay shown while you drag, nesting depth and a few oddities.

<p align="center">
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/docs/assets/app-display-1.png" width="22%" alt="app-display-1"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/docs/assets/app-display-2.png" width="22%" alt="app-display-2"/>
    <img src="https://raw.githubusercontent.com/Elnix90/Dragon-Launcher/main/docs/assets/app-display-3.png" width="22%" alt="app-display-3"/>
</p>

## Common settings

- **Fullscreen app** (off by default): hides the top bar and the navigation/gesture button.
- **Fullscreen only in main and drawer** (off by default): keeps the settings screens in normal mode while the main screen and the drawer use fullscreen.
- **Charging animation**: opens [Charging Animation](Charging-Animation.html).

## App preview overlay

- **Show App launch preview**: temporarily displays the action preview overlay so you can judge the settings below. It is not saved.
- **Point preview mode**:
  - *New* (default) draws the point as it appears in the nests.
  - *Legacy* draws a resized version of the action; less accurate.
- **Show App Label** (on by default) and **Show App icon** (on by default): what is displayed at the top of the screen when an action is selected.
- **App label/icon overlay top padding** (50 dp by default).
- **App Icon overlay size** (22 dp by default).
- **App Icon overlay scale** (1x by default): New preview mode only.
- **Top bar depth** (2 by default): how deep live nests are drawn in the top bar. New preview mode only.

## Dragging display

- **Show current selected point** (on): highlight the point under your finger while dragging.
- **Show all actions in current shape** (on): show every point that belongs to the selected intersection shape.
- **Show all actions in current nest** (off): show every point of the current nest while dragging; requires the previous option.
- **Show app icon in start drag position** (off): draw the selected action where the drag started.
- **Show Shape** (on): draw the selected shape.
- **Show all Shapes** (off): draw every shape of the nest. It forces *Show Shape* on.
- **Multiply or subtract opacity in live nests** (on): either multiply opacity for a clean look or subtract it to hide deeper nests faster.

## Depth

- **Depth** (2): how many sub-nests are drawn at most.
- **Live nests depth** (5): how many live sub-nests can be drawn at once.

## Weird

- **Show only question mark icons** (off): replaces every action icon with a question mark. You have been warned.

## Reset

The reset button restores every UI-related setting, including some that are not shown on this page.

## Related pages

- [Appearance and Theming](Appearance-and-Theming.html)
- [Main Screen Layers](Main-Screen-Layers.html)
