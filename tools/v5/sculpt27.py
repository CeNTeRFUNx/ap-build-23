"""2.5: a new way of making monsters. The body is modelled as one solid (muscles, skull, cloth grow into each other), and only then cut into voxels or facets."""
import numpy as np,sys
from scipy.ndimage import map_coordinates
V=lambda *a:np.array(a,float)
ramp=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
RMP=dict(rot=ramp('120c0a 281a14 443022 624a30 826840 a48a58 c6ae7c e8d6ac'),skin=ramp('060f0a 0e2214 1a3a20 2b5730 447842 689a58 9abf7c d2e4ae'),shirt=ramp('03161c 08282f 0f3f47 1a5a60 2c7a7c 4c9c9a 7cc0b8 bce2d8'),pants=ramp('08081e 111134 1e1e50 2e2f6e 43468c 6266aa 9094c8 c8cbe8'),flesh=ramp('1c0408 3e0a12 681420 942630 bc443e da6c58 f09c80 ffd4bc'),bone=ramp('2a1e18 54423a 7e6a5a a69280 c8b69e e2d4ba f4ead4 fffaf0'),claw=ramp('0c0808 1e1614 342824 50403a 746054 9a8674 c4b29c ece0cc'),eye=ramp('d81808 f03010 ff5018 ff7020 ff9838 ffc060 ffe090 fff4c8'),pit=ramp('050304 080506 0c080a 120c0e 1a1214 241a1c 302426 40302e'))
rs=np.random.default_rng(7);_N=rs.normal(size=(24,24,24))
def noise(p,s):return map_coordinates(_N,(p/s).T%24,order=1,mode='grid-wrap')
# ---- solids
def cap(p,a,b,r0,r1=None):
    r1=r0 if r1 is None else r1;a,b=V(*a),V(*b);d=b-a;h=np.clip((p-a)@d/(d@d),0,1);return np.linalg.norm(p-a-h[:,None]*d,axis=1)-(r0+(r1-r0)*h)
def rot(ax,ay,az):
    a,b,c=np.radians([ax,ay,az]);X=np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]]);Y=np.array([[np.cos(b),0,np.sin(b)],[0,1,0],[-np.sin(b),0,np.cos(b)]]);Z=np.array([[np.cos(c),-np.sin(c),0],[np.sin(c),np.cos(c),0],[0,0,1]]);return Z@Y@X
def ell(p,c,r,R=None):
    q=p-V(*c);q=q@R if R is not None else q;r=V(*r);k0=np.linalg.norm(q/r,axis=1);k1=np.linalg.norm(q/(r*r),axis=1)+1e-9;return k0*(k0-1)/k1
def box(p,c,h,r=0,R=None):
    q=p-V(*c);q=q@R if R is not None else q;d=np.abs(q)-V(*h)+r;return np.linalg.norm(np.maximum(d,0),axis=1)+np.minimum(d.max(1),0)-r
def su(a,b,k):h=np.clip(.5+.5*(b-a)/k,0,1);return b+(a-b)*h-k*h*(1-h)
def sub(a,b,k):h=np.clip(.5-.5*(a+b)/k,0,1);return a+(-b-a)*h+k*h*(1-h)
def join(l,k):
    o=l[0]
    for x in l[1:]:o=su(o,x,k)
    return o
