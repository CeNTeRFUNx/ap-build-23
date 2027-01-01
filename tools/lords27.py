"""2.5, second drawing of the new lords. One silhouette each, three values, one light. Rules: big shapes first, trim only where a shape ends, nobody stands straight.
Turns: front is -z; what stands up leans forward with +rx and to +x with +rz; what hangs swings forward with -rx and to +x with -rz."""
import sys,beasts
from beasts23a import *
from beasts23a import MOB
from circle26 import sin,cos
def rmp(n,s):RP[n]=np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
rmp('z_bone','1a1018 3a2530 6b4a4c 9c7a66 c6a987 e2d0aa f5ecd0 ffffff');rmp('z_shro','07050d 110c1c 1e152e 2f2144 43305b 5c4673 7d668f a492b0');rmp('z_iron','0b0c12 1a1c26 2d313d 454b58 646c78 8a939c b6bfc2 e8eeee')
rmp('z_soul','0a3018 0f5a28 1c8f35 3fc84a 86f060 c4ff8a ecffc4 ffffff');rmp('z_basa','08070a 141116 221c22 332a30 483d42 635558 857573 ab9c96');rmp('z_lava','5a0a06 9c1a08 d83a0a ff6a12 ff9a24 ffca4c fff0a0 ffffff')
rmp('z_scar','04100f 08201f 0c3634 115250 1a7570 34a090 6fcfae c4f5d4');rmp('z_gold','2a1206 54280c 8a4a12 bd7a1e e2ab36 f6d364 fff0a4 ffffe6');rmp('z_wrap','2b2018 4e3d2c 7a6346 a38a64 c4ad86 ddcaa8 f0e4cc fffaf0');rmp('z_turq','043038 06606a 0a9a9c 22ccc0 6cf0da b0fff0 e4fffa ffffff')
rmp('z_flsh','1c1420 352636 523d4c 725763 92747a b2958f d0b6a8 ead8c8');rmp('z_wood','120a08 26160f 3f2718 5e3d24 805835 a27a4e c4a074 e4cca4');rmp('z_rust','180a0a 32130e 5a2414 86401e ac6434 c88c58 e0b488 f4dcc0');rmp('z_slat','0a0c12 161a24 262c3a 3a4354 535f72 748294 9caab6 d0dade');rmp('z_kint','6a3000 a85a04 e08c10 ffb828 ffd85c fff09c fffcd8 ffffff');rmp('z_root','0e0c0a 1e1a12 342c1c 4f442a 6e6140 8e815c b2a684 d4ccb0');rmp('z_moss','0a140c 14281a 20402a 33603a 50844c 7aa860 accc82 dcecb4');rmp('z_blud','14040a 2c0812 4c0e1a 761824 a42a30 cc4c46 ea8470 fcc8b4')
def Q(x,y,z,w_,h,d,r,t=4,**k):return N(x,y,z,w_,h,d,r,t,'paint',**k)
def Qg(x,y,z,w_,h,d,r,t=5):return N(x,y,z,w_,h,d,r,t,'glow')
def oct_(cx,y,cz,w_,h,d,r,t,b=.2,**k):return[Q(cx-w_/2+w_*b,y,cz-d/2,w_*(1-2*b),h,d,r,t,**k),Q(cx-w_/2,y+.04,cz-d/2+d*b,w_,h-.08,d*(1-2*b),r,t,**k)]
def loft(K_,r,t=(5,3),st=2.6,b=.2,m='paint',**k):
    """K_: (y,cx,cz,w,d) from below; t: tone at the top and at the bottom of the whole"""
    K_=np.array(K_,float);y0,y1=K_[0,0],K_[-1,0];n=max(2,int(round((y1-y0)/st)));o=[];s=np.linspace(y0,y1,n+1);tone=lambda y:t[1]+(t[0]-t[1])*(y-y0)/(y1-y0)
    for i in range(n):
        ym=(s[i]+s[i+1])/2;cx,cz,a,d=[float(np.interp(ym,K_[:,0],K_[:,j])) for j in(1,2,3,4)];h=float(s[i+1]-s[i])
        if m=='glow':o+=[N(cx-a/2,float(s[i]),cz-d/2,a,h+.05,d,r,round(tone(ym)),'glow')]
        else:o+=oct_(cx,float(s[i]),cz,a,h+.05,d,r,0,b,gy=(tone(s[i+1]),tone(s[i])),**k)
    return o
def spk(n,par,pv,rot,l,a,r,t=(6,3),bend=0,**k):return[(n,par,pv,rot,loft([(-.6,0,0,a,a),(l*.55,0,bend*.35,a*.66,a*.66),(l,0,bend,a*.16,a*.16)],r,t,st=max(1.6,l/6),**k))]
def teeth(x0,x1,y,z,h,n,down=True,a=1.3,r='z_bone',alt=.5):return[Q(x0+(x1-x0)*(i+.5)/n-a/2,y-(h*(1+alt*(i%2))) if down else y,z,a,h*(1+alt*(i%2)),a*1.1,r,6 if i%2 else 5,gy=(-.6,.6) if down else (.6,-.6)) for i in range(n)]
def strip(n,par,pv,rot,W,L,r,t=4,seg=3,curl=(3,4,-6),sw=3,ph=0,rag_=True,mk=()):
    o=[];p=par
    for j in range(seg):
        q=n+'abcde'[j];a=W*(1+.05*j);o.append((q,p,pv if j==0 else (0,-L/seg+.3,0),rot if j==0 else (curl[(j-1)%3],0,0),[N(-a/2,-L/seg,-.5,a,L/seg,1,r,max(1,t-j*.6),'paint',gy=(.6-j*.5,.1-j*.5),**({'rag':1} if rag_ and j==seg-1 else {})),*(mk if j==0 else [])]));IW.append(w(q,0,sw*(.7+.4*j),.05,ph-.9*j));p=q
    return o
