"""2.5: the giant in the stocks again, in the clean manner: a body with muscles on it, one great beam, an iron band over the eyes, an anchor."""
import king40
from king40 import *
from king40 import ALL,seg,X,bend,finger,FU,ST
rmp('t_s','0c1018 1a222e 2c3a48 445668 627a8c 88a0ae b4c6ce e0eaee');rmp('t_r','140406 2c080c 4c1016 761c22 a4322e c8564a e49080 f8d0c0');rmp('t_f','3c0804 7c1a08 c43c0c f07818 ffac38 ffd878 fff2c4 ffffff');rmp('t_w','1a0e08 32200f 4f3419 704c26 926838 b48a54 d2b080 ecd8b4')
S,RD,FI,WO='t_s','t_r','t_f','t_w'
def level(P,ang):
    for n,ry_ in ang:M,t=fk(P,f'shin{n}');a=np.radians(ry_);setrot(P,f'paw{n}',turn(M.T@np.array([[cos(a),0,sin(a)],[0,1,0],[-sin(a),0,cos(a)]])))
def order(P):
    seen=set();L=list(P);R=[]
    while L:
        n=len(L)
        for p in list(L):
            if p[1] is None or p[1] in seen:R.append(p);seen.add(p[0]);L.remove(p)
        assert len(L)<n,[p[:2] for p in L][:5]
    return R
