"""Weapons of the seven ores. Every ore has its own hand: moon silver curves, arachnite branches, bloodstone tears, venomite coils, prismite splits light, cinderite is heavy, voidsteel has pieces missing."""
from items import *
RP.update(moon=H('10142a 232c4c 3f4d78 6478a4 8fa6c8 b9cde0 dfeaf0 ffffff'),web=H('120c1e 251a38 40305c 604a84 846cac ac94cc d2c0e4 f4ecfa'),ruby=H('1a0610 3c0c1c 6c142a 9c2438 c44048 e06c60 f4a488 ffdcc0'),tox=H('0e1a14 1c3420 305430 4c7a3e 74a04e a4c468 d0e094 f4f8d0'),prism=H('0c2030 183e50 2a6474 44909a 70b8b8 a0d8cc cef0e0 f8fffa'),cind=H('14100f 28201e 40322c 5c483c 7c6450 a08468 c4a88a e4d0b4'),steel=H('0a0814 171226 28203e 3e345c 5a4e80 7c70a4 a69cc8 d8d2ec'))
mo=mat('moon',.08,.5,spec=1.,bias=.10);moe=mat('moon',.03,.5,spec=1.2,bias=.26);nav=mat('night' if 'night' in RP else 'deep',.15,.6,spec=.4)
we=mat('web',.12,.5,spec=.7,bias=.04);wee=mat('web',.05,.5,spec=.9,bias=.22);ru=mat('ruby',.06,.5,spec=1.1,bias=.02);rue=mat('ruby',.03,.4,spec=1.2,bias=.2);fl=mat('blood',.2,.5,spec=.5)
to=mat('tox',.12,.5,spec=.8);toe=mat('tox',.04,.5,spec=1.,bias=.2);pri=mat('prism',.05,.5,spec=1.2,bias=.06);prg=mat('ghost',0,spec=.9,glow=1,bias=.06);ci=mat('cind',.3,.5,crack=.7,spec=.4,bias=.02);hot=mat('fire',.05,spec=.6,glow=1,bias=.02);vs=mat('steel',.12,.5,spec=.9,bias=.02);vse=mat('steel',.04,.5,spec=1.1,bias=.2);lea=mat('wood',.25,.8,ring=.3,rfreq=1.6,bias=-.1)
def grip(a,m=blk,w=lea,t0=-12,t1=1,r=1.35):a.tube([(t0,0),(t1,0)],[r,r+.1],m);wrap(a,t0+2,t1-2,5,w)
arc=lambda c,r,a0,a1,n=9:[(c[0]+r*np.cos(u),c[1]+r*np.sin(u)) for u in np.linspace(np.radians(a0),np.radians(a1),n)]
def staff(a,m=blk,b=0.):a.tube([(-22,0),(-6,b),(10,-b),(26,0)],[1.2,1.35,1.35,1.5],m)
# ---- moon silver
def moon_sabre(a):
    grip(a,nav,mo);a.ball((-13.4,0),2.,mo);a.tube([(2,0,0),(12,-2.6,0),(23,-2.4,0),(33,2,0),(40,9,0)],[2.7,3.2,3.4,2.6,.25],mo,.6,n=20,flat=2.2);a.tube([(5,2,.6),(14,.2,.7),(24,.6,.7),(33,4.4,.5)],[.4,.7,.7,.2],moe,.2,n=16)
    a.tube([(*p,.6) for p in arc((4,0),6.4,100,260)],[.4,1.4,1.7,1.4,.4],mo,.3,n=18);a.ball((-.2,0,2.6),1.5,prg)
def moon_axe(a): # two crescents back to back
    a.tube([(-20,0),(31,0)],[1.2,1.4],nav);wrap(a,-12,-3,5,mo)
    for q in(-1,1):
        a.plate([(24+dx,q*s) for dx,s in((-3,2),(3,2),(8,7),(12,13.4),(5,15.6),(-5,15.6),(-12,13.4),(-8,7))],mo,2.);a.tube([(36,q*13.4,0),(29,q*16.2,.3),(19,q*16.2,.3),(12,q*13.4,0)],[.2,1.1,1.1,.2],moe,.2,n=14)
    a.ball((24,0,1.6),3.2,mo);a.ball((24,0,4.2),1.8,prg);a.tube([(31,0),(39,0)],[1.6,.2],moe)
