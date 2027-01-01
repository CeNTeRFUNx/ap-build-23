"""2.5: second round on five of the six: the ape, the slime, the scarab, the golden crab, the great knight with a two-handed sword."""
from lords27p import *
from lords27p import ALL
import lords27p
from scipy.optimize import minimize
RX,RY,RZ=beasts.rx,beasts.ry,beasts.rz
def fk(P,name): # where a part stands: the same order of turns the game uses, y down
    by={p[0]:p for p in P};way=[];n=name
    while n:way.insert(0,by[n]);n=by[n][1]
    M=np.eye(3);t=np.zeros(3)
    for p in way:
        x,y,z=p[2];t=t+M@np.array([x,(24-y) if p[1] is None else -y,z],float);a=np.radians(p[3]);M=M@RZ(a[2])@RY(a[1])@RX(a[0])
    return M,t
def turn(M):return tuple(float(np.degrees(v)) for v in(np.arctan2(M[2,1],M[2,2]),np.arcsin(-np.clip(M[2,0],-1,1)),np.arctan2(M[1,0],M[0,0])))
dn=lambda x,y,z:np.array([x,24-y,z],float)
def setrot(P,n,r):
    i=next(i for i,p in enumerate(P) if p[0]==n);P[i]=(*P[i][:3],tuple(r),P[i][4])
def reach(P,q,target,start): # turn upper arm and forearm until the palm is where the hilt is
    grip=np.array([0,5.,-2.])
    def put(v):setrot(P,'arm'+q,(v[0],v[1],v[2]));setrot(P,'fore'+q,(v[3],0,v[4]))
    def cost(v):
        put(v);M,t=fk(P,'hand'+q);return float(((t+M@grip-target)**2).sum())+.004*float(((np.array(v)-start)**2).sum())
    b=minimize(cost,start,method='Nelder-Mead',options=dict(maxiter=1400,xatol=.01,fatol=.001));put(b.x);M,t=fk(P,'hand'+q);d=float(np.linalg.norm(t+M@grip-target));assert d<5,('the hand does not reach',q,d)
def knight4():
    k0=lords27p.done;box=[];lords27p.done=lambda n,P,tw:box.append(P)
    try:lords27p.knight3()
    finally:lords27p.done=k0
    IW.clear();P=[p for p in box[0] if not p[0].startswith(('shd','shk','sr','sb','mf','mt','blad'))]
    setrot(P,'body',(6,4,0));setrot(P,'handL',(0,0,0))
    for i in range(4):setrot(P,f'fi{i}L',(-76,0,0));setrot(P,f'fk{i}L',(-86,0,0))
    H1,H2=dn(-14,84,-31),dn(1,71,-31);ax=(H1-H2)/np.linalg.norm(H1-H2);reach(P,'R',H1,np.array([-50,0,10,-50,0.]));reach(P,'L',H2,np.array([-50,0,-20,-50,0.]))
    Y=-ax;Z_=np.array([.3,0,1.]);Z_-=Y*(Z_@Y);Z_/=np.linalg.norm(Z_);M=np.column_stack([np.cross(Y,Z_),Y,Z_]);Mh,th=fk(P,'handR');at=Mh.T@(H1-th);W,Y_,B_='p_ste','m_gld','p_blu'
    st=[Q(-2.2,-34,-2.2,4.4,46,4.4,B_,3.6),*[Q(-2.7,y,-2.7,5.4,1.8,5.4,Y_,5) for y in range(-30,10,6)],*bl(0,-42,0,9,8,9,Y_,5),Qg(-2,-40,-5.2,4,4,1.2,'p_sun',4),*bl(0,11,0,17,13,11,Y_,4.8),Q(-34,14,-3.4,68,6,6.8,Y_,4.6),*two_(lambda s:Q(s*34-3.4,10,-4,6.8,14,8,Y_,5.2)),*two_(lambda s:Q(s*31-1.6,24,-2.4,3.2,7,4.8,Y_,5.8)),Q(-5,14,-7,10,10,14,B_,4.4),Qg(-2.8,16,-7.8,5.6,5.6,15.6,'p_sun',3.4)]
    L=146;y=24;n=[(1.24,.05),(1.1,.05),(1.,.2),(.97,.2),(.94,.2)]+[(.92*(1-(i+.5)/11),.0273) for i in range(11)]
    for i,(f,h) in enumerate(n):
        a=23*f;h*=L;st+=[blk(-a/2,y,-2.1,a,h+.1,4.2,W,4.8,cut=20),Q(-a/2-1.6,y,-.9,2.4,h+.1,1.8,W,7),Q(a/2-.8,y,-.9,2.4,h+.1,1.8,W,7)]
        if f>.5:st+=[Q(-3.4,y,-2.6,6.8,h+.1,5.2,B_,4),Qg(-1,y,-3,2,h+.1,6,'p_sun',3)]
        y+=h
    for yy in(40,66,92):st+=[Q(-5,yy,-3.3,10,2.4,6.6,Y_,5.4)]
    P+=[('blade','handR',(at[0],-at[1],at[2]),turn(Mh.T@M),st)];done('sunknight27',P,2048)
