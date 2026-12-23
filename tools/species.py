import numpy as np
from mesh import *
D=dict(hair=1.,ceph=(.27,.15,.30),abd=(.34,.29,.46),abdy=.10,lump=.02,legs=[(.62,.60,.62),(.58,.55,.58),(.48,.45,.50),(.62,.60,.68)],r=.045,reach=[1.34,1.26,1.1,1.44],ang=[24,66,110,150],h=.36,eyes='wolf',chel=(.085,.26),fang=.20,spk=0,teeth=5,joint=1.)
SP={
'spiderling':dict(D,ceph=(.24,.16,.25),abd=(.33,.31,.38),r=.036,hair=.35,h=.34,teeth=0),
'stalker':dict(D,barb=4,ceph=(.29,.14,.33),abd=(.24,.17,.44),r=.047,legs=[(.86,.82,.80),(.90,.86,.84),(.72,.68,.70),(.78,.74,.78)],reach=[1.90,2.0,1.64,1.81],ang=[32,74,104,140],h=.27,hair=1.1,eyes='stalk',chel=(.10,.27),fang=.25,lump=.03),
'widow':dict(D,ceph=(.19,.12,.24),abd=(.42,.44,.47),abdy=.24,r=.026,legs=[(.86,.80,.80),(.66,.62,.62),(.46,.44,.48),(.82,.78,.72)],reach=[1.48,1.21,.95,1.46],h=.46,hair=.10,eyes='row',chel=(.055,.17),fang=.15,teeth=3,lump=.012),
'tarantula':dict(D,ceph=(.33,.18,.38),abd=(.41,.36,.55),r=.080,legs=[(.62,.60,.58),(.58,.55,.55),(.52,.48,.52),(.66,.62,.64)],reach=[1.49,1.43,1.30,1.61],h=.36,hair=2.6,eyes='cluster',chel=(.125,.34),fang=.31,teeth=6),
'jumper':dict(D,ceph=(.31,.25,.36),abd=(.29,.24,.42),r=.055,legs=[(.46,.42,.40),(.40,.36,.36),(.38,.34,.36),(.46,.42,.44)],reach=[1.03,.96,.89,1.06],h=.26,hair=1.9,eyes='jump',chel=(.095,.22),fang=.17),
'weaver':dict(D,ceph=(.18,.12,.24),abd=(.44,.36,.44),abdy=.24,r=.030,legs=[(.92,.86,.88),(.86,.80,.82),(.52,.48,.50),(.80,.76,.78)],reach=[1.70,1.58,1.13,1.60],h=.46,spk=11,hair=.6,eyes='row',chel=(.06,.19),fang=.17,teeth=3),
'nightmare':dict(D,barb=5,ceph=(.22,.17,.36),abd=(.19,.17,.64),abdy=.08,r=.033,lump=.06,legs=[(1.25,1.2,1.15),(1.15,1.1,1.1),(1.0,.95,1.0),(1.2,1.15,1.15)],reach=[2.1,2.04,1.8,2.22],h=.85,hair=.35,eyes='horror',chel=(.085,.30),fang=.40,teeth=9),
'albino':dict(D,barb=4,ceph=(.23,.14,.33),abd=(.27,.22,.46),r=.034,legs=[(.92,.88,.92),(.84,.80,.84),(.74,.70,.74),(.92,.88,.92)],reach=[1.82,1.77,1.48,1.88],h=.38,hair=.22,eyes='none',chel=(.10,.33),fang=.34,teeth=9,lump=.035),
'colossus':dict(D,barb=5,ceph=(.38,.24,.42),abd=(.46,.38,.60),r=.085,lump=.06,legs=[(1.05,1.0,.95),(.98,.94,.9),(.86,.82,.82),(1.05,1.0,1.0)],reach=[1.95,1.89,1.70,2.08],h=.85,hair=1.5,spk=20,eyes='cluster',chel=(.145,.42),fang=.40,teeth=8),
'broodmother':dict(D,barb=5,ceph=(.36,.24,.42),abd=(.70,.60,.95),abdy=.32,r=.074,lump=.045,legs=[(1.1,1.05,1.0),(1.0,.95,.92),(.92,.88,.9),(1.15,1.1,1.1)],reach=[1.95,1.95,1.89,2.24],h=.74,hair=1.2,spk=12,eyes='horror',chel=(.15,.42),fang=.46,teeth=9)}
SCALE=dict(spiderling=.24,jumper=.55,widow=.62,albino=.75,weaver=.85,stalker=1.,tarantula=1.15,nightmare=1.35,broodmother=2.75,colossus=4.1)
def build(name,lod=0,q=None):
    global rng
    if name=='voidmother':import voidq;return voidq.build(name,lod)
    import mesh;mesh.rng=np.random.default_rng(7)
    p=SP[name];q=q or [1,.62,.38][lod];hk=[1,.28,0][lod]*p['hair'];parts=[];R=lambda n,m=3:max(m,int(round(n*q)));fine=lod==0
    cx,cy,cz=p['ceph'];ax,ay,az=p['abd'];lump=p['lump'];Lc=2*cz;skull=p['eyes']=='horror';jump=p['eyes']=='jump'
    pits=[(.30,.11),(.45,.13),(.60,.11)]
    def width(s):return cx*np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.62*(1-.36*np.clip((s-.6)/.4,0,1)**1.2)
    def ceph(s,t):
        a=2*np.pi*t;prof=np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.62;w=width(s);x=w*np.sin(a);y=np.cos(a);head=np.exp(-((s-.78)/.17)**2)
        hy=cy*prof*(.78+.42*head+.35*jump*head);yy=np.where(y>0,hy*np.abs(y)**.85,-cy*.55*prof*np.abs(y));up=np.clip(y*3,0,1);k=np.abs(x)/cx
        gro=np.exp(-((s-.40)/.085)**2-(k/.12)**2)*cy*.34
        an=np.arctan2(k,(s-.40)*2.2);rad=np.maximum(0,np.cos(an*7))**3*np.clip(k*3.2,0,1)*np.clip(1.15-np.hypot(k,(s-.4)*2.2),0,1)*cy*.13
        cer=np.exp(-((np.abs(s-.60-.10*k)/.022)**2))*cy*.09*np.clip(k*4,0,1) # cervical groove
        P=np.stack([x,yy-(gro+rad+cer)*up,Lc*s],-1)
        if skull: # sunken temples, brow ridges
            P[...,1]-=up*cy*.42*np.exp(-((s-.70)/.07)**2-((k-.44)/.16)**2);P[...,1]+=up*cy*.22*np.exp(-((s-.80)/.05)**2-((k-.30)/.18)**2)
            P[...,0]*=1-.20*np.exp(-((s-.68)/.08)**2)
        P[...,1]+=fbm(P,5/cx*.27,3,3)*cy*(.05+.05*(name in('colossus','albino')));return P
    def top(x,z):
        t=np.linspace(-.25,.25,81);P=ceph(np.full(81,z/Lc),t);i=np.argmin(np.abs(P[:,0]-x));return P[i,1]
    c=Part('ceph');aoC=lambda P,N:.55+.45*np.clip(N[...,1]*.8+.45,0,1)
    surf(c,ceph,R(28),R(26),'ceph',ao=aoC,cards=int(170*hk),clen=.050+.014*p['hair'],cw=.055,hdir=(0,.1,-1),hmask=lambda s,t,P:P[:,1]>-.03,lift=.30)
    surf(c,tube([(0,0,.05),(0,.02,-.06)],[cx*.16,cx*.13]),R(4),R(8),'fang')
    zz=p.get('zz',[.70,.56,.42,.28]);att=[p.get('attov',{}).get(i_,(float(width(np.array(z)))*.80,-cy*.18,Lc*z)) for i_,z in enumerate(zz)]
    for (x,y,z),an in zip(att,p['ang']):
        for sd in(-1,1):
            d=np.array([sd*np.sin(np.radians(an)),-.05,np.cos(np.radians(an))]);o=np.array([sd*x*.62,y-.01,z])
            surf(c,tube([o,o+d*x*.3,o+d*x*.62],[p['r']*1.15,p['r']*1.55,p['r']*1.12]),R(6),R(9),'leg',vr=(0,.12))
    # maw: lips + dark throat between chelicerae
    m0=np.array([0,-cy*.42,Lc*.90]);surf(c,ell(m0,(cx*.30,cy*.42,cz*.16)),R(8),R(10),'fang',shade=.35)
    for sd in(-1,1):surf(c,tube([m0+[sd*cx*.24,.0,-.06],m0+[sd*cx*.27,-cy*.35,.03],m0+[sd*cx*.10,-cy*.62,.07]],[cx*.10,cx*.12,cx*.05]),R(7),R(8),'leg',vr=(.0,.12),cards=int(16*hk),clen=.06,cw=.04,hdir=(-sd*.6,-.6,.5))
    parts.append(c.done())
    e=Part('eyes');k=cx/.29;E_=[]
    W=dict(wolf=[(.055,.915,.036),(.115,.84,.030),(.035,.965,.020),(.085,.955,.019)],stalk=[(.050,.945,.036),(.118,.875,.030),(.028,.985,.020),(.086,.965,.022),(.072,.885,.014),(.030,.890,.012)],row=[(.03,.93,.026),(.085,.90,.023),(.028,.965,.022),(.075,.955,.020)],
      cluster=[(.022,.80,.024),(.060,.80,.020),(.03,.87,.024),(.070,.86,.019)],horror=[(.030,.985,.026),(.078,.965,.034),(.128,.915,.026),(.052,.925,.019),(.100,.905,.015),(.150,.850,.021),(.020,.900,.016),(.070,.865,.023),(.118,.835,.013),(.040,.835,.012),(.092,.800,.018),(.145,.780,.012),(.014,.800,.014),(.060,.760,.010)],stare=[],jump=[],none=[])[p['eyes']]
    for i,(x,z,r) in enumerate(W):
        for sd in(-1,1):
            z_=min(z*Lc,Lc*.985);Y=top(x*k,z_)-r*k*.22;j=np.array([sd*x*k,Y,z_]);big=False
            surf(e,ell(j,(r*k,)*3),R(9,5),R(12,6),'eye')
            if big and fine: # eyelid ridge
                a_=np.linspace(0,2*np.pi,9);pa=[j+[np.sin(b)*r*k*1.02,np.cos(b)*r*k*1.02,r*k*(.18+.0*b)] for b in a_];surf(c2:=Part('x'),tube(pa,[r*k*.20]*3),16,6,'ceph',vr=(.6,.7),shade=.6);c2.done();parts[0].V=np.concatenate([parts[0].V,c2.V]);parts[0].N=np.concatenate([parts[0].N,c2.N]);parts[0].U=np.concatenate([parts[0].U,c2.U]);parts[0].C=np.concatenate([parts[0].C,c2.C]);parts[0].Q=np.concatenate([parts[0].Q,c2.Q+parts[0].n]);parts[0].n+=c2.n
    if jump:
        for x,y,z,r,g in[(.078,.165,.965,.080,'eye'),(.195,.19,.90,.042,'eye'),(.215,.25,.66,.026,'eye'),(.20,.235,.78,.014,'eye')]:
            for sd in(-1,1):surf(e,ell((sd*x,y,z*Lc),(r,)*3),R(11,5),R(14,6),g)
    parts.append(e.done())
    rl=np.random.default_rng(5);bc=unit(rl.normal(size=(70,3)));brood=name=='broodmother'
    def abd(s,t):
        a=2*np.pi*t;s=np.clip(s,1e-4,1-1e-4);pr=np.sin(np.pi*s**(.86 if name!='nightmare' else 1.05))**.72;x=ax*pr*np.sin(a);y=ay*pr*np.cos(a);z=-2*az*s+p.get('abz',0);P=np.stack([x,y,z],-1)
        n=unit(np.stack([x/ax**2,y/ay**2,(z+az)/az**2+0*x],-1));u=unit(np.stack([x/ax,y/ay,(z+az)/az],-1));dsp=fbm(P,.77/ax,3,11)*lump;up=np.clip(np.cos(a)*2,0,1)
        for ps,pw in pits:dsp=dsp-up*ax*.055*np.exp(-((s-ps)/.028)**2-((np.abs(np.sin(a))-pw*2)/.075)**2) # sigilla
        dsp=dsp-ax*.035*np.exp(-((s-.30)/.02)**2)*np.clip(-np.cos(a)*2,0,1) # epigastric furrow
        if brood:dd=(u[...,None,:]*bc).sum(-1);dsp=dsp+.075*np.exp((dd.max(-1)-1)*70)*np.clip(.55-u[...,1]*.45,0,1)-.02*np.abs(np.sin(a*3+s*6))*up
        if name=='nightmare':dsp=dsp+.036*np.abs(np.sin(s*np.pi*9))**.7*pr*np.clip(1.2-up*.6,0,1)-.03+up*.05*np.exp(-(np.sin(a)/.16)**2)*(.5+.5*np.cos(s*np.pi*18))
        if name=='albino':dsp=dsp-.012*np.abs(np.sin(s*31+fbm(P,3,2,4)))
        P=P+n*(dsp*pr)[...,None];P[...,1]+=p['abdy']*np.clip(s*3,0,1)**.8;return P
    a=Part('abdomen');aoA=lambda P,N:.52+.48*np.clip(N[...,1]*.7+.5,0,1)
    surf(a,abd,R(36 if brood or name=='nightmare' else 28),R(32 if brood else 26),'abd',ao=aoA,cards=int(430*hk),clen=(.060+.016*p['hair'])*(1.3 if brood else 1),cw=.065,hdir=(0,0,-1),lift=.28)
    ye=p['abdy']-ay*.10;s0=-2*az;f=ax/.34
    for x,y,l in[(.035,0,.10),(.025,-.045,.07),(.05,-.03,.12)]:
        for sd in(-1,1):surf(a,tube([(sd*x*f,ye+y*f,s0+.05),(sd*x*f*1.5,ye+y*f,s0-l*f*.7)],[.026*f,.010*f]),R(4),R(7),'leg',vr=(.75,.95))
    def on(s,t):P0=abd(np.array([s]),np.array([t%1]))[0];e_=.01;n=np.cross(abd(np.array([s]),np.array([t%1+e_]))[0]-P0,abd(np.array([s+e_]),np.array([t%1]))[0]-P0);n=unit(n);return P0,n*np.sign((n@(P0-np.array([0,p['abdy'],-az])))+1e-9)
    if p['spk'] and lod<2:
        rs=np.random.default_rng(3)
        for i in range(p['spk']):
            s=.16+.66*i/p['spk'] if name=='weaver' else rs.uniform(.14,.86);t=[-.17,.17][i%2]+rs.uniform(-.03,.03) if name=='weaver' else rs.uniform(-.22,.22)
            P0,n=on(s,t);n=unit(n+[0,.1,-.4]);l=rs.uniform(.10,.25)*(1.25 if name!='weaver' else .85);r=l*.15;g=np.array([0,.02,-.09])*l/.2
            surf(a,tube([P0-n*.05,P0+n*l*.35,P0+n*l*.7+g*.5,P0+n*l+g*1.6],[r*1.5,r*.85,r*.5,r*.05],wob=.08),R(7),R(8),'fang')
    if brood: # translucent egg clutch glued to the back
        rs=np.random.default_rng(9)
        for i in range(34 if lod==0 else 12 if lod==1 else 0):
            t=rs.normal(0,.075);s=np.clip(rs.normal(.74,.10),.5,.93);P0,n=on(s,t);r=rs.uniform(.045,.085);surf(a,ell(P0+n*r*.45,(r,r*1.1,r)),R(6,4),R(8,5),'egg')
    if name=='colossus' and lod<2: # old battles: arrows & a blade
        rs=np.random.default_rng(12)
        for i in range(9):
            P0,n=on(rs.uniform(.2,.75),rs.uniform(-.2,.2));n=unit(n+rs.normal(size=3)*.35);L=.20;q0=P0-n*.03;surf(a,tube([q0,q0+n*L],[.0055,.0055]),3,5,'leg',vr=(.2,.3),shade=.8)
            for u_ in(unit(np.cross(n,[0,0,1.])),unit(np.cross(n,[1.,0,0]))):b=q0+n*L*.78;V=np.array([b-u_*.020,b+u_*.020,b+u_*.020+n*.05,b-u_*.020+n*.05]);a.add(V,np.repeat(np.cross(n,u_)[None],4,0),np.repeat(reguv('silk',np.array([.5]),np.array([.5])),4,0),.8,[[0,1,2,3]])
    if name in('colossus','broodmother','tarantula') and lod<2: # torn silk rags hanging from belly
        rs=np.random.default_rng(4)
        for i in range(10):
            P0,_=on(rs.uniform(.25,.8),.5+rs.uniform(-.22,.22));l=rs.uniform(.10,.34);surf(a,tube([P0+[0,.03,0],P0+[rs.normal()*.02,-l*.5,rs.normal()*.03],P0+[rs.normal()*.03,-l,rs.normal()*.05]],[.010,.005,.0015],.35),R(6),4,'silk')
    parts.append(a.done())
    cr,cl=p['chel'];f0=np.array([cr*.95,-cy*(.62 if skull else .50 if p['eyes']=='stalk' else .22),Lc*.93])
    for sd,nm in((1,'cheliL'),(-1,'cheliR')):
        pv=f0*np.array([sd,1,1.]);g=Part(nm,pv);b=[pv+np.array(v) for v in((0,.01,-.05),(sd*cr*.12,-cl*.15,cr*.80),(sd*cr*.18,-cl*.55,cr*1.05),(sd*cr*.04,-cl,cr*.60))]
        surf(g,tube(b,[cr*.72,cr*1.04,cr*.98,cr*.62],wob=.018),R(14),R(14),'ceph',vr=(.52,.95),cards=int(46*hk)+(8 if fine and p['hair']>.2 else 0),clen=.065,cw=.045,hdir=(0,-1,.25),lift=.28,ao=lambda P,N:.5+.5*np.clip(N[...,2]*.5+.5,0,1))
        L=p['fang'];t0=pv+np.array([0,-cl*.93,cr*.78]);tip=t0+np.array([-sd*L*.20,-L*.98,-L*.30])
        surf(g,tube([t0,t0+[sd*L*.05,-L*.35,L*.17],t0+[-sd*L*.03,-L*.74,L*.05],tip],[cr*.42,cr*.31,cr*.18,cr*.02]),R(14),R(10),'fang')
        for i in range(p['teeth'] if lod<2 else 0): # cheliceral teeth on inner edge
            y=-cl*(.42+.55*i/max(1,p['teeth']-1));o=pv+np.array([-sd*cr*.55,y,cr*(.95-.25*i/p['teeth'])]);l=cr*(.55+.35*np.sin(i*2.1+sd));surf(g,tube([o+[sd*cr*.2,0,-cr*.05],o+[-sd*l*.4,-l*.35,l*.25],o+[-sd*l*.55,-l*.95,l*.2]],[cr*.13,cr*.09,cr*.008]),R(5),R(6),'fang',shade=1.)
        if lod==0 and name not in('spiderling','jumper') and (name not in RE.NAMES or RE.SCL[name]>2.5): # venom thread + drop
            l=.05+.05*(sd>0)+.12*(p['fang']>.3);surf(g,tube([tip+[0,.012,0],tip+[0,-l*.6,.004],tip+[0,-l,0]],[.0035,.0014,.0018]),4,5,'egg');surf(g,ell(tip+[0,-l-.006,0],(.0075,.012,.0075)),5,6,'egg')
        parts.append(g.done())
    hand=name=='nightmare'
    for sd,nm in((1,'palpL'),(-1,'palpR')):
        pv=np.array([sd*cx*.50,-cy*.12,Lc*.88]);g=Part(nm,pv);u=p['legs'][0][0]*(.34 if hand else .42);r=p['r']*.82
        K=[pv*np.array([.7,1,.95]),pv+np.array([sd*u*.55,u*.45,u*.50]),pv+np.array([sd*u*.52,u*.05,u*1.20]),pv+np.array([sd*u*.22,-u*.45,u*1.45])]
        for i in range(3):surf(g,tube([K[i],(K[i]+K[i+1])/2,K[i+1]],[r*.75,r*1.1,r*.72]),R(7),R(9),'leg',vr=(.12+.2*i,.32+.2*i),cards=int(14*hk),clen=.06,cw=.045,hdir=K[i+1]-K[i],lift=.4)
        if hand:
            for j in range(5):
                a_=(j-2)*.42;d=unit(np.array([np.sin(a_)*.9-sd*.1,-.75,np.cos(a_)*.55]));o=K[3];l=.15*(1.15-.12*abs(j-2));k1=o+d*l;k2=k1+unit(d+[0,-.5,-.1])*l*.85;k3=k2+unit(d+[0,-1.2,-.5])*l*.75
                surf(g,tube([o,k1,k1+(k2-k1)*.05,k2,k3],[r*.42,r*.36,r*.42,r*.28,r*.05]),R(10),R(6),'leg',vr=(.75,1.))
        parts.append(g.done())
    r=p['r'];sp_=p['hair']>.1
    prof=dict(femur=[.80,1.22,1.34,1.14,.80],tibia=[.86,1.16,1.10,.66,.92,.98,.82,.62],meta=[.62,.58,.46,.36,.30,.18])
    r0=r
    for i,LL in enumerate(p['legs']):
        r=r0*p.get('rm',[1]*9)[i]
        for nm,L,vr,hn in zip(('femur','tibia','meta'),LL,((.12,.42),(.42,.72),(.72,1.)),(20,20,15)):
            g=Part(f'leg{i}_{nm}');bow=.05 if nm=='femur' else 0
            st=p.get('style',{}).get(i,p.get('style',{}).get('all'))
            import custom as CU
            if nm=='meta' and st=='scythe':CU.scythe(g,L,r,R,lod);parts.append(g.done());continue
            if nm=='meta' and st=='lance':CU.lance(g,L,r,R,lod);parts.append(g.done());continue
            if st=='bone' or st=='lance':CU.boneseg(g,L,r*(1. if nm!='meta' else .72),R,nm,lod)
            if p.get('barb') and lod<2:CU.barbs(g,L,r*(1. if nm!='meta' else .55),bow,p['barb'],i,nm,R)
            surf(g,tube([(0,0,0),(0,L*bow,L*.33),(0,L*bow,L*.67),(0,0,L)],[x*r for x in prof[nm]],wob=.02),R(10),R(9,4),'leg',vr=vr,ao=lambda P,N:.55+.45*np.clip(N[...,1]*.6+.55,0,1),cards=int(hn*hk*(L/.6)),clen=.050+.55*r,cw=.030+.35*r,hdir=(0,0,1),lift=.40)
            if nm!='femur' and lod<2:surf(g,ell((0,0,0),(r*(.80 if nm=='tibia' else .60),)*3),R(6),R(8),'leg',vr=(.30,.36),shade=.62) # joint membrane
            if sp_ and lod==0:
                rs=np.random.default_rng(i*7+len(nm))
                for j in range(4):
                    z=(.2+.2*j+rs.uniform(-.05,.05))*L;an=(j%2)*2.6-1.3+rs.uniform(-.4,.4);d=np.array([np.sin(an),np.cos(an)*.8,.8]);d/=np.linalg.norm(d);o=np.array([0,L*bow*.8,z]);l=.04+r*.95;V=o+d*r*.4;s_=unit(np.cross(d,[0,1,.3]))*r*.085
                    g.add(np.array([V-s_,V+s_,V+d*l+s_*.1,V+d*l-s_*.1]),np.repeat(np.cross(s_,d)[None],4,0),reguv('fang',np.array([0,.2,.2,0]),np.array([.3,.3,.9,.9])),.8,[[0,1,2,3]])
            if nm=='meta' and lod<2:
                for sd in(-1,1):surf(g,tube([(0,0,L*.985),(sd*r*.25,r*.1,L+r*.35),(sd*r*.42,-r*.75,L+r*1.15)],[r*.17,r*.12,r*.008]),R(4),5,'fang')
            parts.append(g.done())
    if 'custom' in p:import custom as CU;EX=dict(abd=abd,ceph=ceph,top=top,Lc=Lc,R=R,hk=hk,lod=lod,att=att,on=on);parts=CU.apply(name,p,parts,EX) if name in CU.SCL else parts
    if name in('broodmother','twin','hive','abyss','colossus','boneking') or p.get('as',name) in MO.SCL:
        EX=dict(abd=abd,ceph=ceph,top=top,Lc=Lc,R=R,hk=hk,lod=lod,att=att,on=on)
        if p.get('as',name) in MO.SCL:parts=MO.apply(p.get('as',name),p,parts,EX)
        else:MO.crown(name,p,EX,parts,*{'broodmother':(.70,6,'fang',9),'twin':(.55,3,'fang',9),'hive':(.55,5,'fang',0),'abyss':(.60,5,'fang',0),'colossus':(.34,3,'fang',5,False),'boneking':(.62,4,'silk',9)}[name])
    if name in RE.NAMES:parts=RE.extra(name,p,parts,dict(Lc=Lc,R=R,hk=hk,lod=lod,abd=abd,on=on))
    if p.get('snout'):import real as RE_;parts=RE_.apply(name,p,parts,dict(Lc=Lc,R=R,hk=hk,lod=lod))
    if name in BX.NAMES:parts=BX.apply(name,p,[x for x in parts if x.n],dict(abd=abd,ceph=ceph,top=top,Lc=Lc,R=R,hk=hk,lod=lod,att=att,on=on))
    parts=[x for x in parts if x.n];return dict(p=p,parts=parts,att=att,name=name)
