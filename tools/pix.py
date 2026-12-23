"""Pixel art: shapes -> height -> light from the upper left -> six tone hue shifted ramps. One texel is one pixel, nothing is blurred."""
import numpy as np,cv2,json,os
from PIL import Image
from scipy.ndimage import distance_transform_edt as edt
H=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
R=dict(chitin=H('1c0c16 3a1622 662830 95433a c46c4c ecab78'),royal=H('220a26 4c1240 86204e bd3f5a e4766a fbbd92'),gold=H('38191a 74401f b27026 dfa53c f6d466 fff6b4'),bone=H('3a2a2c 6e5548 a48a68 d0bc8e eee2ba fffce8'),
 silk=H('474860 777b94 a6adbe ced6de edf2f2 ffffff'),green=H('10281e 1d5230 378c30 72c23a b8ea58 f2ffa8'),purple=H('190b38 391a72 6a30b2 a257e0 d890f8 fbd8ff'),teal=H('0a2438 124a60 1f7f8a 3dbab0 84ead0 dcfff0'),blood=H('26060e 560c18 94161e cc2f28 f0644a ffb090'),
 lava=H('300a12 74160f c43c10 f57c1a ffc040 fff6a6'),wood=H('1e1016 3c2220 623a2a 8a5a3a b07e52 d6ac7a'),iron=H('16141e 2c2c3a 4c4e5e 767c8c a8b0ba dce2e4'),moss=H('161c16 2c3a22 4a6030 74883e a8b45c dce49c'),stone=H('16161c 2a2c34 464a52 6a7078 949a9c c4c8c2'),amber=H('2c1010 642c12 a65c16 de9a24 f8d050 fff4a8'),void=H('08040f 160c28 2c1a4c 4c2f7c 7a50b0 b48ae0'))
