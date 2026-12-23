import numpy as np,ctypes,cv2,sys,os
from PIL import Image
from scipy.ndimage import label
os.chdir('/home/claude/work/v4')
Lb=ctypes.CDLL('./sdf.so')
PT=np.dtype([('a','f4',3),('b','f4',3),('ra','f4'),('rb','f4'),('k','f4'),('t0','f4'),('t1','f4'),('e','f4'),('type','i4'),('op','i4'),('mat','i4'),('pad','i4')])
MT=np.dtype([('amp','f4'),('freq','f4'),('ring','f4'),('rfreq','f4'),('crack','f4'),('kind','i4'),('p1','i4'),('p2','i4')])
H=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
# eight tones, every step also turns the hue: violet shadows, warm lights
RP=dict(bone=H('1d1420 3b2934 654a4a 967259 c29f72 e2c795 f5e8c0 fffbe6'),oldbone=H('17131c 2f2730 504340 786350 9f8765 c4ad82 e0cfa6 f6ecce'),horn=H('0f0b14 211820 3a2a30 574146 7a5f5c a08477 c7ab92 ead4b4'),black=H('07060d 100d18 1c1727 2c2438 41364e 5f506a 8a7892 bfb0c0'),
 gore=H('1c0410 3d0818 690f1f 9a1c25 cb3a2c ec6a43 ffa06a ffdcae'),crimson=H('160615 300a22 551330 832040 b1354c d95a57 f28f6d ffcb98'),chitin=H('16080f 300f18 541c22 7e302e a84a3a cc7450 e9a676 fcd6a8'),royal=H('150520 300934 58114a 8c1f58 bf3a5e e46a6a f8a488 ffdab6'),purple=H('0d071e 1f1038 3a1c60 5c2d8c 8547b5 b06fd4 d6a0ec f7dcff'),void=H('05040c 0d0a1c 191232 2a1e4e 40306e 5e4a90 8871b4 c0aadc'),
 stone=H('0f1018 1e212b 333843 4d545e 6c757a 8f9896 b5bbb0 dcdfce'),moss=H('0d140f 1a2716 2e4220 47622a 698534 94a945 c2cb66 ecec9c'),gold=H('2a0f14 54231a 87431c b86f22 df9f33 f6cb55 ffec90 fffbdc'),iron=H('0b0d15 181c28 2a3140 414c5c 5f6e7c 8799a0 b5c5c4 e6eeea'),amber=H('2a0a0c 581b0c 933e0c cc6d10 f09e20 ffca46 ffe98a fffbd8'),
 teal=H('04131c 0a2a36 10484f 1a6b6c 2f9488 5cbea2 9fe0bf e0fbe2'),deep=H('040c18 0a1c30 11334a 1b4f66 2b7180 4a989a 83c3b6 cdeed8'),flesh=H('1e0914 3f1424 6c2736 9b4348 c66b5c e29a7c f4c8a4 fff0d8'),wood=H('120b10 261820 422a28 624030 87603f ae8555 d2ae79 f0d9ac'),silk=H('1c1c2a 393b4c 5e6273 868b98 aeb3b8 d0d4d2 ebede6 ffffff'),
 fire=H('4a0c0c 8a1c0c c83c0c f0681a ff9a2a ffc84a fff08a fffff0'),ghost=H('06283a 0c4c60 147c88 26aeae 5cdac8 a2f4dc dcfff0 ffffff'),venom=H('0c2a10 1c4c14 387c1a 62ae24 96d83a c8f466 ecffa8 ffffec'),vio=H('240848 48128a 7a22c4 ae3ce8 dc6cfa f4a4ff ffd8ff ffffff'),blood=H('1a020a 3a0610 660a16 941420 bf2a2c e2533f f98c62 ffd0a0'),pit=H('030207 06040c 0a0713 100b1c 171026 20172f 2b203c 3a2c4e'))
