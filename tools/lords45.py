"""2.5: the great knight in his old pointed plates with a new helm, cloak and sword; the golden face with its treasure put back on."""
import lords44,lords27q
from lords44 import *
from lords44 import ALL,seg,X,level,order,FU,ST,trim,GR
from lords27k import point,side
from zombie28 import take
W_,G_,B_='p_ste','m_gld','p_blu'
def knight45():
    P=take(lords27q,lords27q.knight4);P=cut(P,'blade','neck','gor','gem','cp*');w=lambda *a,r=W_:X(*a[:6],*(a[6:] or (4.8,)),r)
    P=[(('sq'+p[0][2:] if p[0].startswith('sp') and p[0][2:3].isdigit() and p[0][-1]=='l' else p[0]),*p[1:]) for p in P]
    setrot(P,'body',(6,-8,0))
    # neck, high collar, sun on the breast
    P+=[('neck','body',(0,35,-1),(0,0,0),bl(0,-3,0,15,8,14,IR,4)),('gor','body',(0,33,0),(3,0,0),[*bl(0,0,0,32,5,27,W_,5),*bl(0,4.4,0,27,3,23,AU,5)]),('su','body',(0,22,-20.5),(-8,0,0),[*bl(0,-6.5,0,13,13,3,AU,5.2,b=.28),Qg(-3.4,-3.4,-2.4,6.8,6.8,2,BL,3.8),Qg(-1.8,-1.8,-2.8,3.6,3.6,2,BL,6.6)])]
    for i in range(8):P+=[(f'sr{i}','su',(0,0,.4),(0,0,i*45),[X(0,6,0,4,5 if i%2 else 8,2,5,AU),X(0,(10.6 if i%2 else 13.6),0,2,4,1.8,6,AU)])]
    # helm
    P+=[('head','neck',(0,5,-2),(-12,8,0),[*bl(0,-3,2,24,20,24,W_,4.6,b=.2),*bl(0,17,2,18,5,18,W_,5.2,b=.24),X(0,2,2,3.2,21.6,26,5.2,AU),Q(-11,4,-11.4,22,8.4,3,'pit',0),Qg(-8.4,6.2,-12,16.8,2.8,1.4,BL,3.8),Qg(-6.6,7,-12.4,13.2,1.3,1.4,BL,6.6)])]
    for s,q in LR:
        P+=[('fv'+q,'head',(0,4,-13),(4,20*s,0),[w(6*s,-9,0,12,9.4,3.6,5),w(4.8*s,-13,0,9.6,4.3,3.6,4.7),w(3*s,-16.4,0,6,3.6,3.6,4.5),X(.9*s,-17,-.9,1.8,22,2,5.4,AU),*[Q((4+j*2.5)*s-.6,-7+j*.7,-.5,1.2,5-j*.7,1,'pit',0) for j in range(3)]]),
            ('bw'+q,'head',(0,11.4,-12.6),(0,-10*s,-15*s),[w(6.8*s,0,1,13.6,4.6,5.4,5.3),X(6.8*s,-1.1,.8,13.8,1.9,6,5.4,AU)]),('ek'+q,'head',(12.4*s,8,2),(0,0,0),[*bl(.8*s,-5.5,0,3,11,11,AU,5.2,b=.24),Qg(-1+2*s,-2,-2,2,4,4,BL,4.4)])]
        for j in range(5):l=(46,42,36,29,21)[j];P+=[(f'wg{j}{q}','head',(13.6*s,10-j*2.6,3),(-6-j*7,0,(15+j*14)*s),[w(0,0,0,2.6,l*.5,8.4-j*.8,5.1),w(0,l*.46,.6,2.2,l*.32,6.4-j*.6,5.6),X(0,l*.76,1.2,1.8,l*.2,4.4,4.6,B_),X(0,-1,-3.9+j*.4,3.2,l*.6,1.9,5.2,AU)])]
    for i in range(5):a=(i-2)*26;b=np.radians(a);h=(8,11,16,11,8)[i];P+=[(f'cr{i}','head',(11.4*sin(b),15,2-12*cos(b)),(8*cos(b),-a,0),[X(0,0,0,5.4,h*.6,2.4,5.1,AU),X(0,h*.55,0,2.6,h*.5,2.2,6,AU)])]
    # enamel and stones on the shoulders, one more feathered plate under each
    for s,q in LR:P+=[('pg'+q,'sh'+q,(13*s,8,-13),(0,0,45),[X(0,-4,0,8,8,3,5.3,AU),Qg(-2.2,-2.2,-2,4.4,4.4,2,BL,4.6)]),('pr'+q,'sh'+q,(4*s,9,0),(0,0,-24*s),side(30,20,4.6,s,W_,B_,1.3))]
    # the cloak: five planks, gold at the hem and a gold line down the seams
    for i in range(5):
        u=i-2;P+=[(f'ca{i}','body',(u*10.6,33,14-abs(u)*1.2),(12,u*-7,u*5),[X(0,-42,0,12.4,43,2.8,4.5-i%2*.4,HB),X(-5.8,-42,1.2,1.2,43,1.6,5,AU)]),(f'cb{i}',f'ca{i}',(0,-41,0),(7,0,0),[X(0,-34,0,15,35,2.8,4-i%2*.4,HB),X(-7,-34,1.2,1.2,35,1.6,5,AU)]),(f'cc{i}',f'cb{i}',(0,-33,0),(9,0,0),[X(0,-16,0,17,17,2.8,3.6-i%2*.4,HB),X(0,-18.6,0,18,4,4,5.1,AU)])]
    P+=[('ce','ca2',(0,-30,2),(0,0,0),[*bl(0,-8,0,16,16,2,AU,5.1,b=.28),*[X(0,y,0,3,8,1.8,5.3,AU) for y in(9,-17)],X(13,-1.5,0,8,3,1.8,5.3,AU),X(-13,-1.5,0,8,3,1.8,5.3,AU)])]
    # the sword, held low enough to see his face
    v=np.array([-.84,.54,-.04]);v/=np.linalg.norm(v);R_=np.array([-13,82,-32.]);A=R_-v*19;reach(P,'R',dn(*R_),np.array([-50,0,16,-40,0.]));reach(P,'L',dn(*A),np.array([-50,0,-10,-50,0.]))
    Y=np.array([-v[0],v[1],-v[2]]);Z_=np.array([.3,0,1.]);Z_-=Y*(Z_@Y);Z_/=np.linalg.norm(Z_);M=np.column_stack([np.cross(Y,Z_),Y,Z_]);Mh,th=fk(P,'handR');at=Mh.T@(dn(*R_)-th)
    L=142;st=[X(0,-34,0,4.6,46,4.6,3.8,HB),*[X(0,y,0,5.8,2,5.8,5.1,AU) for y in(-30,-22,-14,-6,2)],*bl(0,-43,0,10,10,10,AU,5,b=.24),Qg(-2,-40,-5.6,4,4,11.2,BL,4.6),*bl(0,11,0,18,14,11,AU,5,b=.16),Qg(-3.2,14.6,-6.2,6.4,6.4,12.4,BL,4),Qg(-1.6,16.2,-6.8,3.2,3.2,13.6,BL,6.8)]
    y=24
    for f,h in((1.3,.05),(1.12,.04),(.94,.13),(1.,.29),(.96,.27),(.9,.04),(.76,.04),(.6,.04),(.44,.035),(.28,.035),(.13,.035)):
        a=23*f;h*=L;st+=[X(0,y,0,a,h+.1,4.4,4.7,W_),*[X(s*(a/2+.3),y,0,2.4,h+.1,2,6.8,W_) for s in(-1,1)]]
        if f>.8:st+=[X(0,y,0,7.4,h+.1,5.2,4.3,HB),Qg(-1.5,y,-3.1,3,h+.1,6.2,BL,3.8)]
        y+=h
    for yy in(44,82,118):st+=[X(0,yy,0,10.6,2.6,6.8,5.3,AU)]
    P+=[('blade','handR',(at[0],-at[1],at[2]),turn(Mh.T@M),st)]
    for s in(-1,1):P+=[(f'gd{s}','blade',(8*s,18,0),(0,0,-16*s),[X(8*s,-4,0,17,8,7.6,5,AU)]),(f'ge{s}',f'gd{s}',(16*s,0,0),(0,0,-30*s),[X(6*s,-3.4,0,14,6.8,6.6,5.2,AU)]),(f'gf{s}',f'ge{s}',(12.6*s,0,0),(0,0,-38*s),[X(5*s,-2.4,0,11,4.8,5.4,5.7,AU)])]
    done('sunknight27',order(P),2048)