rmp('q_red','14020a 2e0410 54081a 821024 b01c30 d83c44 f4787c ffc4c0');rmp('q_cor','3c0200 781004 c0280c f85818 ffa040 ffdc80 fff8d8 ffffff');rmp('q_eye','4a3a3c 7c6a66 b0a098 d8ccc0 f0e8dc fcf8f0 ffffff ffffff')
def slime3(): # raw and red; the bones of those it ate have become its teeth and its hands
    M,C,B='q_red','q_cor','m_bone';P=[('body',None,(0,0,6),(0,0,0),[*rnd(0,-2,0,118,32,100,M,3.1,6),*rnd(0,26,3,104,36,84,M,3.7,6)]),('top','body',(0,58,8),(13,0,-3),[*rnd(0,-4,0,86,26,68,M,4.1,5),*rnd(5,20,2,56,15,46,M,4.6,4)])]
    P+=skirt('dr','body',(0,22,0),13,55,46,lambda i:26+i%3*9,lambda i:point(19,22+i*5%4*6,8,M,M,1.4,False),.5)+skirt('pd','body',(0,2,0),12,50,42,lambda i:88,lambda i:bl(0,-(20+i%3*7),0,23,21+i%3*7,4.4,M,3.6))+skirt('dt','top',(0,4,0),9,40,31,lambda i:22,lambda i:point(17,22+i*5%3*7,7,M,M,1.4,False),.3)
    P+=[('maw','body',(0,9,-44),(-7,0,0),[Q(-36,2,1,72,36,12,'pit',0),Q(-26,-3,0,52,47,12,'pit',0),Qg(-19,9,-.6,38,30,2,C,1),Qg(-11,15,-1.2,22,18,2,C,2.4),*[Q(-40+i*10.2,45-abs(i-3.5)**2*1.5,-6+abs(i-3.5)*1.2,10.6,9+i%3*1.6,16,M,5+i%2*.3) for i in range(8)],*[Q(-38+i*10.9,-8+abs(i-3)**2*1.7,-9+abs(i-3)*1.6,11.3,9+i%2*1.6,18,M,4.7+i%2*.3) for i in range(7)],*two_(lambda s:Q(s*41-5,8,-1,10,32,13,M,4.5))])]
    for ring_,(k,R1,R2,l,z,a) in enumerate(((15,34,22,19,-3,4.6),(11,23,15,11,-1,3.4))): # two rows of ribs and shins all round the throat
        for i in range(k):
            b=(i+.5*ring_)*6.283/k;ll=l*(.72+.45*((i*7)%5)/4);P+=[(f'te{ring_}{i}','maw',(R1*sin(b),24+R2*cos(b),z),(0,0,float(np.degrees(b))),[]),(f'tk{ring_}{i}',f'te{ring_}{i}',(0,0,0),(14,0,(i*37)%24-12),[Q(-a/2,-ll*.62,-a*.4,a,ll*.62+3,a*.8,B,5),Q(-a*.3,-ll*.9,-a*.25,a*.6,ll*.3,a*.5,B,6),Q(-a*.13,-ll*1.08,-a*.13,a*.26,ll*.2,a*.26,B,7)])]
    for i in range(5):P+=[(f'gt{i}','maw',(-22+i*11,46-abs(i-2)*3,-5),(0,0,0),[Q(-1.6,-(30,12,40,18,26)[i],-1.2,3.2,(30,12,40,18,26)[i],2.4,M,5.6),Q(-2.6,-(30,12,40,18,26)[i]-3,-1.8,5.2,4,3.6,M,6)])]
    for i,(x,y,z,a,rl) in enumerate(((-23,15,-35,20,8),(17,20,-34,13,-14),(-2,31,-29,9,0),(33,9,-31,8,20),(0,11,-37,6.4,0),(28,27,-26,6,0),(-40,6,-28,7,-12))): # none of them match, all of them stare
        P+=[(f'ey{i}','top',(x,y,z),(-16,x*-.5,rl),[*bl(0,-a*.66,1,a*1.4,a*1.32,8,M,5,b=.2),*bl(0,-a*.48,-2,a*1.02,a*.96,7,'q_eye',5,b=.22),Q(-a*.4,a*.1,-5.8,a*.3,1,1,M,5),Q(a*.12,-a*.3,-5.8,a*.3,1,1,M,5),Q(-a*.17,-a*.17,-6,a*.34,a*.34,1.2,C,3),Q(-a*.08,-a*.08,-6.5,a*.16,a*.16,1.2,'pit',0)]),(f'el{i}',f'ey{i}',(0,a*.5,-2),(0,0,0),[Q(-a*.7,-a*.16,-5,a*1.4,a*.4,8,M,5.6)])]
    def bones(n,par,at,rt,k,claw_=1): # an arm with a hand, without the rest
        o=[(n,par,at,rt,[*bl(0,-3,0,5*k,24*k,5*k,B,4.4),*bl(0,19*k,0,7*k,4*k,7*k,B,5)]),(n+'f',n,(0,22*k,0),(38,0,-10),[Q(-2.6*k,0,-1.4*k,2*k,19*k,2.8*k,B,4.6),Q(.8*k,0,-1.4*k,2*k,19*k,2.8*k,B,4.2),*bl(0,18*k,0,8*k,6*k,4*k,B,5)])]
        for i in range(4):o+=hook(f'{n}h{i}',n+'f',((-3+i*2)*k,23*k,0),(6,0,(i-1.5)*-13),[(6*k,0,0),(5.4*k,34,0),(4*k,34,0)],2*k,.7,B,(5.4,3.6))
        return o
    P+=bones('ba','body',(50,46,-24),(40,0,38),1.3)+bones('bb_','top',(-31,14,-12),(20,0,-46),1.15)+bones('bc','body',(-52,22,-30),(64,0,-30),1.2)+bones('bd','top',(20,33,2),(-8,0,30),1.)
    def sk(n,par,at,rt,k):return[(n,par,at,rt,[*bl(0,-5*k,0,12*k,11*k,12*k,B,5),*two_(lambda s:Q(s*2.9*k-1.7*k,-.8*k,-6.6*k,3.4*k,3.8*k,1.3,'pit',0)),Q(-.9*k,-3*k,-6.6*k,1.8*k,1.8*k,1.3,'pit',0),Q(-3.8*k,-10*k,-5.6*k,7.6*k,2.6*k,6*k,B,4.4),*[Q((-3.4+j*1.5)*k,-6.4*k,-6.2*k,1*k,2*k,1.2,B,6.4) for j in range(5)]])]
    P+=sk('s0','body',(-48,42,-32),(-16,24,-16),1.25)+sk('s1','body',(48,20,-40),(-30,-24,24),1.1)+sk('s2','top',(38,16,-14),(-20,-34,10),.95)
    for i,(at,rt) in enumerate((((-14,33,6),(-14,20,160)),((10,35,8),(18,-10,-164)))):P+=[(f'sw{i}','top',at,rt,[Q(-1.1,-9,-1.1,2.2,10,2.2,'p_lea',4),Q(-5,0,-1.4,10,2.4,2.8,'p_ste',3),blk(-2.2,2,-.8,4.4,26,1.6,'p_ste',4)])]
    for s,q in LR:
        P+=[('arm'+q,'body',(50*s,42,-10),((-58,0,-42) if s>0 else (-40,0,40)),rnd(0,-32,0,27,38,27,M,3.9,4)),('fore'+q,'arm'+q,(0,-28,0),((-16,0,26) if s>0 else (-16,0,-24)),rnd(0,-28,0,23,32,23,M,4.2,4)),('hand'+q,'fore'+q,(0,-26,0),(34,0,0),rnd(0,-12,0,31,16,29,M,4.6,3))]
        for i in range(4):P+=hook(f'fi{i}{q}','hand'+q,(-10.5+i*7,-7,-11),(-112+180+34,0,(1.5-i)*9),[(10,0,0),(9,26,0),(8,26,0)],5.4,.8,B,(5,4))
    done('greatslime27',P,2048)
