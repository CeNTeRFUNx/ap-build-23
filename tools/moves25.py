"""2.5: how the new lords move. A pose is told in words anyone would use (this arm goes there, the chest turns so), and is turned into the angles of
whatever body it is given: the bones may lie in the file as they like. Feet stay where they stand, knees give way."""
import re,math
import numpy as np
from ends import R,eul
D=math.radians;n_=lambda v:np.asarray(v,float)/(np.linalg.norm(v)+1e-9)
def rot(axis,a):
    x,y,z=n_(axis);c,s=math.cos(a),math.sin(a);C=1-c
    return np.array([[c+x*x*C,x*y*C-z*s,x*z*C+y*s],[y*x*C+z*s,c+y*y*C,y*z*C-x*s],[z*x*C-y*s,z*y*C+x*s,c+z*z*C]])
def between(a,b):
    a,b=n_(a),n_(b);v=np.cross(a,b);c=float(a@b)
    if np.linalg.norm(v)<1e-6:return np.eye(3) if c>0 else rot(n_(np.cross(a,[1,0,.1])),math.pi)
    return rot(v,math.atan2(np.linalg.norm(v),c))
def slerp(A,B,u):
    Q=A.T@B;c=max(-1,min(1,(np.trace(Q)-1)/2));a=math.acos(c)
    if a<1e-5:return B if u>.5 else A
    ax=np.array([Q[2,1]-Q[1,2],Q[0,2]-Q[2,0],Q[1,0]-Q[0,1]])
    if np.linalg.norm(ax)<1e-5:w,V=np.linalg.eigh((Q+Q.T)/2);ax=V[:,-1]
    return A@rot(ax,a*u)
