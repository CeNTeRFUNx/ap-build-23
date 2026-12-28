import sys,time,subprocess
from lib import *;import scenes
FPS=30;W,H=1280,720
sm=lambda x:(lambda t:t*t*(3-2*t))(np.clip(x,0,1))
class Walker:
    """foot-planting gait: alternating tetrapods, feet stay fixed in the world until they lag behind"""
    def __init__(s,name,scale,ground=lambda x,z:0.,pos=(0,0),yaw=0,**k):
        s.b=B(name);s.n=name;s.k=scale;s.g=ground;s.p=np.array([pos[0],0,pos[1]],float);s.yaw=yaw;s.bob=0;s.foot={};s.sw={};s.h=ground(*pos);s.pit=0;s.rol=0
        for i in range(4):
            for q in(-1,1):s.foot[(i,q)]=s.target(i,q,np.zeros(3))
    def target(s,i,q,lead):
        r=ry(s.yaw)@rest(s.b,i,q)*s.k+s.p+lead;r[1]=s.g(r[0],r[2]);return r
    def step(s,v,dt,yawrate=0):
        f=np.array([np.sin(s.yaw),0,np.cos(s.yaw)]);s.p=s.p+f*v*dt;s.yaw+=yawrate*dt;reach=np.mean(s.b['p']['reach'])*s.k;thr=reach*.24;dur=np.clip(thr*1.1/max(abs(v),.3),.07,.32)
        busy=[any((i+(q>0))%2==g for (i,q) in s.sw) for g in(0,1)]
        for (i,q) in list(s.foot):
            g=(i+(q>0))%2
            if (i,q) in s.sw:
                a,t0,d=s.sw[(i,q)];t0+=dt;T_=s.target(i,q,f*v*dur*.9);u=min(1,t0/d);p=a+(T_-a)*sm(u);p[1]=a[1]+(T_[1]-a[1])*u+np.sin(np.pi*u)*(reach*.13+abs(T_[1]-a[1])*.6);s.foot[(i,q)]=p
                if u>=1:s.foot[(i,q)]=T_;del s.sw[(i,q)]
                else:s.sw[(i,q)]=(a,t0,d)
            else:
                e=np.linalg.norm((s.foot[(i,q)]-s.target(i,q,f*0))[[0,2]])
                if e>thr*(1+.10*i) and not busy[1-g]:s.sw[(i,q)]=(s.foot[(i,q)].copy(),0.,dur)
        F=s.foot;hy=np.mean([p[1] for p in F.values()]);s.h+=(hy-s.h)*min(1,dt*9);fr=np.mean([F[(i,q)][1] for i in(0,1) for q in(-1,1)]);ba=np.mean([F[(i,q)][1] for i in(2,3) for q in(-1,1)]);s.pit+=((-(fr-ba)/(reach*1.3))*.6-s.pit)*min(1,dt*7);s.p[1]=s.h
        s.bob+=dt*max(.2,abs(v))
    def local(s):return {k:ry(-s.yaw)@(p-s.p)/s.k for k,p in s.foot.items()}
    def draw(s,sc,t,feet=None,**k):
        o=dict(feet=s.local() if feet is None else feet,pitch=s.pit+k.pop('dp',0),h=s.b['p']['h']*(1+.05*np.sin(t*5))+k.pop('dh',0),abdp=.05*np.sin(t*3.1),sway=.05*np.sin(t*4.3),chel=.12+.10*np.sin(t*7),palp=.35+.3*np.sin(t*6));o.update(k);gl=o.pop('glow',.12);sc.sp(s.n,s.p,s.yaw,s.k,glow=gl,b=s.b,**o)
def jitter(t,a):return np.array([np.sin(t*2.1)+.5*np.sin(t*5.3),np.sin(t*2.7+1)+.4*np.sin(t*6.1),0])*a
def V(eye,look,fov,t,a=.008):e=np.array(eye,float)+jitter(t,a);return Sc(W,H,e,np.array(look,float)+jitter(t+9,a*1.5),fov,1.5)
KW=dict(smap=1400,steps=20,grain=3.)
# --- 1 stalker over uneven blocks
ST={}
def g1_(x,z):
    x,z=round(x),round(z)
    if z>=1:return 0.
    return float((np.sin(x*1.3+z*.9)+np.cos(z*1.1-x*.5)>1.0)+(np.sin(x*.7-z*1.7)>.93))
