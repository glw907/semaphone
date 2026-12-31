# Where each setting lives

Every setting LineageOS 24.0 offers falls into one of three groups. The phone's owner changes some on
the phone and others on the web page. The rest have no screen of ours, on purpose. Geoff agreed to this split on
2026-12-30, and his other rulings are marked.

They were checked on 2026-12-30 against the source of LineageOS's Settings, Phone, Messages, Clock, Contacts, and
keyboard apps, and against published descriptions of other simple phones.

Three rules sort them:

- The phone holds what its owner might need to change with nobody there to help, or with no internet.
- The web page holds what is chosen about once, usually while a phone is set up. Except for saved Wi-Fi networks,
  nothing can be changed in both places, so the two can't disagree.
- A Semaphone isn't for passing time (Geoff). A setting that only makes long use more comfortable is left out.

## Settings on the phone

The main list has nine lines in three groups of three, and each opens a page. On those pages, every line is words only
(Geoff). A line that says "On" or "Off" changes when tapped. A line that opens a page has a small arrow. Volume and
brightness are sliders.

The main list has no arrows. It shows a word only when something is on or needs attention, such as the Wi-Fi network in
use or an update that is ready (Geoff). No word beside Bluetooth means it is off. Mobile is normally on, so
it shows a word only when mobile data is off, airplane mode is on, or the hotspot is on.

| Line | What's on its page |
| --- | --- |
| Wi-Fi | On or off, join a network, hidden networks, join by itself, show the password, forget |
| Bluetooth | On or off, add a device, connect, rename, forget |
| Mobile | Mobile data, hotspot, roaming, airplane mode, SIM and eSIM, data used |
| Calls | Voicemail, blocked numbers, block unknown callers, Wi-Fi calling and its emergency address |
| Sound | Quiet, call, alarm, and music volume, ringtone, sound for texts, vibration, hearing aids, captions, one-ear sound |
| Display | Brightness, match the room, dark screen (never, at night, or always), magnifier, how long a press-and-hold takes, turns off after |
| Lock | PIN, fingerprint, locks after |
| Emergency | Medical facts, emergency contacts, the emergency address, five presses of the power button for help |
| This phone | Update, backup, time zone (automatic, or a chosen city), battery, storage, device info, reset |

Quiet and the emergency address each open from two places, because each fits both. Quiet's page also sets when morning
starts, from 5:00 to 9:30, and a new phone starts at 7:00. While Quiet is on, the first screen says when it ends, and
tapping that opens Quiet's page (Geoff, 2026-12-31).

The hotspot's page holds on or off, name, password, and devices connected.

Five lines under "This phone" open pages with more on them:

| Page | What's on it |
| --- | --- |
| Time zone | Automatic, or a chosen city, which also sets sunrise and sunset |
| Battery | Battery saver, battery health |
| Storage | What is using space, clear history, clear text pictures |
| Device info | Phone number, model, versions, serial number, IMEI |
| Reset | Reset connections, erase everything after a warning |

The pull-down panel holds Quiet, the flashlight, color correction, the battery, and quick switches for the connections.

Options for one app stay in that app. Alarm length is in Clock, the order of names is in Contacts, and offline regions
are in Maps.

## Settings on the web page

The web page is for the phone's owner (Geoff, 2026-12-30). It is the web dashboard milestone in `BACKLOG.md`. Until it
exists, the owner signs in to accounts inside each app during setup. The other settings live in the private setup file
and reach a phone over the cable. A phone keeps working if the web page is never there.

| Set by the owner | What it covers |
| --- | --- |
| Accounts | Mail, calendar, and contacts |
| Apps | Which apps, their names and order, and which are on the first screen |
| Look | Background, as a light and dark pair |
| Battery | The charge limit |
| The person | Language, time format, keyboard options |
| Ahead of time | Wi-Fi networks to save |
| Mobile data | A warning or a limit on data used |

The page also shows the last backup, battery health, free space, versions, and when the phone last checked in. It never
shows calls, texts, or location.

