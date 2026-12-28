from sculpt import *
from concurrent.futures import ProcessPoolExecutor as PE
G='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/gui/bossbar/'
E_=dict(keeper=75,wreckback=91,fateweaver=110,**{q:75 for q in 'clockmaker mothqueen icegiant hydra mirrorknight rottree voidherald organist'.split()},emperor=75,colossus=75,reaper=75,thousand=75,hive=75,skullback=75,broodmother=91,twin=91,abyss=91,boneking=91,antqueen=91,mantisdragon=91,scolomother=91,serpentmother=91,skyqueen=91,mawking=91,leviathan=110,sleeper=110,voidmother=110,mirequeen=75,gravewarden=75,chitinknight=75,puppeteer=75,cinderbull=75,butcher=75,bride=75,headsman=75,ashlich=75,progenitor=110,pharaoh=75,swarmqueen=75,tidelord=75,deadlamp=75,elderpede=75,pyremarshal=75,jungle_king=75,titanoboa=75,snow_moose=75,croc_king=75,tyrant_rex=75,megalodon=75,kraken=75,axe_captain=75,crow_captain=75,noose_captain=75,siegebreaker=75,chained_king=75)
FILL=dict(keeper='fire',wreckback='teal',fateweaver='gore',clockmaker='gold',mothqueen='pink',icegiant='frost',hydra='venom',mirrorknight='ghost',rottree='moss',voidherald='vio',organist='gold',broodmother='blood',twin='purple',abyss='teal',boneking='fire',antqueen='fire',mantisdragon='venom',scolomother='gore',serpentmother='amber',skyqueen='teal',mawking='gore',hive='amber',skullback='gore',colossus='moss',reaper='gore',thousand='fire',leviathan='ghost',sleeper='teal',voidmother='vio',emperor='venom',mirequeen='venom',gravewarden='gore',chitinknight='blood',puppeteer='gold',cinderbull='fire',butcher='gore',bride='silk',headsman='ghost',ashlich='fire',progenitor='gore',pharaoh='gold',swarmqueen='amber',tidelord='teal',deadlamp='fire',elderpede='gold',pyremarshal='fire',jungle_king='gold',titanoboa='venom',snow_moose='frost',croc_king='venom',tyrant_rex='gore',megalodon='frost',kraken='blood',axe_captain='ghost',crow_captain='purple',noose_captain='amber',siegebreaker='fire',chained_king='gore')
RP['mane_']=RP['rust'] if 'rust' in RP else RP['chitin']
S=np.sin;C=np.cos;pit=mat('pit',0,spec=0)
def eye(r,b=.45):return mat(r,0,kind=1,glow=1,bias=b)
def rail(s,E,m,th=1.35,y=3.7,wob=.35,seed=1,gap=0):
    r=np.random.default_rng(seed);n=int(E/7)
    for sg in(-1,1):
        x=np.linspace(-E-2,E+2,2*n+1);s.tube(np.c_[x,sg*y+r.normal(size=len(x))*wob,0*x],th+r.normal(size=len(x))*.16,m,.4,n=len(x))
def flame(s,x,y,h,r,t,w=1.,z=2):
    u=np.linspace(0,1,8);sw=S(u*5-t+x)*u*3.2*w;s.tube(np.c_[x+sw,y+u*h,0*u+z],np.array([2.2,3.2,3.,2.4,1.7,1.1,.6,.3])*w,eye(r,.62),1.2,n=8);s.tube(np.c_[x+sw*.8,y+u*h*.6,0*u+z+3.2],np.array([1.2,1.9,1.7,1.2,.8,.5,.3,.2])*w,eye(r,1.),.8,n=8)
def drip(s,x,y,l,m,t,z=1.,w=1.):
    a=l*(1+.16*S(t+x*1.7));s.tube([(x,y,z),(x+.2,y-a*.55,z),(x,y-a,z)],[1.5*w,.7*w,1.15*w],m,1.,n=5)
def spider_eyes(s,L,ramp,z,t=0,b=.5):
    for i,(x,y,r) in enumerate(L):
        for q in((-1,1) if x else (1,)):s.ell((q*x,y,z-abs(x)*.28),(r,r,r),eye(ramp,b+.12*S(t+i)),.0)
def legs(s,L,m,t,joint=None,r0=2.6,z=-6,amp=1.):
    for i,(sx,sy,kx,ky,fx,fy) in enumerate(L):
        for q in(-1,1):
            d=amp*S(t+i*1.7+(q>0)*2.2);s.tube([(q*sx,sy,z),(q*(sx+kx)/2,(sy+ky)/2+2.5,z+1),(q*kx,ky+d,z+2)],[r0,r0*.95,r0*.72],m,.8,n=6);s.tube([(q*kx,ky+d,z+2),(q*(kx+fx)/2+q*1.5,(ky+fy)/2+d*.5,z+5),(q*fx,fy,z+9)],[r0*.8,r0*.55,.5],m,.8,n=6)
            if joint:s.ell((q*kx,ky+d,z+2),(r0*1.05,)*3,joint,.6)
            for u in(.3,.55,.78):x=q*(kx+(fx-kx)*u);y=ky+d*(1-u)+(fy-ky)*u;s.tube([(x,y,z+4),(x+q*2.6,y+1.6,z+5)],[.7,.2],m,.4)
def wing(s,x,y,k,mem,bone,t,fl=2.2,z=-3):
    f=S(t)*fl;f2=S(t-.8)*fl
    def g(X,q):
        w=(x+12*k,y+17*k+f*.6);T=[(x+22*k,y+25*k+f),(x+38*k,y+19*k+f2*1.3),(x+44*k,y+4*k+f2),(x+37*k,y-10*k+f2*.5),(x+20*k,y-15*k)];B=(x-3*k,y-2)
        for i in range(4):
            a,b=T[i],T[i+1];m=((a[0]+b[0])/2*.78+w[0]*.22,(a[1]+b[1])/2*.78+w[1]*.22);zz=z-1.5*(i%2);s.tri(X(*w,z),X(*a,z-1),X(*m,zz-2.2),mem,.45,.3);s.tri(X(*w,z),X(*m,zz-2.2),X(*b,z-1),mem,.45,.3)
        s.tri(X(*w,z),X(*T[4],z-1),X(*B,z),mem,.45,.3)
        for i,a in enumerate(T):s.tube([X(*w,z+.8),X((w[0]+a[0])/2+(1.4 if i<3 else 1)*k,(w[1]+a[1])/2+1.8*k*(1 if i<3 else .2),z+.8),X(a[0],a[1],z)],[1.5*k**.5,1.15*k**.5,.35],bone,.5,n=6)
        s.tube([X(*B,z+1),X(x+3*k,y+9*k,z+2),X(*w,z+1.2)],[2.9*k**.5,2.4*k**.5,2.1*k**.5],bone,.8,n=6);s.tube([X(*w,z+1.5),X(w[0]-1*k,w[1]+5*k,z+2),X(w[0]+3*k,w[1]+8*k,z+2)],[1.6*k**.5,1.1*k**.5,.3],mat('bone',.05),.5,n=5)
    s.both(g)
def skullback(s,t,E):
    b=mat('bone',.35,.30,crack=1.1);h=mat('horn',.25,.5,ring=.75,rfreq=1.9,bias=-.05);bl=mat('blood',.1,spec=.8)
    rail(s,E,mat('oldbone',.3,.5),1.15)
    for i in range(8):
        x=E-3-i*6.6
        def v(X,q):s.ell(X(x,3.8,1),(2.4,2.1,2.4),b,.5);s.ell(X(x,-3.8,1),(2.,1.7,2.),b,.5);s.tube([X(x,5,0),X(x+1.2,9-i*.25,-1),X(x+4,12-i*.4,-2)],[1.6,1.1,.25],b,.5,n=5)
        s.both(v)
    for x,l in((-66,8),(-50,12),(-41,6),(43,9),(56,13),(69,7)):drip(s,x,-4,l,bl,t)
    s.both(lambda X,q:(s.tube([X(E+1,0,0),X(E+10,3,0),X(E+17,11,1),X(E+15,20,2)],[3.6,3.2,2.2,.3],h,.8),s.tube([X(E+1,-1,1),X(E+9,-6,1),X(E+17,-5,2)],[2.8,2.,.3],h,.8)))
    z=6;s.ell((0,12,z),(12.5,9.5,10),b).ell((0,4,z+5),(9,10,7),b,4).ell((0,-8,z+8),(5.8,10,5),b,4).ell((0,17,z+4),(2.2,7,3),b,3)
    def f(X,q):
        s.ell(X(7.7,10,z+5),(5.2,3.4,5),b,2.5,rot=q*.45);s.ell(X(8,1,z+4),(3.7,5,4),b,2.5,rot=-q*.3)
        s.tube([X(6,16,z+2),X(17,23,z-1),X(29,20,z),X(34,8,z+3),X(28,-3,z+7),X(19,-4,z+10),X(17,5,z+12)],[5.6,6.4,6,5.2,4.2,2.9,.7],h,.8)
        s.ell(X(6.5,6.6,z+11),(3.7,3.1,7),pit,.5,1,rot=q*.35);s.ell(X(2.1,-11,z+13),(1.5,3.4,5),pit,.5,1,rot=q*.2);s.ell(X(6.3,6.4,z+9),(2.1,1.9+.3*S(t),1.6),eye('gore',.55+.15*S(t)))
        for i in range(3):s.tube([X(1.2+i*1.5,-16+i*.9,z+10-i),X(1.4+i*1.6,-20+i*.9,z+10-i)],[1.1,.6],mat('bone',.05,.5,bias=.08),.2)
    s.both(f);drip(s,-3,-18,7,bl,t,z+10,.8)
def broodmother(s,t,E):
    c=mat('crimson',.35,.35,spec=.5,bias=-.09);d=mat('crimson',.25,.5,ring=.3,rfreq=2.4,bias=-.05);g=mat('gold',.15,spec=.7);bn=mat('bone',.12,.4);si=mat('silk',.35,.6)
    rail(s,E,mat('crimson',.3,.5,bias=-.06),1.3)
    for i in range(5):s.both(lambda X,q:s.tube([X(30+i*13,5,0),X(31+i*13,8,0),X(34+i*13,10.5,-1)],[1.4,1,.25],d,.4,n=4))
    legs(s,[(9,8,27,29,43,3.5),(9,8,42,31,63,3.5),(9,6,56,26,80,3.5),(8,4,66,17,91,3)],d,t,g,2.7)
    def ends(X,q):
        for j,(x,l,r) in enumerate(((E+1,13,5.2),(E-11,9,3.6),(E-21,15,4.2))):p=1+.05*S(t*2+j);s.tube([X(x,-4,-1),X(x,-4-l+r,-1)],[.45,.45],si,.2);s.ell(X(x+.8*S(t+j),-4-l-r*.6,-1),(r*p,r*1.28*p,r*p),si,1.);s.ell(X(x+.8*S(t+j)+r*.1,-5-l-r*.6,r-1.6),(r*.42,r*.5,1.4),eye('gore',.1+.2*S(t+j)))
    s.both(ends);z=5
    s.ell((0,8,z-2),(15.5,11.5,10),c).ell((0,3,z+3),(12,8,8),c,3).ell((0,13,z),(8,7,7),c,3)
    ch=1.4*S(t)
    def f(X,q):
        s.ell(X(8.6,12.5,z+5),(6,2.6,4.6),c,2,rot=q*.35);s.tube([X(11,6,z),X(17,4,z+3),X(20,-3,z+6),X(17,-9+ch,z+8)],[2.6,2.4,2.2,1.],d,.8);s.ell(X(5.1,-3.4,z+7),(5.0,7.6,6),c,1.4,rot=-q*.12);[s.tube([X(3+j*2,-1-j*.4,z+13-j),X(3.4+j*2.2,-4,z+13.4-j)],[.5,.2],d,.2) for j in range(3)]
        s.tube([X(5.6,-10,z+8),X(9.6+ch*.6,-16,z+10),X(8.4+ch,-23,z+11),X(3.2+ch,-28,z+11)],[4.2,3.7,2.4,.3],bn,.8)
        s.tube([X(3.4,18,z),X(5,25,z-1),X(8,31,z-3)],[2.4,1.7,.3],g,.8);s.tube([X(9,15,z-1),X(15,22,z-2),X(20,24,z-4)],[2.4,1.6,.3],g,.8)
    s.both(f);s.tube([(0,18,z+1),(0,27,z),(0,35,z-2)],[2.7,1.9,.3],g,.8);s.ell((0,20,z+5),(2.2,2.8,2),eye('gore',.5+.2*S(t)))
    spider_eyes(s,[(3.9,6.5,2.9),(9.4,8.2,2.2),(2.8,12,1.5),(7.6,12.6,1.2)],'gore',z+11.5,t,.6)
def twin(s,t,E):
    c=mat('purple',.35,.35,spec=.5,bias=-.11);d=mat('purple',.25,.5,ring=.35,rfreq=2.2,bias=-.05);h=mat('horn',.2,.5,ring=.45,rfreq=2.);bn=mat('bone',.12,.4);si=mat('silk',.1,.6,bias=.05)
    rail(s,E,d,1.3);legs(s,[(26,5,44,25,56,3.4),(26,5,58,24,73,3.4),(24,4,70,18,88,3)],d,t,h,2.5)
    def web(X,q):
        A=[X(E+2,y*.3,0) for y in(-1,1)];
        P=[(E+8,27),(E+22,18),(E+27,2),(E+20,-14),(E+7,-22)]
        for x,y in P:s.tube([X(E,0,-2),X(x+S(t+y)*.5,y,-2)],[.55,.4],si,.2)
        for k in(.34,.6,.86):s.tube([X(E+(x-E)*k,y*k-1.5*(i%2),-2) for i,(x,y) in enumerate([p for a,b in zip(P[:-1],P[1:]) for p in(a,((a[0]+b[0])/2,(a[1]+b[1])/2))]+[P[-1]])],[.42]*3,si,.2,n=13)
    s.both(web);z=5
    for q in(-1,1):
        X=lambda x,y,z=0:(q*x,y,z);ch=1.3*S(t+q);er='gore' if q<0 else 'ghost'
        s.ell(X(15,7,z-1),(13,10.5,9),c).ell(X(17,2,z+3),(10,7.5,7),c,3).ell(X(13,12,z),(7,6,6),c,3)
        for k,o in((-1,0),(1,1.2)):
            x=17+k*4.2;s.ell(X(x,-3,z+6),(4.3,6.6,5),c,1.3);s.tube([X(x,-8,z+7),X(x+k*(3+ch*.5)+.6,-14,z+9),X(x+k*(1.6+ch),-20,z+10),X(x-k*2,-24,z+10)],[3.3,2.9,1.9,.3],bn,.8)
        s.tube([X(9,15,z),X(6,24,z-1),X(12,32,z-2),X(20,34,z-2)],[3.1,2.8,1.8,.3],h,.8);s.tube([X(20,14,z-1),X(29,21,z-2),X(38,21,z-3),X(42,16,z-3)],[2.9,2.4,1.5,.3],h,.8)
        for i,(x,y,r) in enumerate(((13.4,6,2.5),(20.6,6,2.5),(17,11,1.9),(25.4,8.4,1.6),(9,9,1.6),(12.6,12.2,1.1),(21.5,12.4,1.1))):s.ell(X(x,y,z+11-abs(x-16)*.35),(r,r,r),eye(er,.6+.12*S(t+i)))
    s.cry((0,-9,z+4),(0,21,z+4),4.6,mat('vio',0,glow=1,bias=.22+.12*S(t)),6);s.both(lambda X,q:s.tube([X(1,16,z+3),X(5,9,z+7),X(4,0,z+7),X(1,-6,z+4)],[1.5,1.8,1.6,.6],d,.6))
def abyss(s,t,E):
    ir=mat('iron',.3,.5,spec=.6);cr=lambda i:mat('teal' if i%2 else 'ghost',.0,spec=.9,glow=1,bias=-.02+.16*max(0,S(t+i*1.3)));th=mat('black',.2,.5,bias=.05)
    rail(s,E,ir,1.35);z=4
    for i,(x,y,l,a,r) in enumerate(((13,8,28,.22,3.6),(20,6,21,.50,3.),(27,4,13,.72,2.4),(41,3,9,.2,2.),(49,3,6,-.3,1.7),(E-17,3,9,-.25,2),(E-8,2,17,-.08,2.8),(E,1,24,.22,3.4),(E+5,-1,17,.75,2.7),(E+6,-3,12,1.3,2.2),(7,10,24,.05,2.8))):s.both(lambda X,q:s.cry(X(x,y,-3+i%3),X(x+l*np.sin(a),y+l*np.cos(a),-3+i%3),r,cr(i),5+i%2))
    for i,(x,l,r) in enumerate(((22,11,2.2),(33,7,1.7),(58,8,1.8),(E-12,10,2.),(E-3,17,2.7),(E+4,9,2.))):s.both(lambda X,q:s.cry(X(x,-3,0),X(x+(i%2)*1.5,-3-l,0),r,cr(i+3),5))
    lid=2.2 if False else [0,0,0,0,0,1.5,5.5,1.5][int(round(t/(2*np.pi/8)))%8] # it blinks
    s.ell((0,1,z-3),(20,14,9),th);s.ell((0,1,z+5),(14.5,8.6,8),pit,.6,1);s.ell((0,1,z+1),(9.6,8.8,7),mat('ghost',0,glow=1,kind=1,bias=.42));s.ell((0,1,z+4),(6.6,7,5.6),eye('ghost',.85),0);s.ell((0,1,z+9),(1.3,6.2,2.4),pit)
    for i in range(7):
        a=i/6*np.pi;s.both(lambda X,q:0)
        x=C(a)*15.5;s.tube([(x*1.02,1+S(a)*9.4-lid,z+4),(x*.9,1+S(a)*6.3-lid,z+8.5)],[1.6,.3],ir,.4);s.tube([(x*1.02,1-S(a)*9.4+lid*.6,z+4),(x*.9,1-S(a)*6.,z+8.5)],[1.6,.3],ir,.4)
    for sg in(1,-1):s.tube([(-20,1,z),(-13,1+sg*(8.6-lid*(sg>0)),z+4),(0,1+sg*(11.4-lid*1.4*(sg>0)),z+6),(13,1+sg*(8.6-lid*(sg>0)),z+4),(20,1,z)],[2,3.4,3.8,3.4,2],ir,.8)
    s.both(lambda X,q:(s.tube([X(17,5,z),X(27,12,z-1),X(31,23,z-2),X(25,33,z-2)],[3.6,3.1,2,.3],th,.8),s.tube([X(19,0,z),X(28,1,z),X(36,-6,z)],[3,2.2,.3],th,.8),s.tube([X(12,-9,z),X(19,-15,z),X(18,-24,z+1)],[2.8,2,.3],th,.8)))
def boneking(s,t,E):
    b=mat('bone',.35,.28,crack=1.2);g=mat('gold',.18,.4,spec=.8);d=mat('oldbone',.3,.4);h=mat('black',.2,.5,ring=.5,rfreq=1.8,bias=.06);rb=eye('gore',.45+.2*S(t))
    rail(s,E,d,1.3)
    for i in range(8):
        x=26+i*8.2;s.both(lambda X,q:(s.ell(X(x,3.8,1),(2.1,1.9,2),d,.5),s.tube([X(x,-3.6,0),X(x+4,-9+i*.4,1),X(x+1,-17+i*1.1+.5*S(t+i),2)],[1.7,1.5,.3],d,.6,n=6),s.tube([X(x,5,0),X(x+1.5,8,-1),X(x+4,9.6,-1)],[1.2,.9,.2],d,.4,n=4)))
    def br(X,q):s.tube([X(E+3,-12,0),X(E+2,-4,1),X(E+3,5,1)],[.5,2,2.4],g,.8);s.ell(X(E+3,8,1),(6,3.4,5),g,1.);s.ell(X(E+3,11.4,1),(4.6,2,4),pit,.4,1);[s.tube([X(E+3+k*5,8,2),X(E+3+k*7,14,2)],[1.3,.3],g,.4) for k in(-1,1)]
    s.both(br);[flame(s,q*(E+3),9,19,'fire',t+q,1.15,2) for q in(-1,1)];z=6;j=1.6*(.5+.5*S(t))
    s.ell((0,-13-j,z+3),(7.4,5.2,6),b).ell((0,9,z-1),(13.6,12.4,11),b,0).ell((0,-2,z+3),(9.6,8.4,7.4),b,3)
    def f(X,q):
        s.ell(X(6,10,z+7),(5.6,2.4,4),b,2.,rot=q*.22);s.ell(X(9.4,-.6,z+4),(3.8,3.4,4.4),b,1.8,rot=-q*.5);s.tube([X(8.6,-3,z+1),X(8.6,-9-j*.5,z+1),X(6,-14-j,z+4)],[2.4,2.3,2.2],b,1.4)
        s.ell(X(5.3,4.6,z+10.6),(3.9,3.7,7),pit,.6,1,rot=q*.2);s.ell(X(5.2,4.4,z+7.6),(1.9,1.9,1.4),eye('fire',.7+.15*S(t)));s.ell(X(1.4,-1.4,z+12),(1.2,2.6,5),pit,.5,1,rot=-q*.25)
        s.tube([X(10,14,z-2),X(20,17,z-3),X(29,26,z-3),X(26,38,z-3)],[4.4,4.2,3,.4],h,.8);s.tube([X(11,8,z-3),X(20,6,z-2),X(28,10,z-1)],[3,2.2,.3],h,.8)
        for i in range(4):x=1.1+i*1.95;s.tube([X(x,-6.6+i*.3,z+9.6-i*.8),X(x,-10+i*.4,z+9.8-i*.8)],[1.05,.85],mat('bone',.04,bias=.1),.15);s.tube([X(x,-10.6-j+i*.3,z+8.8-i*.8),X(x,-13.6-j+i*.4,z+8.4-i*.8)],[.8,1.05],mat('bone',.04,bias=.04),.15)
    s.both(f)
    s.tube([(-13,17,z+3),(-7,15.4,z+9),(0,15,z+10.6),(7,15.4,z+9),(13,17,z+3)],[2.3]*5,g,.6)
    for x,h_ in((0,17),(6.6,11),(12.4,13)):
        for q in((1,-1) if x else (1,)):zz=z+9.6-x*.55;s.tube([(q*x,16.5,zz),(q*x*1.08,16.5+h_*.5,zz-1),(q*x*1.16,16.5+h_,zz-2)],[2.6,1.8,.3],g,1.);s.ell((q*x*1.0,17.2,zz+2.4),(1.5,1.6,1.2),rb)
