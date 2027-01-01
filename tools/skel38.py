"""2.5: the skeleton again: black armour on the shoulders, hips and arm, bare legs, and four skulls to choose from."""
from skel34 import *
from skel34 import ALL,seg,path
rmp('o_w','1c0b06 38190d 5c2c15 844421 ab6231 cc874a e6b372 f8deac');rmp('o_i','020203 050607 0a0b0e 111318 1a1d23 272b33 3a404b 626b78');rmp('o_g','2a1606 5a3410 8e5c1c c08a30 e0b450 f4d880 fff0b8 ffffff');rmp('o_l','140a08 2a1510 44241a 603628 7e4c38 a06a50 c4947a e6c8b0');rmp('o_s','4a4238 6e6456 928876 b4aa96 cec6b4 e2dccc f2eee2 ffffff')
W,C_,FL,WD,AU,LE,IR='i_b','i_c','i_f','o_w','o_g','o_l','o_i'
def X(cx,y,cz,w_,h,d,t=4.8,r=W):return blk(cx-w_/2,y,cz-d/2,w_,h,d,r,t)
def bone(l,a):return[X(0,-l+a*.3,0,a*.58,l-a*.5,a*.58,4.5),*[X(s*a*.31,-l-a*.34,0,a*.54,a*.84,a*1.06,5) for s in(-1,1)],X(0,-l+a*.4,0,a*.82,a*.46,a*.8,4.7),X(0,-a*.5,0,a*1.12,a*.95,a*1.08,5),X(0,-a*.95,0,a*.82,a*.5,a*.8,4.7)]
def bend(n,par,f,k,a0,a1,t=5,up=(0,0,1),flat=1.):
    p=[f(i/k) for i in range(k+1)];return path(n,par,p,[a0+(a1-a0)*i/(k-1) for i in range(k)],W,t,up,flat)
def finger(n,par,pv,rot,l,c,a=4.2):return[(n,par,pv,rot,[X(0,-1,0,a,l+1,a,5)]),(n+'b',n,(0,l-.6,0),(c,0,0),[X(0,0,0,a*.72,l,a*.72,5.4)]),(n+'c',n+'b',(0,l-.6,0),(c,0,0),[X(0,0,0,a*.4,l*.9,a*.4,6.2)])]
def thorn(n,par,pv,rot,l,a):return[(n,par,pv,rot,[X(0,-1,0,a,l*.55,a,5),X(0,l*.5-1,0,a*.5,l*.5,a*.5,6)])]
tooth=lambda x,y,z,w_,h,t=6.2:Q(x-w_/2,y,z,w_,h,2.6,W,t)
def dome(w_,h,d,cz,y,cut=5,t=4.9,par='head'): # a cranium with slanted corners instead of steps
    a=cut*1.5;o=[('head','neck',(0,9,-3),(-36,8,-4),[X(0,y,cz,w_,h,d-2*cut,t),X(0,y,cz,w_-2*cut,h,d,t),X(0,y+h-1,cz,w_-2*cut,cut+1,d-2*cut,t+.5)])]
    for s in(-1,1):
        o+=[(f'do{s}a','head',(s*(w_/2-cut/2),y,cz-d/2+cut/2),(0,-45*s,0),[X(0,0,1.3,a,h,2.8,t)]),(f'do{s}b','head',(s*(w_/2-cut/2),y,cz+d/2-cut/2),(0,45*s,0),[X(0,0,-1.3,a,h,2.8,t)]),(f'do{s}c','head',(s*(w_/2-cut/2),y+h+cut/2,cz),(0,0,45*s),[X(0,-1.5,0,a,2.9,d-2*cut,t+.3)])]
    return o+[('dof','head',(0,y+h+cut/2,cz-d/2+cut/2),(45,0,0),[X(0,-1.5,0,w_-2*cut,2.9,a,t+.3)]),('dob','head',(0,y+h+cut/2,cz+d/2-cut/2),(-45,0,0),[X(0,-1.5,0,w_-2*cut,2.9,a,t+.3)])]
