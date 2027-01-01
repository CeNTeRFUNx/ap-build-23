"""2.5: simpler and better: one limb is one or two solid blocks, trim only where a plate ends."""
from lords27g import *
from lords27g import ALL
import lords27g
def bl(cx,y,cz,w_,h,d,r,t=4,b=.14,**k):return oct_(cx,y,cz,w_,h,d,r,t,b=b,**{'gy':(.8,-1.1),'e':.5,'blot':14,**k})
def longblade(L=172,W=27):
    A,T,R,G='y_blk','z_iron','y_red','y_ember';s_=[Q(-2.4,-30,-2.4,4.8,38,4.8,'z_wood',3,gy=(.5,-.5)),*[Q(-3,-26+i*8,-3,6,2.4,6,R,4) for i in range(4)],*bl(0,-38,0,11,9,11,T,5),Qg(-2.6,-36,-6,5.2,5,1.2,G,3),
      Q(-27,8,-5,54,8,10,A,5,gy=(.8,-.9),e=.7),*two_(lambda s:Q(s*27-4,5,-6,8,14,12,T,5,gy=(.8,-.9),e=.6)),*bl(0,5,0,17,16,13,A,5),Qg(-4,9,-7,8,8,1.4,G,3)]
    seg=[(16,34,1.),(50,40,.96),(90,40,.92),(130,34,.86)]
    for y,h,f in seg:
        w_=W*f;h*=L/148;y=16+(y-16)*L/148;s_+=[Q(-w_/2,y,-2.6,w_/2-2.2,h+.1,5.2,A,4,gy=(.5,-.3),cut=16),Q(2.2,y,-2.6,w_/2-2.2,h+.1,5.2,A,4,gy=(.5,-.3),cut=16),Qg(-2.4,y,-1.7,4.8,h+.1,3.4,G,2),Q(-w_/2-2.6,y,-1.1,3.4,h-1.6,2.2,T,6),Q(w_/2-.8,y,-1.1,3.4,h-1.6,2.2,T,6),Q(-w_/2+3,y,-3.1,2,h+.1,6.2,R,4),Q(w_/2-5,y,-3.1,2,h+.1,6.2,R,4),Q(-7,y+h*.5,-3.5,14,4,7,T,5,e=.5)]
    y=16+(164-16)*L/148
    for i,w_ in enumerate((19,14,9,4)):s_+=[Q(-w_/2,y+i*5,-2.4,w_,5.1,4.8,A,4),Q(-w_/2-2.2,y+i*5,-1,2.8,5.1,2,T,6),Q(w_/2-.6,y+i*5,-1,2.8,5.1,2,T,6),Qg(-1.5,y+i*5,-2.6,3,5.1,5.2,G,2)]
    return s_
