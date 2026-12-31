# 3. The setup file's shape

## Status

Accepted

## Context

Each phone's serial, apps, shown names, and first screen have to live where this public repo never sees them. The
options were one file for each phone, as `person-template.toml` has it, a database, and one file for all phones.
The plainest option is one file for each person, but then every shared default is copied into each.

## Decision

One TOML file, `phones.toml` in the private store `~/Backups/semaphone/`, holds a `[default]` table, a `[phone.ID]`
table for each phone, and an `[app.NAME]` table for each app. A phone's table overrides `[default]` key by key. The
tool takes a phone's serial and the release certificate's SHA-256 only from this file. It reads the keys it knows
and leaves the rest alone. This repo holds only a stand-in with made-up values, and `.gitignore` names `phones.toml`.

## Consequences

Holding it costs one file that names every phone, so a leak touches all of them. Undoing it means a script that
splits the file and a change to the tool's loader. Milestone `cloudflare` moves each phone's part off the laptop and
will supersede this record.