def moon_staff(a):
    staff(a,nav,.8);wrap(a,-8,0,4,mo);a.tube([(*p,0) for p in arc((33,0),9,40,330,14)],[.3,1.6,2.5,3.,2.5,1.6,.3],mo,.4,n=26);a.ball((34,0,1),3.4,prg);[a.tube([(33+4*C(u),4*S(u),1),(33+8*C(u),8*S(u),1)],[.3,.2],moe,.1) for u in(1.2,2.2,3.4,4.4)];a.tube([(22,-3,.6),(25,0,1),(22,3,.6)],[.3,1.5,.3],mo,.4);a.tube([(20,2,0),(15,4.6,0),(12,4,0)],[.4,.4,.3],mo,.2);a.ball((11,4,0),1.3,prg)
def moon_bow(a):
    P=[(-22,8,0),(-15,-1,0),(-6,-6,0),(8,-6.6,0),(22,-6,0),(31,-1,0),(38,8,0)]
    a.tube(P,[.4,1.9,2.3,1.8,2.3,1.9,.4],mo,.4,n=24);a.tube([(-22,8,0),(38,8,0)],[.35,.35],mat('silk',0,bias=.2));wrap(a,3,13,1,nav);a.tube([(2,-6.6,.6),(14,-6.6,.6)],[2.,2.],nav,.3)
    for t in(-14,30):a.tube([(t,-2,0),(t+(4 if t>0 else -4),-7,0),(t+(10 if t>0 else -10),-8,0)],[1.4,1.1,.2],moe,.3)
    a.ball((8,-7,2.4),1.7,prg)
# ---- arachnite: branching, eight legged
def web_greatsword(a):
    a.tube([(-16,0),(3,0)],[1.5,1.7],blk);wrap(a,-14,0,6,silk);a.ball((-17.4,0),2.4,we);a.ball((-17.4,0,2),1.,gor)
    a.plate([(6,-4),(14,-5.6),(24,-5),(36,-6.4),(43,-2),(49,0),(43,2),(36,6.4),(24,5),(14,5.6),(6,4)],we,2.6);a.tube([(6,0,2.6),(30,0,2.6),(46,0,1)],[1.3,1.,.2],wee,.2)
    for t in(12,20,28,36): # veins like threads
        for q in(-1,1):a.tube([(t-3,0,2.4),(t+2,q*5,.8)],[.55,.4],wee,.1)
    for q in(-1,1):
        for k,(t,l) in enumerate(((1,9),(4,12),(7,10))):a.tube([(4,q*2,.8),(t+4,q*l*.6,1.6),(t-3,q*l,.8),(t-6-k,q*(l+1.6),0)],[1.6,1.2,.8,.15],blk,.4,n=10)
    a.ball((4,0,2),3.6,we);[a.ball((4+x,y,5),r,gor) for x,y,r in((1.4,-1.4,.9),(1.4,1.4,.9),(-1.2,-.9,.6),(-1.2,.9,.6))]
def web_spear(a):
    staff(a,blk);wrap(a,-10,2,6,silk);a.plate([(26,0),(31,-4.6),(37,-3),(50,0),(37,3),(31,4.6)],we,2.);a.tube([(27,0,2),(47,0,.8)],[.8,.2],wee,.1)
    for q in(-1,1):a.tube([(25,q*1,.4),(29,q*8,.4),(37,q*9,.2),(42,q*6,0)],[1.7,1.5,1.,.15],blk,.4,n=12);a.tube([(23,q*1,.4),(21,q*7,.4),(26,q*12,0)],[1.4,1.1,.15],blk,.4)
    a.ball((25,0,1.6),2.8,we);a.ball((25,0,4),1.2,gor);[a.tube([(20-k*2,-1,1),(13-k*3,-5-k*2,.6)],[.5,.3],silk,.2) for k in range(3)]
