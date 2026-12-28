"""1.18: three who were not there before: the Keeper of the lighthouse, the Wreckback of the pirate bay, the Weaver. a, b, c are thoughts; PICK is the choice."""
from arach23 import *
VAR3={};PICK=dict(keeper='c',wreckback='a',fateweaver='a')
def mk(n,v,wh,ru,en,parts,idle=(),walk=(),clips=None,tw=256):
    P=[]
    for p in parts:P+=p if isinstance(p,list) else [p]
    have={p[0] for p in P};assert all(p[1] is None or p[1] in have for p in P),[p[:2] for p in P if p[1] and p[1] not in have]
    mob(n,wh,ru,en,P,idle=[i for i in idle if i[0] in have],walk=[i for i in walk if i[0] in have],clips={c:{k:f for k,f in q.items() if k in have} for c,q in (clips or {}).items()},tw=tw);VAR3[n,v]=MOB[n]
sides=lambda f:[q for s in(1,-1) for q in f(s)]
R2=lambda *f:K(*[list(x) for x in f])
# ================================================================ the Keeper: he floats, a hem of rags instead of legs; his right hand holds the pole
def hem(n,par,r,y,l,rr,t,pat='cloth',k=10,flare=16):
    o=[]
    for i in range(k):
        a=i*2*np.pi/k;h=l*(.72+.28*((i*7)%5)/4);o+=[(f'{n}{i}',par,(np.sin(a)*r,y,-np.cos(a)*r*.8),(-flare,-np.degrees(a),0),[N(-3.2,-h*.62,-.6,6.4,h*.64,1.2,rr,t+(i%2),pat),N(-2.4,-h,-.4,4.4,h*.42,.9,rr,max(1,t-1+(i%2)),pat,holes=.25)])]
    return o
def karms(up,low,hand,lu=17,ll=17,x=9,y=19,rest=((-24,0,10),(-46,0,0))):
    return sides(lambda s:[('arm'+'LR'[s<0],'body',(x*s,y,0),(rest[0][0],0,rest[0][2]*s),up(s,lu)),('fore'+'LR'[s<0],'arm'+'LR'[s<0],(0,-lu+1,0),(rest[1][0],0,0),low(s,ll)),('hand'+'LR'[s<0],'fore'+'LR'[s<0],(0,-ll+.6,0),(14,0,0),hand(s))])
def claw(r,t,l=7):return lambda s:[B_(-2.2,-2.6,-1.4,4.4,3,2.8,r,t),*[B_(-2+i*1.5,-2.4-l*(.8+.2*(i%2)),-1.2,1,l*(.8+.2*(i%2)),1.2,r,t+1) for i in range(3)],B_(-2.8 if s<0 else 1.8,-5,-1,1,3.6,1,r,t+1)]
def pole(top):return[('pole','handR',(0,-2,0),(52,0,0),[Wd(-1.1,-17,-1.1,2.2,41,2.2,'oak_',3),Ir(-1.6,-19,-1.6,3.2,4,3.2,'irn_',3),*top])]
KI=[w('body',0,2,.05),w('head',1,5,.035),w('head',0,3,.05,1),w('armL',0,4,.05,.6),w('armR',0,3,.05,1.4),w('foreL',0,5,.05,1.2),w('lampx',0,7,.07),*[w(f'h{i}',0,7,.09,i*1.3) for i in range(10)],*[w(f'g{i}',0,6,.08,i*1.1) for i in range(10)],*[w(f'net{i}',0,5,.07,i) for i in range(6)]]
KW=[w('body',0,3,.3),*[w(f'h{i}',0,12,.4,i*1.3) for i in range(10)]]
KC=dict(arc=dict(armR=R2([0,0,0,0],[13,-70,0,-60],[17,-30,0,60],[28,0,0,0]),foreR=R2([0,0,0,0],[13,-20,0,0],[17,30,0,0],[28,0,0,0]),body=R2([0,0,0,0],[13,0,46,0],[17,0,-50,0],[28,0,0,0])),
 slam=dict(armR=R2([0,0,0,0],[17,-140,0,0],[21,20,0,0],[26,16,0,0],[38,0,0,0]),armL=R2([0,0,0,0],[17,-140,0,0],[21,20,0,0],[38,0,0,0]),body=R2([0,0,0,0],[17,-18,0,0],[21,34,0,0],[26,30,0,0],[38,0,0,0])),
 spit=dict(head=R2([0,0,0,0],[12,-34,0,0],[18,12,0,0],[44,8,0,0],[52,0,0,0]),armL=R2([0,0,0,0],[14,-90,0,30],[44,-84,0,30],[52,0,0,0]),body=R2([0,0,0,0],[14,-10,0,0],[44,6,0,0],[52,0,0,0])),
 call=dict(armR=R2([0,0,0,0],[12,-130,0,-20],[30,-130,0,-10],[44,0,0,0]),armL=R2([0,0,0,0],[12,-130,0,20],[30,-130,0,10],[44,0,0,0]),head=R2([0,0,0,0],[12,-30,0,0],[30,-34,0,0],[44,0,0,0])),
 charge=dict(body=R2([0,0,0,0],[14,-16,0,0],[18,42,0,0],[34,38,0,0],[46,0,0,0]),armR=R2([0,0,0,0],[14,40,0,0],[18,-80,0,0],[34,-70,0,0],[46,0,0,0]),head=R2([0,0,0,0],[18,-36,0,0],[34,-30,0,0],[46,0,0,0])))
