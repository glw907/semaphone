# 14. A watchdog ends our own calls process

## Status

Accepted

## Context

Telecom, LineageOS's calling service, replaces a Phone app that dies and never one that hangs. The LineageOS app that
takes over opens its page for a ringing call, and posts only a quiet notice for one already answered. Telecom isn't told
of a crash before our service is connected, and the call then has no page at all.

## Decision

A thread in the calls process kills that process when its main thread stalls for 3 seconds during a call, or when a call
has shown no page after 4, unless Quiet silenced it. The plainest option was to trust a small service not to hang, which
leaves a phone ringing with no way to answer.

`PageKeeper`, in the process of the lists, holds a token from the calls process while a call exists. When the token dies,
it asks Telecom for LineageOS's page every half second for 5 seconds, since a repeat does nothing once the page shows.
It isn't asked for a call that Quiet silenced, or after the last call ends.

Our service starts inside a `try`. A failed start has the keeper ask, and answers Telecom with nothing, so that Telecom
connects LineageOS's app at once. A start that hangs is ended by the watchdog, which leaves a mark for the next start
to fail on.

## Consequences

Holding it costs a false kill now and then, which shows LineageOS's page in the middle of a call. The
keeper's process must run during a call. Undoing it takes deleting the watchdog, the keeper, and the lines that start
them.
