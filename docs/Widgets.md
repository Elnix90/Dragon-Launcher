---
title: Widgets
---

# Widgets

Add Android widgets and floating apps to the main screen and to nests.
I don't like widgets, but some people do. If you are one of those people first of all, fuck off, then, read the rest of this page to learn how to use them.
If you have an issue with the widgets, skill issue.

## Opening the editor

Open it from the main screen (long-press a widget) or from Settings, Widgets. The editor shows the widgets of the current nest.

Per-nest widgets require the widget layer: enable *Widgets* in [Main Screen Layers](Main-Screen-Layers.html).

## Adding

The add button opens the action picker with widgets enabled:

- Pick **Open widget** to choose an Android widget from the system widget picker.
- Pick any other action to create a *floating app* widget: a live, floating instance of that action.

Hosting Android widgets needs the `BIND_APPWIDGET` permission, which Android grants automatically when the launcher asks for widget binding.

## Moving, resizing and rotating

- Drag a widget to move it.
- Use the corner handles to resize it. The minimum size is 1.5 cells.
- Use the rotate handle to rotate it.
- A long press enters precision mode, which turns snapping off for fine adjustments.

## Snapping toolbar

The toolbar toggles snapping:

- **Snap move**: position snaps to the grid.
- **Snap resize**: span snaps to whole cells.
- **Snap rotation**: angle snaps to 15 degree steps.

The grid is drawn while a snapping option is active.

## Widget options

Open a widget's options to:

- **Ghosted**: the widget becomes non-interactive and lets touches pass through.
- **Foreground**: draw it above other launcher content.
- **Shape**: change its icon shape.
- **Remove** the widget from the nest.

## Related pages

- [Main Screen Layers](Main-Screen-Layers.html)
- [App Display](App-Display.html)
- [Gestures and Fast Access](Gestures-and-Fast-Access.html)
