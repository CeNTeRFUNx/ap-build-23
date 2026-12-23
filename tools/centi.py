import numpy as np
from species import *
import mesh
def _cseg(k,lod=0): # scolopendra: flat glossy plates, no bone
    q=[1,.6,.36][lod];R=lambda n,m=3:max(m,int(round(n*q)));g=Part(f'seg{k}');t=1-.35*(k/13)**2
    surf(g,ell((0,0,0),(.215*t,.10*t,.215)),R(10),R(14),'ceph',vr=(.1,.55));surf(g,lambda s,u:np.stack([.245*t*np.sin((u-.5)*2.7)*np.sin(np.pi*np.clip(.16+.7*s,0,1))**.45,t*(-.01+.125*np.cos((u-.5)*2.7))+.02*(1-s),.235-.46*s],-1),R(8),R(14),'silk',even=True)
    for sd in(-1,1):o=np.array([sd*.15*t,-.02,0]);d=np.array([sd,-.05,0]);surf(g,tube([o,o+d*.05,o+d*.10],[.040,.046,.034]),R(5),R(8),'leg',vr=(0,.12))
    return g.done()
def _seg(k,lod=0):
    q=[1,.6,.36][lod];R=lambda n,m=3:max(m,int(round(n*q)));g=Part(f'seg{k}');rs=np.random.default_rng(k+40);t=1-.35*(k/13)**2
    def bd(s,u):
        a=2*np.pi*u;pr=np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.45;x=.17*t*pr*np.sin(a);y=np.cos(a);y=np.where(y>0,.10*y+.035*np.exp(-(np.sin(a)/.25)**2),.09*y)*pr*t;return np.stack([x,y,.21-.42*s],-1)
    surf(g,bd,R(12),R(16),'ceph',vr=(.1,.55),ao=lambda P,N:.5+.5*np.clip(N[...,1]*.7+.5,0,1))
    surf(g,tube([(0,0,-.14),(0,0,-.34)],[.085*t,.080*t]),R(6),R(10),'flesh')
    surf(g,tube([(0,.09*t,.02),(0,.27*t,-.05),(0,.36*t,-.20)],[.045,.030,.003],wob=.1),R(8),R(7),'silk');surf(g,ell((0,.11*t,.02),(.085*t,.055,.075)),R(6),R(9),'silk')
    for sd in(-1,1):
        surf(g,tube([(sd*.05,.10*t,.0),(sd*.17*t,.09,.02),(sd*.215*t,-.02,.05),(sd*.15*t,-.13,.08),(sd*.05,-.16,.10)],[.028,.026,.023,.018,.003],wob=.08),R(14),R(7),'silk')
        o=np.array([sd*.12*t,-.02,0]);d=np.array([sd,-.05,0]);surf(g,tube([o,o+d*.05,o+d*.10],[.045,.055,.040]),R(5),R(8),'leg',vr=(0,.12))
    return g.done()
import functools
@functools.lru_cache(None)
def parts(lod=0):
    b=build('spine',lod);return b,[_seg(k,lod) for k in range(13)]
class Centi:
    """head + 13 vertebrae on a path; every segment owns a leg pair, legs run a travelling wave"""
    N=13;SP=.40
    def __init__(s,k=1.1,lod=0):s.k=k;s.lod=lod
    def posed(s,path,phase=0.,reach=1.,chel=.3,lift=.20,rear=0.,palp=.3):
        """path(u)->(pos, up) u = distance behind head, in model units"""
        b,S=parts(s.lod);G={g.name:g for g in b['parts']};out=[];h=.42
        def fr(u):
            p,up=path(u);q,_=path(u+.12);r_,_=path(u-.12);d=unit(r_-q);x=unit(np.cross(up,d));return p,np.stack([x,np.cross(d,x),d],1)
        p,R0=fr(0);R0=R0@rx(-rear)
        for g in b['parts']:
            if g.name[:3]=='leg' or g.name=='abdomen':continue
            r=np.eye(3)
            if g.name[:5]=='cheli':sd=1 if g.name[5]=='L' else -1;r=rz(sd*chel*.45)@rx(-chel*.9)
            if g.name[:4]=='palp':r=rx(-palp)
            out.append((g,R0@r,R0@(g.pivot+[0,h,0])+p))
        for k in range(s.N):
            P,R=fr(.22+k*s.SP);t=1-.35*(k/13)**2;hh=h*(1+.05*np.sin(phase*2-k*.9));out.append((S[k],R,P+R@np.array([0,hh,0])))
            LL=b['p']['legs'][min(3,k//3)];L=[x*(.86+.10*np.sin(k*.5))*t**.5 for x in LL]
            for sd in(-1,1):
                ph=phase-k*.62+(sd>0)*np.pi;st=np.cos(ph);up_=max(0,np.sin(ph))
                A=np.array([sd*.21*t,hh-.03,0]);F=np.array([sd*(1.18+.16*np.sin(k*1.3))*reach*t,up_*lift,.30*st+.10*(4-k)/6])
                K,An,Ft=legik(A,F,*L,out=np.array([sd,0,0.]))
                for nm,o_,e in(('femur',A,K),('tibia',K,An),('meta',An,Ft)):
                    g=G[f'leg{min(3,k//3)}_{nm}'];f=np.linalg.norm(e-o_)/LL[('femur','tibia','meta').index(nm)];out.append((g,R@basis(e-o_)@np.diag([1,1,f]),P+R@o_))
        P,R=fr(.22+s.N*s.SP);out.append((G['abdomen'],R,P+R@np.array([0,h,0])));return out
    def total(s):b,S=parts(s.lod);return quads(b)+sum(len(g.Q) for g in S)+(s.N*2-8)*sum(len(g.Q) for g in b['parts'] if g.name[:4]=='leg0')
def flat(pts,up=(0,1,0)):
    """polyline (head first) -> path(u); extrapolates in front of the head"""
    pts=np.asarray(pts,float);d=np.concatenate([[0],np.cumsum(np.linalg.norm(np.diff(pts,axis=0),axis=1))])
    def f(u):
        if u<0:return pts[0]+unit(pts[0]-pts[1])*(-u),np.array(up,float)
        return np.array([np.interp(u,d,pts[:,j]) for j in range(3)]),np.array(up,float)
    return f