def hook(n,par,pv,rot,segs,a0,a1,r,t=(6,3),**k): # a bent horn or finger: every piece turns by its own angle
    o=[];p=par;m=len(segs)
    for i,(l,bx_,bz) in enumerate(segs):
        q=f'{n}{i}' if i else n;A0=a0+(a1-a0)*i/m;A1=a0+(a1-a0)*(i+1)/m;tt=lambda u:t[1]+(t[0]-t[1])*u;o.append((q,p,pv if i==0 else (0,segs[i-1][0]-A0*.25,0),(rot[0]+bx_,rot[1],rot[2]+bz) if i==0 else (bx_,0,bz),loft([(-A0*.2,0,0,A0,A0),(l,0,0,A1,A1)],r,(tt((i+1)/m),tt(i/m)),st=2.2,**k)));p=q
    return o
def links(n,par,pv,rot,k_,s,bend=5,r='z_iron'):
    o=[]
    for i in range(k_):o.append((f'{n}{i}',par if i==0 else f'{n}{i-1}',pv if i==0 else (0,-3.8*s,0),rot if i==0 else (bend,0,0),[Q(-1.5*s,-4.8*s,-.5*s,1*s,5*s,1*s,r,5),Q(.5*s,-4.8*s,-.5*s,1*s,5*s,1*s,r,5),Q(-1.5*s,-.9*s,-.5*s,3*s,1*s,1*s,r,6),Q(-1.5*s,-4.8*s,-.5*s,3*s,1*s,1*s,r,4)] if i%2 else [Q(-.5*s,-4.8*s,-1.5*s,1*s,5*s,3*s,r,4)]));IW.append(w(f'{n}{i}',0,5,.06,i*.5))
    return o
def done(n,P,tw=1024):
    iw=list(IW);IW.clear();flat=[q for p in P for q in(p if isinstance(p,list) else [p])];seen=set()
    for q in flat:assert (q[1] is None or q[1] in seen) and q[0] not in seen,(n,q[0],q[1]);seen.add(q[0])
    MOB[n]=dict(size=(2,4),parts=flat,idle=[i for i in [w('body',4,.7,.05),w('head',1,5,.04),w('armL',0,2,.05),w('armR',0,2,.05,1),w('jaw',0,6,.07)]+iw if i[0] in seen],walk=[],clips={},tw=tw)
