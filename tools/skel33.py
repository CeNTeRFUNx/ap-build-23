"""2.5: the mutant skeleton: a bent giant of bare bone who draws a bow made of his own kind."""
from convict31 import *
from convict31 import ALL
rmp('s_b','1a1816 34302c 57514a 7d766b a39c8e c4beae e0dccd f8f6ec');rmp('s_d','0e0c0c 1e1b1a 353029 504940 6e665a 8e8676 aea694 d0cab8');rmp('s_f','041226 08305a 0e5c96 1c94cc 48c8ee 8ce8fa c8f8ff ffffff');rmp('s_l','120a08 24140e 3a2216 543220 70462e 8e6042 b08462 d6b494')
W,K,FL,LE='s_b','s_d','s_f','s_l'
def seg(n,par,a,b,w_,d,r=W,t=4.6,up=(0,1,0),over=1.5): # a bone between two points of its parent
    a,b=np.array(a,float),np.array(b,float);v=b-a;l=float(np.linalg.norm(v));X=v/l*[1,-1,1];Y=np.array(up,float)*[1,-1,1];Y=-Y;Y-=X*(X@Y);Y/=np.linalg.norm(Y);N=np.column_stack([X,Y,np.cross(X,Y)])
    return(n,par,tuple((a+b)/2),turn(N),[blk(-l/2-over,-w_/2,-d/2,l+2*over,w_,d,r,t)])
