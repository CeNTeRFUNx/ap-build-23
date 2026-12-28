import sys,time,subprocess,functools
from lib import *;from walk import *;from centi import *;from t3 import tongues;import scenes,custom as CU
FPS=30;G_=dict(W=1280,H=720,ss=1.5,sm=1400,gr=3.)
def spr(t,f=14,z=6):t=max(0,t);return 1-np.exp(-z*t)*np.cos(f*t)
def jit(t,a):return np.array([np.sin(t*2.1)+.5*np.sin(t*5.3),np.sin(t*2.7+1)+.4*np.sin(t*6.1),0])*a
def shk(t,t0,a,d=5):return 0 if t<t0 else a*np.exp(-(t-t0)*d)
def V(eye,look,fov,t,a=.008,sh=0):
    e=np.array(eye,float)+jit(t,a)+np.array([np.sin(t*71),np.sin(t*83+1),0])*sh;return Sc(G_['W'],G_['H'],e,np.array(look,float)+jit(t+9,a*1.5)+np.array([np.sin(t*77),np.cos(t*67),0])*sh*1.4,fov,G_['ss'])
def fin(s,L,f,**k):return s.render(L,**(dict(smap=G_['sm'],steps=20,grain=G_['gr'],seed=int(f*30))|k))
BC={}
def blk(s,key,mk):
    if key not in BC:n=len(s.items);s.blocks(mk());BC[key]=s.items[n:]
    else:s.items+=BC[key]
def wood(seed=4,tr=((-8,-4,13),(8,-5,13),(-5,-12,16),(4,-13,16),(-12,-9,14),(12,-11,14),(0,-18,16))):
    def mk():
        r=np.random.default_rng(seed);d=scenes.terrain((-18,19),(-24,10),lambda x,z:0,lambda x,z,k:'soilw' if np.sin(x*.8+z*.5+seed)>.2 else 'grass' if r.uniform()<.25 else 'soil');[scenes.dtree(d,x,z,h,i+seed) for i,(x,z,h) in enumerate(tr)];return d
    return mk
def cave(eye,seed=8,keep=2.8,mix=None):return lambda:scenes.cavern(12.5,9,12.5,1.5,(-15,16,0,13,-15,15),mix or scenes.mixl,seed=seed,eye=np.array(eye,float),keep=keep)
def crypt(x,y,z,r):n=np.sin(x*.9+z*.6)+np.cos(z*.8-y*.9);return 'bone' if n>1.35 and r.uniform()<.6 else 'deepw' if n>.5 else 'stone' if r.uniform()<.2 else 'deep'
def webs(s,seed,n,box,w=.010,sag=.2):
    r=np.random.default_rng(seed);a,b=np.array(box[0],float),np.array(box[1],float);s.strands([(a+(b-a)*r.uniform(size=3),a+(b-a)*r.uniform(size=3),r.uniform(.5,1.5)) for _ in range(n)],w,sag,8)
def burst(s,c,t,n,v,tex,sz,seed,g=9,up=1.):
    if t<=0:return
    r=np.random.default_rng(seed)
    for k in range(3):
        d=r.normal(size=(n,3));d[:,1]=np.abs(d[:,1])*up;P=np.array(c)+d*v*t*r.uniform(.4,1.1,(n,1));P[:,1]-=g*t*t*.5;P=P[P[:,1]>.02]
        if len(P):s.cubes(P,tex,sz*(k+1)/2,ry(k+t*3)@rx(t*4+k),sh=False)
def spiderfeet(t,ph=0,l=.22):b=B('spiderling');return {(m,u):rest(b,m,u)+np.array([0,max(0,l*np.sin(t*34+ph+(m+(u>0))%2*np.pi)),.20*np.cos(t*34+ph+(m+(u>0))%2*np.pi)]) for m in range(4) for u in(-1,1)}
SIM={}
def sim(key,mk,v,yr,T):
    if key not in SIM:
        w=mk();o=[]
        for f in range(int(T*FPS)+2):
            for q in range(2):w.step(v((f+q/2)/FPS),1/60,yr((f+q/2)/FPS))
            o.append((w.p.copy(),w.yaw,{k:x.copy() for k,x in w.foot.items()},w.ab,w.sw_,w.vy,w.pit,dict(w.sw)))
        SIM[key]=(w,o)
    return SIM[key]
def at(key,t):
    w,o=SIM[key];w.p,w.yaw,w.foot,w.ab,w.sw_,w.vy,w.pit,w.sw=o[min(len(o)-1,int(t*FPS))];return w
