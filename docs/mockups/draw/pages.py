"""Every Semaphone page, drawn from pieces.py. All names and numbers are made up."""
from pieces import *

# The first screen and More. Both are set by ink: a letter's or digit's shape starts on the margin, not its box.
APPS = [("Phone", "phone"), ("Messages", "messages"), ("Music", "playing"), ("Camera", "camera")]
MORE = [("Airline", ""), ("Bank", ""), ("Calculator", "sums"), ("Calendar", "calendar"), ("Clock", "clock"), ("Contacts", "contacts"),
        ("Maps", ""), ("Notes", "notes"), ("Photos", "photos"), ("Settings", "settings")]
EDGE, LOW, HIGH, STEP = 32, 841, 85, 72  # the margin, More's baseline on each page, and the step between names
# The space at the left of each capital, in thousandths of its size.
SERIF = dict(A=5, B=55, C=58, D=56, E=55, F=55, G=58, H=55, I=55, J=-4, K=55, L=55, M=58, N=48, O=58, P=55, Q=58, R=54, S=50, T=31,
             U=47, V=16, W=19, X=15, Y=27, Z=23)
# The clock's spacing in thousandths of its size: a digit's left, right, before a colon, after a colon, and its own left space.
DIGITS = {"0": (2, 2, -25, 15, 47), "1": (-32, -21, -68, -19, 83), "2": (-7, 0, -20, 9, 49), "3": (-9, -4, -25, 14, 50), "4": (0, 5, 9, 35, 29),
          "5": (7, -4, -25, 22, 42), "6": (1, -1, -20, 17, 47), "7": (-12, -13, -35, 11, 53), "8": (-5, -7, -26, 14, 50), "9": (5, -6, -31, 26, 38)}


def name(text, base, size, css="", to="", kind="nm", after=""):
    """One serif word with its ink on the margin and its baseline at base."""
    high = 48 if kind == "mr" else 72
    over = .4 if size > 40 and text[0] in "CGOQS" else 0  # a large round letter hangs over a little, as a printer sets it
    left, top = EDGE - over - SERIF[text[0]] * size / 1000, base - high / 2 - .433 * size
    return f'<a class="fs {kind}" data-y="{base}" style="left:{left:.2f}px;top:{top:.2f}px;font:{size}px/{high}px Mincho;{css}"{go(to)}>{text}{after}</a>'


def clock(time):
    """The time, spaced digit by digit, with the colon raised to the middle of the digits."""
    out, last = "", ""
    for n in time:
        gap = 0 if not last else DIGITS[last][2] if n == ":" else DIGITS[n][3] if last == ":" else DIGITS[last][1] + DIGITS[n][0]
        out += f'<span style="position:relative;margin-left:{gap*.144:.2f}px{";top:-18.9px" if n == ":" else ""}">{n}</span>'
        last = n
    left = EDGE - DIGITS[time[0]][4] * .144 - (.75 if time[0] in "03689" else 0)
    return f'<div class="fs ck" data-y="211" style="left:{left:.2f}px;top:63px;font:144px/170px Mincho">{out}</div>'


def right(text, top, line, kind="", to="", dot=False, y=""):
    """One small line that ends on the right margin. A dot sits inside the margin, after the words."""
    size = at(20, 24)
    edge = EDGE if dot else EDGE - INK["Zen400"][text[-1]][1] * size / 1000
    mark = f'<i class="dot" style="width:8px;height:8px;margin-left:8px;vertical-align:{at(3, 4.5)}px"></i>' if dot else ""
    return f'<a class="fs {kind}"{y} style="right:{edge:.2f}px;top:{top}px;font:{size}px/{line}px Zen"{go(to)}>{e(text)}{mark}</a>'


def first(time, day, date="December 30", now=None, dot=False, new=False):
    """The first screen. now is the one line at the bottom right, as its words and its page. dot means it needs you."""
    size, step, top = at(25, 30), at(36, 42), at(265, 269)
    s = right("62%", at(13.6, 13.4), 30, "bt", y=' data-y="211"') + clock(time)
    for k, text in enumerate((day, date)):
        s += f'<div class="fs da" data-y="{top+k*step}" style="left:{EDGE-INK["Zen400"][text[0]][0]*size/1000:.2f}px;top:{top+k*step-at(29, 34)}px;font:{size}px/{step}px Zen">{text}</div>'
    for k, (app, to) in enumerate(APPS):
        s += name(app, 553 + STEP * k, 48, to=to, kind="ap", after="<i class=dot></i>" if new and app == "Messages" else "")
    if now: s += right(now[0], at(808.3, 807), 48, "ln now", now[1], dot)
    return f'<div class="up">{s}</div>' + name("More", LOW, 30, to="more", kind="mr")


