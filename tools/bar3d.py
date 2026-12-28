import sys,cv2;from lib import *;from mesh import *
from scipy.ndimage import label
W_,H_=288,72;U=40. # px per unit
def sprite(n,t=0.,u=U,cy=.10,el=9,SS=6,spread=1.,h=None,extra=None,look=0.,pose_k=None,bright=1.,ncol=22,feet=None,abd=.0,yaw=0.):
    b=B(n);p=b['p'];L=len(p['legs']);k0=dict(chel=.35+.25*np.sin(t),palp=.4+.3*np.sin(t+1),abdp=abd+.05*np.sin(t),sway=.04*np.sin(t),pitch=.12+look);F={}
    for i in range(L):
        for q in(-1,1):
            if i in p.get('arms',()):continue
            r=p['reach'][i];x=q*r*spread*(.52+.50*(i+.35)/(L-.3));F[(i,q)]=np.array([x,0.02,.25-.25*i/L])
            if i%2==(q>0):F[(i,q)]=F[(i,q)]+np.array([0,.05*max(0,np.sin(t+i)),0])
    if feet:F=feet(F,t)
    k0.update(pose_k or {});hh=(p['h']*.62 if h is None else h)+.02*np.sin(t)
    e=np.radians(el);D=60.;lk=np.array([0,(40-36)/u*1.+0*cy,0]);eye=lk+D*np.array([0,np.sin(e),np.cos(e)]);v=Sc(W_*SS,H_*SS,eye,lk,np.degrees(2*np.arctan(H_/2/u/D)));v=Sc(W_*SS,H_*SS,eye,lk,np.degrees(2*np.arctan(H_/2/u/D)));v.ss=1
    M=ry(yaw);ps=pose(b,feet=F,h=hh,**k0);v.spider(b,ps,X(n),(0,0,0),yaw,1.,None,1.6*(1+.35*np.sin(t*1.)),0.)
    if extra:extra(v,t)
    im=v.render([dict(type='dir',pos=(-.55,.95,.75),at=(0,0,0),span=5,col=(1,.95,.86),pow=3.6),dict(type='dir',pos=(.8,.5,-.65),at=(0,0,0),col=(.55,.70,1),pow=2.6,sh=False),dict(type='dir',pos=(-.8,.2,-.7),at=(0,0,0),col=(.9,.5,.9),pow=1.4,sh=False)],amb=(.26,.25,.30),fogc=(0,0,0),fog=0.0001,expo=1.35*bright,aor=.10,steps=0,vig=0,grain=0,bloom=0,smap=1600)
    a=np.asarray(im).astype(np.float32);z=v.z;m=(z>0);m=cv2.resize(m.astype(np.float32),(W_*SS,H_*SS),interpolation=cv2.INTER_AREA) if m.shape!=(H_*SS,W_*SS) else m.astype(np.float32);return a,m,SS
def pixel(a,m,SS,ncol=22,pal=None,cov=.42,con=1.25,sat=1.35,edge=(14,9,18)):
    h,w=H_,W_;R=lambda q:q.reshape(h,SS,w,SS,-1);s=R(m).sum((1,3))[...,0];c=R(a*m[...,None]).sum((1,3))/np.maximum(s,1e-3)[...,None];al=s/SS**2>cov
    # local contrast, then saturation: detail has to survive the reduction
    g=c.mean(-1,keepdims=True);lo=cv2.GaussianBlur(np.where(al[...,None],g,0).astype(np.float32),(0,0),3);wt=cv2.GaussianBlur(al.astype(np.float32),(0,0),3);lo=(lo/np.maximum(wt,.05))[...,None];c=c+(g-lo)*(con-.6);q=c[al].mean(-1);p2,p98=np.percentile(q,3),np.percentile(q,98.5);k=(c.mean(-1,keepdims=True)-p2)/(p98-p2+1e-3);k=np.clip(k,0.02,1.12);c=c/np.maximum(c.mean(-1,keepdims=True),4)*(k**.92*205+14);g=c.mean(-1,keepdims=True);c=np.clip(g+(c-g)*sat,0,255)
    c=c+(1-np.clip(k,0,1))**2*np.array([6,-3,16.])+np.clip(k-.72,0,1)*np.array([26,16,-10.]);c=np.clip(c,0,255).astype(np.float32) # shadows go violet, lights go warm
    if pal is None:_,_,pal=cv2.kmeans(c[al].reshape(-1,3),ncol,None,(3,60,.2),4,cv2.KMEANS_PP_CENTERS)
    d=((c[:,:,None]-pal[None,None])**2).sum(-1);o=pal[d.argmin(-1)];
    lb,n_=label(al,np.ones((3,3)));sz=np.bincount(lb.ravel());al&=sz[lb]>5
    P=np.pad(al,1);ring=(P[:-2,1:-1]|P[2:,1:-1]|P[1:-1,:-2]|P[1:-1,2:])&~al;o[ring]=edge;return np.dstack([np.where((al|ring)[...,None],o,0),(al|ring)*255]).clip(0,255).astype(np.uint8),pal
if __name__=='__main__':
    from concurrent.futures import ProcessPoolExecutor as PE
    N=sys.argv[1:] or 'emperor colossus reaper thousand hive skullback broodmother twin abyss boneking leviathan sleeper voidmother'.split()
    def f(n):a,m,SS=sprite(n);return pixel(a,m,SS)[0]
    Z=3;S=Image.new('RGB',(W_*Z*2,(len(N)+1)//2*H_*Z),(104,132,150))
    with PE(2) as po:
        for i,q in enumerate(po.map(f,N)):q=Image.fromarray(q).resize((W_*Z,H_*Z),Image.NEAREST);S.paste(q,(i%2*W_*Z,i//2*H_*Z),q)
    S.save('/tmp/b3.png')
