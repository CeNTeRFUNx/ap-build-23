from bosses import *
import json
sys.path.insert(0,'/home/claude/work/v3')
c45=np.sqrt(.5);UTI='/home/claude/ref/tex_unused-textures/items/';PPI='/home/claude/ref/packs/PixelPerfectionCE/assets/minecraft/textures/item/'
class Ax: # weapon axis: t along the shaft, s to the side, z to the viewer
    def __init__(a,k=1.,gt=0):a.s=Sculpt();a.k=k;a.g=gt
    def p(a,t,s=0,z=0):t=(t-a.g)*a.k;s=s*a.k;return((t+s*-1)*c45,(t+s)*c45,z*a.k)
    def tube(a,P,r,m,k=.5,**q):a.s.tube([a.p(*x) for x in P],np.array(r)*a.k,m,k*a.k,**q);return a
    def ball(a,c,r,m,k=0,op=0,rz=None):a.s.ell(a.p(*c),(r*a.k,r*a.k,(rz or r)*a.k),m,k*a.k,op);return a
    def plate(a,P,m,th=1.,edge=None): # blade from an outline: triangle fan with a ridge
        c=np.mean(np.array([x[:2] for x in P]),0)
        for x,y in zip(P,P[1:]+P[:1]):a.s.tri(a.p(c[0],c[1],th*.9),a.p(x[0],x[1],0),a.p(y[0],y[1],0),m,th*.45*a.k,.3*a.k)
        return a
    def cry(a,P,Q,r,m,n=5):a.s.cry(a.p(*P),a.p(*Q),r*a.k,m,n);return a
wood=mat('wood',.25,.8,ring=.25,rfreq=1.5);bone=mat('bone',.22,.6,crack=.5);chi=mat('chitin',.2,.5,spec=.45,bias=-.10,gain=.9);iron=mat('iron',.12,.6,spec=.9,bias=.05);gold=mat('gold',.1,.6,spec=.9);roy=mat('royal',.2,.5,spec=.6,bias=-.08);blk=mat('black',.15,.6,spec=.7,bias=.05);silk=mat('silk',.2,.8,ring=.4,rfreq=2.6);teal=mat('teal',.1,.5,spec=.8);blood=mat('blood',.1,.5,spec=.7,bias=.08);amb=mat('amber',.1,.5,spec=.9);ste=mat('iron',.05,.6,spec=1.,bias=.22)
vio=mat('vio',0,spec=.8,glow=1,bias=.12);ven=mat('venom',.05,spec=.8,glow=1,bias=.10);gor=eye('gore',.6)
def wrap(a,t0,t1,n,m=silk,r=1.5):
    for t in np.linspace(t0,t1,n):a.tube([(t,-1.3,.9),(t+1.,1.3,.9)],[.62,.62],m,.1)
lac=mat('black',.10,.5,spec=1.1,bias=.10);edge=mat('amber',.06,.5,spec=.9,bias=.02);gla=mat('crimson',.05,.4,spec=1.1,bias=-.06);bra=mat('gold',.18,.6,spec=.7,bias=-.10);grn=mat('moss',.2,.6);tel=mat('teal',.15,.6,ring=.4,rfreq=2.6);cloth=mat('gore',.25,.6,bias=-.06);sto=mat('stone',.35,.5,crack=.6,bias=-.05)
def w_sword(a): # a stag beetle's jaw, hooked
    a.tube([(-12,0),(1,0)],[1.3,1.4],blk);wrap(a,-10,-1,5,edge);a.ball((-13,0),2.1,lac);a.ball((-13,0,1.8),.9,gor)
    a.tube([(2,0,0),(10,-3.4,0),(20,-4.6,0),(29,-.6,0),(33,7.4,0),(29,14,0)],[3.6,3.5,3.7,3.7,2.6,.3],lac,.7,n=20,flat=1.7);a.tube([(5,1.6,.6),(12,-.4,.8),(20,-1.2,.8),(26,1.6,.8),(29.4,7,.6)],[.9,1.5,1.7,1.5,.4],edge,.3,n=16)
    for t,s_,l in((11,.4,5.),(19,-.6,6.4),(26,3,4.)):a.tube([(t,s_,0),(t+1.4,s_+l*.6,0),(t+4.2,s_+l,0)],[1.7,1.2,.2],edge,.5)
    a.tube([(3.4,-7.,.4),(1.4,-4,.9),(2,0,1.4),(1.4,4,.9),(4.4,7.4,.4)],[.3,1.6,2.3,1.6,.3],lac,.6);a.ball((2,0,2.8),1.5,edge)
