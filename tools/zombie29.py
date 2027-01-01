"""2.5: four more zombies in the two manners that were chosen, the Colossus and the Butcher."""
from zombie28 import *
from zombie28 import ALL
import zombie28,lords27s
from lords27q import fk,setrot,reach,turn,dn
Y,W,R='m_gld','z_wood','y_red'
def base(fn,*drop):return cut(take(zombie28,fn),'head',*drop)
def pose(P,**k):
    for n,r in k.items():setrot(P,n,r)
def skull_(w_,h,d,t=4.4):return[*bl(0,-3,1,w_,h,d,G,t,b=.12),*bl(0,h-3.4,2,w_*.72,4,d*.72,G,t+.8,b=.2)]
def chain_(n,par,at,rot,k,sz):return[(f'{n}{i}',par if i==0 else f'{n}{i-1}',at if i==0 else (0,-sz*1.66,0),rot if i==0 else (0,90,0),[Q(-sz*.6,-sz*2.1,-sz*.24,sz*1.2,sz*.46,sz*.48,T,5),Q(-sz*.6,0,-sz*.24,sz*1.2,sz*.46,sz*.48,T,5.4),Q(-sz*.6,-sz*2,-sz*.24,sz*.46,sz*2.2,sz*.48,T,4.4),Q(sz*.14,-sz*2,-sz*.24,sz*.46,sz*2.2,sz*.48,T,4.2)]) for i in range(k)]
def q1(): # THE KING: the bell he tolls with, a crown that has grown in, somebody's curtain for a mantle
    P=base(y2,'bs*');pose(P,body=(7,0,-3),armR=(-34,0,26),foreR=(-58,0,-12),handR=(0,0,0),armL=(-22,0,-30),foreL=(-44,0,16),handL=(0,0,0),neck=(4,0,3))
    bell=next(p for p in take(lords27s,lords27s.zking) if p[0]=='blade');M,t=fk(P,'handR');P+=[('blade','handR',(0,-9,-5),turn(M.T@np.array([[1,0,0],[0,1,0],[0,0,1.]])@beasts.rz(np.radians(-9))),[b for b in bell[4] if b['b'][1]>-43] and [{**b,'b':(b['b'][0],max(b['b'][1],-34),b['b'][2],b['b'][3],b['b'][4]-max(0,-34-b['b'][1]),b['b'][5])} for b in bell[4] if b['b'][1]+b['b'][4]>-33])]
    P+=[('head','neck',(0,6,-11),(-12,0,4),[*skull_(36,24,30,4.3),blk(-18,9,-16,36,5.4,9,G,5.6),blk(-3.4,0,-17.4,6.8,8,6,G,5),Q(-2.6,-.4,-18,2,3.4,1.6,'pit',0),Q(.6,-.4,-18,2,3.4,1.6,'pit',0),blk(-15,-6.4,-16.4,30,6.4,12,G,4.8),*row(-13.4,13.4,-5.8,-16.8,7,9,True,.72),
        *bl(0,15,1,39,9,34,Y,4.2,b=.12),*bl(0,13.6,1,41,2.8,36,Y,5.6,b=.12),*bl(0,23,1,40,2.4,35,Y,5.4,b=.12),*[Q(x-2.4,16.6,-17.4,4.8,4.8,1.6,'s_chg',4) for x in(-12,0,12)],Q(-18,-2,-16.8,10,16,5,Y,4.4),Q(-15.4,4,-17.4,5.4,3.4,1.6,'pit',0),Qg(-14.4,4.9,-18,3.4,1.6,1.2,E_r,5),*[Q(-16,-.6+i*-0-0,-17.4,1.4,3.4,1.4,Y,6) for i in range(1)]]),
       ('jaw','head',(0,-6,0),(30,0,-4),[*bl(0,-9,-6,35,9,29,G,4,b=.12),Q(-13,-.2,-18,26,1.2,22,F,2.6),*row(-15,15,-.4,-20,6,13,False,.7),Q(-18.4,-6,-18,36.8,4,26,T,4.4),*[Q(x-1.6,-5.8,-19,3.2,3.6,2,T,6.2) for x in(-12,0,12)]])]
    P+=sock(1,8.4,5,-14.4,10.6,6,-15)
    for i in range(9):a=i*.698;l=(30,13,21,11,18,18,11,21,13)[i];P+=[(f'cr{i}','head',(18*sin(a),24,1-16*cos(a)),(9*cos(a),float(np.degrees(-a)),-9*sin(a)),[Q(-3.6,0,-1.8,7.2,l*.55,3.6,Y,4.6),Q(-2.2,l*.5,-1.4,4.4,l*.32,2.8,Y,5.4),Q(-1,l*.78,-.9,2,l*.3,1.8,Y,6.6)])]
    P+=lords27s.torn('mn','body',50,46,27,11,84,R,12,(100,260),3.8,4,(1,.84,1.1,.92))+lords27s.torn('mf','body',54,45,28,13,15,B,26,(40,320),5.2,4)
    for s,q in LR:P+=[(f'cl{q}','body',(27*s,46,-27),(0,0,45),[Q(-5,-5,-1,10,10,3.4,Y,5.2),Qg(-3,-3,-1.8,6,6,1.4,'s_chg',3)]),(f'bc{q}','fore'+q,(0,-30,0),(0,0,0),[*bl(0,-7,0,36,13,37,Y,4.2,b=.16),*[z for y in(-8,5) for z in bl(0,y,0,38,3,39,Y,5.6,b=.16)]])]
    done('zq1',P,2048)
