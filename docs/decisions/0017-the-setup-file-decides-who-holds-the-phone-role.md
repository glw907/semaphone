# 17. The setup file decides who holds the phone role

## Status

Accepted

## Context

Each phone moves to our Phone app when its owner is ready, and must be able to go back.

## Decision

`our_phone = true` in a phone's table turns it on. `install` gives the role, `check` compares it, and `back` returns it.
With no line, the phone keeps LineageOS's. The plainest option was a command typed once, which leaves no record of which
phones have moved.

## Consequences

Holding it costs one key and three code paths with tests. Undoing it takes removing the line and running `back`.