def quads(b):return sum(len(g.Q)*(2 if g.name[:3]=='leg' else 1) for g in b['parts'])
def basis(d,up=(0,1,0)):
    d=unit(d);x=np.cross(up,d);n=np.linalg.norm(x);x=np.array([1.,0,0]) if n<1e-4 else x/n;return np.stack([x,np.cross(d,x),d],1)
def legik(A,F,L1,L2,L3,out=None,arm=None):
    if arm is not None: # weapon limb: elbow up and out, blade hangs forward-down
        ank=F-unit(np.asarray(arm,float))*L3;v=ank-A;dist=np.clip(np.linalg.norm(v),abs(L1-L2)+.02,(L1+L2)*.985);v=unit(v);ank=A+v*dist;an=np.arccos(np.clip((L1*L1+dist*dist-L2*L2)/(2*L1*dist),-1,1));up=unit(np.array([np.sign(out[0])*.75,1.,-.15]));pole=unit(up-v*(up@v));return A+(v*np.cos(an)+pole*np.sin(an))*L1,ank,ank+unit(F-ank)*L3
    h=(F-A)*[1,0,1];hu=unit(h) if np.linalg.norm(h)>1e-3 else out;w=np.clip((F[1]-A[1]+.25)/.45,0,1)
    d0=hu*(-.34)+np.array([0,.94,0]);d1=unit(A-F)+np.array([0,.35,0]);ank=F+unit(d0*(1-w)+d1*w)*L3
    v=ank-A;dist=np.clip(np.linalg.norm(v),abs(L1-L2)+.02,(L1+L2)*.985);v=unit(v);ank=A+v*dist;ca=(L1*L1+dist*dist-L2*L2)/(2*L1*dist);an=np.arccos(np.clip(ca,-1,1));up=np.array([0,1.,0])+hu*.001;pole=unit(up-v*(up@v))
    knee=A+(v*np.cos(an)+pole*np.sin(an))*L1;return knee,ank,ank+unit(F-ank)*L3
