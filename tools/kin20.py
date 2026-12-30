"""2.0: everybody who used to be lifelike, out of boxes. Files are named after the kind; the renderer animates them by the names of the parts."""
import sys
from arach23 import *
import beasts
KIN={} # kind -> scale of a unit
M_,W_,G_=map(X,('metal','wood','cloth'));SC=X('scale')
def LG(n,lr,M,hy,pairs,t=3,th=2.2,hip=(3,0,-3,3),tip=None,knee=None,par='body',first=0):
    """n legs, front to back; pairs: (thigh, lift, yaw, thickness)"""
    P=[]
    for i in range(n):
        s=1 if i%2==0 else -1;j=i//2;fl,up,yaw,q=pairs[j%len(pairs)];a=th*q;dn=76.;sh=(hy+hip[1]+fl*np.sin(np.radians(up)))/np.sin(np.radians(dn))
        bx=lambda x0,x1,a,r,t,**k:M(x0 if s>0 else -x1,-a/2,-a/2,x1-x0,a,a,r,t,**k)
        P+=[(f'leg{first+i}',par,(hip[0]*s,hip[1],hip[2]+j*hip[3]),(0,yaw*s,-up*s),[bx(-.6,fl*.6,a*1.15,lr,t),bx(fl*.54,fl+.3,a*.9,lr,t+1),bx(fl-a*.6,fl+a*.6,a*1.3,knee or lr,t+2)]),
            (f'shin{first+i}',f'leg{first+i}',(fl*s,0,0),(0,0,(up+dn)*s),[bx(0,sh*.5,a*.9,lr,t+1),bx(sh*.44,sh*.82,a*.66,lr,t),bx(sh*.78,sh,a*.46,tip or lr,5 if tip else t-1)])]
    return P
