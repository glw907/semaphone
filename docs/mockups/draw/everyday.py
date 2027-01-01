"""Pages for the situations and apps the first round left out. All names and numbers are made up."""
from pages import *

GRAY = "color:var(--second)"
def soft(name, right="", note=""):
    """A line that can't be used now: lighter, no arrow, and a note that says why."""
    return f'<div class="ro"><b style="font-weight:400;color:var(--faint)">{e(name)}</b>{c(right, "ri")}</div><div class="nt">{e(note)}</div>'
def part(y, n):
    """How far along something is. It is thinner than a slider, because a finger can't move it."""
    return f'<div class="fs" style="left:32px;right:32px;top:{y}px;height:2px;background:var(--hair)"><i style="display:block;width:{n}%;height:2px;background:var(--main)"></i></div>'
def grid(keys, cols=3, top=230, high=104, size=44):
    return f'<div class="key" style="top:{top}px;grid-template-columns:repeat({cols},1fr);font:{size}px/{high}px Mincho">' + "".join(f'<a style="height:{high}px;{x}">{e(t)}</a>' for t, x in [(k, "") if isinstance(k, str) else k for k in keys]) + "</div>"
def big(text, y=150, size=60):
    return f'<div class="big" style="top:{y}px;font-size:{size}px">{e(text)}</div>'
def under(text, y, kind=""):
    return f'<div class="sb {kind}" style="top:{y}px">{e(text)}</div>'
ERASE = ("Undo", "font:28px/104px Mincho")

# Clock
P["clock"] = title("Clock") + listing([two("Alarms", "Next", "tomorrow at 7:00 AM", to="alarms"), two("Timer", "Not running", to="timer"), two("Stopwatch", "Not running"), two("Other cities", "Lisbon,", "11:29 PM")], stop=FLOOR)
P["alarms"] = title("Alarms") + listing([two("7:00 AM", "On,", "weekdays", "wis", "alarm"), two("8:30 AM", "Off,", "Saturday and Sunday", to="alarm"), two("2:15 PM", "Off,", "once", to="alarm")]) + corner("Add", "time")
P["alarm"] = title("7:00 AM") + choices(group(row("Alarm", "On")), group(row("Time", "7:00 AM", to="time"), row("Repeats", "Weekdays", to="repeats"), row("Sound", "Chime", to="ringtone")), group(row("Delete this alarm", to="delalarm")))
def clock(name, time, half, says, kind="", save=""):
    """Picking a time. One word turns between AM and PM, and the line below says the same thing in words."""
    return (title(name) + big(time, 142) + f'<a class="fs" style="right:0;top:142px;width:110px;padding-right:32px;text-align:right;font:28px/76px Zen" data-half="1">{half}</a>'
            + under(says, 228, kind) + grid([*"123456789", "", "0", ERASE], top=270) + (corner("Save", save) if save else ""))
P["time"] = clock("Time", "7:30", "AM", "In the morning", save="alarm")
P["starts"] = clock("Starts", "9:30", "AM", "In the morning", save="newevent")
P["ends"] = clock("Ends", "8:30", "AM", "That's before it starts.", "och")
P["repeats"] = title("Repeats") + listing([one(d, "On" if k < 5 else "Off", "wis" if k < 5 else "") for k, d in enumerate(["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"])], stop=FLOOR)
P["delalarm"] = title("Delete this alarm?", 2) + words("7:00 AM on weekdays.") + corner("Delete", "alarms", "Cancel", "back")
P["alarmring"] = big("7:00", 120, 144).replace('class="big"', 'class="big" data-big') + under("Wednesday morning", 300) + listing([one("Snooze for 10 minutes")], top=660, stop=760) + corner("Stop", "back")
P["timer"] = title("Timer") + big("8:42", 142) + under("Ends at 2:38 PM", 228) + part(280, 42) + choices(group(row("Stop the timer")), top=306) + corner("Pause", "")

# Calendar
P["calendar"] = title("Calendar") + listing([one("Choose a day", to="month"), two("Dentist", "Monday", "at 9:30 AM", to="event"), two("Rosa's birthday", "Tuesday", "all day"), two("Choir practice", "Thursday", "at 7:00 PM"), two("Ferry to Haines", "Friday, January 15", "at 6:15 AM"), two("Kindergarten open house|and ice cream social", "Wednesday, January 20", "at 6:30 PM", to="eventlong")]) + corner("Add", "newevent")
CIRCLE = "font-weight:500;background:radial-gradient(circle at 50% 48%,transparent 21px,var(--wis) 21.6px,var(--wis) 23px,transparent 23.6px)"
def days(blank, last, top, busy=(), today=0, chosen=0):
    """A month of days. Busy ones are dark and heavy, today is underlined, and the chosen one is circled."""
    look = lambda d: f"font:{500 if d in busy or d == today else 400} 23px/62px Zen;" + ("" if d in busy or d in (today, chosen) else GRAY + ";") \
        + ("text-decoration:underline;text-underline-offset:6px;text-decoration-thickness:1.5px;" if d == today else "") + (CIRCLE if d == chosen else "")
    return grid([""] * blank + [(str(d), look(d)) for d in range(1, last + 1)], 7, top, 62)