def shot1(f,n,dt):
    t=f*dt
    if f==0:ST['w']=Walker('stalker',1.25,g1_,(-4.6,-1.6),1.35);ST['s']=[Walker('spiderling',.26,g1_,(-6.-i*.5,-.6+(i%3)*.7),1.4) for i in range(5)]
    w=ST['w'];v=0. if 1.9<t<2.7 else 2.5;w.step(v,dt,-.10)
    for i,q in enumerate(ST['s']):q.step(1.9+.2*np.sin(t*3+i) if v else .0,dt,.05*np.sin(t*2+i))
    s=V((1.1+t*.12,1.25,3.7),(w.p[0]*.8+.35,.75+w.h*.3,w.p[2]*.5-.2),46,t);r=np.random.default_rng(1);d={}
    for x in range(-10,11):
        for z in range(-10,5):
            y=g1_(x,z)
            for k in range(int(y)+1):d[(x,y-.5-k,z)]='soilw' if (x*7+z*3)%5<2 else 'grass' if (x+z)%3==0 else 'soil'
    for x,z in((-5,-6),(3,-6),(-1,-8),(7,-4),(-9,-3)):scenes.dtree(d,x,z,9,abs(x))
    s.blocks(d);s.strands([((r.uniform(-9,9),r.uniform(2,6),r.uniform(-8,-4)),(r.uniform(-9,9),r.uniform(2,6),r.uniform(-8,-4)),r.uniform(.5,1.4)) for _ in range(30)],.010,.2,8);w.draw(s,t,glow=.5,chel=.15+.5*sm((t-1.9)*4)*sm((2.8-t)*4))
    for q in ST['s']:q.draw(s,t)
    return s.render([dict(pos=(2.6,3.6,3.2),at=(0,.3,-1),col=(1,.72,.45),pow=3.2,rad=2.6,sfov=95,vol=.3),dict(type='dir',pos=(-.5,.7,-.7),at=(0,0,-2),span=10,col=(.42,.62,1),pow=2.,vol=2.)],amb=(.05,.065,.085),fogc=(.012,.02,.03),fog=.06,expo=1.4,seed=f,**KW)
# --- 2 tarantula: threat -> strike -> death curl
def shot2(f,n,dt):
    t=f*dt;b=B('tarantula');s=V((2.5,1.05,4.6),(0,.85-.25*sm((t-3.2)*2),.3),42,t);d={(x,-.5,z):'soilw' if (x*5+z*3)%4<2 else 'soil' for x in range(-9,10) for z in range(-9,6)}
    for x,z in((-6,-5),(4,-6),(0,-8)):scenes.dtree(d,x,z,9,abs(x)+2)
    s.blocks(d);s.web((-3.6,2.4,-3.6),(1,0,.3),(0,1,0),2.,4)
    th=sm(t/.7)*(1-sm((t-2.0)*7));st=sm((t-2.05)*8)*(1-sm((t-2.35)*3.5));dead=sm((t-3.0)/1.5);fl=sm((t-3.0)*2.4);ft={k:v.copy() for k,v in THREAT(b,th).items()}
    for i in range(4):
        for q in(-1,1):
            v=ft.get((i,q),rest(b,i,q)).copy()
            if i<2:v[1]+=th*.07*np.sin(t*21+i+q);v+=st*np.array([0,.1,.75])
            ft[(i,q)]=v
    roll=np.pi*fl;h=b['p']['h']+.10*th+st*.05+.75*np.sin(np.pi*np.clip((t-3.0)*2.4,0,1))*.55-.05*fl;tw=.05*np.sin(t*38)*np.exp(-max(0,t-3.6)*1.3)*(t>3)
    if fl>0:
        for (i,q),v in ft.items():
            an=np.radians(b['p']['ang'][i]);c=np.array([-q*.13,h+.62+.05*i,.32+.16*np.cos(an)]);o=np.array([-q*np.sin(an)*.95,h+.75,.3+np.cos(an)*.95]);tg=o*(1-dead)+c*dead+tw*np.array([1,1,0]);ft[(i,q)]=v*(1-fl)+tg*fl
    k=1.45;s.sp('tarantula',(0,0,st*.8),.25,k,b=b,feet=ft,pitch=-.42*th+.16*st,h=h,roll=roll,chel=1.0*th+1.1*st+.1,palp=.3+.9*th,abdp=.30*th,glow=.15)
    if .6<t<2.0: # urticating hairs
        r=np.random.default_rng(int(t*15));p=np.array([r.normal(0,.5,90),r.uniform(.3,1.9,90),r.normal(-.5,.6,90)]).T;s.strands([(q,q+r.normal(size=3)*.05,.5) for q in p],.004,0,2)
    return s.render([dict(pos=(-2.6,3.4,3.4),at=(0,.5,0),col=(1,.76,.5),pow=5,rad=2.4,sfov=80,vol=.25),dict(pos=(1.6,1.5,4.4),at=(0,.7,0),col=(1,.80,.62),pow=3.4,rad=2.2,sh=False),dict(pos=(2.6,3.,-4.5),at=(0,.5,0),col=(.40,.6,1),pow=9,rad=2.2,sfov=90,vol=1.8)],amb=(.055,.062,.08),fogc=(.010,.015,.022),fog=.06,expo=1.45,seed=f,**KW)
