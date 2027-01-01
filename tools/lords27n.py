"""2.5: four more: the King of Graves, the crab under a volcano, the Devourer of Tombs, the Snowman nobody built."""
from lords27m import *
from lords27m import ALL
from lords27h import claw2
rmp('n_shr','14121a 221f2a 363240 524c5a 767078 9c968e c2baa6 e6dec6');rmp('n_gho','04203c 083c70 1068b4 28a0ec 64d0ff a8ecff dcfaff ffffff');rmp('n_grv','12141c 1e222c 303642 48505c 646e78 86908f aab2aa d0d6c8')
rmp('n_bas','0a080a 141013 221b1f 352b2f 4c3f42 685859 887675 b0a09c');rmp('n_lav','5a0800 a01c00 e04400 ff7a08 ffaa28 ffd460 fff2a8 ffffff')
rmp('n_snd','1e140e 34241a 543c28 7a5a3a 9f7c50 c09c6a dcbe8e f4e2ba');rmp('n_maw','1c0410 3c081c 6c1028 a42038 d44450 ec7c78 f8b4a4 ffe4d4');rmp('n_tur','043034 086068 109ca0 30d4cc 84f4e4 c4fff4 f0fffc ffffff')
rmp('n_snw','2c3c5c 48608a 6c8ab4 94b2d4 bcd4ea dceaf6 f2f8ff ffffff');rmp('n_ice','082048 104488 1c78c8 3cacec 80d8fc c0f0ff ecfcff ffffff');rmp('n_blk','060608 0c0c10 16161c 24242c 363640 4e4e5a 6e6e7a 9a9aa6')
def skirt(n,par,pv,k,rx_,rz_,t,pl,ph=0.): # k plates in a circle; t: 0 hangs down, 90 lies flat outwards, 180 stands up
    o=[]
    for i in range(k):
        a=(i+ph)*6.283/k;tt=t(i) if callable(t) else t;o+=[(f'{n}{i}',par,(pv[0]+rx_*sin(a),pv[1],pv[2]-rz_*cos(a)),(0,float(np.degrees(-a)),0),[]),(f'{n}{i}k',f'{n}{i}',(0,0,0),(-tt,0,0),pl(i))]
    return o
