"""Vanilla style box mobs: one description gives both the pixel texture and the model file."""
from pix import *
M='arachnophobia_nightmare';A_='/home/claude/work/mod/src/main/resources/assets/'+M+'/'
# part: name, parent, pivot (x, y up from ground, z forward = -), rotation deg, boxes [(x,y,z,w,h,d,ramp,tone)], y up, relative to pivot
def B(x,y,z,w,h,d,ramp,tone=2,pat='fur',**k):return dict(b=(x,y,z,w,h,d),r=ramp,t=tone,p=pat,**k)
R['fawn']=H('2a1a26 4c3040 7a5260 a87e7c d0ac98 f0dcc4');R['ash']=H('1c1a20 34323a 55525a 7c7878 a8a29a d4ccbe');R['mud']=H('141a16 28342a 44523a 6a7650 96a070 c8cc9c');R['night']=H('0c1020 1a2240 2e3c66 4c6296 7c9ac8 bcdcf4');R['pink']=H('3a1426 662240 a0425e d07482 f0a8a4 ffdcd0')
eye=lambda x,y,c=('blood',4):(x,y,c)
MOB={
 'silkworm':dict(size=(1.0,.8),parts=[('body',None,(0,5,-6),(0,0,0),[B(-5,-5,-4,10,10,8,'silk',3,'ring')]),('head',None,(0,5,-10),(0,0,0),[B(-4,-4,-6,8,8,6,'silk',4,'ring',front=[eye(1,3,('void',0)),eye(6,3,('void',0)),eye(1,2,('silk',5)),eye(6,2,('silk',5)),eye(3,6,('pink',3)),eye(4,6,('pink',3))])]),
   ('antL','head',(2,4,-4),(-25,0,20),[B(0,0,0,1,6,1,'pink',3)]),('antR','head',(-2,4,-4),(-25,0,-20),[B(-1,0,0,1,6,1,'pink',3)]),('seg1',None,(0,5,2),(0,0,0),[B(-6,-5,-4,12,11,8,'silk',3,'ring')]),('seg2',None,(0,5,10),(0,0,0),[B(-5,-5,-4,10,9,8,'silk',3,'ring')]),('seg3',None,(0,4,17),(0,0,0),[B(-4,-4,-3,8,7,6,'silk',2,'ring')])]),
 'moonstag':dict(size=(1.1,1.7),parts=[('body',None,(0,17,2),(0,0,0),[B(-5,-5,-11,10,10,20,'night',3,'spots'),B(-4,-6,-9,8,1,16,'night',5)]),('neck',None,(0,20,-8),(28,0,0),[B(-3,-3,-3,6,12,6,'night',3)]),
   ('head','neck',(0,9,-1),(-28,0,0),[B(-3,-1,-8,6,6,8,'night',3,front=[eye(0,2,('void',0)),eye(5,2,('void',0))],side=[eye(2,2,('teal',5)),eye(3,2,('teal',4))]),B(-2,-1,-12,4,4,4,'night',4,front=[eye(1,0,('void',1)),eye(2,0,('void',1))])]),
   ('antL','head',(2,5,-2),(-10,0,26),[B(0,0,0,1,11,1,'teal',4,'glow'),B(1,5,0,4,1,1,'teal',4,'glow'),B(4,6,0,1,4,1,'teal',5,'glow'),B(-3,8,0,3,1,1,'teal',4,'glow'),B(-3,9,0,1,3,1,'teal',5,'glow')]),('antR','head',(-2,5,-2),(-10,0,-26),[B(-1,0,0,1,11,1,'teal',4,'glow'),B(-5,5,0,4,1,1,'teal',4,'glow'),B(-5,6,0,1,4,1,'teal',5,'glow'),B(0,8,0,3,1,1,'teal',4,'glow'),B(2,9,0,1,3,1,'teal',5,'glow')]),
   ('leg0',None,(3,13,-7),(0,0,0),[B(-1.5,-13,-1.5,3,14,3,'night',2,'hoof')]),('leg1',None,(-3,13,-7),(0,0,0),[B(-1.5,-13,-1.5,3,14,3,'night',2,'hoof')]),('leg2',None,(3,13,9),(0,0,0),[B(-1.5,-13,-1.5,3,14,3,'night',2,'hoof'),B(-2,-3,-2.5,4,7,5,'night',3)]),('leg3',None,(-3,13,9),(0,0,0),[B(-1.5,-13,-1.5,3,14,3,'night',2,'hoof'),B(-2,-3,-2.5,4,7,5,'night',3)]),('tail',None,(0,20,11),(30,0,0),[B(-1.5,-7,0,3,7,2,'teal',4,'glow')])]),
 'sporeback':dict(size=(1.2,1.1),parts=[('body',None,(0,10,0),(0,0,0),[B(-7,-6,-9,14,12,19,'fawn',2,'fur'),B(-6,6,-8,12,1,16,'moss',3,'moss')]),('capA','body',(-3,7,-3),(0,0,-8),[B(-1,0,-1,2,4,2,'bone',4),B(-4,4,-4,8,3,8,'blood',3,'caps')]),('capB','body',(3,7,4),(6,0,10),[B(-1,0,-1,2,6,2,'bone',4),B(-3,6,-3,6,3,6,'blood',3,'caps')]),('capC','body',(-4,7,7),(0,0,-14),[B(-1,0,-1,2,2,2,'bone',4),B(-2,2,-2,4,2,4,'teal',4,'glow')]),
   ('head',None,(0,9,-9),(0,0,0),[B(-5,-5,-8,10,9,8,'fawn',3,'mask',front=[eye(1,3,('void',0)),eye(8,3,('void',0)),eye(1,2,('fawn',5)),eye(8,2,('fawn',5))]),B(-2.5,-4,-12,5,5,4,'fawn',4,front=[eye(1,0,('void',1)),eye(2,0,('void',0)),eye(3,0,('void',1))])]),('earL','head',(4,4,-3),(0,0,20),[B(-1,0,-1,3,3,1,'fawn',2)]),('earR','head',(-4,4,-3),(0,0,-20),[B(-2,0,-1,3,3,1,'fawn',2)]),
   ]+[(f'leg{i}',None,(4.5*(1 if i%2==0 else -1),5,-6 if i<2 else 7),(0,0,0),[B(-2,-5,-2,4,6,4,'fawn',1,'hoof')]) for i in range(4)]),
 'embertort':dict(size=(1.6,1.2),parts=[('body',None,(0,8,0),(0,0,0),[B(-9,-3,-10,18,4,20,'ash',2,'plate'),B(-10,1,-11,20,5,22,'stone',2,'lava'),B(-8,6,-9,16,4,18,'stone',2,'lava'),B(-5,10,-6,10,3,12,'stone',2,'lava')]),('head',None,(0,8,-10),(0,0,0),[B(-3.5,-3,-9,7,6,9,'ash',3,'plate',front=[eye(1,2,('lava',4)),eye(5,2,('lava',4)),eye(1,1,('ash',0)),eye(5,1,('ash',0))],side=[eye(1,2,('lava',4))]),B(-1,3,-7,2,2,3,'stone',2)])]+[(f'leg{i}',None,(8*(1 if i%2==0 else -1),6,-7 if i<2 else 8),(0,0,0),[B(-2.5,-6,-2.5,5,7,5,'ash',2,'hoof')]) for i in range(4)]+[('tail',None,(0,6,11),(-18,0,0),[B(-1.5,-1.5,0,3,3,7,'ash',2,'plate')])]),
 'voidray':dict(size=(1.8,.7),parts=[('body',None,(0,6,0),(0,0,0),[B(-5,-2,-9,10,4,18,'void',3,'stars'),B(-4,2,-7,8,1,14,'void',2,'stars')]),('head',None,(0,6,-9),(0,0,0),[B(-5,-2,-4,10,3,4,'void',3,'stars',front=[eye(0,1,('purple',5)),eye(1,1,('purple',4)),eye(9,1,('purple',5)),eye(8,1,('purple',4))]),B(-5,-1,-8,2,2,4,'void',2),B(3,-1,-8,2,2,4,'void',2)]),
   ('wingL',None,(5,6,0),(0,0,0),[B(0,-1,-8,9,2,15,'void',3,'stars')]),('tipL','wingL',(9,0,0),(0,0,0),[B(0,-.5,-6,8,1,11,'purple',2,'stars')]),('wingR',None,(-5,6,0),(0,0,0),[B(-9,-1,-8,9,2,15,'void',3,'stars')]),('tipR','wingR',(-9,0,0),(0,0,0),[B(-8,-.5,-6,8,1,11,'purple',2,'stars')]),('tail',None,(0,6,9),(0,0,0),[B(-1,-1,0,2,2,12,'void',2)]),('tail2','tail',(0,0,12),(0,0,0),[B(-.5,-.5,0,1,1,12,'purple',4,'glow')])]),
 'bonehound':dict(size=(.9,1.0),parts=[('body',None,(0,12,0),(0,0,0),[B(-3,-3,-8,6,6,7,'bone',3,'ribs'),B(-2,-1,-1,4,4,10,'bone',2,'spine'),B(-2.5,-3,7,5,5,3,'bone',3)]),('head',None,(0,14,-8),(0,0,0),[B(-3.5,-2,-6,7,6,6,'bone',4,'crack',front=[eye(1,2,('blood',4)),eye(5,2,('blood',4)),eye(1,1,('void',0)),eye(5,1,('void',0)),eye(0,2,('void',0)),eye(6,2,('void',0))],side=[eye(1,2,('void',0))]),B(-2,-1,-12,4,3,6,'bone',4,'crack',front=[eye(1,0,('void',0)),eye(2,0,('void',0))])]),('jaw','head',(0,-1,-3),(14,0,0),[B(-2,-2,-9,4,2,9,'bone',3,'teeth')]),('hornL','head',(3,4,-3),(40,0,24),[B(-1,0,-1,2,6,2,'bone',2)]),('hornR','head',(-3,4,-3),(40,0,-24),[B(-1,0,-1,2,6,2,'bone',2)])]+[(f'leg{i}',None,(2.6*(1 if i%2==0 else -1),11,-6 if i<2 else 8),(0,0,0),[B(-1,-11,-1,2,12,2,'bone',3,'joint'),B(-1.5,-11,-3,3,2,4,'bone',3)]) for i in range(4)]+[('tail',None,(0,14,10),(-35,0,0),[B(-1,-1,0,2,2,5,'bone',3,'joint'),B(-.5,-.5,5,1,1,6,'bone',3,'joint')])]),
 'mirelurk':dict(size=(1.2,1.0),parts=[('body',None,(0,7,2),(-14,0,0),[B(-7,-5,-8,14,9,15,'mud',2,'warts'),B(-6,-6,-7,12,1,13,'bone',4)]),('head',None,(0,9,-6),(0,0,0),[B(-7,-1,-8,14,5,9,'mud',2,'warts',front=[eye(3,4,('green',4)),eye(10,4,('green',4))]),B(-6,3,-5,4,4,4,'mud',3,front=[eye(1,1,('amber',4)),eye(2,1,('amber',5)),eye(1,2,('void',0)),eye(2,2,('amber',4))],side=[eye(1,1,('amber',4)),eye(2,2,('void',0))]),B(2,3,-5,4,4,4,'mud',3,front=[eye(1,1,('amber',5)),eye(2,1,('amber',4)),eye(1,2,('amber',4)),eye(2,2,('void',0))],side=[eye(1,1,('amber',4)),eye(2,2,('void',0))])]),('jaw','head',(0,-1,0),(8,0,0),[B(-6.5,-3,-8,13,3,8,'pink',2,'teeth')]),
   ('leg0',None,(6,5,-4),(0,0,0),[B(-1,-5,-1.5,4,6,4,'mud',2),B(-1,-5,-4,5,1,3,'mud',3)]),('leg1',None,(-6,5,-4),(0,0,0),[B(-3,-5,-1.5,4,6,4,'mud',2),B(-4,-5,-4,5,1,3,'mud',3)]),('leg2',None,(7,6,7),(0,0,0),[B(-1,-4,-5,4,7,9,'mud',2,'warts'),B(-1,-6,-8,5,2,10,'mud',3)]),('leg3',None,(-7,6,7),(0,0,0),[B(-3,-4,-5,4,7,9,'mud',2,'warts'),B(-4,-6,-8,5,2,10,'mud',3)])]),
 'shrieker':dict(size=(.8,.9),parts=[('body',None,(0,9,0),(35,0,0),[B(-3,-6,-3,6,10,6,'ash',2,'fur')]),('head',None,(0,13,-3),(0,0,0),[B(-4,-3,-6,8,7,7,'ash',3,'fur'),B(-3,-3,-7,6,5,1,'blood',2,'maw')]),('earL','head',(3,3,-2),(0,0,18),[B(-2,0,0,5,9,1,'pink',2,'ear')]),('earR','head',(-3,3,-2),(0,0,-18),[B(-3,0,0,5,9,1,'pink',2,'ear')]),('wingL',None,(3,11,0),(0,0,0),[B(0,-6,0,10,8,1,'pink',1,'wing')]),('tipL','wingL',(10,1,0),(0,0,0),[B(0,-7,0,9,8,1,'pink',1,'wing')]),('wingR',None,(-3,11,0),(0,0,0),[B(-10,-6,0,10,8,1,'pink',1,'wing')]),('tipR','wingR',(-10,1,0),(0,0,0),[B(-9,-7,0,9,8,1,'pink',1,'wing')]),('leg0',None,(1.5,4,2),(0,0,0),[B(-.5,-4,-.5,1,4,1,'ash',1)]),('leg1',None,(-1.5,4,2),(0,0,0),[B(-.5,-4,-.5,1,4,1,'ash',1)])])}