def giant():
    o=lambda cx,y,cz,w_,h,d,t=4.5,b=.16,r=S:bl(cx,y,cz,w_,h,d,r,t,b=b);x=lambda *a,**k:X(*a[:6],*(a[6:] or (4.8,)),k.get('r',S))
    P=[('body',None,(0,57,10),(4,-6,-2),[*o(0,-10,0,54,16,42,3.8),*o(0,4,-1,58,16,46,4.3)]),('chest','body',(0,18,0),(13,0,0),[*o(0,-2,0,66,16,48,4.3),*o(0,12,1,86,18,52,4.6),*o(0,28,4,80,14,46,4.9),*o(0,40,8,54,8,34,5.2,.2)])]
    for s,q in LR:
        for j in range(3):P+=[(f'ab{j}{q}','body' if j<2 else 'chest',(7.6*s,(0,11,2)[j],(-22,-24,-24)[j]),((6,-3,-12)[j],-8*s,0),[x(0,-5,0,14.4,10,6,5)])]
        P+=[(f'pc{q}','chest',(2*s,31,-25),(-4,12*s,-5*s),[x(18*s,-17,0,35,17,10,5.2),x(17*s,-21,1,30,5,9,4.4)]),(f'la{q}','chest',(33*s,6,5),(0,0,-10*s),[*o(0,-12,0,13,26,36,4.2)]),
            (f'tr{q}','chest',(20*s,42,4),(0,0,24*s),[x(0,-5,0,40,10,26,5.3)])]
    # the beam he was locked in, cracked at one end
    P+=[('yk','chest',(0,45,-3),(-16,4,-6),[X(0,-8,0,168,17,30,4.3,WO),X(0,-8.6,0,170,2.4,31,3.2,WO),X(0,3,0,166,1.6,31,5.6,WO),*[z for cx in(-62,-34,34,62) for z in(X(cx,-9.6,0,9,20,33,4.4,IR),*[X(cx,-4+j*8,-16.8,3.6,3.6,1.6,6,ST) for j in(0,1)])],X(-86,-5,-5,8,10,12,4.8,WO),X(-88,2,7,10,5,10,5.2,WO),X(86,-6,6,7,11,13,4.8,WO),X(88,-5,-9,9,6,8,5.2,WO)])]
    for s,q in LR:P+=[('sk'+q,'yk',(48*s,9,0),(0,0,6*s),[X(0,-1,0,7,11,7,5,IR),X(0,9,0,3.6,9,3.6,6,IR)])]
    # head: no eyes to see, two slits burnt through the iron
    P+=[('neck','chest',(0,45,-18),(-2,0,0),[*o(0,-8,0,34,18,28,4.2)]),('head','neck',(0,10,-11),(-19,6,-4),[*o(0,0,2,36,20,34,4.7,.14),*o(0,19,4,27,6,25,5.2,.2),x(0,-8,-9,27,10,16,4.5),x(0,-3.4,-16,9,8,7,5.2),Q(-3.2,-3.6,-20,2.4,2.4,1.4,'pit',0),Q(.8,-3.6,-20,2.4,2.4,1.4,'pit',0),Q(-11,-14,-16,22,7,14,'pit',0),*[tooth(-8.4+i*4.2,-11.4,-17.2,3.2,4.4) for i in range(5)],
        X(0,6,1.6,38.6,9,37,4.5,IR),X(0,5,1.6,39.6,1.8,38,5.6,IR),X(0,14,1.6,39.6,1.8,38,5.6,IR),*[X(cx,8.6,-17.6,3.6,3.6,1.8,6,ST) for cx in(-16,0,16)],X(19.8,8.6,-6,1.6,3.6,3.6,6,ST),X(-19.8,8.6,-6,1.6,3.6,3.6,6,ST)]),
        ('jaw','head',(0,-7,2),(18,0,3),[x(0,-10,-9,31,9,24,4.8),x(0,-13,-15,16,5,11,5),*[z for s in(-1,1) for z in(tooth(s*11,-1.6,-20,5.4,7,5.6),tooth(s*11.4,4.6,-20,3.2,7,6.6))],*[tooth(-5.4+i*3.6,-1.6,-20,2.8,3.8) for i in range(4)]])]
    for s,q in LR:P+=[('ey'+q,'head',(8*s,10.4,-17.6),(0,-4*s,-16*s),[Q(-5,-2.2,-.6,10,4.4,2,'pit',0),Qg(-4,-1.2,-1.2,8,2.4,1.4,FI,4),Qg(-2.6,-.6,-1.6,5.2,1.2,1.4,FI,7)]),('er'+q,'head',(18.6*s,2,3),(0,-28*s,-8*s),[x(1.4*s,-6,0,5,11,9,4.8)])]
    # arms
    for s,q in LR:P+=[('sh'+q,'chest',(48*s,28,2),(0,0,-8*s),[*o(2*s,-16,0,36,30,40,4.9,.2)]),('arm'+q,'sh'+q,(5*s,-8,0),(0,0,0),[*o(0,-40,0,26,42,28,4.2),x(0,-34,-12,19,23,11,5),x(0,-36,13,21,25,9,4.5)]),('fore'+q,'arm'+q,(0,-41,0),(0,0,0),[*o(0,-26,0,32,30,33,4.7),*o(0,-41,0,25,17,26,4.2),x(9*s,-24,-6,12,26,20,5)]),('cf'+q,'fore'+q,(0,-36,0),(0,0,0),[X(0,-6,0,31,12,32,4.3,IR),X(0,-7,0,32.4,2.2,33.4,5.6,IR),X(0,5,0,32.4,2.2,33.4,5.6,IR),*[X(cx,-1.6,-16.8,3.6,3.6,1.6,6,ST) for cx in(-9,0,9)]]),('hand'+q,'fore'+q,(0,-43,0),(0,0,0),[*o(0,-15,-1,29,16,22,4.6)])]
    for n,s,lr,sr in((0,1,(-24,-12,-12),(28,0,4)),(1,-1,(-6,16,12),(22,0,-4))):P+=[(f'leg{n}','body',(16*s,-4,0),lr,[*o(0,-30,0,30,34,33,4.3),x(0,-24,-13,22,22,10,4.9)]),(f'shin{n}',f'leg{n}',(0,-28,0),sr,[*o(0,-26,0,23,28,25,4.3),x(0,-20,11,17,19,8,4.7),x(0,-3,-11,16,10,6,5.3)]),(f'paw{n}',f'shin{n}',(0,-26,0),(0,0,0),[*o(0,-7,-3,27,9,33,4.4),*[x(-9+i*9,-7,-23,8,7,9,5.1) for i in range(3)],*[X(-9+i*9,-3,-27.6,6,3.4,2,5.6,FU) for i in range(3)]]),(f'an{n}',f'shin{n}',(0,-17,0),(0,0,0),[X(0,-5,0,27,9,29,4.4,IR),X(0,-6,0,28.4,2,30.4,5.6,IR)])]
    level(P,((0,-16),(1,16)));print('feet',[round(float(24-fk(P,f'paw{n}')[1][1]),1) for n in(0,1)])
    P+=strip('lo','body',(0,-6,-27),(-8,0,0),26,38,RD,4.3,2,(4,3,3))+strip('lb','body',(0,-4,22),(8,0,0),34,42,RD,3.6,2,(4,3,3))+[('belt','body',(0,-5,0),(0,0,0),[X(0,-3,-1,62,10,54,4,LE),X(0,-5,-28,20,14,4,5,IR),X(0,-1.4,-30,9,7,3,6,ST)])]
    # left hand holds the beam, right hand the anchor
    M,t=fk(P,'yk');end=t+M@np.array([72.,10.,-16.]);A=end;B_=dn(-96,88,-46)
    reach(P,'L',A,np.array([-20,0,-60,-100,20.]));reach(P,'R',B_,np.array([-40,0,40,-50,-10.]))
    M,_=fk(P,'foreL');Ml,_=fk(P,'yk');setrot(P,'handL',turn(M.T@Ml@beasts.rz(np.radians(-90))@beasts.ry(np.radians(0))))
    for i in range(4):P+=[(f'fi{i}L','handL',(-10.6+i*7.1,-13,-9),(-30,0,0),[x(0,-9,0,6.6,11,8,5.1)]),(f'fj{i}L',f'fi{i}L',(0,-8,0),(70,0,0),[x(0,-8,0,6.2,9,7.4,4.8)])]
    P+=[(f'fi{i}R','handR',(-10.6+i*7.1,-11,-11),(0,0,0),[x(0,-9,-2,6.6,12,10,5.1),x(0,-10.6,5,6.2,8,11,4.5)]) for i in range(4)]+[('th'+q,'hand'+q,(15*s*-1,-5,-8),(-26,0,10*s),[x(0,-11,0,8,13,9,5)]) for s,q in LR]
    M,_=fk(P,'foreR');setrot(P,'handR',turn(M.T@beasts.ry(np.radians(14))))
    Y=np.array([.12,1,.06]);Y/=np.linalg.norm(Y);Z_=np.array([.62,0,1.]);Z_-=Y*(Z_@Y);Z_/=np.linalg.norm(Z_);M,_=fk(P,'handR');P+=[('blad0','handR',(0,-13,-4),turn(M.T@np.column_stack([np.cross(Y,Z_),Y,Z_])),[])]
    P+=[('blade','blad0',(0,-18,0),(0,0,0),[X(0,-58,0,10,100,10,4.3,IR),X(0,36,0,38,8,8,4.6,IR),X(0,44,0,14,5,5,5.2,ST),X(0,47,0,5,12,5,5.2,ST),X(0,58,0,14,5,5,5.2,ST),X(0,-66,0,17,15,13,4.6,IR),X(0,-58,-6.8,6,6,2,6,ST)])]
    for s,q in LR:P+=[seg(f'ga{q}','blade',(4*s,-60,0),(26*s,-52,0),13,11,IR,4.6,up=(0,1,0)),seg(f'gb{q}','blade',(25*s,-53,0),(40*s,-34,0),12,10,IR,4.8,up=(-1*s,1,0)),seg(f'gc{q}','blade',(40*s,-35,0),(43*s,-16,0),8,8,ST,5,up=(s,0,0)),(f'gd{q}','blade',(37*s,-30,0),(0,0,34*s),[X(-4*s,-4,0,15,7,16,5,ST)])]
    done('stockgiant',order(P),2048)
if __name__=='__main__':
    O=sys.argv[1]
    for nm,yaw,f,Z in(('Великан в колодках',-28,O,1500),('Сзади',150,O.replace('.jpg','-szadi.jpg'),700)):ALL['stockgiant']=(nm,giant,yaw);giant();sheet(['stockgiant'],f,cols=1,Z=Z)
    print(sum(len(p[4]) for p in MOB['stockgiant']['parts']))
