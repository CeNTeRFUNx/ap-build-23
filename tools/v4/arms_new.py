"""0.6: eleven weapons, each with a mechanism of its own. Imported by arms.py."""
import arms as Z
from arms import *
from arms import mo,moe,nav,we,wee,ru,rue,fl,to,toe,pri,prg,ci,hot,vs,vse,lea
ye=mat('amber' if 'amber' in RP else 'fire',.05,spec=.9,glow=1,bias=.0)
def ballista(a): # a crossbow of ribs
    a.tube([(-20,-5,0),(-10,-1,0),(8,0,0),(30,0,0)],[2.6,2.4,2.8,2.2],nav,.5,n=18);a.tube([(-20,-5,0),(-24,-10,0)],[2.6,1.8],nav,.4);wrap(a,-9,-2,4,mo);a.tube([(-2,-2,0),(-4,-8,0)],[1.5,1.1],nav,.3)
    for q in(-1,1):a.tube([(26,q*1,1),(30,q*8,1),(25,q*15,.6),(17,q*20,0)],[2.4,2.2,1.7,.3],bone,.5,n=18);a.tube([(17,q*19.6,.4),(4,0,1.6)],[.35,.35],mat('silk',0,bias=.25));a.tube([(20,q*1,1),(23,q*6,1),(19,q*11,0)],[1.5,1.2,.2],bone,.4)
    a.tube([(2,0,3),(38,0,3)],[.9,.9],mo,.1);a.plate([(36,-3),(46,0),(36,3)],moe,2.);a.ball((6,0,3.4),1.6,prg);[a.ball((12+k*6,0,2.4),1.4,bone) for k in range(3)]
def mirror(a): # wide glass blade, a silver frame
    grip(a,nav,mat('silk',.1),-15,1);a.ball((-16,0),2.2,mo);a.tube([(3,-10,0),(5,-4,1),(4,0,1.6),(5,4,1),(3,10,0)],[.4,1.9,2.4,1.9,.4],mo,.4,n=18)
    a.plate([(6,-5),(30,-6),(40,-3),(46,0),(40,3),(30,6),(6,5)],pri,1.6);[a.tube([(6,q*5,.8),(30,q*6,.8),(40,q*3,.6),(46,0,.2)],[1.,1.,.8,.3],mo,.2,n=16) for q in(-1,1)]
    a.tube([(9,-3,2),(20,3,2)],[.5,.5],prg,0);a.tube([(16,-4,2),(32,4,2)],[.8,.8],prg,0);a.tube([(29,-4,2),(38,1,1.6)],[.4,.4],prg,0);a.ball((4,0,3),1.9,prg)
def twinblade(a): # a blade at either end
    a.tube([(-14,0),(16,0)],[1.3,1.3],wood);wrap(a,-8,10,8,grn)
    a.tube([(16,0,0),(26,-3,0),(36,-2,0),(45,5,0)],[2.6,3.4,2.6,.2],to,.6,n=20,flat=2.2);a.tube([(18,2,.7),(28,1,.7),(38,3,.5)],[.4,.7,.2],toe,.2)
    a.tube([(-14,0,0),(-20,3,0),(-24,2,0),(-27,-4,0)],[2.4,3.2,2.2,.2],to,.6,n=16,flat=2.);[a.ball((t,0,1),2.2,mat('gold',.1,.4)) for t in(15,-13)];a.ball((15,0,3),1.1,ven);a.ball((-13,0,3),1.1,ven)
def knuckles(a): # iron over a fist, with teeth
    a.tube([(-12,-6,0),(-12,6,0)],[2.4,2.4],lea,.3);a.tube([(-12,-6,0),(0,-9,0)],[1.8,2.2],iron,.3);a.tube([(-12,6,0),(0,9,0)],[1.8,2.2],iron,.3);a.tube([(2,-11,1),(5,-4,1.6),(5,4,1.6),(2,11,1)],[3.4,4.2,4.2,3.4],iron,.5,n=16)
    for i,s in enumerate((-9,-3,3,9)):a.cry((6,s,1.4),(17-abs(s)*.3,s*1.1,1),2.3,ru,5);a.ball((5,s,4),1.2,blk)
    [a.tube([(-9,s,2.6),(-1,s,3)],[.8,.8],fl,.2) for s in(-3,3)]
