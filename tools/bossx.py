"""Signature anatomy: every boss gets its own silhouette and one moving thing nobody else has.
Part names drive the animation: head*, jaw*, halo* (dir = axis, open = speed), veilL0.., swayL0.., core*."""
import numpy as np
from mesh import *
import more as _M;_M.STYLE['broodmother']='albino'
from more import spike,shard,sheet,merge,fnd
A=lambda *v:np.array(v,float)
def cranium(c,r,brow=.22,seed=5):
    """a skull seen from the front: +z is the face"""
    c=A(*c);rx_,ry_,rz_=r;k=rx_/.5
    def f(s,t):
        a=2*np.pi*t;d=np.stack([np.sin(np.pi*s)*np.sin(a),np.sin(np.pi*s)*np.cos(a),np.cos(np.pi*s)],-1);P=d*A(.5,.47,.66);g=np.clip(d[...,2],0,1);P[...,0]*=1-.42*g**2;P[...,1]*=1-.30*g**2
        for sd in(-1,1):m=np.linalg.norm(P-A(sd*.27,.10,.42),axis=-1);P=P-d*(brow*np.exp(-(m/.15)**2))[...,None]
        m=np.linalg.norm(P-A(0,-.06,.62),axis=-1);P=P-d*(.12*np.exp(-(m/.08)**2))[...,None];P=P+fbm(P,4,3,seed)[...,None]*d*.012;return P*A(rx_/.5,ry_/.47,rz_/.66)+c
    return f
def skull_ao(c,r):
    c=A(*c);R=A(*r)/A(.5,.47,.66);return lambda P,N:.30+.70*np.clip(1-1.15*sum(np.exp(-(np.linalg.norm((P-c)/R-A(sd*.25,.09,.33),axis=-1)/.13)**2) for sd in(-1,1)),0,1)
def blade_row(q,P0,P1,n,l,r,d,R,reg='fang'):
    for i in range(n):u=i/max(1,n-1);surf(q,spike(A(*P0)*(1-u)+A(*P1)*u,d,l*(.7+.5*((i*5)%3)/2),r),R(5),6,reg)
def eyeball(q,q2,c,d,r,R,lod): # white ball, burning iris, slit
    c=A(*c);d=unit(A(*d));surf(q,ell(c,(r,)*3),R(12),R(14),'flesh',shade=1.25);surf(q2,ell(c+d*r*.52,(r*.62,)*3),R(9),R(12),'egg');u=unit(np.cross(d,[0,1,.01]));w=np.cross(u,d);surf(q,tube([c+d*r*1.13-w*r*.42,c+d*r*1.17,c+d*r*1.13+w*r*.42],[r*.03,r*.13,r*.03]),R(6),6,'leg',shade=.05)
def fingers(q,o,d,l,r,R,reg='fang',n=5,sd=1):
    d=unit(A(*d));u=unit(np.cross(d,[0,1,0.]));w=np.cross(u,d)
    for j in range(n):
        a=(j-(n-1)/2)*.30;k=unit(d+u*a*1.2+w*.25);m=l*(1.15-.14*abs(j-1.6));p1=o+k*m*.42+w*m*.10;p2=p1+unit(d+u*a*.7-w*.35)*m*.38;p3=p2+unit(d*.6-w*1.1)*m*.42
        surf(q,tube([o,p1,p2,p3],[r,r*.72,r*.55,r*.03],wob=.10),R(13),R(7),reg)
        for pt in(p1,p2):surf(q,ell(pt,(r*.95,)*3),R(5),R(6),reg)