def flame(n,par,pv,h,G_):return[(n,par,pv,(0,0,0),[Qg(-h*.2,0,-h*.2,h*.4,h*.45,h*.4,G_,3),Qg(-h*.12,h*.42,-h*.12,h*.24,h*.35,h*.24,G_,5),Qg(-h*.05,h*.75,-h*.05,h*.1,h*.25,h*.1,G_,6)])]
def grave2(): # a crown of candles; the slab he lay under is his hammer, the coffin he lay in is on his back
    C,B,G_,S='n_shr','m_bone','n_gho','n_grv';P=[('body',None,(0,70,3),(15,0,0),[*bl(0,-9,0,24,11,17,C,3),*bl(0,-1,0,26,4,19,'m_gld',4),Qg(-7,3,-4,14,26,9,G_,2),*bl(0,3,3,9,30,7,B,3.4),*bl(0,28,0,44,9,22,C,3.6),*[z for i in range(4) for z in(Q(-13-i*.8,6+i*5.6,-9,26+i*1.6,2.6,2.8,B,5-i*.2),*two_(lambda s:Q(s*(13+i*.8)-1.4,6+i*5.6,-8,2.8,2.6,15,B,4.4)))]])]
    P+=[('cof','body',(3,10,14),(8,0,-16),[*bl(0,-34,5,24,18,13,'z_wood',3),*bl(0,-16,5,30,26,14,'z_wood',3.6),*bl(0,10,5,36,16,15,'z_wood',4),*bl(0,26,5,24,9,13,'z_wood',4.4),Q(-19,6,-3,38,3.4,17,T,5),Q(-16,-17,-2.6,32,3.4,16,T,5),Q(-2,-20,12.4,4,40,2,'m_gld',5),Q(-9,8,12.4,18,4,2,'m_gld',5)])]
    P+=[('neck','body',(0,34,-5),(12,0,0),bl(0,-2,0,9,11,9,B,3.4)),('head','neck',(0,8,-3),(-22,0,0),[*bl(0,0,0,18,15,18,B,4.6,b=.16),Q(-7,-5,-9.6,14,6,12,B,4),Q(-7.4,1.4,-10,14.8,1.8,2,'pit',0),*[Q(-6.4+i*2.6,-.6,-10.4,1.9,4.6,1.4,B,6) for i in range(5)],Q(-1.4,5,-9.8,2.8,3,1.4,'pit',0),*bl(0,13,0,20.6,5,20.6,'m_gld',4.6),*two_(lambda s:Q(s*4.4-2.9,7,-9.6,5.8,5,1.6,'pit',0)),*two_(lambda s:Qg(s*4.4-1.3,8.4,-10,2.6,2.2,1.2,G_,5)),blk(-9.6,12,-11.4,19.2,3,6,B,5.4)])]
    for i in range(9): # candles burnt down to different lengths
        a=i*.698;h=(13,7,10,5,9,11,6,12,8)[i];P+=[(f'cn{i}','head',(8.6*sin(a),17,-8.6*cos(a)),(8*cos(a)*-1,0,8*sin(a)),[*bl(0,0,0,4.4,h,4.4,'m_bone',6),Q(-3,-.6,-3,6,2,6,'m_gld',5),Q(1,h-4,-2.9,1.4,4,1.4,'m_bone',7)])]+flame(f'cf{i}',f'cn{i}',(0,h,0),6.6,G_)
    P+=skirt('sk','body',(0,-5,0),9,11,8,lambda i:12+i%3*3,lambda i:point(13,44-(i*5%4)*5,2.6,C,'m_gld' if i%3==0 else 'n_grv',1.1,i%3==0))
    for s,q in LR:
        P+=[('sh'+q,'body',(22*s,35,0),(0,0,16*s),[*bl(0,-9,0,22,13,25,S,4.4),*bl(0,4,0,15,8,20,S,5),*bl(0,-10.4,0,24,2.6,27,'m_gld',4.4),Q(-1.2,-3,-13.4,2.4,9,1.6,'pit',0),Q(-3.6,1,-13.4,7.2,2.2,1.6,'pit',0)])]+[(f'sl{i}{q}','sh'+q,(1*s,-9-i*1,0),(0,90*s,0),[]) for i in(0,)]+[('sm'+q,'sl0'+q,(0,0,0),(-8,0,0),point(22,26,3,C,'n_grv',1.1,False))]
        r0,r1=((-26,0,-20),(-36,0,8)) if s>0 else ((-34,0,20),(-50,0,-12))
        P+=[('arm'+q,'body',(25*s,29,0),r0,[*bl(0,-26,0,7,28,7,B,4),*bl(0,-19,0,10.4,3,10.4,'m_gld',5)]),('fore'+q,'arm'+q,(0,-26,0),r1,[*bl(0,-3,0,9,6,9,B,5),*bl(-2.2,-24,0,3.6,22,5,B,4.4),*bl(2.4,-24,0,3.6,22,5,B,4),*bl(0,-25,0,12,8,12,'m_gld',4.4)])]+strip('rg'+q,'fore'+q,(0,-2,4),(20,0,0),9,26,C,4,4,(3,3,-3),ph=s)+[('hand'+q,'fore'+q,(0,-25,0),(0,0,0),bl(0,-7,0,10,8,7,B,4.4))]
        for i in range(4):g=s<0;P+=hook(f'fi{i}{q}','hand'+q,(-3.9+i*2.6,-6.6,-1),(180-(72 if g else 10),0,(i-1.5)*(0 if g else 10)),[(6 if g else 8,0,0),(5 if g else 7,-84 if g else -22,0),(4 if g else 6,-40 if g else -24,0)],2.5,.9,B,(5.4,3.4))
        P+=hook('th'+q,'hand'+q,(-4.6*s,-3,-1),(206,0,36*s),[(5,0,0),(4.4,-30,0)],2.5,1,B,(5.4,3.4));n=int(s<0);r=((-16 if s>0 else 4),0,-7*s)
        P+=[(f'leg{n}',None,(8.5*s,66,3),r,[*bl(0,-31,0,8,33,8,B,3.6)]),(f'shin{n}',f'leg{n}',(0,-31,0),((22 if s>0 else 8),0,5*s),[*bl(0,-27,0,7,28,7,B,3.8),*bl(0,-26,0,14,18,15,S,4),*bl(0,-9,0,16,3,17,'m_gld',4.6)]),(f'kn{n}',f'shin{n}',(0,7,-6),(-6,0,0),point(13,22,4,S,'m_gld',1.1)),(f'paw{n}',f'shin{n}',(0,-27,0),((-6 if s>0 else -12),-14*s,2*s),[*bl(0,-7,-1,14,8,17,S,4),*[Q(-5+j*3.7,-7,-15,3,4.6,7,B,5) for j in range(3)]])]
    L=78;P+=[('blad0','handR',(0,-5,-2),(52,0,-44),[]),('blade','blad0',(0,0,0),(0,30,0),[Q(-2.4,-34,-2.4,4.8,L+30,4.8,'z_wood',3.6),*[Q(-3.2,y,-3.2,6.4,2.6,6.4,'m_gld',5) for y in(-34,-8,24,48)],*bl(0,L-16,0,38,34,15,S,4,b=.08,cut=18),*bl(0,L+18,0,30,7,15,S,4.6,b=.14),*bl(0,L+25,0,18,5,15,S,5,b=.2),*bl(0,L-18.6,0,42,5,18,S,3.6,b=.06),
      *[z for f in(-8.4,7.2) for z in(Qg(-1.6,L-7,f,3.2,24,1.2,G_,3),Qg(-8,L+6,f,16,3.2,1.2,G_,3))],*[Q(-14,L-12+i*0-0,f,28,1.4,.9,'pit',0) for i,f in enumerate((-7.9,7.1))]])];done('graveking27',P,2048)