def more(names):
    """More: its title, and every other app on the first screen's own step. Past twelve names the page scrolls."""
    shown = names[:12]
    step = min(STEP, 648 / max(len(shown) - 1, 1))
    s = name("More", HIGH, 30, "color:var(--second)", kind="mr") + '<i class="und"></i>'
    for k, (app, to) in enumerate(shown): s += name(app, round(LOW - step * (len(shown) - 1 - k), 1), 34, to=to)
    return s + (arrow(828).replace('style="', 'style="left:365px;') if len(names) > 12 else "")


P["first"] = first("2:29", "Wednesday afternoon", new=True)
P["firstcall"] = first("2:33", "Wednesday afternoon", now=("In a call with Anna", "talking"), new=True)
P["firstring"] = first("2:29", "Wednesday afternoon", now=("Anna is calling", "ring"), dot=True, new=True)
P["firstday"] = first("8:41", "Monday morning", "January 4", now=("Dentist at 9:30 AM", "event"), dot=True)
P["firstlong"] = first("3:02", "Tuesday afternoon", "January 5", now=(at("Dinner with… at 6:30 PM", "Dinner… at 6:30 PM"), "event"), dot=True)
P["firsttimer"] = first("4:58", "Saturday afternoon", "January 2", now=("Timer until 5:15 PM", "timer"))
P["firstcity"] = first("4:58", "Saturday afternoon", "January 2", now=("Lisbon time", "zone"))
P["firstcitylong"] = first("11:58", "Wednesday afternoon", "September 30", now=("San Francisco time", "zone"))
P["firstq"] = first("9:40", "Wednesday night", now=("Quiet until 7:00 AM", "quieton"))
P["more"] = more(MORE)
P["moretwelve"] = more(sorted(MORE + [("Authenticator", ""), ("Mail", "")]))
P["morelong"] = more(sorted(MORE + [(n, "") for n in ("Authenticator", "Chat", "Mail", "Payments", "Transit")]))

# Phone
CALLS = [two("Voicemail", "New", "today at 2:12 PM", "och", "voicemail"), two("Elizabeth Montgomery-Hale", "Missed twice,", "last today at 2:10 PM", "och", "el"),
         two("Anna", "You called", "today at 1:15 PM", to="anna"), two("Sam Ortiz", "Called you", "yesterday at 5:02 PM", to="sam"),
         two("(907) 555-0199", "Missed", "yesterday at 11:20 AM", to="unk"), two("Dr. Okafor", "You called", "Monday at 9:05 AM"),
         two("Hidden number", "Called you", "Sunday at 4:40 PM"), two("Rosa", "You called", "Saturday, December 26"), two("Joan", "Called you", "Thursday, December 24"), two("Marcus", "You called", "Wednesday, December 23"), two("Harbor Dental", "You called", "Monday, December 14")]
P["phone"] = title("Phone") + listing(CALLS) + corner("Call", "call")
P["phone0"] = title("Phone") + words(("No calls yet.", "")) + corner("Call", "call")
P["call"] = title("Call") + typed("", "Find a name") + listing([one("Keypad", to="keypad"), one("Voicemail", to="voicemail"), one("Anna", to="anna"), one("Ben Whitaker"), one("Christopher Vandenberg"), one("Dr. Okafor"), one("Elizabeth Montgomery-Hale", to="el"), one("Harbor Dental"), one("Joan"), one("Marcus"), one("Rosa"), one("Sam Ortiz", to="sam"), one("Tess")], top=208, stop=FLOOR)
def keypad(number):
    return f'<h3 class="ti {"small" if number else ""}">{number or "Keypad"}</h3><div class="key">' + "".join(f'<a data-key="{d}">{d}</a>' for d in "123456789*0#") + "</div>"
P["keypad"] = keypad("") + corner("Call", "talking", "Undo", "", kind="later")
P["keypad2"] = keypad("(907) 555-01") + corner("Call", "talking", "Undo", "")
def person(name, *ways, lines=1, edit=True):
    return title(name, lines) + listing(list(ways), top=FIRST - at(28, 33) + 50 * (lines - 1)) + corner("Edit" if edit else "Add", "edit" if edit else "edit")