K=8
class Art:
    def __init__(s,w,h=None,xf=None):s.w,s.h=w,h or w;s.L=[];s.xf=xf or(lambda p:np.asarray(p,float))
    def _add(s,m,ramp,thick,gain,flat):s.L.append((m>0,ramp,thick,gain,flat));return s
    def blank(s):return np.zeros((s.h*K,s.w*K),np.uint8)
    def poly(s,pts,ramp,thick=1,gain=0,flat=0):m=s.blank();cv2.fillPoly(m,[np.int32(np.round(s.xf(pts)*K))],1);return s._add(m,ramp,thick,gain,flat)
    def line(s,pts,wd,ramp,thick=1,gain=0,flat=0,curve=True):
        P=s.xf(pts);wd=np.atleast_1d(wd).astype(float);m=s.blank()
        if curve and len(P)>2:
            from scipy.interpolate import PchipInterpolator as PI;u=np.r_[0,np.cumsum(np.linalg.norm(np.diff(P,axis=0),axis=1))];P=PI(u,P)(np.linspace(0,u[-1],max(60,int(u[-1]*3))))
        else:P=np.concatenate([np.linspace(a,b,max(8,int(np.linalg.norm(b-a)*3))) for a,b in zip(P[:-1],P[1:])])
        for p,q in zip(P,np.interp(np.linspace(0,1,len(P)),np.linspace(0,1,len(wd)),wd)):cv2.circle(m,tuple(np.int32(np.round(p*K))),max(1,int(round(q*K/2))),1,-1)
        return s._add(m,ramp,thick,gain,flat)
    def ball(s,c,r,ramp,thick=1,gain=0,ry=None,flat=0):m=s.blank();p=s.xf([c])[0];cv2.ellipse(m,tuple(np.int32(np.round(p*K))),(int(r*K),int((ry or r)*K)),0,0,360,1,-1);return s._add(m,ramp,thick,gain,flat)
    def dot(s,x,y,c):s.L.append(('dot',x,y,c));return s
    def render(s,outline=True):
        h,w=s.h,s.w;rgb=np.zeros((h,w,3));al=np.zeros((h,w),bool);dep=np.zeros((h,w));idm=np.zeros((h,w),int);idx=np.zeros((h,w),int);rmp=np.zeros((h,w),int);names=[];dots=[]
        for k,L in enumerate(s.L):
            if isinstance(L[0],str):dots.append(L);continue
            m,ramp,thick,gain,flat=L;cov=m.reshape(h,K,w,K).mean((1,3))>.46
            if not cov.any():continue
            ys,xs=np.where(cov);b0,b1,c0,c1=max(ys.min()-2,0),min(ys.max()+3,h),max(xs.min()-2,0),min(xs.max()+3,w);M_,m=m,m[b0*K:b1*K,c0*K:c1*K];hB,wB=b1-b0,c1-c0;d=edt(np.pad(m,2))[2:-2,2:-2]/K;R_=max(d.max(),.6);hh=np.sqrt(np.clip(1-(1-np.clip(d/R_,0,1))**2,0,1))*min(R_,2.6)*(1-flat);gy,gx=np.gradient(cv2.GaussianBlur(hh.astype(np.float32),(0,0),K*.35),1/K);n=np.stack([-gx,-gy,np.ones_like(gx)*.9],-1);n/=np.linalg.norm(n,axis=-1,keepdims=True);l=n@(np.array([-.55,-.70,.46]));l_=np.where(m,l,0).reshape(hB,K,wB,K).sum((1,3))/np.maximum(m.reshape(hB,K,wB,K).sum((1,3)),1);l=np.zeros((h,w));l[b0:b1,c0:c1]=l_
            q=np.clip(np.floor(2.35+l*2.7+gain),1,5).astype(int);names.append(ramp);idx[cov]=q[cov];rmp[cov]=len(names)-1;idm[cov]=k+1;al|=cov;dep[cov]=thick
        A=np.pad(al,1);I=np.pad(idm,1);up,dn,lf,rt=~A[:-2,1:-1],~A[2:,1:-1],~A[1:-1,:-2],~A[1:-1,2:]
        if outline:
            e=dn|rt;idx=np.where(al&e,0,idx);e2=(up|lf)&~e;idx=np.where(al&e2,np.clip(idx-2,1,2),idx)
            low=((I[2:,1:-1]!=idm)&(I[2:,1:-1]>0)&(I[2:,1:-1]<idm))|((I[1:-1,2:]!=idm)&(I[1:-1,2:]>0)&(I[1:-1,2:]<idm));idx=np.where(al&low&~e,np.clip(idx-2,0,5),idx)
        for i,r in enumerate(names):m=al&(rmp==i);rgb[m]=R[r][idx[m]]
        for _,x,y,c in dots:
            if 0<=x<w and 0<=y<h:rgb[y,x]=c if not isinstance(c,tuple) else R[c[0]][c[1]];al[y,x]=True;dep[y,x]=max(dep[y,x],1)
        return rgb.astype(np.uint8),al,dep
def img(rgb,al):return Image.fromarray(np.dstack([rgb,al.astype(np.uint8)*255]))
# ---- weapons live on an axis: t = along the shaft from the grip, s = sideways (positive = upper left side of the icon)
C_=np.sqrt(.5)
def axis(gx,gy,k=1.):
    def f(P):P=np.asarray(P,float);t,s=P[:,0]*k,P[:,1]*k;return np.stack([gx+t*C_-s*C_,gy-t*C_-s*C_],1)
    return f
def scythe(a,w=1.):
    a.line([(-14,0),(-2,.6),(12,-.4),(30,0)],[2.4*w,2.2*w],'iron',2);[a.line([(t,-.9),(t+1.2,.9)],1.2*w,'bone',3) for t in(-9,-5,-1)]
    a.line([(26,-3),(31,6),(29,16),(21,25),(10,29)],[7*w,7*w,6*w,4*w,.6],'iron',1);a.line([(24,-1),(27,6),(25,14),(18,22),(9,27)],[1.8*w,2.2*w,2.*w,1.6*w,.5],'blood',1,1);a.ball((28,-1),3.2*w,'bone',4);a.line([(29,-3),(34,-6),(38,-5)],[2.6*w,.7],'bone',2);a.ball((28,-1),1.2*w,'blood',5,1)
