"""2.5: the archer as chosen: a pointed cowl with a gold edge, a mantle with a clasp, the face in its shadow."""
import skel38
from skel38 import *
from skel38 import ALL,seg,X,tooth,eyes,jaw_
def cowl(F,Bk,zf,zb,r=C_,edge=AU,t=2.5): # an arch of planks from the face to the nape; F and Bk go from the jaw up to the crown, one side
    P=[]
    for s,q in LR:
        for i in range(len(F)-1):
            a,b,c,d=[np.array(v) for v in(F[i],F[i+1],Bk[i],Bk[i+1])];m,k=(a+b)/2,(c+d)/2;n=np.array([b[1]-a[1],-(b[0]-a[0])]);n=n/np.linalg.norm(n)
            P+=[seg(f'cw{i}{q}','head',(s*m[0],m[1],zf),(s*k[0],k[1],zb),3,float(np.linalg.norm(b-a))+2,r,t-i*.1+(i>1)*.5,up=(s*n[0],n[1],0),over=.5),
                seg(f'ce{i}{q}','head',(s*a[0],a[1],zf-.8),(s*b[0],b[1],zf-.8),4,3.4,r,t+1.4,up=(s*n[0],n[1],0),over=1),seg(f'cg{i}{q}','head',(s*(a[0]+n[0]*.5),a[1]+n[1]*.5,zf-2.6),(s*(b[0]+n[0]*.5),b[1]+n[1]*.5,zf-2.6),1.7,1.5,edge,5,up=(s*n[0],n[1],0),over=.8)]
    return P
def hooded():
    P=[('head','neck',(0,9,-3),(-36,8,-4),[X(0,7.6,1,19,6.4,21,3.6),X(0,0,6,19,9,19,4),Q(-10.8,-4,-7.6,21.6,13,3,'pit',0),X(0,1.4,-9.8,3.6,8.6,4.4,5),*[X(s*11.4,-2,-6.4,3.4,11,8,4.4) for s in(-1,1)],X(0,-8.4,-8,13.4,5,9,4.8),X(0,-4,-7.4,9,5,6,4.4),Q(-1.9,-3.4,-10.8,3.8,3.2,1,'pit',0),*[tooth(-5+i*2.5,-12.4-(i in(0,4))*1.4,-12,2.1,4.4+(i in(0,4))*1.4) for i in range(5)],Q(-6.4,-14,-8,12.8,6,9,'pit',0)])]
    for s,q in LR:P+=[('bw'+q,'head',(0,5.8,-10.6),(0,-6*s,-16*s),[X(6.8*s,0,1.2,13.6,4.2,5.4,4.8)]),('cz'+q,'head',(3*s,-3.6,-10),(0,-26*s,-14*s),[X(4.8*s,-.8,1.4,9.6,3.2,4.6,5.2)])]
    P+=eyes(6.5,2.5,-8.4,6,3,16)+[(f'et{q}','ey'+q,(2.6*s,1,.4),(0,0,-24*s),[Qg(-.9,0,0,1.8,4.6,1.4,FL,3.6)]) for s,q in LR]
    P+=jaw_(17,(0,-4,3),14,5,[tooth(-5+i*2.5,-7.4,-14.6,2.1,3.6) for i in range(5)])
    P+=cowl([(12.5,-21),(16.4,-4),(15,10),(8.6,19.6),(0,25)],[(12,-20),(14.4,-4),(13,9),(7.6,16),(0,19.4)],-14.5,15)
    P+=[('cb','head',(0,0,15),(6,0,0),[X(0,-22,0,25,31,4,2.2,C_),X(0,8,-1,15,8,4,2.6,C_)])]
    # the mantle over the collar bones, held by a brooch
    for s,q in LR:
        for i,(a,b_,w_) in enumerate((((30,47,-9),(14,38.6,-32),17),((14,38.6,-32),(0,28,-40),12))):a,b_=[(v[0]*s,v[1],v[2]) for v in(a,b_)];P+=[seg(f'mt{i}{q}','chest',a,b_,3.4,w_,C_,3.4,up=(.15*s,1,-.5))]
    return P+[('br','chest',(0,27,-45),(-14,0,45),[X(0,-5,0,10,10,3,5.2,AU),X(0,-3,-1,6,6,3,2,IR),Qg(-2,-2,-3.2,4,4,2,FL,4.6)])]
skel38.HEADS[4]=hooded;skel38.PICK=4
if __name__=='__main__':
    O=sys.argv[1];skeleton2();sheet(['zs1'],O,cols=1,Z=1500);print(sum(len(p[4]) for p in MOB['zs1']['parts']))
    ALL['zs1']=('Сзади',skeleton2,150);skeleton2();sheet(['zs1'],O.replace('.jpg','-szadi.jpg'),cols=1,Z=700)
