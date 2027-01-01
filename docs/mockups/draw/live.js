// The phone you can use. Three movements only: a fade, a travel, and a list that settles.
const FADE = 150, TRAVEL = 300, GUARD = 1000;
const live = document.querySelector("#live .ph"), still = () => matchMedia("(prefers-reduced-motion: reduce)").matches;
let slow = 1, trail = ["first"], at = {}, opened = 0, busy = false;
const pg = () => live.querySelector(".pg:not(.old)");
let going = "";                                                     // "ring" or "call" while there is one
const rings = k => ["ring", "ringlong", "ringunk", "second", "alarmring"].includes(k), calls = k => rings(k) || ["talking", "tones"].includes(k);
const own = ["ring", "ringlong", "second", "talking"];           // pages that open by themselves, or under a finger
const dur = ms => still() ? 0 : ms * slow;
function ready(p) {
  p.querySelectorAll(".li").forEach(l => {
    const up = p.querySelector(".upa"), dn = p.querySelector(".dna");
    const mark = () => { if (!up) return; up.style.visibility = l.scrollTop > 4 ? "visible" : "hidden"; dn.style.visibility = l.scrollTop + l.clientHeight < l.scrollHeight - 4 ? "visible" : "hidden" };
    l.onscroll = mark; mark();
  });
  p.querySelectorAll(".cv").forEach(c => {
    c.scrollTop = c.scrollHeight; const a = p.querySelector(".mo");
    const mark = () => { if (a) a.style.visibility = c.scrollTop > 4 ? "visible" : "hidden" }; c.onscroll = mark; mark();
  });
}
function make(key) { const d = document.createElement("div"); d.className = "pg"; d.innerHTML = PAGES[key]; d.dataset.page = key; return d }
const ease = "cubic-bezier(0,0,.2,1)";
// The way up to More. Only the word More and its line move. Everything else fades in its own place as the word passes.
const clamp = x => Math.min(1, Math.max(0, x)), LOW = 841, HIGH = 85, WAY = LOW - HIGH;
function climb(F, M) {
  const word = F.querySelector(".mr"), line = M.querySelector(".und"), low = [...F.querySelectorAll(".up .fs")], high = [...M.querySelectorAll(".nm,.mo")];
  M.querySelector(".mr").style.visibility = "hidden"; F.style.zIndex = 2;
  return rise => {
    const y = LOW - WAY * rise;                                     // the word's baseline now
    low.forEach(n => n.style.opacity = clamp(n.dataset.y ? (y - 32 - n.dataset.y) / 36 : 1 - (LOW - y) / 36));
    high.forEach(n => n.style.opacity = clamp(((n.dataset.y || LOW) - 37 - y) / 36));
    word.style.transform = `translateY(${y - LOW}px)`; word.style.color = `color-mix(in srgb,var(--second) ${rise * 100}%,var(--main))`;
    line.style.transform = `translateY(${y - HIGH}px) scaleX(${clamp((LOW - WAY + 70 - y) / 70)})`;
  };
}
function glide(paint, from, to) {
  const ms = from === to ? 0 : dur(Math.max(120, TRAVEL * Math.abs(to - from))), start = performance.now();
  paint(from);
  return new Promise(done => requestAnimationFrame(function step(t) {
    const p = ms ? clamp((t - start) / ms) : 1; paint(from + (to - from) * (1 - (1 - p) ** 3)); p < 1 ? requestAnimationFrame(step) : done();
  }));
}
function settle(p) { p.style.zIndex = ""; p.querySelectorAll(".fs,.mo,.und").forEach(n => ["opacity", "transform", "visibility"].forEach(k => n.style[k] = "")); const w = p.querySelector(".up ~ .mr"); if (w) w.style.color = "" }
async function show(key, back) {
  if (key === "first" && going) key = "first" + going;
  if (busy || !PAGES[key]) return; busy = true;
  const old = pg(), now = make(key), o = old.querySelector(".li"); at[old.dataset.page] = o ? o.scrollTop : 0;
  old.classList.add("old"); old.after(now); ready(now);
  const l = now.querySelector(".li"); if (back && l) l.scrollTop = at[key] || 0;
  const a = old.dataset.page, first = k => k.startsWith("first"), more = k => k.startsWith("more");
  const jobs = [], go = (n, f, t, e = "linear") => jobs.push(n.animate(f, {duration: dur(t), easing: e, fill: "both"}).finished);
  if ((first(a) && more(key)) || (more(a) && first(key))) {
    const up = more(key), F = up ? old : now, M = up ? now : old;
    await glide(climb(F, M), up ? 0 : 1, up ? 1 : 0);
    settle(up ? M : F);
  } else {
    const kb = now.querySelector(".kb"), had = old.querySelector(".kb");
    now.style.background = "var(--bg)";
    if (kb && !had) { go(kb, [{transform: "translateY(314px)"}, {transform: "none"}], 250, ease);
      now.querySelectorAll(".co,.ms").forEach(n => go(n, [{transform: "translateY(262px)"}, {transform: "none"}], 250, ease)) }
    go(now, [{opacity: 0}, {opacity: 1}], FADE);
    await Promise.all(jobs);
  }
  old.remove(); now.getAnimations({subtree: true}).forEach(x => x.cancel()); opened = own.includes(key) ? performance.now() : 0; busy = false;
}
function open(key) { if (!PAGES[key]) return; if (key === "talking") going = "call"; if (key === "ring") going = "ring"; trail.push(key); show(key) }
function ended() { going = ""; trail = trail.filter(k => !calls(k)); if (!trail.length) trail = ["first"]; show(trail[trail.length - 1], true) }
function back() { if (rings(trail[trail.length - 1])) return; if (trail.length > 1) { trail.pop(); show(trail[trail.length - 1], true) } }
function home() { if (trail[trail.length - 1] !== "first") { trail = ["first"]; show("first", true) } }
const hit = ".en,.ro,.co a,.key a,.ap,.fs[data-go],.ms,.t,[data-go],[data-half]";
live.addEventListener("pointerdown", ev => { const n = ev.target.closest(hit); if (n && !(opened && performance.now() - opened < GUARD)) n.classList.add("press") });
addEventListener("pointerup", () => live.querySelectorAll(".press").forEach(n => n.classList.remove("press")));
// A finger can pull More up, or push it back down. Past a quarter of the way, or with a flick, it goes the rest of the way.
let pull = null, swept = false;
live.addEventListener("pointerdown", ev => {
  swept = false; const k = pg().dataset.page;
  if (!busy && !ev.target.closest("[data-nav]") && (k.startsWith("first") || k.startsWith("more"))) pull = {y: ev.clientY, last: ev.clientY, t: performance.now(), v: 0, from: k.startsWith("more") ? 1 : 0};
});
addEventListener("pointermove", ev => {
  if (!pull) return;
  const size = live.getBoundingClientRect().width / live.offsetWidth, d = (pull.y - ev.clientY) / size, t = performance.now();
  if (!pull.paint) {
    if (pull.from ? d > -6 : d < 6) return;
    const here = pg(), there = make(pull.from ? "first" + going : "more"); busy = swept = true;
    live.querySelectorAll(".press").forEach(n => n.classList.remove("press"));
    here.classList.add("old"); here.after(there); Object.assign(pull, {here, there, paint: pull.from ? climb(there, here) : climb(here, there)});
  }
  if (t > pull.t) pull.v = (pull.last - ev.clientY) / size / (t - pull.t) * 1000;
  pull.last = ev.clientY; pull.t = t; pull.paint(pull.rise = clamp(pull.from + d / WAY));
});
async function release() {
  const p = pull; pull = null; if (!p || !p.paint) return;
  const v = performance.now() - p.t > 80 ? 0 : p.v, to = v > 500 ? 1 : v < -500 ? 0 : p.from ? +(p.rise > .75) : +(p.rise >= .25);
  await glide(p.paint, p.rise, to);
  const stays = to === p.from ? p.here : p.there; (stays === p.here ? p.there : p.here).remove(); stays.classList.remove("old"); settle(stays);
  if (to !== p.from) trail = to ? ["first", "more"] : ["first"];
  busy = false;
}
addEventListener("pointerup", release); addEventListener("pointercancel", release);
live.addEventListener("click", async ev => {
  ev.preventDefault(); if (swept) return;
  const nav = ev.target.closest("[data-nav]"); if (nav) return nav.dataset.nav === "back" ? back() : home();
  if (opened && performance.now() - opened < GUARD) return;
  const flip = ev.target.closest("[data-flip]"), key = ev.target.closest("[data-key]"), here = trail[trail.length - 1];
  if (key) { const t = pg().querySelector(".ti"); t.textContent = (t.textContent === "Keypad" ? "" : t.textContent) + key.dataset.key; t.classList.add("small"); pg().querySelectorAll(".later").forEach(n => n.style.visibility = "visible"); return }
  const half = ev.target.closest("[data-half]");
  if (half) { const am = half.textContent === "PM", says = pg().querySelector(".sb"); half.textContent = am ? "AM" : "PM"; if (!says.matches(".och")) says.textContent = am ? "In the morning" : "In the evening"; return }
  if (ev.target.closest(".later.no")) { const t = pg().querySelector(".ti"); t.textContent = t.textContent.slice(0, -1); if (!t.textContent) { t.textContent = "Keypad"; t.classList.remove("small"); pg().querySelectorAll(".later").forEach(n => n.style.visibility = "") } return }
  if (flip && !ev.target.closest("[data-go]")) {
    const w = flip.querySelector(".ri"), word = w.querySelector("span"); await w.animate([{opacity: 1}, {opacity: 0}], dur(FADE / 2)).finished;
    const on = word.textContent !== "On"; word.textContent = on ? "On" : "Off"; w.classList.toggle("wis", on); return w.animate([{opacity: 0}, {opacity: 1}], dur(FADE / 2));
  }
  if (ev.target.closest(".ms") && here === "chat") return open("chatkeys");
  if (ev.target.closest(".t")) return open("thistext");
  const go = ev.target.closest("[data-go]"); if (!go) return;
  if (go.dataset.go === "ended" || (rings(here) && go.dataset.go === "back")) return ended();
  if (go.dataset.go === "back") return back();
  if (rings(here)) { trail.pop(); if (go.dataset.go !== "talking") going = trail.some(calls) ? "call" : "" }
  open(go.dataset.go);
});
document.querySelectorAll("[data-do]").forEach(b => b.onclick = () => {
  const d = b.dataset.do;
  if (d === "night") { document.startViewTransition ? document.startViewTransition(() => live.classList.toggle("night")) : live.classList.toggle("night") }
  if (d === "slow") { slow = slow === 1 ? 5 : 1; b.textContent = slow === 1 ? "Slow the movement down" : "Back to normal speed" }
  if (d === "ring") open("ring");
});
pg().dataset.page = "first"; ready(pg()); document.querySelectorAll("figure .cv").forEach(c => c.scrollTop = c.scrollHeight);