P["month"] = (title("December") + grid([(d, "font:20px/48px Zen;" + GRAY) for d in "SMTWTFS"], 7, 130, 48) + days(2, 31, 184, {30, 31}, today=30)
              + title("January").replace('class="ti "', 'class="ti " style="top:516px"') + days(5, 23, 592, {4, 5, 7, 15, 20}, chosen=4) + arrow(848))
P["event"] = title("Dentist") + listing([two("When", "Monday, January 4", "at 9:30 AM", plain=True), two("Where", "Harbor Dental", plain=True), two("Reminder", "An hour before", plain=True)]) + corner("Edit", "editevent")
P["eventlong"] = title("Kindergarten|open house and|ice cream social", 3) + listing([two("When", "Wednesday, January 20", "at 6:30 PM", plain=True), two("Where", "Harborview School", plain=True), two("Reminder", "A day before", plain=True)], top=FIRST - 28 + 100) + corner("Edit", "editevent")
P["editevent"] = title("Edit") + choices(group(row("Name", to="typename", note="Dentist"), row("Where", to="typename", note="Harbor Dental")), group(row("Day", "January 4", to="month"), row("Starts", "9:30 AM", to="starts"), row("Ends", "10:30 AM", to="ends")), group(row("Reminder", "An hour before", to="x")), group(row("Delete this event", to="x")))
P["newevent"] = title("Add") + choices(group(row("Name", to="typename", note="Give it a name first.", mark="och"), row("Where", to="typename", note="Harbor Dental")), group(row("Day", "January 4", to="month"), row("Starts", "9:30 AM", to="starts"), row("Ends", "10:30 AM", to="ends")), group(row("Reminder", "An hour before", to="x"))) + corner("Save", "calendar")

# Notes, and anything long to read
P["notes"] = title("Notes") + listing([two("Groceries", "Oats, coffee, lemons, dish…", to="note"), two("Porch paint", "Two gallons, satin, color 4…", to="note"), two("Books to find", "The one about tides that…", to="note")]) + corner("Add", "noteedit")
LONG = ["Two gallons, satin. The color is 4417, and the store on Fifth keeps the formula under our name.", "Scrape the north rail first. It peeled last year because it was damp, so wait for two dry days.", "Marcus has the long ladder until Sunday."]
P["note"] = title("Porch paint") + words(*LONG) + choices(group(row("Delete this note", to="delnote")), top=at(520, 640)) + corner("Edit", "noteedit")
P["delnote"] = title("Delete this note?", 2) + words("“Porch paint” goes from this phone.", ("It can't be undone.", "och")) + corner("Delete", "notes", "Cancel", "back")
P["noteedit"] = title("Porch paint") + f'<div class="wo" style="top:152px"><p>{e(LONG[0])}</p><p>Scrape the north rail first. It peeled last year<i class="cur"></i></p></div>' + corner("Save", "back", keys=True) + KEYBOARD

# Pictures and sound
TONES = ["#8b9aa0", "#b49a7c", "#6f7f6a", "#a98f8a", "#5f6b78", "#c0ab8b", "#7d8a72", "#94858f", "#a7a08f", "#6d7480", "#b08e78", "#88938c"]
P["photos"] = title("Photos") + '<div class="fs" style="left:0;right:0;top:142px;display:grid;grid-template-columns:repeat(3,1fr);gap:3px">' + "".join(f'<a data-go="photo" style="height:135px;background:{t}"></a>' for t in TONES + TONES[:3]) + "</div>" + arrow(848)
P["photo"] = title("Sunday") + f'<div class="fs" style="left:0;right:0;top:142px;height:548px;background:linear-gradient({TONES[0]},{TONES[5]} 60%,{TONES[2]})"></div>' + choices(group(row("Delete this photo", to="delphoto")), top=703) + corner("Send", "write")
P["delphoto"] = title("Delete this photo?", 2) + words("It goes from this phone. Copies you sent stay where they are.", ("It can't be undone.", "och")) + corner("Delete", "photos", "Cancel", "back")
P["camera"] = f'<div class="fs" style="left:0;right:0;top:56px;height:{at(486, 450)}px;background:linear-gradient({TONES[4]},{TONES[1]})"></div>' + choices(group(row("Photo", "Chosen"), row("Video")), group(row("Facing you", "Off")), top=at(553, 517)) + corner("Take", "")
P["playing"] = title("Slow River") + under("The Harbor Band", 112) + part(190, 38) + under("1:24", 204) + '<div class="sb" style="left:auto;right:32px;top:204px">3:41</div>' + choices(group(row("Skip this song"), row("Start it again")), group(row("Repeat", "Off"), row("Mix the order", "Off"), slide("Volume", 35)), top=270) + corner("Pause", "")
P["sums"] = big("1,284.50", 92) + under("428 + 856.50", 176) + grid(["7", "8", "9", "÷", "4", "5", "6", "×", "1", "2", "3", "−", "0", ".", "=", "+", ("Clear", "font:28px/104px Mincho"), "(", ")", ("Undo", "font:28px/104px Mincho;margin-left:-6px")], 4, 290)