def knight2():
    A,T,G,R='y_blk','z_iron','y_ember','y_red';P=[('body',None,(0,64,2),(14,0,0),[Qg(-11,-4,-8,22,18,16,G,1),*bl(0,-8,0,36,9,26,A,4),Q(-7,-8.6,-15,14,10,4,T,5,e=.7),Qg(-3.4,-6,-15.8,6.8,5,1.4,G,3),*bl(0,3,0,31,6,23,A,3.6),*bl(0,10,-.6,37,6,26,A,4),
       *bl(0,17,0,58,26,34,A,4.2,b=.16),Q(-29,40,-15,58,4,30,R,4,e=.6),*bl(0,43,1,38,6,24,A,4.4)]),
      # the breastplate: two flat plates that meet in an edge
      *[('pl'+q,'body',(0,18,-20.6),(-7,19*s,0),[Q(0 if s>0 else -27,0,0,27,23,5,A,5,gy=(1,-1.2),e=.8,cut=16),Q(0 if s>0 else -27,-3,-.8,27,3.4,6.4,R,4.6)]) for s,q in LR],('gem','body',(0,31,-22.4),(0,0,45),[Q(-5,-5,-1,10,10,4,T,6),Qg(-3.2,-3.2,-1.8,6.4,6.4,1.6,G,3)])]
    P+=[('neck','body',(0,45,-6),(0,0,0),[Qg(-6,-3,-5,12,7,11,G,1)]),('head','neck',(0,2,-2),(-14,0,0),[*bl(0,0,1,23,17,23,A,4.2,b=.2),*bl(0,17,2,19,7,20,A,4.8,b=.24),Q(-10.4,9.4,-11.6,20.8,5,4,'pit',0),*two_(lambda s:Qg(s*5.6-3.6,10.8,-12.2,7.2,2.2,1.2,G,4)),Q(-2.2,8,-14.4,4.4,18,25,R,4.6,gy=(.8,-1),e=.6)])]
    for s,q in LR:
        P+=[('bk'+q,'head',(0,-3,-14.6),(0,30*-s,0),[Q(0 if s>0 else -14,0,0,14,12,3.4,A,5,gy=(.9,-1.2),e=.8),Q(0 if s>0 else -14,-1.6,-.5,14,2.4,4.4,T,5),*[Q(s*(5+j*3.4)-.7,2.6,-.4,1.4,6,1,'pit',0) for j in range(2)]]),('br'+q,'head',(0,14,-14),(0,30*-s,8*s),[Q(0 if s>0 else -14,0,0,14,4.4,4,A,5.6,gy=(.6,-1),e=.6)])]
        for i,(l,a,c) in enumerate(((40,-52,24),(28,-34,36))):P+=[(f'wg{i}{q}','head',(11*s,10+i*6,3),(a,0,c*s),[Q(-1.6,-4,-5+i,3.2,l*.62,10-i*2,A,4.6,gy=(1.4,-.9),e=.5),Q(-1.4,l*.62-4.1,-2.4+i,2.8,l*.38,6-i,A,6,gy=(.8,-.4)),Q(-2,-4,-6.4+i,4,l*.74,2.4,R,5,gy=(.6,-.8))])]
        # shoulder: a dome and one long plate under it
        P+=[('sh'+q,'body',(38*s,34,1),(0,0,-10*s),[*bl(0,-6,0,38,13,42,A,4.2,b=.18),*bl(0,7,0,32,7,35,A,4.8,b=.2),*bl(0,14,0,20,5,22,A,5.2,b=.22),*bl(0,-9,0,41,4,45,R,4.4,b=.18,gy=(.5,-.5)),*[Q(-13+i*10,-3.4,-22.6,5.4,5.4,3,T,6,e=.6) for i in range(3)]]),('la'+q,'sh'+q,(3*s,-8,0),(0,0,-12*s),[*bl(0,-13,0,34,14,37,A,3.8,b=.16),*bl(0,-15.4,0,36.4,3.4,39,T,5,b=.16,gy=(.4,-.5))])]
        P+=[x for i in range(2) for x in [(f'sp{i}{q}','sh'+q,((2+i*9)*s,17-i*6,0),(0,0,(14+i*26)*s),[Q(-4,-3,-4,8,11,8,T,4.6,gy=(.8,-.8),e=.5),Q(-2.6,8,-2.6,5.2,8,5.2,T,5.6,gy=(.6,-.4)),Q(-1.2,16,-1.2,2.4,6,2.4,T,7)])]]
        r0,r1=((-16,0,-16),(-34,0,6)) if s>0 else ((-38,0,20),(-50,0,0))
        P+=[('arm'+q,'body',(39*s,24,0),r0,[Qg(-6,-32,-6,12,12,12,G,1),*bl(0,-27,0,21,29,22,A,3.6)]),('fore'+q,'arm'+q,(0,-31,0),r1,[*bl(0,-6,0,24,11,25,T,4.8,b=.18),*bl(0,-32,0,26,26,27,A,4.2,b=.16,cut=16),*bl(0,-35,0,29,5,30,R,4.4,gy=(.5,-.5)),Q(-3,-29,-15.4,6,20,4,T,5,gy=(.7,-.9),e=.5)]),('hand'+q,'fore'+q,(0,-35,0),(0,0,0),[*bl(0,-13,0,19,13,18,A,4)])]
        for i in range(4):P+=[(f'fi{i}{q}','hand'+q,(-7+i*4.7,-11,-6),(-(78 if s<0 else 24),0,0),[Q(-2.1,-9,-2.4,4.2,9.6,5,A,4.6,gy=(.6,-.5),e=.5)]),(f'fk{i}{q}',f'fi{i}{q}',(0,-8.6,0),(-(84 if s<0 else 34),0,0),[Q(-2,-7.4,-2.2,4,8,4.6,T,4.8,gy=(.6,-.5))])]
        P+=[('th'+q,'hand'+q,(-9.6*s,-4,-5),(-44,0,-22*s),[Q(-2.4,-9,-2.4,4.8,10,5,A,4.6,gy=(.6,-.5),e=.5)])]
        n=int(s<0);P+=[(f'leg{n}',None,(18*s,62,2),((-18 if s>0 else -4),0,-9*s),[*bl(0,-28,0,25,32,27,A,3.8,b=.16)]),(f'shin{n}',f'leg{n}',(0,-28,0),((26 if s>0 else 16),0,6*s),[Qg(-7,-5,-7,14,9,14,G,1),Q(-9,-7,-17,18,16,7,T,5,gy=(.9,-1),e=.8),*bl(0,-26,0,30,21,32,A,4.2,b=.16,cut=16),*bl(0,-28.6,0,33,4,35,R,4.4,gy=(.5,-.5)),Q(-3,-25,-18,6,17,4,T,5,gy=(.7,-.9))]),(f'paw{n}',f'shin{n}',(0,-28,0),(-8,0,3*s),[*bl(0,-9,-3,27,10,31,A,4),Q(-13.5,-9,-27,27,7,10,T,4.6,gy=(.7,-.9),e=.6)])]
        P+=[('ta'+q,'body',(13*s,-4,-12),(-15,0,-6*s),[Q(-10,-24,-2.4,20,25,5,A,4.6,gy=(.9,-1.2),e=.7,cut=16),Q(-10.6,-26.4,-3,21.2,3.4,6.2,R,4.6)]),('tb'+q,'body',(20*s,-4,2),(0,0,-17*s),[Q(-2.4,-23,-13,5,24,26,A,4.2,gy=(.9,-1.2),e=.7),Q(-3,-25.4,-13.6,6.2,3.4,27.2,R,4.6)])]
    P+=strip('fr','body',(0,-7,-14),(-12,0,0),12,44,R,4,4,(6,4,-4))+[x for i in range(5) for x in strip(f'cp{i}','body',(-24+i*12,40,17),(16,0,(i-2)*-4),14,92-(i*5%3)*9,R,3.8-i%2*.6,5,(5,4,-4),ph=i*.7)]
    P+=[('blad0','handR',(0,-8,-5),(70,44,0),[]),('blade','blad0',(0,0,0),(0,40,0),longblade())];done('hollowlord',P,2048)
