"""One sheet of 16 white shapes, 128 px each, that Fx.java tints and turns."""
import numpy as np
from PIL import Image
N=256;O='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/fx/sheet.png'
y,x=np.mgrid[0:N,0:N];x=(x+.5)/N*2-1;y=(y+.5)/N*2-1;r=np.hypot(x,y);a=np.arctan2(y,x)
sm=lambda e0,e1,v:(lambda t:t*t*(3-2*t))(np.clip((v-e0)/(e1-e0),0,1))
rng=np.random.default_rng(7)
def noise(n,s=0): # tiling in x
    g=np.random.default_rng(s).random((n,n));u=(x+1)/2*n;v=(y+1)/2*n;i=np.floor(u).astype(int);j=np.floor(v).astype(int);f=u-i;h=v-j;f=f*f*(3-2*f);h=h*h*(3-2*h);G=lambda p,q:g[q%n,p%n];return (G(i,j)*(1-f)+G(i+1,j)*f)*(1-h)+(G(i,j+1)*(1-f)+G(i+1,j+1)*f)*h
fbm=lambda s:.5*noise(4,s)+.28*noise(8,s+1)+.15*noise(16,s+2)+.07*noise(32,s+3)
seg=lambda ax,ay,bx,by:(lambda t:np.hypot(x-ax-(bx-ax)*t,y-ay-(by-ay)*t))(np.clip(((x-ax)*(bx-ax)+(y-ay)*(by-ay))/((bx-ax)**2+(by-ay)**2+1e-9),0,1))
g=lambda d,w:np.exp(-(d/w)**2)
C=[]
C.append(np.clip(1-r,0,1)**2.2) # 0 glow
# 1 arc: a cut sweeping counter clockwise, bright edge outside, torn tail inside
t=(a+np.pi)/(2*np.pi);edge=.90;w=.55*np.sin(np.pi*np.clip((t-.08)/.62,0,1))**.8*(np.clip((t-.08)/.62,0,1)**.7);inn=np.clip((r-(edge-w))/(w+1e-6),0,1);st=.55+.45*noise(24,3)*np.ones_like(r)
C.append(((t>.08)&(t<.70))*(r<edge+.02)*(inn**1.15*(.35+.65*fbm(5))+g(r-edge+.02,.035)*sm(.08,.3,t)*sm(.70,.62,t)))
C.append(g(r-.86,.05)+.55*np.clip((r-.35)/.5,0,1)**3*(r<.87)*(.5+.7*fbm(9))+.25*g(r-.70,.02)) # 2 shock ring
# 3 rune circle
R=g(r-.95,.012)+g(r-.90,.008)+g(r-.62,.010)+.6*g(r-.30,.012)
for k in range(8):b=k*np.pi/4;R+=g(seg(.62*np.cos(b),.62*np.sin(b),.62*np.cos(b+3*np.pi/4),.62*np.sin(b+3*np.pi/4)),.010)*.9
for k in range(24):
    b=k*2*np.pi/24;cx,cy=.76*np.cos(b),.76*np.sin(b);q=rng.random((4,4))-.5
    for u in q:dx,dy=u[:2]*.13;ex,ey=u[2:]*.13;R+=g(seg(cx+dx,cy+dy,cx+ex,cy+ey),.009)*.8
for k in range(8): # a spider in the middle
    b=(k+.5)*np.pi/4;R+=g(seg(.06*np.cos(b),.06*np.sin(b),.17*np.cos(b+.25),.17*np.sin(b+.25)),.011)+g(seg(.17*np.cos(b+.25),.17*np.sin(b+.25),.25*np.cos(b),.25*np.sin(b)),.009)
R+=(np.hypot(x/.055,y/.08)<1)*1.;C.append(R)
C.append(np.repeat((g(y[:,:1],.16)+.55*np.clip(1-abs(y[:,:1]),0,1)**2),N,1)*(.72+.42*noise(8,11))) # 4 beam, tiles along x
C.append(np.clip(g(y,.03)*np.clip(1-abs(x),0,1)**1.5+g(x,.03)*np.clip(1-abs(y),0,1)**1.5+.6*g((x+y)*.707,.03)*np.clip(1-r*1.5,0,1)+.6*g((x-y)*.707,.03)*np.clip(1-r*1.5,0,1)+1.3*g(r,.13),0,1)) # 5 star
q=0*r # 6 three claws
for k in(-1,0,1):
    c=k*.34;u=np.clip((x+.9)/1.8,0,1);yy=c+.22*np.sin(u*np.pi)-.11;q+=(abs(x)<.9)*np.exp(-((y-yy)/(.075*np.sin(np.pi*u)**.8+1e-3))**2)*(.5+.5*u)
