"""The call pages Geoff approved on 2027-01-01: ringing on a locked phone, and during a call.

phone.py OUT.html GROUP [check | pictures | try], where GROUP is locked, calls, or second. "try" puts a page that
works with the mouse above the locked group. draw.sh phone runs it for both text sizes.
"""
import json
import sys

import gallery
from gallery import *

# The middles of the line and the words, then the tops of the note and of "Decline and text".
TRACK, WORDS, NOTE, LINE = 812, 750, at(688, 686), at(618, 606)
# The line's two ends, its middle, and how far the diamond travels each way.
L, R, MID, END = 32, 379, 205.5, 162
# A note under "Sound" makes its group taller. The group moves up by this much, so that the later lines stay.
SOUND_NOTE = at(24, 29)

RULE = "M0 3.6C90 3.5 130 2.9 173.5 2.9S257 3.5 347 3.6V4.4C257 4.5 217 5.1 173.5 5.1S90 4.5 0 4.4Z"
GAP = "M14 36L36 14L58 36L36 58Z"
DIAMOND = ("M36.77 25.43Q41.26 30.74 46.57 35.23Q47.50 36.00 46.57 36.77Q41.26 41.26 36.77 46.57Q36.00 47.50 35.23 46.57"
           "Q30.74 41.26 25.43 36.77Q24.50 36.00 25.43 35.23Q30.74 30.74 35.23 25.43Q36.00 24.50 36.77 25.43Z")


def slider(pos=0, tapped=""):
    """The two words above the line, and the diamond at pos, from -1 (Decline) to 1 (Answer)."""
    x = MID + END * pos
    no, yes = pos <= 0 and tapped != "yes", pos >= 0 and tapped != "no"
    dim = lambda on: "" if on else ' style="opacity:.3"'
    side = ";left:auto;right:32px" if tapped == "yes" else ""
    note = {"yes": "Tap again to answer", "no": "Tap again to decline"}.get(tapped, "")
    return (f'<div class="sb say" style="top:{NOTE}px;color:var(--main){side}">{note}</div>'
            f'<div class="co" style="top:{WORDS-30}px"><a class="no "{dim(no)}>Decline</a><a class="yes "{dim(yes)}>Answer</a></div>'
            f'<svg class="tr" style="position:absolute;left:{L}px;top:{TRACK-4}px" width="{R-L}" height="8"><path d="{RULE}" fill="var(--thin)"/></svg>'
            f'<i class="hd" style="position:absolute;left:{x-36}px;top:{TRACK-36}px;width:72px;height:72px;touch-action:none">'
            f'<svg width="72" height="72"><path d="{GAP}" fill="var(--bg)"/><path d="{DIAMOND}" fill="var(--och)"/></svg></i>')


def lighter(html):
    """Draw "Decline and text" lighter than the two words under it."""
    size, pull = at((23, 1.8), (27.5, 2.1))
    return html.replace("Decline and text", f'<span style="display:inline-block;font-size:{size}px;font-weight:400;margin-left:-{pull}px">Decline and text</span>')


def locked(top, **k):
    return top + lighter(listing([one("Decline and text")], top=LINE, stop=LINE + 100)) + slider(**k)


def talking(name, sub, *g, up=0, lines=1):
    return (title(name, lines) + f'<div class="sb" style="top:{114 + 50 * (lines - 1)}px">{sub}</div>'
            + choices(*g, top=at(312, 300) - up) + corner("End", "ended"))


def most(mute="Off", first=None):
    """The three lines people use most, in the middle third of the screen."""
    return group(first or row("Speaker", "Off"), row("Mute", mute), row("Keypad", to="tones"))


anna = ringing("Anna", "Calling from Mobile")
P["locked"] = locked(anna)
P["sliding"] = locked(anna, pos=.55)
P["declining"] = locked(anna, pos=-1)
P["tapped"] = locked(anna, tapped="yes")
P["lockedlong"] = locked(ringing("Christopher|Vandenberg", "Calling from Work", 48))
P["ring"] = lighter(P["ring"])

rare = group(row("Hold", "Off"), row("Add a call", to="call"))
P["talking"] = talking("Anna", "Mobile, 4:12", most(), rare)
P["talklong"] = talking("Christopher|Vandenberg", "Work, 4:12", most("On"), rare, lines=2)
P["two"] = talking("Sam Ortiz", "Mobile, 0:42", most(), group(row("Switch to Anna", note="On hold")))
P["held"] = talking("Anna", '<span class="och">On hold</span>', most(),
                    group(row("Hold", "On", note="Turn this off to talk to Anna."), row("Add a call", to="call")))
