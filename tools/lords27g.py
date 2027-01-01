"""2.5: heavier. The Hollow Armour as wide as a gate; two crabs with crystals that break out of the shell."""
from lords27f import *
from lords27f import ALL
import lords27e,lords27f
rmp('h_rub','1e0208 420512 720a1e a8142c dc2c3e f85c5c ff9c8c ffe0d0');rmp('h_rsh','08060a 130d14 221722 342433 4b3749 695068 91758c c2a9bb')
rmp('h_dia','0c3060 1a5e9c 3492cc 62c0e8 9ce2f8 cef4ff f2fdff ffffff');rmp('h_dsh','0a0f1c 131c30 1f2e4a 2f4468 46608c 6884b0 97b0d2 d0deee')
TN=(5.2,3.5,2.0,1.4,2.6,4.4)
def crystal(n,par,at,rot,l,R,r,g=None,twist=0,tip=.34,lo=-1.6):
    """Six flat sides, each of its own shade, and a cut point. Nothing in it is a staircase."""
    ap=R*.866;lb=l*(1-tip);lt=l*tip;o=[(n,par,at,rot,[Qg(-R*.42,-2,-R*.42,R*.84,lb*.9,R*.84,g,1)] if g else [Q(-R*.5,-2,-R*.5,R,lb*.8,R,r,2)])];ang=float(np.degrees(np.arctan2(ap,lt)));sl=float(np.hypot(ap,lt));d=max(1.2,R*.16)
    for i in range(6):
        a=twist+i*60;ra=np.radians(-a);e=f'{n}s{i}';t=TN[i];hw=R*.52;c=(-ap*-sin(ra)*-1,)
        o+=[(e,n,(0,0,0),(0,a,0),[Q(-hw,-3,-ap,hw*2,lb*.5+3,d,r,0,gy=(t-.5,t+lo)),Q(-hw,lb*.5,-ap,hw*2,lb*.5+.1,d,r,0,gy=(t+.5,t-.5)),Q(-hw-.3,-2,-ap-.35,max(1,R*.11),lb+2,d,r,6.6 if t>4 else 4.8)]),
            (e+'t',e,(0,lb,-ap),(-ang,0,0),[Q(-hw*(1-(j+.55)/8),sl*j/8,0,2*hw*(1-(j+.55)/8),sl/8+.1,d*.8,r,0,gy=(min(7,t+1.1+j*.09),min(7,t+1+j*.09))) for j in range(8)])]
    return o
def bloom(n,par,at,out,R0,L0,k,r,g,rs): # a cluster: one great crystal and its children leaning away from it
    rx_,rz_=out;o=crystal(n,par,at,(rx_,0,rz_),L0,R0,r,g,twist=rs.uniform(0,60))
    for i in range(k):
        a=i/k*6.283+rs.uniform(-.3,.3);f=rs.uniform(.42,.7);o+=crystal(f'{n}c{i}',par,(at[0]+R0*1.25*sin(a),at[1]-1,at[2]-R0*1.25*cos(a)),(rx_+rs.uniform(18,34)*cos(a),0,rz_+rs.uniform(18,34)*sin(a)),L0*f,R0*rs.uniform(.46,.66),r,None,twist=rs.uniform(0,60))
    return o
def spread(P,names,k,ky=1): # wider and deeper, taller only where asked
    o=[]
    for p in P:
        if any(p[0].startswith(x) for x in names):o.append((p[0],p[1],(p[2][0]*k,p[2][1]*ky,p[2][2]*k),p[3],[{**b,'b':(b['b'][0]*k,b['b'][1]*ky,b['b'][2]*k,b['b'][3]*k,b['b'][4]*ky,b['b'][5]*k)} for b in p[4]]))
        else:o.append(p)
    return o
