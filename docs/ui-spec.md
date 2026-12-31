# Mylo UI spec (MVP)

Status: decided by the designer.
Domain terms follow [CONTEXT.md](../CONTEXT.md). Use them in the UI copy too: "Workspace", "Widget", "Goal", "Target", "Progress".

## 1. Tech

**One Expo (React Native) app in TypeScript for Android, iOS and the web**, in `mobile/`; the reasons are in
[ADR 0002](adr/0002-expo-replaces-the-web-frontend.md). No state library and no UI component library.

- The API's jar serves the web version from its own address. Phone builds are given the address of the API.
- "Today" = the device's local date as `YYYY-MM-DD`. It is checked every minute and when the app comes to the front.
- Screenshots: phone [Workspace](screenshots/mobile-workspace.png), [Log Progress](screenshots/mobile-log-progress.png),
  [Goals](screenshots/mobile-goals.png); desktop [Workspace](screenshots/desktop-workspace.png), [Goals](screenshots/desktop-goals.png).

## 2. Screens and navigation

Two destinations only: **Workspace** (home) and **Goals**. Logging Progress is a sheet, not a screen.

| Route | Screen |
|---|---|
| `/` | Goes to the first Workspace (lowest id), or shows the "no Workspaces" empty state |
| `/w/:id` | Workspace screen |
| `/goals` | Goals screen |

Any other address, and the `/w/:id` of a Workspace that is gone, goes to `/`. The browser's Back and Android's Back return to the previous route.

Navigation: mobile = bottom bar with two items (Workspace, Goals); Workspace returns to the last Workspace viewed. Desktop = left sidebar (see section 5).
Switching Workspace: on mobile, tapping the Workspace name in the header opens a list of Workspaces (+ "New Workspace").

