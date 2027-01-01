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
async function show(key, back) {
  if (key === "first" && going) key = "first" + going;
  if (busy || !PAGES[key]) return; busy = true;
  const old = pg(), now = make(key), o = old.querySelector(".li"); at[old.dataset.page] = o ? o.scrollTop : 0;
  old.classList.add("old"); old.after(now); ready(now);
  const l = now.querySelector(".li"); if (back && l) l.scrollTop = at[key] || 0;
  const a = old.dataset.page, first = k => k.startsWith("first"), more = k => k.startsWith("more");
  const jobs = [], go = (n, f, t, e = "linear") => jobs.push(n.animate(f, {duration: dur(t), easing: e, fill: "both"}).finished);
  if ((first(a) && more(key)) || (more(a) && first(key))) {
    const up = more(key), F = up ? old : now, M = up ? now : old, dir = up ? "normal" : "reverse";
    const t = {duration: dur(TRAVEL), easing: up ? ease : "cubic-bezier(.8,0,1,1)", fill: "both", direction: dir};
    M.querySelector(".mr").style.visibility = "hidden"; F.style.zIndex = 2;
    jobs.push(F.querySelector(".mr").animate([{transform: "none"}, {transform: "translateY(-748px)"}], t).finished);
    jobs.push(F.querySelector(".up").animate([{transform: "none", opacity: 1}, {opacity: 0, offset: .6}, {transform: "translateY(-748px)", opacity: 0}], t).finished);
    M.querySelectorAll(".fs:not(.mr),.mo").forEach(n => jobs.push(n.animate([{transform: "translateY(748px)", opacity: 0}, {opacity: 0, offset: .05}, {opacity: 1, offset: .45}, {transform: "none", opacity: 1}], t).finished));
    await Promise.all(jobs); M.querySelector(".mr").style.visibility = ""; F.style.zIndex = "";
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
live.addEventListener("click", async ev => {
  ev.preventDefault();
  const nav = ev.target.closest("[data-nav]"); if (nav) return nav.dataset.nav === "back" ? back() : home();
  if (opened && performance.now() - opened < GUARD) return;
  const flip = ev.target.closest("[data-flip]"), key = ev.target.closest("[data-key]"), here = trail[trail.length - 1];
  if (key) { const t = pg().querySelector(".ti"); t.textContent = (t.textContent === "Keypad" ? "" : t.textContent) + key.dataset.key; t.classList.add("small"); pg().querySelectorAll(".later").forEach(n => n.style.visibility = "visible"); return }
  const half = ev.target.closest("[data-half]");
  if (half) { const am = half.textContent === "PM", says = pg().querySelector(".sb"); half.textContent = am ? "AM" : "PM"; if (!says.matches(".och")) says.textContent = am ? "In the morning" : "In the evening"; return }
  if (ev.target.closest(".later.no")) { const t = pg().querySelector(".ti"); t.textContent = t.textContent.slice(0, -1); if (!t.textContent) { t.textContent = "Keypad"; t.classList.remove("small"); pg().querySelectorAll(".later").forEach(n => n.style.visibility = "") } return }
  if (flip && !ev.target.closest("[data-go]")) {
    const w = flip.querySelector(".ri"); await w.animate([{opacity: 1}, {opacity: 0}], dur(FADE / 2)).finished;
    const on = w.textContent !== "On"; w.textContent = on ? "On" : "Off"; w.classList.toggle("wis", on); return w.animate([{opacity: 0}, {opacity: 1}], dur(FADE / 2));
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
