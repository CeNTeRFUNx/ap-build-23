"""1.0: living models for the realistic ones: nine spiders after photographs, snakes and many-legs on a chain, relatives of the ant, the mantis, the beetle and the hornet."""
import numpy as np
from mesh import *
def sheet(*a,**k):import more as MO;return MO.sheet(*a,**k)
def spike(*a,**k):import more as MO;return MO.spike(*a,**k)
AS={} # my name -> whose body it borrows
def NEW(SP,D):
    N={};c=lambda k,a=None,**q:N.__setitem__(k,dict((N.get(a) or SP[a]) if a else D,**q)) or (AS.__setitem__(k,a) if a in('ant','mantis','beetle','hornet','centipede','duskwing','emperor') else None)
    # ---- spiders
    c('shellspider',ceph=(.24,.15,.28),abd=(.62,.40,.56),abdy=.20,lump=.015,r=.048,hair=.05,h=.34,eyes='row',legs=[(.52,.48,.46),(.48,.44,.44),(.42,.38,.40),(.50,.46,.46)],reach=[1.12,1.08,.98,1.16],chel=(.07,.17),fang=.10,teeth=2)
    c('waspspider',ceph=(.19,.11,.25),abd=(.33,.27,.54),abdy=.10,lump=.012,r=.034,hair=.45,h=.48,eyes='row',legs=[(.92,.88,.92),(.88,.84,.88),(.52,.48,.52),(.84,.80,.84)],reach=[1.70,1.62,1.12,1.66],chel=(.055,.16),fang=.10,teeth=2)
    c('goldorb',ceph=(.19,.12,.27),abd=(.21,.19,.60),abdy=.10,lump=.01,r=.026,hair=.55,h=.55,eyes='row',legs=[(1.15,1.10,1.15),(1.08,1.02,1.08),(.60,.56,.60),(1.02,.98,1.02)],reach=[2.05,1.95,1.25,1.95],chel=(.055,.18),fang=.12,teeth=2)
    c('lynx',ceph=(.21,.18,.27),abd=(.21,.19,.46),abdy=.04,lump=.01,r=.028,hair=.25,barb=5,h=.52,eyes='wolf',legs=[(.86,.82,.84),(.82,.78,.80),(.66,.62,.66),(.80,.76,.78)],reach=[1.55,1.50,1.25,1.55],chel=(.055,.20),fang=.11,teeth=2)
    c('flowercrab',ceph=(.26,.15,.25),abd=(.44,.33,.42),abdy=.12,lump=.01,r=.050,hair=.04,h=.34,eyes='row',legs=[(.86,.80,.70),(.84,.78,.68),(.40,.36,.36),(.42,.38,.38)],reach=[1.55,1.52,.92,1.0],ang=[42,70,112,146],chel=(.06,.14),fang=.08,teeth=1)
    c('redrump','tarantula',abd=(.44,.40,.58),hair=3.0,r=.078)
    c('pondspider',ceph=(.24,.13,.31),abd=(.30,.23,.56),abdy=.05,r=.046,hair=.8,h=.30,eyes='wolf',legs=[(.80,.76,.80),(.80,.76,.80),(.72,.68,.72),(.88,.84,.88)],reach=[1.68,1.70,1.50,1.80],chel=(.075,.20),fang=.14,teeth=3)
    c('wolfspider',ceph=(.26,.17,.33),abd=(.29,.24,.45),abdy=.06,r=.050,hair=1.5,h=.36,eyes='wolf',legs=[(.66,.62,.66),(.62,.58,.62),(.56,.52,.58),(.74,.70,.78)],reach=[1.42,1.36,1.22,1.60],chel=(.09,.24),fang=.15,teeth=4)
    c('peacock','jumper',abd=(.28,.20,.42),hair=1.2,r=.045)
    # ---- the chain: a head, thirteen links, a tail
    ch=dict(abz=.21,teeth=0,hair=.0,zz=[.74,.60,.46,.32],spk=0)
    c('serpent',chain='snake',feet=4,ceph=(.27,.15,.36),abd=(.085,.075,.42),abdy=0.,r=.040,h=.30,eyes='wolf',chel=(.07,.16),fang=.16,legs=[(.92,.88,.90),(.90,.86,.88),(.82,.78,.82),(.82,.78,.82)],reach=[1.6,1.6,1.4,1.5],ang=[30,66,104,140],**ch)
    c('viper',chain='snake',feet=0,snout=1,ceph=(.24,.13,.36),abd=(.075,.065,.42),abdy=0.,r=.012,h=.16,eyes='none',chel=(.05,.06),fang=.10,legs=[(.1,.1,.1)]*4,reach=[.2]*4,**ch)
    c('cobra',chain='snake',feet=0,snout=1,hood=1,ceph=(.21,.13,.34),abd=(.08,.07,.46),abdy=0.,r=.012,h=.18,eyes='none',chel=(.05,.06),fang=.12,legs=[(.1,.1,.1)]*4,reach=[.2]*4,**ch)
    c('millipede',chain='milli',feet=13,ceph=(.23,.20,.24),abd=(.18,.17,.22),abdy=0.,r=.018,h=.26,eyes='row',chel=(.04,.07),fang=.05,legs=[(.26,.24,.24)]*4,reach=[.62]*4,**ch)
    c('tigerpede','centipede',chain='centi',feet=13,r=.034,legs=[(.70,.66,.72)]*4)
    c('housepede','centipede',chain='centi',feet=13,r=.016,h=.62,legs=[(1.05,1.05,1.25)]*4,reach=[1.9]*4)
    c('scolomother','centipede',chain='centi',feet=13,r=.050,ceph=(.30,.17,.36),h=.40,barb=4,chel=(.10,.22),fang=.40,legs=[(.80,.74,.86)]*4,reach=[1.4]*4)
    c('serpentmother','serpent',chain='snake',feet=4,ceph=(.34,.22,.46),r=.060,h=.42,barb=4,eyes='horror',chel=(.10,.26),fang=.34,teeth=6,abd=(.11,.10,.46))
    # ---- relatives
    c('worker','ant',abd=(.24,.22,.34),r=.028,ceph=(.17,.15,.30));c('fireant','ant',abd=(.27,.25,.40),r=.032)
    c('antqueen','ant',abd=(.70,.62,1.30),abdy=.18,ceph=(.32,.28,.48),r=.060,h=.72,barb=3,legs=[(1.0,.95,1.0),(1.05,1.0,1.05),(1.2,1.15,1.2)],reach=[1.75,1.9,2.2])
    c('orchidmantis','mantis',abd=(.30,.26,.62),r=.040);c('ghostmantis','mantis',abd=(.22,.17,.86),r=.030,barb=3);c('mantisdragon','mantis',abd=(.30,.27,1.05),r=.055,h=1.0,barb=5,ceph=(.24,.20,.44),rm=[1.3,1,1],legs=[(.95,.85,1.45),(1.25,1.2,1.25),(1.4,1.35,1.45)],reach=[1.2,1.95,2.2])
    c('ladybird','beetle',horn='none',abd=(.52,.46,.50),abdy=.06,r=.036,barb=0,ceph=(.28,.20,.24),h=.26,legs=[(.40,.38,.38)]*3,reach=[.95,1.0,1.05]);c('scarab','beetle',horn='none',abd=(.50,.44,.60),r=.054);c('stagbeetle','beetle',horn='stag',abd=(.44,.34,.68),r=.056,ceph=(.34,.24,.36))
    c('bumblebee','hornet',abd=(.33,.32,.44),ceph=(.27,.26,.30),hair=2.6,r=.028);c('honeyguard','hornet',abd=(.26,.25,.50),hair=1.6)
    return N