P["el"] = person("Elizabeth|Montgomery-Hale", two("Call Mobile", "555-0142", to="talking"), two("Call Work", "555-0167", to="talking"), two("Message", "Last text", "today at 2:10 PM", to="chat"), two("Send a photo", "From Photos", to="photos"), two("All calls", "Missed", "today at 2:10 PM", "och", "allcalls"), lines=2)
P["sam"] = person("Sam Ortiz", two("Call Mobile", "555-0118", to="talking"), two("Message", "No texts yet", to="chat"), two("Send a photo", "From Photos", to="photos"), two("All calls", "Called you", "yesterday at 5:02 PM", to="allcalls"))
P["anna"] = person("Anna", two("Call Mobile", "555-0131", to="talking"), two("Message", "Last text", "today at 2:31 PM", to="chat"), two("Send a photo", "From Photos", to="photos"), two("All calls", "You called", "today at 1:15 PM", to="allcalls"))
P["unk"] = person("(907) 555-0199", two("Call", "Anchorage, Alaska", to="talking"), two("Message", "No texts yet", to="chat"), two("Send a photo", "From Photos", to="photos"), two("All calls", "Missed", "yesterday at 11:20 AM", to="allcalls"), edit=False)
P["allcalls"] = title("All calls") + listing([two("Missed", "Work,", "today at 2:10 PM", plain=True), two("Missed", "Work,", "today at 1:48 PM", plain=True), two("You called, 12 minutes", "Mobile,", "Sunday at 7:20 PM", plain=True), two("You called, no answer", "Mobile,", "Saturday, December 26", plain=True), two("Called you, 3 minutes", "Mobile,", "Tuesday, December 22", plain=True), two("You called, 1 minute", "Work,", "Monday, December 14", plain=True), two("Called you, 20 minutes", "Mobile,", "Friday, December 4", plain=True), two("You called, 2 minutes", "Mobile,", "Sunday, November 29", plain=True), two("Missed", "Mobile,", "Friday, November 20", plain=True), two("You called, 8 minutes", "Mobile,", "Monday, November 9", plain=True)], stop=FLOOR)
P["edit"] = title("Edit") + choices(group(row("Name", to="typename", note="Elizabeth Montgomery-Hale"), row("Mobile", to="typename", note="555-0142"), row("Work", to="typename", note="555-0167"), row("Add a number", to="typename")), group(row("Rings during Quiet", "On")), group(row("Delete this person", to="delete")))
P["typename"] = title("Name") + typed("Elizabeth Montgomery") + corner("Save", "back", keys=True) + KEYBOARD
P["delete"] = title("Delete Sam?") + words("Their number leaves Contacts. Your texts and calls with them stay.") + corner("Delete", "phone", "Cancel", "back")

# A call
def ringing(name, line, size=60):
    n = name.split("|")
    s = f'<div class="big" style="top:54px;{"" if size == 60 else "font-size:48px;line-height:57px;top:54px"}">{"<br>".join(n)}</div>'
    y = (54 + 76 * len(n)) if size == 60 else 54 + 57 * len(n)
    return s + f'<div class="sb" style="top:{y+4}px">{line}</div>'