# 1 ---------------------------------------------------------------- reaper
def reaper(t):
    v=lambda t:0. if t>2.35 else (3.4 if (t%.8)<.5 else .0);sim('rp',lambda:Walker('reaper',1.6,pos=(-1.0,-6.9),yaw=.15),v,lambda t:.25*np.sin(t*4) if v(t) else 0,5);w=at('rp',t);b=w.b;h=b['p']['h'];Z=b['p']['ceph'][2]*2
    s=V((.5,1.25,4.4),(w.p[0]*.6,1.45,w.p[2]*.3),50,t,.01,shk(t,3.12,.10)+shk(t,3.55,.12));blk(s,'w1',wood(4));webs(s,1,34,((-10,3,-16),(10,10,-2)));s.web((-5.4,4.2,-5.4),(1,0,.6),(0,1,0),2.5,3)
    rest_={q:np.array([q*.42,h+.05,Z+1.55]) for q in(-1,1)};up=spr(t-2.45,9,6)*(t>2.45);arm={};ad={}
    for q,t0 in((1,3.0),(-1,3.42)):
        tap=.10*np.sin(t*13+q)*(t<2.4);st=sm((t-t0)*9);rec=sm((t-t0-.35)*2.4)
        A=rest_[q]+[0,tap,0];Bp=np.array([q*1.05,h+1.75,Z+.55]);C=np.array([-q*.55,h-.45,Z+2.15]);D_=np.array([-q*1.0,.15,Z+1.3]);P=A*(1-up)+Bp*up;P=P*(1-st)+(C*(1-sm((t-t0-.10)*8))+D_*sm((t-t0-.10)*8))*st;P=P*(1-rec)+A*rec;arm[(0,q)]=P
        d0=np.array([-.10,-.55,.75]);d1=np.array([.12,.9,.35]);d2=np.array([-.5,-.75,.6]);d=d0*(1-up)+d1*up;d=d*(1-st)+d2*st;ad[q]=unit(d*(1-rec)+d0*rec)
    lu=sm((t-2.95)*5)*(1-sm((t-4.0)*2));w.draw(s,t,feet=w.local()|arm,armd=ad,dp=-.30*up*(1-lu)+.22*lu,dh=.22*up*(1-lu)-.10*lu,chel=.2+.8*up,palp=.3+.8*up)
    return fin(s,[dict(pos=(-2.2,3.6,3.6),at=(0,1,-2),col=(1,.76,.52),pow=9.,rad=2.9,sfov=95,vol=.3),dict(type='dir',pos=(.5,.7,-.7),at=(0,1,-3),span=13,col=(.42,.6,1),pow=2.6,vol=1.9),dict(pos=(1.5,1.2,4),at=(0,0,0),col=(.8,.8,1),pow=.9,rad=2.6,sh=False)],t,amb=(.05,.06,.08),fogc=(.011,.017,.026),fog=.055,expo=1.45)
# 2 ---------------------------------------------------------------- bellymaw
def belly(t):
    b=B('bellymaw');k=1.5;s=V((1.1-.2*t,1.95,6.0),(0,1.45+.35*sm(t-1),0),43,t,.01,shk(t,1.95,.10,3)+.012*(t>2));blk(s,'c2',cave((1.3,1.75,6.2),11));webs(s,2,60,((-9,3,-9),(9,8,1)));[s.eggs((x,0,z),n,i+5,.9) for i,(x,z,n) in enumerate(((-4.5,-2,7),(4.6,-1.6,7),(-3.4,-5,6)))]
    arch=spr(t-.6,6,4.5) if t>.6 else 0;op=np.clip(spr(t-1.75,11,5),0,1.25)*.66 if t>1.75 else .04+.05*np.sin(t*17)*sm((t-1)*3);br=.05*np.sin(t*9)*(t>2.2);sn=.45*(np.sin(t*9)>.55)*(t>2.6);op=op*(1-sn*.6)+br;ab=2.42*arch+.05*np.sin(t*4);tr=.02*np.sin(t*49)*(1.2<t<2.6)
    ft={(i,q):rest(b,i,q)+np.array([0,.20*max(0,np.sin(t*3.1+i*1.7+q))**6,0]) for i in range(4) for q in(-1,1)};h=b['p']['h']*(1+.12*arch)+tr
    s.sp('bellymaw',(0,0,0),.25,k,b=b,feet=ft,h=h,pitch=.05*arch,abdp=ab,maw=op,chel=.4+.4*np.sin(t*11)*arch,palp=.4+.4*np.sin(t*7),sway=.10*np.sin(t*2.6)*arch)
    if op>.18:tongues(s,b,t*1.5,k*0+min(1.15,op)*1.05,ab,(0,0,0),.25,k,h=h,pitch=.05*arch,sway=.10*np.sin(t*2.6)*arch)
    if t>1.95:
        r=np.random.default_rng(int(t*20));c=np.array([0,2.3,.4]);s.strands([(c+r.normal(size=3)*.2,c+np.array([r.normal()*1.6,r.normal()*1.2,r.uniform(.2,2.5)]),r.uniform(.3,.9)) for _ in range(12)],.005,.1,4)
    return fin(s,[dict(pos=(-1.8,3.6,4.2),at=(0,1.2,0),col=(1,.74,.52),pow=6.,rad=2.4,sfov=95,vol=.25),dict(pos=(3.4,4.6,-5),at=(0,1,0),col=(1,.16,.09),pow=1.9,rad=3,sfov=110,vol=1.9),dict(pos=(1,1,4.5),at=(0,0,0),col=(.8,.7,.8),pow=.8,rad=2.6,sh=False)],t,amb=(.045,.036,.045),fogc=(.013,.006,.009),fog=.05,expo=1.45)