def voidmother(p,parts,e):
    R,lod=e['R'],e['lod'];rs=np.random.default_rng(3);new=[];cx,cy,cz=p['ceph'];Lc=e['Lc'];on=e['on'];ab=p['abdy'];az=p['abd'][2]
    def P_(n,pv=(0,0,0),em=0,dir=None,open=0):
        q=Part(n,pv);q.em=em
        if dir is not None:q.dir=A(*dir);q.open=open
        new.append(q);return q
    parts=[g for g in parts if g.name[:4] not in('palp','eyes') and g.name[:5]!='cheli' and g.name not in('xglow','abxglow','abx1','xr','abxr')]
    ZT=.86 # the torso stands on the front of the body
    q=P_('x1');sp=[(0,.05,.45),(0,.42,.52),(0,.86,.60),(0,1.30,.74),(0,1.66,.90)];S_=PI(np.linspace(0,1,5),np.array(sp))
    surf(q,tube(sp,[.30,.13,.105,.115,.10],wob=.06),R(26),R(12),'leg',vr=(.1,.6))
    for i in range(11): # vertebrae with thorns
        c=S_(.18+.78*i/10);l=.16+.26*np.sin(np.pi*(i+1)/12);surf(q,ell(c+A(0,0,-.05),(.125,.055,.12)),R(6),R(9),'fang');surf(q,spike(c+A(0,.0,-.12),(0,.55,-1),l,.045,(0,.25,0)),R(8),6,'fang')
    for i in range(7): # an open cage around the hole in her chest
        u=.40+.075*i;c=S_(u);w=.34+.15*np.sin(np.pi*(i+1)/8);gap=.10+.10*np.sin(np.pi*(i+1)/8);dz=.50+.10*np.sin(np.pi*i/6)
        for sd in(-1,1):surf(q,tube([c+A(sd*.05,0,-.04),c+A(sd*w*.85,.05,.02),c+A(sd*w,.0,.24),c+A(sd*w*.62,-.06,dz*.95),c+A(sd*gap,-.10,dz)],[.036,.044,.040,.032,.010],wob=.07),R(18),R(7),'fang')
    for sd in(-1,1): # shoulders, collar bones
        surf(q,tube([(0,1.42,.80),(sd*.26,1.50,.88),(sd*.50,1.44,.84)],[.07,.075,.10],wob=.08),R(10),R(9),'fang');surf(q,ell((sd*.54,1.42,.82),(.17,.16,.17)),R(12),R(12),'silk')
        for i in range(5):surf(q,spike((sd*(.52+.05*i),1.52-.02*i,.86-.09*i),(sd*(.35+.15*i),1,-.25*i),.62-.07*i,.055,(sd*.12,.15,-.1)),R(11),R(7),'fang')
        for i in range(4):y=.30-.10*i;surf(q,tube([(sd*.24,y+.12,.62-.06*i),(sd*.36,y-.10,.66),(sd*.30,y-.45-.1*i,.70)],[.05,.035,.003]),R(9),6,'silk') # tattered loin plates
    q=P_('core1',(0,.98,.98),.0);surf(q,ell((0,.98,.98),(.155,)*3),R(14),R(16),'leg',shade=.02)
    for k,(rad,th,ax) in enumerate(((.255,.022,(.25,1,.2)),(.335,.012,(-.45,1,-.1)),(.20,.016,(1,.25,.3)))):
        q=P_(f'halo{k+2}',(0,.98,.98),.16,ax,(2.6,-1.7,3.4)[k]);n=unit(A(*ax));u=unit(np.cross(n,[0,0,1.]));w=np.cross(n,u);a=np.linspace(0,2*np.pi,13);surf(q,tube([A(0,.98,.98)+(u*np.cos(b)+w*np.sin(b))*rad for b in a],[th]*4),R(30),6,'egg')
    # head: a porcelain mask, too long, with a mouth that opens sideways
    hp=A(0,1.70,.92);q=P_('head1',hp);surf(q,tube([hp+A(0,-.10,-.04),hp+A(0,.14,.05),hp+A(0,.30,.06)],[.10,.075,.09],wob=.1),R(10),R(9),'leg',vr=(.1,.5));c=hp+A(0,.46,.16)
    def mask(s,t):
        a=2*np.pi*t;pr=np.sin(np.pi*np.clip(s,1e-4,1-1e-4))**.55;y=.50-1.02*s;x=.215*pr*np.sin(a)*(1-.50*np.clip((s-.42)/.58,0,1)**1.2);z=np.where(np.cos(a)>0,.20,.15)*pr*np.cos(a)*(1-.25*s);P=np.stack([x,y,z],-1);f=np.cos(a)>0
        for sd in(-1,1): # slanted sockets
            u=(P[...,0]-sd*.085)*np.cos(.45)-sd*(P[...,1]-.03)*-np.sin(.45);v=(P[...,1]-.03)*np.cos(.45)-sd*(P[...,0]-sd*.085)*np.sin(.45);P[...,2]-=f*.15*np.exp(-(u/.078)**2-(v/.050)**2)
        P[...,2]-=f*.10*np.exp(-(P[...,0]/.022)**2)*np.clip((-.10-P[...,1])*12,0,1);P[...,2]+=f*.03*np.exp(-(P[...,0]/.03)**2)*np.exp(-((P[...,1]-.20)/.14)**2);return P+c
    surf(q,mask,R(44),R(44),'fang',even=True,ao=lambda P,N:.42+.58*np.clip(1-1.1*sum(np.exp(-(((P[...,0]-c[0]-sd*.085)/.06)**2+((P[...,1]-c[1]-.03)/.055)**2)) for sd in(-1,1))*(P[...,2]>c[2]),0,1))
    qe=P_('eyes_h',hp)
    for sd in(-1,1):
        surf(qe,tube([c+A(sd*.030,-.005,.150),c+A(sd*.085,.035,.142),c+A(sd*.150,.082,.092)],[.005,.030,.005]),R(10),8,'eye')
        for i in range(3):surf(qe,ell(c+A(sd*(.05+.035*i),.18+.05*i,.165-.03*i),(.013,)*3),R(5),6,'eye')
        # horns: out, back, up, in
        surf(q,tube([c+A(sd*.13,.28,-.02),c+A(sd*.46,.42,-.16),c+A(sd*.74,.82,-.20),c+A(sd*.66,1.34,-.05),c+A(sd*.40,1.66,.10)],[.085,.090,.070,.045,.003],wob=.09),R(30),R(10),'silk')
        surf(q,tube([c+A(sd*.15,.12,-.06),c+A(sd*.46,.10,-.20),c+A(sd*.72,.30,-.34),c+A(sd*.86,.66,-.34)],[.06,.058,.040,.003],wob=.09),R(20),R(9),'silk')
        surf(q,tube([c+A(sd*.14,-.05,-.04),c+A(sd*.34,-.12,-.10),c+A(sd*.48,-.02,.02),c+A(sd*.50,.10,.16)],[.045,.040,.026,.003],wob=.09),R(14),R(8),'silk')
        j=P_('jawL' if sd>0 else 'jawR',c+A(sd*.05,-.30,.02));o=j.pivot;K=[o,o+A(sd*.13,-.12,.12),o+A(sd*.10,-.36,.16),o+A(-sd*.02,-.56,.08)];surf(j,tube(K,[.060,.055,.040,.004],wob=.08),R(18),R(9),'fang');m=PI(np.linspace(0,1,4),np.array(K))
        for i in range(7 if lod<2 else 3):b=m(.22+.11*i);surf(j,spike(b,(-sd,-.25,.15),.11-.008*i,.013),R(5),5,'fang')
    for i in range(9): # crown of spires
        a=(i/8-.5)*2.1;l=.36+.42*np.exp(-(a/.55)**2);surf(q,spike(c+A(.17*np.sin(a),.34+.10*np.cos(a),-.04),(np.sin(a)*.9,np.cos(a)+.15,-.12),l,.034),R(10),6,'fang')
    # a broken ring turns behind the head
    hc=A(0,2.18,.62);q=P_('halo0',hc,.14,(0,.12,1),.22)
    for i in range(14):
        a=2*np.pi*i/14;d=A(np.sin(a),np.cos(a),0);l=.26+.20*(i%2)+.16*(i%7==0);surf(q,shard(hc+d*.98,d,l,l*.13),R(8),5,'egg',even=True)
    q=P_('halo1',hc,.0,(0,.12,1),-.10)
    for i in range(9):
        a0=2*np.pi*i/9;K=[hc+A(np.sin(a0+u)*1.18,np.cos(a0+u)*1.18,-.05) for u in(0,.14,.28,.42)];surf(q,tube(K,[.010,.045,.050,.006],wob=.1),R(12),R(6),'fang')
    # torn wings of nothing
    for sd,s in((1,'L'),(-1,'R')):
        for i,(ox,oy,sx,sy,sz,l) in enumerate(((.20,1.46,1.0,1.05,-.55,2.5),(.20,1.22,1.25,.25,-.75,2.4),(.18,.92,.95,-.35,-.85,1.9))):
            pv=A(sd*ox,oy,.62);q=P_(f'veil{s}{i}',pv);d=unit(A(sd*sx,sy,sz));u=np.linspace(0,1,8);lead=pv+np.outer(u,d*l)+np.outer(np.sin(np.pi*u),A(0,.38,.10));rag=np.array([.10,.55,.80,.62,.98,.70,.86,.03]);tr=lead+np.outer(rag*l*.46,unit(A(-sd*.12,-1,-.30)));surf(q,sheet(lead,tr,.08,(0,0,1)),R(26),R(10),'silk',even=True)
            surf(q,tube(lead,[.050,.042,.028,.004],wob=.07),R(20),R(7),'fang')
            for j in(2,4,6):m_=(lead[j]+tr[j])/2+A(0,0,.05);surf(q,tube([lead[j],m_,tr[j]+A(0,-.12,0)],[.020,.013,.002]),R(9),5,'fang')
    # long hands
    for sd,s in((1,'L'),(-1,'R')):
        pv=A(sd*.50,1.22,.80);q=P_(f'sway{s}0',pv);el=pv+A(sd*.62,-.42,.22);wr=el+A(-sd*.12,-.16,.86);surf(q,tube([pv,(pv+el)/2+A(0,.05,0),el],[.075,.062,.055],wob=.07),R(12),R(8),'leg',vr=(.1,.5));surf(q,tube([el,(el+wr)/2+A(0,.04,0),wr],[.058,.050,.042],wob=.07),R(12),R(8),'leg',vr=(.4,.8));surf(q,ell(el,(.075,)*3),R(7),R(8),'fang');surf(q,spike(el,(sd*.4,.5,-1),.34,.04),R(8),6,'fang');surf(q,ell(wr,(.075,.05,.085)),R(8),R(9),'fang');fingers(q,wr+A(0,0,.04),(-sd*.10,-.25,1),.62,.030,R,sd=sd)
    # abdomen: split open along the back, something looks out
    q=P_('abx1');ql=P_('abxglow',(0,0,0),.12)
    for i in range(13):
        s=.10+.80*i/12
        for sd in(-1,1):P,n=on(s,sd*(.045+.055*np.sin(np.pi*(i+.5)/13)));l=.34+.62*np.sin(np.pi*(i+1)/14);surf(q,spike(P,unit(n+A(sd*.75,.1,-.35)),l,.062,(sd*.05,.15,-.45)),R(13),R(7),'fang')
    for i in range(9):P,n=on(.14+.09*i,0.);surf(ql,ell(P-n*.02,(.075*np.sin(np.pi*(i+1)/10)+.02,.05,.12)),R(7),R(9),'egg')
    P,n=on(.50,0.);q3=P_('abx3');qi=P_('eyesab');c2=P+n*.05;surf(q3,ell(c2,(.24,.19,.27)),R(16),R(18),'flesh',shade=1.2);surf(qi,ell(c2+n*.075,(.135,.135,.15)),R(10),R(14),'eye');surf(q3,tube([c2+n*.215+A(0,0,.13),c2+n*.235,c2+n*.215+A(0,0,-.13)],[.004,.032,.004]),R(8),6,'leg',shade=.02)
    for i in range(16):a=2*np.pi*i/16;d=A(np.sin(a)*.25,0,np.cos(a)*.29);surf(q3,spike(c2+d+n*.02,unit(d*1.2+n*.45),.19,.03,(-np.sin(a)*.4,.5,-np.cos(a)*.4)),R(7),6,'fang')
    for i in range(18 if lod<2 else 7):P,n=on(rs.uniform(.25,.95),.5+rs.uniform(-.24,.24));l=rs.uniform(.5,1.3);w=rs.normal(size=3)*.12;surf(q,tube([P,P+w*[1,0,1]+A(0,-l*.45,-l*.10),P+w*[2,0,2]+A(0,-l,-l*.35)],[.036,.022,.002]),R(12),6,'silk')
    for sd in(-1,1): # glowing seams down the flanks
        for k in(.13,.22):a=[on(s,sd*k+.012*np.sin(s*20)) for s in np.linspace(.08,.92,9)];surf(ql,tube([P+n*.004 for P,n in a],[.004,.014,.016,.012,.004]),R(26),5,'egg')
    for g in parts: # stilts of black glass
        if g.name.startswith('leg') and g.name[3]!='0':
            i=int(g.name[3]);k=g.name.split('_')[1];L=p['legs'][i][dict(femur=0,tibia=1,meta=2)[k]];r=p['r']
            if k=='meta':merge(g,lambda t:surf(t,tube([(0,0,L*.52),(0,r*.9,L*.74),(0,0,L*1.0)],[r*.40,r*1.15,r*.05],1.6),R(12),R(7),'fang'))
            if k=='femur':merge(g,lambda t:[surf(t,spike((0,r*.9,L*z),(0,1,.5),.30-.05*j,.036,(0,.1,.5)),R(8),6,'fang') for j,z in enumerate((.35,.58,.80))])
            if k=='tibia':merge(g,lambda t:surf(t,spike((0,0,0),(0,1,-.55),.44,.055,(0,.2,.1)),R(10),R(7),'fang'))
    return parts,new