KC=dict(arc=KC['arc'],slam=KC['slam'],beam=KC['spit'],call=KC['call'],charge=KC['charge'],dark=KC['call'])
def keeper(v,parts):mk('keeper',v,(1.7,4.4),'Смотритель','The Keeper',parts,KI,KW,KC)
# A: the lamp room itself sits on his shoulders; an oilskin, a cape, a boat hook
coat=lambda r,t:[N(-8,0,-5,16,14,10,r,t,'cloth'),N(-9.4,13,-6,18.8,8,12,r,t+1,'cloth'),N(-7,20,-5,14,2.4,10,r,t,'cloth'),*[G_(-.8,2+i*5,-5.6,1.6,1.6,1,'brs_',5) for i in range(4)],N(-.5,0,-5.3,1,19,.6,r,t-1,'cloth')]
keeper('a',[('body',None,(0,31,0),(8,0,0),coat('nav_',3)),*hem('h','body',7.4,1,27,'nav_',3),*hem('g','body',5,1,30,'oil_',2,k=6,flare=6),
 ('cape','body',(0,20,0),(4,0,0),[N(-11.4,-9,-7,22.8,10,14,'oil_',3,'cloth'),N(-12.4,-12,-7.8,24.8,3.6,15.6,'oil_',4,'cloth',holes=.2)]),
 ('head','body',(0,23,-1),(6,0,0),[Ir(-6,-1,-6,12,2.2,12,'irn_',4),Ir(-7.2,-.2,-7.2,14.4,1,14.4,'irn_',5),GL(-3.6,1.4,-3.6,7.2,8.6,7.2,'fire',5),*[N(x,1.2,z,.9,10,.9,'irn_',3,'metal') for x in(-5.4,-.45,4.5) for z in(-5.4,4.5)],*[N(x,1.2,-.45,.9,10,.9,'irn_',3,'metal') for x in(-5.4,4.5)],Ir(-5.6,5.4,-5.6,11.2,.8,11.2,'irn_',4),N(-7,11,-7,14,1.8,14,'teal',3,'metal'),N(-5.4,12.6,-5.4,10.8,2.4,10.8,'teal',4,'metal'),N(-3.4,14.8,-3.4,6.8,2.2,6.8,'teal',3,'metal'),Ir(-1,16.8,-1,2,5.4,2,'irn_',4),Ir(-2.6,20,-.4,5.2,.8,.8,'irn_',5)]),
 *karms(lambda s,l:[N(-2.6,-l,-2.6,5.2,l+2,5.2,'nav_',3,'cloth'),N(-3,-l-.6,-3,6,3,6,'nav_',4,'cloth')],lambda s,l:[N(-2.2,-l*.6,-2.2,4.4,l*.7,4.4,'nav_',3,'cloth'),N(-1.4,-l,-1.4,2.8,l*.5,2.8,'mol_',3,'skin')],claw('mol_',4)),
 *pole([Ir(-1,23,-1,2,6,2,'irn_',4),Ir(-1,28,-6,2,2,7,'irn_',4),Ir(-.9,22.4,-7,1.8,7,1.8,'irn_',5),Ir(-.7,20.4,-6,1.4,2.4,1.4,'irn_',6)]),
 ('lampx','handL',(0,-7,-1),(56,0,0),[Ir(-.4,-4,-.4,.8,4.4,.8,'irn_',4),Ir(-2.6,-5,-2.6,5.2,1.4,5.2,'irn_',4),GL(-1.6,-9.4,-1.6,3.2,4.4,3.2,'fire',5),*[Ir(x-.3,-10,z-.3,.6,5.4,.6,'irn_',4) for x in(-2,2) for z in(-2,2)],Ir(-2.6,-11,-2.6,5.2,1.2,5.2,'irn_',4)])])
# B: what the nets brought up: a hood of wet cloth with a slit of light, a fishing net with things in it, a sea lamp on a crook
gull=lambda x,y,z:[B_(x-1.6,y-1.4,z-1.6,3.2,2.8,3.2,'bone',5,art=['....','#..#','....']),B_(x-.6,y-1,z-4.4,1.2,1.2,3,'horn',4)]
keeper('b',[('body',None,(0,32,0),(16,0,0),[N(-6.4,0,-4,12.8,14,8,'ltx_',2,'cloth'),N(-8,12,-5,16,8,10,'ltx_',3,'cloth'),*[B_(s*6.2-.7,2+i*3.4,-4.6,1.4,1.6,9,'oldbone',5) for s in(-1,1) for i in range(3)]]),*hem('h','body',6.4,1,30,'ltx_',2,flare=20),*hem('g','body',4,1,34,'pit',2,k=6,flare=4),
 ('head','body',(0,19,-3),(-4,0,0),[N(-5.6,0,-7,11.2,11,11,'ltx_',3,'cloth'),N(-6.4,8.6,-8,12.8,3.4,12,'ltx_',4,'cloth'),N(-6.4,-2,-6,2.4,11,9,'ltx_',4,'cloth'),N(4,-2,-6,2.4,11,9,'ltx_',4,'cloth'),N(-4,1,-7.4,8,7.8,.8,'pit',0,'chit'),GL(-3.4,4,-7.8,6.8,1.1,.6,'ghost',6),GL(-1.4,1.8,-7.7,.7,1.6,.5,'ghost',4),GL(.9,1.4,-7.7,.7,1.9,.5,'ghost',4)]),
 *[(f'net{i}','body',((i-2.5)*3.6,17,5+abs(i-2.5)*-.8),(10,0,(i-2.5)*4),[*[N(-1.9+j*1.6,-24-(i%3)*3,0,.5,25+(i%3)*3,.5,'umber',4,'cloth') for j in range(3)],*[N(-1.9,-4-j*4,-.1,3.7,.5,.6,'umber',4,'cloth') for j in range(5+i%2)],*(gull(0,-13-i*2,2) if i in(1,4) else [])]) for i in range(6)],
 *karms(lambda s,l:[N(-1.6,-l,-1.6,3.2,l+1,3.2,'mol_',3,'skin'),N(-3,-l*.6,-3,6,l*.7,6,'ltx_',3,'cloth',holes=.15)],lambda s,l:[N(-1.3,-l,-1.3,2.6,l+.6,2.6,'mol_',3,'skin'),N(-1.7,-l*.5,-1.7,3.4,1.2,3.4,'umber',4,'cloth')],claw('mol_',5,9),lu=19,ll=20,x=8,y=18),
 *pole([Wd(-1,23,-8,2,2,9,'oak_',4),Ir(-.3,16,-7.4,.6,7.4,.6,'irn_',4),Ir(-3.4,14.6,-10.4,6.8,1.6,6.8,'brs_',4),GL(-2.2,8.4,-9.2,4.4,6.4,4.4,'ghost',6),*[G_(x-.35,8,z-.35,.7,7,.7,'brs_',4) for x in(-2.9,2.9) for z in(-9.9,-4.1)],G_(-3.4,6.8,-10.4,6.8,1.4,6.8,'brs_',4)])])
