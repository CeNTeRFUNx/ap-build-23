"""1.13: what only the large benches can make."""
from arms_wild import *
RP.update(lgd=H('2a0f14 5a2a18 8c5420 b8842c dcb450 f0d684 fcf0c0 ffffff'),dks=H('08060c 141019 241d2c 3a3044 564a62 7a6e88 a89eb4 e0d8e8'))
lg=mat('lgd',.1,.5,spec=1.1);dks=mat('dks',.12,.5,spec=.8);stl=mat('iron',.12,.5,spec=.9)
def lord_greatblade(a): # black steel with a river of gold, wings for a guard
    a.tube([(-28,0),(4,0)],[1.7,2.],blk,.2);wrap(a,-24,-5,7,gor);a.ball((-31,0),3.,lg);a.ball((-31,0,2.6),1.5,gor);a.ball((5,0,1),4.,lg);a.ball((5,0,4.4),2.,gor)
    for q in(-1,1):a.tube([(4,q*3,0),(6,q*9,.4),(12,q*14,.3),(20,q*15.4,0)],[2.4,2.3,1.7,.2],lg,.2,n=20);a.tube([(4,q*5,0),(1,q*10,0),(-4,q*12.4,0)],[1.7,1.3,.2],lg,.2,n=14)
    a.plate([(8,-5),(24,-6),(40,-7),(50,-5),(60,0),(50,5),(40,7),(24,6),(8,5)],dks,3.);a.plate([(9,-1.7),(44,-1.7),(54,0),(44,1.7),(9,1.7)],lg,4.2);[a.cry((t,0,3),(t+3,0,3),1.2,gor,4) for t in(16,26,36)]
def lord_maul(a): # a crown on a stick
    a.tube([(-30,0),(26,0)],[1.7,2.2],blk,.3);wrap(a,-26,-8,7,gor);a.ball((-32,0),2.8,lg);a.tube([(34,-12,0),(34,12,0)],[9.6,9.6],dks,.6,n=18)
    for y in(-13,13):a.tube([(26,y,2),(42,y,2)],[2.2,2.2],lg,.2);[a.tube([(x,y,3),(x+(x-34)*.2,y*1.5,1.6)],[1.9,.2],lg,.1) for x in(27,34,41)]
    a.tube([(25,-6,5),(25,6,5)],[1.4,1.4],lg,.1);a.tube([(43,-6,5),(43,6,5)],[1.4,1.4],lg,.1);a.ball((34,0,9),4.2,lg);a.ball((34,0,12),2.6,gor)
def quarry_pick(a): # three picks in one head
    a.tube([(-30,0),(30,0)],[1.7,2.],wd,.4);wrap(a,-26,-12,6,lea if 'lea' in globals() else blk);a.ball((-31,0),2.2,stl);a.tube([(30,-7,0),(30,7,0)],[4.2,4.2],stl,.3);a.ball((30,0,3.6),2.6,mat('ice9',.05,.4,spec=1.2,bias=.15))
    for q in(-1,1):
        a.tube([(30,q*5,0),(28,q*14,0),(20,q*23,0)],[3.8,3.,.3],stl,.3,n=20)
        for x in(-6,6):a.tube([(30+x*.4,q*5,.6),(30+x,q*12,.6),(24+x,q*18,.4)],[2.2,1.9,.2],dn,.2,n=16)
def timber_axe(a): # wide enough for the whole trunk
    a.tube([(-32,0),(34,0)],[1.7,2.],wd,.4);wrap(a,-28,-12,6,lea if 'lea' in globals() else blk);a.ball((-33,0),2.2,stl);a.tube([(25,0,1),(25,3,1)],[4.6,4.6],stl,.2)
    a.plate([(18,2),(32,2),(42,10),(45,21),(34,25),(22,25),(11,20),(13,9)],stl,3.2);a.tube([(45,20,.6),(34,24.6,.6),(22,24.6,.6),(11,19.6,.6)],[1.1,1.5,1.5,1.1],mat('ice9',.05,.4,spec=1.2,bias=.2),.1);a.tube([(25,-2,1),(24,-11,.4)],[3.2,.4],stl,.2);[a.ball((x,8,3.4),1.1,gd) for x in(21,29)]