def web_chakram(a): # a ring of eight hooks, held in the middle
    c=(12,0);a.tube([(*p,0) for p in arc(c,10,0,360,17)],[2.2]*17,we,.4,n=34)
    for i in range(8):
        u=np.radians(i*45+10);a.tube([(c[0]+10*C(u),10*S(u),.4),(c[0]+16*C(u+.18),16*S(u+.18),.4),(c[0]+18.6*C(u+.52),18.6*S(u+.52),0)],[2.1,1.5,.2],blk if i%2 else we,.4);a.tube([(c[0]+2*C(u),2*S(u),.6),(c[0]+9*C(u),9*S(u),.6)],[.35,.35],silk,.1)
    [a.tube([(c[0]+r*C(u),r*S(u),.8) for u in np.linspace(0,6.28,17)],[.35]*5,silk,.1,n=20) for r in(4.4,7.2)];a.ball((*c,1),2.6,blk);a.ball((*c,3.4),1.2,gor)
def web_flail(a):
    grip(a,blk,silk,-14,8);a.ball((-15,0),2.,we);a.ball((9,0),2.2,we);[a.tube([(*p,.4) for p in arc((13+k*4.4,(k%2)*2-1+k*.6),2.4,0,360,8)],[.75]*8,silk,.1,n=12) for k in range(4)]
    c=(33,4);a.ball((*c,0),7.6,we)
    for i in range(9):u=i*.698;a.tube([(c[0]+6*C(u),c[1]+6*S(u),1),(c[0]+12.4*C(u),c[1]+12.4*S(u),.4)],[2.2,.2],blk,.4)
    for x,y,r in((0,0,2.),(3.4,2.4,1.1),(-3,2.8,1.1),(2,-3.4,1.1),(-3,-2.4,.9)):a.ball((c[0]+x,c[1]+y,7),r,gor)
# ---- bloodstone: torn, winged
def blood_wing(a): # a bat's wing for a blade
    grip(a,mat('crimson',.2,.6),blk);a.cry((-12,0,0),(-18,0,0),2.2,ru,5);T=[(43,-3),(33,3),(35,8),(25,7),(25,13),(15,9),(11,13),(6,4)];w=(3,-3)
    for p,q in zip(T,T[1:]):a.s.tri(a.p(*w,0),a.p(*p,0),a.p(*q,0),ru,.9*a.k,.4*a.k)
    a.tube([(2,-3,1),(18,-6,1),(33,-6,.6),(44,-2,0)],[2.4,2.,1.5,.2],blk,.4,n=18)
    for p in T[2::2]:a.tube([(6,-4,1.),((p[0]+6)/2+3,(p[1]-4)/2-1,1.1),(*p,.4)],[1.1,.8,.15],rue,.2)
    a.tube([(4,-7,.4),(1.4,0,1.2),(4,7,.4)],[.3,2.2,.3],blk,.4);a.ball((2,0,3),1.7,gor)
def blood_mace(a): # a heart in a cage of ribs
    a.tube([(-18,0),(20,0)],[1.3,1.6],blk);wrap(a,-12,-3,5,mat('crimson',.2,.6));c=(30,0);a.ball((29,-1.6,0),6.,fl);a.ball((31,2.4,.4),5.4,fl,2);a.tube([(35,-2,1),(41,-4,1)],[2.,1.4],fl,.5);a.tube([(35,2,1),(40,5,1)],[1.8,1.2],fl,.5);[a.tube([(26,y,5),(30,y*1.6,6.2),(34,y*1.2,5)],[.5,.7,.3],rue,.2) for y in(-2,1.6)]
    for q in(-1,1):
        for k,(l,b) in enumerate(((9.4,1.2),(11,.9))):a.tube([(20+k*3,q*1,1.5),(24+k*3,q*l,3),(33+k*2,q*(l+1),2.4),(41,q*(l*.55),1)],[1.5,1.4,1.2,.2],bone,.4,n=14)
        a.tube([(28,q*10,2),(30,q*15,1)],[1.5,.2],bone,.3)
    a.ball((20,0,1),2.8,bone);a.cry((-18,0,0),(-24,0,0),2.,ru,5)
def blood_sickles(a): # a hook that drinks
    grip(a,blk,mat('crimson',.2,.6),-13,8);a.ball((-14,0),2.,bone);a.tube([(8,0,0),(20,-6,0),(33,-4,0),(38,7,0),(33,17,0),(25,20,0)],[2.6,3.2,3.6,3.2,2.,.2],ru,.6,n=20,flat=2.);a.tube([(17,-2,.8),(29,-.6,1),(33,7,1),(29.6,14,.8)],[.3,.9,.9,.2],rue,.2,n=14);[a.tube([(t,s,0),(t+3,s-5.4,0)],[1.6,.2],blk,.3) for t,s in((18,-7),(27,-7.4),(36,-2))];a.ball((9,0,1.6),2.8,bone);a.ball((9,0,4),1.3,gor)
    [a.ball((24-i*3.6,20+i*.6,0),1.1-.25*i,rue) for i in range(3)]