def scarab3(): # the same lord, twice the man
    import inspect,re
    c=inspect.getsource(lords27p.scarab)
    def r(a,b,n=1):
        nonlocal c;assert c.count(a)>=1,a;c=c.replace(a,b)
    r('def scarab()','def sc_()')
    r("[*bl(0,4,0,26,10,20,K,3),*bl(0,13,0,38,10,26,K,3.6),*bl(0,22,0,46,12,28,S,4),*bl(0,33,1,32,5,21,S,4.6)]","[*bl(0,3,0,25,9,20,K,3),*bl(0,11,0,38,8,27,K,3.5),*bl(0,18,0,56,9,32,K,3.9),*bl(0,26,0,66,12,35,S,4.1),*bl(0,37,1,46,6,26,K,4.4),*bl(0,42,1,30,5,20,K,4.8),*[Q(s*4.9-4.3,12-j*6,-15.4+j*1.2,8.6,5.3,4,K,5.4-j*.2,gy=(.9,-1)) for s in(-1,1) for j in range(3)],*[Q(s*(17-j*1.5)-4,19-j*5,-15+j,7.4,3.6,6,K,4.8) for s in(-1,1) for j in range(3)]]")
    r("'body',(0,34,-15.4),(-9,20*s,0),[x for (a,y,h) in((24,-10,10),(20,-17,7),(13,-23,6))","'body',(0,40,-19.4),(-11,17*s,0),[x for (a,y,h) in((32,-11,11),(30,-19,8),(23,-25,6))")
    r("y,-2.4,a,h+.1,5,S,5)","y,-3,a,h+.1,7,S,5)");r("('disc','body',(0,24,-20.6)","('disc','body',(0,31,-27)")
    r("('neck','body',(0,36,-5),(4,0,0),bl(0,-3,0,13,9,12,K,2.6))","('neck','body',(0,43,-7),(4,0,0),bl(0,-5,0,23,11,20,K,3.4))");r("'body',(9*s,35,12)","'body',(11*s,41,15)");r("'body',(7*s,31,10)","'body',(9*s,37,13)")
    r("((27,25,23,23,","((32,38,25,25,");r("(13,20,18,19,","(15,26,20,21,")
    r("[*bl(0,-L1,0,10-k*2,L1+2,11-k*2,K,3.8)]","[*rnd(0,-L1,0,(21,15)[k],L1+3,(22,16)[k],K,4,5),*bl(0,-L1+4,-(4.6,3)[k],(15,10)[k],L1*.6,(15,11)[k],K,4.8,b=.2)]")
    r("*bl(0,-L2,0,11-k*2.4,L2,12-k*2.4,S,4.3)","*bl(0,-L2*.55,0,(23,16)[k],L2*.5,(24,17)[k],S,4.5,b=.18),*bl(0,-L2,0,(18,12)[k],L2*.6,(19,13)[k],S,4.1,b=.16)");r("bl(0,-6,0,9-k*2,7,8-k,K,4.4)","bl(0,-8,0,(16,11)[k],9,(14,10)[k],K,4.4)")
    r("((-3+i*3)*(1-k*.2),-5,-1)","((-5+i*5)*(1-k*.3),-7,-2)");r("2.8-k*.4,.8,K","(4.6,3.4)[k],1.2,K");r("(5.4,0,0),(5,-74","(7.4,0,0),(6.4,-74");r("(0,2,5-k),(174,0,0),point(11-k*2,18-k*4,3,S,D_,1)","(0,2,10-k*3),(168,0,0),point(17-k*4,26-k*6,3.6,S,D_,1.1)")
    r("('shp'+q,'body',(23*s,33,0),(0,0,0),bl(3*s,-8,0,18,14,24,K,3.4))","('shp'+q,'body',(33*s,38,0),(0,0,0),rnd(4*s,-14,0,32,24,34,K,4,5))");r("side((26,24,20)[j],(26,28,24)[j],5,s,S,D_)","side((33,30,25)[j],(33,35,30)[j],6,s,S,D_)");r("((1+j*1.4)*s,6-j*3.4,0)","((1+j*1.6)*s,9-j*4,0)")
    r("(10*s,52,6),r,[*bl(0,-26,0,15,29,17,S,4)]","(13*s,52,6),r,[*bl(0,-15,0,24,19,27,K,4,b=.18),*bl(0,-26,0,20,15,22,K,3.8,b=.18)]");r("(0,-2,-9),(-4,0,0),point(15,24,3,S,D_,1.1)","(0,-1,-13.6),(-4,0,0),point(20,25,3.4,S,D_,1.1)")
    r("[*bl(0,-22,0,11,25,12,K,4),*bl(0,-15,0,14,8,15,S,4.4)]","[*bl(0,-22,0,15,25,16,K,4),*bl(0,-14,2,20,13,20,K,4.5,b=.2)]");r("(0,6,-7),(-8,0,0),point(13,20,3.6,S,D_,1.1)","(0,6,-10),(-8,0,0),point(17,24,4,S,D_,1.1)");r("*bl(0,-6,0,14,7,15,S,4)","*bl(0,-6,0,20,7,20,S,4)")
    i=c.index('    def khop(s)');j=c.index('    for k,(y,x0',i);c=c[:i]+'    def khop(s):return[]\n'+c[j:];r("'bk'+q,'bl'+q,(0,0,0),(0,34*s,0),khop(s))]","'bk'+q,'bl'+q,(0,0,0),(0,34*s,0),khop(s))]+sickle(q,s)")
    g=globals();exec(c,g);g['sc_']()