def scythe(a): # the blade is a row of faces
    a.tube([(-24,3,0),(-8,-1,0),(12,1,0),(32,-1,0)],[1.2,1.5,1.5,1.8],vs,.6,n=22);wrap(a,-10,2,5,mat('void',.1))
    a.tube([(31,-3,0),(38,6,0),(34,17,0),(24,24,0),(10,27,0)],[2.4,4.2,3.6,2.4,.2],vse,.7,n=26,flat=2.4);a.tube([(35,2,1.4),(35,12,1.4),(28,20,1),(16,24,.6)],[.5,.9,.8,.2],prg,.2,n=18)
    a.ball((32,0,1),4.,bone);a.ball((31,-1.6,4.4),1.1,prg);a.ball((34,1,4.4),1.1,prg);[a.ball((x,y,2.),1.5,prg) for x,y in((33,10),(29,16),(21,20.6))]
def mortar(a): # an egg sac with a throat
    a.tube([(-16,-5,0),(-6,-1,0),(6,0,0)],[2.,2.4,3.6],blk,.5);wrap(a,-13,-5,4,silk);a.ball((8,0,0),7.4,mat('silk',.15,.5));[a.ball((8+4.6*C(u),4.6*S(u),4.4),1.9,mat('lilac' if 'lilac' in RP else 'silk',.1,.4)) for u in(.3,1.5,2.7,3.9,5.2)]
    a.tube([(12,0,0),(24,0,0),(34,0,0)],[5.,4.2,5.6],we,.6,n=18);a.ball((35,0,2),3.6,mat('pit',0) if 'pit' in RP else blk)
    for q in(-1,1):
        for k in range(2):a.tube([(16+k*7,q*3,1),(20+k*7,q*9,1.4),(29+k*6,q*8,1),(33+k*5,q*4.6,.6)],[1.4,1.2,1.,.2],blk,.4,n=14)
def harpoon(a):
    a.tube([(-24,0),(28,0)],[1.2,1.4],nav);wrap(a,-6,3,5,mo);a.plate([(28,-3),(34,-5),(48,0),(34,5),(28,3)],mo,2.2)
    for q in(-1,1):a.tube([(38,q*3,0),(32,q*8,0),(24,q*10,0)],[1.8,1.6,.2],mo,.3);a.tube([(26,0,1.6),(18,q*4,1),(12,q*1,1.6)],[.6,.6,.4],mat('gold',.1,.4),.2)
    a.tube([(28,0,2.4),(35,-1.4,2.4),(38,1.4,2),(46,0,1)],[.7,.7,.7,.2],prg,0,n=12);[a.ball((x,0,1.4),2.,mat('gold',.1,.4)) for x in(26,12)];a.tube([(p[0]-30,p[1]*.5-4,1) for p in arc((8,0),7,60,300)],[.6]*9,iron,.2,n=18)
def whip(a): # vertebrae on a cord
    grip(a,blk,silk,-18,-4);a.ball((-19,0),2.2,we);P=[(-2,0),(8,-5),(20,-6),(30,0),(33,9),(26,16),(15,16),(9,10),(14,5),(21,7)]
    a.tube([(*p,0) for p in P],[1.4]*9+[.4],blk,.3,n=40);T=np.linspace(0,len(P)-1.2,15)
    for j,t in enumerate(T):i=int(t);f=t-i;x=P[i][0]*(1-f)+P[i+1][0]*f;y=P[i][1]*(1-f)+P[i+1][1]*f;dx,dy=P[i+1][0]-P[i][0],P[i+1][1]-P[i][1];l=(dx*dx+dy*dy)**.5;r=2.5-j*.09;a.ball((x,y,.8),r,bone);a.tube([(x,y,1),(x-dy/l*(r+2.4)-dx/l,y+dx/l*(r+2.4)-dy/l,.8)],[1.1,.15],bone,.2)
    a.tube([(21,7,1),(26,4,.6),(27,-1,0)],[1.6,1.2,.15],gor,.3)
