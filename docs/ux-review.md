# UX review: MVP frontend (2026-12-08)

I went through the whole journey as a new user against the real backend, at 390x844 and 1280x800: first visit, create a Workspace,
add a Goal through Add Widget, log today's Progress, log a past day, then manage Goals (edit, delete, Empty Widget).
It took 6 taps from an empty app to the first logged Progress. The layout, colours and spacing match the spec, and the app looks
calm and tidy at both sizes. Most of what follows is friction in the Log flow, plus a few contrast and hierarchy fixes.

## P1: do now (small, high value)

1. **Log sheet: focus Amount, not Effective Date.** The dialog focuses the first input, the date, so mobile can open a date picker
   when the user only wants to type a number. Logging is the main action, so its main field should get focus.
2. **Log sheet: leave Amount empty when nothing is logged (amount 0).** At the moment the user has to delete a "0" before typing.
   Keep prefilling real amounts.
3. **Show feedback after logging a past day.** Saving yesterday closes the sheet and nothing on screen changes, because the tile
   only shows today, so the user can't tell it worked. A short muted line under the tile ("Logged 6 for 7 Dec") that fades after
   about 3s is enough. No toast system is needed.
4. **Make today's amount the strongest thing on the tile.** "Today: 3 / 5" is 15px muted text, weaker than the Log button.
   Show the amount at 17px/600 in `--text` with "/ 5" muted after it. It's the number the user comes back to see.
5. **Make dashed tiles easier to see.** The dashed `--border` (#E3E3DE) on `--bg` (#F6F6F4) is about 1.1:1, so `+ Add Widget`
   and Empty Widgets nearly disappear. Use #C9C9C2 for dashed borders only.
6. **Make Goals rows look tappable.** The rows look like static text next to a Log button. Add a muted `›` at the end of
   each row (or a hover background on desktop).
7. **Cap the Goals list width on desktop.** At 1280px the rows stretch across about 900px, which puts the name and Target far
   apart. Use max-width 640px for the list.
8. **Explain the first screen in one line.** "Create your first Workspace" means nothing to a new user. Add a muted hint under
   the heading: "A Workspace is a board of the Goals you want to keep an eye on." Also give the name input a placeholder,
   e.g. "Daily".

## P2: later

- Rename the "Effective Date" label to "Day" in the UI only. The domain term is correct but reads like jargon. Needs a spec/copy decision.
- Use "New Goal" as the sheet title while creating a Goal inside the Add Widget picker. It currently still says "Add Widget".
- Show the "Mylo" name in the sidebar and on the first-visit screen. Right now the app has no identity.
- Don't autofocus Name when opening Edit Goal on mobile. The keyboard covers the sheet when the user only came to look or delete.
- Add a quick-log stepper (+1) on tiles for count-style Goals. It saves taps, but every Goal would need it, so it's feature creep for now.
- Show this week's or a running total on tiles. Needs a range/aggregate Progress endpoint (backend change).
- Undo for "Remove from Workspace" instead of re-adding. Low risk today, because the Goal is kept.
- Show dates in the user's own format. The native date input follows the browser locale (it showed 12/07/2026), which is fine for now.

## Checked and fine

Empty states (no Workspaces, empty Workspace, no Goals in the picker), the Empty Widget tile with "Choose Goal", the
delete confirm copy, the mobile Workspace switcher, the bottom nav, the desktop sidebar and dialogs, and the "Can't reach Mylo"
banner with Retry (I saw it for real while the backend restarted). Muted text contrast is fine (#6B6B66 on #F6F6F4, about 5:1).
