"""Six suits of armour with a shape of their own: boxes, hand drawn faces and emblems, no vanilla layer underneath."""
import numpy as np,json,os
from PIL import Image
import beasts as Z
from beasts import B,pr,RP,A_,rx,ry,rz
def art(rows,key):return [[key.get(c) for c in r] for r in rows]
def face(w,h,b,side,rs):
    w=max(1,int(np.ceil(w-1e-6)));h=max(1,int(np.ceil(h-1e-6)));yy,xx=np.mgrid[0:h,0:w];R=RP[b['r']];st=b['p'];t0=b['t'];A=np.ones((h,w),bool);G=np.zeros((h,w),bool);sd=dict(top=.9,down=-1.6,front=0,back=-.3,side=-.4)[side];f=np.full((h,w),t0+sd,float);vert=side not in('top','down');n=rs.normal(size=(h,w))
    if vert and h>2:f+=np.linspace(.7,-.9,h)[:,None]
    if st=='plate':
        f+=(np.abs(n)>1.75)*np.sign(n)*.5
        if w>2 and h>2:f[0]+=.9;f[-1]-=1.1;f[:,0]+=.3;f[:,-1]-=.8
        if w>3 and h>3:g=int(w*.28);m=(xx-g+(yy//2))==0;f+=m*(yy>0)*(yy<h-2)*1.2
        if 'seg' in b and vert:
            k=b['seg'];f-=1.7*(yy%k==k-1);f+=1.0*((yy%k==0)&(yy>0))
    elif st=='cloth':
        ph=rs.uniform(0,6);f+=1.0*np.sin(xx*(2.1 if w<7 else 1.35)+ph)+.35*np.sin(xx*.6+yy*.35+ph);f+=(n>1.6)*.5
        if vert:f[0]+=.4
    elif st=='bone':
        f+=.35*np.round(n*.8)
        if w>2 and h>2:f[-1]-=1.;f[:,-1]-=.7;f[0]+=.5
        if w*h>30:
            x=rs.integers(1,w-1);y=0
            for _ in range(min(h-1,5)):f[y,np.clip(x,0,w-1)]=1.4;y+=1;x+=rs.integers(-1,2)
    elif st=='rock':
        cs=rs.uniform(size=(max(3,w*h//15),2))*[w,h];d=np.sort(np.hypot(xx[...,None]+.5-cs[:,0],yy[...,None]+.5-cs[:,1]),-1);i=np.argmin(np.hypot(xx[...,None]+.5-cs[:,0],yy[...,None]+.5-cs[:,1]),-1);f+=np.array([rs.uniform(-.9,.9) for _ in cs])[i];cr=(d[...,1]-d[...,0]<.55) if w*h>12 else np.zeros((h,w),bool);f+=(~cr)*(yy==0)*.7
    elif st=='cry':
        q=xx/max(1,w-1)-.35-.25*(yy/max(1,h-1));f+=np.where(q<0,1.4,-.9)+(np.abs(q)<.5/max(1,w))*1.8;f+=np.where(yy<1,1.,0);G[:]=True
    elif st=='fur':
        f+=np.where((xx*7+yy*3+rs.integers(9))%5<2,.9,-.4)
        if vert:f[-1]-=.8;A&=~((yy==h-1)&((xx*5+1)%3==0))
    elif st=='leather':f+=(n>1.2)*.5-(n<-1.3)*.6;f[-1]-=.7
    c=R[np.clip(np.round(f),0,7).astype(int)]
    if st=='rock' and w*h>12:
        hot=cr&(rs.uniform(size=(h,w))<.62)&(side!='down');lv=np.clip(np.round(4.6-1.6*(d[...,1]-d[...,0])/.75+(yy/h)*1.2),2,6).astype(int);c=np.where(hot[...,None],RP['fire'][lv],c);G|=hot;c=np.where((cr&~hot)[...,None],R[0],c)
    if 'trim' in b and vert:
        r_,i,ed=b['trim']
        for e,m in(('t',yy==0),('b',yy==h-1),('l',xx==0),('r',xx==w-1),('m',yy==h//2)):
            if e in ed:c=np.where(m[...,None],RP[r_][np.clip(i+(xx+yy)%4//3-(xx==w-1),0,7)],c)
    if 'fringe' in b and vert:q=(xx*7+rs.integers(5))%4;A&=~((yy>=h-1-(q==1)-(q==3)*2)&(q!=0))
    a=b.get('art',{}).get(side)
    if a:
        for j,row in enumerate(a[:h]):
            for i,v in enumerate(row[:w]):
                if v is None:continue
                if v=='.':A[j,i]=False;continue
                c[j,i]=RP[v[0]][v[1]];G[j,i]=len(v)>2
    if b.get('mx') and side in('top','down','front','back'):c,G,A=c[:,::-1],G[:,::-1],A[:,::-1]
    return c.astype(np.uint8),G,A
SET={}
def key(m,t,g,**k): # digits = own tones, letters = trim, + * # glow, hot glow, dark
    d={str(i):(m,i) for i in range(8)};d.update({c:(t,i) for i,c in enumerate('abcdefgh')});d.update({'+':(g,4,1),'*':(g,6,1),'#':('pit',1),'.':'.'});d.update(k);return d
def flat(*p):
    P=[]
    for q in p:P+=q if isinstance(q,list) else [q]
    return P
S0=(0,0,0)
def one(n,par,pv,rot,bx):return (n,par,pv,rot,bx)
HEAD=lambda bx:one('helmet.head',None,(0,24,0),S0,bx);BODY=lambda bx:one('chest.body',None,(0,24,0),S0,bx);ARM=lambda bx:pr('chest.arm',None,(5,22,0),S0,bx);BELT=lambda bx:one('legs.body',None,(0,24,0),S0,bx);LEG=lambda bx:pr('legs.leg',None,(1.9,12,0),S0,bx);BOOT=lambda bx:pr('boots.leg',None,(1.9,12,0),S0,bx)
# ---- chitin: a stag beetle standing on two legs. black lacquer, amber seams
k=key('black','amber','fire');bl='black'
SET['chitin']=flat(
 HEAD([B(-5,-1,-5,10,10,10,bl,3,'plate',art=dict(front=art(['   dffd   ','  2dffd2  ','  32dd23  ','56 2dd2 65','6*#3dd3#*6','5#*#dd#*#5',' 3##55##3 ','  45##54  ','  2####2  ','  1####1  '],k))),B(-1,8,-6,2,2,11,'amber',3,'plate'),B(-5.5,5,-6.2,11,2,3,bl,4,'plate',trim=('amber',3,'b'))]),
 pr('helmet.horn','helmet.head',(3.2,8,-4),(38,0,16),[B(-1,0,-1,2,6,2,bl,4,'plate')]),pr('helmet.horn2','helmet.horn',(0,6,0),(18,0,-52),[B(-1,-.5,-1,2,6,2,bl,4,'plate')]),pr('helmet.horn3','helmet.horn2',(0,5,0),(0,0,-34),[B(-.5,0,-.5,1,3,1,'amber',5,'plate')]),pr('helmet.prong','helmet.horn2',(0,2.5,0),(0,0,-88),[B(-.5,0,-.5,1,3,1,'amber',4,'plate')]),
 pr('helmet.mand','helmet.head',(3.4,0,-5),(0,14,0),[B(-1,-1,-4,2,2,4,bl,3,'plate')]),pr('helmet.mand2','helmet.mand',(0,0,-4),(0,-52,0),[B(-.5,-.5,-4,1,1,4,'amber',5,'plate')]),
 BODY([B(-5,-11,-3,10,11,6,bl,3,'plate',seg=4,art=dict(front=art(['  dccccd  ',' d44dd44d ','d4443344 d','2 44ff44 2','  34ff43  ','2dddffddd2','  33ff33  ',' 3333 333 ','2ddd  ddd2','  33  33  ','  2    2  '],k))),B(-2,-8,-4,4,6,1,bl,4,'plate',trim=('amber',4,'tb'))]),
 pr('chest.shell','chest.body',(.2,-.5,3),(9,-7,-5),[B(0,-13,0,5,13,2,bl,4,'plate',trim=('amber',3,'b'),art=dict(back=art(['54433','65443','6 443','5 dd3','5d443','4 443',' 4dd3',' d443','44432','4 dd2','3d432','33322','cbbbc'],k)))]),
 pr('chest.wing','chest.body',(.6,-4,4.6),(14,-10,-9),[B(0,-13,0,5,13,0,'amber',4,'cloth',fringe=1)]),
 ARM([B(-1.4,-1.5,-3,5.4,4,6,bl,4,'plate',trim=('amber',3,'b')),B(-1.2,-5,-2.7,4.6,4,5.4,bl,3,'plate',trim=('amber',2,'b')),B(-1.4,-10.4,-2.5,4.8,4,5,bl,3,'plate',seg=2)]),pr('chest.sp','chest.arm',(3.2,1.6,0),(0,0,42),[B(-1,0,-1.5,2,4,3,bl,5,'plate'),B(-.5,4,-.5,1,2,1,'amber',5,'plate')]),pr('chest.sp2','chest.arm',(3,-7.5,0),(0,0,75),[B(-.5,0,-.5,1,3,1,'amber',5,'plate')]),
 BELT([B(-4.7,-13.2,-2.7,9.4,3,5.4,bl,2,'plate',trim=('amber',3,'m')),B(-1.5,-15.5,-3.6,3,5,1,bl,4,'plate',trim=('amber',4,'b'))]),
 LEG([B(-1.9,-7,-2.4,4.5,7,4.8,bl,2,'plate',seg=3),B(-1.7,-8,-3.3,3.6,3,1,bl,5,'plate',trim=('amber',4,'b'))]),pr('legs.tas','legs.leg',(2.2,.5,0),(0,0,14),[B(0,-6,-2.8,1,6,5.6,bl,4,'plate',trim=('amber',3,'b'))]),
 BOOT([B(-2.1,-12.1,-2.7,4.9,5.6,5.4,bl,3,'plate',trim=('amber',3,'t')),B(-2.2,-12.1,-4.6,5,2,2,bl,4,'plate')]),pr('boots.cl','boots.leg',(1,-11,-4.4),(0,0,0),[B(-2.4,-1,-1.6,1,1,2,'amber',5,'plate'),B(.4,-1,-1.6,1,1,2,'amber',5,'plate')]))
# ---- royal: crown, cape, four golden legs on the back
k=key('crimson','gold','gore');cr='crimson'
face_=['..defed...','.dgffffgd.','d4######4d','d4.....  4','d4......4d','d4......4d','d44....44d','.d44..44d.','..d4..4d..','...d..d...']
face_=['ddgfffgdd ','d4dfgfd4dd','d44d**d44d','d4......4d','d4......4d','d4......4d','d44....44d','d444..444d','.d44..44d.','..dd..dd..']
def leg_back(i,pv,r1,r2,r3,l):return[*pr(f'chest.spl{i}','chest.body',pv,r1,[B(-.5,0,-.5,1,l,1,'gold',4,'plate')]),*pr(f'chest.spm{i}',f'chest.spl{i}',(0,l,0),r2,[B(-.5,-.5,-.5,1,l+1,1,'gold',5,'plate'),B(-1,-1,-1,2,2,2,cr,4,'plate')]),*pr(f'chest.spn{i}',f'chest.spm{i}',(0,l+.5,0),r3,[B(-.5,-.5,-.5,1,l-1,1,'gold',6,'plate')])]
SET['royal']=flat(
 HEAD([B(-5,-1,-5,10,10,10,cr,4,'plate',art=dict(front=art(face_,k))),B(-5.5,6.5,-5.5,11,2,11,'gold',4,'plate',art=dict(front=art(['fgfe**efgf ','cdcb++bcdcb'],k)))]),
 one('helmet.c0','helmet.head',(0,8.5,-5),(8,0,0),[B(-1,0,-.5,2,6,1,'gold',5,'plate',art=dict(front=art(['g.','gf','fe','**','++','ed'],k)))]),pr('helmet.c1','helmet.head',(2.6,8.5,-5),(8,0,9),[B(-1,0,-.5,2,4,1,'gold',5,'plate',art=dict(front=art(['.g','gf','fe','ed'],k)))]),pr('helmet.c2','helmet.head',(5,8.5,-4),(0,90,14),[B(-1,0,-.5,2,5,1,'gold',5,'plate')]),pr('helmet.c3','helmet.head',(5,8.5,0),(0,90,14),[B(-1,0,-.5,2,3,1,'gold',4,'plate')]),pr('helmet.c4','helmet.head',(5,8.5,4),(0,90,14),[B(-1,0,-.5,2,5,1,'gold',4,'plate')]),one('helmet.c5','helmet.head',(0,8.5,5),(-10,0,0),[B(-1,0,-.5,2,5,1,'gold',4,'plate')]),
 BODY([B(-5,-11.2,-3,10,11,6,cr,4,'plate',art=dict(front=art(['ddd4444ddd','4fd4444df4','44fdeedf44','ddd*ff*ddd','4 dfggfd 4','ddd4ff4ddd','4d4dffd4d4','d 44ee44 d','4 44dd44 4',' 44 dd 44 ','dddddddddd'],k))),B(-3,-2,-3.8,6,2,8,'gold',4,'plate')]),
 one('chest.cape','chest.body',(0,-.5,3.6),(5,0,0),[B(-6,-21,0,12,21,1,cr,4,'cloth',fringe=1,trim=('gold',4,'lrt'),art=dict(back=art(['            ','            ','            ','            ','    d  d    ','  d  dd  d  ','   d ff d   ','    dggd    ','  dddggddd  ',' d  dffd  d ','   d ee d   ','  d  dd  d  ','      e     '],k)))]),
 leg_back(0,(2,-2,3.4),(-52,0,36),(0,0,70),(0,0,46),7),leg_back(1,(2,-6,3.4),(-66,0,64),(0,0,62),(0,0,52),6),
 ARM([B(-1.5,-1.2,-3,5.8,4.6,6,cr,4,'plate',trim=('gold',5,'b')),B(-1.2,-4,-2.7,4.8,3,5.4,'gold',4,'plate'),B(-1.4,-10.3,-2.5,4.8,4,5,cr,4,'plate',trim=('gold',5,'tb'))]),pr('chest.ep','chest.arm',(2.8,3,0),(0,0,-10),[B(-3,-.5,-3.4,6,2,6.8,'gold',5,'plate'),B(-1,1,-1,2,1,2,'gore',5,'cry')]),
 BELT([B(-4.8,-13.2,-2.8,9.6,3,5.6,'gold',3,'plate',art=dict(front=art(['cdeffedcdc','de+**+edcb','cdeffedcbc'],k)))]),one('legs.tab','legs.body',(0,-12.5,-3),(-4,0,0),[B(-2,-9,-.5,4,9,1,cr,4,'cloth',fringe=1,trim=('gold',4,'lr'))]),
 LEG([B(-1.9,-7,-2.4,4.5,7,4.8,cr,3,'plate'),B(-1.7,-8,-3.2,3.8,3,1,'gold',5,'plate')]),pr('legs.sk','legs.leg',(2.2,.8,0),(0,0,18),[B(0,-7,-3,1,7,6,cr,5,'plate',trim=('gold',5,'b'))]),
 BOOT([B(-2.1,-12.1,-2.7,4.9,6,5.4,cr,4,'plate',trim=('gold',5,'t')),B(-2,-12.1,-5.4,4.6,2,3,'gold',4,'plate')]),pr('boots.w','boots.leg',(2.7,-8,1),(20,0,24),[B(-.5,0,-1,1,5,2,'gold',5,'plate')]))
# ---- silk: a web priest. hood, mask of thread, sleeves to the ground
k=key('silk','lilac','vio');si='silk'
SET['silk']=flat(
 HEAD([B(-5,-2,-5,10,11.4,10.4,si,4,'cloth',art=dict(front=art([' 556655 5 ','55444455 5','5421111245','541####145','541####145','54#*##*#45','54##++##45','54######45','541#++#145','5541##1455','.55411455.','..5....5..'],k)))]),
 one('helmet.tip','helmet.head',(0,8,3.5),(-52,0,0),[B(-3.5,0,-2.5,7,5,5,si,4,'cloth')]),one('helmet.tip2','helmet.tip',(0,4.5,0),(-30,0,0),[B(-2,0,-1.5,4,5,3,si,3,'cloth')]),one('helmet.bob','helmet.tip2',(0,5,0),(0,0,0),[B(-1,0,-1,2,2,2,'vio',4,'cry')]),pr('helmet.th','helmet.head',(4.2,-1,-4.6),(0,0,4),[B(-.5,-7,0,1,8,0,si,6,'cloth',fringe=1)]),
 BODY([B(-5,-12,-3,10,12,6,si,3,'cloth',art=dict(front=art(['7      6 7',' 7 5 5 7 7','  77  77  ','c c7777c c',' c c**c c ','  cc**cc  ','cccd++dccc','  cc++cc  ',' c c**c c ','c c    c c','  c    c  ',' c      c '],k)))]),one('chest.man','chest.body',(0,0,0),S0,[B(-6.5,-4.5,-4.2,13,5.2,8.4,si,5,'cloth',fringe=1)]),
 one('chest.cape','chest.body',(0,-3,4),(5,0,0),[B(-5,-20,0,10,20,0,si,4,'cloth',fringe=1,art=dict(back=art(['          ','   7  7   ','7   77   7',' 7 7  7 7 ','  7 77 7  ',' 7 7  7 7 ','777 77 777',' 7 7  7 7 ','  7 77 7  ',' 7 7  7 7 ','7   77   7','   7  7   '],k)))]),
 ARM([B(-1.4,-4,-2.8,5,6,5.6,si,4,'cloth')]),pr('chest.slv','chest.arm',(1,-3.5,0),(0,0,0),[B(-2.8,-9.5,-3.6,6.4,10,7.2,si,5,'cloth',fringe=1,trim=('lilac',5,'t'))]),pr('chest.ch','chest.arm',(3.8,1.5,0),(0,0,30),[B(-1,-1,-2,2,3,4,'lilac',4,'plate'),B(-.5,2,-.5,1,2,1,'vio',5,'cry')]),
 BELT([B(-4.8,-13,-2.9,9.6,3,5.8,'lilac',3,'leather',art=dict(front=art(['cddcccddcc','bc+**+cbbc','bbccccbbbb'],k)))]),one('legs.tab','legs.body',(0,-12,-3.2),(-3,0,0),[B(-2.5,-11,0,5,11,0,si,6,'cloth',fringe=1,art=dict(front=art(['     ','  d  ',' ded ','  d  ','d d d',' ded ','  *  ',' ded ','d d d','  d  ','     '],k)))]),pr('legs.co','legs.body',(4.6,-12,-2),(0,0,8),[B(0,-5,0,0,5,1,si,3,'cloth'),B(-1,-8,-1,2,4,2,si,5,'cloth')]),
 LEG([B(-2,-10.5,-3,5,11,6,si,3,'cloth',fringe=1)]),
 BOOT([B(-2.1,-12.1,-2.6,4.8,7,5.2,'lilac',3,'leather',art=dict(front=art(['c6cc6','6cc6c','c6cc6','6cc6c','ccccc','bbbbb','aaaaa'],k))),B(-2,-12.1,-4,4.6,2,2,'lilac',4,'leather')]))
# ---- bone: a hunter who wears what he hunted
k=key('bone','brown','ghost');bo='bone'
def rib(y,w):return[B(-w,-y,-3.7,2*w-.0,1,1,bo,5,'bone'),B(-w-.4,-y+.6,-3.4,1,1,6.8,bo,4,'bone'),B(w-.6,-y+.6,-3.4,1,1,6.8,bo,4,'bone')]
SET['bone']=flat(
 HEAD([B(-4.8,-1,-4.8,9.6,9,9.6,'brown',2,'fur',art=dict(front=art(['          ','          ','          ','..........','..........','..........','..........','..........','..........'],k))),B(-5.3,3.2,-6.8,10.6,6,11,bo,5,'bone',art=dict(front=art(['  65566556 ',' 555555555 ','4##5555##44','##*#55#*##4','4##555 ##54','44555555444'],k))),B(-2.6,2.2,-10.4,5.2,4,4,bo,5,'bone',art=dict(front=art([' 5566 ','5#55#4','5#55#4',' 4554 '],k))),B(-2.4,1.2,-10,4.8,1,3.6,bo,6,'bone',art=dict(front=art(['7.7.7'],k),side=art(['7.7.'],k)))]),
 pr('helmet.an','helmet.head',(4,8.5,-1),(-24,0,44),[B(-1,0,-1,2,6,2,bo,4,'bone')]),pr('helmet.an2','helmet.an',(0,5.6,0),(18,0,-48),[B(-1,-.4,-1,2,7,2,bo,5,'bone')]),pr('helmet.an3','helmet.an2',(0,6.4,0),(10,0,-20),[B(-.5,0,-.5,1,5,1,bo,6,'bone')]),pr('helmet.t1','helmet.an2',(0,1,-.5),(62,0,20),[B(-.5,0,-.5,1,5,1,bo,6,'bone')]),pr('helmet.t2','helmet.an2',(0,4.4,0),(-34,0,58),[B(-.5,0,-.5,1,4,1,bo,6,'bone')]),pr('helmet.jt','helmet.head',(2.4,3,-9.6),(14,0,6),[B(-.5,-4,-.5,1,4,1,bo,6,'bone')]),
 BODY([B(-4.7,-11.5,-2.8,9.4,11.5,5.6,'brown',2,'leather'),*rib(2.2,5),*rib(4.4,5.2),*rib(6.6,5),*rib(8.8,4.4),B(-1,-10,-4.1,2,9,1,bo,6,'bone'),B(-1,-10,2.8,2,10,1,bo,5,'bone')]),one('chest.fur','chest.body',(0,0,0),S0,[B(-6,-2.4,-4.2,12,3.4,8.4,'brown',4,'fur')]),*[one(f'chest.v{i}','chest.body',(0,-1.8-2.8*i,3.6),(-62+4*i,0,0),[B(-.5,0,-.5,1,4.6-.7*i,1,bo,6,'bone')]) for i in range(4)],
 one('chest.cape','chest.body',(0,-1,3.4),(5,0,0),[B(-4.5,-15,0,9,15,0,'brown',3,'fur',fringe=1)]),
 ARM([B(-1.3,-5,-2.5,4.6,6,5,'brown',3,'leather'),B(-1.5,-10,-2.6,5,3.6,5.2,'brown',4,'fur'),B(3.2,-9.6,-1,1,5,2,bo,5,'bone')]),pr('chest.sk','chest.arm',(2,1.4,0),(0,0,14),[B(-3,-2,-3.6,6,5,7,bo,5,'bone',art=dict(front=art([' 5555 ','5#55#5','4#*##4',' 5##5 ','7.7.7.'],k),side=art(['5555555','55##555','45#*#54','4555544','7.7.7.7'],k)))]),pr('chest.skh','chest.sk',(2.6,2.4,-1),(0,0,38),[B(-.5,0,-.5,1,4,1,bo,6,'bone')]),pr('chest.skh2','chest.sk',(2.6,2.4,1.8),(-10,0,50),[B(-.5,0,-.5,1,3,1,bo,6,'bone')]),
 BELT([B(-4.8,-13,-2.8,9.6,3,5.6,'brown',4,'fur'),B(-2,-13.4,-3.6,4,3.4,1,bo,5,'bone',art=dict(front=art(['5555','#55#','4##4','7.7.'],k)))]),
 LEG([B(-1.9,-7.5,-2.4,4.5,7.5,4.8,'brown',2,'leather'),B(-1.5,-6,-3.2,3.4,4.6,1,bo,5,'bone',art=dict(front=art(['5665','4554','3443','5665','4554'],k)))]),pr('legs.hg','legs.leg',(2.4,.6,-1),(0,0,10),[B(-.5,-5,-.5,1,5,1,bo,5,'bone'),B(-.5,-4,1.5,1,4,1,bo,6,'bone')]),
 BOOT([B(-2.2,-12.1,-2.8,5,3,5.6,'brown',2,'leather'),B(-2.5,-9.4,-3,5.6,4,6,'brown',4,'fur'),B(-2,-12.1,-4.6,4.6,2,2,'brown',3,'leather')]),pr('boots.cl','boots.leg',(.4,-11.6,-4.4),S0,[B(-2.2,-.5,-2,1,1,2,bo,6,'bone'),B(-.5,-.5,-2.4,1,1,2,bo,6,'bone'),B(1.2,-.5,-2,1,1,2,bo,6,'bone')]))
# ---- ember: basalt that has not cooled
k=key('ash','fire','fire');as_='ash'
SET['ember']=flat(
 HEAD([B(-5.2,-1.2,-5.2,10.4,10,10.4,as_,3,'rock',art=dict(front=art(['   3333   ',' 3333333  ','33344 33333','3111111113','3d*ge#eg*d3','3#d####d#33','33##33##33 ','3 33333 33 ',' 3d3d3d3d3 ','  3d3d3d3  '],k))),B(-6,5.6,-6.2,12,3,4,as_,4,'rock'),B(-3.4,-2,-6.2,6.8,3,2,as_,3,'rock')]),
 pr('helmet.ho','helmet.head',(5,6,-1),(0,0,78),[B(-1.5,0,-1.5,3,4,3,as_,3,'rock')]),pr('helmet.ho2','helmet.ho',(0,3.4,0),(10,0,-62),[B(-1,0,-1,2,5,2,'fire',3,'cry')]),pr('helmet.ho3','helmet.ho2',(0,4.6,0),(8,0,-22),[B(-.5,0,-.5,1,4,1,'fire',5,'cry')]),*[one(f'helmet.v{i}','helmet.head',(0,8.4,-3+3.4*i),(-14-12*i,0,0),[B(-1,0,-1,2,3+i%2*2,2,as_,3,'rock')]) for i in range(3)],
 BODY([B(-5.4,-11.6,-3.4,10.8,12,6.8,as_,3,'rock',art=dict(front=art(['           ','           ','   3dd3    ','  3deed3   ',' 3defged3  ',' 3dfggfd3  ',' 3defged3  ','  3deed3   ','   3dd3    '],k))),B(-4,-3,-4.4,8,3,1,as_,4,'rock')]),*[pr(f'chest.vt{i}','chest.body',(2.4,-2-4*i,3.2),(-56,0,24-6*i),[B(-1.5,0,-1.5,3,4,3,as_,3,'rock'),B(-1,3.6,-1,2,1,2,'fire',5,'cry')]) for i in range(2)],
 ARM([B(-1.4,-6,-2.6,4.8,5,5.2,as_,2,'rock'),B(-1.9,-11,-3.1,6,5,6.2,as_,4,'rock')]),pr('chest.pa','chest.arm',(1.6,1,0),(0,0,-8),[B(-3.4,-2.6,-4,7.4,5.4,8,as_,4,'rock')]),pr('chest.pb','chest.pa',(2.4,2.6,-1.6),(0,0,24),[B(-1,0,-1,2,4,2,as_,3,'rock'),B(-.5,3.8,-.5,1,2,1,'fire',5,'cry')]),pr('chest.pc','chest.pa',(1.6,2.6,1.8),(-20,0,10),[B(-1,0,-1,2,3,2,as_,3,'rock'),B(-.5,2.8,-.5,1,1,1,'fire',5,'cry')]),
 BELT([B(-5,-13.2,-3,10,3,6,as_,2,'rock'),B(-1.5,-13.6,-4,3,3.4,1,'fire',4,'cry')]),
 LEG([B(-2,-7.4,-2.6,4.8,7.6,5.2,as_,3,'rock'),B(-1.8,-8.4,-3.8,4,4,1.6,as_,4,'rock')]),pr('legs.pl','legs.leg',(2.4,1,0),(0,0,16),[B(0,-6,-3,2,6,6,as_,4,'rock')]),
 BOOT([B(-2.4,-12.1,-3,5.6,6,6,as_,3,'rock'),B(-2.6,-12.1,-5,6,3,3,as_,4,'rock')]))
# ---- crystal: it grew on her, and only on one side
k=key('purple','lilac','vio');pu='purple'
def sh(n,par,pv,rot,l,w=2,g='vio',t=4):return one(n,par,pv,rot,[B(-w/2,0,-w/2,w,l,w,g,t,'cry'),B(-w/2+.5,l,-w/2+.5,max(1,w-1),1.4,max(1,w-1),g,t+2,'cry')])
SET['crystal']=flat(
 HEAD([B(-5,-1,-5,10,10,10,pu,2,'plate',art=dict(front=art([' 45444354 ','4544443454','4433333344','4f111111f4','4e+*++*+e4','4d######d4',' 4d####d4 ',' 44d##d44 ','. 44dd44 .','.. 4444 ..'],k)))]),
 sh('helmet.s0','helmet.head',(0,8.4,-4),(20,0,0),5,2),sh('helmet.s1','helmet.head',(-1.2,8.6,-1),(0,20,-8),8,3),sh('helmet.s2','helmet.head',(1.8,8.4,1),(-14,10,14),6,2,t=3),sh('helmet.s3','helmet.head',(-1,8,4),(-38,0,-6),6,2),sh('helmet.s4','helmet.head',(-4.4,6.4,1),(-10,0,-56),6,2,t=3),sh('helmet.s5','helmet.head',(4.6,6.8,2),(-20,0,60),3,1),
 BODY([B(-5,-11.4,-3,10,11.4,6,pu,2,'plate',art=dict(front=art(['4433333344','3444 44443','2 34ee43 2','  4e++e4  ',' 4e+**+e4 ','4e+*gg*+e4',' 4e+**+e4 ','  4e++e4  ','2  4ee4  2','32  44  23','3322222233','c22222222c'],k))),B(-1.5,-7,-4,3,4,1,'vio',5,'cry')]),
 sh('chest.b0','chest.body',(-1,-1,3),(-48,0,-14),9,3),sh('chest.b1','chest.body',(2,-3,3),(-62,0,20),6,2,t=3),sh('chest.b2','chest.body',(-2,-5,3),(-74,0,-24),7,2),sh('chest.b3','chest.body',(1.4,-7.6,3),(-84,0,14),4,2,t=3),
 ARM([B(-1.4,-4.4,-2.7,4.8,5.6,5.4,pu,3,'plate',trim=('vio',3,'b')),B(-1.5,-10.3,-2.6,4.9,4.4,5.2,pu,3,'plate',trim=('vio',4,'t'))]),
 sh('chest.r0','chest.armR',(-1.6,1.4,0),(0,0,-34),9,3),sh('chest.r1','chest.armR',(-2.4,1,-2),(26,0,-58),7,2),sh('chest.r2','chest.armR',(-1,1.6,2),(-30,0,-18),6,2,t=3),sh('chest.r3','chest.armR',(-3,-.6,.4),(0,0,-88),5,2,t=3),sh('chest.r4','chest.armR',(-3.2,-7,0),(0,0,-64),4,1),one('chest.l0','chest.armL',(1.4,1.4,0),(0,0,8),[B(-3,-1,-3.4,6,3,6.8,pu,4,'plate',trim=('vio',4,'b'))]),sh('chest.l1','chest.armL',(3,2,0),(0,0,40),3,1),
 BELT([B(-4.7,-13.2,-2.8,9.4,3,5.6,pu,3,'plate',trim=('vio',4,'m'))]),sh('legs.h0','legs.body',(4.4,-11.6,0),(0,0,128),5,2,t=3),
 LEG([B(-1.9,-7.2,-2.4,4.5,7.4,4.8,pu,2,'plate',seg=4),B(-1.4,-7.8,-3.4,3.2,3.4,1,'vio',4,'cry')]),
 BOOT([B(-2.1,-12.1,-2.7,4.9,6,5.4,pu,3,'plate',trim=('vio',4,'t')),B(-2.1,-12.1,-4.4,4.8,2,2,pu,4,'plate')]),sh('boots.f0','boots.legR',(-2.4,-8,.6),(-24,0,-32),5,2),sh('boots.f1','boots.legL',(2.4,-9,.6),(-20,0,30),3,1))
def ortho(P,T,ok,S,yaw=0.,pitch=0.,k=1.,pad=1):
    V=rx(np.radians(pitch))@ry(np.radians(yaw));tf={};F=[];on={}
    for p in P:
        R0,t0=tf.get(p['parent'],(np.eye(3),np.zeros(3)));r=np.array(p['rot']);Rm=R0@rz(r[2])@ry(r[1])@rx(r[0]);t=t0+R0@np.array(p['pivot'],float);tf[p['name']]=(Rm,t)
        if not ok(p['name']):continue
        for b in p['boxes']:
            x,y,z,w,h,d=b['box'];iw,ih,id_=[int(np.ceil(q-1e-6)) for q in(w,h,d)];u,v=b['uv'];c=lambda i,j,l:t+Rm@np.array([x+w*i,y+h*j,z+d*l])
            for q,o,ex,ey,s in(((u+id_,v,iw,id_),c(0,0,1),c(1,0,1),c(0,0,0),1.06),((u+id_+iw,v,iw,id_),c(0,1,0),c(1,1,0),c(0,1,1),.6),((u,v+id_,id_,ih),c(1,0,1),c(1,0,0),c(1,1,1),.74),((u+id_,v+id_,iw,ih),c(1,0,0),c(0,0,0),c(1,1,0),1.),((u+id_+iw,v+id_,id_,ih),c(0,0,0),c(0,0,1),c(0,1,0),.74),((u+2*id_+iw,v+id_,iw,ih),c(0,0,1),c(1,0,1),c(0,1,1),.8)):
                if q[2] and q[3]:F.append((V@o,V@(ex-o),V@(ey-o),q,s))
    Pt=np.array([q for o,a,b,_,_ in F for q in(o,o+a,o+b,o+a+b)]);lo,hi=Pt.min(0)[:2],Pt.max(0)[:2];k=min(k,(S-2*pad)/max(hi-lo));cen=(lo+hi)/2;Zb=np.full((S,S),-1e9);I=np.zeros((S,S,4),np.uint8);yy,xx=np.mgrid[0:S,0:S]
    for o,a,b,(X,Y,fw,fh),s in F:
        ox,oy=(o[0]-cen[0])*k+S/2,(o[1]-cen[1])*k+S/2;ax,ay,bx,by=a[0]*k,a[1]*k,b[0]*k,b[1]*k;det=ax*by-ay*bx
        if abs(det)<1e-6:continue
        X_,Y_=xx+.5-ox,yy+.5-oy;u=(X_*by-Y_*bx)/det;t=(ax*Y_-ay*X_)/det;m=(u>=0)&(u<1)&(t>=0)&(t<1)
        if not m.any():continue
        z=-(o[2]+a[2]*u+b[2]*t);c=T[Y+np.clip((t*fh).astype(int),0,fh-1),X+np.clip((u*fw).astype(int),0,fw-1)];m&=(c[...,3]>0)&(z>Zb);Zb[m]=z[m];q=c.astype(float);q[...,:3]=np.clip(q[...,:3]*s,0,255);I[m]=q[m]
    return I
STEVE=[('hd',None,(0,24,0),S0,[B(-4,0,-4,8,8,8,'flesh',4,'smooth')]),('bd',None,(0,24,0),S0,[B(-4,-12,-2,8,12,4,'teal',3,'smooth')]),*pr('ar',None,(5,22,0),S0,[B(-1,-10,-2,4,12,4,'flesh',4,'smooth')]),*pr('lg',None,(1.9,12,0),S0,[B(-2,-12,-2,4,12,4,'deep',3,'smooth')])]
SLOT=dict(helmet='helmet',chestplate='chest',leggings='legs',boots='boots')
def outline(I):
    a=I[...,3]>0;p=np.pad(a,1);r=(p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:])&~a;O=I.copy();c=np.zeros(I.shape);n=np.zeros(a.shape)
    J=np.pad(I.astype(float),((1,1),(1,1),(0,0)))
    for dy,dx in((0,1),(2,1),(1,0),(1,2)):q=J[dy:dy+a.shape[0],dx:dx+a.shape[1]];m=q[...,3]>0;c+=q*m[...,None];n+=m
    O[r]=np.c_[(c[r][:,:3]/n[r][:,None]*.28+np.array([6,4,10])),np.full(r.sum(),255)].astype(np.uint8);return O
def square(I):
    y,x=np.where(I[...,3]>0);J=I[y.min():y.max()+1,x.min():x.max()+1];h,w=J.shape[:2];S=max(16,h,w);O=np.zeros((S,S,4),np.uint8);a,b=(S-h)//2,(S-w)//2;O[a:a+h,b:b+w]=J;return O
def go(prev=None):
    old=Z.face;Z.face=face;TI=[]
    for n,parts in SET.items():
        g='gear_'+n;Z.MOB[g]=dict(size=(1,2),parts=parts,idle=[],walk=[],clips={},tw=128);P,T=Z.build(g)
        for nm,s in SLOT.items():
            if not any(q[0].split('.')[0]==s for q in parts):continue
            I=ortho(P,T,lambda q:q.split('.')[0]==s and not(s=='chest' and 'cape' in q),32,yaw=0 if s!='boots' else 24,pitch=0 if s!='boots' else 14);Image.fromarray(square(outline(I))).save(A_+f'textures/item/{n}_{nm}.png')
        if prev:
            Z.MOB['tmp_']=dict(size=(1,2),parts=STEVE+parts,idle=[],walk=[],clips={},tw=128);P,T=Z.build('tmp_');TI+=[ortho(P,T,lambda q:True,300,yaw=y,pitch=10,k=8.2,pad=4) for y in(28,205)]
    for f in('textures/entity/fauna/tmp_.png','textures/entity/fauna/tmp__glow.png','fauna/tmp_.json'):
        if os.path.exists(A_+f):os.remove(A_+f)
    Z.face=old
    if prev:
        W=Image.new('RGB',(4*300*1,3*300+6*70),(96,104,116))
        for i,t in enumerate(TI):q=Image.fromarray(t);W.paste(q,(i%4*300,i//4*300),q)
        for i,n in enumerate(SET):
            for j,s in enumerate(SLOT):
              if not os.path.exists(A_+f'textures/item/{n}_{s}.png'):continue
              q=Image.open(A_+f'textures/item/{n}_{s}.png').resize((64,64),0);W.paste(q,((i%2)*600+j*100+20,900+i//2*70),q)
        W.save(prev)
if __name__=='__main__':go('/tmp/arm.png')