def sickle(q,s): # straight to a hand's length, then a bow; whole pieces that turn, not a staircase
    D_,W='m_gld','p_ste';o=[('kh'+q,'bk'+q,(0,0,0),(0,0,0),[Q(-2,-22,-2,4,42,4,'p_lea',4),*[Q(-2.5,y,-2.5,5,2,5,D_,5) for y in(-14,-4,6)],*bl(0,-27,0,7,6,7,D_,5),*bl(0,18,0,15,6,9,D_,5),Qg(-2,19.4,-5.2,4,3.4,1.2,'p_fe1',4),blk(-4,24,-1.9,8,14.2,3.8,W,4.4),Q(-1,24,-2.4,2,14,4.8,D_,5)])];par='kh'+q;y=38
    for i,(t,w_) in enumerate(((-34,11),(26,13),(26,14),(24,13),(20,10),(14,6))):
        l=16 if i<5 else 13;n=f'ks{i}{q}';x0=-w_/2;e=s>0;o+=[(n,par,(0,y-(0 if i==0 else 1.4),0),(0,0,t*s),[blk(x0,-1.5,-1.9,w_,l+1.6,3.8,W,4.6),Q(x0 if e else x0+w_-3,-1.5,-2.5,3,l+1.6,5,D_,5),Q(x0+w_-.8 if e else x0-2,-1.5,-.8,2.8,l+1.6,1.6,W,7),*([Q(-1.6,l*.3,-2.4,3.2,4,4.8,'p_sca',5)] if i in(1,2,3) else [])])];par=n;y=l
    return o+[(f'kt{q}',par,(0,y,0),(0,0,10*s),[blk(-2.4,-1,-1.6,4.4,5,3.2,W,5.6),Q(-1.2,3.6,-1,2.2,4,2,W,7)])]
