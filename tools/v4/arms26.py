"""2.6: blades of the new lords, shields, bows and crossbows that draw, quick tools. Run: python3 arms26.py"""
import sys,json
from arms_works import *
sys.path.insert(0,'/home/claude/work/v3')
import hand as H_
RP.update(wgd=H('3a1e06 6e3f0c a86a18 dc9c2c f6c850 fde48c fff6cc ffffff'),ivr=H('4a3c30 7a6650 a89274 d0bc98 eadcbc f6eeda fffaf0 ffffff'),frz=H('0c2038 1c4468 3474a0 58a4cc 88cce6 b8e6f4 e2f8fc ffffff'),srp=H('0c1e1c 16382f 245a46 3a8060 62a87c 98cc98 d0eab8 f8fcdc'),lea2=H('1c0e0a 341c12 52301e 74482c 966440 b8865c d6ac84 f0d4b4'))
wgd=mat('wgd',.07,.4,spec=1.2);ivr=mat('ivr',.08,.4,spec=.6);frz=mat('frz',.06,.4,spec=1.3,bias=.05);srp=mat('srp',.14,.5,spec=.8);lt=mat('lea2',.2,.6,spec=.3);ice=mat('ice9',.05,.4,spec=1.2,bias=.2);emb=mat('fire',.05,spec=.6,glow=1,bias=.02);str_=mat('silk',0,bias=.25)
# ---- seven blades
def sun_greatsword(a): # a door of black steel, the sun for a guard
    a.tube([(-28,0),(2,0)],[1.8,2.1],blk,.2);wrap(a,-24,-5,7,wgd);a.ball((-30,0),3.2,wgd);a.plate([(6,-7),(44,-7.4),(58,0),(44,7.4),(6,7)],dks,3.4);a.plate([(9,-2.6),(40,-2.6),(50,0),(40,2.6),(9,2.6)],wgd,4.8)
    for u in np.radians(np.arange(40,330,36)+2):a.tube([(4+5*C(u),5*S(u),1),(4+14*C(u),14*S(u),.4)],[2.6,.3],wgd,.2)
    a.ball((4,0,1),7.,wgd);a.ball((4,0,6),3.6,emb)
def serpent_spear(a): # two necks wound round a pole, one blade in two mouths
    a.tube([(-38,0),(30,0)],[1.7,1.9],blk,.3);P=np.linspace(-6,30,15)
    for q in(-1,1):a.tube([(t,q*4.2*S((t+6)*.17),3.2*C((t+6)*.17)*q) for t in P],[.8]+[2.1]*12+[2.4,2.8],srp if q>0 else wgd,.2,n=50)
    a.plate([(30,-3),(37,-7.6),(48,-5),(64,0),(48,5),(37,7.6),(30,3)],dks,3.);a.tube([(33,0,2.8),(60,0,1.2)],[1.3,.3],ice,.1);a.ball((31,0,2),3.8,srp);[a.ball((32.4,q*2,5),1.2,emb) for q in(-1,1)];a.ball((-39,0),2.6,wgd)
def heaven_mace(a): # a white crown, wings folded round it
    a.tube([(-30,0),(20,0)],[1.7,2.],ivr,.2);wrap(a,-26,-10,6,wgd);a.ball((-32,0),2.8,wgd);a.ball((32,0),10.,ivr)
    for q in(-1,1):
        for i in range(3):a.tube([(20+i*3,q*6,1),(30+i*3,q*(15-i*1.5),1.4),(45+i*2-i*4,q*(14-i*4),.6)],[2.8,2.6,.3],ivr if i%2 else wgd,.3,n=18)
    a.tube([(24,-8,5),(32,-10.6,1),(41,-8,4)],[1.4]*3,wgd,.1);a.tube([(26,-7,7),(26,7,7)],[1.6,1.6],wgd,.1);a.tube([(38,-7,7),(38,7,7)],[1.6,1.6],wgd,.1);a.ball((32,0,9),3.6,prg)