def hive(s,t,E):
    a=mat('amber',.45,.3,spec=.6,bias=-.12);w=mat('wood',.35,.4);ho=mat('amber',.1,.3,spec=1.,bias=.12);ch=mat('chitin',.25,.4,ring=.4,rfreq=2.);bn=mat('bone',.1)
    rail(s,E,w,1.5,wob=.6)
    for i in range(11):x=26+i*5.;s.both(lambda X,q:(s.ell(X(x,4.4,0),(3,2.2+(i*7%3)*.4,2.6),ho,1.2),s.ell(X(x+2,-4.2,0),(2.8,1.8,2.4),ho,1.2)))
    for i,(x,l) in enumerate(((-70,8),(-60,14),(-51,6),(-43,17),(-33,9),(33,13),(42,7),(50,16),(61,9),(70,12))):drip(s,x,-4,l,ho,t,1.,1.25)
    wing(s,E-3,3,.60,mat('silk',.05,.5,glow=0,bias=-.12),w,t*1,3.4);z=3
    s.ell((0,5,z-3),(24,19,10),a).ell((0,16,z-3),(15,13,9),a,4).ell((0,-9,z-3),(17,11,9),a,4)
    r3=6.3;cells=[(x*r3*1.78+(y%2)*r3*.89,5+y*r3*1.52) for y in(-2,-1,0,1,2) for x in(-2,-1,0,1,2)]
    for i,(x,y) in enumerate(cells):
        if (x/24)**2+((y-5)/22)**2>.86:continue
        zz=z+7.5*np.sqrt(max(0,1-(x/27)**2-((y-5)/27)**2));s.cry((x,y,zz-5),(x+.01,y,zz+14),4.7,mat('chitin',0,bias=-.12,spec=0),6);s.P[-1]=s.P[-1][:9]+(1,)+s.P[-1][10:]
        if i%3!=1:s.ell((x+.5*S(t+i),y+.4*C(t+i),zz-1.4),(2.7,2.7,2.4),eye('fire' if i%2 else 'gore',.35+.25*S(t+i*2)));s.ell((x+.5*S(t+i)+.3,y,zz+1),(.7,1.6,.8),pit)
    c_=1.6*S(t);s.both(lambda X,q:(s.ell(X(6,-17,z+4),(5,4.4,4.6),ch,1.),s.tube([X(8,-18,z+5),X(15+c_,-22,z+7),X(14+c_,-30,z+8),X(5+c_,-35,z+8)],[3.8,3.6,2.5,.3],ch,.8),s.tube([X(7,24,z),X(12,32,z),X(20,36+c_*.6,z),X(26,33+c_,z)],[1.6,1.3,1.,1.5],ch,.6)))
def colossus(s,t,E):
    st=mat('stone',.75,.22,crack=1.6);mo=mat('moss',.9,.55,spec=0,bias=.03);wd=mat('wood',.4,.5,ring=.3,rfreq=1.6);r=np.random.default_rng(5)
    for i in range(9):
        x=27+i*5.6;a,b_=r.uniform(2.4,4.2),r.uniform(2,3.4);s.both(lambda X,q:(s.ell(X(x,4.6,0),(a,a*.8,3),st,.8),s.ell(X(x+2,-4.4,0),(b_,b_*.8,3),st,.8),s.ell(X(x,4.6+a*.6,.6),(a*1.05,a*.5,3),mo,.8)))
    rail(s,E,st,1.3);[s.both(lambda X,q:s.tube([X(x,-5,1),X(x+1+.8*S(t+x),-5-l*.55,1),X(x-1+1.6*S(t+x),-5-l,1)],[1.5,1.1,.35],mo,.6,n=6)) for x,l in((30,12),(38,7),(46,16),(55,9),(63,14))]
    def fist(X,q):
        s.ell(X(E+4,0,3),(8.6,9,7),st,1.5)
        for i in range(4):y=7.2-i*4.8;s.tube([X(E+7,y,5),X(E-1,y+.6,10),X(E-6,y,6)],[2.9,2.7,2.2],st,.35,n=5)
        s.ell(X(E+5,8,3),(8,3.2,6),mo,1.6);s.tube([X(E+7,9,2),X(E+7.4,15,2)],[1.1,1.3],mat('bone',.05),.4);s.ell(X(E+7.4,17,2),(4.6,2.9,4.4),mat('gore',.1,spec=.5),.2);s.ell(X(E+5.8,18.6,5),(.9,.8,.8),mat('bone',0,bias=.3))
    s.both(fist);z=4
    s.box((0,2,z),(16,17,9),st,0,6).ell((0,12,z+5),(17,4.4,6.4),st,3).ell((0,1,z+9),(3.8,8,5.4),st,2.4).ell((0,-12,z+6),(11,6,6),st,3)
    def f(X,q):
        s.ell(X(12.5,-2,z+5),(5,6,5),st,2.5);s.ell(X(8,6.4,z+13),(5.4,3.1,7),pit,.6,1,rot=q*.22);s.ell(X(8,6.2,z+8.2),(2.7,2.3,1.8),eye('venom',.62+.16*S(t)))
        s.tube([X(11,18,z-3),X(18,26,z-3),X(28,29,z-4),X(37,38,z-4)],[4,3.1,2.1,.4],wd,.8);s.tube([X(20,27,z-3),X(20,34,z-3),X(24,39,z-3)],[2.1,1.5,.3],wd,.6);s.tube([X(28,29,z-4),X(38,28,z-4)],[1.7,.3],wd,.5);s.ell(X(36,36,z-3),(3.6,2.6,3),mo,.8);s.ell(X(23,37,z-2),(3.2,2.4,2.6),mo,.8)
        s.tube([X(10,16,z+6),X(15,9,z+6),X(17,0,z+4),X(17,-9+S(t),z+3)],[2.6,2.4,1.8,.5],mo,1.2)
        [s.tube([X(x,-8,z+12),X(x,-12.5-(x%2),z+12.6)],[1.7,.8],mat('stone',.1,bias=.12),.2) for x in(2,6)]
    s.ell((0,-10.5,z+15),(9.6,2.6,7),pit,.4,1);s.both(f);s.ell((0,18.4,z+1),(16,4.4,9),mo,2)
    for i,x in enumerate((-9,-4.6,0,4.6,9)):s.tube([(x,-16,z+9),(x+S(t+i)*.8,-23-(i%2)*4,z+9),(x+S(t+i)*1.4,-29-(i%2)*5,z+8)],[3,2.1,.35],mo,1.6,n=6)
def reaper(s,t,E):
    cl=mat('black',.5,.35,spec=.05,bias=.03);b=mat('bone',.3,.3,crack=1.);ir=mat('iron',.12,.5,spec=.9,bias=.04);bl=mat('blood',.1,spec=.8);wd=mat('wood',.3,.6,ring=.3,rfreq=1.4)
    rail(s,E,ir,1.2)
    for i in range(9):x=25+i*5.7;s.both(lambda X,q:s.ell(X(x,-3.8 if i%2 else 3.8,.8),(3.1,1.7,1.7),ir,.2))
    w=1.2*S(t)
    def sc(X,q):
        s.tube([X(-10,-27,-4),X(14,-6,-4),X(42,18+w*.4,-3),X(58,29+w,-3)],[1.6,1.7,1.7,1.7],wd,.5,n=10)
        P=[(54,29),(68,28),(82,20),(91,5),(90,-14)]
        for i,(k,m) in enumerate(((1.,ir),)):s.tube([X(x,y+w,-1) for x,y in P],[4.6,5.4,4.8,3.2,.4],m,.8,n=14,flat=2.4)
        s.tube([X(x-2.2-j*.3,y-3.6+w,1.4) for j,(x,y) in enumerate(P[:-1])]+[X(87.5,-12+w,1)],[1.3,1.7,1.7,1.3,.3],bl,.6,n=12,flat=1.6);s.ell(X(56,28+w,1),(4,4,4),b,.6);s.ell(X(55,27.6+w,4),(1.6,1.6,2),pit,.3,1);s.tube([X(54,31+w,0),X(50,37+w,0),X(54,41+w,0)],[2.4,1.8,.3],ir,.6)
        for i,(x,y) in enumerate(((66,21),(76,15))):drip(s,q*x,y+w-2,7+i*3,bl,t+i,2,.9)
    s.both(sc);z=4
    for i,(x0,x1,y1) in enumerate(((-17,-9,-31),(-11,-3,-37),(-5,5,-33),(3,11,-38),(9,17,-30))):s.tri((x0,-4,z+1),(x1,-4,z+2),((x0+x1)/2+1.2*S(t+i),y1,z),cl,2.2,1.6)
    s.ell((0,6,z-2),(18.5,24,10),cl).ell((0,24,z-3),(7,9,7),cl,5).ell((0,5,z+10),(11.6,15.5,12),pit,1.4,1)
    s.both(lambda X,q:(s.tube([X(0,31,z+6),X(9,24,z+8),X(14.5,10,z+8.6),X(13.5,-6,z+7),X(8,-13,z+7)],[2.2,3,3,2.6,1.4],cl,1.6),s.tube([X(18,4,z),X(22,-6,z),X(23,-19+S(t),z-1)],[3.4,2.6,.4],cl,1.6)))
    zz=z+1;j=.9*(.5+.5*S(t));s.ell((0,8,zz),(8.6,8.4,7),b).ell((0,1,zz+2),(6,5.6,5),b,2.4).ell((0,-6-j,zz+2),(4.6,3,4),b,.6)
    def f(X,q):s.ell(X(3.6,6.4,zz+7),(2.8,2.7,5),pit,.5,1,rot=q*.25);s.ell(X(3.6,6.3,zz+4.8),(1.5,1.5,1.2),eye('gore',.68+.15*S(t)));s.ell(X(1,1.8,zz+8),(.9,1.7,4),pit,.3,1);[s.tube([X(.9+i*1.7,-1.6,zz+6-i*.6),X(.9+i*1.7,-4.4,zz+6-i*.6)],[.85,.6],mat('bone',.03,bias=.1),.1) for i in range(3)]
    s.both(f);s.both(lambda X,q:[s.tube([X(16+k*2.6,-3+k*.5,z+8),X(18+k*3.,1.6,z+10),X(18+k*3.2,-5.,z+9)],[1.2,1.2,.4],b,.3,n=5) for k in range(4)])
def thousand(s,t,E):
    v=mat('void',.6,.4,spec=.7,bias=.06);d=mat('void',.3,.5,ring=.5,rfreq=2.2,spec=.6,bias=.07);sc=mat('flesh',.12,.5,bias=.16)
    rail(s,E,v,1.6,wob=.7)
    for i,(x,sg,l) in enumerate(((27,1,18),(36,-1,20),(46,1,22),(55,-1,17),(65,1,15),(72,-1,14))):
        def f(X,q):
            u=np.linspace(0,1,9);cu=u*1.9+.35*S(t+i+q);ex=x+l*.42*np.cumsum(np.sin(cu*1.6))/9*1.8;y=sg*(3+l*np.cumsum(np.cos(cu*1.05))/9*1.25);s.tube([X(a,b,-1+c*3) for a,b,c in zip(ex,y,u)],[3.1,2.7,2.3,1.9,1.5,1.1,.8,.6,.3],d,.7,n=9)
            s.ell(X(ex[3],y[3],2.6),(1.9,1.9,1.6),eye('fire',.5+.2*S(t+i)));s.ell(X(ex[3],y[3],4),(.5,1.2,.7),pit)
        s.both(f)
    lk=np.array([0,1.6,2.4,1.6,0,-1.6,-2.4,-1.6])[int(round(t/(2*np.pi/8)))%8];bl=[0,0,0,0,0,0,3,7][int(round(t/(2*np.pi/8)))%8]
    s.both(lambda X,q:(s.ell(X(E+5,0,1),(8,7.6,6.5),v,1.),s.ell(X(E+5,0,6),(5.6,4.4,3.4),sc,.0),s.ell(X(E+5+lk*.4*q,0,8.2),(2.7,3,1.8),eye('gore',.6)),s.ell(X(E+5+lk*.4*q,0,9.8),(.7,2,.8),pit),[s.tube([X(E+9,a*4,0),X(E+17,a*9,0),X(E+17+S(t+a),a*17,1)],[2.6,2,.3],d,.7,n=6) for a in(-1,1)]))
    z=3
    for i,a in enumerate(np.linspace(.12,np.pi-.12,9)):l=17+4*(i%2);s.tube([(C(a)*17,2+S(a)*13,z-3),(C(a)*(22+l*.35),2+S(a)*(14+l*.55),z-3),(C(a)*(23+l*.5)+2.4*S(t+i),2+S(a)*(15+l*.95),z-2)],[3.6,2.6,.35],d,1.,n=7)
    for i,a in enumerate(np.linspace(.5,np.pi-.5,5)):s.tube([(C(a)*15,-S(a)*11,z-3),(C(a)*21,-S(a)*21,z-3),(C(a)*22+2.*S(t+i+2),-S(a)*31,z-2)],[3.6,2.6,.35],d,1.,n=7)
    s.ell((0,1,z-2),(25,18,10),v).ell((0,1,z+9),(18.4,10.6-bl,10),pit,1.6,1).ell((0,1,z+1),(15,13,8.6),sc,0)
    s.ell((lk,1,z+6.4),(8,8.2,3.8),eye('gore',.45),0).ell((lk,1,z+8),(5.8,6.2,3.2),eye('fire',.75),0).ell((lk,1,z+10.6),(1.5,5.4,1.6),pit)
    for q in(-1,1):s.tube([(q*13.6,1.6,z+6.4),(q*10,3.4,z+8.4)],[.5,.2],mat('gore',0,bias=.1),0);s.tube([(q*13.2,-1,z+6.4),(q*9.6,-3.,z+8.4)],[.5,.2],mat('gore',0,bias=.1),0)
    for sg in(1,-1):s.tube([(-22,1,z+3),(-12,1+sg*(10.6-bl),z+7),(0,1+sg*(12.8-bl*1.25),z+8.4),(12,1+sg*(10.6-bl),z+7),(22,1,z+3)],[2.2,3.2,3.7,3.2,2.2],v,1.)
    for i,(x,y,r) in enumerate(((18,13,2.),(9,17,1.7),(0,18.6,2.1),(22.5,5,1.5),(18,-11,1.9),(8.6,-15.6,1.7),(0,-17,2.))):
        for q in((-1,1) if x else(1,)):s.ell((q*x,y,z+5-abs(y)*.10),(r,r,r),eye('fire',.55+.3*S(t*1+i*2+q)));s.ell((q*x,y,z+6.6-abs(y)*.10),(.4,r*.7,.8),pit)
def emperor(s,t,E):
    ir=mat('iron',.3,.35,spec=.7);sg=mat('iron',.2,.5,ring=.4,rfreq=2.,spec=.6);am=mat('amber',.2,.4,spec=.8);cl=1.8*(.5+.5*S(t))
    rail(s,E,ir,1.35);[s.both(lambda X,q:s.ell(X(30+i*9,4.4,1),(1.7,1.4,1.5),am,.3)) for i in range(5)]
    legs(s,[(12,0,31,-13,43,-31),(12,-1,42,-11,56,-27),(12,-2,53,-9,68,-22)],sg,t,None,2.2,-5,.7)
    def claw(X,q):
        s.tube([X(16,5,-3),X(34,14,-3),X(E-18,14,-2),X(E-5,3,0)],[3.,3.2,3.2,3.6],sg,.8,n=9);s.ell(X(E+8,2,3),(10.6,8.4,7),ir,1.5,rot=q*.15);s.ell(X(E+7,5,7),(6,3.4,4),ir,2)
        s.tube([X(E+13,7,3),X(E+23,14+cl,4),X(E+35,13+cl,4),X(E+41,4+cl*.6,4)],[5.4,5,3.4,.4],ir,1.,n=8);s.tube([X(E+13,-3,4),X(E+23,-9-cl,5),X(E+33,-7-cl,5),X(E+39,1-cl*.6,5)],[4.4,3.9,2.6,.4],ir,1.,n=8)
        for i in range(4):s.tube([X(E+20+i*4.4,9.4+cl-.4*i,5),X(E+21+i*4.4,6.2+cl-.4*i,5.4)],[1.3,.3],am,.3);s.tube([X(E+19+i*4.4,-4.6-cl+i*.4,6),X(E+20+i*4.4,-1.6-cl+i*.4,6.4)],[1.2,.3],am,.3)
    s.both(claw);sw=1.6*S(t);T=[(13,9,-4,7),(21,16,-4,6.6),(26,25,-4,6.1),(23,33,-3,5.5),(15,37,-2,5),(6,37,-1,4.6)]
    for i,(x,y,z_,r) in enumerate(T):k=i/5;s.ell((x+sw*k,y,z_),(r,r*.92,r),ir,.35);s.ell((x+sw*k,y+r*.3,z_+r*.75),(r*.5,r*.24,1.4),am,.5)
    s.ell((-4+sw,35,1),(6.2,5.4,5.6),am,.8);s.tube([(-8+sw,34,2),(-15+sw,31,3),(-17+sw,24,4),(-13+sw,18,5)],[4,3,1.8,.3],am,.8);s.ell((-13+sw,16-2*(.5+.5*S(t)),5),(1.5,2.1,1.4),eye('venom',.7));z=4
    s.ell((0,3,z-1),(17.5,12,10),ir).ell((0,9,z+2),(12,6,7),ir,3).ell((0,-3,z+4),(13,7,7),ir,3);s.tube([(0,14,z+6),(0,6,z+11),(0,0,z+11.6)],[1.6,1.9,.8],am,.6)
    ch=1.3*S(t+1);s.both(lambda X,q:(s.ell(X(8,8,z+8),(6.4,2.4,3.6),ir,1.6,rot=q*.3),s.ell(X(5.4,-8,z+7),(4.8,6,5),am,1.),s.tube([X(6,-13,z+8),X(9.6+ch,-18,z+9),X(8+ch,-25,z+10),X(2.6+ch,-28,z+10)],[3.6,3.1,2,.3],mat('black',.1,spec=.9,bias=.1),.8),s.tube([X(13,-3,z+3),X(19,-9,z+5),X(17,-16+ch,z+7)],[2.6,2.2,.4],sg,.8),s.tube([X(15,8,z-1),X(23,14,z-2),X(29,13,z-2)],[2.8,2,.3],ir,.8)))
    spider_eyes(s,[(4.2,3.4,2.4),(9.6,4.6,1.8),(13,2.6,1.3),(2.6,8.4,1.2)],'venom',z+12.4,t,.62)
def leviathan(s,t,E):
    d=mat('deep',.55,.55,spec=.6,bias=.02);r=mat('deep',.25,.5,ring=.4,rfreq=1.8,spec=.5,bias=.05);f=mat('teal',.1,.5,spec=.3,bias=-.10);tooth=mat('bone',.08,.4,bias=.08);fl=mat('gore',.3,.4,spec=.8,bias=-.08)
    wing(s,E-10,-1,1.05,f,r,t,2.4);rail(s,E,r,1.5)
    for i in range(6):
        x=36+i*12.5;s.both(lambda X,q:(s.tri(X(x-5,3.5,-1),X(x+5,3.5,-1),X(x+6+S(t+i),16-i*.8,-2),f,.4,.4),s.tube([X(x+5,4,-.5),X(x+6+S(t+i),16-i*.8,-1.6)],[1.1,.3],r,.4)))
        def te(X,q):
            u=np.linspace(0,1,8);s.tube([X(x-3+3.2*S(u_*4.4-t+i+q)*u_,-4-u_*(24-i*2),1+u_*2) for u_ in u],[2.3,2.1,1.9,1.6,1.3,1.,.8,1.3],r,.6,n=8);s.ell(X(x-3+3.2*S(4.4-t+i+q),-5-(24-i*2),3),(1.7,1.7,1.7),eye('ghost',.7+.2*S(t+i)))
        s.both(te)
    z=5;o=1.6*S(t)
    s.ell((0,8,z-3),(24,20,13),d).ell((0,-13-o*.5,z-1),(19,11,11),d,5).ell((0,20,z-3),(10,11,9),d,5).ell((0,-4,z+13),(18,13.4+o*.5,14),fl,2.,1).ell((0,-5,z+15),(14.4,10.4+o*.5,17),pit,2.,1).ell((0,-14.4-o*.4,z+7),(8,3.4,7),fl,1.)
    def g(X,q):
        s.tube([X(0,10.6,z+10),X(9,10,z+9),X(17,5,z+7),X(20,-5,z+6),X(15,-15-o*.5,z+7),X(6,-19-o*.5,z+9),X(0,-19.6-o*.5,z+9.4)],[3.4,3.4,3.1,2.6,2.8,3.,3.],d,1.4)
        for x,l,y in((2.4,8,9),(6.6,14,8.6),(11.2,9.6,6.8),(15,11.5,3)):s.tube([X(x,y,z+11-x*.15),X(x*1.0+.3,y-l*.55,z+13-x*.2),X(x*.93,y-l,z+12.4-x*.2)],[1.9,1.5,.25],tooth,.25,n=4)
        for x,l,y in((4.4,9,-17.6),(9,12.5,-16),(13.6,8,-12.4)):s.tube([X(x,y-o*.5,z+11-x*.1),X(x+.5,y+l*.55-o*.5,z+13.4-x*.2),X(x*.97,y+l-o*.5,z+12.6-x*.2)],[1.9,1.4,.25],tooth,.25,n=4)
        s.tube([X(16,16,z-2),X(26,22,z-3),X(37,22,z-3),X(44,30,z-3)],[3.8,3.1,2.1,.3],mat('bone',.2,.4,ring=.4,rfreq=1.7),.8);s.tube([X(21,2,z-2),X(30,3,z-3),X(36,-3,z-2)],[3.6,2.6,.3],d,1.);s.ell(X(11,14.6,z+6),(6.6,2.8,4.6),d,2.,rot=q*.34)
    s.both(g);lx=4.4*S(t);s.tube([(0,28,z),(3,37,z+2),(11+lx*.3,39.5,z+5),(17+lx*.6,33,z+7)],[2.2,1.4,.9,.8],r,.7);s.ell((17.4+lx*.6,30,z+7),(3.4,3.4,3.4),eye('ghost',.95));spider_eyes(s,[(9.6,14.4,2.7),(4,18.4,1.9),(15.6,12,1.8),(5.6,23.4,1.4)],'venom',z+10.6,t,.7)