def cone(n,par,at,rot,R0,R1,H,k,r,F,rivers=(),rim=7,seed=3): # flat leaning faces, no staircase; the lip is broken, fire runs over it where a river starts
    t=np.tan(np.pi/k);sl=float(np.hypot(R0-R1,H));an=float(np.degrees(np.arctan2(R0-R1,H)));m=6;h=sl/m;o=[(n,par,at,rot,[*bl(0,-6,0,R0*1.5,H*.5,R0*1.5,r,2),*bl(0,H*.4,0,R1*1.5,H*.5,R1*1.5,r,2),Qg(-R1*.92,H-4,-R1*.92,R1*1.84,2.4,R1*1.84,F,4)])]
    for i in range(k):
        e=f'{n}f{i}';rv=i in rivers;j_=(i*seed)%5;th=5+(0 if rv else (i*seed)%3*1.5);W=[2*t*(R0+(R1-R0)*(j+.5)/m)+1.2 for j in range(m)];T_=3.7+(i*seed%4)*.42
        bx=[Q(-w_/2,j*h,-th+2,w_,h+.1,th,r,0,gy=(T_+.25*(j+1)*.6,T_+.25*j*.6),cut=14,blot=12) for j,w_ in enumerate(W)]
        if not rv:bx+=[Q(-1.6+((i*7+j*3)%5-2)*1.1,j*h+1,-th+.4,3.4,h*.9,3,r,0,gy=(T_+1.3,T_+.3)) for j in range(j_%2,m,2)] # ribs of the old flows
        else:
            for j,w_ in enumerate(W):x=sin(j*1.5+i)*w_*.13;f=w_*(.34-.02*j)+1.4;bx+=[Q(x-f/2-1.3,j*h-.4,-th+.7,f+2.6,h+.9,2,r,2),Qg(x-f/2,j*h-.6,-th+.1,f,h+1.2,2,F,2.8+j*.32)]
        o+=[(e,n,(0,0,0),(0,i*360/k,0),[]),(e+'s',e,(0,0,-R0),(-an,0,0),bx)]
        l=rim*(.25 if rv else .7+(i*seed%4)*.22);o+=[(e+'r',e,(0,H-2,-R1),(13,0,0),[Q(-t*R1-.5,-2,-2,2*t*R1+1,l+2,4.6,r,T_+1,gy=(.8,-.5))]+([Qg(-t*R1*.7,l-.6,-2.6,t*R1*1.4,1.4,5.4,F,5)] if rv else [Q(-t*R1*.55,l-.1,-1.4,t*R1*.9,l*.45,3.4,r,T_+1.6)]))]
    return o