def chain(p,pts,rr):return join([cap(p,pts[i],pts[i+1],rr[i],rr[i+1]) for i in range(len(pts)-1)],1.5)
# ---- the zombie
KH=1.34;H0=V(3,106,-41);HR=rot(-6,20,7) # the head: where, and how it is turned
def hd(x,y,z):return tuple(H0+HR@V(x,y,z)*KH)
LE,LW=(43,78,-20),(37,93,-56);RE,RW=(-46,62,-4),(-41,27,-30)
def hand(p,w,fwd,up,s,k,open_): # palm and five fingers that hook
    f=V(*fwd)/np.linalg.norm(fwd);u=V(*up)-f*(V(*up)@f);u/=np.linalg.norm(u);r=np.cross(f,u)*s;w=V(*w);at=lambda a,b,c:tuple(w+f*a*k+r*b*k+u*c*k)
    S=[cap(p,at(-1,0,0),at(5,0,0),4.3*k,4.9*k)];C=[]
    for i,b in enumerate((-4.6,-1.6,1.6,4.5)):
        l=(6.2,7.4,7.2,5.8)[i];a0=at(7,b,.6);a1=at(7+l*.95,b*1.35,1.9-open_);a2=at(7+l*1.55,b*1.5,-2.4-open_*2.2);a3=at(7+l*2.05,b*1.5,-10.5-open_*2.2);S+=[cap(p,at(2,b*.7,0),a0,2.3*k,2*k),cap(p,a0,a1,1.95*k,1.75*k),cap(p,a1,a2,1.8*k,1.3*k)];C+=[cap(p,a2,a3,1.3*k,.15)]
    t0,t1,t2,t3=at(1,5,-.6),at(4.5,8.6,-2.2),at(8.4,8.8,-5),at(11,7,-10);S+=[cap(p,t0,t1,2.5*k,2*k),cap(p,t1,t2,2*k,1.5*k)];C+=[cap(p,t2,t3,1.5*k,.25)];return join(S,1.6),np.min(C,0)
