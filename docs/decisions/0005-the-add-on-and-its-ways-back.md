# 5. The add-on and its ways back

## Status

Accepted

## Context

A privileged app must be on a system partition. Our own LineageOS build would make every update ours to build, and a
root tool makes bank apps refuse. A zip installed from recovery does neither. The plainest option is to install over
the cable only, and that gives no privileged permission.

## Decision

One zip, installed from recovery, puts its payload on the product partition and one script in `/system/addon.d`, which
carries it across a LineageOS update. It edits the build's font file and keeps the original. A second
zip removes every file the first one listed. The first payload is the test app, its allowlist, and the typefaces:
nothing the owner uses. Removal is tried before anything rests on the add-on. Geoff starts recovery by hand, and
USB debugging stays on.

## Consequences

Holding it costs a recovery step for each new add-on, and a check after each LineageOS update, because a script that
stops there says nothing (`backuptool_ab.sh:85`). Undoing it is the removal zip. If the phone won't start,
LineageOS's own build installed from recovery rewrites the product partition and keeps the owner's data.