def sleeper(s,t,E):
    st=mat('stone',.9,.17,crack=1.6);mo=mat('moss',.9,.5,spec=0);cr=lambda i:mat('ghost' if i%2 else 'teal',0,spec=.9,glow=1,bias=.02+.18*S(t+i*1.4));r=np.random.default_rng(8)
    for i in range(13):
        x=33+i*6.4;h=7+7*abs(S(i*1.9))+(i>9)*6;w=5.4;s.both(lambda X,q:(s.tube([X(x,2,-3),X(x+1.5,4+h*.5,-3),X(x+2,4+h,-4)],[w,w*.62,.8],st,1.6,n=4),s.tube([X(x+2,-3,-2),X(x+1.4,-6-h*.45,-2),X(x+1,-7-h*.75,-2)],[4.,2.2,.5],st,1.2,n=4)))
        if i%3==0:s.both(lambda X,q:s.ell(X(x+1,5+h*.45,.5),(5,2.2,3),mo,1.4))
    rail(s,E,st,1.5)
    for i,(x,y,l,a,rr) in enumerate(((41,6,15,-.2,2.4),(45,5,10,.4,2),(68,6,20,.12,2.9),(73,5,12,.6,2.1),(98,8,25,-.12,3.4),(104,7,19,.28,2.8),(110,3,15,.75,2.4),(93,6,14,-.45,2.2))):s.both(lambda X,q:s.cry(X(x,y,1),X(x+l*S(a),y+l*C(a),1),rr,cr(i),5+i%2))
    z=3
    for i,(x,y,l,a,rr) in enumerate(((0,18,22,0,3.6),(8,18,22,.24,3.4),(15,14,24,.52,3.6),(22,9,20,.86,3.),(4,20,16,-.14,2.6))):
        for q in((-1,1) if x else(1,)):s.cry((q*x,y,z-3),(q*(x+l*S(a)),y+l*C(a),z-3),rr,cr(i+1),6)
    s.ell((0,2,z-2),(31,19,12),st).ell((0,11,z+3),(26,7,8),st,4).ell((0,1,z+9),(5,10,6),st,3.5).ell((0,-13,z+4),(16,8,8),st,4)
    g=[.0,.1,.35,.7,1.,.8,.4,.1][int(round(t/(2*np.pi/8)))%8] # one slow look out of the sleep
    def f(X,q):
        s.ell(X(14,8.4,z+9),(10,3.2,5),st,2.4,rot=q*.12);s.ell(X(14,1.6,z+13),(8.6,2.6+g*1.4,8),pit,.8,1,rot=q*.16);s.ell(X(14,1.4,z+8),(6.6,1.4+g*1.3,2.4),eye('ghost',.45+g*.45),0,rot=q*.16);s.ell(X(14,-4.6,z+8),(9,3.4,5),st,2.2,rot=q*.05)
        s.ell(X(7,14.4,z+10),(1.9,1.+g*.7,1.4),eye('ghost',.3+g*.5));s.ell(X(21,11.4,z+8),(1.7,.9+g*.6,1.4),eye('ghost',.3+g*.5))
        s.tube([X(7,-15,z+9),X(12,-22,z+11),X(11,-30,z+12),X(5,-36,z+12)],[4.6,4,2.5,.35],mat('oldbone',.35,.3,crack=1.),1.);s.tube([X(26,-2,z),X(36,-9,z),X(38,-20,z+1)],[5,3.6,.6],st,1.4)
        s.tube([X(24,-10,z+4),X(26,-19,z+4),X(24,-26+S(t),z+4)],[2.6,1.8,.35],mo,1.2)
    s.both(f);s.ell((0,17,z+1),(22,4.2,9),mo,2.5);s.tube([(-13,-12.4,z+12),(0,-14,z+13),(13,-12.4,z+12)],[.9,1.1,.9],pit,.4,op=1)
def voidmother(s,t,E):
    v=mat('void',.5,.35,spec=.8,bias=.08);d=mat('void',.25,.5,ring=.4,rfreq=2.,spec=.7,bias=.1);m=mat('purple',.1,.5,spec=.1,bias=-.17);bn=mat('bone',.1,.4,bias=-.03);cr=lambda i:mat('vio',0,spec=.8,glow=1,bias=.12+.2*S(t+i))
    wing(s,E-14,0,1.18,m,d,t,3.);rail(s,E,d,1.5);z=4
    for i in range(7):x=38+i*10;s.both(lambda X,q:(s.tube([X(x,5,0),X(x+1,9,-1),X(x+4,13-i*.3,-2)],[1.6,1.1,.25],d,.5,n=4),s.tube([X(x+3,-4.4,0),X(x+3+S(t+i),-9,0),X(x+2+1.8*S(t+i),-15+i%2*4,0)],[1.7,1.2,.25],d,.6,n=5)))
    for i,(kx,ky,fx,fy) in enumerate(((22,33,39,40),(36,27,58,31),(46,16,74,17),(30,-22,45,-38),(44,-14,64,-29))):s.both(lambda X,q:(s.tube([X(12,ky*.22,-6),X(kx*.62,ky*.86,-5),X(kx,ky+S(t+i+q),-4)],[4,3.6,2.8],d,.8,n=6),s.tube([X(kx,ky+S(t+i+q),-4),X((kx+fx)/2+1,(ky+fy)/2+2,-2),X(fx,fy+1.6*S(t+i+q),0)],[2.9,2.,.3],d,.8,n=6)))
    for i in range(8):a=i*np.pi/4+t/8;s.cry((C(a)*27,3+S(a)*25-3.6,8*S(a*1+1)-2),(C(a)*27,3+S(a)*25+3.6,8*S(a+1)-2),2.1,cr(i),4)
    s.ell((0,7,z-2),(17,15,11),v).ell((0,-4,z+2),(11,10,9),v,4).ell((0,18,z-2),(10,9,8),v,4)
    s.ell((0,7,z+12),(6.6,11.4,10),pit,1.5,1);s.ell((0,7,z+4),(5.4,9.6,5.4),mat('vio',0,kind=1,glow=1,bias=.45+.12*S(t)));s.ell((0,7,z+7.4),(3.4,6.8,3),eye('vio',.95));s.ell((0,7,z+10),(1.1,5.6,1.6),pit)
    def f(X,q):
        s.tube([X(1,20,z+8),X(7,16,z+9),X(8.6,7,z+9.6),X(6.6,-2,z+9),X(1,-6,z+9)],[2,2.9,3,2.7,1.8],v,1.2);[s.tube([X(8.4-abs(j-1)*.9,13-j*6,z+10),X(4.6,12-j*5,z+12.4)],[1.3,.25],bn,.3) for j in range(3)]
        s.tube([X(9,20,z-2),X(17,29,z-3),X(16,38,z-4)],[3.8,2.9,.4],d,.8);s.tube([X(4,24,z-2),X(6,33,z-3),X(3,40,z-4)],[3.2,2.2,.4],d,.8);s.ell(X(5,-10,z+6),(4.8,7,5),v,1.2);ch=1.4*S(t+1);s.tube([X(5.4,-15,z+7),X(9.6+ch,-21,z+9),X(9+ch,-29,z+10),X(3+ch,-35,z+10)],[4,3.5,2.2,.3],bn,.8)
        for i,(x,y,r) in enumerate(((13,11,2.3),(14,4,1.8),(10.4,17.6,1.7),(12,-2,1.3))):s.ell(X(x,y,z+7.6-x*.12),(r,r,r),eye('vio',.7+.2*S(t+i)))
    s.both(f)
RP.update(rust=H('1a0c0a 38180f 5e2c18 8a4826 b06c3c cf9660 e6c08e f8e4c0'),wine=H('14060e 2a0c18 481624 6c2634 924048 b46462 d49a8c f0d0c0'),pink=H('200c18 401a2c 6a3044 965060 bc7680 d8a0a0 ecc8c0 fcece4'),frost=H('0c1626 1a2e48 305070 4e7c9c 78a8c2 a6cede d0e8f0 fafeff'),night=H('0a0a18 16162e 262a4c 3c446e 586490 8290b0 b0bcd0 e4ecf4'));RP['mud']=H('0e120e 1e261c 34402a 4e5e38 6c7c4a 8fa060 b8c088 e2e6b8');RP['ash']=H('100e14 201e28 343240 4c4a58 6a6874 8c8a90 b0aea8 d8d4c6')
def mirequeen(s,t,E):
    m=mat('mud',.6,.4,spec=.5);mo=mat('moss',.8,.5,spec=0);b=mat('bone',.1,.4);v=eye('venom',.5+.2*S(t));fl=mat('gore',.2,.4,spec=.8,bias=-.08);o=1.8*(.5+.5*S(t));rail(s,E,mo,1.5,wob=.6)
    for i,(x,l) in enumerate(((30,10),(39,15),(48,7),(57,13),(67,9))):s.both(lambda X,q:drip(s,q*x,-4,l,mat('moss',.2,spec=.9),t+q))
    for i in range(5):x=33+i*9;s.both(lambda X,q:(s.tube([X(x,4,0),X(x+1+S(t+i)*.6,10,0),X(x+S(t+i)*1.4,15-(i%2)*4,0)],[.9,.8,.6],mo,.4),s.ell(X(x+S(t+i)*1.4,16-(i%2)*4,0),(1.3,2.8,1.3),mat('wood',.2),.3)))
    def pad(X,q):s.ell(X(E+4,-2,1),(9,7,6),m,1.);[s.tube([X(E+3+i*3,-5,4),X(E+1+i*5,-12-S(t+i)*.6,6),X(E+0+i*5.6,-14,7)],[2.4,1.7,2.4],m,.8) for i in range(3)]
    s.both(pad);z=4
    s.ell((0,1,z-2),(29,14,11),m).ell((0,8,z-3),(22,10,10),mo,4).ell((0,-9-o*.5,z),(25,8,10),mat('mud',.3,.4,bias=.10),4).ell((0,-3,z+13),(24,3.6+o,14),fl,1.4,1)
    s.both(lambda X,q:(s.ell(X(15,14,z+1),(9,8.4,8),m,2.),s.ell(X(15.6,14,z+7.4),(5.6,5.2,4),eye('gold',.55)),s.ell(X(15.8,14,z+11),(4.4,1.3,1.6),pit),s.ell(X(15,18.4,z+3),(9.4,4.2,7.4),m,1.),s.ell(X(24,3,z+4),(2.4,2.,2),v),s.ell(X(8,18,z+3),(2,1.8,1.8),v),s.ell(X(27,-2,z+2),(1.7,1.6,1.6),v)))
    for x in(-20,-15,-10,-5,0,5,10,15,20):s.tube([(x,-.4+o*.9,z+10.6-abs(x)*.16),(x,-3.4+o*.9,z+11-abs(x)*.16)],[1.3,.25],b,.2)
    s.tube([(-4,-4,z+9),(2,-7-o,z+13),(8,-13-o,z+13),(5+S(t)*2,-20-o,z+11)],[3.4,3.6,3.2,2.2],fl,1.)
    for i,h_ in enumerate((8,12,16,12,8)):s.tube([(-8+i*4,16,z+4),(-8.6+i*4.3,19+h_*.5,z+3),(-9+i*4.5,18+h_,z+2)],[1.9,1.4,.25],b,.6)
def gravewarden(s,t,E):
    b=mat('bone',.35,.28,crack=1.1);w=mat('wood',.6,.4,ring=.3,rfreq=1.5);l=mat('moss',1.,.5,spec=0,bias=.04);d=mat('horn',.3,.5,ring=.3,rfreq=1.7);rail(s,E,w,1.6,wob=.9)
    for i in range(7):x=26+i*7.4;s.both(lambda X,q:(s.ell(X(x,4.6,0),(3.6,2.2,2.6),l,1.),s.tube([X(x+2,-4,0),X(x+3,-10,0),X(x+1+S(t+i),-15-(i%3)*3,0)],[1.5,1.,.25],w,.5)))
    def hnd(X,q):
        s.ell(X(E+4,0,2),(7,6,6),w,1.);[s.tube([X(E+5,5-i*3.4,5),X(E-3,6-i*3.6,9),X(E-8,3.4-i*3.,8)],[2.2,1.8,.4],w,.6) for i in range(4)];s.tube([X(E+8,2,1),X(E+18,10,0),X(E+22,22,-1)],[4.6,3.8,.6],w,1.);s.ell(X(E+9,7,2),(6.4,4,5),l,1.4)
    s.both(hnd);z=5;j=1.6*(.5+.5*S(t))
    def an(X,q):
        s.tube([X(6,14,z-3),X(15,20,z-3),X(24,24,z-4),X(28,34,z-4),X(25,41,z-4)],[3.4,3.1,2.7,2.1,.3],d,.8);s.tube([X(17,21,z-3),X(18,30,z-3),X(15,37,z-3)],[2.2,1.6,.3],d,.7);s.tube([X(24,24,z-4),X(35,25,z-4),X(42,33,z-4)],[2.2,1.8,.3],d,.7);s.tube([X(34,25,z-4),X(42,22,z-4)],[1.5,.3],d,.5);s.ell(X(30,24+.4*S(t),z-2),(3.4,2.2,2.4),l,.8)
    s.both(an);s.ell((0,9,z),(12,9.4,9),b).ell((0,1,z+4),(8.4,10,7),b,4).ell((0,-10,z+8),(5.4,9,5),b,4).ell((0,-17-j,z+3),(4.4,4,4),b,.6)
    def f(X,q):
        s.ell(X(7.4,9.4,z+5),(5.2,3,5),b,2.4,rot=q*.4);s.ell(X(6.4,5.2,z+10),(3.7,3.3,7),pit,.6,1,rot=q*.35);s.ell(X(6.2,5,z+7.8),(2,1.9,1.5),eye('gore',.6+.2*S(t)));s.ell(X(2,-13.4,z+13),(1.4,3.,5),pit,.5,1,rot=q*.2);s.tube([X(8,14,z+2),X(16,12,z+1),X(23,14,z)],[3,2.2,.4],b,.8)
        [s.tube([X(1.2+i*1.5,-18+i*1.2,z+9.4-i),X(1.4+i*1.6,-21.6+i*1.2,z+9.4-i)],[1.,.3],mat('bone',.04,bias=.1),.2) for i in range(3)]
    s.both(f);s.ell((0,17,z-1),(15,5,8),l,2.4);[s.tube([(x,14,z+6),(x*1.15+S(t+i)*.6,7-abs(x)*.2,z+8),(x*1.25+S(t+i),1,z+7)],[2.2,1.6,.3],l,1.4,n=6) for i,x in enumerate((-13,-9,9,13))]
def chitinknight(s,t,E):
    c=mat('crimson',.12,.4,spec=.8);g=mat('gold',.1,.5,spec=.9);b=mat('bone',.12,.4,ring=.4,rfreq=1.8);ir=mat('iron',.08,.5,spec=1.,bias=.12);k=mat('black',.15,.5,spec=.7);rail(s,E,g,1.3,wob=.1)
    for i in range(6):x=29+i*7.6;s.both(lambda X,q:(s.ell(X(x,4.6,0),(4.2,2.6,2.8),c,.2),s.ell(X(x,-4.6,0),(4.2,2.6,2.8),c,.2),s.ell(X(x,0+4.8,2.6),(.9,.9,.8),g)))
    a=1.2*S(t)
    def ax(X,q):
        s.tube([X(E-14,-24,-3),X(E+3,0,-2),X(E+15,20+a,-2)],[1.4,1.5,1.5],k,.4,n=8);s.tube([X(E+6,24+a,-1),X(E+2,14+a,-1),X(E+7,6+a,-1)],[1.,5.2,1.],ir,1.,flat=2.);s.tube([X(E+20,22+a,-1),X(E+27,12+a,-1),X(E+20,2+a,-1)],[1.,5.4,1.],ir,1.,flat=2.);s.ell(X(E+12,14+a,1),(3.6,3.6,3.4),g,.6);s.ell(X(E+12,14+a,4),(1.7,1.7,1.4),eye('gore',.5+.2*S(t)));s.tube([X(E+15,20+a,-1),X(E+18,29+a,-1)],[2.,.3],ir,.5);s.ell(X(E-15,-25,-3),(2.6,2.6,2.4),g)
    s.both(ax);z=5
    s.box((0,5,z-1),(12.4,15,9.6),c,0,6);s.box((0,-9,z),(9,8,8.6),c,0,4,k=2.)
    s.box((0,4.6,z+10),(10.4,2.5,5),pit,0,1.4,k=.4,op=1);s.box((0,-6,z+11),(1.4,8,5),pit,0,.6,k=.3,op=1)
    def f(X,q):
        s.tube([X(.6,8.6,z+9.4),X(6,9.6,z+8.8),X(12,8.2,z+5)],[1.7,1.8,1.4],g,.5);s.tube([X(2.4,1.2,z+9.4),X(7.6,1.,z+8.6),X(12.4,2.6,z+5)],[1.4,1.5,1.2],g,.5);s.tube([X(2.4,1.2,z+9.4),X(2.6,-7,z+9),X(2,-15.6,z+7.6)],[1.3,1.3,1.],g,.5);s.ell(X(5.6,4.7,z+6.8),(2.9,1.5,1.4),eye('gore',.75+.15*S(t)));[s.ell(X(6.4+i*.2,-3.6-i*2.8,z+9),(1.9,.65,2),pit,.2,1) for i in range(4)]
        s.tube([X(11,13,z-1),X(20,14,z-1),X(29,20,z-2),X(30,31,z-2),X(24,39,z-2)],[4.8,4.6,3.8,2.6,.3],b,.8);s.ell(X(12.4,13,z),(3.4,4.6,4.6),g,.5)
        for i in range(3):s.box(X(20+i*1.6,-5-i*5.2,z-3-i),(9.4-i*.6,3.6,6.4),c,-q*(.20+i*.10),1.6);s.tube([X(12+i*1.6,-6.4-i*5.4,z+3.4-i),X(20+i*1.6,-8.-i*5.2,z+4-i),X(29+i*1.1,-5.6-i*4.6,z+2.6-i)],[.8,.95,.8],g,.2)
        s.tube([X(24,-1,z-2),X(28,6,z-2),X(32,8,z-3)],[2.4,1.6,.3],b,.5)
    s.both(f);s.tube([(0,20.4,z+4),(0,14,z+9.2),(0,9,z+10)],[1.6,2.2,1.6],g,.5);[s.tube([(q_*1.6,19,z-2),(q_*3+S(t+q_)*2,27-abs(q_)*1.4,z-4),(q_*5.4+3*S(t+q_*.8),36-abs(q_)*3.4,z-6)],[2.4,2.6,.4],mat('gore',.45,.6,bias=.03),1.) for q_ in(-2,-1,0,1,2)]