def blood_staff(a):
    staff(a,mat('crimson',.3,.6,bias=-.06),1.);wrap(a,-8,2,5,blk)
    for u in(0,2.1,4.2):a.tube([(22+x,(3+abs(np.sin(x/14*3.14))*5.6)*np.sin(u+x*.10)*1.2,(3+4*np.sin(x/14*3.14))*np.cos(u+x*.10)) for x in np.linspace(0,20,8)],[1.8,1.7,1.5,1.2,.2],bone,.4,n=16)
    a.cry((26,0,1),(40,0,1),4.4,ru,6);a.ball((33,0,4.6),1.6,gor);a.ball((22,0,1),2.8,bone);[a.tube([(20,q*2,0),(15,q*6,0),(17,q*9.4,0)],[1.3,.9,.15],bone,.3) for q in(-1,1)]
# ---- venomite: coils and stings
def venom_kris(a):
    grip(a,grn,blk);P=[(t,3.*np.sin(t*.36),0) for t in np.linspace(3,41,15)];a.tube(P,[2.8,3.2,3.,2.8,2.4,1.8,.2],to,.4,n=34,flat=2.2);a.tube([(t,3.*np.sin(t*.36),1.6) for t in np.linspace(4,37,14)],[.7,.6,.5,.2],ven,.1,n=30)
    a.tube([(-12,0,0),(-16,3,0),(-20,0,0),(-17,-4,0),(-13,-3,0)],[1.5,1.4,1.2,.9,.2],to,.3,n=14)
    for q in(-1,1):a.tube([(2,0,1),(4,q*6,1),(0,q*9,.6),(3,q*12,.2)],[2.2,1.6,1.4,.6],to,.4,n=12);a.ball((3.6,q*12,.6),1.7,to);a.ball((4.4,q*12,2),.6,gor)
    a.ball((2,0,2.),2.2,ven)
def venom_sting(a): # a scorpion's tail, ready
    grip(a,blk,grn,-12,3)
    for i,(t,s) in enumerate(((6,0),(11,-3),(17,-4.6),(23,-4),(28.4,-1),(31.6,4))):a.ball((t,s,0),3.9-.18*i,to,.5);a.tube([(t-1,s-3,.4),(t+1,s-6,0)],[1.1,.2],toe,.3)
    a.ball((32,9.4,.6),4.4,to);a.ball((32,9.4,4),1.6,ven);a.tube([(31,12,0),(28,18,0),(21,21,0)],[2.6,1.7,.15],blk,.6,n=10);a.ball((20.6,21.4,.6),.9,ven);a.tube([(2,-6,.4),(4,0,1.2),(2,6,.4)],[.3,2.4,.3],blk,.4)
def venom_staff(a): # a snake that found a stick
    staff(a,wood,1.2);P=[(t,2.8*np.sin(t*.5),2.4*np.cos(t*.5)) for t in np.linspace(-16,26,26)];a.tube(P,[.4,1.5,1.7,1.8,1.9],to,.3,n=50)
    a.tube([(26,2,1),(33,-4,1),(39,-1,1.6)],[2.2,2.6,3.],to,.6);a.plate([(30,-8),(36,-9.4),(39,-3),(38,4),(33,5),(29,1)],to,1.6);a.ball((39.6,-.6,2),3.4,to);[a.ball((41,-.6+q*2,4),.9,gor) for q in(-1,1)];[a.tube([(42,-.6+q*1.4,2),(45.4,-.4+q*2,1.4)],[.8,.12],bone,.1) for q in(-1,1)];a.ball((33,3,3),2.,ven)
def venom_glaive(a):
    staff(a,blk);wrap(a,-10,2,6,grn);a.plate([(24,2),(30,-3),(40,-3),(50,3),(43,7),(35,8.4),(28,7)],to,2.);a.tube([(26,7,.3),(35,8.6,.3),(44,6.8,.3),(50,3,0)],[.3,.9,.8,.15],toe,.2)
    for t,s,l in((28,-2,7),(34,-3.4,8),(40,-3.4,6)):a.tube([(t,s,0),(t-2,s-l*.6,0),(t-6,s-l,0)],[1.6,1.1,.15],toe,.3)
    [a.ball((t,2,2.4),r,ven) for t,r in((30,1.4),(35,1.1),(40,.8))];a.ball((23,0,1),2.8,blk);a.tube([(-22,0),(-29,0)],[1.7,.2],to)