# 3 ---------------------------------------------------------------- spine centipede
def spine(t):
    k=1.25;adv=-3.6+2.35*t-.9*max(0,t-2.5)-1.45*max(0,t-3.05);rear=spr(t-3.05,8,5)*(t>3.05);s=V((2.6,1.45,5.9),(-.45+.1*rear,.85+.55*rear,-.5),45,t,.01,shk(t,3.4,.07,3));blk(s,'c3',cave((2.6,1.45,5.9),14,mix=crypt));webs(s,3,60,((-9,3,-9),(9,8,1)))
    r=np.random.default_rng(6);[s.cubes([(x,.06,z)],'bone',(.10,.08,l),ry(a)) for x,z,l,a in zip(r.uniform(-4,4,26),r.uniform(-4,3.6,26),r.uniform(.3,.7,26),r.uniform(0,3,26))]
    u=np.linspace(0,9.5,120);g=adv/k-u;P=np.stack([-1.9*np.cos(g*.62+.4),0*u,.95*g-.6],1);lift=1.0*rear*np.clip(1-u/1.9,0,1)**1.5;P[:,1]=lift+.02*np.sin(u*3-t*9);P[:,2]-=lift*.35;P[:,0]+=.10*np.sin(t*5.2-u*2.2)*(1+rear)
    base=flat(P)
    def path(q):
        p,_=base(q);a=base(q+.06)[0]-base(q-.06)[0];d=-unit(a);up=unit(np.array([0,1.,0])-d*d[1]+np.array([0,1e-6,0]));return p,up
    b=B('spine');s.spider(b,Centi(k).posed(path,phase=t*(17 if t<3.1 else 5),chel=.25+.85*rear*(.7+.3*np.sin(t*26)),rear=.55*rear+.10*np.sin(t*8)*rear,palp=.3+.9*rear),X('spine'),np.zeros(3),0,k,None,.6)
    return fin(s,[dict(pos=(-1.8,3.8,4.),at=(-.4,.8,-1),col=(1,.76,.5),pow=6.,rad=2.6,sfov=100,vol=.25),dict(pos=(3.8,5,-6),at=(0,1,-1),col=(.35,.62,1),pow=2.2,rad=3,sfov=105,vol=2),dict(pos=(2.5,1.4,4.5),at=(0,0,0),col=(.8,.8,1),pow=.8,rad=2.8,sh=False)],t,amb=(.045,.05,.062),fogc=(.009,.012,.018),fog=.05,expo=1.45)
