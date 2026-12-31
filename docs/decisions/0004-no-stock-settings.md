# 4. No stock Settings

## Status

Accepted

## Context

Android's own Settings app is the usual place for a permission, a default app, or a sound. Geoff ruled that nobody
using a Semaphone is sent there, even after a refused permission. The options were a link to the stock page when our
own screen is missing, a note to ask for help, and doing the step from the laptop.
The plainest option is the link, and the ruling forbids it.

## Decision

No screen, message, or document of ours sends a person to stock Settings. Until our settings app exists at milestone
`settings app`, the laptop tool makes each change over the cable: the home app, the notification listener, and each
permission. An app installed over the cable gets no permission by default (`PackageManagerService.java:4578-4603`),
so the tool grants what the app needs and `check` confirms it. "Settings" isn't listed under More until then.

## Consequences

Holding it costs a trip to the laptop for any change before milestone `settings app`. Undoing it means adding links
back, which is a small change to the code and a reversal of Geoff's ruling.