def rest_(name,p,parts,e):
    R,lod=e['R'],e['lod'];rs=np.random.default_rng(8);new=[];cx,cy,cz=p['ceph'];Lc=e['Lc'];on=e['on'];ax,ay,az=p['abd'];ab=p['abdy'];onc=fnd(e,e['ceph'],A(0,0,cz))
    def P_(n,pv=(0,0,0),em=0,dir=None,open=0):
        q=Part(n,pv);q.em=em
        if dir is not None:q.dir=A(*dir);q.open=open
        new.append(q);return q
    drop=lambda *k:[g for g in parts if not g.name.startswith(k)]
    if name=='colossus': # fists
        parts=drop('palp')
        for g in parts:
            if g.name.startswith('leg0'):
                k=g.name.split('_')[1];L=p['legs'][0][dict(femur=0,tibia=1,meta=2)[k]]
                if k=='meta':merge(g,lambda t:[surf(t,(lambda s,u,f=ell((0,0,L*.80),(.27,.25,.30)):f(s,u)*(1+.10*fbm(f(s,u),4,3,2))[...,None]),R(18),R(18),'ceph',shade=.9)]+[surf(t,spike((np.sin(a)*.20,np.cos(a)*.18,L*.80+z),(np.sin(a),np.cos(a),z*2),.24,.075),R(7),7,'fang') for a in np.arange(0,6.2,.9) for z in(-.08,.14)])
                if k=='tibia':merge(g,lambda t:[surf(t,tube([(0,0,L*.12),(0,.02,L*.5),(0,0,L*.95)],[.17,.23,.20],wob=.06),R(12),R(12),'leg',vr=(.4,.7),cards=int(40*e['hk']),clen=.12,cw=.09,hdir=(0,0,1))]+[surf(t,tube([(.23*np.sin(a),.23*np.cos(a),L*z) for a in np.linspace(0,6.283,9)],[.03]*3),R(20),6,'fang') for z in(.45,.62)])
                if k=='femur':merge(g,lambda t:surf(t,tube([(0,0,L*.05),(0,.03,L*.5),(0,0,L*.95)],[.16,.21,.17],wob=.06),R(12),R(12),'leg',vr=(.1,.4),cards=int(40*e['hk']),clen=.12,cw=.09,hdir=(0,0,1)))
        q=P_('x5')
        for sd in(-1,1):surf(q,tube([(sd*cx*.45,-cy*.5,Lc*.95),(sd*cx*.85,-cy*.4,Lc*1.35),(sd*cx*.95,cy*.6,Lc*1.55),(sd*cx*.75,cy*1.5,Lc*1.42)],[.085,.08,.055,.004],wob=.08),R(20),R(9),'fang')
        q=P_('abx5')
        for i in range(16):P,n=on(rs.uniform(.05,.85),rs.uniform(-.2,.2));l=rs.uniform(.18,.42);surf(q,tube([P-n*.06,P+n*l*.4,P+n*l*.7+A(0,l*.2,0)],[l*.45,l*.32,l*.03],wob=.2),R(10),R(8),'ceph')
    if name=='reaper': # a cowl, a white face
        parts=drop('palp','eyes','xr');q=P_('x5')
        def hood(s,t):
            a=(t-.5)*4.5;w=cx*(1.55+.35*np.sin(np.pi*s))*(1-.0*s);z=-.10+s*(Lc+.42);y=cy*(1.05+1.0*np.sin(np.pi*np.clip(s*.8+.1,0,1)))*np.cos(a)+.10*s*(np.cos(a)>0)*np.cos(a);return np.stack([w*np.sin(a)*(1-.35*s**3),y+.02*np.sin(a*9+s*5),z],-1)
        surf(q,hood,R(18),R(26),'silk',even=True,shade=.8)
        hp=A(0,cy*.1,Lc*.95);q=P_('head1',hp);c=hp+A(0,.06,.16);surf(q,cranium(c,(.155,.20,.20),.20),R(30),R(30),'fang',ao=skull_ao(c,(.155,.20,.20)),shade=1.1);qe=P_('eyes_h',hp);[surf(qe,ell(c+A(sd*.075,.035,.115),(.020,)*3),R(7),R(8),'eye') for sd in(-1,1)]
        for sd in(-1,1):j=P_('jawL' if sd>0 else 'jawR',c+A(sd*.06,-.12,.04));o=j.pivot;surf(j,tube([o,o+A(sd*.06,-.14,.14),o+A(0,-.30,.16)],[.034,.030,.003]),R(12),R(7),'fang')
        for sd,s in((1,'L'),(-1,'R')):
            for i in range(3):pv=A(sd*cx*(.9-.15*i),cy*1.3,Lc*(.62-.32*i));q=P_(f'veil{s}{i}',pv);u=np.linspace(0,1,8);lead=pv+np.outer(u,A(sd*.42,-.30,-.95-.2*i));rag=np.array([.5,.9,.7,1.05,.75,1.1,.6,.1]);surf(q,sheet(lead,lead+np.outer(rag,A(sd*.10,-.62,-.12)),.05,(sd,0,0)),R(20),R(8),'silk',even=True)
    if name=='thousand': # one eye rules the others
        parts=drop('palp','xr','cheli');hp=A(0,cy*.2,Lc*.90);q=P_('head1',hp);qi=P_('eyes_h',hp);c=hp+A(0,.06,.14);qg=P_('head2',hp,.12);eyeball(q,qg,c,(0,.05,1),.27,R,lod)
        for i in range(22):a=2*np.pi*i/22;d=A(np.sin(a),np.cos(a),.35);surf(q,spike(c+d*.235,unit(d+A(0,0,.55)),.15+.07*(i%2),.030,(-np.sin(a)*.5,-np.cos(a)*.5,.4)),R(8),6,'fang')
        for i in range(12):
            sd=1 if i%2 else -1;s='L' if sd>0 else 'R';P,n=(on(.18+.06*i,sd*(.05+.02*(i%5))) if i>=4 else onc(.35+.08*i,sd*.09));q=P_(f'sway{s}{i%10}' if i<10 else f'sway{s}{i-10}x',P);q2=P_(q.name+'g',P,.12);l=.45+.42*((i*7)%5)/4;d=unit(n+A(sd*.5,.6,.15*(i%3)));T=P+d*l+A(0,.05,.18);surf(q,tube([P,P+d*l*.45+A(0,.08,-.05),T],[.045,.024,.030],wob=.12),R(12),R(7),'flesh');eyeball(q,q2,T,d+A(0,-.2,1.2),.085+.03*(i%3),R,lod)
    if name=='hive': # it hums
        q=P_('abxglow',(0,0,0),.10)
        for i,(P,n,r) in enumerate(p.get('holes',[])):
            if i%2:surf(q,ell(P-n*r*.75,(r*.62,)*3),R(7),R(8),'egg')
        for k in range(3):
            c=A(0,.55+.2*k,-.9);q=P_(f'halo{k}',c,0,((.15,1,.1),(-.3,1,.2),(.1,1,-.35))[k],(1.7,-2.3,1.2)[k])
            for i in range(9):a=i*2*np.pi/9+rs.uniform(-.2,.2);r=1.15+.35*rs.uniform();o=c+A(np.sin(a)*r,rs.uniform(-.45,.45),np.cos(a)*r);t=A(np.cos(a),0,-np.sin(a))*(1 if k!=1 else -1);surf(q,ell(o,(.032,.030,.032)),5,6,'leg',shade=.6);surf(q,tube([o,o-t*.09],[.030,.006]),4,6,'abd');[surf(q,sheet([o,o+A(0,.07*w,0)-t*.02,o+A(0,.10*w,0)-t*.08],[o,o+A(0,.03*w,0)-t*.08,o+A(0,.06*w,0)-t*.13]),3,2,'silk',even=True,shade=1.4) for w in(1,.55)]
    if name=='broodmother': # sacks that move, a mouth that splits
        parts=drop('palp','cheli');hp=A(0,-cy*.1,Lc*.92)
        for sd,s in((1,'L'),(-1,'R')):
            for k in(0,1):
                pv=hp+A(sd*.10,(.08,-.10)[k],0);j=P_('jaw'+s+(str(k) if k else ''),pv);l=(.52,.42)[k];K=[pv,pv+A(sd*.24,-.02,.14),pv+A(sd*.26,-.14-.10*k,.34),pv+A(sd*.03,-.30-.14*k,l)];surf(j,tube(K,[.095,.090,.060,.004],wob=.06),R(20),R(10),'fang');m=PI(np.linspace(0,1,4),np.array(K))
                for i in range(6 if lod<2 else 2):surf(j,spike(m(.35+.1*i),(-sd,-.1,.1),.10,.018),R(5),5,'fang')
        q=P_('x5');surf(q,ell(hp+A(0,-.02,.02),(.16,.16,.10)),R(9),R(12),'flesh',shade=.45)
        for i in range(9):
            sd=1 if i%2 else -1;P,n=on(.22+.075*i,sd*(.20+.05*(i%3)));q=P_(f'sway{"L" if sd>0 else "R"}{i}',P);l=.28+.25*rs.uniform();c=P+n*.10+A(0,-l,0);r=.13+.06*(i%3);surf(q,tube([P,P+n*.10+A(0,-l*.4,0),c+A(0,r*.8,0)],[.03,.020,.03]),R(8),6,'flesh');surf(q,(lambda s,t,f=ell(c,(r,r*1.25,r)):f(s,t)),R(12),R(14),'flesh',shade=1.1);q2=P_(q.name+'g',P,.09)
            for j in range(6):d=unit(rs.normal(size=3));surf(q2,ell(c+d*r*.86,(r*.34,)*3),R(6),R(7),'egg')
        q=P_('abx5')
        for i in range(8 if lod<2 else 0): # the young ride along
            P,n=on(rs.uniform(.1,.6),rs.uniform(-.13,.13));P=P+n*.05;surf(q,ell(P,(.05,.04,.06)),6,8,'leg');surf(q,ell(P+A(0,.01,-.08),(.06,.055,.07)),6,8,'leg')
            for k in range(8):a=k*np.pi/4+.4;d=A(np.sin(a),0,np.cos(a));surf(q,tube([P,P+d*.10+A(0,.06,0),P+d*.17-n*.03],[.009,.008,.002]),5,4,'leg')
    if name=='twin': # two necks, two natures
        for g in parts:
            m=g.name[-1] if g.name!='x1' else '1'
            if (g.name in('x0','x1','eyes0','eyes1') or g.name[:4] in('chel','palp')) and m in'01':
                sd=-1 if m=='0' else 1;o=A(sd*.30,.34 if sd>0 else .10,.42);g.pivot=g.pivot+o
                if sd>0 and g.name in('x1',) or sd>0 and g.name[:4]=='chel': # second head wears bone
                    u=g.U.copy();g.U=np.stack([.75+.004+np.mod(u[:,0]*3.,1)*.242,.75+.004+np.mod(u[:,1]*3.,1)*.117],1);g.C=np.clip(g.C*1.1,0,1)
        for k,sd in((0,-1),(1,1)):
            y=.34 if sd>0 else .10;q=P_(f'x{k+3}');K=[(sd*.10,0,Lc*.62),(sd*.22,y*.45,Lc*.98),(sd*.40,y*.85,Lc*1.06),(sd*.52,y+.02,Lc*1.18)];surf(q,tube(K,[.20,.14,.125,.13],wob=.07),R(20),R(12),'flesh' if k==0 else 'leg',shade=.9);m=PI(np.linspace(0,1,4),np.array(K))
            for i in range(6):surf(q,spike(m(.2+.13*i)+A(0,.10,0),(sd*.15,1,-.35),.24,.036),R(8),6,'fang')
    if name=='abyss': # drowned choir: a mask and long threads
        parts=drop('palp');hp=A(0,cy*.2,Lc*.92);q=P_('head1',hp);c=hp+A(0,.05,.10);surf(q,cranium(c,(.17,.25,.17),.24),R(30),R(30),'silk',ao=skull_ao(c,(.17,.25,.17)));qe=P_('eyes_h',hp);[surf(qe,ell(c+A(sd*.085,.045,.10),(.028,)*3),R(7),R(8),'eye') for sd in(-1,1)]
        for i in range(10):
            sd=1 if i%2 else -1;a=i*.63;pv=A(np.sin(a)*.22,-1.45,-.28+np.cos(a)*.22);q=P_(f'sway{"L" if sd>0 else "R"}{i}',pv);l=.7+.5*rs.uniform();surf(q,tube([pv,pv+A(np.sin(a)*.10,-l*.4,np.cos(a)*.1),pv+A(np.sin(a)*.03,-l*.75,np.cos(a)*.03),pv+A(np.sin(a)*.2,-l,np.cos(a)*.2)],[.024,.018,.012,.002]),R(14),6,'flesh');q2=P_(q.name+'g',pv,.12);surf(q2,ell(pv+A(np.sin(a)*.2,-l,np.cos(a)*.2),(.03,.04,.03)),R(6),R(7),'egg')
    if name=='boneking': # the king's own skull
        parts=drop('palp','eyes','cheli');hp=A(0,cy*.35,Lc*.70);q=P_('head1',hp);r=(.34,.36,.44);c=hp+A(0,.14,.40);surf(q,cranium(c,r,.21),R(48),R(48),'silk',ao=skull_ao(c,r));qe=P_('eyes_h',hp);[surf(qe,ell(c+A(sd*.165,.07,.215),(.045,)*3),R(8),R(10),'eye') for sd in(-1,1)]
        for i in range(12):a=(i/11-.5)*2.3;o=c+A(.20*np.sin(a),-.19,.05+.33*np.cos(a));surf(q,tube([o+A(0,.05,0),o+A(0,-.05,.012),o+A(0,-.14-.05*(i in(3,8)),0)],[.026,.024,.007]),R(6),6,'fang')
        for i in range(9):a=(i/8-.5)*3.6;l=.30+.32*np.exp(-(a/.7)**2)+.10*(i%2);o=c+A(.30*np.sin(a),.24,-.05+.26*np.cos(a));surf(q,spike(o,(np.sin(a)*.38,1,np.cos(a)*.30),l,.050),R(10),4,'fang')
        surf(q,tube([c+A(.32*np.sin(a),.24,-.05+.30*np.cos(a)) for a in np.linspace(0,6.283,13)],[.042]*3),R(30),R(7),'fang')
        j=P_('jaw',c+A(0,-.18,-.05));o=c+A(0,-.30,0);surf(j,tube([o+A(-.27,.12,-.08),o+A(-.24,-.10,.12),o+A(-.10,-.15,.40),o+A(.10,-.15,.40),o+A(.24,-.10,.12),o+A(.27,.12,-.08)],[.055,.070,.062,.062,.070,.055],wob=.05),R(30),R(9),'silk')
        for i in range(9):a=(i/8-.5)*1.9;p0=o+A(.19*np.sin(a)*1.1,-.10,.10+.29*np.cos(a));surf(j,tube([p0,p0+A(0,.07,0),p0+A(0,.14+.04*(i in(1,7)),0)],[.022,.020,.005]),R(5),6,'fang')
    if name=='leviathan': # what the light belongs to
        hp=A(0,-cy*.35,Lc*.55);j=P_('jaw',hp);K=[hp+A(-cx*1.1,.05,0),hp+A(-cx*1.0,-.16,.45),hp+A(-cx*.35,-.20,.98),hp+A(cx*.35,-.20,.98),hp+A(cx*1.0,-.16,.45),hp+A(cx*1.1,.05,0)];surf(j,tube(K,[.12,.15,.13,.13,.15,.12],wob=.05),R(34),R(11),'silk');m=PI(np.linspace(0,1,6),np.array(K));surf(j,lambda s,t:hp+np.stack([cx*1.0*(2*t-1)*np.sin(np.pi*np.clip(.15+s*.5,0,1)),-.22-.10*np.cos((t-.5)*np.pi)*1.,.02+.92*s],-1),R(10),R(12),'abd',even=True)
        for i in range(17 if lod<2 else 7):b=m(.06+.055*i*(16/(16 if lod<2 else 6)));l=.20+.34*((i*7)%5)/4;surf(j,tube([b,b+A(0,l*.6,.05),b+A(-b[0]*.12,l,.02)],[.040,.028,.002]),R(8),6,'fang')
        pv=A(0,cy*.8,Lc*.55);q=P_('swayL0',pv);T=pv+A(0,.62,1.75);surf(q,tube([pv,pv+A(0,.75,.15),pv+A(0,1.10,.85),T+A(0,.12,0)],[.065,.042,.028,.020],wob=.06),R(26),R(8),'leg',vr=(.1,.6));q2=P_('swayL0g',pv,.18);surf(q2,ell(T,(.15,.18,.15)),R(12),R(14),'egg')
        for i in range(7):a=i*.9;surf(q2,tube([T+A(0,-.12,0),T+A(.07*np.sin(a),-.34,.07*np.cos(a)),T+A(.16*np.sin(a),-.62,.16*np.cos(a))],[.014,.008,.002]),R(8),4,'egg')
    if name=='sleeper': # a hill with a ruin on it
        P,n=on(.36,0.);b=P+A(0,-.12,0);q=P_('abx5')
        def drum(r0,r1,y0,y1):return lambda s,t:b+np.stack([(r0+(r1-r0)*s)*np.sin(2*np.pi*t),y0+(y1-y0)*s,(r0+(r1-r0)*s)*np.cos(2*np.pi*t)],-1)*(1+0*s)[...,None]
        for k in range(6):surf(q,drum(.25-.012*k,.245-.012*k,.19*k,.19*k+.17),3,R(12),'silk',even=True);surf(q,drum(.235-.012*k,.235-.012*k,.19*k+.16,.19*k+.20),2,R(12),'silk',even=True,shade=.4)
        for i in range(7):a=2*np.pi*i/8;o=b+A(.19*np.sin(a),1.14,.19*np.cos(a));surf(q,tube([o,o+A(0,.13,0),o+A(0,.15,0)],[.055,.052,.045],1),4,5,'silk')
        qg=P_('abxglow2',(0,0,0),.12);[surf(qg,ell(b+A(.235*np.sin(a),.35+.36*k,.235*np.cos(a)),(.035,.065,.035)),R(6),R(8),'egg') for k,a in((0,.5),(1,-.6),(1,2.4),(0,3.4))]
        for i,(s,t,l) in enumerate(((.62,.09,.62),(.72,-.10,.50),(.22,-.13,.44),(.80,.05,.40),(.55,-.17,.36))): # dead trees
            P,n=on(s,t);surf(q,tube([P-n*.1,P+A(.03,l*.5,0),P+A(-.03,l,.03)],[.050,.032,.008],wob=.1),R(12),R(7),'leg',vr=(.1,.5))
            for k in range(6):o=P+A(0,l*(.45+.10*k),0);a=k*2.4;surf(q,tube([o,o+A(np.sin(a)*.12,.09,np.cos(a)*.12),o+A(np.sin(a)*.24,.20,np.cos(a)*.24)],[.016,.010,.002]),R(7),5,'leg')
        for g in parts: # pillars for legs
            if g.name.endswith('_meta'):i=int(g.name[3]);L=p['legs'][i][2];merge(g,lambda t:surf(t,tube([(0,0,L*.35),(0,0,L*.75),(0,0,L*1.0)],[.09,.17,.20],wob=.14),R(12),R(10),'silk'))
    if name=='skullback':
        q=P_('abxglow3',(0,0,0),.14);c=A(0,ab+.26,-az*1.35)
        for sd in(-1,1):surf(q,ell(c+A(sd*.255,.10,.36),(.085,.085,.06)),R(9),R(10),'egg');pv=c+A(sd*.255,.14,.40);v=P_(f'veil{"L" if sd>0 else "R"}0',pv,.13);[surf(v,tube([pv+A(k*.04,0,0),pv+A(k*.07,.18,-.10),pv+A(k*.02,.36+.10*k,-.26)],[.040,.026,.002]),R(10),6,'egg') for k in(-1,0,1)]
    if name=='emperor':
        for g in parts:
            if g.name=='tail6':q=P_('tail6g',g.pivot,.14);c=g.pivot+A(0,0,-.15);surf(q,ell(c+A(0,-.07,-.02),(.085,.080,.15)),R(9),R(10),'egg')
        q=P_('xglow',(0,0,0),.10);[surf(q,ell((0,cy*1.18,Lc*(.80-.15*i)),(.030,.016,.045)),R(5),R(8),'egg') for i in range(5)]
    if name=='nightmare': # it wears someone
        parts=drop('eyes','xr');hp=A(0,cy*.1,Lc*.92);q=P_('head1',hp);r=(.135,.215,.16);c=hp+A(0,.07,.10);surf(q,cranium(c,r,.26,9),R(34),R(34),'fang',ao=skull_ao(c,r));qe=P_('eyes_h',hp);[surf(qe,ell(c+A(sd*.066,.045,.085),(.019,)*3),R(7),R(8),'eye') for sd in(-1,1)]
        surf(q,ell(c+A(0,-.155,.075),(.060,.105,.045)),R(10),R(12),'leg',shade=.04)
        for i in range(12):a=2*np.pi*i/12;o=c+A(.060*np.sin(a),-.155+.105*np.cos(a),.105);surf(q,tube([o,o+A(-.020*np.sin(a),-.040*np.cos(a),.012)],[.010,.002]),4,5,'fang')
        for i in range(26 if lod<2 else 8):
            a=(i/25-.5)*4.2;o=c+A(.13*np.sin(a),.15+.05*np.cos(a),-.02-.06*abs(np.sin(a*3)));l=.55+.35*rs.uniform();surf(q,tube([o,o+A(.10*np.sin(a),-.05,-.06),o+A(.15*np.sin(a)+rs.normal()*.03,-l*.6,-.05),o+A(.14*np.sin(a)+rs.normal()*.05,-l,-.02)],[.010,.012,.009,.002]),R(12),4,'leg',shade=.3)
    if name=='albino': # blind, and split from brow to throat
        parts=drop('palp','cheli');hp=A(0,-cy*.1,Lc*.93);q=P_('x5');surf(q,ell(hp+A(0,.02,-.02),(.085,.22,.09)),R(12),R(12),'flesh',shade=.4)
        for sd,s in((1,'L'),(-1,'R')):
            j=P_('jaw'+s,hp+A(sd*.05,0,-.03));K=[hp+A(sd*.04,.23,-.04),hp+A(sd*.15,.13,.10),hp+A(sd*.17,-.05,.14),hp+A(sd*.10,-.24,.08),hp+A(sd*.02,-.36,.02)];surf(j,tube(K,[.030,.062,.066,.052,.012],wob=.08),R(24),R(10),'ceph');m=PI(np.linspace(0,1,5),np.array(K))
            for i in range(13 if lod<2 else 5):surf(j,spike(m(.12+.062*i)+A(-sd*.03,0,.03),(-sd,-.1,.45),.12+.05*(i%2),.013),R(6),5,'fang')
    if name=='stalker': # two lamps in a heap of dead leaves
        parts=drop('eyes','xr');q=P_('x5');qe=P_('eyes_h')
        for sd in(-1,1):c=A(sd*.105,cy*.62,Lc*.96);surf(q,ell(c,(.095,)*3),R(9),R(11),'leg',shade=.15);surf(qe,ell(c+A(sd*.01,.01,.045),(.068,)*3),R(9),R(12),'eye')
        qa=P_('abx5')
        for i in range(64 if lod<2 else 20):
            f=onc if i%3==0 else on;P,n=f(rs.uniform(.12,.9),rs.uniform(-.23,.23));t=unit(np.cross(n,rs.normal(size=3)));l=rs.uniform(.13,.26);w=np.cross(n,t)*l*.30;d=unit(t+n*.55);z=np.linspace(0,1,5);sh=np.sin(np.pi*np.clip(z*.9+.08,0,1))[:,None];C=P+np.outer(z,d*l);surf(q if f is onc else qa,sheet(C-w*sh,C+w*sh,.02,n),R(6),3,'silk',even=True)
    return parts,new