def totem(a): # a spider's head on a pole, web between its legs
    staff(a,blk,.6);wrap(a,-10,-1,5,silk);a.ball((28,0,1),5.4,we);[a.ball((29+x,y,5.4),r,gor) for x,y,r in((1.6,-1.9,1.3),(1.6,1.9,1.3),(-1.8,-1.1,.8),(-1.8,1.1,.8))]
    for q in(-1,1):
        for k,(l,h) in enumerate(((13,-8),(15,1),(13,10))):a.tube([(27,q*3,.4),(29+h*.5,q*l*.7,1),(30+h,q*l,.6),(33+h*1.4,q*(l-3),0)],[1.5,1.3,1.,.15],blk,.4,n=14)
        a.tube([(24,q*9,.4),(30,q*12,.4),(38,q*10,.4)],[.4]*3,silk,.1);a.tube([(26,q*7,.4),(31,q*8.6,.4),(37,q*7,.4)],[.4]*3,silk,.1)
def fangs(a): # a fan of three
    for i,(q,z) in enumerate(((-26,0),(0,1.6),(26,0))):
        u=np.radians(q);P=lambda t,s:(-10+(t+10)*C(u)-s*S(u),(t+10)*S(u)+s*C(u),z)
        a.tube([P(-8,0),P(4,0)],[1.5,1.7],lea if i!=1 else blk,.4);a.ball(P(-9,0),1.7,mat('gold',.1,.4));a.tube([P(5,-4),P(6,0),P(5,4)],[.5,1.6,.5],mat('gold',.1,.4),.3);a.tube([P(7,0),P(16,-1.6),P(26,1),P(33,5)],[2.6,2.8,2.,.15],bone if i!=1 else to,.4,n=16,flat=1.8)
def saw(a): # butcher's engine
    a.tube([(-16,-3,0),(-8,0,0)],[2.,2.],iron,.4);a.tube([(-16,-3,0),(-14,-10,0),(-4,-10,0),(0,-5,0)],[1.6,1.6,1.6,1.4],iron,.3,n=14);a.s.box(a.p(3,0,0),(8*a.k,7*a.k,4*a.k),ci,0,.8*a.k,0);a.tube([(3,6,1),(1,13,1)],[2.2,2.6],iron,.3);a.ball((1,13.6,2),1.8,hot);[a.tube([(x,-4,4.6),(x,4,4.6)],[.7,.7],hot,.1) for x in(0,4)]
    a.plate([(10,-3.6),(40,-4),(46,0),(40,4),(10,3.6)],iron,2.);a.tube([(12,0,2.2),(41,0,2)],[.8,.5],fl,.3)
    for k in range(8):x=12+k*4;[a.cry((x,q*3.6,.6),(x+3,q*8,.4),1.8,mat('bone',.1),4) for q in(-1,1)]
    a.cry((45,0,.6),(50,3,.4),1.8,mat('bone',.1),4)
def stock(a,m,b=lea): # a gun's wooden half: butt, wrist, trigger
    a.tube([(-24,-7,0),(-18,-5,0),(-10,-1,0),(2,0,0)],[4.4,3.6,2.4,2.6],m,.6,n=18);a.tube([(-25,-11,0),(-24.6,-3,0)],[1.6,1.6],iron,.3);wrap(a,-12,-6,3,b);a.tube([(-6,-2,0),(-4,-6,0),(1,-6,0),(2,-2,0)],[.7,.7,.7,.7],iron,.2,n=12);a.tube([(-2.4,-2,0),(-2,-5,0)],[.6,.5],mat('gold',.1,.4),.1)
