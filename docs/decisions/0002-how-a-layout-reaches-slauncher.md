# 2. How a layout reaches Slauncher

## Status

Accepted

## Context

Slauncher has to learn which apps sit on the first screen, what each is called, and which are hidden. The laptop sends
this over the cable now, and the settings app will send it later. The options were a file in the app's storage, a
receiver inside Slauncher, and one `Settings.Secure` key. The plainest option is a file the app reads, but adb can't
write a release app's own storage, and shared storage needs a permission.

## Decision

The layout is the text of the `Settings.Secure` key `semaphone_layout`, one instruction a line: `home PACKAGE NAME`,
`name PACKAGE NAME`, or `hide PACKAGE`. It holds one to six `home` lines. The tool writes it with `settings put
secure`. Slauncher reads it and watches it, and a text that doesn't parse changes nothing. An ordinary app may read a
key Android doesn't define (`Settings.java:3897-3902`).

## Consequences

Holding it costs a limit of 32,768 characters, and any app on the phone can read the names. Undoing it means changing
Slauncher's reader and the tool's writer together. No data is lost, since the setup file holds the truth.
