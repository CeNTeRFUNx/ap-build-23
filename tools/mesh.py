import numpy as np
from scipy.interpolate import PchipInterpolator as PI
from eng import unit
rng=np.random.default_rng(7)
REG=dict(ceph=(0,0,.5,.5),abd=(.5,0,1,.5),leg=(0,.5,.75,.875),eye=(.75,.5,.875,.75),flesh=(.875,.5,1,.75),fang=(.75,.75,1,.875),hair=(0,.875,.5,1),silk=(.5,.875,.75,1),egg=(.75,.875,1,1))
def reguv(r,u,v,pad=.003):
    a,b,c,d=REG[r];return np.stack([a+pad+(c-a-2*pad)*u,b+pad+(d-b-2*pad)*v],-1)
def fbm(p,f=3.,o=3,seed=0):
    r=np.random.default_rng(seed);s=np.zeros(p.shape[:-1]);a=1.
    for i in range(o):
        for _ in range(4):
            d=r.normal(size=3);d/=np.linalg.norm(d);s+=a*np.sin((p@d)*f*2+r.uniform(0,6.28))/4
        f*=2.1;a*=.5
    return s
class Part:
    def __init__(s,name,pivot=(0,0,0)):s.name=name;s.pivot=np.array(pivot,float);s.V=[];s.N=[];s.U=[];s.C=[];s.Q=[];s.n=0
    def add(s,V,N,U,C,Q):
        s.V.append(V);s.N.append(N);s.U.append(U);s.C.append(np.broadcast_to(C,(len(V),)).astype(float));s.Q.append(np.asarray(Q)+s.n);s.n+=len(V)
    def done(s):
        if s.V:s.V=np.concatenate(s.V)-s.pivot;s.N=unit(np.concatenate(s.N));s.U=np.concatenate(s.U);s.C=np.clip(np.concatenate(s.C),0,1);s.Q=np.concatenate(s.Q)
        return s
def surf(part,fn,ns,nt,region,vr=(0,1),ur=(0,1),ao=None,cards=0,clen=.06,cw=.05,hdir=(0,0,-1),hmask=None,lift=.4,eps=1e-3,shade=1.,even=False):
    """cards = tufts: one alpha-cutout quad holds ~10 strands"""
    g=np.linspace(0,1,ns+1);g=g if even else .35*g+.65*(.5-.5*np.cos(np.pi*g))
    S,T=np.meshgrid(g,np.linspace(0,1,nt+1),indexing='ij');P=fn(S,T)
    def nrm(S,T):
        Sc=np.clip(S,.012,.988);a=fn(np.clip(Sc+eps,0,1),T)-fn(np.clip(Sc-eps,0,1),T);b=fn(Sc,T+eps)-fn(Sc,T-eps);return unit(np.cross(b,a))
    N=nrm(S,T);c=P.mean((0,1));flip=((P-c)*N).sum(-1).mean()<0;N=-N if flip else N
    U=reguv(region,ur[0]+(ur[1]-ur[0])*T,vr[0]+(vr[1]-vr[0])*S);C=(ao(P,N) if ao else .80+.20*N[...,1])*shade
    i=np.arange(ns)[:,None]*(nt+1)+np.arange(nt)[None];Q=np.stack([i,i+1,i+nt+2,i+nt+1],-1).reshape(-1,4)
    if flip:Q=Q[:,::-1]
    part.add(P.reshape(-1,3),N.reshape(-1,3),U.reshape(-1,2),np.asarray(C).reshape(-1),Q)
    if cards>0:
        k=cards*4;hs=rng.uniform(.05,.95,k);ht=rng.uniform(0,1,k);hp=fn(hs,ht)
        if hmask is not None:m=hmask(hs,ht,hp);hs,ht,hp=hs[m],ht[m],hp[m]
        hs,ht,hp=hs[:cards],ht[:cards],hp[:cards];n=len(hs);hn=nrm(hs,ht);hn=-hn if flip else hn
        d=unit(np.asarray(hdir,float));t=unit(d-hn*(hn@d)[:,None]+rng.normal(size=(n,3))*.16);v=unit(hn*lift+t*(1-lift));side=unit(np.cross(v,hn));side=unit(side+hn*rng.uniform(-.75,.75,n)[:,None])
        l=clen*rng.uniform(.65,1.3,n)[:,None];w=cw*rng.uniform(.7,1.25,n)[:,None]*.5;b=hp-hn*clen*.07;e=b+v*l-np.array([0,1,0])*l*.10
        V=np.stack([b-side*w,b+side*w,e+side*w,e-side*w],1).reshape(-1,3);q=rng.integers(0,4,n)*.25
        u=np.stack([reguv('hair',q*0,q+.01),reguv('hair',q*0,q+.24),reguv('hair',q*0+1,q+.24),reguv('hair',q*0+1,q+.01)],1).reshape(-1,2)
        part.add(V,np.repeat(unit(hn*.8+v*.4),4,0),u,np.repeat(np.clip(.72+.28*hn[:,1],.4,1),4)*shade,np.arange(n*4).reshape(-1,4))
def ell(c,r):
    c=np.array(c,float);r=np.array(r,float)
    return lambda s,t:np.stack([c[0]+r[0]*np.sin(np.pi*s)*np.sin(2*np.pi*t),c[1]+r[1]*np.sin(np.pi*s)*np.cos(2*np.pi*t),c[2]+r[2]*np.cos(np.pi*s)],-1)
def tube(path,rad,flat=1.,wob=0):
    path=np.array(path,float);pi=PI(np.linspace(0,1,len(path)),path);ri=PI(np.linspace(0,1,len(rad)),rad);L=np.linalg.norm(np.diff(path,axis=0),axis=1).sum()
    dr=unit(np.diff(path,axis=0));A=np.eye(3)[[1,2,0]];ref=A[np.argmin(np.abs(dr@A.T).max(0)+np.array([0,.02,.04]))]
    def fn(s,t):
        p=pi(np.clip(s,0,1));d=unit(pi(np.clip(s+.01,0,1))-pi(np.clip(s-.01,0,1)));x=unit(np.cross(np.broadcast_to(ref,d.shape),d));y=np.cross(d,x);r=ri(np.clip(s,0,1))
        e0=np.clip(s*L/(rad[0]+1e-9),0,1);e1=np.clip((1-s)*L/(rad[-1]+1e-9),0,1);r=r*np.sqrt(1-(1-e0)**2+1e-6)*np.sqrt(1-(1-e1)**2+1e-6);a=2*np.pi*t
        if wob:r=r*(1+wob*np.sin(a*3+s*17)+wob*.6*np.sin(a*5-s*31))
        return p+x*(r*np.sin(a))[...,None]+y*(r*np.cos(a)*flat)[...,None]
    return fn