# outward, up, forward
WIND,SWEEP=((.95,.25,-.5),(.5,.75,-.45)),((-.25,-.2,1),(-.85,-.15,.55))
LOW=((.35,-.9,-.3),(.25,-.6,.75))
RAISE,SMASH=((.4,1,.05),(-.1,1,-.25)),((.15,-.45,1),(-.1,-.95,.55))
FORE=((.15,.02,1),(-.05,.06,1));BACK=((.5,-.55,-.8),(.35,-.5,-.6))
SPREAD=((1,.12,.25),(.55,.9,.3));CROSS=((.3,-.35,.95),(-.95,.45,.45));OPEN=((1,-.35,.1),(.8,-.2,.6));LIFT=((.75,.25,.6),(.1,1,.35))
GROUND=((.3,-.75,.75),(.1,-1,.3));HUG=((.55,-.3,.9),(-.9,-.1,.5));DRAW=((.95,.12,-.1),(-.75,.1,.75));AIM=((.1,.12,1),(-.05,.12,1))
# where the blade looks while the arm does this
EDGE={RAISE:(.1,.55,-.85),SMASH:(.1,-.02,1),WIND:(.45,.75,-.5),SWEEP:(-.75,-.05,.75),GROUND:(.1,-.3,.9),FORE:(0,.02,1),OPEN:(.95,.05,.3),BACK:(.35,-.1,-1),CROSS:(-.55,.85,.2),HUG:(-.6,.75,.3),LIFT:(.15,1,.1),SPREAD:(.5,1,0),LOW:(.4,-.2,.9)}
# act: [(tick, pose)] ; body pitch yaw roll, drop (share of the leg), chest, head, jaw
def P(R=None,L=None,b=(0,0,0),d=0,c=(0,0,0),h=(0,0,0),j=0,f=0,w=0):return dict(R=R,L=L,b=b,d=d,c=c,h=h,j=j,f=f,w=w)
def book(two=False,bow=False): # two: the weapon takes both hands
    l=lambda a,b:a if two else b
    return dict(
     arc=(28,[(0,None),(8,P(WIND,l(CROSS,LOW),c=(-6,38,0),d=.06,h=(0,-24,0),j=8)),(11,P(WIND,l(CROSS,LOW),c=(-8,42,0),d=.07,h=(0,-28,0),j=12)),(15,P(SWEEP,BACK,c=(20,-40,0),d=.12,h=(-8,22,0),j=30,f=.5)),(19,P(SWEEP,BACK,c=(22,-46,0),d=.11,h=(-8,24,0),j=18,f=.5)),(28,None)]),
     slam=(38,[(0,None),(10,P(RAISE,RAISE,c=(-24,0,0),d=-.02,h=(-14,0,0),j=26)),(15,P(RAISE,RAISE,c=(-28,0,0),d=-.03,h=(-16,0,0),j=34)),(18,P(SMASH,SMASH,c=(36,0,0),b=(8,0,0),d=.22,h=(-22,0,0),j=10,f=.6)),(26,P(SMASH,SMASH,c=(38,0,0),b=(8,0,0),d=.24,h=(-20,0,0),j=6,f=.6)),(38,None)]),
     spin=(30,[(0,None),(9,P(WIND,BACK,c=(6,40,0),d=.14,j=14)),(12,P(OPEN,OPEN,c=(10,20,0),d=.16,j=26,w=60)),(21,P(OPEN,OPEN,c=(10,0,0),d=.16,j=26,w=-300)),(24,P(OPEN,OPEN,c=(8,0,0),d=.1,w=-360)),(30,P(w=-360))]),
     charge=(46,[(0,None),(10,P(BACK,BACK,c=(18,0,0),d=.2,h=(-20,0,0),j=12)),(14,P(WIND,HUG,c=(34,0,0),b=(6,0,0),d=.12,h=(-30,0,0),j=30)),(33,P(WIND,HUG,c=(36,0,0),b=(6,0,0),d=.12,h=(-30,0,0),j=34)),(37,P(SWEEP,BACK,c=(26,-24,0),d=.14,h=(-14,0,0),j=16)),(46,None)]),
     leap=(110,[(0,None),(9,P(BACK,BACK,c=(30,0,0),d=.34,h=(-26,0,0),j=10)),(13,P(RAISE,RAISE,c=(-16,0,0),d=-.04,h=(0,0,0),j=30)),(20,P(RAISE,RAISE,c=(-22,0,0),h=(8,0,0),j=36)),(25,P(SMASH,SMASH,c=(34,0,0),d=.3,h=(-20,0,0),j=14)),(33,P(SMASH,SMASH,c=(28,0,0),d=.2,h=(-16,0,0))),(44,None)]),
     roar=(48,[(0,None),(10,P(HUG,HUG,c=(26,0,0),d=.16,h=(18,0,0))),(18,P(SPREAD,SPREAD,c=(-22,0,0),d=.05,h=(-26,0,0),j=46)),(24,P(SPREAD,SPREAD,c=(-24,7,0),d=.05,h=(-28,-8,0),j=42)),(30,P(SPREAD,SPREAD,c=(-24,-7,0),d=.05,h=(-28,8,0),j=46)),(36,P(SPREAD,SPREAD,c=(-20,0,0),d=.04,h=(-20,0,0),j=34)),(48,None)]),
     call=(44,[(0,None),(8,P(LOW,LOW,c=(16,0,0),d=.1,h=(14,0,0))),(14,P(LIFT,LIFT,c=(-14,0,0),h=(-18,0,0),j=30)),(30,P(LIFT,LIFT,c=(-16,0,0),h=(-20,0,0),j=34)),(44,None)]),
     beam=(56,[(0,None),(10,P(LOW,BACK,c=(-10,14,0),d=.05,h=(-10,0,0))),(14,P(LOW,FORE,c=(10,-16,0),d=.1,h=(-6,10,0),j=34)),(24,P(LOW,FORE,c=(10,-28,0),d=.1,h=(-6,10,0),j=38)),(34,P(LOW,FORE,c=(10,8,0),d=.1,h=(-6,-8,0),j=34)),(44,P(LOW,FORE,c=(10,-16,0),d=.1,h=(-6,8,0),j=36)),(56,None)]),
     meteor=(44,[(0,None),(12,P(LOW,LIFT,c=(-16,10,0),h=(-24,0,0),j=10)),(20,P(LOW,RAISE,c=(-20,6,0),h=(-28,0,0),j=34)),(34,P(LOW,RAISE,c=(-18,-6,0),h=(-26,0,0),j=34)),(38,P(LOW,SMASH,c=(18,-14,0),d=.08,j=10)),(44,None)]),
     breath=(46,[(0,None),(14,P(BACK,BACK,c=(-20,0,0),d=.02,h=(-20,0,0),j=6)),(18,P(BACK,BACK,c=(24,0,0),d=.16,h=(-8,26,0),j=52)),(26,P(BACK,BACK,c=(26,0,0),d=.17,h=(-8,0,0),j=54)),(34,P(BACK,BACK,c=(24,0,0),d=.16,h=(-8,-26,0),j=50)),(46,None)]),
     spikes=(44,[(0,None),(11,P(RAISE,LOW,c=(-16,16,0),h=(-8,0,0),j=20)),(17,P(GROUND,BACK,c=(44,-12,0),b=(8,0,0),d=.32,h=(-34,0,0),j=14)),(33,P(GROUND,BACK,c=(44,-12,0),b=(8,0,0),d=.33,h=(-36,0,0),j=24)),(44,None)]),
     blink=(34,[(0,None),(7,P(CROSS,CROSS,c=(24,0,0),d=.22,h=(22,0,0))),(10,P(CROSS,CROSS,c=(26,0,0),d=.24,h=(24,0,0))),(18,P(SPREAD,SPREAD,c=(-12,0,0),h=(-12,0,0),j=36)),(34,None)]),
     guard=(46,[(0,None),(6,P(CROSS,CROSS,c=(14,0,0),d=.14,h=(12,0,0))),(40,P(CROSS,CROSS,c=(16,0,0),d=.16,h=(14,0,0))),(46,None)]),
     vortex=(60,[(0,None),(12,P(FORE,FORE,c=(-10,0,0),d=.06,h=(-8,0,0),j=20)),(28,P(HUG,HUG,c=(-6,8,0),d=.09,h=(-8,0,0),j=30)),(44,P(FORE,FORE,c=(-12,-8,0),d=.06,h=(-8,0,0),j=24)),(51,P(HUG,HUG,c=(18,0,0),d=.14,h=(-8,0,0),j=10)),(54,P(OPEN,OPEN,c=(-10,0,0),h=(-10,0,0),j=40)),(60,None)]),
     shards=(48,[(0,None)]+[q for t in(17,27,37) for q in((t-4,P(RAISE,RAISE,c=(-18,0,0),j=20,h=(-8,0,0))),(t,P(GROUND,GROUND,c=(34,0,0),d=.24,h=(-20,0,0),j=10)))]+[(48,None)]),
     hours=(60,[(0,None),(12,P(LOW,RAISE,c=(-8,0,0),h=(-16,0,0))),(24,P(LOW,SPREAD,c=(-4,14,0),h=(-10,0,0))),(36,P(LOW,FORE,c=(0,0,0),h=(-4,0,0))),(48,P(LOW,CROSS,c=(6,-14,0),h=(4,0,0),j=20)),(60,None)]),
     dust=(44,[(0,None),(10,P(HUG,HUG,c=(24,0,0),d=.2,h=(16,0,0)))]+[(14+i*4,P(OPEN,OPEN,c=(-8,18*(-1)**i,0),d=.08,h=(-10,0,8*(-1)**i),j=30)) for i in range(5)]+[(44,None)]),
     pull=(40,[(0,None),(9,P(LOW,BACK,c=(-6,20,0))),(13,P(LOW,FORE,c=(22,-16,0),d=.1,j=20)),(20,P(LOW,HUG,c=(-10,12,0),d=.12,j=30)),(25,P(LOW,FORE,c=(18,-14,0),d=.1,j=20)),(31,P(LOW,HUG,c=(-14,14,0),d=.12,j=34)),(40,None)]),
     tongue=(38,[(0,None),(9,P(WIND,LOW,c=(-8,28,0),d=.04)),(14,P(FORE,BACK,c=(20,-30,0),d=.12,j=26,f=.5)),(20,P(FORE,BACK,c=(18,-28,0),d=.12,j=20,f=.5)),(26,P(BACK,LOW,c=(-12,24,0),d=.08,j=30)),(38,None)]),
     spit=(44,[(0,None),(11,P(BACK,BACK,c=(-18,0,0),h=(-22,0,0),j=4)),(16,P(BACK,BACK,c=(18,0,0),d=.1,h=(0,0,0),j=44)),(22,P(BACK,BACK,c=(6,0,0),h=(-10,0,0),j=14)),(26,P(BACK,BACK,c=(18,0,0),d=.1,j=44)),(34,P(BACK,BACK,c=(16,0,0),d=.1,j=40)),(44,None)]),
     dark=(44,[(0,None),(9,P(HUG,HUG,c=(28,0,0),d=.18,h=(30,0,0))),(14,P(SPREAD,SPREAD,c=(-16,0,0),h=(-22,0,0),j=36)),(28,P(SPREAD,SPREAD,c=(-18,0,0),h=(-24,0,0),j=38)),(44,None)]),
     roots=(50,[(0,None),(11,P(RAISE,RAISE,c=(-18,0,0),h=(-10,0,0),j=20)),(17,P(GROUND,GROUND,c=(44,0,0),b=(8,0,0),d=.34,h=(-34,0,0),j=16)),(32,P(GROUND,GROUND,c=(46,0,0),b=(8,0,0),d=.35,h=(-36,0,0),j=26)),(50,None)]),
     bomb=(36,[(0,None),(10,P(LOW,((.8,.55,-.6),(.3,.8,-.6)),c=(-14,-26,0),h=(-4,20,0))),(16,P(BACK,FORE,c=(22,24,0),d=.1,h=(-6,-14,0),j=24,f=.5)),(22,P(BACK,SMASH,c=(26,26,0),d=.1,h=(-6,-14,0),j=10,f=.5)),(36,None)]),
     blast=(60,[(0,None),(10,P(HUG,HUG,c=(20,0,0),d=.2,h=(20,0,0)))]+[(14+i*4,P(HUG,HUG,c=(18-i*4,6*(-1)**i,4*(-1)**i),d=.2-i*.03,h=(14-i*6,0,6*(-1)**i),j=8+i*6)) for i in range(7)]+[(41,P(SPREAD,SPREAD,c=(-30,0,0),d=-.04,h=(-34,0,0),j=54)),(47,P(OPEN,OPEN,c=(26,0,0),d=.26,h=(10,0,0),j=20)),(60,None)]),
     arrows=(46,[(0,None),(9,P(AIM,LOW,c=(0,24,0),d=.05,h=(0,-20,0))) if not bow else (9,P(LOW,AIM,c=(0,24,0),d=.05,h=(0,-20,0)))]+[q for t in(16,25,34) for q in((t-1,P(DRAW,AIM,c=(-4,40,0),d=.06,h=(-4,-34,0),j=6)),(t+2,P(((.95,.1,-.45),(.1,.2,-.8)),AIM,c=(-6,44,0),d=.05,h=(-4,-36,0),j=22)))]+[(46,None)]),
     fire=(44,[(0,None)]+[q for i,t in enumerate((14,22,30,38)) for q in((t-4,P(*(((.9,.5,-.5),(.3,1,-.3)),LOW)[::1 if i%2==0 else -1],c=(-8,28*(-1)**i,0),h=(0,-16*(-1)**i,0),j=10)),(t,P(*(FORE,BACK)[::1 if i%2==0 else -1],c=(16,-26*(-1)**i,0),d=.08,h=(0,14*(-1)**i,0),j=30)))]+[(44,None)]))
