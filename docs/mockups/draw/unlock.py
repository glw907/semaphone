"""LineageOS's PIN page as a theme could draw it: python3 unlock.py OUT.html [check]"""
import sys

import gallery
from gallery import *

KEYS = 292  # where every keypad starts
EMERGENCY = 788
MARKS = (at(144, 166) + KEYS) // 2
LINE = MARKS + 30

gallery.CSS += (".ph{--pin:#625C55}.ph.night,.night .ph{--pin:#918D87}"
                ".mid .ti,.mid .sb{left:0;right:0;max-width:none;text-align:center}")


def marks(count):
    if not count:
        return ""
    width = 22 + (count - 1) * 30
    dots = "".join(f'<circle cx="{11 + k * 30}" cy="11" r="7" fill="var(--main)"/>' for k in range(count))
    return (f'<svg style="position:absolute;left:{205.5 - width / 2}px;top:{MARKS - 11}px" '
            f'width="{width}" height="22">{dots}</svg>')


def unlock(head, note="", typed=0):
    say = f'<div class="sb" style="top:114px">{note}</div>' if note else ""
    keys = grid([*"123456789", ERASE, "0", ("Enter", "font:28px/104px Mincho")], top=KEYS)
    line = f'<div class="fs" style="left:36px;right:36px;top:{LINE}px;height:2px;background:var(--pin)"></div>'
    emergency = (f'<a class="em" style="position:absolute;left:105px;width:201px;top:{EMERGENCY}px;'
                 'text-align:center;font:28px/48px Mincho;color:var(--main)">Emergency</a>')
    return f'<div class="mid">{title(head)}{say}</div>{line}{marks(typed)}{keys}{emergency}'


P["unlock"] = unlock("Enter your PIN")
P["unlocktyping"] = unlock("Enter your PIN", typed=4)
P["unlockwrong"] = unlock("Wrong PIN")
P["unlockfinger"] = unlock("Enter your PIN", "Too many tries with a finger.")
P["unlockwait"] = unlock("30 seconds", "Too many tries. Wait to try again.")
P["unlockrestart"] = unlock("Enter your PIN", "The phone was restarted.")

if __name__ == "__main__":
    pages = ("unlock=Ready;unlocktyping=Typing;unlock:n=Ready, at night;unlocktyping:n=Typing, at night;"
             "unlockwrong=A wrong PIN;unlockfinger=After too many finger tries;unlockwait=Too many wrong PINs;"
             "unlockrestart=After a restart")
    with open("check.js") as check:
        script = f"<script>{check.read()}</script>" if len(sys.argv) > 2 else ""
    write(sys.argv[1], sheet("The unlock page", "", pages), script)
