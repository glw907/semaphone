# 8. The look is a library of parts, and the gate refuses code that goes around it

## Status

Accepted

## Context

Geoff asked for "a clear library of UI components to reach for", so that "style updates impact all of them at
once". Today each app draws some pages with Compose's own pieces. The plainest option is a shared module that apps
are asked to use, with review to catch a page built by hand. Agents copy what they see, so one such page becomes a
pattern.

## Decision

Every part of the look lives in `apps/design`, and the catalog app draws each one. In an app's `src/main`, the gate
refuses any `androidx.compose.` name outside a short allowed list, and Material, Android's widgets, and a Back
handler of the app's own. A file that can't pass yet is named in its module's `parts-exempt.txt`, which only shrinks.

## Consequences

Holding it costs a new part in `apps/design`, with its catalog page and pictures, whenever an app needs a look the
library lacks. Undoing it is deleting the gate's leg. The check reads names, so it can't tell a right part used in
the wrong place.