def scarab_maul(a): # the beetle itself
    a.tube([(-34,0),(24,0)],[1.9,2.2],blk,.3);wrap(a,-28,-10,7,wgd);a.ball((-35,0),2.8,wgd)
    a.tube([(34,-13,0),(34,13,0)],[11.,11.],dks,.5,n=22);a.tube([(44,-15,2),(34,-16.4,3),(24,-15,2)],[2.]*3,wgd,.2);a.tube([(44,15,2),(34,16.4,3),(24,15,2)],[2.]*3,wgd,.2)
    a.tube([(34,-13,10),(34,13,10)],[1.3,1.3],wgd,.1);[a.tube([(34,q*3,10),(41,q*8,7.6)],[1.2,1.],wgd,.1) for q in(-1,1)];a.ball((34,0,10.6),4.2,mat('venom',.05,spec=1.2,bias=-.1))
    for q in(-1,1):a.tube([(44,q*4,2),(51,q*6,2),(55,q*2,1)],[2.4,1.9,.3],wgd,.2,n=12)
def ice_greatsword(a): # broken off a glacier
    a.tube([(-28,0),(3,0)],[1.8,2.],blk,.2);wrap(a,-24,-5,6,stl);a.ball((-30,0),3.,frz);a.tube([(2,-12,.4),(6,0,1),(2,12,.4)],[.6,3.4,.6],dks,.2)
    a.plate([(6,-6),(20,-7.6),(28,-5.4),(38,-9),(50,-4),(61,1),(48,5),(36,7.6),(24,5.4),(12,7.6),(6,6)],frz,4.);a.cry((20,0,2),(56,0,2),3.4,ice,5);[a.cry((t,q*5,0),(t+10,q*12,0),2.2,frz,5) for t,q in((10,1),(26,-1),(32,1))];a.ball((5,0,3.4),2.8,ice)
def goblin_cleaver(a): # somebody's saw blade and somebody's bone
    a.tube([(-30,0),(8,0)],[2.,2.3],bone,.4);wrap(a,-24,-8,7,lt);a.ball((-31,1.6),2.6,bone);a.ball((-31,-1.6),2.6,bone)
    a.plate([(6,-4),(44,-5),(50,-1),(48,15),(38,17),(30,14),(20,17),(10,13)],stl,3.);[a.tube([(t,12,0),(t+2,20,0)],[3.,.3],stl,.1,n=8) for t in(13,24,35,45)];a.tube([(8,-3,2.4),(44,-3.6,2.4)],[1.6,1.6],mat('rust',.3,.5),.1);[a.ball((t,3,3.2),1.5,dks) for t in(14,26,38)];a.tube([(7,-5,2),(3,-12,2),(6,-17,1)],[1.7,1.3,.3],red,.3)
def star_spear(a): # an astronomer's rod, seven lights round the point
    a.tube([(-40,0),(34,0)],[1.5,1.8],nav,.2);wrap(a,-12,0,5,wgd);a.ball((-41,0),2.4,wgd);a.tube([(*p,0) for p in arc((38,0),11,0,360,17)],[1.4]*17,wgd,.1,n=44)
    a.cry((30,0,1),(64,0,1),4.2,prg,6);[a.ball((38+11*C(u),11*S(u),1),2.,prg) for u in np.arange(7)*.897+.45];a.tube([(38,-11,0),(38,11,0)],[1.,1.],wgd,.1);a.ball((34,0,2),3.6,wgd)
# ---- quick tools
def twin_pick(a): # two points, one above the other
    a.tube([(-30,0),(30,0)],[1.7,1.9],wd,.4);wrap(a,-26,-14,5,lt);[a.tube([(t,-4,.4),(t+1,6,.6),(t-5,17,.3),(t-13,24,0)],[3.2,3.,2.2,.3],stl,.3,n=22) for t in(29,19)];a.tube([(24,-4,0),(24,-15,0)],[4.,3.4],dks,.3);a.ball((24,0,3),2.6,ice)
def luck_pick(a): # green stone, a four-leaf clover
    a.tube([(-30,0),(30,0)],[1.7,1.9],wd,.4);wrap(a,-26,-14,5,wgd);a.tube([(14,-25,0),(25,-16,0),(31,0,.6),(25,16,0),(14,25,0)],[.3,3.,4.2,3.,.3],wgd,.3,n=40);gm=mat('venom',.05,spec=1.2,bias=-.08);[a.ball((31+4*C(u),4*S(u),3.6),3.1,gm) for u in(.785,2.356,3.927,5.498)]