class Mat:pass
def mat(ramp,amp=.25,freq=.35,ring=0,rfreq=1.2,crack=0,gain=1.,bias=0.,spec=.35,kind=0,glow=0):return dict(ramp=ramp,amp=amp,freq=freq,ring=ring,rfreq=rfreq,crack=crack,gain=gain,bias=bias,spec=spec,kind=kind,glow=glow)
class Sculpt:
    def __init__(s):s.P=[];s.M=[];s.I={}
    def mt(s,m):
        k=str(m)
        if k not in s.I:s.I[k]=len(s.M);s.M.append(m)
        return s.I[k]
    def add(s,type,a,b,m,ra=0,rb=0,k=0,op=0,t0=0,t1=0,e=1.):s.P.append((tuple(a),tuple(b),ra,rb,k,t0,t1,e,type,op,s.mt(m) if m is not None else -1,0));return s
    def ell(s,c,r,m,k=0,op=0,rot=0,tilt=0):return s.add(1,c,r,m,rot,tilt,k,op)
    def box(s,c,h,m,rot=0,rd=.6,k=0,op=0):return s.add(4,c,h,m,rot,rd,k,op)
    def tri(s,a,b,c,m,th=.5,k=0):s.P.append((tuple(a),tuple(b),c[0],c[1],k,th,0,c[2],2,0,s.mt(m),0));return s
    def cry(s,a,b,r,m,n=6,k=0):return s.add(3,a,b,m,r,n,k)
    def tube(s,pts,rad,m,k=.6,n=None,flat=1.,op=0,k0=None):
        P=np.array(pts,float);u=np.r_[0,np.cumsum(np.linalg.norm(np.diff(P,axis=0),axis=1))]
        if len(P)>2:
            from scipy.interpolate import PchipInterpolator as PI;n=n or int(np.clip(u[-1]/3,6,22));q=np.linspace(0,u[-1],n);Q=np.stack([np.interp(q,u,P[:,i]) for i in range(3)],1) if 0 else PI(u,P)(q)
        else:Q=P;q=u;n=2
        R=np.interp(np.linspace(0,1,n),np.linspace(0,1,len(rad)),rad)
        for i in range(n-1):s.add(0,Q[i],Q[i+1],m,R[i],R[i+1],(k0 if k0 is not None and i==0 else k),op,q[i],q[i+1],flat)
        return s
    def both(s,f):
        for q in(-1,1):f(lambda x,y,z=0:(q*x,y,z),q)
        return s
    def render(s,W=320,H_=84,cx=160,cy=44,SS=4,halo=True,cov=.44,zt=60,lc=2.2):
        P=np.array(s.P,PT);M=np.array([(m['amp'],m['freq'],m['ring'],m['rfreq'],m['crack'],m['kind'],0,0) for m in s.M],MT);w,h=W*SS,H_*SS;O=np.zeros((h,w,6),np.float32)
        Lb.render(P.ctypes.data_as(ctypes.c_void_p),len(P),M.ctypes.data_as(ctypes.c_void_p),w,h,ctypes.c_float(-cx),ctypes.c_float(cy),ctypes.c_float(1/SS),ctypes.c_float(zt),O.ctypes.data_as(ctypes.c_void_p))
        B=O.reshape(H_,SS,W,SS,6).transpose(0,2,1,3,4).reshape(H_,W,SS*SS,6);cv_=B[...,0].mean(-1);al=cv_>=cov
        mi=np.where(B[...,0]>0,B[...,1],-1).astype(int);cnt=np.stack([(mi==i).sum(-1) for i in range(len(s.M))],-1);glow=np.array([1.6 if m['glow'] else 1. for m in s.M]);m=(cnt*glow).argmax(-1);sel=(mi==m[...,None]);n=np.maximum(sel.sum(-1),1);V=lambda i:(B[...,i]*sel).sum(-1)/n
        L,ao,z,sp=V(2),V(3),V(4),V(5);ga=np.array([q['gain'] for q in s.M])[m];bi=np.array([q['bias'] for q in s.M])[m];se=np.array([q['spec'] for q in s.M])[m];kd=np.array([q['kind'] for q in s.M])[m]
        v=(.07+.80*L*ga)*(.26+.74*ao)+.12*ao+sp*se*.75+bi;v=np.where(kd==1,np.clip(.86-L*.72+(bi-.5)*.42,.16,.999),v)
        # crisp steps: slight local contrast so planes separate
        lo=cv2.GaussianBlur(np.where(al,v,0).astype(np.float32),(0,0),lc)/np.maximum(cv2.GaussianBlur(al.astype(np.float32),(0,0),lc),.05);v=np.where(kd==1,v,v+(v-lo)*.55);ix=np.clip(np.floor(v*7.6),0,7).astype(int)
        # depth edges: whatever lies behind a nearer form gets a dark line
        Z=np.where(al,z,-99);pz=np.pad(Z,1,constant_values=-99);nb=np.max([pz[:-2,1:-1],pz[2:,1:-1],pz[1:-1,:-2],pz[1:-1,2:]],0);ix=np.where(al&(nb-Z>2.6)&(kd==0),np.minimum(ix,np.maximum(ix-3,0)),ix)
        lb,_=label(al,np.ones((3,3)));sz=np.bincount(lb.ravel());al&=sz[lb]>3
        R=np.stack([RP[q['ramp']] for q in s.M]);rgb=R[m,ix];A=np.pad(al,1);dn=~A[2:,1:-1]|~A[1:-1,2:];rgb=np.where((al&dn&(kd==0))[...,None],R[m,np.minimum(ix,1)],rgb)
        ring=(A[:-2,1:-1]|A[2:,1:-1]|A[1:-1,:-2]|A[1:-1,2:])&~al;o=np.zeros((H_,W,4));o[ring]=(9,6,14,255);o[al]=np.c_[rgb[al],np.full(al.sum(),255)]
        g=np.zeros((H_,W,3));e=al&np.array([bool(q['glow']) for q in s.M])[m];gl=np.where(e[...,None],rgb,0).astype(np.float32);hl=cv2.GaussianBlur(gl,(0,0),2.)+.6*cv2.GaussianBlur(gl,(0,0),4.);
        if not halo:hl=hl*.5
        a=(hl.max(-1)/255)*halo;free=o[...,3]==0;ha=np.clip(a*330,0,120);ha=np.floor(ha/24)*24;o[free]=np.where((ha>0)[...,None],np.dstack([hl/np.maximum(hl.max(-1,keepdims=True),1)*255,ha]),0)[free];solid=al&~e&(kd==0);o[solid,:3]=np.clip(o[solid,:3]+hl[solid]*.55,0,255)
        return o.clip(0,255).astype(np.uint8),Z