def puppeteer(s,t,E):
    k=mat('black',.3,.5,spec=.3,bias=.03);b=mat('bone',.12,.4,bias=.05);r=mat('gore',.15,.5);g=mat('gold',.15,.5,spec=.8);w=mat('wood',.4,.5,ring=.2,rfreq=1.6);si=mat('silk',0,bias=.1);rail(s,E,w,1.5,wob=.15)
    s.both(lambda X,q:(s.box(X(E+3,0,1),(2.6,10,2.6),w,0,.8),s.ell(X(E+3,10.6,1),(3,3,3),g,.3),s.ell(X(E+3,-10.6,1),(3,3,3),g,.3)))
    def pup(X,q,x,l,ph):
        sw=3*S(t+ph);y=-5-l;s.tube([X(x-3,-4,0),X(x-2.6+sw,y+3,0)],[.4,.4],si,.1);s.tube([X(x+3,-4,0),X(x+2.6+sw,y+3,0)],[.4,.4],si,.1);s.ell(X(x+sw,y,0),(2.8,3,2.6),b);s.ell(X(x+sw-1,y+.4,2.4),(.8,.9,.8),pit);s.ell(X(x+sw+1,y+.4,2.4),(.8,.9,.8),pit);s.tube([X(x+sw,y-3,0),X(x+sw*1.1,y-9,0)],[2,1.6],w,.4);[s.tube([X(x+sw,y-4,0),X(x+sw+a*4,y-7+S(t+ph+a)*2,0)],[.8,.6],w,.3) for a in(-1,1)];[s.tube([X(x+sw*1.1,y-9,0),X(x+sw*1.3+a*1.8,y-15,0)],[.9,.6],w,.3) for a in(-1,1)]
    for x,l,ph in((38,6,0),(55,11,1.7)):s.both(lambda X,q:pup(X,q,x,l,ph+q))
    z=5
    for i,(ax_,ay,bx_,by) in enumerate(((22,16,42,13),(24,4,31,9),(20,-12,32,-8))):
        def arm(X,q):
            d=1.8*S(t+i*1.3+q);s.tube([X(9,4-i*4,z-4),X(ax_,ay+d*.5,z-2),X(bx_,by+d,z+1)],[3.4,2.8,1.8],k,.8,n=8);s.ell(X(bx_+1,by+d,z+2),(2.6,2.4,2.2),b,.4);[s.tube([X(bx_+1,by+d,z+3),X(bx_+3+j*1.6,by+d-3-(j%2),z+4),X(bx_+2+j*1.9,by+d-6.4-(j%2),z+4)],[1.,.8,.3],b,.3) for j in range(3)];[s.tube([X(bx_+2+j*3,by+d-6,z+3),X(bx_+4+j*3,-3,1)],[.35,.35],si,.05) for j in range(2) if by>0]
        s.both(arm)
    s.ell((0,-13,z-2),(15,7,8),g).ell((0,-10,z-1),(12,5,7),r,.6).ell((0,4,z-1),(11.6,15,9),k)
    s.ell((0,3,z+3),(9.6,12.6,8),b);h_=.6*S(t*2)
    def f(X,q):
        s.ell(X(4.3,5.6,z+10.4),(2.6,3.1,4.6),pit,.5,1,rot=q*.2);s.ell(X(4.3,5.4,z+8.6),(1.3,1.4,1.1),eye('gold',.6+.2*S(t)));s.tube([X(4.2,1.6,z+10.6),X(4.8,-3.4,z+9.6)],[.75,.3],r,.1);s.ell(X(6.8,-.6,z+8.6),(1.5,1.4,1.2),r,.2);s.tube([X(2,10.6,z+10),X(5,12,z+8.6),X(7.4,10,z+7)],[.6,.8,.4],k,.2)
    s.both(f);s.tube([(-6.4,-2.6,z+8.4),(-3,-6.4-h_,z+10.4),(0,-7.2-h_,z+10.8),(3,-6.4-h_,z+10.4),(6.4,-2.6,z+8.4)],[1.1,1.5,1.6,1.5,1.1],pit,.3,op=1);s.tube([(-6,-2.4,z+7.6),(0,-7-h_,z+9.8),(6,-2.4,z+7.6)],[.8,1.,.8],r,.2);s.ell((0,1,z+11.4),(1.2,1.8,1.4),b,.6);s.tube([(1,14,z+8),(-.6,10,z+10.6),(1,7,z+11)],[.5,.55,.25],pit,.1,op=1)
    s.ell((0,15.4,z),(18,2.6,11),k);s.tube([(-1,16,z-1),(-1.4,23,z-1),(-3+S(t)*.6,30,z-2)],[9.4,8.8,9.8],k,.4,n=6);s.ell((-1,18.6,z-.4),(10.2,2.4,9.4),r,.2);s.ell((5,18.8,z+8),(2.4,2.4,1.6),g)
def cinderbull(s,t,E):
    a=mat('ash',.8,.26,crack=1.4);h=mat('horn',.25,.5,ring=.7,rfreq=1.7,bias=-.03);L_=eye('fire',.55+.2*S(t));g=mat('gold',.05,spec=1.);rail(s,E,a,1.7,wob=.7)
    for i in range(8):x=25+i*6.4;s.both(lambda X,q:(s.ell(X(x,4.4,0),(3.4,2.4+(i*5%3)*.5,3),a,.8),s.ell(X(x+2,-4.4,0),(3,2.2,3),a,.8),(i%2==0) and s.ell(X(x+1.4,4.6,2.6),(1.5,.8,.8),L_)))
    [flame(s,q*x,5,l,'fire',t+i*1.3+q,.8,-1) for i,(x,l) in enumerate(((36,9),(50,13),(64,10))) for q in(-1,1)]
    def hf(X,q):s.tube([X(E+1,10,0),X(E+3,0,1),X(E+4,-8,2)],[6,5,4.6],a,1.);s.tube([X(E+1,-10,3),X(E+1,-14,4)],[3.6,4],mat('black',.1,spec=.8,bias=.05),.4);s.tube([X(E+8,-10,3),X(E+8.4,-14,4)],[3.4,3.8],mat('black',.1,spec=.8,bias=.05),.4);flame(s,q*(E+4),13,15,'fire',t+q,1.,0)
    s.both(hf);z=4;sn=1.*S(t)
    s.ell((0,8,z-2),(15.4,13,11),a).ell((0,-3,z+4),(11,10,9),a,4).ell((0,-13,z+8),(8.6,7,7),a,4).ell((0,17,z-3),(11,7,8),a,4)
    def f(X,q):
        s.tube([X(12,13,z-2),X(25,13,z-1),X(37,18,z),X(42,29,z+1),X(36,39,z+1)],[6.6,6.2,5.,3.4,.4],h,.8,n=18);s.ell(X(38,36,z+1),(1,1,1),L_);s.ell(X(8,8.6,z+6),(6.4,3,5),a,2.,rot=q*.36);s.ell(X(7.6,4,z+10.4),(3.2,2.4,6),pit,.5,1,rot=q*.3);s.ell(X(7.4,3.9,z+7.6),(2.,1.6,1.4),eye('fire',.75));s.ell(X(3.6,-12,z+15),(1.9,1.6,4),pit,.4,1);s.ell(X(3.6,-12,z+12.6),(1.2,1.,1),L_);s.tube([X(15,8,z-3),X(23,5,z-3),X(27,-1,z-2)],[3.2,2.8,.5],a,.8)
        [s.tube([X(3+k*3,16-k*3,z+6-k),X(4+k*2.4,10-k*3,z+8-k)],[.5,.7],L_,.1) for k in range(2)]
        for k in(0,1):u=(t/(2*np.pi)+k*.5)%1;s.ell(X(6+u*9,-13+u*3+sn,z+13-u*5),(1.4+u*2.4,1.2+u*1.6,1.5),mat('ash',.3,.6,spec=0,bias=.16-u*.1),.6)
    s.both(f);s.tube([(-3.4,-16,z+13.6),(-3,-21,z+14.6),(0,-23,z+15),(3,-21,z+14.6),(3.4,-16,z+13.6)],[1.1]*5,g,.4);[flame(s,x,22,l,'fire',t+x,1.05,-1) for x,l in((-7,10),(0,15),(7,10))]

def butcher(s,t,E): # meat, chains and a cleaver on either side
    fl=mat('flesh',.4,.4,spec=.4);ir=mat('iron',.12,.5,spec=1.,bias=.05);br=mat('brown' if 'brown' in RP else 'wood',.4,.5);w=mat('wood',.4,.5,ring=.3,rfreq=1.6);bl=mat('blood',.1,spec=.9);rail(s,E,ir,1.2,wob=.1)
    for i in range(7):x=27+i*7;s.both(lambda X,q:s.tube([X(x+3.2*C(u),4.4+1.7*S(u),(i%2)*1.4) for u in np.linspace(0,6.28,8)],[.8]*8,ir,.2,n=10))
    for i,(x,l) in enumerate(((34,8),(50,13),(63,9))):
        d=1.6*S(t+i*1.9);s.both(lambda X,q:(s.tube([X(x,-4,0),X(x+d*.5,-4-l,0)],[.6,.6],ir,.2),s.tube([X(x+d*.5,-4-l,1),X(x+d,-9-l,1),X(x+d+3.4,-10-l,1),X(x+d+4,-6.6-l,1)],[.9,1.1,1.,.25],ir,.2),(i==1) and s.ell(X(x+d+1,-13-l,0),(3.6,5.4,3),fl,1.)))
    a=1.4*S(t)
    def cl(X,q):s.tube([X(E+2,-20,-2),X(E+4,-2+a,-1)],[1.9,2.1],w,.5);s.box(X(E+9,11+a,0),(8.4,11,2.2),ir,-q*.12,1.);s.box(X(E+16.6,11+a,0),(1.4,11,1.6),mat('iron',.05,spec=1.2,bias=.3),-q*.12,.6);drip(s,q*(E+12),1+a,8,bl,t+q,2.);s.ell(X(E+7,17+a,2.4),(1.5,1.5,.8),pit)
    s.both(cl);z=5;s.ell((0,-7,z-3),(25,12,9),fl).ell((0,3,z),(13.6,14,10),mat('oldbone',.5,.5),3.)
    s.both(lambda X,q:(s.ell(X(21,-6,z-2),(9,9,8),fl,2.),s.tube([X(27,-10,z-2),X(31,-14,z-2)],[5.,4.],fl,.8)))
    s.ell((0,14,z-1),(14.4,5.4,10.6),br,1.6);h=.8*S(t*2)
    s.both(lambda X,q:(s.ell(X(5.6,5.4,z+9),(3.4,2.8,4.6),pit,.6,1,rot=q*.2),s.ell(X(5.6,5.2,z+7.2),(1.7,1.5,1.2),eye('gore',.6+.25*S(t))),s.tube([X(9,12,z+7),X(10,3,z+8.4),X(7,-6,z+8)],[.6,.7,.5],br,.2)))
    s.tube([(-6.6,-4,z+8.6),(-3,-6-h,z+10),(3,-6-h,z+10),(6.6,-4,z+8.6)],[1.2,1.7,1.7,1.2],pit,.4,op=1);[s.tube([(x,-3.2-abs(x)*.05,z+10.6),(x+.4,-7.6,z+10.8)],[.55,.5],mat('silk',0,bias=.1),.05) for x in(-5,-2.5,0,2.5,5)]
    [s.tube([(x,13-k*3,z+9.6),(x+1.6,12-k*3,z+9.9)],[.5,.5],mat('silk',0,bias=.05),.05) for k,x in enumerate((-1,-.6,-.8))];drip(s,2,-9,9,bl,t,z+8)
def bride(s,t,E): # lace, a crown of bones and two spare arms
    si=mat('silk',.2,.6,bias=.0);v=mat('silk',.05,.6,spec=.3,bias=.12);b=mat('oldbone',.25,.4);g=mat('gold',.15,.5,spec=.8);k=mat('black',.2,.5,spec=.6);r=mat('gore',.2,.5,spec=.7);rail(s,E,si,1.1,wob=.15)
    for i in range(8):x=25+i*6.6;y=-5.6-1.8*(i%2);s.both(lambda X,q:(s.tube([X(x-3.3,-4,0),X(x,y-3+.5*S(t+i),0),X(x+3.3,-4,0)],[.6,.8,.6],v,.2,n=8),s.ell(X(x,y-3.4+.5*S(t+i),0),(1.1,1.3,1),g if i%2 else r,.1)))
    def rose(X,q):
        for j in range(5):u=j*1.257+t*.05;s.ell(X(E+4+3.6*C(u),2+3.6*S(u),0),(3.4,3.,2.4),mat('silk',.2,.6,bias=.02+.05*(j%2)),1.)
        s.ell(X(E+4,2,3),(2.2,2.2,1.6),r,.5);[s.tube([X(E+4,-2,-1),X(E+6+j*4+S(t+j),-12-j*2,-1),X(E+3+j*5+S(t+j)*1.6,-22+j*2,-1)],[1.5,1.7,.4],v,.6) for j in range(2)]
    s.both(rose);z=5
    for i,(ax_,ay,bx_,by) in enumerate(((22,20,38,10),(20,2,33,-10))):
        def leg(X,q):d=1.6*S(t+i*1.4+q);s.tube([X(8,6-i*5,z-4),X(ax_,ay+d*.5,z-3),X(bx_,by+d,z)],[2.6,2.2,.4],k,.6,n=8);s.ell(X(ax_,ay+d*.5,z-3),(2.6,2.4,2.4),g,.4)
        s.both(leg)
    s.both(lambda X,q:[s.tube([X(4+j*3.4,17,z-2),X(11+j*3.4,2,z-3),X(12+j*4+S(t+j)*.8,-20+j*2,z-3)],[2.4,2.8,.7],v,.8,n=8) for j in range(3)])
    s.ell((0,3,z+1),(9.4,12.6,9),b).ell((0,-8,z+3),(5.4,5.6,6),b,3)
    s.both(lambda X,q:(s.ell(X(4.1,4.4,z+9),(3.,3.4,4.6),pit,.6,1),s.ell(X(4.1,4,z+7.4),(1.3,1.5,1.1),eye('gore',.65+.25*S(t))),s.tube([X(4.4,1,z+9.6),X(4.9,-4,z+8.8),X(4.4,-8-S(t),z+8)],[.7,.6,.3],r,.1)))
    s.ell((0,-5.4,z+9.6),(1.5,2.4+.5*S(t),3),pit,.4,1);s.ell((0,14.6,z-1),(11,4,9.6),v,1.6);s.tube([(-10,15,z+3),(0,14,z+8.6),(10,15,z+3)],[1.6,1.9,1.6],g,.3);[s.tube([(x,15,z+6-abs(x)*.4),(x*1.12,22+(8-abs(x)*.7),z+5-abs(x)*.4)],[1.5,.25],b,.3) for x in(-9,-6,-3,0,3,6,9)];s.ell((0,14.4,z+10.4),(1.5,1.7,1.2),eye('gore',.5))
def headsman(s,t,E): # an empty collar with a cold fire in it
    p=mat('iron',.15,.5,spec=.9,bias=-.04);e=mat('iron',.05,.5,spec=1.2,bias=.2);k=mat('black',.2,.5,spec=.5);r=mat('crimson',.3,.5);w=mat('wood',.4,.5,ring=.3,rfreq=1.6);b=mat('bone',.2,.35,crack=.6);rail(s,E,p,1.35,wob=.1)
    for i in range(6):x=28+i*8;s.both(lambda X,q:(s.box(X(x,4.4,0),(2.8,2.,2.2),p,0,.6),s.tube([X(x,6,0),X(x+.6,10,0)],[1.2,.2],e,.2)))
    def ax(X,q):
        s.tube([X(E-10,-25,-3),X(E+4,4,-2),X(E+13,24,-2)],[1.4,1.6,1.6],w,.5,n=8);s.tube([X(E+2,24,-1),X(E-4,15,-1),X(E+1,5,-1)],[1.,4.6,1.],p,.8,flat=2.);s.tube([X(E+18,26,-1),X(E+28,15,-1),X(E+20,1,-1)],[1.,6.4,1.],p,.8,flat=2.);s.tube([X(E+22,26,0),X(E+33.4,14,0),X(E+23,0,0)],[.2,1.1,.2],e,.1);s.ell(X(E+10,16,1),(3.2,3.2,3),k,.4)
    s.both(ax);z=5
    def sk(X,q):d=1.4*S(t+q);s.tube([X(40,-4,0),X(40+d*.4,-10,0)],[.5,.5],k,.1);s.ell(X(40+d,-15,0),(5,4.8,4.4),b).ell(X(40+d,-19,1),(3,2.4,3),b,1.);[s.ell(X(40+d+j*2,-15,4),(1.2,1.3,1.2),eye('ghost',.5+.2*S(t))) for j in(-1,1)]
    s.both(sk);s.ell((0,-9,z-2),(21,11,9),k).ell((0,-5,z),(17,9,9),p,2.)
    s.both(lambda X,q:(s.ell(X(20,-3,z),(10,7.4,8),p,.8),s.tube([X(12,-7,z+5),X(20,-9.6,z+7),X(29,-7,z+4)],[1.,1.2,1.],e,.2),[s.tube([X(17+j*5,3-j*1.6,z),X(19+j*6,12-j*2,z-1)],[1.7,.25],b,.3) for j in range(3)]))
    s.tube([(-9,1,z+3),(-6,4,z+8),(0,5,z+10),(6,4,z+8),(9,1,z+3)],[2.2]*5,e,.4);s.ell((0,4,z+4),(7,2.6,5),pit,.3,op=1);s.tube([(-6,-6,z+7),(0,-9,z+9),(6,-6,z+7)],[1.2,1.4,1.2],r,.3)
    [flame(s,x,4,l,'ghost',t+x*.7,w_,z-1) for x,l,w_ in((-4,13,1.1),(4,14,1.1),(0,24,1.7))]
def ashlich(s,t,E): # a hood, a crown of fire, stones that go round
    c=mat('crimson',.35,.5,spec=.3,bias=-.03);d=mat('ash',.7,.3,crack=1.3);b=mat('bone',.25,.35,crack=.7);g=mat('gold',.12,.5,spec=.9);L_=eye('fire',.6+.2*S(t));h=mat('horn',.2,.5,ring=.5,rfreq=1.8);rail(s,E,g,1.2,wob=.1)
    for i in range(6):x=27+i*8;s.both(lambda X,q:(s.ell(X(x,-4.4,0),(3.2,2.4,2.6),d,.8),s.ell(X(x,-4.4,2.6),(1.,.9,.8),L_)))
    for i in range(3):
        u=t+i*2.094;s.both(lambda X,q:(s.ell(X(52+15*C(u),12+4*S(u),4*S(u)),(4.,3.6,3.6),d,.8),s.ell(X(52+15*C(u),12+4*S(u),3.4+4*S(u)),(1.4,1.2,1.),L_)))
    def st(X,q):s.tube([X(E+4,-25,-1),X(E+4,14,-1)],[1.4,1.6],mat('black',.2,.5,spec=.6),.3);[s.tube([X(E+4,13,-1),X(E+4+j*7,19,0),X(E+4+j*5,28,0)],[1.8,1.5,.3],h,.4) for j in(-1,1)];s.ell(X(E+4,21,1),(4.2,4.4,4),L_);flame(s,q*(E+4),22,13,'fire',t+q,.9,1);s.ell(X(E+4,-25,-1),(2.4,2.4,2.4),g)
    s.both(st);z=5;s.ell((0,-11,z-4),(20,9,8),c).ell((0,4,z-3),(15,17,9),c,4)
    s.both(lambda X,q:(s.ell(X(17,-7,z-2),(9,6,7),c,1.4),s.tube([X(9,-11,z+4),X(18,-12.4,z+5),X(26,-9,z+2)],[.9,1.1,.9],g,.2),s.tube([X(10,14,z-2),X(21,18,z-3),X(26,28,z-3),X(20,36,z-3)],[3.8,3.4,2.4,.3],h,.8)))
    s.ell((0,1,z+3),(9.6,11.6,8.4),b).ell((0,-10-.8*S(t),z+4),(5.6,4,5.6),b,1.4)
    s.both(lambda X,q:(s.ell(X(4.2,2.6,z+10),(3.,2.8,4.4),pit,.5,1,rot=q*.25),s.ell(X(4.2,2.4,z+8.4),(1.7,1.6,1.3),L_),s.tube([X(9.6,-9,z+4),X(12.4,4,z+4),X(8,15,z+4)],[1.8,2.2,1.8],c,.6)));s.ell((0,-2.6,z+11),(1.3,2.2,2.6),pit,.3,1)
    [s.tube([(x,-6.6,z+10.4-abs(x)*.3),(x,-9.4,z+10-abs(x)*.3)],[.9,.4],mat('bone',.04,bias=.1),.1) for x in(-4.2,-2.1,0,2.1,4.2)];s.tube([(-10,12,z+3),(0,10.6,z+10),(10,12,z+3)],[1.9,2.2,1.9],g,.3);[flame(s,x,12,l,'fire',t+x,.95,z+5-abs(x)*.4) for x,l in((-8,9),(-4,13),(0,19),(4,13),(8,9))]
def cog(s,X,x,y,z,r,m,a,n=10,hub=None):
    P=[X(x+r*C(a+i*2*np.pi/16),y+r*S(a+i*2*np.pi/16),z) for i in range(17)];s.tube(P,[r*.2]*17,m,.3,n=34);[s.tube([X(x+r*.95*C(a+i*2*np.pi/n),y+r*.95*S(a+i*2*np.pi/n),z),X(x+r*1.32*C(a+i*2*np.pi/n),y+r*1.32*S(a+i*2*np.pi/n),z)],[r*.16,r*.13],m,.1) for i in range(n)]
    [s.tube([X(x,y,z),X(x+r*C(a+i*1.571),y+r*S(a+i*1.571),z)],[r*.13,r*.1],m,.2) for i in range(4)];s.ell(X(x,y,z+1),(r*.3,)*3,hub or m,.3)
def clockmaker(s,t,E): # a dial with a face behind it, cogs that turn
    g=mat('gold',.15,.5,spec=1.);r=mat('rust',.3,.5,spec=.7);w=mat('silk',.1,.5,bias=.05);k=mat('black',.2,.5,spec=.6);rail(s,E,g,1.2,wob=.05);z=4
    for i in range(6):x=27+i*8;s.both(lambda X,q:(s.ell(X(x,5.4,0),(1.7,1.7,1.7),g),s.tube([X(x,-4,0),X(x,-8-(i%2)*3,0)],[.7,.5],k,.1),s.ell(X(x+1.2*S(t+i),-9.4-(i%2)*3,1),(1.7,1.7,1.4),g)))
    s.both(lambda X,q:(cog(s,X,E+2,3,0,11,g,t/8*6.283/10*q*8/8,12,k),cog(s,X,E-11,14,-2,6,r,-t/6.283*.7854*q,8),cog(s,X,24,-13,-3,8,r,t/6.283*.628*q)))
    s.ell((0,1,z-2),(21,21,8),k);s.tube([(19*C(i*.262),1+19*S(i*.262),z+3) for i in range(25)],[2.6]*25,g,.3,n=60);s.ell((0,1,z),(16.6,16.6,6.6),w)
    [s.tube([(14*S(i*.5236),1+14*C(i*.5236),z+6),(11.6*S(i*.5236),1+11.6*C(i*.5236),z+7)],[.8,.8],k,.1) for i in range(12)]
    s.both(lambda X,q:(s.ell(X(5.8,5,z+8),(3.4,3.8,3.),pit,.4,1),s.ell(X(5.8,5,z+6.4),(1.7,1.9,1.2),eye('gore',.6+.2*S(t)))));s.tube([(-7,-5.6,z+7.6),(-3,-8.4,z+8.8),(3,-8.4,z+8.8),(7,-5.6,z+7.6)],[.8,1.5,1.5,.8],pit,.3,op=1);[s.tube([(x,-6+abs(x)*.1,z+9),(x,-9,z+9)],[.6,.5],w,.05) for x in(-4,-1.4,1.4,4)]
    a=-t;s.tube([(0,1,z+9.6),(10*S(a),1+10*C(a),z+9.6)],[1.2,.35],k,.1);s.tube([(0,1,z+9.8),(6*S(2.2),1+6*C(2.2),z+9.8)],[1.5,.7],k,.1);s.ell((0,1,z+10),(1.8,1.8,1.4),g)
    s.box((0,23,z-1),(16,1.5,6),k,0,.8);s.tube([(0,24,z-1),(0,34,z-1)],[9.5,8.6],k,.5);s.tube([(-9.4,26,z+5),(9.4,26,z+5)],[1.4,1.4],mat('wine',.2),.2)