FN={'silkworm':('Шелкопряд','Silkworm'),'moonstag':('Лунный олень','Moonstag'),'sporeback':('Грибной барсук','Sporeback'),'embertort':('Тлеющая черепаха','Ember Tortoise'),'voidray':('Пустотный скат','Void Ray'),'bonehound':('Костяной пёс','Bone Hound'),'mirelurk':('Топник','Mirelurk'),'shrieker':('Пещерный крикун','Cave Shrieker')}
def face(w,h,b,side,rs,glow):
    w,h=max(1,int(round(w))),max(1,int(round(h)));t=b['t'];p=b['p'];base=t+{'top':1,'down':-1,'front':0,'back':0,'side':0}[side];I=np.full((h,w),base,int);yy,xx=np.mgrid[0:h,0:w];ram=np.full((h,w),0);alt=None;G=np.zeros((h,w),bool)
    # clusters instead of noise: 2x1 strokes
    if p in('fur','spots','mask','hoof','moss','warts'):
        for _ in range(w*h//9+1):x,y=rs.integers(w),rs.integers(h);v=rs.choice([-1,1]);I[y,x]=base+v;I[min(h-1,y+1) if p!='moss' else y,x if p!='moss' else min(w-1,x+1)]=base+v
    if side in('front','back','side'):
        I[0]+=1*(h>3);I[-1]-=1*(h>2)
        if h>7:I[-2]-=(xx[-2]%3!=0)
    I[:,0]-=1*(w>4 and side!='top')
    if p=='ring':I[:, :]=base+np.where((yy if side!='top' else yy)%4==3,-1,0) if side=='top' else base+np.where(xx%4==3,-1,0)+(yy==0)-(yy>=h-2)*1
    if p=='spots':
        for _ in range(w*h//26):x,y=rs.integers(w),rs.integers(h);I[y,x]=5
    if p=='hoof':I[h-2:,:]=0 if h>4 else I[h-2:,:]
    if p=='mask' and side=='front':I[:,w//2-1:w//2+1]=5
    if p in('plate','lava'):I=base+np.where((xx%5==4)|(yy%5==4),-2,0)+np.where((xx%5==0)|(yy%5==0),1,0)
    if p=='lava':alt=('lava',np.where((xx%5==4)|(yy%5==4),np.where((xx*7+yy*3)%5<3,3,-1),-1));G=alt[1]>=0;alt=('lava',np.where(G,2+((xx+yy)%3),-1))
    if p=='stars':
        m=rs.random((h,w));alt=('purple',np.where(m>.955,5,np.where(m>.90,3,-1)));G=m>.955
    if p=='glow':G[:]=True
    if p=='caps' and side!='down':
        for _ in range(max(1,w*h//11)):x,y=rs.integers(w),rs.integers(h);alt=alt or('bone',np.full((h,w),-1));alt[1][y,x]=4;alt[1][y,min(w-1,x+1)]=4
        if side!='top':alt=alt or('bone',np.full((h,w),-1));alt[1][-1,:]=3
    if p=='caps' and side=='down':alt=('bone',np.where(xx%2==0,3,2))
    if p=='ribs' and side in('side','front','back'):I=np.where((xx if side=='side' else yy)%2==0,base+1,0)
    if p=='spine':I=np.where((yy if side=='top' else xx)%3==2,0,base+(yy==0))
    if p=='joint' and h>6:I[[h//3,2*h//3]]=base-2;I[[h//3-1,2*h//3-1]]=base+1
    if p=='crack':
        x=w//2;[I.__setitem__((y,min(w-1,max(0,x+(y%3)-1))),1) for y in range(h//2,h)]
    if p=='teeth':
        if side in('front','side','back'):alt=('bone',np.where((yy==0)&(xx%2==0),5,-1))
        if side=='top':alt=('blood',np.where((xx>0)&(xx<w-1),1+(yy%4==0),-1))
    if p=='warts':
        for _ in range(w*h//22):x,y=rs.integers(w),rs.integers(h);I[y,x]=base+2;I[min(h-1,y+1),x]=max(0,base-1)
    if p=='maw' and side=='front':I=np.where(((yy==0)|(yy==h-1))&(xx%2==0),5,0);alt=('bone',np.where(I==5,5,-1));I[1:-1]=1
    if p=='ear' and side in('front','back'):I=np.where((xx==0)|(xx==w-1)|(yy==0),1,3+(xx==w//2))
    if p=='wing' and side in('front','back'):I=np.where((xx%4==0)|(yy==0),3,1+((xx+yy)%5==0))
    c=R[b['r']][np.clip(I,0,5)]
    if alt:mm=alt[1]>=0;c=np.where(mm[...,None],R[alt[0]][np.clip(alt[1],0,5)],c)
    L=b.get('front',[]) if side=='front' else b.get('side',[]) if side=='side' else []
    for x,y,(r_,i) in L:
        if y<h and x<w:c[y,x]=R[r_][i];G[y,x]|=r_ in('blood','lava','teal','purple','amber','green') and i>=3
    return c.astype(np.uint8),G
def build_(n):
    m=MOB[n];rs=np.random.default_rng(sum(map(ord,n)));TW=128;x=y=rowh=0;place=[]
    allb=[b for p in m['parts'] for b in p[4]]
    for b in sorted(allb,key=lambda b:-(b['b'][4]+b['b'][5])):
        _,_,_,w,h,d=[int(np.ceil(v)) for v in b['b']];W_,H_=2*(w+d),h+d
        if x+W_>TW:x=0;y+=rowh;rowh=0
        b['uv']=(x,y);x+=W_;rowh=max(rowh,H_)
    TH=64 if y+rowh<=64 else 128;assert y+rowh<=TH,(n,y+rowh);T=np.zeros((TH,TW,4),np.uint8);Gm=np.zeros((TH,TW,4),np.uint8)
    for b in allb:
        w,h,d=[int(np.ceil(v)) for v in b['b'][3:]];u,v=b['uv']
        for s_,X,Y,fw,fh in(('top',u+d,v,w,d),('down',u+d+w,v,w,d),('side',u,v+d,d,h),('front',u+d,v+d,w,h),('side',u+d+w,v+d,d,h),('back',u+2*d+w,v+d,w,h)):
            c,g=face(fw,fh,b,s_,rs,0)
            if s_=='side' and X==u:c,g=c[:,::-1],g[:,::-1]
            if s_=='side':pass
            T[Y:Y+fh,X:X+fw,:3]=c[:fh,:fw];T[Y:Y+fh,X:X+fw,3]=255;Gm[Y:Y+fh,X:X+fw,:3]=c;Gm[Y:Y+fh,X:X+fw,3]=g*255
    os.makedirs(A_+'textures/entity/fauna',exist_ok=True);os.makedirs(A_+'fauna',exist_ok=True);Gm[Gm[...,3]==0]=0;Image.fromarray(T).save(A_+f'textures/entity/fauna/{n}.png');Image.fromarray(Gm).save(A_+f'textures/entity/fauna/{n}_glow.png')
    # to vanilla space: y down, 24 is the ground; children relative to parents
    P=[]
    for nm,par,pv,rot,bx in m['parts']:
        piv=[pv[0],(24-pv[1]) if par is None else -pv[1],pv[2]];P.append(dict(name=nm,parent=par or '',pivot=piv,rot=[np.radians(rot[0]),np.radians(rot[1]),np.radians(rot[2])],boxes=[dict(uv=list(b['uv']),box=[b['b'][0],-(b['b'][1]+b['b'][4]),b['b'][2]]+list(b['b'][3:])) for b in bx]))
    json.dump(dict(tw=TW,th=TH,parts=P),open(A_+f'fauna/{n}.json','w'));return P,T
def preview(n):
    P,T=build_(n);import itertools;tf={};F=[]
    rx=lambda a:np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]]);ry=lambda a:np.array([[np.cos(a),0,np.sin(a)],[0,1,0],[-np.sin(a),0,np.cos(a)]]);rz=lambda a:np.array([[np.cos(a),-np.sin(a),0],[np.sin(a),np.cos(a),0],[0,0,1]])
    V=rx(np.radians(24))@ry(np.radians(-215 if n not in() else 35))
    for p in P:
        R0,t0=tf.get(p['parent'],(np.eye(3),np.zeros(3)));Rm=R0@rz(p['rot'][2])@ry(p['rot'][1])@rx(p['rot'][0]);t=t0+R0@np.array(p['pivot'],float);tf[p['name']]=(Rm,t)
        for b in p['boxes']:
            x,y,z,w,h,d=b['box'];iw,ih,id_=[int(np.ceil(q)) for q in(w,h,d)];u,v=b['uv'];c=lambda i,j,k:t+Rm@np.array([x+w*i,y+h*j,z+d*k])
            for (X,Y,fw,fh),o,ex,ey,sh in(((u+id_,v,iw,id_),c(0,0,1),c(1,0,1),c(0,0,0),1.),((u+id_+iw,v,iw,id_),c(0,1,0),c(1,1,0),c(0,1,1),.5),((u,v+id_,id_,ih),c(1,0,1),c(1,0,0),c(1,1,1),.62),((u+id_,v+id_,iw,ih),c(1,0,0),c(0,0,0),c(1,1,0),.82),((u+id_+iw,v+id_,id_,ih),c(0,0,0),c(0,0,1),c(0,1,0),.62),((u+2*id_+iw,v+id_,iw,ih),c(0,0,1),c(1,0,1),c(0,1,1),.82)):
                for i in range(fw):
                    for j in range(fh):
                        a=o+(ex-o)*i/fw+(ey-o)*j/fh;q=[a,a+(ex-o)/fw,a+(ex-o)/fw+(ey-o)/fh,a+(ey-o)/fh];q=[V@np.array([s[0],-s[1],s[2]]) for s in q];px=T[Y+j,X+i];F.append((np.mean([s[2] for s in q]),[(s[0],-s[1]) for s in q],tuple(int(px[k]*sh) for k in range(3))))
    F.sort(key=lambda f:f[0]);S=9;pts=np.array([p for f in F for p in f[1]]);mn=pts.min(0);mx=pts.max(0);k=min(360/(mx-mn).max(),14);im=Image.new('RGB',(400,400),(120,150,140));from PIL import ImageDraw as ID;d=ID.Draw(im);o=(200-(mn+mx)/2*k)
    for _,p,c in F:d.polygon([(a*k+o[0],b*k+o[1]) for a,b in p],fill=c)
    return im
if __name__=='__main__':
    S=Image.new('RGB',(1600,800))
    for i,n in enumerate(MOB):S.paste(preview(n),(i%4*400,i//4*400))
    S.save('/tmp/fauna.png')
