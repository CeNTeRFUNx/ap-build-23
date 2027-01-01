"""2.5: the knight again: a tall man in armour, every plate a tilted point with a bright rim. Three to choose from."""
from lords27h import *
from lords27h import ALL
A,T,G,R='y_blk','z_iron','y_ember','y_red'
def blk(x,y,z,w_,h,d,r=A,t=4,**k):return Q(x,y,z,w_,h,d,r,t,**{'gy':(.9,-1.1),'e':.5,'blot':16,**k})
def point(w_,h,d,r=A,tr=T,rim=1.3,ridge=True): # a plate that hangs from its pivot and ends in a point; the rim shows round it
    o=[];y=0
    for f,k in((1,.5),(.74,.2),(.46,.17),(.2,.13)):
        a=w_*f;hh=h*k;y-=hh;o+=[blk(-a/2,y,-d/2,a,hh+.1,d,r,4.4),Q(-a/2-rim,y-rim,-d/2+.9,a+2*rim,hh+rim,d-1,tr,5,gy=(.5,-.5))]
    return o+([Q(-.8,-h*.9,-d/2-.9,1.6,h*.86,1.4,tr,5.4,gy=(.6,-.6))] if ridge else [])
def side(L,d,th,s,r=A,tr=T,rim=1.3): # the same lying on its side, pointing away from the body
    o=[];x=0
    for f,k in((1,.46),(.78,.22),(.5,.18),(.22,.14)):
        a=d*f;l=L*k;x0=x if s>0 else -x-l;o+=[blk(x0-.05,0,-a/2,l+.1,th,a,r,4.6),Q((x0 if s>0 else x0-rim),-.9,-a/2-rim,l+rim,th*.62,a+2*rim,tr,5,gy=(.5,-.5))];x+=l
    return o
def sword(L=132,W=15,red=True):
    o=[Q(-1.9,-26,-1.9,3.8,34,3.8,'z_wood',3.4),*[Q(-2.3,-23+i*6,-2.3,4.6,2.2,4.6,R,4) for i in range(5)],*bl(0,-32,0,7,7,7,T,5),Qg(-1.6,-30.4,-4.2,3.2,3.2,1,G,3),*bl(0,6,0,13,11,9,A,5),Qg(-2.6,9,-5.2,5.2,5.2,1.2,G,3)]
    y=16;n=[(1.2,.07),(1.,.07),(.9,.2),(.94,.2),(1.,.16)]+[(1-.9*(i+.5)/10,.03) for i in range(10)]
    for f,k in n: # one fire down the middle, one bright edge each side, then a long point
        a=W*f;h=L*k;o+=[blk(-a/2,y,-1.9,a,h+.1,3.8,A,3.6,cut=16),Q(-a/2-1.9,y,-.8,2.3,h+.1,1.6,T,6.2),Q(a/2-.4,y,-.8,2.3,h+.1,1.6,T,6.2)]
        if f>.3:o+=[Q(-min(2.9,a*.3),y,-2.2,min(5.8,a*.6),h+.1,4.4,R,3.4),Qg(-1.2,y,-2.5,2.4,h+.1,5,G,1.6)]
        y+=h
    return o