# --- 3 egg hatch
def shot3(f,n,dt):
    t=f*dt;s=V((.7-.1*t,.95,3.0),(0,.42,0),40,t,.005);d={(x,-.5,z):'silk' if (x+z)%4==0 else 'deepw' for x in range(-8,9) for z in range(-9,5)};
    for x in range(-8,9):
        for y in range(6):d[(x,y+.5,-6+int(np.sin(x)*1.2))]='deepw' if (x+y)%3 else 'deep'
    s.blocks(d);r=np.random.default_rng(3);E=[(np.array([x,0,z]),q) for x,z,q in((-.72,-.2,.40),(.05,-.55,.46),(.78,-.15,.36),(-.25,.35,.30),(.48,.50,.26),(-1.3,-.9,.42),(1.45,-.9,.44),(-1.15,.55,.24))]
    for i,(c,q) in enumerate(E):
        T0=1.0+i*.22;p=sm((t-T0)*3);w=.05*np.sin(t*24+i*2)*np.clip((t-T0+1.0)*1.2,0,1)*(1-p);sq=np.array([1+w+.25*p,(1.18-w)*(1-.72*p),1+w+.25*p])*q;s.blob(c+[0,sq[1]*.82,0],sq,EGG,i+5,.06+.30*p,18,20,.8)
        for j in range(5):
            a=j*1.257+i*1.3;tt=t-T0-.1-j*.10
            if tt>0:
                D_=.22+tt*1.25;ph=np.sin(t*30+j+i);y=max(0,.55*q*2-tt*2.6*tt*1.2)*(tt<.5);pos=c+np.array([np.sin(a)*D_,y,np.cos(a)*D_]);b=B('spiderling',1);ft={(m,u):rest(b,m,u)+np.array([0,max(0,.22*np.sin(t*34+(m+(u>0))%2*np.pi)),.20*np.cos(t*34+(m+(u>0))%2*np.pi)]) for m in range(4) for u in(-1,1)};s.sp('spiderling',pos,a+.2*ph,.17,b=b,feet=ft)
    s.strands([(c+[0,q*1.5,0]+r.normal(size=3)*.1,(c[0]+r.uniform(-1.5,1.5),r.uniform(1.5,4),c[2]-r.uniform(0,3)),r.uniform(.5,1.2)) for c,q in E for _ in range(5)],.005,.05,6)
    return s.render([dict(pos=(.2,1.0,-2.6),at=(0,.4,0),col=(1,.36,.14),pow=4.2,rad=1.3,sfov=120,vol=1.2),dict(pos=(-1.8,2.6,2.2),at=(0,.3,0),col=(.75,.82,1),pow=2.6,rad=1.6,sfov=80,vol=.2)],amb=(.035,.032,.04),fogc=(.012,.006,.007),fog=.07,expo=1.5,seed=f,**dict(KW,steps=16),aor=.12)