# 4 ---------------------------------------------------------------- thousand eyes
def thousand(t):
    b=B('thousand');k=1.5;ch=sm((t-2.95)/.42)**1.6;z=-1.9+2.9*ch;s=V((0,1.25,4.2),(0,1.15,-3),54,t,.01,shk(t,3.3,.06,3));blk(s,'w4',wood(9,((-5,-5,13),(5,-6,14),(-3,-11,16),(4,-14,16),(-10,-9,14),(10,-9,14),(0,-18,16))));webs(s,4,24,((-7,3,-12),(7,9,-2)))
    wake=sm((t-.5)/1.6);bl=0 if (2.15<t<2.27) else 1;tw=np.sin(t*37)*.03*(t>2.3);stp={(i,q):rest(b,i,q)+np.array([0,(.24 if ch>0 else .05)*max(0,np.sin(t*(38 if ch>0 else 5)+i*2.2+(q>0)*np.pi)),(.32*np.cos(t*38+i*2.2+(q>0)*np.pi) if ch>0 else 0)]) for i in range(5) for q in(-1,1)}
    if ch>.45:
        a=sm((ch-.45)*2)
        for q in(-1,1):stp[(0,q)]=stp[(0,q)]*(1-a)+a*np.array([q*.95,b['p']['h']+.95,1.7])
    N=2+int(44*wake)
    bb=dict(b);ps=[]
    for g in b['parts']:
        if g.name[:4]=='eyes':
            n=len(g.Q);m=int(n*wake);
            if not m or not bl:continue
            q=Part(g.name,(0,0,0));q.pivot,q.V,q.N,q.U,q.C,q.Q,q.n=g.pivot,g.V,g.N,g.U,g.C,g.Q[:m],g.n;ps.append(q)
        else:ps.append(g)
    bb['parts']=ps;s.sp('thousand',(tw,0,z),tw*3,k,b=bb,feet=stp,pitch=-.05-.22*ch,h=b['p']['h']*(1+.05*np.sin(t*2.4))+tw*.5+.25*ch,chel=.1+1.0*ch,palp=.3+.8*ch,glow=13.*(.75+.25*np.sin(t*9)),abdp=.35-.2*ch,sway=tw)
    li=.10+.90*ch
    return fin(s,[dict(pos=(-1.2,2.6,3.6),at=(0,1,-1),col=(1,.80,.62),pow=4.4*li,rad=2.2,sfov=100,vol=.3),dict(type='dir',pos=(-.4,.6,-.8),at=(0,1,-3),span=12,col=(.35,.52,.95),pow=.55+1.0*ch,vol=1.2),dict(pos=(0,1.7,z+1.2),at=(0,0,0),col=(1,.10,.05),pow=.9*wake,rad=1.1,sh=False)],t,amb=(.012,.016,.024),fogc=(.005,.008,.013),fog=.06,expo=1.5)
# 5 ---------------------------------------------------------------- pustule
def pustule(t):
    b=B('pustule');k=1.55;T0=2.45;a=np.clip((t-.6)/(T0-.6),0,1);s=V((1.7,1.25,4.3),(0,.75,0),46,t,.01,shk(t,T0,.22,4)+.012*a*(t<T0));blk(s,'c5',cave((1.7,1.25,4.3),19));webs(s,5,50,((-9,3,-9),(9,8,0)))
    if t<T0:
        sw=1+.30*a**2+.035*np.sin(t*(12+26*a))*a;tr=.03*a*np.sin(t*61);ft={(i,q):rest(b,i,q)*(1-.10*a)+np.array([0,.14*max(0,np.sin(t*4+i*2+q))**5,0]) for i in range(4) for q in(-1,1)};ps=[]
        for g in b['parts']:
            if g.name[:3]=='abx' or g.name in('abdomen','xglow'):
                q=Part(g.name);q.pivot,q.N,q.U,q.C,q.Q,q.n=g.pivot,g.N,g.U,g.C,g.Q,g.n;c=np.array([0,.2,-.5]);q.V=(g.V-c)*sw+c if g.name!='xglow' else g.V;q.V=q.V+(q.N*.05*a if 'glow' in g.name else 0)
                for z in('em','tr'):
                    if hasattr(g,z):setattr(q,z,getattr(g,z))
                ps.append(q)
            else:ps.append(g)
        s.sp('pustule',(tr,0,0),.55,k,b=dict(b,parts=ps),feet=ft,h=b['p']['h']*(1-.15*a)+tr*.4,pitch=.05-.12*a,abdp=.12*a+tr,chel=.2+.5*a,palp=.4+.4*np.sin(t*9));em=it=None
    d=t-T0
    if d>0:
        r=np.random.default_rng(2);c=np.array([-.4,.9,-.5])
        for i in range(70):
            v=r.normal(size=3)*[1,.9,1]+[0,.9,0];v=v/np.linalg.norm(v)*r.uniform(2.,7);p=c+v*d*np.exp(-d*.7)+[0,-4.6*d*d,0];q=r.uniform(.03,.15)
            if p[1]>.03:s.blob(p,(q,q*(1+.6*np.exp(-d*3)),q),GOO,i,.25,7,8,.8)
            else:s.blob((p[0],.012,p[2]),(q*2.4,.014,q*2.4),GOO,i,.25,6,9,.8)
        G={}
        for i,g in enumerate([g for g in b['parts'] if g.name[:3]=='leg']*2): # torn-off limbs
            v=unit(r.normal(size=3)+[0,1.1,0])*r.uniform(2.5,6);p=c+v*d+[0,-4.9*d*d,0];p[1]=max(.05,p[1]);R_=ry(i*1.3)@rx(i+d*9*(p[1]>.06));s.raw((g.V@R_.T)*k+p,g.N@R_.T,g.U,g.C,g.Q,*X('pustule'),1.)
        s.cubes(c+r.normal(size=(60,3))*(.5+2.8*(1-np.exp(-d*3)))*[1,.6,1]+[0,.3,0],'grass',.05*np.exp(-d)+.01,sh=False)
    fl=np.exp(-max(0,d)*7)*(d>0)
    return fin(s,[dict(pos=(-1.8,3.4,3.4),at=(0,.6,0),col=(1,.80,.56),pow=5.,rad=2.2,sfov=95,vol=.25),dict(pos=(2.8,4.4,-4.5),at=(0,.6,0),col=(.50,.80,.35),pow=1.8,rad=2.7,sfov=105,vol=1.9),dict(pos=(-.4,1.4,-.4),at=(0,0,0),col=(.75,.95,.25),pow=.5*a**2*(d<0)*(1+.4*np.sin(t*30))+10*fl,rad=1.4,sh=False,vol=.8),dict(pos=(1.5,1.2,4),at=(0,0,0),col=(.8,.85,.9),pow=.6,rad=2.4,sh=False)],t,amb=(.045,.05,.045),fogc=(.012,.016,.008),fog=.055,expo=1.45)