def volcano2(): # a mountain that grew on a crab; two small ones on its claws
    import lords27h as h;h.simple('rubyrose','n_bas','n_lav','n_lav',h.lords27g.ruby,());P=[p for p in MOB.pop('rubyrose')['parts'] if p[0][:2] not in('cy','cz','lc','cs')]
    P+=cone('vl','body',(0,7,6),(-5,0,3),39,13,47,10,'n_bas','n_lav',(0,1,7,4),9)
    for s,q in LR:P+=cone('vc'+q,'cl1'+q,(-9*s,8,0),(0,0,64*s),11,4.6,(17,13)[s>0],7,'n_bas','n_lav',(3,5),3.6)
    for i,(x,y,z,R_,H_) in enumerate(((-31,8,-13,9,13),(32,7,-9,8,17),(-34,6,15,8,11))):P+=cone(f'vs{i}','body',(x,y,z),(x*.1,0,x*.7),R_,3.8,H_,7,'n_bas','n_lav',(0,3),3)
    done('volcanocrab27',P,2048)
def tomb2(): # a worm that swallowed a graveyard, and the graveyard shows
    S,M,G_,K='n_snd','n_maw','n_tur','n_grv';P=[('body',None,(0,-8,24),(-16,0,0),[*bl(0,0,0,48,22,44,S,3.4)])];par='body';y=20
    rot=(-10,2,16,24,26,24,14);W=(46,45,43,42,42,43,46)
    for i in range(7):
        a=W[i];n=f'sg{i}';P+=[(n,par,(0,y,0),(rot[i],0,(3,4,3,-3,-5,-4,0)[i]),[Qg(-a*.4,-2,-a*.38,a*.8,4,a*.76,G_,1),*bl(0,1,0,a,16,a*.94,S,3.5+i*.1,b=.2)])];P+=skirt(f'pl{i}_',n,(0,16,0),8,a*.46,a*.43,lambda j:20,lambda j,i=i:point(a*.44,19+(j*3+i)%3*3,3,S,'m_gld' if (i+j)%4==0 else 'n_snd',1.1,(i+j)%4==0),.5*(i%2));par=n;y=16
    P+=[('head','sg6',(0,15,0),(6,0,0),[*bl(0,0,0,48,9,46,S,4,b=.2),Qg(-17,8,-17,34,2,34,M,1),*[z for k,(r_,c) in enumerate(((20,2),(14.5,3.4))) for z in bl(0,8.6,0,r_*2,1.6+k,r_*2,M,c,b=.24)]])]
    for r_,k,l,ph in((17,14,9,0),(11,9,8,.5)):P+=skirt(f'th{k}_','head',(0,10,0),k,r_,r_,lambda j:205,lambda j,l=l:[Q(-1.9,-l*.6,-1.5,3.8,l*.6,3,'m_bone',5),Q(-1.1,-l,-1,2.2,l*.45,2,'m_bone',7)],ph)
    for i in range(5): # five jaws
        a=i*1.2566;l=34;P+=[(f'jw{i}','head',(20*sin(a),7,-20*cos(a)),(0,float(np.degrees(-a)),0),[]),(f'jaw{i}',f'jw{i}',(0,0,0),(-142,0,0),[*point(25,l,6,S,'m_gld',1.3),Q(-8.4,-l*.66,-4.4 if 0 else 2.6,16.8,l*.62,1.6,M,4),*[Q((-6.6,3.8)[j%2],-4-j*3.4,3.4,2.8,2.6,6.4-j*.5,'m_bone',6) for j in range(6)]]),(f'jt{i}',f'jaw{i}',(0,-l+2,0),(38,0,0),[Q(-2.6,-9,-2.2,5.2,10,4.4,'m_bone',5),Q(-1.3,-15,-1.1,2.6,7,2.2,'m_bone',7)])]
    def stone(w_,h,d=5):return[*bl(0,-6,0,w_,h+6,d,K,4.4,b=.06),*bl(0,h-.1,0,w_*.72,3.4,d,K,5,b=.1),Q(-.9,h*.3,-d/2-.6,1.8,h*.6,1,'pit',0),Q(-w_*.28,h*.62,-d/2-.6,w_*.56,1.8,1,'pit',0)]
    for i,(g,x,z,rt) in enumerate(((1,-15,-19,(34,0,16)),(2,13,-20,(38,0,-14)),(3,-19,-14,(48,0,24)),(4,18,-12,(40,0,-30)),(0,17,-20,(26,0,-12)),(5,4,20,(-46,0,6)),(3,8,20,(-40,0,-16)))):P+=[(f'ts{i}',f'sg{g}',(x,9,z),rt,stone(15+i%3*2,19+i%2*5))]
    P+=[('cof','sg2',(20,9,4),(10,70,-46),[*bl(0,-10,0,15,12,10,'z_wood',3.4),*bl(0,2,0,20,16,11,'z_wood',4),*bl(0,18,0,13,6,10,'z_wood',4.4),Q(-10.6,1,-6,21.2,2.4,12,'m_gld',5)])]
    for i in range(11): # what it broke on its way out
        a=i*.571+.2;r_=40+(i*7%5)*3;P+=[(f'rk{i}',None,(r_*sin(a),0,24-r_*.9*cos(a)),((i*37)%50-25,(i*71)%360,(i*53)%50-25),bl(0,-5,0,15+i%4*4,12+i%3*6,13+i%3*3,(S,'n_bas',K)[i%3],3.6))]
    for s,q in LR: # two digging arms, blades of bone
        P+=[('arm'+q,'sg4',(20*s,8,-8),(-20,0,-116*s*-1),[*bl(0,-3,0,15,27,15,S,4)]),('fore'+q,'arm'+q,(0,22,0),(-62,0,46*s),[*bl(0,-2,0,12,20,12,S,4.4),*bl(0,14,0,15,4,15,'m_gld',4.6)]),('blf'+q,'fore'+q,(0,17,0),(158,0,0),point(17,46,4,'m_bone','n_snd',1.1))]
    done('tombdevourer27',P,2048)