SCL=dict(shellspider=.85,waspspider=.95,goldorb=.95,lynx=.80,flowercrab=.72,redrump=1.3,pondspider=1.0,wolfspider=.95,peacock=.55,serpent=1.15,viper=.95,cobra=1.1,millipede=1.0,tigerpede=1.6,housepede=1.0,scolomother=3.4,serpentmother=3.0,worker=.55,fireant=.65,antqueen=3.0,orchidmantis=1.1,ghostmantis=1.25,mantisdragon=3.0,ladybird=.55,scarab=.85,stagbeetle=1.2,bumblebee=.75,honeyguard=.85)
RU=dict(shellspider='Паук-панцирь',waspspider='Паук-оса',goldorb='Золотой кругопряд',lynx='Паук-рысь',flowercrab='Цветочный краб',redrump='Краснобрюхий птицеед',pondspider='Озёрный паук',wolfspider='Паук-волк',peacock='Павлиний скакун',serpent='Змеепаук',viper='Песчаная гадюка',cobra='Капюшонная кобра',millipede='Кивсяк',tigerpede='Тигровая сколопендра',housepede='Мухоловка-гигант',scolomother='Праматерь сколопендр',serpentmother='Мать змеепауков',worker='Муравей-рабочий',fireant='Огненный муравей',antqueen='Королева муравьёв',orchidmantis='Орхидейный богомол',ghostmantis='Призрачный богомол',mantisdragon='Богомол-дракон',ladybird='Божья коровка',scarab='Скарабей',stagbeetle='Жук-олень',bumblebee='Шмель',honeyguard='Страж сот')
EN=dict(shellspider='Shellback Spider',waspspider='Wasp Spider',goldorb='Golden Orb Weaver',lynx='Lynx Spider',flowercrab='Flower Crab Spider',redrump='Redrump Tarantula',pondspider='Pond Spider',wolfspider='Wolf Spider',peacock='Peacock Spider',serpent='Serpent Spider',viper='Sand Viper',cobra='Hooded Cobra',millipede='Millipede',tigerpede='Tiger Scolopendra',housepede='Giant House Centipede',scolomother='Mother of Scolopendras',serpentmother='Serpent Mother',worker='Worker Ant',fireant='Fire Ant',antqueen='Ant Queen',orchidmantis='Orchid Mantis',ghostmantis='Ghost Mantis',mantisdragon='Mantis Dragon',ladybird='Ladybird',scarab='Scarab',stagbeetle='Stag Beetle',bumblebee='Bumblebee',honeyguard='Honey Guard')
NAMES=list(SCL)
STYLE=dict(shellspider='widow',waspspider='widow',goldorb='widow',lynx='widow',flowercrab='widow',redrump='tarantula',pondspider='widow',wolfspider='stalker',peacock='jumper',serpent='stalker',viper='stalker',cobra='widow',millipede='widow',tigerpede='widow',housepede='widow',scolomother='widow',serpentmother='nightmare',worker='widow',fireant='widow',antqueen='nightmare',orchidmantis='albino',ghostmantis='stalker',mantisdragon='nightmare',ladybird='widow',scarab='widow',stagbeetle='widow',bumblebee='tarantula',honeyguard='tarantula')
# carapace, dark, light, leg, leg band, hair, eye, fang
PAL=dict(shellspider=((190,96,40),(70,26,10),(236,160,96),(200,100,36),(26,12,10),(210,150,100),(20,8,6),(40,18,12)),waspspider=((170,166,154),(70,64,58),(226,224,214),(206,188,150),(24,18,16),(230,228,220),(14,8,8),(40,26,18)),goldorb=((200,200,194),(84,80,76),(244,244,238),(30,26,24),(206,150,30),(60,50,40),(14,8,8),(34,22,16)),lynx=((104,168,52),(40,82,20),(182,226,110),(164,196,110),(70,60,40),(60,50,34),(30,14,8),(60,50,24)),
 flowercrab=((224,186,40),(130,92,14),(250,230,120),(232,196,60),(206,150,30),(240,220,120),(60,40,20),(120,80,20)),redrump=((38,58,64),(10,16,20),(92,122,126),(30,40,46),(50,66,70),(150,60,34),(16,8,8),(20,12,12)),pondspider=((44,34,30),(16,11,9),(214,198,160),(78,58,40),(34,22,14),(170,150,116),(20,8,6),(30,18,12)),wolfspider=((142,124,92),(48,38,26),(222,206,164),(146,128,92),(58,46,30),(170,152,116),(150,120,50),(34,22,14)),peacock=((40,38,44),(10,9,12),(150,140,130),(70,62,56),(210,200,180),(190,170,140),(20,70,110),(30,18,14)),
 serpent=((120,66,30),(44,20,8),(214,176,124),(92,56,30),(28,16,10),(150,110,70),(170,130,30),(40,22,12)),viper=((168,124,74),(80,48,24),(226,196,146),(150,110,66),(80,50,28),(180,150,110),(210,160,30),(200,180,140)),cobra=((40,36,34),(12,10,12),(200,180,120),(40,34,32),(14,10,10),(60,54,48),(200,60,20),(200,190,160)),millipede=((40,34,40),(10,8,12),(116,90,80),(170,70,36),(80,28,14),(60,50,50),(14,8,8),(60,30,20)),tigerpede=((206,110,26),(70,24,6),(246,180,80),(236,170,40),(150,60,14),(120,60,30),(20,8,6),(50,14,8)),housepede=((176,150,110),(76,56,36),(226,208,170),(190,164,120),(80,58,40),(150,130,100),(20,8,6),(60,36,20)),
 scolomother=((110,26,22),(30,6,8),(206,90,60),(190,120,40),(90,20,14),(110,50,40),(230,120,20),(34,10,8)),serpentmother=((96,44,30),(26,10,8),(206,150,104),(70,40,28),(24,12,10),(130,80,56),(240,180,40),(40,16,12)),worker=((84,48,28),(28,14,8),(168,112,70),(76,44,28),(30,16,10),(110,70,46),(14,8,8),(40,20,12)),fireant=((150,48,22),(54,12,8),(226,110,60),(130,40,20),(50,12,8),(150,60,40),(14,8,8),(50,14,10)),antqueen=((74,28,30),(20,7,10),(176,96,72),(66,28,28),(22,8,10),(110,60,46),(255,170,40),(36,12,12)),
 orchidmantis=((228,184,196),(160,96,116),(250,232,236),(230,190,204),(190,110,140),(240,220,226),(120,50,90),(150,100,110)),ghostmantis=((104,84,62),(38,28,20),(170,144,108),(96,78,56),(44,32,22),(130,110,84),(60,40,24),(50,36,24)),mantisdragon=((46,92,66),(10,26,22),(140,196,130),(50,88,60),(20,34,26),(100,150,100),(255,150,30),(60,40,26)),ladybird=((26,22,24),(6,5,7),(220,214,206),(26,20,22),(8,6,8),(60,50,50),(14,8,8),(30,18,16)),scarab=((30,92,82),(8,26,30),(120,196,160),(34,70,66),(10,24,26),(60,90,84),(14,10,8),(30,26,24)),stagbeetle=((74,40,30),(20,10,9),(164,104,74),(50,28,24),(16,9,9),(90,60,46),(14,8,8),(44,20,14)),
 bumblebee=((36,28,24),(10,7,8),(236,200,90),(30,22,20),(10,7,8),(236,190,70),(14,8,8),(24,14,12)),honeyguard=((190,130,30),(70,36,10),(244,200,96),(120,76,24),(44,22,10),(220,176,90),(40,16,8),(50,26,14)))