def _goo():
    n=128;t=lerp((120,132,44),(62,74,18),.4+.35*noise(n,n,8,3));t=lerp(t,(90,26,14),ridge(n,n,7,6,.1)*.6);N=np.dstack([np.full((n,n),127.),np.full((n,n),127.),np.full((n,n),255.),np.full((n,n),240.)]);return np.dstack([t,np.full((n,n),255)]).clip(0,255).astype(np.uint8).copy(),N.astype(np.uint8).copy()
GOO=_goo()
# 6 ---------------------------------------------------------------- twin-headed boss
def headturn(b,t,rage):
    ps=[]
    for g in b['parts']:
        k=g.name[-1] if g.name[0] in 'xecp' and g.name[-1] in '01' and g.name[:3]!='abx' else None
        if k is None or not (hasattr(g,'fr') or g.name in('x0','x1','eyes0','eyes1')):ps.append((g,None));continue
        sd=-1 if k=='0' else 1;ph=0 if k=='0' else 2.1;R_=ry(.22*np.sin(t*2.3+ph)+sd*.12*rage)@rx(-.10+.16*np.sin(t*3.7+ph*1.7)-.28*rage*max(0,np.sin(t*7+ph)));ps.append((g,(R_,np.array([sd*.20,.05,.45]))))
    return ps