RP.update(bnv=H('0a0810 17121f 292138 41365a 5f5080 8676a8 b8aad0 ece6f6'))
bnv=mat('bnv',.14,.5,spec=.8);bst=mat('iron',.2,.6,spec=.8,bias=-.06);red=mat('gore',.15,.5)
def banner_axe(a): # the captain's: a door cut down to a blade, his rag tied under it
    a.tube([(-32,0),(38,0)],[1.8,2.1],wd,.5);wrap(a,-28,-10,7,bnv);a.ball((-33,0),2.6,bst);a.tube([(26,-3,.6),(26,4,.6)],[4.4,4.4],bst,.3)
    a.plate([(22,2),(33,2),(35,9),(41,13),(50,16),(48,25),(38,30),(26,31),(14,29),(5,23),(8,18),(18,13),(21,9)],dks,2.6);a.plate([(50,16),(48,25),(38,30),(26,31),(14,29),(5,23),(9,28),(18,34),(30,36),(43,34),(53,26)],bst,1.9);[a.ball((x,y,3.),1.1,bst) for x,y in((24,8),(31,8),(27,19))];a.tube([(16,20,2.6),(27,17,3),(38,19,2.6)],[.9,1.1,.9],red,.1,n=10)
    a.tube([(24,-3,0),(18,-12,.4),(22,-20,.2)],[3.4,2.2,.3],bst,.2);[a.tube([(14-i*3,-1,3),(10-i*4,-9-i*2,3),(13-i*4,-17-i*2,2)],[1.7,1.5,.4],red,.4,n=10) for i in range(2)]
def banner_hook(a): # what the hangman threw
    a.tube([(-32,0),(2,0)],[2.,2.2],wd,.5);wrap(a,-29,-3,8,mat('ant',.2,.6));a.ball((3,0),3.2,bst)
    p=[(6,0),(11,3),(17,5),(23,4),(28,0),(33,-4)]
    for i,(x,y) in enumerate(p):a.tube([(x-2.4,y-1.6,0),(x,y+1.4,1.4),(x+2.6,y+.6,0)],[1.5,1.6,1.5],bst if i%2 else bnv,.1,n=8);a.tube([(x-2.4,y-1.6,0),(x,y-2.6,-.6),(x+2.6,y+.6,0)],[1.4,1.4,1.4],bst if i%2 else bnv,.1,n=8)
    a.tube([(35,-5,0),(44,-8,1),(53,-3,1),(55,7,1),(48,14,.6),(41,11,.4)],[2.8,3.2,3.2,2.8,2.,.3],bst,.3,n=26);a.tube([(53,-3,1),(58,-9,.4)],[2.2,.3],bst,.2)
def siege_maul(a): # a ram's head on a mast
    a.tube([(-34,0),(24,0)],[2.,2.4],wd,.5);wrap(a,-28,-8,6,bnv);a.ball((-35,0),2.8,bst);a.plate([(22,-17),(42,-17),(42,17),(22,17)],dks,7.);a.plate([(24,-13),(40,-13),(40,13),(24,13)],bnv,7.8)
    for y in(-15,0,15):a.plate([(20,y-2.2),(44,y-2.2),(44,y+2.2),(20,y+2.2)],bst,8.6);[a.ball((x,y,9.6),1.2,gd if y==0 else dks) for x in(25,39)]
    for q in(-1,1):a.plate([(23,q*17),(41,q*17),(37,q*23),(27,q*23)],bst,5.4);[a.tube([(x,q*20,z),(x,q*28,z*.8)],[1.9,.3],bst,.1,n=6) for x,z in((27,2),(37,2),(32,3.6))]
    a.ball((32,-7.5,8.6),2.,red);a.ball((32,7.5,8.6),2.,red)
def king_flail(a): # his own chain and the ball at the end of it, the crown still on
    a.tube([(-32,0),(0,0)],[2.,2.4],bnv,.4);wrap(a,-28,-5,7,red);a.ball((-33,0),2.8,gd);a.ball((1,0),3.4,gd)
    for i in range(6):x=6+i*4.4;y=2.6*np.sin(i*.9);a.tube([(x-2,y-1.4,0),(x,y+1.5,1.2),(x+2.2,y+.4,0)],[1.5,1.5,1.5],bst,.1,n=8);a.tube([(x-2,y-1.4,0),(x,y-2.4,-.4),(x+2.2,y+.4,0)],[1.4,1.4,1.4],bst,.1,n=8)
    a.ball((43,0,0),11.6,bnv);[a.tube([(43+C(u)*10,S(u)*10,2),(43+C(u)*19,S(u)*19,1)],[2.6,.3],bst,.2,n=8) for u in np.arange(8)*.7854+.2];a.tube([(37,-7,7),(37,7,7)],[1.7,1.7],gd,.1);[a.tube([(37,y,7.6),(30,y*1.15,7)],[1.7,.4],gd,.1,n=6) for y in(-6,-2,2,6)];a.ball((45,0,10.4),2.8,red)