def colossus():
    A,T,G,R='y_blk','z_iron','y_ember','y_red';H=knight_(A,T,'z_iron',G,R,falcon(A,T,G,R),None,[],[],hollow=True,lean=20)
    H=spread(H,('body','gor','kl','gem','fr'),1.42);H=spread(H,('sh','la','arm','fore','hand','fi','th','el'),1.5);H=spread(H,('leg','shin','paw'),1.34,1.42);H=spread(H,('ta','tb'),1.45,1.3);H=spread(H,('head','bk','br','ey','ck','wg'),1.36,1.36);H=[p for p in H if not p[0].startswith('kn')];H=[(p[0],p[1],(0,64,2),*p[3:]) if p[0]=='body' else p for p in H]
    H=[(p[0],p[1],(0,35,-10) if p[0]=='neck' else p[2],p[3],[{**b,'r':R} if p[0][:2] in('la','tb') and b['r']==T else b for b in p[4]]) for p in H]
    for s,q in LR:
        # a wall of steel beside the head, a second roof over the shoulder, a ram's row of studs
        H+=[('hp'+q,'sh'+q,(-10*s,8,5),(0,0,9*s),[Q(-2.2,-4,-13,4.4,15,26,A,4.6,gy=(.8,-1.2),e=.7,cut=12),Q(-2.8,10.4,-13.6,5.6,2.2,27.2,R,5)]),('rf'+q,'sh'+q,(6*s,5,0),(0,0,16*s),[*loft([(-4,0,0,37,42),(3,0,0,35,40),(8,0,0,24,28)],A,(5.4,3.2),cut=12),*oct_(0,-5.4,0,39,2.6,44,R,5,e=.6),*[Q(-13+i*8.6,-1,-22.4,4,4,3,T,6,e=.6) for i in range(4)]])]
        for i in range(3):H+=spk(f'rs{i}{q}','rf'+q,((-6+i*8)*s,7-i*2,0),(0,0,(2+i*17)*s),(13,18,14)[i],8,T,(6.6,2.6))
        H+=[('bt'+q,'fore'+q,(0,-12,0),(0,0,0),[*oct_(0,-3,0,27,6,28,A,5,e=.7),*[Q(-9+i*7,-2,-15.4,4,4,3,T,6) for i in range(3)]])]
    H+=[('bev','body',(0,25,-21),(-24,0,0),[Q(-21,-4,-2,42,10,5,A,5,gy=(.9,-1),e=.7,cut=12),Q(-22,5,-2.8,44,2.4,6.4,T,6),Q(-22,-5,-2.6,44,2,6,R,5),*[Q(-17+i*10.4,1,-3.4,4,4,3,T,6) for i in range(4)]]),('bel','body',(0,4,-14),(0,0,0),[*oct_(0,-4,0,42,5,14,A,4,e=.6),*oct_(0,1.4,0,40,5,13,A,4.6,e=.6),*oct_(0,.8,0,43,1.3,15,R,5)])]
    H+=[x for i in range(7) for x in strip(f'cp{i}','body',(-27+i*9,26,24),(12,0,(i-3)*-4),11,62-(i*5%3)*8,R,3.6-i%2*.6,5,(5,4,-4),ph=i*.7)]+links('k1','bel',(-15,-3,-8),(-12,0,0),5,1.7)+links('k2','bel',(13,-3,-8),(-12,0,0),3,1.7)
    st=[{**b,'b':(b['b'][0]*1.35,b['b'][1],b['b'][2]*1.7,b['b'][3]*1.35,b['b'][4],b['b'][5]*1.7)} for b in lords27f.heartblade()]
    H+=[('blad0','handR',(0,-5.4,-5),(70,38,0),[]),('blade','blad0',(0,0,0),(0,44,0),st)];done('hollowlord',H,2048)