def claw2(sh,r,g,blades):
    def f(s,q,k):
        P=[('cl1'+q,'claw'+q,(0,0,0),(0,0,90*s),[*bl(0,-4*k,0,17*k,9*k,21*k,sh,3.8),*bl(0,4*k,0,24*k,23*k,37*k,sh,4.2,b=.2,cut=18),*bl(0,13*k,0,26.4*k,4*k,39.6*k,r,3.6,b=.2,gy=(.5,-.5)),Qg(-4*k,24*k,-10*k,8*k,4*k,20*k,g,2)])]
        for j,(z,rt,l,w0,ben) in enumerate(((10,24,23,19,-34),(-10,-26,19,14,32))): # two blocks to a finger and a point of crystal
            c=f'pc{j}{q}';P+=[(c,'cl1'+q,(0,24*k,z*k),(-rt*-1 if 0 else rt*(1 if 0 else 1)*(-1 if j==0 else -1),0,0),[*bl(0,-4*k,0,w0*.95*k,(l+4)*k,w0*k,sh,4.4,b=.2)]),(c+'1',c,(0,(l-2)*k,0),(-ben,0,0),[*bl(0,-1*k,0,w0*.74*k,(l*.62)*k,w0*.74*k,sh,5,b=.2)])]+crystal(c+'x',c+'1',(0,l*.55*k,0),(0,0,0),l*.8*k,w0*.34*k,r,None,tip=.5,twist=30);IW.append(w(c,0,(5,-5)[j],.05,s))
        for i,(y,z,a,b,l,R_) in enumerate(blades):P+=crystal(f'cs{i}{q}','claw'+q,(y*k*s,9*k,z*k),(a,0,b*s),l*k,R_*k,r,g if i==0 else None,twist=i*23)
        return P
    return f
