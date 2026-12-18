# Night plan

Single source of truth for the overnight docs run. One page per iteration. Update the status column before and after every page. On resume after a compaction: read this file and NIGHT_REPORT.md first, then continue.

Status values: `todo`, `doing`, `done`, `blocked`.

Reference page: `docs/Enable-live-nest-for-a-point.md` (finished; read once for structure, never again).

Conventions per page (from the mission): keep front matter, fill summary, Quick start (numbered, no theory), then Advanced, 60 to 120 lines, no em dashes anywhere, one page body in context max, commit as `docs: <page-slug> (illustrated tutorial)` after every completed page.

## Ordered pages (14 real stubs; privacy-policy and Access-Debug-mode excluded)

| # | Page (docs/) | Status | Screenshots | Capture method |
|---|---|---|---|---|
| 1 | Getting-Started.md | done | install-source-1, install-source-2, default-launcher, gesture-home | emulator |
| 2 | Gestures-and-Fast-Access.md | done | point-create, point-edit, nest-main, nest-sub, live-nest, angle-line | emulator |
| 3 | App-Drawer.md | todo | drawer-open, drawer-search, drawer-grid, recent-row | emulator |
| 4 | Appearance-and-Theming.md | todo | color-editor, wallpaper, icon-pack, per-app-icon | emulator |
| 5 | Workspaces.md | todo | workspace-list, workspace-create, workspace-switch | emulator |
| 6 | Widgets.md | todo | widget-add, widget-resize, floating-app | emulator |
| 7 | Wellbeing.md | todo | pause-screen, time-awareness, usage-reminder | emulator |
| 8 | Backup-and-Data.md | todo | backup-export, backup-restore, store-select | emulator |
| 9 | Security.md | todo | pin-lock, pattern-lock, biometric | emulator |
| 10 | Accessibility-and-Permissions.md | done | permission-list, accessibility-service | emulator |
| 11 | Advanced.md | todo | private-space, work-profile, shizuku | emulator |
| 12 | FAQ-and-Troubleshooting.md | todo | play-protect, default-launcher-faq, gestures-broken | emulator |
| 13 | Debug-Mode.md | todo | debug-overlay, fps-counter, log-viewer | preview render or emulator |
| 14 | index.md (Home) | todo | none (link-only page) | none |

Notes:

- `Debug-Mode.md` links to `Access-Debug-mode.html`; that page stays out of nav, its placement is not touched.
- `index.md` is the home page; it gets links fixed up and one screenshot pass at most, it is last.
- Placeholder rule: every image slot exists in the page even when capture fails; commented-out img plus `<!-- SCREENSHOT TODO: ... -->`. Failed capture = retry once, then placeholder + log.
- Verification (four checks, logged): exists, non-trivial size, dimensions 1080x2400 (emulator) or 1080x2340 (preview), filename matches page reference.
- Emulator: `android emulator start medium_phone --headless` once at run start, keep alive, restart only if captures fail. AVD `medium_phone` already provisioned, 2.9GB.
- Preview fixtures (`@Preview` composables) are docs infrastructure, allowed, committed with their page.

## End of run

1. Final status per page above.
2. Final NIGHT_REPORT.md summary: pages done, blocked + why, screenshots captured vs placeholders, fixtures added, build issues.
3. Commit `docs: night run summary`.
4. Stop the emulator, keep the AVD.
5. Closing message: done count, blocked count, the one page that most needs human review.

## Build check (pre-run)

Local Jekyll build verified in a scratch copy: `brew install ruby` (4.0.10) + `gem install jekyll bigdecimal` + `jekyll build` produced all 17 pages with sidebar nav intact. GitHub Pages builds `docs/` itself (no build step, no workflow). Repo keeps its shape; the Gemfile/bundle lives only in scratch.