def crab(n,sh,r,g,build,claw):
    """Heavy and low: a shell of plates split by what grows in it, legs like buttresses."""
    P=[('body',None,(0,29,0),(5,0,0),[*loft([(-12,0,0,52,42),(-5,0,0,80,60),(3,0,0,88,66),(9,0,0,78,58),(16,0,1,58,44),(21,0,2,34,28)],sh,(5,1.4),b=.25,cut=13),Q(-17,-9,-33,34,7,6,'pit',0),Qg(-12,-8,-32,24,4,3,g,2),*teeth(-16,16,-2.4,-34,5,9,r=sh,a=3)])]
    for i in range(9): # the brow: a row of thick plates
        a=(i-4)*.33;P.append((f'bw{i}','body',(39*sin(a),3,-32*cos(a)),(0,float(np.degrees(-a)),0),[Q(-6.8,-4,-4,13.6,10-abs(i-4)*.5,8,sh,5,gy=(1,-1.2),e=.7,cut=10),Q(-5,5,-4.8,10,2,5,r,5)]))
    for i in range(7): # cracks that shine
        a=i/7*6.283+.4;P.append((f'kr{i}','body',(0,9,1),(0,i*51.4+20,0),[Qg(-1.2,2-j*2.6,-15-j*5.4,2.4,3.2,5.8,g,2) for j in range(4)]))
    P+=build()
    for s,q in LR:
        for i in range(4):
            yaw=(36,10,-18,-46)[i];k=i*2+(s<0);c=f'leg{k}';P+=[(c,'body',((36-abs(i-1.5)*3)*s,-3,-15+i*11),(0,yaw*s,0),[]),(c+'t',c,(0,0,0),(0,0,50*s),[*loft([(-4,0,0,13,14),(8,0,0,16,17),(27,0,0,11,12)],sh,(5,2.4),b=.28,cut=12),Q(-9*s-1,2,-5,2,18,10,sh,6,gy=(.6,-.8),e=.6)]),(f'shin{k}',c+'t',(0,27,0),(0,0,104*s),[*loft([(-6,0,0,12,13),(2,0,0,14,15),(20,0,0,10,11),(38,0,0,6,7),(48,0,0,2,2)],sh,(4,5.4),b=.28,cut=12),Qg(-7.4,3,-7.8,14.8,1.8,15.6,g,2)])]+crystal(f'lc{k}',c+'t',(-5*s,20,0),(0,0,(-34)*s),17,4.4,r)+crystal(f'ld{k}',c+'t',(-5*s,11,0),(0,0,-50*s),12,3.4,r,twist=30)
            IW.append(w(c+'t',2,1.4*s,.05,i))
        for j in range(2):P+=[(f'ey{j}{q}','body',((8+j*9)*s,1,-35.4),(0,0,-10*s),[Q(-4,-1.6,-1.4,8,4.4,3,'pit',0),Qg(-2.8,-.4,-2,5.6,1.7,1,g,4)])]
        for i in range(3):P+=hook(f'mp{i}{q}','body',((4+i*5)*s,-8,-31),(166,0,-6*s),[(8,0,0),(7,-24,0),(5,-22,0)],4,1.2,sh,(5,3))
        k=1.34 if s<0 else 1.;P+=[('arm'+q,'body',(36*s,0,-20),(0,10*s,0),[]),('ar1'+q,'arm'+q,(0,0,0),(0,0,80*s),loft([(-5,0,0,15*k,15*k),(18,0,0,14*k,14*k)],sh,(5,2.6),b=.28)),('fore'+q,'arm'+q,(20*s,4,0),(0,54*s,0),[]),('fo1'+q,'fore'+q,(0,0,0),(0,0,84*s),[*loft([(-7*k,0,0,15*k,15*k),(4*k,0,0,19*k,19*k),(16*k,0,0,13*k,13*k)],sh,(5.2,2.6),b=.28,cut=12),Qg(-10*k,0,-10*k,20*k,2,20*k,g,2)]),('claw'+q,'fore'+q,(18*s*k,1,-3),(0,26*s,0),[])]+claw(s,q,k)
    done(n,P,2048)
def pincer(sh,r,g,blades):
    def f(s,q,k):
        P=[('cl1'+q,'claw'+q,(0,0,0),(0,0,90*s),[*loft([(-4*k,0,0,13*k,16*k),(6*k,0,0,22*k,34*k),(17*k,0,0,22*k,37*k),(24*k,0,0,16*k,31*k)],sh,(5.2,2.2),b=.27,cut=13),Qg(-11.6*k,8*k,-3*k,23.2*k,3*k,6*k,g,2)])]
        for j,(z,rt,ben,l,w0) in enumerate(((9,16,-20,16,16),(-10,-30,22,14,13))):
            P+=hook(f'pc{j}{q}','cl1'+q,(0,21*k,z*k),(-rt,0,0),[(l*k,0,0),(l*k,-ben,0),(l*.8*k,-ben,0)],w0*k,3*k,sh,(5.6,2.4),cut=12)+[x for h_ in range(2) for x in crystal(f'pt{j}{h_}{q}',f'pc{j}{q}'+('' if h_==0 else '1'),(0,(6+h_*2)*k,(-5 if j==0 else 5)*k),((62 if j==0 else -62),0,0),(10-h_*2)*k,3.6*k,r,twist=h_*30)];IW.append(w(f'pc{j}{q}',0,(5,-5)[j],.05,s))
        for i,(y,z,a,b,l,R_) in enumerate(blades):P+=crystal(f'cs{i}{q}','claw'+q,(y*k*s,7*k,z*k),(a,0,b*s),l*k,R_*k,r,g if i==0 else None,twist=i*23)
        return P
    return f