def musket(a): # long and silver, a moon for a lock
    stock(a,nav);a.tube([(0,0,0),(30,1,0),(48,1,0)],[2.4,1.9,1.9],nav,.4,n=18);a.tube([(2,3,.6),(50,3,.6)],[1.7,1.5],mo,.2);a.tube([(49,3,.6),(53,3,.6)],[2.4,2.4],moe,.2);[a.tube([(x,-.6,1),(x,4.8,1)],[1.5,1.5],mo,.1) for x in(14,26,38)]
    a.tube([(p[0]-2,p[1]+6,2) for p in arc((0,0),4.6,70,290)],[.5,1.2,1.6,1.6,1.7,1.6,1.6,1.2,.5],moe,.3,n=20);a.ball((-2,6,2.4),1.7,prg);a.tube([(18,6.4,1),(30,6.4,1)],[1.5,1.5],iron,.2);a.ball((31,6.4,1.2),1.5,prg)
def shotgun(a): # two throats of bone
    stock(a,blk,ru);[a.tube([(0,y,z),(20,y,z),(34,y,z)],[2.6,2.4,3.2],bone,.4,n=16) for y,z in((2.4,1),(-1.6,.4))];[a.ball((35.4,y,z+.8),1.8,mat('pit',0) if 'pit' in RP else blk) for y,z in((2.4,1.4),(-1.6,.8))]
    a.tube([(6,-4,1),(22,-4,1)],[2.4,2.],mat('flesh' if 'flesh' in RP else 'crimson',.3,.5),.8);[a.tube([(x,-4.6,2),(x+1,5,2.6)],[.8,.8],gor,.3) for x in(8,14,20)];a.ball((1,5,2),2.8,bone);[a.ball((1.6+q,5.4,4.4),.8,ru) for q in(-1.2,1.2)]
    [a.tube([(30+k*2,5,1.6),(32+k*2,8.4,1.4)],[.9,.15],bone,.2) for k in range(3)]
def repeater(a): # a wasp nest with stings for bullets
    stock(a,mat('horn',.3,.5));a.ball((8,-1,0),7.,mat('amber' if 'amber' in RP else 'gold',.35,.5));[a.tube([(8+x,-7.2+abs(x)*.5,1.5),(8+x,5.4-abs(x)*.5,1.5)],[1.1,1.1],blk,.3) for x in(-4,0,4)]
    [a.tube([(13,y,z),(34,y*.8,z)],[1.3,1.],to,.2) for y,z in((-2.4,1),(0,2.2),(2.4,1),(0,-.4))];[a.tube([(x,-3.4,1),(x,3.4,1)],[1.2,1.2],toe,.2) for x in(18,28)];[a.cry((34,y*.8,1),(40,y*.8,1),1.3,ven,4) for y in(-2.4,0,2.4)]
    a.tube([(2,5,1),(8,11,1),(16,9,1)],[.8,.8,.2],to,.3,n=12);a.tube([(12,5,0),(6,14,-1),(-2,16,-1)],[.3,2.6,.4],mat('silk',.1,bias=.1),.3,flat=.3)
def rifle(a): # glass in a frame
    stock(a,mat('teal' if 'teal' in RP else 'stone',.2,.5));a.plate([(2,-3),(44,-2),(50,0),(44,4),(2,5)],pri,2.);a.tube([(2,5.4,1.6),(44,4.4,1.6)],[.9,.8],mo,.1);a.tube([(2,-3.4,1.6),(44,-2.4,1.6)],[.9,.8],mo,.1);[a.tube([(x,-3.4,2),(x+3,5.2,2)],[.7,.7],mo,.1) for x in(12,24,36)]
    a.tube([(5,1,2.4),(46,1,2.4)],[.7,.7],prg,0);a.cry((44,1,1),(54,1,1),3.,pri,5);a.tube([(8,8,1),(20,8,1)],[1.6,1.6],iron,.2);a.ball((21,8,1.4),1.6,prg);[a.tube([(x,5,1),(x,8,1)],[.7,.7],iron,.1) for x in(10,18)]
