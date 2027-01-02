"""The pieces every Semaphone page is drawn from. All names and numbers are made up."""
import html
import os
import re

from ink import INK

FIRST = 170     # the middle of the first line of every page's content
CORNER = 812    # the middle of the corner words
KEYS = 600      # the top of the keyboard
STOP = 742      # where a list stops above a corner word
FLOOR = 862     # where a list stops on a page with no corner word
SUBTOP = 181 if os.environ.get("SIZE") == "large" else 186    # where choices start under a gray line below the title
LARGE = os.environ.get("SIZE") == "large"  # draw every page with Larger text on
e = html.escape
P = {}


def at(normal, large):
    """Pick a measure for the text size being drawn."""
    return large if LARGE else normal


def grow(s):
    """Enlarge the sizes written on a page's pieces. Shippori Mincho, used for titles and keys, keeps its size."""
    bigger = {"20": "24", "23": "27.5", "25": "30", "28": "34"}
    return re.sub(r"(font(?:-size)?:(?:[45]00 )?)(20|23|25|28)px(?![^;\"]*Mincho)", lambda m: f"{m[1]}{bigger[m[2]]}px", s)


def curl(s):
    """Use the typographer's apostrophe, as the apps do."""
    return re.sub(r"(?<=[A-Za-z])(?:'|&#x27;)(?=[a-z])", "\u2019", s)


def start(text, face):
    """Text moved left by its first letter's blank space, so that the letter's shape starts on the margin."""
    return f'<span style="margin-left:{-INK[face].get(html.unescape(text)[0], (0,))[0] / 1000}em">{text}</span>'


def stop(text, face):
    """Text moved right by its last letter's blank space, so that the letter's shape ends on the margin."""
    return f'<span style="margin-right:{-INK[face].get(text[-1], (0, 0))[1] / 1000}em">{text}</span>'


def trim(s):
    """Set every title, name, note, and corner word by ink, as the first screen is."""
    def each(pattern, move, face):
        def line(m):
            f = face(m[1]) if callable(face) else face
            return m[1] + "<br>".join(move(t, f) if t else t for t in m[2].split("<br>"))
        return lambda s: re.sub(pattern, line, s)
    words = r"((?:[^<]|<br>)+)"
    for step in (
        each(r'(<h3 class="ti[^>]*>)' + words, start, "Mincho"),
        each(r'(<div class="big"[^>]*>)' + words, start, "Mincho"),
        each(r'(<a class="no[^>]*>)' + words, start, "Mincho"),
        each(r'(<a class="yes[^>]*>)' + words, stop, "Mincho"),
        each(r"(<b(?: [^>]*)?>)" + words, start, lambda tag: "Zen400" if "pl " in tag or "400" in tag else "Zen500"),
        each(r'(<(?:h4|div class="nt[^>]*|div class="sb[^>]*|div class="tn[^>]*)>)' + words, start, "Zen400"),
        each(r"(<(?:q|p)><span class=\"[^\"]*\">|<q>)" + words, start, "Zen400"),
        each(r'(<span class="ri[^>]*>)' + words, stop, "Zen400"),
    ):
        s = step(s)
    # A colon between digits sits low in the serif, so it is raised to their middle.
    return re.sub(r'(<(?:h3 class="ti|div class="big)[^>]*>.*?)(?=</(?:h3|div)>)',
                  lambda m: re.sub(r"(?<=\d):(?=\d)", '<span style="position:relative;top:-.131em">:</span>', m[1]), s)


def finish(s):
    return trim(curl(s))


def go(to):
    return f' data-go="{to}"' if to else ""


def c(text, kind=""):
    return f'<span class="{kind}">{e(text)}</span>' if text else ""


def wide(text):
    """Roughly how wide a title is at 48. The page check measures the real width."""
    return sum(14 if ch in "iljtfrI.,:;!’' ()" else 40 if ch in "mwMWGOQDH" else 27 for ch in text)


def title(text, lines=1, to=""):
    """The page's title. With a page to open, the whole line opens it and an arrow sits in the margin."""
    small = "small" if lines > 1 or wide(text) > 347 else ""
    return (f'<h3 class="ti {small}">{"<br>".join(e(t) for t in text.split("|"))}</h3>'
            + (f'<a class="tl"{go(to)}>{OPENS}</a>' if to else ""))


