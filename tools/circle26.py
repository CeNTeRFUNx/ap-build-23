"""2.5: the Knights' Circle. Twice as many units to a man as before and no bare boxes: every limb is an eight-sided stack, every plate has an edge. The game draws them at .6."""
import sys,beasts
from beasts23a import *
from beasts23a import MOB
sin=lambda a:float(np.sin(a));cos=lambda a:float(np.cos(a))
def oc(cx,y,cz,w_,h,d,r,t=4,m='metal',b=.2,**k): # eight sides out of two boxes; the second is a hair lower so that their tops do not fight
    return[N(cx-w_/2+w_*b,y,cz-d/2,w_*(1-2*b),h,d,r,t,m,**k),N(cx-w_/2,y+.05,cz-d/2+d*b,w_,h-.1,d*(1-2*b),r,t,m,**k)]
def cone(cx,y,cz,w0,w1,h,n,r,t=4,m='metal',dr=1.,b=.2,**k): # from y up, w0 below, w1 above
    o=[]
    for i in range(n):q=w0+(w1-w0)*(i+.5)/n;o+=oc(cx,y+h*i/n-(.15 if i else 0),cz,q,h/n+.15,q*dr,r,t,m,b,**k)
    return o
def dome(cx,y,cz,w_,h,d,n,r,t=4,m='metal',**k):
    o=[]
    for i in range(n):q=float(np.sqrt(1-((i+.15)/n)**2));o+=oc(cx,y+h*i/n-(.1 if i else 0),cz,w_*q,h/n+.1,d*q,r,t+(i==n-1),m,**k)
    return o
def ring(cx,y,cz,w_,h,d,r,t=6,**k):return oc(cx,y,cz,w_,h,d,r,t,**k)
def cape(par,y,z,W,L,cols,r,t=3,flare=10,torn=1.,lift=-8,m='cloth'):
    o=[];s=W/cols
    for i in range(cols):
        u=(i-(cols-1)/2)/(cols/2);l=L*(1-.10*torn*(1+sin(i*2.7)));p=par
        for j in range(4):
            q=f'ca{i}'+'abcd'[j];a=s*(1+.10*j)+.5;last=j==3;o.append((q,p,(u*W/2,y,z+abs(u)*-1.4) if j==0 else (0,-l/4+.2,0),((-lift,0,-u*flare*.6) if j==0 else ((3,2,-5)[j-1],0,-u*flare*.3)),[N(-a/2,-l/4,0,a,l/4,.9,r,max(1,t-(j>1)-(i%2)),m,**({'rag':1} if last and torn else {})),*([N(-a/2,-l/4,-.15,a,1.2,1.2,'gld_',5,'metal')] if last and not torn else [])]));IW.append(w(q,0,2.2+j*.9,.05,i*.7-j*.9));p=q
    return o
def leg(h,M,r,tr,mail,tread='drk_',px=6.2,a=1.,sharp=0,fl=0):
    o=[]
    for i in(0,1):
        s=1-2*i;L1,L2=h*.5,h*.34;ft=h*.16
        o+=[(f'leg{i}',None,(px*s,h,0),(-8,0,-3*s),[*cone(0,-L1,0,7.4*a,9*a,L1+2,3,mail,2,'cloth' if mail!='ill_' else 'skin'),*cone(0,-L1*.84,-.6,8.6*a,10.6*a,L1*.72,3,r,4,M),*ring(0,-L1*.18,-.6,11.2*a,1.1,11.2*a,tr),*ring(0,-L1*.86,-.6,9.2*a,1.1,9.2*a,tr),N(-.7,-L1*.8,-.6-5.9*a,1.4,L1*.62,1.4,tr,5,M)]),
          (f'shin{i}',f'leg{i}',(0,-L1+.6,0),(15,0,2*s),[*dome(0,-3.4,-1.6,9.4*a,6.6,10*a,3,tr,4,M),N(-1.6,-2.8,-1.6-5.9*a,3.2,5,1.6,tr,6,M),*([N(-.8,-.6,-11*a,1.6,1.8,5,tr,6,M)] if sharp else []),N(s*4.4*a-1,-2.4,-3,2,4.6,5,tr,5,M),*cone(0,-L2,0,6.8*a,8.8*a,L2-2,3,r,4,M),N(-.8,-L2,-5*a,1.6,L2-3,1.4,tr,6,M),*ring(0,-L2-.2,0,8.2*a,1.4,8.2*a,tr,5),*([N(-.35,-L2+3,-5.3*a,.7,L2-8,.5,fl,5,'glow')] if fl else [])]),
          (f'paw{i}',f'shin{i}',(0,-L2+.2,0),(-10,0,-1*s),[*oc(0,-ft-.4,.4,7.8*a,ft+.6,8.6*a,r,3,M),*[N(-3.9*a+j*.35,-ft-.4,-5-j*2.6,7.8*a-j*.7,ft*.72-j*1.2,3.2,r if j%2 else tr,4+j%2,M) for j in range(4)],*([N(-.8,-ft,-16.4,1.6,1.4,4,tr,6,M)] if sharp else []),N(-4.2*a,-ft-.5,-4,8.4*a,1,8.6,tread,2,M)])]
    return o