# ---- prismite: clear, cut
def prism_katana(a):
    a.tube([(-16,-1),(2,0)],[1.5,1.6],mat('deep',.1,.5));wrap(a,-14,-1,7,mat('silk',.1,bias=.05));[a.ball((2.4+3.6*C(u),3.6*S(u),.6),1.4,pri) for u in np.linspace(0,5.5,8)]
    a.tube([(4,0,0),(16,-1.4,0),(30,-.4,0),(42,3.6,0),(48,8,0)],[2.,2.3,2.3,1.8,.15],pri,.4,n=22,flat=2.2);a.tube([(5,1.,.7),(18,-.2,.8),(31,.9,.8),(43,5,.5)],[.4,.6,.6,.15],prg,.1,n=20);[a.tube([(t,-2.6,.6),(t+3,2.4,.8)],[.2,.2],mat('silk',0,bias=.3),.05) for t in(12,21,30)]
def prism_bow(a):
    for q in(-1,1):a.cry((8+q*3,-7,0),(8+q*16,-5,0),2.8,pri,6);a.cry((8+q*15,-5,0),(8+q*26,2,0),2.2,pri,6);a.cry((8+q*25,2,0),(8+q*31,9,0),1.4,prg,5);a.cry((8+q*14,-6,0),(8+q*20,-12,0),1.6,prg,5)
    a.tube([(8-30,8.6,0),(8+30,8.6,0)],[.35,.35],prg);a.tube([(4,-7,.4),(12,-7,.4)],[2.2,2.2],mat('deep',.1,.5),.3);a.ball((8,-7,3),1.4,prg)
def prism_staff(a):
    a.tube([(-22,0),(22,0)],[1.2,1.4],mat('deep',.15,.6,bias=.05));wrap(a,-8,2,4,pri);a.cry((25,0,0),(47,0,0),4.4,pri,6)
    for u,l,o in((.7,9,3.),(-.7,9,-3.),(1.5,6,2.4),(-1.5,6,-2.4)):a.cry((24,o,.6),(24+l*C(u)*1.3,o+l*S(u),.6),1.9,prg if abs(u)>1 else pri,5)
    for i in range(3):u=i*2.1+.5;a.cry((35+9.*C(u),9.*S(u)-0,2),(39+9.*C(u),9.*S(u),2),1.2,prg,5)
    a.ball((22,0,1),2.8,mat('silk',.1,bias=.02))
def prism_lance(a): # a lance of stacked glass
    a.tube([(-22,0),(8,0)],[1.3,1.5],mat('deep',.15,.6,bias=.05));wrap(a,-12,0,5,mat('silk',.1));
    for i,(t0,t1,r) in enumerate(((6,20,6.),(14,32,4.8),(26,42,3.4),(36,51,2.))):a.cry((t0,0,0),(t1,0,0),r,pri if i%2==0 else prg,6)
    for q in(-1,1):a.cry((8,q*3,0),(2,q*12,0),1.9,pri,5);a.cry((12,q*4,0),(20,q*10,0),1.5,prg,5)
# ---- cinderite: slag and embers
def cinder_greatsword(a):
    a.tube([(-16,0),(2,0)],[1.7,1.9],blk);wrap(a,-14,-1,5,mat('rust' if 'rust' in RP else 'wood',.2));a.ball((-17,0),2.8,ci);P=[(4,-6),(10,-7.4),(16,-5.8),(25,-7.8),(34,-6.4),(42,-7),(46,-1),(41,3),(44,7),(33,7.4),(24,6),(15,7.6),(8,6)];a.plate(P,ci,3.)
    a.tube([(4,0,3),(12,1.8,3),(20,-1.6,3),(29,1.4,2.6),(38,-1,2)],[1.7,1.3,1.5,1.1,.3],hot,.1,n=18);[a.tube([(t,s,2.8),(t+3.4,s*4.4,1.6)],[.8,.25],hot,.1) for t,s in((9,1.2),(16,-1.2),(24,1.2),(31,-1.2))]
    a.s.box(a.p(2,0,.6),(2.4*a.k,8.6*a.k,2.6*a.k),ci,np.pi/4,.8*a.k,.4);[a.tube([(2,q*8,.6),(7,q*11,0)],[2.,.2],ci,.4) for q in(-1,1)];a.ball((2,0,3.2),1.7,hot)