LR=((1,'L'),(-1,'R'))
# ---- 1. the King of Graves: no legs, a tide of shroud; a skull on a neck too long; the sword is his own tombstone
def grave():
    B='z_bone';S='z_shro';P=[('body',None,(0,52,0),(18,0,0),[*loft([(-8,0,2,13,11),(0,0,2,8,8),(12,0,3,6,7),(22,0,3,9,9)],B,(4,2)),*loft([(-4,0,1,22,18),(3,0,1,17,14)],S,(4,2)),
      *[q for s in(1,-1) for i,(y,W,D_) in enumerate(((7,10,9),(11,13,11),(15,15,12),(19,15,12),(23,13,11))) for q in(Q(s*W/2-(0 if s>0 else W/2)-(W/2 if s>0 else 0),y-3,-D_,W/2,2.4,2.2,B,4+i*.4,gy=(.8,-.8)),Q(s*W-1.2,y-1.6,-D_+.6,2.4,2.4,D_+5,B,3+i*.4,gy=(.8,-.8)),Q(s*W*.55-(0 if s>0 else W*.5),y-2.4,-D_+.3,W*.5,2.4,2.2,B,4+i*.4,gy=(.8,-.8)))],
      Qg(-4.6,5,-5,9.2,15,8,'z_soul',2),Qg(-2.4,8,-6.6,4.8,8,3,'z_soul',4),*loft([(23,0,3,30,18),(29,0,4,24,16),(32,0,4,15,13)],S,(5,3)),
      *[Q(-15+i*4.3,16.4+abs(i-3.5)*1.3,-8.6-(3.5-abs(i-3.5))*.9,4.4,9-abs(i-3.5)*.6,2.4,S,4+i%2,gy=(.9,-.9)) for i in range(8)]])]
    # the neck and the skull
    P+=[('neck','body',(0,27,-5),(74,0,0),[*[q for i in range(4) for q in(Q(-2.4,i*3.4,-2.4,4.8,2.8,4.8,B,4+i*.3,gy=(.6,-.6)),Q(-1,i*3.4+.4,2,2,2,2.8,B,5))]]),('head','neck',(0,14,0),(-84,0,-7),[*loft([(0,0,3,9,9),(3,0,2.4,13,14),(7,0,2.6,16.4,18),(12,0,3,16,18),(16,0,4,10,13)],B,(6,4),st=2.2),
      Q(-4.4,1.6,-8.4,8.8,9.4,4,B,5,gy=(.9,-.2)),*two_(lambda s:Q(s*4.7-3.1,2,-7.6,6.2,5.4,4,'pit',0)),*two_(lambda s:Q(s*6-2.4,1,-7,4.8,1.8,4,'pit',0)),Q(-1.5,.4,-9,3,8.6,3,B,6,gy=(.4,-.6)),
      *two_(lambda s:Qg(s*4.3-1.1,3.4,-8,2.2,1.5,.6,'z_soul',3)),*two_(lambda s:Q(s*4.9-3.9,7-(s*0),-9,7.8,2,3.6,B,5,gy=(.3,-.8))),*two_(lambda s:Q(s*7.4-1.4,-1,-7.4,2.8,2.6,8,B,5)),*two_(lambda s:Q(s*6.2-1,-3.4,-5,2,3.4,5,'pit',0)),
      Q(-2,-1,-8.8,4,3,1.6,'pit',0),Q(-4.4,-4.2,-8.6,8.8,3.8,8,B,5,gy=(.5,-.5)),*teeth(-4.2,4.2,-4,-8.8,3.4,7),Q(3,9,-7.6,.9,7,.9,'pit',0),Q(3.8,13,-6.8,.9,4,1,'pit',0),Q(2,11.4,-7,1.4,.9,.9,'pit',0)]),
      ('jaw','head',(0,-2.6,1.4),(26,0,5),[*two_(lambda s:Q(s*5.2-1,-4,-3,2,5.4,5,B,4)),Q(-4.4,-6,-9.4,8.8,2.8,11,B,4,gy=(.5,-.8)),Q(-2.6,-7,-9.4,5.2,2,4,B,4),*teeth(-3.9,3.9,-3.3,-9.6,2.8,6,False)])]
    # the crown was driven in, not put on
    P+=[('crown','head',(0,10.6,1.6),(-16,0,0),[*oct_(0,0,0,15.4,2.6,17.4,'z_iron',5,e=.7),*[Q(7.4*sin(a)-.7,.6,-8.6*cos(a)-.7,1.4,1.4,1.4,'z_iron',7) for a in np.arange(0,6.2,.785)]])]
    for i,(a,l) in enumerate(((0,17),(.75,11),(-.75,13),(1.5,15),(-1.5,9),(2.3,11),(-2.3,14),(3.14,12))):P+=spk(f'cr{i}','crown',(6.6*sin(a),1,-7.6*cos(a)),(13*cos(a),0,13*sin(a)),l,2.8,'z_iron',(6.6,3))
    P.append(('crx','cr0',(0,9,0),(0,0,0),[Q(-4,-1,-.8,8,2,1.6,'z_iron',6,e=.5)]))
    # shoulders: one is a beast's skull, the other only cloth
    P+=[('shR','body',(-16,26,2),(0,0,10),[*loft([(-6,0,0,17,18),(1,0,0,18,19),(6,0,0,11,13)],S,(5,3)),]),('bsk','shR',(-1,3,-4),(16,20,8),[*loft([(0,0,4,13,14),(5,0,4,13,13),(9,0,5,8,9)],B,(6,4)),Q(-4.4,-2,-10,8.8,6.4,10,B,5,gy=(.8,-.8)),Q(-3,-1.4,-14,6,4.4,5,B,5,gy=(.6,-.6)),*two_(lambda s:Q(s*4.4-1.6,2.6,-5,3.2,3,4,'pit',0)),*two_(lambda s:Q(s*1.4-.8,1,-14.3,1.6,1.8,1,'pit',0)),*teeth(-3.8,3.8,-1.6,-9.4,2.4,4)]),*[q for s in(1,-1) for q in hook('bh'+('a' if s>0 else 'b'),'bsk',(5*s,7,5),(-10,0,58*s),[(8,0,0),(8,0,-26*s),(7,0,-28*s),(5,0,-12*s)],4,.9,B,(6.6,3))],
      ('shL','body',(15,26,2),(0,0,-10),[*loft([(-6,0,0,15,17),(1,0,0,16,18),(5,0,0,10,12)],S,(5,3))])]
    for s,q in LR:
        r0,r1=((-44,0,-26),(-50,0,10)) if s>0 else ((-26,0,16),(-40,0,0))
        P+=[('arm'+q,'body',(16*s,24,0),r0,[*loft([(-20,0,0,4,4),(-17,0,0,3.2,3.4),(-3,0,0,3.6,3.8),(1,0,0,6,6)],B,(5,4)),*loft([(-13,0,0,13,13),(-4,0,0,11,12),(2,0,0,12,12)],S,(4.6,2.6))]),('fore'+q,'arm'+q,(0,-20,0),r1,[Q(-2.6,-2,-2.6,5.2,4,5.4,B,5,gy=(.6,-.6)),*loft([(-21,-1.1,0,2.4,2.8),(-2,-1.5,0,2,2.4)],B,(5,4)),*loft([(-21,1.3,-.6,2,2.4),(-2,1.5,-.4,1.8,2.2)],B,(5,5))]),
           *[x for i in range(3) for x in strip(f'sl{i}{q}','fore'+q,((-4+i*4),1,2-(i==1)*-2),(34,0,(i-1)*-8),5,20+i*3,S,4,3,ph=i+s)],('hand'+q,'fore'+q,(0,-21,0),(-8 if s>0 else 6,0,0),[*oct_(0,-4.4,0,6.4,4.8,3.6,B,5,gy=(.5,-.5))])]
        for i in range(4):
            x=-2.7+i*1.8;P+=hook(f'fi{i}{q}','hand'+q,(x,-4,0),(180-(-34 if s>0 else 74),0,(x*6 if s>0 else 0)),[(6,0,0),(6,(-22 if s>0 else -80),0),(5.4,(-26 if s>0 else -40),0)],1.7,.5,B,(6.6,4.6))
        P+=hook('th'+q,'hand'+q,(-3.2*s,-2,-1),(180+30,0,-46*-s),[(4.4,0,0),(4.4,-30,0)],1.7,.6,B,(6,5))
    # the sword
    st=[*loft([(-16,0,0,2.6,2.6),(10,0,0,2.8,2.8)],'z_wood',(4,3)),*[Q(-1.9,-14+i*4,-1.9,3.8,1.4,3.8,'z_iron',4) for i in range(6)],*loft([(-20,0,0,3,3),(-18,0,0,6,6),(-15.6,0,0,4,4)],'z_iron',(6,3),st=1.6),*loft([(9,0,0,10,6),(12,0,0,26,5),(15,0,0,22,5)],'z_iron',(6,3),st=2),Qg(-1.6,10.6,-3.4,3.2,3.2,.8,'z_soul',6)]
    for i in range(13):
        y=15+i*5.2;L_=(11,11.4,11,10.2,11,11.4,10.6,11,9.4,11,9.6,7.4,4)[i];R_=(11,10.4,11,11.4,9.6,11,11,10,11,8.4,6,3.4,1)[i];st+=[Q(-L_,y,-1.6,L_+R_,5.3,3.2,'z_slat',0,gy=(3.2+i*.16,3+i*.16),cut=7),Q(-L_-1.3,y+(i%3)*.5,-.7,1.7,4.8-(i%4==2)*2,1.4,'z_slat',6),Q(R_-.4,y+(i%2)*.6,-.7,1.7,4.6-(i%3==1)*2,1.4,'z_slat',6)]
    for i,ru in enumerate(('#.#|###|#.#|#.#','.#.|###|.#.|.#.','##.|#.#|##.|#..','#.#|.#.|#.#|###','###|#..|##.|###')):st+=[Qg(-3.6+x*2.4,64-i*9.4-j*1.8,-2,2.2,1.8,4,'z_soul',5) for j,row in enumerate(ru.split('|')) for x,c in enumerate(row) if c=='#']
    P+=[('blad0','handR',(0,-5,0),(128,16,0),[]),('blade','blad0',(0,0,0),(0,62,0),st)]+links('sc','blade',(11,13,0),(-100,0,0),4,1.1)
    # the shroud: three tides of it
    for L_,(R1,R2,y,n,l,t_) in enumerate(((9,7.6,-2,11,46,2),(12,10,0,13,34,3),(13.4,11,2,9,20,4))):
        for i in range(n):a=(i+.5*L_)/n*6.283;q=f'sr{L_}_{i}';P+=[(q,'body',(R1*sin(a),y,2-R2*cos(a)),(-18+2*cos(a),float(np.degrees(-a)),0),[])]+strip(q+'s',q,(0,0,0),(-15+L_*-4,0,0),2*3.1416*R1/n*1.5,l*(1+.16*sin(i*2.6)),S,t_+(i%2)*.6,4,(-7,-5,8),3,i*.8+L_)
    for i in range(7):a=(i-3)*.42;P+=[(f'cp{i}','body',(17*sin(a),27,8+6*cos(a)),(0,float(np.degrees(a)),0),[])]+strip(f'cp{i}s',f'cp{i}',(0,0,0),(10,0,0),7.6,64*(1-.12*(i%2)),S,4-i%2,5,(5,4,-4),2.4,i*.7)
    P+=[('coff','body',(13,-2,-7),(-20,0,-8),[Q(-1,-4,-1,2,5,2,'z_iron',4)]),*links('lk','coff',(0,-3,0),(4,0,0),2,.9),('lamp','lk1',(0,-4,0),(0,0,0),[Q(-3.4,-1.4,-3.4,6.8,1.6,6.8,'z_iron',5,e=.5),Q(-3.4,-10,-3.4,6.8,1.6,6.8,'z_iron',4),*[Q(a*2.7-.5,-9,c*2.7-.5,1,8,1,'z_iron',5) for a in(-1,1) for c in(-1,1)],Qg(-2,-8.4,-2,4,6.4,4,'z_soul',5)])];done('graveking',P)