def dragon(a): # somebody small and angry on a tank
    a.tube([(-22,-4,0),(-8,-3,0)],[5.4,5.4],mat('crimson',.25,.5,spec=.7),.6);a.tube([(-22,-4,0),(-25,-4,0)],[3.,1.4],iron,.4);[a.tube([(x,-9,2),(x,1,2)],[1.,1.],iron,.2) for x in(-18,-11)];a.tube([(-6,-2,0),(0,-9,0)],[2.2,1.7],lea,.4);a.tube([(-6,-2,0),(20,1,0)],[2.6,2.2],iron,.4);a.tube([(-14,2,1),(-4,7,1),(12,5,1)],[.9,.9,.9],hot,.2,n=14)
    a.ball((26,2,0),6.,ci);a.tube([(26,4,0),(38,5,0),(43,3,0)],[5.,3.6,2.],ci,1.2);a.tube([(26,-1,0),(36,-3,0),(40,-2.4,0)],[3.6,2.4,1.2],ci,.8);a.ball((36,1,1),2.4,hot);a.ball((29,5.6,4.6),1.4,hot);[a.tube([(24,7,q),(16,13,q*1.4),(10,13,q*1.4)],[1.7,1.2,.2],bone,.4,n=12) for q in(-1.4,1.6)];[a.tube([(33+k*3,2.4,2.6),(33.6+k*3,.2,2.8)],[.7,.15],bone,.1) for k in range(4)]
def bomber(a): # a brass funnel, coals inside
    stock(a,wood);a.tube([(0,1,0),(14,1,0),(26,1,0),(36,1,0)],[3.4,3.,4.2,7.6],mat('gold',.25,.5,spec=1.),.5,n=18);a.ball((37.4,1,1.6),5.2,mat('pit',0) if 'pit' in RP else blk);a.ball((37,1,3.6),2.6,hot);a.tube([(35,-6.6,2),(36.6,1,5),(35,8.6,2)],[1.1,1.1,1.1],ci,.2,n=14)
    a.ball((6,-6,0),4.6,ci);[a.ball((6+x,-6+y,4),1.1,hot) for x,y in((-1.6,1),(1.4,-1),(.4,2.4))];a.tube([(6,-2,0),(6,1,0)],[1.6,1.6],iron,.2);a.tube([(2,5,1),(-2,9,1),(-5,8,1)],[1.2,1.1,.6],iron,.3,n=10);[a.tube([(x,-2.4,1.4),(x,4.4,1.4)],[.9,.9],ci,.1) for x in(10,18)]
def pistol(a): # short, folded round a hole
    a.tube([(-14,-11,0),(-9,-4,0),(-4,1,0)],[3.,2.8,3.],vs,.6,n=14);wrap(a,-14,-9,3,blk);a.tube([(-6,2,0),(10,3,0),(28,3,0)],[3.4,3.2,2.6],vse,.5,n=16);a.ball((8,3,2),5.,vs);a.ball((8,3,5.6),2.8,prg);a.ball((8,3,7.4),1.4,mat('pit',0) if 'pit' in RP else blk)
    for q in(-1,1):a.tube([(26,3+q*2,1),(34,3+q*6,1),(42,3+q*2,1)],[1.7,1.4,.2],vse,.4,n=14)
    a.ball((36,3,1),1.9,prg);a.tube([(-2,-1,0),(1,-6,0),(5,-2,0)],[.7,.7,.7],iron,.2,n=10);a.tube([(-4,5,1),(2,9,1),(12,8,1)],[.5,1.,.2],prg,.2)
def netgun(a): # four barbs and a ball of thread between them
    stock(a,blk,silk);a.tube([(0,0,0),(18,0,0)],[3.,3.4],we,.5);a.ball((10,-6,0),4.8,silk);[a.tube([(6+k*2.4,-10,1.4),(9+k*2,-1.4,1.8)],[.5,.5],mat('silk',0,bias=.2),.1) for k in range(4)]
    for q,z in((-1,1.4),(1,1.4),(-.4,-1.4),(.4,3)):a.tube([(17,q*3,z),(28,q*9,z),(38,q*8,z),(44,q*4,z)],[1.6,1.4,1.1,.2],blk,.4,n=16)
    [a.tube([(x,-w_,1.6),(x+3,0,2),(x,w_,1.6)],[.4,.4,.4],silk,.1,n=12) for x,w_ in((24,6.6),(29,8.4),(35,8.2),(40,6))];a.tube([(20,0,2),(42,0,2)],[.4,.4],silk,.1);a.ball((22,0,2),2.4,silk)
