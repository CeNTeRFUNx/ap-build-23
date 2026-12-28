import sys
from species import *;from tex import make;from eng import View;from PIL import Image
def studio(n,W=640,H=440,az=40,el=17,lod=0,b=None,zoom=1,**k):
    b=b or build(n,lod);p=b['p'];ext=max(p['reach']);a,e=np.radians(az),np.radians(el);look=np.array([.0,p['h']*.75,.05]);D_=(ext*2.55+.35)/zoom;eye=look+D_*np.array([np.sin(a)*np.cos(e),np.sin(e),np.cos(a)*np.cos(e)])
    v=View(W,H,eye,look,34);v.spider(b,pose(b,**(dict(step=.5,chel=.3)|k)),make(n),glow=.12)
    g=np.array([[-9,0,-9],[9,0,-9],[9,0,9],[-9,0,9.]]);t=np.full((4,4,4),46,np.uint8);t[...,3]=255;v.raw(g,np.tile([0,1.,0],(4,1)),np.full((4,2),.5),np.ones(4),np.array([[0,1,2,3]]),t,gloss=.2)
    s=ext;return v.render([dict(pos=(-2.2*s,3.4*s,2.4*s),at=(0,.2,0),col=(1,.93,.82),pow=5.5,rad=2.2*s,sfov=60),dict(pos=(2.6*s,1.6*s,-2.6*s),at=(0,.2,0),col=(.45,.62,1),pow=5,rad=2*s,sh=False),dict(pos=(2.5*s,.5*s,2.6*s),at=(0,0,0),col=(1,.35,.2),pow=.5,rad=2*s,sh=False)],amb=(.22,.23,.27),fogc=(.012,.013,.017),fog=.10/s,expo=1.15,aor=.12,steps=0,vig=.6)
if __name__=='__main__':
    L=sys.argv[1:] or list(SP);S_=Image.new('RGB',(1280*1,880*((len(L)+1)//2))) if len(L)<5 else Image.new('RGB',(1920,440*4))
    for i,n in enumerate(L):
        if len(L)<5:S_.paste(studio(n,1280 if len(L)==1 else 640,880 if len(L)==1 else 880),(i%2*640,i//2*880))
        else:S_.paste(studio(n),(i%3*640,i//3*440))
    S_.save('t1.png')