# ---- 2. the crab that carries a volcano
def volcano():
    B='z_basa';L='z_lava';P=[('body',None,(0,26,0),(4,0,0),[*loft([(-9,0,0,46,34),(-4,0,0,62,46),(3,0,0,66,50),(8,0,1,58,46)],B,(4.4,1.4)),Q(-16,-6,-25,32,6,5,'pit',0),Qg(-12,-5,-24,24,3.6,3,L,4),*teeth(-15,15,-.6,-26.4,4,9,r=B,a=2.6),*[Q(-29+i*7.4,2+(3.6-abs(i-3.6))*.5,-26.6+abs(i-3.6)*1.2,6.6,5.4,6,B,5,gy=(1,-1)) for i in range(8)]])]
    # the mountain: sides in steps, the lava has cut its own beds
    m=[];H=44
    for i in range(15):
        u=i/15;y=6+H*u;W=62*(1-u)**1.25+19;D_=50*(1-u)**1.25+17;j=sin(i*2.1)*1.4;m+=oct_(j,y,2,W,H/15+.1,D_,B,0,.2,gy=(2.4+u*2.4,2+u*2.4),cut=9)
        for a,wd in((.18,4.4),(-.75,3.4),(1.2,3),(2.6,4),(-2.2,3.6)):
            a2=a+.16*sin(i*.9+a*3);fx=abs(cos(a2));x=j+sin(a2)*W/2*(1 if abs(sin(a2))>.75 else .98);z=2-cos(a2)*D_/2*(.98);m.append(Qg(x-wd/2,y-.3,z-wd/2,wd,H/15+.8,wd,L,2+(i>6)+(i>11)))
    for ri,(y0,R1,R2,l,n_,a_,w_) in enumerate(((3,39,32,27,15,36,13),(20,28,24,23,12,29,11),(35,17,15.4,17,9,20,9))):
        for i in range(n_):a=(i+.5*ri)/n_*6.283;q=f'ba{ri}_{i}';P.append((q,'body',(R1*sin(a),y0,2-R2*cos(a)),(0,float(np.degrees(-a)),0),[]));P.append((q+'c',q,(0,0,0),(-a_+4*sin(i*2.3),0,5*sin(i*1.7)),[*loft([(-3,0,0,w_,7),(l*.8,0,0,w_*.9,6),(l+4*sin(i*3.1),0,0,w_*.5,4)],B,(5.4-.3*(i%3),1.6+ri*.5),st=4,b=.16,cut=11),*([Qg(w_*.5-.8,-2,-2.6,1.8,l*.94,3.4,L,2+ri)] if (i+ri)%2 else [])]))
    P+=[('mount','body',(0,0,0),(-4,0,0),m),('crat','mount',(0,49,2),(0,0,0),[*oct_(0,0,0,16,2,14,L,5) ,Qg(-7,-.5,-6,14,3.2,12,L,6)])]
    for i in range(11):a=i/11*6.283;P+=spk(f'rm{i}','mount',(10.6*sin(a),46,2-9.6*cos(a)),(16*cos(a),0,16*sin(a)),9+(i*5%4)*2.4,6.4,B,(5.6,3))
    for i,(x,y,z,a,b,l) in enumerate(((-26,10,-6,10,-46,22),(25,10,-2,0,46,20),(-20,17,12,-30,-30,20),(19,18,13,-34,28,18),(-15,22,-9,20,-24,15),(14,21,-12,24,22,16),(0,16,24,-52,0,20),(30,8,12,-18,58,15),(-31,8,10,-14,-60,16))):P+=spk(f'rk{i}','mount',(x,y,z),(a,0,b),l,9,B,(5.6,2.4))
    for s,q in LR:
        for j in range(2):P+=[(f'ey{j}{q}','body',((7+j*7)*s,6,-24),(34-j*8,0,(10+j*14)*s),[*loft([(0,0,0,3.6,3.6),(8-j*2,0,0,3,3)],B,(5,3)),*oct_(0,8-j*2,0,6-j,4.6-j*.6,6-j,B,5),Qg(-1.9,9-j*2,-3.6+j*.4,3.8,1.5,.9,L,3)])];IW.append(w(f'ey{j}{q}',2,5,.06,j+s))
        for i in range(3):P+=hook(f'mp{i}{q}','body',((3+i*4)*s,-4,-25),(168,0,-6*s),[(6,0,0),(6,-22,0),(4,-20,0)],2.8,1,B,(5,3))
        for i in range(3): # the legs arch high and come down as picks
            yaw=(22,-10,-40)[i];P+=[(f'leg{i*2+(s<0)}','body',(27*s,-1,-9+i*12),(0,yaw*s,-58*s),[]),]
            n=f'leg{i*2+(s<0)}';P[-1]=(n,'body',(27*s,-1,-9+i*12),(0,yaw*s,0),[]);P+=[(n+'t',n,(0,0,0),(0,0,(52)*s),loft([(-3,0,0,10,10),(10,0,0,11,11),(28,0,0,8,8)],B,(5.4,3))),(f'shin{i*2+(s<0)}',n+'t',(0,27,0),(0,0,104*s),[*loft([(-4,0,0,9.6,10),(3,0,0,9,9),(22,0,0,6,6),(44,0,0,1.6,1.6)],B,(3,5.4)),Qg(-5,-.4,-5,10,1.6,10,L,4)])]
    # the great claw and the lesser one
    for s,q in LR:
        k=1.5 if s<0 else .95;P+=[('arm'+q,'body',(25*s,0,-15),(0,(6 if s<0 else 2)*s,0),[]),('ar1'+q,'arm'+q,(0,0,0),(0,0,74*s),loft([(-4,0,0,11*k,11*k),(18,0,0,10*k,10*k)],B,(5,3))),('fore'+q,'arm'+q,(19*s,4,0),(0,(58 if s<0 else 66)*s,0),[]),('fo1'+q,'fore'+q,(0,0,0),(0,0,84*s),[*loft([(-5*k,0,0,11*k,11*k),(5*k,0,0,13*k,13*k),(14*k,0,0,10*k,10*k)],B,(5,3)),Qg(-5.6*k,-1,-5.6*k,11.2*k,1.6,11.2*k,L,4)]),
          ('claw'+q,'fore'+q,(14*s*k,0,0),(0,(-26 if s<0 else -16)*s,0),[]),('cl1'+q,'claw'+q,(0,0,0),(0,0,90*s),[*loft([(-3*k,0,0,10*k,12*k),(5*k,0,0,15*k,24*k),(13*k,0,0,15*k,27*k),(19*k,0,1*k,12*k,24*k)],B,(5,2),cut=10,st=3.4),*[Qg(a*7.8*k-.6,3*k,(-7+i*4.4)*k,1.2,9*k-i*k,1.5*k,L,3) for a in(-1,1) for i in range(3)]])]
        for f,(z,rt,ben,l,w0) in enumerate(((7,14,-17,13,13),(-8,-26,19,11.5,10.6))):
            P+=hook(f'pc{f}{q}','cl1'+q,(0,17*k,z*k),(-rt,0,0),[(l*k,0,0),(l*k,-ben,0),(l*.8*k,-ben,0)],w0*k,2.2*k,B,(5.6,2.6),cut=10)
            for h_ in range(2):P+=[(f'pt{f}{h_}{q}',f'pc{f}{h_ if h_ else ""}{q}' if 0 else (f'pc{f}{q}' if h_==0 else f'pc{f}{q}1'),(0,0,0),(0,0,0),[Q(-1.6*k,(3+i*4.4)*k,(-(w0*.42-h_*1.4) if f==0 else (w0*.42-h_*1.4)-3)*k,3.2*k,3*k,3.4*k,'z_bone',5) for i in range(2)])]
            IW.append(w(f'pc{f}{q}',0,(5,-5)[f],.05,s))
        for i in range(3 if s<0 else 2):P+=spk(f'cs{i}{q}','claw'+q,((4+i*7)*k*s,6*k,0),(0,0,(-12-i*10)*-s),(13-i*2)*k,6.4*k,B,(6,3))
    done('volcanocrab',P)
