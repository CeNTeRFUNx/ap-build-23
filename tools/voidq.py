"""Mother of the Void, third body. One idea, read from any distance: a black spider queen under an ivory crown,
with a night sky burning inside the cage of her abdomen. No human parts, nothing thin that does not matter."""
import numpy as np,cv2
from mesh import *
import mesh as _m
from tex import noise,ridge,lerp,g1
A=lambda *v:np.array(v,float)
_m.REG['plate']=(0,.875,.5,1)
P=dict(h=1.12,ceph=(.52,.32,.66),abd=(.86,.78,1.20),abdy=.52,r=.086,eyes='horror',chel=(.17,.6),fang=.7,arms=(),armrest=(0,0,0),armd=(0,-.8,.6),hair=0.,custom=1,barb=0,spk=0,teeth=0,lump=0,
 legs=[(1.66,1.56,1.86),(1.46,1.38,1.60),(1.34,1.24,1.46),(1.66,1.52,1.80)],reach=[3.05,2.78,2.52,3.10],ang=[36,70,108,146],zz=[.82,.62,.42,.22])
def smooth(x):x=np.clip(x,0,1);return x*x*(3-2*x)
def blade(path,W,H,up=(0,1,0),bend=0.,sharp=1.35,rings=0,rk=0.,twist=0.):
    """horns, plates, ribs, claws: a lens section swept along a curve; W = half width, H = half thickness, bend = curl of the edges"""
    path=np.array(path,float);n=len(path);g=np.linspace(0,1,n);pi=PI(g,path);wi=PI(np.linspace(0,1,len(W)),W);hi=PI(np.linspace(0,1,len(H)),H);up=unit(A(*up))
    def f(s,t):
        s=np.clip(s,0,1);p=pi(s);d=unit(pi(np.clip(s+.01,0,1))-pi(np.clip(s-.01,0,1)));x=unit(np.cross(np.broadcast_to(up,d.shape),d));y=np.cross(d,x)
        if twist:c,q=np.cos(twist*s)[...,None],np.sin(twist*s)[...,None];x,y=x*c+y*q,y*c-x*q
        a=2*np.pi*t;sa,ca=np.sin(a),np.cos(a);k=1+(rk*(np.abs(np.sin(np.pi*rings*s))**.6-.5)*np.clip(1.25-s,0,1) if rings else 0);w=wi(s)*k;h=hi(s)*k;u=np.sign(sa)*np.abs(sa)**(1/sharp if sharp>1 else 1);v=np.sign(ca)*np.abs(ca)**sharp
        return p+x*(w*u)[...,None]+y*(h*v-bend*w*u*u)[...,None]
    return f
def mir(q,fn,ns,nt,reg,**k):
    for sd in(1,-1):surf(q,(lambda s,t,sd=sd:fn(s,t)*A(sd,1,1)),ns,nt,reg,**k)
