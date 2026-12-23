import numpy as np,cv2
from PIL import Image
from functools import lru_cache
from species import *;from tex import make,noise,lerp,ridge;from eng import View,unit
B=lru_cache(None)(build);X=lru_cache(None)(make)
def px(base,var,seed,ax=(1,1),n=16):
    r=np.random.default_rng(seed);v=r.normal(size=(n,n))*.55+cv2.GaussianBlur(r.normal(size=(n,n)),(0,0),sigmaX=max(.3,ax[1]),sigmaY=max(.3,ax[0]),borderType=cv2.BORDER_WRAP if 0 else cv2.BORDER_REFLECT)*2.
    return np.clip(np.array(base)+v[...,None]*var,0,255)
def tx(t,k=16):t=np.dstack([t,np.full(t.shape[:2],255)]).astype(np.uint8);return t.repeat(k,0).repeat(k,1).copy()
def webbed(t,seed,dens=.5):
    r=np.random.default_rng(seed);o=tx(t).copy();m=np.zeros((256,256),np.uint8)
    for i in range(int(22*dens)):a=r.integers(0,256,2);b=r.integers(0,256,2);cv2.line(m,tuple(map(int,a)),tuple(map(int,b)),int(r.uniform(90,220)),1,cv2.LINE_AA)
    m=m.reshape(16,16,16,16).max((1,3)).repeat(16,0).repeat(16,1)[...,None]/255*.75 if 0 else m[...,None]/255*.8;o[...,:3]=(o[...,:3]*(1-m)+np.array([190,190,184])*m).astype(np.uint8);return o
def planks(base,seed):
    t=px(base,5,seed,(.3,2));t[[3,7,11,15]]*=.55;return t
def bricks(base,seed):
    t=px(base,6,seed);t[[3,7,11,15]]*=.6
    for r_ in range(4):t[r_*4:r_*4+3,(r_%2)*4+3]*=.6;t[r_*4:r_*4+3,((r_%2)*4+11)%16]*=.6
    return t
def fib(base,seed):
    n=256;v=noise(n,n,1.,seed,(.6,7))*.5+noise(n,n,1.,seed+1,(.6,16))*.6;t=np.array(base,float)*(1+.15*v[...,None]);y,x=np.mgrid[0:n,0:n]/n;h=np.zeros((n,n),np.float32)
    for k in range(40):r=np.random.default_rng(k+seed);d=np.abs(y-r.uniform(-.2,1.2)-r.uniform(-.3,.3)*np.sin(2*np.pi*x+r.uniform(0,6)));q=np.exp(-(d/.007)**2);t=lerp(t,np.array(base)*1.3,q);t=lerp(t,np.array(base)*.4,np.exp(-((d-.016)/.008)**2)*.6);h+=q
    nt=np.dstack([-cv2.Sobel(h.astype(np.float32),cv2.CV_32F,1,0)*30+127,-cv2.Sobel(h.astype(np.float32),cv2.CV_32F,0,1)*30+127,h*0+255,h*0+70]);return np.dstack([np.clip(t,0,255),np.full((n,n),255)]).astype(np.uint8).copy(),np.clip(nt,0,255).astype(np.uint8).copy()
def eggt():
    n=256;t=lerp((150,132,112),(104,74,58),.4+.3*noise(n,n,16,3));y,x=np.mgrid[0:n,0:n]/n;em=np.clip(sum(g*1. for g in[np.exp(-((y-.5)/.17)**2-((x-c)/.10)**2) for c in(.2,.7)])*1.1,0,1);t=lerp(t,(48,20,18),em);v=ridge(n,n,16,6,.08);t=lerp(t,(140,30,26),v*.75);N=np.dstack([np.full((n,n),127.),np.full((n,n),127.),np.full((n,n),255.),np.full((n,n),235.)]);h=noise(n,n,3,4)*.6+v*1.5;N[...,0]-=cv2.Sobel(h.astype(np.float32),cv2.CV_32F,1,0)*9;N[...,1]-=cv2.Sobel(h.astype(np.float32),cv2.CV_32F,0,1)*9
    return np.dstack([t,np.full((n,n),255)]).clip(0,255).astype(np.uint8).copy(),N.clip(0,255).astype(np.uint8).copy()
