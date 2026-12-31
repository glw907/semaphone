# 7. "Report a problem" is its own app

## Status

Accepted

## Context

Geoff asked for a way to file a GitHub issue from the phone during development. Filing one needs the internet and a
token, and the phone has no browser. The options were a page in Slauncher and a small separate app. The plainest
option is a page in Slauncher that sends the report itself, and that puts network code and a token in the home app,
against code rule 8.

## Decision

A separate app, `io.github.glw907.semaphone.report`, asks for `INTERNET` only. It holds a GitHub token limited to this
repo's issues with a 90-day expiry, sent over the cable on standard input. It sends the typed words and the versions
of LineageOS and Slauncher, and its page says the report is public. It is installed only where Geoff wants it.

## Consequences

Holding it costs one more app to sign and a token to renew every 90 days. Undoing it is uninstalling the app and
revoking the token. A stolen token can open and edit issues on a public repo, and nothing more.
