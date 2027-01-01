"""2.5: the mutant skeleton from a clean sheet: tall, thin, curved bone, dark rags, a fan of ribs behind him that are his arrows."""
from convict31 import *
from convict31 import ALL
from skel33 import seg,path
rmp('i_b','2c1d1a 503a30 80664e ad9270 d2bc94 eadab8 f8f0d8 ffffff');rmp('i_c','04050c 090c1a 11172c 1b2542 2a3a5e 446086 7898b8 bcd4e4');rmp('i_f','041226 08305a 0e5c96 1c94cc 48c8ee 8ce8fa c8f8ff ffffff')
W,C_,FL='i_b','i_c','i_f'
def shaft(l,a,m=.56,t=4.7):
    o=[]
    for y,h,f,g in((-l-a*.3,a*.55,.92,.9),(-l+a*.1,a*.5,1.12,1.04),(-l+a*.55,a*.6,.76,.76),(-l+a*1.2,l-a*2.5,m,m),(-a*1.3,a*.65,.76,.76),(-a*.7,a*.9,1.1,1.06),(a*.2,a*.35,.74,.74)):o+=bl(0,y,0,a*f,h+.1,a*g,W,t+(f>1)*.5,b=.2)
    return o
def curve(n,par,f,k,a0,a1,t=5,up=(0,0,1),flat=1.):
    pts=[f(i/k) for i in range(k+1)];return path(n,par,pts,[a0+(a1-a0)*i/(k-1) for i in range(k)],W,t,up,flat)
def claw_(q,s,par,curl,l=1.):
    o=[]
    for i in range(4):o+=hook(f'fi{i}{q}',par,((-5.4+i*3.6),-9,-1),(180-curl[i]*.2,0,(i-1.5)*-13),[(10*l,0,0),(9*l,-curl[i],0),(10*l,-curl[i],0)],3.7,.8,W,(6.2,5))
    return o+hook('th'+q,par,(-5.4*s,-3,-2),(-150,0,34*s),[(7,0,0),(8,34,0)],2.9,.8,W,(6.4,4.8))