def idol45():
    P=take(lords44,lords44.idol44);P=cut(P,'ra*','mt','cl*');g=lambda *a,r=GS:X(*a[:6],*(a[6:] or (4.4,)),r)
    # two crowns of rays: broad gold behind, thin and stone-set in front
    for i in range(9):
        a=(i-4)*24;l=(27,38,30,42,52,42,30,38,27)[i];P+=[(f'ra{i}','head',(0,13,5),(0,0,a),[]),(f'rb{i}',f'ra{i}',(0,19,0),(-10,0,0),[X(0,0,0,14.4,l*.5,5,4.3,GU),X(0,l*.46,0,10,l*.34,4.4,4.8,GU),X(0,l*.78,0,4.4,l*.28,3.6,5.6,GU),X(0,0,-2.6,2.4,l*.7,2,5.9,GU),Qg(-1.6,l*.3,-4,3.2,3.2,1.4,GT,4.4)])]
    # brow band, cheek carving, the long beard of a king
    P+=[('bd','head',(0,25,-12.4),(-4,0,0),[X(0,0,0,34,5,7,5,GU),*[Qg(-14.4+i*6,1.2,-4,3.2,2.6,1.4,GT,4) for i in range(6) if i not in(2,3)]]),('be','head',(0,-20,-11),(-6,0,0),[X(0,-12,0,12,13,8,4.6,GU),*[X(0,-11+i*4.4,0,13.2,1.6,9.2,5.4,GU) for i in range(3)]])]
    for s,q in LR:P+=[('cv'+q,'head',(13.4*s,3,-12.8),(0,-22*s,0),[X(0,-6,0,7,2,3.4,5.6,GU),X(0,-1.6,0,7,2,3.4,5.6,GU)])]
    for s,q in LR:
        for j in range(3):P+=[(f'cl_{j}{q}','chest',((24+j*13)*s,(40,37,32)[j],(-32,-31.6,-31)[j]),(-4,0,(8+j*7)*-s*-1),[X(0,-(17,14,11)[j],0,11.6,(21,18,15)[j],3,4.7-j*.2,GU),X(0,-(17,14,11)[j]-1.4,0,12.6,2.4,4,5.6,GU),Qg(-2,-(17,14,11)[j]+4,-2.2,4,6,1.2,GT,3.8)])]
    i=next(i for i,p in enumerate(P) if p[0]=='co');P[i]=('co','chest',(0,11,-33),P[i][3],P[i][4])
    # cracks with the light coming through
    for i,(par,x,y,z,pts) in enumerate((('chest',0,0,-30.8,((-36,38),(-30,28),(-34,20),(-25,10),(-28,4))),('chest',0,0,-30.8,((38,34),(31,26),(35,16),(27,9))),('foreL',0,0,-23.6,((-19,-20),(-13,-26),(-17,-32))),('foreR',0,0,-23.6,((19,-20),(13,-27),(18,-34),(12,-42))),('body',0,0,-21.4,((-20,2),(-14,-4),(-18,-10))))):
        for j in range(len(pts)-1):
            n,pa,pv,rt,bx=seg(f'ck{i}{j}',par,(x+pts[j][0],y+pts[j][1],z),(x+pts[j+1][0],y+pts[j+1][1],z),1.9,1.6,GS,5,up=(.3,1,0),over=.6);P+=[(n,pa,pv,rt,[Qg(*z_['b'],GT,3.6) for z_ in bx])]
    # the ruined shoulder: columns with gold caps and a tree that has split them
    for i,(x_,z,h,rt) in enumerate(((-15,-15,30,(0,0,-3)),(13,-16,17,(4,10,4)),(-15,14,20,(-6,20,-8)),(15,13,25,(0,0,7)))):P+=[(f'cl{i}','shR',(x_,8,z),rt,[g(0,0,0,11,4,11,5),g(0,4,0,7.6,h-4,7.6,4.6),*[g(s*2.4,4,0,1.6,h-4,8.4,3.6) for s in(-1,1)],*([X(0,h,0,11.6,4,11.6,5.2,GU)] if i in(0,3) else [])])]
    P+=[('tk','shR',(-1,8,0),(4,0,10),[X(0,0,0,9,18,9,4.2,WO),X(0,-1,0,16,5,15,3.9,WO)]),('tl','tk',(0,17,0),(-6,20,-22),[X(0,0,0,6.6,16,6.6,4.6,WO)]),('tm','tk',(1,13,0),(10,-10,42),[X(0,0,0,4.6,15,4.6,4.6,WO)])]
    for i,(par,y,w_,h,d) in enumerate((('tl',13,31,11,29),('tl',23,21,8,20),('tm',12,18,8,17))):P+=[(f'lv{i}',par,(0,y,0),(0,20*i,(18,22,-44)[i]),[*bl(0,0,0,w_,h,d,VG,4.3+i*.3,b=.24)])]
    for i,(x_,z,l) in enumerate(((-11,-10,13),(9,-9,17),(2,11,12),(-7,8,16))):P+=[(f'lw{i}','lv0',(x_,1,z),(0,0,0),[X(0,-l,0,3,l,2.4,4.6,VG),X(1,-l*.6,0,5,4,2.4,5,VG)])]
    # stones that never came down
    for i,(x_,y,z,a) in enumerate(((66,92,-10,12),(88,80,-20,8),(48,98,14,9),(-84,76,10,9),(-98,60,-12,6))):P+=[(f'fs{i}','chest',(x_,y,z),(i*23,i*37,i*17),[g(0,-a/2,0,a,a,a*.9,4.7),Qg(-a*.28,-a*.28,-a*.5,a*.56,a*.56,a,GT,3.6)])]
    # gold on the limbs
    for s,q in LR:P+=[('ab'+q,'arm'+q,(0,-14,0),(0,0,0),[X(0,-5,0,30,10,32,4.5,GU),X(0,-6.4,0,31.4,2.4,33.4,5.5,GU),X(0,4,0,31.4,2.4,33.4,5.5,GU),Qg(-3,-3,-16.8,6,6,1.4,GT,4.4)])]
    for n in(0,1):P+=[(f'kn{n}',f'leg{n}',(0,-13,-15),(-8,0,0),point(20,24,5,GU,AU,1.2))]
    done('idol27',order(P),2048)
NEW.update(sunknight27=('Великий рыцарь',knight45,-26,'rycar'),idol27=('Золотолицый',idol45,-26,'zolotolicy'))
if __name__=='__main__':
    for n in sys.argv[2:] or('sunknight27','idol27'):
        nm,f,yaw,fl=NEW[n]
        for t,y,sfx,Z in((nm,yaw,'',1300),('Сзади',yaw+178,'-szadi',700)):ALL[n]=(t,f,y);f();sheet([n],f'{sys.argv[1]}/{fl}{sfx}.jpg',cols=1,Z=Z)
        print(n,sum(len(p[4]) for p in MOB[n]['parts']))