def shards(a): # a hilt; the blade hangs in pieces around it
    grip(a,nav,mat('silk',.1),-22,-6);a.ball((-23,0),2.4,moe);a.tube([(-5,-9,0),(-3,0,1.4),(-5,9,0)],[.4,2.4,.4],mo,.4,n=14);a.ball((-2,0,2),2.,prg)
    for x,y,l,r in((4,0,9,.0),(14,3,10,.3),(15,-4,9,-.35),(26,0,11,.1),(35,5,8,.5),(36,-4,9,-.4),(46,1,8,.1)):a.plate([(x,y-2.2),(x+l*C(r),y+l*S(r)-.6),(x+l*C(r)+1.6,y+l*S(r)+.4),(x+l*.4,y+2.8)],moe,1.6)
    [a.ball((x,y,1),.7,prg) for x,y in((10,-3),(22,5),(23,-5),(32,-1),(43,6))]
def grimoire(a): # an open book nobody should read
    for q in(-1,1):a.plate([(8,0),(9,q*17),(34,q*18),(36,0)],mat('wine' if 'wine' in RP else 'crimson',.3,.5),1.8);a.plate([(10,q*1),(11,q*15,),(32,q*16),(34,q*1)],mat('oldbone',.2,.5,bias=.1),2.8);[a.tube([(13+k*4.4,q*4,3.2),(13.6+k*4.4,q*(12.6-k%2*3),3.2)],[.6,.5],blk,.0) for k in range(5)]
    a.tube([(6,0,1),(38,0,1)],[1.8,1.8],mat('gold',.15,.5),.3);[a.ball((x,q*17,2),1.7,mat('gold',.15,.5)) for x in(9,34) for q in(-1,1)];a.ball((22,0,5),4.2,mat('silk',.05,bias=.1));a.ball((22,0,8),2.4,gor);a.ball((22,0,9.6),1.2,mat('pit',0) if 'pit' in RP else blk);[a.tube([(22+4*C(u),4*S(u),5),(22+8.4*C(u),8.4*S(u),4)],[1.,.2],blk,.3) for u in np.arange(8)*.785+.39]
    a.tube([(6,-3,2),(-4,-6,2),(-10,-3,2)],[.9,.9,.6],gor,.2,n=12)
MORE=dict(moon_ballista=ballista,prism_mirror=mirror,venom_twinblade=twinblade,blood_knuckles=knuckles,void_scythe=scythe,web_mortar=mortar,moon_harpoon=harpoon,web_whip=whip,web_totem=totem,venom_fangs=fangs,cinder_saw=saw,moon_musket=musket,blood_shotgun=shotgun,venom_repeater=repeater,prism_rifle=rifle,cinder_dragon=dragon,cinder_bomber=bomber,void_pistol=pistol,web_netgun=netgun,moon_shards=shards,web_grimoire=grimoire)
if __name__=='__main__':
    import pickle
    WE.update(MORE);r={}
    for n in MORE:r[('i',n)]=icon(n);r[('h',n)]=draw(WE[n],48,.60 if n in('void_scythe','web_whip') else .66 if n not in('blood_knuckles','venom_fangs') else .8,0,(-4.5,4.5))
    f='/tmp/arms.pkl';old=pickle.load(open(f,'rb')) if os.path.exists(f) else {};print(len(old));old.update(r);pickle.dump(old,open(f,'wb'))
    S_=Image.new('RGB',(6*300,4*300),(120,124,132))
    for i,n in enumerate(MORE):q=Image.fromarray(r[('h',n)][0]).resize((288,288),0);S_.paste(q,(i%6*300+6,i//6*300+6),q);q=Image.fromarray(r[('i',n)]);q=q.resize((96,96),0);S_.paste(q,(i%6*300,i//6*300),q)
    S_.save('/tmp/m.jpg',quality=92)
