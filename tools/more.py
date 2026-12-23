import numpy as np
from mesh import *
def NEW(D):
    N={};L=lambda a,n,r=1.:[tuple(x*r for x in a)]*n
    N['duskwing']=dict(D,custom=1,ceph=(.23,.18,.28),abd=(.20,.18,.50),abdy=.06,r=.028,hair=2.0,h=.46,eyes='jump',legs=[(.62,.60,.62),(.58,.55,.58),(.54,.50,.52),(.66,.62,.66)],reach=[1.25,1.2,1.1,1.4],chel=(.06,.18),fang=.20,teeth=3)
    N['diver']=dict(D,custom=1,ceph=(.25,.13,.40),abd=(.26,.22,.62),abdy=.02,r=.044,hair=.15,h=.34,eyes='row',legs=[(.80,.78,.95),(.78,.75,.95),(.66,.62,.80),(.86,.82,1.05)],reach=[1.75,1.75,1.5,1.95],chel=(.08,.24),fang=.26,teeth=6)
    N['stinger']=dict(D,custom=1,ceph=(.34,.17,.46),abd=(.26,.18,.40),abdy=.0,r=.058,hair=.10,h=.40,eyes='cluster',barb=3,legs=[(.72,.68,.66),(.72,.68,.66),(.72,.68,.68),(.78,.74,.74)],reach=[1.45,1.48,1.45,1.6],ang=[38,72,106,142],chel=(.08,.18),fang=.14,teeth=4)
    N['bulwark']=dict(D,custom=1,ceph=(.40,.24,.36),abd=(.56,.44,.60),abdy=.10,r=.098,hair=.0,h=.40,eyes='stalk',barb=3,legs=[(.62,.58,.52),(.58,.54,.50),(.58,.54,.50),(.66,.62,.56)],reach=[1.25,1.22,1.18,1.35],chel=(.15,.30),fang=.24,teeth=5)
    N['lantern']=dict(D,custom=1,ceph=(.32,.26,.34),abd=(.30,.28,.40),abdy=.04,r=.036,hair=.25,h=.62,eyes='none',legs=[(.92,.88,.90),(.88,.84,.86),(.76,.72,.76),(.92,.88,.92)],reach=[1.6,1.6,1.4,1.75],chel=(.05,.12),fang=.10,teeth=2)
    N['harvester']=dict(D,custom=1,ceph=(.16,.14,.18),abd=(.22,.24,.24),abdy=.05,r=.018,hair=.0,h=2.15,eyes='cluster',zz=[.70,.56,.42,.28],legs=[(1.75,2.0,2.5),(1.95,2.2,2.7),(1.75,2.0,2.5),(1.85,2.1,2.6)],reach=[2.5,2.9,2.7,2.8],ang=[28,68,108,148],chel=(.04,.16),fang=.12,teeth=2)
    N['crystal']=dict(D,custom=1,ceph=(.27,.17,.32),abd=(.36,.32,.50),abdy=.12,r=.046,hair=.0,h=.46,eyes='horror',barb=3,legs=[(.80,.76,.80),(.76,.72,.76),(.68,.64,.68),(.84,.80,.84)],reach=[1.5,1.48,1.3,1.65],chel=(.09,.26),fang=.26,teeth=6)
    N['ember']=dict(D,custom=1,ceph=(.31,.19,.36),abd=(.44,.38,.52),abdy=.16,lump=.06,r=.066,hair=.0,h=.46,eyes='cluster',barb=4,legs=[(.78,.74,.72),(.74,.70,.70),(.66,.62,.64),(.82,.78,.78)],reach=[1.5,1.46,1.3,1.65],chel=(.12,.30),fang=.30,teeth=7)
    N['skullback']=dict(D,custom=1,ceph=(.25,.15,.30),abd=(.30,.26,.40),abdy=.10,r=.052,hair=.5,h=.46,eyes='horror',barb=4,legs=[(.80,.76,.76),(.76,.72,.74),(.72,.68,.70),(.88,.84,.86)],reach=[1.5,1.5,1.4,1.75],chel=(.09,.26),fang=.28,teeth=7)
    N['leviathan']=dict(D,custom=1,ceph=(.46,.30,.62),abd=(.52,.44,1.35),abdy=.10,lump=.03,r=.074,hair=.0,h=.55,eyes='horror',barb=4,zz=[.80,.66,.52,.38,.24],legs=[(1.15,1.15,1.5),(1.10,1.10,1.45),(1.0,1.0,1.35),(1.0,1.0,1.35),(1.15,1.15,1.6)],reach=[2.2,2.3,2.15,2.2,2.6],ang=[26,56,88,120,150],chel=(.17,.50),fang=.62,teeth=10)
    N['sleeper']=dict(D,custom=1,ceph=(.46,.32,.50),abd=(.78,.66,.95),abdy=.34,lump=.07,r=.120,hair=.0,h=.78,eyes='horror',barb=5,legs=[(1.15,1.08,1.0),(1.05,1.0,.95),(1.0,.95,.95),(1.25,1.18,1.15)],reach=[2.0,2.05,1.95,2.35],chel=(.19,.50),fang=.52,teeth=9)
    N['voidmother']=dict(D,custom=1,ceph=(.36,.26,.54),abd=(.56,.50,.95),abdy=.34,lump=.04,r=.060,hair=.0,h=1.05,eyes='horror',barb=6,arms=(0,),armrest=(.60,.30,1.75),armd=(-.10,-.55,.75),style={0:'scythe'},zz=[.86,.74,.62,.50,.38,.26],rm=[1.35,1,1,1,1,1],
        legs=[(1.05,.95,1.9),(1.45,1.4,1.45),(1.38,1.32,1.38),(1.3,1.25,1.32),(1.38,1.32,1.4),(1.5,1.45,1.55)],reach=[1.4,2.45,2.4,2.35,2.45,2.75],ang=[14,42,70,98,128,158],chel=(.14,.46),fang=.56,teeth=11)
    i3=dict(D,custom=1,hair=.0,teeth=0,zz=[.74,.52,.30],spk=0)
    N['emperor']=dict(D,custom=1,ceph=(.40,.18,.52),abd=(.36,.20,.56),abdy=.0,r=.062,hair=.0,h=.36,eyes='row',barb=3,legs=[(.72,.68,.66),(.74,.70,.68),(.76,.72,.70),(.84,.80,.80)],reach=[1.5,1.6,1.6,1.8],ang=[42,76,110,146],chel=(.09,.18),fang=.12,teeth=3)
    N['centipede']=dict(D,custom=1,ceph=(.22,.12,.26),abd=(.16,.12,.26),abdy=.0,r=.030,hair=.0,h=.34,eyes='row',barb=2,legs=[(.62,.60,.66)]*4,reach=[1.1,1.15,1.15,1.2],chel=(.07,.14),fang=.20,teeth=2)
    N['ant']=dict(i3,ceph=(.20,.17,.34),abd=(.30,.28,.42),abdy=.10,r=.034,h=.48,eyes='none',legs=[(.72,.70,.74),(.72,.70,.74),(.82,.80,.86)],reach=[1.35,1.4,1.65],ang=[34,88,146],chel=(.04,.10),fang=.08)
    N['mantis']=dict(i3,ceph=(.16,.14,.34),abd=(.24,.20,.80),abdy=-.05,r=.036,h=.80,eyes='none',arms=(0,),armrest=(.24,.75,1.0),armd=(-.05,-.75,.65),style={0:'scythe'},rm=[1.1,1,1],legs=[(.72,.62,.95),(1.05,1.0,1.05),(1.15,1.1,1.2)],reach=[1.0,1.6,1.8],ang=[14,82,142],chel=(.04,.10),fang=.08)
    N['beetle']=dict(i3,ceph=(.36,.26,.34),abd=(.54,.42,.66),abdy=.10,r=.062,h=.36,eyes='none',barb=3,legs=[(.58,.54,.54),(.58,.54,.54),(.66,.62,.62)],reach=[1.2,1.25,1.4],ang=[40,90,142],chel=(.05,.10),fang=.08)
    N['hornet']=dict(i3,ceph=(.20,.19,.28),abd=(.24,.24,.52),abdy=.0,r=.026,hair=.7,h=.50,eyes='none',legs=[(.50,.48,.50),(.52,.50,.52),(.62,.60,.64)],reach=[1.0,1.05,1.25],ang=[36,88,146],chel=(.04,.10),fang=.08)
    return N
