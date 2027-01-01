"""2.5: what was chosen: the Hollow Armour with a new helm and sword, the giant in stocks, and two crabs cut out of gems."""
from lords27e import *
from lords27e import ALL
import lords27e
rmp('g_rub','16020a 2e0410 52061a 820a26 b81434 e03448 fa6c6c ffc4b8');rmp('g_rbd','0c0408 1c0812 300e1e 4a1a2e 6a2c44 904c62 b87c8c e0b8c0');rmp('g_rgl','5a0418 a00a28 e82044 ff4a5c ff8c86 ffc8b8 fff0e4 ffffff')
rmp('g_dia','0c2850 185088 2c82ba 50b0dc 86d6f2 bceefc e8fbff ffffff');rmp('g_did','081426 10264a 1c3c6e 2e5a98 4a7cba 76a4d6 aaccea e0f0fa');rmp('g_dgl','0c4ca0 1c7cdc 3cb0ff 7cd8ff b8f0ff e8fcff ffffff ffffff')
# ---- the helm: a falcon's beak, two wings of black blades swept back, red enamel between them
def falcon(A,T,G,R):
    o=[('neck','body',(0,35,-2),(6,0,0),loft([(-2,0,0,14,13),(5,0,0,11,11)],A,(3,2))),('gor','body',(0,33,0),(0,0,0),[*loft([(0,0,-1,27,23),(4,0,-1,22,19),(8,0,0,19,17)],A,(5,3)),*oct_(0,7.4,0,20,2,18,R,5,e=.5)]),
       ('head','neck',(0,4,-2),(-16,0,0),[Qg(-6,3,-9,12,8,6,G,1),*loft([(-3,0,0,14,15),(3,0,0,18,18),(11,0,.6,18,19),(17,0,1.6,15,17),(21,0,3,9,11)],A,(5.4,2.6)),
         *two_(lambda s:Q(s*3.2-3.2,13.4,-12.4,6.4,3.2,8,A,5,gy=(.6,-.9))),Q(-1.5,11,-14.6,3,11,16,R,5,gy=(.7,-.9)),Q(-.7,20,-10,1.4,3.6,18,T,6,gy=(.5,-.7))])]
    for s,q in LR:
        # two halves of the beak, meeting in front like a ship's bow
        o+=[('bk'+q,'head',(0,1,-15),(0,38*-s,0),[Q(0 if s>0 else -13,-4,0,13,11.4,2.6,A,4.6,gy=(.8,-1.1)),Q(0 if s>0 else -13,6.4,-.5,13,1.5,3.4,T,6),Q(0 if s>0 else -13,-4.8,-.4,13,1.4,3.2,R,5),*[Q(s*(3.4+j*2.6)-.5,-1.6+j*.5,-.3,1,5.6-j,1,'pit',0) for j in range(3)]]),
            ('br'+q,'head',(0,14,-12.6),(0,38*-s,10*s),[Q(0 if s>0 else -12,0,-.6,12,3.4,4,A,6,gy=(.6,-.9)),Q(0 if s>0 else -12,-.9,-1,12,1.3,3,R,5)]),('ey'+q,'head',(0,9.4,-14),(0,38*-s,9*s),[Q(0 if s>0 else -12,-1.4,.4,12,5,2,'pit',0),Qg(s*6.2-4,.3,-.2,8,2,1.2,G,4)]),
            ('ck'+q,'head',(9.2*s,-1,-1),(0,0,4*s),[Q(-1.4,-5,-7,2.8,13,13,A,4,gy=(.9,-1)),Q(-1.7,-5.6,-7.4,3.4,1.5,13.8,R,5),*oct_(0,5,0,4,4.6,4.6,T,6)])]
        for i in range(4):o+=[(f'wg{i}{q}','head',(8.6*s,7+i*2.8,1+i*1.4),(-58+i*13,0,(20+i*3)*s),[*loft([(-3,0,0,2.4,7),(9,0,0,2.2,7.6-i*.6),(18+i*3,0,1.6,1.8,5),(25+i*4,0,4,1,1.4)],A,(6,3),st=3),Q(-1.5 if s>0 else -1.1,0,-3.8,2.6,17+i*3,1.3,R,5.4,gy=(.4,-.6))])]
    return o
