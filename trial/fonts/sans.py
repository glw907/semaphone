import sys,unicodedata as U
from fontTools.ttLib import TTFont
from fontTools import subset
from fontTools.otlLib.builder import buildPairPosGlyphsSubtable,buildValue
from fontTools.ttLib.tables import otTables as ot
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.reverseContourPen import ReverseContourPen
src,out=sys.argv[1:3]
f=TTFont(src,recalcTimestamp=False); c=f.getBestCmap()
o=subset.Options(); o.layout_features=["kern","ccmp","mark","case","liga"]; o.name_IDs=["*"]; o.notdef_outline=True
s=subset.Subsetter(o); s.populate(unicodes=[x for x in c if x<0x250 or 0x2b0<=x<0x370 or 0x1e00<=x<0x1f00 or 0x2010<=x<0x20d0 and x not in (0x2016,0x2025,0x203b) or x in (0x2122,0x25cf)]); s.subset(f)
c=f.getBestCmap(); gs=f.getGlyphSet(); u=f["head"].unitsPerEm; k=u/1000; glyf=f["glyf"]; hm=f["hmtx"]
def b(n): p=BoundsPen(gs); gs[n].draw(p); return p.bounds
def dec(n,pen): r=DecomposingRecordingPen(gs); gs[n].draw(r); r.replay(pen)
new={}
stem=b(c[ord("l")]); sw=stem[2]-stem[0]; bar=sw*.86
def poly(pen,pts): pen.moveTo(pts[0]); [pen.lineTo(p) for p in pts[1:]]; pen.closePath()
def add(ch,base,draw,width=None):
    p=TTGlyphPen(None); dec(c[ord(base)],p); draw(p); n="x%04X"%ord(ch); new[ch]=(n,p.glyph(),width or hm[c[ord(base)]][0])
def rect(p,x0,y0,x1,y1): poly(p,[(x0,y0),(x0,y1),(x1,y1),(x1,y0)])
def put(x,draw,width):
    """Redraw a letter in place, or give a new code its letter, before any accented letter copies it."""
    p=TTGlyphPen(None); draw(p); g=p.glyph(); n=c.get(ord(x)) or "x%04X"%ord(x)
    if n not in f.getGlyphOrder():
        f.setGlyphOrder(f.getGlyphOrder()+[n]); glyf.glyphOrder=f.getGlyphOrder()
        for t in f["cmap"].tables:
            if t.isUnicode(): t.cmap[ord(x)]=n
        c[ord(x)]=n
    glyf.glyphs[n]=g; g.recalcBounds(glyf); hm[n]=(round(width),g.xMin)
def tail(g):
    p=Cu2QuPen(g,max_err=1); x0,top=stem[0],stem[3]; K=.5523
    R=120*k+sw*.35; t=bar*1.05; r_=max(R-sw,20*k); ry=R-t; W=sw*1.15+105*k
    p.moveTo((x0,top)); p.lineTo((x0+sw,top)); p.lineTo((x0+sw,R))
    p.curveTo((x0+sw,R-ry*K),(x0+sw+r_*(1-K),t),(x0+sw+r_,t)); p.lineTo((x0+W,t)); p.lineTo((x0+W,0)); p.lineTo((x0+R,0))
    p.curveTo((x0+R*(1-K),0),(x0,R*(1-K)),(x0,R)); p.closePath()
put("l",tail,stem[0]*1.45+sw*1.15+105*k)
one=b(c[ord("1")])
def foot(g):
    cx=one[2]-sw/2; h=150*k+sw*.12; dec(c[ord("1")],g); rect(g,cx-h,0,cx+h,bar)
put("1",foot,503*k)
# The signs came with a Japanese character's width, twice what a price or a phone number needs.
SW,SS,SM=540*k,440*k,350*k; sx0=(SW-SS)/2
def across(g,y): rect(g,sx0,y-bar/2,sx0+SS,y+bar/2)
def plus(g,y=None,s_=SS):
    y=SM if y is None else y; x0,m,t,h=(SW-s_)/2,SW/2,bar/2,s_/2
    poly(g,[(x0,y-t),(x0,y+t),(m-t,y+t),(m-t,y+h),(m+t,y+h),(m+t,y+t),(x0+s_,y+t),(x0+s_,y-t),(m+t,y-t),(m+t,y-h),(m-t,y-h),(m-t,y-t)])
def times(g):
    a=.5**.5; m=SW/2; plus(TransformPen(g,(a,a,-a,a,m-a*m+a*SM,SM-a*m-a*SM)),s_=SS*.9)
per=b(c[ord(".")])
def divide(g):
    across(g,SM); m=(per[0]+per[2])/2; mid_=(per[1]+per[3])/2
    for d in(-165*k,165*k): dec(c[ord(".")],TransformPen(g,(1,0,0,1,SW/2-m,SM+d-mid_)))