def armr(s,sh,L1,L2,M,r,tr,mail,a=1.,rot=(-10,0,-10),fr=(-26,0,0),hand=None,fl=0,spur=0):
    n='L' if s>0 else 'R';X=lambda b:b;hand=hand or r
    return[('arm'+n,'body',(sh[0]*s,sh[1],sh[2]),(rot[0],rot[1]*s,rot[2]*-s),[*cone(0,-L1,0,6.2*a,7.2*a,L1+2,2,mail,2,'cloth' if mail!='ill_' else 'skin'),*cone(0,-L1*.82,0,7*a,8.2*a,L1*.5,2,r,4,M),*ring(0,-L1*.84,0,7.8*a,1,7.8*a,tr)]),
      ('fore'+n,'arm'+n,(0,-L1+.4,0),(fr[0],fr[1]*s,fr[2]*s),[*dome(0,-2.6,.6,8.4*a,5.4,8.8*a,3,tr,4,M),N(s*3.6*a-.9,-3,-1,1.8,5.6,5,tr,5,M),*([N(-.8,-1,4,1.6,1.8,6,tr,6,M)] if spur else []),*cone(0,-L2*.94,0,6.4*a,8.6*a,L2*.8,3,r,4,M),*ring(0,-L2*.2,0,9.2*a,1.2,9.2*a,tr),*[N(-.7,-L2*.9,-4.7*a,1.4,L2*.62,1.2,tr,5,M)],*([N(-.35,-L2*.8,-5*a,.7,L2*.44,.5,fl,5,'glow')] if fl else [])]),
      ('hand'+n,'fore'+n,(0,-L2+.6,0),(6,0,0),[*cone(0,-2.4,0,7*a,8.6*a,3.4,2,tr,4,M),*oc(0,-6.6*a,-.2,5.6*a,5*a,6.2*a,hand,4,M),*[N(-2.7*a+j*1.4*a,-7.4*a,-4.2*a,1.2*a,3.4*a,2.6*a,hand,5,M) for j in range(4)],*[N(-2.7*a+j*1.4*a,-8.2*a,-2.6*a,1.2*a,1.4*a,4*a,hand,4,M) for j in range(4)],N(-s*3.4*a-.8,-5.8*a,-3*a,1.6,3.2*a,2.4,hand,5,M)])]
def paul(s,at,M,r,tr,a=1.,rot=(0,0,-12),lames=3,fl=0,ex=()): # shoulder: a dome and lames running down the arm
    n='L' if s>0 else 'R';o=[*dome(0,-1,0,14*a,8*a,15*a,4,r,4,M),*ring(0,-2,0,15.2*a,1.6,16.2*a,tr,5),N(-.9,2*a,-7.8*a,1.8,4.6*a,15.6*a,tr,5,M)]
    for i in range(lames):o+=[*oc(s*(1.2+i*.5)*a,-4.6*a-i*3.1*a,0,(13.6-i*1.5)*a,3*a,(14.6-i*1.5)*a,r,4-i%2,M),*ring(s*(1.2+i*.5)*a,-5*a-i*3.1*a,0,(14.3-i*1.5)*a,.9,(15.3-i*1.5)*a,tr,5)]
    if fl:o+=[GL(-.4,5*a,-8.2*a,.8,2,.6,fl,6)]
    return[('sh'+n,'body',(at[0]*s,at[1],at[2]),(rot[0],rot[1]*s,rot[2]*s),[*o,*ex])]