# ---- 3. the Devourer of Tombs: a beetle the size of a gate, four arms, its wing-cases ajar
def tomb():
    C='z_scar';G='z_gold';T='z_turq';W_='z_wrap';P=[('body',None,(0,54,4),(24,0,0),[*loft([(-10,0,3,17,15),(-3,0,2,21,18),(6,0,0,24,20),(14,0,-1,36,27),(24,0,0,46,31),(31,0,2,40,28),(36,0,3,24,20)],C,(4.2,1.2)),*[Q(-9+i*.6-i*1.2,-7+i*5,-10.6-i*1.6,18+i*1.2,3.6,3,C,4+i*.3,gy=(1,-1)) for i in range(4)],*[Q(-10+i*.2,-9+i*5.6,-9.4-i*1.5,20+i,2,2,W_,5-i%2,gy=(.5,-.5)) for i in(0,2)],
      *[q for i in range(9) for q in[Q(-20+i*4.6,20-(4-abs(i-4))*1.9,-17.4-(4-abs(i-4))*.5,4.2,9,2.6,G,5-i%2*.8,gy=(.9,-.9)),Q(-19+i*4.6,18.6-(4-abs(i-4))*1.9,-17.9-(4-abs(i-4))*.5,2.2,2.6,2,T if i%2 else G,5)]],*oct_(0,10,-17.5,10,10,5,G,5,e=.6),Qg(-3,12,-20.6,6,6,1.4,T,5)])]
    P+=[('neck','body',(0,31,-10),(30,0,0),[*loft([(-3,0,0,20,18),(5,0,0,15,15)],C,(4,2))]),('head','neck',(0,4,-3),(-50,0,0),[*loft([(-4,0,-3,15,14),(1,0,-3,21,20),(7,0,-2,21,20),(12,0,0,14,14)],C,(5.2,2.4)),Q(-11.4,4.4,-15,22.8,3.6,8,C,6,gy=(.8,-.8)),*two_(lambda s:Q(s*6-4.2,.2,-13.4,8.4,4,3,C,1)),*two_(lambda s:Qg(s*5.8-2.6,1.3,-14,5.2,1.3,.9,T,3)),*two_(lambda s:Qg(s*9-.9,-2,-12.8,1.6,1,.9,T,3)),Q(-5,-7,-11,10,6,4,'pit',0),*[Q(-4.4+i*2.3,-6.4-(i%2),-12,1.6,4.4,2,C,5) for i in range(4)],Q(-10.6,7.8,-13,21.2,1.6,6,G,5,e=.5)])]
    P+=hook('hn','head',(0,10,-9),(34,0,0),[(13,0,0),(13,-20,0),(11,-24,0),(8,-18,0)],8,2.2,C,(6.8,3));P+=[x for s,q in LR for x in hook('hf'+q,'hn2',(1.6*s,7,0),(4,0,40*s),[(9,0,0),(7,0,-22*s)],3.6,.9,C,(7,5))]
    for s,q in LR:
        P+=hook('md'+q,'head',(6*s,-4,-11),(112,0,26*s),[(9,0,0),(8,0,-34*s),(7,0,-38*s)],5,1.2,C,(6.6,3.4));IW.append(w('md'+q,2,7*s,.09))
        P+=hook('an'+q,'head',(9*s,9,-10),(30,0,52*s),[(10,0,0),(9,0,-10*s),(8,10,20*s)],1.5,.7,C,(6,4))
        # a wing-case: a curved shield, and torn film under it
        P+=[('wing'+q,'body',(10*s,33,10),(0,0,0),[]),('wi1'+q,'wing'+q,(0,0,0),(26,24*-s*-1,-19*s),[*loft([(-62,3*s,3,5,3),(-50,4*s,2,15,5),(-30,5*s,1,22,7),(-10,4*s,0,21,8),(2,2*s,0,14,7)],C,(5.6,2.4)),*[Q(s*(1+i*5)-.8,-50+i*4,4.4-i*.3,1.6,46-i*4,1.4,G,4.6,gy=(.8,-1.6)) for i in range(3)]]),('wi2'+q,'wing'+q,(3*s,-4,-3),(18,0,-36*s),[N(-9,-58,0,18,58,.8,T,2,'paint',gy=(1.4,-1),holes=.75),*[Q(-8+i*5,-57,-.5,1,57,1.6,C,5) for i in range(4)]])];IW.append(w('wi2'+q,2,4,.3,s))
        P+=[('sh'+q,'body',(23*s,28,0),(0,0,-6*s),[*loft([(-9,0,0,20,22),(-2,1*s,0,24,26),(5,0,0,20,22),(10,0,0,10,12)],C,(5,2)),*oct_(0,-10,0,22,2.4,24,G,5,e=.6)])]+hook('ss'+q,'sh'+q,(3*s,7,0),(0,0,26*s),[(9,0,0),(8,0,22*s)],6,1.4,C,(7,4))+hook('st'+q,'sh'+q,(9*s,2,0),(0,0,64*s),[(8,0,0),(6,0,14*s)],5,1.2,C,(7,4))
        r0,r1=((-36,0,-24),(-48,0,0)) if s>0 else ((-58,0,26),(-34,0,0))
        P+=[('arm'+q,'body',(25*s,24,0),r0,[*loft([(-24,0,0,8,8),(-14,0,0,11,12),(-4,0,0,12,13),(2,0,0,10,10)],C,(4.4,2.6))]),('fore'+q,'arm'+q,(0,-23,0),r1,[*loft([(-27,0,0,9,9),(-20,0,0,12,12),(-8,0,0,17,16),(0,0,0,13,13),(4,0,1,8,8)],C,(5.6,2.6)),*oct_(0,-25,0,12,5,12,W_,4,gy=(.5,-.6)),*oct_(0,-6,0,18.4,2.4,17.4,G,5,e=.5)]),*[x for i in range(3) for x in hook(f'sp{i}{q}','fore'+q,(0,-4-i*6,7),(-112,0,0),[(7,0,0),(5,24,0)],4,1,C,(7,4))],('hand'+q,'fore'+q,(0,-27,0),(0,0,0),[*oct_(0,-7,0,11,8,9,C,4,gy=(.5,-.8))])]
        for i in range(3):P+=hook(f'fi{i}{q}','hand'+q,(-3.8+i*3.8,-6,-1),(180-(-30 if s>0 else 70),0,(i-1)*(14 if s>0 else 0)),[(8,0,0),(8,-30 if s>0 else -76,0),(6,-26 if s>0 else -40,0)],3.4,.9,C,(6.8,3.6))
        # the lesser pair holds the jar
        P+=[('armb'+q,'body',(15*s,11,-10),(-64,0,-18*s),loft([(-15,0,0,4,4),(-4,0,0,5.6,6),(2,0,0,5,5)],C,(4.6,3))),('foreb'+q,'armb'+q,(0,-15,0),(-58,0,40*s),loft([(-14,0,0,3,3),(-4,0,0,5,5),(2,0,0,4.4,4.4)],C,(5.4,3.4)))]
        P+=[x for i in range(2) for x in strip(f'bd{i}{q}','fore'+q,(-3+i*6,-25,3),(20,0,(i*2-1)*-9),3.6,20+i*7,W_,5,3,ph=i+s)]
        # legs bend back like a beast's
        P+=[(f'leg{int(s<0)}',None,(14*s,52,5),(-48,8*-s,-14*s),loft([(-27,0,0,9,10),(-12,0,0,15,17),(0,0,0,17,19),(4,0,0,12,12)],C,(4.6,2.4))),(f'shin{int(s<0)}',f'leg{int(s<0)}',(0,-26,0),(86,0,6*s),[*loft([(-24,0,0,6,6),(-10,0,0,9,9),(0,0,0,13,13),(4,0,0,9,9)],C,(5.4,2.6)),*oct_(0,-20,0,8.6,8,8.6,W_,4,gy=(.6,-.6))]),(f'paw{int(s<0)}',f'shin{int(s<0)}',(0,-23,0),(-44,0,2*s),[*loft([(-11.4,0,0,8,8),(1,0,0,7,7)],C,(4,2))])]+[x for i in range(3) for x in hook(f'to{i}{int(s<0)}',f'paw{int(s<0)}',((i-1)*3.4,-8.6,-2),(84,(1-i)*20,0),[(9,0,0),(7,24,0)],5,1.4,C,(6.4,3))]+hook(f'hl{int(s<0)}',f'paw{int(s<0)}',(0,-8,3),(-96,0,0),[(6,0,0)],4,1,C,(5.2,2.4))
    P+=[('jar','body',(0,-1,-25),(-34,0,0),[*loft([(-9,0,0,7,7),(-4,0,0,13,13),(3,0,0,13,13),(6,0,0,8,8)],G,(5.4,2.4)),*[Qg(a*6.2-.8,-4,c*6.2-.8 if 1 else 0,1.6,6,1.6,T,5) for a in(-1,1) for c in(-1,1)],Qg(-3,5.6,-3,6,3,6,T,5),*oct_(0,8,0,9,1.8,9,G,5)])]
    kh=[*loft([(-13,0,0,3.4,3.4),(13,0,0,3.4,3.4)],'z_wood',(4,3)),*[Q(-2.3,-11+i*5,-2.3,4.6,1.8,4.6,G,5) for i in range(5)],*loft([(-18,0,0,3,3),(-15,0,0,7,7),(-12,0,0,4,4)],G,(6,3)),*loft([(12,0,0,6,10),(16,0,0,7,12)],G,(6,4))]
    for i in range(16):u=i/15;y=16+u*52;z=-2+30*(u*(1-u))*-1.5*(u>.2)+u*u*16-2;W2=9+10*sin(min(1,u*1.15)*3.1);kh+=[Q(-1.5,y,z-W2/2,3,3.6,W2*.72,C,0,gy=(3+u*2,2.8+u*2)),Q(-.9,y,z-W2/2-2.6,1.8,3.6,3.2,G,6)]+([Qg(-1.9,y,z-W2*.1,3.8,3.6,1.6,T,5)] if 1<i<14 else [])
    P+=[('blade','handR',(0,-4,-1),(104,0,-4),kh)]
    P+=[x for i in range(7) for x in strip(f'kt{i}','body',(12*sin((i-3)*.5),-7,-10*cos((i-3)*.5)),(-46,float(np.degrees(-(i-3)*.5)),0),6.4,26-abs(i-3)*2,W_,4+i%2,3,ph=i*.6)];done('tombdevourer',P)