def w_dagger(a): # two fangs still joined to the gland
    a.tube([(-11,0),(1,0)],[1.5,1.6],grn);wrap(a,-9,-1,4,mat('leaf' if 'leaf' in RP else 'moss',.1,bias=.12));a.ball((-12,0),1.9,bone);a.ball((4,0,0),4.4,mat('venom',.25,.5,spec=.9,bias=-.14));[a.ball((4+x,s_,3.4),r,ven) for x,s_,r in((-1,-1.6,1.1),(1.4,1.2,1.4),(-.6,2.6,.8))]
    for q in(-1,1):a.tube([(6,q*2.6,.4),(13,q*6.2,.4),(21,q*5.4,.4),(28,q*1.2,.2)],[2.6,2.3,1.6,.25],bone,.6,n=14);a.tube([(9,q*4.2,2.4),(15,q*5.6,2.),(21,q*4.8,1.4)],[.4,.7,.2],ven,.1);a.ball((29.6,q*.8,0),.8,ven)
def w_pick(a): # mandibles
    a.tube([(-12,0),(26,0)],[1.25,1.4],blk);wrap(a,-10,-3,4,edge);a.tube([(9,-20,0),(19,-15,0),(26,-6,.4),(27,0,.6),(26,6,.4),(19,15,0),(9,20,0)],[.3,2.0,3.0,3.4,3.0,2.0,.3],lac,.7,n=22);a.tube([(11,-18.4,1),(18,-13,1.8),(23,-5,2.2)],[.2,1.0,.8],edge,.2);a.tube([(11,18.4,1),(18,13,1.8),(23,5,2.2)],[.2,1.0,.8],edge,.2)
    a.ball((26.4,0,2.4),2.4,edge);a.ball((26.4,0,4.4),1.,gor);[a.tube([(20,q*13,0),(23.6,q*16,0)],[1.3,.2],edge,.3) for q in(-1,1)];wrap(a,20,23,3,edge)
def w_axe(a): # a wing case, sharpened
    a.tube([(-12,0),(30,0)],[1.25,1.45],blk);wrap(a,-10,-3,4,edge);a.plate([(15,1),(22,2),(31,1),(35,8),(33,17),(24,21),(14,18),(10,10)],lac,2.);a.tube([(35,8,0),(33,17,.3),(24,21,.3),(14,18,.3),(9.6,9.4,0)],[.4,1.4,1.7,1.4,.3],edge,.3);[a.tube([(23,3,2.),(20+k*5,16,1.)],[.7,.3],edge,.1) for k in(-1,0,1)]
    a.tube([(24,-1,0),(27,-8,0),(33,-11,0)],[2.6,2.,.25],lac,.6);a.tube([(18,-1,0),(17,-6,0)],[1.7,.3],lac,.5);a.ball((23,.6,2.4),2.2,edge);a.ball((23,.6,4.2),.95,gor)