def lance(a,w=1.):
    a.line([(-15,0),(20,0)],[2.4*w,2.6*w],'bone',2);[a.ball((t,0),2.*w,'bone',3,-.4) for t in(-14,-5,8,20)];[a.line([(t,-1),(t+1.4,1)],1.3*w,'blood',3) for t in(0,2.6)]
    a.poly([(19,-3),(26,-4.5),(43,0),(26,4.5),(19,3)],'bone',2,.4);a.line([(20,0),(41,0)],[2.*w,.6],'bone',3,1.2);[a.line([(21,s*2),(17,s*6),(20,s*9)],[2.4*w,.6],'bone',1) for s in(-1,1)]
def blade(a,w=1.):
    a.line([(-9,0),(2,0)],2.6*w,'wood',2);a.ball((-10.5,0),2.2*w,'gold',4);a.ball((-10.5,0),1.*w,'purple',5,1);a.poly([(5,-3.4),(16,-4.4),(27,-3),(38,2.4),(27,3.6),(17,2.4),(5,3.4)],'royal',1);a.line([(5,.6),(18,-.4),(36,1.8)],[2.2*w,1.8*w,.6],'gold',2,.6)
    a.line([(3,-8),(4.6,-4),(3.4,0),(4.6,4),(3,8)],[1.4*w,3*w,3.6*w,3*w,1.4*w],'gold',3);a.ball((4,0),1.9*w,'purple',4,1)
def bane(a,w=1.):
    a.line([(-15,0),(18,0)],2.5*w,'void',2);[a.line([(t,-1),(t+1.4,1)],1.3*w,'gold',3) for t in(-12,-4,-1,2)];a.poly([(17,-4),(24,-7.5),(33,-5),(43,1),(33,3.4),(26,5.5),(17,4)],'purple',1);a.poly([(18,-1.6),(27,-3),(39,.4),(27,1.6),(18,1.6)],'purple',2,1.6)
    a.line([(19,3),(16,9),(20,14)],[3.4*w,.7],'gold',2);a.line([(19,-3),(14,-9),(15,-14)],[3.4*w,.7],'gold',2);a.ball((17.5,0),3.*w,'gold',4);a.ball((17.5,0),1.5*w,'purple',5,2);[a.poly([(t,s*7),(t+3,s*9.6),(t+7,s*9)],'purple',1,1) for t,s in((25,1),(27,-1))]
def dagger(a,w=1.):
    a.line([(-7,0),(2,0)],2.8*w,'wood',2);a.ball((-8,0),1.9*w,'bone',3);a.line([(5,0),(12,-1.4),(18,.4),(23,4.4)],[5*w,4.6*w,3.2*w,.6],'bone',2,.3);a.line([(7,1.3),(13,.4),(19,2.6)],[1.4*w,1.2*w,.6],'green',3,.6);a.line([(3,-5),(4,0),(3,5)],[1.4*w,3*w,1.4*w],'chitin',3)
def sword(a,w=1.):
    a.line([(-9,0),(2,0)],2.6*w,'wood',2);a.ball((-10,0),1.8*w,'bone',3);a.poly([(5,-3),(28,-3.2),(35,0),(28,3.2),(5,3)],'chitin',1);a.line([(5,0),(32,0)],[1.8*w,.8],'chitin',2,1.3);[a.poly([(t,s*2.6),(t+3,s*5.2),(t+5,s*2.6)],'chitin',1) for t in(9,16,23) for s in(-1,1)];a.line([(3,-6.4),(4,0),(3,6.4)],[1.4*w,3.2*w,1.4*w],'bone',3)
def pick(a,w=1.):
    a.line([(-9,0),(27,0)],2.4*w,'wood',2);a.line([(18,-17),(26,-9),(28,0),(26,9),(18,17)],[.8,3.6*w,4.6*w,3.6*w,.8],'chitin',3);a.ball((27,0),2.4*w,'bone',4)
def axe(a,w=1.):
    a.line([(-9,0),(28,0)],2.4*w,'wood',2);a.poly([(17,1),(27,1),(31,5),(32,13),(26,15.5),(19,14),(14,9)],'chitin',2);a.line([(31.4,5),(32,13),(26,15.5),(18.6,14)],1.6*w,'bone',1);a.line([(23,-1),(25,-6),(29,-8)],[3*w,.7],'chitin',2);a.ball((23.5,0),2.1*w,'bone',4)