def corner(yes="", to="", no="", back="", keys=False, kind=""):
    """The corner words. A kind of "wait" is a gray word, and "later" one that shows once it can do something."""
    y = KEYS - 42 if keys else CORNER
    s = f'<div class="co" style="top:{y-30}px">'
    if no:
        s += f'<a class="no {kind}"{go(back)}>{e(no)}</a>'
    return s + (f'<a class="yes {kind}"{go(to)}>{e(yes).replace("…", "...")}</a>' if yes else "") + "</div>"


def arrow(y, up=False):
    d = "M1 7l6-6 6 6" if up else "M1 1l6 6 6-6"
    return f'<svg class="mo" style="top:{y}px" width="14" height="8"><path d="{d}" fill="none" stroke="var(--thin)" stroke-width="1.6"/></svg>'


OPENS = '<svg class="op" width="8" height="14"><path d="M1 1l6 6-6 6" fill="none" stroke="var(--thin)" stroke-width="1.6"/></svg>'
BARS = lambda n: '<svg class="bars" width="26" height="18">' + "".join(
    f'<rect x="{k*7}" y="{14-k*4}" width="4" height="{4+k*4}" fill="var(--second)" opacity="{1 if k < n else .28}"/>' for k in range(4)) + "</svg>"


def _keyboard():
    """FUTO Keyboard, with only what its theme file can change: colors, typeface, and no key borders."""
    icon = ('<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" '
            'stroke-linecap="round" stroke-linejoin="round"><path d="{}"/></svg>')
    shift = icon.format("M12 5l7 7h-4v6H9v-6H5z")
    erase = icon.format("M9 6h11v12H9l-5-6zM12 10l4 4M16 10l-4 4")
    speak = icon.format("M12 4a2.5 2.5 0 0 1 2.5 2.5v5a2.5 2.5 0 0 1-5 0v-5A2.5 2.5 0 0 1 12 4zM6.5 11.5a5.5 5.5 0 0 0 11 0M12 17v3")
    enter = icon.format("M19 6v6H6M9.5 8.5L6 12l3.5 3.5")
    rows = [[(k, 1) for k in "qwertyuiop"], [(k, 1) for k in "asdfghjkl"],
            [(shift, 1.5)] + [(k, 1) for k in "zxcvbnm"] + [(erase, 1.5)],
            [("123", 1.5), (speak, 1), (",", 1), ('<i class="sp"></i>', 4), (".", 1), (enter, 1.5)]]
    lines = "".join('<div class="kr">' + "".join(
        f'<span class="{"ks" if k == "123" or k.startswith("<svg") else ""}" style="width:{w * 10}%">{k}</span>'
        for k, w in row) + "</div>" for row in rows)
    return f'<div class="kb" style="top:{KEYS}px">{lines}</div>'


KEYBOARD = _keyboard()


def broken(name):
    """A name too long for its line, broken with "|" at the last space that fits."""
    wide = lambda t: sum(INK["Zen500"].get(ch, (0, 0, 290))[2] for ch in t) * at(28, 34) / 1000
    if all(wide(part) <= 347 for part in name.split("|")): return name
    lines = [""]
    for word in name.replace("|", " ").split():
        both = f"{lines[-1]} {word}".strip()
        lines[-1:] = [both] if wide(both) <= 347 else [lines[-1], word]
    return "|".join(lines)


def shorter(what, time):
    """Drop the words a second line needs least, so that it fits at the larger size."""
    time = time.replace("last ", "")
    return (what.split(", ", 1)[-1] if len(f"{what} {time}") > 29 else what), time


def wrapped(name, height):
    """The height of a line, and its name broken at each "|" when it takes two lines."""
    name = broken(name)
    return height + at(36, 42) * name.count("|"), "<br>".join(e(part) for part in name.split("|"))


# A list: every line does the same thing.
def one(name, right="", kind="", to="", plain=False):
    high, text = wrapped(name, at(60, 72))
    return high, f'<div class="en h1" style="height:{high}px"{go(to)}><b class="{"pl " if plain else ""}">{text}</b>{c(right, "ri " + kind)}</div>'


def two(name, what, time="", kind="", to="", plain=False):
    if LARGE: what, time = shorter(what, time)
    high, text = wrapped(name, at(86, 102))
    return high, f'<div class="en h2" style="height:{high}px"{go(to)}><b class="{"pl " if plain else ""}">{text}</b><p>{c(what, kind)}{" " if time else ""}{c(time, "tm")}</p></div>'