def w_shovel(a): # the back shield
    a.tube([(-12,0),(18,0)],[1.25,1.4],blk);wrap(a,-10,-3,4,edge);a.plate([(15,-3),(17,-8),(25,-9),(33,-5),(37,0),(33,5),(25,9),(17,8),(15,3)],lac,2.2);a.tube([(16,0,2),(35,0,1.2)],[.8,.4],edge,.2);a.tube([(17,-8,.3),(25,-9,.3),(33,-5,.3),(37,0,.3),(33,5,.3),(25,9,.3),(17,8,.3)],[.4,1.,1.1,.9,1.1,1.,.4],edge,.3,n=20);[a.tube([(20,q*1.4,1.8),(26,q*6.6,1.)],[.6,.3],edge,.1) for q in(-1,1)];a.tube([(14,-6,.4),(16,0,1.4),(14,6,.4)],[.3,2.2,.3],blk,.5)
def w_scythe(a):
    a.tube([(-18,0),(-4,1.4),(12,-.6),(31,0)],[1.1,1.3,1.4,1.5],blk);wrap(a,-10,-3,4,bone);a.ball((-19,0),1.9,bone);a.tube([(27,-6,0),(33,4,0),(32,16,0),(24,27,0),(10,33,0)],[2.6,3.9,3.9,2.8,.3],ste,.9,n=16,flat=2.2);a.tube([(26.6,2,1.2),(26.6,14,1.4),(20,23.6,1.2),(10,31,.6)],[1.1,1.4,1.2,.3],blood,.5,n=14)
    [a.tube([(26-k*2,-1.4,1),(20-k*3,-6-k*2,1),(12-k*4,-7-k*2.4,.6)],[1.2,1.7,.3],cloth,.3) for k in range(3)];a.ball((29.6,-1,1.6),3.9,bone);[a.ball((30.6+q*0+(-1.2),-1+q*1.6,5.),1.05,mat('pit',0),0,1) for q in(-1,1)];[a.ball((29.6,-1+q*1.6,4.2),.6,gor) for q in(-1,1)];a.tube([(32,-3,0),(37,-7,0),(42,-6,0)],[2,1.4,.3],bone,.6);a.tube([(28,-4,0),(29,-10,0),(34,-13,0)],[1.7,1.2,.25],bone,.6)
def w_lance(a): # a spine that ends in a drill
    a.tube([(-22,0),(16,0)],[1.0,1.3],bone);[a.ball((t,0,.2),2.0+.03*(t+20),bone,.5) for t in np.arange(-20,15,4.4)];[a.tube([(t+1,q*1.6,.2),(t-1.4,q*(4.2+.06*(t+20)),.2)],[.8,.2],bone,.3) for t in np.arange(-15,15,4.4) for q in(-1,1)]
    a.tube([(16,0,0),(24,0,0),(48,0,0)],[4.6,4.,.2],mat('silk',.05,.5,spec=.8,bias=.05),.3,n=16)
    for ph in(0,2.1,4.2): # spiral groove
        P=[(17+u*29,np.sin(u*13+ph)*4.5*(1-u),np.cos(u*13+ph)*4.5*(1-u)) for u in np.linspace(0,.94,16)];a.tube(P,[1.1,.8,.25],mat('gore',.05,spec=.6,bias=.05) if ph==0 else bone,.2,n=30)
    for q in(-1,1):a.tube([(16,q*4,0),(12,q*8.4,0),(6,q*9.4,0)],[1.7,1.3,.2],bone,.5)
    [a.tube([(13,0,1),(8-k,-3-k*2.2,1.4),(3-k*2.4,-5-k*2.6,1)],[1.1,1.5,.3],cloth,.3) for k in range(3)];a.ball((14.6,0,1.4),2.6,bone);a.ball((14.6,0,3.6),1.2,gor)