put("+",plus,SW); put("\u2212",lambda g:across(g,SM),SW); put("×",times,SW); put("÷",divide,SW)
put("=",lambda g:(across(g,SM-90*k),across(g,SM+90*k)),SW)
put("±",lambda g:(plus(g,SM+60*k,SS*.92),across(g,SM-250*k)),SW)
for x in "£¥¢§¶¬°":
    a=b(c[ord(x)]); r_=DecomposingRecordingPen(gs); gs[c[ord(x)]].draw(r_)
    put(x,lambda g:r_.replay(TransformPen(g,(1,0,0,1,40*k-a[0],0))),a[2]-a[0]+80*k)
pw=hm[c[ord(".")]][0]
put("…",lambda g:[dec(c[ord(".")],TransformPen(g,(1,0,0,1,i*pw,0))) for i in range(3)],3*pw)
for t in f["cmap"].tables:
    if t.isUnicode(): t.cmap[0x2010]=t.cmap[0x2011]=c[0x2d]
def mark(pen,name,cx,y0,flip=False,sx=1,dx=0):
    """Draw a mark centred on cx with its bottom at y0."""
    x0,y,x1,y1=b(name); m=(x0+x1)/2
    if flip: dec(name,TransformPen(ReverseContourPen(pen),(sx,0,0,-1,cx-m*sx+dx,y0+y1)))
    else: dec(name,TransformPen(pen,(sx,0,0,1,cx-m*sx+dx,y0-y)))
circ,acute,cedil=c[0x2c6],c[0xb4],c[0xb8]
cap=b(c[ord("H")])[3]; gapl=b(c[ord("ê")])[3]; gapc=b(c[ord("Ê")])[3]; ch=b(circ)[3]-b(circ)[1]
yl,yc=gapl-ch,gapc-ch
def breve(pen,cx,y):
    w,h,t=115*k,92*k,bar*.9
    pen.moveTo((cx-w,y+h)); pen.curveTo((cx-w,y-h*.33),(cx+w,y-h*.33),(cx+w,y+h)); pen.lineTo((cx+w-t,y+h)); pen.curveTo((cx+w-t,y+h*.3),(cx-w+t,y+h*.3),(cx-w+t,y+h)); pen.closePath()
def ogon(pen,x):
    t=bar*.9
    pen.moveTo((x-t*.5,8*k)); pen.curveTo((x-95*k,-60*k),(x-90*k,-175*k),(x+45*k,-160*k)); pen.lineTo((x+45*k,-160*k+t*.85)); pen.curveTo((x-25*k,-118*k),(x-10*k,-55*k),(x+t*.6,8*k)); pen.closePath()
def mid(n): a=b(n); return (a[0]+a[2])/2
def cv(pen): return Cu2QuPen(pen,max_err=1,reverse_direction=False)
for a in "čěňřšžČĚŇŘŠŽĎŤ": 
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,circ,mid(c[ord(B)]),yc if B.isupper() else yl,flip=True))
for a in "ćńśźŕĆŃŚŹŔ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,acute,mid(c[ord(B)])+20*k,yc if B.isupper() else yl))
for a in "őűŐŰ":
    B=U.normalize("NFD",a)[0]
    def dd(p,B=B):
        for d in(-74-sw*.12,84+sw*.12): mark(p,acute,mid(c[ord(B)])+d*k,yc if B.isupper() else yl,sx=1)
    add(a,B,dd)
for a in "ğăĞĂ": 
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: breve(cv(p),mid(c[ord(B)]),yc if B.isupper() else yl))
for a in "şţŞŢ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: mark(p,cedil,mid(c[ord(B)]),b(c[ord("ç")])[1]))
dot=b(c[ord("i")]); 
def dt(p,B,top):
    r=sw*.62; x=mid(c[ord(B)]); y=top+r
    q=cv(p); K=r*.5523
    q.moveTo((x+r,y)); q.curveTo((x+r,y-K),(x+K,y-r),(x,y-r)); q.curveTo((x-K,y-r),(x-r,y-K),(x-r,y)); q.curveTo((x-r,y+K),(x-K,y+r),(x,y+r)); q.curveTo((x+K,y+r),(x+r,y+K),(x+r,y)); q.closePath()
for a in "żėŻİĖ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: dt(p,B,yc if B.isupper() else yl))
for a in "ąęĄĘįĮųŲ":
    B=U.normalize("NFD",a)[0]; add(a,B,lambda p,B=B: ogon(cv(p),b(c[ord(B)])[2]-({"e":130,"U":230}.get(B,40) if B not in "iI" else sw*.55/k)*k))
def slash(p,x,y,w,h): poly(p,[(x-w,y-h),(x-w,y-h+bar*1.15),(x+w,y+h),(x+w,y+h-bar*1.15)])
def L(p,B):
    a=b(c[ord(B)]); x=a[0]+sw/2
    slash(p,x+(25*k if B=="L" else 0),cap*.5,(115 if B=="L" else 100)*k,85*k)
