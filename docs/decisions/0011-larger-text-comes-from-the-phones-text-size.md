# 11. Larger text comes from the phone's text size, and sizes reach parts as colors do

## Status

Accepted

## Context

The rules give two text sizes. Today `Page` pins Android's text scale to 1, so that the measured ink holds, and there
is one size. The plainest option is to let Android's scale stretch every size. That breaks the rules' table, which
gives each Larger size by hand and keeps some sizes unchanged.

## Decision

`Page` reads Android's text size before it pins the scale to 1, and any value above 1 means Larger. It hands one set
of sizes to every part through a local, the way colors travel. `Page` takes `larger` beside `dark`, so a picture can
set either. The table in `docs/design-rules.md`, "Larger text", is the source, and a test holds the code to it. The
"Larger text" line in Settings will change Android's own setting.

## Consequences

Holding it costs a second picture of each page, and a second value for each size a new part adds. Undoing it is passing
`larger = false` in `Page`. There is no third size: every scale above 1 gives the same Larger text.
