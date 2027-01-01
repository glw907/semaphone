// Measure every drawn page against the design rules. Writes one line per failure.
(async () => {
  await document.fonts.ready;
  const out = [], sizes = {Mincho: [144, 60, 48, 44, 40, 34, 30, 28, 24, 20], Zen: [34, 30, 28, 27.5, 25, 24, 23, 20]};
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
      const keys = n.parentElement.closest(".kb");  // the keyboard is another app, drawn edge to edge
      if (!keys && b.r > (n.parentElement.closest(".ti,.big") ? 381.5 : 380)) say(`ends at ${b.r.toFixed(0)}, past the 379 margin`);
      if (!keys && b.l < 27) say(`starts at ${b.l.toFixed(0)}, before the margin`);
      if (!(sizes[s.fontFamily] || []).includes(parseFloat(s.fontSize))) say(`uses ${s.fontFamily} at ${s.fontSize}, outside the scale`);
      if (name !== "keypad2" && n.parentElement.matches(".ti.small:not(:has(br))") && (b.r - b.l) * 1.2 <= 347) say("is at 40 and would fit at 48");
      const panel = n.parentElement.closest(".t:not(.mine),.kb");
      const bg = lum(getComputedStyle(panel || ph).backgroundColor), fg = lum(s.color);
      const cr = (Math.max(bg,fg)+.05)/(Math.min(bg,fg)+.05);
      if (cr < 4.5) say(`contrast ${cr.toFixed(2)}, under 4.5`);
    }
    const tap = [...ph.querySelectorAll(".en,.ro,.co a,.key a,.ap,.tl,.ln,[data-half]")].map(n => [n, box(n)]);
    tap.forEach(([n,b]) => { if (b.b-b.t < 47.5 || b.r-b.l < 47.5) out.push(`${name}: "${n.textContent.slice(0,24)}" tap area ${(b.r-b.l).toFixed(0)} by ${(b.b-b.t).toFixed(0)}`) });
    ph.querySelectorAll(".ro").forEach(r => { const w = r.querySelector(".ri"); if (!w || r.querySelector(".op")) return; const t = w.textContent.trim(); if (t && !/^(On|Off|Chosen|Connected|Joining…|Copied|Sent)$/.test(t)) out.push(`${name}: "${t}" is a fact at the right of a line that changes nothing`) });
    ph.querySelectorAll(".li .op").forEach(() => out.push(`${name}: an arrow in a list`));
    ph.querySelectorAll(".co .no").forEach(a => { const t = a.textContent.trim(); if (t && !/^(Cancel|Keep|Decline|Undo)$/.test(t)) out.push(`${name}: "${t}" in the left corner`) });
    const lists = ph.querySelectorAll(".li").length, ch = ph.querySelector(".ch");
    if (lists && ch) out.push(`${name}: lines and groups on one page`);
    if (ph.querySelectorAll(".co .yes").length > 1) out.push(`${name}: two main actions`);
    ph.querySelectorAll(".co a").forEach(a => { if (a.className !== "no" && /wis|och/.test(a.className)) out.push(`${name}: colored corner word`) });
    const blocks = [...ph.querySelectorAll(".ti,.sb,.big,.ty,.tn,.wo,.li,.ch,.cv,.key")].map(n => [n, box(n)]).filter(([,b]) => b.b > b.t);
    blocks.forEach(([m,a], i) => blocks.slice(i + 1).forEach(([n,b]) => { if (!m.contains(n) && a.t < b.b - 5 && b.t < a.b - 5 && a.l < b.r && b.l < a.r) out.push(`${name}: "${m.textContent.slice(0,20)}" runs into "${n.textContent.slice(0,20)}"`) }));
    const low = [...ph.querySelectorAll(".li,.ch,.wo,.tn")].map(n => box(n).b), co = ph.querySelector(".co"), kb = ph.querySelector(".kb");
    const end = co ? box(co).t : kb ? box(kb).t : 866;
    low.forEach(b => { if (b > end + 1) out.push(`${name}: content runs to ${b.toFixed(0)}, under ${end.toFixed(0)}`) });
  });
  const pre = document.createElement("pre"); pre.id = "report"; pre.textContent = out.join("\n") || "clean"; document.body.append(pre);
})();
