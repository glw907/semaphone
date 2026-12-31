# 1. Package names and the signing key

## Status

Accepted

## Context

Android ties an app's data to its package name and its signing certificate. Milestone `settings app` moves
Slauncher into the add-on, and a system copy signed with another key deletes the installed copy and its data
(`InstallPackageHelper.java:4735-4756`). The options were a prefix under a domain, the trial's `com.semaphone`, and
`io.github.glw907.semaphone`. The plainest option is a domain the project owns, but it owns none.

## Decision

Every app's package starts with `io.github.glw907.semaphone`. Slauncher is `.slauncher`. One release key, RSA 4096 and
valid 30 years or more, signs every build that reaches a phone. It is kept in Geoff's Proton Pass, with a copy in the
private store, and never in this repo or a build service. Only a sitting signs. A task session builds the `.debug`
variant, which is a different package. The laptop tool refuses a file whose certificate isn't the SHA-256 pinned in
the setup file.

## Consequences

Holding it costs a signing step in a sitting for each release. Undoing it means a new name or key, which every phone
treats as a new app: its data and its place as home are lost.
