import numpy as np
from mesh import *
L4=lambda *a:list(a)
def NEW(D):
    N={}
    N['reaper']=dict(D,custom=1,ceph=(.22,.17,.40),abd=(.21,.20,.58),abdy=.12,lump=.05,r=.040,rm=[1.35,1,1,1,1],hair=.30,h=.72,eyes='none',barb=6,arms=(0,),armrest=(.42,.05,1.55),armd=(-.10,-.55,.75),style={0:'scythe'},zz=[.84,.66,.52,.38,.26],
        legs=[(.80,.75,1.5),(1.05,1.0,1.0),(.98,.94,.94),(.98,.94,.96),(1.1,1.05,1.1)],reach=[1.2,1.75,1.72,1.75,2.0],ang=[14,48,82,116,152],chel=(.066,.21),fang=.24,teeth=9)
    N['bellymaw']=dict(D,custom=1,ceph=(.27,.16,.32),abd=(.46,.44,.62),abdy=.16,lump=.05,r=.056,hair=.45,h=.50,eyes='horror',barb=4,legs=[(.86,.82,.84),(.82,.78,.80),(.74,.70,.74),(.90,.86,.92)],reach=[1.52,1.48,1.35,1.75],chel=(.09,.26),fang=.26,teeth=7)
    N['spine']=dict(D,custom=1,ceph=(.24,.14,.34),abd=(.16,.14,.30),abdy=.03,r=.034,hair=.0,h=.42,eyes='horror',barb=4,legs=[(.80,.76,.80)]*4,reach=[1.35,1.4,1.4,1.5],chel=(.11,.30),fang=.42,teeth=9)
    N['pustule']=dict(D,custom=1,ceph=(.26,.17,.30),abd=(.50,.44,.55),abdy=.20,lump=.09,r=.044,hair=.12,h=.42,eyes='cluster',legs=[(.78,.72,.70),(.70,.66,.64),(.60,.56,.58),(.76,.72,.74)],reach=[1.36,1.26,1.12,1.48],chel=(.085,.24),fang=.22,teeth=5)
    N['thousand']=dict(D,custom=1,ceph=(.30,.22,.34),abd=(.38,.34,.52),abdy=.12,lump=.05,r=.040,hair=.9,h=.55,eyes='none',barb=5,zz=[.74,.60,.46,.32,.20],legs=[(1.0,.96,1.0),(.98,.94,.96),(.90,.86,.90),(.92,.88,.92),(1.05,1.0,1.08)],reach=[1.8,1.8,1.72,1.75,1.95],ang=[20,52,86,120,156],chel=(.10,.30),fang=.30,teeth=8)
    N['boneking']=dict(D,custom=1,ceph=(.34,.22,.44),abd=(.42,.38,.72),abdy=.22,lump=.03,r=.062,hair=.12,h=.86,eyes='horror',arms=(0,),armrest=(.62,.10,1.75),armd=(-.08,-.45,.85),style={0:'lance','all':'bone'},zz=[.84,.66,.52,.38,.26],rm=[1.3,1,1,1,1],
        legs=[(.95,.85,1.6),(1.1,1.05,1.05),(1.02,.98,1.0),(1.02,.98,1.0),(1.2,1.12,1.18)],reach=[1.3,1.95,1.9,1.95,2.25],ang=[14,46,82,118,154],chel=(.14,.38),fang=.42,teeth=9)
    N['twin']=dict(D,custom=1,ceph=(.44,.23,.44),abd=(.62,.52,.90),abdy=.28,lump=.05,r=.066,hair=.55,h=.80,eyes='none',barb=5,zz=[.78,.66,.54,.42,.30,.19],
        legs=[(1.15,1.1,1.08),(1.12,1.06,1.05),(1.02,.98,1.0),(1.0,.96,.98),(1.08,1.02,1.05),(1.2,1.14,1.18)],reach=[2.05,2.05,1.95,1.95,2.1,2.35],ang=[22,48,76,102,130,158],chel=(.12,.34),fang=.40,teeth=8)
    N['abyss']=dict(D,custom=1,ceph=(.20,.16,.30),abd=(.17,.17,.24),abdy=.0,lump=.02,r=.030,hair=.0,h=2.25,eyes='horror',barb=5,zz=[.78,.64,.50,.36,.22],
        legs=[(1.9,1.9,2.1),(1.85,1.85,2.0),(1.75,1.75,1.95),(1.75,1.75,1.95),(1.95,1.95,2.15)],reach=[2.3,2.4,2.3,2.35,2.6],ang=[20,54,90,124,158],chel=(.085,.34),fang=.40,teeth=9)
    N['hive']=dict(D,custom=1,ceph=(.34,.20,.36),abd=(.86,.78,1.0),abdy=.52,lump=.05,r=.078,hair=.30,h=.72,eyes='cluster',barb=4,legs=[(1.12,1.05,1.0),(1.05,1.0,.98),(1.0,.95,.98),(1.25,1.18,1.2)],reach=[1.95,2.0,2.05,2.5],chel=(.14,.36),fang=.34,teeth=7)
    return N