G=lambda x,m,s:np.exp(-((x-m)/s)**2)
def paint(k,T,Hm,Gl,noise,lerp,ridge):
    if k not in NAMES:return
    H=512;v,u=np.mgrid[0:H,0:H]/(H-1.);cu=np.minimum(u,1-u)*2;A=np.s_[:H,H:];Ce=np.s_[:H,:H];L=np.s_[512:896,:768];Se=np.s_[896:,512:768]
    vv,uu=np.mgrid[0:384,0:768]/np.array([383.,767.])[:,None,None];md=noise(H,H,9,4);fi=noise(H,H,1.3,5,(3,.6));lm=noise(384,768,6,8);b,d,l,lb,bd,hc,ey,fg=[np.array(x,float) for x in PAL[k]];sg=lambda x,s=14.:1/(1+np.exp(-np.clip(x*s,-30,30)))
    band=lambda C,Q,w=.03,a=.95:[T.__setitem__(L,lerp(T[L],C,sg((w-np.abs(vv-q+.006*lm))*60,3)*a)) for q in Q]
    if k=='shellspider': # pink shell, black seams that fork
        a=lerp((222,160,128),(196,120,92),.4+.2*md+.1*fi);a=lerp(a,(240,196,166),G(cu,.25,.3)*G(v,.35,.3)*.5);w=.006*md
        s=G(cu+w,0,.030)*(v<.99)+G(v-.42+.30*cu**1.4+w,0,.022)+G(v-.74+.18*cu+w,0,.020)*(cu<.75)+G(v-.16-.10*cu+w,0,.016)*(cu<.8)+G(cu-.80-.05*np.sin(v*9)+w,0,.024);a=lerp(a,(20,14,14),np.clip(s*1.5-.25,0,1));a=lerp(a,(150,70,36),np.clip(noise(H,H,4,12)-1.5,0,1)*.7);T[A]=a;Hm[A]=.08*fi-np.clip(s,0,1)*1.1;Gl[A]=.85;band((18,12,12),(.38,.68,.95),.035)
    elif k=='waspspider':
        w=v+.012*np.sin(cu*9+3*np.sin(v*20))+.008*md;q=w*11;f=q-np.floor(q);i=np.floor(q).astype(int);a=np.where((i%2==0)[...,None],np.array([236,190,34.]),np.array([232,226,200.]));a=a*(1+.05*fi[...,None]);a=lerp(a,(18,14,14),sg(.20-np.abs(f-.5+.10*np.sin(cu*16+i)),40));a=lerp(a,(30,22,18),sg(cu-.78,26)*.9);a=lerp(a,(210,180,60),sg(cu-.86,30)*G(np.abs(np.sin(v*9)),1,.4)*.7);T[A]=a;Hm[A]=.1*fi;Gl[A]=.55
        g=lerp((214,196,156),(176,150,106),.4+.2*lm);T[L]=g;band((26,18,16),(.17,.27,.37,.47,.57,.67,.77,.87,.96),.024)
    elif k=='goldorb':
        a=lerp((214,140,34),(170,96,18),.4+.2*md);a=lerp(a,(240,190,84),G(cu,.0,.16)*.5);[a.__setitem__(slice(None),lerp(a,(250,240,200),sg(.034-np.hypot((v-q)*1.,(cu-p)*.55),140))) for q in(.16,.27,.38,.49,.60,.71,.82) for p in(.16,.40)];a=lerp(a,(80,50,16),G(v,.03,.03)+G(v,.97,.04));T[A]=a;Gl[A]=.6;c=lerp((224,224,218),(170,168,160),.35+.25*md+.1*fi);c=lerp(c,(40,34,30),G(v,.46,.03)*G(cu,.2,.12)+G(v,.70,.03)*G(cu,.3,.1));T[Ce]=c;band((214,156,34),(.24,.56,.80),.045)
    elif k=='lynx':
        a=lerp((134,190,64),(92,150,40),.4+.2*md);a=lerp(a,(236,232,130),sg(np.sin((v+cu*.35)*30)-.45,8)*(cu<.55)*.85);a=lerp(a,(160,50,30),G(cu,.52,.03)*.6);T[A]=a;Gl[A]=.5;c=T[Ce];c=lerp(c,(236,232,170),G(cu,.18,.03)*.7*(v>.3));T[Ce]=lerp(c,(150,40,24),np.clip(noise(H,H,3,19)-1.9,0,1));T[L]=lerp(T[L],(24,20,14),np.clip(noise(384,768,2.2,14)-1.55,0,1)*1.4)
    elif k=='flowercrab':
        a=lerp((238,204,52),(214,166,28),.4+.2*md);a=lerp(a,(252,240,150),G(cu,.2,.3)*G(v,.3,.25)*.6);a=lerp(a,(196,60,40),G(cu,.56,.045)*sg(v-.12,20)*sg(.62-v,20)*.9);[a.__setitem__(slice(None),lerp(a,(150,110,20),sg(.02-np.hypot(v-q,(cu-p)*.6),160)*.8)) for q,p in((.3,.12),(.45,.18),(.6,.16))];T[A]=a;Gl[A]=.6;T[Ce]=lerp(T[Ce],(250,236,150),G(cu,0,.16)*.6)
    elif k=='redrump':a=T[A];a=lerp(a,(196,52,20),(.72+.2*fi)*sg(cu*-1+.86,14));a=lerp(a,(238,120,40),np.clip(noise(H,H,1.3,8,(4,.6))-.5,0,1)*.7);T[A]=a;T[Ce]=lerp(T[Ce],(90,140,140),G(cu,.3,.3)*.35);HA=T[896:,:512];T[896:,:256]=np.clip(HA[:,:256]*np.array([1.35,.9,.8]),0,255)
    elif k=='pondspider':
        st=lambda c:lerp(c,(230,216,176),G(cu,.44,.045)*sg(v-.05,30)*.95);a=lerp((66,46,34),(34,22,15),.4+.25*md);a=st(a);[a.__setitem__(slice(None),lerp(a,(236,226,190),sg(.020-np.hypot(v-q,(cu-.16)*.6),160))) for q in(.24,.36,.48,.60,.72)];T[A]=a;T[Ce]=st(T[Ce]);Gl[A]=.4;band((200,180,140),(.42,.72),.012)
    elif k=='wolfspider':
        c=T[Ce];c=lerp(c,(40,30,20),(G(cu,.30,.10))*.85);c=lerp(c,(206,186,140),G(cu,0,.09)*.8);T[Ce]=c;a=T[A];a=lerp(a,(50,40,26),sg(.30+.05*np.sin(v*30)-cu,20)*.8);a=lerp(a,(196,176,130),G(cu,0,.07)*sg(.55-v,18)*.8);T[A]=a
    elif k=='peacock':
        a=lerp((30,60,130),(20,36,80),.4+.3*md);a=lerp(a,(230,70,30),sg(np.sin(v*17+1)-.2,8)*sg(.5-cu,14));a=lerp(a,(240,190,60),G(np.sin(v*17+1),.2,.12)*sg(.5-cu,14));a=lerp(a,(60,180,190),G(cu,.52,.05));T[A]=a;Gl[A]=.95
    elif k in('serpent','serpentmother','viper','cobra'):
        P=dict(serpent=((186,120,62),(94,44,18),(236,206,160)),serpentmother=((136,64,42),(50,18,14),(220,160,110)),viper=((196,154,100),(116,72,38),(232,206,160)),cobra=((60,52,46),(20,16,16),(206,176,96)))[k]
        def scales(h,w,ny,nx):
            y,x=np.mgrid[0:h,0:w];Y=y/h*ny;r=np.floor(Y).astype(int);X=x/w*nx+.5*(r%2);fy=Y-r-.5;fx=X-np.floor(X)-.5;e=np.abs(fx)+np.abs(fy);return np.clip((e-.62)*5,0,1),np.clip(.5-fy,0,1)
        for R_,(h,w),(vq,uq),nn in((Ce,(512,512),(v,u),(26,34)),(A,(512,512),(v,u),(22,30)),(Se,(128,256),np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None],(9,30))):
            e,sh=scales(h,w,*nn);c2=np.minimum(uq,1-uq)*2 if R_ is not Se else np.abs(uq-.5)*2;n1=noise(h,w,7,31);c=lerp(P[0],np.array(P[0])*.72,.3+.2*n1);sad=sg(.33-np.abs((vq*(2 if R_ is Se else 3)+.02*n1)%1-.5),22)*sg(.56-c2,16);c=lerp(c,P[1],sad*.92);c=lerp(c,P[2],np.clip(G(np.abs((vq*(2 if R_ is Se else 3))%1-.5),.36,.035),0,1)*sg(.62-c2,16)*.9)
            if k=='cobra':c=lerp(P[0],P[1],.4+.2*n1);c=lerp(c,P[2],G(np.abs((vq*2)%1-.5),.42,.05)*.7)
            c=lerp(c,P[2],sg(c2-.84,18)*.8);c=c*(.82+.28*sh)[...,None];c=lerp(c,np.array(P[1])*.5,e*.65);T[R_]=c;Hm[R_]=-e*1.1+sh*.3;Gl[R_]=.62
        if k in('serpent','serpentmother'):band((226,196,140),(.40,.70,.52,.82),.018)
    elif k in('millipede','tigerpede','housepede','scolomother'):
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];n=noise(128,256,9,3);c2=np.abs(x-.5)*2
        w={'millipede':lerp((52,42,50),(18,13,20),.4+.2*n),'tigerpede':lerp((220,120,30),(180,80,16),.4+.2*n),'housepede':lerp((200,176,132),(166,138,96),.4+.2*n),'scolomother':lerp((134,30,26),(60,12,14),.4+.25*n)}[k]
        if k=='millipede':w=lerp(w,(196,84,40),sg(y-.72,24)*.9);w=lerp(w,(90,72,80),G(y,.2,.1)*.5)
        if k=='tigerpede':w=lerp(w,(22,12,10),sg(y-.60,26)*.95)
        if k=='housepede':w=lerp(w,(80,50,40),(G(c2,0,.07)+G(c2,.52,.06))*.85)
        if k=='scolomother':w=lerp(w,(230,140,70),G(y,.92,.05)*.7);w=lerp(w,(20,6,8),ridge(128,256,9,8,.07)*.7)
        T[Se]=w;Hm[Se]=.15*n;Gl[Se]=.95
        if k=='housepede':band((60,40,30),(.2,.34,.5,.62,.8,.92),.018)
        if k=='tigerpede':band((90,30,8),(.42,.72),.03)
    elif k in('ladybird','scarab','stagbeetle'):
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];n=noise(128,256,9,3);P={'ladybird':((206,38,22),(150,16,12)),'scarab':((40,130,104),(20,60,80)),'stagbeetle':((112,54,36),(48,20,16))}[k];w=lerp(P[0],P[1],.4+.25*n);w=lerp(w,np.minimum(np.array(P[0])*1.5+30,255),G(x,.62,.10)*.4)
        if k=='ladybird':
            for a_,q in((.30,.25),(.70,.30),(.40,.62),(.78,.72),(.12,.80)):w=lerp(w,(14,10,12),sg(.085-np.hypot((x-a_)*1.,(y-q)*.9),90))
        if k=='scarab':w=lerp(w,(210,170,70),G(np.abs(np.sin(x*np.pi*7)),0,.12)*.5)
        T[Se]=w;Gl[Se]=1.;Hm[Se]=.1*n
    elif k in('bumblebee','honeyguard'):
        a=T[A];Q=((238,190,40),(24,18,18),(236,230,214)) if k=='bumblebee' else ((236,170,40),(90,44,14),(250,210,110));f=np.floor(v*(4.2 if k=='bumblebee' else 7)).astype(int);a=np.where((f%2==0)[...,None],np.array(Q[0],float),np.array(Q[1],float))
        if k=='bumblebee':a=lerp(a,Q[2],sg(v-.80,40))
        T[A]=a*(1+.10*fi[...,None]);y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];ve=np.clip(G(np.abs(np.sin(x*np.pi*6+.3*noise(128,256,18,5))),0,.09)+.7*G(np.abs(np.sin(y*np.pi*5)),0,.09),0,1);T[Se]=lerp((206,200,190),(90,70,60),ve*.8);Gl[Se]=.6
        if k=='bumblebee':T[Ce]=lerp(T[Ce],(238,192,50),sg(.42-np.abs(v-.62),16)*.85)
    elif k in('orchidmantis','ghostmantis','mantisdragon'):
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];n=noise(128,256,9,3);P=dict(orchidmantis=((248,220,228),(222,150,176)),ghostmantis=((120,98,70),(60,46,32)),mantisdragon=((60,130,88),(16,44,38)))[k];ve=np.clip(G(np.abs(np.sin(x*np.pi*6+.3*noise(128,256,18,5))),0,.09),0,1);T[Se]=lerp(lerp(P[0],P[1],.35+.25*n),np.array(P[1])*.6,ve*.7);Gl[Se]=.5
        if k=='orchidmantis':T[A]=lerp((246,222,228),(226,160,184),sg(np.sin(v*22)-.3,6)*.7+.1*md)
        if k=='mantisdragon':a=T[A];e=ridge(H,H,16,9,.09);T[A]=lerp(lerp((44,96,70),(12,34,30),.4+.3*md),(255,150,40),e*.55*sg(v-.1,20))
    elif k in('worker','fireant','antqueen'):
        a=lerp(b,d,.35+.25*md);a=lerp(a,np.array(d)*.5,G((v*7)%1,.95,.06)*.9);a=lerp(a,l,G((v*7)%1,.15,.12)*.5)
        if k=='antqueen':a=lerp((206,156,112),(150,90,66),.4+.25*md);a=lerp(a,(66,24,26),sg(.20-np.abs((v*6)%1-.5),18)*sg(.62-cu,14)*.95);a=lerp(a,(120,50,50),ridge(H,H,14,9,.07)*.5)
        T[A]=a;Gl[A]=.85
