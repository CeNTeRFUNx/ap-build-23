"""Last pass over the block art: strong colour is folded back softly in OKLab, shadows lean cool, lights warm; brightness and contrast stay."""
import numpy as np,os,sys
from PIL import Image
D='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/block/'
A1=np.array([[.4122214708,.5363325363,.0514459929],[.2119034982,.6806995451,.1073969566],[.0883024619,.2817188376,.6299787005]]);A2=np.array([[.2104542553,.7936177850,-.0040720468],[1.9779984951,-2.4285922050,.4505937099],[.0259040371,.7827717662,-.8086757660]]);B1,B2=np.linalg.inv(A1),np.linalg.inv(A2)
lin=lambda c:np.where(c<=.04045,c/12.92,((c+.055)/1.055)**2.4);gam=lambda c:np.where(c<=.0031308,c*12.92,1.055*np.maximum(c,1e-9)**(1/2.4)-.055)
def lab(rgb):return np.cbrt(lin(rgb/255.)@A1.T)@A2.T
def rgb(o):return (gam(((o@B2.T)**3@B1.T).clip(0,1))*255).round()
def knee(C,a,b):return np.where(C<a,C,a+(b-a)*(1-np.exp(-(C-a)/(b-a))))
def tame(a,glow=False,lo=.070,hi=.135):
    m=a[...,3]>0;o=lab(a[...,:3].astype(float));C=np.hypot(o[...,1],o[...,2])+1e-6;h=np.arctan2(o[...,2],o[...,1]);d=np.degrees(h)%360
    acid=np.exp(-((d-128)/26.)**2)+.8*np.exp(-(((d-325+180)%360-180)/24.)**2)+.55*np.exp(-((d-195)/24.)**2) # lime, magenta and aqua hurt first
    k=1-.24*acid;l,u=(lo*1.25,hi*1.22) if glow else(lo,hi);C2=knee(C,l*k,u*k);L=o[...,0];mean=L[m].mean() if m.any() else .5;t=((L-mean)/.25).clip(-1,1);L2=mean+(L-mean)*np.where(np.abs(L-mean)>.2,.95,1.03);L2=np.where(L2>.90,.90+(L2-.90)*.5,L2)
    x,y=np.cos(h)*C2,np.sin(h)*C2;x=x+.003*t;y=y+.009*t;r=a.copy();r[...,:3]=np.where(m[...,None],rgb(np.stack([L2,x,y],-1)),a[...,:3]);return r
GL=('lamp','hot_cinder','portal','crystal','ember_bloom','fire_lily','_glow')
def go():
    for f in sorted(os.listdir(D)):
        if not f.endswith('.png') or 'portal' in f:continue
        im=Image.open(D+f)
        if im.info.get('toned'):continue
        a=np.asarray(im.convert('RGBA'));from PIL.PngImagePlugin import PngInfo;p=PngInfo();p.add_text('toned','1');Image.fromarray(tame(a,any(g in f for g in GL)).astype(np.uint8)).save(D+f,pnginfo=p)
def calm(c,k=1.,glow=False):
    """c: HxWx3, 0..255. Colour keeps its name but not its scream; greys stay grey; values untouched apart from the very ends."""
    a=np.dstack([c,np.full(c.shape[:2],255.)]);t=tame(a,glow)[...,:3].astype(float);return c+(t-c)*k
