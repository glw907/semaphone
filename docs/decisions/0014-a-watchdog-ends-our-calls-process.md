# 14. A watchdog ends our own calls process

## Status

Accepted

## Context

Telecom, LineageOS's calling service, replaces a Phone app that dies and never one that hangs or that dies as it starts.
The app that takes over opens its page for a ringing call, and posts only a quiet notice for an answered one.

## Decision

A thread in the calls process kills it when the main thread stalls for 3 seconds during a call, or when a call has shown
no page after 4, unless Quiet silenced it. Between calls, when the main thread is late, it asks Telecom whether a call
waits. A service in the lists' process, `PageKeeper`, holds a token that dies with the
calls process, then asks for LineageOS's page every half second for 5 seconds. A failed start tells the keeper and gives
Telecom no service. A start that hangs is killed, and a mark makes the next one fail.

The plainest option was to trust a small service not to hang, which leaves a phone ringing with no way to answer.

## Consequences

Holding it costs a false kill now and then, which shows LineageOS's page in the middle of a call. Undoing it takes
deleting the watchdog, the keeper, and the guarded start.