def seg(kind,name):
    """one link of the chain as a function of its number and detail"""
    import centi
    if kind=='centi':
        if name!='scolomother':return centi._cseg
        def f(k,lod=0):
            g=centi._cseg(k,lod);q=[1,.6,.36][lod];R=lambda n,m=3:max(m,int(round(n*q)));t=1-.35*(k/13)**2;g=_open(g)
            for sd in(-1,1):surf(g,tube([(sd*.13*t,.09*t,-.02),(sd*.22*t,.22*t,-.10),(sd*.24*t,.27*t,-.24)],[.036,.022,.002]),R(8),R(7),'fang')
            return g.done()
        return f
    def milli(k,lod=0):
        q=[1,.6,.36][lod];R=lambda n,m=3:max(m,int(round(n*q)));g=Part(f'seg{k}');t=1-.22*(k/13)**3
        surf(g,lambda s,u:np.stack([.175*t*np.sin(2*np.pi*u)*np.sin(np.pi*np.clip(.10+.80*s,0,1))**.22,.165*t*np.cos(2*np.pi*u)*np.sin(np.pi*np.clip(.10+.80*s,0,1))**.22,.215-.43*s],-1),R(12),R(18),'silk',even=True);surf(g,tube([(0,0,-.17),(0,0,-.26)],[.13*t,.13*t]),R(4),R(12),'ceph',vr=(.2,.4));return g.done()
    def snake(k,lod=0):
        q=[1,.6,.36][lod];R=lambda n,m=3:max(m,int(round(n*q)));g=Part(f'seg{k}');w=lambda j:(.175+.070*np.sin(np.pi*np.clip((j+1.5)/11,0,1)))*(1 if j<6 else max(.30,1-.078*(j-6)**1.15));a,b_=w(k-.5),w(k+.5);big=1.25 if name=='serpentmother' else .82 if name in('viper',) else .9 if name=='cobra' else 1.
        hood=(.0,.30,.62,.55,.25)[k] if name=='cobra' and k<5 else 0;hn=(.30,.62,.55,.25,.0)[k] if name=='cobra' and k<5 else 0
        def f(s,u):
            r=(a+(b_-a)*s)*big;h=hood+(hn-hood)*s;x=np.sin(2*np.pi*u);y=np.cos(2*np.pi*u);return np.stack([r*x*(1+1.7*h)*1.06,r*np.where(y>0,y,y*.72)*(1-.35*h),.205-.41*s],-1)
        surf(g,f,R(11),R(22),'silk',even=True,ao=lambda P,N:.55+.45*np.clip(N[...,1]*.7+.5,0,1))
        if name=='serpentmother' and k<11:surf(g,tube([(0,a*big*.9,.05),(0,a*big+.14,-.05),(0,a*big+.17,-.22)],[.045,.026,.002]),R(8),R(7),'fang')
        return g.done()
    return milli if kind=='milli' else snake