SCL=dict(emperor=2.4,centipede=1.35,ant=.72,mantis=1.5,beetle=1.7,hornet=.85,duskwing=1.0,diver=1.25,stinger=1.35,bulwark=1.7,lantern=1.3,harvester=1.5,crystal=1.25,ember=1.35,skullback=1.55,leviathan=7.5,sleeper=6.2,voidmother=6.0)
RU=dict(emperor='Скорпион-император',centipede='Сколопендра',ant='Муравей-солдат',mantis='Богомол-палач',beetle='Жук-носорог',hornet='Шершень',duskwing='Сумеречник',diver='Водолаз',stinger='Жалохвост',bulwark='Панцирник',lantern='Фонарник',harvester='Сенокосец',crystal='Кристальник',ember='Пепельник',skullback='Черепоносец',leviathan='Левиафан',sleeper='Спящий под горой',voidmother='Мать Пустоты')
EN=dict(emperor='Emperor Scorpion',centipede='Scolopendra',ant='Soldier Ant',mantis='Executioner Mantis',beetle='Rhino Beetle',hornet='Hornet',duskwing='Duskwing',diver='Diver',stinger='Stinger',bulwark='Bulwark',lantern='Lanternjaw',harvester='Harvester',crystal='Crystalback',ember='Emberspinner',skullback='Skullback',leviathan='Leviathan',sleeper='The Sleeper Below',voidmother='Mother of the Void')
STYLE=dict(emperor='widow',centipede='widow',ant='widow',mantis='albino',beetle='widow',hornet='tarantula',duskwing='tarantula',diver='widow',stinger='albino',bulwark='colossus',lantern='nightmare',harvester='stalker',crystal='nightmare',ember='nightmare',skullback='broodmother',leviathan='albino',sleeper='colossus',voidmother='nightmare')
PAL=dict(emperor=((34,40,46),(7,8,11),(92,108,116),(30,34,40),(9,9,12),(60,66,70),(40,60,20),(70,24,16)),
 centipede=((150,62,20),(40,10,6),(222,130,50),(206,150,50),(120,40,14),(120,60,30),(20,8,6),(60,16,8)),
 ant=((96,36,24),(28,8,8),(176,84,52),(80,30,22),(26,8,8),(120,60,40),(14,8,10),(44,16,12)),
 mantis=((96,128,50),(30,44,18),(176,200,104),(88,116,48),(48,60,24),(140,160,90),(60,30,40),(70,60,24)),
 beetle=((38,54,70),(8,10,18),(110,150,176),(32,40,52),(8,8,14),(60,70,80),(20,20,24),(34,30,36)),
 hornet=((200,140,20),(30,14,6),(246,206,80),(180,110,24),(40,18,8),(150,100,40),(60,20,10),(30,14,10)),
 duskwing=((92,80,92),(26,20,30),(196,180,186),(70,58,70),(30,22,34),(176,160,170),(200,120,20),(40,22,24)),
 diver=((28,62,70),(5,16,22),(110,170,170),(26,54,60),(8,20,26),(60,110,112),(30,160,150),(30,28,26)),
 stinger=((150,110,52),(48,26,12),(214,178,104),(136,96,44),(70,36,16),(160,130,80),(40,10,4),(52,18,8)),
 bulwark=((70,74,82),(20,21,26),(136,142,150),(62,64,72),(22,22,28),(90,90,96),(160,60,10),(34,30,32)),
 lantern=((48,56,50),(10,14,12),(120,134,112),(42,50,44),(12,16,14),(70,80,66),(120,220,90),(30,26,20)),
 harvester=((112,84,58),(34,22,14),(176,142,100),(60,42,28),(24,15,10),(120,92,64),(16,6,4),(40,22,14)),
 crystal=((58,52,84),(14,11,26),(136,124,190),(52,46,76),(16,12,28),(90,80,130),(150,80,255),(44,30,70)),
 ember=((46,36,36),(9,6,7),(96,76,70),(42,32,32),(10,6,6),(60,44,40),(255,120,10),(36,16,10)),
 skullback=((96,70,56),(26,14,12),(170,136,108),(84,58,46),(30,16,14),(120,90,70),(170,14,6),(50,22,16)),
 leviathan=((74,92,96),(14,24,30),(164,186,180),(66,84,88),(20,34,40),(90,120,120),(230,240,160),(120,112,92)),
 sleeper=((72,66,60),(20,18,17),(132,124,112),(66,60,55),(24,20,18),(80,74,60),(120,230,255),(90,80,68)),
 voidmother=((34,24,48),(4,2,9),(98,72,140),(30,20,42),(6,3,12),(50,36,72),(220,90,255),(20,12,28)))