Geoff doesn't know an owner's account details, so the owner enters them (Geoff, 2026-12-30). Proposed: the owner's
browser encrypts each password so that only their phone can read it. Which version a phone gets is Geoff's choice, made
with the laptop tool.

## Settings with no screen, by design

### Fixed at one value

No screen of ours changes these. The value is the same on every phone, except for apps and their permissions.

| Setting | Value | Why |
| --- | --- | --- |
| Warm color at night | Off | Not needed on a phone that isn't for passing time (Geoff, 2026-12-30) |
| Text size | Android's normal size | Our screens are already large. "We can just have a single size like the light phone" (Geoff, 2026-12-30) |
| Bold text and stronger contrast | Off | Our text is large and its contrast is high (Geoff, 2026-12-30). The magnifier stays for small print in other apps |
| Do Not Disturb | Off | Quiet replaces it, and calls must ring |
| Date and time | Automatic | The phone is right without being set. The time zone is automatic too, unless a traveler chooses a city |
| Emergency alerts | On | Safety |
| Touch, lock, charging, and dial sounds | Off | Calm |
| Vibration, all of it | Off, and the owner can turn it on | "Vibration should be off by default on the phone" (Geoff, 2026-12-31) |
| Touch, keyboard, and charging vibration | Off | Calm |
| Notifications and media on the lock screen | Off | Private, and calm |
| Always-on display, and waking for a notification, a lift, or a tap | Off | The screen lights when asked |
| Badge dots, bubbles, and notification history | Off | Slauncher marks missed calls and texts |
| Auto-rotate | Off, upright only | Geoff, 2026-12-31: "locked in the vertical position with no option to change" |
| Location, camera, and microphone | On | Each app's permission decides, and setup grants it |
| Default apps and app permissions | Set at setup | They follow from the person's apps |
| LineageOS statistics | Off | Privacy |
| USB debugging | Off when a phone is handed over | Security |

### In LineageOS's Settings, for Geoff

These are for a carrier fault or a technical one. The proposed way in is a long press on "Update", which opens
LineageOS's full Settings.

| Kind | What it covers |
| --- | --- |
| Carrier | Access points, choosing a network, network type, 2G protection, call forwarding, call barring, caller ID, call waiting, fixed dialing, SIM PIN, calling accounts |
| Technical | VPN, private DNS, certificates, accounts, device admin, special app access, app battery use, developer options |
| Less common help with seeing or hearing | Real-time text and TTY calls, flash on notification, sound balance, color inversion, extra dim, larger display size, shortcuts, slower taps. A person who needs one gets it at setup |

### Left out

LineageOS has these, and a Semaphone leaves them as they ship or turned off.

| Kind | What it covers |
| --- | --- |
| More than one space | Work profiles, second users, private space, supervision |
| Extras | Paying by tap and NFC, casting, printing, screen saver, assistant, app pinning, one-handed mode, gestures, satellite |
| Other connections | Data saver, Wi-Fi Direct, tethering by USB, Bluetooth, or cable, and the hotspot's band and security type |
| Decoration | Wallpaper picker, colors, refresh rate, resolution, status bar, button, and navigation layouts, charging and notification lights, lock screen widgets and shortcuts |
| Notifications | Settings for each app's kinds of notification, conversations, summaries, the organizer, and Android's modes |
| Hardware a Semaphone doesn't have or expect | Touchpad, mouse, stylus, physical keyboard, game controller, dock |
| LineageOS extras | System profiles, Trust, charging schedules, network traffic monitor, reading mode, call recording format, number lookup |
| Legal | Legal pages |

## Still to prove

- Clearing history. Android normally lets only the texting app delete texts.
- Hotspot control, and showing a saved Wi-Fi password, from our app. Both are allowed in the source and haven't run on a
  phone.
- That nothing else leads into LineageOS's Settings. A long press on a switch in the pull-down panel normally does.
- The change between light and dark at sunrise and sunset, with the background changing too.
- Sending an account from the web page to a phone, and which apps accept one.
- A screen reader. A search of one phone's packages by name found none, so a person who needs one needs a separate
  design.