def w_blade(a): # ruby glass, a wave in gold
    a.tube([(-12,0),(2,0)],[1.3,1.45],mat('crimson',.2,.6,ring=.3,rfreq=2.));[a.ball((t,0,.4),1.8,gold,.2) for t in(-11,-6,-1)];a.cry((-13,0,0),(-18,0,0),1.9,gla,5)
    L=[(6,4.2),(12,2.6),(18,4.4),(24,2.6),(30,4.),(36,2.4),(41,2.6),(47,0)];a.plate([(4,-3.6)]+[(t,-w) for t,w in L]+[(t-.01,w) for t,w in L[:-1][::-1]]+[(4,3.6)],gla,2.6);a.tube([(5,0,2.6),(24,0,2.6),(43,0,1.2)],[1.5,1.1,.2],gold,.1);[a.tube([(t,q*(w+.1),.2) for t,w in L],[.5]*4,gold,.05,n=20) for q in(-1,1)]
    for q in(-1,1): # crown guard with spider legs
        a.tube([(3,0,1),(6,q*6,1),(2,q*11,.6),(7,q*14.6,.2)],[2.4,1.9,1.3,.2],gold,.7);a.tube([(2,q*3,1.4),(9,q*8,1),(14,q*7,.4)],[1.3,1.,.2],gold,.4);a.tube([(1,q*3,1.),(-4,q*7,.6),(-8,q*5.6,.2)],[1.2,.9,.2],gold,.4)
    a.ball((3.4,0,2.4),3.2,gold);a.ball((3.4,0,4.8),1.9,eye('gore',.8))
def w_bane(a): # a hammer with a star in it
    a.tube([(-24,0),(30,0)],[1.5,1.8],blk);[a.tube([(t,-1.9,1.),(t+1.6,1.9,1.)],[.7,.7],mat('vio',0,spec=.5,bias=-.10),.1) for t in np.linspace(-18,14,9)];a.cry((-24,0,0),(-31,0,0),2.2,vio,5);a.ball((-23.4,0,0),2.3,gold)
    a.s.box(a.p(28,0,0),(9.*a.k,14.*a.k,6.*a.k),None if 0 else sto,np.pi/4,1.6*a.k,0)
    for q in(-1,1):
        a.s.box(a.p(28,q*11.4,0),(10.4*a.k,2.2*a.k,7.*a.k),gold,np.pi/4,.8*a.k,.2)
        for t,l,r in((28,11,4.2),(22,7,2.8),(34,7,2.8)):a.cry((t,q*13,1.),(t+(t-28)*.4,q*(14+l),1.),r,vio,6)
    a.ball((28,0,5.6),4.8,gold);a.ball((28,0,8.),3.4,eye('vio',.85));a.ball((28,0,11.),1.2,mat('pit',0));a.cry((37,0,0),(46,0,0),2.4,vio,5);[a.tube([(28+x,y,6.4),(28+x*2,y*2.1,6.2)],[.5,.3],vio,.1) for x,y in((3.4,3.4),(-3.4,3.4),(3.4,-3.4),(-3.4,-3.4))]