def scene(p): # every stuff with its own distance; what is nearest is what one sees
    n1=noise(p,5.);n2=noise(p+40,11.);x,y,z=p.T
    ch=ell(p,(0,80,-2),(23,18,15),rot(24,0,0));torso=join([ch,ell(p,(0,94,6),(26,12,14),rot(24,0,0)),ell(p,(0,100,4),(14,8,11)),cap(p,(0,70,-1),(0,54,6),12.5,11.5),ell(p,(0,50,7),(14.5,8,11)),cap(p,(0,92,-4),(1,98,-16),9.5,8)],5)
    for s in(1,-1):
        torso=su(torso,ell(p,(s*10,83,-13),(11,7.6,5.2),rot(26,s*14,s*6)),2.2);torso=su(torso,cap(p,(s*15,70,-4),(s*20,84,-4),5,7),3) # breast, the wide muscle under the arm
        for j in range(3):torso=su(torso,ell(p,(s*4.6,71-j*5.6,-11.6+j*2.3),(4.5,3,3)),1.1)
        torso=su(torso,cap(p,(s*5,98,-9),(s*24,94,0),5,6),4)
    L=join([ell(p,(28,91,-1),(11,11.5,11.5)),cap(p,(28,90,-1),LE,8.4,6.4),ell(p,(34,82,-11),(6.6,9,6),rot(0,0,35)),ell(p,(37,87,-4),(5.6,8,6.4))],3);La=join([cap(p,LE,LW,6.3,4.1),ell(p,(40,86,-25),(6.6,6.6,11),rot(18,10,0)),ell(p,(37,80,-27),(4.4,4,10),rot(20,10,0))],2.6)
    R=join([ell(p,(-30,90,1),(12.5,12.5,12.5)),cap(p,(-30,88,0),RE,9.6,7.4),ell(p,(-37,79,-4),(7.6,10,7),rot(0,0,-30)),ell(p,(-40,80,5),(6.6,10,6))],3);Ra=join([cap(p,RE,RW,7.4,4.8),ell(p,(-45,58,-7),(7.4,11,7.6),rot(-34,0,0)),ell(p,(-38,57,-12),(5,10,5.6),rot(-36,0,0))],2.6)
    hL,cL=hand(p,LW,(-.12,.2,-1),(.1,1,.2),1,1.3,-1.6);hR,cR=hand(p,RW,(.1,-.8,-.75),(0,-.7,.75),-1,1.5,-.6)
    # the head
    q=(p-H0)@HR/KH;sk=join([box(q,(0,2.6,1.4),(10,8.2,10.4),4.2),cap(q,(-7.4,3.4,-9.2),(7.4,3.4,-9.2),2.3),cap(q,(-9.2,-2.6,-5),(-3.6,-4.6,-10.8),1.9,2.1),cap(q,(9.2,-2.6,-5),(3.6,-4.6,-10.8),1.9,2.1),box(q,(0,-4.6,-7),(5.6,2.2,5),1.6)],1.9)
    for s in(1,-1):sk=su(sk,cap(q,(s*.9,2.6,-12.),(s*8.8,6.8,-9.6),2.,1.8),1.);sk=su(sk,ell(q,(s*11,-.5,2),(1.3,4.4,3),rot(0,s*-24,0)),.8)
    for s in(1,-1):sk=sub(sk,ell(q,(s*9.6,-5.4,-5.4),(2.6,3.4,4)),1.4)
    for s in(1,-1):sk=sub(sk,ell(q,(s*4.7,-.1,-11.8),(3.9,3.1,4.2),rot(0,0,s*20)),.8);sk=sub(sk,ell(q,(s*.95,-3.,-13),(1.,1.9,2.6),rot(0,0,s*16)),.4);sk=su(sk,cap(q,(s*1.6,-.6,-12),(s*6.4,-3,-10.6),.9,1.1),.8)
    jR=rot(-36,0,-6);J=V(0,-5.6,1.4);jq=(q-J)@jR;jaw=join([cap(jq,(-8,-1.6,0),(-6.2,-2.8,-12),2.1,2.1),cap(jq,(8,-1.6,0),(6.2,-2.8,-12),2.1,2.1),cap(jq,(-5.6,-2.9,-12.8),(5.6,-2.9,-12.8),2.3),cap(jq,(0,-4,-13),(0,-4.6,-12),2.4)],1.6);flo=box(jq,(0,-3.2,-6),(6.6,1.1,7.4),1)
    neck=cap(p,(1,97,-12),hd(0,-3,6),8.6,8)
    for s in(1,-1):neck=su(neck,cap(p,(s*6,95,-12),hd(s*6.5,-5,2),1.9,1.6),1.)
    skin=join([torso,L,R,neck],2.6);skin=su(skin,La,2);skin=su(skin,Ra,2);skin=su(skin,sk*KH,2.);skin=su(skin,hL,1.5);skin=su(skin,hR,1.5)
    skin=su(skin,jaw*KH,1.2);skin=su(skin,cap(q,(-8.4,-3,-4),tuple(J+jR@V(-7.4,-1.6,-7)),.8,.6)*KH,.8);skin=su(skin,cap(q,(8.4,-3,-2),tuple(J+jR@V(7.4,-1.6,-4)),.9,.6)*KH,.8)
    feet=[]
    for s,k,a in((1,(14,27,-9),(13,7,1)),(-1,(-13,27,2),(-16,7,14))):
        h_=(s*9,48,6);leg=join([cap(p,h_,k,10,7),ell(p,tuple((V(*h_)*.6+V(*k)*.4)+V(0,0,-2)),(8.6,11,8.6)),cap(p,k,a,6.4,4.2),ell(p,tuple(V(*k)*.62+V(*a)*.38+V(0,0,3)),(5.2,8,5)),ell(p,tuple(V(*k)+V(0,0,-3)),(5,5,4))],3);d=V(s*.22,0,-1);d/=np.linalg.norm(d);e=np.cross(d,V(0,1,0));A=V(*a)
        ft=join([cap(p,tuple(A+V(0,-1,2)),tuple(A+d*9+V(0,-3.4,0)),4.6,3.4)]+[cap(p,tuple(A+d*7+e*t+V(0,-3.6,0)),tuple(A+d*13+e*t*1.3+V(0,-4.8,0)),2.2,1.9) for t in(-3.4,-.6,2.4)],1.4);feet+=[(leg,ft,[cap(p,tuple(A+d*13.4+e*t*1.3+V(0,-4.6,0)),tuple(A+d*17+e*t*1.34+V(0,-6,0)),1.3,.3) for t in(-3.4,-.6,2.4)])]
    legs=np.minimum(feet[0][0],feet[1][0]);skin=su(skin,legs,3);skin=su(skin,np.minimum(feet[0][1],feet[1][1]),1.4);claw=np.min([cL,cR]+feet[0][2]+feet[1][2],0)
    # what has been torn away: the side, the forearm, the cheek
    w1=ell(p,(15,71,-10),(10,10,9))+n1*.8;w2=ell(p,(-44,52,-16),(6,10,6))+n1*.7;w3=ell(q,(9.4,-4.4,-6),(4,4,5))*KH+n1*.4;raw=np.minimum(np.minimum(w1,w2),w3);flesh=skin+2.2;skin=np.maximum(skin,-raw)
    bone=[]
    for j in range(5):
        a=[(2+14.4*np.sin(t),79-j*4.5-3.2*np.sin(t*.9),-3-13.4*np.cos(t)+j*.9) for t in np.linspace(.15,2.,7)];bone+=[chain(p,a,[1.25]*7)]
    bone+=[cap(p,(RE[0]-2,RE[1]-6,RE[2]-4),(RW[0]-1,RW[1]+5,RW[2]+1),1.7,1.5),cap(p,(RE[0]+2,RE[1]-7,RE[2]-6),(RW[0]+2,RW[1]+5,RW[2]),1.3,1.2)];flesh=np.maximum(flesh,-(w1+4.5)) # a hollow behind the ribs
    flesh=sub(flesh,cap(p,(-43,56,-12),(-40,46,-20),3.2),1.)
    for i in range(9):t=i/8;b=V(0,52+46*t,16.5-3*t-5*(2*t-1)**2+1.5);l=(3,4.5,6,7.6,8.8,9.4,8.4,6.4,4.4)[i];bone+=[cap(p,tuple(b+V(0,0,-4)),tuple(b+V((i%2-.5)*1.5,l*.62,l)),2.3,.35)]
    tooth=[]
    for i in range(8):t=(i+.5)/8*2-1;a=V(t*5.7,-6,-11.4+abs(t)**2.2*3.6);l=(4.4,6.6,3.6,4.8,4.2,3.4,6.8,4.6)[i];tooth+=[cap(q,tuple(a),tuple(a+V(t*.5,-l,-.9)),1.05,.18)]
    for s_ in(1,-1):tooth+=[cap(jq,(s_*6.3,-1.4,-9.4+j*2.6),(s_*6.3,1.6,-9.6+j*2.6),.95,.3) for j in range(3)]+[cap(q,(s_*6,-6,-6.6+j*2.4),(s_*6.1,-8.8,-6.8+j*2.4),.95,.3) for j in range(2)]
    nb=len(bone);bone=bone+[]
    for i in range(7):t=(i+.5)/7*2-1;a=V(t*5.7,-1.6,-13+abs(t)**2.2*3.2);l=(4.,6.4,3.4,4.4,3.6,6.,4.4)[i];tooth+=[cap(jq,tuple(a),tuple(a+V(0,l,-.8)),1.05,.18)]
    bone=np.minimum(np.min(bone,0),np.min(tooth,0)*KH);tong=chain(jq,[(0,-1.6,-1),(0,-.8,-5),(.6,-.4,-9.6)],[2.4,2.2,1.3]);gum=box(q,(0,-6.2,-6),(5.9,.9,5.6),.8);flesh=np.minimum(flesh,np.min([flo,tong,gum],0)*KH)
    eye=np.minimum(ell(q,(4.7,.1,-10.6),(2.5,1.,1.5),rot(0,0,20)),ell(q,(-4.7,.1,-10.6),(2.5,1.,1.5),rot(0,0,-20)))*KH;pit=np.minimum(ell(q,(0,-8,2.4),(6,4,4)),box(q,(0,-.8,-7.8),(8.2,3.4,2.),1))*KH
    # cloth: the body a little swollen, cut by a ragged line, with holes
    sh=join([torso,np.maximum(L,-(y-77+(x-28)*-.1)),np.maximum(R,-(y-76))],2.6)-1.5-.35*np.sin(x*.9+y*.25+n2*2)*(y<84);hemL=59+4*np.sin(x*.5+z*.3)+3*n1;sh=np.maximum(sh,hemL-y);sh=np.maximum(sh,y-97.5+abs(x)*.12+ (z<-12)*3)
    cutL=79+2.6*np.sin(z*1.1)+1.6*n1;arm=np.abs(x)>27;sh=np.where(arm,np.maximum(sh,cutL-2*(x<0)-y),sh);hole=np.minimum(np.minimum(ell(p,(16,71,-12),(12.5,13,11))+n1*1.4,ell(p,(-7,82,-19),(6.5,8,7))+n1*1.6),np.minimum(ell(p,(-26,97,-4),(6,5,7))+n1,ell(p,(-13,66,-12),(4,5,6))+n1));sh=np.maximum(sh,-hole);sh=np.maximum(sh,-(np.abs(x)+(y-100)*.9+1.5) if 0 else sh-99)
    pa=join([legs,ell(p,(0,50,7),(14.5,8,11))],3)-1.4-.3*np.sin(y*.55+x*.2+n2*2.4);pa=np.maximum(pa,15+3*np.sin(x*.9+z*.7)+2.4*n1+6*(x<0)-y);pa=np.maximum(pa,y-57);pa=np.maximum(pa,-(ell(p,(15,28,-15),(4.6,5,5))+n1*.9))
    return dict(skin=skin,flesh=flesh,bone=bone,claw=claw,eye=eye,pit=pit,shirt=sh,pants=pa)