# the scarlet one: a mane of red blades thrown back from the brow, as if it had been running for a thousand years
def ruby():
    r,g='h_rub','y_ember';rs=np.random.default_rng(7)
    def b():
        P=[]
        # two horns over the eyes, two crests raked back and out, nothing between them but the cracked ridge
        for s_ in(1,-1):
            for i,(x,y,z,a,c,l,R_) in enumerate(((17,13,-18,50,20,40,8.6),(27,8,-19,44,42,24,6),(21,13,-3,-22,26,62,11.4),(25,11,9,-38,34,56,10.8),(22,11,21,-54,30,48,9.6),(15,9,31,-72,22,38,8),(36,5,3,-16,62,36,7.8),(35,4,16,-34,66,32,7.2))):
                f=1 if s_>0 else .9+.16*sin(i*2.3);P+=crystal(f'cy{i}{s_>0:d}','body',(x*s_,y,z),(a,0,c*s_),l*f,R_,r,g if l>45 else None,twist=rs.uniform(0,60))
        for i in range(20):a=i*2.4;u=.45+.55*((i*7%20)/20);P+=crystal(f'cz{i}','body',(37*u*sin(a),15-9*u,2-26*u*cos(a)),(30*u*cos(a)-14,0,44*u*sin(a)),rs.uniform(9,18),rs.uniform(3.4,5.4),r,twist=rs.uniform(0,60))
        return P
    crab('rubyrose','h_rsh',r,g,b,pincer('h_rsh',r,g,((6,2,-20,-18,30,6.6),(13,0,-10,-40,24,5.6),(1,-7,26,-8,17,4.4),(9,10,-44,-26,19,4.6))))
# the diamond one: the growth has won on one side, a cliff of clear stone leans over it
def dia():
    r,g='h_dia','g_dgl';rs=np.random.default_rng(11)
    def b():
        P=[]
        for i,(x,y,z,a,c,l,R_) in enumerate(((-13,14,7,-12,-14,76,15),(-29,10,3,-6,-34,60,12.5),(3,16,11,-16,8,58,12),(-20,12,24,-38,-24,54,11.5),(18,13,5,-8,28,42,9.6),(31,8,7,-6,52,32,8),(-38,5,-9,6,-58,40,9),(-15,13,-13,14,-22,38,8.6),(5,15,-11,16,8,30,7.4),(7,12,27,-54,10,42,9.4),(22,9,23,-46,38,28,7))):P+=crystal(f'cy{i}','body',(x,y,z),(a,0,c),l,R_,r,g if l>50 else None,twist=rs.uniform(0,60),tip=.26)
        for i in range(18):a=i*2.4+.5;u=.5+.5*((i*7%18)/18);P+=crystal(f'cz{i}','body',(37*u*sin(a),15-9*u,2-26*u*cos(a)),(34*u*cos(a),0,44*u*sin(a)),rs.uniform(10,20),rs.uniform(3.6,6),r,twist=rs.uniform(0,60),tip=.4)
        return P
    crab('diamondcrab','h_dsh',r,g,b,pincer('h_dsh',r,g,((8,0,-6,-12,34,8.4),(1,-5,18,10,20,5.6),(14,4,-14,-44,24,6.4),(5,10,-40,-8,20,5.4))))
ALL.clear();ALL.update(hollowlord=('1. Пустой доспех',colossus,-24),rubyrose=('3. Алый кристальный краб',ruby,-34),diamondcrab=('4. Алмазный кристальный краб',dia,-32))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=2,Z=1100)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