def eyes(x,y,z,w_,h,rl,g=FL):return[('ey'+q,'head',(x*s,y,z),(0,0,-rl*s),[Qg(-w_/2,-h/2,0,w_,h,2,g,4.4),Qg(-w_*.32,-h*.24,-.6,w_*.64,h*.48,2,g,7)]) for s,q in LR]
def jaw_(w_,at,op,chin,low,z=-15):return[('jaw','head',at,(op,0,0),[*[X(s*(w_/2-1.2),-8.5,-1,2.6,11,7,4.5) for s in(-1,1)],*[X(s*(w_/2-1.4),-11,z/2-2,2.8,5,-z,4.6) for s in(-1,1)],X(0,-11.6,z-.6,w_-1,chin,4.6,4.9),*low])]
def skull1(): # the plain one, done properly
    P=dome(27,13,30,3,8)
    P[0][4].extend([X(0,0,6,19,9,19,4.3),Q(-10.8,-4,-7.6,21.6,13,3,'pit',0),X(0,2.6,-9.6,4,7,4.4,5),*[X(s*11.6,-1,-6.6,3.6,10,8,4.7) for s in(-1,1)],*[X(s*7.4,-3.8,-9.8,9.6,4.4,5.6,5) for s in(-1,1)],X(0,-8.6,-8,14,5.4,9,4.8),*[tooth(-5.6+i*2.8,-12.6,-12,2.4,4.4) for i in range(5)]])
    for s,q in LR:P+=[('bw'+q,'head',(0,7.6,-10.4),(0,-5*s,-11*s),[X(6.8*s,0,1.4,13.6,3.4,5,5)])]
    return P+eyes(6.5,3.4,-8,5.4,3,11)+jaw_(18,(0,-4,3),9,5,[tooth(-5.6+i*2.8,-7.6,-14.6,2.4,3.8) for i in range(5)])
def skull2(): # horned, long in the face
    P=dome(24,11,29,4,8,4.6)
    P[0][4].extend([X(0,-1,7,17,10,18,4.3),Q(-9.8,-6,-7,19.6,15,3,'pit',0),X(0,1,-10,4.4,9,5,5.1),*[X(s*10.6,-2,-6,3,11,8,4.7) for s in(-1,1)],X(0,-11,-10,12.6,7.6,12,4.9),*[Q(s*2.2-.9,-6.4,-16.3,1.8,3,1,'pit',0) for s in(-1,1)],*[tooth(-4.8+i*3.2,-15.6-(i in(0,3))*3,-16,2.4,5+(i in(0,3))*3) for i in range(4)]])
    for s,q in LR:P+=[('bw'+q,'head',(0,6.4,-10),(0,-8*s,-20*s),[X(6.6*s,0,1,13.2,3.6,5,5.2)]),('cz'+q,'head',(2.4*s,-5,-10.4),(0,-28*s,-16*s),[X(5*s,-.6,1.6,10,3.6,5,5.2)])]+hook('hr'+q,'head',(9.4*s,15,2),(-24,0,74*s),[(12,0,0),(12,-10,-26*s),(12,8,-30*s),(13,16,-18*s)],7.4,1.4,W,(5.6,3.6),)
    return P+eyes(5.8,2.2,-7.8,6,2.6,20)+jaw_(16,(0,-6,3),17,4.6,[tooth(-4.8+i*3.2,-7.8,-18.4,2.4,4.4+(i in(0,3))*1.6) for i in range(4)],-18)
def skull3(): # a brute: heavy brow, wide jaw, tusks
    P=dome(27,9,29,4,9)
    P[0][4].extend([X(0,-1,6,21,11,20,4.3),Q(-11.6,-5,-7.4,23.2,15,3,'pit',0),X(0,2,-10,5,7,5,5),*[X(s*12.6,-3,-6,4,13,9,4.7) for s in(-1,1)],X(0,-9,-8.6,18,5.4,10,4.9),*[tooth(-6.6+i*3.3,-12.6,-12.8,2.8,4.4) for i in range(5)]])
    for s,q in LR:P+=[('bw'+q,'head',(0,5.6,-11),(0,-6*s,-17*s),[X(8*s,0,1.4,16,6,7,5.1)]),('cz'+q,'head',(2.8*s,-4.6,-10.6),(0,-18*s,-10*s),[X(5.8*s,-.8,1.4,11.6,4,6,5.2)])]
    return P+eyes(6.6,2,-8.6,6.4,3,17)+jaw_(25,(0,-5,3),13,7,[z for i in range(5) for z in(tooth(-5.2+i*2.6,-5.6,-15.6,2.2,3.4),)]+[z for s in(-1,1) for z in(X(s*9.6,-6,-15.6,4.4,8,4.4,5.4),X(s*9.9,1.4,-16,2.6,6.4,2.6,6.4))],-16)
