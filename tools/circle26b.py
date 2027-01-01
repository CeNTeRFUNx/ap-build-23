"""2.5: the rest of the new lords, from the same workshop as circle26."""
from circle26 import *
from circle26 import done,ALL,sheet
Wo=lambda *a,**k:N(*a,'wood',**k);Sk=lambda *a,**k:N(*a,'skin',**k);St=lambda *a,**k:N(*a,'stone',**k)
def crys(n,par,pv,rot,l,a,r,t=4,sub=2): # a crystal: eight-sided, pointed, small ones at its foot
    o=[*cone(0,-1,0,a*.86,a,l*.3,1,r,t-1,'glow' if 0 else 'metal',rust=0,rim=1),*cone(0,l*.27,0,a,a*.9,l*.4,2,r,t,rust=0,rim=1),*cone(0,l*.66,0,a*.8,a*.2,l*.34,3,r,t+1,rust=0,rim=1),GL(-a*.12,l*.1,-a*.52,a*.24,l*.55,.6,r,6)]
    P=[(n,par,pv,rot,o)]
    for i in range(sub):q=1-2*i;P.append((n+'s'+str(i),n,(q*a*.5,0,-a*.2),(-16,0,-34*q),[*cone(0,-.5,0,a*.5,a*.46,l*.32,1,r,t,rust=0,rim=1),*cone(0,l*.3,0,a*.4,a*.1,l*.18,2,r,t+1,rust=0,rim=1)]))
    return P
