"""2.5: the Convict with a face of his own, in three shades of dead."""
from zombie29 import *
from zombie29 import ALL
import zombie29
rmp('c1_','0c1014 1a2228 2c383e 445458 627470 86988e b2c0b0 dfe6d4');rmp('c1d','080b0e 12181c 1f292e 313e42 4a5a5a 687a74 90a298 c0ccbe')
rmp('c2_','120f08 262212 403c20 5f5c32 82804a a8a66a ced09a f0f0cc');rmp('c2d','0c0a05 1a170c 2d2a16 454324 626036 86844f b0b07c dadcb0')
rmp('c3_','0e0812 1e1426 34263e 503f58 705c74 957f92 bea9b4 e6d8da');rmp('c3d','09050c 150d1b 261a2e 3c2d44 57445e 78627c a18b9e cebcc6')
def convict(n,S,D):
    P=cut(take(zombie29,q2),'head');dye(P,{G:S,GD:D})
    bk=lambda *a,**k:blk(*a[:6],S,*a[6:],**k)
    P+=[('head','neck',(0,9,-17),(-38,0,-8),[*bl(0,-4,1,30,24,28,S,4.4,b=.14),*bl(0,19.4,2,22,4,21,S,5.3,b=.2),bk(-13.6,4,-15.4,27.2,3,6,3.2),  # skull; under the eyes it has sunk in
      bk(-15.8,12,-15.6,14.6,5.4,9,5.6),bk(1.2,13.4,-15.6,14.6,5.4,9,5.4),bk(-2.6,3,-16.4,5.2,11,4,5),Q(-3,-.6,-16,2.4,4.6,2,'pit',0),Q(.6,-.6,-16,2.4,4.6,2,'pit',0),bk(-11,-5,-16.6,22,4.6,12,5),
      # cheeks cut to the ears: the teeth go all the way back
      *[Q(s*12.4-3,-7,-13,6,8,17,F,2.8) for s in(-1,1)],*row(-10.4,10.4,-4.4,-17,7,8,True,.74),*[Q(s*14.6-1.2,-6.4-j%2,-11+j*3.6,2.4,6+j%2,2.8,B,5.4) for s in(-1,1) for j in range(4)],*[Q(s*15-.9,1+i*0,-12+i*4,1.8,2,1.2,'n_blk',4) for s in(-1,1) for i in range(4)],
      # the brand, three strokes and a bar
      *[Q(-6.4+i*3.4,19.6,-9.4-1,1.5,.9,9,F,3.4) for i in range(3)],Q(-8.6,19.7,-6.6,13,.9,1.6,F,3.6),
      # a plate where somebody once hit him
      Q(5,12,-16.6,11.4,12,5,T,4.4),*[Q(x-1,y-1,-17.4,2,2,1.4,T,6.6) for x,y in((6.8,14),(14.6,14),(6.8,22),(14.6,22))]]),
     ('jaw','head',(0,-6,0),(36,0,7),[*bl(0,-9,-7,32,9,28,S,4.2,b=.12),Q(-12,-.2,-20,24,1.2,22,F,2.6),Q(-5,.6,-17,10,2.6,16,F,5.2),*row(-13.4,13.4,-.3,-21,7,10,False,.74),*[Q(s*13.4-1.3,-.3,-14+j*4.4,2.6,5,3,B,5.2) for s in(-1,1) for j in range(4)],bk(-9,-12,-20,18,6,9,4.8)])]
    P+=[('eyR','head',(-7.6,8.2,-14),(0,5,13),[Q(-6,-3.8,-1,12,7.6,3,'pit',0),Qg(-3.4,-.9,-1.7,6.8,2,1.4,E_r,4),Qg(-1,-.7,-2.1,2,1.6,1,E_r,7)]),('eyL','head',(7.8,8,-14),(0,-5,-8),[Q(-5.6,-3.6,-1,11.2,7.2,3,'pit',0),*[Q(-4+i*2.7,-4.6,-1.8,1,9.2,1.2,'n_blk',4) for i in range(4)]])]  # the other eye is sewn shut
    for s,q in LR:P+=[('er'+q,'head',(15.4*s,5,3),(0,-24*s,-6*s),[bk(-1.6,-4,-4,3.2,(9,5)[s<0],8,5)])]
    P+=chain_('jc','jaw',(0,-9,-19),(30,0,0),3,4.4);done(n,P,2048)
ALL.clear();ALL.update(cv1=('1. Пепельный',lambda:convict('cv1','c1_','c1d'),-28),cv2=('2. Болотно-жёлтый',lambda:convict('cv2','c2_','c2d'),-28),cv3=('3. Трупный, синюшный',lambda:convict('cv3','c3_','c3d'),-28))
if __name__=='__main__':
    L=list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=3,Z=1150)
