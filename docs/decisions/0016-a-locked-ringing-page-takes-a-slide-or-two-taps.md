# 16. A locked ringing page takes a slide or two taps

## Status

Accepted

## Context

A tap can happen in a pocket. Gestures with no visible cue are hard to find.

## Decision

On a locked phone, a diamond slides along a line to "Answer" or "Decline", or a word is tapped twice. Unlocked, one tap
acts. The plainest option was one tap everywhere, which LineageOS and Google both avoid on a locked phone.

## Consequences

Holding it costs a control used nowhere else, and no study has tested it. Undoing it takes passing `locked = false` in
one place.