def build(name='voidmother',lod=0,q=None):
    _m.rng=np.random.default_rng(7);k=[.80,.50,.30][lod];R=lambda n,m=3:max(m,int(round(n*k)));p=P;cx,cy,cz=p['ceph'];Lc=2*cz;ax,ay,az=p['abd'];Y=p['abdy'];r=p['r'];parts=[]
    def N(n,pv=(0,0,0),em=0,dir=None,open=0):
        g=Part(n,pv);g.em=em
        if dir is not None:g.dir=A(*dir);g.open=open
        parts.append(g);return g
    ao=lambda P_,n:.42+.58*np.clip(n[...,1]*.65+.55,0,1)
    # ---- carapace: a broad shield, high at the back, dropping to the face
    def ceph(s,t):
        s=np.clip(s,1e-4,1-1e-4);a=2*np.pi*t;w=cx*np.sin(np.pi*s)**.50*(1-.22*smooth((s-.62)/.38));sa,ca=np.sin(a),np.cos(a);x=w*np.sign(sa)*np.abs(sa)**.85;kx=np.abs(x)/cx
        top=cy*np.sin(np.pi*s)**.55*(1.05+.42*np.exp(-((s-.70)/.20)**2)-.10*np.exp(-((s-.36)/.10)**2));y=np.where(ca>0,top*np.abs(ca)**.80,-cy*.60*np.sin(np.pi*s)**.6*np.abs(ca)**.9);u=np.clip(ca*3,0,1)
        an=np.arctan2(kx,(s-.36)*1.9);y=y-u*cy*.20*np.maximum(0,np.cos(an*8))**4*np.clip(kx*3,0,1)*np.clip(1.2-kx,0,1);y=y+u*cy*.16*np.exp(-(kx/.07)**2)*np.sin(np.pi*s);P_=np.stack([x,y,Lc*s],-1);P_[...,1]+=fbm(P_,3.5,3,3)*.010;return P_
    c=N('ceph');surf(c,ceph,R(40),R(38),'ceph',ao=ao)
    surf(c,blade([(0,.02,.12),(0,.10,-.10),(0,.20,-.30)],[.20,.15,.17],[.17,.13,.15],sharp=1),R(9),R(12),'leg',vr=(.05,.2),ao=ao) # waist
    att=[(.44*np.sin(np.pi*z)**.35,-.02,Lc*z) for z in p['zz']]
    for (x,y,z),an in zip(att,p['ang']):
        for sd in(-1,1):d=A(sd*np.sin(np.radians(an)),.03,np.cos(np.radians(an)));o=A(sd*x*.62,y-.02,z);surf(c,blade([o-d*.05,o+d*.14,o+d*.30],[r*1.2,r*1.75,r*1.25],[r*1.1,r*1.6,r*1.15],sharp=1),R(8),R(12),'leg',vr=(0,.12),ao=ao)
    # ---- ivory: overlapping shields over the back, each with a crest
    q=N('x1')
    for i in range(5):
        u=i/4;z0=Lc*(.90-.185*i);y0=ceph(np.array([z0/Lc]),np.array([0.]))[0,1];w=[.20,.31,.37,.35,.27][i];z1=z0-.44;y1=y0+.10+.045*i
        surf(q,blade([(0,y0+.02,z0-.02),(0,y0+.13,z0-.16),(0,y0+.20+.02*i,z0-.30),(0,y1+.22,z1-.10)],[.012,.034,.036,.002],[.02,.05,.055,.003],up=(0,0,1)),R(14),R(8),'plate',vr=(.05,1))
        surf(q,blade([(0,y0-.03,z0),(0,y0+.055,z0-.12),(0,y0+.105+.02*i,z0-.29),(0,y1+.10,z1)],[.02,w*.86,w,.015],[.012,.045,.042,.006],bend=.62,sharp=1.7),R(20),R(24),'ceph',ur=(.05,.95),vr=(.1,.9),ao=lambda P_,n:.55+.45*np.clip(n[...,1]*.6+.5,0,1))
    # crown: three pairs of horns out of the shield rim, long and slow curves, ivory running to black
    H=[((.20,.38,.62),(.40,.88,.42),(.62,1.50,.06),(.62,2.10,-.26),(.36,2.62,-.34),.098),((.32,.30,.44),(.72,.62,.20),(1.06,1.12,-.20),(1.16,1.66,-.56),(.98,2.10,-.80),.080)]
    for *K,w in H:
        mir(q,blade(K,[w*1.25,w*1.05,w*.86,w*.52,.004],[w*1.15,w*.92,w*.70,w*.40,.004],up=(.3,.2,1),sharp=1.15,rings=17,rk=.13),R(54),R(12),'plate',vr=(0,1),ur=(0,1))
        mir(q,ell(A(*K[0]),(w*1.55,w*1.2,w*1.5)),R(8),R(12),'leg',vr=(.0,.1),shade=.8)
    # ---- the head: long ivory mask of a spider, eight eyes, jaws like scythes
    hp=A(0,.16,Lc*.90);q=N('head1',hp);EYES=[(.128,-.02,.100),(.285,.085,.062),(.120,.235,.046),(.238,.285,.034)];MW=.43;MH=1.22;MT=.50
    def mask(s,t):
        s=np.clip(s,1e-4,1-1e-4);a=2*np.pi*t;sa,ca=np.sin(a),np.cos(a);pr=np.sin(np.pi*s)**.50;y=MT-MH*s;w=MW*pr*(1-.62*smooth((s-.38)/.62)**.8);x=w*np.sign(sa)*np.abs(sa)**.88;ax_=np.abs(x);kx=ax_/MW;f=np.clip(ca*3,0,1);z=np.where(ca>0,.34*pr*np.abs(ca)**.72,-.22*pr*np.abs(ca))
        z=z+f*(.10*np.exp(-(x/.040)**2)*np.sin(np.pi*np.clip(s*1.05,0,1))) # keel from crown to chin
        z=z-f*.05*np.exp(-((ax_-.20)/.05)**2)*smooth((s-.55)/.2) # hollow cheeks
        for ex,ey,er in EYES:z=z-f*.60*er*np.exp(-(((ax_-ex)**2+(y-ey)**2)/(er*1.10)**2)**1.6)
        z=z+f*.105*np.exp(-((y-(-.02+.100*.55+.62*(ax_-.05)))/.036)**2)*smooth((ax_-.015)/.05)*(1-smooth((ax_-.30)/.10)) # brows that meet low over the nose
        z=z+.20*y-.10*np.clip(-y-.2,0,1);return np.stack([x,y,z],-1)+hp+A(0,0,.20)
    dark=lambda P_,n:np.clip(.40+.60*np.clip(n[...,1]*.40+.75,0,1)*(1-.95*np.clip(sum(np.exp(-(((np.abs(P_[...,0])-ex)**2+(P_[...,1]-hp[1]-ey)**2)/(er*1.12)**2)**1.4) for ex,ey,er in EYES),0,1)*(P_[...,2]>hp[2]+.15)),0,1)
    surf(q,lambda s_,t_:mask(s_,t_*.5),R(72,22),R(38,12),'plate',ao=dark,even=True,ur=(.27,.73)) # one half bone, one half night
    surf(q,lambda s_,t_:mask(s_,.5+t_*.5),R(72,22),R(38,12),'ceph',ao=dark,even=True,ur=(.16,.84),vr=(.05,.95))
    surf(q,blade([hp+A(0,.02,-.16),hp+A(0,.05,.16)],[.30,.33],[.24,.28],sharp=1),R(6),R(14),'leg',vr=(.05,.2))
    e=N('eyes_h',hp)
    for ex,ey,er in EYES:
        s0=(MT-ey)/MH;w0=MW*np.sin(np.pi*s0)**.50*(1-.62*smooth((s0-.38)/.62)**.8);j=mask(np.array([s0]),np.array([np.arcsin(np.clip((ex/w0)**(1/.88),0,1))/(2*np.pi)]))[0]
        for sd in(-1,1):surf(e,ell(j*A(sd,1,1)+A(0,0,er*.12),(er*.84,er*.84,er*.80)),R(14,6),R(18,8),'eye')
    HH=[((.10,.42,.30),(.17,.80,.32),(.20,1.24,.16),(.10,1.62,-.10),.056),((.22,.38,.28),(.42,.72,.28),(.60,1.12,.06),(.58,1.50,-.24),.062),((.33,.24,.24),(.64,.40,.22),(.94,.74,-.02),(1.02,1.14,-.32),.052),((.38,.04,.20),(.66,.04,.18),(.92,.24,.02),(1.02,.54,-.20),.038)]
    for *K,w in HH: # the crown proper: it turns with the face
        mir(q,blade([hp+A(*k_) for k_ in K],[w*1.3,w*1.1,w*.75,.003],[w*1.2,w*.95,w*.6,.003],up=(.2,.2,1),sharp=1.25,rings=11,rk=.12),R(38),R(11),'plate',vr=(.05,1))
    surf(q,blade([hp+A(0,.44,.36),hp+A(0,.86,.40),hp+A(0,1.42,.18),hp+A(0,1.92,-.14)],[.050,.052,.036,.003],[.095,.085,.050,.003],up=(0,0,1),sharp=1.5,rings=9,rk=.10),R(36),R(12),'plate',vr=(.05,1))
    for sd,s in((1,'L'),(-1,'R')):
        j=N('jaw'+s,hp+A(sd*.17,-.34,.22));o=j.pivot;K=[o+A(0,.12,-.08),o+A(sd*.13,-.12,.24),o+A(sd*.15,-.44,.33),o+A(sd*.05,-.66,.22)]
        surf(j,blade(K,[.12,.180,.160,.105],[.12,.160,.140,.098],up=(0,0,1),sharp=1.1),R(18),R(16),'ceph',vr=(.5,.95),ao=ao)
        surf(j,blade([K[0]+A(sd*.03,.02,.09),K[1]+A(sd*.06,.03,.11),K[2]+A(sd*.06,.02,.09),K[3]+A(sd*.02,-.02,.04)],[.03,.130,.110,.01],[.012,.036,.030,.005],up=(sd*.4,0,1),bend=.35,sharp=1.6),R(16),R(14),'plate',ur=(.1,.9))
        t0=K[3]+A(0,.03,0);surf(j,blade([t0,t0+A(sd*.09,-.30,.17),t0+A(sd*.00,-.68,.08),t0+A(-sd*.17,-.98,-.20)],[.090,.078,.050,.002],[.075,.060,.035,.002],up=(1,0,0),sharp=1.5),R(24),R(12),'fang')
        for i in range(8 if lod<2 else 3):u=i/7;b=K[1]*(1-u)+K[3]*u;surf(j,blade([b+A(-sd*.07,0,.03),b+A(-sd*(.16+.04*np.sin(i*2)),-.05,.06),b+A(-sd*.19,-.13,.05)],[.022,.015,.001],[.020,.013,.001]),R(7),6,'fang')
        g=N('palp'+s,A(sd*.26,-.10,Lc*.86));o=g.pivot;K=[o,o+A(sd*.40,.20,.34),o+A(sd*.42,-.16,.86),o+A(sd*.20,-.66,1.02)]
        for a_,b_,vr in((0,1,(.1,.4)),(1,2,(.4,.7))):m=(K[a_]+K[b_])/2+A(0,.03,0);surf(g,blade([K[a_],m,K[b_]],[.060,.074,.052],[.060,.070,.050],sharp=1),R(9),R(10),'leg',vr=vr,ao=ao)
        surf(g,blade([K[2],K[2]+A(0,-.18,.14),K[3]],[.055,.050,.002],[.045,.032,.002],up=(1,0,0),sharp=1.5),R(14),R(9),'plate',vr=(.1,1))
    # ---- abdomen: a night behind bars
    C=A(0,Y,-az-.06)
    def orb(s,t):a=2*np.pi*t;pr=np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.86;return C+np.stack([ax*pr*np.sin(a),ay*pr*np.cos(a)-(.10*np.sin(np.pi*s)*(np.cos(a)<0)),az*np.cos(np.pi*s)],-1)
    a=N('abdomen',em=.17);surf(a,orb,R(36,14),R(40,16),'abd',shade=1.25)
    q=N('abx1');sp=lambda s,d=0.:orb(np.array([s]),np.array([0.]))[0]+A(0,d,0)
    surf(q,blade([sp(.02,-.16),sp(.14,.06),sp(.34,.09),sp(.58,.09),sp(.80,.05),sp(.97,.02)],[.10,.17,.19,.17,.13,.05],[.05,.075,.085,.075,.06,.03],bend=.45,sharp=1.25,rings=9,rk=.22),R(56,18),R(16),'plate',ur=(.05,.95)) # spine
    for i in range(7): # ribs: from the spine round to the belly, thinning
        s=.13+.118*i;w=.072*(1.15-.42*abs(i-2.6)/3.4);T=np.linspace(0,.40+.02*np.sin(i),7);K=[orb(np.array([s+.03*t*2]),np.array([t]))[0] for t in T];K=[C+(k_-C)*(1.045+.03*np.sin(np.pi*j/6)) for j,k_ in enumerate(K)]
        mir(q,blade(K,[w*.8,w*1.35,w*1.25,w,w*.72,w*.45,.004],[w*.8,w*.70,w*.62,w*.52,w*.42,w*.30,.004],up=(0,0,1),sharp=1.4),R(34,10),R(11),'plate',vr=(0,.95))
        P0=sp(s+.02,.12);l=.34+.42*np.sin(np.pi*(i+1.2)/8.4);surf(q,blade([P0-A(0,.06,0),P0+A(0,l*.45,-l*.22),P0+A(0,l*.82,-l*.75)],[.050,.036,.002],[.085,.055,.003],up=(0,0,1),sharp=1.5),R(18),R(10),'plate',vr=(.1,1)) # sail of thorns
    B=orb(np.array([.985]),np.array([.0]))[0]
    for dx,dy,l,w in((0,.10,.95,.085),(.17,-.03,.78,.070),(-.17,-.03,.78,.070)):surf(q,blade([B+A(dx*.7,dy,.14),B+A(dx*1.3,dy+.05,-l*.35),B+A(dx*1.7,dy+.26,-l*.80),B+A(dx*1.3,dy+.62,-l)],[w*1.2,w,w*.6,.002],[w*1.2,w,w*.6,.002],up=(1,0,0),rings=9,rk=.14),R(26),R(10),'plate',vr=(.1,1)) # stingers
    ov=orb(np.array([.02]),np.array([.0]))[0];surf(q,ell(A(0,Y*.75,-.12),(.30,.27,.20)),R(12),R(18),'leg',vr=(0,.12),ao=ao)
    # ---- the eclipse she wears
    hc=A(0,1.80,-.42);n=unit(A(0,.20,1));u=A(1,0,0);w=np.cross(n,u);ring=lambda a,d:hc+(u*np.sin(a)+w*np.cos(a))*d
    q=N('halo0',hc,.17,n,.12)
    def disc(r0,r1,th):
        def f(s,t):a=2*np.pi*s;b=2*np.pi*t;rm,rw=(r0+r1)/2,(r1-r0)/2;d=rm+rw*np.sign(np.sin(b))*np.abs(np.sin(b))**.8;return hc+(u*(np.sin(a)*d)[...,None]+w*(np.cos(a)*d)[...,None])+n*(th*np.cos(b))[...,None]
        return f
    surf(q,disc(1.02,1.085,.016),R(96,36),R(8,6),'egg',even=True);surf(q,disc(1.155,1.172,.009),R(96,36),6,'egg',even=True)
    for i in range(24):
        a=2*np.pi*i/24;d=ring(a,1)-hc;l=.30 if i%6==0 else .17 if i%3==0 else .09;surf(q,blade([hc+d*1.17,hc+d*(1.17+l*.4),hc+d*(1.17+l)],[.020,.030,.001],[.010,.014,.001],up=n),R(8),6,'egg')
    q=N('halo1',hc,.0,n,-.07)
    for i in range(6):
        a0=2*np.pi*i/6;surf(q,blade([ring(a0+x_,1.36+.05*np.sin(np.pi*x_/.72)) for x_ in np.linspace(0,.72,6)],[.004,.040,.055,.055,.040,.004],[.004,.018,.024,.024,.018,.004],up=n,sharp=1.5),R(26,8),R(9),'plate',vr=(0,1))
        d=ring(a0+.86,1)-hc;surf(q,blade([hc+d*1.27,hc+d*1.38,hc+d*1.60],[.002,.045,.002],[.002,.024,.002],up=n),R(8),6,'egg')
    # ---- legs: heavy at the hip, a pointed knee, a blade to stand on
    for i,LL in enumerate(p['legs']):
        m=[1.18,1.,.96,1.08][i];rr=r*m
        g=N(f'leg{i}_femur');L=LL[0];surf(g,blade([(0,0,0),(0,L*.045,L*.33),(0,L*.05,L*.68),(0,0,L)],[rr*.95,rr*1.32,rr*1.18,rr*.80],[rr*1.0,rr*1.45,rr*1.30,rr*.85],sharp=1),R(16),R(14,6),'leg',vr=(.10,.42),ao=ao)
        surf(g,blade([(0,rr*.9,L*.10),(0,rr*1.75,L*.34),(0,rr*1.85,L*.70),(0,rr*1.9,L*1.02),(0,rr*3.6,L*1.20)],[.01,rr*1.10,rr*1.12,rr*.70,.003],[.008,rr*.34,rr*.36,rr*.34,.003],bend=.55,sharp=1.6),R(26),R(14,6),'plate',ur=(.04,.96)) # plate ending in the knee thorn
        for j in range(3 if lod<2 else 0):z=L*(.30+.20*j);surf(g,blade([(0,-rr*1.1,z),(0,-rr*2.0,z+rr*.7),(0,-rr*2.9,z+rr*1.9)],[rr*.26,rr*.18,.002],[rr*.26,rr*.18,.002],up=(1,0,0)),R(8),6,'plate',vr=(.3,1))
        g=N(f'leg{i}_tibia');L=LL[1];surf(g,ell((0,0,0),(rr*.86,)*3),R(9),R(12),'egg');surf(g,blade([(0,0,rr*.35),(0,0,L*.22),(0,0,L*.60),(0,0,L)],[rr*.70,rr*1.05,rr*.86,rr*.55],[rr*.75,rr*1.12,rr*.92,rr*.58],sharp=1),R(16),R(12,6),'leg',vr=(.42,.72),ao=ao)
        surf(g,blade([(0,rr*.6,L*.10),(0,rr*1.25,L*.30),(0,rr*1.12,L*.66),(0,rr*.9,L*.97)],[.01,rr*.86,rr*.74,.006],[.008,rr*.28,rr*.26,.006],bend=.5,sharp=1.6),R(20),R(12,6),'plate',ur=(.04,.96))
        for j in range(4 if lod<2 else 0):z=L*(.24+.18*j);surf(g,blade([(0,-rr*.75,z),(0,-rr*1.5,z+rr*.6),(0,-rr*2.1,z+rr*1.6)],[rr*.20,rr*.14,.002],[rr*.20,rr*.14,.002],up=(1,0,0)),R(8),6,'plate',vr=(.3,1))
        g=N(f'leg{i}_meta');L=LL[2];surf(g,ell((0,0,0),(rr*.62,)*3),R(8),R(11),'egg');b=1.75 if i==0 else 1.25
        surf(g,blade([(0,0,rr*.2),(0,rr*.55,L*.16),(0,rr*.95,L*.44),(0,rr*.70,L*.74),(0,0,L)],[rr*.42,rr*.50,rr*.36,rr*.22,.003],[rr*.55,rr*b,rr*b*.70,rr*b*.36,.004],sharp=1.45),R(30),R(12,6),'plate',vr=(0,1),ur=(.0,1))
    parts=[x.done() if x.V.__class__ is list else x for x in parts if x.n];return dict(p=p,parts=[x for x in parts if x.n],att=att,name='voidmother')