T=dict(soil=tx(px((64,52,44),9,1)),soilw=webbed(px((66,56,48),8,1),3,1.),grass=tx(px((58,62,42),10,11)),stone=tx(px((92,92,94),9,2,(.5,1.4))),deep=tx(px((58,56,62),9,3,(.4,1.6))),deepw=webbed(px((62,60,64),8,3,(.4,1.6)),5,1.2),silk=webbed(px((92,88,82),8,5),8,3.),
 log=tx(px((64,54,46),13,4,(3,.3))),logw=webbed(px((66,57,50),12,4,(3,.3)),9,1.2),plank=tx(planks((112,84,52),6)),dplank=tx(planks((64,44,30),7)),cob=tx(px((86,86,84),15,8)),brick=tx(bricks((84,80,82),9)),wool=tx(px((120,26,24),5,10)),white=tx(px((196,190,180),5,12)),path=tx(px((104,86,58),8,14)),roof=tx(planks((70,40,28),15)),flesh=tx(px((86,30,30),11,16)),bone=tx(px((196,186,160),8,17)),
 skin=tx(px((176,130,102),4,7)),coat=tx(px((74,86,80),7,8)),pack=tx(px((128,88,50),10,18)),pants=tx(px((66,62,78),6,9)),hair=tx(px((84,56,38),8,10)),steel=tx(px((160,166,172),8,31)),stick=tx(px((92,66,40),8,31)),fire=tx(px((255,206,110),10,30)),glass=tx(px((120,140,170),4,33)),lamp=tx(px((255,190,100),14,34)),black=tx(px((10,9,11),2,35)))
