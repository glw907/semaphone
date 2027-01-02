# 15. Calls have their own activity and process

## Status

Accepted

## Context

A call's pages show over the lock screen, and the lists must not. A slow list must not delay a call.

## Decision

`CallActivity` and the in-call service run in the process `:call`, apart from `PhoneActivity`. It is the second exception
to one activity for each app, after Quiet (record 10). The plainest option was one activity in one process, which would
put the lists over the lock screen and let their faults reach a call.

## Consequences

Holding it costs a second process, and the two halves share nothing in memory. Undoing it takes a manifest line for the
process, and a rewrite of how pages open for the activity.