def keeper_lamp(a): # his pole, his light, and the hook he pulled boats in with
    a.tube([(-36,0),(22,0)],[1.7,2.],wd,.4);wrap(a,-30,-12,7,bnv);a.ball((-37,0),2.4,bst);a.ball((22,0),3.,gd)
    a.tube([(22,2,0),(27,9,1),(35,12,1)],[1.8,1.7,1.4],bst,.2,n=18);a.tube([(35,12,1),(35,8,1)],[.8,.8],bst,.1,n=6)
    a.tube([(29,6.6,2),(41,6.6,2)],[2.2,2.2],gd,.1,n=10);a.tube([(30,-6.6,2),(40,-6.6,2)],[1.9,1.9],gd,.1,n=10);a.ball((35,0,2),5.8,mat('gold',.05,.3,spec=1.4,bias=.3));a.ball((35,0,6),3.,mat('silk',.05,.3,spec=1.6,bias=.4));[a.tube([(x,6,5),(x,-6,5)],[.7,.7],bst,.1,n=8) for x in(30.4,39.6)]
    a.tube([(22,0,0),(46,-1,0),(56,-2,0)],[2.,1.9,.3],bst,.2,n=26);a.tube([(47,-1,.4),(54,-9,.4),(47,-14,.3),(41,-12,.2)],[1.8,1.9,1.4,.3],bst,.2,n=22)
def wreck_cutlass(a): # a broad blade eaten by salt, a guard made of a shell
    a.tube([(-22,0),(0,0)],[1.8,2.],lea if 'lea' in globals() else blk,.3);wrap(a,-19,-3,6,gd);a.ball((-23,0),2.6,gd)
    a.tube([(-22,-2,1),(-16,-10,1.4),(-6,-12,1.6),(2,-7,1.6)],[1.3,1.6,1.8,2.2],gd,.2,n=24);a.ball((-1,-6,1),5.4,mat('rust',.3,.5));[a.tube([(-1,-6,4),(-1+C(u)*6,-6+S(u)*6,3)],[1.2,.4],mat('bone',.1,.4,bias=.1),.1,n=6) for u in(2.6,3.4,4.2,5.,5.8)]
    a.plate([(2,-3),(16,-4),(30,-3),(44,1),(54,8),(58,15),(50,13),(40,9.6),(28,6.4),(14,4.6),(3,4)],stl,2.8);a.tube([(2,-3,.6),(16,-4,.6),(30,-3,.6),(44,1,.6),(57,13.6,.4)],[.9,1.1,1.1,1.,.3],mat('ice9',.05,.4,spec=1.2,bias=.2),.1,n=40);a.tube([(6,2,2.8),(20,2.6,2.8),(34,5,2.6),(44,8,2.2)],[.8,.9,.8,.3],mat('ice9',.1,.4,bias=-.3),.1,n=24)
def loom_needle(a): # a needle as long as a man; the thread is still in it
    n9=mat('dks',.08,.4,spec=1.2,bias=.12)
    a.plate([(-14,-3.4),(4,-3.8),(30,-3.),(50,-1.6),(66,0),(50,1.6),(30,3.),(4,3.8),(-14,3.4)],n9,3.2);a.tube([(-12,0,3),(20,0,3),(60,0,1.4)],[.8,.9,.3],lg,.1,n=50)
    a.tube([(-14,3.4,0),(-24,6.4,0),(-34,4,0),(-38,0,0),(-34,-4,0),(-24,-6.4,0),(-14,-3.4,0)],[2.2,2.2,2.,2.2,2.,2.2,2.2],lg,.2,n=60);a.ball((-39,0,1),2.8,gor);a.ball((-14,0,3),3.,lg);a.ball((-14,0,5.4),1.6,gor)
    for i in range(5):a.tube([(-9+i*2.6,-4.6,0),(-8+i*2.6,0,4.2),(-7+i*2.6,4.6,0)],[1.2,1.4,1.2],red,.3,n=12)
    a.tube([(-26,0,1),(-20,-7,3),(-8,-11,2),(6,-9,2),(16,-14,1),(24,-12,.6)],[1.,1.,1.,.9,.7,.3],red,.3,n=40)
NEW={f.__name__:f for f in(keeper_lamp,wreck_cutlass,loom_needle,lord_greatblade,lord_maul,quarry_pick,timber_axe,banner_axe,banner_hook,siege_maul,king_flail)}
if __name__=='__main__':
    import pickle
    WE.update(NEW);r={};NEW=dict(list(NEW.items())[:4])
    for n in NEW:r[('i',n)]=icon(n);r[('h',n)]=draw(WE[n],48,.52 if n=='wreck_cutlass' else .60 if n not in('lord_maul','siege_maul','banner_axe') else .64,0,(-5,5))
    f='/home/claude/work/v4/arms.pkl';old=pickle.load(open(f,'rb'));old.update(r);pickle.dump(old,open(f,'wb'))
    S_=Image.new('RGB',(1200,300),(120,124,132))
    for i,n in enumerate(list(NEW)[:4]):q=Image.fromarray(r[('h',n)][0]).resize((288,288),0);S_.paste(q,(i%4*300+6,6),q);q=Image.fromarray(r[('i',n)]).resize((80,80),0);S_.paste(q,(i%4*300,0),q)
    S_.save('/tmp/m1.jpg',quality=88)