def w_caster(a,venom=False):
    if not venom: # a crossbow that spins its own string
        a.tube([(-14,-6,0),(-7,-1.4,0),(2,0,0),(25,0,0)],[2.6,2.2,2.3,1.6],wood,.6);wrap(a,-3,1,2,blk);a.tube([(-1,-2,0),(-4,-8,0)],[1.4,1.1],iron,.5);sk=mat('silk',.25,.8,ring=.5,rfreq=2.4,bias=.04)
        a.ball((8,0,2.6),6.6,sk);[a.tube([(8+5.8*C(u),5.8*S(u),2.6+k) for u in np.linspace(0,6.28,9)],[.5]*4,mat('silk',0,bias=.18),.1,n=18) for k in(1.6,3.6)];[a.ball((8,q*6.4,1.),2.2,iron) for q in(-1,1)];a.ball((8,0,8.6),1.6,iron)
        for q in(-1,1):a.tube([(22,q*1,1),(25,q*8,1),(20,q*15,.6),(13,q*18,0)],[2.4,2.,1.5,.3],iron,.6);a.tube([(14,q*17.4,.4),(7,q*6,1.4)],[.55,.55],sk,.1);a.tube([(25,q*8,1),(29,q*10,.6)],[1.,.2],iron,.4)
        a.tube([(24,0,.6),(34,0,.4)],[2.2,1.5],iron,.5);a.ball((34.6,0,.4),2.3,sk);return
    gl=mat('venom',.08,.4,spec=1.4,bias=.02) # brass, glass and something alive
    a.tube([(-5,-2,0),(-8,-8,0),(-12,-13,0)],[2.,2.2,2.5],wood,.7);wrap(a,-9,-8,1,bra);a.tube([(-14,0,0),(-6,0,.4),(4,0,.4)],[3.2,4.6,4.2],bra,.6);a.ball((-14,0,0),3.4,gold);a.ball((11,1,1.),8.,gl);[a.ball((11+x,1+y,8.),r,ven) for x,y,r in((-2,-2,1.7),(2.6,1.4,1.2),(0,4,.9),(3,-3.6,.8))]
    for t in(4,18):a.tube([(t,-7,1),(t+.8,0,6.6),(t,8,1)],[1.2,1.3,1.2],gold,.2)
    a.tube([(18,0,.4),(28,0,.2)],[4.,3.],bra,.4);a.tube([(28,0,.2),(33,0,.2)],[3.,5.],gold,.4);[a.tube([(32,4.6*C(u),4.6*S(u)),(37,5.6*C(u),5.6*S(u))],[1.1,.2],bone,.3) for u in np.linspace(0,5.5,7)];a.ball((33.6,0,.4),3.,ven)
    a.tube([(-8,3,2),(-4,10,2),(6,12.6,1),(16,10,1),(22,4,1)],[1.1]*4,mat('gold',.2,.6,ring=.4,rfreq=2.2,bias=-.12),.2,n=18);a.ball((-10,5,1.4),2.2,bra);a.ball((-10,5,3.4),1.2,ven)
def w_grapple(a): # ship iron and a coil of cord
    a.tube([(-14,0),(6,0)],[1.5,1.7],wood);wrap(a,-11,-5,3,blk);a.ball((-15,0),2.4,iron);a.ball((-1,0,.6),6.2,tel);[a.tube([(-1+6*C(u),6*S(u),k) for u in np.linspace(0,6.28,9)],[.7]*4,mat('teal',0,bias=.10),.1,n=18) for k in(1.4,3.6)];a.ball((-1,0,6.4),1.8,iron)
    a.tube([(6,0),(20,0)],[1.5,1.6],iron);a.ball((8,0,.4),2.7,iron);a.tube([(4,3,1),(10,7.4,1),(15,4,1),(18,1,1)],[.8]*4,tel,.1)
    for q in(-1,1):a.tube([(19,0,0),(27,q*3,0),(30,q*10,0),(23,q*16.4,0),(16,q*15,0)],[1.9,2.3,2.1,1.6,.25],ste,.6,n=16);a.tube([(23,q*16.4,0),(25,q*20,0)],[1.2,.2],ste,.3)
    a.tube([(20,0,1),(30,0,1.4),(38,0,.4)],[1.9,1.7,.2],ste,.6)
WE=dict(chitin_sword=w_sword,fang_dagger=w_dagger,chitin_pickaxe=w_pick,chitin_axe=w_axe,chitin_shovel=w_shovel,reaper_scythe=w_scythe,bone_lance=w_lance,royal_blade=w_blade,colossus_bane=w_bane,web_caster=w_caster,venom_caster=lambda a:w_caster(a,True),silk_grapple=w_grapple)
def draw(fn,n,k=1.,gt=0,off=(0,0),SS=10):a=Ax(k,gt);fn(a);return a.s.render(n,n,n/2+off[0],n/2+off[1],SS,halo=False,cov=.40,lc=1.6)
def icon(n):
    fn=WE[n];o,_=draw(fn,96,1.,8,SS=4);y,x=np.where(o[...,3]>0);k=min(31.4/(max(x.max()-x.min(),y.max()-y.min())+1),1.);cx=(x.min()+x.max()+1)/2-48;cy=(y.min()+y.max()+1)/2-48;return draw(fn,32,k,8,(-cx*k,-cy*k))[0]