# C: he has kept it so long that it kept him: the tower is his body, white and red, a ladder up the ribs, four thin arms; the light looks out of one round window
ring=lambda y,a,r,t,h=6:S_(-a/2,y,-a/2,a,h,a,r,t)
keeper('c',[('body',None,(0,26,0),(4,0,0),[ring(0,17,'snw_',4,7),ring(7,15.4,'crimson',3,7),ring(14,14,'snw_',4,7),ring(21,12.8,'crimson',3,5),ring(-6,18.4,'crimson',2,6),N(-2.6,8,-8.4,5.2,7,1.2,'pit',0,'chit'),*[Ir(x,-5,-9.6,.7,30,.7,'irn_',4) for x in(-6.4,-4)],*[Ir(-6.4,-4+i*3.4,-9.5,3.1,.6,.6,'irn_',5) for i in range(9)],*[L_(s*7-1.5,y,-3,3,4,6,'mos_',4) for s,y in((1,2),(-1,12),(1,17))]]),*hem('h','body',8,-5,19,'ban_',2,flare=12),*hem('g','body',5,-5,22,'pit',2,k=6,flare=2),
 ('head','body',(0,26,0),(4,0,0),[Ir(-8.4,0,-8.4,16.8,1.6,16.8,'irn_',4),*[Ir(x-.4,1.6,z-.4,.8,3.6,.8,'irn_',5) for x in(-7.8,-2.6,2.6,7.8) for z in(-7.8,7.8)],*[Ir(x-.4,1.6,z-.4,.8,3.6,.8,'irn_',5) for x in(-7.8,7.8) for z in(-2.6,2.6)],Ir(-8.2,4.8,-8.2,16.4,.8,16.4,'irn_',4),N(-5,1.6,-5,10,9.4,10,'snw_',3,'stone'),G_(-3.8,2.6,-6,7.6,7.6,1.4,'brs_',5),GL(-2.6,3.8,-6.5,5.2,5.2,.9,'fire',5),N(-.7,4.4,-6.9,1.4,4,.6,'pit',0,'chit'),N(-6.4,11,-6.4,12.8,2,12.8,'crimson',4,'metal'),N(-4.4,13,-4.4,8.8,2.6,8.8,'crimson',3,'metal'),N(-2.2,15.4,-2.2,4.4,2.4,4.4,'crimson',4,'metal'),Ir(-.6,17.6,-.6,1.2,6,1.2,'irn_',4),*[B_(s*2.4-.6,1.7,-6.6,1.2,2.2,.8,'bone',5) for s in(-1,1)]]),
 *karms(lambda s,l:[N(-1.4,-l,-1.4,2.8,l+1,2.8,'ash',3,'skin'),Ir(-2,-2,-2,4,3,4,'irn_',4)],lambda s,l:[N(-1.1,-l,-1.1,2.2,l+.6,2.2,'ash',4,'skin')],claw('ash',5,9),lu=19,ll=19,x=8,y=18,rest=((-30,0,24),(-50,0,0))),
 *sides(lambda s:[('ar2'+'LR'[s<0],'body',(8*s,8,2),(-10,0,38*s),[N(-1.2,-16,-1.2,2.4,17,2.4,'ash',3,'skin')]),('fo2'+'LR'[s<0],'ar2'+'LR'[s<0],(0,-15.4,0),(-64,0,-20*s),[N(-1,-15,-1,2,15.6,2,'ash',4,'skin'),*claw('ash',5,7)(s)])[0:0] or ('fo2'+'LR'[s<0],'ar2'+'LR'[s<0],(0,-15.4,0),(-64,0,-20*s),[N(-1,-15,-1,2,15.6,2,'ash',4,'skin'),*[B_(-1.6+i*1.2,-20,-.6,.8,5.6,1,'ash',6) for i in range(3)]])]),
 *pole([Ir(-1.2,23,-1.2,2.4,3,2.4,'irn_',5),Ir(-5,25,-1,10,2,2,'irn_',4),*[Ir(s*5-.8,24-abs(s)*3,-.9,1.6,5,1.8,'irn_',5) for s in(-1,1)]])])
# ================================================================ the Wreckback: a crab as wide as a street that wears a ship
def cleg(n,s,j,r,t,hy,M,z0=-10,dz=9,fl=30,up=34,a=6,tip='horn'):
    yaw=(-34+j*24)*s;dn=80.;sh=(hy+fl*np.sin(np.radians(up)))/np.sin(np.radians(dn));bx=lambda x0,x1,a,rr,t:M(x0 if s>0 else -x1,-a/2,-a/2,x1-x0,a,a,rr,t);i=2*j+(s<0)
    return[(f'leg{i}','body',(17*s,-2,z0+j*dz),(0,-yaw,-up*s),[bx(-1,fl*.64,a,r,t),bx(fl*.58,fl+1,a*.8,r,t+1)]),(f'shin{i}',f'leg{i}',(fl*s,0,0),(0,0,(up+dn)*s),[bx(0,sh*.5,a*.8,r,t),bx(sh*.44,sh*.82,a*.58,r,t+1),bx(sh*.76,sh,a*.36,tip,4)])]
def pinch(s,r,t,M,k=1.,shell='bone'):
    n='LR'[s<0];l=20*k;b=lambda x0,y,z,w_,h,d,rr,tt:M(x0,y,z,w_,h,d,rr,tt)
    return[('arm'+n,'body',(18*s,1,-14),(0,-34*s,0),[b(-4*k,-4*k,-l,8*k,8*k,l+2,r,t),*[B_(-1.2,3.6*k,-l+3+i*5,2.4,3,2.4,shell,5) for i in range(3)]]),('fore'+n,'arm'+n,(0,0,-l+1),(-8,56*s,0),[b(-6.4*k,-6*k,-17*k,12.8*k,12*k,18*k,r,t+1),b(-7*k,-1*k,-15*k,14*k,3*k,14*k,r,t-1),*[B_(-5*k+i*4*k,5.6*k,-12*k+(i%2)*5,2.4,3.4,2.4,shell,5) for i in range(3)]]),
     ('claw'+n,'fore'+n,(3.4*s*k,1.4*k,-16*k),(0,-12*s,0),[b(-3.2*k,-3.6*k,-14*k,6.4*k,7.2*k,15*k,r,t+1),b(-2.2*k,-2.6*k,-20*k,4.4*k,5.2*k,7*k,shell,4),*[B_(-(3.6 if s>0 else -2.4)*k-.0,-1.2,-13*k+i*4*k,1.8,2.4,2,shell,6) for i in range(3)]]),('clow'+n,'fore'+n,(-4*s*k,-1.4*k,-16*k),(0,14*s,0),[b(-2.2*k,-3*k,-13*k,4.4*k,6*k,14*k,r,t),b(-1.6*k,-2.2*k,-18*k,3.2*k,4.4*k,6*k,shell,4)])]
