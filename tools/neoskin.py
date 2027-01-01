"""Surfaces at two texels to the pixel: shaded, worn, lit from within. Called for every box that says which stuff it is made of."""
import numpy as np
PIXEL=True
from PIL import Image
from sculpt import RP
def low(w,h,s,rs):
    a=rs.normal(size=(max(2,int(h/s)+2),max(2,int(w/s)+2)));q=np.asarray(Image.fromarray(a.astype(np.float32)).resize((w+4,h+4),Image.BICUBIC))[2:h+2,2:w+2];return q/(q.std()+1e-5) if w*h>12 else q*0
def cells(w,h,per,rs):
    n=max(2,int(w*h/per));px,py=rs.uniform(-1,w+1,n),rs.uniform(-1,h+1,n);yy,xx=np.mgrid[0:h,0:w];d=np.hypot(xx[...,None]+.5-px,(yy[...,None]+.5-py)*1.12);o=np.argsort(d,-1);a=np.take_along_axis(d,o[...,:2],-1);return o[...,0],a[...,1]-a[...,0]
def neo(w,h,b,side,rs):
    w,h=max(1,w),max(1,h);yy,xx=np.mgrid[0:h,0:w];m=b['N'];t=b['t'];g=b.get('g');A=np.ones((h,w),bool);G=np.zeros((h,w),bool);mix=np.zeros((h,w));up=side not in('top','down')
    f=t+dict(top=1.0,down=-1.8,front=.15,back=-.25,side=-.1)[side]+0.*xx
    if up and h>4 and not b.get('flat'):f=f+np.linspace(.75,-1.05,h)[:,None]*min(1,h/16)
    n=rs.normal(size=(h,w));R=RP[b['r']].astype(float);big=low(w,h,7,rs)
    crack=None
    if m=='paint': # broad brush: light from above over the whole limb and not over every slice of it; few marks, all of them large
        u=b.get('gy',(0,0));f=t+dict(top=.35,down=-1.7,front=.15,back=-.45,side=-.4)[side]+(np.linspace(u[0],u[1],h)[:,None] if up else u[0] if side=='top' else u[1])+.34*low(w,h,b.get('blot',9),rs)+.05*n
        if b.get('cut') and up:v=np.abs(low(w,h,b['cut'],rs))<.055;f[v]-=1.5;f[np.roll(v,1,0)&~v]+=.5;crack=v
        if b.get('e') and h>2 and w>2:f[0]+=b['e'] if up else 0;f[-1]-=b['e']*.8 if up else 0
    elif m=='rot': # dead skin: soft light, veins under it, pores, sores that have opened
        u=b.get('gy',(.7,-.9));f=t+dict(top=.7,down=-1.8,front=.15,back=-.5,side=-.35)[side]+(np.linspace(u[0],u[1],h)[:,None] if up else 0)+b.get('am',1)*(.55*low(w,h,6,rs)+.3*low(w,h,2.4,rs))
        v=np.abs(low(w,h,5+4*(b.get('am',1)<1),rs)+.25*low(w,h,2,rs))<.085*b.get('am',1);f[v]-=1.25;f[np.roll(v,1,0)&~v]+=.45;p=rs.random((h,w))<.05;f[p|np.roll(p,1,1)]-=.9
    elif m=='musc': # flayed: fibres running the length of the limb, pale tendon where they end
        q=xx+np.round(1.2*np.sin(yy*.22+rs.uniform(0,6))).astype(int) if up else xx+yy;j=rs.normal(size=w+h+60)*.75;f=t+dict(top=.3,down=-1.7,front=.15,back=-.5,side=-.35)[side]+j[q+20]+.3*low(w,h,7,rs);f[(q+40)%6==0]-=1.6;f[(q+40)%6==1]+=.7
        if up and h>9:e=np.minimum(yy,h-1-yy)/max(1,h);f+=2.1*np.clip(1-e*7,0,1)-.5
    elif m=='stone':
        c,e=cells(w,h,b.get('cell',70),rs);j=rs.normal(size=c.max()+1)*.55;f+=j[c]+.16*n+.25*big;v=e<1.;f[v]-=1.7;lit=np.roll(v,1,0)&~v;f[lit]+=.7;crack=e<(1.5 if min(w,h)>10 else 1.1)
    elif m=='metal':
        f+=rs.normal(size=(1,w))*.20+.10*n+.42*big
        for _ in range(int(w*h/150)+(w*h>90)):
            x,y,l,s=rs.integers(w),rs.integers(h),rs.integers(3,max(4,min(w,h))),rs.choice([-1,1])
            for i in range(l):
                a,c=x+i*s,y+i//2
                if 0<=a<w and 0<=c<h:f[c,a]+=1.1
                if 0<=a<w and 0<=c+1<h:f[c+1,a]-=.8
        crack=cells(w,h,120,rs)[1]<1.2
    elif m=='cloth':
        k=b.get('fold',4.6);ph=low(1,h,9,rs)*.6 if h>9 else 0;f+=(np.sin((xx+ph)*6.283/k+rs.uniform(0,6))*.75 if up else 0)+.14*n+.35*big;f-=(((xx+yy)%2)*.18)
        if up and h>10:f+=np.linspace(.3,-.9,h)[:,None]
    elif m=='skin':
        f+=.55*big+.35*low(w,h,3,rs)+.10*n
        if up:f-=.55*((yy+np.round(.8*np.sin(xx*.7)).astype(int))%5==0)
        crack=np.abs(low(w,h,6,rs))<.10
    elif m=='wood':
        s=np.cumsum(rs.normal(size=(h,1))*.12,0)*0+np.sin(yy*.21+rs.uniform(0,6))*.7;q=np.round(xx+s).astype(int);f+=rs.normal(size=w*3)[(q+w)%(w*3)]*.62+.10*n;f[(q%b.get('plank',7)==0)]-=1.9;crack=(q%b.get('plank',7)==0)
    elif m=='bark': # long ridges that split and meet again
        q=xx+np.round(1.3*np.sin(yy*.33+rs.uniform(0,6))+.7*np.sin(yy*.9+xx*.4)).astype(int) if up else xx;per=5;c=q//per;k=(q%per+per)%per;j=rs.normal(size=w+40)*.5;f+=j[(c+12)%(w+40)]+.45*big+.12*n;v=(k==0)&(low(w,h,4,rs)>-.9);f[v]-=2.1;f[(k==1)&~v]+=.75
        z=(low(w,h,3,rs)>1.35)&(yy%4==0);f[z]-=1.3;crack=v
    elif m=='scale': # rows of small plates under a mottled hide
        r_=yy//3;k=(xx+(r_%2)*2)%4;f+=.62*big+.3*low(w,h,4,rs)+.10*n;v=(yy%3==2)|(k==3);f[v]-=.62;f[(yy%3==0)&(k==1)]+=.45;crack=cells(w,h,160,rs)[1]<1.
    elif m=='bone':
        f+=.40*big+.10*n;v=np.abs(low(w,h,4,rs))<.07;f[v]-=1.5
        if up and h>8:f+=.9*np.cos(np.linspace(-1.5,1.5,h))[:,None]-.6
    elif m=='snow':
        f+=.55*big+.22*low(w,h,3,rs)+.06*n;f[(n>2.3)]+=1;crack=np.abs(low(w,h,6,rs))<.09
    elif m=='ice':
        c,e=cells(w,h,34,rs);j=rs.normal(size=c.max()+1)*.8;f+=j[c];f[e<.7]+=1.6
    elif m in('fur','leaf','feather'):
        j=rs.integers(0,7,w);s=((yy+j[None,:])%7)/6.;f+=(.8-1.7*s if up else .5*n)+.35*big+(rs.normal(size=(1,w))*.35 if up else 0)
        if up and not b.get('solid'):A&=(h-1-yy)>=j[None,:]*(.55 if h>9 else .25)
    elif m=='chit':
        f+=.28*big+.06*n;u=xx/max(1,w-1) if up else yy/max(1,h-1);f+=1.7*np.exp(-((u-.32)/.10)**2)-.9*(u>.8)
        if up and h>10:f-=.8*((yy%9)==8);f+=.6*((yy%9)==0)
    elif m=='glow':
        d=np.maximum(np.abs(xx-(w-1)/2)/max(1,w/2),np.abs(yy-(h-1)/2)/max(1,h/2));f=t+1.6-2.2*d+.5*big;G[:]=True
    elif m=='rope':
        f+=1.1*(((xx+yy)%4)<2)-.6+.1*n
    if m not in('glow','fur','leaf','feather','rope','paint') and min(w,h)>3 and not b.get('flat'): # worn edges catch the light, the lower ones lie in the dark
        ed=.9 if m in('metal','stone','wood','chit') else .4;f[0]+=ed;f[-1]-=1.1;f[:,0]+=ed*.35 if side!='back' else -.4;f[:,-1]-=.55
        if m=='metal' and rs.random()<.8:
            for _ in range(int((w+h)/14)+1):x=rs.integers(w);f[0,x]-=2.2
    if 'add' in b:f=f+b['add']*.8
    if b.get('rim') and up and h>4:q=max(1,min(3,h//5));f[:q]+=.7;f[q]-=1.6;f[-q:]+=.5;f[-q-1]-=1.4
    if PIXEL: # flat clusters of whole colours, as the game itself paints them: no in-between shades, no lone specks
        i=np.clip(np.round(f),0,7).astype(int)
        for _ in range(2):
            p=np.pad(i,1,'edge');same=(p[:-2,1:-1]==i).astype(int)+(p[2:,1:-1]==i)+(p[1:-1,:-2]==i)+(p[1:-1,2:]==i);i=np.where(same==0,p[1:-1,2:] if _ else p[2:,1:-1],i)
        C=R[i]
    else:
        i=np.clip(f,0,7);lo=np.floor(i).astype(int);C=R[lo]*(1-(i-lo))[...,None]+R[np.minimum(7,lo+1)]*(i-lo)[...,None]
    if b.get('sore'): # skin torn open down to another stuff, with a dark lip round the wound
        r2,t2,q2=b['sore'];z=low(w,h,6,rs)+.2*n;v=z>q2;lip=(z>q2-.28)&~v;C[lip]=C[lip]*.5;C[v]=RP[r2][np.clip(np.round(t2+.8*low(w,h,2.5,rs)),0,7).astype(int)][v]
    if b.get('sp2'): # rust, moss, frost: blots of another stuff
        r2,t2,q2=b['sp2'];v=low(w,h,5,rs)*.8+.35*n+(.5*(yy/h-.5) if b.get('sink') else 0)>q2;C[v]=RP[r2][np.clip(np.round(t2+.6*n+.3*(f-t)),0,7).astype(int)][v]
    if b.get('rust'):
        v=low(w,h,6,rs)+.4*n>b['rust'];k=RP['rst_'][np.clip(np.round(3+.8*n+.6*(f-t)),0,7).astype(int)];C[v]=C[v]*.35+k[v]*.65
    if g and crack is not None:
        where=low(w,h,8,rs)+(b.get('gm',0));v=crack&(where>.15);near=(np.roll(v,1,0)|np.roll(v,-1,0)|np.roll(v,1,1)|np.roll(v,-1,1))&~v;hot=v&(where>.75);C[near]=C[near]*.55+RP[g[0]][3]*.45;C[v]=RP[g[0]][g[1]];C[hot]=RP[g[0]][min(7,g[1]+2)];G|=v
    if b.get('rag') and up: # torn hem
        j=np.clip(np.round(low(w,1,3,rs)[0]*2+rs.normal(size=w)*1.2+3),0,h*.45);A&=(h-1-yy)>=j[None,:]
        for _ in range(int(w*h/220)):x,y=rs.integers(w),rs.integers(h);A[y:y+1+rs.integers(4),x:x+1+rs.integers(2)]=False
    if (b.get('rag') or m in('fur','leaf','feather')) and side=='down' and not b.get('solid'):A[:]=False
    if b.get('holes'):
        A&=low(w,h,3,rs)<b['holes']
    if b.get('stitch') and up:C[(np.abs(yy-h//2)<=1)&(xx%4==0)]=RP['pit'][1];C[(yy==h//2)&(xx%4!=0)]*=.6
    if b.get('mx') and side in('top','down','front','back'):C,G,A=C[:,::-1],G[:,::-1],A[:,::-1]
    ar=b.get('art',()) if side=='front' else ();q_=max(1,round(len(ar[0])/w)) if ar else 1;ar=[r_[q_//2::q_] for r_ in ar[q_//2::q_]]
    for y,row in enumerate(ar):
        for x,ch in enumerate(row):
            if ch in ART and y<h and x<w:r_,q,l=ART[ch];C[y,x]=RP[r_][q];G[y,x]=l;A[y,x]=True
    return C.clip(0,255).astype(np.uint8),G&A,A
ART={'#':('pit',0,False),'x':('pit',2,False),'r':('gore',4,True),'R':('gore',5,True),'f':('fire',4,True),'F':('fire',6,True),'b':('bone',6,False),'g':('ghost',5,True),'W':('silk',6,False),'v':('tox',5,True),'V':('tox',7,True),'p':('vio',5,True),'P':('vio',7,True),'y':('gold',5,True),'Y':('gold',7,True),'G':('ghost',7,True),'i':('icy_',6,True),'w':('bone',7,False),'o':('fire',5,True)}