def body(wide=1.,lean=9,arm=1.,cape=True,sh=((22,24,-26),(24,28,8),(21,25,36),(17,21,60)),swrot=(20,0,-101),face=0,red=(1,),hunch=0):
    c=wide;P=[('body',None,(0,72,3),(lean,0,0),[*bl(0,-9,0,27*c,10,18,A,3.6),*bl(0,-1,0,26*c,4,19,'z_wood',4),Q(-5,-2,-11.6,10,7,4,T,5,e=.7),Qg(-2.2,0,-12.2,4.4,3.2,1,G,3),*bl(0,3,0,22*c,8,15,A,3),*bl(0,10,0,31*c,8,19,A,3.6),*bl(0,17,0,45*c,16,25,A,4),*bl(0,33,.6,31*c,4,20,A,4.6)])]
    for i in range(3):P+=[(f'ab{i}','body',(0,9.6-i*3.8,-8.2),(-10,0,0),[blk(-(9-i*.8)*c,-4,-1.4,(18-i*1.6)*c,4.4,3,A,4.6),Q(-(9.5-i*.8)*c,-5,-.9,(19-i*1.6)*c,1.4,2.6,T,5)])]
    for s,q in LR: # breast: two halves, each narrowing down to the middle
        o=[];y=0
        for f,h in((21,8),(18.5,5),(14,4.5),(9,4),(4.4,3.4)):
            a=f*c;y-=h;o+=[blk(0 if s>0 else -a,y,-2.4,a,h+.1,4.6,A,5),Q(0 if s>0 else -a-1.4,y-1.4,-1.6,a+1.4,h+1.4,3.6,T,5,gy=(.5,-.6))]
        P+=[('br_'+q,'body',(0,33,-15.4),(-9,20*s,0),o)]
    P+=[('gem','body',(0,26,-18.6),(0,0,45),[Q(-4,-4,-1,8,8,3.4,T,6),Qg(-2.5,-2.5,-1.8,5,5,1.4,G,3)])]
    for s,q in LR:
        P+=[('sh'+q,'body',(19*c*s,31,0),(0,0,0),[*bl(6*s,-9,0,17,13,21,A,3.4)])]
        for i,(L_,d,a) in enumerate(sh):P+=[(f'sp{i}{q}','sh'+q,((2+i*1.6)*s,5-i*3.2,0),(0,0,a*s),side(L_*arm,d,5.4,s,A,R if i in red else T))]
        r0,r1=((-14,0,-15),(-26,0,5)) if s>0 else ((-10,0,18),(-32,0,-6))
        P+=[('arm'+q,'body',((27*c+2)*s,25,0),r0,[*bl(0,-24,0,12.5,26,13,A,3.2)]),
            ('fore'+q,'arm'+q,(0,-25,0),r1,[*bl(0,-4,0,12,8,13,T,4.4),*bl(0,-24,0,13,22,14,A,3.8),*bl(0,-12,0,16.5,10,17,A,4.6),*bl(0,-13.4,0,18,1.8,18.6,R,5),*bl(0,-25.6,0,15,2.2,16,T,5)]),
            ('el'+q,'fore'+q,(0,-9,7),(172,0,0),point(14,24,3.6)),('gp'+q,'fore'+q,(8.2*s,-3,0),(0,90,0),point(13,20,2.6)),
            ('hand'+q,'fore'+q,(0,-25,0),(0,0,0),[*bl(0,-9,0,10.5,9,10.5,A,4)])]
        for i in range(4):P+=[(f'fi{i}{q}','hand'+q,(-3.9+i*2.6,-8,-3.4),(-(76 if s<0 else 10),0,0),[blk(-1.15,-6.4,-1.3,2.3,6.8,2.8,A,5)]),(f'fk{i}{q}',f'fi{i}{q}',(0,-6,0),(-(86 if s<0 else 22),0,0),[Q(-1.05,-5.6,-1.2,2.1,5.8,2.5,T,4.6,gy=(.6,-.8))])]
        P+=[('th'+q,'hand'+q,(-5*s,-3,-2),(-46,0,-20*s),[blk(-1.4,-7,-1.4,2.8,7.6,3,A,4.6)])]
        n=int(s<0);r=((-20 if s>0 else 2),0,-9*s);P+=[(f'leg{n}',None,(10.5*c*s,67,3),r,[*bl(0,-32,0,14,34,15,A,3)]),(f'tp{n}',f'leg{n}',(1*s,-3,-8.4),(-4,0,0),point(15,27,3)),
            (f'shin{n}',f'leg{n}',(0,-31,0),((24 if s>0 else 7),0,6*s),[*bl(0,-28,0,11.5,30,12,A,3.4),*bl(0,-14,.6,15,13,15,A,4),*bl(0,-28.6,0,14,2.4,15,T,5)]),(f'kn{n}',f'shin{n}',(0,8,-8),(-6,0,0),[*point(13,20,4),Q(-2,-9,-3.4,4,4,2,R,5)]),(f'sp{n}l',f'shin{n}',(0,-9,-8),(-3,0,0),point(9,20,2.4,A,R)),
            (f'paw{n}',f'shin{n}',(0,-28,0),((-4 if s>0 else -9),-14*s,3*s),[*bl(0,-7.4,0,13,8,15,A,4),*[Q(-6.4+j*1.3,-7.4,-10.6-j*4.4,12.8-j*2.6,6.6-j*1.4,4.8,A if j!=3 else T,4.6,gy=(.8,-.9),e=.5) for j in range(4)]])]
        for j,(x,z,ry_,w_,h) in enumerate(((7.5,-9.6,-10,14,27),(14.4,0,-90,17,31),(7.5,9.6,190,15,27))):P+=[(f'ta{j}{q}','body',(x*c*s,-2,z),(0,ry_*s,0),[]),(f'tb{j}{q}',f'ta{j}{q}',(0,0,0),(-(15 if j else 12),0,0),point(w_,h,3,A,R if j==1 else T))]
    P+=strip('fr','body',(0,-3,-11),(-6,0,0),8,46,R,4,4,(5,4,-4))
    if cape:P+=[x for i in range(6) for x in strip(f'cp{i}','body',((-17.5+i*7)*c,33,12),(13,0,(i-2.5)*-3.4),8.4*c,100-(i*5%3)*9,R,3.4-i%2*.6,5,(5,4,-4),ph=i*.7)]
    return P+[('blad0','handR',(0,-6,-2),swrot,[]),('blade','blad0',(0,0,0),(0,face,0),sword()),*[(f'gu{q}','blade',(5*s,10,0),(0,0,66*s),[blk(-3,0,-3,6,11,6,A,5),blk(-2.2,10,-2.4,4.4,9,4.8,R,5),Q(-1.2,18,-1.4,2.4,7,2.8,T,6)]) for s,q in LR]]