def q2(): # THE CONVICT: forty years in irons, and he kept the ball
    P=base(y2,'bs*','ffR*','fm*');pose(P,body=(26,0,-7),armR=(-84,0,34),foreR=(-16,0,-16),handR=(0,0,0))
    for p in P:
        if p[0]=='body' or p[0].startswith('sh'):
            for b in p[4]:b['r']=G if b['r']==C else b['r']
        if p[0].startswith('fw'):
            for b in p[4]:b['r']=C
    P+=[('head','neck',(0,5,-11),(-34,0,-10),[*skull_(29,20,28),blk(-15.4,7.4,-15,30.8,5,9,G,5.6),blk(-3,-.4,-15.6,6,6.6,5,G,5),*[blk(x,16,z,5,3,7,GD,4) for x,z in((-11,-9),(4,-4),(-4,4))],Q(3,8.6,-15.4,2,9,12,F,4),*[Q(.8,10+i*2.7,-15.8,6.4,1,1.4,'n_blk',4) for i in range(3)],*bl(0,-9,-3,32,10,30,T,4,b=.12),*bl(0,0,-3,33.6,2.6,31.6,T,5.4,b=.12),*[Q(-12.6+i*4.4,-8.4,-19.6,2.2,8.6,2.4,T,5.2) for i in range(6)],Q(-11,-7.4,-18.6,22,6.4,2,'pit',0),*row(-10.4,10.4,-1.4,-19,5,5,True),*[Q(s*15.4-1.6,-4,-6,3.2,3.2,5,T,6.4) for s in(-1,1)],Q(-2.4,2,-16.4,4.8,18,2.4,T,4.6)])]
    for s,q in LR:P+=sock(s,7.2,4,-13.4,8.6,5.4,-16)
    P+=[('col','neck',(0,-2,-3),(0,0,0),[*bl(0,-5,0,49,8,41,T,4.2,b=.18),*bl(0,-6,0,51,2.4,43,T,5.4,b=.18),*[Q(21*sin(j*.785)-1.8,-4,-3-19*cos(j*.785)+1,3.6,4.6,3.6,T,6.2) for j in range(8)]])]
    for s,q in LR:P+=[('ck'+q,'fore'+q,(0,-36,0),(0,0,0),[*bl(0,-6,0,34,12,35,T,4,b=.16),*[z for y in(-7,4.6) for z in bl(0,y,0,36,2.6,37,T,5.4,b=.16)]]),('ak'+q,f'shin{int(s<0)}',(0,-14,0),(0,0,0),[*bl(0,-4,0,28,8,29,T,4.2,b=.18)])]+chain_('sc'+q,'ck'+q,(15*s,-6,4),(0,0,10*s),(3,4)[s>0],5)
    for i in range(5):P+=[(f'sr{i}','body',((-18,12,-6,20,-22)[i],(38,44,26,24,20)[i],-24.5+(i>2)*2),(0,0,(28,-34,16,40,-20)[i]),[Q(-7,-1,-.8,14,2,1.8,F,4.6),*[Q(-5.6+j*3.6,-2.6,-1,1,5.2,1.6,'n_blk',4) for j in range(4)]])]
    M,t=fk(P,'handR');h=24-(t+M@np.array([0,12.,0]))[1];Rb=17;k=max(1,int((h-2*Rb)/(7*1.66)));P+=chain_('hc','handR',(0,-12,-4),turn(M.T),k,7)
    P+=[('ball',f'hc{k-1}',(0,-13,0),(0,0,0),[*rnd(0,-2*Rb,0,2*Rb,2*Rb,2*Rb,T,3.6,6),*[Q(-2.6+a*Rb*.94,-Rb-2.6+b_*Rb*.94,-2.6+c*Rb*.94,5.2,5.2,5.2,T,6) for a,b_,c in((1,0,0),(-1,0,0),(0,0,-1),(0,0,1))]])]+[z for i,(x,y,rt) in enumerate(((0,-Rb,(-90,0,0)),(1,-Rb,(0,0,-90)),(-1,-Rb,(0,0,90)))) for z in spk(f'bq{i}','ball',(x*Rb*.9,y,-Rb*.9 if i==0 else 0),rt,13,7,T,(6.4,4))]
    done('zq2',P,2048)
