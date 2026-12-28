"""1.18: how each lord dies. A small stage: the body goes where it is told, planted feet stay where they stood, what is torn off falls by itself, nothing sinks into the floor.
Everything is sampled, thinned and written into the fauna json as "end": {len, tracks:{part:[[t,rx,ry,rz,x,y,z,s]]}, cues:[[t,kind,...]]}."""
import json,sys,os,re,math
import numpy as np
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/fauna/'
LEN=100;ST=2;TT=np.arange(0,LEN+1,ST)
def R(r):
    a,b,c=r;ca,sa,cb,sb,cc,sc=math.cos(a),math.sin(a),math.cos(b),math.sin(b),math.cos(c),math.sin(c)
    return np.array([[cc*cb,cc*sb*sa-sc*ca,cc*sb*ca+sc*sa],[sc*cb,sc*sb*sa+cc*ca,sc*sb*ca-cc*sa],[-sb,cb*sa,cb*ca]])
def eul(m):return np.array([math.atan2(m[2,1],m[2,2]),math.asin(max(-1,min(1,-m[2,0]))),math.atan2(m[1,0],m[0,0])])
EZ=dict(io=lambda u:u*u*(3-2*u),i=lambda u:u*u,o=lambda u:1-(1-u)**2,l=lambda u:u,b=lambda u:u*u/.49 if u<.7 else 1-.16*math.sin((u-.7)/.3*math.pi),e=lambda u:1+2.7*(u-1)**3+1.7*(u-1)**2)
class End:
    def __init__(s,n):
        s.n=n;s.j=json.load(open(A+n+'.json'));s.P={p['name']:p for p in s.j['parts']};s.names=[p['name'] for p in s.j['parts']];s.mv=[];s.off={};s.cues=[];s.feet=0;s.floor=1.;s.soft=set();s.held=None;s.still=False;s.K=s.kids();rt=[p['name'] for p in s.j['parts'] if not p['parent']];s.main='abd' if 'abd' in rt else 'body';s.virt=set(rt)-{s.main};p=s.P[s.main];s.rest=(R(np.array(p['rot'])),np.array(p['pivot'],float))
    def kids(s):
        k={n:[] for n in s.names}
        for p in s.j['parts']:
            if p['parent']:k[p['parent']].append(p['name'])
        return k
    def f(s,pat):return[n for n in s.names if re.fullmatch(pat,n)]
    def under(s,n):o=[n];[o.extend(s.under(k)) for k in s.K[n]];return o
    # t0-t1: part turns (degrees) and moves (sixteenths, y down), scales to k
    def m(s,pat,t0,t1,r=(0,0,0),p=(0,0,0),k=None,e='io',mir=False,lag=0):
        for i,n in enumerate(s.f(pat)):
            q=-1 if mir and (n.rstrip('0123456789b').endswith('R')) else 1;s.mv.append((n,t0+i*lag,t1+i*lag,np.radians([r[0],r[1]*q,r[2]*q]),np.array([p[0]*q,p[1],p[2]],float),k,EZ[e]))
        return s
    def shake(s,pat,t0,t1,a,w=1.6,ax=2):
        for i,n in enumerate(s.f(pat)):s.mv.append((n,t0,t1,('w',a,w,ax,i),None,None,None))
        return s
    # torn off at t: velocity (sixteenths a tick), spin (degrees a tick)
    def drop(s,pat,t,v=(0,-1,0),w=(4,0,3),g=.42,lag=0,out=0.,b=.28):
        for i,n in enumerate(s.f(pat)):s.off[n]=(t+i*lag,np.array(v,float),np.radians(w)*(1 if i%2==0 else -1),g,out,b)
        return s
    def cue(s,t,*a):s.cues.append([t,*a]);return s
    def plant(s,t):s.feet=t;return s
    # ---- running it
    def local(s,n,t):
        r=np.zeros(3);p=np.zeros(3);k=1.
        for q,t0,t1,rr,pp,kk,ez in s.mv:
            if q!=n:continue
            if isinstance(rr,tuple):
                if t0<=t<=t1:v=np.zeros(3);v[rr[3]]=math.radians(rr[1])*math.sin((t-t0)*rr[2]+rr[4]*2.1)*min(1,(t-t0)/4,(t1-t)/4);r=r+v
                continue
            u=0 if t<=t0 else 1 if t>=t1 else ez((t-t0)/(t1-t0));r=r+rr*u;p=p+pp*u
            if kk is not None:k*=1+(kk-1)*u
        return r,p,k
    # legs that hang on nothing in the file hang on the body here
    def base(s,W,n):
        if n in s.virt and s.still:return np.eye(3),np.zeros(3),1.
        if n in s.virt:Rb,tb,kb=W[s.main];Q=Rb@s.rest[0].T;return Q,tb-Q@s.rest[1]*kb,kb
        par=s.P[n]['parent'];return W[par] if par else (np.eye(3),np.zeros(3),1.)
    def world(s,t,over={}):
        W={}
        for p in sorted(s.j['parts'],key=lambda p:p['name']!=s.main):
            n=p['name'];
            if p['parent'] and p['parent'] not in W:continue
            R0,t0,k0=s.base(W,n)
            if n in over and isinstance(over[n][0],str):W[n]=over[n][1];continue
            r,q,k=over[n] if n in over else s.local(n,t);W[n]=(R0@R(np.array(p['rot'])+r),t0+R0@((np.array(p['pivot'],float)+q)*k0),(1. if n in s.virt else k0)*k)
        if len(W)<len(s.names):
            raise SystemExit('order '+s.n)
        return W
    def pts(s,n):
        o=[]
        for b in s.P[n]['boxes']:x,y,z,w,h,d=b['box'];o+=[(x+i*w,y+j*h,z+k*d) for i in(0,1) for j in(0,1) for k in(0,1)]
        return np.array(o,float).reshape(-1,3)
    def run(s):
        P=s.P;PT={n:s.pts(n) for n in s.names};W0=s.world(-1);T={n:[] for n in s.names};legs=[]
        for n in s.f(r'leg\d+'):
            ch=[n];q=n
            while any(k.startswith(('shin','paw','foot','sp')) for k in s.K[q]):q=next(k for k in s.K[q] if k.startswith(('shin','paw','foot','sp')));ch.append(q)
            e=ch[-1]
            if len(PT[e]):v=PT[e]@W0[e][0].T+W0[e][1];i=v[:,1]>v[:,1].max()-2;legs.append((ch,PT[e][i].mean(0),v[i].mean(0)))
        limb=set(q for n in s.f(r'(leg|arm|fore|hand|a|f|x|y|ar|as)\d*f?[LR]?\d*|leg\d+') for q in s.under(n))|{'body'} if False else set(q for n in s.f(r'leg\d+') for q in s.under(n))
        SOFT=set(q for n in s.f(r'arm[LR]|a\d[LR]|ar[LR]|as[LR]|tongue|t[ne][nz]?\d.*|wing[LR]|hind[LR]|ant[LR]|claw[LR]|tail\d?|v\d|h\d|c\d') for q in s.under(n))
        gone={};last={};still={}
        for t in TT:
            if s.held and t>=s.held and not s.still: # legs that no longer belong to what is above them
                W=s.world(t)
                for n in s.virt:r,q,k=s.local(n,t);still[n]=(eul(W[n][0])-np.array(P[n]['rot']),W[n][1]-np.array(P[n]['pivot'],float),W[n][2])
                s.still=True
            over=dict(still);root=[s.main]
            W=s.world(t);lift=0. # the floor
            skip=set(limb)|s.soft|SOFT
            for n in s.off:
                if s.off[n][0]<=t:skip|=set(s.under(n))
            low=max([ (PT[n]@W[n][0].T*W[n][2]+W[n][1])[:,1].max() for n in s.names if n not in skip and len(PT[n])] or [0]);lift=max(0,low-24-s.floor)
            if lift>0:
                for n in root:r,q,k=s.local(n,t);over[n]=(r,q-np.array([0,lift,0]),k)
                W=s.world(t,over)
            if s.feet and t<=s.feet: # feet stay
                for ch,fp,ft in legs:
                    if ch[0] in s.off and s.off[ch[0]][0]<=t:continue
                    x=last.get(ch[0],np.zeros(4))
                    def foot(x):
                        Rm,tt,k=s.base(W,ch[0])
                        for i,c in enumerate(ch):
                            r,q,kk=s.local(c,t);a=np.zeros(3)
                            if i==0:a=x[:3]
                            elif i==1:a=np.array([x[3],0,0]) if abs(P[c]['rot'][2])<.3 else np.array([0,0,x[3]])
                            tt=tt+Rm@((np.array(P[c]['pivot'],float)+q)*(k if i==0 else 1));Rm=Rm@R(np.array(P[c]['rot'])+r+a)
                        return tt+Rm@fp
                    for _ in range(7):
                        e=foot(x)-ft
                        if e@e<.02:break
                        J=np.stack([(foot(x+np.eye(4)[i]*1e-3)-ft-e)/1e-3 for i in range(4)],1);x=x-np.linalg.solve(J.T@J+6*np.eye(4)+np.diag([0,40,0,0]),J.T@e+.6*x);x=np.clip(x,-1.9,1.9)
                    last[ch[0]]=x
                    for i,c in enumerate(ch[:2]):r,q,k=s.local(c,t);over[c]=(r+(x[:3] if i==0 else np.array([x[3],0,0]) if abs(P[c]['rot'][2])<.3 else np.array([0,0,x[3]])),q,k)
                W=s.world(t,over)
            elif last: # they let go
                for ch,_,_ in legs:
                    x=last.get(ch[0]);
                    if x is None or ch[0] in s.off and s.off[ch[0]][0]<=t:continue
                    for i,c in enumerate(ch[:2]):r,q,k=s.local(c,t);over[c]=(r+(x[:3] if i==0 else np.array([x[3],0,0]) if abs(P[c]['rot'][2])<.3 else np.array([0,0,x[3]])),q,k)
                W=s.world(t,over)
            for n in s.names: # torn off
                if n not in s.off or t<s.off[n][0]:continue
                t0,v,w,g,out,bn=s.off[n]
                if n not in gone:
                    Rm,tt,k=W[n];c=tt.copy();c[1]=0;d=c/(np.linalg.norm(c)+1e-6);gone[n]=[Rm.copy(),tt.copy(),k,v+d*out,w.copy(),0]
                else:
                    Rm,tt,k,v,w,rest=gone[n]
                    for _ in range(ST):
                        if rest>=2:break
                        v=v+np.array([0,g,0]);tt=tt+v;Rm=R(w)@Rm;pp=np.concatenate([PT[q]@(Rm.T) for q in(n,) if len(PT[q])]+[np.zeros((1,3))])*k+tt;h=pp[:,1].max()-24-.4
                        if h>0:tt=tt-np.array([0,h,0]);v=np.array([v[0]*.5,-v[1]*bn if v[1]>1 else 0,v[2]*.5]);w=w*.35;rest+=1 if abs(v[1])<.6 else 0
                    gone[n]=[Rm,tt,k,v,w,rest]
                r,q,k=s.local(n,t);over[n]=('w',(gone[n][0],gone[n][1],gone[n][2]*k/ max(1e-3,s.local(n,t0)[2])))
                par=P[n]['parent'];Rp,tp,kp=W[par] if par else (np.eye(3),np.zeros(3),1.);W=s.world(t,over);Rn,tn,kn=W[n];kp=max(kp,1e-3);lr=eul(Rp.T@Rn);lp=Rp.T@(tn-tp)/kp-np.array(P[n]['pivot'],float);T[n].append([t,*np.degrees(lr-np.array(P[n]['rot'])),*lp,kn/kp])
            for n in s.names:
                if len(T[n]) and T[n][-1][0]==t:continue
                if n in s.virt:Rn,tn,kn=W[n];T[n].append([t,*np.degrees(eul(Rn)-np.array(P[n]['rot'])),*(tn-np.array(P[n]['pivot'],float)),kn]);continue
                r,q,k=over[n] if n in over and not isinstance(over[n][0],str) else s.local(n,t);T[n].append([t,*np.degrees(r),*q,k])
        out={}
        for n,k in T.items():
            k=np.array(k,float);k[:,1:4]=np.degrees(np.unwrap(np.radians(k[:,1:4]),axis=0))
            if np.abs(k[:,1:7]).max()<.05 and np.abs(k[:,7]-1).max()<.01:continue
            out[n]=[[round(float(x),2) for x in r] for r in thin(k)]
        s.j['end']=dict(len=LEN,tracks=out,cues=sorted(s.cues,key=lambda c:c[0]));s.W=lambda t:None;return s
    def save(s):json.dump(s.j,open(A+s.n+'.json','w'));return s
def thin(k,tol=np.array([1.2,1.2,1.2,.25,.25,.25,.02])):
    keep=[0,len(k)-1];st=[(0,len(k)-1)]
    while st:
        a,b=st.pop()
        if b-a<2:continue
        u=(k[a+1:b,0]-k[a,0])/(k[b,0]-k[a,0]);e=(np.abs(k[a+1:b,1:]-(k[a,1:]+(k[b,1:]-k[a,1:])*u[:,None]))/tol).max(1);i=int(e.argmax())
        if e[i]>1:i+=a+1;keep.append(i);st+=[(a,i),(i,b)]
    return k[sorted(set(keep))]