def ape3(): # a gorilla first, a king second: brow, muzzle, fangs, bare black chest, arms longer than legs
    F,S,I,B='p_fur','p_skn','n_ice','m_bone';tf=lambda w_,l,t=4:point(w_,l,t,F,F,.9,False)
    P=[('body',None,(0,60,16),(30,0,0),[*rnd(0,-18,0,46,26,40,F,3.5,5),*rnd(0,2,1,56,20,42,F,3.9,4),*rnd(0,16,2,74,26,46,F,4.3,5),*bl(0,-13,-18,31,22,9,S,3.6,b=.2),*[Q(s*6.6-6,-11+j*7.4,-24.6+abs(j-1)*.8,12,6.6,5,S,4.6,gy=(1,-1)) for s in(-1,1) for j in range(3)]])]
    for s,q in LR:P+=[('pc'+q,'body',(1*s,35,-22),(-8,12*s,0),[blk(0 if s>0 else -28,-20,-5,28,20,11,S,4.8),blk(0 if s>0 else -25,-23.4,-4,25,4,9,S,4)])]
    for y,ang,l,rz_,w_ in((36,(-60,-25,15,55,90),30,17,21),(22,(-85,-45,0,45,85),32,23,22),(6,(-80,-35,10,50,85),28,21,20),(-8,(-70,-25,25,70),24,20,18)): # fur lies down his back, none on his front
        for i,a in enumerate(ang):b=np.radians(a);P+=[(f'fb{y}{i}','body',(30*sin(b),y,2+rz_*cos(b)),(0,float(a),0),[]),(f'fc{y}{i}',f'fb{y}{i}',(0,0,0),(18+i%2*7,0,0),tf(w_,l+i*5%3*4))]
    for i,(at,rt,l,R_) in enumerate((((0,38,20),(-46,0,6),46,11),((-16,36,17),(-36,0,-28),34,8.4),((18,34,17),(-42,0,32),30,7.6),((-8,20,23),(-72,0,-14),30,7.4),((12,16,23),(-80,0,16),25,6.4))):P+=crystal(f'ic{i}','body',at,rt,l,R_,I,'n_ice' if i==0 else None,twist=i*17)
    P+=[('neck','body',(0,40,-15),(-4,0,0),rnd(0,-12,2,40,20,32,F,4.2,4)),('head','neck',(0,4,-16),(-36,0,0),[*rnd(0,-5,5,34,22,28,F,4.2,4),*bl(0,16.6,6,26,7,23,F,4.8,b=.2),*bl(0,23,8,17,6,18,F,5.2,b=.22),*bl(0,28.6,10,9,4,13,F,5.6,b=.22), # the crest over the skull
        *bl(0,-4,-8,28,17,12,S,4,b=.14),blk(-15.4,12.4,-17.6,30.8,5,11,S,4.8),blk(-11,15.6,-15.6,22,3.4,8,S,5.2),
        *bl(0,-8,-18,25,13,15,S,4.8,b=.18),*bl(0,4.4,-16.4,15,5.4,12,S,5,b=.2),Q(-7.6,-1.4,-27,15.2,7,4,S,5.6),Q(-5.9,-.4,-27.8,4.3,4,1.4,'pit',0),Q(1.6,-.4,-27.8,4.3,4,1.4,'pit',0),Q(-10.6,-9.6,-24.4,21.2,3,13,'n_maw',3),*[Q(-7.6+i*3.1,-10.8,-25.2,2.5,3,2,B,5.6) for i in range(5)]])]
    for s,q in LR:
        P+=[('ey'+q,'head',(6.8*s,7.2,-15.6),(0,-8*s,-12*s),[Q(-4.8,-3.4,-1,9.6,6.6,2.4,'pit',0),Qg(-2.3,-1.5,-1.7,4.6,3,1.4,I,5)]),('bwx'+q,'head',(7.4*s,12.8,-18),(0,-9*s,-11*s),[blk(-8.4,0,-1.6,16.8,4.6,8,S,5.4)]),('er'+q,'head',(17*s,5,1),(0,-24*s,0),[*bl(0,-5,0,4,11,9,S,4.8),Q(-1.4*1,-3,-5,2.8,6.4,1.4,S,2.4)]),
            ('uf'+q,'head',(8.6*s,-7.6,-23.6),(4,0,3*s),[Q(-2.5,-8,-2.3,5,9,4.6,B,5.4),Q(-1.7,-13,-1.6,3.4,5.4,3.2,B,6),Q(-.8,-17,-.8,1.6,4.4,1.6,B,7)]),('ckf'+q,'head',(15.6*s,8,-3),(0,-50*s,0),[]),('ckg'+q,'ckf'+q,(0,0,0),(-10,0,0),tf(17,30)),('ckh'+q,'head',(17*s,1,6),(0,-80*s,0),[]),('cki'+q,'ckh'+q,(0,4,0),(-14,0,0),tf(19,30)),
            (f'scar{q}','head',(4.4*s,14,-17.9),(0,0,24*s),[Q(-.6,-3,-.3,1.2,6,1,'n_maw',5)])]
    P+=[('jaw','head',(0,-8,-6),(37,0,0),[blk(-11,-7,-19,22,7.4,23,S,4.4),Q(-9,-.4,-17.4,18,1,17,'n_maw',3.6),Q(-4,0,-15,8,2.4,13,'n_maw',5.4),*[Q(-6.4+i*2.8,-.4,-18.4,2.2,3.4,2,B,5.6) for i in range(5)],*two_(lambda s:Q(s*8.4-2,-.6,-18.4,4,7,4,B,5.4)),*two_(lambda s:Q(s*8.4-1,6,-17.6,2,4.4,2,B,7)),*[Q(s*9.4-1,-.4,-12+j*4,2,2.8,2.8,B,5) for s in(-1,1) for j in range(3)]])]+[(f'bd{i}','jaw',(-8+i*4,-6,-15),(-16,0,(i-2)*4),[Q(-1.9,-(9,15,19,14,8)[i],-1.6,3.8,(9,15,19,14,8)[i]+1,3.2,I,5),Q(-.9,-(9,15,19,14,8)[i]-5,-.8,1.8,6,1.6,I,6.6)]) for i in range(5)]
    for i in range(5):P+=spk(f'kr{i}','head',((i-2)*6.6,18-abs(i-2)*1.4,-6),(-20,0,(i-2)*18),(12,17,24,17,12)[i],5.6,I,(6,3.6))
    for s,q in LR:
        r0,r1=((-58,0,-26),(-2,0,20)) if s>0 else ((-34,0,24),(-30,0,-14));P+=[('sh'+q,'body',(38*s,27,-2),(0,0,0),rnd(1*s,-17,0,36,32,38,F,4.3,5)),('arm'+q,'body',(42*s,22,-4),r0,[*rnd(0,-36,0,27,42,28,F,3.9,5),*bl(0,-27,-8,20,19,15,S,4.4,b=.2)]),('fore'+q,'arm'+q,(0,-34,0),r1,[*rnd(0,-33,0,31,38,32,F,4.1,5),*bl(0,-32,-5,21,26,24,S,4,b=.18)]),('hand'+q,'fore'+q,(0,-31,0),((24,0,0) if s>0 else (8,0,0)),[*bl(0,-14,0,32,16,30,S,4,b=.14)])]
        for par,y,R_,ang,l in(('sh',12,16,(20,70,120,170),34),('fore',0,14,(40,90,140,190),34)):
            for i,a in enumerate(ang):b=np.radians(a)*s;P+=[(f'af{par}{i}{q}',par+q,(R_*sin(b),y,-R_*cos(b)),(0,float(-np.degrees(b)),0),[]),(f'ag{par}{i}{q}',f'af{par}{i}{q}',(0,0,0),(-15-i%2*6,0,0),tf(21,l+i%3*5))]
        P+=[(f'fi{i}{q}','hand'+q,(-11.6+i*7.7,-3,-14),(0,0,0),[*bl(0,-10,0,7.2,11,10,S,5,b=.14),blk(-3.2,-14.4,1,6.4,6.4,10,S,4)]) for i in range(4)]+[('th'+q,'hand'+q,(-16*s,-3,-5),(-14,0,-10*s),[blk(-3.6,-11,-4,7.2,13,8,S,4.6)])]
        n=int(s<0);P+=[(f'leg{n}',None,(20*s,42,22),((-34 if s>0 else -14),0,-16*s),rnd(0,-22,0,30,30,32,F,3.7,5)),(f'shin{n}',f'leg{n}',(0,-20,0),((48 if s>0 else 30),0,10*s),[*bl(0,-19,0,20,23,21,F,3.9,b=.18)]),(f'paw{n}',f'shin{n}',(0,-17,0),((-14 if s>0 else -16),-16*s,6*s),[*bl(0,-7,-4,21,9,29,S,4),*[blk(-10+j*5,-7,-22,4.4,5.8,7,S,5) for j in range(4)],blk(-14 if s>0 else 9,-7,-9,5,5.4,12,S,5)])]
    done('snowape27',P,2048)