# ---- the sword: longer than he is, a black blade broken along a red heart
def heartblade():
    A,T,R,G='y_blk','z_iron','y_red','y_ember';L=112;st=[*loft([(-26,0,0,3.4,3.4),(12,0,0,3.8,3.8)],'z_wood',(4,2)),*[Q(-2.5,-23+i*4.4,-2.5,5,1.6,5,R if i%2 else T,5) for i in range(8)],*loft([(-34,0,0,3,3),(-30,0,0,9,9),(-25,0,0,4.6,4.6)],T,(6,3),st=1.6),Qg(-2,-31.6,-5.2,4,3.4,1.2,G,3)]
    st+=[*loft([(9,0,0,13,9),(14,0,0,17,9),(21,0,0,20,6)],A,(5.4,3),st=2),Qg(-3,11.6,-5.4,6,6,1.4,G,3),*[Q(s*(5+j*4.6)-2.6,11.6-j*.9,-3.6+j*.4,5.2,5-j*.6,7.2-j*.8,A,5-j*.3,gy=(.7,-.9)) for s in(-1,1) for j in range(4)],*two_(lambda s:Q(s*22-1.6,4,-2.4,3.2,8,4.8,T,5,gy=(.8,-.8)))]
    n=17
    for i in range(n):
        u=i/(n-1);W=(17,20,22,22.6,22,21.4,21,21.4,22,22.4,22.6,22.4,21.4,19,15,10,4.6)[i];y=19+i*L/n;h=L/n+.1;c=sin(i*1.1)*1.1;g=3.4-(i>13)*1.4
        st+=[Q(-W/2,y,-2.1,W/2-g/2+c,h,4.2,A,0,gy=(3.9+u,3.8+u),cut=12),Q(g/2+c,y,-2.1,W/2-g/2-c,h,4.2,A,0,gy=(3.9+u,3.8+u),cut=12),Qg(-g/2+c-.2,y,-1.3,g+.4,h,2.6,G,2+(i%4==1)),Q(-W/2-1.9,y+.3,-.8,2.4,h-(i in(4,9))*3.4,1.6,T,6),Q(W/2-.5,y,-.8,2.4,h-(i in(6,12))*3.4,1.6,T,6),Q(-W/2+1.6,y,-2.5,1.4,h,5,R,4),Q(W/2-3,y,-2.5,1.4,h,5,R,4)]
        if i in(2,5,8,11):st+=[Q(-5.4,y+1,-2.9,10.8,2,5.8,T,5,e=.5),Q(-3,y-.6,-2.7,6,5,5.4,A,5),Qg(-1.4,y+.8,-3.2,2.8,2.6,.8,G,4)]
    return st
def hollow2():
    A,T,G,R='y_blk','z_iron','y_ember','y_red';H=knight_(A,T,'z_iron',G,R,falcon(A,T,G,R),None,[],hold(heartblade(),(62,34,0),40),hollow=True,lean=10)
    H+=[x for i in range(6) for x in strip(f'cp{i}','body',(-14+i*5.6,32,13),(18,0,(i-2.5)*-5),7.2,64-(i*5%3)*8,R,3.6-i%2*.6,5,(5,4,-4),ph=i*.7)]+[x for i in range(5) for x in hook(f'ff{i}','body',((-20,-12,14,20,8)[i],(30,34,33,28,35)[i],7),(-44-i%2*14,0,(-26,-10,12,28,4)[i]),[(10,0,0),(9,-14,0),(8,18,0)],5,.8,G,(4,1.4),m='glow')]
    # red enamel on the edges of the plates
    for p in range(len(H)):
        if H[p][0][:2] in('la','tb','ta'):H[p]=(*H[p][:4],[{**b,'r':R} if b['r']==T else b for b in H[p][4]])
    for i in range(8):a=i*.8;H.append((f'sd{i}','body',(35*sin(a),4+i*5,-29*cos(a)),(i*41,i*67,i*29),[Q(-3-i%3,-2.4,-1.2,6+i%3*2,5,2.4,A,4,e=.6),Q(-2,-3,-1.5,4,1.2,3,R,5)]));IW.append(w(f'sd{i}',4,2.6,.05,i))
    done('hollowlord',H)