SCL=dict(reaper=1.35,bellymaw=1.2,spine=1.1,pustule=.95,thousand=1.4,boneking=2.7,twin=2.7,abyss=2.6,hive=2.9)
RU=dict(reaper='Жнец',bellymaw='Брюхопасть',spine='Хребет',pustule='Гнойник',thousand='Тысячеглаз',boneking='Костяной Царь',twin='Двуглавая',abyss='Ткач Бездны',hive='Улей')
STYLE=dict(reaper='nightmare',bellymaw='broodmother',spine='nightmare',pustule='albino',thousand='nightmare',boneking='nightmare',twin='broodmother',abyss='nightmare',hive='broodmother')
#        base,dark,light,legbase,band,hair,eye,fang
PAL=dict(reaper=((86,76,80),(14,9,12),(158,140,138),(64,54,58),(8,5,8),(40,34,38),(60,4,4),(34,14,12)),
 bellymaw=((84,34,34),(18,5,8),(168,92,78),(56,24,26),(20,6,8),(74,44,40),(90,10,4),(150,120,84)),
 spine=((120,104,86),(26,16,14),(196,176,144),(84,70,58),(22,14,12),(80,70,60),(90,8,4),(60,28,18)),
 pustule=((132,126,96),(52,50,34),(196,190,148),(112,104,78),(58,50,32),(120,114,86),(70,90,10),(60,44,20)),
 thousand=((38,32,42),(5,4,8),(88,74,96),(32,27,36),(3,2,5),(26,20,30),(255,34,14),(22,10,12)),
 boneking=((74,56,52),(14,8,9),(146,116,104),(66,48,44),(10,6,7),(54,42,38),(190,40,6),(176,160,126)),
 twin=((74,48,72),(14,7,16),(152,104,136),(56,36,54),(8,4,10),(60,42,58),(120,20,90),(58,24,30)),
 abyss=((66,76,90),(9,12,18),(136,156,176),(46,54,66),(4,5,9),(40,46,54),(40,190,220),(26,30,36)),
 hive=((92,76,58),(24,16,12),(166,142,108),(62,48,34),(22,13,8),(112,86,52),(150,60,6),(50,28,14)))