# --- 4 broodmother rises & roars
BG={}
def shot4(f,n,dt):
    t=f*dt;b=B('broodmother');s=V((1.5-.2*t,1.0,8.8-.35*t),(-.1,2.7+.25*sm((t-1.2)*1.4),-1),56,t,.01+.06*sm((t-1.9)*4)*(1-sm((t-3.8)*2)))
    if not BG:r=np.random.default_rng(8);BG['d']=scenes.cavern(12.5,9,12.5,1.5,(-15,16,0,13,-15,15),scenes.mixl,eye=np.array((1.5,1.,8.6)),keep=2.6)
    s.blocks(BG['d']);k=sm((t-1.1)*1.3);sh=np.sin(t*47)*.02*sm((t-1.9)*4);ft={q:v+np.array([sh*3,.10*np.sin(t*9+q[0]*2+q[1])*k,0]) for q,v in THREAT(b,.12+.98*k).items()}
    s.sp('broodmother',(-.2,0,-2.3),.15+.04*np.sin(t),2.75,b=b,glow=.5+.8*k,feet=ft,pitch=.08-.17*k+sh,h=.66+.30*k+.012*np.sin(t*2.3),chel=.1+.95*k*(.85+.15*np.sin(t*40)),palp=.3+.8*k,abdp=.04*np.sin(t*2.3)+.22*k,sway=.05*np.sin(t*1.7))
    for i,(x,z,n_) in enumerate(((-6.4,2,8),(5.4,1.4,8),(-4.8,5,6),(4.6,4.7,6))):s.eggs((x,0,z),n_,i,1.1)
    for i,(x,z,y) in enumerate(((-5,.5,3.9),(5,-2,4.2))):s.cocoon((x+.06*np.sin(t*1.3+i),y,z),9.6,2.,i+20)
    r=np.random.default_rng(int(t*24))
    if k>.6: # spit & dust
        o=np.array([0,2.4,.2]);s.strands([(o+r.normal(size=3)*.15,o+np.array([r.normal()*1.3,r.normal()*.8-.3,r.uniform(1,4)]),r.uniform(.3,.9)) for _ in range(16)],.006,.1,4);q=np.array([r.uniform(-6,6,50),r.uniform(0,7,50),r.uniform(-4,6,50)]).T;s.cubes(q,'stone',.03,sh=False)
    return s.render([dict(pos=(.8,1.6,5.6),at=(-.2,2.6,-2),col=(1,.72,.46),pow=7.5*(1+.12*np.sin(t*17)+.06*np.sin(t*31)),rad=2.8,sfov=100,vol=.35),dict(pos=(-3.5,7.2,-7),at=(-.5,1,0),col=(1,.14,.07),pow=3.4,rad=3.8,sfov=120,vol=1.8)],amb=(.038,.03,.036),fogc=(.013,.006,.008),fog=.045,expo=1.45,seed=f,**KW)
# --- 5 corridor: nightmare moves in the dark between flickers, then lunges
def shot5(f,n,dt):
    t=f*dt;T1=4.4;s=V((0,1.55,3.6),(0,1.35+.2*sm((t-3.6)),-4),62,t,.012+.05*(t>T1));d={}
    for z in range(-16,6):
        for x in(-3,-2,-1,0,1,2,3):d[(x,-.5,z)]='dplank';d[(x,4.5,z)]='dplank'
        for y in range(4):
            for x in(-3,3):d[(x,y+.5,z)]='log' if z%4==0 else 'cob' if y==0 else 'plank'
    s.blocks(d);r=np.random.default_rng(2);s.strands([((r.uniform(-2.4,2.4),3.98,z),(r.uniform(-2.4,2.4),r.uniform(3.,3.9),z+r.uniform(-2,2)),r.uniform(.4,1)) for z in np.linspace(-14,1,40)],.006,.1,6)
    seq=[(0,1,-11.5),(1.05,1,-11.5),(1.30,0,0),(1.55,1,-8.2),(2.35,0,0),(2.6,1,-5.4),(3.25,0,0),(3.62,1,-3.2),(4.15,0,0),(T1,1,-2.6)];on=1;z=-11.5
    for a,o,p in seq:
        if t>=a:
            on=o
            if o:z=p
    fk=on*(1 if np.sin(t*90)+np.sin(t*53)>-1.2 else .25);b=B('nightmare');lu=sm((t-T1)/.16) if t>=T1 else 0;tw=np.sin(t*31)*.05;k=1.02
    ft={(i,q):np.array([q*(1.05+.25*(i%2))*1.35,(1.5,.9,.35,.0)[i],(1.7,.9,-.3,-1.7)[i]])+[0,.05*np.sin(t*23+i*2+q),0] for i in range(4) for q in(-1,1)}
    if lu:
        for q in(-1,1):ft[(0,q)]=np.array([q*(1.2-.75*lu),1.5+.2*lu+.12*np.sin(t*50+q),1.7+.9*lu]);ft[(1,q)]=np.array([q*1.5,1.1+.1*np.sin(t*44),1.5])
    if on:s.sp('nightmare',(0,.35*(1-lu)+.62*lu,z+lu*4.55),tw*.6,k,b=b,feet=ft,pitch=.10-.12*lu+tw*(1+2*lu),h=.85,chel=.25+.7*lu+.12*np.sin(t*60)*lu,palp=.6+.9*lu+.3*np.sin(t*27),glow=.35 if not lu else .03,roll=tw*1.5)
    L=[dict(pos=(0,3.7,1.6),at=(0,.8,-3),col=(1,.78,.5) if not lu else (1,.86,.78),pow=max(.001,(1.35 if not lu else .85)*fk),rad=2.1,sfov=130,vol=.7),dict(pos=(0,3.0,-13),at=(0,1,-4),col=(1,.12,.07),pow=2.6*(on or .12),rad=2.6,sfov=120,vol=1.6)]
    if lu:L.append(dict(pos=(.4,1.9,3.5),at=(0,1.4,2),col=(1,.86,.74),pow=.85*fk,rad=.7,sh=False))
    im=s.render(L,amb=(.010,.011,.016) if not on else (.018,.019,.026),fogc=(.004,.003,.004),fog=.07,expo=1.5,seed=f,**KW)
    return im
