import sys,unicodedata as U
from fontTools.ttLib import TTFont
from fontTools import subset
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.reverseContourPen import ReverseContourPen
src,out=sys.argv[1:3]
f=TTFont(src,recalcTimestamp=False); c=f.getBestCmap()
o=subset.Options(); o.layout_features=["kern","ccmp","mark","case","liga"]; o.name_IDs=["*"]; o.notdef_outline=True
s=subset.Subsetter(o); s.populate(unicodes=[x for x in c if x<0x250 or 0x2b0<=x<0x370 or 0x1e00<=x<0x1f00 or 0x2010<=x<0x2030 and x not in (0x2020,0x2021,0x2025) or 0x2039<=x<=0x203a or x in (0x20ac,0x2122)]); s.subset(f)
c=f.getBestCmap(); gs=f.getGlyphSet(); u=f["head"].unitsPerEm; k=u/1000; glyf=f["glyf"]; hm=f["hmtx"]
def b(n): p=BoundsPen(gs); gs[n].draw(p); return p.bounds
def dec(n,pen): r=DecomposingRecordingPen(gs); gs[n].draw(r); r.replay(pen)
new={}
stem=b(c[ord("l")]); sw=stem[2]-stem[0]; bar=sw*.86
def poly(pen,pts): pen.moveTo(pts[0]); [pen.lineTo(p) for p in pts[1:]]; pen.closePath()
def add(ch,base,draw,width=None):
    p=TTGlyphPen(None); dec(c[ord(base)],p); draw(p); n="x%04X"%ord(ch); new[ch]=(n,p.glyph(),width or hm[c[ord(base)]][0])
def mark(pen,name,cx,y0,flip=False,sx=1,dx=0):
    """Draw a mark centred on cx with its bottom at y0."""
    x0,y,x1,y1=b(name); m=(x0+x1)/2
    if flip: dec(name,TransformPen(ReverseContourPen(pen),(sx,0,0,-1,cx-m*sx+dx,y0+y1)))
    else: dec(name,TransformPen(pen,(sx,0,0,1,cx-m*sx+dx,y0-y)))
circ,acute,cedil=c[0x2c6],c[0xb4],c[0xb8]
cap=b(c[ord("H")])[3]; gapl=b(c[ord("ê")])[3]; gapc=b(c[ord("Ê")])[3]; ch=b(circ)[3]-b(circ)[1]
yl,yc=gapl-ch,gapc-ch
def breve(pen,cx,y):
    w,h=108,98
    pen.moveTo((cx-w,y+h)); pen.lineTo((cx-w+15,y+h)); pen.curveTo((cx-w+30,y+52),(cx-45,y+44),(cx,y+44)); pen.curveTo((cx+45,y+44),(cx+w-30,y+52),(cx+w-15,y+h)); pen.lineTo((cx+w,y+h)); pen.curveTo((cx+w-6,y+28),(cx+58,y-12),(cx,y-12)); pen.curveTo((cx-58,y-12),(cx-w+6,y+28),(cx-w,y+h)); pen.closePath()
def ogon(pen,x):
    P=lambda *q:[(x+a,b_) for a,b_ in q]
    pen.moveTo(P((14,14))[0]); pen.curveTo(*P((-20,-26),(-44,-74),(-44,-110))); pen.curveTo(*P((-44,-146),(-8,-152),(46,-122))); pen.lineTo(P((54,-134))[0]); pen.curveTo(*P((22,-176),(-20,-190),(-52,-184))); pen.curveTo(*P((-92,-176),(-106,-138),(-98,-102))); pen.curveTo(*P((-86,-52),(-50,-8),(-16,14))); pen.closePath()
def mid(n): a=b(n); return (a[0]+a[2])/2
def cv(pen): return Cu2QuPen(pen,max_err=1,reverse_direction=False)
for a in "čěňřšžČĚŇŘŠŽĎŤ": 
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,circ,mid(c[ord(B)]),yc if B.isupper() else yl,flip=True))
for a in "ćńśźŕĆŃŚŹŔ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,acute,mid(c[ord(B)])+20*k,yc if B.isupper() else yl))
for a in "őűŐŰ":
    B=U.normalize("NFD",a)[0]
    def dd(p,B=B):
        for d in(-62,72): mark(p,acute,mid(c[ord(B)])+d*k,yc if B.isupper() else yl,sx=.85)
    add(a,B,dd)
