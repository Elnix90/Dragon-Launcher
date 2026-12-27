---
title: Behavior
---

# Behavior

How the launcher reacts to buttons, gestures, drags and security events.

## Action settings

- **Back Action**: what the back button or gesture does.
- **Double Click Action**: launched when you double-tap the main screen.
- **Home Action**: what the home gesture or button does.

All three are action pickers, so they can open an app, a nest, the drawer, a URL and so on.

## Nests settings

- **Global Dragging Mode**: *Normal* (start dragging where you touch) or *Fixed* (a fixed nest position). The option picker shows each mode's description.
- **Configure dragging mode**: only enabled for *Fixed*; opens [Global Dragging Mode](Global-Dragging-Mode.html).

## Common settings

- **Keep Screen On** (off)
- **Lock orientation** (off): locks the launcher to portrait.
- **Disable Haptic feedback globally** (off)
- **Prompt for shortcuts when adding an app** (off): choose between the app and its shortcuts, or add the app directly.
- **Open root nest each time** (on)
- **Create live nest by default** (on): automatically creates a live nest when you add an *Open circle nest* point.
- **Off-screen timeout (s)** (10): delay before returning home from another screen. `-1` disables it.
- **Enable usage stats** (on): turning it off stops collecting usage stats and deletes the saved ones without confirmation.

## Padding

The safe zone around the drag area:

- **Left Padding** (60)
- **Right Padding** (60)
- **Top Padding** (80)
- **Bottom Padding** (100)

The **Show padding box** switch draws the safe area on screen while you adjust it.

## Security

- **Lock method**: None, PIN, Device unlock or Pattern. See [Security](Security.html).
- **Secret unlock button** (off): adds an invisible tap zone that unlocks the launcher if you forget the lock. Only available when a lock method is set.
- **Super Warning mode** (off, needs a lock method): the expandable section adds *Vibrate on error*, *Alarm Sound*, *Metal pipes sound* and *Super Warning mode + sound* for wrong PIN entries.

The pattern lock adds **Pattern Size** and **Pattern Sensitivity** in the same security group when Pattern is selected.

## Related pages

- [Security](Security.html)
- [Global Dragging Mode](Global-Dragging-Mode.html)
- [Gestures and Fast Access](Gestures-and-Fast-Access.html)