def torso(M,r,tr,mail,fl=None,a=1.,hump=0):
    o=[*oc(0,-3,0,17*a,5,12*a,'lth_',3,'skin'),*cone(0,2,0,14*a,15.4*a,8,2,mail,2,'cloth',.74),
      *[q for i in range(3) for q in[*oc(0,1.6+i*3,-.4,(16-i*.2)*a,2.8,(12-i*.1)*a,r,3+i%2,M),*ring(0,1.4+i*3,-.4,(16.6-i*.2)*a,.7,(12.6-i*.1)*a,tr,4)]],
      *cone(0,10.6,-.2,17.6*a,24*a,6,2,r,4,M,.62),*oc(0,16.4,-.2,24.6*a,7,15.4*a,r,4,M),*cone(0,23.2,0,22*a,13*a,4,2,r,5,M,.68),*ring(0,16,-.2,25*a,1,15.8*a,tr,4),*ring(0,22.8,0,23.4*a,1,15*a,tr,5),
      N(-1,10.4,-8.4*a,2,13,2,tr,5,M),*two_(lambda s:N(s*5.6-4.4,17.4,-8.5*a,8.8,4.4,1.2,r,5,M)),*two_(lambda s:N(s*5.6-4.6,16.8,-8.8*a,9.2,.8,1.2,tr,5,M)),
      *cone(0,26.4,.2,12.4*a,10*a,4,2,tr,4,M),N(-2.6,-2.6,-7.2*a,5.2,4.6,2,tr,6,M),N(-1.2,-1.4,-7.7*a,2.4,2.2,1,r,2,M)]
    if fl:o+=[N(-1.7,18.4,-9.3*a,3.4,3.8,1,tr,6,M),GL(-.9,19.2,-9.7*a,1.8,2.2,.6,fl,6)]
    return o
def tass(M,r,tr,n=3,l=10,a=1.):
    o=[]
    for i,(x,z,ry_,rz_) in enumerate(((5,-6.2,-14,2),(8.6,-1,-90,8),(5.4,5.8,180,2))[:n]):
        o+=pr(f'ta{i}','body',(x*a,-.6,z*a),((-9 if z<0 else 9) if abs(ry_)!=90 else 0,0,-rz_),[*[q for j in range(3) for q in((N(-3.6*a if z else -1,-l*(j+1)/3-.2,-.8,7.2*a if z else 2,l/3+.4,1.6,r,4-j%2,M),N(-3.8*a,-l*(j+1)/3-.3,-1.1,7.6*a,.8,2.2,tr,5,M)) if abs(ry_)!=90 else (N(-.8,-l*(j+1)/3-.2,-4*a,1.6,l/3+.4,8*a,r,4-j%2,M),N(-1,-l*(j+1)/3-.3,-4.2*a,2,.8,8.4*a,tr,5,M)))]])
    return o
def tab(par,z,r,t,W,L,tr=None,mark=(),torn=1):
    s=1 if z>0 else -1
    return[('tb'+('b' if s>0 else 'f'),par,(0,-1,z),(5*s,0,0),[N(-W/2,-L*.5,-.5,W,L*.5,1,r,t,'cloth'),*mark]),('tc'+('b' if s>0 else 'f'),'tb'+('b' if s>0 else 'f'),(0,-L*.5+.1,0),(-4*s,0,0),[N(-W/2,-L*.5,-.5,W,L*.5,1,r,t-1,'cloth',**({'rag':1} if torn else {})),*([N(-W/2,-L*.5,-.8,W,1.2,1.6,tr,5)] if tr else [])])]
def done(n,P):
    iw=list(IW);IW.clear();flat=[q for p in P for q in(p if isinstance(p,list) else [p])];seen=set()
    for q in flat:assert (q[1] is None or q[1] in seen) and q[0] not in seen,(n,q[0],q[1]);seen.add(q[0])
    for i in(0,1):iw.append(w('shL' if i else 'shR',2,1.2,.05,i))
    MOB[n]=dict(size=(1.5,3.4),parts=flat,idle=[w('body',4,.6,.05),w('head',1,5,.04),w('armL',0,2,.05),w('armR',0,2,.05,1),w('jaw',0,5,.09)]+iw,walk=[],clips={},tw=1024);MOB[n]['idle']=[i for i in MOB[n]['idle'] if i[0] in seen]