def skeleton():
    b=lambda *a,**k:blk(*a[:6],W,*a[6:],**k)
    def vt(a):return[*loft([(-.4,0,0,a*.8,a*.76),(2.4,0,0,a,a*.9),(5.2,0,0,a*.8,a*.76)],W,(5.4,4),st=1.8,b=.24),*[b(s*a*.66-a*.3,1.4,1,a*.6,2,3,5) for s in(-1,1)],b(-1.2,.8,a*.3,2.4,2.8,a*.8,5.4)]
    P=[('body',None,(0,92,6),(-4,-8,0),[*loft([(-12,0,4,4,4),(-6,0,4,9,8),(4,0,4,13,10),(8,0,4,10,9)],W,(5,3.6),st=2,b=.22)])]
    for s,q in LR:P+=curve('pl'+q,'body',lambda u,s=s:(s*(5+17*sin(u*1.9)),7-20*u+8*sin(u*3.1),4-16*sin(u*2.6)*.9+2*u),6,8,6,4.9,up=(0,1,0),flat=1.25)+[('hp'+q,'body',(15*s,-3,1),(0,0,0),loft([(-5,0,0,6,6),(0,0,0,11,11),(5,0,0,6,6)],W,(5,4),st=2,b=.26))]
    for i in range(5):P+=[(f'lu{i}','body' if i==0 else f'lu{i-1}',(0,9,4) if i==0 else (0,6,0),((-8,-4,4,9,10)[i],0,0),vt(10.5-i*.2))]
    P+=[('chest','lu4',(0,6,0),(10,6,0),[*loft([(-2,0,-1,6,6),(12,0,-8,20,14),(28,0,-9,28,18),(40,0,-6,16,12)],C_,(1.6,.4),st=3,b=.2),*loft([(0,0,3,7,7),(42,0,3,7,7)],W,(4.4,3.4),st=6,b=.2)])]
    for i in range(6):P+=spk(f'sp{i}','chest',(0,3+i*6.6,6),(126,0,0),9+i*.8,4,W,(6,4))
    # the cage: wide above, narrow below, air between the ribs
    for s,q in LR:
        for j in range(8):
            y=39-j*5.3;R=(15,21.5,25,26,25,22,18,13.5)[j];Z=(13,17,20,21,20.5,19,16,12)[j];e=(2.9,2.95,2.95,2.9,2.8,2.5,2.1,1.7)[j]
            P+=curve(f'ri{j}{q}','chest',lambda u,s=s,y=y,R=R,Z=Z,e=e:(s*R*sin(.15+u*(e-.15)),y+2.4-9.6*u**1.5,-8+Z*cos(.15+u*(e-.15))),8,3.7,2.9 if j<5 else 1.6,4.8-j*.1,up=(0,1,0),flat=.9)
    P+=[('st','chest',(0,8,-30),(4,0,0),[*loft([(0,0,0,2.4,2),(5,0,0,4.6,3),(20,0,0,5.6,3.4),(25,0,0,10,4),(29,0,0,7,3)],W,(5.8,4.6),st=2,b=.2)])]
    P+=[('soul','chest',(0,6,-21),(0,0,0),[Qg(-5,0,-4,10,10,8,FL,2.6),Qg(-3.6,9,-3.4,7.2,8,6.8,FL,3.6),Qg(-2,16,-2.4,4,7,4.8,FL,4.8),Qg(-2.6,2,-5,5.2,8,10,FL,5.6)])]
    for s,q in LR:
        P+=curve('co'+q,'chest',lambda u,s=s:(s*(3+30*u),33+6*sin(u*2.2)+3*u,-28+24*u**1.4),5,4.4,5.4,5.2,up=(0,1,0))
        P+=[('sb'+q,'chest',(17*s,20,10),(6,14*s,-10*s),[*loft([(-16,0,0,4,2.6),(-4,0,0,13,3.4),(10,0,0,20,3.6),(18,0,0,17,3.4),(21,0,0,9,3)],W,(5.4,3.8),st=2.4,b=.2)]),
            ('sh'+q,'chest',(35*s,38,-2),(0,0,0),loft([(-7,0,0,7,7),(-2,0,0,13,13),(4,0,0,12,12),(8,0,0,6,6)],W,(5.8,4.2),st=2,b=.28))]
        P+=spk('sk'+q,'sh'+q,(3*s,5,0),(0,0,-38*s),20,5.6,W,(6.6,4.6))+spk('sl'+q,'sh'+q,(6*s,1,0),(0,0,-74*s),13,4.6,W,(6.4,4.4))
        # the fan: his arrows grow on his own back
        for j in range(5):
            e=np.radians((74,52,30,8,-16)[j]);L=(66,76,74,62,46)[j]
            P+=curve(f'fn{j}{q}','chest',lambda u,s=s,e=e,L=L,j=j:(s*(5+L*u*cos(e+.5-.9*u)),33-j*6.5+L*u*sin(e+.5-.9*u),9+20*sin(u*2.4)-6*u),9,5,1.3,5.2-j*.15,up=(0,0,1),flat=.85)
    for i in range(4):P+=[(f'ne{i}' if i<3 else 'neck','chest' if i==0 else f'ne{i-1}',(0,43,0) if i==0 else (0,5.6,-.6),((38,6,-8,-16)[i],0,0),vt(8.6))]
    tooth=lambda x,y,z,w_,h:Q(x-w_/2,y,z,w_,h,2.4,W,6.6)
    # a skull with a real dome, hollow cheeks and a long jaw
    P+=[('head','neck',(0,6,-2),(-32,-10,-8),[*bl(0,3,2,21,4,23,W,4.6,b=.16),*bl(0,6,2.4,27,11,29,W,5,b=.17),*bl(0,16.9,2.8,25,4,27,W,5.3,b=.17),*bl(0,20.8,3.2,19,2.6,21,W,5.6,b=.2),*loft([(-6,0,-5,11,10),(-2,0,-5,14,13),(3,0,-4,17,16)],W,(4.8,4),st=2,b=.14),
        b(-2,4,-13.6,4,8,4,5.2),Q(-2.2,1.4,-13.2,1.9,4.2,1.6,'pit',0),Q(.3,1.4,-13.2,1.9,4.2,1.6,'pit',0),*[tooth(-5.6+i*2.24,-9.6-(i in(0,5))*2.8,-11.2,1.8,5+(i in(0,5))*2.8) for i in range(6)],*[Q(x,y,-12.6+dz,1.2,h,2,'pit',0) for x,y,h,dz in((5.4,15,4,-.1),(6.4,18,3,.9),(4.4,17.4,2,.9))]]),
        ('jaw','head',(0,-1,3),(26,0,4),[*[b(s*8.6-1.4,-9,-5,2.8,11,7,4.6) for s in(-1,1)],*[b(s*7.6-1.3,-10.4,-14,2.6,4,11,5) for s in(-1,1)],*loft([(-14,0,-15,6,4),(-11,0,-15,13,6),(-7,0,-15,16,6)],W,(5.6,4.2),st=1.8,b=.2),*[tooth(-6+i*2.4,-7,-17,1.9,(5.6,3.4,4.2,3,4,5.6)[i]) for i in range(6)]])]
    for s,q in LR:P+=[('bw'+q,'head',(1*s,11.4,-12.6),(0,-16*s,16*s),[b(0 if s>0 else -12.4,0,-1.6,12.4,3,6,6),b(1 if s>0 else -10,-1.4,-1.1,9,1.6,4,3.6)]),('cz'+q,'head',(2.4*s,.6,-12),(0,-26*s,-14*s),[b(0 if s>0 else -11,-1.2,-1,11,3.2,5,5.6)]),('tm'+q,'head',(11*s,7,0),(0,0,0),[Q(-2 if s>0 else -1,-5,-5,3,7,8,'i_b',2)])]+sock(s,6.4,7.4,-11.6,8.6,7.6,-16,FL)
    # arms to the knees
    for s,q in LR:P+=[('arm'+q,'sh'+q,(1*s,-3,0),(0,0,0),shaft(40,11.4)),('fore'+q,'arm'+q,(0,-42,0),(0,0,0),[*[dict(z) for z in shaft(41,9,.46)]]),('ul'+q,'fore'+q,(3.6*s,0,2.4),(-2,0,-2*s),loft([(-40,0,0,3,3),(-20,0,0,2.8,2.8),(-3,0,0,5,5),(5,0,1,4,4)],W,(5,3.4),st=3,b=.2)),*spk('eb'+q,'fore'+q,(0,1,4),(64,0,0),12,5,W,(6.2,4.2))]+[('hand'+q,'fore'+q,(0,-44,0),(0,0,0),[*loft([(-10,0,-1,12,4.6),(-5,0,-.5,10,5),(0,0,0,6,5)],W,(5.4,4.6),st=2,b=.2)])]
    for n,s,lr,sr,pr in((0,1,(-24,-16,-8),(30,0,2),(-6,0,6)),(1,-1,(10,20,10),(20,0,-2),(-30,0,-8))):
        P+=[(f'leg{n}','body',(16*s,-4,1),lr,shaft(44,13)),(f'shin{n}',f'leg{n}',(0,-46,0),sr,shaft(42,11,.46)),(f'fb{n}',f'shin{n}',(4.4*s,-3,2.6),(0,0,1*s),loft([(-39,0,0,3.4,3.4),(-18,0,0,2.8,2.8),(0,0,0,4.6,4.6)],W,(4.8,3.4),st=3,b=.2)),(f'kn{n}',f'shin{n}',(0,2,-5.6),(-6,0,0),loft([(-5,0,0,5,3),(0,0,0,9,4.6),(5,0,0,6,3.4)],W,(6.2,4.6),st=1.8,b=.24)),
            (f'paw{n}',f'shin{n}',(0,-44,0),pr,[*loft([(-6,0,2,13,15),(-2,0,1.4,11,12),(2,0,0,8,8)],W,(5.4,4.4),st=2.6,b=.2)])]
        for i in range(4):P+=hook(f'to{n}{i}',f'paw{n}',(-4.8+i*3.2,-3,-3),(74,(1.5-i)*13,0),[(10,0,0),(10,20,0),(8,16,0)],4.2,.9,W,(6.2,4.6))
    # dark rags: a collar, a torn cloak, a long cloth between the legs
    P+=[('sc','chest',(0,37,-3),(8,0,0),[*loft([(-5,0,-2,38,30),(0,0,-1,35,28),(5,0,1,26,22),(8,0,2,18,16)],C_,(4.4,2.4),st=2.4,b=.22)])]
    for i in range(6):P+=strip(f'cl{i}','chest',((-17.5+i*7),35,11+(i in(2,3))*2),(8,0,(i-2.5)*-4),8.6,104-(i*5%4)*13,C_,3.2-i%2*.5,5,(4,3,-3),ph=i*.8)
    for i,(x,z,ry_,l,w_) in enumerate(((0,-10,0,60,13),(-12,-7,42,38,9),(12,-7,-42,30,9),(-14,4,88,46,12),(14,4,-88,40,12),(5,13,178,56,12),(-6,13,184,44,12))):P+=[(f'hc{i}','body',(x,3,z),(0,ry_,0),[])]+strip(f'hs{i}',f'hc{i}',(0,0,0),(-5,0,0),w_,l,C_,3.8-i%2*.6,4,(5,3,-4),ph=i)
    P+=[('belt','body',(0,-3,2),(0,0,0),[*bl(0,-2.4,0,27,5,22,C_,4.4,b=.22),*bl(0,-3.2,-10.6,8,7,3,W,5.4,b=.2)])]
    for n,ry_ in((0,-14),(1,16)):M,t=fk(P,f'shin{n}');a=np.radians(ry_);setrot(P,f'paw{n}',turn(M.T@np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]])))
    g=[fk(P,f'paw{n}')[1][1] for n in(0,1)];print('feet',g)
    # bow in the left, long fingers open on the right
    for q in 'LR':print(q,fk(P,'arm'+q)[1])
    A,B_=dn(66,92,-44),dn(-78,84,-30);reach(P,'L',A,np.array([-30,0,-20,-40,0.]));reach(P,'R',B_,np.array([-10,0,34,-34,-10.]))
    f=np.array([.35,0,-1.]);f/=np.linalg.norm(f);Y=np.array([.20,-1,-.16]);Y=-Y;Y-=f*(Y@f);Y/=np.linalg.norm(Y);N=np.column_stack([np.cross(Y,-f),Y,-f]);M,_=fk(P,'foreL');setrot(P,'handL',turn(M.T@N));setrot(P,'handR',(-26,20,-8))
    P+=claw_('R',-1,'handR',(-20,-26,-24,-34),1.2)+[('grip','handL',(0,-4,-3),(0,0,0),[z for i in range(4) for z in(b(-5.4,-7.4+i*3.5,-6.4,10.8,3,5,5.2+i%2*.3),b(3-.4,-7.4+i*3.5,-5,3.4,3,10,4.8))]+[b(-6,-1,-6,4,4,11,5)])]
    P+=[('bow','handL',(0,-4,-4),(0,0,0),[*loft([(-13,0,0,6,6),(0,0,0,7.4,7.4),(13,0,0,6,6)],C_,(4.6,3),st=2.4,b=.24),*[z for y in(-14,12) for z in loft([(y,0,0,8.4,8.4),(y+2.6,0,0,8.4,8.4)],W,(6,5),st=2,b=.24)]])]
    for s in(-1,1):
        q='ud'[s<0];g=lambda u,s=s:(0,s*(12+72*sin(u*1.45)),-13*sin(u*2.5)+34*u**2.3-12*max(0,u-.8)*3)
        P+=curve('bw'+q+'_','bow',g,11,8,2.6,5.2,up=(1,0,0),flat=.8)
        for i,u in enumerate((.2,.38,.56)):y,z=g(u)[1:];P+=spk(f'bs{q}{i}','bow',(0,y,z-2),((-62-i*16) if s>0 else -118+i*16,0,0),14-i*2.4,4.4,W,(6.6,4.6))
        y,z=g(.93)[1:];P+=[seg('sg'+q,'bow',(0,y,z),(0,0,z),1.1,1.1,FL,6.4,up=(1,0,0))]
    seen=set();L_=list(P);R_=[]
    while L_:
        n=len(L_)
        for p in list(L_):
            if p[1] is None or p[1] in seen:R_.append(p);seen.add(p[0]);L_.remove(p)
        assert len(L_)<n,[p[:2] for p in L_][:5]
    done('zs1',R_,2048)
ALL.clear();ALL.update(zs1=('Мутант-скелет',skeleton,-28))
if __name__=='__main__':
    skeleton();sheet(['zs1'],sys.argv[1],cols=1,Z=1500);print(sum(len(p[4]) for p in MOB['zs1']['parts']),len(MOB['zs1']['parts']))