def paint(k,T,Hm,Gl,noise,lerp,ridge):
    if k in('boneking','spine'): # silk tile -> old bone
        n=noise(128,256,7,3);b=lerp((176,160,128),(104,82,58),.35+.3*n);cr=ridge(128,256,9,8,.06);po=np.clip(noise(128,256,1.8,9)-1.2,0,1);b=lerp(b,(40,26,18),np.clip(cr+po,0,1)*.8);T[896:,512:768]=b;Hm[896:,512:768]=-cr*1.2-po;Gl[896:,512:768]=.38
    if k=='reaper':
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];n=noise(128,256,1.6,5,(6,.7));e=lerp((46,40,44),(12,9,12),.45+.25*noise(128,256,12,3));ed=np.clip(1-np.abs(x-.5)/.13,0,1);e=lerp(e,(150,138,122),ed**1.5*.85*(.75+.2*n));e=lerp(e,(92,10,8),np.clip(y*1.5-.75+.25*noise(128,256,7,8),0,.85)*(.4+.6*ed));T[768:896,768:]=e;Hm[768:896,768:]=.18*n;Gl[768:896,768:]=.62
    if k=='pustule':
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];n=noise(128,256,6,3);n2=noise(128,256,2.,4);e=lerp((112,122,62),(58,58,30),.45+.32*n);e=lerp(e,(150,146,96),np.clip(n2-1.0,0,1)*.5);e=lerp(e,(74,34,26),np.clip((y-.45)*2.2+.25*n,0,1)*.8);Hm[896:,768:]=.35*n+.25*n2;Gl[896:,768:]=.60;T[896:,768:]=e
    if k=='abyss':
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];e=lerp((60,150,160),(10,44,66),.45+.35*noise(128,256,10,3));e=lerp(e,(3,8,14),np.clip(ridge(128,256,9,6,.10)+.6*ridge(128,256,4,7,.09),0,1)*.9);bl=np.exp(-((y-.52)/.17)**2)*np.clip(np.exp(-((x-.22)/.10)**2)+np.exp(-((x-.75)/.12)**2),0,1);e=lerp(e,(2,6,10),bl*.95);T[896:,768:]=e
    if k=='hive':
        y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];T[896:,768:]=lerp((150,84,20),(60,26,6),.4+.35*noise(128,256,13,3))
def scythe(g,L,r,R,lod):
    def bl(s,t):
        a=2*np.pi*t;w=L*.115*np.sin(np.pi*np.clip(.12+s*.88,0,1))**.7*(1-s**5)+r*.35*(1-s);y=np.cos(a);th=r*.55*(1-s*.85)*np.sqrt(np.clip(1-y*y,0,1))*np.clip(.35+(y+1)*.65,0,1)
        yy=np.where(y<0,w*y*1.35,w*y*.55)+L*.20*np.sin(np.pi*s*.95)-L*.05*s**3;return np.stack([np.sign(np.sin(a))*th*np.clip(s*30,0,1)*np.clip((1-s)*40,0,1),yy*np.clip(s*30,.05,1)-L*.0,L*s],-1)
    surf(g,bl,R(20),R(12),'fang',vr=(.02,.98),ao=lambda P,N:.75+.25*np.abs(N[...,0]))
    surf(g,ell((0,0,0),(r*.85,)*3),R(6),R(8),'leg',vr=(.30,.36),shade=.6)
    if lod<2:
        for i in range(13): # saw teeth on the cutting edge
            s=.12+.80*i/13;P=bl(np.array([s]),np.array([.5]))[0];l=L*(.045+.02*(i%3));surf(g,tube([P+[0,l*.4,0],P+[0,-l*.5,l*.15],P+[0,-l*1.05,l*.75]],[l*.30,l*.20,l*.01]),R(4),5,'fang')
def lance(g,L,r,R,lod):
    surf(g,tube([(0,0,0),(0,L*.05,L*.18),(0,L*.045,L*.5),(0,.02*L,L*.8),(0,0,L)],[r*1.0,r*1.5,r*.95,r*.55,r*.02],wob=.10),R(18),R(11),'silk')
    if lod<2:
        for i in range(8):
            z=L*(.22+.085*i);a=i*2.4;d=np.array([np.sin(a),np.cos(a),-.55]);o=np.array([0,L*.045*(1-z/L),z]);l=r*(1.9-.13*i);surf(g,tube([o,o+d*l*.6,o+d*l*1.1+[0,0,-l*.35]],[r*.32,r*.2,r*.01]),R(5),6,'silk')
def boneseg(g,L,r,R,nm,lod):
    if nm=='meta':return
    b=.05*L if nm=='femur' else 0
    for sd in(-1,0,1):
        o=np.array([sd*r*1.02,r*(.75 if sd==0 else .12)+b,0]);surf(g,tube([o+[0,-b*.8,L*.06],o+[0,0,L*.16],o+[0,0,L*.5],o+[0,0,L*.82],o+[0,-b*.8,L*.95]],[r*.55,r*.30,r*.20,r*.33,r*.52],wob=.16),R(11),R(7),'silk')