COC=fib((158,152,138),3);EGG=eggt();SILK=T['silk']
FN=np.array([(1,0,0),(-1,0,0),(0,1,0),(0,-1,0),(0,0,1),(0,0,-1)],float)
class Sc(View):
    def cubes(s,pos,tex,size=1.,rot=None,gloss=.18,emis=0,seed=1,cull=None,sh=True):
        pos=np.atleast_2d(np.array(pos,float));sz=np.ones(3)*np.array(size);F=[]
        for k in FN:
            u=np.array([0,0,1.]) if k[0] else np.array([1.,0,0]);w=np.cross(k,u);w=w if w[1]>=0 else -w;F.append(np.array([k-u-w,k+u-w,k+u+w,k-u+w])*.5*sz)
        VV=[];NN=[];cc=np.random.default_rng(seed).uniform(.86,1.06,len(pos));CC=[]
        occ=cull if cull is not None else None
        for f,(v,k) in enumerate(zip(F,FN)):
            p=pos;c=cc
            if occ is not None:
                m=np.array([tuple(np.round(q+k,2)) not in occ for q in pos],bool);m&=((pos+k*.5-s.eye)@k<0)|True;p=pos[m];c=cc[m]
            if not len(p):continue
            if rot is not None:v=v@rot.T;k=rot@k
            VV.append((v[None]+p[:,None]).reshape(-1,3));NN.append(np.tile(k,(len(p)*4,1)));CC.append(np.repeat(c,4))
        if not VV:return
        V=np.concatenate(VV);n=len(V)//4;s.raw(V,np.concatenate(NN),np.tile([[.002,.998],[.998,.998],[.998,.002],[.002,.002]],(n,1)),np.concatenate(CC),np.arange(n*4).reshape(-1,4),T[tex],None,gloss,emis,0,1,sh)
    def blocks(s,d): # dict pos->tex, culled
        occ=set(tuple(np.round(k,2)) for k in d);by={}
        for k,t in d.items():by.setdefault(t,[]).append(k)
        for t,p in by.items():s.cubes(p,t,cull=occ)
    def sp(s,name,pos,yaw=0,scale=None,glow=.12,M=None,b=None,trans=.0,lod=0,**k):
        b=b or B(name,lod);s.spider(b,pose(b,**k),X(name),np.array(pos,float),yaw,SCALE[name] if scale is None else scale,M,glow,trans)
    def strands(s,segs,w=.012,sag=.1,n=8,emis=.02):
        t=np.linspace(0,1,n+1);VV=[];QQ=[];k=0
        for a,b,ww in segs:
            a,b=np.array(a,float),np.array(b,float);P=a+(b-a)*t[:,None];P[:,1]-=sag*np.linalg.norm(b-a)*2*t*(1-t);v=unit(np.cross(b-a,s.eye-(a+b)/2))*w*ww;VV.append(np.concatenate([P-v,P+v]));i=np.arange(n);QQ.append(np.stack([i,i+1,i+n+2,i+n+1],-1)+k);k+=2*(n+1)
        if VV:V=np.concatenate(VV);s.raw(V,np.tile(unit(np.array([0,.55,.0])+(s.eye-V.mean(0))*.1),(len(V),1)),np.full((len(V),2),.53),np.ones(len(V)),np.concatenate(QQ),SILK,None,.5,emis,.8,1,False)
    def web(s,c,x,y,r,seed=0,arms=15,rings=11,w=.008,torn=.08):
        g=np.random.default_rng(seed);c=np.array(c,float);x=unit(np.array(x,float));y=unit(np.array(y,float));an=np.linspace(0,2*np.pi,arms,endpoint=False)+g.uniform(-.13,.13,arms);L=r*g.uniform(.8,1.2,arms);P=[c+(x*np.cos(a)+y*np.sin(a))*l for a,l in zip(an,L)];sg=[(c,p,1.3) for p in P]
        for j in range(1,rings+1):
            f=(j/(rings+1))**.9
            for i in range(arms):
                if g.uniform()>torn*(1+j*.15):sg.append((c+(P[i]-c)*f,c+(P[(i+1)%arms]-c)*f,.75))
        s.strands(sg,w,.10,5)
    def blob(s,c,r,mat,seed=0,amp=.10,ns=18,nt=20,trans=0,gloss=1,rot=None):
        p=Part('b');f=ell((0,0,0),r);h=lambda S,t:f(S,t)*(1+fbm(f(S,t),1.4/max(r),3,seed)*amp)[...,None];surf(p,h,ns,nt,'silk');p.done();U=(p.U-p.U.min(0))/(np.ptp(p.U,0)+1e-9);V,N=p.V,p.N
        if rot is not None:V=V@rot.T;N=N@rot.T
        s.raw(V+np.array(c,float),N,U,p.C,p.Q,mat[0],mat[1],gloss,0,trans)
    def eggs(s,c,n,seed,spread=.8,r=(.18,.42)):
        g=np.random.default_rng(seed)
        for i in range(n):q=g.uniform(*r);a=g.uniform(0,6.28);d=spread*np.sqrt(g.uniform());s.blob(np.array(c)+[d*np.cos(a),q*.8,d*np.sin(a)],(q,q*1.18,q),EGG,seed*31+i,.06,14,16,.55)
    def cocoon(s,p,top,h=1.9,seed=0,person=True):
        x,y,z=p;R_=rx(-np.pi/2);s.blob(p,(.34,.24,h*.42),COC,seed,.10,24,18,.15,rot=R_)
        if person:s.blob((x,y+h*.40,z),(.20,.22,.23),COC,seed+7,.08,14,14,.15);s.blob((x,y+h*.20,z),(.42,.17,.27),COC,seed+9,.10,14,16,.15)
        g=np.random.default_rng(seed);s.strands([((x+g.uniform(-.1,.1),y+h*.45,z),(x+g.uniform(-.7,.7),top,z+g.uniform(-.5,.5)),g.uniform(.6,1.6)) for _ in range(6)]+[((x+g.uniform(-.2,.2),y-h*.36,z),(x+g.uniform(-.25,.25),y-h*.36-g.uniform(.3,.9),z+.1),.7) for _ in range(4)],.011,.0)
    def human(s,pos,yaw,arm=1.3,torch=True,h=1.8,walk=0.,sword=False,lie=None,arm2=0.,head=(0,0)):
        Y=ry(yaw) if lie is None else lie;k=h/2.;pos=np.array(pos,float)
        def bx(o,sz,t,m=np.eye(3),**kw):s.cubes([pos+Y@(np.array(o)*k)],t,np.array(sz)*k,Y@m,**kw)
        HR=ry(head[1])@rx(head[0]);hb=np.array([0,1.5,0]);H_=lambda o,sz,t:bx(hb+HR@np.array(o),sz,t,HR)
        H_((0,.25,0),(.5,.5,.5),'skin');H_((0,.44,-.01),(.52,.16,.53),'hair');H_((0,.25,-.17),(.52,.42,.2),'hair')
        for d in(-1,1):H_((d*.11,.24,.253),(.09,.05,.01),'white');H_((d*.10,.24,.257),(.04,.05,.01),'black')
        bx((0,1.125,0),(.5,.75,.25),'coat');bx((0,1.16,-.19),(.36,.46,.16),'pack')
        for d in(-1,1):m=rx(d*walk);bx(np.array([d*.125,.75,0])+m@np.array([0,-.375,0]),(.245,.75,.25),'pants',m)
        m=rx(-arm2);bx(np.array([-.375,1.4,0])+m@np.array([0,-.28,0]),(.25,.75,.25),'coat',m)
        if sword:q=np.array([-.375,1.4,0])+m@np.array([0,-.6,0]);m2=m@rx(1.2);bx(q+m2@np.array([0,.55,0]),(.08,1.0,.03),'steel',m2,gloss=1.4);bx(q+m2@np.array([0,.05,0]),(.28,.07,.07),'stick',m2)
        m=rx(-arm);bx(np.array([.375,1.4,0])+m@np.array([0,-.28,0]),(.25,.75,.25),'coat',m);ho=np.array([.375,1.4,0])+m@np.array([0,-.62,0])
        if torch:bx(ho+[0,.16,.08],(.08,.56,.08),'stick',sh=False);fp_=pos+Y@((ho+[0,.50,.08])*k);s.cubes([fp_],'fire',.13*k,Y,emis=1.6,sh=False);s.blob(fp_+[0,.10,0],(.05,.12,.05),(T['fire'],None),3,.2);it=list(s.items[-1]);it[8]=2.2;it[11]=False;s.items[-1]=tuple(it);s.hand=fp_+[0,.22,0]
def wall(axis): # rotation: stand on wall whose outward normal = axis, head down
    n=np.array(axis,float);f=np.array([0,-1.,0]) if abs(n[1])<.5 else np.array([0,0,1.]);return np.stack([np.cross(n,f),n,f],1)
def torch_l(p,at,pw=2.6,rad=2.4,**k):return dict(dict(pos=p,at=at,col=(1.,.56,.22),pow=pw,rad=rad,sfov=125,vol=.9),**k)