D=lambda *a,**k:Ir(*a,**{'rust':.45,**k});A=lambda *a,**k:N(*a,'metal',**{'rust':0,'rim':1,**k})
# ---- the Grand Master of the Fallen Order
def master():
    P=[('body',None,(0,48,0),(7,0,0),torso('metal','drk_','irn_','ban_','ghost')+[*[N(-9.6+i*1.1,12.6+i*.8,-9.4,3.6,.9,1,'irn_',5) for i in range(3)],GL(6,11.6,-8.6,.6,6,.6,'ghost',5),GL(6.5,14,-8.6,2.6,.6,.6,'ghost',5),GL(4,16,-9.3,2.4,.6,.6,'ghost',4)]),
      ('head','body',(0,29,-1),(4,0,0),[*cone(0,-1,0,9.4,10.4,3,1,'irn_',3,dr=1.1),*oc(0,1.6,0,10.4,9,11.6,'drk_',4),*cone(0,10.4,.2,10,6.4,3,2,'drk_',5,dr=1.1),*ring(0,9.6,0,11.2,1.5,12.4,'irn_',5),N(-.9,-1.4,-6.9,1.8,12.6,2,'irn_',5),N(-4.9,5,-6.3,4.2,1.7,1.4,'pit',0,'chit'),N(.7,5,-6.3,4.2,1.7,1.4,'pit',0,'chit'),GL(-4.3,5.5,-6.6,3.2,.8,.6,'ghost',7),GL(1.1,5.5,-6.6,3.2,.8,.6,'ghost',7),*[N(q*(2.2+j*1.2)-.3,-.2,-6.2,.6,3.4,.8,'pit',0,'chit') for q in(-1,1) for j in range(3)],*two_(lambda s:N(s*5.3-.5,-1,-3,1,11,1.6,'irn_',5)),*two_(lambda s:D(s*5.4-.9,3.6,-1.4,1.8,3.6,3.6,'irn_',5))])]
    for i in range(9):
        a=i/9*6.283
        if i in(3,7):continue
        l=12 if i==0 else 8.4 if i in(1,8) else 6.6;P.append((f'cr{i}','head',(4.6*sin(a),11,-5*cos(a)),(13*cos(a),0,13*sin(a)),[D(-1.1,0,-.7,2.2,l*.45,1.4,'irn_',4),D(-.8,l*.42,-.5,1.6,l*.35,1,'irn_',5),D(-.4,l*.74,-.3,.8,l*.32,.6,'irn_',7)]))
    P+=paul(1,(14.6,23,0),'metal','drk_','irn_',1.12,(0,0,-10),4)+paul(-1,(14.6,23,0),'metal','drk_','irn_',1.12,(0,0,-10),3)
    for i,(x,y,z,l,r_) in enumerate(((-2,7,-3,11,20),(-5,5.4,1,13,40),(-1,7,4,9,16))):P.append(spike(f'sp{i}','shR',(x,y,z),(-6+i*6,0,-r_),l,2.6,'irn_',5))
    P+=armr(1,(15.4,20,0),16,16,'metal','drk_','irn_','ban_',1.05,(-20,0,12),(-52,14,0),fl='ghost')+armr(-1,(15.4,20,0),16,16,'metal','drk_','irn_','ban_',1.05,(-14,0,15),(-26,0,0),spur=1,fl='ghost')
    # the sword: a ladder of runes in a split blade
    bl=[N(-1.2,-9,-1.2,2.4,18,2.4,'lth_',3,'rope'),*[D(-1.5,-7+i*4,-1.5,3,.9,3,'irn_',5) for i in range(4)],*dome(0,-12.6,0,5,3.4,5,2,'irn_',5),GL(-.8,-11.8,-2.8,1.6,1.6,.6,'ghost',6),D(-3.4,8.6,-2,6.8,4.4,4,'irn_',4),D(-10,9.6,-1.4,20,2.6,2.8,'drk_',4),*two_(lambda s:D(s*9.6-1.4,8.2,-1.8,2.8,5.6,3.6,'irn_',5)),*two_(lambda s:D(s*11.4-.6,11,-1,1.2,5,2,'irn_',6)),GL(-1.2,9.8,-2.4,2.4,2,.5,'ghost',6)]
    for i in range(6):
        W=8.6-i*.55;y=13+i*7.2;bl+=[D(-W/2,y,-1,W*.36,7.4,2,'drk_',4),D(W/2-W*.36,y,-1,W*.36,7.4,2,'drk_',4),GL(-W*.15,y,-.55,W*.3,7.4,1.1,'ghost',5),D(-W/2-.7,y,-.45,.9,7.4-(i==2)*2.4,.9,'irn_',7),D(W/2-.2,y,-.45,.9,7.4-(i==4)*3,.9,'irn_',7),D(-W*.28,y+5.4,-1.25,W*.56,1.3,2.5,'irn_',4)]
    bl+=[D(-2.7,56,-.9,5.4,4,1.8,'drk_',5),D(-1.8,60,-.7,3.6,4,1.4,'irn_',6),D(-.8,64,-.5,1.6,4,1,'irn_',7)]
    P+=[('blade','handR',(0,-5,-1),(112,0,-10),bl)]
    sd=[];W=18
    for i in range(7):
        q=(.62,.84,.96,1,1,.98,.9)[i];y=-20+i*5.6
        if i==6:sd+=[D(-W*q/2,y,-1.4,W*q*.52,5.7,2.8,'drk_',4)]
        else:sd+=[D(-W*q/2,y,-1.4,W*q,5.7,2.8,'drk_',4-i%2)]
        sd+=[D(-W*q/2-.8,y,-2,1.8,5.7,4,'irn_',5)]+([D(W*q/2-1,y,-2,1.8,5.7,4,'irn_',5)] if i<5 else [])
    sd+=[D(-6.4,-23.6,-1.4,12.8,3.8,2.8,'irn_',4),D(-2.6,-26.4,-1.2,5.2,3,2.4,'irn_',5),D(-1.1,-22,-2.6,2.2,38,1.6,'irn_',5),D(-8,2,-2.6,16,2.2,1.6,'irn_',5),GL(-.5,-20,-2.9,1,34,.6,'ghost',5),GL(-7,2.6,-2.9,14,1,.6,'ghost',5),*dome(0,.2,-2.6,6,5.6,3,2,'irn_',5),GL(-1.2,1.8,-4.4,2.4,2.4,.6,'ghost',7),*[N(4+i*.9,6+i*3.6,-1.9,.8,4,.7,'pit',0,'chit') for i in range(3)],*[D(q*6.4-.7,-15+i*12,-2,1.4,1.4,.9,'irn_',6) for q in(-1,1) for i in range(3)]]
    P+=[('shield','foreL',(2,-13,-11.4),(70,-10,0),sd)]
    P+=tass('metal','drk_','irn_',3,13)+tab('body',-7.4,'ban_',3,8,25,mark=[N(-.5,-10,-.8,1,8,.5,'slk_',4,'cloth'),N(-2.4,-5.4,-.8,4.8,1,.5,'slk_',4,'cloth')])+tab('body',6.8,'ban_',2,10,26)
    P+=cape('body',24.6,8.2,27,62,7,'purple',2,12,1.)+[('fc','body',(0,24,2),(0,0,0),[*oc(0,0,1,22,3.6,14,'ban_',5,'fur'),*oc(0,2.8,1.4,17,2.4,11,'ban_',4,'fur')])]
    P+=leg(48,'metal','drk_','irn_','ban_',sharp=1,fl='ghost');done('grandmaster',P)