def apply(name,p,parts,e):
    parts,new=(voidmother if name=='voidmother' else lambda *a:rest_(name,*a))(p,parts,e)
    for q in new:
        if q.V.__class__ is list:q.done()
    return parts+[q for q in new if q.n]
NAMES=('voidmother','colossus','reaper','thousand','hive','broodmother','twin','abyss','boneking','leviathan','sleeper','skullback','emperor','nightmare','albino','stalker')
SPEC=dict(voidmother=dict(abd=(.66,.60,1.05),abdy=.30,armrest=(1.05,.85,1.25),armd=(-.10,-.70,.62),reach=[1.4,2.35,2.45,2.45,2.5,2.7],attov={0:(.46,1.40,.80)},chel=(.14,.46)),
 colossus=dict(rm=[1.5,1.2,1.,1.25],reach=[1.75,1.89,1.70,2.08],abd=(.56,.52,.62),abdy=.30),thousand=dict(hair=0.),twin=dict(ceph=(.40,.22,.44)))
PALX=dict(voidmother=((30,24,46),(5,3,12),(92,74,132),(22,17,34),(10,7,18),(50,36,72),(226,110,255),(214,204,222)),
 colossus=((92,98,84),(26,30,24),(158,164,136),(80,88,72),(34,40,30),(120,128,98),(255,150,20),(150,140,116)),
 reaper=((40,38,44),(8,7,10),(94,90,100),(34,32,38),(6,6,8),(40,34,38),(255,30,16),(226,218,200)),
 thousand=((178,140,140),(92,48,58),(226,196,190),(150,108,112),(96,56,66),(120,80,84),(255,60,20),(70,30,36)),
 hive=((158,112,46),(56,30,12),(224,180,96),(92,62,30),(34,20,8),(140,104,52),(255,150,20),(64,38,16)),
 broodmother=((226,186,168),(158,98,96),(248,228,210),(46,14,20),(20,6,10),(120,64,54),(255,50,14),(40,14,16)),
 twin=((60,20,30),(16,4,10),(140,56,70),(44,20,30),(8,4,10),(60,30,40),(255,70,30),(206,196,170)),
 boneking=((58,46,44),(12,8,9),(120,96,88),(50,38,36),(10,6,7),(54,42,38),(80,255,190),(206,164,70)),
 abyss=((52,72,92),(8,14,22),(130,168,190),(34,44,58),(4,6,10),(40,46,54),(60,230,255),(36,42,52)),
 leviathan=((58,96,104),(10,26,34),(170,210,204),(44,74,80),(12,28,34),(90,120,120),(230,255,150),(206,204,184)),
 sleeper=((96,96,90),(28,30,30),(160,162,148),(84,84,78),(34,36,34),(80,74,60),(110,240,255),(120,114,100)),
 skullback=((44,38,46),(12,9,14),(100,88,100),(38,32,40),(10,8,12),(60,52,60),(90,255,120),(40,26,30)),
 nightmare=((44,38,44),(8,6,9),(110,96,100),(30,26,32),(8,6,8),(40,34,38),(255,30,16),(226,214,190)),
 albino=((226,210,204),(156,104,108),(250,240,232),(214,196,190),(170,116,114),(226,214,204),(200,180,170),(150,60,50)),
 stalker=((78,74,52),(22,22,16),(150,142,100),(70,64,44),(30,28,18),(138,122,84),(255,226,120),(40,26,20)),
 emperor=((30,38,50),(6,8,12),(96,120,140),(26,32,42),(8,9,14),(60,66,70),(255,170,30),(210,120,30)))