def twin(t):
    b=B('twin');k=2.7;rg=spr(t-1.3,7,4)*(t>1.3);s=V((-1.6+.25*t,1.05,8.8-.3*t),(0,2.5+.25*rg,-.6),56,t,.01,shk(t,.62,.10,6)+shk(t,1.1,.12,6)+.025*rg*(t<3.6));blk(s,'c6',cave((-1.2,1.05,8.6),23));webs(s,6,90,((-10,4,-9),(10,9,2)))
    stomp=lambda t0:sm((t-t0+.38)*4)*(1-sm((t-t0)*14));ft={(i,q):rest(b,i,q)+np.array([0,.08*max(0,np.sin(t*2.7+i*1.9+q*1.1))**6,0]) for i in range(6) for q in(-1,1)}
    for q,t0 in((-1,.62),(1,1.1)):ft[(0,q)]=ft[(0,q)]+np.array([0,1.15,.25])*stomp(t0);ft[(1,q)]=ft[(1,q)]+np.array([0,.5,.1])*stomp(t0+.1)
    for q in(-1,1):ft[(0,q)]=ft[(0,q)]*(1-rg)+rg*np.array([q*1.35,b['p']['h']+1.35+.12*np.sin(t*10+q),2.0]);
    h=b['p']['h']*(1+.03*np.sin(t*2.2))+.12*rg-.05*np.exp(-max(0,t-.62)*7)*(t>.62);pt=-.03*rg+.03;po=[]
    P=pose(dict(b,parts=[g for g in b['parts']]),feet=ft,h=h,pitch=pt,chel=.25+.75*rg*(.6+.4*np.sin(t*23)),palp=.4+.5*np.sin(t*5),abdp=.05*np.sin(t*2.2)+.18*rg,sway=.05*np.sin(t*1.6));mp={id(g):r for g,r in headturn(b,t,rg)};Bm=rx(pt);bt=np.array([0,h,0])
    for g,R,T0 in P:
        q=mp.get(id(g))
        if q:Rh,c=q;W_=Bm@Rh@Bm.T;cc=Bm@c+bt;po.append((g,W_@R,W_@(T0-cc)+cc))
        else:po.append((g,R,T0))
    s.spider(b,po,X('twin'),np.array([0,0,-1.8]),.0,k,None,.25)
    for t0,x in((.62,-1),(1.1,1)):burst(s,(x*2.05*k*.42,.05,-1.8+2.6*k*.9),t-t0,46,2.6,'stone',.07,int(t0*100))
    if rg>.5:
        r=np.random.default_rng(int(t*22))
        for x in(-.9,1.):c=np.array([x,2.35,1.3]);s.strands([(c+r.normal(size=3)*.12,c+np.array([r.normal()*1.1,r.normal()*.8-.2,r.uniform(1,3.5)]),r.uniform(.3,.9)) for _ in range(10)],.006,.1,4)
    return fin(s,[dict(pos=(1.4,2.6,6),at=(0,2.4,-1),col=(1,.78,.58),pow=9.5,rad=3.1,sfov=100,vol=.3),dict(pos=(-3.8,7.2,-7),at=(0,1.5,-1),col=(.62,.22,.9),pow=1.8,rad=3.8,sfov=120,vol=2),dict(pos=(-1,1.4,8),at=(0,0,0),col=(.8,.7,.9),pow=.9,rad=3.6,sh=False)],t,amb=(.045,.036,.055),fogc=(.010,.006,.015),fog=.042,expo=1.45)
# 7 ---------------------------------------------------------------- bone king
def boneking(t):
    b=B('boneking');k=2.7;h0=b['p']['h'];Z=b['p']['ceph'][2]*2;T1=2.5;up=spr(t-1.0,5,3.6)*(t>1.);dn=sm((t-T1)*9);rc=sm((t-T1-.9)*1.3);s=V((2.3-.2*t,1.0,9.4),(0,2.9-.5*dn,-.4),56,t,.01,shk(t,T1+.10,.30,3.6));blk(s,'c7',cave((2.0,1.,9.2),31,mix=crypt));webs(s,7,70,((-10,4,-9),(10,9,2)))
    r=np.random.default_rng(6)
    for x,z,l,a in zip(r.uniform(-6,6,60),r.uniform(-4,6.5,60),r.uniform(.3,.9,60),r.uniform(0,3,60)):j=.5*np.exp(-max(0,t-T1-.1)*4)*abs(np.sin((t-T1)*9+x))*(t>T1+.1);s.cubes([(x,.06+j,z)],'bone',(.10,.08,l),ry(a)@rx(j))
    arm={};ad={}
    for q in(-1,1):
        A=np.array([q*.62,h0+.10+.05*np.sin(t*2.1+q),Z+1.75]);U=np.array([q*1.0,h0+2.0+.05*np.sin(t*31),Z+.7]);S_=np.array([q*.50,.02,Z+1.65]);P=A*(1-up)+U*up;P=P*(1-dn)+S_*dn;P=P*(1-rc)+A*rc;arm[(0,q)]=P;d=np.array([-.08,-.45,.85])*(1-up)+np.array([.10,.95,.22])*up;d=d*(1-dn)+np.array([-.06,-.96,.25])*dn;ad[q]=unit(d*(1-rc)+np.array([-.08,-.45,.85])*rc)
    ft={(i,q):rest(b,i,q)+np.array([0,.07*max(0,np.sin(t*2.7+i*1.9+q*1.1))**6*(1-dn),0]) for i in range(1,5) for q in(-1,1)};u=up*(1-dn)
    s.sp('boneking',(0,0,-2.1),-.08,k,b=b,feet=ft|arm,armd=ad,h=h0*(1+.02*np.sin(t*2.2))+.30*u-.16*dn*(1-rc),pitch=-.10*u+.17*dn*(1-rc),abdp=.10*u-.12*dn*(1-rc)+.03*np.sin(t*2),chel=.2+.8*u+.4*dn,palp=.4+.6*u,glow=1.2)
    d=t-T1-.10
    for q in(-1,1):burst(s,(q*1.35+.0,.05,-2.1+2.65*k*.93),d,60,4.2,'deep',.10,q+3);burst(s,(q*1.35,.05,-2.1+2.65*k*.93),d,34,3.4,'bone',.09,q+9)
    if d>0:
        a=np.linspace(0,2*np.pi,70);R_=1+d*8
        if R_<14:s.cubes(np.stack([np.cos(a)*R_,0*a+.10+.18*np.abs(np.sin(a*9)),np.sin(a)*R_+4],1),'stone',.20*np.exp(-d*1.4),sh=False)
    return fin(s,[dict(pos=(-1.6,3.2,6.6),at=(0,2.4,-1),col=(1,.78,.54),pow=8,rad=3.2,sfov=100,vol=.3),dict(pos=(3.8,7.4,-7),at=(0,1.5,-1),col=(1,.36,.12),pow=2.0,rad=3.9,sfov=120,vol=2),dict(pos=(1.6,1.4,8.6),at=(0,0,0),col=(.75,.78,.9),pow=.9,rad=3.6,sh=False)],t,amb=(.048,.044,.046),fogc=(.014,.009,.007),fog=.040,expo=1.45)
