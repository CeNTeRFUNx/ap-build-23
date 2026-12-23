import numpy as np,cv2
S=1024
def noise(h,w,sc,seed,ax=(1,1)):
    r=np.random.default_rng(seed);n=cv2.GaussianBlur(r.normal(size=(h,w)).astype(np.float32),(0,0),sigmaX=max(.3,sc*ax[1]),sigmaY=max(.3,sc*ax[0]),borderType=cv2.BORDER_REFLECT);return (n-n.mean())/n.std()
def ridge(h,w,sc,seed,wd=.10,ax=(1,1)):return np.exp(-(noise(h,w,sc,seed,ax)/wd)**2)
def lerp(a,b,t):t=np.clip(t,0,1)[...,None];return np.asarray(a,float)*(1-t)+np.asarray(b,float)*t
def g1(x,m,s):return np.exp(-((x-m)/s)**2)
PAL={
'spiderling':((132,96,62),(48,28,18),(206,172,126),(148,112,76),(58,36,22),(196,168,134),(24,6,6),(56,28,16)),
'stalker':((92,70,52),(24,16,12),(164,136,102),(88,66,48),(30,20,14),(138,112,84),(210,150,50),(30,14,10)),
'widow':((17,15,18),(3,3,4),(54,48,58),(18,15,17),(5,4,5),(36,30,36),(110,6,6),(30,9,8)),
'tarantula':((62,42,34),(17,11,10),(134,92,66),(52,36,30),(150,72,30),(126,86,60),(26,10,8),(20,10,9)),
'jumper':((56,52,54),(12,10,12),(168,160,150),(62,56,56),(18,15,17),(176,168,160),(20,120,96),(34,17,14)),
'weaver':((116,88,40),(32,20,8),(222,190,92),(108,78,36),(30,17,8),(170,140,84),(18,10,8),(44,20,10)),
'nightmare':((104,92,90),(16,9,12),(176,160,150),(62,52,54),(14,8,10),(58,50,52),(120,8,6),(24,9,9)),
'albino':((196,174,162),(118,66,66),(234,220,208),(204,182,168),(152,96,92),(226,214,204),(200,180,170),(84,24,20)),
'colossus':((74,71,54),(22,21,16),(138,134,96),(70,63,48),(26,22,17),(108,104,72),(200,120,10),(40,29,20)),
'broodmother':((62,24,26),(12,4,7),(142,70,60),(42,18,20),(84,22,18),(120,64,54),(170,30,8),(24,10,10))}
def make(name,seed=1):
    if name=='voidmother':import voidq;return voidq.tex(2048)
    import custom as CU
    key=name;import more as MO;PAL.update(CU.PAL);PAL.update(MO.PAL);import bossx as BX;PAL.update(BX.PALX);import real as RE;PAL.update(RE.PAL);b,d,l,lb,bd,hc,ey,fg=[np.array(x,float) for x in PAL[name]];name=RE.STYLE.get(name) or MO.STYLE.get(name,CU.STYLE.get(name,name));seed=seed+sum(map(ord,key))%97
    T=np.zeros((S,S,3));A=np.full((S,S),255.);Hm=np.zeros((S,S),np.float32);Gl=np.full((S,S),.45,np.float32)
    H=512;v,u=np.mgrid[0:H,0:H]/(H-1.);cu=np.minimum(u,1-u)*2
    fine=noise(H,H,1.1,seed,(3.2,.6));mid=noise(H,H,9,seed+1);big=noise(H,H,30,seed+2);pore=noise(H,H,1.7,seed+5);wr=ridge(H,H,7,seed+21,.16,(.5,2.4));scar=lambda k,n=5:sum(g1((v-r.uniform(.15,.85))*np.cos(t)+(cu-r.uniform(.05,.55))*np.sin(t),0,.0045)*(np.hypot(v-r.uniform(.2,.8),cu-r.uniform(.1,.5))<r.uniform(.12,.3)) for r,t in((np.random.default_rng(k+i),np.random.default_rng(k+i+99).uniform(0,3)) for i in range(n)))
    gb=dict(widow=.95,nightmare=.72,broodmother=.85,albino=.80,spiderling=.55,colossus=.42,stalker=.42,weaver=.50,tarantula=.25,jumper=.28)[name]
    # carapace
    c=lerp(b,d,.34+.16*mid+.14*big);c=lerp(c,l,.16*np.clip(fine,0,2));k=cu*1.7;an=np.arctan2(k,(v-.40)*2.2);rd=np.maximum(0,np.cos(an*7))**4*np.clip(1.2-np.hypot(k*.8,(v-.4)*2),0,1)*np.clip(k*5,0,1);h=-.9*rd+.10*mid+.16*fine
    c=lerp(c,d,rd*1.2)
    plates=ridge(H,H,13,seed+31,.07);c=lerp(c,d*.6,plates*.55);h=h-plates*.8
    pit=np.clip(pore-1.25,0,1);c=lerp(c,d*.6,pit*.9);h=h-pit*.7
    if name in('stalker','spiderling','weaver'):c=lerp(c,l,g1(cu,0,.10)*.5*(v>.05))
    if name=='jumper':c=lerp(c,l,g1(v,.86,.05)*.8*(cu<.6))
    if name in('nightmare','broodmother'): # split carapace, raw flesh in the cracks
        ck=ridge(H,H,20,seed+81,.085)*(cu<.62)+g1(cu+.02*noise(H,H,6,5),0,.030)*(v>.15)*.9;ed=np.clip(ridge(H,H,20,seed+81,.20)-ck,0,1);c=lerp(c,l,ed*.35);c=lerp(c,(112,14,14),np.clip(ck,0,1)*.9);h=h-np.clip(ck,0,1)*2.2+ed*.7
    if name=='albino':c=lerp(c,(150,70,74),ridge(H,H,12,seed+9,.10)*.55);z_=g1(v,.86,.045)*np.minimum(1,g1(cu,.10,.03)+g1(cu,.24,.03));c=lerp(c,(120,44,48),z_*.75);h-=z_*1.4+ridge(H,H,4,77,.2)*z_
    if name in('colossus','stalker','nightmare','broodmother'):s_=scar(40);c=lerp(c,l*1.1,s_*.7);h+=s_*1.3
    c=lerp(c,d,np.clip((cu-.60)*3,0,.75));c=lerp(c,d*.7,np.clip(h*-.5,0,.6));T[:H,:H]=c;Hm[:H,:H]=h;Gl[:H,:H]=np.clip(gb+.12*mid*.6-pit*.3-.12*np.clip(fine,0,1),.05,1)
    # abdomen
    a=lerp(b,d,.30+.17*mid+.17*big);a=lerp(a,l,.18*np.clip(fine,0,2));ap=np.clip(pore-1.2,0,1);h=.10*fine-.55*wr-ap*.6+.18*mid;a=lerp(a,d*.7,wr*.35+ap*.6)
    for ps,pw in((.30,.11),(.45,.13),(.60,.11)):q=g1(v,ps,.022)*g1(cu,pw*2,.030);a=lerp(a,d*.4,q*.9);h-=q*1.2
    if name=='widow':
        h=.05*fine-ap*.25;a=lerp(b,d,.35+.2*big);hg=(np.abs(u-.5)<(.018+.110*np.abs(v-.52)/.17))*(np.abs(v-.52)<.17);hg=cv2.GaussianBlur(hg.astype(np.float32),(0,0),2.2);a=lerp(a,(196,10,6),hg*1.1)
        for q in(.30,.48,.66,.82):m=g1(cu,0,.10)*g1(v+.02*noise(H,H,8,int(q*99)),q,.03);a=lerp(a,(176,10,6),np.clip(m*1.8-.4,0,.95))
    elif name=='weaver':
        ed=.36*(1-.75*v)*(1+.35*np.sin(v*38))+.012*mid;f=cv2.GaussianBlur((cu<ed).astype(np.float32),(0,0),2.5);a=lerp(a,d,f*.85);a=lerp(a,l,g1(cu,ed,.020)*.95);a=lerp(a,l,g1(cu,0,.045)*np.abs(np.sin(v*24+mid*.3))*.85);a=lerp(a,(120,36,16),f*np.clip(big,0,1)*.5)
    elif name in('stalker','spiderling','jumper'):
        ch=np.sin((v+cu*.55+.012*mid)*34);a=lerp(a,l,np.clip(ch-.35,0,1)*1.2*(cu<.6)*np.clip(v*4,0,1));a=lerp(a,d,g1(cu,0,.07)*.8);a=lerp(a,d*.7,np.clip(-ch-.5,0,1)*(cu<.6))
    elif name=='tarantula':a=lerp(a,(148,64,28),np.clip(noise(H,H,1.4,8,(4,.6))-.8,0,1)*.7);bald=np.exp(-(((v-.72)/.12)**2+(cu/.2)**2));a=lerp(a,(96,60,54),bald*.8)
    elif name=='albino':
        vs=ridge(H,H,16,seed+9,.075)+.6*ridge(H,H,7,seed+12,.07);a=lerp(a,(146,52,66),vs*.75);h+=vs*.9;a=lerp(a,(150,66,70),g1(cu,0,.10)*.6);a=lerp(a,(110,44,40),np.clip(noise(H,H,6,71)-1.5,0,1))
    elif name=='nightmare':
        vs=ridge(H,H,12,seed+9,.09);a=lerp(a,(58,8,16),vs*.85);h+=vs*.7;a=lerp(a,l,np.clip(np.sin(v*np.pi*18),0,1)*.45);a=lerp(a,(80,18,20),np.clip(noise(H,H,7,72)-1.1,0,1)*.85)
    elif name=='colossus':ms=np.clip(big*.7+mid*.45-.2,0,1)*(cu<.65);a=lerp(a,(62,82,36),ms*.85);h+=ms*(.4+.5*noise(H,H,2.2,8));li=np.clip(noise(H,H,5,77)-1.35,0,1);a=lerp(a,(168,160,132),li);h+=li*.8;s_=scar(60,8);a=lerp(a,(120,70,60),s_*.8);h-=s_*1.5
    elif name=='broodmother':
        a=lerp(a,(176,78,62),np.clip(mid*.4+.1,0,.55)*(cu>.2));vs=ridge(H,H,17,seed+9,.085)+.6*ridge(H,H,8,seed+13,.08);a=lerp(a,(30,3,14),vs*.95);h+=vs*1.1;a=lerp(a,(226,150,110),np.clip(noise(H,H,6,55)-1.2,0,1)*.5);a=lerp(a,d,g1(cu,0,.14)*.65)
    a=lerp(a,d,np.clip((cu-.72)*2,0,.45)*(name!='widow'));a=lerp(a,d*.6,np.clip(h*-.45,0,.6));T[:H,H:]=a;Hm[:H,H:]=h;Gl[:H,H:]=np.clip(gb+.10*mid-ap*.3-.1*np.clip(fine,0,1)+(.1 if name in('broodmother','albino') else 0),.05,1)
    # legs
    h_,w=384,768;vv,uu=np.mgrid[0:h_,0:w]/np.array([h_-1.,w-1.])[:,None,None];fn=noise(h_,w,1.0,seed+4,(3.4,.6));md=noise(h_,w,8,seed+3);po=np.clip(noise(h_,w,1.8,seed+44)-1.3,0,1)
    g=lerp(lb,d,.24+.16*md-.12*np.cos(2*np.pi*uu));g=lerp(g,l,.15*np.clip(fn,0,2));h=.16*fn-.7*po+.1*md-.5*g1(np.abs(np.sin(uu*np.pi*3)),0,.10)
    if name=='tarantula':
        for q in(.42,.72,.92):g=lerp(g,(186,84,30),g1(vv,q+.006*md,.017)*.95)
    elif name in('stalker','spiderling','weaver','jumper','colossus','broodmother'):
        band=np.clip(np.sin(vv*np.pi*15)*2-.4+.45*noise(h_,w,4,6),0,1);g=lerp(g,bd,band*(.85 if name!='broodmother' else .5))
        if name=='weaver':g=lerp(g,(150,48,16),g1(vv,.3,.10)*.7)
    elif name=='albino':g=lerp(g,bd,(g1(vv,.42,.03)+g1(vv,.72,.03)+np.clip((vv-.9)*8,0,1))*.8);r_=ridge(h_,w,9,5,.07);g=lerp(g,(150,60,70),r_*.6);h+=r_*.6
    elif name=='nightmare':g=lerp(g,(122,104,98),np.clip(.55-vv,0,.5)*.9);r_=ridge(h_,w,9,5,.09,(2.4,.7));g=lerp(g,(46,6,12),r_*.7);h+=r_*.7;g=lerp(g,d*.5,np.clip((vv-.86)*7,0,.9))
    if name=='colossus':m_=np.clip(noise(h_,w,12,15)-.5,0,1);g=lerp(g,(60,80,36),m_*.7);h+=m_*.5*noise(h_,w,1.8,3)
    crk=ridge(h_,w,10,seed+61,.05);g=lerp(g,d*.5,crk*.5);h-=crk*.6
    for q in(.12,.42,.72):g=lerp(g,d*.45,g1(vv,q,.012)*.85);h-=g1(vv,q,.008)*1.2
    g=lerp(g,d*.6,po*.8);T[512:896,:768]=g;Hm[512:896,:768]=h;Gl[512:896,:768]=np.clip(gb*.95+.1*md-po*.3,.05,1)
    # eyes: u round, v front->back
    y,x=np.mgrid[0:256,0:128]/np.array([255.,127.])[:,None,None];hl=g1(y,.20,.050)*g1(np.minimum(np.abs(x-.10),1-np.abs(x-.10)),0,.085);hl2=g1(y,.33,.03)*g1(x,.58,.10)*.35
    e=lerp(np.array([5,3,4.]),ey*.55,g1(y,.0,.30)*.55);e=lerp(e,(4,3,4),(y>.42)*1.);T[512:768,768:896]=lerp(e,(235,240,245),hl+hl2)
    fy,fx=np.mgrid[0:256,0:128]/np.array([255.,127.])[:,None,None];fl=lerp((112,22,24),(48,5,10),.45+.35*noise(256,128,9,31));fv=ridge(256,128,10,32,.10)+.6*ridge(256,128,5,33,.09);fl=lerp(fl,(176,60,52),np.clip(noise(256,128,4,34)-.8,0,1)*.7);fl=lerp(fl,(30,0,8),fv*.8);T[512:768,896:]=fl;Hm[512:768,896:]=fv*1.3+.35*noise(256,128,2.5,35);Gl[512:768,768:]=1.;Gl[512:768,896:]=.92
    # fang
    yy,xx=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];f=lerp(np.clip(fg*2.6+18,0,255),fg*.45,yy*1.3-.05);gr=np.abs(np.sin(xx*np.pi*9));f=lerp(f,fg*.4,g1(gr,0,.18)*.4)
    if name not in('widow',):f=lerp(f,(120,18,10),g1(yy,.12,.16)*.5)
    T[768:896,768:]=f+noise(128,256,1.5,4)[...,None]*4;Hm[768:896,768:]=-.6*g1(gr,0,.2)+.12*noise(128,256,1.4,5);Gl[768:896,768:]=.9
    # hair cards: 4 tufts, v = across, u = root->tip
    HA=np.zeros((128,512),np.float32);HC=np.zeros((128,512,3))
    r=np.random.default_rng(3)
    for q in range(4):
        tile=np.zeros((32*4,512*2),np.uint8);
        for i in range(9):
            y0=r.uniform(.08,.92)*128;y1=np.clip(y0+r.normal()*26,4,124);L=r.uniform(.45,1)*1000;pts=np.array([[t*L,y0+(y1-y0)*t**1.6+np.sin(t*3+i)*3] for t in np.linspace(0,1,14)]);w0=r.uniform(7,11)
            for j in range(13):cv2.line(tile,tuple(np.int32(pts[j])),tuple(np.int32(pts[j+1])),int(150+r.uniform(0,100)),max(1,int(w0*(1-j/13)**.8)),cv2.LINE_AA)
        sm=cv2.resize(tile,(512,32),interpolation=cv2.INTER_AREA).astype(np.float32);HA[q*32:q*32+32]=np.clip(sm*1.7,0,255);HC[q*32:q*32+32]=lerp(hc*.62,hc*1.2,np.linspace(0,1,512)[None]*.8+.0*sm)*(1+.12*noise(32,512,1,q,(.6,8)))[...,None]
    T[896:,:512]=HC;A[896:,:512]=np.where(HA>70,255,HA);Gl[896:,:512]=.25
    s=np.array([176,174,166])*(1+.10*noise(128,256,1.4,10,(.5,9)))[...,None];T[896:,512:768]=s;Gl[896:,512:768]=.25
    yy,xx=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];eg=lerp((206,170,116),(150,96,60),.4+.3*noise(128,256,14,3));eg=lerp(eg,(46,18,16),np.clip(g1(yy,.42,.18)*g1(xx,.5,.20)*1.2+g1(yy,.55,.09)*(np.abs(np.sin(xx*30))>.8)*g1(xx,.5,.33),0,1));eg=lerp(eg,(140,30,26),ridge(128,256,10,6,.09)*.6);T[896:,768:]=eg;Gl[896:,768:]=.95
    CU.paint(key,T,Hm,Gl,noise,lerp,ridge);MO.paint(key,T,Hm,Gl,noise,lerp,ridge);RE.paint(key,T,Hm,Gl,noise,lerp,ridge)
    if key in BX.NAMES:BX.paint(key,T,Hm,Gl,noise,lerp,ridge)
    # relief -> normal map, and cavity baked into albedo (vanilla has no normal maps)
    Hs=cv2.GaussianBlur(Hm,(0,0),.7);gx=cv2.Sobel(Hs,cv2.CV_32F,1,0,ksize=3)/8;gy=cv2.Sobel(Hs,cv2.CV_32F,0,1,ksize=3)/8;K=2.4;nx,ny=-gx*K,-gy*K
    cav=np.clip(1+.55*(Hs-cv2.GaussianBlur(Hs,(0,0),5))-.55*gy*K*.6,.45,1.5);m=np.ones((S,S),bool);m[896:]=False;m[512:768,768:896]=False;T=np.where(m[...,None],T*cav[...,None],T)
    N=np.dstack([nx*127+127.5,ny*127+127.5,np.full((S,S),255.),Gl*255]);return np.dstack([np.clip(T,0,255),A]).astype(np.uint8).copy(),np.clip(N,0,255).astype(np.uint8).copy()
