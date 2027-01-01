// Measure every drawn page against the design rules. Writes one line per failure.
(async () => {
  await document.fonts.ready;
  const out = [], sizes = {Mincho: [144, 60, 48, 44, 40, 34, 30, 28, 24, 20], Zen: [34, 30, 28, 27.5, 25, 24, 23, 20]};
  const pen = document.createElement("canvas").getContext("2d");
  const ink = (ch, s) => { pen.font = `${s.fontWeight} 1000px ${s.fontFamily}`; const m = pen.measureText(ch), z = parseFloat(s.fontSize) / 1000; return {l: -m.actualBoundingBoxLeft * z, r: (m.width - m.actualBoundingBoxRight) * z, mid: (m.actualBoundingBoxAscent - m.actualBoundingBoxDescent) / 2 * z} };
  const lum = c => { const v = c.match(/[\d.]+/g).slice(0,3).map(x => x/255).map(x => x <= .04045 ? x/12.92 : ((x+.055)/1.055)**2.4); return .2126*v[0]+.7152*v[1]+.0722*v[2] };
  document.querySelectorAll("figure").forEach(f => {
    const name = f.dataset.key, ph = f.querySelector(".ph"), o = ph.getBoundingClientRect(), k = o.width/411;
    const box = n => { const b = n.getBoundingClientRect(); return {l:(b.left-o.left)/k, r:(b.right-o.left)/k, t:(b.top-o.top)/k, b:(b.bottom-o.top)/k} };
    const clip = n => { const l = n.closest(".li,.cv"); return l ? box(l) : {t:0,b:914} };
    const w = document.createTreeWalker(ph.querySelector(".pg"), NodeFilter.SHOW_TEXT);
    while (w.nextNode()) {
      const n = w.currentNode; if (!n.data.trim()) continue;
      const g = document.createRange(); g.selectNodeContents(n);
      const b = box(g), c = clip(n.parentElement), s = getComputedStyle(n.parentElement);
      if (b.t >= c.b || b.b <= c.t) continue;
      const say = m => out.push(`${name}: "${n.data.trim().slice(0,32)}" ${m}`);
      const keys = n.parentElement.closest(".kb,.fs");  // the keyboard is another app, and the first screen and More are measured by ink below
      const t = n.data.trim(), up = n.parentElement, l = b.l + ink(t[0], s).l, r = b.r - ink(t.at(-1), s).r;
      if (!keys && r > 379.7) say(`ends at ${r.toFixed(1)}, past the 379 margin`);
      if (!keys && l < 30.9) say(`starts at ${l.toFixed(1)}, before the margin`);
      const edge = up.closest(".ti,.big,.en b,.ro b,.nt,h4,.co .no");
      if (edge && edge.textContent.trim().startsWith(t) && Math.abs(l - 31.7) > .8) say(`starts at ${l.toFixed(1)}, off the margin`);
      if (up.closest(".co .yes") && Math.abs(r - 379.2) > .6) say(`ends at ${r.toFixed(1)}, off the margin`);
      if (!(sizes[s.fontFamily] || []).includes(parseFloat(s.fontSize))) say(`uses ${s.fontFamily} at ${s.fontSize}, outside the scale`);
      if (name !== "keypad2" && n.parentElement.matches(".ti.small:not(:has(br))") && (b.r - b.l) * 1.2 <= 347) say("is at 40 and would fit at 48");
      const panel = n.parentElement.closest(".t:not(.mine),.kb");
      const bg = lum(getComputedStyle(panel || ph).backgroundColor), fg = lum(s.color);
      const cr = (Math.max(bg,fg)+.05)/(Math.min(bg,fg)+.05);
      if (cr < 4.5) say(`contrast ${cr.toFixed(2)}, under 4.5`);
    }
    const tap = [...ph.querySelectorAll(".en,.ro,.co a,.key a,.ap,.nm,.mr,.tl,.ln,[data-half]")].map(n => [n, box(n)]);
    tap.forEach(([n,b]) => { if (b.b-b.t < 47.5 || b.r-b.l < 47.5) out.push(`${name}: "${n.textContent.slice(0,24)}" tap area ${(b.r-b.l).toFixed(0)} by ${(b.b-b.t).toFixed(0)}`) });
    ph.querySelectorAll(".ro").forEach(r => { const w = r.querySelector(".ri"); if (!w || r.querySelector(".op")) return; const t = w.textContent.trim(); if (t && !/^(On|Off|Chosen|Connected|Joining…|Copied|Sent)$/.test(t)) out.push(`${name}: "${t}" is a fact at the right of a line that changes nothing`) });
    ph.querySelectorAll(".li .op").forEach(() => out.push(`${name}: an arrow in a list`));
    ph.querySelectorAll(".co .no").forEach(a => { const t = a.textContent.trim(); if (t && !/^(Cancel|Keep|Decline|Undo)$/.test(t)) out.push(`${name}: "${t}" in the left corner`) });
    const lists = ph.querySelectorAll(".li").length, ch = ph.querySelector(".ch");
    if (lists && ch) out.push(`${name}: lines and groups on one page`);
    if (ph.querySelectorAll(".co .yes").length > 1) out.push(`${name}: two main actions`);
    ph.querySelectorAll(".co a").forEach(a => { if (a.className !== "no" && /wis|och/.test(a.className)) out.push(`${name}: colored corner word`) });
    // The first screen and More are set by ink, so measure the letters and not their boxes.
    // The page is drawn at four times its size first, because the browser rounds a baseline to a whole pixel.
    if (/^(first|more)/.test(name)) {
      ph.style.zoom = 4; const o = ph.getBoundingClientRect(), k = o.width / 411, box = n => { const b = n.getBoundingClientRect(); return {l: (b.left - o.left) / k, r: (b.right - o.left) / k, t: (b.top - o.top) / k, b: (b.bottom - o.top) / k} };
      const near = (n, what, is, want, by = .6) => { if (Math.abs(is - want) > by) out.push(`${name}: "${n.textContent.slice(0,20)}" ${what} at ${is.toFixed(1)}, not ${want.toFixed(1)}`) };
      const base = n => { const i = document.createElement("i"); i.style.cssText = "display:inline-block;width:0;height:0"; n.append(i); const y = box(i).b; i.remove(); return y };
      const lines = [...ph.querySelectorAll(".pg .fs")], all = lines.map(n => {
        const s = getComputedStyle(n), text = n.textContent, b = box(n), dot = n.querySelector(".dot"), y = base(n);
        const l = (n.matches(".ck") ? box(n.firstChild).l : b.l) + ink(text[0], s).l, r = dot ? box(dot).r : b.r - ink(text.at(-1), s).r;
        if (n.matches(".ln,.bt")) near(n, "ends", r, 379); else near(n, "starts", l, 31.7, n.matches(".ck") ? 1.8 : .8);  // a round letter reaches a little past the margin, and the browser reads the clock's large digits less exactly
        if (n.dataset.y && !n.matches(".bt")) near(n, "stands", y, +n.dataset.y);
        if (dot) near(n, "has its dot", (box(dot).t + box(dot).b) / 2, y - ink(text.at(-1), s).mid, .9);
        return {n, l, r, y};
      });
      const clock = ph.querySelector(".ck");
      if (clock) { const s = getComputedStyle(clock), c = [...clock.children].find(n => n.textContent === ":"); near(clock, "has its colon", ink(":", s).mid + 18.9, ink("0", s).mid); near(clock, "has its colon raised", parseFloat(getComputedStyle(c).top), -18.9) }
      const step = all.filter(a => a.n.matches(".ap,.nm,.up ~ .mr")).map(a => a.y);
      if (step.length < 11) step.forEach((y, i) => { if (i && Math.abs(y - step[i-1] - 72) > .6) out.push(`${name}: a step of ${(y - step[i-1]).toFixed(1)} between names, not 72`) });
      const word = all.find(a => a.n.matches(".mr")), now = all.find(a => a.n.matches(".now")), und = ph.querySelector(".und");
      if (now) { near(now.n, "stands", now.y, 841); if (now.l - word.r < 24) out.push(`${name}: "${now.n.textContent}" comes ${(now.l - word.r).toFixed(0)} from More, under 24`) }
      if (und) { near(word.n, "has its line start", box(und).l, 32); near(word.n, "has its line end", box(und).r, word.r); near(word.n, "has its line", box(und).t, word.y + 12) }
      ph.style.zoom = "";
    }
    const blocks = [...ph.querySelectorAll(".ti,.sb,.big,.ty,.tn,.wo,.li,.ch,.cv,.key")].map(n => [n, box(n)]).filter(([,b]) => b.b > b.t);
    blocks.forEach(([m,a], i) => blocks.slice(i + 1).forEach(([n,b]) => { if (!m.contains(n) && a.t < b.b - 5 && b.t < a.b - 5 && a.l < b.r && b.l < a.r) out.push(`${name}: "${m.textContent.slice(0,20)}" runs into "${n.textContent.slice(0,20)}"`) }));
    const low = [...ph.querySelectorAll(".li,.ch,.wo,.tn")].map(n => box(n).b), co = ph.querySelector(".co"), kb = ph.querySelector(".kb");
    const end = co ? box(co).t : kb ? box(kb).t : 866;
    low.forEach(b => { if (b > end + 1) out.push(`${name}: content runs to ${b.toFixed(0)}, under ${end.toFixed(0)}`) });
  });
  const pre = document.createElement("pre"); pre.id = "report"; pre.textContent = out.join("\n") || "clean"; document.body.append(pre);
})();
