# BACKLOG

> Project issue tracker, grouped by when work happens. `/log-issue` files an item and
> `standards:backlog-sweep` checks it against the code. Closed items are in `BACKLOG-ARCHIVE.md`.
>
> Every open item ends with one `Placement:` line that matches its section: `now`, `milestone
> <name>`, `on touch <path>`, `trigger <event>`, or `unplaced`. File a new item under `## Unplaced`
> unless its placement is plain, and number it past the highest id here and in the archive. Close
> an item by moving it to the top of `BACKLOG-ARCHIVE.md`.

## Now

## Milestones

In the order they run (Geoff, 2026-12-30). Each one is installed on the first phone, and each gets a
short spec when it is next. A milestone's spec sweeps its items at design.

1. `first setup`: the phone's setup finished, its texts and calls restored, and a first copy on the laptop.
2. `slauncher`: the laptop tool and setup file, Slauncher, and app updates over the cable.
3. `full backup`: the phone's backup to a USB drive, with a rebuild proved on the Pixel 8.
4. `settings app`: the settings app, typefaces, quieter navigation buttons, and Quiet, through the add-on.
5. `other settings`: the settings still missing, with LineageOS's own screens turned off.
6. `look and sound`: the startup screen, ringtones, and backgrounds.
7. `cloudflare`: the setup file on Cloudflare, the updater, and the link viewer.
8. `web dashboard`: the web dashboard.

### first setup

### slauncher

### full backup

### settings app

- [ ] **#1** Add Quiet, a do-not-disturb setting that always ends by itself `#feature` `#settings` *(2026-12-30)*
  Approved by Geoff, 2026-12-30. Android's own Do Not Disturb stays off in everyday use, so anyone's call rings.
  - Start: a "Quiet" button in the pull-down panel offers "For an hour" and "Until morning". There is no choice without
    an end and no nightly schedule.
  - Gets through: calls from favorites (starred contacts), a second call from the same number within 15 minutes, and
    alarms. A silenced call still gets the ochre dot.
  - Shows: the first screen says "Quiet until 7:00" under the date, with the real end time. Tapping it ends Quiet.
  - Mechanism, read in LineageOS 24.0's source and not run: an app that targets API 35 or later can't change the global
    policy, so the app holds an `AutomaticZenRule` with its own `ZenPolicy`. It needs policy access, which
    `cmd notification allow_dnd PACKAGE` grants. When two rules are on, the stricter one wins.
  - Prove first: Quiet still ends on time after a restart and after the app is stopped.
  - Open for the spec: when morning is, and how someone adds a favorite.
  Placement: milestone settings app.

### other settings

### look and sound

### cloudflare

### web dashboard

## On touch

Each item fires when a task changes the path it names, or when the event it names happens.

## Unplaced

Swept first. Each sweep places these items or drops them.

## Won't do