# ---- the Captain of the Royal Guard
def captain():
    P=[('body',None,(0,48,0),(1,0,0),torso('metal','snw_','gld_','lth_','azure')+[*two_(lambda s:A(s*7-.6,11,-8.4,1.2,5,1,'gld_',5)),*[A(q*(3.2+i*1.9)-.9,20.6-i*.5+abs(i-1)*.4,-9.5,1.8,1.2+i*.7,1,'gld_',6) for q in(-1,1) for i in range(4)]]),
      ('head','body',(0,29,-.6),(0,0,0),[*cone(0,-1,0,9,9.8,3,1,'gld_',4,dr=1.1),*oc(0,1.6,0,9.8,7.4,11,'snw_',4),*dome(0,8.8,.2,10.2,5,11.4,3,'snw_',5),*ring(0,7.6,0,10.6,1.6,11.8,'gld_',5),N(-1,-1,-6.8,2,11,2.2,'gld_',5),N(-.8,9,-6.6,1.6,5.6,14,'gld_',5),N(-4.6,4.4,-6,3.8,1.5,1.4,'pit',0,'chit'),N(.8,4.4,-6,3.8,1.5,1.4,'pit',0,'chit'),GL(-4,4.8,-6.3,2.8,.7,.6,'azure',6),GL(1.2,4.8,-6.3,2.8,.7,.6,'azure',6),*[N(q*(1.9+j*1.1)-.3,-.4,-6,.6,3.6-j*.5,.8,'pit',1,'chit') for q in(-1,1) for j in range(3)],*two_(lambda s:A(s*5-.8,2.4,-2.4,1.6,5,5,'gld_',4)),GL(-.9,9.8,-7,1.8,1.8,.6,'azure',7)])]
    for i in range(5):P+=pr(f'wn{i}','head',(5.4,4.6+i*.7,-1+i*.9),(-20-i*13,0,10+i*9),[A(-.6,0,-1.3,1.2,7-i*.4,2.6,'gld_' if i%2==0 else 'snw_',5),A(-.5,6.6-i*.4,-1,1,4,2,'snw_' if i%2==0 else 'gld_',6),A(-.3,10.2-i*.4,-.6,.6,2.4,1.2,'gld_',7)])
    for i in range(9):P+=rag(f'pl{i}','head',((i%3-1)*.9,13.6,-4+i*1.1),(-165+i*19,0,(i%3-1)*6),2.6,16-i*.4,'wine',5-i%2,8,i*.5,'feather')
    le=lambda s:[*[A(s*(5.2+j*1.2)-.6,1-j*.3,-8.8+j*.3,1.2,3.4+j,1.2,'gld_',6) for j in range(3)],*dome(s*3,1,-7.6,5,4.4,3,2,'gld_',5)]
    P+=paul(1,(14.4,23,0),'metal','snw_','gld_',1.1,(0,0,-8),3,ex=le(1))+paul(-1,(14.4,23,0),'metal','snw_','gld_',1.1,(0,0,-8),3,ex=le(-1))
    P+=armr(1,(15.2,20,0),16,16,'metal','snw_','gld_','lth_',1.,(-18,0,12),(-54,14,0),hand='gld_')+armr(-1,(15.2,20,0),16,16,'metal','snw_','gld_','lth_',1.,(-24,0,14),(-58,0,0),hand='gld_')
    hb=[*cone(0,-34,0,2.6,2.6,70,2,'wine',3,'wood'),*[A(-1.8,-30+i*13,-1.8,3.6,1.4,3.6,'gld_',5) for i in range(6)],*dome(0,-38,0,4,4.6,4,2,'gld_',5),N(-1.7,-6,-1.7,3.4,12,3.4,'lth_',4,'rope'),*oc(0,36,0,5,12,5,'gld_',4),GL(-1.1,40,-2.9,2.2,3.4,.6,'azure',6)]
    for i in range(7):q=abs(i-3);hb+=[A(-.9,33+i*2.6,-15.4+q*q*.45,1.8,2.7,13-q*q*.45,'snw_',4+i%2),A(-.4,33+i*2.6,-17+q*q*.45,.8,2.7,2,'whb_',7)]
    hb+=[A(-1.2,35.6,-12.4,2.4,1.2,10.4,'gld_',6),A(-1.2,47.6,-11,2.4,1.2,9,'gld_',6),*[A(-.8,40-j*.9,3+j*2.6,1.6,4.4-j*1.1,2.8,'gld_' if j==0 else 'whb_',5+j%2) for j in range(4)],*cone(0,48,0,4,2.4,5,2,'gld_',5),A(-1.6,53,-.7,3.2,8,1.4,'whb_',5),A(-1.1,60.6,-.6,2.2,5,1.2,'whb_',6),A(-.5,65,-.4,1,4,.8,'whb_',7)]
    P+=[('blade','handR',(0,-5,-1),(80,22,0),hb)]+[q for i in range(3) for q in rag(f'bn{i}','blade',((i-1)*1.4,34,1.6),(-90,0,(i-1)*8),2.4,16-i*2,'wine',5-i%2,9,i*.6)]
    sd=[];W=19
    for i in range(8):
        q=(.22,.46,.66,.82,.93,1,1,1)[i];y=-21+i*4.9;sd+=[A(-W*q/2,y,-1.3,W*q,5,2.6,'snw_' if (i//2)%2 else 'snw_',4+i%2),A(-W*q/2-1,y,-1.9,2,5,3.8,'gld_',5),A(W*q/2-1,y,-1.9,2,5,3.8,'gld_',5)]
    sd+=[A(-W/2-1,18,-1.9,W+2,2,3.8,'gld_',5),*two_(lambda s:A(s*W/4-3,19.6,-1.7,6,1.6,3.4,'gld_',5)),A(-1,20,-1.8,2,3,3.6,'gld_',6),
      # a stag's head, antlers to the corners
      A(-1.6,-12,-2.4,3.2,7,1.6,'gld_',5),A(-2.4,-6,-2.6,4.8,5,1.8,'gld_',5),A(-3.2,-2,-2.5,6.4,3.6,1.7,'gld_',6),*two_(lambda s:A(s*4.2-1.4,-.6,-2.3,2.8,1.4,1.5,'gld_',5)),*two_(lambda s:A(s*2.2-.7,1,-2.3,1.4,6,1.4,'gld_',6)),*two_(lambda s:A(s*4-1.8,6,-2.3,3.6,1.3,1.4,'gld_',6)),*two_(lambda s:A(s*5.6-.7,6.4,-2.3,1.4,8,1.4,'gld_',6)),*two_(lambda s:A(s*3.4-.6,7,-2.3,1.2,4.6,1.4,'gld_',6)),*two_(lambda s:A(s*7.2-1,10.4,-2.3,2.4,1.2,1.4,'gld_',6)),*two_(lambda s:GL(s*1.5-.6,-3.6,-2.9,1.2,1.1,.6,'azure',6))]
    P+=[('shield','foreL',(2,-13,-11.6),(74,-10,0),sd)]
    P+=tass('metal','snw_','gld_',3,11)+tab('body',-7.4,'wine',4,8.4,27,'gld_',[A(-2,-9,-1,4,1,.8,'gld_',6),A(-.6,-11,-1,1.2,5,.8,'gld_',6)],0)+tab('body',6.8,'wine',3,10,26,'gld_',(),0)
    P+=cape('body',24.6,8.2,27,64,7,'wine',4,10,0)+[('fc','body',(0,24,2),(0,0,0),[*oc(0,0,1,23,3.4,14,'whb_',5,'fur'),*oc(0,2.8,1.4,18,2.4,11,'whb_',6,'fur')]),*pr('bk','body',(8.6,24.6,-6.8),(0,0,0),[*dome(0,-1,0,4.4,2.4,3,2,'gld_',6)])]
    P+=leg(48,'metal','snw_','gld_','lth_');done('guardcaptain',P)
# ---- the Cursed Paladin: the plate has taken root
def paladin():
    Fl=lambda *a,**k:Lt(*a,**{'sp2':('gore',2,1.1),**k});V=lambda x,y,z,h,q=.7:GL(x,y,z,q,h,.6,'gore',5);fo=lambda *a,**k:oc(*a,'ill_',k.pop('t',3),'skin',sp2=('gore',2,1.1))
    P=[('body',None,(0,45,2),(30,0,0),[*oc(0,-3,0,16,5,12,'lth_',2,'skin'),*fo(0,1,0,14,6,10.6,t=2),*fo(0,6,-.4,17,5,12),*[N(-8.4+i*.3,2+i*2.6,-6.6,16.8-i*.6,1,1,'gore',2,'skin') for i in range(3)],*cone(0,10.6,-.2,20,26,6,2,'rst_',2,dr=.6),*oc(0,16.4,0,28,9,17,'rst_',3),*cone(0,25,.6,26,15,4,2,'rst_',3,dr=.66),*ring(0,15.8,0,28.6,1.2,17.6,'drk_',5),N(-5.6,8,-9,11.2,13,2.4,'pit',0,'chit'),N(-3.4,10.6,-8.8,6.8,7.4,1,'gore',3,'skin'),GL(-2,12.6,-9.1,4,4,.6,'gore',5),GL(-.9,11,-9.1,1.4,8,.6,'gore',4),*[Bo(q*4.6-3.2-q*.5*(i%2),8.6+i*3,-10.2+i*.1,6.4-i*.3,1.5,2.4,'bone',4+i%2) for q in(-1,1) for i in range(4)],*[Bo(q*1.7-.5,8+i*3,-10.6,1,3,1,'bone',6) for q in(-1,1) for i in range(4)],V(-11.6,17,-9,7),V(10.4,18,-9,6),V(8.2,11,-7,4),V(-9.4,11,-7,5)]),
      ('head','body',(0,26,-6),(-26,0,4),[*cone(0,-1,0,8.6,9.4,3,1,'rst_',2,dr=1.1),*oc(0,1.6,0,10,7.4,11,'rst_',3),*dome(0,8.8,.4,9.6,3.6,10.6,2,'rst_',3),*ring(0,7.8,-.2,10.6,1.5,11.8,'drk_',5),N(-1,7,-6.9,2,6,2,'drk_',5),N(-4.8,3.6,-6.2,9.6,3,1.6,'pit',0,'chit'),GL(-3.9,4.4,-6.5,2.6,1.2,.6,'gore',6),GL(1.6,4.8,-6.5,1.7,.9,.6,'gore',6),Bo(-4.4,.6,-6.8,8.8,2.8,2.4,'bone',4),*grin(-4,4,.9,-7.2,2.2,7),Fl(4.2,0,-4,1.4,7,7,'ill_',3),V(4.6,2,-5.9,4),N(3,8,-6,1,3,1,'pit',0,'chit')]),
      ('jaw','head',(0,-.6,-1.4),(24,0,0),[Bo(-3.8,-2.4,-5.6,7.6,2.4,7,'bone',4),*grin(-3.5,3.5,-.5,-6,2,6,True)]),
      *curl('hn','head',(4.4,8,-1),(-12,0,72),[(7,4,0),(7,3.4,(-12,0,-20)),(7,2.7,(-14,0,-24)),(6.4,2,(-12,0,-18)),(5.6,1.3,(-8,0,10))],'bone','bone',3,True),*curl('ho','head',(4.8,4.6,1),(-40,0,96),[(5,2.6,0),(5,2,(-14,0,-26)),(4.6,1.2,(-10,0,-22))],'bone','bone',3,True)]
    for i,(x,y,z,a,b,l) in enumerate(((-5,20,8,58,16,19),(5.4,19,8,62,-20,16),(0,22,7.6,46,2,23),(-9,13,8,74,30,13),(9.4,13,8,74,-30,13),(0,12,8,80,0,15))):P.append(spike(f'bk{i}','body',(x,y,z),(-a,0,-b),l,3.6,'bone',4,'bone'))
    P+=paul(1,(15,22,0),'metal','rst_','drk_',1.,(0,0,-10),2)+paul(-1,(16.6,24,0),'metal','drk_','rst_',1.4,(4,0,-20),3,ex=[V(-7,-7,-12.4,9),V(-1,-4,-12.4,8),V(5,-9,-11.6,6)])
    for i,(x,y,z,a,b,l) in enumerate(((-3,10,-4,-20,20,16),(-8,7,0,4,46,19),(-2,10,5,26,14,14),(-10,2,-3,-8,70,13),(3,11,0,0,-6,12))):P.append(spike(f'sp{i}','shR',(x,y,z),(a,0,-b),l,4,'bone',4,'bone'))
    P+=armr(1,(16,19,0),17,17,'metal','rst_','drk_','ill_',1.,(-34,0,16),(-30,0,0),hand='ill_')
    for i in range(4):P.append((f'cw{i}','handL',(-2.1+i*1.4,-8,-2),(-20,0,-6+i*4),[N(-.6,-3,-.7,1.2,3.4,1.4,'ill_',4,'skin'),N(-.4,-6.6,-.4,.8,4,.9,'pit',3,'chit')]))
    P+=[('armR','body',(-18,20,0),(-26,0,12),[*cone(0,-18,0,10,12,20,3,'ill_',3,'skin',sp2=('gore',2,1.1)),*ring(0,-13,0,12.6,5,12.6,'rst_',3),V(-3,-16,-6.2,9),V(2.4,-10,-6.2,7)]),
      ('foreR','armR',(0,-17.4,0),(-24,0,0),[*dome(0,-3,.6,13,6,13.4,3,'rst_',3),*cone(0,-17,0,12.6,13.6,15,3,'ill_',3,'skin',sp2=('gore',2,1.1)),*cone(0,-12,0,14,15,8,2,'rst_',3),*ring(0,-12.6,0,14.8,1.2,14.8,'drk_',5),*ring(0,-4.4,0,15.8,1.2,15.8,'drk_',5),*oc(0,-22,0,10.6,5.4,11.4,'gore',2,'skin'),V(-4,-16,-6.6,11),V(3,-14,-6.8,8)]),
      ]
    bl=[*oc(0,-8,0,6.4,9,12,'bone',3,'bone')]
    for i in range(7):W=14-i*1.25;y=-14-i*6.4;bl+=[D(-1.6,y,-W*.55,3.2,6.8,W*.8,'rst_',3+i%2),D(-.9,y,-W*.55-3,1.8,6.8,3.6,'irn_',5),D(-.4,y+(i%2)*.8,-W*.55-4.6,.8,6-(i%2),2,'irn_',7),GL(-1.9,y,-W*.1,3.8,6.8,1,'gore',5),Bo(-1,y+1,W*.25,2,2.6,4.4-(i%2)*1.4,'bone',5)]
    bl+=[D(-1.2,-58,-3.4,2.4,6,4.6,'rst_',4),D(-.7,-63,-3,1.4,6,3,'irn_',6),D(-.35,-66,-2.4,.7,4,1.6,'irn_',7)]
    P+=[('blade','foreR',(0,-20,0),(-74,0,4),bl)]
    for i in range(3):P+=[(f'tn{i}','foreR' if i else 'armR',(4-i*3,-10,-6),(-14,0,8-i*10),[N(-.9,-8,-.6,1.8,8.4,1.2,'gore',2,'skin')]),(f'tm{i}',f'tn{i}',(0,-7.6,0),(20,0,0),[N(-.6,-7,-.5,1.2,7.4,1,'gore',3,'skin')])]
    P+=tass('metal','rst_','drk_',2,12)+tab('body',-7,'wine',2,8,23)+tab('body',6.6,'wine',1,10,24)+cape('body',23,10.6,22,46,6,'wine',2,16,1.6,-32)
    P+=leg(45,'metal','rst_','drk_','ill_',px=7,a=1.08,sharp=1);done('cursedpaladin',P)
ALL=dict(grandmaster=('1. Магистр Павшего ордена',master),guardcaptain=('2. Капитан Королевской гвардии',captain),cursedpaladin=('3. Проклятый паладин',paladin))
def sheet(names,out,Z=900,cols=3,yaw=-28,bw=False):
    from PIL import Image,ImageDraw,ImageFont
    import subprocess
    beasts.A_='/tmp/prev/';F=ImageFont.truetype(subprocess.run(['fc-match','-f','%{file}','DejaVu Sans:bold'],capture_output=True,text=True).stdout,30);rows=-(-len(names)//cols);bh=Z+50
    g=np.linspace(0,1,bh)[:,None,None];bg=(np.array([58,66,76])*(1-g)+np.array([26,29,36])*g).astype(np.uint8);S=Image.new('RGB',(Z*cols,bh*rows))
    for i,n in enumerate(names):
        x,y=i%cols*Z,i//cols*bh;S.paste(Image.fromarray(np.repeat(bg,Z,1)),(x,y));q=beasts.preview(n,Z,yaw=yaw if not isinstance(yaw,dict) else yaw.get(n,-28));S.paste(q,(x,y+46),q);ImageDraw.Draw(S).text((x+Z/2,y+28),ALL[n][0],font=F,fill=(240,240,235),anchor='mm')
    S.save(out,quality=90)
if __name__=='__main__':
    for n in(sys.argv[2:] or ALL):ALL[n][1]()
    sheet(sys.argv[2:] or list(ALL),sys.argv[1])
