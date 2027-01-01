"""Layers of the title screen, painted pixel by pixel: 640x360, drawn with hard pixels and moved apart by the cursor."""
import numpy as np
from PIL import Image
W,H=640,360;M=48 # M: how much wider the moving layers are, so that no edge shows
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/gui/menu/'
R=np.random.RandomState(7)
hx=lambda s:np.array([int(s[i:i+2],16) for i in(0,2,4)],float)
BAY=np.array([[0,8,2,10],[12,4,14,6],[3,11,1,9],[15,7,13,5]])/16.
def dith(h,w):return np.tile(BAY,(h//4+1,w//4+1))[:h,:w]
def ramp(v,cols):
    """v 0..1 into flat bands of colour with ordered dithering between them"""
    c=np.array([hx(q) for q in cols]);h,w=v.shape;i=np.clip(v,0,.9999)*(len(cols)-1);k=np.floor(i+dith(h,w)*.999).astype(int);return c[np.clip(k,0,len(cols)-1)]
def noise(n,o=4,p=.5,seed=0,per=None):
    r=np.random.RandomState(seed);v=np.zeros(n);a=1.;f=4
    for _ in range(o):
        g=r.rand(f+1);g[-1]=g[0];x=np.linspace(0,f,n,endpoint=False);i=x.astype(int);t=x-i;t=t*t*(3-2*t);v+=a*(g[i]*(1-t)+g[i+1]*t);a*=p;f*=2
    return (v-v.min())/(v.max()-v.min())
def noise2(h,w,fy,fx,o=5,seed=0):
    r=np.random.RandomState(seed);v=np.zeros((h,w));a=1.
    for _ in range(o):
        g=r.rand(fy+2,fx+1);g[:,-1]=g[:,0];y=np.linspace(0,fy,h,endpoint=False);x=np.linspace(0,fx,w,endpoint=False);i=y.astype(int);j=x.astype(int);s=(y-i)[:,None];t=(x-j)[None];s=s*s*(3-2*s);t=t*t*(3-2*t)
        v+=a*((g[i][:,j]*(1-t)+g[i][:,j+1]*t)*(1-s)+(g[i+1][:,j]*(1-t)+g[i+1][:,j+1]*t)*s);a*=.5;fy*=2;fx*=2
    return (v-v.min())/(v.max()-v.min())
class L:
    def __init__(s,w,h=H):s.w,s.h=w,h;s.c=np.zeros((h,w,3));s.a=np.zeros((h,w))
    def px(s,x,y,c,a=1.):
        x,y=int(x),int(y)
        if 0<=x<s.w and 0<=y<s.h:s.c[y,x]=hx(c) if isinstance(c,str) else c;s.a[y,x]=max(s.a[y,x],a)
    def rect(s,x,y,w,h,c):
        x,y,w,h=map(int,(x,y,w,h));x0,y0=max(0,x),max(0,y);s.c[y0:max(0,y+h),x0:max(0,x+w)]=hx(c) if isinstance(c,str) else c;s.a[y0:max(0,y+h),x0:max(0,x+w)]=1
    def save(s,n):Image.fromarray(np.dstack([s.c,s.a*255]).clip(0,255).astype(np.uint8)).save(A+n+'.png')
SUN=(452,196)
def sky():
    y,x=np.mgrid[:H,:W].astype(float);v=(y/250)**1.15;d=np.hypot((x-SUN[0])*.62,y-SUN[1]);v=v+np.exp(-d/95)*.34-.04
    c=ramp(np.clip(v,0,1),['14122e','1d1a42','2b2358','43306e','643e80','8c4d86','b46082','d97a78','f09a6e','fbbd72','ffdc92']);
    for r_,q in((30,'fff4cf'),(27,'fffbe8')):m=np.hypot(x-SUN[0],y-SUN[1])<r_;c[m]=hx(q)
    r=np.random.RandomState(3)
    for _ in range(230):
        a,b=r.randint(W),int(r.rand()**1.6*150);k=1-b/160.;c[b,a]=c[b,a]*(1-k*.8)+hx('fff6e4')*k*.8
        if r.rand()<.07 and 0<a<W-1 and 0<b:
            for p,q in((1,0),(-1,0),(0,1),(0,-1)):c[b+q,a+p]=c[b+q,a+p]*.6+hx('d9ccff')*.4
    Image.fromarray(c.clip(0,255).astype(np.uint8)).save(A+'sky.png')
def clouds(n,h,seed,cols,cut,fy,fx):
    v=noise2(h,W,fy,fx,5,seed);y=np.linspace(0,1,h)[:,None];d=v-cut-(np.abs(y-.62)*1.5)**2.2*.55;m=d>0
    up=np.roll(d,3,0);lit=np.clip(.5+(d-up)*7+(.55-y)*.35,0,1);o=L(W,h);o.c=ramp(1-lit,cols);o.a=np.where(m,np.where(d<.025,.55,.95),0);o.save(n)
def ridge(o,base,amp,seed,cols,rough=.55,snow=None,peaks=4):
    w=o.w;n=noise(w,6,rough,seed);q=np.random.RandomState(seed+9);big=np.zeros(w);X=np.arange(w)
    for k in range(peaks):c0=(k+.5+q.uniform(-.3,.3))*w/peaks;big=np.maximum(big,q.uniform(.62,1)*np.clip(1-np.abs(X-c0)/(w/peaks*q.uniform(.55,.8)),0,1)**.92)
    n=np.clip(big*.86+(n-.5)*.30+(noise(w,7,.7,seed+3)-.5)*.10,0,1);top=(base-amp*n).astype(int);s=np.gradient(np.convolve(np.pad(top.astype(float),4,'edge'),np.ones(9)/9,'valid')[:w]);t2=noise2(H,w,18,40,3,seed+1)
    for x in range(w):
        y=np.arange(top[x],H);dep=(y-top[x])/90.;l=.42-np.clip(s[x],-1.2,1.2)*.30+(t2[top[x]:,x]-.5)*.5+dep*.30
        o.c[top[x]:,x]=ramp(np.clip(l,0,1)[:,None],cols)[:,0] if False else np.array([hx(cols[int(np.clip(q*(len(cols)-1)+BAY[(yy)%4,x%4]*.9,0,len(cols)-1))]) for q,yy in zip(np.clip(l,0,1),y)]);o.a[top[x]:,x]=1
        if snow:
            k=int((amp*.42)*max(0,n[x]-.42)/.58*(.55+.9*t2[min(H-1,top[x]+8),x]))
            if k>0:o.c[top[x]:top[x]+k,x]=hx(snow[0] if s[x]>-.15 else snow[1])
    return top
STONE=['f2c39c','d59c88','a97784','7d5b7a','574468','3b3054']
ROOF=['ffa66b','d9694f','a8434e','742f4c','4b2443'];ROOF2=['8fd0b0','4f9f97','36727f','294e68','1d3350']
def shade(o,x,y,w,h,cols,r):
    """a round wall lit from the right, laid of courses of stone"""
    for i in range(int(w)):
        u=(i+.5)/w;k=(1-u)**1.15*(len(cols)-1.6)+.2
        for j in range(int(h)):
            q=k+(BAY[int(y+j)%4,int(x+i)%4]-.5)*.8;br=(int(y+j)%5==0)*.8+((int(x+i)+(int(y+j)//5%2)*4)%8==0)*.55+(r.rand()-.5)*.35;o.px(x+i,y+j,cols[int(np.clip(q+br,0,len(cols)-1))])
def tower(o,x,y,w,h,r,roof=ROOF,rh=None,flag=None,win=2,glow=None):
    shade(o,x,y,w,h,STONE,r);cap=w+4;shade(o,x-2,y-3,cap,4,STONE,r)
    for i in range(0,cap,3):o.rect(x-2+i,y-5,2,2,STONE[min(5,int((1-i/cap)*4)+1)])
    if roof:
        rh=rh or int(w*1.35);shade(o,x,y-7,w,4,STONE,r)
        for j in range(rh):
            ww=(w+6)*(j/rh)**.9
            for i in range(int(ww)+1):u=(i+.5)/(ww+1);q=(1-u)*(len(roof)-1.2)+(BAY[j%4,i%4]-.5)*.8+((j%4==3)*.8);o.px(x+w/2-ww/2+i,y-6-rh+j,roof[int(np.clip(q,0,len(roof)-1))])
        if flag:
            for j in range(9):o.px(x+w/2,y-6-rh-j,'3b2a3e')
            for i in range(10):
                for j in range(5-i//3):o.px(x+w/2-1-i,y-14-rh+j+int(np.sin(i*.8)*1.2),flag if (i+j)%5 else 'ffe0a0')
    for k in range(win):
        yy=y+7+k*max(12,h//(win+1));xx=x+w//2-1
        for a in range(3):
            for b in range(5):
                if b==0 and a!=1:continue
                o.px(xx+a,yy+b,'ffd98a' if a==1 else 'ffb45e')
                if glow is not None:glow.append((xx+a,yy+b))
        o.rect(xx-1,yy+5,5,1,STONE[1])
def wall(o,x,y,w,h,r):
    shade(o,x,y,w,h,STONE[1:]+['2c2444'],r)
    for i in range(0,int(w),5):o.rect(x+i,y-3,3,3,STONE[2]);o.rect(x+i+2,y-3,1,3,STONE[1])
def house(o,x,y,w,h,r,roof,glow):
    wall_=['f0cfa0','cf9f86','9a7180','66506e'];
    for i in range(w):
        for j in range(h):o.px(x+i,y+j,wall_[int(np.clip((1-i/w)*3+(BAY[j%4,i%4]-.5),0,3))] if i%6 and j%7 else '4b3148')
    rh=int(w*.6)
    for j in range(rh):
        ww=(w+6)*(j+1)/rh
        for i in range(int(ww)):o.px(x+w/2-ww/2+i,y-rh+j,roof[int(np.clip((1-i/ww)*(len(roof)-1.3)+(j%3==2)*.8+(BAY[j%4,i%4]-.5)*.6,0,len(roof)-1))])
    o.rect(x+w//2-1,y+h//2-1,3,4,'ffc56e');glow+=[(x+w//2-1+a,y+h//2-1+b) for a in range(3) for b in range(4)]
def tree(o,x,y,s,cols,r,kind=0):
    if kind==0: # a fir
        for j in range(int(s*2.2)):
            t=j/(s*2.2);ww=(t*s*.95)*(.62+.38*((j%6)/6))+1
            for i in range(-int(ww),int(ww)+1):o.px(x+i,y-s*2.2+j,cols[int(np.clip((.5-i/(2*ww+1))*(len(cols)-1)+(BAY[j%4,i%4]-.5)*1.3+((j%6)>4)*.8,0,len(cols)-1))])
        o.rect(x-max(1,s//14),y-3,max(2,s//7),int(s*.25)+4,cols[-1])
    else:
        o.rect(x-1,y-s,3,int(s)+2,cols[-1])
        for q in range(7):
            a=q*.9;cx,cy,rr=x+np.cos(a)*s*.55*(q>0),y-s*1.35+np.sin(a)*s*.32*(q>0),s*(.52+.12*np.sin(q*2.1))
            for i in range(-int(rr),int(rr)+1):
                for j in range(-int(rr),int(rr)+1):
                    d=np.hypot(i,j*1.1)/rr
                    if d<1-.16*r.rand():o.px(cx+i,cy+j,cols[int(np.clip(((.5-i/rr*.32+j/rr*.42))*(len(cols)-1)+(BAY[int(cy+j)%4,int(cx+i)%4]-.5)*1.5,0,len(cols)-1))])
def isle(o,cx,cy,w,h,r,glow,what=0,falls=None):
    n=noise(w,5,.6,int(cx));m=noise(w,3,.5,int(cx)+4)
    for i in range(w):
        u=(i+.5)/w*2-1;dep=int(h*(1-abs(u)**1.7)*(.55+.45*n[i])**1.3)+2;y0=cy-int((1-u*u)*5*m[i])
        for j in range(dep):
            t=j/max(6,dep);c=['8fc28a','5e9c80','3f7376'][min(2,j//2)] if j<4 else ['d79a86','a86f82','7a5278','54406a','3a3058'][int(np.clip((1-(u+1)/2)*3+t*1.8+(BAY[(y0+j)%4,i%4]-.5)*1.2+(((j+int(n[i]*9))%7)==0)*.7-.3,0,4))]
            o.px(cx-w//2+i,y0+j,c)
    if what==1:
        tower(o,cx-5,cy-30,10,28,r,ROOF2,16,'e0544f',2,glow);house(o,cx+9,cy-12,12,11,r,ROOF,glow);tree(o,cx-17,cy-1,7,['cfd98a','86b877','4f8d78','355f72','263f5c'],r,1)
    if what==2:
        for k,s in((-12,7),(0,10),(11,6)):tree(o,cx+k,cy-2,s,['cfd98a','86b877','4f8d78','355f72','263f5c'],r,k%2)
    if falls is not None:falls.append((cx-w//4,cy,int(h*1.9)))
def main():
    r=np.random.RandomState(5);sky()
    clouds('clouds_far',110,12,['ffe3b0','fdb887','e48b83','b0688b','7a4c84'],.50,2,5);clouds('clouds_near',120,31,['fff0c8','ffc692','f0958a','bd6f93','7f5290','57407c'],.54,2,4)
    o=L(W+M*2);ridge(o,268,120,21,['d78f8e','b87792','916293','6d5190','504585'],.5,('ffd9b8','e0a0a4'),5);o2=o;ridge(o2,292,88,33,['b9788e','935f8c','6e4d86','52427c','3d376e'],.52,None,4)
    for x in range(o2.w): # mist at their feet
        for y in range(236,H):
            k=np.clip((y-236)/64,0,1)*.72
            if o2.a[y,x]:o2.c[y,x]=o2.c[y,x]*(1-k)+hx('f0a589')*k
    o2.save('far')
    glow=[];falls=[];o=L(W+M*2)
    isle(o,M+356,104,74,46,r,glow,1,falls);isle(o,M+548,78,52,34,r,glow,2,falls);isle(o,M+262,150,34,24,r,glow,0)
    top=ridge(o,318,52,57,['a7a377','6f8d78','4c7374','385a6c','2a4260','1f304f'],.45,None,3) # hills
    hill=noise(o.w,3,.4,71);cx=M+500
    for x in range(o.w): # the hill under the castle
        u=(x-cx)/150.
        if abs(u)<1:
            y0=int(300-64*(1-u*u)**1.2-hill[x]*5)
            for y in range(y0,H):
                j=y-y0;o.px(x,y,['d6cf86','a9b377','6f9474','4c7672','37596b','294261','1d2f50'][int(np.clip((j<2)*-1+1.3+(.35-u*.9)*1.4+j*.035+(BAY[y%4,x%4]-.5)*1.4,0,6))])
    b=lambda x:int(300-64*(1-((x-cx)/150.)**2)**1.2-hill[int(x)]*5)
    # behind, the keep, then the wall and the gate
    tower(o,cx-46,176,16,84,r,ROOF,26,None,3,glow);tower(o,cx+34,168,15,92,r,ROOF2,28,'e0544f',3,glow)
    shade(o,cx-26,178,52,80,STONE,r);wall(o,cx-28,176,56,6,r)
    for k in range(4):
        for j in range(2):
            xx,yy=cx-20+k*12,190+j*22
            for a in range(4):
                for q in range(9):
                    if q<2 and a in(0,3):continue
                    o.px(xx+a,yy+q,'ffdd92' if a in(1,2) else 'ffb760');glow.append((xx+a,yy+q))
    tower(o,cx-10,128,20,52,r,ROOF,38,'ffb347',2,glow);tower(o,cx-25,152,11,30,r,ROOF2,19,None,1,glow);tower(o,cx+15,150,11,30,r,ROOF2,20,None,1,glow)
    for x,rf in((cx-92,ROOF2),(cx+72,ROOF)):tower(o,x,212,18,b(x)-206,r,rf,25,'e0544f' if rf is ROOF2 else None,2,glow)
    wall(o,cx-76,230,150,30,r);
    for k,(x,w,h,f) in enumerate(((cx-70,13,11,ROOF),(cx-52,15,13,ROOF2),(cx+38,14,12,ROOF),(cx+56,12,11,ROOF2))):house(o,x,218,w,h,r,f,glow)
    wall(o,cx-76,232,150,28,r);tower(o,cx-22,222,13,42,r,None,win=1,glow=glow);tower(o,cx+9,222,13,42,r,None,win=1,glow=glow);shade(o,cx-9,230,18,34,STONE,r)
    for x in range(-6,6):
        for y in range(20):
            if (x+.5)**2/36+(y-6)**2/42<1 or y>6:o.px(cx+x,243+y,'ffb65c' if y>12 else 'e8894a' if (x%3) else '6b3b45');glow.append((cx+x,243+y))
    for y in range(263,360): # the road
        t=(y-263)/97.;w=6+t*42;c=cx-120*t**1.5+np.sin(t*5)*16*t
        for x in range(int(c-w/2),int(c+w/2)):
            if r.rand()<.96:o.px(x,y,['f0cd95','d3a583','a87e7c','7c6074'][int(np.clip((1-(x-c+w/2)/w)*2.4+t*.9+(BAY[y%4,x%4]-.5)*1.2,0,3))])
    F=['c9c27a','7fa673','4d8073','35596a','25405a','1a2c49']
    for k in range(70):
        x=r.randint(20,o.w-20);y=max(top[x],b(x) if abs(x-cx)<149 else 0)
        y=(b(x) if abs(x-cx)<146 else top[x])+r.randint(6,44);t=np.clip((y-263)/97.,0,1)
        if abs(x-(cx-120*t**1.5))<22+t*30 or abs(x-cx)<80 and y<268:continue
        tree(o,x,y,r.randint(5,10),F,r,r.randint(2))
    o.save('mid')
    g=np.zeros((H,o.w,4));yy,xx=np.mgrid[:H,:o.w]
    for x,y in glow:
        if 0<=y<H:g[max(0,y-3):y+4,max(0,x-3):x+4,3]=np.maximum(g[max(0,y-3):y+4,max(0,x-3):x+4,3],(80*np.exp(-np.hypot(yy[max(0,y-3):y+4,max(0,x-3):x+4]-y,xx[max(0,y-3):y+4,max(0,x-3):x+4]-x)/1.6)))
    g[...,:3]=hx('ffc060');Image.fromarray(g.astype(np.uint8)).save(A+'glow.png')
    o=L(W+M*2);D=['5d6b63','3a4f5b','283a50','1b2844','121a35','0c1128'];n=noise(o.w,5,.55,91)
    for x in range(o.w):
        e=(x-o.w/2)/(o.w/2);y0=int(352-n[x]*10-max(0,abs(e)-.35)**1.5*95)
        for y in range(y0,H):o.px(x,y,D[int(np.clip(1.2+(y-y0)*.14+(BAY[y%4,x%4]-.5)*1.3,0,5))])
        if r.rand()<.5:
            for j in range(r.randint(2,6)):o.px(x,y0-j,D[r.randint(1,4)])
    for x,s in((M-26,46),(M+22,34),(M+66,24),(M+W+18,52),(M+W-34,36),(M+W-78,22),(M+104,15)):
        e=(x-o.w/2)/(o.w/2);tree(o,x,int(356-max(0,abs(e)-.35)**1.5*92),s,D,r,0)
    for k in range(26):
        x=r.randint(0,o.w);e=(x-o.w/2)/(o.w/2);y=int(350-n[x]*10-max(0,abs(e)-.35)**1.5*95);c=['ffd27a','f08a78','e9e2ff'][r.randint(3)]
        for q in range(5):o.px(x,y-q,'3a4f5b')
        for a,b_ in((0,-6),(1,-5),(-1,-5),(0,-4)):o.px(x+a,y+b_+0,c)
    o.save('near');print('FALLS',[(a-M,b) + (c,) for a,b,c in falls])
def logo():
    F={'C':'01110 11011 11000 11000 11000 11011 01110','E':'11111 11000 11000 11110 11000 11000 11111','N':'11001 11101 11111 11111 11011 11011 11011','T':'11111 01110 01110 01110 01110 01110 01110'.replace('01110','00100'),'R':'11110 11011 11011 11110 11110 11011 11011','A':'01110 11011 11011 11111 11011 11011 11011','I':'111 010 010 010 010 010 111'}
    F['T']='11111 01110 00100 00100 00100 00100 00100'.replace('00100','01110').replace('01110','01110');s=8;t='CENTRARIA';w=sum(len(F[c].split()[0])+1 for c in t)*s+24;h=7*s+30;m=np.zeros((h,w),bool);x=12
    for c in t:
        g=F[c].split()
        for j,l in enumerate(g):
            for i,b in enumerate(l):
                if b=='1':m[10+j*s:10+(j+1)*s,x+i*s:x+(i+1)*s]=1
        x+=(len(g[0])+1)*s
    for _ in range(2): # cut corners, so that the letters are carved and not typed
        q=m.copy()
        for y in range(1,h-1):
            for k in range(1,w-1):
                if m[y,k] and m[y-1,k]!=m[y+1,k] and m[y,k-1]!=m[y,k+1]:q[y,k]=0
        m=q
    o=L(w,h);sh=lambda a,dx,dy:np.roll(np.roll(a,dy,0),dx,1);out=np.zeros_like(m)
    for dx in range(-3,4):
        for dy in range(-3,9):
            if abs(dx)+max(0,-dy)<5:out|=sh(m,dx,dy)
    o.c[out]=hx('24152e');o.a[out]=1;side=np.zeros_like(m)
    for d in range(1,6):side|=sh(m,0,d)
    o.c[side]=hx('8a3a3c');low=sh(m,0,5)&~sh(m,0,4);o.c[low]=hx('5e2636');y,x=np.mgrid[:h,:w];f=ramp(np.clip((y-10)/(7*s)*1.0,0,1),['fff6cc','ffe293','ffc560','f79c48','e2723f']);o.c[m]=f[m]
    e=m&~sh(m,0,1);o.c[e]=hx('fffdf0');e=m&~sh(m,1,0);o.c[e]=o.c[e]*.5+hx('fff3c8')*.5;e=m&~sh(m,0,-1);o.c[e]=hx('b84e38')
    o.save('logo');print('LOGO',w,h)
if __name__=='__main__':
    main();logo()
    S=Image.open(A+'sky.png').convert('RGBA')
    c=Image.open(A+'clouds_far.png');S.alpha_composite(c,(0,40));m=Image.open(A+'far.png');S.alpha_composite(m,(0,0),(M,0));c=Image.open(A+'clouds_near.png');S.alpha_composite(c,(0,120));
    for n in('mid','glow','near'):S.alpha_composite(Image.open(A+n+'.png'),(0,0),(M,0))
    S.alpha_composite(Image.open(A+'logo.png').resize((Image.open(A+'logo.png').width//2,Image.open(A+'logo.png').height//2),0),(28,40));S.convert('RGB').resize((W*3,H*3),0).save('/tmp/m.jpg',quality=92)