def axr(a,t):
    a=unit(np.asarray(a,float));K=np.array([[0,-a[2],a[1]],[a[2],0,-a[0]],[-a[1],a[0],0]]);return np.eye(3)+np.sin(t)*K+(1-np.cos(t))*K@K
rx=lambda a:np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]]);rz=lambda a:np.array([[np.cos(a),-np.sin(a),0],[np.sin(a),np.cos(a),0],[0,0,1]]);ry=lambda a:np.array([[np.cos(a),0,np.sin(a)],[0,1,0],[-np.sin(a),0,np.cos(a)]])
def rest(b,i,sd):
    p=b['p'];an=np.radians(p['ang'][i])
    if i in p.get('arms',()):x,y,z=p['armrest'];return np.array([sd*x,p['h']+y,p['ceph'][2]*2+z])
    return np.array([sd*np.sin(an)*p['reach'][i],0,np.cos(an)*p['reach'][i]+p['ceph'][2]])
def pose(b,step=None,feet=None,chel=0.,abdp=0.,pitch=0.,h=None,palp=0,roll=0.,fang=0.,sway=0.,maw=0.,armd=None):
    p=b['p'];h=p['h'] if h is None else h;out=[];B=rz(roll)@rx(pitch);bt=np.array([0,h,0.])
    for g in b['parts']:
        if g.name.startswith('leg'):continue
        r=np.eye(3)
        if g.name=='abdomen':r=ry(sway)@rx(abdp)
        if g.name.startswith('cheli'):sd=1 if g.name[5]=='L' else -1;r=rz(sd*chel*.45)@rx(-chel*.9)
        if g.name.startswith('petal'):r=ry(sway)@rx(abdp)@axr(np.cross([0,0,-1.],g.dir),maw*g.open)
        if g.name.startswith('abx'):r=ry(sway)@rx(abdp)
        if g.name.startswith('tail'):
            j=int(g.name[4]);tr=np.eye(3);T_={q.name:q for q in b['parts']};at=T_['tail0'].pivot
            for m in range(j+1):
                tr=tr@rx(.44)
                if m<j:at=at+tr@(T_[f'tail{m+1}'].pivot-T_[f'tail{m}'].pivot)
            out.append((g,B@tr,B@at+bt));continue
        if hasattr(g,'fr'):r=g.fr@r@g.fr.T
        if g.name.startswith('palp'):r=rx(-palp*(1 if g.name[-1]=='L' else .7))
        out.append((g,B@r,B@g.pivot+bt))
    G={g.name:g for g in b['parts']}
    for i in range(len(p['legs'])):
        for sd in(-1,1):
            an=np.radians(p['ang'][i]);o=np.array([sd*np.sin(an),0,np.cos(an)]);A=np.array(b['att'][i])*[sd,1,1]+o*b['att'][i][0]*.2;A=B@A+bt;F=rest(b,i,sd)
            if step is not None and (i+(sd>0))%2==0:F=F+np.array([0,.16*step,.14*step])
            if feet and (i,sd) in feet:F=np.array(feet[(i,sd)],float)
            K,An,Ft=legik(A,F,*p['legs'][i],out=o,arm=((armd or {}).get(sd,p.get('armd',(0,-.8,.6)))*np.array([sd,1,1]) if i in p.get('arms',()) else None))
            for nm,o_,e in(('femur',A,K),('tibia',K,An),('meta',An,Ft)):out.append((G[f'leg{i}_{nm}'],basis(e-o_),o_))
    return out
THREAT=lambda b,k=1.:{(0,s):rest(b,0,s)*(1-k)+k*np.array([s*b['p']['reach'][0]*.42,b['p']['h']+b['p']['legs'][0][0]*1.35,b['p']['ceph'][2]*2+b['p']['reach'][0]*.35]) for s in(-1,1)}|{(1,s):rest(b,1,s)*(1-k*.8)+k*.8*np.array([s*b['p']['reach'][1]*.9,b['p']['h']+b['p']['legs'][1][0]*.6,b['p']['ceph'][2]*2+b['p']['reach'][1]*.30]) for s in(-1,1)}

import more as MO;import custom as _c;SP.update(_c.NEW(D));SCALE.update(_c.SCL)
SP.update(MO.NEW(D));SCALE.update(MO.SCL)

import bossx as BX
for k_,v_ in BX.SPEC.items():SP[k_]=dict(SP[k_],**v_)
SCALE.update(voidmother=4.6)
import real as RE;SP.update(RE.NEW(SP,D));SCALE.update(RE.SCL);[SP[k_].__setitem__('as',v_) for k_,v_ in RE.AS.items()]
import voidq as _vq
SP['voidmother']=dict(D,**_vq.P)
