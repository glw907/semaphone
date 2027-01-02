# 12. Every Semaphone carries the theme, in the add-on

## Status

Accepted

## Context

LineageOS's own screens, and the apps that take their colors from it, don't match ours. Its color setting takes one
starting color, so it can't give warm backgrounds with wisteria controls. The plainest option is that setting alone, in
warm gray. Geoff ruled on 2027-01-01 that "the theme should be part of a standard semaphone".

## Decision

An overlay package, `apps/theme`, sets LineageOS's named colors to ours in light and dark. It goes in the add-on, which
can't be built or installed without it. Setup turns it on, and `check --addon` fails when it is missing, off, or
covered. This changes record 0005 in one way: the owner now sees part of the first payload. Removal is still tried
first.

## Consequences

Holding it costs an install from recovery on every Semaphone. Every one now needs the add-on, which goes in from
recovery and is checked again after each LineageOS update. The theme has to follow LineageOS's color names when its
version changes. Undoing it on a phone is one command. Apps with fixed colors, and LineageOS's shapes and layout, stay
as they are.