def barbs(g,L,r,bow,n,i,nm,R):
    rs=np.random.default_rng(i*13+len(nm))
    for j in range(n):
        z=L*(.18+.70*j/max(1,n-1));y0=L*bow*.8;a=np.pi+rs.uniform(-.45,.45) if nm!='femur' else rs.choice([-1.2,1.2])+rs.uniform(-.3,.3);d=np.array([np.sin(a),np.cos(a),0]);l=(.035+r*1.25)*rs.uniform(.7,1.25);o=np.array([0,y0,z])+d*r*.7
        surf(g,tube([o,o+d*l*.55+[0,0,l*.12],o+d*l*.95+[0,0,l*.75]],[r*.30,r*.18,r*.01]),R(4),5,'fang')
def turn(g,Rm,c,name):
    n=Part(name);n.V=(g.V+g.pivot)@Rm.T+c;n.N=g.N@Rm.T;n.U,n.C,n.Q,n.n=g.U,g.C,g.Q,g.n;n.pivot=Rm@g.pivot+c;n.V=n.V-n.pivot;n.fr=Rm;return n
def apply(name,p,parts,e):
    G={g.name:g for g in parts};R,lod,abd,ceph,Lc=e['R'],e['lod'],e['abd'],e['ceph'],e['Lc'];rs=np.random.default_rng(21);cx,cy,cz=p['ceph'];ax,ay,az=p['abd'];on=e['on'];new=[]
    def onc(s,t):
        P=ceph(np.array([s]),np.array([t%1]))[0];a=ceph(np.array([s]),np.array([(t+.01)%1]))[0]-P;b=ceph(np.array([s+.01]),np.array([t%1]))[0]-P;n=unit(np.cross(a,b));return P,n*np.sign(n@(P-np.array([0,0,cz]))+1e-9)
    def thorns(q,f,n,l0,l1,reg='fang',back=.5,s0=.15,s1=.9,tw=.22):
        for i in range(n if lod<2 else 0):
            P,nn=f(rs.uniform(s0,s1),rs.uniform(-tw,tw));d=unit(nn+[0,.15,-back]);l=rs.uniform(l0,l1);r=l*.13;surf(q,tube([P-nn*.03,P+nn*l*.4,P+nn*l*.6+d*l*.35,P+nn*l*.55+d*l*.9],[r*1.6,r,r*.55,r*.04],wob=.08),R(7),R(7),reg)
    if name=='reaper':
        q=Part('x1');thorns(q,onc,11,.12,.26,s0=.25,s1=.85,tw=.17);new.append(q.done());q=Part('abx1');q.pivot=np.zeros(3)
        for i in range(9): # dorsal blades
            s=.14+.72*i/8;P,n=on(s,0.);l=.16+.10*np.sin(np.pi*i/8);surf(q,tube([P-[0,.03,0],P+[0,l*.6,-l*.15],P+[0,l,-l*.7]],[l*.20,l*.13,l*.01],1.),R(7),R(7),'fang')
        for i in range(3):P=np.array([0,p['abdy'],-2*az]);d=np.array([(i-1)*.35,.25-.2*abs(i-1),-1]);surf(q,tube([P+[0,0,.1],P+d*.25,P+d*.5+[0,.12,0]],[.05,.03,.002]),R(9),R(8),'fang')
        new.append(q.done())
        q=Part('x2') # split vertical mouth where a face should be
        for sd in(-1,1):
            surf(q,tube([(sd*.03,cy*.75,Lc*.84),(sd*.075,cy*.45,Lc*.98),(sd*.08,cy*.0,Lc*1.03),(sd*.03,-cy*.5,Lc*.98)],[.035,.045,.045,.03]),R(12),R(8),'flesh')
            for i in range(9 if lod<2 else 0):u=i/8;o=np.array([sd*(.045+.03*np.sin(np.pi*u)),cy*(.68-1.1*u),Lc*(.90+.13*np.sin(np.pi*u))]);surf(q,tube([o,o+[-sd*.03,0,.045],o+[-sd*.065,-.012,.075]],[.013,.010,.001]),R(5),6,'fang')
        surf(q,ell((0,cy*.1,Lc*.93),(.06,cy*.55,.05)),R(8),R(8),'flesh',shade=.25);new.append(q.done())
    if name in('bellymaw',):
        parts=[g for g in parts if g.name!='abdomen'];K=5;P0=np.array([0,.02,-.04])
        st=Part('abx0');surf(st,ell((0,.05,-.16),(.17,.16,.17)),R(12),R(14),'abd');surf(st,ell((0,.10,-.42),(.24,.22,.26)),R(12),R(14),'flesh',shade=.7);new.append(st.done())
        for k in range(K):
            th=2*np.pi*k/K;hw=np.pi/K*1.04;g=Part(f'petal{k}',P0);g.dir=np.array([np.sin(th),np.cos(th),0]);g.open=1.15+.18*((k*2)%3)
            def sh(rr):
                def f(s,t):
                    a=th+(t*2-1)*hw*(1-.0*s);s=np.clip(s,1e-4,1-1e-4);pr=np.sin(np.pi*np.clip(.10+s*.90,0,1)**.9)**.62*rr;x=ax*pr*np.sin(a);y=ay*pr*np.cos(a);z=-2*az*s*1.08-.05;P=np.stack([x,y,z],-1);P=P*(1+(fbm(P,3.2,3,k)*.05)*(rr>.95))[...,None];P[...,1]+=p['abdy']*np.clip(s*3,0,1)**.8;return P
                return f
            surf(g,sh(1.),R(24),R(9),'abd',ur=(k/K,(k+1)/K),ao=lambda P,N:.62+.38*np.clip(N[...,1]*.6+.5,0,1),cards=int(34*e['hk']),clen=.07,cw=.06,even=True);surf(g,sh(.90),R(20),R(7),'flesh',even=True,shade=.85)
            for t in(0.,1.): # rims + teeth
                s=np.linspace(.12,1,8);E_=sh(.95)(s,np.full(8,t));surf(g,tube(E_,[.028,.034,.034,.03,.018]),R(16),R(6),'flesh')
                for i in range(11 if lod<2 else 0):
                    u=.20+.78*i/11;Pn=sh(.95)(np.array([u]),np.array([t]))[0];c=np.array([0,p['abdy'],Pn[2]]);inn=unit(c-Pn);l=.085+.075*np.sin(i*1.9+k)**2+.05*(u>.7);tv=np.array([0,0,-1.]);surf(g,tube([Pn-inn*.01,Pn+inn*l*.55+tv*l*.15,Pn+inn*l*.95+tv*l*.55],[l*.15,l*.11,l*.008]),R(5),6,'fang')
            for i in range(6 if lod<2 else 0):u=.35+.1*i;Pn=sh(.88)(np.array([u]),np.array([.5]))[0];inn=unit(np.array([0,p['abdy'],Pn[2]])-Pn);l=.10;surf(g,tube([Pn,Pn+inn*l*.5,Pn+inn*l+[0,0,-.05]],[.016,.011,.001]),R(5),6,'fang')
            new.append(g.done())
        q=Part('x1');thorns(q,onc,8,.08,.18,s0=.2,s1=.7);new.append(q.done())
    if name=='pustule':
        q=Part('abxglow');q.pivot=np.zeros(3);q.em=.012;q.tr=.9;C=[]
        for i in range(60):
            s,t=rs.uniform(.10,.92),rs.uniform(-.34,.34);P,n=on(s,t);r=rs.uniform(.05,.17)
            if all(np.linalg.norm(P-c)>(r+k)*.78 for c,k in C):C.append((P,r));el_=ell((0,0,0),(r,r*.86,r*.94));c_=P+n*r*.16;surf(q,(lambda s_,t_,el_=el_,c_=c_,r=r,i=i:el_(s_,t_)*(1+.34*fbm(el_(s_,t_),.55/r,2,i))[...,None]+c_),R(10),R(12),'egg')
        new.append(q.done());q=Part('xglow');q.em=.012;q.tr=.8
        for i in range(9):P,n=onc(rs.uniform(.2,.72),rs.uniform(-.2,.2));r=rs.uniform(.025,.06);surf(q,ell(P+n*r*.3,(r,)*3),R(7),R(9),'egg')
        new.append(q.done())
        q=Part('abx2')
        for i in range(12):P,n=on(rs.uniform(.3,.85),.5+rs.uniform(-.2,.2));l=rs.uniform(.12,.34);surf(q,tube([P+[0,.02,0],P+[0,-l*.6,0],P+[0,-l,0]],[.014,.005,.009]),R(8),6,'egg')
        new.append(q.done())
    if name=='thousand':
        def beads(f,n,q,r0,r1,tw,s0,s1):
            C=[]
            for i in range(n*8):
                if len(C)>=n:break
                s,t=rs.uniform(s0,s1),rs.uniform(-tw,tw);P,nn=f(s,t);r=r0+(r1-r0)*rs.uniform()**2.5
                if all(np.linalg.norm(P-c)>(r+k)*1.08 for c,k in C):C.append((P,r));surf(q,ell(P+nn*r*.25,(r,)*3),R(6,4),R(8,5),'eye')
        q=Part('eyes1');beads(onc,46 if lod<2 else 14,q,.010,.036,.24,.30,.97);new.append(q.done());q=Part('eyesab');beads(on,64 if lod<2 else 18,q,.012,.050,.32,.06,.92);new.append(q.done())
    if name=='boneking':
        q=Part('abx1')
        for i in range(9): # rib cage grown over the abdomen
            s=.10+.80*i/8;c=np.array([0,p['abdy']*min(1,s*3)**.8,-2*az*s]);pr=np.sin(np.pi*np.clip(s,.05,.95))**.72
            for sd in(-1,1):
                pts=[c+np.array([sd*np.sin(a)*ax*pr*1.12+sd*.01,np.cos(a)*ay*pr*1.16+.02,-.03+.10*a/3]) for a in(.0,.5,1.05,1.6,2.15,2.55)];surf(q,tube(pts,[.050,.042,.036,.032,.026,.004],wob=.08),R(16),R(7),'silk')
            l=.16+.16*np.sin(np.pi*i/8);P=c+[0,ay*pr*1.16,0];surf(q,ell(P,(.075,.06,.06)),R(6),R(8),'silk');surf(q,tube([P,P+[0,l*.6,-l*.2],P+[0,l*1.05,-l*.75]],[.045,.030,.003],wob=.1),R(8),R(7),'silk')
        new.append(q.done());q=Part('x1')
        for sd in(-1,1): # crown of horns
            for i,(s,x,l,o) in enumerate(((.80,.07,.52,.10),(.72,.14,.62,.40),(.62,.20,.50,.75),(.50,.25,.36,1.0))):
                y=e['top'](x*cx/.34,s*Lc);P=np.array([sd*x*cx/.34,y-.03,s*Lc]);d=unit(np.array([sd*o*.75,1.,-.25]));surf(q,tube([P,P+d*l*.35,P+d*l*.65+[sd*.05,0,.03],P+d*l*.85+[-sd*.02,.06,.16]],[.058,.045,.030,.003],wob=.12),R(12),R(8),'silk')
            surf(q,tube([(sd*.05,cy*.9,Lc*.35),(sd*cx*.55,cy*.95,Lc*.55),(sd*cx*.52,cy*.62,Lc*.86),(sd*cx*.22,cy*.35,Lc*1.02)],[.05,.075,.06,.03],wob=.1),R(12),R(8),'silk')
            for i in range(4):o=np.array([sd*(.05+.035*i),-cy*.05-.0*i,Lc*(1.02-.03*i)]);surf(q,tube([o+[0,.05,-.04],o+[0,-.06,.05],o+[0,-.17,.03]],[.022,.016,.002]),R(6),6,'silk')
        new.append(q.done())
    if name=='twin':
        hd=[g for g in parts if g.name in('cheliL','cheliR','palpL','palpR')];parts=[g for g in parts if g not in hd and g.name!='eyes']
        for k,sd in((0,-1),(1,1)):
            a=sd*.50;Y=np.array([[np.cos(a),0,np.sin(a)],[0,1,0],[-np.sin(a),0,np.cos(a)]]);c=np.array([sd*.17,.10 if k else -.02,.30]);h=Part('hd')
            def hf(s,t):
                a_=2*np.pi*t;pr=np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.6;x=.235*pr*np.sin(a_)*(1-.2*s);y=np.cos(a_);y=np.where(y>0,.235*y*(1+.18*np.exp(-((s-.7)/.18)**2)),.17*y)*pr;P=np.stack([x,y,Lc*.45+s*Lc*.60],-1);P[...,1]+=fbm(P,5,3,k+3)*.02-.045*np.exp(-((s-.55)/.05)**2)*(np.cos(a_)>0);return P
            surf(h,hf,R(20),R(20),'ceph',cards=int(60*e['hk']),clen=.06,cw=.05,lift=.3)
            for i in range(9 if lod<2 else 0):s,t=rs.uniform(.25,.7),rs.uniform(-.2,.2);P=hf(np.array([s]),np.array([t]))[0];n=unit(P-np.array([0,0,Lc*.75]));l=rs.uniform(.08,.2);surf(h,tube([P-n*.02,P+n*l*.5,P+n*l+[0,0,-l*.7]],[l*.18,l*.11,l*.01]),R(6),6,'fang')
            surf(h,ell((0,-.07,Lc*.98),(.09,.09,.07)),R(7),R(8),'flesh',shade=.35);h.done();q=turn(h,Y,c,f'x{k}');del q.fr;new.append(q)
            ey=Part('ey');C=[]
            for i in range(300):
                if len(C)>=15:break
                s,t=rs.uniform(.74,.96),rs.uniform(-.21,.21);P=hf(np.array([s]),np.array([t]))[0];r=.010+.024*rs.uniform()**2
                if P[1]>.03 and all(np.linalg.norm(P-u)>(r+w)*1.05 for u,w in C):C.append((P,r));surf(ey,ell(P,(r,)*3),R(7,4),R(9,5),'eye')
            ey.done();q=turn(ey,Y,c,f'eyes{k}');del q.fr;new.append(q)
            for g in hd:
                if g.name[:4]=='palp' and (g.name[-1]=='L')!=(sd>0):continue
                new.append(turn(g,Y,c,g.name+str(k)))
        q=Part('abx1');thorns(q,on,26,.14,.36,s0=.1,s1=.9,tw=.24);new.append(q.done());q=Part('x9');thorns(q,onc,8,.12,.24,s0=.15,s1=.45);new.append(q.done())
    if name=='abyss':
        parts=[g for g in parts if g.name!='abdomen'];q=Part('abx1') # abdomen hangs under the body on a stalk
        surf(q,tube([(0,.0,.04),(0,.02,-.12),(0,-.12,-.26),(0,-.42,-.28)],[.055,.045,.035,.05]),R(14),R(9),'leg',vr=(.12,.42));c=np.array([0,-1.0,-.28])
        for i in range(7): # cage of ribs around the glowing sac
            a=2*np.pi*i/7;d=np.array([np.sin(a),0,np.cos(a)]);surf(q,tube([c+[0,.60,0]+d*.04,c+[0,.42,0]+d*.30,c+[0,.05,0]+d*.44,c+[0,-.36,0]+d*.30,c+[0,-.66,0]+d*.05+[0,-.05*(i%3),0]],[.032,.030,.028,.022,.003]),R(16),R(7),'fang')
        new.append(q.done());q=Part('abxglow');q.em=.13;q.tr=.8;surf(q,ell(c,(.33,.47,.33)),R(18),R(20),'egg');new.append(q.done());q=Part('abx3')
        surf(q,tube([c+[0,.22,.06],c+[.08,.10,.15],c+[.04,-.12,.17],c+[-.06,-.24,.08],c+[-.02,-.16,-.04]],[.05,.085,.08,.05,.01]),R(14),R(9),'flesh',shade=.25)
        for i in range(10 if lod<2 else 0):a=i*.63;o=c+np.array([np.sin(a)*.12,-.62,np.cos(a)*.12]);l=.35+.5*rs.uniform();surf(q,tube([o,o+[rs.normal()*.05,-l*.5,rs.normal()*.05],o+[rs.normal()*.1,-l,rs.normal()*.1]],[.012,.007,.001]),R(8),5,'flesh')
        new.append(q.done())
        q=Part('x1');thorns(q,onc,10,.10,.30,s0=.2,s1=.8,tw=.2);new.append(q.done())
    if name=='hive':
        a=G['abdomen'];parts=[g for g in parts if g.name!='abdomen'];rs2=np.random.default_rng(4);H=[]
        for i in range(4000):
            if len(H)>=46:break
            s,t=rs2.uniform(.12,.93),rs2.uniform(-.36,.36);P,n=on(s,t);r=rs2.uniform(.05,.125)
            if all(np.linalg.norm(P-c)>(r+k)*1.12 for c,_,k in H):H.append((P,n,r))
        p['holes']=H;HP=np.array([h[0] for h in H]);HR=np.array([h[2] for h in H]);q=Part('abdomen')
        def hv(s,t):
            P=abd(s,t);sh=P.shape;Q=P.reshape(-1,3);d=np.linalg.norm(Q[:,None]-HP[None],axis=2)/HR[None];m=d.min(1);c=np.array([0,p['abdy'],-az]);n=unit(Q-c);dep=HR[d.argmin(1)];k=np.clip((1.0-m)/.30,0,1);Q=Q-n*(k*k*(3-2*k)*dep*1.15)[:,None]+n*(np.exp(-((m-1.08)/.16)**2)*dep*.28)[:,None];return Q.reshape(sh)
        def ao(P,N):
            Q=P.reshape(-1,3);c=np.array([0,p['abdy'],-az]);S=Q.shape[0];g,h=P.shape[0],P.shape[1];return (.55+.45*np.clip(N[...,1]*.6+.55,0,1))*DK[(g,h)]
        DK={}
        n1,n2=(96,110) if lod==0 else (48,54) if lod==1 else (22,24)
        gg=np.linspace(0,1,n1+1);gg=.35*gg+.65*(.5-.5*np.cos(np.pi*gg));S_,T_=np.meshgrid(gg,np.linspace(0,1,n2+1),indexing='ij');Q=abd(S_,T_).reshape(-1,3);m=(np.linalg.norm(Q[:,None]-HP[None],axis=2)/HR[None]).min(1).reshape(S_.shape);DK[(n1+1,n2+1)]=.10+.90*np.clip((m-.62)/.36,0,1)
        surf(q,hv,n1,n2,'abd',ao=ao,cards=int(120*e['hk']),clen=.08,cw=.06,lift=.3);q.V.append(np.zeros((0,3)));q.N.append(np.zeros((0,3)));q.U.append(np.zeros((0,2)));q.C.append(np.zeros(0));q.Q.append(np.zeros((0,4),int));new.append(q.done())
        q=Part('eyesab') # things looking out of the holes
        for i,(P,n,r) in enumerate(H):
            if i%2==0:
                o=P-n*r*.42
                for j in range(4):u=unit(np.cross(n,[0,1,.3]));w=np.cross(n,u);surf(q,ell(o+u*r*(.28*(j%2)-.14)*1.2+w*r*(.24*(j//2)-.12),(r*.10,)*3),R(5,4),R(7,5),'eye')
        new.append(q.done());q=Part('x1');thorns(q,onc,9,.10,.24,s0=.2,s1=.8);new.append(q.done())
    return parts+new