def three(name, words, time, new=False, to=""):
    if LARGE and len(words) > 26: words = words[:25].rsplit(" ", 1)[0].rstrip("…,.") + "…"
    if new: time = time.replace("Today", "today").replace("Yesterday", "yesterday")
    high, text = wrapped(name, at(120, 142))
    return high, f'<div class="en h3" style="height:{high}px"{go(to)}><b class="">{text}</b><q>{e(words)}</q><p>{c("New", "och") + "&ensp;" if new else ""}{c(time, "tm")}</p></div>'


def listing(items, top=None, stop=STOP, more=None):
    first = {"h1": at(30, 35), "h2": at(28, 33), "h3": at(29, 34)}[re.search(r"en (h\d)", items[0][1])[1]]
    y = FIRST - first if top is None else top
    room, used, seen = stop - y + 4, 0, 0
    for h, _ in items:
        if used + h > room:
            break
        used, seen = used + h, seen + 1
    cut = seen < len(items)
    return (f'<div class="li" style="top:{y}px;height:{used}px">{"".join(x for _, x in items)}</div>'
            + (arrow(y - 12, True).replace('class="mo"', 'class="mo upa"') + arrow(y + used + 1).replace('class="mo"', 'class="mo dna"') if cut else ""))


# Choices: the lines do different things, so space groups them.
def row(name, right="", kind="", to="", note="", bars=None, flip=False, mark=""):
    k = kind or ("wis" if right in ("On", "Connected", "Chosen") else "")
    f = ' data-flip="1"' if right in ("On", "Off") else ""
    return (f'<div class="ro"{go(to)}{f}><b>{e(name)}</b>{c(right, "ri " + k)}{BARS(bars) if bars else ""}{OPENS if to else ""}</div>'
            + (f'<div class="nt {mark}">{e(note)}</div>' if note else ""))


def slide(name, part):
    return f'<div class="ro"><b>{e(name)}</b><i class="sl"><i style="width:{part}%"></i></i></div>'


def group(*rows, head=""):
    return f'<div class="gr">{f"<h4>{e(head)}</h4>" if head else ""}{"".join(rows)}</div>'


def choices(*groups, top=FIRST - at(30, 35)):
    return f'<div class="ch" style="top:{top}px">{"".join(groups)}</div>'


def words(*paras, top=FIRST - 18):
    return f'<div class="wo" style="top:{top}px">' + "".join(
        f'<p class="{k}">{e(t)}</p>' for t, k in [(p, "") if isinstance(p, str) else p for p in paras]) + "</div>"


def typed(text, ghost="", top=FIRST - 24, note="", kind=""):
    t = f'{e(text)}<i class="cur"></i>' if text else f'<i class="cur"></i><span class="gh">{e(ghost)}</span>'
    return f'<div class="ty" style="top:{top}px">{t}</div>' + (f'<div class="tn {kind}" style="top:{top+58}px">{e(note)}</div>' if note else "")


def turn(who, *said, mine=False):
    return f'<div class="t {"mine" if mine else ""}">{f"<b>{e(who)}</b>" if who else ""}{"".join(f"<p>{e(s)}</p>" for s in said)}</div>'


def when(t):
    return f'<div class="when">{e(t)}</div>'


def talk(body, text="", ghost="", keys=False, name="talk"):
    """A conversation. The field grows a line at each "|", and "Send" shows once there is something to send."""
    low = (KEYS if keys else 862) - 70
    y = low - at(36, 42) * text.count("|")
    t = f'{"<br>".join(e(part) for part in text.split("|"))}<i class="cur"></i>' if text else f'<span class="gh">{e(ghost)}</span>'
    return (f'<div class="cv" style="height:{y-142}px"><div>{body}</div></div>{arrow(128, True)}'
            f'<div class="ms{"" if keys else " wide"}" style="top:{y}px">{t}</div>'
            + (corner("Send", "sent", keys=keys).replace(f"top:{KEYS-72}px", f"top:{low-10}px").replace(f"top:{CORNER-30}px", f"top:{low-10}px") if text else "")
            + (KEYBOARD if keys else ""))


NAV = ('<svg class="nav" width="411" height="48"><path d="M105 18v12l-10-6z"/><circle cx="205" cy="24" r="6"/><rect x="300" y="18" width="12" height="12"/></svg>'
       '<a class="nb" style="left:60px" data-nav="back"></a><a class="nb" style="left:165px" data-nav="home"></a>')