def mothqueen(s,t,E): # great eyed wings and feathers
    w=mat('silk',.35,.8,bias=.06);k=mat('black',.2,.5,spec=.7);p=mat('pink',.35,.5);n=mat('wine',.4,.5);g=mat('gold',.2,.5);rail(s,E,g,1.05,wob=.1);z=4;f=1.6*S(t)
    for i in range(7):x=29+i*6.6;s.both(lambda X,q:s.ell(X(x,-5.6-.5*S(t+i),0),(2.4,1.8,1.6),w if i%2 else p))
    def wg(X,q):
        for L,m,zz in(([(8,6),(26,34+f),(50,36+f),(66,20+f),(52,4)],n,-6),([(8,0),(44,3),(56,-14-f),(38,-29-f),(18,-20)],p,-7)):
            c=(sum(a for a,_ in L)/5,sum(b for _,b in L)/5)
            for i in range(5):a=L[i];b=L[(i+1)%5];s.tri(X(*a,zz),X(*b,zz),X(*c,zz+3),m,.6,.2)
            for a in L[1:]:s.tube([X(*L[0],zz+2),X(*a,zz+1)],[1.1,.4],g,.3)
            for r,mm,d in((8,w,3),(5.6,k,4.6),(2.8,eye('fire',.45+.25*S(t)),6)):s.ell(X(*c,zz+d),(r,r*.86,1.8),mm)
    s.both(wg);s.ell((0,-9,z-1),(13,10,9),w,2).ell((0,4,z),(10.4,11,9),w,2)
    for a in range(9):u=-2.7+a*.28;s.tube([(12*S(u+1.57),-8-11*abs(C(u+1.57))*.4,z+3),(15*S(u+1.57),-14-9*abs(C(u+1.57)),z+4)],[2.6,.6],w,.8)
    s.both(lambda X,q:(s.ell(X(5.4,4.4,z+7),(5,6,4.6),k),s.ell(X(5.6,4.8,z+9.6),(3,3.8,2.6),eye('gore',.45+.25*S(t))),s.tube([X(4,13,z),X(11,24+f,z),X(22,31+f,z)],[1.3,1.1,.5],g,.3,n=8),[s.tube([X(6+j*2.6,17+j*2.4,z),X(5+j*2.6,23+j*2.2,z)],[.8,.25],g,.1) for j in range(6)],[s.tube([X(8+j*2.6,17+j*2.4,z),X(13+j*2.6,14+j*2.4,z)],[.8,.25],g,.1) for j in range(6)]))
    s.tube([(0,-3,z+9),(0,-9,z+9),(2.4+f*.4,-12,z+9),(0,-13,z+9)],[1.1,.9,.7,.3],k,.3)
def icegiant(s,t,E): # brows of ice, a beard of icicles
    i_=mat('frost',.35,.35,crack=1.3,spec=.9);l=mat('frost',.1,.5,spec=1.4,bias=.18);w=mat('silk',.35,.8,bias=.05);d=mat('night',.4,.5);rail(s,E,i_,1.5,wob=.4);z=4
    for i in range(8):x=25+i*6.6;s.both(lambda X,q:s.tube([X(x,-3.6,0),X(x+.3,-9-(i*5%7)*1.3,0)],[1.7,.2],l,.3))
    s.both(lambda X,q:(s.ell(X(E+3,0,-1),(9,8,7),i_,2),[s.tube([X(E+2+4*C(a),1+3*S(a),0),X(E+3+r*C(a),1+r*S(a),1)],[3.,.3],l,.4) for a,r in((.2,19),(1.1,22),(2.,17),(-.7,17),(-1.7,20))],s.ell(X(21,-9,z-6),(13,9,8),w,2),[s.tube([X(14+j*6,-4,z-6),X(17+j*8,14-j*4,z-7)],[3.2,.4],l,.4) for j in range(3)]))
    s.ell((0,4,z),(14.6,13,10),i_).ell((0,13,z-1),(12,6,9),i_,3);s.both(lambda X,q:(s.tube([X(1.6,5.6,z+10),X(7,8.4,z+10),X(14,9.6,z+5)],[2.6,3.2,2.],i_,.8),s.ell(X(6.6,3.6,z+8.4),(3.2,2.4,3.4),pit,.4,1),s.ell(X(6.6,3.6,z+7),(1.9,1.4,1.2),eye('ghost',.65+.25*S(t)))))
    s.tube([(0,6,z+9),(0,-1.6,z+12)],[2.,2.8],i_,.9);[s.tube([(x,-4,z+7-abs(x)*.2),(x*1.06,-10,z+7-abs(x)*.3),(x*.9+.8*S(t+x),-17-(11-abs(x))*1.15,z+3)],[3.2,2.8,.3],w,.9,n=8) for x in(-11,-8,-5,-2,1.6,5,8,11)];s.tube([(-5,-5,z+10),(0,-4.4,z+11),(5,-5,z+10)],[1.,1.3,1.],pit,.3,op=1)
    [s.tube([(x,15,z),(x*1.3,15+h,z-1)],[2.6,.25],l,.4) for x,h in((-12,9),(-8,15),(-3.4,19),(2,23),(6.6,16),(11.4,10))]
def hydra(s,t,E): # three heads on the bar
    m=mat('mud',.4,.35,scale=1.) if 'scale' in mat.__code__.co_varnames else mat('mud',.45,.35,ring=.4,rfreq=1.6);v=mat('moss',.4,.5);h=mat('horn',.2,.5,ring=.5,rfreq=1.8);b=mat('bone',.06,bias=.1);rail(s,E,m,1.5,wob=.3)
    for i in range(7):x=27+i*7;s.both(lambda X,q:(s.ell(X(x,5,0),(2.6,1.6,2),v),drip(s,q*(x+2),-4,4+(i*3%5),eye('venom',.3),t+i,0,.6)))
    def head(X,x,y,z,k,e,ph):
        o=(1+S(t+ph))*1.3*k;s.ell(X(x,y,z),(8*k,7*k,8*k),m).ell(X(x,y-4*k,z+5*k),(5.4*k,4.4*k,7*k),m,3*k);s.ell(X(x,y-9*k-o,z+3*k),(4.6*k,2.4*k,6*k),m,1);s.ell(X(x,y-7*k-o*.5,z+9*k),(3.6*k,1.6*k+o*.4,3),pit,.3,1)
        for q in(-1,1):s.ell(X(x+q*4.2*k,y+1.6*k,z+6.6*k),(1.9*k,1.5*k,1.4*k),eye(e,.6+.2*S(t+ph)));s.tube([X(x+q*3*k,y+5*k,z),X(x+q*6*k,y+12*k,z-3),X(x+q*4.6*k,y+18*k,z-5)],[2*k,1.5*k,.2],h,.5);s.tube([X(x+q*3.4*k,y-6*k,z+10*k),X(x+q*3.2*k,y-10*k,z+10*k)],[.8*k,.15],b,.1)
        s.tube([X(x,y+3*k,z+7*k),X(x,y+8*k,z+2*k)],[1.4*k,.8*k],v,.5)
    s.both(lambda X,q:(s.tube([X(4,-16,-6),X(22,-17,-5),X(38,-6+S(t),-4),X(E-26,12+S(t+1)*1.4,-1)],[7,6.6,5.6,4.6],m,.5,n=14),head(X,E-24,12+S(t+1)*1.4,1,.92,'gore' if q>0 else 'gold',q*2)))
    s.tube([(0,-20,-6),(3,-12,-4),(0,2,-2)],[9,8,7],m,.6,n=10);head(lambda x,y,z:(x,y,z),0,8+S(t),5,1.35,'venom',0)
def mirrorknight(s,t,E): # a tall helm, shards that turn
    p=mat('ghost',.15,.5,spec=1.3,bias=.02);d=mat('teal',.25,.5,spec=.8);l=mat('silk',.06,.5,spec=1.6,bias=.2);rail(s,E,p,1.2,wob=.05);z=4
    for i in range(7):x=27+i*7;s.both(lambda X,q:s.tube([X(x-2.4,4.4,0),X(x,8+(i%2)*3,0),X(x+2.4,4.4,0)],[.9,.5,.9],l if i%2 else d,.1))
    def sh(X,q):
        for i in range(5):
            a=i*1.257+t/5*q;r=15+2*(i%2);c=(E+2+r*C(a)*.8,2+r*S(a));u=(C(a),S(a));s.tri(X(c[0]+u[0]*7,c[1]+u[1]*7,0),X(c[0]-u[1]*4,c[1]+u[0]*4,3),X(c[0]-u[0]*5,c[1]-u[1]*5,0),l,.5,.1);s.tri(X(c[0]+u[0]*7,c[1]+u[1]*7,0),X(c[0]+u[1]*4,c[1]-u[0]*4,-2),X(c[0]-u[0]*5,c[1]-u[1]*5,0),p,.5,.1)
        s.ell(X(E+2,2,1),(7,7,4),d);s.ell(X(E+2,2,4),(4.8,4.8,2),eye('ghost',.5+.3*S(t)))
        s.ell(X(19,-10,z-5),(12,8,9),p);s.tube([X(8,-13,z),X(19,-15,z+2),X(30,-10,z-2)],[1.3,1.6,1.2],d,.2);s.tube([X(22,-5,z-5),X(27,8,z-6),X(24,20,z-7)],[4,2.6,.2],l,.4)
    s.both(sh);s.ell((0,1,z),(12.4,16,10),p);s.tube([(0,18,z+1),(0,4,z+11),(0,-15,z+6)],[1.2,1.6,1.],l,.5,n=10);s.both(lambda X,q:(s.tube([X(1.6,4.4,z+11.6),X(6.6,5,z+9.6),X(11,7,z+4)],[1.5,1.7,.9],pit,.2,op=1),s.ell(X(5.8,4.6,z+8),(2.3,1.,1.4),eye('ghost',.8+.2*S(t))),[s.tube([X(3+j*2.4,-3,z+10-j),X(3+j*2.2,-9,z+8.6-j)],[.6,.6],pit,.1,op=1) for j in range(3)],s.tube([X(12,8,z),X(17,16,z-1),X(15,29,z-2)],[2.6,2.,.2],l,.4)))
    [s.tube([(x,15-abs(x)*.3,z),(x*1.1,24+(9-abs(x))*1.1,z-1)],[2.2,.2],l,.3) for x in(-8,-4,0,4,8)]
def rottree(s,t,E): # bark, a burning hollow, roots along the bar
    w=mat('wood',.6,.3,crack=1.2);o=mat('moss',.5,.6);l=mat('rust',.5,.6);f=mat('gore',.2,.5,spec=.6);z=3
    for sg in(-1,1):x=np.linspace(-E-4,E+4,26);s.tube(np.c_[x,sg*4.2+1.5*S(x*.35+sg),1.2*C(x*.35)],1.7+.4*S(x),w,.6,n=40)
    for i in range(6):x=28+i*8;s.both(lambda X,q:(s.ell(X(x,-6.4,1),(3.4,1.6,2),o),s.tube([X(x+3,5,0),X(x+5,10+(i*3%5),0)],[1.2,.2],w,.4)))
    s.both(lambda X,q:([s.tube([X(E,y0,-1),X(E+10,y0*1.8,0),X(E+16,y1,1),X(E+20+S(t+y1),y1*1.6,0)],[3.6,2.8,1.8,.3],w,.8,n=10) for y0,y1 in((3,10),(0,-3),(-4,-14))],s.ell(X(E,0,0),(8,8,6),w,2),[s.ell(X(E-10+j*6,8+j%2*3,2),(4.4,2.2,3),f) for j in range(2)]))
    s.tube([(0,-26,z-2),(0,-8,z),(0,12,z),(0,20,z-2)],[20,15.4,16.4,14],w,.6,n=14);s.both(lambda X,q:(s.tube([X(8,14,z-2),X(20,20,z-3),X(26,31,z-3)],[5,3.4,.6],w,.8),s.tube([X(16,18,z-3),X(30,20,z-3),X(37,27+S(t),z-3)],[3.,2.,.3],w,.6),s.ell(X(24,30,z-3),(11,6,6),l),s.ell(X(36,26+S(t),z-4),(7,4.4,5),l),s.ell(X(7,33,z-3),(10,6,6),l),s.tube([X(12,-14,z),X(24,-20,z-1),X(34,-18,z-2)],[5,3,.4],w,.8)))
    s.both(lambda X,q:(s.tube([X(2,8.6,z+15),X(7,11.4,z+13.6),X(12,11,z+9)],[2.,2.6,1.6],w,.7),s.ell(X(6.4,6.4,z+13),(3.6,2.6,4),pit,.4,1),s.ell(X(6.4,6.4,z+11.8),(1.9,1.5,1.4),eye('fire',.7+.25*S(t)))))
    s.ell((0,-7,z+12.4),(8.4,6.2,7),pit,.6,1);[flame(s,x,-13,h_,'fire',t+x,.7,z+7) for x,h_ in((-4,7),(0,10),(4,7))];[s.tube([(x,-1.4-abs(x)*.12,z+15),(x*.94,-6,z+15.4)],[1.3,.2],mat('bone',.1,bias=.05),.2) for x in(-6,-3,0,3,6)];s.ell((-9,-17,z+13),(5,2.4,4),f);s.ell((8,-19,z+13),(4,2,3.4),f)
def voidherald(s,t,E): # a hole instead of a face
    v=mat('void',.3,.5,spec=.9,bias=.05);l=mat('vio',.1,.5,spec=1.3,bias=.08);k=mat('pit',.1,.4,bias=.12);rail(s,E,v,1.4,wob=.2);z=3
    for i in range(6):x=28+i*8;s.both(lambda X,q:(s.ell(X(x,5.6+S(t+i)*.8,1),(1.2,2.4,1.2),eye('vio',.35+.25*S(t+i))),s.ell(X(x+4,-5.6-S(t+i)*.8,1),(1.2,1.8,1.2),l)))
    s.both(lambda X,q:([s.tube([X(E+1+(6+j*3.6)*C(a),1+(6+j*3.6)*S(a),j-2) for a in np.linspace(t*q/3+j*2.1,t*q/3+j*2.1+4.2,12)],np.linspace(.4,2.2-.3*j,12),l if j%2 else v,.4,n=22) for j in range(3)],s.ell(X(E+1,1,0),(5,5,3),pit),s.ell(X(E+1,1,2.6),(2,2,1),eye('vio',.8)),[s.tube([X(12+j*6,-10,z-6),X(18+j*8,6+j*2,z-7),X(16+j*9,24-j*7,z-8)],[4,3,.2],v,.6) for j in range(3)]))
    s.ell((0,-14,z-3),(24,9,8),v,2);s.tube([(19*C(a),4+19*S(a),z-1) for a in np.linspace(0,6.283,25)],[2.6]*25,v,.4,n=50);s.ell((0,4,z-2),(17,17,3),mat('pit',0,0,spec=0))
    for j,(r,a0) in enumerate(((14.6,0),(11,2.1),(7.6,4.2))):s.tube([(r*C(a)*(1-.35*i/13),4+r*S(a)*(1-.35*i/13),z+2+j) for i,a in enumerate(np.linspace(-t+a0,-t+a0+3.4,14))],np.linspace(.3,1.9,14),eye('vio',.2+.2*j),.3,n=26)
    s.ell((0,4,z+5),(4.6,6.6+S(t),2.4),eye('vio',.7));s.ell((0,4,z+7),(1.5,5.4+S(t),1.6),pit);[s.tube([(x,21-abs(x)*.25,z),(x*1.35,27+(12-abs(x))*.7,z-2)],[2.8,.2],v,.4) for x in(-12,-6,0,6,12)]
def organist(s,t,E): # pipes, keys and a grin
    g=mat('gold',.15,.5,spec=1.);b=mat('oldbone',.3,.4,crack=.8);k=mat('black',.2,.5,spec=.8);w=mat('silk',.3,.8);r=mat('wine',.3,.5);o=mat('wood',.4,.5);rail(s,E,o,1.3,wob=.1);z=5
    for i in range(20):x=22+i*2.7;s.both(lambda X,q:s.box(X(x,-7.4-(.9 if (int(t*8/6.283)+i)%7==0 else 0),0),(1.15,2.6,1.4),mat('silk',0,bias=.05),0,.3) if i%7 not in(2,5) else s.box(X(x,-6.4,1.4),(1.,1.9,1.4),k,0,.3))
    s.both(lambda X,q:([(lambda x,h:(s.tube([X(x,-14,-5),X(x,h,-5)],[2.5,2.5],g,.1),s.ell(X(x,h,-5),(2.7,1.5,2.7),g),s.ell(X(x,h+.8,-3.6),(1.6,.8,1.4),pit),s.tube([X(x-1.4,-2,-2.4),X(x,-5,-2.2),X(x+1.4,-2,-2.4)],[.5,.7,.5],k,.1)))(18+j*5.4,34-j*3.4+(j%2)*2) for j in range(7)],s.tube([X(E,-9,1),X(E+3,6,1),X(E+13,15,0),X(E+16,6,0),X(E+9,3,0)],[3,2.8,2.2,1.6,1.4],o,.6,n=14),s.ell(X(E+1,-11,1),(5,4,4),o)))
    s.ell((0,-15,z-4),(17,8,7),r);s.ell((0,5,z),(11,13,9.6),b).ell((0,-7,z+2),(7.4,6,7),b,3)
    s.both(lambda X,q:([s.tube([X(8+j,13-j*3,z-2),X(15+j*1.6,8-j*5,z-3),X(13+j*2+S(t+j)*.8,-9-j*3,z-3)],[3.4,3.6,.6],w,.9,n=8) for j in range(3)],s.ell(X(4.8,6,z+9),(3.6,4,4.4),pit,.5,1),s.ell(X(4.8,5.6,z+7.6),(1.5,1.6,1.2),eye('gold',.65+.3*S(t))),s.tube([X(1.4,11,z+8.6),X(8,13.4,z+6)],[1.2,1.],w,.4)))
    y=.8*S(t*2);s.tube([(-7,-4,z+7.6),(-3,-7.4-y,z+10),(3,-7.4-y,z+10),(7,-4,z+7.6)],[1.,2.,2.,1.],pit,.4,op=1);[s.tube([(x,-4.4-(6-abs(x))*.2,z+10-abs(x)*.2),(x,-8.4+abs(x)*.3,z+10.4-abs(x)*.2)],[.75,.65],mat('silk',0,bias=.1),.05) for x in(-5.4,-3.6,-1.8,0,1.8,3.6,5.4)];s.both(lambda X,q:s.tube([X(3,-15,z+4),X(9,-12,z+5),X(9,-18,z+5),X(3,-15,z+4)],[1.4]*4,w,.8))
def antqueen(s,t,E):
    c=mat('crimson',.3,.4,spec=.6,bias=-.04);d=mat('chitin',.25,.5,ring=.3,rfreq=2.);h=mat('black',.2,.5,bias=.06);g=mat('gold',.18,.4,spec=.8);am=mat('amber',.3,.4,spec=.7);z=7
    rail(s,E,d,1.4)
    for i in range(6): # workers carry eggs along the rail
        x=30+i*11+1.2*S(t+i);s.both(lambda X,q:(s.ell(X(x,6.4,2),(2.7,1.7,1.7),c,.4),s.ell(X(x-3.3,6.6,2),(1.7,1.4,1.4),c,.4),s.ell(X(x-5.6,8.2+.5*S(t*2+i),3),(1.7,2.3,1.7),mat('bone',.1,.3),.2),[s.tube([X(x+j*1.6-1.6,5.6,2),X(x+j*2-2,3.6,3)],[.6,.3],h,.2,n=3) for j in range(3)]))
    s.ell((0,14,z-5),(17,16,9),am,1.2)
    for k in(9,14,19,24):s.tube([(-15+abs(k-14)*.5,k,z+2),(0,k-1.4,z+5),(15-abs(k-14)*.5,k,z+2)],[1.1,1.4,1.1],d,.4)
    legs(s,[(9,3,26,16,38,3.6),(9,0,28,-6,40,-16),(8,-3,20,-15,27,-28)],d,t,h,2.6)
    s.ell((0,0,z+2),(10.5,10,8),c,1.2);op=1.3*S(t)
    s.both(lambda X,q:(s.ell(X(6.6,2.6,z+7.6),(3.3,4.3,2.8),h,.1),s.ell(X(7.2,4.1,z+9.8),(.9,1.2,.7),eye('gold',1.),0),s.tube([X(4.6,-6.6,z+7),X(11+op,-11,z+9),X(11+op,-18,z+10),X(3+op*.6,-22,z+10)],[3.4,3.1,2.3,.4],d,.8),[s.tube([X(9.6+op-j*1.2,-14-j*2.6,z+10.5),X(6.4+op-j*1.1,-14.6-j*2.6,z+11)],[1.,.25],h,.2,n=3) for j in range(3)],
        s.tube([X(3.4,8,z+5),X(9,17,z+6),X(18,20+1.5*S(t),z+6),X(27,15+2.5*S(t+1),z+7)],[1.4,1.2,1.,.4],h,.3)))
    for i in range(-3,4):s.tube([(i*2.7,8.4,z+6),(i*3.5,14.5-abs(i)*.9,z+6),(i*4.2,19-abs(i)*2.3,z+5)],[1.5,1.1,.25],g,.5,n=5)
    s.ell((0,9.6,z+8.4),(2.2,2.5,1.8),eye('gore',.6+.2*S(t)))