def shovel(a,w=1.):
    a.line([(-9,0),(20,0)],2.4*w,'wood',2);a.poly([(18,-5),(22,-7),(29,-6),(34,0),(29,6),(22,7),(18,5)],'chitin',1);a.line([(18,0),(31,0)],[2.4*w,.8],'chitin',2,1.2)
def caster(a,w=1.,venom=False):
    m='royal' if venom else 'chitin';a.line([(-2,-1),(-3,-7),(-6,-11)],[3.4*w,3*w],'wood',2);a.line([(-8,0),(6,0),(22,0)],[4.4*w,6.4*w,4.2*w],m,4);a.line([(-6,2),(20,2)],1.4*w,m,5,1.4);a.ball((5,4.4),4.*w,'green' if venom else 'silk',3,.4)
    for s in(-1,1):a.line([(21,s*1.6),(26,s*6),(32,s*3)],[2.6*w,2.*w,.6],'gold' if venom else 'bone',2)
    a.ball((25,0),2.3*w,'green' if venom else 'silk',3,1)
def grapple(a,w=1.):
    a.line([(-9,0),(8,0)],3*w,'wood',2);[a.line([(t,-1.2),(t+1.4,1.2)],1.3*w,'silk',3) for t in(-6,-2.6,.8)];a.ball((10,0),3.*w,'chitin',4)
    for s in(-1,0,1):a.line([(11,s*1.5),(18,s*7),(25,s*6.4),(24,s*2.6)] if s else [(11,0),(26,0)],[2.6*w,2.2*w,1.6*w,.6],'bone',2)
WEAP=dict(chitin_sword=(sword,16),fang_dagger=(dagger,14.5),chitin_pickaxe=(pick,16),chitin_axe=(axe,16),chitin_shovel=(shovel,16),reaper_scythe=(scythe,22),bone_lance=(lance,21),royal_blade=(blade,18),colossus_bane=(bane,21),web_caster=(lambda a,w=1.:caster(a,w),15),venom_caster=(lambda a,w=1.:caster(a,w,True),15),silk_grapple=(grapple,14))
def hand(n):
    fn,_=WEAP[n];a=Art(48,48,axis(19.5,28.5,.80 if n in('bone_lance','reaper_scythe','colossus_bane') else .86));fn(a,.95);return a.render()
def icon(n): # the same weapon fitted into 32x32
    fn,_=WEAP[n];big=Art(96,96,axis(30,66,1.));fn(big,1.);_,al,_=big.render();y,x=np.where(al);x0,x1,y0,y1=x.min(),x.max()+1,y.min(),y.max()+1;k=30.6/max(x1-x0,y1-y0);k=min(k,1.05)
    a=Art(32,32,axis(16+(30-(x0+x1)/2)*k,16+(66-(y0+y1)/2)*k,k));fn(a,max(k*1.18,.62));return a.render()[:2]
