# 14. A watchdog ends our own calls process

## Status

Accepted

## Context

Telecom, LineageOS's calling service, replaces a Phone app that dies and never one that hangs.

## Decision

A thread in the calls process kills that process when its main thread stalls for 3 seconds during a call, or when a call
has shown no page after 4, unless Quiet silenced it. The plainest option was to trust a small service not to hang, which
leaves a phone ringing with no way to answer.

## Consequences

Holding it costs a false kill now and then, which shows LineageOS's page in the middle of a call. Undoing it takes
deleting one class and the lines that start it.
