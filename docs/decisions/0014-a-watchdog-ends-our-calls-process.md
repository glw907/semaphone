# 14. A watchdog ends our own calls process

## Status

Accepted

## Context

Telecom, LineageOS's calling service, replaces a Phone app that dies and never one that hangs or dies as it starts. The
new one opens its page for a ringing call, and posts only a notice for an answered one.

## Decision

A thread in the calls process kills it when the main thread stalls for 3 seconds during a call, even one Quiet silenced,
or when a call Quiet didn't silence has no page after 4. In a hang between calls, it asks Telecom for waiting calls. In
the lists' process, `PageKeeper` holds a token that dies with the calls process, then asks for LineageOS's page every
half second for 5 seconds. A failed start tells the keeper and gives Telecom no service. A hung start is killed, and a
mark makes the next one fail.

The plainest option was to trust a small service not to hang, which can leave a call nobody can answer.

## Consequences

Holding it costs an occasional false kill, which shows LineageOS's page, even for a silenced call. Undoing it means
deleting the watchdog, the keeper, and the guarded start.