def face_(w_,top,h,eye,slant,a=30,pitch=-6,vent=3): # two halves meeting in a keel, a chin that comes to a point, a slanting slit
    P=[]
    for s,q in LR:
        X=lambda a0,a1:(a0 if s>0 else -a1);o=[];y=top
        for f,k in((1,.5),(.86,.2),(.62,.17),(.34,.13)):y-=h*k;o+=[blk(X(0,w_*f),y,0,w_*f,h*k+.1,3,A,4.8),Q(X(0,w_*f+1),y-1,.7,w_*f+1,h*k+1,2.6,T,5)]
        o+=[Q(X(1.8+j*2.3,2.8+j*2.3),top-h*.72+j,-.3,1,h*.3,1,'pit',0) for j in range(vent)]
        P+=[('fc'+q,'head',(0,0,-13),(pitch,a*s,0),o),('ey'+q,'fc'+q,(0,top-h*eye,-.6),(0,0,-slant*s),[Q(X(.4,w_*.94),-1.9,0,w_*.9,3.8,2,'pit',0),Qg(X(1.6,w_*.8),-.8,-.5,w_*.66,1.7,1.4,G,4)]),('bw'+q,'fc'+q,(0,top-h*eye+2,-1.8),(0,0,-slant*s),[blk(X(0,w_*1.06),0,0,w_*1.06,3,4,A,6),Q(X(0,w_*1.1),-.9,.3,w_*1.1,1.2,3.6,R,5)])]
    return P
def horn(n,pv,rot,segs,a,r=T,tip=.8):return hook(n,'head',pv,rot,segs,a,tip,r,(6,2.6))
def head_(rot,core):return[('neck','body',(0,35,-1),(0,0,0),[*bl(0,-3,0,15,8,14,A,2.6)]),('gor','body',(0,34,0),(0,0,0),[*bl(0,0,0,24,4,21,A,5),*bl(0,3.6,0,21,1.6,19,R,5)]),('head','neck',(0,5,-2),rot,core)]
def crest(n,l,r=R):return[(f'cr{i}','head',(0,16-i*.6,-9+i*4.6),(-18-i*17,0,0),[Q(-1.3,0,-3,2.6,l*(1-abs(i-1.4)*.14),5.4,r,4.6,gy=(1.6,-.8)),Q(-.7,l*(1-abs(i-1.4)*.14)-.1,-2,1.4,3.4,3,r,6)]) for i in range(n)]
def k1(): # the Executioner: narrow beak, a red crest like a saw, horns laid back
    P=body()+head_((-9,0,0),[*bl(0,-2,1,17,18,19,A,4),*bl(0,15.8,1.4,13,4,15,A,5)])+face_(11,16,23,.36,14)+crest(5,13)
    for s,q in LR:P+=horn('ho'+q,(8*s,12,3),(-52,0,26*s),[(11,0,0),(11,16,-6*s),(10,18,-8*s),(8,16,-6*s)],5.4)
    done('knightA',P,2048)