def paint(k,T,Hm,Gl,noise,lerp,ridge):
    n=lambda s,sd=3:noise(128,256,s,sd);y,x=np.mgrid[0:128,0:256]/np.array([127.,255.])[:,None,None];S=np.s_[896:,512:768];E=np.s_[896:,768:];F=np.s_[768:896,768:]
    glow=dict(voidmother=((222,120,255),(110,20,190)),thousand=((255,170,40),(220,40,10)),hive=((255,190,50),(200,80,8)),broodmother=((255,190,110),(210,70,40)),twin=((255,120,50),(160,20,10)),boneking=((120,255,200),(20,130,110)),abyss=((150,250,255),(20,120,160)),leviathan=((230,255,190),(80,220,180)),sleeper=((130,240,255),(24,110,150)),skullback=((150,255,120),(20,150,70)),emperor=((255,200,60),(220,90,10)),reaper=((255,80,40),(120,8,8)),colossus=((255,170,40),(160,60,10))).get(k,((255,90,40),(120,10,8)));T[E]=lerp(glow[0],glow[1],.35+.35*n(10));Gl[E]=.9
    if k in('voidmother','reaper','boneking','leviathan','colossus','sleeper','twin'): # clean bone, metal, stone
        a,b=dict(voidmother=((226,218,232),(140,122,160)),reaper=((232,224,206),(140,120,104)),boneking=((236,184,70),(130,76,20)),leviathan=((220,218,196),(130,128,110)),colossus=((168,158,132),(84,74,60)),sleeper=((146,140,124),(70,66,58)),twin=((222,212,186),(130,112,90)))[k];c=ridge(128,256,11,8,.045);q=lerp(a,b,.28+.26*n(9));q=lerp(q,np.array(b)*.35,c*.75);T[F]=q;Hm[F]=-c*1.1;Gl[F]=.75
    if k=='voidmother':w=lerp((40,24,74),(6,4,16),.42+.35*n(9));w=lerp(w,(120,60,200),np.clip(n(5,21)-.9,0,1)*.7);w=lerp(w,(246,226,255),np.clip(n(.7,11)-2.2,0,1)*1.4);T[S]=w;Gl[S]=.8
    if k=='reaper':w=lerp((30,28,34),(6,5,8),.4+.3*n(8));w=lerp(w,(70,66,76),np.clip(n(1.2,4)*np.abs(np.sin(x*60)),0,1)*.35);T[S]=w;Gl[S]=.12
    if k=='boneking':w=lerp((214,204,176),(130,112,88),.32+.3*n(8));c=ridge(128,256,9,8,.05);w=lerp(w,(44,30,24),np.clip(c+np.clip(n(1.8,9)-1.4,0,1),0,1)*.85);T[S]=w;Hm[S]=-c*1.2;Gl[S]=.4
    if k=='abyss':T[S]=lerp((206,220,224),(120,146,160),.32+.3*n(8));Gl[S]=.6
    if k=='nightmare':q=lerp((226,216,196),(140,122,104),.25+.28*n(9));q=lerp(q,(60,44,40),ridge(128,256,10,8,.05)*.8);T[F]=q;Gl[F]=.5
    if k=='stalker':w=lerp((126,96,48),(56,40,22),.4+.35*n(14));w=lerp(w,(40,28,16),np.exp(-((x-.5)/.03)**2)*.8+np.exp(-(np.abs(np.sin((x+y*.4)*30))/.10)**2)*.35);T[S]=w;Gl[S]=.1
    if k=='hive':T[S]=lerp((230,214,170),(150,126,80),.4+.2*n(5))
    if k=='sleeper': # courses of old masonry
        w=lerp((132,130,120),(74,74,70),.35+.3*n(5));gr=(np.abs((y*7)%1-.5)>.42)|(np.abs((x*9+.5*(np.floor(y*7)%2))%1-.5)>.45);w=lerp(w,(30,30,30),gr*.8);w=lerp(w,(76,112,52),np.clip(n(12,7)-.5,0,1)*.85);T[S]=w;Gl[S]=.15