class _open:
    """a finished part opened again"""
    def __new__(cls,g):
        p=Part(g.name,g.pivot);p.V,p.N,p.U,p.C,p.Q,p.n=[x for x in(g.V,g.N,g.U,g.C,g.Q,g.n)] if 0 else ([g.V],[g.N],[g.U],[g.C],[np.asarray(g.Q)],len(g.V));return p
def extra(name,p,parts,e):
    R,lod,Lc,abd=e['R'],e['lod'],e['Lc'],e['abd'];cx,cy,cz=p['ceph'];ax,ay,az=p['abd'];new=[]
    def P_(n,pv=(0,0,0)):q=Part(n,np.array(pv,float));new.append(q);return q
    if name=='stagbeetle':
        hc=np.array((0,-.02,Lc*1.05))
        for sd in(-1,1): # antlers
            q=P_('x8'+('L' if sd>0 else 'R'));o=hc+[sd*.14,.02,.14];K=[o,o+[sd*.26,.05,.26],o+[sd*.30,.09,.60],o+[sd*.05,.10,.86]];surf(q,tube(K,[.075,.062,.045,.006]),R(20),R(9),'silk')
            surf(q,tube([K[1]+[0,.01,.06],K[1]+[-sd*.14,.05,.16]],[.036,.004]),R(6),6,'silk');surf(q,tube([K[2]+[0,0,-.06],K[2]+[-sd*.15,.04,.05]],[.032,.004]),R(6),6,'silk')
    if name=='scarab': # a rake for a brow
        q=P_('x8')
        for i in range(5):a=(i-2)*.32;o=np.array([np.sin(a)*.24,-.02,Lc*1.05+np.cos(a)*.16]);surf(q,spike(o,(np.sin(a),.05,np.cos(a)),.12,.04),R(6),6,'silk')
    if name=='antqueen':
        q=P_('x8');hc=np.array((0,cy*.55,Lc*1.18))
        for i in range(7):a=(i-3)*.36;o=hc+[np.sin(a)*.20,.17,-.02];surf(q,tube([o,o+[np.sin(a)*.12,.20,-.06],o+[np.sin(a)*.20,.40-.04*abs(i-3),-.16]],[.040,.026,.002]),R(9),R(7),'fang')
        for sd,c in((1,'L'),(-1,'R')): # torn wings she no longer needs
            pv=np.array([sd*cx*.45,cy*.9,Lc*.35]);q=P_(f'wing{c}1',pv);u=np.linspace(0,1,7);lead=np.stack([sd*.95*u,.10+.12*u,-.55*u],-1)+pv;rag=np.array([.1,.55,.42,.70,.30,.52,.05]);trail=lead+np.stack([-sd*.05*rag,-.02*rag,-.62*rag],-1);surf(q,sheet(lead,trail,.02),R(18),R(6),'silk',even=True);surf(q,tube(lead,[.03,.02,.006]),R(12),6,'leg',vr=(.1,.6))
        q=P_('abx7')
        for i in range(10 if lod<2 else 5):P0,n=e['on'](.22+.07*i,(-.10,.10)[i%2]);surf(q,spike(P0,unit(np.array(n)+[0,.1,-.5]),.20,.05),R(6),6,'fang')
    if name=='mantisdragon':
        hc=np.array((0,.98,Lc*1.55));q=P_('x8')
        for sd in(-1,1):
            surf(q,tube([hc+[sd*.10,.10,-.02],hc+[sd*.24,.30,-.16],hc+[sd*.26,.42,-.44],hc+[sd*.14,.44,-.70]],[.055,.045,.030,.003]),R(18),R(9),'fang');surf(q,tube([hc+[sd*.16,.0,-.02],hc+[sd*.34,.06,-.18],hc+[sd*.42,.04,-.38]],[.036,.026,.002]),R(12),R(7),'fang')
        surf(q,lambda s,t:hc+np.stack([.13*np.sin(2*np.pi*t)*(1-.55*s),-.05+.085*np.cos(2*np.pi*t)*(1-.5*s),.06+.34*s],-1),R(10),R(14),'ceph',vr=(.2,.7))
        for i in range(8 if lod<2 else 4):f=i/8;o=np.array([0,.30+.62*f,Lc*(.95+.48*f)-.10]);surf(q,spike(o,(0,.75,-1),.22+.06*np.sin(f*3),.045),R(7),6,'fang')
        for pr,(sp,z0,ch,up) in enumerate(((2.5,.55,1.05,.55),(1.7,.30,.95,.20))): # a dragon's wings: fingers and skin
            for sd,c in((1,'L'),(-1,'R')):
                pv=np.array([sd*cx*.5,cy*.85,Lc*z0]);q=P_(f'wing{c}{pr+1}',pv);u=np.linspace(0,1,9);lead=np.stack([sd*sp*u,up*np.sin(np.pi*u*.7),.30*np.sin(np.pi*u)-.55*u*u],-1)+pv;rag=np.array([.35,.80,.98,.86,1.0,.84,.92,.60,.06]);trail=lead+np.stack([-sd*.18*rag,-.10*rag,-ch*rag],-1)
                surf(q,sheet(lead,trail,.05),R(26),R(10),'silk',even=True);surf(q,tube(lead,[.055,.045,.030,.006]),R(18),R(7),'leg',vr=(.1,.6))
                for j in(1,2,4,6):surf(q,tube([lead[j],(lead[j]+trail[j])/2+[0,.03,0],trail[j]],[.026,.016,.002]),R(9),6,'fang')
        q=P_('abx7')
        for i in range(9 if lod<2 else 5):P0,n=e['on'](.12+.09*i,0.);surf(q,spike(P0,unit(np.array(n)+[0,.1,-.7]),.26-.012*i,.05),R(7),6,'fang')
    return parts+[g.done() for g in new]