NM=('skin','flesh','bone','claw','eye','pit','shirt','pants')
def dist(p,who=False,chunk=400000):
    D=[];M=[]
    for i in range(0,len(p),chunk):S=scene(p[i:i+chunk]);a=np.stack([S[n] for n in NM]);D.append(a.min(0));M.append(a.argmin(0))
    return (np.concatenate(D),np.concatenate(M)) if who else np.concatenate(D)
def grad(p,e=.8):return (lambda g:g/(np.linalg.norm(g,axis=1,keepdims=True)+1e-9))(np.stack([dist(p+V(*d))-dist(p-V(*d)) for d in((e,0,0),(0,e,0),(0,0,e))],1))
LO,HI=V(-72,-2,-96),V(72,136,40)
def grid(s):
    ax=[np.arange(LO[i],HI[i]+s,s) for i in range(3)];G=np.stack(np.meshgrid(*ax,indexing='ij'),-1);return ax,G.shape[:3],G.reshape(-1,3)
LIGHT=V(-.38,.78,-.5);LIGHT/=np.linalg.norm(LIGHT)
def tone(p,n,how): # which of the eight colours: light over the whole body, hollows, then what the stuff itself has on it
    d,m=dist(p,True);ao=np.zeros(len(p))
    for r,k in((2,.9),(5,.7),(10,.5)):ao+=k*np.clip(1-dist(p+n*r)/r,0,1)
    f=3.5+2.6*(n@LIGHT)-1.25*ao+.5
    if how.get('marks',1):
        a=noise(p,3.2);b=noise(p+17,8.);f+=how.get('grain',.45)*a*(m!=4)+.4*b*(m==0);v=np.abs(noise(p+70,7.))<.07;f-=1.1*(v&(m==0));f+=.55*np.sin(p[:,1]*2.6+p[:,0]*.4+a)*(m==1)
        near=dist_to_wound(p);f=np.where((m==0)&(near<1.6),f-1.2,f);m=np.where((m==0)&(near<.7),1,m)
    sick=(m==0)&(np.linalg.norm((p-H0)@HR/KH-V(0,0,-10),axis=1)>7)&(noise(p+120,9.)+.35*a>1.05) if how.get('marks',1) else np.zeros(len(p),bool)
    f=np.where(m==4,3+2.*(noise(p,1.5)>0),f);f=np.where(m==5,1,f);i=f if how.get('smooth') else np.round(f);i=np.clip(i,0,7);lo=np.floor(i).astype(int);hi=np.minimum(7,lo+1);R=np.stack([RMP[k] for k in NM]+[RMP['rot']]);mm=np.where(sick,len(NM),m);return R[mm,lo]*(1-(i-lo))[:,None]+R[mm,hi]*(i-lo)[:,None],m