def simple(n,sh,r,g,make,blades):
    """The crab of lords27g with blocks for limbs."""
    cap={};old=lords27g.crab;lords27g.crab=lambda n_,sh_,r_,g_,b,c:old(n,sh,r,g,b,claw2(sh,r,g,blades))
    try:make()
    finally:lords27g.crab=old
    P=[]
    for p in MOB[n]['parts']:
        nm=p[0]
        if nm.startswith(('mp','lc','ld','bw','kr')):continue
        if nm=='body':p=(*p[:4],[*bl(0,-12,0,60,8,46,sh,2.6,b=.2),*bl(0,-5,0,84,12,64,sh,3.8,b=.2,cut=18),*bl(0,6.6,0,76,7,58,sh,4.2,b=.22,cut=18),*bl(0,13.2,1,56,6,43,sh,4.6,b=.24,cut=18),Q(-19,-9,-33.4,38,7,5,'pit',0),*[Q(-17+i*7.4,-10,-35,5,6,4,sh,5,gy=(.8,-.9)) for i in range(5)],*[Qg(-26+i*13,13-abs(i-2)*3.2,-25-(2-abs(i-2))*2,2.6,6,5,g,2) for i in (0,4)]])
        k=next((int(nm[i:]) for i,l in((3,'leg'),(4,'shin')) if nm.startswith(l) and nm[i:].isdigit()),None)
        if nm.startswith('leg') and nm.endswith('t'):s=1 if int(nm[3:-1])%2==0 else -1;p=(*p[:4],[*bl(0,-5,0,17,35,18,sh,4,b=.2,cut=18),Q(-10.4*s-1.5,3,-6,3,20,12,r,4,gy=(.8,-.8))])
        if nm.startswith('shin'):p=(*p[:4],[*bl(0,-7,0,15,20,16,sh,4.6,b=.2),*bl(0,12.8,0,10.6,19,11,sh,5,b=.2),Q(-3,31.6,-3,6,10,6,sh,6),Q(-1.4,41,-1.4,2.8,7,2.8,r,5)])
        if nm.startswith('ar1'):p=(*p[:4],bl(0,-5,0,17,26,17,sh,4,b=.2))
        if nm.startswith('fo1'):kk=1.34 if nm.endswith('R') else 1.;p=(*p[:4],[*bl(0,-7*kk,0,20*kk,23*kk,20*kk,sh,4.2,b=.2),*bl(0,0,0,22.4*kk,4*kk,22.4*kk,r,3.6,b=.2)])
        P.append(p)
    for i in range(5):a=(i-2)*.42;P.append((f'bw{i}','body',(40*sin(a),2,-31*cos(a)),(0,float(np.degrees(-a)),0),[Q(-8.6,-4,-4,17.2,11,8,sh,5,gy=(1,-1.2),e=.7),Q(-7,6.4,-5,14,2.4,5,r,4.4)]))
    for i in range(0,8,1):s=1-2*(i%2);P+=crystal(f'lc{i}',f'leg{i}t',(-7*s,19,0),(0,0,-38*s),19,5,r)
    for s,q in LR:P+=[(f'mp{q}','body',(8*s,-9,-31),(-12,0,-6*s),[Q(-3,-13,-3,6,14,6,sh,4.6,gy=(.8,-.8),e=.5),Q(-1.6,-19,-1.6,3.2,7,3.2,r,5)])]
    MOB[n]={**MOB[n],'parts':P};seen=set()
    for p in P:assert p[1] is None or p[1] in seen,(p[0],p[1]);seen.add(p[0])
    MOB[n]['idle']=[i for i in MOB[n]['idle'] if i[0] in seen]
def ruby2():simple('rubyrose','h_rsh','h_rub','y_ember',lords27g.ruby,((3,-19,-14,40,30,7),(13,-6,-40,36,24,6)))
def dia2():simple('diamondcrab','h_dsh','h_dia','g_dgl',lords27g.dia,((9,-4,-12,32,38,9.4),(3,18,10,18,22,6.4)))
ALL.clear();ALL.update(hollowlord=('Пустой доспех',knight2,-24),rubyrose=('Алый краб',ruby2,-34),diamondcrab=('Алмазный краб',dia2,-32))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=2,Z=1100)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