def skull4(): # the face under a hood
    P=skull1();P=[p for p in P if not p[0].startswith('do')];P[0][4][:]=P[0][4][1:2]+P[0][4][3:]
    P+=[('hd','head',(0,0,2),(0,0,0),[X(0,18,2,20,5,27,2.6,C_),X(0,-8,14,30,27,5,2,C_),X(0,17.6,-13,18,4.6,5,3.8,C_)])]
    for s,q in LR:P+=[('hs'+q,'head',(15*s,8,1),(0,0,6*s),[X(0,-22,0,3.6,26,29,2.3,C_),X(-.4*s,-22,-15,4.6,26,3.4,3.8,C_)]),('hc_'+q,'head',(11.6*s,17,1),(0,0,45*s),[X(0,-2,0,10,3.6,29,2.6,C_),X(0,-2.4,-15,10.4,4.6,3.4,3.9,C_)])]
    return P
HEADS={1:skull1,2:skull2,3:skull3,4:skull4};PICK=1
def skeleton2():
    vt=lambda a:[X(0,.3,0,a,5,a*.9,4.8),X(0,1.6,a*.7,3,3,a*.8,5)]
    P=[('body',None,(0,92,6),(-4,-8,0),[X(0,-9,4,10,17,9,4.5)])]
    for s,q in LR:P+=[('pl'+q,'body',(4*s,6,2),(0,24*s,24*s),[X(8*s,-9,0,17,13,7,5)]),('pm'+q,'body',(15*s,-7,-5),(0,30*s,0),[X(0,-6,0,9,12,9,4.6)])]
    for i in range(4):P+=[(f'lu{i}','body' if i==0 else f'lu{i-1}',(0,8,4) if i==0 else (0,7.4,0),((-8,0,10,13)[i],0,0),[X(0,.4,0,10.5,6,9.5,4.8),X(0,2,7,3.4,3.4,7,5),X(0,2.2,0,17,2.6,4,5.2)])]
    P+=[('chest','lu3',(0,7,0),(10,6,0),[X(0,0,3,8,42,8,4),X(0,8,-7,26,31,16,.8,C_)])]
    for s,q in LR: # six ribs a side
        for j in range(6):
            y=38-j*6.7;R=(17,24,26,25,21,15)[j];Z=(14,19,21,20.5,18,13)[j];e=(2.95,2.95,2.95,2.85,2.5,1.9)[j]
            P+=bend(f'ri{j}{q}','chest',lambda u,s=s,y=y,R=R,Z=Z,e=e:(s*R*sin(.2+u*(e-.2)),y+2-9*u**1.5,-8+Z*cos(.2+u*(e-.2))),6,4.7,4 if j<5 else 2.6,5-j*.1,up=(0,1,0),flat=.8)
    P+=[('st','chest',(0,10,-30),(4,0,0),[X(0,0,0,6,18,3.6,5.2),X(0,17,0,11,8,4.4,5.5)])]
    P+=[('soul','chest',(0,8,-20),(0,45,0),[Qg(-5,0,-5,10,12,10,FL,2.8),Qg(-3,11,-3,6,8,6,FL,4.4)])]
    for s,q in LR:
        P+=bend('co'+q,'chest',lambda u,s=s:(s*(3+30*u),33+6*sin(u*2.2)+3*u,-28+24*u**1.4),2,6.4,6.4,5.4,up=(0,1,0))
        P+=[('sb'+q,'chest',(17*s,20,10),(6,14*s,-10*s),[X(0,-12,0,13,14,3.6,4.4),X(0,1,0,21,18,3.8,4.8)]),('sh'+q,'chest',(35*s,38,-2),(0,0,-10*s),[X(0,-7,0,14,14,14,5)])]
    for i in range(3):P+=[(f'ne{i}' if i<2 else 'neck','chest' if i==0 else f'ne{i-1}',(0,42,0) if i==0 else (0,7,-.6),((40,4,-22)[i],0,0),[X(0,0,0,9,6,8.4,4.8)])]
    P+=HEADS[PICK]()
    for s,q in LR:P+=[('arm'+q,'sh'+q,(1*s,-3,0),(0,0,0),bone(40,12)),('fore'+q,'arm'+q,(0,-42,0),(0,0,0),[*bone(41,10.4),X(5.4*s,-37,2.6,3.6,34,3.6,4)]),('hand'+q,'fore'+q,(0,-44,0),(0,0,0),[X(0,-10,-.5,13,11,5.4,4.9)])]
    for n,s,lr,sr in((0,1,(-24,-16,-8),(30,0,2)),(1,-1,(10,20,10),(20,0,-2))):P+=[(f'leg{n}','body',(16*s,-4,1),lr,bone(44,14)),(f'shin{n}',f'leg{n}',(0,-46,0),sr,[*bone(42,12),X(6*s,-37,3,4,35,4,4)]),(f'kn{n}',f'shin{n}',(0,0,-7),(-6,0,0),[X(0,-5,0,9,11,4,5.8)]),(f'paw{n}',f'shin{n}',(0,-44,0),(0,0,0),[X(0,-6,2,15,8,16,4.9)])]+[z for i in range(3) for z in finger(f'to{n}{i}',f'paw{n}',(-5+i*5,-2.6,-4),(76,(1-i)*17,0),9,15,4.8)]
    for n,ry_ in((0,-14),(1,16)):M,t=fk(P,f'shin{n}');a=np.radians(ry_);setrot(P,f'paw{n}',turn(M.T@np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]])))
    P+=[('sc','chest',(0,37,-3),(8,0,0),[X(0,-5,-1,34,8,28,3.4,C_),X(0,3,1,22,5,19,4.2,C_)])]
    for i in range(3):P+=strip(f'cl{i}','chest',((i-1)*13,36,12),(8,0,(i-1)*-7),14.4,(84,104,72)[i],C_,3.4-i%2*.5,3,(6,6,6),ph=i*.8)
    for i,(x,z,ry_,l,w_) in enumerate(((0,-8,0,60,17),(-13,2,80,42,15),(13,2,-80,38,15),(0,12,180,52,20))):P+=[(f'hc{i}','body',(x,2,z),(0,ry_,0),[])]+strip(f'hs{i}',f'hc{i}',(0,0,0),(-5,0,0),w_,l,C_,4-i%2*.6,2,(5,3,3),ph=i)
    P+=[('belt','body',(0,-3,2),(0,0,0),[X(0,-3.4,0,31,7.4,24,4.6,IR)])]
    A,B_=dn(68,101,-44),dn(-78,84,-30);reach(P,'L',A,np.array([-30,0,-20,-40,0.]));reach(P,'R',B_,np.array([-10,0,34,-34,-10.]))
    f=np.array([.35,0,-1.]);f/=np.linalg.norm(f);Y=np.array([-.20,1,.16]);Y-=f*(Y@f);Y/=np.linalg.norm(Y);M,_=fk(P,'foreL');setrot(P,'handL',turn(M.T@np.column_stack([np.cross(Y,-f),Y,-f])));setrot(P,'handR',(-26,20,-8))
    for i in range(3):P+=finger(f'fi{i}R','handR',(-4.6+i*4.6,-9,-1),(182,0,(i-1)*-15),11.4,(18,26,32)[i],4.6)
    P+=finger('thR','handR',(6,-3,-2),(-150,0,-34),7.6,20,4)
    P+=[('grip','handL',(0,-4,-3),(0,0,0),[*[X(-.4,-7.6+i*4.8,-3.4,12,4.3,11,5+i%2*.4) for i in range(3)]])]
    P+=[('bow','handL',(0,-4,-4),(0,0,0),[X(0,-17,-.4,7.4,34,8,3.8,LE),*[X(0,y,-.4,8.6,2.4,9.2,5.4,AU) for y in(-17.4,15)],X(0,-15,-4.6,3.4,30,1.6,5,C_)])]
    for s in(-1,1):
        q='ud'[s<0];g=lambda u,o=0,s=s:(0,s*(16+74*u),-1+34*u**1.75-150*max(0,u-.74)**1.5+o)
        P+=path('bw'+q,'bow',[g(i/8) for i in range(9)],[7,6.6,6.2,5.6,5,4.2,3.4,2.6],WD,5.6,(1,0,0),1.25)+path('bl'+q,'bow',[g(i/8,-3.2+i*.2) for i in range(9)],[2.4]*8,WD,6,(1,0,0),2.2)
        for i,u in enumerate((.3,.6,.86)):
            a,b_=g(u-.022,-.9),g(u+.022,-.9);P+=[seg(f'bg{q}{i}','bow',a,b_,(9.4,8.2,6.6)[i],(9.4,8.2,6.6)[i],AU,5.4,up=(1,0,0),over=0)]
        P+=[seg('sg'+q,'bow',(0,g(.86)[1],g(.86)[2]+3),(0,0,g(.86)[2]+3),1.3,1.3,'o_s',6.2,up=(1,0,0))]
    # quiver at the hip, a guard on the bow arm, a buckle
    P+=[('qv','body',(-25,-2,9),(24,0,14),[X(0,-38,0,12,40,12,4,LE),*[X(0,y,0,13.4,3.4,13.4,5.4,AU) for y in(-38.6,-20,0)]]),('bra','foreL',(0,-32,0),(0,0,0),[X(1,0,.6,13,20,11.6,4.6,IR),*[X(1,y,.6,14,2.6,12.6,5.2,AU) for y in(0,17.6)]]),('bk','body',(0,-3,-10),(0,0,0),[X(0,-4.6,-1,12,10,3,5.4,AU),X(0,-2.4,-1.8,6,5.6,3,5,IR),X(0,-1,-2.6,3,3,2.6,5,FL)])]
    for i,(x,z,h) in enumerate(((-3,-2.6,13),(3,-1,17),(-.4,3,15))):P+=[(f'ar{i}','qv',(x,1,z),((i-1)*5,i*25,(1-i)*6),[X(0,0,0,1.8,h,1.8,4.8,WD),X(0,h-9,0,7,8,1,5,C_),X(0,h-9,0,1,8,7,5.6,C_)])]
    pl=lambda cx,y,cz,w_,h,d,t=4.6:[X(cx,y,cz,w_,h,d,t,IR),X(cx,y-1.2,cz,w_+1.4,2.2,d+1.4,5.2,AU)]
    for s,q in LR:
        P+=[('pa'+q,'sh'+q,(2*s,3,0),(0,0,-8*s),[*pl(0,-3,0,22,9,22,5),X(0,5.6,0,15,3.4,16,5.6,IR)]),('pb'+q,'pa'+q,(5*s,-3,0),(0,0,-12*s),pl(1*s,-7,0,17,7.6,21.4,4.3)),('pc'+q,'pb'+q,(3*s,-7,0),(0,0,-10*s),pl(1*s,-6,0,13,6.6,20,3.9))]
        P+=[('ta'+q,'body',(18*s,-1,0),(0,0,11*s),pl(2*s,-17,0,5,17,19,4.5)),('tf'+q,'body',(13*s,-1,-10),(-10,-22*s,7*s),pl(0,-15,0,12,15,3.6,4.8))]
    P+=[('vb','foreR',(0,-36,0),(0,0,0),[X(0,0,0,13.4,23,12.6,4.5,IR),*[X(0,y,0,14.8,2.6,14,5.2,AU) for y in(-.8,21)]]),('gor','chest',(0,39,-4),(8,0,0),pl(0,-2,0,26,8,26,4.6))]
    seen=set();L_=list(P);R_=[]
    while L_:
        n=len(L_)
        for p in list(L_):
            if p[1] is None or p[1] in seen:R_.append(p);seen.add(p[0]);L_.remove(p)
        assert len(L_)<n,[p[:2] for p in L_][:5]
    done('zs1',R_,2048)
ALL.clear();ALL.update(zs1=('Мутант-скелет',skeleton2,-28))
if __name__=='__main__':
    from PIL import ImageDraw,ImageFont
    O=sys.argv[1];S_=Image.new('RGB',(1400,1480));F_=ImageFont.truetype('DejaVuSans-Bold.ttf',46)
    for k,nm in enumerate(('1. Простой','2. Рогатый','3. Громила','4. В капюшоне')):
        PICK=k+1;skeleton2();print(k+1,sum(len(p[4]) for p in MOB['zs1']['parts']));f=O.replace('.jpg',f'-{k+1}.jpg');sheet(['zs1'],f,cols=1,Z=1500);im=Image.open(f);c=im.crop(((470,30,1120,680) if k!=1 else (400,55,1160,815))).resize((700,700));x,y=k%2*700,k//2*740;S_.paste(c,(x,y+40));d=ImageDraw.Draw(S_);d.rectangle((x,y,x+700,y+62),fill=(20,23,31));d.text((x+20,y+4),nm,font=F_,fill='white')
    S_.save(O,quality=92)