C.append(q)
W=0*r # 7 orb web
for k in range(12):b=k*np.pi/6+.1*np.sin(k*3);W+=g(np.abs(np.sin(a-b))*r+(np.cos(a-b)<0)*9,.010)*(r<.97)
for k in range(1,8):W+=g(r-(k*.13-.05*(1-np.cos((a%(np.pi/6)-np.pi/12)*6))*.9),.009)*.85
C.append(W)
# 8 hexagons
hx=lambda X,Y:np.maximum(abs(X),abs(X)*.5+abs(Y)*.866);S=5.;X,Y=x*S,y*S;sx,sy=1.,1.7320508;A1=((X+50*sx)%sx-sx/2,(Y+50*sy)%sy-sy/2);A2=((X+50*sx-sx/2)%sx-sx/2,(Y+50*sy-sy/2)%sy-sy/2);d=np.where(A1[0]**2+A1[1]**2<A2[0]**2+A2[1]**2,hx(*A1),hx(*A2));C.append(np.clip(sm(.38,.5,d)*1.+.12,0,1)*(.6+.4*fbm(21)))
z=a*3+np.log(r+.02)*7;C.append(np.clip((.5+.5*np.sin(z))**2*(1-r)**.6*sm(.10,.32,r)*(.5+.8*fbm(23))+g(r-.24,.03)*.9,0,1)*(r<1)) # 9 vortex
C.append(np.clip(fbm(31)*1.9-.55-r*.9+.35,0,1)*(r<1)*sm(1,.7,r)) # 10 puff
f=np.clip(fbm(41)*1.6-.35,0,1);yy=(y+1)/2;C.append(np.clip(sm(.0,.5,yy)*np.clip(1-abs(x)/(.25+.6*yy*(1.25-yy)),0,1)**.8*(.35+1.1*f),0,1)*sm(1,.86,yy)) # 11 flame
C.append(np.where(abs(x)*1.6+abs(y)<.92,np.clip(.55+.45*np.sign(x)*.6+.4*(y<0),0,1),0.)+.0) # 12 shard
K=0*r # 13 crack
for k in range(9):
    b=k*.698+rng.normal()*.15;px=py=0.
    for s in range(7):
        b+=rng.normal()*.42;l=.09+.05*rng.random();nx,ny=px+l*np.cos(b),py+l*np.sin(b);K+=g(seg(px,py,nx,ny),.020*(1-s/8))
        if rng.random()<.45:c=b+rng.choice((-1,1))*.8;K+=g(seg(nx,ny,nx+.13*np.cos(c),ny+.13*np.sin(c)),.009)
        px,py=nx,ny
C.append(K+.5*g(r,.12))
C.append(np.clip(1-abs(y),0,1)**1.6*np.clip((x+1)/2,0,1)**1.6*(.55+.7*fbm(51))) # 14 tail, head at x=1
C.append((r<.62)*1.+g(r-.62,.03)) # 15 disc
S_=np.zeros((4*N,4*N,4),np.uint8);S_[...,:3]=255
for i,c in enumerate(C):c=np.clip(c,0,1).copy();c[0]=c[-1]=0;c[:,0]=c[:,-1]=(c[:,1] if i==4 else 0);S_[i//4*N:i//4*N+N,i%4*N:i%4*N+N,3]=(c*255).astype(np.uint8)
import os;os.makedirs(os.path.dirname(O),exist_ok=True);Q=np.asarray(Image.fromarray(S_).resize((256,256),Image.BOX)).copy();Q[...,3]=(np.round(Q[...,3]/255*9)/9*255).astype(np.uint8);Q[...,:3]=255;Image.fromarray(Q).save(O);B=Image.new('RGBA',S_.shape[:2],(30,24,36,255));B.alpha_composite(Image.fromarray(S_));B.convert('RGB').save('/tmp/m.jpg')
