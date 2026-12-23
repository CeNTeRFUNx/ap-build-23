import numpy as np,ctypes,cv2
from PIL import Image
lib=ctypes.CDLL('./r2.so');F=ctypes.c_float;I=ctypes.c_int
def unit(a): return a/(np.linalg.norm(a,axis=-1,keepdims=True)+1e-12)
def fp(a): return a.ctypes.data_as(ctypes.POINTER(F))
def bp(a): return a.ctypes.data_as(ctypes.POINTER(ctypes.c_ubyte)) if a is not None else None
def ip(a): return a.ctypes.data_as(ctypes.POINTER(I))
def cam(eye,look):
    f=unit(np.array(look,float)-eye);u0=np.array([0,1.,0]) if abs(f[1])<.98 else np.array([0,0,1.]);r=unit(np.cross(f,u0));return np.stack([r,np.cross(r,f),-f])
class View:
    def __init__(s,W,H,eye,look,fov,ss=2,roll=0):
        s.W,s.H,s.w,s.h=W,H,int(W*ss),int(H*ss);s.eye=np.array(eye,float);s.V=cam(s.eye,look);s.fov=fov
        if roll:c,q=np.cos(roll),np.sin(roll);s.V=np.array([[c,q,0],[-q,c,0],[0,0,1]])@s.V
        s.f=s.h/2/np.tan(np.radians(fov/2));s.items=[]
    def raw(s,V,N,U,C,Q,tex,nt=None,gloss=.3,emis=0,trans=0,bump=1,sh=True): s.items.append((np.asarray(V,float),np.asarray(N,float),U,C,Q,tex,nt,gloss,emis,trans,bump,sh))
    def spider(s,b,posed,tx,pos=(0,0,0),yaw=0,scale=1,M=None,glow=0.,trans=0.,pulse=1.):
        c,q=np.cos(yaw),np.sin(yaw);Y=np.array([[c,0,q],[0,1,0],[-q,0,c]]);Y=Y if M is None else Y@M
        for g,Rm,t in posed:
            if g.n:RR=Y@Rm;s.raw((g.V@Rm.T+t)@Y.T*scale+pos,g.N@RR.T,g.U,g.C,g.Q,tx[0],tx[1],1.,glow if g.name[:4]=='eyes' else getattr(g,'em',0)*pulse,trans+getattr(g,'tr',0),1.)
    def render(s,lights,amb=(.05,.06,.08),fogc=(.01,.012,.016),fog=.05,expo=1.,smap=1536,vig=.5,grain=2.,bloom=.5,aor=.25,steps=28,seed=0,flat=False,sat=1.):
        w,h=s.w,s.h;G=np.zeros((h,w,9),np.float32);z=np.zeros((h,w),np.float32);T3=[]
        for V,N,U,C,Q,tex,nt,gl,em,tr,bu,sh in s.items:
            P=(V-s.eye)@s.V.T;P[:,2]*=-1;A=np.column_stack([P,N@s.V.T,U,C]).astype(np.float32).copy();T=np.concatenate([Q[:,[0,1,2]],Q[:,[0,2,3]]]).astype(np.int32).copy();T3.append((V,T,sh))
            m=np.tile(np.array([gl,em,tr],np.float32),(len(T),1));tex=np.ascontiguousarray(tex);nt=None if nt is None else np.ascontiguousarray(nt)
            lib.gbuf(fp(A),ip(T),fp(m),len(T),bp(tex),bp(nt),tex.shape[1],tex.shape[0],F(bu),fp(G),fp(z),w,h,F(s.f))
        LL=[];SC=[];SM=[]
        for l in lights:
            l=dict(dict(type='pt',pow=1,rad=3,sh=True,vol=.0,sfov=100),**l);col=np.array(l['col'],float)*l['pow'];si=-1
            if l['sh']:
                if l['type']=='dir':d=unit(np.array(l['pos'],float));ce=np.array(l.get('at',(0,0,0)),float);sp=l.get('span',14);e=ce+d*sp*5;Vs=cam(e,ce);ff=smap/2/(sp/ (sp*5))
                else:e=np.array(l['pos'],float);Vs=cam(e,np.array(l['at'],float));ff=smap/2/np.tan(np.radians(l['sfov']/2))
                sm=np.zeros((smap,smap),np.float32)
                for V,T,sh in T3:
                    if sh:P=(V-e)@Vs.T;P[:,2]*=-1;P=P.astype(np.float32).copy();lib.depth(fp(P),ip(T),len(T),fp(sm),smap,F(ff))
                R=Vs@s.V.T;t=Vs@(s.eye-e);SC+=list(np.column_stack([R,t]).ravel())+[ff];SM.append(sm);si=len(SM)-1
            p=s.V@unit(np.array(l['pos'],float)) if l['type']=='dir' else s.V@(np.array(l['pos'],float)-s.eye)
            LL+=[0 if l['type']=='dir' else 1,*p,*col,l['rad'],si,l['vol']*.05]
        L=np.array(LL,np.float32);SC=np.array(SC or [0],np.float32);SM=np.stack(SM).copy() if SM else np.zeros((1,1,1),np.float32)
        ao=np.ones((h,w),np.float32);lib.ssao(fp(z),w,h,F(s.f),F(aor),fp(ao));ao=cv2.blur(ao,(5,5)).copy()
        vw,vh=max(32,w//6),max(18,h//6);vol=np.zeros((vh,vw,3),np.float32)
        if steps:lib.volume(fp(z),w,h,F(s.f),vw,vh,fp(L),len(lights),fp(SC),fp(SM),smap,F(fog),steps,fp(vol));vol=cv2.GaussianBlur(vol,(0,0),1.6).copy()
        out=np.zeros((h,w,3),np.float32);a3=lambda x:np.array(x,np.float32);am,up,fc=a3(amb),a3(s.V@np.array([0,1.,0])),a3(fogc)
        lib.shade(fp(G),fp(z),w,h,F(s.f),fp(L),len(lights),fp(SC),fp(SM),smap,fp(am),fp(up),fp(fc),F(fog),F(0),F(0),fp(ao),fp(vol),vw,vh,F(expo),fp(out))
        o=cv2.resize(out,(s.W,s.H),interpolation=cv2.INTER_AREA);s.z=z
        if bloom:
            q=cv2.resize(np.maximum(o-150,0),(s.W//4,s.H//4),interpolation=cv2.INTER_AREA);o=o+cv2.resize(cv2.GaussianBlur(q,(0,0),s.W/190)+.6*cv2.GaussianBlur(q,(0,0),s.W/60),(s.W,s.H))*bloom
        y,x=np.mgrid[0:s.H,0:s.W].astype(np.float32);r=np.hypot((x-s.W/2)/s.W,(y-s.H/2)/s.H);o=o*(1-vig*np.clip(r*1.7-.3,0,1))[...,None]
        if sat!=1:g=o.mean(-1,keepdims=True);o=g+(o-g)*sat
        if grain:o=o+np.random.default_rng(seed).normal(size=(s.H,s.W,1)).astype(np.float32)*grain
        return Image.fromarray(np.clip(o,0,255).astype(np.uint8))