rmp('n_car','2a0e04 5a200a 8a3a10 b85a1a d87c2c eca050 f8c888 fff0d0')
def rnd(cx,y,cz,w_,h,d,r,t,k=6): # a lump rolled by hand: many thin rounds, wide in the middle
    o=[]
    for i in range(k):
        u=(i+.5)/k*2-1;f=(1-abs(u)**2.6)**.5*.5+.5;o+=[*bl(cx+((i*3)%5-2)*.5,y+i*h/k,cz+((i*2)%3-1)*.5,w_*f,h/k+.1,d*f,r,t+(i-k/2)*.16,b=.24,gy=(.35,-.45),e=.2),Q(cx-w_*f*.39,y+i*h/k+.05,cz-d*f*.42,w_*f*.78,h/k,d*f*.84,r,t+(i-k/2)*.16,gy=(.35,-.45))]
    return o
def snow2(): # three lumps, a mouth where the buttons ought to be, arms of somebody's trees
    S,I,K,W='n_snw','n_ice','n_blk','z_wood';P=[('body',None,(0,0,0),(0,0,0),[*rnd(0,-2,0,78,42,70,S,4.1)]),('mid','body',(0,36,0),(-6,0,4),[*rnd(0,-4,3,60,42,46,S,4.2),Q(-23,3,-23.4,46,24,10,'pit',0),Qg(-20,6,-23.8,40,18,2,I,1),*[Q(-25+i*5.6,25-abs(i-4)*1.1,-26,6,5+i%3*1.4,9,S,5) for i in range(9)]])]
    P+=[('lip','mid',(0,3,-20),(7,0,0),[*[Q(-25+i*7.2,-5+abs(i-3)*1.5,-7,7.4,8-i%2*1.4,11,S,4.8) for i in range(7)]])]
    for i in range(7):x=-19.4+i*6.5;l=(9,16,11,20,13,17,10)[i];P+=[(f'tu{i}','mid',(x,26,-25),(-4,0,(i%3-1)*5),[Q(-2.4,-l*.55,-1.8,4.8,l*.55+1,3.6,I,5),Q(-1.2,-l,-1,2.4,l*.5,2,I,6)])]
    for i in range(6):x=-17+i*6.6;l=(8,13,7,14,8,11)[i];P+=[(f'tl{i}','lip',(x,1,-5),(4,0,(i%3-1)*-6),[Q(-2.2,-1,-1.6,4.4,l*.55+1,3.2,I,5),Q(-1.1,l*.5,-.9,2.2,l*.5,1.8,I,6)])]
    P+=[('neck','mid',(0,36,-1),(8,0,0),[*bl(0,-2,0,36,7,33,'y_red',4,b=.16),*bl(0,4,0,32,4,30,'y_red',4.8,b=.16)]),('head','neck',(0,6,-3),(8,10,-19),[*rnd(0,-1,0,40,33,38,S,4.4)])]
    P+=strip('sc1','neck',(13,1,-17),(-4,0,-6),11,46,'y_red',4,4,(5,4,-4))+strip('sc2','neck',(17,1,-14),(-4,0,-20),10,30,'y_red',3.6,4,(5,4,-4),ph=1)
    for i,(x,y,a,dr) in enumerate(((-9,17,11,15),(9,18,12.6,9),(-1,25,4.6,0),(-17,9,4,5))):P+=[(f'ey{i}','head',(x,y,-19),(0,0,(i*31)%24-12),[Q(-a/2,-a/2,-1,a,a,3,'pit',0),Q(-a/2-1,a/2-1.4,-2.4,a+2,2.6,4,S,5.4),Qg(-1.1,-1.3,-1.7,2.4,2.4,1.4,I,5),*([Q(-a*.34+j*a*.3,-a/2-dr*(1,.55,.8)[j],-.7,1.8,dr*(1,.55,.8)[j]+1,1.4,K,1.4) for j in range(3)] if dr else [])])]
    P+=hook('ns','head',(2,9.6,-18),(-118,26,0),[(12,0,0),(10,16,10),(9,-22,0),(6,-20,0)],8,1.4,'n_car',(4.4,2.4))+[('mo','head',(-1,2,-18.4),(0,0,4),[Q(-11,0,-.6,22,3.6,2,'pit',0),*[Q(-10+i*3.4,(.6,1.6,0,1.2,.4,1.4)[i],-1,2,2.6,1.6,I,6) for i in range(6)]])]
    P+=[('hat','head',(-2,33,1),(-12,0,11),[*bl(0,-2,0,47,3.4,45,K,3.6,b=.16),*bl(0,1,0,30,6,29,'y_red',4,b=.16),*bl(0,6.6,0,29,11,28,K,3.4,b=.16)]),('ht2','hat',(0,17,2),(-15,0,8),[*bl(0,-2,0,30,13,29,K,3.8,b=.16),*bl(0,10.8,0,33,3,32,K,4.6,b=.16),Q(-9,2,-15.4,7,6,1.6,'pit',0)])]
    def twig(n,par,pv,rot,segs,a):return hook(n,par,pv,rot,segs,a,1.2,W,(5,3))
    for s,q in LR:
        sg=[(20,0,0),(19,-16,26*s),(17,-26,-30*s),(13,-14,10*s)] if s>0 else [(20,0,0),(20,-4,-44*s),(17,-10,-18*s),(13,-22,12*s)];P+=twig('ar'+q,'mid',(25*s,25,-2),((-28 if s>0 else -12),0,72*s),sg,7.4);nm=[p[0] for p in P if p[0].startswith('ar'+q)]
        P+=twig('tw'+q,nm[1],(0,6,0),(0,0,-52*s),[(9,0,0),(7,0,24*s)],3.4)+twig('tv'+q,nm[2],(0,4,0),(-40,0,40*s),[(9,0,0),(6,20,0)],3)
        for i in range(5):P+=twig(f'fg{i}{q}',nm[3],(0,11,0),(-26+i%2*18,0,(i-2)*27),[(9+i%2*3,0,0),(8,-28,(i-2)*-7),(6,-26,0)],3)
        P+=strip('mt'+q,nm[2],(0,2,0),(0,0,0),8,15,'y_red',4,3,ph=s)
    for i in range(9):a=i*.698+.3;r_=33-(i%2)*2;P+=[(f'ic{i}','body',(r_*sin(a),26,-r_*.88*cos(a)),(0,float(np.degrees(-a)),0),[Q(-3,-(13+i*5%9),-2,6,14+i*5%9,4.4,I,4),Q(-1.6,-(21+i*5%9),-1.2,3.2,9,2.6,I,6)])]
    for i,(x,y,z,rt) in enumerate(((-24,13,-33,(58,0,14)),(15,7,-36,(66,0,-12)),(33,17,-20,(50,-50,0)))):P+=[(f'hn{i}','body',(x,y,z),rt,[*bl(0,-6,0,6,16,6,'n_ice',3),*bl(0,9,0,8,7,5,I,4),*[Q(-3.8+j*2.1,15,-1.2,1.7,(6,8,7,5)[j],2,I,5) for j in range(4)]])] # those who tried to get out
    done('hollowsnowman27',P,2048)
ALL.clear();ALL.update(graveking27=('7. Король могил',grave2,-26),volcanocrab27=('8. Краб-вулкан',volcano2,-32),tombdevourer27=('9. Пожиратель гробниц',tomb2,-34),hollowsnowman27=('10. Снеговик, которого никто не лепил',snow2,-24))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=min(2,len(L)),Z=1200)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