def paint(k,T,Hm,Gl,noise,lerp,ridge):
    n=lambda s,sd=3:noise(128,256,s,sd);y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];S=np.s_[896:,512:768];E=np.s_[896:,768:]
    if k in('emperor','beetle','centipede'):
        base,dk={'emperor':((62,72,80),(14,16,20)),'beetle':((56,92,116),(12,18,34)),'centipede':((58,26,18),(16,6,6))}[k];w=lerp(base,dk,.40+.25*n(9));w=lerp(w,np.array(base)*2.1,np.exp(-((x-.5)/.10)**2)*.45);Hm[S]=.15*n(2);T[S]=w;Gl[S]=.95
    if k in('hornet','ant','mantis'):
        w=lerp((214,190,150),(150,120,80),.4+.2*n(9)) if k=='hornet' else lerp((150,178,90),(70,96,40),.4+.2*n(9));ve=np.exp(-(np.abs(np.sin(x*np.pi*6+.3*n(18,5)))/.09)**2)+.7*np.exp(-(np.abs(np.sin(y*np.pi*5+.3*n(18,6)))/.09)**2);w=lerp(w,(60,34,18) if k=='hornet' else (40,56,24),np.clip(ve,0,1)*.8);T[S]=w;Gl[S]=.6
    if k=='hornet':
        v_=np.mgrid[0:512,0:512][0]/511.;b_=np.clip(np.sin(v_*np.pi*9)*4,0,1);T[:512,512:]=lerp(T[:512,512:],(22,10,8),b_*.95)
    if k=='duskwing': # scales, veins and a false eye: v runs root to tip
        w=lerp((120,104,116),(50,38,52),.4+.3*n(9));ve=np.exp(-(np.abs(np.sin(x*np.pi*7+.25*n(20,5)))/.10)**2);w=lerp(w,(26,18,28),ve*.8);r=np.hypot((x-.5)*1.7,y-.62)
        w=lerp(w,(214,186,150),np.exp(-((r-.27)/.035)**2)*.9);w=lerp(w,(150,30,16),np.exp(-((r-.18)/.06)**2)*.9);w=lerp(w,(8,4,6),np.clip((.13-r)*18,0,1));w=lerp(w,(34,24,36),np.clip((y-.88)*7,0,.85));T[S]=w;Hm[S]=-ve;Gl[S]=.3
    if k in('skullback','stinger','leviathan','bulwark','diver'):
        base,dk={'skullback':((196,182,150),(96,78,56)),'stinger':((186,140,66),(70,36,16)),'leviathan':((104,128,128),(28,44,50)),'diver':((52,116,120),(12,40,48)),'bulwark':((104,110,120),(30,32,40))}[k];c=ridge(128,256,9,8,.06);p=np.clip(n(1.8,9)-1.2,0,1);w=lerp(base,dk,.35+.3*n(7));w=lerp(w,np.array(dk)*.4,np.clip(c+p,0,1)*.8);T[S]=w;Hm[S]=-c*1.2-p;Gl[S]=.4
    if k in('crystal','sleeper','voidmother'):
        a,b,c={'crystal':((186,130,255),(70,26,150),(240,220,255)),'sleeper':((120,230,255),(24,90,130),(230,255,255)),'voidmother':((210,80,255),(60,8,110),(255,220,255))}[k];f=np.floor(x*6)/6;w=lerp(a,b,.3+.5*np.abs(np.sin(f*37))+.15*n(14));w=lerp(w,c,np.exp(-((x*6%1)/.09)**2)*.8+np.clip(y-.72,0,1)*1.5);T[E]=w;Gl[E]=.95
    if k=='sleeper':
        c=ridge(128,256,10,8,.07);w=lerp((112,104,96),(46,42,40),.4+.35*n(6));w=lerp(w,(70,92,44),np.clip(n(12,7)-.4,0,1)*.8);w=lerp(w,(16,14,14),c*.8);T[S]=w;Hm[S]=.5*n(3)-c;Gl[S]=.15
    if k=='voidmother':w=lerp((44,28,66),(8,4,16),.4+.35*n(8));w=lerp(w,(180,90,255),np.clip(n(.8,11)-2.1,0,1));T[S]=w;Gl[S]=.8
    if k=='crystal':T[S]=lerp((90,78,140),(30,22,60),.4+.35*n(8))
    if k in('ember','lantern','diver','leviathan'):
        a,b={'ember':((255,200,70),(230,60,4)),'lantern':((210,255,150),(90,190,60)),'diver':((170,240,235),(50,130,140)),'leviathan':((220,255,190),(90,210,170))}[k];w=lerp(a,b,.4+.4*n(10));
        if k=='ember':w=lerp(w,(60,14,4),np.clip(ridge(128,256,7,6,.3)*-1+.9,0,1)*.35)
        T[E]=w;Gl[E]=.95
    if k=='ember': # lava in the shell cracks
        for sl in(np.s_[:512,:512],np.s_[:512,512:]):
            c=ridge(512,512,26,81,.16);T[sl]=lerp(T[sl],(255,96,10),np.clip(c*1.3,0,1));T[sl]=lerp(T[sl],(255,226,120),np.clip(c-.6,0,1)*2.6);Hm[sl]*=np.clip(1-c*1.5,0,1)
    if k=='voidmother':
        for sl in(np.s_[:512,:512],np.s_[:512,512:]):
            s_=np.clip(noise(512,512,.9,61)-2.6,0,1);c=ridge(512,512,30,81,.05);T[sl]=lerp(T[sl],(170,60,230),c*.75);T[sl]=lerp(T[sl],(236,214,255),s_*2)
    if k=='leviathan':
        z=noise(512,512,5,5);T[:512,512:]=lerp(T[:512,512:],(196,204,186),np.clip(z-1.1,0,1)*.8)
def merge(g,fn): # extra geometry on an already finished part (part-local coordinates)
    t=Part('t');fn(t);t.done();g.Q=np.concatenate([g.Q,t.Q+g.n]);g.V=np.concatenate([g.V,t.V]);g.N=np.concatenate([g.N,t.N]);g.U=np.concatenate([g.U,t.U]);g.C=np.concatenate([g.C,t.C]);g.n+=t.n
def shard(P,d,l,r,sides=6):
    d=unit(np.asarray(d,float));u=unit(np.cross(d,[.3,1,.2]));w=np.cross(d,u)
    def f(s,t):
        k=np.floor(t*sides+1e-6)/sides;k=np.where(t>=1,1.,t);rr=r*np.where(s<.72,.75+.35*s,np.clip((1-s)/.28,0,1)*1.0);a=2*np.pi*k;return np.asarray(P)+d*(s*l)[...,None]+u*(rr*np.sin(a))[...,None]+w*(rr*np.cos(a))[...,None]
    return f
def sheet(A,B,sag=0.,n=None): # membrane between two curves
    a=PI(np.linspace(0,1,len(A)),np.array(A,float));b=PI(np.linspace(0,1,len(B)),np.array(B,float));n=np.array(n if n is not None else (0,1,0),float)
    return lambda s,t:a(s)*(1-t)[...,None]+b(s)*t[...,None]+n*(sag*np.sin(np.pi*t)*np.sin(np.pi*np.clip(s,0,1)))[...,None]