def kin(n,S,parts,idle=(),walk=(),hit=None,tw=256):
    P=[]
    for p in parts:P+=p if isinstance(p,list) else [p]
    have={p[0] for p in P};seen=set()
    for p in P:assert p[1] is None or p[1] in seen,(n,p[0],p[1]);assert p[0] not in seen,(n,p[0]);seen.add(p[0])
    iw=[i for i in IW if i[0] in have];IW.clear();legs=sorted(int(p[0][3:]) for p in P if p[0].startswith('leg'));f=1.1 if len(legs)>=6 else .9
    wk=[w(f'leg{i}',1,14 if len(legs)>4 else 0,f,3.14 if (i//2+i)%2 else 0) for i in legs]+[w('body',4,.4,f*2)]+list(walk)
    hit=hit or dict(body=K([0,0,0,0],[4,-14,0,0],[7,12,0,0],[14,0,0,0]),head=K([0,0,0,0],[4,-16,0,0],[7,18,0,0],[14,0,0,0]))
    MOB[n]=dict(size=(1,1),parts=P,idle=[i for i in idle if i[0] in have]+iw,walk=[i for i in wk if i[0] in have],clips=dict(hit={k:v for k,v in hit.items() if k in have}),tw=tw);KIN[n]=S
def jaws(r,l=4,a=1.4,x=1.6,z=-6,y=-1,tip=None,yaw=22):return[*pr('jaw','head',(x,y,z),(6,-yaw,0),[C_(-a/2,-a/2,-l*.6,a,a,l*.65,r,4),C_(-a*.9,-a*.4,-l,a,a*.8,l*.5,tip or r,5)])]
def ants(r,l=4,x=2,y=2,z=-5,rx=-40):return[*pr('ant','head',(x,y,z),(rx,0,24),[C_(-.5,0,-.5,1,l,1,r,3)]),*pr('anq','ant',(0,l,0),(52,0,0),[C_(-.4,0,-.4,.8,l*.9,.8,r,5)])]
JAW=dict(jawL=K([0,0,0,0],[4,0,-34,0],[7,0,22,0],[14,0,0,0]),jawR=K([0,0,0,0],[4,0,34,0],[7,0,-22,0],[14,0,0,0]),head=K([0,0,0,0],[4,-14,0,0],[7,18,0,0],[14,0,0,0]),body=K([0,0,0,0],[4,-8,0,0],[7,8,0,0],[14,0,0,0]))
FEEL=[w('antL',0,9,.13),w('antR',0,9,.13,1.4),w('anqL',0,8,.17),w('anqR',0,8,.17,1),w('jawL',1,6,.11),w('jawR',1,-6,.11),w('tail',0,3,.08)]
def eyes(x,y,z,c='fire',a=1.4,h=1.6):return two_(lambda s:C_(s*x-a/2-.3,y-.3,z,a+.6,h+.6,.8,'pit',0))+two_(lambda s:GL(s*x-a/2,y,z-.15,a,h,.5,c,4))
# ---- ants
def ant(n,S,r,hw=7,jl=4,abd=(8,7,10),lt=None,ex=(),he=(),ae=(),th=1.8,hy=7,ab=None):
    a,b,c=abd;kin(n,S,[('body',None,(0,hy,0),(0,0,0),[*ell(C_,4.6,4.4,8,r,3,.4,-4,4,1),C_(-1,2.2,-1,2,1.2,2,r,5),*ex]),('head','body',(0,.6,-4),(12,0,0),[C_(-hw/2,-2.6,-6,hw,5.6,6.4,r,4),C_(-hw/2+.8,2.6,-5.2,hw-1.6,1,4.6,r,5),*two_(lambda s:C_(s*(hw/2)-.7,-.2,-4.4,1.4,2,2.2,'pit',1)),*two_(lambda s:C_(s*(hw/2)-.5+s*.3,.6,-4,1,.7,.8,'silk',6)),*he]),*jaws(lt or r,jl,1.6,hw*.3,-5.8,-1.6),*ants(r,4.4,1.8,2.8,-4.6),
      ('pt','body',(0,0,4),(-10,0,0),[C_(-1.2,-1,-.4,2.4,3.4,2.4,r,2)]),('tail','pt',(0,.4,2),(-6,0,0),[*ell(C_,a,b,c,ab or r,3,-.4,0,5,2),*ae]),*LG(6,r,C_,hy,[(6,34,42,1),(6,36,0,1),(7,34,-42,1)],3,th,(2,-.6,-2.6,2.4))],FEEL,hit=JAW)
ant('worker',.62,'rust',6,3);ant('ant',.86,'crimson',9,6,lt='black',he=[C_(-3,3.4,-4.6,6,.8,3.6,'black',4)])
ant('fireant',.74,'gore',7,4,ab='black',ae=[GL(-2.2,1.6,2.4,4.4,1.6,1.4,'fire',6),GL(-2.2,1.4,5.6,4.4,1.6,1.4,'fire',5),C_(-.4,-1,9.6,.8,.8,3,'fire',6)])
ant('antqueen',2.1,'wine',9,6,(15,13,24),lt='bone',th=2.6,hy=11,ex=[C_(-3.4,2,-3,6.8,1.4,5.6,'gold',4),*two_(lambda s:M_(s*3.4-.6,2.4,1,1.2,3,1.2,'gold',5))],he=[M_(-4,3.2,-5,8,1.6,5,'gold',4),*[M_(-3.8+i*1.7,4.4,-4.6,1,2.6+(i==2)*1.8+(i%2)*.6,1,'gold',6) for i in range(5)],GL(-.8,3.4,-5.3,1.6,1.2,.5,'gore',6)],ae=[*[C_(-7-(i%2)*.4,-1.6,2+i*4.4,14+(i%2)*.8,2,1.4,'gold',4) for i in range(5)],*[GL(q*7.2-.6,-3.6,4+i*5,1.2,1.8,2.4,'amber',5) for q in(-1,1) for i in range(3)]])
# ---- beetles
def beetle(n,S,sh,r,a=11,b=7,c=13,ex=(),he=(),horn=(),spots=None,seam='black',th=2.4,hy=6,hw=6):
    kin(n,S,[('body',None,(0,hy,1),(0,0,0),[C_(-a*.42,-2.6,-4,a*.84,3,c*.86,r,2),C_(-a/2+.6,-.6,-5.4,a-1.2,b*.62,4.4,r,4),C_(-a/2+1.6,b*.62-.8,-5,a-3.2,1,3.6,r,5),*ex]),*pr('wing','body',(.1,0,-1.2),(0,0,0),[C_(0,-.8,0,a/2,b*.55,c*.82,sh,3),C_(0,b*.55-1,.8,a/2-1.2,b*.34,c*.68,sh,4),C_(0,b*.55+b*.3-1.4,2,a/2-2.8,b*.16,c*.5,sh,5),C_(a*.1,-.4,c*.8,a*.3,b*.4,1.6,sh,3),C_(-.12,b*.7,0,.5,b*.24,c*.7,seam,1),*(spots or [])]),
      ('head','body',(0,.2,-5.2),(8,0,0),[C_(-hw/2,-2,-4,hw,4,4.6,r,4),C_(-hw/2+.8,1.8,-3.4,hw-1.6,.8,3,r,5),*two_(lambda s:C_(s*hw/2-.6,-.4,-3,1.2,1.6,1.8,'pit',1)),*two_(lambda s:C_(s*(hw/2+.15)-.4,.2,-2.6,.8,.6,.8,'silk',6)),*he]),*horn,*LG(6,r,C_,hy,[(6,24,40,1),(6.4,26,0,1),(6.4,24,-40,1)],3,th,(a*.34,-1.6,-3,3.8),tip='horn')],FEEL+[w('wingL',2,2,.07),w('wingR',2,-2,.07)],hit={**JAW,'wingL':K([0,0,0,0],[5,-16,-14,0],[9,0,0,0],[14,0,0,0]),'wingR':K([0,0,0,0],[5,-16,14,0],[9,0,0,0],[14,0,0,0]),**{k:K([0,0,0,0],[4,20,0,0],[7,-34,0,0],[14,0,0,0]) for k in('horn',)}})
beetle('beetle',1.7,'nav_','black',13,8,15,horn=[('horn','head',(0,1.4,-3.4),(-34,0,0),[C_(-1.5,-1.4,-6,3,2.8,6.6,'nav_',4)]),('horn1','horn',(0,0,-5.6),(-26,0,0),[C_(-1.2,-1.2,-5,2.4,2.4,5.4,'nav_',5)]),('horn2','horn1',(0,0,-4.6),(20,0,0),[*two_(lambda s:C_(s*1.4-.7,-.8,-3.4,1.4,1.8,3.8,'horn',5))])],he=[C_(-1.6,-1.6,-5.4,3.2,2,1.8,'nav_',3)])
beetle('ladybird',.72,'gore','black',11,9,11,spots=[C_(1.6,4.6,1.6,2.2,2.2,2.2,'pit',1),C_(2.6,3.2,5,2.3,2.,2.2,'pit',1),C_(.4,5.6,5.2,1.6,1.3,2,'pit',1),C_(3.6,1,2,2.1,2,2.2,'pit',1),C_(3.6,1,6.2,2.1,1.6,1.8,'pit',1)],he=[*two_(lambda s:C_(s*2-.8,1.2,-4.2,1.6,1.2,.6,'silk',6))],horn=ants('black',2.4,1.4,1.6,-3),th=1.7,hy=4.4)
beetle('scarab',1.,'teal','lap_',12,8,13,seam='gold',ex=[M_(-4.6,1.6,-5.8,9.2,1,4.6,'gold',4)],he=[M_(-3.4,-2.2,-5,6.8,1.6,2,'gold',4),*[M_(-3.2+i*1.5,-2,-6,.9,1.2,1.4,'gold',5) for i in range(5)]],spots=[GL(1.6,5,2.6,1.6,.7,1.6,'fire',6)])
beetle('stagbeetle',1.35,'brn_','umber',12,7,15,hw=8,horn=[*pr('jaw','head',(2.4,-.4,-3.6),(-6,-26,0),[C_(-1.1,-1,-6,2.2,2,6.4,'crimson',3),C_(-1.8,-.7,-4.2,1.2,1.4,1.4,'crimson',5)]),*pr('jax','jaw',(0,0,-5.6),(0,50,0),[C_(-.9,-.8,-6,1.8,1.6,6.4,'crimson',4),C_(-1.9,-.6,-4,1.4,1.2,1.4,'horn',5),C_(-.5,-.5,-7.4,1,1,1.8,'horn',5)])])
# ---- bees and hornets
def bee(n,S,r1,r2,M=C_,fat=1.,st=4,ex=(),he=(),ey='pit',ruff=None):
    R=lambda i:r1 if i%2==0 else r2;kin(n,S,[('body',None,(0,8,0),(0,0,0),[*ell(M,7*fat,6.6*fat,8,r1,4,.4,-4,4,1),*([F_(-3.8*fat,-2.6,-4.4,7.6*fat,6.6,3,ruff,5)] if ruff else []),*ex]),('head','body',(0,.6,-4),(10,0,0),[C_(-3,-2.8,-4.4,6,5.8,4.8,r1,5),*two_(lambda s:C_(s*3-1.1,-1.8,-4.8,2.2,4.4,3.4,ey,2)),*two_(lambda s:C_(s*3.3-.6,.8,-5,1.2,1,.6,'silk',6)),C_(-1.4,-2.4,-5,2.8,2,.9,r2,2),*he]),*jaws('horn',2.6,1.1,1.2,-4.2,-2.4),*ants(r2,3.6,1.4,2.8,-3.6),
      ('tail','body',(0,.2,3.6),(-20,0,0),[M(-(6.6-i*.9)*fat/2,-(6.2-i*.8)*fat/2-.2,i*2.1,(6.6-i*.9)*fat,(6.2-i*.8)*fat,2.3,R(i+1),4 if i%2 else 3) for i in range(5)]),('sting','tail',(0,-.4,10),(-14,0,0),[C_(-.5,-.5,0,1,1,st,'pit',2)]),
      *pr('wing','body',(2,3.4,-1),(14,-38,10),[C_(0,-.1,-2,15,.4,.9,r2,4),G_(1,-.05,-1.2,13.6,.3,3.2,'slk_',6),G_(4,-.05,2,8,.3,1.4,'slk_',5),C_(5,-.02,-1.2,.6,.34,3.4,r2,4),C_(10,-.02,-1.2,.6,.34,3.2,r2,4)]),*pr('hind','body',(1.8,3,1.6),(10,-64,6),[C_(0,-.1,-1.4,10,.4,.8,r2,4),G_(1,-.05,-.7,8.6,.3,2.8,'slk_',6),C_(5,-.02,-.7,.6,.34,2.8,r2,4)]),
      *[q for i in range(6) for s in((1 if i%2==0 else -1),) for q in((f'leg{i}','body',(2.2*s,-2.6,-2.4+i//2*2.2),(26,0,-30*s),[C_(-.5,-3,-.5,1,3.4,1,r2,3)]),(f'shin{i}',f'leg{i}',(0,-2.8,0),(-50,0,24*s),[C_(-.4,-3,-.4,.8,3.2,.8,r2,4)]))]],FEEL+[w('wingL',2,40,2.4),w('wingR',2,-40,2.4),w('hindL',2,34,2.4,.5),w('hindR',2,-34,2.4,.5),w('body',4,.8,.2)],hit=dict(body=K([0,0,0,0],[4,-20,0,0],[7,26,0,0],[14,0,0,0]),tail=K([0,0,0,0],[4,24,0,0],[7,-64,0,0],[14,0,0,0])))
bee('hornet',.95,'amber','black',st=5,ey='brown',he=[C_(-1.8,2.8,-3.6,3.6,.8,2.6,'fire',5)]);bee('bumblebee',.8,'black','gold',F_,1.35,2.6,ruff='gold');bee('honeyguard',1.05,'honeyg','umber',F_,1.05,4,ruff='mane',ex=[M_(-4,3,-3,8,1.2,5.4,'gold',4),*two_(lambda s:M_(s*3.8-1.2,-1,-2.6,2.4,4.4,4.6,'gold',3))],he=[M_(-3.4,2.6,-4.8,6.8,1.4,4.4,'gold',5),M_(-.8,3.8,-4.6,1.6,2,1.2,'gold',6)])
# ---- mantises
def mantis(n,S,r,r2,ey='amber',petal=None,ex=(),he=(),wings=None,th=1.6,hy=14,ae=()):
    P=lambda s=1.:[C_(s*0-1.6,-5.4,-1.4,3.2,6,2.8,petal,5),C_(-2.6,-4.6,-.6,5.2,3.6,1.2,petal,6)] if petal else []
    kin(n,S,[('body',None,(0,hy,0),(0,0,0),[C_(-2.6,-2,-3,5.2,4,6,r,3),C_(-2,1.8,-2.4,4,.8,4.8,r,5)]),('tail','body',(0,.2,2.6),(8,0,0),[*ell(C_,6,5.4,14,r,3,-.4,0,5,1),C_(-1.2,-3,12.6,2.4,1,3,r2,4),*ae]),*pr('wing','tail',(.4,2.4,.4),(0,6,-6),[C_(-.4,0,0,3.4,.7,13.4,wings or r,5),C_(.2,.6,1,2,.4,11,wings or r,6)]),
      ('neck','body',(0,1,-2.4),(-56,0,0),[C_(-1.5,-1.5,-11,3,3,11.6,r,4),C_(-2.4,-1.2,-10.4,4.8,2.6,6,r,5),C_(-.5,1.4,-10,1,.7,9.4,r2,5),*ex]),('head','neck',(0,.4,-10.8),(58,0,0),[C_(-2.6,-1.4,-3,5.2,3.4,3.4,r,5),C_(-1.2,-3,-2.8,2.4,2,2.4,r,4),*two_(lambda s:C_(s*3.1-1.4,-.4,-3.4,2.8,3.4,3.2,ey,5)),*two_(lambda s:C_(s*3.3-.4,1,-3.7,.9,1.2,.5,'pit',0)),*he]),*ants(r2,5,1.2,1.8,-1.4,-20),
      *pr('arm','neck',(2.2,-1,-8.6),(70,-14,0),[C_(-1.1,-1.1,-8,2.2,2.6,8.4,r,4),*[C_(-.4,-2,-7+i*2.2,.8,1.2,.9,'horn',6) for i in range(3)]]),*pr('fore','arm',(0,0,-7.6),(-118,0,0),[C_(-.9,-.9,-8,1.8,2,8.4,r,5),*[C_(-.4,-1.9,-7+i*1.9,.8,1.2,.8,'horn',6) for i in range(4)],C_(-.5,-.6,-11,1,1.2,3.4,'horn',5)]),*LG(4,r,C_,hy,[(9,36,24,1),(10,38,-34,1)],3,th,(2,-.6,-1.6,3.4))]+([(f'pe{i}',f'leg{i}',(5*(1 if i%2==0 else -1),0,0),(0,0,0),P()) for i in range(4)] if petal else []),
      FEEL+[w('head',1,9,.05),w('neck',0,2.4,.07),w('armL',0,4,.08),w('armR',0,4,.08,.9),w('foreL',0,5,.08,.6),w('foreR',0,5,.08,1.5)],hit=dict(neck=K([0,0,0,0],[4,-12,0,0],[7,26,0,0],[14,0,0,0]),armL=K([0,0,0,0],[4,14,0,0],[7,-40,10,0],[14,0,0,0]),armR=K([0,0,0,0],[4,14,0,0],[7,-40,-10,0],[14,0,0,0]),foreL=K([0,0,0,0],[4,-20,0,0],[7,96,0,0],[10,10,0,0],[14,0,0,0]),foreR=K([0,0,0,0],[4,-20,0,0],[7,96,0,0],[10,10,0,0],[14,0,0,0])))
mantis('mantis',1.2,'leaf','moss');mantis('orchidmantis',.9,'pink','ros_','pink',petal='pink',wings='silk',he=[C_(-.6,2,-2.4,1.2,2,1.2,'pink',6)]);mantis('ghostmantis',1.1,'umber','brown','rust',wings='brown',he=[C_(-1.2,2,-2.6,2.4,3.6,1.4,'umber',5),C_(-.4,5,-2.4,1.6,2,1,'umber',4)],ex=[*two_(lambda s:C_(s*3-1.2,-.8,-9,2.4,1,3.4,'brown',4)),*two_(lambda s:C_(s*2.8-1,-.8,-4,2,1,2.6,'brown',5))],ae=[*two_(lambda s:C_(s*3.6-1.2,-1,3+q*4,2.4,.9,2.6,'brown',4) if (q:=1) else 0)])
mantis('mantisdragon',2.5,'leaf','gold','fire',wings='crimson',th=2.,hy=15,he=[*two_(lambda s:C_(s*1.7-.6,1.8,-1.6,1.2,3,1.2,'horn',4)),*two_(lambda s:C_(s*2.3-.5,4.4,-.8,1,2.6,1,'horn',6)),C_(-1.6,-2.6,-6,3.2,2.6,3.4,'leaf',5),*two_(lambda s:GL(s*.9-.4,-.7,-6.2,.8,.7,.5,'fire',6)),*[Bo(-1.4+i*.9,-3.5,-5.6,.6,1.2,.7,'bone',6) for i in range(4)]],ex=[*[C_(-.7,2,-10+i*2.4,1.4,2.2-(i%2)*.6,1.6,'gold',5) for i in range(4)]],ae=[*[C_(-.7,2.6,1.6+i*2.6,1.4,2-(i%2)*.6,1.6,'gold',5) for i in range(4)],GL(-1.6,-3.2,3,3.2,.8,7,'fire',5)])
# ---- scorpions
def scorpion(n,S,r,r2,tip='amber',ex=(),big=1.):
    kin(n,S,[('body',None,(0,6,0),(0,0,0),[C_(-5,-2,-6,10,4.4,7,r,4),C_(-4.2,2.2,-5,8.4,1,5.4,r,5),*[C_(-4.6+i*.4,-1.8,1+i*2.4,9.2-i*.8,4-i*.3,2.6,r,3+i%2) for i in range(4)],*ex]),('head','body',(0,0,-5.6),(0,0,0),[C_(-3.4,-1.8,-2.4,6.8,3.8,3,r,5),*two_(lambda s:GL(s*1.1-.5,1.2,-2.7,1,1,.5,tip,6)),*two_(lambda s:GL(s*2.8-.4,.6,-2.6,.8,.7,.5,tip,5))]),*jaws(r2,2.6,1.3,1.1,-2,-1.2),
      *[(f'tail{i}','body' if i==0 else f'tail{i-1}',(0,.6,10) if i==0 else (0,0,4.4),((26,30,34,36,34)[i],0,0),[C_(-2.3+i*.16,-2+i*.12,0,4.6-i*.32,4-i*.24,4.8,r,4-i%2),C_(-.8,1.8-i*.1,1,1.6,1,2.4,r2,5)]) for i in range(5)],('sting','tail4',(0,0,4.4),(36,0,0),[C_(-1.9,-1.8,0,3.8,3.6,4,tip,4),GL(-1.1,1.4,.8,2.2,.8,2,tip,6),C_(-.7,-1,3.8,1.4,1.4,2.6,'pit',3),C_(-.4,-2.4,5.6,.8,2,.9,'horn',5)]),
      *pr('arm','body',(4.4,0,-5),(0,-42,0),[C_(-1.2,-1.2,-6.6,2.4,2.4,7,r,4)]),*pr('claw','arm',(0,0,-6.2),(0,62,0),[C_(-2.4*big,-2,-6,4.8*big,4,6.4,r2,4),C_(-1.7*big,1.8,-5.2,3.4*big,.8,4.6,r2,5),C_(-2.4*big,-1.2,-11,1.8*big,2.4,5.4,r2,5)]),*pr('pinch','claw',(1.3*big,0,-5.6),(0,-8,0),[C_(-.8,-1,-5.4,1.7,2,5.8,'horn',4)]),*LG(8,r,C_,6,[(6,30,34,1),(6.4,32,12,1),(6.6,32,-12,1),(7,30,-36,1)],3,1.9,(3.8,-.8,-3.6,2.5))],
      FEEL+[w(f'tail{i}',0,2.4,.07,-i*.5) for i in range(5)]+[w('armL',1,4,.07),w('armR',1,-4,.07),w('pinchL',1,9,.12),w('pinchR',1,-9,.12)],hit={**{f'tail{i}':K([0,0,0,0],[4,-10,0,0],[7,18,0,0],[14,0,0,0]) for i in range(5)},'armL':K([0,0,0,0],[4,0,-20,0],[7,0,24,0],[14,0,0,0]),'armR':K([0,0,0,0],[4,0,20,0],[7,0,-24,0],[14,0,0,0])})
scorpion('stinger',1.15,'snd_','rust');scorpion('emperor',2.1,'black','nav_','venom',big=1.25,ex=[M_(-3.4,3,-5.6,6.8,1,4,'gold',4),*[M_(-3+i*1.6,3.8,-5,.9,1.6+(i%2)*1.2,.9,'gold',6) for i in range(5)],*[C_(-.7,2,1.4+i*2.4,1.4,1.6,1.4,'gold',4) for i in range(4)]])
# ---- those with many legs
def pede(n,S,r,lr,k=9,a=7,h=3.6,sl=3.4,ll=(4,5),up=16,hr=None,ex=None,he=(),jl=3.4,tail=True,hy=4,al=6,step=2,th=1.1):
    P=[('body',None,(0,hy,-k*sl*.42),(0,0,0),[C_(-a*.46,-h*.45,-1.6,a*.92,h*.9,3.6,r,3),C_(-a*.34,h*.4,-1.2,a*.68,.8,2.8,r,5)]),('head','body',(0,0,-1.4),(6,0,0),[C_(-a*.48,-h*.42,-4.4,a*.96,h*.9,4.6,hr or r,4),C_(-a*.36,h*.44,-3.8,a*.72,.7,3.6,hr or r,5),*eyes(a*.34,.1,-4.6,'fire',.9,.9),*he]),*jaws('horn',jl,1.2,a*.26,-4,-h*.3),*ants(lr,al*.6,a*.28,h*.3,-4,-62)];N0=0
    for i in range(k):
        aa=a*(1-.35*(i/(k-1))**2.4);P+=[(f'seg{i}','body' if i==0 else f'seg{i-1}',(0,0,1.6 if i==0 else sl),(0,0,0),[C_(-aa/2,-h*.45,0,aa,h*.88,sl-.3,r,3+i%2),C_(-aa*.36,h*.38,.3,aa*.72,.8,sl-1,r,5),C_(-aa*.3,-h*.6,.2,aa*.6,.8,sl-.6,lr,2),*(ex(i,aa) if ex else [])])]
        if i%step==0 or step==1:
            P+=LG(2,lr,C_,hy,[(ll[0],up,20-40*i/(k-1),1)],4,th,(aa*.42,-h*.2,sl*.45,0),par=f'seg{i}',first=N0);N0+=2
    if tail:P+=[*pr('cer',f'seg{k-1}',(a*.2,0,sl-.6),(0,18,0),[C_(-.6,-.5,0,1.2,1,ll[1]*1.4,lr,5)])]
    kin(n,S,P,FEEL+[w(f'seg{i}',1,1.6,.07,i*.5) for i in range(k)],walk=[w(f'seg{i}',1,3,.4,-i*.6) for i in range(k)],hit={**JAW,'seg0':K([0,0,0,0],[4,-10,0,0],[7,8,0,0],[14,0,0,0])})
pede('spine',1.05,'bone','oldbone',9,5,5,3.4,(7,7),30,he=[Bo(-2,1.8,-4,4,1.4,3.4,'bone',5)],ex=lambda i,a:[Bo(-.6,2,.6,1.2,3.4-(i%2),1.2,'bone',6),GL(-.9,-1.4,sl_-.2 if 0 else 2.9,1.8,1.6,.5,'gore',4)],hy=8,th=1.2)
pede('centipede',1.05,'amber','rust',10,7,3.4,3.4,(5,5),22,hr='crimson',hy=4.6);pede('tigerpede',1.15,'fire','amber',11,8,3.6,3.4,(5.4,5),22,hr='black',ex=lambda i,a:[C_(-a/2-.1,-1.5,2.2,a+.2,3.1,.9,'pit',1)],hy=4.8)
pede('housepede',.9,'snd_','ltx_',8,5,3,3,(9,9),40,hr='ltx_',ex=lambda i,a:[C_(-.8,1.4,0,1.6,.5,2.8,'umber',3)],hy=6,al=12,step=1,th=.8)
pede('millipede',.85,'black','crimson',12,6,5.4,2.6,(2.4,2),10,hr='black',ex=lambda i,a:[C_(-a/2-.12,-1,1.7,a+.24,3.6,.8,'crimson',4)],hy=3.6,step=2,jl=1.6,tail=False,th=1.)
pede('scolomother',2.3,'crimson','amber',12,9,4.6,3.6,(6,6),26,hr='wine',jl=6,hy=6,al=8,th=1.5,he=[*[C_(-3.6+i*1.8,2.2,-3+abs(i-2)*.5,1.1,3.2-abs(i-2)*.7,1.1,'gold',5) for i in range(5)]],ex=lambda i,a:[*two_(lambda s:C_(s*a*.3-.6,2,1,1.2,2.6-(i%2)*.8,1.2,'horn',5)),GL(-.8,2.1,.8,1.6,.6,1.6,'fire',5)])
# ---- snakes; the serpent lost the legs that were never his
def snake(n,S,r,r2,k=12,a=5,sl=3.4,hood=None,he=(),pat=None,hw=6,neck=0,ex=None):
    P=[('body',None,(0,a*.5+.2,-k*sl*.4),(-neck*.9,0,0),[SC(-a*.5,-a*.45,-1.6,a,a*.9,4,r,4)]),*([('nk','body',(0,0,-1.2),(neck*.2,0,0),[SC(-a*.46,-a*.44,-11,a*.92,a*.88,11.4,r,4),SC(-a*.36,-a*.5,-10.6,a*.72,.7,11,r2,5),*(hood or [])])] if neck else []),('head','nk' if neck else 'body',(0,0,-10.6 if neck else -1.4),(neck*.72,0,0),[SC(-hw/2,-1,-6,hw,2.8,6.4,r,4),SC(-hw*.36,1.6,-5.4,hw*.72,.8,5,r,5),SC(-hw*.38,-1,-7.6,hw*.76,2.2,2,r,5),*two_(lambda s:C_(s*hw*.46-.6,.2,-4.6,1.2,1.4,1.6,'pit',0)),*two_(lambda s:GL(s*(hw*.46+.35)-.4,.5,-4.4,1,1,1,'amber',4)),*he]),('jaw','head',(0,-1,-.6),(4,0,0),[SC(-hw*.4,-1.3,-6,hw*.8,1.3,6,r2,5),*two_(lambda s:Bo(s*hw*.24-.3,0,-5.6,.6,1.6,.6,'bone',6))]),('tongue','jaw',(0,-.2,-6),(0,0,0),[C_(-.3,0,-3,.6,.3,3.2,'gore',5),*two_(lambda s:C_(s*.5-.2,0,-4.2,.4,.3,1.4,'gore',6))])]
    for i in range(k):
        q=1-.75*(i/(k-1))**2;aa=a*q*(1.12 if 1<i<k*.5 else 1);P+=[(f'seg{i}','body' if i==0 else f'seg{i-1}',(0,0,2 if i==0 else sl),(neck*.9 if i==0 else 0,0,0),[SC(-aa/2,-aa*.45,0,aa,aa*.86,sl+.2,r,3+(i%3==0)),SC(-aa*.36,aa*.38,.2,aa*.72,.6,sl-.4,r,5),SC(-aa*.4,-aa*.5,0,aa*.8,.6,sl+.1,r2,5),*(pat(i,aa) if pat else []),*(ex(i,aa) if ex else [])])]
    kin(n,S,P,[w('head',1,6,.06),w('jaw',0,4,.09),w('tongue',0,16,.5)]+[w(f'seg{i}',1,5,.07,i*.6) for i in range(k)],walk=[w(f'seg{i}',1,9,.4,-i*.6) for i in range(k)],hit=dict(head=K([0,0,0,0],[4,-26,0,0],[7,22,0,0],[14,0,0,0]),jaw=K([0,0,0,0],[4,46,0,0],[7,2,0,0],[14,0,0,0]),nk=K([0,0,0,0],[4,20,0,0],[7,-30,0,0],[14,0,0,0]),body=K([0,0,0,0],[4,-8,0,0],[7,8,0,0],[14,0,0,0])))
dia=lambda c,t=3:lambda i,a:[SC(-a*.3,a*.42,.6,a*.6,.5,sl2:=2,c,t),*two_(lambda s:SC(s*a*.5-.25,-a*.1,1.6*(i%2),.5,a*.4,1.6,c,t))]
snake('viper',1.15,'snd_','ltx_',11,5,3.,pat=dia('brown'),he=[*two_(lambda s:Bo(s*1.6-.4,2.2,-4.4,.8,1.8,.8,'horn',5))]);snake('cobra',.85,'umber','snd_',13,5,3.2,neck=62,hood=[SC(-7,-1.2,-11.4,14,1.8,6.4,'umber',4),SC(-5.6,-1.2,-5.4,11,1.6,2.6,'umber',3),SC(-5.6,-1.7,-10.8,11.2,.7,7,'snd_',5),*two_(lambda s:C_(s*3.6-1.2,.5,-9.6,2.4,.5,2.4,'pit',1)),SC(-5,-1,-13,10,1.4,1.8,'umber',5)],pat=lambda i,a:[SC(-a/2-.1,-a*.3,.4,a+.2,a*.74,1,'snd_',4)] if i%2 else [])
FEA=lambda c,n_=3:lambda i,a:[C_(-.6,a*.4,.6,1.2,1.8+(i%2)*.8,1.8,c,5)] if i<8 else []
snake('serpent',1.15,'mos_','ltx_',14,6,3.6,hw=7.4,neck=24,hood=[],pat=dia('gold',4),ex=FEA('rust'),he=[*two_(lambda s:C_(s*2.6-.6,2,-2,1.2,1.4,4.4,'horn',4)),*[C_(-.5,2.2,-5+i*1.6,1,1.4+i*.5,1.2,'rust',5) for i in range(3)]])
snake('serpentmother',2.1,'wine','ltx_',16,8,4.2,hw=10,neck=52,hood=[SC(-10,-1.6,-11,20,2,7,'wine',3),SC(-7.6,-1.5,-4.4,15.2,1.8,3,'wine',2),SC(-8.4,-2.1,-10.4,16.8,.7,8,'ltx_',5),*two_(lambda s:GL(s*6-1.2,.3,-9,2.4,.5,3,'fire',4)),SC(-8,-1.4,-13,16,1.6,2.2,'wine',4)],pat=dia('gold',4),ex=FEA('gold'),he=[M_(-5.2,2,-5.4,10.4,1.2,4.6,'gold',4),*[M_(-4.8+i*2.2,3,-5,1,2.6-abs(i-2)*.8+1.4,1,'gold',6) for i in range(5)],*two_(lambda s:Bo(s*4.6-.8,1.4,-1.6,1.6,1.6,6,'horn',4)),*two_(lambda s:Bo(s*4.9-.6,2,3.6,1.2,1.2,3.6,'horn',6))])
def export():
    for n in KIN:
        a=np.asarray(beasts.preview(n,300).convert('RGBA'));y,x=np.where(a[...,3]>0) # the egg shows the animal
        q=Image.fromarray(a).crop((x.min(),y.min(),x.max()+1,y.max()+1));r=max(q.size);p=Image.new('RGBA',(r,r));p.paste(q,((r-q.width)//2,(r-q.height)//2));b=np.asarray(p).astype(float);f=b[...,3:]/255
        q=np.asarray(Image.fromarray(np.dstack([b[...,:3]*f,b[...,3]]).astype(np.uint8)).resize((30,30),Image.BOX)).astype(float);q=np.pad(q,((1,1),(1,1),(0,0)));al=q[...,3]>105;c=np.where(al[...,None],q[...,:3]/np.maximum(q[...,3:]/255,.1)*1.12,0);z=np.pad(al,1);e=(z[:-2,1:-1]|z[2:,1:-1]|z[1:-1,:-2]|z[1:-1,2:])&~al;c[e]=(12,8,16)
        Image.fromarray(np.dstack([c.clip(0,255),(al|e)*255]).astype(np.uint8)).save(beasts.A_+f'textures/item/{n}_spawn_egg.png')
def main():
    A=sys.argv
    if len(A)>1 and A[1]!='build':
        N_=[n for n in KIN if n in A[1].split(',')] if A[1]!='all' else list(KIN);z=int(A[2]) if len(A)>2 else 380;c=5;S=Image.new('RGB',(c*z,-(-len(N_)//c)*z),(92,100,108));cl=A[3] if len(A)>3 else None
        for i,n in enumerate(N_):q=beasts.preview(n,z,yaw=int(A[5]) if len(A)>5 else -42,clip=cl,at=float(A[4]) if len(A)>4 else 0);S.paste(q,(i%c*z,i//c*z),q)
        S.save('/tmp/m.jpg',quality=88);return
    export();print('kin',len(KIN))
from kin20b import lords;lords(globals())
if __name__=='__main__':main()