# 8 ---------------------------------------------------------------- abyss weaver steps over the player
def abyss(t):
    sim('ab',lambda:Walker('abyss',2.5,pos=(-3.4,-10.5),yaw=.30),lambda t:2.6,lambda t:.0,6);w=at('ab',t);s=V((3.2,1.2,8.6),(w.p[0]*.45+.3,4.1,-3.),60,t,.012);blk(s,'w8',wood(12,((-9,-3,15),(9,-4,15),(-6,-14,16),(7,-15,16),(-13,-10,15),(13,-10,15),(1,-21,16))));webs(s,8,34,((-12,4,-18),(12,12,-3)),.013)
    w.draw(s,t*.6,abdp=.16*np.sin(t*1.9)+w.ab*.5,sway=.14*np.sin(t*1.4),chel=.2+.2*np.sin(t*9));c=w.p+ry(w.yaw)@np.array([0,(b_h:=w.b['p']['h'])-1.0,-.28])*2.5
    s.human((2.35,0,3.9),np.pi+.35,.35,torch=False,head=(-.55,.15*np.sin(t)));pu=1+.25*np.sin(t*3.4)
    return fin(s,[dict(pos=c+[0,-.1,.95],at=c+[0,-3,2],col=(.30,.85,1.),pow=5.5*pu,rad=2.3,sfov=150,vol=1.5),dict(type='dir',pos=(-.45,.75,-.62),at=(0,3,-5),span=18,col=(.40,.58,.95),pow=1.7,vol=.9),dict(pos=(-2,4.,4),at=(0,4,-6),col=(.75,.85,1),pow=4.2,rad=3.6,sfov=110),dict(pos=(3,2,8),at=(0,0,0),col=(.5,.65,.85),pow=.7,rad=4,sh=False)],t,amb=(.030,.044,.062),fogc=(.007,.015,.023),fog=.045,expo=1.45,smap=int(G_['sm']*1.3))