def path(n,par,pts,ws,r=W,t=4.6,up=(0,1,0),flat=1.):return[seg(f'{n}{i}',par,pts[i],pts[i+1],ws[i],ws[i]*flat,r,t,up) for i in range(len(pts)-1)]
def long_(l,a,r=W,t=4.5):return[*bl(0,-l,0,a*.66,l,a*.66,r,t,b=.2),*bl(0,-a*.5,0,a*1.15,a*.72,a*1.1,r,t+.4,b=.22),*bl(0,-a*1.1,0,a*.86,a*.7,a*.84,r,t,b=.2),*[blk(s*a*.34-a*.34,-l-a*.24,-a*.5,a*.68,a*.66,a,r,t+.5) for s in(-1,1)],*bl(0,-l+a*.3,0,a*.9,a*.5,a*.86,r,t,b=.2)]
def skeleton():
    b=lambda *a,**k:blk(*a[:6],W,*a[6:],**k);o=lambda cx,y,cz,w_,h,d,t=4.6,bb=.18,r=W:bl(cx,y,cz,w_,h,d,r,t,b=bb)
    P=[('body',None,(0,68,10),(4,-14,0),[*o(0,-5,4,20,13,15,4.3),*o(0,-11,5,12,8,10,4),*[z for s in(-1,1) for z in(b(s*16-8,-3,-7,16,7,18,4.7),b(s*22-6,1,-9,12,9,20,5),b(s*25-4,8,-7,8,5,17,5.5),b(s*12-4,-12,-9,8,10,8,4.2))],*o(0,-13,-7,18,6,6,4.5)])]
    # the small of the back is bare spine: nothing there but vertebrae
    vt=lambda i,w_:[*o(0,0,0,w_,5.4,w_*.9,4.8,.2),*o(0,-1.6,0,w_*.7,2,w_*.66,3.2,.2),*[b(s*w_*.62-3,1,1,6,3,4,4.6) for s in(-1,1)],b(-1.8,1,w_*.4,3.6,3.4,9,5.2)]
    for i in range(4):P+=[(f'lu{i}','body' if i==0 else f'lu{i-1}',(0,8,4) if i==0 else (0,7.2,0),((2,5,5,5)[i],0,0),vt(i,13-i*.4))]
    P+=[('chest','lu3',(0,7,0),(7,4,0),[*o(0,0,0,13,40,11,4.2)])]
    for i in range(6):P+=[(f'sp{i}','chest',(0,2+i*6.6,5),(-34,0,(i%2-.5)*8),[b(-2.4,-2,0,4.8,5,8+i*1.3,4.9),b(-1.4,-1,7+i*1.3,2.8,3,6,5.9)])]
    # eight pairs of ribs, round the barrel from the spine to the breastbone; two are snapped
    for s,q in LR:
        for j in range(8):
            y=37-j*5.6;R=(20,27,31,33,33,31,28,23)[j];Z=(17,22,25,27,27,26,24,20)[j];n=7 if j<6 else 5;n-=2*((s,j) in((1,4),(-1,2)))
            pts=[(s*R*sin(a),y+3-(k**1.25)*1.15,-Z*.82-Z*cos(a)*-1.02) for k in range(n+1) for a in(.16+k*.405,)]
            P+=path(f'ri{j}{q}','chest',pts,[6.2,6.6,6.4,6,5.6,5,4.6][:n],W if j%3 else 's_b',5-j*.12,flat=.7)
    P+=[('st','chest',(0,8,-44),(6,0,0),[b(-4,8,-2,8,12,4.4,5.2),b(-6,18,-2.4,12,7,5,5.5),b(-2.4,2,-1.6,4.8,8,3.4,4.8)])]
    # a cold fire where the heart was
    P+=[('soul','chest',(0,12,-22),(0,20,0),[Qg(-7,0,-7,14,13,14,FL,2.4),Qg(-5,12,-5,10,8,10,FL,3.4),Qg(-2.6,19,-2.6,5.2,7,5.2,FL,4.6),Qg(-4.6,3,-8,9.2,8,16,FL,5),Qg(-3,5,-10,6,9,20,FL,6.4)])]
    for s,q in LR:P+=path('co'+q,'chest',[(4*s,31,-41),(18*s,36,-38),(33*s,39,-21),(40*s,40,-8)],[6,6,7],W,5.4,flat=.9)+[('sb'+q,'chest',(23*s,20,7),(8,16*s,-9*s),[b(-11,-6,-2,22,24,4.4,4.6),b(-7,-16,-1.6,13,11,3.8,4.2),b(-12,12,0,26,4.6,7,5.5)]),('sh'+q,'chest',(41*s,38,-6),(0,0,-8*s),[*o(0,-6,0,19,13,19,4.7,.2),*o(0,6,0,13,4,13,5.4,.2)])]
    P+=spk('ss0','shR',(-4,7,0),(-8,0,24),20,7,W,(6.4,4.6))+spk('ss1','shR',(3,7,3),(-20,0,2),14,5,W,(6.4,4.6))
    # neck and the square skull everyone knows
    for i in range(3):P+=[(f'ne{i}' if i<2 else 'neck','chest' if i==0 else f'ne{i-1}',(0,40,-5) if i==0 else (0,7.6,-1),((36,4,-8)[i],0,0),vt(i,12-i))]
    tooth=lambda x,y,z,w_,h:Q(x-w_/2,y,z,w_,h,3,W,6)
    P+=[('head','neck',(0,8,-5),(-62,-6,-8),[*o(0,2,2,34,19,32,4.7,.1),*o(0,20,3,28,5,27,5.3,.16),b(-17.6,12.4,-16.6,16.4,5,8,5.7),b(1.2,12.4,-16.6,16.4,5,8,5.7),b(-2.6,3,-16,5.2,11,5,4.9),Q(-2.8,1,-16.4,2.4,5,2,'pit',0),Q(.4,1,-16.4,2.4,5,2,'pit',0),*[b(s*12.6-5,-1.6,-16.2,10,5,13,5.3) for s in(-1,1)],b(-10,-4.6,-15.4,20,6,13,4.7),*[tooth(-8.4+i*3.36,-9.4-(i in(1,4))*3.2,-15.8,2.7,5.2+(i in(1,4))*3.2) for i in range(6)],*[Q(x,y,-15,w_,h,1.4,'pit',0) for x,y,w_,h in((6,18,1.6,4),(7.4,21,1.6,3.4))]]),
        ('jaw','head',(0,-1,4),(30,0,5),[*[b(s*13.4-2,-9,-12,4,13,11,4.4) for s in(-1,1)],*[b(s*12-2,-10,-19,4,6,14,4.7) for s in(-1,1)],b(-13,-11,-21.6,26,7,6,5),b(-6,-13,-21,12,4,6,4.6),*[tooth(-9+i*3.6,-4.4,-21.4,2.8,(6.4,4.4,5,3.4,5,6.4)[i]) for i in range(6)]])]
    for s,q in LR:P+=sock(s,8.2,8,-14.4,11,8.4,-12,FL)
    # arms: one bone above, two below
    for s,q in LR:P+=[('arm'+q,'sh'+q,(2*s,-2,0),(0,0,0),long_(43,18)),('fore'+q,'arm'+q,(0,-45,0),(0,0,0),[*o(-4.4,-40,0,8.4,40,9.4,4.6),*o(5,-39,1,6.4,38,7.4,4,r=K),*o(0,-5,0,18,9,16,5),*o(0,-42,0,16,7,13,4.9),b(-4,-3,7,8,9,6,5)]),('br'+q,'fore'+q,(0,-31,0),(0,0,0),[*bl(0,0,0,20,17,19,LE,4,b=.18),*[z for y in(1,13) for z in bl(0,y,0,21.4,2.6,20.4,LE,5.6,b=.18)]])]
    fist=lambda s:[*o(0,-10,1,12,14,12,4.4),*[z for i in range(4) for z in(b(-5.4,-12+i*4.1,-9,11,3.4,5,5),b(-5.4*s-2,-12+i*4.1,-7,4,3.4,11,4.6))],b(3*s-2,0,-9,4,4,9,5.2)]
    for s,q in LR:P+=[('hand'+q,'fore'+q,(0,-43,0),(0,0,0),fist(s))]
    # stance of an archer: one foot far forward
    for n,s,lr,sr,pr in((0,1,(-34,-10,-10),(26,0,0),(0,0,10)),(1,-1,(16,24,16),(20,0,0),(-44,0,-16))):
        P+=[(f'leg{n}','body',(18*s,-6,0),lr,long_(40,20)),(f'shin{n}',f'leg{n}',(0,-42,0),sr,[*o(-1.4*s,-36,-1,11,36,11,4.6),*o(8*s,-35,3,5.6,33,6,4,r=K),*o(0,-6,0,21,9,18,5),*o(0,-4,-7,9,9,5,5.6,.24),*o(0,-37,0,13,6,12,4.8)]),
            (f'paw{n}',f'shin{n}',(0,-37,0),pr,[*o(0,-6,1,13,7,15,4.6),b(-3.4,-6,6,6.8,6,8,5),*[z for i in range(4) for z in(b(-8.6+i*4.5,-6,-13,3.6,4.4,10,4.8),b(-8.4+i*4.5,-6.4,-20,3.2,3.6,7,5.2),Q(-7.8+i*4.5,-6.4,-24,2,2.6,4.4,K,3.4))]])]
    # rags round the hips, quiver on the back
    for i,(x,z,l,ry_) in enumerate(((-9,-12,26,6),(5,-12,34,-6),(21,-6,22,-50),(-22,-4,24,46),(8,14,30,184),(-9,14,24,176))):P+=[(f'rg{i}','body',(x,0,z),(-3,ry_,(i%3-1)*5),[blk(-6.5,-l*.6,-1.4,13,l*.6,2.8,LE,3.6),blk(-5,-l*.86,-1.2,7,l*.3,2.4,LE,3),blk(0,-l,-1,4,l*.42,2,LE,2.6)])]
    P+=[('belt','body',(0,0,2),(0,0,0),[*bl(0,-1,0,48,5.6,32,LE,4.8,b=.18)]),('qv','chest',(-14,8,17),(-10,0,24),[*bl(0,-14,0,17,44,15,LE,3.6,b=.18),*[z for y in(-14,8,26) for z in bl(0,y,0,18.6,3.6,16.6,LE,5.4,b=.18)]])]
    for i,(x,z,h) in enumerate(((-4,-3,20),(1,3,27),(4,-2,17))):P+=[(f'qa{i}','qv',(x,28,z),(i*5-4,i*30,(1-i)*7),[b(-1.2,0,-1.2,2.4,h,2.4,5),*[z_ for a in(0,1) for z_ in(blk(-4.4 if a else -.5,h-12,-.5 if a else -4.4,8.8 if a else 1,11,1 if a else 8.8,K,5),)]])]
    # the draw
    A,B_=dn(70,112,-82),dn(-10,109,-48);f=(A-B_)/np.linalg.norm(A-B_)
    for q in 'LR':print(q,fk(P,'arm'+q)[1])
    reach(P,'L',A,np.array([-80,0,-20,-15,0.]));reach(P,'R',B_,np.array([10,0,60,-110,-40.]))
    Y=np.array([.12,1,0.]);Y-=f*(Y@f);Y/=np.linalg.norm(Y);N=np.column_stack([np.cross(Y,-f),Y,-f])
    for q in 'LR':M,_=fk(P,'fore'+q);setrot(P,'hand'+q,turn(M.T@N))
    for q,T_ in(('L',A),('R',B_)):print(q,fk(P,'hand'+q)[1]-T_)
    D=float(np.linalg.norm(fk(P,'handR')[1]-fk(P,'handL')[1]))
    P+=[('bow','handL',(0,-5,-3),(0,0,0),[*bl(0,-14,0,9,28,9,K,4.6,b=.2),*[z for y in(-11,-4,3,10) for z in bl(0,y,0,10.4,2.6,10.4,LE,5,b=.2)]])]
    for s in(-1,1):
        q='ud'[s<0];L_=[(0,s*y,z) for y,z in((12,0),(28,-9),(46,-11),(62,-3),(75,12),(84,30))];P+=path('bw'+q,'bow',L_,[10.5,9.6,8.4,7,5],W,5,up=(0,0,1))+[(f'bk{q}{i}','bow',(0,s*y,z),(0,0,0),[*bl(0,-3.6,0,11-i,7.2,13-i*1.4,W,5.2,b=.2)]) for i,(y,z) in enumerate(((28,-9),(46,-11),(62,-3)))]
        for i,(y,z,rx_) in enumerate(((28,-15,-70),(46,-17,-90),(62,-9,-112))):P+=spk(f'bs{q}{i}','bow',(0,s*y,z),(rx_ if s>0 else -180-rx_,0,0),15-i*2,5.6,W,(6.6,4.4))
        P+=[seg('sg'+q,'bow',(0,s*77,16),(0,0,D-1),1.6,1.6,FL,6.4,up=(1,0,0))]
    for s in(-1,1):P+=spk('bt'+'ud'[s<0],'bow',(0,s*83,29),(62 if s>0 else 118,0,0),20,6.4,W,(5,6.8))
    # the arrow is a thigh bone with a splinter for a head
    P+=[('shot','bow',(0,0,0),(0,0,0),[b(-2,-2,-24,4,4,D+22,5),b(-3.4,-3.4,-30,6.8,6.8,8,5.4),b(-5,-1.4,-40,10,2.8,12,5.9),b(-3,-1.2,-50,6,2.4,11,6.4),b(-1.3,-1,-58,2.6,2,9,7),*[blk(*v,K,5) for v in((-.6,-7,D-24,1.2,14,17),(-7,-.6,D-24,14,1.2,17))],Qg(-2.6,-2.6,-16,5.2,5.2,3,FL,5),Qg(-2.6,-2.6,-8,5.2,5.2,2,FL,4)])]
    seen=set();L_=list(P);R_=[]
    while L_:
        n=len(L_)
        for p in list(L_):
            if p[1] is None or p[1] in seen:R_.append(p);seen.add(p[0]);L_.remove(p)
        assert len(L_)<n,[p[:2] for p in L_][:5]
    done('zs1',R_,2048)
ALL.clear();ALL.update(zs1=('Мутант-скелет',skeleton,-28))
if __name__=='__main__':
    skeleton();sheet(['zs1'],sys.argv[1],cols=1,Z=1500);print(sum(len(p[4]) for p in MOB['zs1']['parts']))