def dist_to_wound(p):
    n1=noise(p,5.);q=(p-H0)@HR/KH;return np.minimum(np.minimum(ell(p,(15,71,-10),(10,10,9))+n1*.8,ell(p,(-44,52,-16),(6,10,6))+n1*.7),ell(q,(9.4,-4.4,-6),(4,4,5))*KH+n1*.4)
# ---- drawing
def view(yaw,pitch=14):return rot(pitch,0,0)@rot(0,yaw,0)
def raster(T,Z,Vw,k,cen): # T: triangles n,3,3 -> who is seen at each pixel and where on the body
    P=(T@Vw.T-cen)*k;X=P[...,0]+Z/2;Y=Z/2-P[...,1];D=P[...,2]/k;B=np.full((Z,Z),1e9);I=np.full((Z,Z),-1);W=np.zeros((Z,Z,3),np.float32);x0=np.clip(np.floor(X.min(1)).astype(int),0,Z);x1=np.clip(np.ceil(X.max(1)).astype(int)+1,0,Z);y0=np.clip(np.floor(Y.min(1)).astype(int),0,Z);y1=np.clip(np.ceil(Y.max(1)).astype(int)+1,0,Z)
    de=(Y[:,1]-Y[:,2])*(X[:,0]-X[:,2])+(X[:,2]-X[:,1])*(Y[:,0]-Y[:,2])
    for t in range(len(T)):
        a0,a1,b0,b1=x0[t],x1[t],y0[t],y1[t]
        if a0>=a1 or b0>=b1 or abs(de[t])<1e-9:continue
        gx=np.arange(a0,a1)[None]+.5;gy=np.arange(b0,b1)[:,None]+.5;u=((Y[t,1]-Y[t,2])*(gx-X[t,2])+(X[t,2]-X[t,1])*(gy-Y[t,2]))/de[t];v=((Y[t,2]-Y[t,0])*(gx-X[t,2])+(X[t,0]-X[t,2])*(gy-Y[t,2]))/de[t];w=1-u-v;ok=(u>=-1e-4)&(v>=-1e-4)&(w>=-1e-4)
        if not ok.any():continue
        d=u*D[t,0]+v*D[t,1]+w*D[t,2];bb=B[b0:b1,a0:a1];ok&=d<bb
        if ok.any():bb[ok]=d[ok];I[b0:b1,a0:a1][ok]=t;W[b0:b1,a0:a1][ok]=np.stack([u[ok],v[ok],w[ok]],1)
    return I,W