# ---- the Keeper of the Forbidden Tower: no face, a mirror; three rings of an astrolabe turn round him, books fly after him
def mage():
    P=[('body',None,(0,50,0),(4,0,0),[*oc(0,-3,0,13,5,10,'lth_',3,'skin'),*cone(0,2,0,11,13,12,3,'nav_',4,'cloth',.72),*cone(0,14,0,15,20,6,2,'nav_',4,'cloth',.62),*oc(0,20,0,20,4,12.6,'nav_',5,'cloth'),*ring(0,1.4,0,13.8,1.6,10.4,'gld_',5),*two_(lambda s:A(s*4.4-1,3,-7,2,20,1.2,'gld_',4)),N(-3.4,2,-6.9,6.8,21,1,'vio',0,'cloth'),*[GL(-.6,5+i*4,-7.3,1.2,1.2,.6,'vio',5) for i in range(4)],*oc(0,23.4,0,13,3,9,'gld_',4),A(-1.6,-2,-6.4,3.2,4,1.6,'gld_',6)]),
      ('head','body',(0,26,-1),(6,0,0),[*oc(0,-1,0,8.4,9,8.6,'pit',1,'cloth'),*oc(0,.4,-3.4,7,8.4,3,'irn_',6),N(-2.8,1,-5.3,5.6,6.8,.8,'icy_',6,'metal',rim=1),GL(-1.9,4,-5.6,1.2,1.2,.5,'vio',6),GL(.7,4,-5.6,1.2,1.2,.5,'vio',6),GL(-.3,1.4,-5.6,.6,2,.5,'vio',4),A(-3.8,7.6,-5.4,7.6,1,1.4,'gld_',5),A(-3.8,.2,-5.4,7.6,1,1.4,'gld_',5)]),
      ('hood','head',(0,1,1),(-6,0,0),[*two_(lambda s:N(s*5-1,-3,-5.6,2,12,11,'nav_',4,'cloth')),N(-5.6,8,-6.4,11.2,3,12,'nav_',5,'cloth'),N(-5,-3,3.8,10,12,2,'nav_',3,'cloth'),*two_(lambda s:A(s*5-.6,-3,-6.2,1.2,12,1,'gld_',5)),A(-5.8,10,-6.8,11.6,1.2,1.2,'gld_',5)]),('hoo2','hood',(0,10,4),(-30,0,0),[*cone(0,-1,0,8.4,5,7,2,'nav_',4,'cloth')]),('hoo3','hoo2',(0,5.6,0),(-34,0,0),[*cone(0,-.6,0,5,1.6,8,3,'nav_',4,'cloth'),GL(-.8,7,-.8,1.6,1.8,1.6,'vio',6)])]
    for s in(1,-1):
        n='L' if s>0 else 'R';P+=[('sh'+n,'body',(10.4*s,21,0),(0,0,-14*s),[*dome(0,-2,0,10,6,11,3,'nav_',5,'cloth'),*ring(0,-3,0,11,1.4,12,'gld_',5),GL(-.8,3.6,-1,1.6,1.6,1.6,'vio',6)]),('arm'+n,'body',(11*s,19,0),(-34,-6*s,-22*s),[*cone(0,-14,0,7,6,15,3,'nav_',4,'cloth')]),('fore'+n,'arm'+n,(0,-13.4,0),(-56,0,0),[*cone(0,-13,0,10.6,6.4,14,4,'nav_',4,'cloth'),*ring(0,-13.6,0,11.6,1.4,11.6,'gld_',5),*oc(0,-12.9,0,8.4,1,8.4,'pit',0,'cloth')]),*rag('sl'+n,'fore'+n,(0,-12,4),(-40,0,0),8,16,'nav_',4,8,s,fold=3),
          ('hand'+n,'fore'+n,(0,-13.6,0),(10,0,0),[Bo(-2,-3.4,-1.6,4,4,3.2,'bone',4)]),*[(f'fi{i}{n}','hand'+n,(-1.7+i*1.15,-3,-.6),(-10-i*4,0,(-9+i*6)),[Bo(-.45,-3,-.45,.9,3.4,.9,'bone',5),Bo(-.35,-5.8,-.1,.7,3.2,.8,'bone',6)]) for i in range(4)]]
    P+=[('orb','handR',(0,-10,-2),(0,0,0),[N(-3,-3,-3,6,6,6,'vio',4,'glow'),N(-2,-4,-2,4,8,4,'vio',5,'glow'),N(-4,-2,-2,8,4,4,'vio',5,'glow')])]
    def rg(n,par,pv,rot,R,a,k=16,nums=True):
        L=2*R*np.tan(np.pi/k)+.3;o=[(n,par,pv,rot,[])]
        for i in range(k//2):q=i/k*360;o.append((f'{n}_{i}',n,(0,0,0),(0,0,q),[A(-L/2,R-a/2,-a*.5,L,a,a,'gld_',4+i%2),A(-L/2,-R-a/2,-a*.5,L,a,a,'gld_',4+(i+1)%2),*([GL(-.7,R-.8,-a*.5-.4,1.4,1.4,.5,'vio',6)] if nums and i%2==0 else [])]))
        return o
    P+=rg('ra','body',(0,13,3),(0,0,0),30,2.2,20)+rg('rb','body',(0,13,3),(64,0,20),25,1.7,16)+rg('rc','body',(0,13,3),(70,60,0),21,1.4,16)
    IW.extend([w('ra',2,360,.004),w('rb',1,360,.006),w('rc',2,360,.008)])
    for i,(x,y,z,a) in enumerate(((23,26,-8,-30),(-25,8,-10,34),(20,-4,-12,-20))):
        P+=[(f'bo{i}','body',(x,y,z),(-54,a,i*9-9),[N(-5.4,-4,-1.2,5.2,8,1.4,'wine' if i!=1 else 'teal',3,'skin'),N(.2,-4,-1.2,5.2,8,1.4,'wine' if i!=1 else 'teal',3,'skin'),N(-4.9,-3.6,-2.6,4.8,7.2,1.6,'cream',4,'cloth'),N(.1,-3.6,-2.6,4.8,7.2,1.6,'cream',4,'cloth'),*[GL(-4.2+(j%2)*4.9,2-j//2*2,-2.9,3.4,.6,.5,'vio',5) for j in range(6)]])];IW.append(w(f'bo{i}',4,2.2,.05,i*2))
    for i in range(11):
        a=(i+.5)/11*6.283;q=f'sk{i}';P+=[(q,'body',(6*sin(a),-1,-4.6*cos(a)),(-9*cos(a),0,-9*sin(a)),[N(-3,-16,-2.2,6,16,4.4,'nav_',4-i%2,'cloth')]),(q+'b',q,(0,-15.6,0),(-5*cos(a),0,-5*sin(a)),[N(-4,-15,-2.4,8,15.4,4.8,'nav_',3-i%2,'cloth')]),(q+'c',q+'b',(0,-14.8,0),(-9*cos(a),0,-9*sin(a)),[N(-4.8,-13,-2,9.6,13.2,4,'nav_',2,'cloth',rag=1),*([GL(-.5,-9,-2.4,1,6,.5,'vio',4)] if i%2 else [])])];IW.extend([w(q,0,3,.05,i),w(q+'b',0,4,.05,i-.8),w(q+'c',0,6,.05,i-1.6)])
    P+=cape('body',22,6.4,22,50,6,'nav_',3,14,1.,-14)+[('glow','body',(0,-34,0),(0,0,0),[N(-3,-4,-3,6,4,6,'vio',4,'glow'),N(-1.6,-8,-1.6,3.2,5,3.2,'vio',5,'glow')])];done('towerkeeper',P)
# ---- the King under the Barrow: bronze, furs, a dragon-necked axe; what he was buried in
def barrow():
    B=lambda *a,**k:N(*a,'metal',**{'rust':.5,'rim':1,'sp2':('cpr_',4,1.0),**k})
    bn=lambda *a,**k:oc(*a,'whb_',k.pop('t',4),'bone')
    P=[('body',None,(0,46,0),(12,0,0),[*bn(0,-3,0,12,5,8,t=3),*bn(0,1,1.4,4.6,16,5,t=3),*[Bo(-3.4,2+i*3,-.6,6.8,1.6,5,'whb_',4+i%2) for i in range(4)],*oc(0,14,0,20,9,12,'pit',1,'chit'),*[Bo(q*6.4-5.2,12.6+i*2.7,-7.2+i*.2,10.4,1.5,1.7,'whb_',4+i%2) for q in(-1,1) for i in range(4)],*[Bo(q*10.6-.9,12.6+i*2.7,-6.4,1.8,1.5,12,'whb_',3+i%2) for q in(-1,1) for i in range(4)],Bo(-1.4,12,-7.6,2.8,11,1.4,'whb_',5),GL(-2.6,15,-4.6,5.2,5,5,'frost',5),*oc(0,23,0,22,2.4,11,'bone',4,'bone'),*oc(0,-2.6,0,14.6,3.4,10.4,'lth_',3,'skin'),B(-3.4,-3.4,-6.8,6.8,5,1.8,'gld_',5),GL(-1,-1.8,-7.2,2,1.8,.6,'frost',5),
      B(-6,6,-8.4,1.2,14,1,'gld_',4),B(4.8,6,-8.4,1.2,14,1,'gld_',4),*[B(-5+i*3.4,19.4-abs(i-1.5)*-1.2,-8.8,2.4,2.4,1,'gld_',6) for i in range(4)]]),
      ('head','body',(0,26.4,-2.4),(-6,0,0),[*bn(0,-1,0,9.6,8.6,10.4,t=5),Bo(-5,3.2,-6,10,2,2,'whb_',6),*two_(lambda s:N(s*2.5-1.6,.9,-5.7,3.2,2.7,1.2,'pit',0,'chit')),*two_(lambda s:GL(s*2.5-.8,1.5,-6,1.6,1.4,.6,'frost',6)),N(-.9,-1,-5.7,1.8,1.9,1,'pit',0,'chit'),*[Bo(-3.3+i*1.15,-2.6,-5.4,1,2,1.1,'whb_',6) for i in range(6)],*oc(0,5.4,0,11.4,3.4,12.2,'gld_',4,rust=.5,rim=1),*two_(lambda s:B(s*5.4-.8,-2,-3.4,1.6,8,5,'gld_',4)),B(-1,2,-6.9,2,6,1.6,'gld_',5),GL(-1,6.2,-6.8,2,2,.6,'frost',6)]),
      ('jaw','head',(0,-2,-.6),(14,0,0),[Bo(-3.7,-2.2,-5.2,7.4,2.2,6.4,'whb_',4),*[Bo(-3.2+i*1.15,-.5,-5.4,.9,1.6,1,'whb_',6) for i in range(6)]])]
    for i in range(8):
        a=i/8*6.283;l=8 if i in(0,2,6) else 5;P.append((f'cr{i}','head',(5.2*sin(a),8.4,-5.6*cos(a)),(11*cos(a),0,11*sin(a)),[B(-1.3,0,-.7,2.6,l*.5,1.4,'gld_',5),B(-.8,l*.46,-.5,1.6,l*.4,1,'gld_',6),GL(-.5,l*.84,-.4,1,1.2,.8,'frost',5)]))
    for i in range(7):P+=rag(f'bd{i}','jaw',(-3+i,-1.6,-4.6+abs(i-3)*.5),(6,0,(i-3)*-3),1.5,17-abs(i-3)*2.4,'slk_',3+i%2,7,i*.5,'fur')
    for s in(1,-1):
        n='L' if s>0 else 'R';P+=[('sh'+n,'body',(13.4*s,23,0),(0,0,-10*s),[*dome(0,-3,0,14,7.6,15,4,'brn_' if 0 else 'umber',3,'fur'),N(-7.4,-6,-7.8,14.8,4,15.6,'umber',2,'fur'),*dome(0,2,-3,8,4.4,8,3,'gld_',4,rust=.5,rim=1),B(-.8,3,-7.6,1.6,4,9,'gld_',6)]),spike('sq'+n,'sh'+n,(2*s,5.4,0),(0,0,30*s),9,2.6,'bone',5,'bone')]
        r1,f1=((-26,0,-14*s),(-60,12*s,0)) if s>0 else ((-34,0,-14*s),(-46,0,0))
        P+=[('arm'+n,'body',(14*s,20,0),r1,[*bn(0,-15,0,4,17,4),Bo(-2.8,-1.6,-2.8,5.6,3.6,5.6,'whb_',5)]),('fore'+n,'arm'+n,(0,-15,0),f1,[Bo(-2.8,-2.2,-2.8,5.6,4,5.6,'whb_',5),Bo(-2,-15,-1.6,1.7,14,2.4,'whb_',4),Bo(.4,-15,-1,1.7,14,2.2,'whb_',5),*cone(0,-13,0,6.6,8,8,2,'gld_',4,rust=.5,rim=1),*ring(0,-13.6,0,7.4,1,7.4,'gld_',6),*ring(0,-5.6,0,8.8,1,8.8,'gld_',6)]),('hand'+n,'fore'+n,(0,-15,0),(6,0,0),[Bo(-2.6,-3.6,-2,5.2,4,4,'whb_',4),*[Bo(-2.6+i*1.4,-6.2,-3.4,1.1,3.4,2.2,'whb_',5) for i in range(4)],*[Bo(-2.6+i*1.4,-6.8,-1.8,1.1,1.2,3.4,'whb_',4) for i in range(4)]])]
    ax=[*cone(0,-26,0,2.6,2.6,66,2,'oak_',3,'wood'),*[B(-1.7,-24+i*12,-1.7,3.4,1.6,3.4,'gld_',5) for i in range(6)],N(-1.6,-7,-1.6,3.2,13,3.2,'lth_',4,'rope'),*dome(0,-29,0,4,4,4,2,'gld_',5)]
    for s in(-1,1):
        for i in range(8):q=abs(i-3.5);W=13.5-q*q*.62;ax+=[B(-.9,26+i*2.6-.8*s*(0),(-W-1 if s<0 else 1),1.8,2.7,W,'gld_' if i%3 else 'cpr_',4),B(-.4,26+i*2.6,(-W-3 if s<0 else W),.8,2.7,3,'irn_',7)]
        ax+=[GL(-1.2,32,(-9 if s<0 else 5),2.4,6,1,'frost',5),GL(-1.2,34.4,(-12 if s<0 else 2),2.4,1,10,'frost',5)]
    ax+=[*oc(0,24,0,4.6,24,4.6,'gld_',4,rust=.5,rim=1),Bo(-1.6,48,-3,3.2,4,6,'whb_',5),Bo(-1.2,49,-7,2.4,2.6,5,'whb_',5),*two_(lambda s:GL(s*1.5-.3,50,-3,.6,1.2,1.2,'frost',6)),*two_(lambda s:Bo(s*1.4-.4,51.4,1,.8,4,1,'whb_',6))]
    P+=[('blade','handR',(0,-4.6,-1),(80,22,0),ax)]
    sd=[]
    for i in range(9):y=-13.5+i*3;W=2*float(np.sqrt(max(0,14.4**2-(y+1.5)**2)));sd+=[Wo(-W/2,y,-1,W,3.05,2,'nav_' if int((y+13.5)/3)%2 else 'wine',4+i%2)]
    for i in range(16):a=i/16*6.283;sd+=[B(14.2*sin(a)-2.6,14.2*cos(a)-1.6 if abs(cos(a))>.7 else 14.2*cos(a)-2.6,-1.6,5.2,3.2 if abs(cos(a))>.7 else 5.2,3.2,'gld_',4+i%2)]
    sd+=[*[B(-1,y,-1.7,2,9,1.2,'gld_',5) for y in(-13,4)],*[B(x,-1,-1.7,9,2,1.2,'gld_',5) for x in(-13,4)],B(-4,-4,-3,8,8,3,'gld_',4),B(-2.6,-2.6,-4.6,5.2,5.2,2,'gld_',5),GL(-1.2,-1.2,-5,2.4,2.4,.6,'frost',6),Ir(5,6,-5,.8,.8,9,'irn_',4),Wo(7,-6,-7,1,1,12,'oak_',5)]
    P+=[('shield','foreL',(1,-11,-5.4),(76,-10,0),sd)]+tass('metal','gld_','irn_',2,9)+tab('body',-6.6,'nav_',5,8,22)+tab('body',6.4,'umber',2,11,24)
    P+=cape('body',23.4,8,26,52,7,'nav_',5,12,1.,-8)
    for i in(0,1):
        s=1-2*i;P+=[(f'leg{i}',None,(5.2*s,44,0),(-10,0,3*s),[*bn(0,-22,0,4.4,23,4.4),Bo(-3,-2,-3,6,4,6,'whb_',5)]),(f'shin{i}',f'leg{i}',(0,-22,0),(18,0,-2*s),[Bo(-2.9,-2.4,-3.4,5.8,4.8,6,'whb_',5),*bn(0,-16,0,3.6,15,3.6),*cone(0,-16,0,7,8,12,3,'gld_',4,rust=.5,rim=1),*ring(0,-4.6,0,8.8,1.2,8.8,'gld_',6),B(-.7,-15,-4.8,1.4,11,1.4,'gld_',6)]),(f'paw{i}',f'shin{i}',(0,-15.6,0),(-10,0,0),[*oc(0,-6.9,.4,7.6,7,8,'umber',2,'fur'),N(-3.8,-6.9,-8,7.6,3.6,6,'lth_',3,'skin'),*[B(-3.2+j*2.4,-5.2,-9,1.8,2.2,2,'gld_',5) for j in range(3)]])]
    done('barrowking',P)
# ---- the Shaman of the marsh goblins, and what wears him afterwards
def shaman(mad=False):
    g='teal' if mad else 'moss';gl='ghost' if mad else 'fire';G=lambda *a,**k:Sk(*a[:6],g,*a[6:],**k);fo=lambda *a,**k:oc(*a,g,k.pop('t',3),'skin')
    H=40 if mad else 30;P=[('body',None,(0,H,0),(26 if mad else 20,0,0),[*fo(0,-3,0,16,8,13,t=3),*cone(0,4,0,17,20,8,3,g,3,'skin',.78),*oc(0,11,.6,20,6,14,g,2,'skin'),*[Bo(-6+i*2.2,8-abs(i-2.7)*.6,-8.6,1.7,4.4-(i%2),1.4,'bone',4+i%2) for i in range(6)],*oc(0,-3.6,0,17.4,3.4,14.4,'lth_',3,'skin'),*[Sk(q*8-.8,-2,-8,1.6,16,1.4,'lth_',4) for q in(-.75,.75)],*[N(-7+i*4.4,1+(i%2)*3,-7.8,2.4,1,.6,gl,3 if not mad else 6,'glow' if mad else 'skin') for i in range(4)]])]
    P+=[('head','body',(0,14,-7),(-20 if mad else -14,0,0),[*fo(0,-3,-1,14,10,13,t=4),*fo(0,6,0,12,2.6,11,t=5),G(-2.2,-1,-11.4,4.4,5,5,4),G(-1.5,-1.6,-14.4,3,3.4,4,5),G(-6.2,3.4,-8.6,12.4,2.4,3,2),*two_(lambda s:N(s*3.9-2,.6,-8.2,4,3.2,1.2,'pit',0,'chit')),*two_(lambda s:GL(s*3.9-1.5,1.5,-8.5,3,1.1,.6,gl,6)),*[N(q*4.6-1.6,-1-j*1.4,-8,3.2,.7,.6,'whb_',5,'cloth') for q in(-1,1) for j in range(2)]]),
      ('jaw','head',(0,-2.6,-2),(24 if mad else 12,0,0),[G(-5.6,-3,-6.4,11.2,3.2,8,3),*[Bo(-4.8+i*1.9,-.4,-6.6,1.2,1.8+(i%2)*1.2,1.2,'bone',5) for i in range(6)],*two_(lambda s:Bo(s*4.8-.9,-.6,-7.2,1.8,5.4,1.8,'bone',5))]),
      *pr('ear','head',(6.6,2.6,0),(-6,26,-6),[G(0,-2,-.8,7,5,1.6,4),G(6.6,-1,-.6,6,3.4,1.2,4),G(12,0,-.5,4,1.8,1,5),Sk(1,-1,-1.1,8,2.6,.6,'fles',4)]),*pr('er','ear',(8,-1,0),(0,0,0),[A(-.9,-3,-.3,1.8,2.4,.6,'gld_',5)])]
    # the crown: a stag's skull, feathers
    P+=[('mask','head',(0,7.4,-1),(-8,0,0),[Bo(-5,-1,-7,10,5,11,'bone',4),Bo(-3.2,-2,-13,6.4,4.4,7,'bone',5),Bo(-2.4,-2.6,-16,4.8,3.4,4,'bone',5),*two_(lambda s:N(s*3.6-1.4,.6,-7.4,2.8,2.4,1,'pit',0,'chit')),*two_(lambda s:GL(s*3.6-.6,1.2,-7.7,1.2,1.2,.6,gl,5)),*two_(lambda s:N(s*1.2-.6,-1,-16.3,1.2,1.2,.6,'pit',0,'chit'))]),*curl('ht','mask',(3.6,3,0),(-20,0,44),[(9,2.4,0),(8,2,(-6,0,-28)),(8,1.6,(-4,0,-16)),(6,1,(0,0,16))],'bone','bone',4,True),*pr('hu','ht1',(0,3,0),(0,0,46),[Bo(-.7,0,-.7,1.4,7,1.4,'bone',5)]),*pr('hv','ht2',(0,2,0),(-30,0,40),[Bo(-.6,0,-.6,1.2,6,1.2,'bone',5)])]
    for i in range(7):a=(i-3)*17;P+=rag(f'ft{i}','mask',((i-3)*1.5,3.4,2.6),(-164+abs(i-3)*3,0,a),2.8,17-abs(i-3)*1.6,('crimson' if i%2 else 'gld_') if not mad else ('teal' if i%2 else 'bone'),4,4,i*.6,'feather')
    for s in(1,-1):
        n='L' if s>0 else 'R';k=1.3 if mad else 1.;P+=[('sh'+n,'body',(10.6*s,12,0),(0,0,-12*s),[*dome(0,-3,0,10*k,7,11*k,3,g,3,'skin'),N(-5.6*k,-4,-6*k,11.2*k,3.4,12*k,'umber',3,'fur'),Bo(-2.4,3,-3,4.8,4.4,5,'bone',4),*two_(lambda q:N(q*1.1-.6,4.6,-3.3,1.2,1.4,.5,'pit',0,'chit'))]),
          ('arm'+n,'body',(11.6*s,10,0),((-20,0,-12*s) if s>0 else (-46,0,-12*s)),[*cone(0,-14*k,0,5.4*k,6.6*k,15*k,2,g,3,'skin')]),('fore'+n,'arm'+n,(0,-13.6*k,0),((-38,0,0) if s>0 else (-40,0,0)),[*cone(0,-14*k,0,5*k,6.4*k,15*k,3,g,4,'skin'),*ring(0,-12.6*k,0,7*k,4.4,7*k,'lth_',3),*[Bo(-3.8*k+j*2.4,-11.4*k,-4.4*k,1.4,3,1.2,'bone',5) for j in range(3)]]),('hand'+n,'fore'+n,(0,-13.6*k,0),(8,0,0),[*fo(0,-4*k,0,6*k,5*k,5*k,t=4)]),*[(f'fi{i}{n}','hand'+n,(-2.1*k+i*1.4*k,-3.6*k,-1.4),(-36 if s<0 and not mad else -14,0,-6+i*4),[G(-.7*k,-3.4*k,-.7*k,1.4*k,3.8*k,1.4*k,4),N(-.45*k,-6.2*k,-.4*k,.9*k,3.2*k,.9*k,'pit',3,'chit')]) for i in range(4)]]
    stf=[*cone(0,-26,0,2.4,3,58,4,'oak_',3,'wood'),Wo(-2.2,8,-1.2,1.4,6,1.4,'oak_',5),N(-1.9,-5,-1.9,3.8,10,3.8,'lth_',4,'rope'),*[N(-2,14+i*6,-2,4,1.4,4,'wine',4,'rope') for i in range(3)],*[Wo(q*3.6-1.1,31+i*3.2,-1.1,2.2,4,2.2,'oak_',4) for q in(-1,1) for i in range(3)],Wo(-4.6,30,-1.2,9.2,2.6,2.4,'oak_',4),Wo(-3,40,-1,2,3,2,'oak_',5),Wo(1,40,-1,2,3,2,'oak_',5),N(-2.3,33,-2.3,4.6,6,4.6,gl,5,'glow'),N(-1.4,32,-1.4,2.8,8.4,2.8,gl,6,'glow')]
    P+=[('blade','handR',(0,-4,-1),(84,0,-10),stf)]+[q for i in range(3) for q in rag(f'sf{i}','blade',(-3+i*3,31,1.6),(-70,0,(i-1)*10),1.8,12-i*2,'crimson' if not mad else 'teal',4,9,i,'feather')]
    P+=[(f'sku{i}','body',((-9,9.4)[i],-2,-3),(-8,0,0),[*[N(-.5,-4,-.5,1,4,1,'lth_',4,'rope')],Bo(-2.4,-8.6,-2.4,4.8,4.8,5,'bone',4),*two_(lambda q:N(q*1.1-.7,-7,-2.7,1.4,1.4,.5,'pit',0,'chit')),*([GL(-.5,-6.4,-2.9,1,1,.5,gl,5)])]) for i in(0,1)]
    P+=cape('body',13,7.4,20,H-6,6,'umber',3,14,1.5,-20,'fur')+tab('body',-7,'wine' if not mad else 'teal',3,10,19)+tab('body',7,'umber',2,12,18)
    if mad: # what wears him: arms of light out of the back, a second face over the head
        for s in(1,-1):
            n='L' if s>0 else 'R'
            for j in range(2):P+=[(f'ga{j}{n}','body',(6*s,10-j*6,7),(-10+j*12,0,(-106-j*22)*s),[*cone(0,-18,0,4.6,7,19,3,'ghost',4,'glow')]),(f'gb{j}{n}',f'ga{j}{n}',(0,-17.6,0),(-74,0,(14+j*6)*s),[*cone(0,-17,0,3.4,4.8,18,3,'ghost',5,'glow')]),*[(f'gc{j}{i}{n}',f'gb{j}{n}',(-1.6+i*1.6,-16.6,0),(-20,0,-20+i*20),[N(-.7,-7,-.7,1.4,7.4,1.4,'ghost',6,'glow')]) for i in range(3)]];IW.append(w(f'ga{j}{n}',2,6,.06,j+s))
        P+=[('soul','head',(0,15,9),(-14,0,0),[*cone(0,-6,0,7,15,5,2,'ghost',2,'glow'),*oc(0,-1,0,15,7,11,'ghost',3,'glow'),*cone(0,6,0,14,8,5,2,'ghost',3,'glow'),*two_(lambda q:N(q*3.9-2.4,.4,-6.2,4.8,2.6,1.4,'pit',0,'chit')),*two_(lambda q:N(q*5-1.2,2.4,-6.2,2.4,2,1.4,'pit',0,'chit')),*two_(lambda q:GL(q*4-1.7,1.1,-6.6,3.4,.9,.6,'ghost',7)),N(-4.4,-5.4,-5.6,8.8,4,1.6,'pit',0,'chit'),*[N(-4+i*1.9,-5.2+(i%2)*1.2,-6,1,2.4,.8,'ghost',7,'glow') for i in range(5)]]),*curl('so','soul',(5,8,0),(0,0,50),[(7,3,0),(7,2,(0,0,-26)),(6,1,(0,0,-22))],'ghost','glow',4,True)];IW.append(w('soul',4,2,.05))
        for i in range(5):P+=rag(f'sw{i}','soul',(-4+i*2,10,1),(-165,0,(i-2)*9),3,11+4*sin(i*2),'ghost',4,10,i,'glow')
    P+=[q for i in(0,1) for s in(1-2*i,) for q in[(f'leg{i}',None,(5.6*s,H-2,0),(-20,0,-5*s),[*cone(0,-(H-2)*.48,0,6,8.4,(H-2)*.48+2,3,g,3,'skin')]),(f'shin{i}',f'leg{i}',(0,-(H-2)*.47,0),(40,0,-3*s),[*cone(0,-(H-2)*.4,0,4.8,6.2,(H-2)*.4+1,3,g,4,'skin'),*ring(0,-(H-2)*.3,0,6.6,3,6.6,'lth_',3)]),(f'paw{i}',f'shin{i}',(0,-(H-2)*.38,0),(-20,0,-2*s),[*fo(0,-(H-2)*.155,-.6,7,(H-2)*.17,8,t=3),*[N(-3.4+j*2.5,-(H-2)*.155,-8.4,2.2,2.6,5,g,4,'skin') for j in range(3)],*[N(-3+j*2.5,-(H-2)*.155,-10.4,1.4,1.5,2.4,'pit',3,'chit') for j in range(3)]])]]
    done('marshshaman' if not mad else 'possessedshaman',P)
ALL.update(towerkeeper=('4. Хранитель Запретной башни',mage),barrowking=('5. Король под курганом',barrow),marshshaman=('6. Болотный шаман',shaman),possessedshaman=('7. Одержимый шаман',lambda:shaman(True)))
if __name__=='__main__':
    for n in(sys.argv[2:] or ALL):ALL[n][1]()
    sheet(sys.argv[2:] or list(ALL),sys.argv[1],cols=4,Z=800)