def cinder_maul(a): # an anvil that never cooled
    a.tube([(-24,0),(28,0)],[1.7,1.9],mat('wood',.3,.8,bias=-.08));wrap(a,-16,-5,5,iron);a.s.box(a.p(29,0,0),(8.*a.k,12.*a.k,7.*a.k),ci,np.pi/4,1.4*a.k,0)
    for q in(-1,1):a.s.box(a.p(29,q*13,0),(9.4*a.k,3.4*a.k,8.*a.k),iron,np.pi/4,.9*a.k,.2);a.tube([(22.5,q*13,8),(35.5,q*13,8)],[.7,.7],hot,.1)
    [a.tube([(24+i*3.4,-8+i*2,7),(26+i*3.4,-2+i*2,7.6),(24+i*4,5+i,7)],[.4,1.1,.4],hot,.1,n=8) for i in range(3)];a.tube([(37,0,0),(44,0,0)],[3.,.3],iron,.4);a.ball((-24.6,0),2.4,iron)
def cinder_axe(a): # one huge toothed blade
    a.tube([(-20,0),(32,0)],[1.4,1.6],blk);wrap(a,-14,-3,5,mat('rust' if 'rust' in RP else 'wood',.2));a.plate([(12,1),(22,2),(32,1),(39,7),(35,11),(37,17),(29,17),(26,22),(20,17),(12,18),(13,11),(8,7)],ci,2.8);a.tube([(39,7,.3),(36,11,.6),(37,17,.3),(30,17.4,.6),(26,22,.2),(20,17.6,.6),(12,18,.3),(12.6,11,.6),(8,7,.2)],[.2,1.,.6,1.,.5,1.,.6,1.,.2],hot,.1,n=30)
    a.tube([(24,-1,0),(27,-8,0),(23,-13,0)],[3.2,2.2,.3],ci,.5);a.ball((23,2,2.8),2.6,iron);a.ball((23,2,5),1.3,hot);[a.tube([(22+k*4,6,2.6),(22+k*5,13,1.6)],[.7,.3],hot,.1) for k in(-1,1)]
def cinder_staff(a):
    staff(a,mat('wood',.4,.8,crack=.6,bias=-.18));[a.tube([(t,-.8,1),(t+4,.9,1)],[.4,.3],hot,.1) for t in(-16,-6,4,14)];a.tube([(*p,0) for p in arc((33,0),7.4,150,210,3)],[2.4,2.6,2.4],ci,.3)
    for q in(-1,1):a.tube([(26,q*2,0),(31,q*9,0),(39,q*9.4,0),(44,q*5,0)],[2.8,2.6,1.9,.2],ci,.4,n=12)
    a.ball((36,0,0),5.4,hot);a.ball((36,0,4),3.2,mat('fire',0,glow=1,bias=.34));[a.ball((44+k*3,(-1)**k*1.6,1),1.3-.3*k,hot) for k in range(3)];a.ball((25,0,1),3.2,ci)
# ---- voidsteel: pieces that hang where a blade should be
def void_edge(a): # the blade is broken and does not care
    grip(a,mat('void',.1),vs);a.ball((-13.6,0),2.,vs);a.ball((-13.6,0,1.8),1.,vio)
    for P in([(4,-3),(12,-4),(15,-1),(12,4),(4,3)],[(16,-4),(23,-4.4),(25,1),(20,4),(15,2.6)],[(26.4,-4),(34,-3.6),(33,3),(27,4)],[(36,-3.4),(48,1),(36,4),(35,0)]):a.plate(P,vs,2.2)
    a.tube([(4,0,.4),(46,.6,.2)],[1.,.4],vio,.1);[a.tube([(P0[0],P0[1],.3),(P1[0],P1[1],.3)],[.5,.3],vse,.1) for P0,P1 in(((4,3),(12,4)),((15,2.6),(20,4)),((27,4),(33,3)),((36,4),(48,1)))]
    for q in(-1,1):a.tube([(1,q*2,1),(5,q*8,.6),(11,q*9,0)],[2.,1.5,.15],vs,.4)
    a.ball((2,0,2.4),2.4,vio)