ALL=dict(graveking=('Король могил',grave,-30),volcanocrab=('Краб-вулкан',volcano,-34),tombdevourer=('Пожиратель гробниц',tomb,-36))
def man(n='man27'): # a player, for the scale
    c=lambda *a:N(*a,'z_slat',4,'paint',gy=(.5,-.5));MOB[n]=dict(size=(1,1),parts=[('b',None,(0,0,0),(0,0,0),[c(-4,24,-4,8,8,8),c(-4,12,-2,8,12,4),c(-8,12,-2,4,12,4),c(4,12,-2,4,12,4),c(-4,0,-2,4,12,4),c(0,0,-2,4,12,4)])],idle=[],walk=[],clips={},tw=64)
def sheet(names,out,Z=1100,cols=2,scale=1.):
    from PIL import Image,ImageDraw,ImageFont
    import subprocess
    beasts.A_='/tmp/prev/';F=ImageFont.truetype(subprocess.run(['fc-match','-f','%{file}','DejaVu Sans:bold'],capture_output=True,text=True).stdout,36);rows=-(-len(names)//cols);bh=Z+60;man()
    yy,xx=np.mgrid[0:bh,0:Z];g=np.clip(1-np.hypot((xx-Z/2)/(Z*.62),(yy-bh*.45)/(bh*.62)),0,1)[...,None];bg=(np.array([22,24,32])+np.array([62,70,84])*g).astype(np.uint8);S=Image.new('RGB',(Z*cols,bh*rows))
    for i,n in enumerate(names):
        x,y=i%cols*Z,i//cols*bh;S.paste(Image.fromarray(bg),(x,y));q=beasts.preview(n,Z,yaw=ALL[n][2]);P,_=beasts.build(n);a=np.asarray(q)[...,3]>0;r_=np.where(a.any(1))[0];c_=np.where(a.any(0))[0]
        k=beasts.LASTK if hasattr(beasts,'LASTK') else None;S.paste(q,(x,y+54),q)
        if k:m=beasts.preview('man27',400,yaw=ALL[n][2],k=k/scale);b=np.asarray(m)[...,3]>0;mr=np.where(b.any(1))[0][-1];S.paste(m,(x+Z-290,y+54+r_[-1]-mr),m);print(n,'blocks high',round((r_[-1]-r_[0])/k*scale/16,1))
        ImageDraw.Draw(S).text((x+Z/2,y+32),ALL[n][0],font=F,fill=(240,240,235),anchor='mm')
    S.save(out,quality=90)
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1])