def hand(n): # 48x48 with thickness from the sculpture itself
    k=.73 if n in('bone_lance','reaper_scythe','royal_blade','chitin_axe') else .66 if n=='colossus_bane' else .86;o,z=draw(WE[n],48,k,0,(-4.5,4.5));return o,z
# ---- small things, 16x16
def S16(f,SS=16):s=Sculpt();f(s);return s.render(16,16,8,8,SS,halo=False,cov=.42,lc=1.3)[0]
def plates(ramp,rim):
    def f(s):
        m=mat(ramp,.12,.5,spec=.5,bias=-.08,gain=.9);r=mat(rim,.05,spec=.6)
        for x,y,z,a,b in((1.6,3.6,-1.5,4.8,2.9),(.2,.2,.6,5.4,3.1),(-1.4,-3.4,2.6,4.7,2.7)):s.ell((x,y,z),(a,b,2.3),m,0,rot=.35);s.tube([(x-a*.86,y-b*.66,z+1.1),(x,y-b*.62-.2,z+2.),(x+a*.86,y+b*.04,z+1.1)],[.45,.62,.45],r,.2)
    return f
def fang(s):s.tube([(-3.6,4.2,0),(.6,3.4,.6),(3.2,-.6,.6),(2.6,-6,0)],[3.1,2.7,1.9,.3],mat('bone',.1,.7),.6);s.tube([(-5.6,3.8,1),(-3.2,5.4,1.4),(-1,6.4,1)],[1.6,1.7,1.4],mat('chitin',.15,.7),.5);s.ell((2.9,-6.2,1),(1,1.2,1),ven)
def dwing(s):
    m=mat('void',.1,.6,spec=.3,bias=.02);T=[(6.6,6.4),(6.8,1.4),(4.2,-1.8),(.6,-4.2),(-4,-6)];w=(-5.4,3.6)
    for a,b in zip(T,T[1:]):s.tri((*w,0),(*a,0),(*b,0),m,.35,.2)
    for a in T:s.tube([(*w,.8),((w[0]+a[0])/2,(w[1]+a[1])/2+.6,.9),(*a,.4)],[.75,.5,.25],mat('horn',.05),.2)
    s.ell((1.6,1.8,1.6),(1.9,1.9,.9),amb);s.ell((1.6,1.8,2.6),(.9,1.1,.8),mat('pit',0))
def lure(s):s.tube([(-5.6,1,0),(-5,5.4,0),(0,6.2,0),(2.6,2.6,0)],[.6,.9,.7,.5],mat('horn',.1,ring=.2,rfreq=3),.4);s.ell((2.4,-1.4,0),(3.9,3.9,3.6),eye('ghost',.75));[s.tube([(1+i*1.5,-4.6,0),(.2+i*2.2,-7.4,0)],[.5,.25],teal,.2) for i in range(3)];s.ell((-5.6,.4,0),(1.2,1.2,1.2),bone)
def heart(ramp,g,vein):
    def f(s):
        m=mat(ramp,.2,.5,spec=.8);s.ell((-2.6,1.4,0),(3.7,3.6,3.2),m).ell((2.7,1.6,0),(3.7,3.5,3.2),m,1.4).ell((0,-2.2,0),(4,4.2,3.2),m,2.2);s.tube([(-1.6,4,0),(-2.4,7,0)],[1.3,1.1],mat('gore',.1),.4);s.tube([(1.6,4,0),(2.2,6.4,0),(5,6.8,0)],[1.3,1.1,.9],mat('gore',.1),.4)
        s.tube([(-4.4,2.6,2.8),(-1.6,.6,3.4),(.4,1.4,3.3),(3.4,3,2.6)],[.4,.5,.5,.3],vein,.2);s.tube([(-1.6,.6,3.4),(-.6,-2.4,3),(.8,-5,1.6)],[.5,.5,.3],vein,.2)
    return f