def fnd(e,f,c):
    def g(s,t):
        P=f(np.array([s]),np.array([t%1]))[0];a=f(np.array([s]),np.array([(t+.01)%1]))[0]-P;b=f(np.array([s+.01]),np.array([t%1]))[0]-P;n=unit(np.cross(a,b));return P,n*np.sign(n@(P-c)+1e-9)
    return g
def spike(P,d,l,r,curl=(0,0,0)):
    d=unit(np.asarray(d,float));return tube([P-d*l*.06,P+d*l*.35,P+d*l*.7+np.array(curl)*l*.35,P+d*l+np.array(curl)*l],[r,r*.72,r*.42,r*.03],wob=.08)
def crown(name,p,e,parts,h0=.55,n=5,reg='fang',back=7,glow=True):
    R,lod,Lc,on=e['R'],e['lod'],e['Lc'],e['on'];cx,cy,_=p['ceph'];onc=fnd(e,e['ceph'],np.array([0,0,p['ceph'][2]]));q=Part('xr')
    for sd in(-1,1):
        for i in range(n):
            P,nn=onc(.34+.085*i,sd*(.07+.022*i));l=h0*(1-.11*i);surf(q,spike(P,unit(nn+[sd*.35*i/n,.5,-.35]),l,l*.13,(sd*.10,.12,.25)),R(12),R(8),reg)
        P,nn=onc(.55,sd*.24);surf(q,tube([P,P+[sd*.20,.05,-.02],P+[sd*.36,.22,.14],P+[sd*.34,.34,.42]],[.085,.075,.05,.004],wob=.08),R(14),R(8),reg)
    parts.append(q.done());q=Part('abxr');q.pivot=np.zeros(3)
    if any(g.name=='abdomen' for g in parts):
        for i in range(back):
            s=.14+.70*i/max(1,back-1)
            for sd in(-1,1):P,nn=on(s,sd*(.055+.03*np.sin(np.pi*i/back)));l=h0*(.55+.55*np.sin(np.pi*(i+1)/(back+1)));surf(q,spike(P,unit(nn+[sd*.2,.35,-.3]),l,l*.11,(sd*.05,-.05,-.35)),R(12),R(7),reg)
        parts.append(q.done())
    if glow:
        q=Part('xglowr');q.em=.05
        for i in range(5):P,nn=onc(.30+.09*i,0.);surf(q,ell(P+nn*.012,(.030-.003*i,.022,.038)),R(6),R(8),'egg')
        parts.append(q.done())
def paddle(parts,p,R,w,legs=None,segs=('tibia','meta')):
    for g in parts:
        if g.name[:3]=='leg' and g.name.split('_')[1] in segs and (legs is None or int(g.name[3]) in legs):
            i=int(g.name[3]);k=dict(femur=0,tibia=1,meta=2)[g.name.split('_')[1]];L=p['legs'][i][k];ww=w*(1. if k==2 else .7)
            z=np.linspace(.04,.97,7);sh=np.sin(np.pi*np.linspace(.12,.95 if k==2 else .8,7))**.6
            for sd in(-1,1):
                A=np.stack([z*0,z*0,z*L],-1);B=np.stack([sd*ww*sh*(1+.12*(np.arange(7)%2)),-.25*ww*sh,z*L+.04],-1);merge(g,lambda t:surf(t,sheet(A,B,.0),R(12),R(3),'silk',even=True,shade=.9))