def hull(par,r='oak_',t=3,l=46,y=8,wreck=True): # ribs and planks: the bow over its eyes
    o=[];n=9
    for i in range(n):
        z=-l*.46+i*l/n;q=np.sin(np.pi*min(1,(i+1.6)/(n*.62))/2) if i<n*.5 else 1-.16*(i/n);W=15*q+3
        for s in(-1,1):
            for j in range(4):
                if wreck and (i*5+j*3+(s>0))%11 in(3,): continue
                o.append(Wd(s*(W*(.62+.15*j))-1,y+j*4.6,z,2,4.4,l/n+.1,r,t+(i+j)%2))
        o.append(Wd(-W*.62,y-1,z,W*1.24,2,l/n+.1,r,t-1))
    return o
cr=lambda x,y,z,a,c,t,h=3:N(x-a/2,y,z-a/2,a,h,a,c,t,'stone')
WI=[w('body',0,1.2,.05),w('mast',2,2,.04),w('mast',0,1.6,.05,1),*[w('eye'+k,2,8,.09,i) for i,k in enumerate('LR')],w('armL',1,5,.06),w('armR',1,5,.06,2),w('clawL',1,9,.12),w('clawR',1,9,.12,1.6),*[w(f'mp{i}',0,14,.3,i*1.4) for i in range(4)],w('sail',0,5,.07),w('flag',1,10,.12)]
WW=[*[w(f'leg{i}',1,16,.42,(i//2)*1.6+(i%2)*3.1) for i in range(8)],*[w(f'leg{i}',2,9,.42,(i//2)*1.6+(i%2)*3.1+1.5) for i in range(8)],w('body',2,2.4,.42)]
WC=dict(arc=dict(armR=R2([0,0,0,0],[13,-14,60,0],[17,0,-70,0],[28,0,0,0]),foreR=R2([0,0,0,0],[13,0,20,0],[17,0,-40,0],[28,0,0,0]),clawR=R2([0,0,0,0],[13,0,40,0],[17,0,-10,0],[28,0,0,0]),body=R2([0,0,0,0],[13,0,14,0],[17,0,-18,0],[28,0,0,0])),
 slam=dict(armL=R2([0,0,0,0],[17,-80,0,0],[21,26,0,0],[27,24,0,0],[38,0,0,0]),armR=R2([0,0,0,0],[17,-80,0,0],[21,26,0,0],[27,24,0,0],[38,0,0,0]),body=R2([0,0,0,0],[17,-20,0,0],[21,12,0,0],[38,0,0,0]),mast=R2([0,0,0,0],[17,-10,0,0],[22,18,0,0],[30,-5,0,0],[38,0,0,0])),
 charge=dict(armL=R2([0,0,0,0],[14,0,30,0],[18,-10,-20,0],[34,-10,-20,0],[46,0,0,0]),armR=R2([0,0,0,0],[14,0,-30,0],[18,-10,20,0],[34,-10,20,0],[46,0,0,0]),mast=R2([0,0,0,0],[18,-14,0,0],[34,-12,0,0],[40,14,0,0],[46,0,0,0]),body=R2([0,0,0,0],[14,8,0,0],[18,-6,0,0],[46,0,0,0])),
 spit=dict(body=R2([0,0,0,0],[14,-22,0,0],[18,-6,0,0],[24,-16,0,0],[28,-6,0,0],[34,-16,0,0],[38,-6,0,0],[50,0,0,0]),armL=R2([0,0,0,0],[14,-20,30,0],[38,-20,30,0],[50,0,0,0]),armR=R2([0,0,0,0],[14,-20,-30,0],[38,-20,-30,0],[50,0,0,0])),
 call=dict(armL=R2([0,0,0,0],[12,-60,20,0],[30,-64,10,0],[44,0,0,0]),armR=R2([0,0,0,0],[12,-60,-20,0],[30,-64,-10,0],[44,0,0,0]),clawL=R2([0,0,0,0],[12,0,-40,0],[16,0,8,0],[20,0,-40,0],[24,0,8,0],[44,0,0,0]),clawR=R2([0,0,0,0],[12,0,40,0],[16,0,-8,0],[20,0,40,0],[24,0,-8,0],[44,0,0,0]),body=R2([0,0,0,0],[12,-18,0,0],[30,-20,0,0],[44,0,0,0])))
WC=dict(arc=WC['arc'],slam=WC['slam'],charge=WC['charge'],meteor=WC['spit'],call=WC['call'],vortex=WC['call'])
def wreck(v,parts):mk('wreckback',v,(4.6,4.6),'Краб-кораблекрушение','The Wreckback',parts,WI,WW,WC)
def carb(r,t,M,sp='bone'):return[M(-20,-6,-17,40,9,30,r,t),M(-22,-2,-13,44,6,22,r,t+1),M(-15,-9,-14,30,4,24,sp,3),M(-16,2,-18,32,4,8,r,t+1),*[B_(s*(6+i*5)-1.2,3+i*.6,-20,2.4,3.4,3,sp,5) for s in(-1,1) for i in range(3)]]
def cface(r,t,M,e,x=6,h=9):return[*sides(lambda s:[('eye'+'LR'[s<0],'body',(x*s,4,-18),(24,0,-12*s),[M(-1.3,0,-1.3,2.6,h,2.6,r,t),M(-2.4,h-1,-2.4,4.8,4.4,4.8,r,t+1),GL(-1.5,h+.2,-2.9,3,1.6,.8,e,6),GL(-1.5,h+.4,-2.4+4.4,3,1.2,.8,e,4)])]),*[(f'mp{i}','body',((i-1.5)*4.4,-3,-17),(24,0,(1.5-i)*6),[M(-1.6,-7,-1.2,3.2,8,2.4,r,t+1),B_(-.9,-9.4,-1,1.8,3,1.6,'horn',4)]) for i in range(4)]]
def mast(par,y,z,h,sail,sr='ltx_',tilt=(-10,0,8)):return[('mast',par,(0,y,z),tilt,[Wd(-1.7,0,-1.7,3.4,h*.6,3.4,'oak_',3),Wd(-1.3,h*.56,-1.3,2.6,h*.44,2.6,'oak_',4),Wd(-15,h*.62,-1.2,30,2.2,2.4,'oak_',4),*[N(s*3-.3,h*.1,-2.4+j,.6,h*.56,.5,'umber',4,'cloth') for s in(-1,1) for j in(0,)],Wd(-4,h*.8,-4,8,3.4,8,'oak_',3)]),('sail','mast',(0,h*.62,-.4),(6,0,0),[N(-13.6,-h*.36,-.5,11,h*.37,.9,sr,sail,'cloth',holes=.12),N(-2,-h*.26,-.5,9,h*.27,.9,sr,sail,'cloth',holes=.2),N(8,-h*.40,-.5,5.4,h*.41,.9,sr,sail,'cloth',holes=.3)]),('flag','mast',(1,h-1,0),(0,0,0),[N(0,-6,-.3,11,6.4,.6,'black',2,'cloth',holes=.1)])]
allleg=lambda r,t,M,**k:[q for j in range(4) for s in(1,-1) for q in cleg('leg',s,j,r,t,24,M,**k)]
# A: a galleon's wreck, mast and all; barnacles, rust-coloured shell
wreck('a',[('body',None,(0,24,0),(0,0,0),[*carb('rust',2,C_),*[cr(x,4,z,a,'oldbone',4) for x,z,a in((-17,-6,4),(16,2,5),(-14,8,4),(18,-9,3.4))]]),*cface('rust',3,C_,'fire'),*allleg('rust',2,C_),*pinch(1,'rust',2,C_,1.),*pinch(-1,'rust',2,C_,1.35),
 ('ship','body',(0,4,2),(-9,0,7),[*hull('ship'),Wd(-12,22,2,24,2,16,'oak_',4),Wd(-13,24,12,26,8,10,'oak_',3),*[GL(x,26,21.6,3,3.4,.8,'fire',4) for x in(-8,-1.5,5)],Wd(-1.6,24,-34,3.2,3.2,18,'oak_',4),*[Ir(s*15-2,13,z,4,4,5,'irn_',3) for s in(-1,1) for z in(-4,6)]]),*mast('ship',22,2,44,3)])
# B: a hermit in the bow of a ship: the figurehead looks out over its eyes, ropes of weed, blue-black shell
wreck('b',[('body',None,(0,24,0),(-6,0,0),[*carb('nav_',3,C_,'oldbone'),*[L_(x,-7,-16,3,9,2,'mos_',4) for x in(-18,-9,8,16)]]),*cface('nav_',4,C_,'ghost',8,11),*allleg('nav_',3,C_,tip='bone'),*pinch(1,'nav_',3,C_,1.3,'bone'),*pinch(-1,'nav_',3,C_,.9,'bone'),
 ('ship','body',(0,8,8),(-46,0,0),[*[Wd(-15+i*1.4,i*6,-13+i*1.5,30-i*2.8,6.2,26-i*3,'oak_',2+(i%2)) for i in range(7)],Ir(-15.6,5,-13.4,31.2,1.6,27,'irn_',3),Ir(-12.6,23,-9.6,25.2,1.6,18,'irn_',3),*[Wd(s*14-1,2,-14,2,30,2,'oak_',4) for s in(-1,1)]]),
 ('mast','ship',(0,40,0),(30,0,0),[B_(-4,0,-5,8,8,8,'bone',5,art=['........','.##..##.','.##..##.','...##...','........','.######.','.#.##.#.','........']),B_(-3.2,-3,-4.6,6.4,3.4,6,'bone',4),*[B_(s*5-1,5,-2,2,9,2.4,'horn',4) for s in(-1,1)],Wd(-1.6,8,-1.6,3.2,14,3.2,'oak_',4)]),*[(f'net{i}','ship',(-14+i*5.6,20,-11),(40,0,0),[L_(-1.5,-15-(i%3)*5,-.4,3,16+(i%3)*5,.9,'mos_',4)]) for i in range(6)]])
# C: three little wrecks and a mill of masts; pale as something from below, light under the shell
wreck('c',[('body',None,(0,24,0),(0,0,0),[*carb('ash',3,C_,'bone'),*[GL(s*(9+i*4)-.7,3.2,-15+i*3,1.4,.8,9,'ghost',4) for s in(-1,1) for i in range(3)],GL(-12,-7.4,-15,24,.8,20,'ghost',3)]),*cface('ash',4,C_,'ghost',5,14),*allleg('ash',3,C_,tip='ghost'),*pinch(1,'ash',3,C_,1.15,'bone'),*pinch(-1,'ash',3,C_,1.15,'bone'),
 ('ship','body',(-7,5,3),(-14,20,12),hull('ship','ash',3,38)),('shi2','body',(12,4,8),(6,-34,-22),hull('shi2','umber',3,28,4)),*mast('ship',14,2,38,2,'ltx_',(4,0,-16)),('mas2','shi2',(0,8,0),(-6,0,-16),[Wd(-1.2,0,-1.2,2.4,30,2.4,'umber',4),Wd(-9,20,-1,18,1.8,2,'umber',4),N(-8,10,-.4,14,10,.8,'ltx_',2,'cloth',holes=.25)]),*[(f'cor{i}','body',(x,5,z),(0,0,r_),[N(-1.6,0,-1.6,3.2,h,3.2,'pink',3,'stone'),N(1,h*.5,-1,4,2.4,2.4,'pink',4,'stone'),N(-4,h*.7,-1,4,2.2,2.2,'pink',4,'stone')]) for i,(x,z,h,r_) in enumerate(((-17,-9,10,14),(17,-8,8,-14),(3,-13,7,4)))]])
# ================================================================ the Weaver
def wleg(j,s,r,t,M,hy,fl,up,yaw,a,tip,hip=(9,2,-6,5),band=None):
    dn=78.;sh=(hy+hip[1]+fl*np.sin(np.radians(up)))/np.sin(np.radians(dn));bx=lambda x0,x1,a,rr,tt:M(x0 if s>0 else -x1,-a/2,-a/2,x1-x0,a,a,rr,tt);i=2*j+(s<0)
    A=[bx(-1,fl*.4,a*1.2,r,t),bx(fl*.36,fl*.74,a,r,t+1),bx(fl*.7,fl+.6,a*.86,r,t),bx(fl-a*.7,fl+a*.7,a*1.3,r,t+2)];S=[bx(0,sh*.36,a*.86,r,t+1),bx(sh*.32,sh*.68,a*.68,r,t),bx(sh*.64,sh*.9,a*.5,r,t+1),bx(sh*.86,sh,a*.3,tip,6)]
    if band:A.append(bx(fl*.5,fl*.5+2,a*1.24,band,5));S+=[bx(sh*.3,sh*.3+2,a*1.06,band,5),bx(sh*.6,sh*.6+1.6,a*.84,band,5)]
    return[(f'leg{i}','body',(hip[0]*s,hip[1],hip[2]+j*hip[3]),(0,yaw*s,-up*s),A),(f'shin{i}',f'leg{i}',(fl*s,0,0),(0,0,(up+dn)*s),S)]
WLEG=((40,46,52),(38,52,20),(38,52,-14),(44,46,-48))
wlegs=lambda r,t,M,hy,a,tip,**k:[q for j in range(4) for s in(1,-1) for q in wleg(j,s,r,t,M,hy,WLEG[j][0]*k.get('L',1.),WLEG[j][1],WLEG[j][2],a,tip,k.get('hip',(9,2,-6,5)),k.get('band'))]
def spin(n,s,par,x,y,z,rest,r,t,M,lu,ll,a,tip): # a thin arm with a needle
    q='LR'[s<0];return[(n+q,par,(x*s,y,z),(rest[0],rest[1]*s,rest[2]*s),[M(-a/2,-lu,-a/2,a,lu+1,a,r,t),M(-a*.7,-1.4,-a*.7,a*1.4,2.8,a*1.4,r,t+1)]),(n+'f'+q,n+q,(0,-lu+.4,0),(rest[3],0,0),[M(-a*.4,-ll,-a*.4,a*.8,ll+.6,a*.8,r,t+1),M(-a*.6,-1.2,-a*.6,a*1.2,2.4,a*1.2,r,t+2),B_(-a*.5,-ll-3,-a*.5,a,3.4,a,tip,5),B_(-.4,-ll-13,-.4,.8,10.4,.8,tip,7),B_(1,-ll-7,-.4,.7,4.6,.7,tip,6),B_(-1.7,-ll-7,-.4,.7,4.6,.7,tip,6)])]
TI=[w('body',0,1,.04),w('head',2,4,.035),w('head',0,3,.05,1),w('torso',0,2,.045,.6),w('tail',0,2.4,.05),*[w('ar'+k,0,8,.07,i*1.6) for i,k in enumerate(('L','R'))],*[w('arf'+k,0,12,.14,i*1.6) for i,k in enumerate(('L','R'))],*[w('as'+k,0,7,.06,i*1.6+.8) for i,k in enumerate(('L','R'))],*[w('asf'+k,0,14,.17,i*1.6+.4) for i,k in enumerate(('L','R'))],*[w(f'v{i}',0,5,.06,i*.9) for i in range(8)],*[w(f'c{i}',2,5,.05,i*1.7) for i in range(6)],w('spool',1,8,.05)]
TC=dict(arc=dict(arR=R2([0,0,0,0],[13,-60,0,-70],[17,-40,0,50],[28,0,0,0]),torso=R2([0,0,0,0],[13,0,44,0],[17,0,-50,0],[28,0,0,0]),arfR=R2([0,0,0,0],[13,-40,0,0],[17,30,0,0],[28,0,0,0])),
 slam=dict(leg0=R2([0,0,0,0],[17,0,20,54],[21,0,24,-10],[27,0,24,-8],[38,0,0,0]),leg1=R2([0,0,0,0],[17,0,-20,-54],[21,0,-24,10],[27,0,-24,8],[38,0,0,0]),body=R2([0,0,0,0],[17,-20,0,0],[21,12,0,0],[38,0,0,0]),torso=R2([0,0,0,0],[17,-20,0,0],[21,30,0,0],[38,0,0,0])),
 spit=dict(arL=R2([0,0,0,0],[14,-80,0,30],[18,-30,0,-10],[24,-80,0,30],[28,-30,0,-10],[50,0,0,0]),arR=R2([0,0,0,0],[14,-80,0,-30],[18,-30,0,10],[24,-80,0,-30],[28,-30,0,10],[50,0,0,0]),head=R2([0,0,0,0],[14,-20,0,0],[18,16,0,0],[50,0,0,0])),
 call=dict(arL=R2([0,0,0,0],[12,-140,0,20],[32,-150,0,10],[46,0,0,0]),arR=R2([0,0,0,0],[12,-140,0,-20],[32,-150,0,-10],[46,0,0,0]),asL=R2([0,0,0,0],[12,-90,0,60],[32,-90,0,70],[46,0,0,0]),asR=R2([0,0,0,0],[12,-90,0,-60],[32,-90,0,-70],[46,0,0,0]),head=R2([0,0,0,0],[12,-40,0,0],[32,-44,0,0],[46,0,0,0]),torso=R2([0,0,0,0],[12,-14,0,0],[32,-16,0,0],[46,0,0,0])),
 charge=dict(body=R2([0,0,0,0],[14,-14,0,0],[18,14,0,0],[34,12,0,0],[46,0,0,0]),torso=R2([0,0,0,0],[14,-10,0,0],[18,44,0,0],[34,40,0,0],[46,0,0,0]),head=R2([0,0,0,0],[18,-40,0,0],[34,-36,0,0],[46,0,0,0]),arL=R2([0,0,0,0],[14,40,0,0],[18,-80,0,20],[34,-76,0,20],[46,0,0,0]),arR=R2([0,0,0,0],[14,40,0,0],[18,-80,0,-20],[34,-76,0,-20],[46,0,0,0])))
TC=dict(arc=TC['arc'],slam=TC['slam'],spit=TC['spit'],call=TC['call'],charge=TC['charge'],spikes=TC['slam'],pull=TC['call'],meteor=TC['spit'],dark=TC['call'])
def weaver(v,parts):mk('fateweaver',v,(3.8,6.4),'Ткачиха','The Weaver',parts,TI,[w('torso',2,2,.3),w('tail',0,2,.3)],TC)
def veil(par,r,y,z,l,rr,t,k=8,arc=(90,270),flare=10,holes=.2):
    o=[]
    for i in range(k):a=np.radians(arc[0]+(arc[1]-arc[0])*i/(k-1));h=l*(.8+.2*((i*3)%4)/3);o+=[(f'v{i}',par,(np.sin(a)*r,y,z-np.cos(a)*r),(-flare,-np.degrees(a),0),[N(-3.6,-h*.55,-.4,7.2,h*.56,.8,rr,t,'cloth'),N(-3,-h,-.3,6,h*.47,.7,rr,t-1,'cloth',holes=holes)])]
    return o
SL=lambda n,e,x=1.2:[GL(s*(1.5+j*1.5)-.55,y,-n,1.1,h,.6,e,6) for s in(-1,1) for j,(y,h) in enumerate(((2.4,2.6),(4.2,2.),(6.2,1.4)))]
# A: bone-white mask with six slits, a crown of spindles, four needle arms, a black body with bands of gold, a wedding train of silk over the abdomen
weaver('a',[('body',None,(0,46,0),(0,0,0),[C_(-9,-6,-9,18,11,20,'black',3),C_(-7,4,-7,14,3,15,'black',4),G_(-9.6,-1,-3,19.2,1.6,3,'gold',4)]),
 ('torso','body',(0,4,-6),(6,0,0),[C_(-4.4,0,-3,8.8,9,6,'black',3),C_(-6.4,8,-4,12.8,10,8,'black',4),N(-5,9,-4.6,10,8,1,'ltx_',4,'cloth'),*[G_(-5.4,10+i*2.6,-4.9,10.8,.7,.7,'gold',5) for i in range(3)],N(-8,17,-4.6,16,3.6,9.2,'ltx_',4,'cloth')]),
 ('head','torso',(0,20,-1),(10,0,0),[N(-4.4,0,-4.4,8.8,10,8,'black',2,'chit'),B_(-4.6,-1,-5.4,9.2,11,1.6,'bone',6),B_(-3.4,-4,-5.2,6.8,3.4,1.4,'bone',5),*[N(s*(1.5+j*1.5)-.7,y-.3,-5.7,1.4,h+.6,.5,'pit',0,'chit') for s in(-1,1) for j,(y,h) in enumerate(((2.4,2.6),(4.2,2.),(6.2,1.4)))],*SL(6.2,'crimson'),G_(-5,9.4,-5.6,10,1.6,10,'gold',4),*[q for i in range(5) for q in(Wd(-4.6+i*2.3-.4,10.6,-4.8+abs(i-2)*1.4,.8,9-abs(i-2)*1.6,.8,'oak_',4),N(-4.6+i*2.3-1,12.4,-5.4+abs(i-2)*1.4,2,4-abs(i-2)*.6,2,('crimson','ltx_','gold','ltx_','crimson')[i],4,'cloth'))]]),
 *veil('head',4.6,9,0,34,'ltx_',4,k=8,arc=(80,280),flare=8),
 *sides(lambda s:spin('ar',s,'torso',7.4,17,0,(-46,0,30,-70),'black',4,C_,18,20,2.6,'silk')),*sides(lambda s:spin('as',s,'torso',6.4,11,1,(-24,0,54,-84),'black',3,C_,15,17,2,'silk')),
 ('tail','body',(0,3,10),(-22,0,0),[C_(-6,-5,-1,12,10,6,'black',3),*ell(C_,30,26,32,'black',2,2,4,6,1),*[G_(-15.4+abs(i-2)*1.6,14.6-abs(i-2)*1.4,9+i*5,30.8-abs(i-2)*3.2,1.2,1.6,'gold',4) for i in range(5)],N(-3,14.4,8,6,1.4,22,'crimson',4,'chit'),*[N(s*15-.6,-4+j*1.5,10+i*7-j*0,1.2,8-j*2,5-j*1.4,('crimson','gold')[j],4,'chit') for s in(-1,1) for i in range(3) for j in range(2)],*[N(-11+i*5.5,-12-(i%2)*7,30-abs(i-2)*2,5,17+(i%2)*7,.8,'ltx_',4,'cloth',holes=.2) for i in range(5)],C_(-3,-6,34,6,6,5,'black',4),B_(-1,-4,38,2,2,4,'silk',5)]),
 *wlegs('black',3,C_,46,3.6,'gold',band='gold')])
# B: she and the loom are one: the frame rises over her, the warp runs from it to her hands; the hood is empty but for light on threads
weaver('b',[('body',None,(0,44,0),(0,0,0),[C_(-8,-5,-9,16,10,20,'umber',2),N(-9,3,-8,18,4,18,'ban_',3,'cloth')]),
 ('torso','body',(0,5,-5),(10,0,0),[N(-5,0,-3.4,10,18,7,'ban_',2,'cloth'),N(-7,15,-4.4,14,5,9,'ban_',3,'cloth'),*[N(-5.4,2+i*3,-3.8,10.8,.8,.7,'ltx_',4,'cloth') for i in range(4)]]),
 ('head','torso',(0,19,-1),(12,0,0),[N(-5,0,-5,10,12,10,'ban_',3,'cloth'),N(-6,9.6,-6.4,12,4,12,'ban_',4,'cloth'),N(-6,-2,-5.6,2.4,12,10,'ban_',4,'cloth'),N(3.6,-2,-5.6,2.4,12,10,'ban_',4,'cloth'),N(-3.6,0,-5.4,7.2,9.4,.8,'pit',0,'chit'),*[N(-3+i*1.5,0,-5.8,.35,9.4,.35,'silk',6,'cloth') for i in range(5)],*[GL(x,y,-6.1,1,1,.5,'fire',6) for x,y in((-2.6,6.6),(1.6,6.6),(-1.4,4.6),(.4,4.6),(-2.2,2.8),(1.2,2.8))]]),
 ('loom','body',(0,4,8),(-8,0,0),[*[Wd(s*19-1.6,0,-1.6,3.2,54,3.2,'oak_',3) for s in(-1,1)],Wd(-23,50,-2,46,3.6,4,'oak_',4),Wd(-21,14,-1.4,42,2.6,2.8,'oak_',3),*[N(-17+i*2.6,17,-.2,.5,33,.4,'silk',5,'cloth') for i in range(14)],N(-17,17,-.5,34,9,.8,'crimson',3,'cloth'),N(-17,26,-.5,34,3,.8,'gold',4,'cloth'),N(-17,29,-.5,20,4,.8,'crimson',3,'cloth'),*[Wd(s*23-1.4,48,-3,2.8,7.4,6,'oak_',5) for s in(-1,1)]]),
 *[(f'c{i}','loom',((-15,-8,0,9,16)[i],50,-1),(-4,0,0),[N(-.2,-9-i%3*4,-.2,.4,10+i%3*4,.4,'silk',5,'cloth'),N(-2.2,-20-i%3*4,-2.2,4.4,11,4.4,'silk',3,'cloth'),N(-1.5,-22-i%3*4,-1.5,3,3,3,'silk',2,'cloth')]) for i in range(5)],
 *sides(lambda s:spin('ar',s,'torso',7,16,0,(-60,0,26,-64),'umber',3,C_,20,22,2.4,'silk')),*sides(lambda s:spin('as',s,'torso',6,9,2,(-10,0,96,-40),'umber',3,C_,17,18,2,'silk')),
 ('tail','body',(0,0,10),(10,0,0),[C_(-5,-4,-1,10,8,6,'umber',2),*ell(C_,24,20,26,'umber',2,-1,4,5,1),*[N(-12.6+abs(i-2)*1.6,-9,9+i*4,25.2-abs(i-2)*3.2,19,1.2,'ltx_',4,'cloth') for i in range(4)]]),
 *wlegs('umber',2,C_,44,3.2,'bone',L=1.05)])
# C: the Mother of threads: low and vast; she carries everyone she ever wrapped; a small white skull of a head on a long neck
face=lambda x,y,z,a,r='silk':[N(x-a/2,y-a/2,z-a/2,a,a*1.2,a,r,4,'cloth'),N(x-a*.3,y+a*.1,z-a/2-.4,a*.2,a*.24,.6,'pit',0,'chit'),N(x+a*.1,y+a*.1,z-a/2-.4,a*.2,a*.24,.6,'pit',0,'chit'),N(x-a*.16,y-a*.3,z-a/2-.4,a*.32,a*.26,.6,'pit',0,'chit')]
weaver('c',[('body',None,(0,38,0),(0,0,0),[C_(-12,-7,-13,24,13,26,'oldbone',3),C_(-9,5,-10,18,4,20,'oldbone',4),*[B_(s*11-1,-8,-10+i*5,2,13,2,'bone',5) for s in(-1,1) for i in range(5)]]),
 ('torso','body',(0,4,-12),(38,0,0),[*[B_(-2.6+i*.2,i*4,-2.6+i*.2,5.2-i*.4,3.6,5.2-i*.4,'bone',4+i%2) for i in range(6)],*[B_(-.7,1+i*4,2,1.4,1.8,3,'bone',5) for i in range(6)]]),
 ('head','torso',(0,23,0),(-30,0,0),[B_(-5,0,-9,10,8,11,'bone',5,art=['..........','.##....##.','.##....##.','..........','..##..##..','..##..##..','....##....','..........']),B_(-3.6,-1.6,-13,7.2,5,6,'bone',5),*[GL(x,y,-9.5,1,1,.6,'crimson',6) for x,y in((-3.4,5.6),(2.4,5.6),(-2.4,2.8),(1.4,2.8))],*[B_(-3+i*1.6,-4.6,-12.6,1,3.4,1,'bone',6) for i in range(4)],*[B_(s*(1+i*2.2)-.5,8,-3-i,1,12-i*2.6,1,'silk',6) for s in(-1,1) for i in range(3)]]),
 *veil('head',5,7,-2,24,'silk',4,k=6,arc=(70,290),flare=6,holes=.3),
 *sides(lambda s:spin('ar',s,'body',11,4,-13,(-70,-10,24,-50),'bone',4,B_,22,24,3,'silk')),*sides(lambda s:spin('as',s,'body',8,6,-12,(-110,0,30,-50),'bone',4,B_,17,20,2.2,'silk')),
 ('tail','body',(0,4,12),(-12,0,0),[C_(-8,-6,-1,16,12,8,'oldbone',3),*ell(X('cloth'),44,38,44,'silk',3,4,6,7,1),*face(-14,16,12,9),*face(8,20,16,10),*face(-3,23,28,8),*face(18,8,24,9),*face(-20,4,28,8),*[N(-22+i*9,23-abs(i-2)*3,8,1,1.4,38,'ltx_',5,'cloth') for i in range(5)]]),
 *[(f'c{i}','tail',((-16,-6,7,17)[i],-12+abs(i-1.5)*2,(16,30,14,28)[i]),(0,0,0),[N(-.3,-6,-.3,.6,7,.6,'silk',5,'cloth'),N(-3,-19,-3,6,13.4,6,'silk',4,'cloth'),N(-2,-21,-2,4,3,4,'silk',3,'cloth')]) for i in range(4)],
 *wlegs('oldbone',3,C_,38,4.6,'bone',hip=(12,2,-9,6),L=1.1)])
for (n,v),m in VAR3.items():
    if PICK[n]==v:MOB[n]=m
if __name__=='__main__':
    from PIL import ImageDraw,ImageFont;import glob,beasts as BB
    A0_=BB.A_;BB.A_='/tmp/cmpassets/';Z=560;L=('keeper','wreckback','weaver');f=lambda k:ImageFont.truetype(glob.glob('/usr/share/fonts/**/LiberationSans-Bold.ttf',recursive=True)[0],k);S=Image.new('RGB',(3*Z,3*Z+52),(70,78,86));d=ImageDraw.Draw(S)
    for j in range(3):d.text((j*Z+Z/2,26),f'ВАРИАНТ {j+1}',font=f(30),fill=(255,226,160),anchor='mm')
    for i,n in enumerate(L):
        for j,v in enumerate('abc'):MOB[n]=VAR3[n,v];q=preview(n,Z-10,yaw=-32);S.paste(q,(j*Z+5,i*Z+57),q)
        d.rectangle((0,i*Z+52,3*Z,i*Z+53),fill=(110,120,128));d.text((12,i*Z+64),f'{i+1}. {NM[n][0]}',font=f(26),fill='white')
    os.makedirs('/mnt/user-data/outputs/v1.18.0',exist_ok=True);S.save('/mnt/user-data/outputs/v1.18.0/new_bosses.jpg',quality=91)