def sharp(*drop):return base(y1,'blade','blad0',*drop)
def q3(): # THE REAPER of his own field: a straw hat, and both hands on the scythe
    P=sharp('spL','spR','tb*');pose(P,body=(17,6,0),neck=(0,0,0))
    for p in P:
        if p[0].startswith('sp') and p[0][2].isdigit():
            for b in p[4]:b['r']={G:'p_fe1' if 0 else 'r_gd1',B:'w_rst',C:'w_rst'}.get(b['r'],b['r'])
    for i in range(4):setrot(P,f'fi{i}L',(-76,0,0));setrot(P,f'fk{i}L',(-86,0,0))
    setrot(P,'handL',(0,0,0));H1,H2=dn(-24,88,-31),dn(6,66,-36);ax=(H1-H2)/np.linalg.norm(H1-H2);reach(P,'R',H1,np.array([-50,0,20,-50,0.]));reach(P,'L',H2,np.array([-50,0,-20,-60,0.]))
    Yv=-ax;Z_=np.array([.5,-.1,1.]);Z_-=Yv*(Z_@Yv);Z_/=np.linalg.norm(Z_);M=np.column_stack([np.cross(Yv,Z_),Yv,Z_]);Mh,th=fk(P,'handR');at=Mh.T@(H1-th)
    P+=[('blade','handR',(at[0],-at[1],at[2]),turn(Mh.T@M),[*bl(0,-62,0,5,132,5,W,4,b=.14),*[z for y in(-58,-28,6,40) for z in bl(0,y,0,7,4,7,'w_rst',4.4,b=.14)],*bl(0,66,0,12,11,10,B,4.8,b=.14),Q(-3,70,-5.6,2,2.4,1.4,'pit',0),Q(1,70,-5.6,2,2.4,1.4,'pit',0)])]
    par='blade';pv=(2,71,0);rz0=66
    for i,(l,w_) in enumerate(((17,15),(18,15),(18,13.4),(17,11),(15,8),(12,4.6))):n=f'sy{i}';P+=[(n,par,pv,(0,0,(rz0,15,17,18,18,16)[i]),[blk(-w_*.5,-1.6,-1.8,w_,l+1.8,3.6,T,4.6),Q(w_*.5-1,-1.6,-.9,3,l+1.8,1.8,T,6.8),Q(-w_*.5-1.4,-1.6,-2.5,3,l+1.8,5,'w_rst',3.6),*([Q(w_*.5-5,l*.2,-2.3,6,l*.5,4.6,F,3)] if i in(1,3,4) else [])])];par=n;pv=(0,l-.6,0)
    P+=[('head','neck',(0,7,-4),(-14,0,-6),[*skull_(19,15,20),blk(-10.4,7,-11,20.8,3.6,7,G,5.5),blk(-2,-1,-12.4,4,7,5,G,5.2),blk(-1.6,-3.4,-13.4,3.2,4,4,G,5.4),blk(-8,-5,-11,16,4,10,G,4.8),*row(-7,7,-4.6,-11.4,6,5,True)]),('jaw','head',(0,-4,-1),(26,0,8),[*bl(0,-6,-3,18,6,18,G,4,b=.14),*row(-7.4,7.4,-.4,-11.6,6,6,False),*[Q(-7+i*2.8,-(11,16,13,18,12,9)[i]-4,-10.4+i%2,1.6,(11,16,13,18,12,9)[i],1.6,'n_bas',5) for i in range(6)]])]
    for s,q in LR:P+=sock(s,5,4.4,-10,7.4,4.8,-17)
    SW='r_gd1';P+=[('hat','head',(0,13,1),(-7,0,9),[*bl(0,0,0,26,7,26,SW,4.4,b=.18),*bl(0,6.6,1,20,6,20,SW,4.8,b=.2),*bl(0,12.2,2,12,4,12,SW,5.4,b=.22),*bl(0,1,0,27.4,3.4,27.4,R,4,b=.18)])]
    for i in range(16):a=i*.3927;l=(27,24,29,25)[i%4];P+=[(f'br{i}','hat',(8*sin(a),1.4,-8*cos(a)),(0,float(np.degrees(-a)),0),[]),(f'bs{i}',f'br{i}',(0,0,0),(-(82+i%3*5),0,0),[Q(-5,-l*.62,-.8,10,l*.62,1.6,SW,4.6-i%2*.6),Q(-3.6,-l*.86,-.7,7.2,l*.26,1.4,SW,4.2),Q(-1.6,-l,-.5,2.4,l*.16,1,SW,5.4)])]
    done('zq3',P,2048)
