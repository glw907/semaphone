# 9. Every app moves between pages with Navigation 3, through one shared part

## Status

Accepted

## Context

Geoff ruled on 2027-01-01 that every app uses Navigation 3, the ones already built included. Today each page is an
activity. The plainest option is for each app to call Google's `NavDisplay` itself. That leaves each app to set the
fade three times and to decide what Back does on its first page. A test showed that `NavDisplay` takes no Back with
one page left.

## Decision

`PageStack` in `apps/design` wraps `NavDisplay`. It sets the 150 ms fade for forward, Back, and the preview of Back.
With two or more pages it pops. With one it calls what the activity passes, or lets the activity finish. A one-page
app keeps its stack in memory. An app with more pages saves it, with `@Serializable` keys. No key is built from what
an intent carries.

## Consequences

Holding it costs following Navigation 3's releases and the Compose version it asks for, and the Kotlin serialization
plugin in each app with a saved stack. Undoing it is changing the inside of `PageStack`, and no app's page changes.