# ---- crabs cut out of gems
def gem(l,a,d,r,g=None,t=(6.4,2.6)): # a cut stone, a light side, a dark side and a fire in the middle
    o=loft([(-1,0,0,a*.7,d*.7),(l*.24,0,0,a,d),(l*.66,0,0,a*.74,d*.74),(l,0,0,a*.1,d*.1)],r,t,st=max(2,l/9),b=.26);o+=[Q(-a*.1,l*.1,-d*.53,a*.2,l*.56,1,r,7)]
    return o+([Qg(-a*.16,l*.05,-d*.56 if 0 else -d*.4,a*.32,l*.5,d*.8,g,2)] if g else [])
def legs_(P,D_,R,G,n,R0,kind):
    for s,q in LR:
        for i in range(n):
            yaw=(34,10,-16,-42)[i] if n==4 else (26,-6,-38)[i];k=i*2+(s<0);c=f'leg{k}';P+=[(c,'body',((R0-abs(i-1.5)*2)*s,0,-13+i*(10 if n==4 else 13)),(0,yaw*s,0),[])]
            if kind=='blade':P+=[(c+'t',c,(0,0,0),(0,0,44*s),[*loft([(-3,0,0,8,9),(8,0,0,9,11),(27,0,0,6,7)],D_,(5.4,2.6),b=.28),Q(-4.9,3,-1.4,1.6,20,2.8,R,6) if s>0 else Q(3.3,3,-1.4,1.6,20,2.8,R,6)]),(f'shin{k}',c+'t',(0,26,0),(0,0,98*s),[*oct_(0,-3.6,0,9,7.4,9,R,5,e=.4),*loft([(2,0,0,4,11),(16,1.4*s,0,4,13),(32,1.6*s,0,3,8),(47,-2*s,0,1,1.4)],R,(6,3),st=3.4,b=.3)])]
            else:P+=[(c+'t',c,(0,0,0),(0,0,58*s),[*loft([(-3,0,0,11,12),(8,0,0,14,15),(25,0,0,11,12)],D_,(5.2,2.6),b=.3),*oct_(0,8,0,15,3,16,R,6)]),(f'shin{k}',c+'t',(0,25,0),(0,0,108*s),[*loft([(-5,0,0,10,10),(1,0,0,16,16),(7,0,0,12,12)],R,(6.4,4),b=.3),*loft([(5,0,0,10,10),(20,0,0,13,13),(33,0,0,9,9),(41,0,0,3,3)],D_,(4,5),b=.3),Qg(-5.6,16,-5.6 if 0 else -6.8,11.2,1.8,13.6,G,2)])]
            IW.append(w(c+'t',2,1.6*s,.05,i))
def face_crab(P,D_,R,G,W):
    for s,q in LR:
        for j in range(2):P+=[(f'ey{j}{q}','body',((5+j*6)*s,7,-25),(38-j*8,0,(8+j*16)*s),[*loft([(0,0,0,3.6,3.6),(8-j*2,0,0,2.8,2.8)],D_,(5,3)),*loft([(7-j*2,0,0,3,3),(10-j*2,0,0,6,6),(14-j*2,0,0,2,2)],R,(6.4,4),st=1.6),Qg(-1.8,9.6-j*2,-3.6,3.6,1.3,1,G,3)])];IW.append(w(f'ey{j}{q}',2,5,.06,j+s))
        for i in range(3):P+=hook(f'mp{i}{q}','body',((3+i*4)*s,-5,-25),(168,0,-6*s),[(7,0,0),(6,-24,0),(5,-22,0)],3.2,1,R,(6,3))