def flat(n):
    a=Art(16)
    if n=='chitin':a.poly([(2,10),(4,4),(9,2),(14,5),(13,11),(8,14)],'chitin');a.line([(3,9.5),(8,7),(13,6)],1.2,'chitin',gain=1.6);a.line([(8,7),(8.5,13)],1.,'chitin',gain=-1.6)
    if n=='strong_silk':a.ball((7.5,8),5.6,'silk');[a.line([(3+i,5+i*2.2),(8,3.4+i*2.5),(12-i*.4,4+i*2.4)],.9,'silk',gain=g) for i,g in((0,1.6),(1,-1.6),(2,1.4),(3,-1.4))];a.line([(11,12),(14,14)],1.3,'silk')
    if n=='fang':a.line([(4,3),(9,4),(11.5,8),(11,14)],[5.6,4.6,3.2,.8],'bone');a.line([(2.6,3.4),(5.4,2.6)],[4.6,4.4],'chitin')
    if n=='venom_gland':a.line([(8,7),(9,3.5),(13,2.4)],[3,2],'chitin');a.ball((7.5,10),4.9,'green');a.dot(5,8,('green',5));a.dot(6,7,('green',5));a.dot(10,12,('green',2))
    if n=='web_ball':a.ball((8,8),5.6,'silk');[a.line(q,.8,'silk',gain=-1.8) for q in([(4,6),(8,8),(13,7)],[(6,3),(8,8),(7,13)],[(11,4),(8,8),(12,12)])]
    if n=='ember_glob':a.ball((8,8.5),5.7,'stone',gain=-1);a.line([(4,7),(7,8.6),(8,12)],1.7,'lava',gain=1);a.line([(12,5),(8.6,7),(7,8.6)],1.7,'lava',gain=1);a.line([(9,8.4),(12.6,11)],1.2,'lava');a.dot(7,8,('lava',5))
    if n=='crystal_shard':a.poly([(4,14),(3.4,8),(7.5,1),(10,6),(9.4,14)],'purple',flat=.4);a.poly([(9,14),(9.6,9.4),(12.8,6),(13.4,14)],'purple');a.line([(7.4,2),(6.4,12)],.9,'purple',gain=2.4)
    if n=='dusk_wing':a.poly([(1.6,14),(4,6.4),(9,2),(14.6,1.6),(13.4,6),(14,9.6),(9.6,9.6),(8,13)],'void',gain=.6);a.line([(2.4,13),(5,7),(14,2.4)],1.2,'chitin');a.ball((10.4,5.8),1.8,'gold');a.dot(10,5,('blood',2));a.dot(10,6,('blood',1))
    if n=='pearl_bubble':a.ball((8,8),5.7,'teal',gain=.3);a.dot(5,5,('teal',5));a.dot(6,5,('teal',5));a.dot(5,6,('teal',5));a.dot(10,11,('teal',4))
    if n=='ichor':a.poly([(8,1),(12.4,8),(12,12),(8,14.6),(4,12),(3.6,8)],'blood');a.dot(6,9,('blood',5));a.dot(6,8,('blood',4))
    if n=='royal_chitin':a.poly([(2,10),(4,4),(9,2),(14,5),(13,11),(8,14)],'royal');a.line([(2.6,9.8),(8,7),(13.6,5.6)],1.1,'gold');a.line([(8,7),(8.4,13.6)],1.1,'gold');a.ball((8,7.2),1.3,'gold',gain=1)
    if n in('colossus_heart','venom_heart'):
        r_='purple' if n[0]=='c' else 'green';a.poly([(8,14.8),(2,8.6),(2,4.6),(4.8,2.2),(8,4.2),(11.2,2.2),(14,4.6),(14,8.6)],r_);a.dot(4,4,(r_,5));a.dot(5,4,(r_,5));a.dot(4,5,(r_,5))
        if n[0]=='c':a.line([(9,4.6),(7,7.4),(9,9.6),(7.6,13)],1.,'purple',gain=2.4);a.line([(10,1),(10.6,3)],1.6,'void');a.line([(6.4,1),(6,3)],1.6,'void')
        else:a.line([(3,4),(13,12)],.9,'silk',gain=1);a.line([(13,4),(4,12)],.9,'silk',gain=1)
    if n=='abyssal_lure':a.line([(2.6,6.4),(4,2.8),(8,2.4),(10.4,6)],[2.2,1.3],'chitin');a.ball((10,9.6),3.7,'teal',gain=.6);a.dot(8,8,('teal',5));a.dot(9,8,('teal',5));[a.line([(8.6+i*1.6,12.6),(8+i*2,15)],.9,'teal',gain=1) for i in range(3)]
    if n in('venison','cooked_venison'):
        r_='blood' if n=='venison' else 'chitin';a.poly([(2.4,9),(4,4.4),(9,2.6),(13.4,5),(13,10),(8,13.4),(4,12.6)],r_);a.line([(4.4,9.6),(7,6),(11,5)],1.1,'bone',gain=.4);a.line([(3.4,12),(1.6,14.4)],1.8,'bone')
    if n=='calming_tea':a.poly([(2,6),(12,6),(11,13),(8.6,14),(5.4,14),(3,13)],'bone');a.line([(12,7.4),(14.4,8.4),(13,11),(11.4,11.4)],1.3,'bone');[a.dot(x,6,('green',3 if x%3 else 4)) for x in range(3,11)];a.dot(5,3,('silk',4));a.dot(6,2,('silk',3));a.dot(9,3,('silk',4));a.dot(8,2,('silk',3))
    if n=='silk_compass':a.ball((8,8),6.4,'gold');a.ball((8,8),4.4,'void',gain=-1);[a.dot(x,y,('silk',2)) for x,y in((8,4),(4,8),(11,8),(8,11),(5,5),(10,5),(5,10),(10,10))];a.line([(8,8),(10.4,5.4)],1.1,'blood',gain=1.4);a.line([(8,8),(5.6,10.4)],1.1,'silk')
    for k,(m,g) in dict(chitin=('chitin','bone'),royal=('royal','gold')).items():
        if n==k+'_helmet':
            for q in(-1,1):a.line([(8+q*4.4,5),(8+q*6.6,4),(8+q*6.8,1)],[2.6,.8],g)
            a.poly([(2.6,13.4),(2.4,7),(4.4,3.4),(8,2.2),(11.6,3.4),(13.6,7),(13.4,13.4),(10.4,13.4),(9.6,10.6),(6.4,10.6),(5.6,13.4)],m);a.line([(8,2.6),(8,6.4)],1.3,g);[a.dot(x,8,('blood',4)) for x in(4,6,9,11)];[a.dot(x,7,(m,1)) for x in(4,6,9,11)]
        if n==k+'_chestplate':a.poly([(1.4,3),(5,2),(8,4),(11,2),(14.6,3),(14.4,7.4),(11.6,7.6),(11.4,14),(4.6,14),(4.4,7.6),(1.6,7.4)],m);a.line([(5,8),(8,9.4),(11,8)],.9,m,gain=-2);a.line([(5,11),(8,12.4),(11,11)],.9,m,gain=-2);a.ball((8,6.6),1.5,g,gain=.6);a.line([(1.8,3.4),(4.6,2.8)],1.2,g);a.line([(11.4,2.8),(14.2,3.4)],1.2,g)
        if n==k+'_leggings':a.poly([(3.4,1.6),(12.6,1.6),(13,14),(9.4,14),(8,7),(6.6,14),(3,14)],m);a.line([(3.6,2.6),(12.4,2.6)],1.5,g);a.line([(4,9),(6.4,9.6)],1.,g);a.line([(9.6,9.6),(12,9)],1.,g)
        if n==k+'_boots':a.poly([(2.4,5),(6.6,5),(6.6,13),(1.4,13),(1.8,10)],m);a.poly([(9.4,5),(13.6,5),(14.2,10),(14.6,13),(9.4,13)],m);a.line([(2.6,5.4),(6.4,5.4)],1.2,g);a.line([(9.6,5.4),(13.4,5.4)],1.2,g);a.line([(1.6,12),(.8,10.4)],1.,g);a.line([(14.4,12),(15.2,10.4)],1.,g)
    return a.render()[:2]
FLAT=['chitin','strong_silk','fang','venom_gland','web_ball','ember_glob','crystal_shard','dusk_wing','pearl_bubble','ichor','royal_chitin','colossus_heart','venom_heart','abyssal_lure','calming_tea','silk_compass','venison','cooked_venison']+[f'{k}_{s}' for k in('chitin','royal') for s in('helmet','chestplate','leggings','boots')]
if __name__=='__main__':
    S=Image.new('RGB',(1560,1290),(139,139,139));x=y=10
    for n in list(WEAP)+FLAT:
        q=img(*(icon(n) if n in WEAP else flat(n))).resize((112,112),Image.NEAREST);S.paste((55,55,55),(x-3,y-3,x+115,y+115));S.paste((150,150,150),(x,y,x+112,y+112));S.paste(q,(x,y),q);x+=122
        if x>1440:x=10;y+=122
    x=10;y=395
    for n in WEAP:
        r,a,_=hand(n);q=img(r,a).resize((288,288),Image.NEAREST).crop((20,0,288,268)).resize((250,250),Image.NEAREST);S.paste(q,(x,y),q);x+=256
        if x>1330:x=10;y+=290
    S.save('/tmp/pix.png')
