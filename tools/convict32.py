"""2.5: the Convict with a body: a long bent trunk, and every muscle where it belongs."""
from convict31 import *
from convict31 import ALL
import convict31
def tree(P,*roots):
    keep=set(roots)
    for p in P:
        if p[1] in keep:keep.add(p[0])
    return [p for p in P if p[0] in keep]
def q6():
    O=take(convict31,q5);b=lambda *a,**k:blk(*a[:6],S,*a[6:],**k);o=lambda cx,y,cz,w_,h,d,t=4,bb=.18,r=S:bl(cx,y,cz,w_,h,d,r,t,b=bb)
    P=[('body',None,(0,50,12),(0,0,-3),[*o(0,-15,0,54,16,40,4,.2,J),*o(0,-3,0,57,8,43,4,.2,I),*o(0,-4,0,59,2.2,45,5.6,.2,I),*o(0,3.6,0,59,2.2,45,5.6,.2,I),*o(0,4,1,50,13,36,3.6),*o(0,15,1,54,12,38,3.8)]),
       ('rib','body',(0,25,1),(9,0,0),[*o(0,0,0,64,12,43,3.9),*o(0,11,1,78,13,48,4.1)]),
       ('chest','rib',(0,22,2),(15,0,0),[*o(0,0,1,92,13,50,4.2),*o(0,12,3,88,11,48,4.5),*o(0,22,6,64,7,38,4.9,.22),*o(0,28,9,40,5,28,5.2,.22)])]
    for s,q in LR:
        # belly: four rows, each a little narrower and a little deeper
        for j in range(4):w_=(11.4,12.6,13.2,12.4)[j];P+=[(f'ab{j}{q}',('body','body','rib','rib')[j],(.5*s,(5,12,-6,2.6)[j],(-19.6,-21,-22.4,-22.6)[j]),((8,2,-2,-6)[j],9*s,0),[b(0 if s>0 else -w_,0,-3.4,w_,7.6,7,5,gy=(1.1,-1.5)),b(w_*.2 if s>0 else -w_*.8,1.6,-4.4,w_*.6,4.4,2,5.5)])]
        # the slanting ones beside it, then the fingers of muscle between the ribs
        for j in range(3):P+=[(f'ob{j}{q}','body',((16+j*4.4)*s,(3,7,11)[j],-16.6+j*3),(0,34*s,(-36+j*4)*s),[b(-3.6,0,-2.6,7.2,17,6,4.6-j*.2)])]
        for j in range(4):P+=[(f'se{j}{q}','rib',((23+j*2.6)*s,-5+j*6,-19.6+j*1.8),(0,42*s,(56-j*4)*s),[b(-3,-7,-2.4,6,14,5.6,5-j*.15),b(-1.6,-4,-3.2,3.2,8,1.8,5.5)])]
        # the wide back muscle, seen under the arm
        P+=[('la'+q,'rib',(36*s,-7,4),(0,0,-21*s),[*o(0,0,0,12,16,34,4.2,.22),*o(1*s,14,0,16,15,38,4.5,.22)])]
        # breast: three strands that run to the shoulder
        for j,(y,rz_,l,h) in enumerate(((13,9,41,9),(5.6,-2,42,9.6),(-1.8,-13,37,9))):P+=[(f'pe{j}{q}','chest',(1.2*s,y,-22.4-(j==1)*1.4),(-3+j*3,13*s,rz_*s),[b(0 if s>0 else -l,-h*.5,-5,l,h,11,5.1-j*.25,gy=(1.1,-1.5)),b(l*.12 if s>0 else -l*.78,-h*.26,-6.2,l*.66,h*.5,2.4,5.6-j*.25)])]
        P+=[('cb'+q,'chest',(4*s,21,-19),(0,18*s,5*s),[b(0 if s>0 else -34,-1.8,-2,34,3.8,5,5.9)])]
        # the slope from neck to shoulder, two bands
        for j in range(2):P+=[(f'tr{j}{q}','chest',(7*s,(33,30)[j],(2,16)[j]),(0,(6,-8)[j]*s,(27,24)[j]*s),[*[b(0 if s>0 else -46,-9,-8,46,10,16,5-j*.2)],b(6 if s>0 else -40,.6,-5,34,2.4,10,5.5)])]
    for i,(par,y,z,l) in enumerate((('body',8,20,7),('body',18,21,8),('rib',3,23,10),('rib',13,25,12),('chest',3,27,14),('chest',13,28,16),('chest',23,26,14),('chest',31,23,10))):P+=[(f'vt{i}',par,(0,y,z),(-58,0,(i%2-.5)*6),[b(-4.6,-3,-4,9.2,6,8,5.2),Q(-2.6,1,-2.2,5.2,l*.62,4.4,B,4.6),Q(-1.4,l*.6,-1.2,2.8,l*.42,2.4,B,5.8)])]
    P+=[('neck','chest',(0,31,-15),(-2,0,2),[*o(0,-7,2,31,16,28,4.2,.2),*[b(s*9-3,-6,-14.4,6,15,5,5.1) for s in(-1,1)],b(-2.6,-5,-14,5.2,11,4,4.4)])]
    hd=tree(O,'head');i=next(k for k,p in enumerate(hd) if p[0]=='head');hd[i]=('head','neck',(0,11,-9),(-22,0,4),hd[i][4]);P+=hd
    # arms
    hands=[p for q in 'LR' for p in tree(O,'hand'+q) if not p[0].startswith(('hc','ball'))]
    for s,q in LR:
        P+=[('sh'+q,'chest',(50*s,13,2),(0,0,(10 if s>0 else 24)*s),[*o(2*s,-16,0,34,27,38,4.5,.2),*o(1*s,10,0,25,7,28,5.3,.22)])]
        for j,(z,ry_) in enumerate(((-15,26),(0,0),(15,-26))):P+=[(f'de{j}{q}','sh'+q,(8*s,2,z),(0,ry_*s,8*s),[b(-8 if s>0 else -6,-20,-7.4,14,27,14.8,5-j*.15),b(-4 if s>0 else -3,-27,-5,8,8,10,4.5)])]
        P+=[('arm'+q,'chest',(54*s,8,1),(0,0,0),[*o(0,-44,0,22,46,24,3.8,.2)]),('bi'+q,'arm'+q,(-1*s,-15,-11),(5,0,0),[*o(0,-19,0,19,20,13,4.7,.22),*o(0,-14.6,-3.6,13,12,8,5.2,.22)]),('tc'+q,'arm'+q,(2*s,-13,11),(-5,0,0),[*o(0,-20,0,23,22,13,4.4,.2),*o(0,-25,1,13,8,9,4,.22)]),('ba'+q,'arm'+q,(11*s,-20,0),(0,0,-6*s),[b(-3,-13,-5,6.4,15,10,4.7)]),
            ('fore'+q,'arm'+q,(0,-43,0),(0,0,0),[*o(0,-7,0,22,12,23,4.4,.2),*o(0,-46,0,22,41,23,3.9,.2)]),('br'+q,'fore'+q,(8*s,2,-5),(0,0,5*s),[*o(0,-26,0,16,25,19,4.8,.22),*o(0,-33,0,10,9,13,4.4,.22)]),('fx'+q,'fore'+q,(-8*s,-1,2),(0,0,-5*s),[*o(0,-25,0,14,24,21,4.5,.22)]),('ul'+q,'fore'+q,(0,-1,11),(3,0,0),[b(-4,-29,-2,8,30,6,5),b(-4.6,-2,-2.4,9.2,7,8,5.5)])]
        for j,(x,y,l,z) in enumerate(((-3,-10,15,16),(4,-16,14,-14),(0,-22,12,10))):P+=[(f've{j}{q}','fore'+q,(x,y,-14.4),(0,0,z*s),[b(-.9,-l,-.7,1.8,l,1.6,5.9)])]
    for p in hands:P+=[(p[0],p[1],(0,-45,0) if p[0][:4]=='hand' else p[2],p[3],p[4])]
    P=[p for p in P if p[0][:2]!='ck'];kids={p[0] for p in P};P=[p for p in P if p[1] is None or p[1] in kids]
    reach(P,'L',dn(74,40,-38),np.array([-30,0,-12,-30,0.]));reach(P,'R',dn(-92,150,-14),np.array([-20,0,125,-20,45.]))
    for q,W_ in(('L',beasts.rz(np.radians(-8))@beasts.rx(np.radians(-24))),('R',beasts.rz(np.radians(158))@beasts.rx(np.radians(-16)))):M,_=fk(P,'fore'+q);setrot(P,'hand'+q,turn(M.T@W_))
    for s,q in LR:P+=[('ck'+q,'fore'+q,(0,-39,0),(0,0,0),[*o(0,-6,0,31,13,32,4.1,.16,I),*[z for y in(-7.4,5.4) for z in o(0,y,0,33,2.8,34,5.6,.16,I)],*[Q(x-1.6,-1.4,-17.6,3.2,3.2,2,I,6.8) for x in(-9,0,9)]])]
    P+=[(p[0],p[1],(5,7,0),(0,0,0),p[4]) if p[0]=='pad' else p for p in tree(O,'pad')]
    P+=[p for p in O if p[0].startswith(('leg','shin','paw','fl'))]
    for s,q in LR:
        n=int(s<0);P+=[('cf'+q,f'shin{n}',(0,-3,8),(4,0,0),[*o(0,-15,0,19,16,12,4.8,.22)])]
    lk=next(p for p in O if p[0]=='lk');P+=[('lk','body',(-20,-1,-25),(0,8,8),lk[4])]
    # old wounds
    for par,x,y,z,a,l in(('chest',17,8,-29.5,34,13),('rib',-29,4,-26,-40,11),('body',13,17,-26,70,9)):P+=[(f'sc{par}{l}',par,(x,y,z),(0,0,a),[Q(-l/2,-.9,-.5,l,1.8,1.4,F,4.6),*[Q(-l/2+1.4+j*3.2,-2.6,-.8,1,5.2,1.4,'n_blk',4) for j in range(int(l/3.2))]])]
    M,t=fk(P,'handR');d=np.array([-.46,.80,-.10]);d/=np.linalg.norm(d);Yv=np.array([d[0],-d[1],d[2]]);Z_=np.array([.2,0,1.]);Z_-=Yv*(Z_@Yv);Z_/=np.linalg.norm(Z_);N=np.column_stack([np.cross(Yv,Z_),Yv,Z_]);P+=chain_('hc','handR',(0,-9,-6),turn(M.T@N),6,7.4)
    for p in P:
        if p[0].startswith('hc'):
            for z in p[4]:z['r']=I
    P+=ball_('ball','hc5',(0,-27,0),(180,20,0),19)
    for p in P:
        for z in p[4]:z['t']-=.45*(z['r'] in(S,D_))
    seen=set();L_=list(P);R_=[] # parents first
    while L_:
        n=len(L_)
        for p in list(L_):
            if p[1] is None or p[1] in seen:R_.append(p);seen.add(p[0]);L_.remove(p)
        assert len(L_)<n,[p[:2] for p in L_][:5]
    done('zq2',R_,2048)
ALL.clear();ALL.update(zq2=('Каторжник',q6,-28))
if __name__=='__main__':
    q6();sheet(['zq2'],sys.argv[1],cols=1,Z=1500);print(sum(len(p[4]) for p in MOB['zq2']['parts']))