### 2.1 Workspace screen
Shown:
- Header: Workspace name (switcher on mobile), overflow menu: Rename, Delete Workspace.
- Widgets as a grid of tiles, sorted by Position ascending.
- **Goal Widget tile**: Goal name, today's amount, a `Log` button. Only today's amount is shown, never a total for the Period.
  - No Period, or a day: "Today: 4 / 20 pages" and a progress bar (today's amount / Target, capped at 100%; empty for an older negative amount). A currency shows its sign on both numbers: "Today: €12.50 / €100.00".
  - Week, month, year or Lifetime: "Today: 4 pages", a second muted line "Target 20 pages a week", and no bar.
  - After logging another day: "Logged €12.50 for 28 Dec" for about 3 seconds; the amount stays today's.
- **Empty Widget tile**: muted dashed tile, text "Goal was deleted", button `Choose Goal`.
- Last tile: dashed `+ Add Widget` tile.

Actions:
- `Log` -> Log Progress sheet (2.3).
- Tile menu (kebab, top-right; its title is the Goal name, or "Empty Widget"): `Change Goal`, `Remove from Workspace` (no confirm: the Goal is kept).
- `Choose Goal`, `Change Goal` and `+ Add Widget` share one Goal picker, which always offers `New Goal`.
- `+ Add Widget` -> sheet listing Goals to pick from, plus `New Goal` (the inline Goal form of 2.2, creates the Goal then the Widget).
  New Position = highest Position in the Workspace + 1 (or 1). If the Goal is created but the Widget fails, Retry repeats only the Widget request.
- Rename / Delete Workspace (delete asks to confirm: "Widgets are removed; Goals are kept.").

Endpoints:
- `GET /api/workspaces` (list, includes Widgets with their Goal) - used for the switcher and this screen.
- `GET /api/goals/{goalId}/progress/{today}` once per distinct Goal on screen.
- `POST /api/workspaces`, `PATCH /api/workspaces/{id}`, `DELETE /api/workspaces/{id}`.
- `POST /api/widgets` `{type:"GOAL", workspaceId, contentId, position}`; `PATCH /api/widgets/{id}` `{contentId}`; `DELETE /api/widgets/{id}`.
- `GET /api/goals` for the Goal picker; `POST /api/goals` for `New Goal`.

### 2.2 Goals screen
Shown: list of all Goals (name, Target with Unit and Period, such as "Target 20 pages a week"), newest first (id descending), `+ New Goal` button.
Actions:
- Tapping a row opens the edit sheet (no separate edit button).
- New / edit Goal: sheet with `Name` (1-25 chars), `Target` (an amount input, section 3), `Unit` (select: Not set, Euro (€), US dollar ($), British pound (£), Times, Pages, Steps, Minutes (min), Hours (h), Kilometers (km), Kilograms (kg), Liters (L); default Not set) and `Period` (select: Not set, Day, Week, Month, Year, Lifetime; default Not set). Save / Cancel.
- Changing the Unit converts nothing: the Target keeps its number, rewritten for the new Unit (20 becomes 20.00). While a saved Goal's Unit is changed, a hint under the select says "Amounts already logged keep their numbers."
- After a Goal is saved or deleted, Workspaces are re-fetched (tiles show Goal names).
- Delete Goal (danger button below Save / Cancel in the edit sheet): confirm "Deletes the Goal and all its Progress. Widgets showing it become Empty Widgets."
- `Log` on each row opens the same Log Progress sheet.
Endpoints: `GET /api/goals`, `POST /api/goals`, `PATCH /api/goals/{id}`, `DELETE /api/goals/{id}`.

### 2.3 Log Progress sheet
Shown: Goal name, `Effective Date` (a date input on the web, the platform's own date picker on Android and iOS; default today, which is also the maximum), `Amount` (an amount input, section 3) prefilled with the Progress already logged that day.
Hint under the amount: "Replaces the amount for this day. 0 clears it."
Actions: `Save` (primary), `Cancel`. Changing the date re-fetches the amount for that day.
Endpoints: `GET` then `PUT /api/goals/{goalId}/progress/{effectiveDate}` `{amount}`.
After save: close sheet, update the tile in place (no full reload).

## 3. Visual design

Light theme only. Calm, mostly neutral, one accent colour. The values, and the breakpoints of section 5, are in `mobile/src/theme.ts`.

| Token | Hex | Use |
|---|---|---|
| `bg` | `#F6F6F4` | App background |
| `surface` | `#FFFFFF` | Tiles, sheets, bars |
| `border` | `#E3E3DE` | Borders, dividers, empty bar track |
| `dashed` | `#C9C9C2` | Dashed borders |
| `text` | `#1D1D1B` | Primary text |
| `muted` | `#6B6B66` | Secondary text, Empty Widget text |
| `primary` | `#3F4FD8` | Primary buttons, progress fill, active nav, links |
| `primaryHover` | `#3240B8` | Hover/pressed |
| `primarySoft` | `#ECEEFD` | Active nav background, selected rows |
| `success` | `#1F8A4C` | Progress fill when amount >= Target |
| `danger` | `#C0352B` | Delete actions, field errors, error banner text |

Typography: the system font, no web fonts.
Sizes: 13 (caption/hint), 15 (body), 17 (tile title, weight 600), 22 (screen title, weight 700). Numbers use tabular figures.

Spacing scale (px): 4, 8, 12, 16, 24, 32. Screen padding 16 (mobile) / 32 (desktop). Grid gap 12 / 16.
Radius: 8 controls, 12 tiles and sheets (sheet top corners only on mobile), 999 progress bar.
Shadow: tiles none (1px border); sheets/dialogs `0 8px 24px rgba(0,0,0,.12)`.
Minimum touch target 44x44. Visible focus ring: 2px `primary` outline, 2px offset.

UI elements (build only these):
- **Button**: height 44, padding 0 16, radius 8, 15/600. Variants: primary (filled `primary`, white text), secondary (white, 1px border), danger (text `danger`, no fill). Icon button 44x44 for menus.
- **Input**: height 44, 1px `border`, radius 8, label above (13, `muted`), error message below in `danger`.
- **Select** (the Goal's Unit and Period): looks like an input with a `▾`. Pressing it shows the options in place of the form, titled `Unit` or `Period`, with one row per option, a `✓` on the current one, and `Cancel`. A choice, `Cancel`, Escape, Android's Back or a tap outside leads back to the form with everything typed still there and the focus on the select.
- **Amount input** (Target, Amount): a text input with the decimal keypad. The label names the Unit: `Target (€)`, `Amount (pages)`, or just `Target` without one.
  - A comma or a point works as the decimal separator. Thousands grouping is accepted the way the device's language writes it: "1,234" is 1234 in English and 1.234 in Lithuanian. A space or an apostrophe also groups thousands in every language, but only before exactly three digits: "12 5" is refused.
  - Leaving the field rewrites a valid number the local way: "1234.5" becomes "1,234.50" for a currency.
  - Refused before sending: "Enter a number" (empty), "Enter 0 or more", "Enter a number, like 1,234.50" (example in the device's language), "Use at most 2 decimals" (currencies; 3 for every other Unit).
  - A stored amount with more decimals than its Unit allows can be saved again unchanged.
- **Widget tile**: `surface`, 1px border, radius 12, padding 16, min-height 120. Empty Widget and `+ Add Widget`: dashed border, muted text, no fill.
- **Progress bar**: height 8, track `border`, fill `primary` (`success` when amount >= Target, including Target 0), radius 999, no animation needed.
- **Sheet**: bottom sheet on mobile (full width, max 90% of the height), centred dialog max-width 440 on desktop. Also used for confirms.
  - A screen shows one sheet at a time. When one leads to another (menu to Rename, edit to delete), the content is swapped.
  - Escape, Android's Back and a tap outside close it, and focus returns to the button that opened it. From "Delete Goal" they lead back to Edit Goal.
  - It focuses its first field; the Log sheet focuses Amount. Without a field it is the first action, or `Cancel` in a delete question and the Goal picker.
- **Menu**: a sheet with one row per action and `Cancel`.
- **Nav**: bottom bar (height 56, two items, icon + label) / sidebar.
- **Banner**: inline error box, `danger` text on `#FBEDEC`, with `Retry`.

## 4. Copy rules
Short, plain, use domain terms. Amounts are written the way the device's language writes numbers, with the Unit; currencies as money. Nothing is rounded or converted.
A Target reads as amount, Unit, Period: "20 pages", then "a day", "a week", "a month", "a year", or "in total" for Lifetime. Without a Unit or Period, that part is left out.

## 5. Responsive behaviour
Mobile first; one breakpoint at **768px**, a second at **1200px** for columns only.
- < 768px: single column of tiles (full width), header on top, bottom nav, sheets slide up from the bottom.
- >= 768px: bottom nav is replaced by a 240px left sidebar: "Workspaces" list (click to switch, active one highlighted with `primarySoft`), `+ New Workspace`, divider, `Goals`. Header switcher becomes plain title. Tiles in a 2-column grid. Sheets become centred dialogs.
- >= 1200px: 3-column grid; content max-width 1100px.
Tile order is always Position order, left to right, top to bottom.

## 6. Empty / loading / error states
- **Loading**: first load shows grey placeholder tiles (no spinners, no animation). Until today's Progress loads, a tile shows "Today: –" in place of the amount, with an empty bar if it has one. Buttons show "Saving..." and are disabled while a request runs.
- **Empty**: no Workspaces -> centred "Create your first Workspace" with name input + button. Empty Workspace -> only the `+ Add Widget` tile with hint "Add a Goal to keep yourself accountable". No Goals -> "No Goals yet" + `New Goal`.
- **Checks before sending**, shown under the field: a name is required (Goal 25 characters, Workspace 20), and amounts follow section 3.
- **Errors**: 400 -> show the `errors` map under the matching inputs, else `detail` above the form. 404/409 -> `detail` in the sheet (409: "That Position is taken - try again", and the Widgets are fetched again so the next try uses a free Position). A 404 while loading today's Progress means the Goal was deleted elsewhere: re-fetch the Workspaces so its tile becomes an Empty Widget; the other tiles keep their amounts. Network/5xx -> banner "Can't reach Mylo" + `Retry`. `Retry` on a form sends what the form shows now. Never lose what the user typed on error.
- **Failed refresh**: when fetching the Workspaces again fails, the Workspace's header and tiles are hidden, because they may be out of date. Only the banner shows, and grey placeholder tiles while its `Retry` runs. An open sheet stays open with what was typed. A sheet whose own save succeeded closes.

## 7. Out of scope (MVP)
- Streaks and Pomodoro timer (no API yet).
- Reordering / dragging Widgets, moving Widgets between Workspaces (API supports it; not needed yet).
- Progress history, charts, totals over a week/month (API returns one Effective Date at a time).
- Deadlines on Targets, converting Units.
- Accounts, login, multi-user, sync, offline mode, PWA install, notifications.
- Dark theme, theming, i18n, custom fonts, animations.