def ichor(s):s.tube([(0,6.6,0),(.2,2.6,0),(0,-2.2,0)],[.4,2.2,4.6],mat('blood',.05,spec=1.,bias=.12),1.2);s.ell((-1.6,-1.4,4),(1.,1.5,.8),eye('gore',.9));s.ell((5.6,-5.4,0),(1.2,1.2,1),blood)
def pearl(s):s.ell((0,0,0),(5.8,5.8,5.6),mat('teal',.0,spec=1.2,bias=.12));s.ell((-2,2.2,4.6),(1.2,1.1,.7),eye('ghost',1.1));s.ell((5.2,-5.2,1),(1.6,1.6,1.6),mat('teal',0,spec=1.,bias=.1))
def ball(s):
    s.ell((0,0,0),(5.8,5.6,5.6),mat('silk',.4,.6,bias=-.08));
    for a in(.2,1.1,2.1,2.8):s.tube([(5.2*C(a)*u,5.2*S(a)*u+1.2*(1-u*u),5.9*np.sqrt(max(0,1-u*u))) for u in np.linspace(-.98,.98,7)],[.5]*7,mat('silk',0,bias=.18),.2,n=9)
def armor(kind,part):
    m,g=(mat('chitin',.12,.5,spec=.45,bias=-.10,gain=.9),mat('bone',.08,.6)) if kind=='chitin' else (mat('royal',.12,.5,spec=.7),mat('gold',.05,spec=.9))
    def f(s):
        if part=='helmet':
            s.ell((0,.6,0),(6,5.8,4.6),m);s.box((0,-3.8,3),(2.6,2.6,5),mat('pit',0),op=1);[(s.ell((q*2.7,.2,4),(1.1,.75,.8),gor),s.ell((q*4.6,1.6,2.6),(.8,.7,.8),gor),s.tube([(q*3.6,4.6,0),(q*6,6.2,0),(q*6.6,7.6,0)],[1.3,.9,.2],g,.4),s.tube([(q*4.2,-2.4,2.6),(q*4,-5.2,3),(q*2.4,-6.4,3.4)],[1.5,1.2,.25],g,.4)) for q in(-1,1)];s.tube([(0,6.4,.6),(0,3.6,4),(0,1.6,4.8)],[.9,.9,.5],g,.4)
        if part=='chestplate':
            s.box((0,-1.2,0),(4,5.4,2.6),m,0,1.4);[(s.ell((q*5,3.4,.6),(2.6,2.5,2.4),m,.6),s.tube([(q*5,5,.8),(q*7,7,.6)],[1.1,.2],g,.3)) for q in(-1,1)];s.ell((0,6.6,1),(2,2.4,4),mat('pit',0),op=1);[s.tube([(-3.6,y+.8,2.6),(0,y-.4,3.2),(3.6,y+.8,2.6)],[.42,.6,.42],g,.2) for y in(-1.2,-3.8)];s.ell((0,2,3.),(1.4,1.4,1),gor if kind=='chitin' else vio)
        if part=='leggings':
            s.box((0,4.6,0),(4.9,1.9,2.4),m,0,.9);[(s.tube([(q*2.9,3.6,0),(q*3.1,-1,.3),(q*3.2,-6,0)],[2.3,2.1,1.8],m,.6),s.ell((q*3,-.8,2.3),(1.5,1.6,.9),g),s.tube([(q*4.9,2,1),(q*6.6,3,1)],[.8,.2],g,.3)) for q in(-1,1)];s.tube([(-4.6,5.2,2.2),(0,4.6,2.6),(4.6,5.2,2.2)],[.6,.8,.6],g,.2)
        if part=='boots':
            [(s.tube([(q*3.8,3.6,0),(q*3.8,-2,0)],[2.4,2.1],m,.5),s.ell((q*4.4,-3.6,1.4),(3,2.2,3),m,.8),s.tube([(q*1.8,3.8,1.8),(q*3.8,3.4,2.6),(q*5.8,3.8,1.8)],[.6,.75,.6],g,.2),s.tube([(q*5.4,-4.6,3),(q*7.2,-5.6,3)],[1,.2],g,.3),s.tube([(q*5.6,1,1),(q*7.2,2.4,1)],[.9,.2],g,.3)) for q in(-1,1)]
    return f