# the Ruby Rose: its shell opens in petals, its arms are two scythes
def rose():
    D_,R,G='g_rbd','g_rub','g_rgl';P=[('body',None,(0,27,0),(6,0,0),[*loft([(-9,0,0,40,34),(-3,0,0,60,48),(3,0,0,66,52),(9,0,0,52,42)],D_,(4.6,1.4),b=.27,cut=12),Q(-13,-6,-26,26,5,5,'pit',0),Qg(-9,-5,-25,18,3,3,G,2)])]
    for i in range(12):a=i/12*6.283+.26;P+=[(f'rp{i}','body',(31*sin(a),1,-24*cos(a)),(0,float(np.degrees(-a)),0),[]),(f'rq{i}',f'rp{i}',(0,0,0),(58,0,0),loft([(-3,0,0,15,5),(6,0,0,17,5),(13,0,0,9,4),(18,0,0,2,2)],D_ if i%2 else R,(5.4,2.6),st=3,b=.3))]
    def leaf(c,par,at,rot,L,W,t,d=3.2): # a flat crystal blade: a lit half, a dark half, a bright edge; its glow lies at the root
        o=[];pf=((0,.42),(.12,.62),(.3,.92),(.46,1),(.62,.92),(.76,.72),(.88,.42),(.96,.17),(1,.05));k=14
        for m in range(k):
            u=(m+.5)/k;hw=W/2*float(np.interp(u,[a for a,_ in pf],[b for _,b in pf]));y=L*m/k;h=L/k+.1;a_=t-1.9+u*3.1;b_=a_-2.1
            o+=[Q(-hw,y,0,hw+.1,h,d,R,0,gy=(a_+.16,a_)),Q(0,y,.01,hw,h,d-.02,R,0,gy=(b_+.16,b_)),Q(-hw-.7,y,-.5,1.5,h,d+1,R,min(7,a_+2.4)),Q(hw-.8,y,-.5,1.5,h,d+1,R,min(6.4,b_+2.6))]
        return [(c,par,at,rot,o+[Q(-.6,L*.1,-.9,1.2,L*.84,1.4,R,6.4),Qg(-W*.16,0,-.8,W*.32,L*.26,1.2,G,1)])]
    for r_,(n,R0,y,tl,L,W,t) in enumerate(((9,27,4,80,40,24,3.4),(8,22,8,60,47,25,3.9),(7,16,11,42,50,23,4.3),(5,10,13,25,52,20,4.7),(3,4.6,14,9,50,15,5.2))):
        for i in range(n):
            a=(i+.5*(r_%2))/n*6.283+r_*.3;c=f'pt{r_}_{i}'
            if cos(a)>(.55,.8,2,2,2)[r_]:continue # the face looks out from under it
            P+=[(c,'body',(R0*sin(a),y,2-R0*.86*cos(a)),(0,float(np.degrees(-a)),0),[])]+leaf(c+'a',c,(0,0,0),(tl+5*sin(i*2.3),0,5*sin(i*1.9)),L*(1+.09*sin(i*2.7+r_)),W,t);IW.append(w(c+'a',0,1.2,.04,r_*.8+a))
    P+=[('core','body',(0,20,2),(0,0,0),loft([(0,0,0,15,15),(20,0,0,11,11),(30,0,0,3,3)],G,(3,1),m='glow',st=5))]
    legs_(P,D_,R,G,4,29,'blade');face_crab(P,D_,R,G,30)
    for s,q in LR:
        P+=[('arm'+q,'body',(25*s,3,-17),(0,20*s,0),[]),('ar1'+q,'arm'+q,(0,0,0),(0,0,50*s),[*loft([(-4,0,0,11,11),(8,0,0,13,13),(26,0,0,9,10)],D_,(5.2,2.6),b=.3),*oct_(0,7,0,14,3,14,R,6)]),('fore'+q,'ar1'+q,(0,25,0),(64,0,-26*s),[*loft([(-5,0,0,12,12),(2,0,0,14,15),(20,0,0,11,14),(31,0,0,9,11)],D_,(5.4,2.8),b=.3),*[Q(-1.2,2+i*6,-9.4,2.4,4,3,R,6) for i in range(4)]])]+[x for i in range(3) for x in [(f'fs{i}{q}','fore'+q,(0,3+i*8,6),(-72+i*6,0,0),gem(15-i*2,6,6,R))]]
        # a scythe: four pieces, each thinner, bent down and in
        pr_='fore'+q
        for i,(l,a0,a1,bn) in enumerate(((20,13,17,70),(21,17,15,24),(20,15,10,24),(18,10,2.4,22))):
            c=f'sy{i}{q}';P.append((c,pr_,(0,30 if i==0 else (20,21,20)[i-1]-1.5,0),(bn,0,(8 if i==0 else 0)*s),[*loft([(-2,0,0,4.6-i*.6,a0),(l,0,0,4-i*.7,a1)],R,(5.4+i*.4,3.8+i*.4),st=3.4,b=.3),*[Q(-.8,j*3.3,-(a0+(a1-a0)*j*3.3/l)/2*-1 - .6 if 0 else (a0+(a1-a0)*j*3.3/l)/2-1.4,1.6,3.4,3.2,R,7) for j in range(int(l//3.3))],Qg(-2.7+i*.3,1,-1.4,5.4-i*.6,l-4,2.6,G,2)]));pr_=c
        IW.append(w('sy0'+q,0,4,.045,s))
    done('rubyrose',P)
# the Great Diamond: one stone bigger than a house, and the crab that holds it up
def diamond():
    D_,R,G='g_did','g_dia','g_dgl';P=[('body',None,(0,31,0),(4,0,0),[*loft([(-11,0,0,44,36),(-4,0,0,66,50),(4,0,0,74,56),(10,0,0,62,48)],D_,(4.6,1.6),b=.28,cut=12),Q(-16,-7,-28,32,6,5,'pit',0),Qg(-12,-6,-27,24,3.6,3,G,1)])]
    for i in range(10):a=i/10*6.283;P+=[(f'rp{i}','body',(35*sin(a),3,-27*cos(a)),(0,float(np.degrees(-a)),0),[]),(f'rq{i}',f'rp{i}',(0,0,0),(40,0,0),loft([(-4,0,0,20,7),(8,0,0,21,6),(14,0,0,14,5)],D_,(5.6,2.8),st=3,b=.3))]
    # the stone: a deep cone below, a flat crown above, its sides turned twice so that it has sixteen faces
    def cut(n,par,at,k,tilt=(-7,12,9)):
        Rg=32*k;up,dn=18*k,31*k;ins=13*k;o=[(n,par,at,tilt,[])];lu=float(np.hypot(up,ins));ld=float(np.hypot(dn,Rg));au=float(np.degrees(np.arctan2(ins,up)));ad=float(np.degrees(np.arctan2(Rg,dn)));wg=2*Rg*float(np.tan(np.pi/8));wt=wg*(Rg-ins)/Rg
        for i in range(8):
            q=float(np.degrees(-i*.785));a=i*.785;e=f'{n}e{i}';o.append((e,n,(Rg*sin(a),dn,-Rg*cos(a)),(0,q,0),[Q(-wg/2,-1.4*k,-.6,wg,2.8*k,2.4,R,7)]))
            A_,B_=(6.4,4.4,5.4,3.4,6.0,2.8,5.0,3.8)[i],(4.6,5.8,3.6,5.2,4.0,4.8,3.2,5.6)[i]
            o+=[(f'{n}u{i}',e,(0,1.2*k,0),(-au,0,0),[z for j in range(7) for hw in((wg+(wt-wg)*(j+.5)/7)/2,) for z in(Q(-hw,lu*j/7,0,hw+.1,lu/7+.1,2.2,R,0,gy=(A_+j*.12,A_+j*.1)),Q(0,lu*j/7,0,hw,lu/7+.1,2.2,R,0,gy=(B_+j*.12,B_+j*.1)))]+[Q(-.6*k,0,-.7,1.2*k,lu,1.4,R,7)]),
                (f'{n}v{i}',e,(0,-1.2*k,0),(ad,0,0),[z for j in range(13) for hw in(wg*(1-(j+.35)/13)/2,) for z in(Q(-hw,-ld*(j+1)/13,0,hw+.1,ld/13+.1,2.2,R,0,gy=(B_-1-j*.06,B_-1-j*.07)),Q(0,-ld*(j+1)/13,0,hw,ld/13+.1,2.2,R,0,gy=(A_-2.2-j*.06,A_-2.2-j*.07)))]+[Q(-.5*k,-ld*.9,-.7,1*k,ld*.9,1.4,R,6)])]
        wt2=2*(Rg-ins);o+=[(f'{n}t{j}',n,(0,dn+up,0),(0,j*45,0),[Q(-wt2/2,-.4-j*.1,-wt/2,wt2,2,wt,R,6),Q(-wt/2,-.5-j*.1,-wt2/2,wt,2,wt2,R,5.4)]) for j in(0,1)]
        return o+[(n+'g',n,(0,dn+up+1.4,0),(0,22,0),[Qg(-6*k,0,-1.2*k,12*k,.8,2.4*k,G,4),Qg(-1.2*k,0,-6*k,2.4*k,.8,12*k,G,4),Qg(-3*k,0,-3*k,6*k,.7,6*k,G,3)])]
    P+=cut('gem','body',(0,12,3),1.3);IW.append(w('gem',4,1.6,.04))
    for i in range(6):a=i/6*6.283+.52;P+=[(f'pr{i}','body',(25*sin(a),9,3-22*cos(a)),(0,float(np.degrees(-a)),0),[])]+hook(f'pg{i}',f'pr{i}',(0,0,0),(36,0,0),[(20,0,0),(18,-16,0),(13,-52,0)],10,3,D_,(6,2.6),b=.3)
    for i in range(13):
        a=i/13*6.283;R0=50+5*sin(i*2.3);P.append((f'fl{i}','body',(R0*sin(a),44+13*sin(i*1.7),3-R0*.86*cos(a)),(i*23%50-25,i*40,i*31%60-30),gem(11+i%3*5,5+i%3*1.6,5+i%3*1.6,R)+[]));IW.extend([w(f'fl{i}',4,3,.045,i)])
    legs_(P,D_,R,G,3,31,'pillar');face_crab(P,D_,R,G,34)
    for s,q in LR: # two hammers, not two pincers: a striking head and a small jaw under it
        k=1.25 if s<0 else 1.;P+=[('arm'+q,'body',(29*s,0,-17),(0,8*s,0),[]),('ar1'+q,'arm'+q,(0,0,0),(0,0,80*s),[*loft([(-4,0,0,14*k,14*k),(16,0,0,13*k,13*k)],D_,(5,2.8),b=.3)]),('fore'+q,'arm'+q,(18*s,4,0),(0,56*s,0),[]),('fo1'+q,'fore'+q,(0,0,0),(0,0,84*s),[*loft([(-6*k,0,0,14*k,14*k),(4*k,0,0,17*k,17*k),(15*k,0,0,12*k,12*k)],D_,(5.4,2.8),b=.3),*oct_(0,2*k,0,18.4*k,3*k,18.4*k,R,6)]),
            ('claw'+q,'fore'+q,(17*s*k,1,-3),(0,26*s,0),[]),('cl1'+q,'claw'+q,(0,0,0),(0,0,88*s),[*loft([(-5*k,0,0,14*k,16*k),(5*k,0,0,26*k,30*k),(20*k,0,0,30*k,34*k),(29*k,0,0,26*k,30*k),(34*k,0,0,15*k,18*k)],D_,(5.6,2.4),b=.28,cut=12),Qg(-9*k,8*k,-17.6*k if 0 else -16*k,18*k,2*k,32*k,G,1)])]
        P+=[*cut('hm'+q,'cl1'+q,(0,20*k,0),.5*k,(0,0,0)),('jw'+q,'cl1'+q,(0,14*k,17*k if 0 else 15*k),(30,0,0),[*loft([(-4*k,0,0,11*k,9*k),(8*k,0,0,11*k,8*k),(24*k,0,-2*k,3*k,3*k)],D_,(6,3),b=.3)])]
        for i in range(3):P.append((f'hb{i}{q}','cl1'+q,(-13*k*s,(2+i*9)*k,0),(0,0,-(66-i*12)*s),gem((16-i*2)*k,8*k,8*k,R,t=(5.6,2.4))))
    done('diamondcrab',P)
ALL.clear();ALL.update(hollowlord=('1. Пустой доспех',hollow2,-24),stockgiant=('2. Великан в колодках',lords27e.g_stocks,-30),rubyrose=('3. Алый краб: Рубиновая роза',rose,-34),diamondcrab=('4. Алмазный краб',diamond,-32))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=2,Z=1000)