# 9 ---------------------------------------------------------------- hive
def hive(t):
    b=B('hive');k=2.6;T0=1.2;s=V((-3.9+.25*t,3.2,6.7),(-.1,1.9,-.9),54,t,.01,.012*(t>T0)+shk(t,T0,.05,3));blk(s,'c9',cave((-3.6,3.2,6.6),37));webs(s,9,80,((-10,4,-9),(10,9,1)))
    yaw=2.45+.05*np.sin(t);h=b['p']['h']*(1.18+.03*np.sin(t*2));pu=1+.02*np.sin(t*10)*(t>.6);ab=-.42+.05*np.sin(t*2.4)+.10*sm((t-.8)*3);sy=.06*np.sin(t*2.)+.05*np.sin(t*21)*(t>T0);ft={(i,q):rest(b,i,q)+np.array([0,.09*max(0,np.sin(t*3+i*1.9+q*1.1))**6,0]) for i in range(4) for q in(-1,1)}
    s.sp('hive',(.6,0,-1.6),yaw,k,b=b,feet=ft,h=h,abdp=ab,sway=sy,chel=.3+.3*np.sin(t*7),glow=2.6);Y=ry(yaw);r=np.random.default_rng(7);c0=np.array([0,b['p']['abdy'],-b['p']['abd'][2]])
    for i,(P,n,q) in enumerate(b['p']['holes']):
        for j in range(5):
            tt=t-T0-.09*i%1.7-j*.42;tt=t-(T0+(i*.137)%1.5+j*.45)
            if tt<=0:continue
            A=ry(sy)@rx(ab);w0=Y@(A@P+[0,h,0])*k+[.6,0,-1.6];nn=Y@(A@n);e=min(1,tt/.28);p=w0+nn*(e*.34*k*.35-.12);sc=.23*(.5+.5*e)
            if tt>.28:
                u=tt-.28;tg=unit(nn*[1,0,1]+np.array([-.35,0,.55])+r.normal(size=3)*[.3,0,.3]);p=p+tg*u*1.7+[0,.9*u-5.2*u*u,0];gr=p[1]<=.0;p[1]=max(0,p[1])
                if np.linalg.norm(p-s.eye)<.9:continue
                M=ry(np.arctan2(tg[0],tg[2]));s.sp('spiderling',p,0,sc,M=M,b=B('spiderling',1 if (i+j)%3 else 0),feet=spiderfeet(t,i),pitch=0 if gr else .3)
            else:f=unit(np.cross(nn,[0,1,.2]));M=np.stack([f,unit(np.cross(nn,f)),nn],1);s.sp('spiderling',p,0,sc,M=M,b=B('spiderling',1),feet=spiderfeet(t,i))
    return fin(s,[dict(pos=(-2.4,4.2,4.6),at=(.2,1.8,-1),col=(1,.86,.70),pow=6.5,rad=2.9,sfov=100,vol=.3),dict(pos=(5,6.8,-6.5),at=(0,1.5,-1),col=(1,.46,.12),pow=1.8,rad=3.6,sfov=120,vol=2),dict(pos=(-3.4,1.4,6),at=(0,0,0),col=(.8,.75,.8),pow=.8,rad=3.2,sh=False)],t,amb=(.05,.043,.04),fogc=(.014,.010,.005),fog=.042,expo=1.45)
SH=[(reaper,4.6,(2.9,4.1)),(belly,4.6,(1.7,2.2)),(spine,4.6,()),(thousand,3.7,(2.95,3.5)),(pustule,3.7,(2.44,2.9)),(twin,4.4,()),(hive,4.4,()),(abyss,5.0,()),(boneking,4.6,(2.45,3.0))]
def frame(k,f):
    fn,T,bl=SH[k];t=f/FPS
    if bl and bl[0]<=t<=bl[1]:
        a=sum(np.asarray(fn(t+d/FPS*.5)).astype(float) for d in(-.33,0,.33))/3;return Image.fromarray(a.astype(np.uint8))
    return fn(t)
PICK=[(.10,.35,.56,.65,.72,.86),(.10,.30,.42,.50,.68,.90),(.10,.35,.55,.70,.82,.95),(.12,.35,.55,.75,.86,.93),(.10,.40,.62,.68,.74,.9),(.05,.12,.24,.40,.62,.9),(.10,.32,.45,.6,.75,.95),(.05,.25,.45,.6,.8,.97),(.1,.35,.50,.57,.63,.85)]
if __name__=='__main__':
    m=sys.argv[1]
    if m=='test':
        for k in(map(int,sys.argv[2]) if len(sys.argv)>2 else range(9)):
            t0=time.time();row=Image.new('RGB',(960,360))
            for c,x in enumerate(PICK[k]):row.paste(SH[k][0](SH[k][1]*x).resize((320,180)),(c%3*320,c//3*180))
            row.save(f'b{k}.png');print(k,round(time.time()-t0,1),flush=True)
    elif m=='still':
        G_.update(W=1920,H=1080,ss=2,sm=2600,gr=2.)
        for k in map(int,sys.argv[2]):SH[k][0](float(sys.argv[3])).save(f'h{k}.png')
    else:
        for k in map(int,sys.argv[2]):
            p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s','1280x720','-r','30','-i','-','-c:v','libx264','-crf','14','-pix_fmt','yuv420p',f'd{k}.mp4'],stdin=subprocess.PIPE,stderr=subprocess.DEVNULL);t0=time.time()
            for f in range(int(SH[k][1]*FPS)):p.stdin.write(np.asarray(frame(k,f)).tobytes())
            p.stdin.close();p.wait();print('done',k,round(time.time()-t0,1),flush=True)