def mantisdragon(s,t,E):
    c=mat('moss',.3,.4,spec=.6,bias=-.06);d=mat('teal',.25,.5,bias=-.06);h=mat('horn',.2,.5,ring=.5,rfreq=2.);b=mat('bone',.12,.4);w=mat('crimson',.35,.5,bias=-.05);z=7
    rail(s,E,d,1.3)
    for i in range(7):x=36+i*8;s.both(lambda X,q:s.tube([X(x,4,1),X(x+2,8,0),X(x+6,11.5-i*.6,-1)],[2.,1.4,.25],h,.5,n=5))
    wing(s,9,3,1.05,w,h,t,2.4)
    def sc(X,q): # scythe arms folded over the bar
        a=1.4*S(t+q);s.tube([X(12,-3,z),X(25,4+a,z+2),X(37,-3+a,z+4)],[3.6,3.4,2.8],c,1.);s.tube([X(37,-3+a,z+4),X(30,-15+a,z+7),X(17,-22+a,z+9)],[2.9,2.4,.4],h,.8);[s.tube([X(35-j*3.4,-6-j*2.8+a,z+6),X(32.4-j*3.4,-4.2-j*2.8+a,z+8)],[1.,.25],b,.2,n=3) for j in range(5)]
    s.both(sc)
    s.tube([(0,-12,z+3),(0,-2,z+3),(0,8,z+3)],[5.,8.,9.5],c,1.2);op=1.*S(t)
    s.both(lambda X,q:(s.tube([X(4,8,z+4),X(12,14,z+5),X(14,20,z+3)],[5,4,1.5],c,.8),s.ell(X(11.4,10,z+7),(4.6,5.6,4),eye('fire',.45),.2),s.ell(X(11.8,10,z+10.4),(1.,3.4,1.2),pit),s.tube([X(4,15,z+4),X(9,24,z+2),X(18,29,z),X(27,28,z-2)],[3.4,2.8,1.8,.3],h,.8),s.tube([X(2.6,-10,z+7),X(6.5+op,-15,z+8),X(3+op*.5,-21,z+9)],[2.4,1.8,.3],b,.5),s.tube([X(3,16,z+4),X(8,29,z+3),X(20,37+2*S(t),z+1)],[1.,.8,.3],d,.2)))
    for i in range(4):s.tube([(0,14-i*4.6,z+9-i*.6),(0,18-i*4.6,z+13-i)],[2.,.3],h,.4,n=4)
def scolomother(s,t,E):
    c=mat('crimson',.3,.4,spec=.7);d=mat('chitin',.25,.5,bias=-.06);l=mat('amber',.25,.4);h=mat('black',.2,.5,bias=.05);z=7
    for i in range(12): # her body is the frame
        x=E-3-i*6.6;y=5.4+1.5*S(t-i*.6);s.both(lambda X,q:(s.ell(X(x,y,-1),(4.3,2.7,2.6),c if i%2 else d,.7),s.tube([X(x,y+1,0),X(x+2.4,y+6+S(t*2+i),0),X(x+5.4,y+9+S(t*2+i),1)],[1.1,.8,.2],l,.3,n=4)) if x>20 else 0)
        s.both(lambda X,q:(s.ell(X(x,-5.4+1.3*S(t-i*.6+2),-1),(4.3,2.5,2.6),c if i%2 else d,.7),s.tube([X(x,-6.6,0),X(x+2.4,-11+S(t*2+i+1),0),X(x+5,-14.6+S(t*2+i+1),1)],[1.1,.8,.2],l,.3,n=4)) if x>20 else 0)
    s.both(lambda X,q:(s.tube([X(E-2,5,-1),X(E+7,4,1),X(E+7,-4,1),X(E-2,-5,-1)],[2.8,3.3,3.3,2.7],c,.8),s.tube([X(E+8,2,2),X(E+17,8+2*S(t),2),X(E+27,6+3*S(t+1),3)],[1.8,1.3,.3],l,.5),s.tube([X(E+8,-2,2),X(E+17,-8+2*S(t+2),2),X(E+27,-7+3*S(t+3),3)],[1.8,1.3,.3],l,.5)))
    for k in range(3):s.ell((0,17-k*6.4,z-3+k*2),(15-k*1.2,6.6,7),c if k%2 else d,1.)
    s.ell((0,1,z+3),(12.5,10,7.5),c,1.);op=1.8*S(t)
    s.both(lambda X,q:(s.tube([X(7,-3,z+6),X(17+op,-7,z+8),X(18+op,-17,z+9),X(6+op*.5,-24,z+10)],[4.4,4.,2.8,.4],l,.8),s.tube([X(15+op*.6,-22.6,z+10),X(5+op*.5,-24.6,z+11)],[1.8,.4],h,.4,n=4) if 0 else None,s.tube([X(3,-7,z+8),X(6,-12,z+10),X(2,-15.5,z+10)],[2.2,1.7,.3],h,.4),s.tube([X(7,8,z+5),X(17,20,z+5),X(32,24+2*S(t),z+4),X(46,19+3*S(t+1),z+5)],[1.9,1.6,1.2,.3],l,.5)))
    spider_eyes(s,[(5.6,4.4,2.4),(9.2,1.4,1.9),(3.2,8.4,1.4)],'fire',z+10,t,.7)
def serpentmother(s,t,E):
    c=mat('chitin',.3,.5,ring=.5,rfreq=2.6,spec=.5);d=mat('bone',.2,.5,ring=.45,rfreq=2.6,bias=-.1);b=mat('bone',.1,.4);h=mat('black',.2,.5,bias=.06);z=7
    rail(s,E,c,1.3)
    def coil(X,q): # she lies twice round the bar
        n=26;x=np.linspace(16,E+9,n);y=8.2*C(x*.155-t*.12*0+.4*S(t));zz=6*S(x*.155);s.tube([X(x[i],y[i]*(1 if x[i]<E else .7),zz[i]) for i in range(n)],list(np.linspace(5.,2.,n)),c,1.,n=n);s.tube([X(E+9,-3,2),X(E+19,-7+1.5*S(t),2),X(E+28,-1+2*S(t+1),2)],[2.,1.3,.2],c,.4)
    s.both(coil);legs(s,[(12,9,31,24,46,9),(12,3,34,9,50,-6),(11,-4,27,-12,38,-24)],h,t,d,2.2)
    s.ell((0,13,z-2),(17,14,6),c,1.1);s.both(lambda X,q:s.ell(X(10,17,z+3),(4,4.6,2),d,.3)) # the hood with two false eyes
    s.both(lambda X,q:s.ell(X(10,17,z+5),(2,2.6,1.2),h,.1));s.ell((0,3,z+4),(11,10.5,7.5),c,1.);s.ell((0,-5,z+7),(8,6.4,6),d,.6);op=1.6+1.2*S(t)
    s.tube([(-6,-9,z+9),(0,-8,z+12),(6,-9,z+9)],[1.8,2.2,1.8],pit,.3);s.ell((0,-15-op,z+5),(6.6,3.4,5),d,.5)
    s.both(lambda X,q:(s.tube([X(4,-7.6,z+12),X(5,-13,z+13),X(3.6,-19,z+12)],[1.6,1.2,.2],b,.3),s.tube([X(9,7,z+6),X(13,13,z+5),X(15,19,z+3)],[2.4,1.6,.3],h,.4),s.tube([X(0,-12,z+11),X(1.,-22-2*S(t*2),z+12),X(3.4,-27-2*S(t*2),z+12)],[.7,.6,.3],mat('gore',.1,.3),.1)))
    spider_eyes(s,[(6.6,4,2.9),(3.2,8.6,1.8),(8.6,8.6,1.5)],'fire',z+10.6,t,.8)
def skyqueen(s,t,E):
    f=mat('silk',.35,.6,bias=.08);g=mat('gold',.2,.4,spec=.7);w=mat('rust' if 'rust' in RP else 'chitin',.3,.5,ring=.35,rfreq=1.6);m=mat('gold',.3,.5,ring=.4,rfreq=2.);h=mat('black',.2,.5,bias=.06);z=7
    rail(s,E,g,1.2);wing(s,12,8,1.25,w,h,t*1,3.2,-4);wing(s,10,-6,.82,m,h,t-.6,2.4,-5)
    def spot(X,q): # the eyes on her wings watch you
        y=22+3.2*S(t)*.6;s.ell(X(38,y,1),(5.4,5.2,1.6),h,.2);s.ell(X(38,y,2.6),(4.2,4,1.6),mat('gold',.1,bias=.1),.1);s.ell(X(38,y,4),(2.6,2.5,1.4),eye('teal',.6),0);s.ell(X(38,y,5.4),(1.,1.1,.8),pit)
        s.ell(X(27,-9,1),(3.4,3.2,1.4),h,.2);s.ell(X(27,-9,2.4),(2.2,2.1,1.2),eye('gore',.5),0)
    s.both(spot)
    for i,(x,y,r) in enumerate(((0,9,9.5),(-6,4,7),(6,4,7),(0,-1,8),(-8,10,5.4),(8,10,5.4),(0,-8,5))):s.ell((x,y,z-2+i*.3),(r,r*.86,6),f,1.6)
    s.both(lambda X,q:(s.ell(X(6,3,z+6),(4.6,5.2,3.6),eye('teal',.45+.1*S(t)),.1),s.ell(X(7,5,z+9),(1.1,1.3,.6),mat('silk',0,bias=.4),0),s.tube([X(3,12,z+3),X(8,22,z+3),X(17,29+1.5*S(t),z+2),X(27,30+2.5*S(t+1),z+2)],[1.5,1.2,.9,.3],g,.3),
        [s.tube([X(8+i*3.4,21.6+i*2.1,z+3),X(6.6+i*3.6,26+i*1.9,z+3)],[.7,.2],g,.2,n=3) for i in range(6)],[s.tube([X(9.4+i*3.4,21.2+i*2.0,z+3),X(12.6+i*3.4,17.6+i*2.2,z+3)],[.7,.2],g,.2,n=3) for i in range(6)],
        s.tube([X(2,-10,z+7),X(6.6,-16+S(t),z+8),X(3.6,-23+S(t),z+9)],[2.2,1.7,.3],h,.5)))
    for i in(-2,-1,0,1,2):s.tube([(i*2.8,14,z+5),(i*3.6,20.6-abs(i)*1.4,z+5)],[1.3,.3],g,.4,n=4)
    s.ell((0,12,z+7),(2,2.4,1.6),eye('teal',.8+.2*S(t)))
def mawking(s,t,E):
    c=mat('flesh',.4,.4,spec=.7,bias=-.10);d=mat('blood',.3,.5,spec=.8);b=mat('bone',.15,.4);z=7;op=2.2*S(t)
    for sg in(-1,1): # two lips the length of the bar
        x=np.linspace(-E-3,E+3,25);r=np.random.default_rng(4+sg);s.tube(np.c_[x,sg*4.6+r.normal(size=25)*.6+.3*S(t+x*.1),0*x],2.4+r.normal(size=25)*.35,c,1.,n=25)
    for i in range(15):
        x=20+i*5.1;s.both(lambda X,q:(s.tube([X(x,5.0,2.6),X(x+.4,2.2-(i%3)*.4,3.4)],[1.15,.3],b,.2,n=3),s.tube([X(x+2.4,-5.0,2.6),X(x+2.1,-2.2+(i%2)*.4,3.4)],[1.1,.3],b,.2,n=3)))
    s.ell((0,3,z-3),(19,17,9),c,1.6);[s.ell((x,y,z-1),(r,r*.9,5),c,1.2) for x,y,r in((-14,9,6.5),(14,8,7),(-12,-6,6),(12,-7,6.4),(0,17,8))]
    s.ell((0,-1,z+4),(13,8.4+op*.6,5),pit,.5,1)
    for i in range(9):
        a=(i-4)*1.0;x=(i-4)*2.7;yy=8.0-abs(i-4)*.75;s.tube([(x,yy+op*.5,z+7),(x*.94,yy-4.4-(i%2)*1.2+op*.5,z+9)],[1.35,.25],b,.3,n=4);s.tube([(x,-yy-2-op*.5,z+7),(x*.94,-yy+2.2+(i%2)*1.1-op*.5,z+9)],[1.35,.25],b,.3,n=4)
    s.tube([(0,-3,z+6),(3+2*S(t),-9,z+9),(1+4*S(t),-18,z+11),(6+5*S(t+.6),-24,z+11)],[3.2,3.,2.3,.8],d,.8)
    for x,y,r,ra in((-9,13,3.6,'gold'),(8.6,14.4,4.2,'gold'),(0,18.6,2.8,'gore'),(-16,3,2.6,'venom'),(17,2,2.8,'gore')):s.ell((x,y,z+5),(r,r,r*.8),mat('silk',.1,bias=.1),.1);s.ell((x+.5*S(t),y,z+5+r*.7),(r*.55,)*3,eye(ra,.6),0);s.ell((x+.5*S(t),y,z+6+r),(r*.24,)*3,pit)
    for i in range(5):s.tube([((i-2)*4.4,22-abs(i-2),z-1),((i-2)*5.2,29-abs(i-2)*2.6,z-1)],[1.6,.3],mat('gold',.18,.4,spec=.8),.4,n=4)
def progenitor(s,t,E): # a crown of bone over one great mouth, hands of spiders on the bar, hearts that beat at both ends
    c=mat('flesh',.4,.4,spec=.7,bias=-.12);d=mat('blood',.3,.5,spec=.9);b=mat('bone',.15,.4);g=mat('gold',.18,.4,spec=.9);z=8;op=2.4*S(t);bt=max(0,S(t*2))
    for sg in(-1,1):
        x=np.linspace(-E-4,E+4,33);r=np.random.default_rng(7+sg);s.tube(np.c_[x,sg*4.9+r.normal(size=33)*.6+.3*S(t+x*.08),0*x],2.7+r.normal(size=33)*.4,c,1.,n=33)
    for i in range(16):
        x=30+i*5.2;s.both(lambda X,q:(s.tube([X(x,5.2,2.6),X(x+.4,1.8-(i%3)*.4,3.6)],[1.2,.3],b,.2,n=3),s.tube([X(x+2.5,-5.2,2.6),X(x+2.1,-1.8+(i%2)*.4,3.6)],[1.1,.3],b,.2,n=3)))
    legs(s,[(16,10,34,28,58,8),(18,6,46,22,78,7),(16,-2,38,-16,62,-24),(14,-6,26,-22,40,-33)],c,t,b,3.,-5,1.2)
    s.both(lambda X,q:(s.ell(X(E+7,0,1),(7.4+bt,8.4+bt,5),d,1.),s.tube([X(E+5,7,1),X(E+7,14,1),X(E+13,17,0)],[2.4,1.9,.8],c,.6),s.tube([X(E+9,6,2),X(E+14,9,1),X(E+20,8,0)],[1.7,1.2,.4],mat('blood',.2),.4),s.ell(X(E+6,2,5),(2.2,2.8,1.4),eye('gore',.5+.4*bt),.2)))
    s.ell((0,3,z-3),(23,19,10),c,1.8);[s.ell((x,y,z-1),(r,r*.9,5.4),c,1.3) for x,y,r in((-17,10,7.4),(17,9,8),(-15,-7,7),(15,-8,7.4),(0,19,9))]
    s.ell((0,-1,z+5),(16,9.6+op*.6,5),pit,.5,1)
    for i in range(11):
        x=(i-5)*2.7;yy=9.2-abs(i-5)*.8;s.tube([(x,yy+op*.5,z+8),(x*.94,yy-5.2-(i%2)*1.4+op*.5,z+10)],[1.5,.25],b,.3,n=4);s.tube([(x,-yy-2-op*.5,z+8),(x*.94,-yy+2.8+(i%2)*1.3-op*.5,z+10)],[1.5,.25],b,.3,n=4)
    for x,y,r,ra in((0,16,5,'gold'),(-10.6,14,3.6,'gore'),(10.8,14.6,3.9,'gore'),(-18,4,3.,'venom'),(19,3,3.2,'gold'),(-5,21.4,2.2,'teal'),(6,21.6,2.4,'venom')):s.ell((x,y,z+5),(r,r,r*.8),mat('silk',.1,bias=.1),.1);s.ell((x+.6*S(t),y,z+5+r*.7),(r*.55,)*3,eye(ra,.65),0);s.ell((x+.6*S(t),y,z+6+r),(r*.22,r*.4,r*.24),pit)
    for i in range(7):s.tube([((i-3)*4.6,25-abs(i-3)*1.3,z-1),((i-3)*5.6,36-abs(i-3)*3.2,z-1)],[1.8,.3],g if i%2 else b,.4,n=4)
def pharaoh(s,t,E): # a scarab with the sun between its horns, wings of gold and glass
    g=mat('gold',.2,.45,spec=.9);l=mat('teal',.2,.5,spec=.8,bias=-.1);h=mat('black',.2,.5,bias=.08);z=7;rail(s,E,g,1.3)
    for k in range(7): # feathers in three rows, folded along the bar
        u=k/6;s.both(lambda X,q:(s.tube([X(12,4,-3),X(30+k*4.4,17-k*2.7+S(t)*(1-u)*1.6,-3-k*.3),X(48+k*4.6,16-k*4.3+S(t-.4)*2,-4)],[2.6,2.2,.7],l if k%2 else g,.4),s.ell(X(48+k*4.6,16-k*4.3+S(t-.4)*2,-2.6),(1.8,1.8,1),mat('gore' if k%2 else 'gold',.1,spec=.9),.2)))
    s.ell((0,-1,z),(12.4,14,7),l,.8);s.tube([(0,11,z+7),(0,-14,z+7)],[.7,.5],h,.2,n=4);s.ell((0,11,z+2),(9.6,6,6),g,.8);s.both(lambda X,q:(s.ell(X(5.6,12.6,z+7),(1.9,1.7,1.2),eye('gore',.7),.1),s.tube([X(8,8,z),X(15,6,z+3),X(17,-3,z+5)],[2.,1.7,.6],h,.5),s.tube([X(9,-6,z),X(16,-10,z+3),X(14,-19,z+5)],[1.9,1.5,.5],h,.5),s.tube([X(3.4,16,z+2),X(8.4,22,z+2),X(6.4,31,z+1)],[1.9,1.5,.35],g,.5)))
    s.ell((0,25.5,z+1),(6.2+.4*S(t),)*3,eye('fire',.55+.15*S(t)),.1);[s.tube([(7.4*C(a+t/8),25.5+7.4*S(a+t/8),z),(10*C(a+t/8),25.5+10*S(a+t/8),z)],[.7,.2],g,.2,n=3) for a in np.arange(8)*np.pi/4]
def swarmqueen(s,t,E): # comb along the bar, a crowned hornet with a sting under it
    a=mat('gold',.25,.5,spec=.7,ring=.4,rfreq=1.5);k=mat('black',.2,.5,bias=.07);h=mat('amber',.3,.5,spec=.8);z=7;rail(s,E,h,1.6);[drip(s,x,-4.4,5+(x*7%8),h,t) for x in(-66,-54,-43,-32,33,44,55,67)]
    wing(s,13,6,1.05,mat('silk',.25,.4,bias=.05),h,t*1,3.4,-4);wing(s,12,-5,.7,mat('silk',.25,.4,bias=.02),h,t-.7,2.6,-5)
    s.ell((0,8,z),(11,9,7),a,.9);s.ell((0,-3,z-1),(7,6,5),k,.8)
    for i,(y,r) in enumerate(((-9,7.4),(-15,6),(-20.4,4.2))):s.ell((0,y,z+i),(r,3.8,r*.7),a if i%2==0 else k,.7)
    s.tube([(0,-23,z+3),(0.6*S(t),-30,z+4),(1.4*S(t),-37,z+4)],[1.7,1.2,.2],k,.4)
    s.both(lambda X,q:(s.ell(X(7.4,9,z+4),(4,5.6,3.4),eye('gore',.42),.2),s.tube([X(3,1,z+7),X(7,-3,z+9),X(2.4,-6.4-S(t),z+10)],[2.2,1.7,.3],mat('bone',.1),.4),s.tube([X(3.4,15,z+3),X(9,23,z+3),X(18,26+1.6*S(t),z+2)],[1.4,1.1,.3],k,.3)))
    for i in range(5):s.tube([((i-2)*3.2,16-abs(i-2)*.5,z+4),((i-2)*4.2,25-abs(i-2)*2.2,z+4)],[1.4,.3],mat('gold',.15,.4,spec=.9),.3,n=4)
    s.ell((0,19,z+7),(1.8,2.2,1.5),eye('gore',.8))