def frame(body, night=False):
    return f'<div class="ph {"night" if night else ""}"><i class="cam"></i><div class="pg">{finish(grow(body) if LARGE else body)}</div>{NAV}</div>'


def shot(key, caption, note="", night=False):
    return f'<figure data-key="{key}"><figcaption><b>{e(caption)}</b><span>{e(note)}</span></figcaption><div class="fit">{frame(P[key], night)}</div></figure>'


CSS = """
@font-face{font-family:Mincho;src:url(../../../apps/design/src/main/res/font/shippori_mincho.ttf)}
@font-face{font-family:Zen;src:url(../../../apps/design/src/main/res/font/zen_kaku.ttf);font-weight:400;ascent-override:116%;descent-override:28.8%;line-gap-override:0%}
@font-face{font-family:Zen;src:url(../../../apps/design/src/main/res/font/zen_kaku_medium.ttf);font-weight:500;ascent-override:116%;descent-override:28.8%;line-gap-override:0%}
*{box-sizing:border-box}body{margin:0;background:#6b6660;color:#fff;font:18px/1.5 Zen}a{color:inherit;text-decoration:none}
main{padding:36px 40px 80px}h1{font:34px/1.4 Mincho;margin:0 0 4px}h2{font:30px/1.4 Mincho;margin:56px 0 6px}.in{max-width:760px;margin:0 0 20px}
section{display:flex;flex-wrap:wrap;gap:36px 32px}figure{margin:0;width:308px}figcaption{min-height:82px}figcaption b{display:block;font-weight:500;font-size:20px}
figcaption span{font-size:16px;color:#e9e4de;display:block;line-height:1.4}.fit{width:308px;height:686px;overflow:hidden;border-radius:30px}
.ph{--bg:#DFD9D1;--panel:#EAE4DD;--main:#1F1C19;--second:#47423C;--faint:#625C55;--thin:#7E7870;--wis:#614B73;--och:#6A4F13;
--hair:color-mix(in srgb,var(--thin) 45%,transparent);position:relative;width:411px;height:914px;background:var(--bg);color:var(--main);transform:scale(.75);transform-origin:0 0;overflow:hidden;font-family:Zen}
.night{--bg:#151310;--panel:#221F1C;--main:#D0CDCA;--second:#AEABA6;--faint:#918D87;--thin:#6B6660;--wis:#C3AED4;--och:#D3B178}
.pg{position:absolute;inset:0}.cam{position:absolute;left:194px;top:18px;width:23px;height:23px;border-radius:50%;background:#000;z-index:3}
.nav{position:absolute;left:0;bottom:0;fill:var(--main)}.nb{position:absolute;bottom:0;width:80px;height:48px}
.ti{position:absolute;left:32px;top:54px;margin:0;font:400 48px/57px Mincho;white-space:nowrap}.ti.small{font-size:40px;line-height:50px;top:61px}
.co{position:absolute;left:0;right:0;height:60px;display:flex;font:34px/60px Mincho}.co a{flex:none;min-width:50%;padding:0 32px;white-space:nowrap}.co .yes{text-align:right;margin-left:auto}.co .no{text-align:left}.co .wait{color:var(--faint)}.co .later{visibility:hidden}
.tl{position:absolute;left:0;right:0;top:50px;height:64px}.tl .op{top:32px}.mo{position:absolute;left:387px}.op{position:absolute;right:13px;top:27px}.bars{margin-left:auto;align-self:center;position:relative;top:3.6px}
.kb{position:absolute;left:0;right:0;height:266px;padding-top:10px;background:var(--bg);color:var(--main)}
.kr{display:flex;justify-content:center;height:62px} .kr span{display:flex;align-items:center;justify-content:center;font:25px/62px Zen}
.kr .ks{font-size:20px;color:var(--second)} .kr .sp{width:88%;height:1.5px;background:var(--faint)}
b{font-weight:500}.li,.ch{position:absolute;left:0;right:0}.li,.cv{overflow-y:auto;scrollbar-width:none;overscroll-behavior:none}.li{scroll-snap-type:y mandatory}.en{scroll-snap-align:start;flex:none}.upa{visibility:hidden}.li{clip-path:inset(0 0 2px 0)}.en{margin:0 32px;position:relative;display:flex;flex-direction:column;justify-content:center}
.en+.en:before{content:"";position:absolute;left:0;right:0;top:0;border-top:1px solid var(--hair)}
.en b,.ro b{font:500 28px/36px Zen;white-space:nowrap}.en b.pl{font-weight:400}.h1{height:60px;flex-direction:row;justify-content:flex-start;align-items:center}.h2{height:86px}.h3{height:120px}
.ri{position:relative;top:3.5px;margin-left:auto;padding-left:16px;font:20px/36px Zen;color:var(--second);white-space:nowrap}.ri.wis,.ri.och{font-weight:500}
.wis{color:var(--wis)!important;font-weight:500}.och{color:var(--och)!important;font-weight:500}.tm{color:var(--faint)}
.en p{margin:0;font:20px/30px Zen;color:var(--second);white-space:nowrap}.en q{quotes:none;font:23px/32px Zen;white-space:nowrap}
.gr+.gr{margin-top:46px}.gr h4{margin:0 32px 2px;font:400 20px/30px Zen;color:var(--second)}
.ro{position:relative;height:60px;padding:0 32px;display:flex;align-items:center}.nt{margin:-11px 32px 11px;font:20px/28px Zen;color:var(--second)}
.sl{position:relative;top:4px;margin-left:auto;width:158px;height:5px;border-radius:3px;background:var(--hair)}.sl i{display:block;height:7px;margin-top:-1px;border-radius:4px;background:var(--main)}
.wo{position:absolute;left:30.8px;right:32px}.wo p{margin:0 0 20px;font:23px/36px Zen}
.ty{position:absolute;left:32px;right:32px;height:48px;font:28px/42px Zen;border-bottom:1px solid var(--thin);white-space:nowrap}.gh{color:var(--faint)}
.cur{display:inline-block;width:2px;height:28px;background:var(--wis);vertical-align:-5px;margin:0 2px}.tn{position:absolute;left:32px;right:32px;font:20px/30px Zen;color:var(--second)}
.cv{position:absolute;left:12px;right:32px;top:142px;font:23px/34px Zen;padding-left:20px}.cv>div{min-height:100%;display:flex;flex-direction:column;justify-content:flex-end}.cv .mine{max-width:300px}
.t{width:fit-content;max-width:292px;margin:0 0 18px -14px;background:var(--panel);border-radius:12px;padding:8px 14px 10px}.t p{margin:0}.t b{font:500 20px/28px Zen;color:var(--second)}
.t.mine{background:none;margin-left:auto;padding:0}.when{font:20px/30px Mincho;color:var(--second);text-align:center;margin:4px 0 16px}
.ms{position:absolute;left:32px;width:250px;min-height:40px;font:23px/36px Zen;border-bottom:1px solid var(--thin);white-space:nowrap}.ms.wide{width:347px}
.sb{position:absolute;left:32px;max-width:347px;font:20px/30px Zen;color:var(--second)}.big{position:absolute;left:32px;font:60px/76px Mincho;white-space:nowrap}
.nt.och,.tn.och,.sb.och,.wo .och{font-weight:500}.fs{position:absolute;white-space:nowrap}.ap{font:48px/72px Mincho}.key{position:absolute;display:grid;grid-template-columns:repeat(3,1fr);left:20px;right:20px;top:292px;text-align:center;font:44px/104px Mincho}
"""

# Larger text: everything grows by a fifth except titles, app names, the clock, keys, and corner words.
if LARGE:
    CSS += """
.en b,.ro b{font-size:34px;line-height:42px}.h1,.ro{height:72px}.h2{height:102px}.h3{height:142px}.op{top:33.5px;transform:scale(1.2)}.mo{transform:scale(1.2)}.bars{top:6.2px}.sl{top:4.6px}
.ri{font-size:24px;top:4.5px}.en p{font-size:24px;line-height:34px}.en q{font-size:27.5px;line-height:38px;overflow:hidden;text-overflow:ellipsis}
.nt,.tn{font-size:24px;line-height:33px}.gr h4,.sb,.when{font-size:24px}.wo p{font-size:27.5px;line-height:42px}.ty{font-size:34px}
.cv{font-size:27.5px;line-height:39px}.t{max-width:312px}.t b{font-size:24px;line-height:32px}.ms{font-size:27.5px;line-height:42px}.tl .op{top:32px}.kr span,.kr .ks{font-family:Zen}
"""