def swift_axe(a): # thin, and mostly air
    a.tube([(-30,0),(33,0)],[1.5,1.8],ivr,.4);wrap(a,-26,-12,6,srp);a.plate([(20,2),(32,2),(43,8),(44,20),(34,16),(24,16),(12,22),(12,10)],frz,2.6);a.tube([(44,19,.6),(33,15.6,.6),(23,15.6,.6),(12,21,.6)],[.8,1.3,1.3,.8],ice,.1);a.tube([(26,-2,1),(22,-13,.4)],[2.6,.3],wgd,.2);a.ball((26,0,2),3.4,wgd)
def quarry_spade(a):
    a.tube([(-34,0),(18,0)],[1.7,2.],wd,.4);a.tube([(-34,-6,0),(-34,6,0)],[1.9,1.9],wd,.2);wrap(a,-24,-10,5,lt);a.plate([(16,-5),(20,-12),(40,-12),(52,-6),(56,0),(52,6),(40,12),(20,12),(16,5)],stl,3.);a.tube([(18,0,2),(44,0,2)],[2.4,.6],dks,.2);a.tube([(40,-12,.4),(52,-6,.4),(56,0,.4),(52,6,.4),(40,12,.4)],[1.,1.2,1.2,1.2,1.],ice,.1)
# ---- bows: the belly looks up and left, as the game's own; q is how far it is drawn, 0..1
def bow(limb,edge,gem,horns):
    def f(a,q=0.,shot=None):
        b=q*5;P=[(-30+b,-3-b),(-21,5),(-10,9),(0,10),(10,9),(21,5),(30-b,-3-b)];a.tube([(*p,0) for p in P],[.5,2.2,2.9,2.4,2.9,2.2,.5],limb,.4,n=40);a.tube([(*p,1.8) for p in P],[.3,.9,1.1,.5,1.1,.9,.3],edge,.1,n=40);a.tube([(-3.4,10,.6),(3.4,10,.6)],[3.1,3.1],lt,.1)
        horns(a);n=(0,-4-b-q*9);[a.tube([(P[i][0],P[i][1],0),(*n,0)],[.5,.5],str_,0) for i in(0,-1)];a.ball((0,11,2),2.,gem)
        if q:a.tube([(0,n[1],1),(0,17,1)],[.8,.8],ivr,0);a.tube([(0,15,1),(0,22,1)],[2.2,.2],stl,0);[a.tube([(z,n[1]+1,1),(z*.3,n[1]+5,1)],[.9,.5],red,0) for z in(-1.6,1.6)]
    return f
bone_longbow=bow(bone,ivr,gor,lambda a:[a.tube([(q*17,7,0),(q*19,15,0)],[1.9,.2],bone,.3) for q in(-1,1)])
twin_bow=bow(srp,wgd,emb,lambda a:[(a.ball((q*24,3,1),3.2,srp),a.ball((q*25,4,3.6),1.,emb),a.tube([(q*12,8,0),(q*14,14,0),(q*20,15,0)],[1.5,1.2,.2],wgd,.3)) for q in(-1,1)])
star_bow=bow(nav,wgd,prg,lambda a:[a.cry((q*14,8,0),(q*17,18,0),2.4,prg,5) for q in(-1,1)]+[a.cry((0,11,0),(0,20,0),2.2,prg,5)])
# ---- crossbows: the axis is the stock
def xbow(stock,limb,edge,head):
    def f(a,q=0.,shot=False):
        b=q*7;a.tube([(-26,0),(-12,0),(24,0)],[3.4,2.6,2.8],stock,.5,n=20);a.tube([(-24,0,2.6),(22,0,2.6)],[.8,.8],edge,0);a.tube([(-8,0,-1),(-13,-7,-1)],[1.6,1.3],blk,.3)
        for s_ in(-1,1):a.tube([(22,0,1),(24-b*.3,s_*9,1),(17-b,s_*(19-b*.5),.6),(13-b,s_*(23-b*.8),0)],[2.9,2.5,1.7,.4],limb,.3,n=26);a.tube([(13-b,s_*(22-b*.8),1),(13-q*22,0,2)],[.5,.5],str_,0)
        head(a)
        if shot:a.tube([(-8,0,4),(30,0,4)],[1.,1.],ivr,0);a.tube([(28,0,4),(37,0,4)],[2.6,.2],stl,0)
    return f
