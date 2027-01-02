# 13. Phone is our own app, with LineageOS's behind it

## Status

Accepted

## Context

Geoff wants calm pages for calls, like the rest of the phone. Nobody may be left unable to answer, place, or end a call.

## Decision

`apps/dialer` holds the phone role through the public calling interface. LineageOS's Phone app stays enabled and takes
over when ours dies. It opens its page by itself only for a ringing call, so a small service of ours, `PageKeeper`, lives
in the other process and asks for that page (record 0014). The plainest option was to keep LineageOS's app alone, which can't look like the rest. Geoff chose
ours over one with a voicemail list and over a changed copy of LineageOS's.

## Consequences

Holding it costs a second Phone app on each phone that nothing may disable. LineageOS's pages sometimes show: before the
first unlock, after a crash or hang of ours, and for an emergency call. Undoing it takes `back`, which returns the role
in one command.
