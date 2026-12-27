"""1.5: painted sky: two sheets of cloud, moon, milky way, glow."""
import numpy as np,cv2,os,json
from PIL import Image
from jewels import A,nm,RU,EN,M
O=A+'textures/environment/'
def tile(n,oct_,f0,seed,st=(1,1),g=.52): # seamless value noise
    r=np.random.default_rng(seed);o=np.zeros((n,n),np.float32);a=1.;t=0
    for i in range(oct_):
        fx,fy=max(1,int(f0*2**i/st[0])),max(1,int(f0*2**i/st[1]));q=r.random((fy,fx)).astype(np.float32);q=np.pad(q,2,mode='wrap');b=cv2.resize(q,((fx+4)*(n//fx+1),(fy+4)*(n//fy+1)),interpolation=cv2.INTER_CUBIC);sx,sy=n//fx+1,n//fy+1;b=b[2*sy:2*sy+fy*sy,2*sx:2*sx+fx*sx];b=cv2.resize(b,(n,n),interpolation=cv2.INTER_AREA);o+=a*b;t+=a;a*=g
    return o/t
def roll(a,x,y):return np.roll(np.roll(a,x,1),y,0)
def warp(a,u,v,k):
    n=len(a);yy,xx=np.mgrid[0:n,0:n].astype(np.float32);return cv2.remap(np.pad(a,64,mode='wrap'),((xx+u*k)%n+64).astype(np.float32),((yy+v*k)%n+64).astype(np.float32),cv2.INTER_LINEAR)
def norm(a):a=a-a.min();return a/a.max()
def low(n=1024):
    b=norm(tile(n,6,5,3));d=norm(tile(n,6,9,8));b=warp(b,tile(n,4,6,1)-.5,tile(n,4,6,2)-.5,90);b=norm(b*.72+d*.28);q=np.percentile(b,52);h=np.clip((b-q)/(1-q),0,1)**.72 # height of the cloud
    a=np.clip(h*4.6,0,1);bl=lambda x,s:cv2.GaussianBlur(np.pad(x,96,mode='wrap'),(0,0),s)[96:-96,96:-96]
    occ=np.zeros_like(h);s=0
    for i in range(1,9):occ+=np.clip(roll(h,-int(i*5),-int(i*7))-h*.92,0,1);s+=1 # what stands between it and the light
    occ=bl(occ/s,3);L=1-.95*np.clip(occ*3.2,0,1)-.30*bl(h,20)+.16*(1-a)+.10*(d-.5);L=np.clip(L,.12,1);c=np.stack([.52+.48*L,.56+.44*L,.66+.34*L],-1)*(.55+.45*L)[...,None];rim=np.clip(a-bl(a,5),0,1)*.5;c=np.clip(c+rim[...,None]*.25,0,1)
    return np.dstack([c,bl(a,1.2)**1.15*.94])
def high(n=1024):
    b=norm(tile(n,6,4,31,(1,5)));b=warp(b,tile(n,4,3,33)-.5,tile(n,4,3,34)-.5,170);f=norm(tile(n,5,14,35,(1,9)));h=np.clip((b-.50)*2.3,0,1)*(.35+.65*f);return np.dstack([np.full((n,n,3),1.),np.clip(h*1.1,0,1)**1.3*.62])
def moon(n=256):
    yy,xx=np.mgrid[0:n,0:n];u=(xx-n/2+.5)/(n*.5);v=(yy-n/2+.5)/(n*.5);r=np.hypot(u,v);R=.56;disc=np.clip((R-r)*n*.5+.5,0,1);t=norm(tile(n,5,4,12));m=np.clip((t-.45)*3,0,1);z=np.sqrt(np.clip(1-(r/R)**2,0,1));c=(.93-.26*m+.10*(norm(tile(n,5,18,13))-.5))*(.62+.38*z**.5);rs=np.random.default_rng(4)
    for _ in range(26):
        a,b=rs.uniform(-.5,.5,2);k=rs.uniform(.015,.075);d=np.hypot(u-a,v-b)/k;c+=np.where(d<1,-.10*(1-d),0)+np.where((d>=1)&(d<1.35),.10*(1.35-d)/.35,0)
    web=np.zeros_like(r);an=np.arctan2(v+.1,u-.12);rr=np.hypot(u-.12,v+.1) # somebody has spun something over it
    for i in range(9):web=np.maximum(web,np.exp(-(np.abs(np.sin((an-i*np.pi/9+.2)))*rr/.006)**2)*(rr<.62))
    for i in range(1,8):web=np.maximum(web,np.exp(-((rr*(1+.05*np.cos(an*18))-i*.078)/.005)**2)*.8)
    c=np.clip(c-.22*web*disc,0,1);halo=np.clip(1-r,0,1)**2.6*.55*(1-disc);al=np.clip(disc+halo,0,1);C=np.stack([c*disc+(1-disc)*.80,c*disc*1.0+(1-disc)*.90,c*disc*.97+(1-disc)*1.0],-1);return np.dstack([np.clip(C,0,1),al])
def glow(n=256):
    yy,xx=np.mgrid[0:n,0:n];r=np.hypot(xx-n/2+.5,yy-n/2+.5)/(n/2);core=np.clip((.085-r)*60,0,1);h=np.clip(1-r,0,1)**3.2*.62+np.exp(-(r/.16)**2)*.5;return np.dstack([np.ones((n,n,3)),np.clip(core+h,0,1)])
def night(w=2048,h=1024):
    n=w;a=norm(tile(n,6,4,51));b=norm(tile(n,6,7,52));a=a[:h];b=b[:h];yy,xx=np.mgrid[0:h,0:w];u=xx/w*2*np.pi;v=yy/h;band=np.exp(-((v-.36-.17*np.sin(u+.6))/.16)**2);f=band*np.clip(a*1.5-.35,0,1);dust=np.clip((b-.52)*4,0,1)*band;C=np.zeros((h,w,3));C+=f[...,None]*np.array([.36,.40,.62])+ (f**2*np.clip(b*1.6-.5,0,1))[...,None]*np.array([.42,.22,.30]);C*=(1-.75*dust)[...,None]
    r=np.random.default_rng(9);S=np.zeros((h,w),np.float32);L=np.zeros((h,w,3),np.float32);N=6200;ys=np.arccos(r.uniform(-.35,1,N))/np.pi*h*1.0;xs=r.uniform(0,w,N)
    for x,y in zip(xs,ys):
        x,y=int(x),int(min(h-2,y));k=r.random()**7*.95+.10+.14*band[y,x];t=r.random();c=np.array([1,.86,.72]) if t<.14 else np.array([.72,.84,1]) if t<.4 else np.array([1,1,1.])
        L[y,x]=np.maximum(L[y,x],k*c)
        if k>.62:
            for dx,dy,q in((1,0,.42),(-1,0,.42),(0,1,.42),(0,-1,.42)):L[(y+dy)%h,(x+dx)%w]=np.maximum(L[(y+dy)%h,(x+dx)%w],k*q*c)
    return np.clip(C*.8+L,0,1)
def go():
    os.makedirs(O,exist_ok=True);sv=lambda n,a:Image.fromarray((np.clip(a,0,1)*255).astype(np.uint8)).save(O+n+'.png')
    sv('cloud_low',low());sv('cloud_high',high());sv('great_moon',moon());sv('great_sun',glow());sv('night_sky',night())
    for n in('cloud_low','cloud_high','great_moon','great_sun','night_sky'):json.dump({'texture':{'blur':True,'clamp':n in('great_moon','great_sun')}},open(O+n+'.png.mcmeta','w'))
    g=norm(tile(256,5,6,71));st=norm(tile(256,5,10,72,(1,7)));C=np.zeros((256,256,3));base=np.array([.150,.128,.120]);C+=base*(.55+.9*g[...,None]);C+=(np.clip(st-.62,0,1)*1.0)[...,None]*np.array([.62,.50,.42]);yy,xx=np.mgrid[0:256,0:256];C*=(.72+.28*np.clip(np.minimum(yy%64,64-yy%64)/9,0,1))[...,None];C[(yy%64<5)]*=np.array([1.5,1.15,.9]);C[:14,:14]=np.array([.09,.075,.07]);Image.fromarray((np.dstack([np.clip(C,0,1),np.ones((256,256))])*255).astype(np.uint8)).resize((128,128),Image.LANCZOS).save(A+'textures/entity/giant_leg.png')
    im=np.zeros((32,32,4),np.float32) # a hair as long as a man
    for i in range(120):
        t=i/119;x=5+21*t+2.2*np.sin(t*2.6);y=27-22*t-2.4*np.sin(t*2.6);w=2.1*(1-t)+.45
        for dy in range(-3,4):
            for dx in range(-3,4):
                d=np.hypot(dx,dy);X,Y=int(round(x+dx)),int(round(y+dy))
                if d<=w and 0<=X<32 and 0<=Y<32:im[Y,X]=(*(np.array([.36,.29,.25])*(1.35-.45*(dx+dy)/max(1,w)*.6+.25*(i%11<2))*(1 if t<.86 else 1.9)),1)
    al=im[...,3]>0;p=np.pad(al,1);e=~al&(p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:]);im[e]=(.07,.05,.06,1);Image.fromarray((np.clip(im,0,1)*255).astype(np.uint8)).save(A+'textures/item/giant_bristle.png')
    import jewels as JW;N=lambda n:M+':'+n;JW.J(A+'models/item/giant_bristle.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/giant_bristle')}});JW.J(A+'items/giant_bristle.json',{'model':{'type':'minecraft:model','model':N('item/giant_bristle')}})
    import titan as T
    for n,q in T.DATA.items():
        k=[v for a,v in q[7].items()][0];JW.J(JW.D+f'recipe/{n}_bristle.json',{'type':'minecraft:crafting_shaped','category':'equipment','pattern':['BBB','BKB',' S '],'key':{'B':N('giant_bristle'),'K':k if ':' in k else N(k),'S':'minecraft:blaze_rod'},'result':{'id':N(n),'count':1}})
    nm(f'item.{M}.giant_bristle','Волос Исполина','Bristle of the Colossus');nm(f'omen.{M}.colossus','НОЧЬ ИСПОЛИНА','NIGHT OF THE COLOSSUS');nm(f'omen.{M}.colossus.hint','В тумане кто-то идёт. Видишь тень на земле - беги. Где он ступил, ищи волос.','Someone walks in the fog. If you see a shadow on the ground, run. Where it trod, look for a bristle.')
    import skynoise;skynoise.go();json.dump({'texture':{'blur':True,'clamp':False}},open(O+'sky_noise.png.mcmeta','w'))
    for k,r,e in(('','Облака','Clouds'),('.0','рисованные','painted'),('.1','живые, быстрые','alive, fast'),('.2','живые','alive'),('.3','живые, лучшие','alive, finest')):nm('menu.arachnophobia.clouds'+k,r,e)
    for k,r,e in(('','Боссбары','Boss bars'),('.near','ближе %s м','within %s m'),('.off','выкл','off')):nm('menu.arachnophobia.bars'+k,r,e)
    nm('menu.arachnophobia.sky','Своё небо и облака','Painted sky and clouds')
if __name__=='__main__':
    RU.clear();EN.clear();go()
    for f,L in(('ru_ru',RU),('en_us',EN)):
        p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
    print('sky')