def void_reaper(a): # two blades, one on each end
    a.tube([(-22,0),(28,0)],[1.3,1.4],mat('void',.1));wrap(a,-6,10,6,vs)
    for g in(1,-1):
        o=lambda t,s,z=0:(3+g*(t-3),g*s,z);a.tube([o(25,-5),o(33,2),o(34,13),o(28,22),o(18,27)],[2.2,3.2,3.2,2.2,.2],vs,.7,n=16,flat=2.2);a.tube([o(28.6,2,1),o(29,12,1.1),o(23.6,20,.8)],[.4,1.,.2],vio,.2,n=12);a.tube([o(29,-3),o(35,-8),o(41,-8)],[1.7,1.1,.15],vse,.4);a.ball(o(27,-1,1.4),2.6,vs);a.ball(o(27,-1,3.4),1.2,vio)
def void_staff(a): # a hole on a stick
    staff(a,mat('void',.2,.6,bias=.04),.9);wrap(a,-8,2,5,vs);c=(35,0);a.ball((*c,0),5.,mat('pit',0));[a.tube([(c[0]+r*C(u),c[1]+r*S(u)*(1 if k else .5),z) for u in np.linspace(0,6.28,17)],[w]*5,vio,.1,n=28) for k,(r,w,z) in enumerate(((9.4,.8,1),(6.2,.6,2)))]
    for i in range(4):u=i*np.pi/2+.5;a.tube([(c[0]+10*C(u),10*S(u),0),(c[0]+13*C(u+.3),13*S(u+.3),0),(c[0]+12*C(u+.7),12*S(u+.7),0)],[1.2,1.8,.2],vs,.3)
    a.tube([(24,-4,.4),(26,0,1.4),(24,4,.4)],[.3,2.4,.3],vs,.4)
def void_claws(a): # talons for a fist
    a.tube([(-10,-3,0),(-2,-2,0)],[2.4,3.2],mat('void',.1),.5);a.tube([(-4,-9,.6),(0,0,1.4),(-4,9,.6)],[2.,4.4,2.],vs,.5,n=12);[a.tube([(-9,s,1.8),(-6,s*1.2,2.4)],[1.4,1.2],vs,.3) for s in(-5,5)]
    for i,s in enumerate((-8,-2.8,2.8,8)):a.tube([(0,s,1),(9,s*1.35,1.4),(20,s*1.25,.8),(31-abs(s)*.4,s*.7,0)],[2.2,2.,1.4,.15],vs,.4,n=12);a.tube([(6,s*1.25,2.6),(20,s*1.2,1.8)],[.5,.2],vio,.1)
    a.ball((0,0,4.4),2.4,vio)
# ---- picks: seven heads
def pick(hd,shaft,gr):
    def f(a):a.tube([(-12,0),(26,0)],[1.25,1.4],shaft);wrap(a,-10,-3,4,gr);hd(a)
    return f
def hp_moon(a):a.tube([(12,-17,0),(24,-11,0),(28,0,0),(24,11,0),(12,17,0)],[.2,2.2,3.2,2.2,.2],mo,.5,n=20);a.tube([(13,-15,1),(22.6,-9,1.8)],[.2,.8],moe,.1);a.ball((27,0,3),1.7,prg)
def hp_web(a):
    for q in(-1,1):a.tube([(26,0,0),(30,q*8,0),(24,q*15,0),(12,q*18,0)],[2.6,2.4,1.9,.15],we,.4,n=14);a.tube([(22,0,0),(22,q*7,0),(15,q*11,0)],[1.7,1.4,.15],blk,.4)
    a.ball((26,0,1.4),3.,we);a.ball((26,0,4),1.3,gor)