def apply(name,p,parts,e):
    G={g.name:g for g in parts};R,lod,Lc,on,abd=e['R'],e['lod'],e['Lc'],e['on'],e['abd'];rs=np.random.default_rng(33);cx,cy,cz=p['ceph'];ax,ay,az=p['abd'];ab=p['abdy'];new=[];onc=fnd(e,e['ceph'],np.array([0,0,cz]))
    def P_(n):q=Part(n);new.append(q);return q
    if name in('ant','mantis','beetle','hornet'):
        parts=[g for g in parts if g.name[:4]!='palp' and g.name[:5]!='cheli'];hc,hr={'ant':((0,cy*.55,Lc*1.18),(.27,.23,.27)),'mantis':((0,.98,Lc*1.55),(.20,.17,.13)),'beetle':((0,-.02,Lc*1.05),(.26,.17,.20)),'hornet':((0,.02,Lc*1.12),(.22,.22,.15))}[name];hc=np.array(hc);hr=np.array(hr)
        q=P_('x1');surf(q,(lambda s,t,f=ell(hc,hr):f(s,t)*np.array([1,1,1.])),R(18),R(20),'ceph');e2=P_('eyes')
        if name=='mantis':surf(q,tube([(0,cy*.6,Lc*.9),(0,.55,Lc*1.28),hc],[.13,.10,.06]),R(16),R(10),'leg',vr=(.1,.6))
        else:surf(q,tube([(0,0,Lc*.86),hc],[.08,.06]),R(5),R(8),'leg',vr=(.1,.3))
        for sd in(-1,1):
            er={'ant':.055,'mantis':.10,'beetle':.05,'hornet':.115}[name];surf(e2,ell(hc+hr*np.array([sd*.80,.30,.42]),(er*.7,er,er*.8)),R(10),R(12),'eye')
            o=hc+hr*np.array([sd*.35,.55,.75]);L_=dict(ant=.55,mantis=.62,beetle=.24,hornet=.40)[name];surf(q,tube([o,o+[sd*L_*.35,L_*.55,L_*.35],o+[sd*L_*.8,L_*.45,L_*1.1]],[.016,.013,.005]),R(12),5,'leg')
            pv=hc+hr*np.array([sd*.50,-.45,.75]);g=Part('cheliL' if sd>0 else 'cheliR',pv);new.append(g);l=dict(ant=.42,mantis=.12,beetle=.20,hornet=.20)[name];surf(g,tube([pv,pv+[sd*l*.45,-.02,l*.45],pv+[sd*l*.30,-.04,l*.95],pv+[-sd*l*.25,-.04,l*1.15]],[l*.20,l*.18,l*.12,l*.02]),R(12),R(8),'fang')
            for i in range(4 if name=='ant' and lod<2 else 0):o=pv+np.array([sd*l*(.36-.10*i),-.03,l*(.5+.16*i)]);surf(g,spike(o,(-sd,0,.2),.06,.014),4,5,'fang')
        if name=='ant':surf(q,ell((0,.05,-.10),(.09,.10,.10)),R(8),R(10),'ceph');surf(q,tube([(0,.0,.02),(0,.04,-.24)],[.05,.05]),R(5),R(7),'leg',vr=(.1,.3));[surf(q,spike(np.array([sd*.08,cy*.9,Lc*.3]),(sd*.4,1,-.6),.16,.03),R(6),6,'fang') for sd in(-1,1)]
        if name=='beetle':
            q2=P_('abx1')
            for sd in(-1,1): # polished wing cases with a seam
                f=lambda s,t,sd=sd:abd(np.clip(.03+.92*s,0,1),sd*(.006+.27*t))*np.array([1.05,1.10,1.02])+np.array([0,.012,0]);surf(q2,f,R(24),R(14),'silk',even=True)
            f=lambda s,t:np.stack([cx*1.16*np.sin((t-.5)*3.1)*(1-.22*s),cy*(.25+.95*np.cos((t-.5)*3.1)),Lc*(.02+.92*s)],-1);surf(q,f,R(14),R(18),'silk',even=True)
            if p.get('horn','rhino')=='rhino':
                surf(q,tube([hc+[0,.10,.10],hc+[0,.30,.42],hc+[0,.66,.70],hc+[0,1.02,.72]],[.105,.085,.060,.012]),R(20),R(10),'silk');[surf(q,tube([hc+[0,.92,.72],hc+[sd*.10,1.04,.74],hc+[sd*.17,1.16,.70]],[.040,.030,.004]),R(8),R(7),'silk') for sd in(-1,1)];surf(q,tube([(0,cy*1.1,Lc*.62),(0,cy*1.9,Lc*.92),(0,cy*2.0,Lc*1.35)],[.085,.06,.006]),R(14),R(9),'silk')
        if name in('hornet','mantis'):
            for pr,(sp,ch) in enumerate(((1.45,.42),(1.0,.34)) if name=='hornet' else ((.95,.38),)):
                for sd,c in((1,'L'),(-1,'R')):
                    pv=np.array([sd*cx*.45,cy*.85,Lc*(.55-.22*pr)]);u=np.linspace(0,1,7)
                    if name=='hornet':q=Part(f'wing{c}{pr}',pv);lead=np.stack([sd*sp*u,.02+.0*u,.12*np.sin(np.pi*u)-.10*u],-1)+pv;trail=lead+np.stack([0*u,-.01*u,-ch*np.sin(np.pi*np.clip(u*.88+.10,0,1))**.7],-1)
                    else:q=Part('x7'+c);lead=np.stack([sd*(.10+.16*np.sin(np.pi*u*.8)),.16+.05*u,.25-1.75*u],-1);trail=np.stack([sd*.01+0*u,.24-.02*u,.25-1.75*u],-1)
                    new.append(q);surf(q,sheet(lead,trail,.0),R(14),R(5),'silk',even=True);surf(q,tube(lead,[.018,.012,.004]),R(10),5,'leg',vr=(.1,.6))
        if name=='hornet':q2=P_('abx1');surf(q2,tube([(0,0,-2*az+.05),(0,-.03,-2*az-.14),(0,-.14,-2*az-.34)],[.035,.022,.002]),R(8),7,'fang')
    if name=='centipede':
        q=P_('x1');[surf(q,tube([(sd*.07,.06,Lc*.95),(sd*.34,.20,Lc*1.35),(sd*.62,.10,Lc*1.95)],[.026,.018,.005]),R(16),6,'leg') for sd in(-1,1)];surf(q,lambda s,t:np.stack([cx*1.08*np.sin((t-.5)*2.9)*np.sin(np.pi*np.clip(.12+.8*s,0,1))**.5,cy*(.25+.95*np.cos((t-.5)*2.9)),Lc*(.05+.95*s)],-1),R(10),R(14),'silk',even=True)
    if name=='duskwing':
        for pr,(sp,z0,z1,ch) in enumerate(((1.75,.62,.95,.62),(1.25,.38,-.55,.60))):
            for sd,c in((1,'L'),(-1,'R')):
                pv=np.array([sd*cx*.45,cy*.75,Lc*z0*.8]);q=Part(f'wing{c}{pr}',pv);new.append(q);u=np.linspace(0,1,8);lead=np.stack([sd*sp*u,.10*np.sin(np.pi*u)+.02,(z1-.0)*u**1.3*.55],-1)+pv
                rag=np.array([.10,.55,.86,.95,.88,1.0,.72,.05]);trail=lead+np.stack([-sd*.10*rag,-.02*rag,-ch*rag*(1+.10*(np.arange(8)%2))],-1);surf(q,sheet(lead,trail,.03),R(22),R(12),'silk',even=True)
                surf(q,tube(lead,[.026,.020,.014,.004]),R(14),6,'leg',vr=(.1,.6))
                for j in(2,4,5):surf(q,tube([lead[j],(lead[j]+trail[j])/2+[0,.012,0],trail[j]],[.011,.007,.001]),R(8),5,'leg',vr=(.1,.6))
        q=P_('xa')
        for sd in(-1,1): # feathered antennae
            o=np.array([sd*.06,cy*.8,Lc*.92]);K=[o,o+[sd*.10,.20,.16],o+[sd*.24,.34,.36],o+[sd*.36,.36,.58]];surf(q,tube(K,[.012,.010,.007,.002]),R(12),5,'leg');c=PI([0,.33,.66,1],np.array(K))
            for i in range(12 if lod<2 else 0):
                b=c(.2+.75*i/12);l=.12*np.sin(np.pi*(.2+.75*i/12))
                for w in(-1,1):surf(q,tube([b,b+[w*l*.7*sd,.02,.0+w*l*.5]],[.005,.001]),3,4,'leg')
    if name=='diver':
        paddle(parts,p,R,.15);q=P_('abxglow');q.pivot=np.zeros(3);q.em=.05
        surf(q,lambda s,t:abd(np.clip(.18+.66*s,0,1),.5+(t-.5)*.62)*np.array([1.10,1.16,1.])+np.array([0,-.02,0]),R(20),R(18),'egg')
        q=P_('abx1')
        for sd in(-1,1):A=[(0,ab+ay*.6,-az*.3),(0,ab+ay*.9,-az),(0,ab+ay*.5,-az*1.7)];surf(q,sheet(A,[(0,ab+ay*.9,-az*.5),(0,ab+ay*2.0,-az*1.35),(0,ab+ay*1.1,-az*2.15)],.01*sd,(1,0,0)),R(14),R(6),'leg',even=True)
        for sd in(-1,1):A=[(sd*.02,ab,-az*1.8),(sd*.06,ab,-az*2.0),(sd*.05,ab,-az*2.1)];surf(q,sheet(A,[(sd*.20,ab+.02,-az*1.95),(sd*.46,ab+.05,-az*2.7),(sd*.16,ab,-az*2.75)],.02),R(12),R(6),'leg',even=True)
    if name in('stinger','emperor'):
        prev=np.array([0,ab,-2*az+.08])
        for j in range(7): # tail joints; Gait bends them one after another
            l=.40-.018*j;r=.135-.012*j;q=Part(f'tail{j}',prev);new.append(q);c=prev+[0,0,-l*.5]
            if j<6:
                surf(q,lambda s,t,c=c,l=l,r=r:np.stack([r*(.72+.35*np.sin(np.pi*s)**.7)*np.sin(2*np.pi*t),r*(.72+.30*np.sin(np.pi*s)**.7)*np.cos(2*np.pi*t),l*(.56-1.12*s)],-1)*np.where((s<=0)|(s>=1),.0,1.)[...,None]**.0+c,R(12),R(14),'silk',ao=lambda P,N:.55+.45*np.clip(N[...,1]*.6+.5,0,1))
                for sd in(-1,1):surf(q,spike(c+[sd*r*.6,r*.8,-l*.25],(sd*.5,1,-.5),r*1.1,r*.22),R(6),6,'fang')
            else:
                surf(q,ell(c+[0,0,-.02],(.125,.135,.20)),R(14),R(14),'silk');surf(q,tube([c+[0,.0,-.16],c+[0,.05,-.36],c+[0,-.04,-.56],c+[0,-.22,-.66]],[.07,.055,.034,.002]),R(16),R(9),'fang')
            prev=prev+[0,0,-l]
        for g in parts:
            if g.name in('palpL','palpR'): # crushing claws
                sd=1 if g.name[-1]=='L' else -1;g.V=g.V[:0];g.N=g.N[:0];g.U=g.U[:0];g.C=g.C[:0];g.Q=g.Q[:0].reshape(0,4);g.n=0
                def claw(t,sd=sd):
                    K=[(0,0,0),(sd*.34,.10,.18),(sd*.42,.06,.55)];surf(t,tube(K,[.07,.095,.075]),R(12),R(10),'leg',vr=(.1,.6));c=np.array([sd*.40,.05,.78]);surf(t,ell(c,(.155,.125,.26)),R(16),R(14),'silk')
                    surf(t,tube([c+[sd*.06,0,.14],c+[sd*.15,.02,.38],c+[sd*.05,.02,.66]],[.085,.070,.006],wob=.1),R(14),R(9),'fang');surf(t,tube([c+[-sd*.09,0,.14],c+[-sd*.17,.0,.34],c+[-sd*.02,.02,.60]],[.060,.050,.005],wob=.1),R(14),R(9),'fang')
                    for i in range(5 if lod<2 else 0):surf(t,spike(c+[sd*(.10-.01*i),0,.24+.07*i],(-sd,0,.1),.055,.014),4,5,'fang')
                merge(g,claw)
        q=P_('x1')
        for i in range(6): # overlapping back plates
            z=Lc*(.88-.15*i);w=cx*(.70+.42*np.sin(np.pi*(i+1)/7));surf(q,lambda s,t,z=z,w=w:np.stack([w*np.sin((t-.5)*2.5),cy*(.55+.62*np.cos((t-.5)*2.5))+.05*(1-s),z+.03-.18*s-.03*np.cos((t-.5)*5)],-1),R(6),R(14),'silk',even=True)
    if name=='bulwark':
        q=P_('abx1');K=5
        for k in range(K): # armadillo shell
            s0=.02+.19*k;f=lambda s,t,s0=s0,k=k:(lambda B:B+(B-np.array([0,ab,0])*1.-np.stack([B[...,0]*0,B[...,1]*0,B[...,2]],-1))*(.20-.05*s+.03*np.sin(np.pi*s))[...,None]+np.stack([s*0,s*0+.03,s*0],-1))(abd(np.clip(s0+.25*s,0,.999),(t-.5)*.66));surf(q,f,R(9),R(22),'silk',even=True,ao=lambda P,N:.6+.4*np.clip(N[...,1],0,1))
            for t in(-.26,-.13,0,.13,.26):P=f(np.array([.45]),np.array([.5+t/.66]))[0];surf(q,spike(P,unit(P-[0,ab,P[2]]),.20+.08*(t==0),.055,(0,0,-.4)),R(8),R(7),'fang')
        q=P_('x1');f=lambda s,t:np.stack([cx*1.18*np.sin((t-.5)*3.2)*(1-.25*s),cy*(.35+.95*np.cos((t-.5)*3.2)),Lc*(.10+.88*s)],-1);surf(q,f,R(14),R(18),'silk',even=True)
        for sd in(-1,1):surf(q,tube([(sd*cx*.6,cy*.9,Lc*.80),(sd*cx*.9,cy*1.2,Lc*1.05),(sd*cx*.8,cy*1.5,Lc*1.45)],[.09,.07,.004],wob=.1),R(14),R(9),'fang')
        surf(q,tube([(0,cy*1.2,Lc*.86),(0,cy*1.9,Lc*1.05),(0,cy*3.0,Lc*1.18)],[.09,.065,.004],wob=.1),R(14),R(9),'fang')
        for g in parts:
            if g.name.endswith('_tibia') or g.name.endswith('_femur'):
                i=int(g.name[3]);L=p['legs'][i][0 if 'femur' in g.name else 1];r=p['r'];merge(g,lambda t:surf(t,lambda s,u:np.stack([r*1.42*np.sin((u-.5)*3.6),r*(.25+1.25*np.cos((u-.5)*3.3)),L*(.08+.82*s)],-1),R(6),R(9),'silk',even=True))
    if name=='lantern':
        q=P_('x2') # gulper mouth
        for sd in(-1,1):
            for i in range(11 if lod<2 else 5):u=i/10;a=u*np.pi*.52;o=np.array([sd*cx*.95*np.sin(a),cy*.20,Lc*(.62+.42*np.cos(a))]);l=.10+.13*((i*7)%5)/4;surf(q,tube([o,o+[0,-l*.6,.02],o+[-sd*.02,-l*1.2,-.01]],[.017,.011,.001]),R(5),5,'fang');o2=o+[0,-cy*.95,-.02];surf(q,tube([o2,o2+[0,l*.6,.03],o2+[0,l*1.2,.0]],[.017,.011,.001]),R(5),5,'fang')
        surf(q,ell((0,-cy*.62,Lc*.72),(cx*1.02,cy*.34,Lc*.36)),R(12),R(16),'ceph');surf(q,ell((0,-cy*.12,Lc*.74),(cx*.93,cy*.36,Lc*.33)),R(10),R(14),'flesh',shade=.45)
        K=[(0,cy*.85,Lc*.55),(0,cy*2.3,Lc*.60),(0,cy*3.5,Lc*1.0),(0,cy*3.4,Lc*1.75),(0,cy*2.6,Lc*2.15)];surf(q,tube(K,[.040,.026,.019,.014,.010],wob=.1),R(24),R(7),'leg',vr=(.1,.7))
        q=P_('xglow');q.em=.16;c=np.array([0,cy*2.35,Lc*2.20]);surf(q,ell(c,(.115,.14,.115)),R(12),R(14),'egg')
        for i in range(5):surf(q,tube([c+[0,-.10,0],c+[.04*np.sin(i*1.3),-.25,.04*np.cos(i*1.3)],c+[.09*np.sin(i*1.3),-.42,.09*np.cos(i*1.3)]],[.010,.006,.002]),R(6),4,'egg')
        q=P_('abxglow');q.pivot=np.zeros(3);q.em=.05
        for i in range(16):P,n=on(.15+.72*(i%8)/8,(-.2,.2)[i//8]);surf(q,ell(P+n*.005,(.030,.022,.030)),R(6),R(8),'egg')
    if name=='harvester':
        q=P_('x1')
        for i in range(7):P,n=onc(.2+.1*i,0);surf(q,spike(P,n,.16,.022,(0,0,-.3)),R(6),6,'fang')
        q=P_('abx1')
        for i in range(14):P,n=on(rs.uniform(.2,.85),.5+rs.uniform(-.2,.2));l=rs.uniform(.4,1.3);surf(q,tube([P,P+[rs.normal()*.06,-l*.5,0],P+[rs.normal()*.1,-l,rs.normal()*.1]],[.010,.006,.001],.5),R(8),4,'silk')
        for g in parts:
            if g.name.startswith('leg'):i=int(g.name[3]);k=dict(femur=0,tibia=1,meta=2)[g.name.split('_')[1]];merge(g,lambda t:surf(t,ell((0,0,0),(.040,)*3),R(8),R(9),'leg',vr=(.8,.95)))
    if name in('crystal','sleeper'):
        big=name=='sleeper';q=P_('abxglow');q.pivot=np.zeros(3);q.em=.10
        for i in range(26 if not big else 20):
            P,n=on(rs.uniform(.12,.90),rs.uniform(-.24,.24));l=rs.uniform(.14,.62)*(1. if not big else .9);surf(q,shard(P-n*.05,unit(n+rs.normal(size=3)*.28+[0,.15,-.2]),l,l*.16),R(8),6,'egg',even=True)
        q=P_('xglow');q.em=.10
        for i in range(9):P,n=onc(rs.uniform(.25,.75),rs.uniform(-.2,.2));l=rs.uniform(.10,.30);surf(q,shard(P-n*.03,unit(n+rs.normal(size=3)*.25+[0,.2,-.2]),l,l*.17),R(8),6,'egg',even=True)
        if not big:
            for g in parts:
                if g.name.endswith('tibia'):merge(g,lambda t:[surf(t,shard((0,.02,z),(s*.5,1,-.2),.17,.028),4,6,'silk',even=True) for z,s in((.2,1),(.38,-1),(.55,1))])
    if name=='sleeper':
        q=P_('abx1') # it has been lying here long enough for stone to grow on it
        for i in range(34 if lod<2 else 14):P,n=on(rs.uniform(.08,.94),rs.uniform(-.30,.30));l=rs.uniform(.12,.55)*(1.3 if i%7==0 else 1);surf(q,tube([P-n*.08,P+n*l*.35+[0,l*.05,0],P+n*l*.65+[0,l*.25,0],P+n*l*.8+[0,l*.45,0]],[l*.42,l*.30,l*.17,l*.02],wob=.22),R(11),R(9),'silk')
        q=P_('x1')
        for i in range(14):P,n=onc(rs.uniform(.15,.62),rs.uniform(-.24,.24));l=rs.uniform(.14,.40);surf(q,tube([P-n*.05,P+n*l*.4,P+n*l*.7+[0,l*.25,0]],[l*.42,l*.26,l*.02],wob=.2),R(10),R(9),'silk')
        for sd in(-1,1):surf(q,tube([(sd*cx*.55,cy*.8,Lc*.62),(sd*cx*1.5,cy*1.3,Lc*.66),(sd*cx*2.0,cy*1.8,Lc*1.12),(sd*cx*1.45,cy*1.7,Lc*1.62)],[.15,.13,.085,.006],wob=.14),R(22),R(10),'silk')
        for g in parts:
            if g.name.startswith('leg') and 'meta' not in g.name:i=int(g.name[3]);L=p['legs'][i][0 if 'femur' in g.name else 1];merge(g,lambda t:[surf(t,tube([(sx*.03,.05,z),(sx*.09,.20,z-.03),(sx*.12,.20+h,z-.08)],[.10,.075,.006],wob=.2),R(8),R(8),'silk') for z,sx,h in((L*.25,1,.10),(L*.45,-1,.18),(L*.62,.5,.12),(L*.8,-.8,.06))])
        crown(name,p,e,new,.42,4,'silk',0,False)
    if name=='ember':
        q=P_('abx1');q2=P_('abxglow');q2.pivot=np.zeros(3);q2.em=.10
        for i in range(24):P,n=on(rs.uniform(.1,.9),rs.uniform(-.24,.24));l=rs.uniform(.12,.34);surf(q,tube([P-n*.04,P+n*l*.4,P+n*l*.75+[0,.05,-.05]],[l*.36,l*.24,l*.13],wob=.2),R(9),R(8),'fang');surf(q2,ell(P+n*l*.75+[0,.05,-.05],(l*.12,l*.10,l*.12)),R(5),R(7),'egg')
        for i in range(9):P,n=on(.5+.045*i,.5+(-1)**i*.10);surf(q2,ell(P,(.05,.035,.06)),R(6),R(8),'egg')
        q=P_('xglow');q.em=.10;surf(q,ell((0,-cy*.30,Lc*.92),(cx*.34,cy*.30,.06)),R(8),R(10),'egg')
    if name=='skullback':
        parts=[g for g in parts if g.name!='abdomen'];q=Part('abdomen',(0,.02,-.02));new.append(q);surf(q,abd,R(16),R(16),'abd',shade=.6);c=np.array([0,ab+.26,-az*1.35])
        def cran(s,t):
            a=2*np.pi*t;d=np.stack([np.sin(np.pi*s)*np.sin(a),np.sin(np.pi*s)*np.cos(a),np.cos(np.pi*s)],-1);r=np.stack([.50+0*s,.47+0*s,.66+0*s],-1);P=d*r;f=np.clip(d[...,2],0,1);P[...,0]*=1-.42*f**2;P[...,1]*=1-.30*f**2;P[...,1]=np.where(P[...,1]<-.20,-.20+(P[...,1]+.20)*.25,P[...,1])
            for sd in(-1,1):m=np.linalg.norm(P-np.array([sd*.30,.12,.40]),axis=-1);P=P-d*(.22*np.exp(-(m/.15)**2))[...,None]
            m=np.linalg.norm(P-np.array([0,.02,.64]),axis=-1);P=P-d*(.12*np.exp(-(m/.09)**2))[...,None];return P+fbm(P,4,3,5)[...,None]*d*.012+c
        surf(q,cran,R(44),R(44),'silk',ao=lambda P,N:.35+.65*np.clip(1-1.2*sum(np.exp(-(np.linalg.norm(P-(c+np.array([sd*.27,.11,.30])),axis=-1)/.13)**2) for sd in(-1,1)),0,1))
        for sd in(-1,1):
            surf(q,tube([c+[sd*.34,.26,-.05],c+[sd*.66,.44,-.10],c+[sd*.88,.46,.26],c+[sd*.76,.30,.62]],[.115,.10,.065,.006],wob=.14),R(24),R(11),'silk')
            surf(q,tube([c+[sd*.36,-.02,.30],c+[sd*.46,-.10,.02],c+[sd*.40,-.14,-.26]],[.05,.06,.05],wob=.1),R(12),R(8),'silk')
            for i in range(6):o=c+np.array([sd*(.09+.045*i),-.16,.58-.075*i]);surf(q,tube([o+[0,.06,0],o+[0,-.06,.01],o+[0,-.16+.012*i,0]],[.032,.028,.006]),R(6),7,'silk')
        q2=P_('abxglow');q2.pivot=np.zeros(3);q2.em=.0;q3=P_('eyesab')
        for sd in(-1,1):
            for i in range(5):o=c+np.array([sd*.25,.10,.30])+rs.normal(size=3)*.035;surf(q3,ell(o,(.030,)*3),R(6),R(8),'eye')
    if name=='leviathan':
        paddle(parts,p,R,.15,(0,1),('meta',));paddle(parts,p,R,.24,(2,3,4));q=P_('abx1');z=np.linspace(0,1,9);A=np.stack([z*0,ab+ay*(.55+.5*np.sin(np.pi*np.clip(z*.9+.1,0,1))**.7)-.05,-2*az*(.02+.93*z)],-1);B=A+np.stack([z*0,(.18+.62*np.sin(np.pi*np.clip(z+.08,0,1))**.8)*(1+.10*(np.arange(9)%2)),-.28*np.ones(9)],-1)
        for sg in(-1,1):surf(q,sheet(A,B,.012*sg,(1,0,0)),R(24),R(8),'silk',even=True)
        for j in range(9):surf(q,tube([A[j],(A[j]+B[j])/2,B[j]+[0,.05,-.04]],[.035,.022,.002]),R(8),6,'fang')
        for sd in(-1,1): # flukes and side fins
            surf(q,sheet([(sd*.03,ab,-2*az+.25),(sd*.10,ab,-2*az+.05),(sd*.05,ab,-2*az-.10)],[(sd*.55,ab+.10,-2*az+.05),(sd*1.25,ab+.22,-2*az-.62),(sd*.30,ab,-2*az-.62)],.05),R(14),R(8),'silk',even=True)
            for i in range(4):s=.20+.17*i;P,n=on(s,sd*.24);surf(q,sheet([P,P+[0,-.02,-.16],P+[0,-.02,-.30]],[P+[sd*.34,-.08,-.12],P+[sd*.62,-.16,-.46],P+[sd*.20,-.06,-.52]],.03),R(10),R(6),'silk',even=True)
        q=P_('abxglow');q.pivot=np.zeros(3);q.em=.08
        for i in range(36):s=.08+.86*(i%18)/18;P,n=on(s,(-.30,.30)[i//18]+.02*np.sin(i));surf(q,ell(P,(.030,.026,.036)),R(5),R(7),'egg')
        q=P_('xglow');q.em=.08
        for sd in(-1,1):
            for i in range(7):P,n=onc(.18+.11*i,sd*.20);surf(q,ell(P,(.026,.022,.034)),R(5),R(7),'egg')
        q=P_('x1');Jx=cx*.62
        for sd in(-1,1): # jaw full of needles
            for i in range(10 if lod<2 else 5):u=i/9;a=u*np.pi*.5;o=np.array([sd*Jx*np.sin(a),-cy*.20,Lc*(.80+.26*np.cos(a))]);l=.18+.20*((i*5)%4)/3;surf(q,tube([o,o+[0,-l*.5,.05],o+[-sd*.03,-l,.03]],[.030,.020,.002]),R(7),6,'fang')
            surf(q,tube([(sd*cx*.5,cy*.75,Lc*.45),(sd*cx*1.3,cy*1.1,Lc*.30),(sd*cx*2.0,cy*1.2,-.10),(sd*cx*2.3,cy*.9,-.75)],[.10,.08,.05,.004],wob=.1),R(20),R(9),'fang')
        for i in range(8):o=np.array([rs.normal()*.10,-cy*.6,Lc*(.55+.4*rs.uniform())]);l=rs.uniform(.6,1.5);surf(q,tube([o,o+[rs.normal()*.1,-l*.4,-l*.2],o+[rs.normal()*.2,-l*.7,-l*.7]],[.030,.018,.003]),R(12),6,'flesh')
        crown(name,p,e,new,.40,4,'fang',0,False)
    if name=='voidmother':
        q=P_('xglow');q.em=.14;c=np.array([0,cy*1.6,Lc*.25])
        for i in range(17): # halo of broken crystal
            a=(i/16-.5)*4.4;d=np.array([np.sin(a),np.cos(a),-.12]);l=.34+.34*(i%2)+.25*np.exp(-(a/.5)**2);surf(q,shard(c+d*.80,d,l,l*.10),R(8),6,'egg',even=True)
        q=P_('abxglow');q.pivot=np.zeros(3);q.em=.12
        for i in range(12):P,n=on(.10+.068*i,0.);l=.22+.34*np.sin(np.pi*(i+1)/13);surf(q,shard(P-n*.04,unit(n+[0,.2,-.45]),l,l*.12),R(8),6,'egg',even=True)
        q=P_('abx1')
        for i in range(22 if lod<2 else 8):P,n=on(rs.uniform(.25,.95),.5+rs.uniform(-.26,.26));l=rs.uniform(.6,1.9);w=rs.normal(size=3)*.16;surf(q,tube([P,P+w*[1,0,1]+[0,-l*.4,-l*.12],P+w*[2,0,2]+[0,-l*.75,-l*.35],P+w*[3,0,3]+[0,-l,-l*.7]],[.040,.028,.016,.002]),R(14),6,'silk')
        crown(name,p,e,new,.72,6,'fang',9,False)
    for q in new:
        if q.V.__class__ is list:q.done()
    return [g for g in parts if g.n]+new
