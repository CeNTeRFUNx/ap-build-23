from lib import *
sm=lambda x:(lambda t:t*t*(3-2*t))(np.clip(x,0,1))
class Walker:
    """foot-planting gait: alternating tetrapods, feet stay fixed in the world until they lag behind"""
    def __init__(s,name,scale,ground=lambda x,z:0.,pos=(0,0),yaw=0,**k):
        s.b=B(name);s.n=name;s.k=scale;s.g=ground;s.p=np.array([pos[0],0,pos[1]],float);s.yaw=yaw;s.bob=0;s.foot={};s.sw={};s.h=ground(*pos);s.pit=0;s.rol=0;s.vy=s.vp=s.sw_=s.vs=s.ab=s.va=0;s.lv=0;s.L=[i for i in range(len(s.b['p']['legs'])) if i not in s.b['p'].get('arms',())];s.nl=len(s.b['p']['legs'])
        for i in s.L:
            for q in(-1,1):s.foot[(i,q)]=s.target(i,q,np.zeros(3))
    def target(s,i,q,lead):
        r=ry(s.yaw)@rest(s.b,i,q)*s.k+s.p+lead;r[1]=s.g(r[0],r[2]);return r
    def step(s,v,dt,yawrate=0):
        f=np.array([np.sin(s.yaw),0,np.cos(s.yaw)]);s.p=s.p+f*v*dt;s.yaw+=yawrate*dt;reach=np.mean(s.b['p']['reach'])*s.k;thr=reach*.24;dur=np.clip(thr*1.1/max(abs(v),.3),.07,.32)
        busy=[any((i+(q>0))%2==g for (i,q) in s.sw) for g in(0,1)]
        for (i,q) in list(s.foot):
            g=(i+(q>0))%2
            if (i,q) in s.sw:
                a,t0,d=s.sw[(i,q)];t0+=dt;T_=s.target(i,q,f*v*dur*.9);u=min(1,t0/d);p=a+(T_-a)*sm(u);p[1]=a[1]+(T_[1]-a[1])*u+np.sin(np.pi*u**.75)*(reach*.13+abs(T_[1]-a[1])*.6);s.foot[(i,q)]=p
                if u>=1:s.foot[(i,q)]=T_;del s.sw[(i,q)]
                else:s.sw[(i,q)]=(a,t0,d)
            else:
                e=np.linalg.norm((s.foot[(i,q)]-s.target(i,q,f*0))[[0,2]])
                if e>thr*(1+.10*i) and not busy[1-g]:s.sw[(i,q)]=(s.foot[(i,q)].copy(),0.,dur)
        F=s.foot;hy=np.mean([p[1] for p in F.values()]);s.h+=(hy-s.h)*min(1,dt*9);m_=s.nl/2;fr=np.mean([F[k][1] for k in F if k[0]<m_]);ba=np.mean([F[k][1] for k in F if k[0]>=m_]);ac=(v-s.lv)/dt;s.lv=v;s.va+=(-(s.ab)*90-s.va*9+np.clip(ac,-25,25)*1.1)*dt;s.ab+=s.va*dt;s.vs+=(-(s.sw_)*70-s.vs*8-yawrate*9)*dt;s.sw_+=s.vs*dt;s.vp+=(-(s.vy)*120-s.vp*11-abs(np.clip(ac,-25,25))*.35)*dt;s.vy+=s.vp*dt;s.pit+=((-(fr-ba)/(reach*1.3))*.6-s.pit)*min(1,dt*7);s.p[1]=s.h
        s.bob+=dt*max(.2,abs(v))
    def local(s):return {k:ry(-s.yaw)@(p-s.p)/s.k for k,p in s.foot.items()}
    def draw(s,sc,t,feet=None,**k):
        o=dict(feet=s.local() if feet is None else feet,pitch=s.pit+k.pop('dp',0),h=s.b['p']['h']*(1+.035*np.sin(t*5)+s.vy)+k.pop('dh',0),abdp=.04*np.sin(t*3.1)+s.ab,sway=.04*np.sin(t*4.3)+s.sw_,chel=.12+.10*np.sin(t*7),palp=.35+.3*np.sin(t*6));o.update(k);gl=o.pop('glow',.12);sc.sp(s.n,s.p,s.yaw,s.k,glow=gl,b=s.b,**o)
