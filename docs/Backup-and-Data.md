---
title: Backup and Data
---

# Backup and Data

Dragon Launcher stores its data locally. This page explains how to export it, restore it, and how automatic backups work.

## Export and import

- **Export settings**: opens a dialog where you choose which settings stores to include, then writes a JSON file to the location you pick.
- **Import settings**: reads such a file and applies it. Importing replaces the matching stores.

Backups are plain JSON, so you can keep them in any folder or sync them with your own tools.

## Automatic backups

- **Automatic backups**: when a setting changes, a new backup is created.
- **Backup location**: pick the JSON file used by automatic backups; the current path is shown below the row.
- **Open backup file**: opens the automatic backup file with a JSON viewer.
- **Backup now**: writes a backup immediately.
- **Stores to back up**: the list of stores included in automatic backups, with a checkbox per store.

## Where data lives

All app settings and points are stored in the app's private storage, as JSON managed by the settings stores. Uninstalling the app deletes them, so keep an exported backup.

Dragon Launcher has no internet access, no cloud sync can be made.
If you lose your data, it's a skill issue.

## Restoring after a reset

*Reset all settings* on the [Settings](Settings.html) page erases everything. Import a backup right after starting the app again to recover your setup.

## Related pages

- [Settings JSON](Settings-JSON.html)
- [Themes](Themes.html)
- [FAQ and Troubleshooting](FAQ-and-Troubleshooting.html)