def tidelord(s,t,E): # two great claws hold the bar, the tail curls over it
    c=mat('teal',.3,.5,spec=.8,bias=-.08);d=mat('ghost',.2,.4,spec=.7,bias=-.12);b=mat('bone',.15,.4);z=7;rail(s,E,c,1.6,wob=.7)
    for i in range(9):s.both(lambda X,q:s.tube([X(24+i*6,5,2),X(25+i*6,9.4-abs(4-i)*.5+.6*S(t+i),2)],[1.1,.25],b,.2,n=3))
    s.both(lambda X,q:(s.tube([X(9,-2,z),X(20,-13+S(t),z+2),X(34,-10+S(t),z+3)],[3.,2.6,2.4],c,.7),s.ell(X(39,-7+S(t),z+3),(6.4,4.6,3.6),c,.8),s.tube([X(43,-5+S(t),z+4),X(51,-1+1.6*S(t),z+4),X(55,-6+S(t),z+4)],[2.4,1.8,.3],d,.4),s.tube([X(43,-9+S(t),z+4),X(51,-14-1.2*S(t),z+4),X(56,-9,z+4)],[2.2,1.6,.3],d,.4)))
    for i in range(6):s.ell((0+(i-1)*.0,12+i*3.4,z-2-i*.4),(9.4-i*1.2,2.7,5-i*.5),c if i%2 else d,.6)
    s.tube([(0,31,z-3),(2*S(t),37,z-2)],[1.8,.3],b,.3);s.ell((0,3,z),(13,9.6,7),c,1.);s.ell((0,6,z+4),(8,4,4),d,.6);s.both(lambda X,q:s.ell(X(6.4,2.6,z+6),(3,2.2,1.8),eye('gold',.6+.1*S(t)),.1));[s.tube([(i*2.2,-4,z+6),(i*2.,-8,z+7)],[1.,.25],b,.2,n=3) for i in(-2,-1,0,1,2)]
def deadlamp(s,t,E): # a burnt out lantern, embers still walk inside
    k=mat('black',.2,.5,bias=.08);r=mat('rust' if 'rust' in RP else 'chitin',.3,.5,spec=.7);z=7;rail(s,E,r,1.4);gl=.25+.35*max(0,S(t*2))**3
    wing(s,13,4,.95,mat('silk',.35,.6,bias=-.22),k,t*1,2.6,-4)
    s.both(lambda X,q:[(s.tube([X(E-4-i*13,-4,1),X(E-4-i*13,-8-(i%2)*2,1)],[.6,.6],k,.2,n=3),s.ell(X(E-4-i*13,-11-(i%2)*2+.4*S(t+i),1),(2.6,3,2),k,.4),s.ell(X(E-4-i*13,-11-(i%2)*2+.4*S(t+i),3),(1,1.2,.8),eye('fire',gl if i%2 else .2),0)) for i in range(4)])
    s.ell((0,-7,z-1),(9.6,11.4,6),k,.9);[s.ell((x,y,z+5),(a,b_,1.2),eye('fire',gl+.12*S(t+x)),.1) for x,y,a,b_ in((-3.4,-6,1.6,3.4),(3,-10,1.4,3),(2.6,-3,1.2,2),(-2,-13,1.8,1.6))];s.tube([(-9.4,-7,z+3),(0,-6,z+6),(9.4,-7,z+3)],[1.2,1.4,1.2],r,.3)
    s.ell((0,8,z+1),(9.4,7.4,6),k,.8);s.both(lambda X,q:(s.ell(X(6,8.4,z+5),(3.8,4.8,3),mat('blood',.2,.4,spec=.9,bias=-.2),.2),s.ell(X(6.6,9,z+8),(1,1.2,.7),eye('fire',.5+gl),0),s.tube([X(3,14,z+2),X(8,22,z+2),X(15,26+1.4*S(t),z+2)],[1.4,1.1,.3],k,.4),s.tube([X(2.6,2,z+6),X(4.6,-2,z+8),X(1.6,-4,z+9)],[1.8,1.3,.3],mat('bone',.1),.3)));s.ell((0,14.6,z+2),(7,1.8,5),r,.4)
def elderpede(s,t,E): # its body is the bar: plates of bone, a leg under every one
    c=mat('amber' if 'amber' in RP else 'gold',.35,.5,spec=.6,bias=-.2);b=mat('bone',.25,.5,spec=.5);h=mat('chitin',.3,.5,bias=.04);z=7;rail(s,E,c,2.,y=4.1,wob=.5)
    for i in range(12):
        x=16+i*5.2;s.both(lambda X,q:(s.ell(X(x,6.6+.4*S(t+i*.7),1),(3.2,2.6,2.6),b,.6),s.tube([X(x,8.4,2),X(x+.6,11.4-(i%2),2)],[.9,.2],b,.2,n=3),s.tube([X(x,-5,1),X(x+2+1.4*S(t*1+i*.9),-9,2),X(x+1+2*S(t+i*.9),-13,2)],[1.1,.9,.25],h,.3,n=5)))
    s.ell((0,2,z),(13.6,9,7),c,1.2);s.ell((0,8.4,z+1),(15,4.4,6),b,.9);[s.tube([(x,11,z+2),(x*1.1,17+(3-abs(x)*.4),z+1)],[1.7,.3],b,.4,n=4) for x in(-10,-5,0,5,10)]
    s.both(lambda X,q:(s.ell(X(6.4,2.4,z+6),(2.6,2,1.6),eye('fire',.7+.1*S(t)),.1),s.tube([X(8,-4,z+5),X(14,-9-S(t),z+7),X(8,-15-S(t),z+8),X(3,-14,z+8)],[3,2.6,1.8,.3],b,.5),s.tube([X(9,6,z+3),X(20,18+2*S(t),z+3),X(34,20+3*S(t+1),z+2)],[1.4,1.,.3],h,.3)))
def pyremarshal(s,t,E): # a crested helm, crossed halberds, coals along the bar
    k=mat('black',.2,.5,bias=.08,spec=.8);r=mat('blood',.3,.5,spec=.7,bias=-.04);g=mat('gold',.2,.4,spec=.9);z=7;rail(s,E,k,1.6)
    s.both(lambda X,q:[(s.ell(X(E+2-i*9.4,-5,2),(2,1.7,1.6),eye('fire',.45+.25*S(t*1+i*1.9)),.3)) for i in range(7)]);s.both(lambda X,q:(flame(s,q*(E+5),3,17,'fire',t+q,1.),s.ell(X(E+5,1,1),(4.4,4,3),k,.5)))
    for q in(-1,1):s.tube([(q*-24,-20,z-3),(q*24,22,z-3)],[1.1,1.1],mat('wood' if 'wood' in RP else 'chitin',.2),.2,n=8);s.tri((q*22,14,z-1),(q*36,17,z-1),(q*28,29,z-1),k,.5,.5);s.tube([(q*24,22,z-2),(q*30,31,z-2)],[1.4,.2],g,.2,n=4)
    s.ell((0,1,z),(11.6,10.6,7),r,1.);s.ell((0,7,z+1),(12.6,6.4,7),k,.8);s.tube([(-11.6,3,z+5),(0,1.6,z+8.4),(11.6,3,z+5)],[1.4,1.8,1.4],g,.3);[flame(s,x,11,9+4*(x==0),'fire',t+x,.72,z+1) for x in(-5,0,5)]
    s.both(lambda X,q:(s.ell(X(5.4,-1.6,z+7),(2.6,1.5,1.4),eye('fire',.85),.1),s.tube([X(5,-7,z+5),X(10,-12-S(t),z+7),X(3.6,-17-S(t),z+8)],[2.8,2.2,.3],k,.4),s.tube([X(8,11,z),X(15,19,z),X(24,18+1.6*S(t),z)],[1.4,1.1,.3],r,.3)))
def jungle_king(s,t,E): # a crowned head in its mane, paws upon the bar
    m=mat('mane_',.4,.75,bias=-.04);g=mat('gold',.2,.5,spec=.9);f=mat('amber',.3,.6,bias=.06);b=mat('bone',.12,.4);v=mat('moss',.4,.7);z=7;rail(s,E,g,1.4)
    for i in range(7):s.both(lambda X,q:(s.tube([X(E+1-i*7.2,4,0),X(E+2-i*7.2,8+S(t+i),0)],[1.7,.3],v,.4,n=3),s.tube([X(E-2-i*7.2,-4,0),X(E-1-i*7.2,-8-1.4*(i%2)+.5*S(t+i),0)],[1.6,.3],v,.4,n=3)))
    for k,(R1,n,bb) in enumerate(((21,17,-3),(17.5,14,0),(14,12,2))):
        for i in range(n):
            a=2*np.pi*i/n+k*.2;r=R1*(1+.05*S(t+i*1.7));s.tube([(C(a)*7,2+S(a)*6,z+bb-4),(C(a)*r*.66,2+S(a)*r*.62,z+bb-2),(C(a+.12)*r,2+S(a+.12)*r*.9,z+bb-4)],[4.6,3.8,.4],m,.7,n=5)
    s.ell((0,3,z+4),(9.4,9,7),f,1.);s.ell((0,-3,z+10),(5.2,4.4,5),b,1.2);s.ell((0,-.4,z+14.6),(2.2,1.4,1.4),pit,.3);s.tube([(0,-1.6,z+14.4),(0,-4.4,z+14)],[.5,.5],pit,.1,n=3)
    s.both(lambda X,q:(s.ell(X(4.6,4.6,z+9.4),(2.2,1.5,1.6),eye('gold',.7+.15*S(t)),.1),s.tube([X(1.6,8,z+9),X(4.6,7.4,z+10),X(7.8,8.6,z+8)],[1,1.5,.6],m,.4),s.ell(X(8.6,12,z+2),(3,3.2,2),f,.6),s.tube([X(2.4,-6,z+13),X(2.6,-10.4,z+13)],[1.1,.25],b,.2,n=3)))
    for i in range(5):x=(i-2)*3.6;s.tube([(x,12.4,z+6),(x*1.12,18+(2-abs(i-2))*1.8,z+6)],[1.5,.4],g,.4,n=3)
    s.tube([(-8.4,12,z+6),(0,13.4,z+8),(8.4,12,z+6)],[1.5,1.7,1.5],g,.4);s.ell((0,14,z+9.4),(1.6,1.6,1.4),eye('gore',.8),.1)
    s.both(lambda X,q:(s.ell(X(31,-1+.5*S(t+q),z-2),(7,5.4,5),f,1.),[s.tube([X(27+i*3.6,-4.4+.5*S(t+q),z+2),X(27+i*3.6,-9+.5*S(t+q),z+3)],[1.2,.25],b,.2,n=3) for i in range(3)]))
def titanoboa(s,t,E): # the bar lies in her coils
    c=mat('moss',.35,.55,ring=.35,rfreq=1.6,bias=-.06);d=mat('gold',.25,.5,bias=-.12);b=mat('bone',.12,.4);z=7;rail(s,E,mat('moss',.4,.7,bias=-.14),1.2)
    for k in range(5):
        for q in(-1,1):
            x=q*(22+k*12.4);a=8.6-k*.7;s.tube([(x-6,-a*.72,-4),(x-3,a*.62,3),(x+1+S(t+k)*.4,a,4),(x+4,a*.2,3),(x+6,-a*.74,-4)],[3.6-k*.35]*5,c,.7,n=9);s.ell((x-.6,a*.86,6.4),(1.8-k*.15,1.,1),d,.2)
    s.tube([(E+4,2,0),(E+12,6+S(t),0),(E+20,2+2*S(t),0)],[2.4,1.6,.3],c,.6)
    s.tube([(-14,-6,0),(-10,-12,2),(0,-13,3),(9,-8,3),(8,3,3),(0,8,4)],[5.4,6,6.4,6.6,6.6,6.4],c,1.,n=14)
    s.ell((0,8,z+3),(11,7.6,7),c,1.);s.ell((0,4.6,z+9),(8,4.6,6.4),c,1.);s.ell((0,-.6,z+7),(7.4,2.,6),mat('gore',.1,.3),.3);s.ell((0,-4.4+S(t),z+7),(7.,2.4,6),d,.6)
    s.both(lambda X,q:(s.ell(X(7,9.6,z+7),(2.3,2.,2),eye('gold',.75+.12*S(t)),.1),s.ell(X(7.2,9.6,z+8.8),(.6,1.7,.7),pit,0),s.tube([X(4.6,2,z+13),X(5.,-4,z+13.4)],[1.3,.25],b,.2,n=4),s.tube([X(7,14,z+1),X(12,19,z-1),X(15,25,z-3)],[2,1.4,.3],b,.5),s.tube([X(5.6,-3.4,z+11),X(5.4,0,z+12)],[.9,.2],b,.2,n=3)))
    s.tube([(0,-3,z+12),(1.4*S(t*2),-8,z+15)],[.9,.7],mat('gore',.05,bias=.1),.2,n=4);s.both(lambda X,q:s.tube([(1.4*S(t*2),-8,z+15),(1.4*S(t*2)+q*2.4,-11.4,z+15)],[.6,.2],mat('gore',.05,bias=.1),.2,n=3))
def snow_moose(s,t,E): # a skull between two broad antlers, icicles all along the bar
    b=mat('bone',.3,.4,crack=.6);h=mat('horn',.25,.5,ring=.4,rfreq=1.9,bias=.04);ic=mat('frost',.1,.4,spec=1.,bias=.12);sn=mat('silk',.4,.7,bias=.1);z=7;rail(s,E,ic,1.5)
    for i in range(9):
        x=22+i*6.4;l=[7,11,5,9,13,6,10,7,12][i];s.both(lambda X,q:(s.tube([X(x,-4,1),X(x+.4,-4-l*.6,1),X(x,-4-l-.6*S(t+i),1)],[1.7,1.,.2],ic,.3,n=4),s.ell(X(x,4.6,0),(3.8,1.8,2.4),sn,.8)))
    def ant(X,q):
        s.tube([X(6,12,z-2),X(14,17,z-3),X(22,17,z-3)],[2.6,2.4,2.8],h,.6,n=8);s.tri(X(18,13,z-3),X(44,15,z-4),X(28,24,z-4),h,.7,1.4);s.tri(X(18,13,z-3),X(24,8,z-3),X(44,15,z-4),h,.7,1.4)
        for a,c,d,e in((20,18,19,29),(26,22,27,33),(33,21,36,31),(40,17,46,26),(43,14,52,18)):s.tube([X(a,c,z-3),X((a+d)/2+1,(c+e)/2,z-3),X(d,e+.5*S(t+a),z-3)],[2.,1.5,.4],h,.3,n=5);s.ell(X(d,e+.5*S(t+a),z-2.6),(.9,1.4,.9),eye('frost',.6),0)
    s.both(ant);s.ell((0,9,z),(8.6,7.6,7),b,1.);s.ell((0,0,z+4),(5.8,9.4,6),b,.8);s.ell((0,-8,z+6),(5.6,4.6,5),b,.8);s.ell((0,14,z-1),(10,3.6,6),sn,1.)
    s.both(lambda X,q:(s.ell(X(5.2,7.4,z+6),(2.6,2.4,3),pit,.3),s.ell(X(5.2,7.4,z+7.4),(1.3,1.3,1.4),eye('frost',.85+.15*S(t)),0),s.ell(X(2.4,-7,z+11),(1.1,1.8,2),pit,.2),[s.tube([X(1+i*1.7,-11,z+8),X(1+i*1.7,-14.4,z+8)],[.9,.3],b,.1,n=3) for i in range(3)]))
def croc_king(s,t,E): # long jaws open over the middle, a crown, ridged plates for a rail
    c=mat('moss',.4,.55,ring=.3,rfreq=2.,bias=-.04);b=mat('bone',.12,.4,bias=.05);g=mat('gold',.2,.5,spec=1.);y=mat('amber' if 'amber' in RP else 'gold',.25,.5,bias=-.06);z=7;rail(s,E,c,2.2,y=4.,wob=.5)
    for i in range(11):x=20+i*5.4;s.both(lambda X,q:(s.tube([X(x,4.4,0),X(x+1,9-(i%2)*1.6,0),X(x+3,10.4-(i%2)*1.6,-1)],[2.2,1.5,.3],c,.4,n=4),s.ell(X(x,-5,0),(2.2,1.6,2),y,.3)))
    s.both(lambda X,q:s.tube([X(E+1,0,0),X(E+10,-3+S(t),0),X(E+17,2+2*S(t),0),X(E+16,9+2*S(t),0)],[3.8,3.,2.,.3],c,.6))
    s.ell((0,7,z),(13,7.4,7),c,1.);s.ell((0,3,z+7),(8.6,5,7),c,1.);s.ell((0,1,z+12),(7,3.6,4),c,.8);s.ell((0,-3.4,z+6),(8,3.2,7),mat('gore',.1,.3,bias=.04),.3);s.ell((0,-9.4+S(t),z+6),(8.6,3.6,7),y,.7)
    s.both(lambda X,q:(s.ell(X(7.6,12.6,z+4),(3.4,3.2,3),c,.6),s.ell(X(7.8,12.6,z+7),(1.9,1.7,1.4),eye('gold',.8+.12*S(t)),0),s.ell(X(7.8,12.6,z+8.4),(.5,1.6,.6),pit,0),s.ell(X(2.6,3.4,z+16),(1.1,.9,.8),pit,.1),[s.tube([X(1.6+i*2.3,-.8,z+13-i*1.5),X(1.8+i*2.4,-5.4+(i%2)*1.4,z+13.4-i*1.5)],[1.2,.25],b,.1,n=3) for i in range(4)],[s.tube([X(2.6+i*2.2,-7.4+S(t),z+11-i),X(2.6+i*2.2,-3.8+S(t),z+11-i)],[1.,.2],b,.1,n=3) for i in range(3)]))
    s.tube([(-8,15,z+1),(0,16.4,z+3),(8,15,z+1)],[1.7,1.9,1.7],g,.3);[s.tube([(x,16,z+2),(x*1.15,22+(3-abs(x)*.4),z+1)],[1.6,.3],g,.3,n=3) for x in(-7,-3.5,0,3.5,7)];s.ell((0,16.8,z+5),(1.6,1.6,1.3),eye('venom',.8),0)
def tyrant_rex(s,t,E): # the great head in profile, twice: they roar away from each other; ribs for a rail
    c=mat('rust' if 'rust' in RP else 'chitin',.45,.6,ring=.2,rfreq=2.,bias=-.10);b=mat('bone',.2,.45);g=mat('gore',.1,.3,bias=.05);z=6;rail(s,E,b,1.7,wob=.5)
    for i in range(8):x=38+i*4.8;s.both(lambda X,q:(s.tube([X(x,4,0),X(x+2,9,1),X(x+6,11,0)],[1.7,1.2,.3],b,.3,n=5),s.tube([X(x,-4,0),X(x+2,-8,1),X(x+6,-10,0)],[1.5,1.1,.3],b,.3,n=5)))
    def head(X,q):
        j=1.4*S(t);s.ell(X(8,7,z),(10.5,9,7),c,1.);s.ell(X(20,9,z+1),(10,6.4,6),c,.9);s.ell(X(29,8,z+1),(5.4,5.2,5),c,.7);s.tube([X(5,-5-j*.4,z),X(18,-9-j,z+1),X(28,-9.6-j*1.4,z+1)],[4.6,3.8,2.6],c,.7,n=9);s.tri(X(10,2,z+3),X(29,2.6,z+3),X(18,-6-j,z+3),g,.4,.8)
        for i in range(6):s.tube([X(14+i*3.4,3.6,z+5),X(14.6+i*3.4,-1.4+(i%2)*1.6,z+5)],[1.3,.25],b,.1,n=3)
        for i in range(5):s.tube([X(14+i*3.4,-6.4-j-i*.2,z+4),X(14.4+i*3.4,-2.6-j+(i%2),z+4)],[1.,.2],b,.1,n=3)
        s.ell(X(12.4,11,z+6),(2.4,1.9,1.4),eye('fire',.85+.1*S(t)),0);s.ell(X(12.4,11,z+7.4),(.55,1.6,.5),pit,0);s.tube([X(8,14,z+4),X(13,14.6,z+5),X(17,12.6,z+4)],[1.9,2.2,1.2],c,.6);s.ell(X(31,10,z+5),(.9,1,.7),pit,0);[s.tube([X(3+i*4.4,14.4-i*.4,z),X(1+i*4.4,19-i,z-1)],[1.7,.3],b,.3,n=3) for i in range(3)]
    s.both(head)
def megalodon(s,t,E): # the open mouth from in front, two rows of teeth; fins cut the bar like water
    c=mat('frost',.35,.55,bias=-.34);w=mat('silk',.2,.5,bias=.02);b=mat('bone',.12,.4,bias=.08);g=mat('gore',.1,.3,bias=.02);z=6;rail(s,E,c,1.9,wob=.5)
    for i,x in enumerate((34,50,66)):d=S(t+i)*1.1;s.both(lambda X,q:(s.tri(X(x-6,3,1),X(x+7,3,1),X(x+8,15-i*2+d,0),c,1.1,1.2),s.ell(X(x,3.6,2),(8,1.3,2),mat('silk',.1,bias=.2),.3)))
    s.both(lambda X,q:(s.tube([X(E,0,0),X(E+9,2,0),X(E+15,12+2*S(t),0)],[2.2,1.8,.3],c,.5),s.tube([X(E+4,1,0),X(E+12,-6-S(t),0)],[1.6,.3],c,.5)))
    s.ell((0,12,z-2),(17,9,8),c,1.);s.ell((0,16,z+3),(9,5.6,6),c,.9);s.ell((0,-7-S(t),z-2),(14.6,6.4,7),w,.9);s.ell((0,1.6,z+4),(12.6,8.4-.6*S(t),5),mat('pit',0),.1);s.ell((0,-.4,z+2),(9,5,5),g,.4)
    for i in range(9):
        a=(i-4)/4.6;x=13*np.sin(a*1.35);y=9.4-3.4*abs(a)**2;s.tube([(x,y,z+7.4),(x*.96,y-5.6+abs(a)*1.4,z+8.6)],[1.75,.25],b,.1,n=4)
        yb=-6.8-S(t)+2.6*abs(a)**2;s.tube([(x*.94,yb,z+6),(x*.9,yb+4.4-abs(a),z+7.4)],[1.5,.25],b,.1,n=4)
    s.both(lambda X,q:(s.ell(X(13.4,13.6,z+4),(1.9,1.9,1.4),mat('pit',0,spec=1.6),0),s.ell(X(12.9,14.3,z+5.4),(.55,.55,.4),eye('frost',.8),0),s.tube([X(7,19,z+3),X(14,17.6,z+2)],[.6,.3],g,.1,n=4),s.ell(X(2.6,15.6,z+8.4),(1,.7,.7),mat('pit',0),0)))
    s.tri((-4,20,z-2),(5,20,z-2),(3,30,z-4),c,1.2,1.2)
