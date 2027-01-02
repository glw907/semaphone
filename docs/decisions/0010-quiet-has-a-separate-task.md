# 10. Slauncher keeps two activities, and Quiet has a separate task

## Status

Accepted

## Context

Quiet opens from Android's panel over any app, and from the first screen. The plainest option is one activity with
one stack for all of Slauncher. Then the tile would bring the home screen forward, and Back from Quiet would land
there and not on the app the person was in. Android's do-not-disturb rule also names `QuietActivity` (record 6).

## Decision

The home activity holds one page, the first screen with More. `QuietActivity` keeps its name and holds Quiet and
"Morning starts" on a stack of its own. It gets its own `taskAffinity`, so the tile opens it in a separate task and
Back returns to the app underneath. Opened from the first screen, it stays in the home task. Neither shows in recent
apps. `MorningActivity` goes.

## Consequences

Holding it costs a second stack and a manifest test that holds the affinity. A tile tap while Quiet is open from the
first screen leaves a second copy until home is next shown. Undoing it is removing the affinity line.
