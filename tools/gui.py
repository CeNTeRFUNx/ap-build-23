import os,sys,json;from lib import *;import t3,more as MO,custom as CU
from PIL import ImageDraw,ImageFont,ImageFilter
A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';G=A_+'textures/gui/'
for d in('bossbar','menu'):os.makedirs(G+d,exist_ok=True)
import eng;LAST=[None];_r=eng.View.render
def _rr(s,*a,**k):LAST[0]=s;return _r(s,*a,**k)
eng.View.render=_rr
def cut(n,W,H,gain=1.3,**k):
    im=np.asarray(t3.studio(n,W,H,**k)).astype(np.float32)[...,:3];z=LAST[0].z;al=cv2.resize((z>0).astype(np.float32),(W,H),interpolation=cv2.INTER_AREA);return np.clip(im*gain,0,255),al
def save(p,rgb,a):Image.fromarray(np.dstack([np.clip(rgb,0,255),np.clip(a*255,0,255)]).astype(np.uint8)).save(p)
def nz(h,w,s,sd):return noise(h,w,s,sd)
# ---------------- boss bars
ACC=dict(broodmother=(196,20,24),twin=(170,40,170),abyss=(40,190,220),boneking=(220,120,40),hive=(214,140,30),skullback=(180,40,26),colossus=(130,160,60),reaper=(170,16,24),thousand=(255,80,30),leviathan=(60,220,190),sleeper=(110,220,255),voidmother=(214,80,255))
def bar(n):
    K=4;W,H=512*K,96*K;pal=[np.array(x,float) for x in {**__import__('tex').PAL,**CU.PAL,**MO.PAL}[n]];acc=np.array(ACC[n],float);tier=3 if n in('leviathan','sleeper','voidmother') else 2 if n in('broodmother','twin','abyss','boneking') else 1
    base=np.clip(pal[0]*1.0+18,0,255);dk=pal[1]*.8+6;lt=np.clip(pal[2]*1.05,0,255)
    if n=='boneking' or n=='skullback':base,lt,dk=np.array([172,154,120.]),np.array([232,218,186.]),np.array([52,38,28.])
    im=Image.new('RGBA',(W,H));d=ImageDraw.Draw(im);t=lambda c,a=255:tuple(int(x) for x in c)+(a,)
    def taper(P,w0,w1,c,hl=True):
        P=[np.array(p,float)*K for p in P];C=PI(np.linspace(0,1,len(P)),np.array(P));N=70;S=C(np.linspace(0,1,N));T=np.gradient(S,axis=0);T/=np.linalg.norm(T,axis=1)[:,None]+1e-9;Q=np.stack([-T[:,1],T[:,0]],1);w=(np.linspace(w0,w1,N)*K/2)[:,None]
        for g,cc in((1.35,t(np.array(c)*.18)),(1.,t(c))):d.polygon([tuple(p) for p in S+Q*(w*g+K*(g>1))]+[tuple(p) for p in (S-Q*(w*g+K*(g>1)))[::-1]],fill=cc)
        if hl:d.line([tuple(p) for p in S-Q*w*.38],fill=t(np.clip(np.array(c)*1.5+20,0,255),170),width=max(1,int(K*.8)))
    y0,y1=41,57
    # legs gripping the trough
    L=dict(leviathan=5,voidmother=6,twin=6).get(n,4)
    for sd in(-1,1):
        for i in range(L if tier>1 else 3):
            x=256+sd*(196-i*(30 if tier>1 else 38));kx=x+sd*(20+5*i%9);top=14+5*(i%3) if i%2==0 else 80-5*(i%3);end=y1+3 if i%2==0 else y0-3
            taper([(x-sd*14,48),(kx,top),(x+sd*2,end)],5.2,1.0,base if i%2 else base*.8)
    # trough
    f=lambda b,r,c:d.rounded_rectangle([b[0]*K,b[1]*K,b[2]*K,b[3]*K],r*K,fill=c)
    f((50,34,462,64),9,t(dk*.4));f((52,36,460,62),8,t(base));f((53,37,459,49),7,t(np.clip(lt*.92,0,255)));f((55,39,457,60),6,t(base*.72));f((61,y0-2,451,y1+2),5,t(dk*.35));f((64,y0,448,y1),4,(0,0,0,0))
    im2=Image.new('RGBA',(W,H));hole=ImageDraw.Draw(im2);arr=np.array(im);yy,xx=np.mgrid[0:H,0:W]/K;inside=(xx>64)&(xx<448)&(yy>y0)&(yy<y1);arr[inside]=0
    glass=np.zeros_like(arr);m=inside&(yy<y0+4);glass[m]=(255,255,255,46);seg=inside&(np.abs(((xx-64)/(384/ (10 if tier>1 else 5)))%1-.0)<.006*1.6);glass[seg]=(8,4,4,190);arr=np.where(inside[...,None],glass,arr);im=Image.fromarray(arr.astype(np.uint8));d=ImageDraw.Draw(im)
    # end ornaments
    for sd in(-1,1):
        X=lambda x:256+sd*x
        if n in('boneking','skullback'):
            for a,b_ in((-16,-26),(0,-34),(14,26)):taper([(X(200),48+a*.3),(X(222),48+a),(X(236),48+b_)],10,1,lt*.95)
            d.ellipse([(X(208)-11)*K,37*K,(X(208)+11)*K,60*K],fill=t(lt),outline=t(dk),width=K)
            for q in(-4,4):d.ellipse([(X(208)+q-3)*K,44*K,(X(208)+q+3)*K,51*K],fill=t(dk*.4))
        elif n in('voidmother','sleeper'):
            for k,(a,l) in enumerate(((-62,30),(-30,38),(0,46),(30,38),(62,28))):
                an=np.radians(a);o=np.array([X(202),48.]);dr=np.array([sd*np.cos(an),np.sin(an)]);q=np.array([-dr[1],dr[0]]);e=o+dr*l;P=[o-q*3.5,o+dr*l*.7-q*4.5,e,o+dr*l*.7+q*4.5,o+q*3.5];d.polygon([tuple(p*K) for p in P],fill=t(acc*.55),outline=t(acc*.2),width=K//2);d.polygon([tuple(p*K) for p in(P[0],P[1],P[2],o+dr*l*.7)],fill=t(np.clip(acc*1.05+30,0,255)))
        elif n in('leviathan','abyss'):
            for a in(-50,-25,0,25,50):an=np.radians(a);taper([(X(198),48),(X(198+20*np.cos(an)),48+26*np.sin(an)),(X(198+44*np.cos(an)),48+34*np.sin(an)+(5 if a>=0 else -5))],8,1,base*(1-.1*(a==0)))
            d.ellipse([(X(202)-7)*K,41*K,(X(202)+7)*K,55*K],fill=t(acc),outline=t(dk*.3),width=K)
        else:
            for a in(-1,1):taper([(X(196),48+a*6),(X(222),48+a*19),(X(244),48+a*4)],9,1,base);taper([(X(200),48+a*3),(X(214),48+a*9),(X(228),48+a*2)],5,1,lt*.8)
            d.ellipse([(X(204)-8)*K,40*K,(X(204)+8)*K,56*K],fill=t(acc*.9),outline=t(dk*.3),width=K);d.ellipse([(X(204)-4)*K,43*K,(X(204)+1)*K,48*K],fill=t(np.clip(acc+90,0,255)))
    if n in('hive','thousand'):
        r=np.random.default_rng(3)
        for i in range(30):
            x=r.uniform(70,442);y=r.choice([37.5,60.5]);q=r.uniform(1.4,3.2);d.ellipse([(x-q)*K,(y-q)*K,(x+q)*K,(y+q)*K],fill=t(dk*.3) if n=='hive' else t(acc),outline=t(dk*.2),width=max(1,K//2))
    # crest: portrait of the owner
    if tier>1:
        R_=23 if tier==3 else 20;cy=22
        for a in range(-3,4):an=np.radians(a*27);taper([(256+np.sin(an)*R_*.7,cy-np.cos(an)*R_*.7),(256+np.sin(an)*R_*1.15,cy-np.cos(an)*R_*1.1),(256+np.sin(an*1.05)*R_*(1.45+.12*(a%2)),cy-np.cos(an)*R_*1.0-R_*.0-abs(3-abs(a))*1.2)],6,1,lt*.85 if a%2==0 else base)
        d.ellipse([(256-R_-3)*K,(cy-R_-3)*K,(256+R_+3)*K,(cy+R_+3)*K],fill=t(dk*.3));d.ellipse([(256-R_-1.5)*K,(cy-R_-1.5)*K,(256+R_+1.5)*K,(cy+R_+1.5)*K],fill=t(lt*.85));d.ellipse([(256-R_)*K,(cy-R_)*K,(256+R_)*K,(cy+R_)*K],fill=t(acc*.16))
        q=2*R_*K;rgb,al=cut(n,q,q,2.1,zoom=1.55);m=np.hypot(*(np.mgrid[0:q,0:q]-q/2))<R_*K-K;P=np.array(im);y=int(cy*K-q/2);x=int(256*K-q/2);y_=max(0,y);s=y_-y;sub=P[y_:y+q,x:x+q,:3].astype(float);k=(al*m)[s:,:,None];P[y_:y+q,x:x+q,:3]=sub*(1-k)+rgb[s:]*k;im=Image.fromarray(P)
    fr=np.asarray(im.resize((512,96),Image.LANCZOS)).astype(np.float32);g=nz(96,512,1.2,5)[...,None]*5;fr[...,:3]=np.clip(fr[...,:3]+g*(fr[...,3:]>200),0,255)
    # fill
    y,x=np.mgrid[0:96,0:512].astype(np.float32);v=(y-y0)/(y1-y0);c=lerp(acc*.95,acc*.30,np.clip(v,0,1));c=lerp(c,np.clip(acc*1.1+95,0,255),np.exp(-((v-.22)/.13)**2)*.75);c=lerp(c,acc*.22,ridge(96,512,7,len(n),.10,(1,2.))*.6);c=c*(1+.10*nz(96,512,3,9)[...,None]);a=((x>=64)&(x<448)&(y>=y0)&(y<y1)).astype(np.float32)*255
    Image.fromarray(np.vstack([fr,np.dstack([np.clip(c,0,255),a])]).astype(np.uint8)).save(G+f'bossbar/{n}.png')
def web(d,cx,cy,r,a0,a1,n,rings,seed,c,w):
    R=np.random.default_rng(seed);A=np.linspace(a0,a1,n)+R.normal(size=n)*.03;L=r*R.uniform(.8,1.1,n)
    for a,l in zip(A,L):d.line([(cx,cy),(cx+np.cos(a)*l,cy+np.sin(a)*l)],fill=c,width=w)
    for k in range(1,rings+1):
        q=(k/rings)**1.15
        for i in range(n-1):
            if R.uniform()<.10:continue
            p0=np.array([cx+np.cos(A[i])*L[i]*q,cy+np.sin(A[i])*L[i]*q]);p1=np.array([cx+np.cos(A[i+1])*L[i+1]*q,cy+np.sin(A[i+1])*L[i+1]*q]);m=(p0+p1)/2;m=m+(np.array([cx,cy])-m)*.10;d.line([tuple(p0+(m-p0)*u*2*(1-u)+(p1-p0)*u*u) if 0 else tuple((1-u)**2*p0+2*u*(1-u)*m+u*u*p1) for u in np.linspace(0,1,7)],fill=c,width=w)
def menu():
    W,H=1920,1080;y,x=np.mgrid[0:H,0:W].astype(np.float32);r=np.hypot((x-W*.70)/W*1.25,(y-H*.46)/H);n1=nz(H,W,60,1);n2=nz(H,W,14,2);n3=nz(H,W,3,3)
    c=lerp((8,9,12),(96,118,112),np.exp(-(r/.34)**2)*(1+.15*n1));c=lerp(c,(190,196,160),np.exp(-(r/.12)**2)*.75)
    g,al=cut('sleeper',1500,1050,1.,zoom=1.15);sil=np.zeros((H,W),np.float32);X,Y=560,60;h=min(1050,H-Y);w=min(1500,W-X);sil[Y:Y+h,X:X+w]=al[:h,:w];sil=cv2.GaussianBlur(sil,(0,0),2.2);c=lerp(c,(15,20,22),sil*.93)
    if True:lit=np.zeros((H,W,3),np.float32);lit[Y:Y+h,X:X+w]=g[:h,:w];c=c+cv2.GaussianBlur(lit,(0,0),1.2)*.10
    im=Image.fromarray(np.clip(c,0,255).astype(np.uint8));d=ImageDraw.Draw(im,'RGBA')
    for q in((1290,250,520,0,2*np.pi,19,12,2),(1720,60,460,.9,3.4,11,10,5)):web(d,*q[:6],q[6],q[7],(206,214,204,62),2)
    c=np.asarray(im).astype(np.float32)
    def rock(sc,sd,top,bot,amp,col,k,haze):
        nonlocal c
        e=noise(1,W,sc,sd)[0]*amp;sp=np.maximum(0,noise(1,W,sc*.28,sd+7)[0]-.6)**1.3*amp*2.6;e2=noise(1,W,sc,sd+1)[0]*amp;sp2=np.maximum(0,noise(1,W,sc*.25,sd+8)[0]-.7)**1.3*amp*2.2;T_=H*top+e+sp+18*n2[200];B_=H*bot+e2-sp2+18*n2[700];m=np.clip((T_[None]-y)/5,0,1)+np.clip((y-B_[None])/5,0,1);m=np.clip(m,0,1)
        t=np.array(col,float)[None,None]*(1+.22*n2+.14*n3-.10*n1)[...,None];edge=np.exp(-np.minimum(np.abs(T_[None]-y),np.abs(y-B_[None]))/26)*np.exp(-(r/.5)**2);t=t+np.array([120,140,120])*edge[...,None]*haze;c=lerp(c,t,m)
    rock(70,11,.10,.86,46,(30,36,38),0,.55)
    im=Image.fromarray(np.clip(c,0,255).astype(np.uint8));d=ImageDraw.Draw(im,'RGBA');R=np.random.default_rng(5)
    for i in range(13): # cocoons
        x0=R.uniform(760,1900);l=R.uniform(130,430);s=R.uniform(16,34);d.line([(x0,0),(x0+4,l)],fill=(150,156,146,150),width=2);d.ellipse([x0-s*.55,l,x0+s*.62,l+s*2.7],fill=(74,78,72,255));d.ellipse([x0-s*.40,l+6,x0+s*.15,l+s*2.2],fill=(110,114,102,255))
        for j in range(8):yy=l+s*2.7*(j+.5)/8;d.arc([x0-s*.55,yy-8,x0+s*.62,yy+8],10,170,fill=(146,150,138,160),width=2)
    c=np.asarray(im).astype(np.float32);rock(46,31,.05,.93,40,(15,18,20),0,.30)
    left=np.clip(1-x/(W*.52),0,1);c=lerp(c,(5,5,7),left**.8*.80);v=np.clip(np.hypot((x/W-.5)*1.15,(y/H-.5)*1.1)*1.35-.42,0,1);c=lerp(c,(2,2,4),v*1.2);c+=n3[...,None]*1.6
    Image.fromarray(np.clip(c,0,255).astype(np.uint8)).resize((1600,900),Image.LANCZOS).save(G+'menu/back.png')
    # foreground
    im=Image.new('RGBA',(W,H),(176,178,168,0));d=ImageDraw.Draw(im,'RGBA');web(d,W+20,-20,760,1.75,3.0,10,11,21,(196,200,190,120),3);web(d,-20,H+20,520,-1.5,-.05,9,8,22,(196,200,190,110),3);web(d,-10,-10,360,.05,1.5,8,7,24,(196,200,190,120),2)
    a=np.asarray(im).astype(np.float32);rgb,al=a[...,:3],a[...,3]/255;e=noise(1,W,60,41)[0];sp=np.maximum(0,noise(1,W,16,43)[0]-.5)**1.4;xx=np.abs(np.linspace(-1,1,W));T_=-30+150*xx**4+22*e+70*sp*xx;B_=H+26-170*xx**3.2-20*noise(1,W,60,42)[0]-60*np.maximum(0,noise(1,W,15,44)[0]-.7)*xx;m=np.clip(np.clip((T_[None]-y)/3,0,1)+np.clip((y-B_[None])/3,0,1),0,1);rk=np.array([9,10,12.])[None,None]*(1+.35*n2+.2*n3)[...,None];rgb=rgb*(1-m[...,None])+rk*m[...,None];al=np.maximum(al,m)
    o=np.dstack([np.clip(rgb,0,255),al*255]).astype(np.uint8);Image.fromarray(o).resize((1600,900),Image.LANCZOS).save(G+'menu/front.png')
    # somebody on a thread
    rgb,al=cut('nightmare',1024,1024,1.6,az=0,el=64,zoom=1.05);rgb=rgb[::-1];al=al[::-1];save('/tmp/h.png',rgb,al);Image.open('/tmp/h.png').resize((512,512),Image.LANCZOS).save(G+'menu/hanger.png')
    # eyes in the dark
    E=np.zeros((128,256,3),np.float32);a=np.zeros((128,256),np.float32);yy,xx=np.mgrid[0:128,0:256].astype(np.float32)
    for ex,ey,s in((104,62,11),(152,62,11),(84,44,6),(172,44,6),(118,38,5),(138,38,5),(72,66,5),(184,66,5)):
        q=np.hypot(xx-ex,(yy-ey)*1.1)/s;a=np.maximum(a,np.clip(1.25-q,0,1)*4);a=np.maximum(a,np.exp(-(q/2.4)**2)*.45);E+=np.array([255,46,14])*np.exp(-(q/1.0)**2)[...,None]+np.array([255,190,120])*np.exp(-(np.hypot(xx-ex+s*.3,yy-ey+s*.35)/(s*.28))**2)[...,None]+np.array([120,8,2])*np.exp(-(q/2.2)**2)[...,None]
    save(G+'menu/eyes.png',E,np.clip(a,0,1))
    # logo
    fp='/usr/share/fonts/truetype/google-fonts/ofl/';cand=[p for k in('eater','metalmania','newrocker','butcherman','pirataone','grenzegotisch','imfell') for p in sorted(__import__('glob').glob(fp+k+'*/*.ttf'))];F=cand[0] if cand else '/usr/share/fonts/truetype/liberation/LiberationSerif-Bold.ttf';print(F)
    W2,H2=1536,384;s=250
    while True:
        f=ImageFont.truetype(F,s);b=f.getbbox('ARACHNOPHOBIA')
        if b[2]-b[0]<W2-150:break
        s-=4
    m=Image.new('L',(W2,H2));d=ImageDraw.Draw(m);x0=(W2-(b[2]-b[0]))//2-b[0];yb=(H2-(b[3]-b[1]))//2-b[1];d.text((x0,yb),'ARACHNOPHOBIA',font=f,fill=255);M=np.asarray(m).astype(np.float32)/255;R=np.random.default_rng(4);ys,xs=np.where(M>.9)
    leg=Image.new('L',(W2,H2));d=ImageDraw.Draw(leg)
    for i in range(46): # thin legs growing from the letters
        k=R.integers(len(ys));px,py=float(xs[k]),float(ys[k]);dy=-1 if py<H2/2 else 1;dx=R.uniform(-1,1);l=R.uniform(26,62);p1=(px+dx*l*.6,py+dy*l);p2=(p1[0]+dx*l*.55,p1[1]-dy*l*.05);p3=(p2[0]+dx*l*.25,p2[1]+dy*l*.8 if R.uniform()<.4 else p2[1]-dy*l*.7)
        for a_,b_,w_ in(((px,py),p1,5),(p1,p2,4),(p2,p3,2)):d.line([a_,b_],fill=255,width=w_)
    Lg=np.asarray(leg.filter(ImageFilter.GaussianBlur(.6))).astype(np.float32)/255;y,x=np.mgrid[0:H2,0:W2].astype(np.float32);n=nz(H2,W2,5,3);v=(y-H2*.25)/(H2*.5);c=lerp((236,226,206),(150,26,22),np.clip(v*1.05+.16*n,0,1));c=lerp(c,(40,8,8),ridge(H2,W2,9,6,.09)*.75*np.clip(M,0,1));gy=cv2.Sobel(cv2.GaussianBlur(M,(0,0),3),cv2.CV_32F,0,1);c=c*(1+np.clip(gy*.10,-.5,.6))[...,None];al=np.maximum(M,Lg*.95);c=lerp(c,(150,60,50),np.clip(Lg-M,0,1));sh=cv2.GaussianBlur(al,(0,0),9);o=np.clip(al+sh*.85*(1-al),0,1);c=c*(al/np.maximum(o,1e-3))[...,None];web_=Image.new('RGBA',(W2,H2));dd=ImageDraw.Draw(web_);web(dd,60,40,330,.1,1.5,8,7,3,(220,220,210,120),2);web(dd,W2-60,40,330,1.65,3.05,8,7,4,(220,220,210,120),2);w_=np.asarray(web_).astype(np.float32);k=(w_[...,3]/255)*(1-al);c=c*(1-k[...,None])+w_[...,:3]*k[...,None];o=np.maximum(o,k)
    save('/tmp/l.png',c,o);Image.open('/tmp/l.png').resize((1152,288),Image.LANCZOS).save(G+'menu/logo.png')
    # button strip 420x48 normal, 48..96 glowing
    H3,W3=48,420;o=[]
    for hot in(0,1):
        y,x=np.mgrid[0:H3,0:W3].astype(np.float32);e0=noise(1,W3,9,3)[0]*1.8+noise(1,W3,2,4)[0]*.8;e1=noise(1,W3,9,5)[0]*1.8+noise(1,W3,2,6)[0]*.8;er=noise(1,H3,5,8)[0]*5+noise(1,H3,1.5,9)[0]*3;a=np.clip(y-(6+e0)[None],0,1)*np.clip((H3-7+e1)[None]-y,0,1)*np.clip(((W3-16+er)[:,None]-x)/2,0,1)*np.clip(x-3,0,1);fib=noise(H3,W3,1.,7,(.7,9));b_=lerp((34,26,26),(17,14,16),np.clip(x/W3+.12*fib,0,1))
        if hot:b_=lerp((122,20,16),(34,12,12),np.clip(x/W3*1.25+.10*fib,0,1))
        ed=np.clip(1-np.minimum(np.minimum(y-6-e0[None],H3-7+e1[None]-y),40)/2.4,0,1);b_=lerp(b_,(176,164,146) if not hot else (255,150,104),ed*(.55+.2*fib));b_=b_+fib[...,None]*3.2;sp=np.zeros((H3,W3),np.float32)
        im=Image.new('L',(W3*3,H3*3));d=ImageDraw.Draw(im);d.ellipse([24,60,48,84],fill=255);d.ellipse([34,50,46,64],fill=255)
        for i in range(4):
            for sd in(-1,1):yy=70+(i-1.5)*5;d.line([(36,yy),(36+sd*20,yy-10+i*5),(36+sd*28,yy+(i-1.2)*13)],fill=255,width=3)
        sp=np.asarray(im.resize((W3,H3),Image.LANCZOS)).astype(np.float32)/255;b_=lerp(b_,(196,30,22) if not hot else (255,214,170),sp);o.append(np.dstack([np.clip(b_,0,255),np.maximum(a*(.86+.06*hot),sp)*255]))
    Image.fromarray(np.vstack(o).astype(np.uint8)).save(G+'menu/button.png')
def face(n,i,eye,look,fov,ch=1.1,**k):
    b=B(n);p=b['p'];v=Sc(900,900,np.array(eye,float),np.array(look,float),fov);v.spider(b,pose(b,feet=THREAT(b,.9),chel=ch,palp=.9,pitch=-.12,**k),X(n),glow=2.)
    s=1.5;im=v.render([dict(pos=(-1.6,2.6,4.2),at=(0,.4,.5),col=(1,.90,.78),pow=9.,rad=2.,sfov=60),dict(pos=(1.4,-.5,3.4),at=(0,.5,.6),col=(1,.18,.10),pow=5.,rad=2.,sh=False),dict(pos=(2.4,2.2,-1.),at=(0,.4,0),col=(.5,.65,1),pow=5.,rad=2.,sh=False)],amb=(.20,.20,.24),fogc=(0,0,0),fog=.05,expo=1.35,aor=.10,steps=0,vig=.0,grain=2.);a=cv2.resize((v.z>0).astype(np.float32),(900,900),interpolation=cv2.INTER_AREA);rgb=np.asarray(im).astype(np.float32)[...,:3]
    y,x=np.mgrid[0:900,0:900]/899.;e=np.clip((.5-np.maximum(np.abs(x-.5),np.abs(y-.5)))*9,0,1);save(f'/tmp/s{i}.png',rgb*1.25,a*e);Image.open(f'/tmp/s{i}.png').resize((768,768),Image.LANCZOS).save(G+f'scare{i}.png')
def small():
    y,x=np.mgrid[0:270,0:480].astype(np.float32);r=np.hypot((x/479-.5)*1.05,(y/269-.5)*1.0)*2;n=nz(270,480,12,3);v=ridge(270,480,16,5,.07)*np.clip(r-.55,0,1)*1.4;a=np.clip((r-.45+.06*n)*1.15,0,1)**1.5;save(G+'vignette.png',lerp((10,2,3),(120,8,6),v),np.clip(a+v*.5,0,1))
    im=Image.new('RGBA',(512,512),(220,222,214,0));d=ImageDraw.Draw(im);web(d,-6,-6,500,.02,1.55,10,11,3,(220,222,214,150),2);im.save(G+'web_corner.png')
    rgb,al=cut('broodmother',512,512,1.5,zoom=1.15);yy,xx=np.mgrid[0:512,0:512]/511.;bg=lerp((70,10,12),(8,4,6),np.hypot(xx-.5,yy-.45)*1.7);Image.fromarray(np.clip(lerp(bg,rgb,al),0,255).astype(np.uint8)).resize((128,128),Image.LANCZOS).save(A_+'icon.png')
if __name__=='__main__':
    w=sys.argv[1:] or ['menu','face','small']
    if 'bar' in w:
        for n in ACC:bar(n)
        P=[Image.open(G+f'bossbar/{n}.png') for n in ACC];S_=Image.new('RGB',(1536+40,4*118),(58,74,60))
        for i,(n,p) in enumerate(zip(ACC,P)):q=Image.new('RGBA',(512,96));fl=p.crop((0,96,512,192));q.paste(fl.crop((0,0,330,96)),(0,0));q=Image.alpha_composite(q,p.crop((0,0,512,96)));S_.paste(q,(8+i%3*520,12+i//3*116),q)
        S_.save('/tmp/bars.png')
    if 'menu' in w:menu()
    if 'face' in w:
        face('thousand',0,(0.15,.62,2.35),(0,.52,.45),44);face('broodmother',1,(0,.95,2.7),(0,.72,.6),46);face('nightmare',2,(-.2,1.0,2.4),(0,.85,.5),42);face('voidmother',3,(.3,1.2,3.4),(0,1.1,.7),48)
        S_=Image.new('RGB',(1536,384),(0,0,0))
        for i in range(4):p=Image.open(G+f'scare{i}.png').resize((384,384));S_.paste(p,(i*384,0),p)
        S_.save('/tmp/faces.png')
    if 'small' in w:small()