def hoard(): # he does not grow gold, he carries it: a strong-room on his back, a collar of blades, a crown he is too big for
    K,Y,G_='p_rck','m_gld','p_sun';lords27h.simple('rubyrose',K,Y,G_,lords27h.lords27g.ruby,());P=[p for p in MOB.pop('rubyrose')['parts'] if p[0][:2] not in('cy','cz','lc','cs') and not p[0].startswith(('pc0Lx','pc0Rx','pc1Lx','pc1Rx'))];rs=np.random.default_rng(5)
    P+=skirt('co','body',(0,6,3),14,36,27,lambda i:112+(i%2)*14,lambda i:point(18,(26,36)[i%2]+(i*5%3)*3,4.4,K if i%2 else Y,Y if i%2 else 'p_pyr',1.5,True),.5)
    P+=[('pile','body',(0,12,3),(0,0,0),[*rnd(0,-4,0,66,16,50,Y,3.1,4),*rnd(-3,11,2,48,13,38,Y,3.5,4),*rnd(4,23,4,28,9,24,Y,3.9,3)])]
    for i in range(46): # coins
        a=rs.uniform(0,6.283);u=rs.uniform(.15,1.)**.6;y=36*(1-u**1.7)+1;c='p_pyr' if i%3 else Y;P+=[(f'cn{i}','pile',(33*u*sin(a),y,25*u*cos(a)),tuple(rs.uniform(-50,50,3)),[Q(-2.8,-.6,-1.8,5.6,1.2,3.6,c,5.6),Q(-1.8,-.58,-2.8,3.6,1.16,5.6,c,5)])]
    def chest(n,at,rt,k):return[(n,'pile',at,rt,[*bl(0,0,0,26*k,12*k,18*k,'z_wood',4,b=.02),*[Q(x*k-1.4*k,-.5,-9.6*k,2.8*k,13*k,19.2*k,Y,4.6) for x in(-11,11)],Q(-13.6*k,10*k,-9.6*k,27.2*k,2.4*k,19.2*k,Y,5),Qg(-11*k,11.6*k,-7.4*k,22*k,1.6*k,14.8*k,G_,2),*[Q((-9+j*4.6)*k,12*k,(-4+(j*3)%7)*k,4*k,2.6*k,4*k,'p_pyr',5.6) for j in range(5)]]),(n+'l',n,(0,12*k,9*k),(-62,0,0),[*bl(0,0,-9*k,26*k,6*k,18*k,'z_wood',4.4,b=.02),*[Q(x*k-1.4*k,-.4,-18.6*k,2.8*k,7*k,19.2*k,Y,5) for x in(-11,11)],Q(-2.4*k,-2*k,-19.4*k,4.8*k,6*k,2*k,Y,5.6)])]
    P+=chest('ca',(-7,27,-4),(14,16,8),1.25)+chest('cb',(25,8,-14),(20,-32,-18),.72)
    for i,(at,rt,l,R_) in enumerate((((12,18,16),(-30,0,16),62,12),((-12,14,18),(-42,0,-20),50,10.4),((27,8,14),(-34,0,44),40,8.6),((-29,8,10),(-26,0,-50),34,7.8),((0,10,24),(-70,0,-4),44,9))):P+=crystal(f'gc{i}','pile',at,rt,l,R_,Y,G_ if i==0 else None,twist=i*19)
    P+=ring('cw','pile',(-24,16,-18),(64,0,14),8,10,6,2.4,'p_pyr')+[(f'cwp{i}','cw',(0,0,0),(0,0,i*72),[Q(-1.6,7,-7,3.2,3.2,7,'p_pyr',6),Qg(-1.2,10.2,-2,2.4,1.4,2.4,('q_cor','n_ice','o_mgl','m_vio','q_cor')[i],4)]) for i in range(5)]
    def blade_(n,at,rt):return[(n,'pile',at,rt,[Q(-2,0,-1,4,26,2,'p_ste',5),Q(-7,26,-1.8,14,3,3.6,Y,5),Q(-1.3,29,-1.3,2.6,9,2.6,'p_lea',4),*bl(0,38,0,4.6,4,4.6,Y,5)])]
    P+=blade_('b0',(15,14,-16),(22,10,-26))+blade_('b1',(-33,4,4),(-12,20,38))
    P+=[('gob','pile',(9,31,-12),(18,0,-26),[*bl(0,0,0,8,2,8,'p_pyr',5),Q(-1.2,2,-1.2,2.4,5,2.4,'p_pyr',4.6),*bl(0,7,0,9,8,9,'p_pyr',5.4),*bl(0,14.6,0,7,1,7,'q_red',3)]),('rb_','pile',(-16,24,-17),(20,45,30),[Qg(-3,-3,-3,6,6,6,'q_cor',2)]),('em_','pile',(4,15,-24),(20,30,40),[Qg(-2.8,-2.8,-2.8,5.6,5.6,5.6,'o_mgl',3)])]
    for s,q in LR: # gold on the claws: hammered plates and a row of spikes, one claw half again as heavy
        k=1.3 if s<0 else .9;P+=[(f'cp{j}{q}','cl1'+q,((-10-j*1.2)*s*k,-3+j*9,0),(0,90*-s*-1,0),point((34,28,22)[j]*k,(17,16,14)[j]*k,4,Y,'p_pyr',1.3)) for j in range(3)]
        for j in range(4):P+=spk(f'cs{j}{q}','cl1'+q,(-11*s*k,-2+j*8,(-6,6)[j%2]*k),(0,0,-78*s*-1),(15,19,17,12)[j]*k,6*k,Y,(6.4,2.6))
        for j in(0,1):
            nm=f'pc{j}{q}1' if any(p[0]==f'pc{j}{q}1' for p in P) else f'pc{j}{q}';P+=spk(f'ct{j}{q}',nm,(0,9*k,0),(0,0,0),20*k,11*k,Y,(6.2,3))
    for k in range(8):s=1-2*(k%2);P+=[(f'lg{k}',f'leg{k}t',(-7.6*s,30,0),(0,90*s,0),point(15,25,3,Y,'p_pyr',1.1))]
    done('pyritecrab27',P,2048)
ALL.clear();ALL.update(snowape27=('Король снежных обезьян',ape3,-30),greatslime27=('Великий слизень',slime3,-26),scarablord27=('Повелитель скарабеев',scarab3,-24),pyritecrab27=('Золотой краб',hoard,-32),sunknight27=('Великий рыцарь',knight4,-24))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=min(3,len(L)),Z=1050)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