# --- 6 colossus passing through the forest
FG={}
def shot6(f,n,dt):
    t=f*dt
    if f==0:FG['w']=Walker('colossus',4.1,lambda x,z:0.,(-9.5,-9.5),1.45);r=np.random.default_rng(4);d=scenes.terrain((-22,23),(-26,10),lambda x,z:0,lambda x,z,k:'soilw' if np.sin(x*.8+z*.5)>.3 else 'grass' if r.uniform()<.25 else 'soil');tp=[];[tp.extend(scenes.dtree(d,x,z,h,i)) for i,(x,z,h) in enumerate([(-11,-3,12),(10,-4,13),(-5,-18,16),(5,-19,16),(14,-14,15),(-15,-13,15),(0,-22,16)])];FG['d']=d
    w=FG['w'];w.step(4.0,dt);s=V((.6,1.3,8.2),(w.p[0]*.35,3.4,-6),58,t,.012+.02*abs(np.sin(t*4.2)));s.blocks(FG['d'])
    if w.sw=={} : pass
    w.draw(s,t*.5,glow=1.0,chel=.3);r=np.random.default_rng(9);s.strands([((r.uniform(-14,14),r.uniform(4,11),r.uniform(-18,-3)),(r.uniform(-14,14),r.uniform(4,11),r.uniform(-18,-3)),r.uniform(.6,1.6)) for _ in range(36)],.014,.18,10);s.human((2.2,0,3.6),np.pi+.35-.05*t,1.45,head=(-.35,.2-.12*t));h=s.hand
    return s.render([torch_l(h,(0,2.5,-6),3.6*(1+.1*np.sin(t*19)),2.6),dict(type='dir',pos=(-.45,.75,-.62),at=(0,3,-6),span=18,col=(.42,.62,.95),pow=2.2,vol=1.0),dict(pos=(0,3,1.5),at=(w.p[0],3,-9),col=(.8,.86,1),pow=4.6,rad=3.8,sfov=110),dict(pos=(3,3,9),at=(0,0,0),col=(.5,.6,.8),pow=.5,rad=5,sh=False)],amb=(.036,.05,.068),fogc=(.011,.018,.025),fog=.042,expo=1.35,seed=f,**dict(KW,smap=2000))
SH=[('Следящий: лапы встают на рельеф',shot1,4.2),('Кладка вылупляется',shot3,3.6),('Птицеед: угроза, удар, смерть',shot2,5.2),('Колосс проходит по лесу',shot6,5.0),('Матка: рык второй фазы',shot4,4.6),('Кошмар: движется, когда гаснет свет',shot5,5.3)]
if __name__=='__main__':
    if sys.argv[1]=='test':
        for k,(nm,fn,T_) in enumerate(SH):
            if len(sys.argv)>2 and str(k) not in sys.argv[2]:continue
            pick=[int(T_*FPS*x) for x in(.12,.30,.46,.62,.8,.95)];t0=time.time();row=Image.new('RGB',(640*3,720));c=0
            for f in range(int(T_*FPS)):
                if k in(0,3) or f in pick:
                    if k in(0,3) and f not in pick: # advance sim only
                        o=Sc.render;Sc.render=lambda *a,**q:None;fn(f,0,1/FPS);Sc.render=o;continue
                    row.paste(fn(f,0,1/FPS).resize((640,360)),(c%3*640,c//3*360));c+=1
            row.save(f'a{k}.png');print(k,round(time.time()-t0,1),flush=True)
    else:
        k=int(sys.argv[2]);nm,fn,T_=SH[k];p=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-','-c:v','libx264','-crf','14','-preset','fast','-pix_fmt','yuv420p',f'c{k}.mp4'],stdin=subprocess.PIPE);t0=time.time()
        for f in range(int(T_*FPS)):p.stdin.write(np.asarray(fn(f,0,1/FPS)).tobytes())
        p.stdin.close();p.wait();print(k,round(time.time()-t0,1),flush=True)