def q4(): # THE DOORMAN: every door he ever broke, he carries the best of them in front of him
    P=sharp('spL','spR');pose(P,body=(14,-10,0),armL=(-40,0,-26),foreL=(-66,0,20),armR=(-16,0,30),foreR=(-52,0,-12),handL=(0,0,0))
    for p in P:
        if p[0].startswith('sp') and p[0][2].isdigit():
            for b in p[4]:b['r']={G:'w_rst',B:T,C:T}.get(b['r'],b['r'])
    P=cut(P,'fi0L','fi1L','fi2L','fi3L');M,t=fk(P,'foreL');DW='p_lea';door=[Q(-22,-42,-3,44,86,6,DW,4.2,gy=(.8,-.9)),*[Q(x,y,-4.2,15,h,8.4,DW,2.8) for x in(-18,3) for y,h in((-36,25),(-6,16))],*[Q(x,16,-3.6,15,22,7.2,'pit',0) for x in(-18,3)],*[Q(x+6.4,16,-4.4,2,22,8.8,T,5) for x in(-18,3)],*[Q(x,26,-4.3,15,2,8.6,T,5) for x in(-18,3)],*[Q(-23.4,y,-4.6,46.8,5,9.2,T,4.2) for y in(-41,-9,39)],*[Q(x-1.4,y+1,-5.6,2.8,2.8,1.6,T,6.4) for x in(-18,-6,6,18) for y in(-41,-9,39)],Q(15,4,-6,5,6,3,Y,5),blk(-22,40,-2.6,14,8,5,DW,5),blk(4,43,-2.6,12,5,5,DW,4.6)]
    off=M.T@np.array([3,0,-11.]);P+=[('door','foreL',(off[0],-20-off[1],-3+off[2]),turn(M.T@beasts.ry(np.radians(4))@beasts.rz(np.radians(-5))@beasts.rx(np.radians(-4))),door)]+[(f'ar{i}','door',(x,y,-3),(-96,0,rz_),[Q(-.9,0,-.9,1.8,24,1.8,W,5),Q(-3,18,-.5,6,7,1,R,5),Q(-.5,18,-3,1,7,6,R,4.4)]) for i,(x,y,rz_) in enumerate(((-9,10,14),(11,-16,-10),(-2,32,6)))]
    M,t=fk(P,'handR');P+=[('blade','handR',(0,-6,-3),turn(M.T@beasts.rz(np.radians(-11))@beasts.rx(np.radians(-6))),[*bl(0,-44,0,5,106,5,W,4.2,b=.14),*[z for y in(-40,-16,18,50) for z in bl(0,y,0,7,4,7,T,4.6,b=.14)],*bl(0,60,0,11,7,8,T,4.8),Q(-17,66,-2.4,34,5.4,4.8,T,4.6),*[z for x,l in((-15,30),(0,38),(15,30)) for z in(Q(x-2.4,70,-2,4.8,l*.6,4,T,5),Q(x-1.6,70+l*.58,-1.5,3.2,l*.26,3,T,5.8),Q(x-.8,70+l*.82,-.9,1.6,l*.2,1.8,T,7))],Q(-2.8,84,-2.6,5.6,14,5.2,F,3)])]
    P+=[('head','neck',(0,7,-4),(-16,0,5),[*skull_(20,16,21),blk(-9,-5,-12,18,5,10,G,4.9),blk(-2.2,-1,-13,4.4,6,4,G,5.2),*row(-8,8,-4.6,-12.4,6,6,True),*bl(0,7.6,1,24,9,25,T,4.2,b=.16),*bl(0,16,1,20,5,21,T,4.8,b=.2),*bl(0,20.6,1,12,3,14,T,5.4,b=.22),*bl(0,6.4,1,25.6,2.6,26.6,T,5.6,b=.16),Q(-1.8,-1,-14,3.6,20,3,T,5.6),*[Q(s*10.6-1.8,-7,-10,3.6,14,17,T,4.4) for s in(-1,1)]]),('jaw','head',(0,-4,-1),(30,0,-6),[*bl(0,-6,-3,19,6,19,G,4,b=.14),*row(-8,8,-.4,-12,6,8,False)])]
    for s,q in LR:P+=sock(s,5.2,3.2,-10.6,7.4,4.8,-15)+hook('hh'+q,'head',(11*s,13,1),(0,0,82*s),[(11,0,0),(11,0,-34*s),(9,0,-30*s)],6,1,B,(4.6,3))
    done('zq4',P,2048)
ALL.clear();ALL.update(zq1=('Король (манера Колосса)',q1,-28),zq2=('Каторжник (манера Колосса)',q2,-28),zq3=('Косарь (манера Мясника)',q3,-24),zq4=('Дверник (манера Мясника)',q4,-24))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=min(2,len(L)),Z=1200)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
