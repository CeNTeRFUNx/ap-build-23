"""2.5: the same skeleton with a third of the pieces: one box where there were five, every bone a shaft and two heads."""
from skel34 import *
from skel34 import ALL,seg,path
W,C_,FL='i_b','i_c','i_f'
def X(cx,y,cz,w_,h,d,t=4.8,r=W):return blk(cx-w_/2,y,cz-d/2,w_,h,d,r,t)
def bone(l,a):return[X(0,-l+a*.3,0,a*.6,l-a*.5,a*.6,4.5),X(0,-l-a*.3,0,a*1.1,a*.8,a*1.05,5),X(0,-a*.5,0,a*1.15,a*.95,a*1.1,5)]
def bend(n,par,f,k,a0,a1,t=5,up=(0,0,1),flat=1.):
    p=[f(i/k) for i in range(k+1)];return path(n,par,p,[a0+(a1-a0)*i/(k-1) for i in range(k)],W,t,up,flat)
def finger(n,par,pv,rot,l,c,a=4.2):return[(n,par,pv,rot,[X(0,-1,0,a,l+1,a,5)]),(n+'b',n,(0,l-.6,0),(c,0,0),[X(0,0,0,a*.72,l,a*.72,5.4)]),(n+'c',n+'b',(0,l-.6,0),(c,0,0),[X(0,0,0,a*.4,l*.9,a*.4,6.2)])]
def thorn(n,par,pv,rot,l,a):return[(n,par,pv,rot,[X(0,-1,0,a,l*.55,a,5),X(0,l*.5-1,0,a*.5,l*.5,a*.5,6)])]
def skeleton2():
    vt=lambda a:[X(0,.3,0,a,5,a*.9,4.8),X(0,1.6,a*.7,3,3,a*.8,5)]
    P=[('body',None,(0,92,6),(-4,-8,0),[X(0,-9,4,10,17,9,4.5)])]
    for s,q in LR:P+=[('pl'+q,'body',(4*s,6,2),(0,24*s,24*s),[X(8*s,-9,0,17,13,7,5)]),('pm'+q,'body',(15*s,-7,-5),(0,30*s,0),[X(0,-6,0,9,12,9,4.6)])]
    for i in range(4):P+=[(f'lu{i}','body' if i==0 else f'lu{i-1}',(0,8,4) if i==0 else (0,7.4,0),((-8,0,10,13)[i],0,0),[X(0,.4,0,10.5,6,9.5,4.8),X(0,2,7,3.4,3.4,7,5)])]
    P+=[('chest','lu3',(0,7,0),(10,6,0),[X(0,0,3,8,42,8,4),X(0,8,-7,26,31,16,.8,C_)])]
    for i in range(4):P+=thorn(f'sp{i}','chest',(0,5+i*9.6,7),(120,0,0),11,4.6)
    for s,q in LR: # five thick ribs a side
        for j in range(5):
            y=37-j*8;R=(18,25,26,23,16)[j];Z=(15,20,21,19,14)[j];e=(2.95,2.95,2.9,2.6,2)[j]
            P+=bend(f'ri{j}{q}','chest',lambda u,s=s,y=y,R=R,Z=Z,e=e:(s*R*sin(.2+u*(e-.2)),y+2-9*u**1.5,-8+Z*cos(.2+u*(e-.2))),5,5.4,4.6 if j<4 else 3,5-j*.1,up=(0,1,0),flat=.8)
    P+=[('st','chest',(0,10,-30),(4,0,0),[X(0,0,0,6,18,3.6,5.2),X(0,17,0,11,8,4.4,5.5)])]
    P+=[('soul','chest',(0,8,-20),(0,45,0),[Qg(-5,0,-5,10,12,10,FL,2.8),Qg(-3,11,-3,6,8,6,FL,4.4)])]
    for s,q in LR:
        P+=bend('co'+q,'chest',lambda u,s=s:(s*(3+30*u),33+6*sin(u*2.2)+3*u,-28+24*u**1.4),2,6.4,6.4,5.4,up=(0,1,0))
        P+=[('sb'+q,'chest',(17*s,20,10),(6,14*s,-10*s),[X(0,-12,0,13,14,3.6,4.4),X(0,1,0,21,18,3.8,4.8)]),('sh'+q,'chest',(35*s,38,-2),(0,0,-10*s),[X(0,-7,0,14,14,14,5)])]+thorn('sk'+q,'sh'+q,(3*s,6,0),(0,0,-28*s),22,7)
        for j in range(3): # three great arrows a side
            e=np.radians((68,36,4)[j]);L=(76,80,62)[j];P+=bend(f'fn{j}{q}','chest',lambda u,s=s,e=e,L=L,j=j:(s*(5+L*u*cos(e+.5-.9*u)),33-j*10+L*u*sin(e+.5-.9*u),9+20*sin(u*2.4)-6*u),5,7.4,2.2,5.2,up=(0,0,1),flat=.85)
    for i in range(3):P+=[(f'ne{i}' if i<2 else 'neck','chest' if i==0 else f'ne{i-1}',(0,42,0) if i==0 else (0,7,-.6),((40,4,-22)[i],0,0),[X(0,0,0,9,6,8.4,4.8)])]
    tooth=lambda x,y,z,w_,h:Q(x-w_/2,y,z,w_,h,2.6,W,6.6)
    P+=[('head','neck',(0,7,-2),(-32,-10,-8),[X(0,3,2.4,27,17,28,5),X(0,20,3,21,3.4,22,5.5),X(0,-5,-5,16,9,15,4.7),X(0,4,-12.4,4,8,4,5.2),Q(-2.4,1,-13.6,4.8,4,2,'pit',0),*[tooth(-5.4+i*3.6,-10.4,-11.6,2.9,6) for i in range(4)]]),
        ('jaw','head',(0,-1,3),(26,0,4),[*[X(s*8.4,-9.5,-5,3,12,19,4.6) for s in(-1,1)],X(0,-12,-14.6,17,5.6,7,5.1),*[tooth(-5.4+i*3.6,-7,-17.4,2.9,4.6) for i in range(4)]])]
    for s,q in LR:P+=[('bw'+q,'head',(.6*s,11.4,-12.6),(0,-12*s,16*s),[X(6.6*s,0,1.4,13.2,4,6,5.8)]),('cz'+q,'head',(2.4*s,-.6,-12),(0,-26*s,-8*s),[X(5.6*s,-1,1.4,11,3.6,5,5.4)])]+sock(s,6.4,7.4,-11.6,9,7.8,-16,FL)
    for s,q in LR:P+=[('arm'+q,'sh'+q,(1*s,-3,0),(0,0,0),bone(40,12)),('fore'+q,'arm'+q,(0,-42,0),(0,0,0),[*bone(41,10.4),X(5.4*s,-37,2.6,3.6,34,3.6,4)]),('hand'+q,'fore'+q,(0,-44,0),(0,0,0),[X(0,-10,-.5,13,11,5.4,4.9)])]
    for n,s,lr,sr in((0,1,(-24,-16,-8),(30,0,2)),(1,-1,(10,20,10),(20,0,-2))):P+=[(f'leg{n}','body',(16*s,-4,1),lr,bone(44,14)),(f'shin{n}',f'leg{n}',(0,-46,0),sr,[*bone(42,12),X(6*s,-37,3,4,35,4,4)]),(f'kn{n}',f'shin{n}',(0,0,-7),(-6,0,0),[X(0,-5,0,9,11,4,5.8)]),(f'paw{n}',f'shin{n}',(0,-44,0),(0,0,0),[X(0,-6,2,15,8,16,4.9)])]+[z for i in range(3) for z in finger(f'to{n}{i}',f'paw{n}',(-5+i*5,-2.6,-4),(76,(1-i)*17,0),9,15,4.8)]
    for n,ry_ in((0,-14),(1,16)):M,t=fk(P,f'shin{n}');a=np.radians(ry_);setrot(P,f'paw{n}',turn(M.T@np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]])))
    P+=[('sc','chest',(0,37,-3),(8,0,0),[X(0,-5,-1,34,8,28,3.4,C_),X(0,3,1,22,5,19,4.2,C_)])]
    for i in range(3):P+=strip(f'cl{i}','chest',((i-1)*13,36,12),(8,0,(i-1)*-7),14.4,(84,104,72)[i],C_,3.4-i%2*.5,3,(6,6,6),ph=i*.8)
    for i,(x,z,ry_,l,w_) in enumerate(((0,-8,0,60,17),(-13,2,80,42,15),(13,2,-80,38,15),(0,12,180,52,20))):P+=[(f'hc{i}','body',(x,2,z),(0,ry_,0),[])]+strip(f'hs{i}',f'hc{i}',(0,0,0),(-5,0,0),w_,l,C_,4-i%2*.6,2,(5,3,3),ph=i)
    P+=[('belt','body',(0,-3,2),(0,0,0),[X(0,-2.4,0,28,5.4,22,4.4,C_)])]
    A,B_=dn(66,92,-44),dn(-78,84,-30);reach(P,'L',A,np.array([-30,0,-20,-40,0.]));reach(P,'R',B_,np.array([-10,0,34,-34,-10.]))
    f=np.array([.35,0,-1.]);f/=np.linalg.norm(f);Y=np.array([-.20,1,.16]);Y-=f*(Y@f);Y/=np.linalg.norm(Y);M,_=fk(P,'foreL');setrot(P,'handL',turn(M.T@np.column_stack([np.cross(Y,-f),Y,-f])));setrot(P,'handR',(-26,20,-8))
    for i in range(3):P+=finger(f'fi{i}R','handR',(-4.6+i*4.6,-9,-1),(182,0,(i-1)*-15),11.4,(18,26,32)[i],4.6)
    P+=finger('thR','handR',(6,-3,-2),(-150,0,-34),7.6,20,4)
    P+=[('grip','handL',(0,-4,-3),(0,0,0),[*[X(-.4,-7.6+i*4.8,-3.4,12,4.3,11,5+i%2*.4) for i in range(3)]])]
    P+=[('bow','handL',(0,-4,-4),(0,0,0),[X(0,-15,0,7,30,7,3.6,C_)])]
    for s in(-1,1):
        q='ud'[s<0];g=lambda u,s=s:(0,s*(12+72*sin(u*1.45)),-13*sin(u*2.5)+34*u**2.3-12*max(0,u-.8)*3)
        P+=bend('bw'+q+'_','bow',g,5,9.4,4,5.2,up=(1,0,0),flat=.8)
        y,z=g(.93)[1:];P+=[seg('sg'+q,'bow',(0,y,z),(0,0,z),1.4,1.4,FL,6.4,up=(1,0,0))]
    seen=set();L_=list(P);R_=[]
    while L_:
        n=len(L_)
        for p in list(L_):
            if p[1] is None or p[1] in seen:R_.append(p);seen.add(p[0]);L_.remove(p)
        assert len(L_)<n,[p[:2] for p in L_][:5]
    done('zs1',R_,2048)
ALL.clear();ALL.update(zs1=('Мутант-скелет',skeleton2,-28))
if __name__=='__main__':
    skeleton2();sheet(['zs1'],sys.argv[1],cols=1,Z=1500);print(sum(len(p[4]) for p in MOB['zs1']['parts']),len(MOB['zs1']['parts']))
    ALL['zs1']=('Сзади',skeleton2,150);skeleton2();sheet(['zs1'],sys.argv[1].replace('.jpg','-szadi.jpg'),cols=1,Z=700)