def hp_blood(a):a.cry((26,2,0),(24,-19,0),3.2,ru,5);a.tube([(26,0,0),(28,8,0),(23,14,0)],[3.,2.6,.2],bone,.4);a.ball((26,0,2),2.8,bone);a.ball((26,0,4.4),1.3,gor)
def hp_tox(a):a.tube([(25,0,0),(29,-7,0),(23,-12,0),(18,-19,0)],[3.,2.6,2.2,.15],to,.4,n=14);a.tube([(25,0,0),(29,7,0),(23,12,0),(18,19,0)],[3.,2.6,2.2,.15],to,.4,n=14);[a.ball((27,s,2.4),1.,ven) for s in(-6,0,6)]
def hp_prism(a):a.cry((26,0,0),(20,-19,0),2.8,pri,6);a.cry((26,0,0),(20,19,0),2.8,pri,6);a.cry((25,0,0),(35,0,0),2.2,prg,5);a.ball((25,0,1),2.8,mat('silk',.1))
def hp_cind(a):a.s.box(a.p(26,0,0),(3.6*a.k,6.4*a.k,3.6*a.k),ci,np.pi/4,.8*a.k,0);a.tube([(26,-6,0),(23,-13,0),(15,-19,0)],[3.4,2.6,.2],ci,.4);a.tube([(26,6,0),(24,12,0)],[3.4,3.6],iron,.4);a.tube([(26,-5,3.4),(26,5,3.4)],[.8,.8],hot,.1)
def hp_void(a):
    for q in(-1,1):a.plate([(23,q*4),(29,q*4),(27,q*10),(22,q*10)],vs,2.);a.plate([(21,q*11.4),(26,q*11.4),(14,q*20)],vs,1.8);a.tube([(26,0,.6),(24,q*11,.4)],[.9,.5],vio,.1)
    a.ball((26,0,1),3.,vs);a.ball((26,0,3.6),1.5,vio)
NEW=dict(moon_sabre=moon_sabre,moon_axe=moon_axe,moon_staff=moon_staff,moon_bow=moon_bow,web_greatsword=web_greatsword,web_spear=web_spear,web_chakram=web_chakram,web_flail=web_flail,blood_wing=blood_wing,blood_mace=blood_mace,blood_sickle=blood_sickles,blood_staff=blood_staff,venom_kris=venom_kris,venom_sting=venom_sting,venom_staff=venom_staff,venom_glaive=venom_glaive,prism_katana=prism_katana,prism_bow=prism_bow,prism_staff=prism_staff,prism_lance=prism_lance,cinder_greatsword=cinder_greatsword,cinder_maul=cinder_maul,cinder_axe=cinder_axe,cinder_staff=cinder_staff,void_edge=void_edge,void_reaper=void_reaper,void_staff=void_staff,void_claws=void_claws,
 moon_pickaxe=pick(hp_moon,nav,mo),arachnite_pickaxe=pick(hp_web,blk,silk),blood_pickaxe=pick(hp_blood,blk,mat('crimson',.2,.6)),venom_pickaxe=pick(hp_tox,wood,grn),prism_pickaxe=pick(hp_prism,mat('deep',.15,.6,bias=.05),mat('silk',.1)),cinder_pickaxe=pick(hp_cind,mat('wood',.3,.8,bias=-.08),iron),void_pickaxe=pick(hp_void,mat('void',.1),vs))
WE.update(NEW);LONG=('greatsword','spear','staff','axe','glaive','lance','maul','reaper','flail','bow','mace','edge')
_h=hand
def handn(n):
    if n not in NEW:return _h(n)
    k=.60 if n in('cinder_maul','moon_axe','void_reaper') else .66 if any(n.endswith(q) for q in LONG) and 'pick' not in n else .80
    o,z=draw(WE[n],48,k,0,(-4.5,4.5));return o,z
def job2(q):k,n=q;return q,(icon(n) if k=='i' else handn(n))
if __name__=='__main__':
    import pickle
    only=[n for n in NEW if len(sys.argv)<2 or any(w in n for w in sys.argv[1].split(','))]
    with PE(2) as po:r=dict(po.map(job2,[(k,n) for n in only for k in 'ih']))
    f='/tmp/arms.pkl';old=pickle.load(open(f,'rb')) if os.path.exists(f) else {};old.update(r);pickle.dump(old,open(f,'wb'))
    C_=7;S_=Image.new('RGB',(C_*200,((len(NEW)+C_-1)//C_)*200),(120,124,132))
    for i,n in enumerate(NEW):
        if ('i',n) in old:q=Image.fromarray(old[('i',n)]).resize((192,192),0);S_.paste(q,(i%C_*200+4,i//C_*200+4),q)
    S_.save('/tmp/arms.png')