siege_crossbow=xbow(wd,stl,dks,lambda a:(a.plate([(16,-5),(28,-5),(28,5),(16,5)],dks,3.6),[a.ball((t,0,4.6),1.3,wgd) for t in(18,26)]))
hive_crossbow=xbow(mat('ant',.2,.6),amg,mat('gold',.1,.5),lambda a:[a.ball((20+4*C(u),4*S(u),3),2.6,amb) for u in np.arange(6)*1.047])
ember_crossbow=xbow(dks,mat('cind',.3,.5,crack=.7,spec=.4),emb,lambda a:(a.ball((23,0,2),4.4,emb),[a.tube([(24,q*3,2),(33,q*6,1)],[2.,.3],dks,.2) for q in(-1,1)]))
# ---- shields: drawn upright, x right, y up
def _oval(s,rx,ry,m,rim,th=3.):
    s.ell((0,0,-3),(rx,ry,th+3),m);P=[(rx*C(u),ry*S(u),0) for u in np.linspace(0,6.2832,33)];s.tube(P,[1.8]*33,rim,.1,n=90)
def _kite(s,w,h,m,rim):
    P=[(-w,h*.86),(0,h),(w,h*.86),(w*.94,-h*.2),(w*.5,-h*.72),(0,-h),(-w*.5,-h*.72),(-w*.94,-h*.2)]
    for p,q in zip(P,P[1:]+P[:1]):s.tri((0,h*.1,3.4),(*p,0),(*q,0),m,1.4,.3)
    s.tube([(*p,.8) for p in P+P[:1]],[1.7]*9,rim,.1,n=80)
def tower_shield(s): # a gate with a lion's mask
    for x in(-9,-3,3,9):s.box((x,0,0),(3.1,20,1.6),wd,rd=.5)
    for y in(-15,0,15):s.box((0,y,1.6),(12.8,1.9,1.5),dks,rd=.4);[s.ell((x,y,3.4),(1.2,1.2,.9),wgd) for x in(-9,-3,3,9)] if y else None
    s.tube([(-12.6,-20,.8),(-12.6,20,.8),(12.6,20,.8),(12.6,-20,.8),(-12.6,-20,.8)],[1.6]*5,dks,.1,n=90)
    [s.tube([(5*C(u),5*S(u),2.6),(9.4*C(u),9.4*S(u),2)],[2.4,.4],wgd,.2) for u in np.arange(10)*.628];s.ell((0,0,3),(6,6.4,3.4),wgd);[s.tube([(q*3.8,2.8,6),(q*1.4,1.4,6.6)],[.8,.5],gor,0) for q in(-1,1)];s.tube([(-2.4,-2.6,6.4),(0,-3.6,6.6),(2.4,-2.6,6.4)],[.7]*3,dks,0)
def thorn_shield(s):
    _oval(s,14,18,mat('chitin',.2,.5,spec=.6),srp,2.4)
    for i in range(10):u=i*.628+.3;s.tube([(12*C(u),15.4*S(u),1),(17*C(u),21*S(u),3)],[2.3,.2],bone,.1)
    for x,y in((-6,7),(6,7),(-6,-7),(6,-7),(0,0)):s.tube([(x,y,3),(x*1.1,y*1.1,10)],[2.8,.3],bone,.1);s.ell((x,y,3),(3.2,3.2,1.6),srp)
def frost_shield(s):
    _kite(s,14,21,frz,stl)
    for i in range(6):
        u=i*1.0472+.5236;s.tube([(0,1,4.6),(9.4*C(u),1+9.4*S(u),3.2)],[1.3,.6],ice,0);[s.tube([(6*C(u),1+6*S(u),4),(6*C(u)+3*C(u+q*.9),1+6*S(u)+3*S(u+q*.9),3.4)],[.9,.4],ice,0) for q in(-1,1)]
    s.cry((0,1,3),(0,1,8),3.2,ice,6);[s.cry((x,-17+abs(x)*.5,0),(x*1.2,-23+abs(x)*.6,0),1.8,frz,5) for x in(-6,0,6)]