# Waiting, can't, and failed
P["joining"] = title("Wi-Fi") + choices(group(row("Wi-Fi", "On")), group(row("Home", "Joining…")), group(row("Birch Street Cafe", bars=3, to="x"), row("Library", bars=2, to="x"), head="Nearby")) + corner("Add", "")
P["update"] = title("Update") + words("Downloading, 40 percent. You can keep using the phone.") + part(at(250, 274), 40) + choices(group(row("Stop the download")), top=at(276, 300))
P["cant"] = title("Anna") + '<div class="sb" style="top:114px">Mobile, 4:12</div>' + choices(group(row("Speaker", "On"), row("Mute", "Off"), soft("Hold", note="This carrier can't hold calls.")), group(row("Keypad", to="keypad"), soft("Add a call", note="Wi-Fi calls take one person at a time.")), top=SUBTOP) + corner("End", "back")
def pic(t): return f'<div class="t mine" style="width:220px;height:150px;border-radius:12px;background:{t}"></div>'
P["chatfail"] = title("Anna") + talk(turn("", "Here's the ladder, it's the tall one", mine=True) + pic(TONES[1]) + when("Today at 2:40 PM") + turn("", "Your code is 482 913", "harbordental.example") + turn("", "On my way", mine=True) + '<div class="och" style="margin:-16px 0 10px;text-align:right;font:500 20px/30px Zen">Not sent</div>', ghost="Write")
P["thistext"] = title("This text") + choices(group(row("Copy all of it"), row("Copy the code", "Copied", note="482 913"), row("Open the link", to="x", note="harbordental.example")), group(row("Delete this text", to="deltext")))
P["notsent"] = title("Send it again?") + words("“On my way” didn't reach Anna. The phone had no signal.") + corner("Send", "chat", "Cancel", "back")
P["pin"] = title("PIN") + big("● ● ●", 142).replace("60px", "28px").replace("top:142px", "top:118px") + under("That's not it. Try again.", 196, "och") + grid([*"123456789", "", "0", ERASE], top=250) 

for a, t in [("Calculator", "sums"), ("Calendar", "calendar"), ("Clock", "clock"), ("Notes", "notes"), ("Photos", "photos")]:
    P["more"] = P["more"].replace(f">{a}</a>", f"{go(t)}>{a}</a>")
for a, t in [("Music", "playing"), ("Camera", "camera")]:
    for k in ("first", "firstq", "firstcall", "firstring", "firstday"): P[k] = P[k].replace(f">{a}</a>", f"{go(t)}>{a}</a>")

G2 = [("Clock", "Picking a time uses the same keypad as a call.", "clock=Clock;alarms=Alarms;alarm=An alarm;time=Picking a time;repeats=Choosing several;delalarm=Delete an alarm;alarmring=An alarm ringing;timer=A timer running"),
 ("Calendar and Notes", "One page picks a day, whether you’re looking or adding.", "calendar=Calendar;month=Choosing a day;event=An event;editevent=Edit an event;newevent=A form with something missing;ends=A time that can’t be right;eventlong=A long name;notes=Notes;note=Something long to read;noteedit=Writing something long;delnote=Delete a note"),
 ("Pictures, music, and sums", "", "photos=Photos;photo=One photo;delphoto=Delete a photo;camera=Camera;playing=Music playing;sums=Calculator"),
 ("Waiting, can’t, and didn’t work", "The line you tapped says what happened. Nothing pops up over the page.", "joining=Waiting on a line;update=Waiting with a known end;cant=Lines that can’t be used now;chatfail=A text that wasn’t sent;notsent=Sending it again;thistext=Tapping a text;pin=A wrong PIN"),
 ("At night", "", "alarms:n=Alarms;month:n=Choosing a day;photo:n=One photo;playing:n=Music playing;newevent:n=A form")]