add("ł","l",lambda p:L(p,"l")); add("Ł","L",lambda p:L(p,"L"))
HB=min(bar,40*k+bar*.2)
def hb(p,x0,x1,y): poly(p,[(x0,y),(x0,y+HB),(x1,y+HB),(x1,y)])
d=b(c[ord("d")]); add("đ","d",lambda p:hb(p,d[2]-sw-150*k,d[2]+70*k,d[3]-130*k))
D=b(c[ord("D")]); add("Đ","D",lambda p:hb(p,D[0]-65*k,D[0]+230*k,cap/2-bar/2))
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
        B=first(a); w=hm[c[ord(B)]][0]+(70*k+sw*.6 if B!="L" else 0); q=b(quote)
        x=(stem[2] if B=="l" else b(c[ord(B)])[2])+(55*k if B in "dl" else 25*k if B=="t" else -110*k)
        add(a,B,lambda p,x=x,q=q: mark(p,quote,x+(q[2]-q[0])*.4,cap-(q[3]-q[1])*.8,sx=.8),round(w))
for a in "șțȘȚņļķŅĻĶŗŖĢ":
    if have(a):
        q=b(comma); add(a,first(a),lambda p,B=first(a),q=q: mark(p,comma,(stem[0]+stem[2])/2 if B in "lr" else mid(c[ord(B)]),-60*k-(q[3]-q[1]),sx=.85))
xh=b(c[ord("x")])[3]; lift=stem[3]+yl-xh
add("ĺ","l",lambda p: mark(p,acute,(stem[0]+stem[2])/2+20*k,lift)); add("Ĺ","L",lambda p: mark(p,acute,b(c[ord("L")])[0]+sw/2+60*k,yc))
add("ģ","g",lambda p: dec(c[0x2019],TransformPen(p,(-.85,0,0,-.85,mid(c[ord("g")])+.85*mid(c[0x2019]),yl+.85*b(c[0x2019])[3]))))
tilde,idot=c[0x2dc],"\u0131"
for a in "ĩũĨŨ":
    if have(a): add(a,idot if first(a)=="i" else first(a),lambda p,B=first(a): mark(p,tilde,mid(c[ord(idot if B=="i" else B)]),top(B)))
for a in "ĭŭŏĕĬŬŎĔ":
    if have(a): add(a,idot if first(a)=="i" else first(a),lambda p,B=first(a): breve(cv(p),mid(c[ord(idot if B=="i" else B)]),top(B)))
for a in "ċġĊĠ":
    if have(a): add(a,first(a),lambda p,B=first(a): dt(p,B,top(B)))
if have("Ĥ"): add("Ĥ","H",lambda p: mark(p,circ,mid(c[ord("H")]),yc))
if have("ħ"): a=b(c[ord("h")]); add("ħ","h",lambda p,a=a: hb(p,a[0]-70*k,a[0]+sw+150*k,a[3]-130*k))
order=f.getGlyphOrder()
for ch_,(n,g,w) in new.items():
    glyf.glyphs[n]=g; order.append(n)
f.setGlyphOrder(order); glyf.glyphOrder=order
for ch_,(n,g,w) in new.items():
    g.recalcBounds(glyf); hm[n]=(w,g.xMin)
    for t in f["cmap"].tables:
        if t.isUnicode(): t.cmap[ord(ch_)]=n
W=round(503*k)
for x in "0123456789":
    n=c[ord(x)]; a=b(n); g=glyf[n]; dx=round((W-(a[2]-a[0]))/2-a[0])
    g.coordinates.translate((dx,0)); g.recalcBounds(glyf); hm[n]=(W,g.xMin)
for t in f['cmap'].tables:
    if t.isUnicode():
        for x in [x for x in t.cmap if 0x300<=x<0x370]: del t.cmap[x]
# Equal widths need equal spacing too. A table of zeros for each pair of digits goes first, and the first match wins.
digits=[c[ord(x)] for x in "0123456789"]
for lk in f["GPOS"].table.LookupList.Lookup:
    kinds={getattr(st,"ExtSubTable",st).LookupType for st in lk.SubTable}
    if kinds!={2}: continue
    zero=buildPairPosGlyphsSubtable({(a,z):(buildValue({"XAdvance":0}),None) for a in digits for z in digits},f.getReverseGlyphMap())
    if lk.LookupType==9:
        x=ot.ExtensionPos(); x.Format=1; x.ExtensionLookupType=2; x.ExtSubTable=zero; zero=x
    lk.SubTable.insert(0,zero); lk.SubTableCount=len(lk.SubTable)
h=f["hhea"]; O=f["OS/2"]; h.ascent=O.sTypoAscender=round(.928*u); h.descent=O.sTypoDescender=-round(.244*u); h.lineGap=O.sTypoLineGap=0; O.usWinAscent=round(1.1*u);O.usWinDescent=round(.3*u)
for t in("vhea","vmtx","DSIG","BASE"):
    if t in f: del f[t]
f.save(out); print(out.split("/")[-1],len(new),"letters added")
