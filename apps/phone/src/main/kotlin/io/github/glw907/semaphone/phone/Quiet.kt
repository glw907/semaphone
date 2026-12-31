package io.github.glw907.semaphone.phone

import android.app.Activity
import android.app.AlarmManager
import android.app.AutomaticZenRule
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.service.notification.Condition
import android.service.notification.ZenPolicy
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Quiet lets only some sounds through, until a time the owner chose. */
interface Quiet {
    /** Sends the state at once, then each change. */
    val state: Flow<QuietState>

    /**
     * Turns Quiet on until [until], to the second, and sets the alarm that ends it. Calling it
     * again with the same values only sets a lost alarm again. Without do-not-disturb access,
     * which the laptop tool grants, it does nothing and the state stays off.
     */
    fun turnOn(choice: QuietChoice, until: Instant)

    fun turnOff()
}

/**
 * Keeps Quiet in one do-not-disturb rule of Android's, which holds the choice and the end too.
 * Nothing is kept in a file, so all of it can be read before the phone is first unlocked.
 *
 * The app's manifest needs `ACCESS_NOTIFICATION_POLICY`, `USE_EXACT_ALARM`, and both of [parts],
 * the receiver with `directBootAware`. They aren't in this library's manifest, because another app
 * that uses the library has no Quiet.
 */
class PhoneQuiet(private val context: Context, private val parts: QuietParts) : Quiet {
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val changes =
        IntentFilter(NotificationManager.ACTION_AUTOMATIC_ZEN_RULE_STATUS_CHANGED).apply {
            addAction(NotificationManager.ACTION_NOTIFICATION_POLICY_ACCESS_GRANTED_CHANGED)
        }

    override val state: Flow<QuietState> =
        context.broadcasts(changes).map { read() }.distinctUntilChanged()

    /**
     * The alarm is last, so that if Android refuses the rule with an exception, a rule that kept
     * its old end keeps its alarm too. When the first screen next shows, a rule with no alarm gets
     * it back, or ends if its time has passed.
     */
    override fun turnOn(choice: QuietChoice, until: Instant) {
        if (!notifications.isNotificationPolicyAccessGranted) return
        val rule = quietRule(choice, until, parts.page.name)
        if (!isAlreadyOn(rule, read())) save(androidRule(rule))
        // The end is a moment, so a change of time zone doesn't move it.
        alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, until.toEpochMilli(), alarm())
    }

    override fun turnOff() {
        savedRule()?.let { setState(it.id, it.address, Condition.STATE_FALSE) }
        alarms.cancel(alarm())
    }

    private fun read(): QuietState {
        val rule = savedRule() ?: return QuietState.Off
        val on = notifications.getAutomaticZenRuleState(rule.id) == Condition.STATE_TRUE
        return if (on) rule.quiet else QuietState.Off
    }

    /** A new address turns the rule off, so its state is set after it. */
    private fun save(rule: AutomaticZenRule) {
        val saved = savedRule()
        val id =
            if (saved == null) {
                notifications.addAutomaticZenRule(rule)
            } else {
                // False means that Android can't store its own settings. Nothing here can mend it.
                notifications.updateAutomaticZenRule(saved.id, rule)
                saved.id
            }
        setState(id, rule.conditionId, Condition.STATE_TRUE)
    }

    /** Android refuses to list the rules of an app without do-not-disturb access. */
    private fun savedRule(): SavedRule? {
        if (!notifications.isNotificationPolicyAccessGranted) return null
        return notifications.automaticZenRules.firstNotNullOfOrNull { (id, rule) ->
            quietIn(rule.conditionId.toString())?.let { SavedRule(id, rule.conditionId, it) }
        }
    }

    /**
     * Every change counts as the owner's own, the end included, because the owner chose the end.
     * Android ignores any other change after someone has switched the rule in LineageOS.
     */
    private fun setState(id: String, address: Uri, state: Int) =
        notifications.setAutomaticZenRuleState(
            id,
            Condition(address, QUIET_NAME, state, Condition.SOURCE_USER_ACTION)
        )

    private fun androidRule(rule: QuietRule) = AutomaticZenRule
        .Builder(QUIET_NAME, Uri.parse(rule.address))
        .setConfigurationActivity(ComponentName(context, rule.page))
        .setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_PRIORITY)
        .setZenPolicy(androidPolicy(rule.letsThrough))
        .build()

    private fun alarm(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, parts.alarmReceiver),
        PendingIntent.FLAG_IMMUTABLE
    )
}

/** Quiet's rule as Android holds it. */
private class SavedRule(val id: String, val address: Uri, val quiet: QuietState.On)

/**
 * Sets every kind of sound, because Android fills one left out from its own defaults, or from what
 * the rule said before.
 */
private fun androidPolicy(letsThrough: Set<Sound>) = ZenPolicy
    .Builder()
    .disallowAllSounds()
    .allowPriorityChannels(false)
    .allowCalls(people(Sound.STARRED_CALLERS in letsThrough, ZenPolicy.PEOPLE_TYPE_STARRED))
    .allowRepeatCallers(Sound.REPEAT_CALLERS in letsThrough)
    .allowAlarms(Sound.ALARMS in letsThrough)
    .allowMedia(Sound.MEDIA in letsThrough)
    .allowMessages(people(Sound.TEXTS in letsThrough, ZenPolicy.PEOPLE_TYPE_ANYONE))
    .showAllVisualEffects()
    .build()

private fun people(allowed: Boolean, who: Int) = if (allowed) who else ZenPolicy.PEOPLE_TYPE_NONE

/** The parts of an app that Quiet's rule and alarm name: its page, and what the alarm wakes. */
class QuietParts(val page: Class<out Activity>, val alarmReceiver: Class<out BroadcastReceiver>)
