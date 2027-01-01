"""Lay out every page. draw.sh runs it: gallery.py OUT.html [check | pictures]."""
import json, sys
from everyday import *
G = [("The first screen", "", "first=First screen;firstday=A reminder;firstlong=A reminder with a long name;firstcall=Away from a call;firsttimer=A timer running;firstq:n=Quiet is on;firstcity=A city chosen by hand;more=More;more:n=More at night;moretwelve=More, with twelve apps;morelong=More, with a longer list"),
 ("Lists", "Every line does the same kind of thing, so thin lines run evenly down the page.", "phone=Phone;messages=Messages;contacts=Contacts;settings=Settings;el=A person;sam=A person, no texts yet;unk=Someone not in Contacts;allcalls=All calls;this=This phone;lock=Lock;ringtone=Ringtone;dark=Dark screen;morning=Morning starts;blocked=Blocked numbers;info=Device info;sim=SIM;reset=Reset;phone:n=Phone at night;messages:n=Messages at night;settings:n=Settings at night"),
 ("Choices", "The lines do different things, so space groups them. An arrow marks a line that opens another page.", "sound=Sound;display=Display;wifi=Wi-Fi;saved=A Wi-Fi network;bt=Bluetooth;phones=A Bluetooth device;mobile=Mobile;hotspot=Hotspot;calls=Calls;emergency=Emergency;hearing=Hearing;battery=Battery;storage=Storage;zone=Time zone;quiet=Quiet, off;quieton=Quiet, on;edit=Edit a person;newperson=Add a person;thisgroup=A group;talking=During a call;sound:n=Sound at night;talking:n=During a call, at night"),
 ("Questions", "No is at the bottom left and yes is at the bottom right.", "forget=Forget a network;delete=Delete a person;clear=Clear history;erase=Erase everything;lisbon=After a trip;failed=A call that failed;unblock=Unblock a number;leave=Leaving with changes;ring=A call comes in;ringlong=A long name;ringunk=Not in Contacts;second=A second call;clear:n=Clear history at night;ring:n=A call at night"),
 ("Typing", "Nothing you type takes effect until you tap the word above the keyboard.", "join=Wi-Fi password;typename=A name;report=Report a problem;chatkeys=A message;chatlong=A longer message;reportsend=Waiting after a tap;find=Finding a name;none=Nobody found;city=Choose a city;call=Call;write=Write;keypad=Keypad;keypad2=Keypad, dialing;tones=Keypad, during a call;join:n=Wi-Fi password at night"),
 ("Conversations and the rest", "", "chat=A conversation;group=A group conversation;chat:n=A conversation at night;btadd=Add a Bluetooth device;write2=Decline and text;voicemail=Calling voicemail;messages0=Messages, empty;phone0=Phone, empty")]
# The pages where the larger size changes most. draw.sh draws them with SIZE=large.
LARGER = [("Larger text", "The same pages with Larger text on. Each page keeps its shape, and lists show fewer lines.",
           "firstday=First screen;more=More;display=Display;phone=Phone;messages=Messages;chat=A conversation;quiet=Quiet, off;talking=During a call;firstq:n=Quiet is on")]
SIDE = """<h1>Semaphone, every page</h1><p class=in>This phone works. Tap anything, scroll the lists, swipe up on the first screen, and use the back and home buttons. A few words lead nowhere, because their pages aren’t drawn.</p>
<p class=in><button data-do=ring>Make a call come in</button><button data-do=night>Switch between day and night</button><button data-do=slow>Slow the movement down</button></p>
<h2 class=s>What a person learns once</h2><ol class=in><li>The word you tap becomes the title of the page you land on.</li><li>The one main thing to do is a word at the bottom right. When there’s a question, no is at the bottom left.</li><li>Thin lines mean the whole page is one list. Space means the page holds different choices.</li><li>Purple means on or chosen. Ochre means it needs you.</li><li>A small arrow at the side of a list means there’s more. An arrow at the end of a line means it opens a page.</li><li>A choice takes effect when you tap it. Typed words wait for the word at the bottom right.</li><li>Back always returns you to the same place.</li></ol>
<h2 class=s>How it moves</h2><ol class=in><li>Whatever you tap changes with one short, soft fade.</li><li>Only what a finger can push travels: a list, and the word More on its way up to its page.</li><li>Nothing else moves.</li></ol>"""
EXTRA = """.dot{display:inline-block;width:10px;height:10px;border-radius:50%;background:var(--och);margin-left:14px;vertical-align:7px}.bt,.da{color:var(--second)}.und{position:absolute;left:32px;top:97px;width:73.5px;height:1px;background:var(--thin);transform-origin:left}
#live .pg[data-page^=first],#live .pg[data-page=more]{touch-action:none}
figcaption{min-height:44px}#live{display:flex;gap:64px;align-items:flex-start}#live .ph{transform:none;border-radius:40px;flex:none;user-select:none;touch-action:manipulation}#live a,#live [data-go],#live [data-flip]{cursor:pointer}
.press{background:color-mix(in srgb,var(--thin) 20%,transparent)}.pg.old{z-index:0}.nav,.nb,.cam{z-index:5}button{font:18px/1.4 Zen;color:#fff;background:none;border:0;border-bottom:1px solid #c9c3bb;padding:6px 0;margin:0 28px 10px 0;cursor:pointer}
h2.s{font-size:26px;margin:26px 0 6px}ol.in{padding-left:24px}ol li{margin:0 0 6px}"""


def sheet(title, note, keys):
    """One group of pages with its heading."""
    figures = ""
    for entry in keys.split(";"):
        key, caption = entry.split("=")
        figures += shot(key.split(":")[0], caption, "", key.endswith(":n"))
    return f"<h2>{title}</h2><p class=in>{note}</p><section>{figures}</section>"


# A conversation opens at its newest message.
NEWEST = '<script>document.querySelectorAll(".cv").forEach(c => c.scrollTop = c.scrollHeight)</script>'


def write(path, body, script=""):
    head = f"<!doctype html><meta charset=utf-8><title>Semaphone</title><style>{CSS}{EXTRA}</style>"
    with open(path, "w") as out:
        out.write(f"{head}<main>{body}</main>{script}")


if __name__ == "__main__":
    out, mode = sys.argv[1], sys.argv[2] if len(sys.argv) > 2 else ""
    groups = LARGER if LARGE and mode == "pictures" else G + G2
    sheets = [sheet(*group) for group in groups]
    if mode == "pictures":
        for (title, _, _), body in zip(groups, sheets):
            name = title.split(",")[0].lower().replace(" ", "-").replace("\u2019", "")
            write(out.replace(".html", f"-{name}.html"), body, NEWEST)
    else:
        pages = json.dumps({k: finish(v) for k, v in P.items()}).replace("</", "<\\/")
        script = f"<script>const PAGES={pages};{open('live.js').read()}</script>"
        if mode == "check":
            script += f"<script>{open('check.js').read()}</script>"
        phone = f"<div id=live>{frame(P['first'])}<div>{SIDE}</div></div>"
        write(out, phone + "".join(sheets), script)