def k2(): # the Bull: broad, head low between the plates, horns out and up
    P=body(1.16,13,1.16,True,((26,31,-34),(28,35,-4),(25,31,28),(20,25,54)),red=(0,2))+head_((-15,0,0),[*bl(0,-2,1,19,16,20,A,4),*bl(0,13.8,1,15,4,16,A,5),Q(-1.6,2,-15.6,3.2,17,26,R,5,gy=(.7,-.9))])+face_(12.5,13,19,.4,9,24,-4,4)
    for s,q in LR:P+=[('hb'+q,'head',(9*s,9,0),(0,0,90*s),bl(0,-2,0,10,6,10,T,5))]+horn('ho'+q,(13*s,9,0),(-8,0,82*s),[(11,0,0),(11,-4,-24*s),(11,-6,-30*s),(9,-6,-22*s),(6,0,-10*s)],7.4)
    P+=[x for s,q in LR for x in [(f'cg{q}','body',(13*s,33,-5),(-10,-28*s,10*s),[blk(-8,0,-2,16,13,4,A,5),Q(-9,-1,-1.4,18,15.4,2.6,R,5)])]];done('knightB',P,2048)
def k3(): # the Wyrm: a long toothed visor, four red horns, plates that rise like wings
    P=body(1.04,11,1.08,True,((27,23,-48),(26,27,-16),(22,24,20),(17,20,50)),red=(0,))+head_((-12,0,0),[*bl(0,-2,2,17,17,20,A,4),*bl(0,14.8,3,12,3.4,15,A,5),
       Q(-6,5,-20,12,6,13,A,4.6,gy=(.9,-1),e=.6),Q(-4,4,-25,8,6,6,A,5,gy=(.9,-1),e=.6),Q(-1.3,9,-25.6,2.6,4,20,R,5),Q(-5.4,-1,-18,10.8,3,13,A,4,gy=(.6,-1)),Q(-3.4,-1.4,-22.4,6.8,3,5,T,5),Qg(-4.6,1.8,-16,9.2,3.4,10,G,1),*[Q(s*(5.4-j*.55)-.7,2.6,-18.4+j*-2+6,1.4,3.4-j%2,1.6,'z_bone',6) for s in(-1,1) for j in range(5)]])
    for s,q in LR:
        P+=[('ey'+q,'head',(6.4*s,11.4,-9),(8,-24*s,16*-s),[Q(-4,-1.8,-1,8,3.6,3,'pit',0),Qg(-3,-.8,-1.6,6,1.7,1.4,G,4)]),('bw'+q,'head',(6.4*s,13,-9.6),(8,-24*s,20*-s),[blk(-5.4,0,-2,10.8,3.4,7,A,6),Q(-5.6,-.8,-2.4,11.2,1.2,5,R,5)]),('ck'+q,'head',(9*s,9,-2),(8,90*-s,0),point(12,16,3,A,R))]
        P+=horn('ho'+q,(6*s,15,3),(-46,0,18*s),[(12,0,0),(12,-12,-4*s),(11,18,-6*s),(8,22,0)],5.6,R)+horn('hp'+q,(8.6*s,8,5),(-72,0,46*s),[(10,0,0),(9,12,-8*s),(7,16,-8*s)],4.4,T)
    done('knightC',P,2048)
ALL.clear();ALL.update(knightA=('1. Палач',k1,-24),knightB=('2. Бык',k2,-24),knightC=('3. Змей',k3,-24))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=len(L),Z=1300)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