def kraken(s,t,E): # an eye in a hood, and arms that hold the bar from both ends
    c=mat('blood',.35,.6,bias=-.06);k=mat('silk',.1,.4,bias=.04);z=6;rail(s,E,c,1.8,wob=.7)
    for i in range(3):
        def arm(X,q,i=i):
            p=[(10+i*3,-2-i*2,z-2),(24+i*9,(-9,9,-8)[i]+S(t+i),2),(36+i*11,(6,-7,8)[i],3),(48+i*11,(-7,8,-6)[i]+S(t+i*2),2),(58+i*9,(9,-9,9)[i],1),(63+i*8,(14,-15,13)[i]+1.6*S(t+i),0)];s.tube([X(*v) for v in p],[5.4-i*.8,4.4-i*.6,3.6-i*.4,2.8,1.8,.4],c,.8,n=26)
            for u in range(1,5):x,y,zz=p[u];s.ell(X(x-3,y-1.4*np.sign(y),zz+3.2),(1.5-.18*u,1.3-.16*u,.8),k,0)
        s.both(arm)
    s.ell((0,15,z-1),(12.4,13,9),c,1.2);s.ell((0,24,z-3),(8,6,6),c,1.);s.ell((0,4,z+1),(13.4,7,8),c,1.);s.both(lambda X,q:(s.tri(X(9,20,z-3),X(19,24+S(t),z-4),X(11,11,z-3),c,.9,1.),s.ell(X(7,6.4,z+7.4),(4.4,3.5,2.6),eye('gold',.7+.15*S(t)),.1),s.ell(X(7,6.4,z+9.8),(3.,.75,.7),pit,0),s.tube([X(2.6,8.4,z+8.4),X(7,11,z+9),X(12,9.4,z+7)],[1.2,1.7,1.],c,.4,n=6),[s.ell(X(3+i*3.2,17+i*2.6,z+7-i),(1.5,1.7,1),mat('blood',.2,bias=.12),.2) for i in range(3)]))
    s.tube([(0,1.4,z+9),(0,-3.4-S(t)*.6,z+11)],[2.7,.4],mat('pit',.1,.4,spec=1.4,bias=.16),.2,n=5);s.both(lambda X,q:s.tube([X(2+0,-2,z+6),X(5,-9,z+6),X(3.4+S(t),-14,z+6)],[2.4,1.6,.4],c,.5,n=7))
NF=8
def frame(a):
    n,k=a;s=Sculpt();globals()[n](s,k*2*np.pi/NF,E_[n]);o,z=s.render();E=E_[n];h=4 if E<110 else 5;y0=44-h//2;w=o[y0:y0+h,160-E:160+E];zz=z[y0:y0+h,160-E:160+E];w[zz<4.5]=0;return o
RP.update(clay=H('24140c 3e2616 5c3c24 7c5636 9c724a bc9264 d8b688 f0dcb8'),illf=H('23262a 3c4246 5c6468 7e888a 9ea8a6 bcc4c0 d8dcd6 f2f4f0'),blkb=H('08070c 13111a 221e2c 342e42 4a425c 675d7c 8e84a4 c4bcd4')) if 'illf' not in RP else None
def ill_face(s,z,t,y=2,k=1.,e='gore',beard=False):
    f=mat('illf',.12,.5);s.tube([(0,y+8*k,z),(0,y-5*k,z)],[8.4*k,7.2*k],f,.5,n=8);s.ell((0,y-1.6*k,z+8*k),(2.*k,4.2*k,2.4*k),mat('illf',.1,.5,bias=-.08),.3)
    s.tube([(-7*k,y+4.6*k,z+6.4*k),(0,y+3.6*k,z+8.4*k),(7*k,y+4.6*k,z+6.4*k)],[1.5*k,1.7*k,1.5*k],pit,.3,n=8)
    s.both(lambda X,q:(s.ell(X(3.8*k,y+1.4*k,z+7.4*k),(1.9*k,1.2*k,1),pit,.1),s.ell(X(3.6*k,y+1.4*k,z+8.2*k),(1.1*k,.9*k,.8),eye(e,.8+.15*S(t)),0)));s.tube([(-3*k,y-7.4*k,z+7*k),(0,y-6.8*k,z+7.6*k),(3*k,y-7.4*k,z+7*k)],[.7*k,.8*k,.7*k],pit,.1,n=5)
def flags(s,E,t,trim='gore'):
    w=mat('clay',.25,.5);b=mat('blkb',.4,.6);rail(s,E,mat('iron',.3,.5,bias=-.04),1.4)
    for i in range(3):
        x=E-6-i*17;h=[13,10,12][i]
        for q in(-1,1):
            s.tube([(q*x,-5,-2),(q*x,12+i,-2)],[1.1,1.],w,.2,n=6);[s.tube([(q*(x-1-j*2.2),9+i,-1),(q*(x-1-j*2.2)+.8*S(t+j*.6+i),9+i-h*(1-.1*(j%2)),-1+S(t+j*.8+i)*.8)],[1.5,1.2],b,.5,n=8) for j in range(4)];s.ell((q*(x-4.4),4+i,.8),(1.9,1.8,.6),mat('illf',.1,.4),.1);s.ell((q*x,13.4+i,-2),(1.4,2.,1.4),mat('gold',.1,.4),.1)
def axe_captain(s,t,E): # horns, a helm, two crossed axes
    flags(s,E,t);ir=mat('iron',.2,.5,spec=.9);w=mat('clay',.25,.5)
    for q in(-1,1):s.tube([(q*-16,-15,0),(q*15,17,2)],[1.3,1.4],w,.3);s.tri((q*10,10,4),(q*25,9,3),(q*20,24,3),ir,1.6,.8);s.tri((q*10,10,4),(q*20,24,3),(q*9,20,3),ir,1.6,.8)
    ill_face(s,8,t);s.tube([(-9.4,9.6,8),(0,10.6,12),(9.4,9.6,8)],[3.4,3.8,3.4],ir,.3);s.tube([(0,13,8),(0,15,6)],[7,4],ir,.3,n=6);s.both(lambda X,q:s.tube([X(8,11,8),X(15,12,7),X(18,19,6),X(16,24,6)],[2.4,2.1,1.5,.3],mat('bone',.15,.4),.3))
def crow_captain(s,t,E): # a broad hat, a bone beak, three crows on the bar
    flags(s,E,t);b=mat('blkb',.4,.6);bn=mat('bone',.15,.4);ill_face(s,6,t);s.tube([(0,0,14),(0,-4,19),(0,-10,21)],[3.4,2.6,.5],bn,.3,n=10);s.tube([(-17,10+S(t)*.4,6),(0,8.6,11),(17,10-S(t)*.4,6)],[1.9,3.,1.9],b,.4);s.tube([(0,11,6),(0,19,5),(3,24,4)],[8,6.4,2.],b,.6);s.tube([(-7.4,12,9),(0,11.4,13),(7.4,12,9)],[1.3,1.4,1.3],mat('gore',.1,.4),.1)
    for x,g in((-29,0),(31,1.6),(-46,3)):
        y=8+.6*S(t+g);s.ell((x,y,0),(5,3.8,3.4),b,.6);s.ell((x+4*(1 if x<0 else -1),y+4,1),(2.8,2.6,2.6),b,.4);d=1 if x<0 else -1;s.tube([(x+6*d,y+4,1),(x+10*d,y+3,1)],[1.2,.2],bn,.1,n=4);s.ell((x+4.6*d,y+4.8,3.2),(.7,.7,.6),eye('gore',.9),0);s.tube([(x-3*d,y,0),(x-10*d,y-1+S(t*2+g),-1)],[2.4,.6],b,.4,n=5)
def noose_captain(s,t,E): # a sack for a face, ropes along the bar
    r=mat('bone',.25,.5,ring=.4,rfreq=2.2,bias=-.12);sk=mat('clay',.4,.6,bias=.04);rail(s,E,r,1.6,wob=.5)
    for i,x in enumerate((24,38,52)):
        for q in(-1,1):a=.5*S(t+i+q);s.tube([(q*x,4,0),(q*(x+a),-7,0)],[1.,1.],r,.1,n=6);[s.tube([(q*(x+a)+3.4*C(u),-11+4*S(u),0),(q*(x+a)+3.4*C(u+.7),-11+4*S(u+.7),0)],[1.,1.],r,.1,n=4) for u in np.arange(0,6.3,.63)]
    s.tube([(0,13,8),(0,-6,8)],[8.6,9.4],sk,1.,n=9);s.tube([(-9,-9,8),(0,-11,14),(9,-9,8)],[2.,2.2,2.],r,.2);s.tube([(0,14,8),(2,20,6),(-3,23,5)],[5.,2.6,3.4],sk,.8,n=8);s.both(lambda X,q:(s.ell(X(4.,3,15),(2.6,2.2,1.6),pit,.3),s.ell(X(4.,3,16.4),(1.2,1.2,.8),eye('fire',.85+.15*S(t)),0)));[s.tube([(x-1.2,-3.4,17),(x+1.2,-1.4,17)],[.5,.5],pit,.1,n=3) for x in(-4,-2,0,2,4)];s.ell((0,-.6,16.6),(1.7,3.2,1.8),mat('illf',.1,.4),.2)
def siegebreaker(s,t,E): # the beast's head under its plate, chains for a rail, legs that are not a ravager's
    h=mat('clay',.45,.6,bias=-.12);ir=mat('iron',.25,.5,spec=.9);b=mat('bone',.2,.4)
    for i in range(12):
        for q in(-1,1):x=q*(18+i*4.8);s.tube([(x-1.8,3.6,0),(x+1.8,4.2,0)],[1.7 if i%2 else 1.1]*2,ir,.1,n=5);s.tube([(x-1.8,-4,0),(x+1.8,-3.6,0)],[1.1 if i%2 else 1.7]*2,ir,.1,n=5)
    legs(s,[(12,6,30,22,44,10),(12,0,28,-14,46,-19)],mat('blkb',.3,.5),t);d=mat('illf',.35,.6,bias=-.16);s.ell((0,5,6),(15,12,8),d,1.2);s.ell((0,-3,11),(12,6,7),d,1.);s.ell((0,-8,13),(9.6,4.2,5),pit,.2);s.ell((0,-13.4+S(t),12),(10.6,3.4,7),d,.6);s.tube([(0,8,14),(0,-1,20)],[2.6,4.],d,.5,n=8);s.tube([(-14,14,8),(0,16.4,13),(14,14,8)],[3.6,4.2,3.6],ir,.4);s.tube([(0,18,13),(0,27,12)],[2.6,.4],ir,.2,n=6);s.tube([(-12,9.6,14),(0,7.4,18),(12,9.6,14)],[2.,2.4,2.],mat('blkb',.2,.4),.4)
    s.both(lambda X,q:(s.ell(X(7.4,5,15.4),(2.6,1.9,1.6),pit,.2),s.ell(X(7.2,5,17),(1.7,1.2,1.1),eye('gore',.95+.15*S(t)),0),s.tube([X(13,12,6),X(23,14,6),X(27,22,5),X(23,28,5)],[4,3.2,2.2,.4],b,.5),[s.tube([X(1.6+i*2.5,-4.6,21-i),X(1.6+i*2.5,-9.4+(i%2)*1.6,21-i)],[1.3,.3],b,.1,n=3) for i in range(4)],[s.tube([X(2.8+i*2.8,-11.4+S(t),21-i),X(2.8+i*2.8,-7.8+S(t),21-i)],[1.2,.3],b,.1,n=3) for i in range(3)],s.tube([X(8.6,-12,17),X(10,-3,17)],[1.8,.4],b,.2,n=5)))
def chained_king(s,t,E): # an old grey face under a crown that has grown in, chains to both ends, legs folded behind
    ir=mat('iron',.25,.5,spec=.9);g=mat('gold',.2,.5,spec=1.);b=mat('silk',.4,.6,bias=-.04);bk=mat('blkb',.35,.6)
    for i in range(14):
        for q in(-1,1):x=q*(15+i*4.6);y=1.2*S(t*.5+i*.5);s.tube([(x-1.8,4+y,2),(x+1.8,4.4+y,2)],[1.8 if i%2 else 1.1]*2,ir,.1,n=5)
    rail(s,E,bk,1.3);legs(s,[(9,8,27,26,46,20),(10,3,32,15,58,-14),(9,-4,24,-13,38,-20)],bk,t);ill_face(s,9,t,y=3,k=1.12)
    for x in(-6,-3,0,3,6):s.tube([(x,-6,14),(x*.9,-13,13),(x*.6+S(t+x),-20+abs(x)*.7,11)],[2.6,2.2,.6],b,.7,n=9)
    s.both(lambda X,q:(s.ell(X(2,9.6,18),(.9,.8,.7),eye('gore',.8),0),s.tube([X(3.,-4.6,18),X(3.6,-9.4,17)],[1.1,.2],mat('blkb',.1,.4,bias=.1),.1,n=4)));s.tube([(-10.4,11.4,13),(0,12.6,20),(10.4,11.4,13)],[2.6,3.,2.6],g,.3)
    for x in(-9.6,-4.8,0,4.8,9.6):s.tube([(x,12,19-abs(x)*.5),(x*1.14,23+(9-abs(x))*.5,18-abs(x)*.5)],[2.1,.5],g,.2,n=5)
    s.ell((0,13,23),(1.8,1.8,1.2),eye('gore',.85),0)
def keeper(s,t,E): # a round window with a light that turns, a red and white tower for a rail
    r=mat('crimson',.3,.5,bias=-.04);w=mat('silk',.3,.5,bias=.04);ir=mat('iron',.25,.5,spec=.9);g=mat('gold',.2,.5,spec=1.);z=6
    for i in range(9):
        for q in(-1,1):s.tube([(q*(14+i*7),0,-2),(q*(20.6+i*7),0,-2)],[4.6-i*.28]*2,r if i%2 else w,.3,n=5)
    s.both(lambda X,q:(s.tube([X(E,-6,0),X(E,8,0)],[1.4,1.4],ir,.2,n=5),s.ell(X(E,10,1),(2.6,2.6,2.6),eye('fire',.8+.2*S(t+q)),0)))
    s.ell((0,4,z),(16,15,7),ir,.4);s.ell((0,4,z+3),(13,12.4,6),g,.4);s.ell((0,4,z+8),(9.6,9.4,2.4),pit,.1);s.ell((5.4*S(t),4,z+10),(4.6,6.4,1.6),eye('fire',.95),0);s.ell((5.4*S(t),4,z+11.6),(1.4,4.6,.8),pit,0)
    for x in(-6.4,0,6.4):s.tube([(x,-7+abs(x)*.3,z+11),(x,15-abs(x)*.3,z+11)],[.8,.8],ir,.1,n=6)
    s.tube([(-14,17,z),(0,20,z+2),(14,17,z)],[2.8,3.4,2.8],r,.3);s.tube([(-8,21,z),(8,21,z)],[2.6,2.6],r,.3,n=5);s.tube([(0,22,z),(0,31,z)],[1.6,.5],ir,.2,n=6)
def wreckback(s,t,E): # two claws hold the bar, planks between, a mast in the middle
    c=mat('rust',.35,.5,bias=-.06);w=mat('clay',.35,.5);b=mat('bone',.15,.4,bias=.06);z=5
    for i in range(11):
        for q in(-1,1):s.tube([(q*(16+i*6.2),3.6+(i%3)*.5,-1),(q*(22+i*6.2),3.4+(i%2)*.7,-1)],[1.8,1.7],w,.4,n=5);s.tube([(q*(16+i*6.2),-3.8,-1),(q*(22+i*6.2),-4.2+(i%2)*.6,-1)],[1.8,1.7],w,.4,n=5)
    j=2.4*S(t)
    s.both(lambda X,q:(s.ell(X(E+1,0,2),(10,8.4,6),c,.9),s.tube([X(E+5,5,2),X(E+14,12+j,2),X(E+20,6+j*.6,2)],[5,4,.8],c,.6),s.tube([X(E+5,-4,2),X(E+14,-9-j,2),X(E+19,-3-j*.6,2)],[4,3,.7],c,.6),s.ell(X(E-2,3,7),(1.8,1.8,1),b,.3)))
    legs(s,[(10,2,26,18,40,-12),(10,0,34,10,54,-18)],c,t);s.ell((0,2,z),(16,10,8),c,1.);s.ell((0,-3,z+5),(12,5.6,6),c,.8);s.both(lambda X,q:(s.tube([X(6,8,z+4),X(8,15+S(t+q),z+6)],[1.8,1.6],c,.3),s.ell(X(8,18+S(t+q),z+6),(3.2,3,3),c,.4),s.ell(X(8,18.4+S(t+q),z+8.6),(2,1.7,1),eye('fire',.9),0),s.tube([X(3,-6,z+9),X(5,-13+S(t),z+9)],[1.8,.5],b,.2,n=5),s.tube([X(8,-5,z+8),X(10,-10-S(t),z+8)],[1.6,.5],b,.2,n=5)))
    s.tube([(0,8,z-4),(1,36,z-5)],[2.,1.4],w,.3);s.tube([(-12,27,z-4),(13,28.5,z-4)],[1.2,1.2],w,.3);[s.tube([(x,27,z-4),(x+S(t+x*.2),17-(x%3),z-3)],[2.2,1.8],mat('silk',.35,.6,bias=-.2),.6,n=7) for x in(-9,-5.4,4.4,8)]
def fateweaver(s,t,E): # six slits in a white mask, spindles for a crown, eight black legs that hold her own thread
    bk=mat('blkb',.35,.6);b=mat('bone',.15,.4,bias=.06);g=mat('gold',.2,.5,spec=1.);si=mat('silk',.3,.6);z=8
    for q in(-1,1):
        for y in(5,-5):s.tube([(q*x,y+1.4*S(x*.12+t+(y>0)),0) for x in np.linspace(14,E+4,14)],[1.]*14,si,.3,n=14)
        for i in range(8):x=q*(26+i*11);s.tube([(x,5,0),(x+q*3,-5,0)],[.6,.6],si,.1,n=5)
    legs(s,[(9,10,24,34,40,8),(10,8,42,30,64,7),(10,2,36,-16,56,-22),(10,6,62,24,88,6)],bk,t,g,2.6);s.both(lambda X,q:(s.ell(X(E+4,0,2),(6,9,5),si,1.),s.tube([X(E+4,9,2),X(E+4,16,2)],[1.2,.6],mat('clay',.2),.2,n=5),s.tube([X(E+4,-9,2),X(E+4,-16,2)],[1.2,.6],mat('clay',.2),.2,n=5)))
    s.ell((0,6,z-3),(14,17,7),bk,1.);s.tube([(0,17,z+4),(0,-11,z+6)],[11,5.4],b,.4,n=12)
    for i,(y,h) in enumerate(((9,4.6),(5.6,3.6),(1.4,2.6))):s.both(lambda X,q:(s.ell(X(3.+i*1.9,y+2,z+12.4-i*.8),(1.05,h*.62,1.2),pit,0),s.ell(X(3.+i*1.9,y+2,z+13.6-i*.8),(.6,h*.46,.7),eye('gore',.85+.2*S(t+i)),0)))
    s.tube([(-11.6,18.4,z+6),(0,20,z+12),(11.6,18.4,z+6)],[2.4,2.8,2.4],g,.3)
    for i,x in enumerate((-9,-4.5,0,4.5,9)):h=33-abs(x)*.9;s.tube([(x,19,z+8-abs(x)*.3),(x*1.2,h,z+6)],[1.1,.8],mat('clay',.2),.2,n=6);s.ell((x*1.1,(19+h)/2+1,z+8-abs(x)*.3),(2.1,3.8,2.1),mat(('crimson','silk','gold','silk','crimson')[i],.3,.5),.5)
def bar(n,po=None):
    fr=list((po.map if po else map)(frame,[(n,k) for k in range(NF)]));E=E_[n];h=4 if E<110 else 5;y0=44-h//2;r=RP[FILL[n]];F=np.zeros((84,320,4),np.uint8);b=np.zeros_like(F);bd={4:[6,5,4,3],5:[5,6,5,4,3]}[h]
    for k,q in enumerate(bd):F[y0+k,160-E:160+E]=np.r_[r[q],255]
    rs=np.random.default_rng(len(n))
    x=160-E
    while x<160+E-6:l=rs.integers(3,9);y=rs.integers(1,h);F[y0+y,x:x+l,:3]=r[bd[y]+(1 if rs.random()<.55 else -1)];x+=l+rs.integers(1,5)
    b[y0:y0+h,160-E:160+E]=(13,9,18,255);b[y0,160-E:160+E]=(5,3,8,255);b[y0+h-1,160-E:160+E]=(26,20,34,255)
    os.makedirs(G,exist_ok=True);Image.fromarray(np.vstack(fr+[F,b])).save(G+n+'.png');return fr,F,b
if __name__=='__main__':
    N=[a for a in sys.argv[1:]] or list(E_);Z=3;B=[]
    with PE(2) as po:
        for n in N:B.append(bar(n,po))
    np.save('/tmp/frames.npy',np.array([[np.vstack(fr)] for fr,_,_ in B]));S_=Image.new('RGB',(320*Z*2,(len(N)+1)//2*88*Z),(92,112,128))
    for i,(fr,F,b) in enumerate(B):
        E=E_[N[i]];L=Image.fromarray(b);L.alpha_composite(Image.fromarray(F).crop((160-E,0,160+int(E*.62),84)),(160-E,0));L.alpha_composite(Image.fromarray(fr[0]));q=L.resize((320*Z,84*Z),Image.NEAREST);S_.paste(q,(i%2*320*Z,i//2*88*Z),q)
    S_.save('/tmp/b4.png')
