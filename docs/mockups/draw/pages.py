"""Every Semaphone page, drawn from pieces.py. All names and numbers are made up."""
from pieces import *

# The first screen
APPS = [("Phone", "phone"), ("Messages", "messages"), ("Music", ""), ("Camera", "")]
def first(time, day, dot=True, lines=(), date="December 30"):
    """The first screen. Lines name what is still running or soon to start, each with its page and color."""
    s = '<div class="fs" style="right:32px;top:16px;font:20px/30px Zen;color:var(--second)">62%</div>' \
        f'<div class="fs" style="left:28px;top:72px;font:144px/170px Mincho;letter-spacing:-2px">{time}</div>' \
        f'<div class="fs" style="left:32px;top:228px;font:25px/35px Zen;color:var(--second)">{day}<br>{date}</div>'
    for k, (text, to, kind) in enumerate(lines):
        s += f'<a class="fs ln {kind}" style="left:32px;right:0;top:{306+48*k}px;font:500 25px/48px Zen"{go(to)}>{e(text)}</a>'
    for k, (a, t) in enumerate(APPS):
        s += f'<a class="fs ap" style="left:30px;top:{500+72*k}px"{go(t)}>{a}{"<i class=dot></i>" if dot and a == "Messages" else ""}</a>'
    return s
MORE = '<a class="fs mr" style="left:32px;top:{}px"{}>More</a>'
P["first"] = f'<div class="up">{first("2:29", "Wednesday afternoon")}</div>' + MORE.format(802, go("more"))
P["firstq"] = f'<div class="up">{first("9:40", "Wednesday night", False, [("Quiet until 7:00 AM", "quieton", "wis")])}</div>' + MORE.format(802, go("more"))
P["firstcall"] = f'<div class="up">{first("2:33", "Wednesday afternoon", lines=[("In a call with Anna", "talking", "wis")])}</div>' + MORE.format(802, go("more"))
P["firstring"] = f'<div class="up">{first("2:29", "Wednesday afternoon", lines=[("Anna is calling", "ring", "och")])}</div>' + MORE.format(802, go("more"))
P["firstday"] = f'<div class="up">{first("8:41", "Monday morning", False, [("Dentist at 9:30 AM", "event", "och"), ("Timer until 8:50 AM", "timer", "wis"), ("Playing Slow River", "playing", "wis")], "January 4")}</div>' + MORE.format(802, go("more"))
def more(names, cut=False):
    return MORE.format(54, "") + "".join(f'<a class="fs" style="left:31px;top:{154+64*k}px;font:30px/64px Mincho"{go(t)}>{n}</a>' for k, (n, t) in enumerate(names)) + (arrow(154 + 64 * len(names) + 6) if cut else "")
P["more"] = more([("Airline", ""), ("Bank", ""), ("Calculator", ""), ("Calendar", ""), ("Clock", ""), ("Contacts", "contacts"), ("Maps", ""), ("Notes", ""), ("Photos", ""), ("Settings", "settings")])
P["morelong"] = more([(n, "") for n in "Airline,Authenticator,Bank,Calculator,Calendar,Chat,Clock,Contacts,Mail,Maps,Notes".split(",")], True)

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
    return title(name, lines) + listing(list(ways), top=FIRST - 28 + 50 * (lines - 1)) + corner("Edit" if edit else "Add", "edit" if edit else "edit")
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
    s = f'<div class="big" style="top:54px;{"" if size == 60 else "font-size:40px;line-height:50px;top:58px"}">{"<br>".join(n)}</div>'
    y = (54 + 76 * len(n)) if size == 60 else 58 + 50 * len(n)
    return s + f'<div class="sb" style="top:{y+4}px">{line}</div>'
P["ring"] = ringing("Anna", "Calling from Mobile") + listing([one("Decline and text", to="write2")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
P["ringlong"] = ringing("Christopher|Vandenberg", "Calling from Work") + listing([one("Decline and text")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
P["ringunk"] = ringing("(907) 555-0199", "Not in Contacts. Anchorage, Alaska", 40) + listing([one("Decline and text")], top=660, stop=760) + corner("Answer", "talking", "Decline", "back")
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
P["reportsend"] = P["report"].replace('<a class="yes "', '<a class="yes wait"').replace(">Send<", ">Sending…<")
P["leave"] = title("Leave without|saving?", 2) + words("What you changed on this page will be lost.", top=FIRST + 32) + corner("Leave", "contacts", "Cancel", "back")