def sun_shield(s):
    for u in np.arange(12)*.5236:s.tube([(13*C(u),13*S(u),0),(21.5*C(u),21.5*S(u),0)],[3.2,.3],wgd,.1)
    _oval(s,15,15,dks,wgd,2.6);[s.tube([(6*C(u),6*S(u),4),(11.4*C(u),11.4*S(u),2.8)],[1.5,.5],wgd,0) for u in np.arange(12)*.5236];s.ell((0,0,3.4),(6,6,3.2),wgd);s.ell((0,0,6.4),(3.2,3.2,1.6),emb)
ARM='sun_greatsword serpent_spear heaven_mace scarab_maul ice_greatsword goblin_cleaver star_spear twin_pick luck_pick swift_axe quarry_spade'.split();BOW='bone_longbow twin_bow star_bow'.split();XB='siege_crossbow hive_crossbow ember_crossbow'.split();SH='tower_shield thorn_shield frost_shield sun_shield'.split()
A_=H_.A_;M=H_.M;G=globals();md=lambda n:{'type':'minecraft:model','model':f'{M}:item/{n}'}
def put(n,o,z,disp=None):
    """48x48 picture with depth -> model/texture <n>_hand, through the same road as every other weapon"""
    H_.PK=({('h',n):(o,z),**{('h',n):(o,z)}},{});H_.PK=[{('h',n):(o,z)},{}];c=H_.model(n)
    if disp:p=A_+f'models/item/{n}_hand.json';j=json.load(open(p));j['display']=disp;H_.J(p,j)
    return c
def rot(rx,ry,rz):
    x,y,z=np.radians((rx,ry,rz));X=np.array([[1,0,0],[0,C(x),-S(x)],[0,S(x),C(x)]]);Y=np.array([[C(y),0,S(y)],[0,1,0],[-S(y),0,C(y)]]);Z=np.array([[C(z),-S(z),0],[S(z),C(z),0],[0,0,1]]);return X@Y@Z
def held(r,t,k,left=False,ours=.42): # the game's shield is modelled round the corner of the cube, ours round its middle
    if left:q=(-t[0],*t[1:]);R=rot(r[0],-r[1],-r[2])
    else:q=t;R=rot(*r)
    v=np.array(q)+R@(k*np.array([-8,-8,-6.5]));v=v*([-1,1,1] if left else [1,1,1]);return {'rotation':list(r),'translation':[round(float(x),2) for x in v],'scale':[round(k*ours*1.15,3)]*3}
IDLE={'thirdperson_righthand':held((0,90,0),(10,6,-4),1),'thirdperson_lefthand':held((0,90,0),(10,6,12),1,True),'firstperson_righthand':held((0,180,5),(-10,2,-10),1.25),'firstperson_lefthand':held((0,180,5),(10,0,-10),1.25,True)}
GUARD={'thirdperson_righthand':held((45,135,0),(3.51,11,-2),1),'thirdperson_lefthand':held((45,135,0),(3.51,11,14),1,True),'firstperson_righthand':held((0,180,-5),(-15,5,-11),1.25),'firstperson_lefthand':held((0,180,-5),(5,5,-11),1.25,True)}
BD={'thirdperson_righthand':{'rotation':[-80,260,-40],'translation':[-1,-2,2.5],'scale':[.42]*3},'thirdperson_lefthand':{'rotation':[-80,-280,40],'translation':[-1,-2,2.5],'scale':[.42]*3},'firstperson_righthand':{'rotation':[0,-90,25],'translation':[1.13,3.2,1.13],'scale':[.235]*3},'firstperson_lefthand':{'rotation':[0,90,-25],'translation':[1.13,3.2,1.13],'scale':[.235]*3}}
XD={'thirdperson_righthand':{'rotation':[-90,0,30],'translation':[2,.1,-3],'scale':[.44]*3},'thirdperson_lefthand':{'rotation':[-90,0,120],'translation':[2,.1,-3],'scale':[.44]*3},'firstperson_righthand':{'rotation':[-90,0,35],'translation':[1.13,3.2,1.13],'scale':[.245]*3},'firstperson_lefthand':{'rotation':[-90,0,125],'translation':[1.13,3.2,1.13],'scale':[.245]*3}}
def sq(f,n,k):s=Sculpt();f(s if k==1 else Less(s,k));return s.render(n,n,n/2,n/2,8 if n==48 else 10,halo=False,cov=.40,lc=1.6)
class Less:
    def __init__(q,s,k):q.s=s;q.k=k;q.m=lambda p:tuple(v*k for v in p)
    def tube(q,P,R,m,k=.5,**w):q.s.tube([q.m(p) for p in P],[r*q.k for r in R],m,k*q.k,**w)
    def ell(q,c,r,m,*a):q.s.ell(q.m(c),q.m(r),m,*a)
    def box(q,c,h,m,rot=0,rd=.6):q.s.box(q.m(c),q.m(h),m,rot,rd*q.k)
    def tri(q,a,b,c,m,th=.5,k=0):q.s.tri(q.m(a),q.m(b),q.m(c),m,th*q.k,k*q.k)
    def cry(q,a,b,r,m,n=6):q.s.cry(q.m(a),q.m(b),r*q.k,m,n)