def voxels(s):
    ax,sh,G=grid(s);O=(dist(G)<0).reshape(sh);O=np.pad(O,1);T=[];N=[]
    for a in range(3):
        for sg in(1,-1):
            f=O&~np.roll(O,-sg,a);c=np.argwhere(f)-1;c=LO+c*s;u,v=[i for i in range(3) if i!=a];o=c.copy();o[:,a]+=sg*s/2;q=[]
            for du,dv in((-1,-1),(1,-1),(1,1),(-1,1)):r=o.copy();r[:,u]+=du*s/2;r[:,v]+=dv*s/2;q.append(r)
            T+=[np.stack([q[0],q[1],q[2]],1),np.stack([q[0],q[2],q[3]],1)];n=np.zeros((len(c),3));n[:,a]=sg;N+=[n,n]
    print('voxel',s,'solid',int(O.sum()),'faces',sum(map(len,T))//2);return np.concatenate(T),np.concatenate(N)
def mesh(s):
    from skimage.measure import marching_cubes
    ax,sh,G=grid(s);v,f,_,_=marching_cubes(dist(G).reshape(sh).astype(np.float32),0);v=v*s+LO
    if s<4:pass
    T=v[f];n=np.cross(T[:,1]-T[:,0],T[:,2]-T[:,0]);n/=np.linalg.norm(n,axis=1,keepdims=True)+1e-9;n*=np.sign((n*grad(T.mean(1))).sum(1))[:,None];print('mesh',s,'triangles',len(f));return T,n
def paint(kind,Z=1150,yaw=-30,s=2.,tex=1.,**how):
    T,N=voxels(s) if kind=='vox' else mesh(s);Vw=view(yaw);Vw=np.diag([1,1,1.])@Vw;Q=T.reshape(-1,3)@Vw.T;lo,hi=Q.min(0),Q.max(0);k=(Z-90)/max(hi[0]-lo[0],hi[1]-lo[1]);cen=(lo+hi)/2;I,W=raster(T,Z,Vw,k,cen);see=I>=0;t=I[see];p=(T[t]*W[see][...,None]).sum(1);n=N[t]
    if kind=='vox':q=(np.floor((p-n*.01-LO+s/2)/tex)*tex+LO-s/2+tex/2)
    else:q=p if not tex else np.floor(p/tex)*tex+tex/2
    if how.get('facet'):q=T[t].mean(1)
    U,inv=np.unique(np.round(q,3),axis=0,return_inverse=True);inv=inv.ravel();g=grad(U)
    if kind=='mesh' and not how.get('facet'):U=U-g*dist(U)[:,None]
    C,m=tone(U,g,how);C=C[inv];mm=m[inv]
    face=(1.04*(n[:,1]>.5)+.56*(n[:,1]<-.5)+.9*(np.abs(n[:,2])>.5)+.74*(np.abs(n[:,0])>.5)) if kind=='vox' else (.72+.34*np.clip(n@LIGHT,-.6,1)) if how.get('facet') else np.ones(len(n))
    face=np.where(mm==4,1.,face);A=np.zeros((Z,Z,4),np.uint8);A[see]=np.c_[np.clip(C*face[:,None],0,255),np.full(len(C),255)].astype(np.uint8);return A,k
def board(items,out,cols,Z):
    from PIL import Image,ImageDraw,ImageFont;import subprocess
    F=ImageFont.truetype(subprocess.run(['fc-match','-f','%{file}','DejaVu Sans:bold'],capture_output=True,text=True).stdout,38);bh=Z+60;rows=-(-len(items)//cols);S=Image.new('RGB',(Z*cols,bh*rows));yy,xx=np.mgrid[0:bh,0:Z];g=np.clip(1-np.hypot((xx-Z/2)/(Z*.62),(yy-bh*.45)/(bh*.62)),0,1)[...,None];bg=Image.fromarray((np.array([22,24,32])+np.array([62,70,84])*g).astype(np.uint8))
    for i,(name,A) in enumerate(items):x,y=i%cols*Z,i//cols*bh;S.paste(bg,(x,y));q=Image.fromarray(A);S.paste(q,(x,y+50),q);ImageDraw.Draw(S).text((x+Z/2,y+32),name,font=F,fill=(240,240,235),anchor='mm')
    S.save(out,quality=91)
if __name__=='__main__':
    import time;t=time.time();Z=int(sys.argv[2]) if len(sys.argv)>2 else 1100;O=[]
    for name,a in (('1. Мелкие воксели',dict(kind='vox',s=1.33,tex=1.33)),('2. Крупные кубики',dict(kind='vox',s=4.,tex=1.,grain=.6)),('3. Гладкая лепка, пиксельная кожа',dict(kind='mesh',s=2.,tex=1.)),('4. Гранёный низкополигон',dict(kind='mesh',s=5.6,tex=0,facet=1,marks=0,smooth=1))):
        try:O.append((name,paint(Z=Z,**a)[0]));print(name,round(time.time()-t))
        except ImportError as e:print(name,e)
    board(O,sys.argv[1],2,Z)