SM=dict(chitin=plates('black','amber'),royal_chitin=plates('crimson','gold'),fang=fang,dusk_wing=dwing,abyssal_lure=lure,colossus_heart=heart('purple',1,eye('vio',.8)),venom_heart=heart('moss',1,eye('venom',.8)),ichor=ichor,pearl_bubble=pearl,web_ball=ball)
def base(): # the rest comes from pixel artists, recoloured
    from blk import rec,Q
    L=lambda d,n:np.asarray(Image.open(d+n+'.png').convert('RGBA').crop((0,0,16,16))).astype(float);O={}
    R=lambda a,r,k=.1,g=1.:rec(a,RP[r][1:7],k,g=g)
    O['strong_silk']=R(L(UTI,'part_thread_silk'),'silk',.35);O['venom_gland']=R(L(UTI,'material_blob_fiery_1') if os.path.exists(UTI+'material_blob_fiery_1.png') else L(UTI,'material_blob_marrow'),'venom',.0,1.2);f=[x[:-4] for x in sorted(os.listdir(UTI)) if x.startswith('material_blob_fiery') and x.endswith('.png')];O['ember_glob']=L(UTI,f[-1]);O['crystal_shard']=L(UTI,'material_crystal_amethyst')
    b=L(UTI,'alchemy_bowl_wood');c=R(L(UTI,'alchemy_bowl_contents_fine'),'venom',.0);m=c[...,3:]/255;O['calming_tea']=np.dstack([b[...,:3]*(1-m)+c[...,:3]*m,np.maximum(b[...,3],c[...,3])]);O['silk_compass']=L(PPI,'compass_05');O['venison']=R(L(PPI,'beef'),'gore',.35);O['cooked_venison']=L(PPI,'cooked_beef')
    return {k:v.clip(0,255).astype(np.uint8) for k,v in O.items()}
def job(q):k,n=q;return q,(icon(n) if k=='i' else hand(n) if k=='h' else S16(SM[n]))
def all_():
    with PE(2) as po:r=dict(po.map(job,[('i',n) for n in WE]+[('h',n) for n in WE]+[('s',n) for n in SM]))
    return r,base()
if __name__=='__main__':
    r,b=all_();import pickle;pickle.dump((r,b),open('/tmp/items.pkl','wb'));I=[r[('i',n)] for n in WE]+[r[('s',n)] for n in SM]+list(b.values());S_=Image.new('RGB',(12*132+8,((len(I)+11)//12)*132+290*2+16),(198,198,198));
    for i,a in enumerate(I):x=8+i%12*132;y=8+i//12*132;S_.paste((139,139,139),(x,y,x+126,y+126));S_.paste((55,55,55),(x,y,x+126,y+3));S_.paste((55,55,55),(x,y,x+3,y+126));q=Image.fromarray(a).resize((112,112),Image.NEAREST);S_.paste(q,(x+7,y+7),q)
    y0=((len(I)+11)//12)*132+12
    for i,n in enumerate(WE):q=Image.fromarray(r[('h',n)][0]).resize((264,264),Image.NEAREST);S_.paste(q,(i%6*264+4,y0+i//6*285),q)
    S_.save('/tmp/items.png')