P["soundline"] = talking("Anna", "Mobile, 4:12", most(first=row("Sound", to="soundlist", note="Headphones")), rare, up=SOUND_NOTE)
P["secondends"] = lighter(P["second"].replace("Answering puts Anna on hold.", "Answering ends your call with Anna."))
P["soundlist"] = title("Sound") + choices(group(row("Headphones", "Chosen"), row("At your ear"), row("Speaker")))

GROUPS = {
    "locked": ("A call on a locked phone", "", "locked=Locked;sliding=Sliding to Answer;declining=Let go here to decline;tapped=After one tap on Answer;lockedlong=A long name;locked:n=At night;ring=Unlocked, to match"),
    "calls": ("During a call", "", "talking=During a call;two=Two calls;held=The other person hung up;soundline=With headphones on;talklong=A long name, muted;talking:n=At night"),
    "second": ("A second call, and the sound", "", "secondends=A second call, if the carrier can’t hold;soundlist=Choosing the sound"),
}

TRY_CSS = "<style>#try{display:flex;gap:64px}#try .ph{transform:none;border-radius:40px;flex:none;user-select:none;cursor:default}#try .hd{cursor:grab}#try .co a{cursor:pointer}</style>"
TRY_JS = """
const ph=document.querySelector('#try .ph'),q=s=>ph.querySelector(s),hd=q('.hd'),say=q('.say'),no=q('.no'),yes=q('.yes'),sub=q('.sb:not(.say)'),was=sub.textContent;
let x0=null,p=0,armed='',timer;const M=205.5,E=162;
function put(v){p=Math.max(-1,Math.min(1,v));const x=M+E*p;hd.style.left=x-36+'px';no.style.opacity=p>.08?1-.7*Math.min(1,p*2):1;yes.style.opacity=p<-.08?1-.7*Math.min(1,-p*2):1}
function calm(){armed='';say.textContent='';put(0)}
function done(w){clearTimeout(timer);calm();sub.textContent=w=='yes'?'You answered':'You declined';[no,yes,hd,q('.tr'),q('.li')].forEach(n=>n.style.visibility='hidden');setTimeout(()=>{sub.textContent=was;[no,yes,hd,q('.tr'),q('.li')].forEach(n=>n.style.visibility='')},1800)}
hd.onpointerdown=e=>{hd.setPointerCapture(e.pointerId);x0=e.clientX;clearTimeout(timer);armed='';say.textContent=''};
hd.onpointermove=e=>{if(x0!==null)put((e.clientX-x0)/E)};
hd.onpointerup=hd.onpointercancel=()=>{x0=null;Math.abs(p)>.93?done(p>0?'yes':'no'):put(0)};
function tap(w){if(armed==w)return done(w);clearTimeout(timer);armed=w;say.textContent=w=='yes'?'Tap again to answer':'Tap again to decline';say.style.left=w=='yes'?'auto':'32px';say.style.right=w=='yes'?'32px':'auto';yes.style.opacity=w=='yes'?1:.3;no.style.opacity=w=='no'?1:.3;timer=setTimeout(calm,4000)}
yes.onclick=()=>tap('yes');no.onclick=()=>tap('no');
document.querySelector('#nt').onclick=()=>ph.classList.toggle('night');
"""

if __name__ == "__main__":
    out, which, mode = sys.argv[1:4]
    pages = sheet(*GROUPS[which])
    if mode == "check":
        data = json.dumps({k: finish(v) for k, v in P.items()}).replace("</", "<\\/")
        gallery.write(out, f"<div id=live>{frame(P['first'])}<div>{SIDE}</div></div>" + pages,
                      f"<script>const PAGES={data};{open('live.js').read()}</script><script>{open('check.js').read()}</script>")
    elif mode == "try":
        words = ("<h1>A call on a locked phone</h1><p class=in>Try it with the mouse. Slide the diamond to a word and let go, or tap a word "
                 "twice. Let go early and the diamond goes back.</p><button id=nt>Switch between day and night</button>")
        gallery.write(out, f"{TRY_CSS}<div id=try>{frame(P['locked'])}<div>{words}</div></div>" + pages, f"<script>{TRY_JS}</script>")
    else:
        gallery.write(out, pages, "")
