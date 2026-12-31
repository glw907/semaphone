# 6. Quiet belongs to Slauncher

## Status

Accepted

## Context

Quiet must always end. Android's own timed do-not-disturb would hold the end, but the call that takes an end time is
for the system and SystemUI (`NotificationManagerService.java:6679-6680`), by a permission no app of ours can hold
(`core/res/AndroidManifest.xml:6094-6095`). An app's own rule ends only when the app says so
(`ZenModeConditions.java:125-138`). The plainest option is a small app of its own, and it may not run for days.

## Decision

Slauncher holds the rule, the alarm that ends it, and Quiet's page. Which choice is on and when it ends are stored in
the rule's own condition address, and the hour morning starts in Slauncher's preferences. It checks the end when it
starts, when the first screen shows, and when the phone starts. The pull-down switch opens Slauncher's page.

## Consequences

Holding it costs a settings page outside the settings app, built from shared pieces in `design`. A force stop removes
the alarm and keeps Slauncher stopped until its first screen next shows (`AlarmManagerService.java:5145-5169`,
`TaskFragment.java:1515-1520`), so Quiet can run past its end until then. Undoing it means moving the rule to another
app, after Slauncher deletes it.