def apply(name,p,parts,e):
    if not p.get('snout'):return parts
    # a snake's head instead of a spider's: a wedge, two eyes, long teeth under the lip
    R,lod,Lc=e['R'],e['lod'],e['Lc'];cx,cy,cz=p['ceph'];keep=[g for g in parts if g.name[:3]=='leg' or g.name=='abdomen'];q=Part('ceph')
    def hd(s,t):a=2*np.pi*t;w=np.interp(s,[0,.12,.38,.62,.86,1],[.25,.62,1.12,.92,.62,.18]);h=np.interp(s,[0,.12,.38,.62,.86,1],[.3,.8,1.05,.95,.60,.2]);y=np.cos(a);return np.stack([cx*w*np.sin(a),cy*h*np.where(y>0,y,y*.42)+.02,Lc*(-.12+1.24*s)],-1)
    surf(q,hd,R(24),R(24),'ceph',ao=lambda P,N:.55+.45*np.clip(N[...,1]*.8+.45,0,1))
    for sd in(-1,1):surf(q,ell((sd*cx*.60,cy*.62,Lc*.62),(cx*.30,cy*.24,Lc*.13)),R(7),R(9),'ceph',vr=(.3,.5))
    y=Part('eyes');[surf(y,ell((sd*cx*.72,cy*.36,Lc*.64),(cx*.18,cy*.26,cx*.20)),R(9),R(11),'eye') for sd in(-1,1)];out=[q.done(),y.done()]
    for sd,nm in((1,'cheliL'),(-1,'cheliR')):
        pv=np.array([sd*cx*.30,-cy*.18,Lc*.92]);g=Part(nm,pv);surf(g,tube([pv,pv+[0,-.07,.03],pv+[0,-.17,-.02]],[.026,.018,.002]),R(9),R(7),'fang')
        if sd>0:surf(g,lambda s,t:hd(s,t)*np.array([.92,1,.97])*np.array([1,0,1])+np.stack([0*s,np.where(np.cos(2*np.pi*t)>0,-cy*.30,-cy*.62*np.interp(s,[0,.4,.9,1],[.4,1,.7,.2])),0*s],-1),R(12),R(16),'ceph',vr=(.80,.98))
        out.append(g.done())
    t=Part('palpL',np.array([0,-cy*.25,Lc*1.05]));o=t.pivot;surf(t,tube([o,o+[0,-.01,.16],o+[.05,.01,.28]],[.014,.010,.002]),R(9),5,'flesh');surf(t,tube([o+[0,-.01,.15],o+[-.05,.01,.28]],[.010,.002]),R(6),5,'flesh');out.append(t.done());return out+keep