class Body:
    def __init__(s,parts): # as they lie in the file
        s.P={p['name']:p for p in parts};s.o=[p['name'] for p in parts];s.L={n:R(np.array(p['rot'],float)) for n,p in s.P.items()};s.v={n:np.array(p['pivot'],float) for n,p in s.P.items()};s.par={n:p['parent'] for n,p in s.P.items()}
        s.rest=s.fk({});has=s.P.__contains__;s.arms=[]
        for a,f,h in(('arm%s','fore%s','hand%s'),('arm%s2','fore%s2','hand%s2'),('arma%s','forea%s','handa%s'),('armb%s','foreb%s','handb%s'),('arm%s','fore%s','claw%s')):
            for q in'RL':
                A,F,H=a%q,f%q,h%q
                if has(A) and has(F) and has(H) and A not in [x[1] for x in s.arms]:s.arms.append((q,A,F,H))
        s.crab=has('clawL');s.top='chest' if has('chest') and all(s.up(a[1],'chest') for a in s.arms) else 'body'
        s.stem=[n for n in('st0','st1','st2','st3') if has(n)];s.nk=[n for n in('nk0','nk1','nk2','nk3') if has(n)]
        s.jaws=[n for n in('jaw','jw') if has(n)];s.legs=[]
        for i in range(12):
            if has(f'leg{i}') and has(f'shin{i}') and s.par[f'shin{i}']==f'leg{i}':
                e=f'paw{i}' if has(f'paw{i}') and s.par[f'paw{i}']==f'shin{i}' else f'hk{i}' if has(f'hk{i}') else None
                hip,kn=s.rest[f'leg{i}'][1],s.rest[f'shin{i}'][1];an=s.rest[e][1] if e else s.tip(f'shin{i}');s.legs.append((f'leg{i}',f'shin{i}',e,hip,kn,an))
        if len(s.legs)>4:s.legs=[]
        s.edge=None
        for g in('grip','blad0','blade','bl','ax'):
            if has(g) and has('handR') and s.up(g,'handR'):
                M,t=s.rest[g];far=[(np.linalg.norm(q-t),q) for n in s.o if s.up(n,g) for b in s.P[n]['boxes'] for c in range(8) for q in[s.rest[n][1]+s.rest[n][0]@np.array([b['box'][k]+(c>>k&1)*b['box'][k+3] for k in range(3)])]];d,q=max(far,key=lambda x:x[0]);s.edge=(g,M.T@(q-t));break
        s.long=max([np.linalg.norm(l[5]-l[3]) for l in s.legs] or [0])
    def up(s,n,a):
        while n:
            if n==a:return True
            n=s.par[n]
        return False
    def tip(s,n):
        M,t=s.rest[n];q=np.array([t+M@np.array([b['box'][k]+(c>>k&1)*b['box'][k+3] for k in range(3)]) for p in [n] for b in s.P[p]['boxes'] for c in range(8)] or [t+M@np.array([0,10.,0])]);e=q[q[:,1]>q[:,1].max()-2].mean(0);return e
    def fk(s,loc,mv={}):
        W={}
        for n in s.o:
            M,t=W[s.par[n]] if s.par[n] else (np.eye(3),np.zeros(3));W[n]=(M@loc.get(n,s.L[n]),t+M@(s.v[n]+mv.get(n,0)))
        return W
    def pose(s,p,spin=0):
        """-> rotations of the parts that change, where they move to, how far the whole of it is turned"""
        if p is None:return {},{},0
        loc={};W={};e=lambda r,k=1.:rot([0,1,0],-D(r[1]*k))@rot([1,0,0],D(r[0]*k))@rot([0,0,1],D(r[2]*k)) # yaw: to the right of its own, pitch: forward
        k=1. if s.arms else 1.5 if s.top=='chest' and not s.nk else .5;b=e(p['b']);c=e(p['c'],k);drop=p['d']*s.long;tw=rot([0,1,0],D(p['w']));aims={}
        # right of its own is -x: turning there brings the front (-z) to -x
        b=rot([0,1,0],D(p['b'][1]))@rot([1,0,0],D(p['b'][0]))@rot([0,0,1],D(p['b'][2]));c=rot([0,1,0],D(p['c'][1]*k))@rot([1,0,0],D(p['c'][0]*k))@rot([0,0,1],D(p['c'][2]*k));h=rot([0,1,0],D(p['h'][1]))@rot([1,0,0],D(p['h'][0]))@rot([0,0,1],D(p['h'][2]))
        if s.crab:c,b=[slerp(np.eye(3),x,.35) for x in(c,b)]
        if s.stem:c=rot([0,1,0],D(p['c'][1]*.45))@rot([1,0,0],D(p['c'][0]*.45))
        if s.top=='body' and not s.stem:b=b@c;c=np.eye(3)
        T=(b if s.top=='body' else b@c)
        for q,A,F,H in s.arms:
            z=p[q]
            if z is None:continue
            sg=-1 if q=='R' else 1;u,f=[T@n_((v[0]*sg,-v[1],-v[2])) for v in z]
            if A.endswith('2') or A[:4]=='armb':u=n_(u+T@np.array([sg*.5,.5,0]));f=n_(f+T@np.array([sg*.3,.3,0])) # the lower pair a little lower and wider
            aims[A]=(F,u);aims[F]=(H,f)
        if s.edge and p['R'] in EDGE:v=EDGE[p['R']];aims[s.edge[0]]=(None,rot([0,1,0],D(p['b'][1]+p['c'][1]*k))@n_((-v[0],-v[1],-v[2])))
        def nat(n):M,t=W[s.par[n]] if s.par[n] else (np.eye(3),np.zeros(3));return M@s.L[n],t+M@(s.v[n]+(np.array([0,drop,0]) if n=='body' else 0))
        lw={};mv={'body':np.array([0,drop,0])} if drop else {};hang=[n for n in s.o if not s.par[n] and n!='body']
        for n in s.o:
            M,t=nat(n)
            if n in hang and not p['w']:t=W['body'][1]+W['body'][0]@s.rest['body'][0].T@(s.v[n]-s.v['body']);mv[n]=t-s.v[n]
            if n=='body':M=tw@b@M if not s.stem else M
            elif n=='chest' and s.top=='chest':M=self_turn(W[s.par[n]][0],s.rest[s.par[n]][0],c)@M
            elif n in s.stem:M=c@M
            elif n in s.nk:M=rot([1,0,0],D(p['h'][0]*.2+p['c'][0]*-.15))@rot([0,1,0],D(p['h'][1]*.25))@M
            elif n=='head':
                Q=M@s.rest[n][0].T;M=Q@h@Q.T@M
            elif n in s.jaws:M=M@rot([1,0,0],D(p['j']))
            elif n in aims:
                child,to=aims[n];to=tw@to;d=s.edge[1] if child is None else s.rest[n][0].T@(s.rest[child][1]-s.rest[n][1]);ln=np.linalg.norm(d)*(1 if child is None else 1.7 if n.startswith('fore') else 1.1);low=(23-t[1])/ln;to=n_(to);to=to if to[1]<=low else np.array([to[0]*(q:=math.sqrt(max(0,1-max(-.9,low)**2)/max(1e-6,to[0]**2+to[2]**2))),max(-.9,low),to[2]*q]);M=between(M@d,to)@M # nothing goes into the ground
            elif s.top=='body' and s.legs and s.par[n]=='body' and re.fullmatch(r'ta\d.?|tb|loa|lba|ap',n):M=slerp(M,tw@rot([0,1,0],D(p['c'][1]*.4))@s.rest[n][0],.8) # what hangs from the belt hangs
            W[n]=(M,t)
            for l in s.legs:
                if n==l[0] and not p['w']:
                    an=l[5]+np.array([0,0,-p['f']*s.long*.35 if l[3][0]<0 else 0]);a=np.linalg.norm(l[4]-l[3]);g=np.linalg.norm(l[5]-l[4]);v=an-t;dd=min(np.linalg.norm(v),(a+g)*.998);dd=max(dd,abs(a-g)+.1);v=n_(v);kn0=l[4]-l[3];side=kn0-v*(kn0@v)
                    if np.linalg.norm(side)<.05*a:side=np.array([0,0,-1.])
                    side=n_(side-v*(side@v));ca=max(-1,min(1,(a*a+dd*dd-g*g)/(2*a*dd)));kd=v*ca+side*math.sqrt(1-ca*ca);d=s.rest[n][0].T@(l[4]-l[3]);M=between(M@d,kd)@M;W[n]=(M,t);lw[l[1]]=(l,t+v*dd)
                elif n in lw and n==l[1]:
                    l_,an=lw[n];d=s.rest[n][0].T@(l_[5]-l_[4]);M=between(M@d,an-t)@M;W[n]=(M,t)
                elif l[2] and n==l[2] and l[1] in lw:M=s.rest[n][0];W[n]=(M,t) # the sole stays flat
        for n in s.o:
            Q=W[s.par[n]][0] if s.par[n] else np.eye(3);q=Q.T@W[n][0]
            if np.abs(q-s.L[n]).max()>1e-4:loc[n]=q
        return loc,mv,p['w']
    def clip(s,key,step=2):
        end,rows=key;K=[(t,*s.pose(p)) for t,p in rows];who=sorted({n for _,l,m,_ in K for n in [*l,*m]}|({'body',*[n for n in s.o if not s.par[n]]} if any(k[3] for k in K) else set()));tr={n:[] for n in who};last={n:np.array(s.P[n]['rot'],float) for n in who};ts=[t for t,_ in rows];zero=np.zeros(3)
        for t in sorted(set(list(range(0,ts[-1],step))+ts)):
            i=max(k for k in range(len(ts)) if ts[k]<=t);j=min(i+1,len(ts)-1);v=0 if ts[j]==ts[i] else (t-ts[i])/(ts[j]-ts[i]);u=1-(1-v)**2 if ts[j]-ts[i]<5.5 else v*v*(3-2*v);(ta,A,ma,wa),(tb,B,mb,wb)=K[i],K[j];w=wa+(wb-wa)*v
            for n in who:
                mv=ma.get(n,zero)+(mb.get(n,zero)-ma.get(n,zero))*u;X,Y=A.get(n,s.L[n]),B.get(n,s.L[n])
                if (wa or wb) and not s.par[n]: # a whole turn has no shortest way
                    M=rot([0,1,0],D(w))@slerp(rot([0,1,0],D(-wa))@X,rot([0,1,0],D(-wb))@Y,u) if n=='body' else rot([0,1,0],D(w))@s.L[n]
                    if n!='body':q=s.v[n]-s.v['body'];mv=rot([0,1,0],D(w))@q-q
                else:M=slerp(X,Y,u)
                E=eul(M);best=min((q+2*math.pi*np.round((last[n]-q)/2/math.pi) for q in (E,np.array([E[0]+math.pi,math.pi-E[1],E[2]+math.pi]))),key=lambda q:np.abs(q-last[n]).sum())
                last[n]=best;tr[n].append([t,*[round(float(q),1)+0. for q in np.degrees(best-np.array(s.P[n]['rot']))],*[round(float(q),2)+0. for q in mv]])
        out={}
        for n,rw in tr.items():
            a=np.array(rw,float)
            if np.abs(a[:,1:]).max()<.4:continue
            out[n]=rw if np.abs(a[:,4:]).max()>.05 else [r[:4] for r in rw] # shortcut: a row every second tick for every part that moves, thin them out if the files grow
        return out
def self_turn(now,was,c):Q=now@was.T;return Q@c@Q.T