P["ring"] = ringing("Anna", "Calling from Mobile") + listing([one("Decline and text", to="write2")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
P["ringlong"] = ringing("Christopher|Vandenberg", "Calling from Work", 48) + listing([one("Decline and text")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
P["ringunk"] = ringing("(907) 555-0199", "Not in Contacts. Anchorage, Alaska", 48) + listing([one("Decline and text")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
def during(name, sub, *g, end="End", lines=1):
    y = 114 + 50 * (lines - 1)
    return title(name, lines) + f'<div class="sb" style="top:{y}px">{sub}</div>' + choices(*g, top=y + 72) + corner(end, "ended")
INCALL = (group(row("Speaker", "Off"), row("Mute", "On"), row("Hold", "Off")), group(row("Keypad", to="tones"), row("Add a call", to="call")))
P["tones"] = keypad("") + corner("End", "ended")
P["talking"] = during("Anna", "Mobile, 4:12", *INCALL)
P["second"] = ringing("Sam Ortiz", "Calling from Mobile") + words(("Answering puts Anna on hold.", ""), top=180) + listing([one("Decline and text")], top=660, stop=760) + corner("Answer", "talking", "Decline", "talking")
P["failed"] = title("Anna") + words(("The call didn't go through. The phone has no signal.", "")) + corner("Call", "talking", "Cancel", "back")
P["voicemail"] = during("Voicemail", "Calling your mailbox", *INCALL).replace(row("Mute", "On"), row("Mute", "Off"))

# Messages
TEXTS = [three("Anna", "That would be great. See you…", "Today at 2:31 PM", True, "chat"), three("Ben, Joan, Marcus, Rosa", "Joan: I can bring the ladder…", "Today at 1:04 PM", True, "group"),
         three("Elizabeth Montgomery-Hale", "Thanks for the soup!", "Yesterday at 3:00 PM", to="chat"), three("Sam Ortiz", "You: On my way", "Tuesday at 6:15 PM"), three("Harbor Dental", "Your visit is Monday, January 4…", "Saturday, December 26"), three("Rosa", "You: The porch light is fixed", "Wednesday, December 23"), three("Marcus", "Fits perfectly, thank you", "Sunday, December 20"), three("Tess", "Happy birthday!", "Tuesday, December 8")]
P["messages"] = title("Messages") + listing(TEXTS) + corner("Write", "write")
P["messages0"] = title("Messages") + words(("No texts yet.", "")) + corner("Write", "write")
CHAT = (turn("", "Are you still coming Saturday?") + turn("", "Yes, around ten", mine=True) + turn("", "Bring the blue cooler if you can find it") + when("Today at 2:08 PM") + turn("", "Found it. It was in the shed", mine=True)
        + turn("", "Do you want to ride together? I can pick you up on the way") + turn("", "That would be great", mine=True))
P["chat"] = title("Anna", to="anna") + talk(CHAT, ghost="Write")
P["chatkeys"] = title("Anna", to="anna") + talk(CHAT, "See you at the", keys=True)
P["chatlong"] = title("Anna", to="anna") + talk(CHAT, "See you Saturday.|I can bring the|blue cooler", keys=True)
P["group"] = title("Ben and 3 others", to="thisgroup") + talk(turn("Ben", "How tall?") + turn("Joan", "Two stories. I can bring the short one back if that helps") + when("Today at 12:58 PM") + turn("", "I have one. Come by after four", mine=True) + turn("Joan", "You're a lifesaver", "I can bring the ladder back Sunday"), ghost="Write")
P["thisgroup"] = title("Ben and 3 others") + choices(group(row("Sound", "On")), group(row("Send a photo", to="photos")), group(row("Ben Whitaker", to="sam"), row("Joan", to="sam"), row("Marcus", to="sam"), row("Rosa", to="sam"), head="People"))
NAMES = [one("Anna", to="anna"), one("Ben Whitaker"), one("Christopher Vandenberg"), one("Dr. Okafor"), one("Elizabeth Montgomery-Hale", to="el"), one("Harbor Dental"), one("Joan"), one("Marcus"), one("Rosa"), one("Sam Ortiz", to="sam"), one("Tess"), one("Tom Abara"), one("Uncle Leo"), one("Wren Castillo")]
P["write"] = title("Write") + typed("", "Find a name") + listing(NAMES, top=208, stop=FLOOR)
P["write2"] = title("Decline and text") + choices(group(row("Can't talk now"), row("I'll call you back"), row("On my way")), group(row("Write something else", to="chatkeys")))

# Contacts
P["contacts"] = title("Contacts") + typed("", "Find a name") + listing(NAMES, top=208) + corner("Add", "newperson")
P["newperson"] = title("Add") + choices(group(row("Name", to="typename", note="Ruth Callahan"), row("Mobile", to="typename", note="555-0188"), row("Add a number", to="typename")), group(row("Rings during Quiet", "Off"))) + corner("Save", "contacts")
P["find"] = title("Write") + typed("el") + listing([one("Elizabeth Montgomery-Hale", to="el"), one("Nell Abara")], top=208, stop=592) + KEYBOARD
P["none"] = title("Write") + typed("quent") + words(("Nobody in Contacts has that name.", ""), top=216) + KEYBOARD

# Settings: lists
P["settings"] = title("Settings") + listing([one("Wi-Fi", "Home", "wis", "wifi"), one("Bluetooth", to="bt"), one("Mobile", to="mobile"), one("Calls", to="calls"), one("Sound", to="sound"), one("Display", to="display"), one("Lock", to="lock"), one("Emergency", to="emergency"), one("This phone", "Update ready", "och", "this")], stop=FLOOR)
P["this"] = title("This phone") + listing([one("Update", "Ready", "och"), one("Backup", "December 30"), one("Time zone", "Automatic", to="zone"), one("Battery", "62%", to="battery"), one("Storage", "104 GB free", to="storage"), one("Device info", to="info"), one("Report a problem", to="report"), one("Reset", to="reset")], stop=FLOOR)
P["lock"] = title("Lock") + listing([one("PIN"), one("Fingerprint", "1 added"), one("Locks after", "5 seconds")], stop=FLOOR)
P["ringtone"] = title("Ringtone") + listing([one(t, "Chosen" if t == "Chime" else "", "wis") for t in "Bell,Birdsong,Chime,Clarinet,Harbor,Marimba,Old telephone,Piano,Rain,Songbird,Strings,Tide,Woodwind".split(",")], stop=FLOOR)
P["dark"] = title("Dark screen") + listing([one("Never"), one("At night", "Chosen", "wis"), one("Always")], stop=FLOOR)
P["blocked"] = title("Blocked numbers") + listing([one("(907) 555-0187", to="unblock"), one("(907) 555-0199", to="unblock")]) + corner("Add", "")
P["unblock"] = title("Unblock|(907) 555-0187?", 2) + words("Their calls and texts will reach this phone again.", top=FIRST + 32) + corner("Unblock", "blocked", "Cancel", "back")
P["city"] = title("Another city") + typed("Lis") + listing([two("Lisbon", "Portugal"), two("Lisburn", "United Kingdom"), two("Lisle", "Illinois")], top=208, stop=592) + KEYBOARD
P["info"] = title("Device info") + listing([two("Phone number", "(907) 555-0134", plain=True), two("Model", "Pixel 8a", plain=True), two("Semaphone", "1.0", plain=True), two("LineageOS", "24.0, December 23", plain=True), two("Serial number", "0A1B2C3D4E5F", plain=True), two("IMEI", "350000000000000", plain=True)], stop=FLOOR)
P["sim"] = title("SIM") + listing([one("Alaska Mobile", "On", "wis")]) + corner("Add", "")
P["reset"] = title("Reset") + listing([two("Reset connections", "Forgets Wi-Fi and Bluetooth"), two("Erase everything", "Before you give the phone away", to="erase")], stop=FLOOR)
# Settings: choices
P["wifi"] = title("Wi-Fi") + choices(group(row("Wi-Fi", "On")), group(row("Home", "Connected", to="saved")), group(row("Birch Street Cafe", bars=3, to="join"), row("Library", bars=2, to="join"), row("Neighbors", bars=1, to="join"), head="Nearby")) + corner("Add", "")
P["join"] = title("Birch Street Cafe") + typed("blueberry7", note="Couldn't join. Check the password.", kind="och") + corner("Join", "wifi", keys=True) + KEYBOARD
P["saved"] = title("Home") + '<div class="sb" style="top:114px">Connected, strong signal</div>' + choices(group(row("Join by itself", "On"), row("Show the password", "Off")), group(row("Forget this network", to="forget")), top=SUBTOP)
P["forget"] = title("Forget Home?") + words("The phone will need the password to join again.") + corner("Forget", "wifi", "Cancel", "back")
P["bt"] = title("Bluetooth") + choices(group(row("Bluetooth", "On")), group(row("Headphones", "Connected", to="phones"), row("Car", to="phones"), row("Kitchen speaker", to="phones"), head="Your devices")) + corner("Add", "btadd")
P["btadd"] = title("Add") + words("Turn the other device on and put it in pairing mode.") + listing([one("Soundcore Q20"), one("JBL Flip")], top=at(250, 266), stop=FLOOR) + '<div class="sb" style="top:{}px;color:var(--faint)">Looking for more</div>'.format(at(392, 432))
P["phones"] = title("Headphones") + '<div class="sb" style="top:114px">Connected, 80 percent charged</div>' + choices(group(row("Name", to="typename", note="Headphones")), group(row("Forget this device", to="forget")), top=SUBTOP) + corner("Disconnect", "")
P["mobile"] = title("Mobile") + choices(group(row("Mobile data", "On"), row("Hotspot", "Off", to="hotspot"), row("Roaming", "Off"), row("Airplane mode", "Off")), group(row("SIM", "Alaska Mobile", to="sim"), row("Data used", "2.1 GB", to="x")))
P["hotspot"] = title("Hotspot") + '<div class="sb" style="top:114px">One device connected</div>' + choices(group(row("Hotspot", "On", note="Turns off when nothing is connected.")), group(row("Name", to="typename", note="Semaphone"), row("Password", to="typename", note="maple-river-42")), top=SUBTOP)
P["calls"] = title("Calls") + choices(group(row("Voicemail", to="x"), row("Blocked numbers", "2", to="blocked"), row("Block unknown", "Off", note="Stops numbers not in Contacts.")), group(row("Wi-Fi calling", "On")))
P["sound"] = title("Sound") + choices(group(slide("Calls", 70), slide("Alarms", 55), slide("Music", 35)), group(row("Ringtone", "Chime", to="ringtone"), row("Sound for texts", "None", to="ringtone"), row("Vibrate for calls", "On")), group(row("Quiet", "Off", to="quiet"), row("Hearing", to="hearing")))
P["hearing"] = title("Hearing") + choices(group(row("Hearing aids", "None", to="x")), group(row("Captions", "Off"), row("One-ear sound", "Off", note="Both sides play in each ear.")))
P["display"] = title("Display") + choices(group(slide("Brightness", 60), row("Match the room", "On"), row("Dark screen", "At night", to="dark")), group(row("Larger text", at("Off", "On")), row("Magnifier", "Off"), row("Press and hold", "Short", to="x"), row("Turns off after", "1 minute", to="x")))
P["emergency"] = title("Emergency") + choices(group(row("Medical facts", to="x"), row("People to call", "2", to="x"), row("Emergency address", to="x")), group(row("Power button help", "On", note="Press it five times to call 911.")))
P["zone"] = title("Time zone") + choices(group(row("Automatic", note="Follows the phone network."), row("Lisbon", "Chosen")), group(row("Another city", to="city")))
P["battery"] = title("Battery") + '<div class="sb" style="top:114px">62 percent, in good health</div>' + choices(group(row("Battery saver", "Off")), top=SUBTOP)
P["storage"] = title("Storage") + '<div class="sb" style="top:114px">104 GB free</div>' + words("Photos and videos take 9 GB, apps take 6, and music takes 4.", top=193) + choices(group(row("Clear history", to="clear"), row("Clear text pictures", to="clear")), top=at(311, 345))
P["quiet"] = title("Quiet") + choices(group(row("Off", "Chosen"), row("For an hour"), row("Until morning", note="Favorites, alarms, and repeat calls ring.")), group(row("Morning starts", "7:00 AM", to="morning")))
P["quieton"] = title("Quiet") + choices(group(row("Off"), row("For an hour"), row("Until morning", "Chosen", note="Ends at 7:00 AM. Favorites, alarms, and repeat calls ring.")), group(row("Morning starts", "7:00 AM", to="morning")))
P["morning"] = title("Morning starts") + listing([one(t, "Chosen" if t == "7:00 AM" else "", "wis") for t in ["5:00 AM", "5:30 AM", "6:00 AM", "6:30 AM", "7:00 AM", "7:30 AM", "8:00 AM", "8:30 AM", "9:00 AM", "9:30 AM"]], stop=FLOOR)
# Questions and typing
P["clear"] = title("Clear history?") + words("This clears every text and the list of calls. Contacts and photos stay.", ("It can't be undone.", "och")) + corner("Clear", "storage", "Cancel", "back")
P["erase"] = title("Erase everything?", 2) + words("This erases every text, call, contact, photo, and app on the phone.", "Last backup: December 30.", "Setting it up again takes a computer with Semaphone's tool.", ("It can't be undone.", "och")) + corner("Erase", "", "Cancel", "back")
P["lisbon"] = title("Still in Lisbon?") + words("This phone seems to be somewhere else now. Its clock and alarms are still on Lisbon time.") + corner("Change", "zone", "Keep", "back")
P["report"] = title("Report a problem", 2) + typed("The alarm was quiet", note="This is public. Leave out names.") + corner("Send", "back", keys=True) + KEYBOARD
P["reportsend"] = P["report"].replace('<a class="yes "', '<a class="yes wait"').replace(">Send<", ">Sending...<")
P["leave"] = title("Leave without|saving?", 2) + words("What you changed on this page will be lost.", top=FIRST + 32) + corner("Leave", "contacts", "Cancel", "back")