for a in "ğăĞĂ": 
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: breve(cv(p),mid(c[ord(B)]),yc if B.isupper() else yl))
for a in "şţŞŢ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,cedil,mid(c[ord(B)]),b(c[ord("ç")])[1]))
def dt(p,B,top): mark(p,c[ord(".")],mid(c[ord(B)]),top)
for a in "żėŻİĖ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: dt(p,B,yc if B.isupper() else yl))
for a in "ąęĄĘįĮųŲ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: ogon(cv(p),{'a':b(c[ord(B)])[2]-45,'e':mid(c[ord(B)])+75,'A':b(c[ord(B)])[2]-95,'E':b(c[ord(B)])[2]-70,'i':mid(c[ord(B)])+25,'I':mid(c[ord(B)])+30,'u':b(c[ord(B)])[2]-45,'U':mid(c[ord(B)])+30}[B]))
def slash(p,x,y,w,h,t=40): poly(p,[(x-w,y-h-t/2),(x-w,y-h+t/2),(x+w,y+h+t/2),(x+w,y+h-t/2)])
add("ł","l",lambda p:slash(p,161,372,112,62)); add("Ł","L",lambda p:slash(p,204,375,135,75))
def hb(p,x0,x1,y,t=36): poly(p,[(x0,y),(x0,y+t),(x1,y+t),(x1,y)])
add("đ","d",lambda p:hb(p,318,562,578)); add("Đ","D",lambda p:hb(p,42,352,346))
ring,macr,comma,quote=c[0x2da],c[0xaf],c[ord(",")],c[0x2019]
def first(a): return U.normalize("NFD",a)[0]
def top(B): return yc if B.isupper() else yl
def have(a): return ord(a) not in c and a not in new
for a in "ůŮ":
    if have(a): add(a,first(a),lambda p,B=first(a): mark(p,ring,mid(c[ord(B)]),top(B)))
for a in "āēīōūĀĒĪŌŪ":
    if have(a):
        B=first(a); g0="\u0131" if B=="i" else B
        add(a,g0,lambda p,B=B,g0=g0: mark(p,macr,mid(c[ord(g0)]),top(B)+20*k))
for a in "ŵŷŴŶĝĜĉĈŝŜ":
    if have(a): add(a,first(a),lambda p,B=first(a): mark(p,circ,mid(c[ord(B)]),top(B)))
for a in "ďťľĽ":
    if have(a):
        B=first(a); w=hm[c[ord(B)]][0]+(70*k if B!="L" else 0); q=b(quote)
        x=b(c[ord(B)])[2]+(55*k if B in "dl" else 25*k if B=="t" else -110*k)
        add(a,B,lambda p,x=x,q=q: mark(p,quote,x+(q[2]-q[0])*.4,cap-(q[3]-q[1])*.8,sx=.8),round(w))
for a in "șțȘȚņļķŅĻĶŗŖĢ":
    if have(a):
        q=b(comma); add(a,first(a),lambda p,B=first(a),q=q: mark(p,comma,mid(c[ord(B)]),-60*k-(q[3]-q[1]),sx=.85))
lb=b(c[ord("l")]); xh=b(c[ord("x")])[3]
add("ĺ","l",lambda p: mark(p,acute,mid(c[ord("l")])+20*k,lb[3]+yl-xh)); add("Ĺ","L",lambda p: mark(p,acute,mid(c[ord("L")])-60*k,yc))
add("ģ","g",lambda p: dec(quote,TransformPen(p,(-.85,0,0,-.85,mid(c[ord("g")])+.85*mid(quote),yl+.85*b(quote)[3]))))
add("Ÿ","Y",lambda p: mark(p,c[0xa8],mid(c[ord("Y")]),yc))
tilde,idot=c[0x2dc],"\u0131"
for a in "ĩũĨŨ":
    if have(a): add(a,idot if first(a)=="i" else first(a),lambda p,B=first(a): mark(p,tilde,mid(c[ord(idot if B=="i" else B)]),top(B)))
for a in "ĭŭŏĕĬŬŎĔ":
    if have(a): add(a,idot if first(a)=="i" else first(a),lambda p,B=first(a): breve(cv(p),mid(c[ord(idot if B=="i" else B)]),top(B)))
for a in "ċġĊĠ":
    if have(a): add(a,first(a),lambda p,B=first(a): dt(p,B,top(B)))
if have("Ĥ"): add("Ĥ","H",lambda p: mark(p,circ,mid(c[ord("H")]),yc))
# Signs with a Japanese character's spacing, trimmed to their ink.
for x in "£¥¢§¶¬±×÷":
    if ord(x) not in c: continue
    n=c[ord(x)]; a=b(n); g=glyf[n]; side=45*k
    g.coordinates.translate((round(side-a[0]),0)); g.recalcBounds(glyf); hm[n]=(round(a[2]-a[0]+2*side),g.xMin)
order=f.getGlyphOrder()
for ch_,(n,g,w) in new.items():
    glyf.glyphs[n]=g; order.append(n)
f.setGlyphOrder(order); glyf.glyphOrder=order
for ch_,(n,g,w) in new.items():
    g.recalcBounds(glyf); hm[n]=(w,g.xMin)
    for t in f["cmap"].tables:
        if t.isUnicode(): t.cmap[ord(ch_)]=n
for t in f['cmap'].tables:
    if t.isUnicode():
        for x in [x for x in t.cmap if 0x300<=x<0x370]: del t.cmap[x]
for t in("vhea","vmtx","DSIG","BASE"):
    if t in f: del f[t]
f.save(out); print(out.split("/")[-1],len(new),"letters added")