def main():
    sheet=[];H_.J(A_+'models/item/x.json',{});import os;os.remove(A_+'models/item/x.json')
    flat=lambda n,o:(Image.fromarray(o).save(A_+f'textures/item/{n}.png'),sheet.append((n,o)))
    gui=lambda n,fb:H_.J(A_+f'items/{n}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':['gui','ground','fixed'],'model':md(n)}],'fallback':fb}})
    for n in ARM:
        WE[n]=G[n];o,z=draw(G[n],48,.56 if n in('sun_greatsword','star_spear','serpent_spear') else .6,0,(-5,5));put(n,o,z);sheet.append((n,o));flat(n,icon(n))
    for n,D,L in[(n,BD,(0,.5,1.)) for n in BOW]+[(n,XD,(0,.5,1.)) for n in XB]:
        ids=[]
        for i,q in enumerate(L):
            m=n if i==0 else f'{n}_p{i}';o,z=draw(lambda a:G[n](a,q),48,.66 if n in BOW else .7,0,(0,0));put(m,o,z,D);ids.append(m);sheet.append((m,o))
            if i:[os.remove(A_+f'{d}/{m}.json') for d in('items','models/item')]
        if n in XB:
            m=n+'_p3';o,z=draw(lambda a:G[n](a,1.,True),48,.7,0,(0,0));put(m,o,z,D);ids.append(m);sheet.append((m,o));[os.remove(A_+f'{d}/{m}.json') for d in('items','models/item')]
        WE[n]=G[n];flat(n,icon(n));h=[md(i+'_hand') for i in ids]
        pull={'type':'minecraft:condition','property':'minecraft:using_item','on_false':h[0],'on_true':{'type':'minecraft:range_dispatch','property':'minecraft:use_duration' if n in BOW else 'minecraft:crossbow/pull','fallback':h[0] if n in XB else h[1],'entries':[{'threshold':.45,'model':h[1]},{'threshold':.9,'model':h[2]}],**({'scale':.05} if n in BOW else {})}}
        gui(n,pull if n in BOW else {'type':'minecraft:select','property':'minecraft:charge_type','cases':[{'when':['arrow','rocket'],'model':h[3]}],'fallback':pull})
    for n in SH:
        o,z=sq(G[n],48,1);put(n,o,z,IDLE);sheet.append((n,o));j=json.load(open(A_+f'models/item/{n}_hand.json'));H_.J(A_+f'models/item/{n}_block.json',{'parent':f'{M}:item/{n}_hand','display':GUARD})
        flat(n,sq(G[n],32,.64)[0]);gui(n,{'type':'minecraft:condition','property':'minecraft:using_item','on_false':md(n+'_hand'),'on_true':md(n+'_block')})
    W=10;S_=Image.new('RGB',(W*130,(len(sheet)+W-1)//W*130),(120,124,132))
    for i,(n,o) in enumerate(sheet):q=Image.fromarray(o);q=q.resize((q.width*(2 if q.width>40 else 3),)*2,0);S_.paste(q,(i%W*130+10,i//W*130+10),q)
    S_.save('/tmp/a26.jpg',quality=85);print(len(sheet))
if __name__=='__main__':import os;main()