def tex(S=2048):
    """obsidian, bone, night sky, light"""
    T=np.zeros((S,S,3));Hm=np.zeros((S,S),np.float32);Gl=np.full((S,S),.8,np.float32);H=S//2;K=S/1024
    def grid(h,w):return np.mgrid[0:h,0:w]/np.array([h-1.,w-1.])[:,None,None]
    v,u=grid(H,H);cu=np.abs(u-.5)*2 if 0 else np.minimum(u,1-u)*2;nz=lambda s,sd,ax=(1,1),h=H,w=H:noise(h,w,s*K,sd,ax)
    # carapace: polished black with depth, violet light sleeping in the cracks
    b,d,l=A(34,27,48),A(9,7,15),A(104,88,140);c=lerp(b,d,.42+.20*nz(26,3)+.10*nz(8,4));c=lerp(c,l,.10*np.clip(nz(1.1,5,(3.,.6)),0,2));ck=ridge(H,H,22*K,31,.050)*np.clip(nz(40,9)*.8+.3,0,1);ed=np.clip(ridge(H,H,22*K,31,.16)-ck,0,1);c=lerp(c,l*1.1,ed*.30);c=lerp(c,(150,70,235),ck*.75);c=lerp(c,(226,190,255),np.clip(ck-.75,0,1)*2.2);c=lerp(c,l,g1(cu,0,.025)*.5);pit=np.clip(nz(1.7,8)-1.4,0,1);c=lerp(c,d*.6,pit*.8);T[:H,:H]=c;Hm[:H,:H]=.12*nz(1.1,5)-ck*1.0+ed*.5-pit*.5
    # night sky: a spiral seen through the back, stars, dark lanes, a black hole at the rear pole
    s_=v;ang=2*np.pi*u;w1=np.stack([np.sin(np.pi*s_)*np.sin(ang),np.sin(np.pi*s_)*np.cos(ang),np.cos(np.pi*s_)],-1)
    def sph(f,o,sd): # seamless noise on the ball
        q=np.random.default_rng(sd);r=0.;a=1.
        for i in range(o):
            for _ in range(5):dv=unit(q.normal(size=3));r=r+a*np.sin((w1@dv)*f*(1+.3*q.uniform())+q.uniform(0,6.3)+1.3*r*(i>0))/5
            f*=2.03;a*=.56
        return r
    rad=np.hypot(w1[...,0],w1[...,1]-.25);th=np.arctan2(w1[...,0],w1[...,1]-.25);n1,n2,n3=sph(3.,5,1),sph(5.,5,2),sph(8.,4,3)
    arm=.5+.5*np.cos(2*th-7.5*np.log(rad+.22)+1.9*n1);glow=np.clip(1.15*arm*np.exp(-((rad-.55)/.42)**2)+.75*n2,0,1.6)
    c=lerp((7,5,20),(46,20,104),glow*.95);c=lerp(c,(152,62,232),np.clip(glow-.45,0,1)*1.0);c=lerp(c,(255,132,214),np.clip(glow-.80+.35*n3,0,1)*1.15);c=lerp(c,(120,206,255),np.clip(n3-.25,0,1)*np.clip(glow,0,1)*1.1);c=lerp(c,(255,240,255),np.exp(-(rad/.13)**2)*np.clip(w1[...,2]*3+.8,0,1)*.0+np.clip(glow-1.30,0,1)*.9);c=lerp(c,(4,2,12),np.clip(np.exp(-((n2+.15)/.10)**2)*np.clip(glow,0,1)*.65,0,1))
    r=np.random.default_rng(5);st=np.zeros((H,H),np.float32)
    for i in range(900):
        y,x=np.arccos(r.uniform(-1,1))/np.pi*H,r.integers(0,H);k=r.uniform()**9;sx=1/max(.35,np.sin(np.pi*y/H));cv2.ellipse(st,(int(x),int(y)),(max(1,int((.7+1.5*k)*K*sx*.6)),max(1,int((.7+1.5*k)*K*.6))),0,0,360,float(.35+.65*k),-1,cv2.LINE_AA)
    st=np.clip(st+1.4*cv2.GaussianBlur(st,(0,0),2.6*K)+1.2*cv2.GaussianBlur(st,(0,0),7*K),0,1);c=lerp(c,(250,240,255),st);T[:H,H:]=c;Gl[:H,H:]=.12
    # legs: black glass along the limb, violet at the joints
    h,w=S*3//8,S*3//4;v,u=grid(h,w);nz2=lambda s,sd,ax=(1,1):noise(h,w,s*K,sd,ax);seg=np.minimum.reduce([np.abs(v-x) for x in(.10,.42,.72)]);c=lerp((30,24,44),(8,6,14),.45+.18*nz2(18,3)+.15*np.cos(2*np.pi*u)*-1);c=lerp(c,(110,94,150),.12*np.clip(nz2(1.,6,(5,.5)),0,2));c=lerp(c,(120,54,200),np.exp(-(seg/.022)**2)*.8);T[S//2:S//2+h,:w]=c;Hm[S//2:S//2+h,:w]=.2*nz2(1.,6,(5,.5))
    # eye: v runs from the front pole outwards
    h,w=S//4,S//8;v,u=grid(h,w);n=noise(h,w,2*K,4,(7,.5));c=lerp((255,250,255),(236,150,255),smooth(v/.20));c=lerp(c,(150,40,255),smooth((v-.16)/.16));c=lerp(c,(44,6,96),smooth((v-.34)/.16));c=lerp(c,(230,120,255),np.exp(-((v-.36)/.025)**2)*.55+.0*n);T[S//2:S//2+h,S*3//4:S*7//8]=c
    T[S//2:S//2+h,S*7//8:]=lerp((74,30,84),(26,8,34),.5+.3*noise(h,w,12*K,9))
    # fang: black horn with a bright edge
    h,w=S//8,S//4;v,u=grid(h,w);c=lerp((44,34,58),(8,6,12),smooth(v*1.2));c=lerp(c,(190,130,255),(g1(np.abs(u-.5)*2 if 0 else np.minimum(np.abs(u-.25),np.abs(u-.75)),0,.028))*smooth(v*1.5)*.8);T[S*3//4:S*3//4+h,S*3//4:]=c
    # plate (u across, v along): old ivory, warm in the middle, cracked, violet-black tips and rims
    h,w=S//8,S//2;v,u=grid(h,w);n=lambda s,sd,ax=(1,1):noise(h,w,s*K,sd,ax);c=lerp((214,202,188),(146,126,130),.34+.20*n(22,3)+.05*n(6,4));c=lerp(c,(240,230,216),.05*np.clip(n(1.0,6,(.5,7)),0,2));cr=ridge(h,w,15*K,12,.035);c=lerp(c,(74,52,84),cr*.75);tip=smooth((v-.42)/.58);c=lerp(c,(84,58,112),tip*.80);c=lerp(c,(20,13,34),smooth((v-.72)/.28)*.94);base=smooth((.10-v)/.10);c=lerp(c,(70,46,84),base*.7);rim=np.minimum(np.abs(u-.25),np.abs(u-.75));c=lerp(c,(255,250,244),g1(rim,0,.018)*.55);T[S*7//8:,:w]=c;Hm[S*7//8:,:w]=.08*n(1.0,6,(.5,7))-cr*1.0;Gl[S*7//8:,:w]=.55
    # silk (unused) and the light itself
    h,w=S//8,S//4;v,u=grid(h,w);T[S*7//8:,S//2:S*3//4]=(30,22,46);c=lerp((255,226,255),(206,104,255),smooth(np.abs(v-.5)*1.1)+.18*noise(h,w,6*K,8));T[S*7//8:,S*3//4:]=c
    nx=cv2.Sobel(Hm.astype(np.float32),cv2.CV_32F,1,0)*30;ny=cv2.Sobel(Hm.astype(np.float32),cv2.CV_32F,0,1)*30;nt=np.dstack([-nx+127,-ny+127,np.full((S,S),255.),Gl*255]);return np.dstack([np.clip(T,0,255),np.full((S,S),255.)]).astype(np.uint8).copy(),np.clip(nt,0,255).astype(np.uint8).copy()
if __name__=='__main__':
    import sys;VB=build;from lib import *
    from PIL import Image
    b=VB();x=tex();print(sum(len(g.Q)*(2 if g.name[:3]=='leg' else 1) for g in b['parts']))
    def shot(az,el,D_,cyy,W=960,H=720,fov=34,zz=0.,**k):
        a,e=np.radians(az),np.radians(el);look=A(0,cyy,zz);eye=look+D_*A(np.sin(a)*np.cos(e),np.sin(e),np.cos(a)*np.cos(e));v=Sc(W,H,eye,look,fov);v.spider(b,pose(b,**(dict(step=.5,palp=.2)|k)),x,glow=.8);s=2.6
        return v.render([dict(pos=(-2.2*s,3.4*s,2.4*s),at=(0,.6,0),col=(1,.93,.86),pow=6.5,rad=2.4*s,sfov=60),dict(pos=(2.6*s,1.6*s,-2.6*s),at=(0,.6,0),col=(.55,.45,1),pow=5.,rad=2*s,sh=False),dict(pos=(2.5*s,.5*s,2.6*s),at=(0,0,0),col=(.5,.3,1),pow=1.4,rad=2*s,sh=False)],amb=(.24,.24,.32),fogc=(.03,.025,.05),fog=.02,expo=1.15,aor=.12,steps=0,vig=.4,grain=0,bloom=.5)
    G=[shot(38,14,11,1.5),shot(0,4,10.5,1.6),shot(128,22,11,1.3),shot(14,5,5.6,1.75,zz=1.2)];S_=Image.new('RGB',(1920,1440));[S_.paste(g,(i%2*960,i//2*720)) for i,g in enumerate(G)];S_.save('/tmp/vq.jpg',quality=90)
