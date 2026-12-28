"""1.10: bears, whales, sharks, everything that swims, and two lords of the deep: the megalodon and the kraken."""
import sys
from beasts18 import *
# colours chosen by hand: shadows lean to blue, lights to the sun
def ok_(L,C,h):
    h=np.radians(h);a,b=C*np.cos(h),C*np.sin(h);l=(L+.3963377774*a+.2158037573*b)**3;m=(L-.1055613458*a-.0638541728*b)**3;s=(L-.0894841775*a-1.291485548*b)**3
    c=np.array([4.0767416621*l-3.3077115913*m+.2309699292*s,-1.2684380046*l+2.6097574011*m-.3413193965*s,-.0041960863*l-.7034186147*m+1.707614701*s]).clip(0,1);return (np.where(c<.0031308,12.92*c,1.055*c**(1/2.4)-.055)*255).round()
def ramp_(n,h,c,lo,hi):
    d=((265-h+180)%360)-180;s=np.sign(d) if abs(d)>4 else 0;RP[n]=np.array([ok_(l,c*(1-abs(i/7-.45)**1.6),h+s*24*max(0,.5-i/7)*2-s*14*max(0,i/7-.5)*2) for i,l in enumerate(np.linspace(lo,hi,8))]).astype(np.uint8)
for q_ in (('orc_',266,.024,.13,.60),('gws_',240,.040,.24,.86),('tgs_',196,.055,.22,.84),('hms_',92,.050,.24,.86),('whs_',252,.080,.20,.82),('hbk_',246,.060,.17,.76),('spw_',30,.020,.22,.80),('nrw_',232,.018,.36,.95),('tun_',262,.105,.20,.84),('swf_',258,.085,.18,.80),('cat_',100,.045,.20,.78),('ang_',46,.045,.13,.62),('snf_',225,.022,.34,.94),('mnt_',266,.080,.17,.78),('sty_',78,.060,.30,.92),('wal_',44,.075,.26,.90),('sel_',238,.024,.28,.94),('oct_',32,.115,.22,.86),('sqd_',12,.105,.18,.80),('krk_',16,.125,.16,.80),('meg_',248,.055,.15,.74),('brb_',56,.065,.18,.84),('blb_',285,.018,.13,.58),('whb_',86,.018,.50,.99),('pir_',235,.050,.24,.86)):ramp_(*q_)
def fin2(h,l,back,th,c,steps=0,up=1,tip=None): # a blade standing on the back (or hanging, up=-1), leaning to the tail
    o=[];steps=max(3,min(9,round(h/2.)))
    for i in range(steps):
        f=1-i/steps;a=h/steps;o.append(B(-th/2*(.6+.4*f),(i*a if up>0 else -(i+1)*a)-.2,back*i/steps,th*(.6+.4*f),a+.4,l*(.22+.78*f),*(tip if tip and i==steps-1 else c),'scale'))
    return o
def pec(w_,d,back,th,c,steps=4,tip=None): # a blade to the side, x>0
    o=[];steps=max(3,min(9,round(w_/2.4)))
    for i in range(steps):
        f=1-i/steps;a=w_/steps;o.append(B(i*a-.2,-th/2*(.6+.4*f),back*i/steps,a+.4,th*(.6+.4*f),d*(.28+.72*f),*(tip if tip and i==steps-1 else c),'scale'))
    return o
def swim(n,wh,ru,en,r,t,W,H,L,belly,prof=((.62,.70),(.95,.95),(1,1),(.78,.74),(.44,.42)),dorsal=None,dz=0,fins=None,fz=0,fy=-.2,tail=(5,3,1),flat=0,mk=None,eye=None,ey=.12,ez=.45,mouth='fish',mx=(),hx=(),bx=(),b1=(),extra=(),idle=(),wob=9,f=.16,back2=None,patch=(),tw=128,clips=None,low=.20,y=None,anal=None,teeth=0,snout=None,rays=0,gills=0,jr=None):
    """a body of five rings from the snout to the root of the tail, sixteenths, drawn twice as fine. flat: the tail beats up and down (whales)"""
    W,H,L=W*2,H*2,L*2;m=marks(*mk[:2],n,*mk[2:]) if mk else {};m.pop('kf',None);ti=max(0,t-1);T0=(r,t);Y=(y*2 if y is not None else H*.55)
    CU=(0,.12,.345,.55,.745,.92,1);QW=[prof[0][0]*.62]+[p[0] for p in prof]+[prof[4][0]*.78];QH=[prof[0][1]*.66]+[p[1] for p in prof]+[prof[4][1]*.80];ST=(0,.24,.45,.65,.84);LN=(.24,.21,.20,.19,.16)
    def ring(i,z,l,**k): # every ring in slices, so that the body narrows little by little
        o=[];N=max(1,min(4,int(round(l/(5 if L<60 else 9)))));dk=(r,max(0,t-1))
        for j in range(N):
            u=ST[i]+LN[i]*(j+.5)/N;w_,h=W*np.interp(u,CU,QW),H*np.interp(u,CU,QH);z0,d=z+l*j/N,l/N;o+=[B(-w_/2,-h*.30,z0,w_,h*.60,d,r,t,'scale',**dict(m,**k)),B(-w_*.43,-h*.16,z0+.08,w_*.86,h*.56,d-.16,r,t,'scale',**m),B(-w_*.29,-h*.1,z0+.16,w_*.58,h*.60,d-.32,*dk,'scale',**m),B(-w_*.42,-h*.42,z0+.08,w_*.84,h*.24,d-.16,*belly,'scale'),B(-w_*.29,-h*.5,z0+.16,w_*.58,h*.24,d-.32,*belly,'scale'),B(-w_*.505,-h*.33,z0+.12,w_*1.01,h*(low-.03),d-.24,*belly,'scale')]
        return o
    a=[L*q for q in(.24,.21,.20,.19,.16)];E_=dict(eye=0)
    P=[('body',None,(0,Y,0),(0,0,0),ring(1,-a[1]*.9,a[1]+.4)+ring(2,a[1]*.1,a[2]+.4)+X2(b1))]
    hw,hh=W*prof[0][0],H*prof[0][1];hl=a[0]
    hb=[];N=5 if L>60 else 4
    for j in range(N):
        v0=j/N;u=.24*(1-v0-.5/N);w_,h=W*np.interp(u,CU,QW)*(.97 if j else .99),H*np.interp(u,CU,QH);z0=-hl*(j+1)/N;d=hl/N;lo=-h*.26 if j<2 else -hh*.18
        hb+=[B(-w_/2,lo,z0,w_,h*.30-lo,d+.02,r,t,'scale',**m),B(-w_*.41,lo+.2,z0+.1,w_*.82,h*.42-lo-.2,d-.1,r,t,'scale',**m),B(-w_*.27,h*.1,z0+.2,w_*.54,h*.40,d-.2,r,max(0,t-1),'scale',**m)]+([B(-w_*.505,lo-.3,z0+.1,w_*1.01,abs(lo)*.55,d-.2,*belly,'scale')] if j<2 else [])
    if snout:hb.append(B(-snout[0],-snout[1],-hl-snout[2]*2,snout[0]*2,snout[1]*2,snout[2]*2+2,r,t,'smooth'))
    e=eye or('void',0);zz=-hl*ez;ww=W*np.interp(.24*(1-ez-.04),CU,QW)*.475;s_=1.4 if W<8 else 2.2 if W<60 else 4.4
    hb+=[q for s in(-1,1) for q in([B(s*ww-.35,H*ey,zz-s_/2,.7,s_,s_,*e,'smooth')]+([B(s*ww-.45,H*ey+s_*.25,zz-s_*.25,.9,s_*.5,s_*.5,'void',0,'smooth')] if eye else [B(s*ww-.45,H*ey+s_*.55,zz-s_*.4,.9,s_*.3,s_*.3,'snowy',7,'smooth')]))]
    if gills:hb+=[B(s*W*np.interp(.24*(1-.06-i*.07),CU,QW)/2-.3,-H*.15,-hl*(.06+i*.07),.6,H*(.32-.02*i),max(.8,hl*.018),r,max(0,t-2),'smooth') for s in(-1,1) for i in range(gills)]
    P.append(('head','body',(0,0,-a[1]*.9),(0,0,0),hb+X2(hx)))
    jw,jl=hw*.86,hl*.72;jb=[B(-jw/2,-hh*.20,-jl,jw,hh*.18,jl+.4,*belly,'scale'),B(-jw*.38,-hh*.28,-jl*.92,jw*.76,hh*.12,jl,*belly,'scale'),B(-jw*.42,-hh*.05,-jl*.95,jw*.84,.06*hh,jl*.92,'gore',4,'flesh')]
    if teeth:
        q=teeth;jb+=[B(s*jw*.42-q*.3,-hh*.03,-jl*.96+i*q*1.25,q*.6,q*(1.1 if i%2 else .8),q*.6,'snowy',7,'smooth') for s in(-1,1) for i in range(int(jl*.7/(q*1.25)))]+[B(-jw*.36+i*q*1.1,-hh*.03,-jl*.98,q*.6,q*(1.1 if i%2 else .8),q*.6,'snowy',7,'smooth') for i in range(int(jw*.72/(q*1.1)))]
        P[-1][4].extend([B(s*hw*.44-q*.3,-hh*.18-q*(1. if i%2 else .7),-hl*.84+i*q*1.25,q*.6,q*1.1,q*.6,'snowy',7,'smooth') for s in(-1,1) for i in range(int(hl*.5/(q*1.25)))]+[B(-hw*.40+i*q*1.1,-hh*.18-q*(1. if i%2 else .7),-hl*.85,q*.6,q*1.1,q*.6,'snowy',7,'smooth') for i in range(int(hw*.8/(q*1.1)))])
    P.append(('jaw','head',(0,-hh*.02,-hl*.12),(jr or (6 if teeth else 2),0,0),jb+X2(mx)))
    z1=a[1]*.1+a[2];P+=[('tail','body',(0,0,z1),(0,0,0),ring(3,-.4,a[3]+.6)+X2(patch)),('tail2','tail',(0,H*.02,a[3]),(0,0,0),ring(4,-.4,a[4]+.6))]
    th,tl,tb=[q*2 for q in tail];q0=max(1.,W*.07);tc=back2 or T0
    if flat:P.append(('fluke','tail2',(0,0,a[4]-.4),(0,0,0),[b for s in(-1,1) for b in [dict(q,b=((-q['b'][0]-q['b'][3]) if s<0 else q['b'][0],)+tuple(q['b'][1:])) for q in pec(th,tl,tb,q0,tc)]]))
    else:P.append(('fluke','tail2',(0,0,a[4]-.4),(0,0,0),fin2(th,tl,tb,q0,tc)+fin2(th*(.72 if tb>1.5 else 1),tl*.9,tb*.8,q0,tc,up=-1)))
    if dorsal:h,l,bk=[q*2 for q in dorsal[:3]];P.append(('fin','body',(0,H*.42,dz*2),(0,0,0),fin2(h,l,bk,q0*(dorsal[3] if len(dorsal)>3 else 1),back2 or T0,steps=max(3,min(6,int(h/2.2)))) + ([B(-.3,h*.2,l*k/rays,.6,h*.9,.6,back2[0] if back2 else r,ti,'smooth') for k in range(rays)] if rays else [])))
    if fins:w_,d,bk=[q*2 for q in fins[:3]];P+=pr('flip','body',(W*.40,H*fy,-a[1]*.5+fz*2),(0,-10,-(fins[3] if len(fins)>3 else 24)),pec(w_,d,bk,q0,back2 or T0,steps=max(3,min(6,int(w_/2.4)))))
    if anal:h,l,bk=[q*2 for q in anal];P.append(('anal','tail',(0,-H*prof[3][1]*.4,a[3]*.3),(0,0,0),fin2(h,l,bk,q0*.8,back2 or T0,steps=3,up=-1)))
    P+=P2(extra);ax=0 if flat else 1
    I=[w('head',ax,wob*.35,f,1.4),w('body',ax,wob*.30,f,.7),w('tail',ax,wob,f,-.5),w('tail2',ax,wob*1.3,f,-1.2),w('fluke',ax,wob*1.7,f,-2.),w('jaw',0,2,.05)]+([w('flipL',2,8,f*.6),w('flipR',2,-8,f*.6)] if fins else [])+list(idle)
    G=[w('tail',ax,wob*.8,.9,-.5),w('tail2',ax,wob,.9,-1.2),w('fluke',ax,wob*1.2,.9,-2.)]
    C=clips or dict(hit=dict(head=K([0,0,0,0],[4,-14,0,0],[7,10,0,0],[14,0,0,0]),jaw=K([0,0,0,0],[4,38,0,0],[7,-2,0,0],[14,0,0,0]),body=K([0,0,0,0],[4,-6,0,0],[8,6,0,0],[14,0,0,0])))
    mob(n,wh,ru,en,P,idle=I,walk=G,clips=C,tw=tw)
SH=((.56,.50),(.92,.92),(1,1),(.68,.68),(.34,.34));FI=((.6,.6),(1,1),(.96,.96),(.62,.6),(.32,.34));WH=((.80,.80),(1,1),(1,1),(.70,.68),(.38,.34));wt=('snowy',7)
# ---- slices with corners cut, the old hide on them
def tl_(rows,r,t,pat='fur',n=None,ax='z',bel=None,dk=1,m={}):
    """rows: (place, width, height, middle); chunky slices, darker along the back, lighter under"""
    R_=np.array(rows,float);a,b=R_[0,0],R_[-1,0];n=n or max(2,int(round((b-a)/4.2)));o=[]
    for i in range(n):
        z,d=a+(b-a)*i/n,(b-a)/n;u=z+d/2;w_,h,c=[np.interp(u,R_[:,0],R_[:,k]) for k in(1,2,3)]
        L_=((1,.56,t),(.84,.82,t),(.56,1,max(0,t-dk)))
        for f,g,tt in L_:
            e=.0 if f==1 else .08 if f>.6 else .16
            o.append(B(-w_*f/2,c-h*g/2,z+e,w_*f,h*g,d-2*e,r,tt,pat,**m) if ax=='z' else B(-w_*f/2,z+e,c-h*g/2,w_*f,d-2*e,h*g,r,tt,pat,**m))
        if bel and ax=='z':o.append(B(-w_*.30,c-h*.5-.35,z+.2,w_*.60,h*.2,d-.4,*bel,pat))
    return o
def bear_(n,wh,ru,en,r,t,W,H,L,leg,hd,mz,mr,ear,belly,sock,hump=1.,chest=(),bib=()):
    """hump over the shoulders, a heavy rump, a skull that narrows into a long muzzle, round ears, flat feet with claws"""
    a,b,c=hd;ma,mb,mc=mz;y0=leg+H*.46;TL=lambda *q,**k:tl_(*q,**k)
    P=[('body',None,(0,y0,0),(0,0,0),TL([(-L*.50,W*.74,H*.78,0),(-L*.40,W*.92,H*.96,H*.04),(-L*.22,W*1.0,H*1.08*hump,H*.05),(0,W*.94,H*.92,0),(L*.20,W*1.0,H*.98,.0),(L*.38,W*.94,H*.94,-H*.01),(L*.50,W*.62,H*.70,-H*.02)],r,t,bel=belly)+list(chest)),
       ('head','body',(0,H*.20,-L*.46),(0,0,0),TL([(-c,a*.66,b*.66,-b*.05),(-c*.74,a*.90,b*.86,0),(-c*.40,a,b,b*.02),(0,a*1.02,b*1.02,0),(3,a*.94,b*.94,-1)],r,t,n=5)+TL([(-c-mc,ma*.62,mb*.62,-b*.20),(-c-mc*.6,ma*.82,mb*.86,-b*.18),(-c-mc*.1,ma,mb,-b*.15),(-c+2,ma*1.08,mb*1.08,-b*.12)],mr[0],mr[1],n=4,dk=0)
         +[B(-ma*.20,-b*.20+mb*.06,-c-mc-.7,ma*.40,mb*.26,1.8,'black',1,'smooth'),B(-ma*.12,-b*.20+mb*.26,-c-mc-.5,ma*.24,.5,1.,'koal',5,'smooth'),B(-ma*.27,-b*.20-mb*.20,-c-mc-.12,ma*.54,.55,mc*.5,mr[0],max(0,mr[1]-3),'smooth')]
         +[q for s in(-1,1) for q in(B(s*a*.27-1.1,b*.10,-c-.55,2.2,2.2,1.6,'void',0,'smooth'),B(s*a*.27-(.2 if s>0 else .8),b*.10+1.15,-c-.8,.9,.8,.5,'snowy',7,'smooth'),B(s*a*.27-1.7,b*.10+2.1,-c-.45,3.4,.8,1.4,r,max(0,t-1),'fur'))])]
    ew,eh=ear;P+=pr('ear','head',(a*.38,b*.42,-c*.30),(-6,-10,-20),[B(-ew*.5,0,-.8,ew,eh*.66,1.6,r,max(0,t-1),'fur'),B(-ew*.34,eh*.5,-.7,ew*.68,eh*.5,1.4,r,max(0,t-1),'fur'),B(-ew*.30,.4,-1.05,ew*.6,eh*.62,.4,mr[0],mr[1],'smooth')])
    lw=W*.36
    for i in range(4):
        s=1 if i%2==0 else -1;f=i<2;x=W*.30*s
        if f:P+=[(f'leg{i}',None,(x,leg*1.05,-L*.31),(5,0,0),TL([(-leg*.52,lw*.92,lw*.96,0),(-leg*.1,lw*1.04,lw*1.12,0),(leg*.40,lw*1.14,lw*1.34,0),(leg*.72,lw*.86,lw*1.0,.4)],r,t,ax='y',n=5,dk=0)),(f'shin{i}',f'leg{i}',(0,-leg*.50,0),(-6,0,0),TL([(-leg*.54,lw*.96,lw*1.0,0),(-leg*.34,lw*.84,lw*.86,0),(.6,lw*.92,lw*.94,0)],sock[0],sock[1],ax='y',n=3,dk=0)+[B(-lw*.52,-leg*.555,-lw*.86,lw*1.04,leg*.15,lw*1.34,*sock,'fur'),*[B(-lw*.46+k*lw*.235,-leg*.555,-lw*1.06,lw*.13,leg*.09,lw*.26,'bone',5,'smooth') for k in range(4)]])]
        else:P+=[(f'leg{i}',None,(x*1.02,leg*1.10,L*.30),(-16,0,0),TL([(-leg*.50,lw*.92,lw*1.06,0),(-leg*.2,lw*1.10,lw*1.44,0),(leg*.30,lw*1.22,lw*1.74,0),(leg*.62,lw*.90,lw*1.20,-.6)],r,t,ax='y',n=5,dk=0)),(f'shin{i}',f'leg{i}',(0,-leg*.46,1.),(30,0,0),TL([(-leg*.36,lw*.80,lw*.84,0),(1,lw*.94,lw*1.0,0)],sock[0],sock[1],ax='y',n=2,dk=0)),(f'paw{i}',f'shin{i}',(0,-leg*.32,0),(-14,0,0),TL([(-leg*.30,lw*.86,lw*.90,0),(1.,lw*.82,lw*.84,0)],sock[0],sock[1],ax='y',n=2,dk=0)+[B(-lw*.50,-leg*.315,-lw*.90,lw,leg*.14,lw*1.40,*sock,'fur'),*[B(-lw*.44+k*lw*.23,-leg*.315,-lw*1.08,lw*.13,leg*.09,lw*.26,'bone',5,'smooth') for k in range(4)]])]
    P.append(('tail','body',(0,H*.28,L*.48),(-40,0,0),TL([(0,W*.20,W*.20,0),(4.4,W*.12,W*.12,0)],r,max(0,t-1),n=2)))
    sw=lambda q,t0:K([0,0,0,0],[t0-5,0,0,0],[t0-1,-72,0,-14*q],[t0+2,26,0,8*q],[t0+6,0,0,0],[30,0,0,0])
    mob(n,wh,ru,en,P,idle=[w('head',1,9,.04),w('head',0,5,.05),w('body',4,.5,.05),w('earL',2,8,.14),w('earR',2,-8,.14,1),w('tail',1,12,.1)],walk=run4(25)+[w('body',2,2,1),w('head',0,4,2)],clips=dict(hit=dict(head=K([0,0,0,0],[4,-20,0,0],[7,26,0,0],[14,0,0,0]),leg0=K([0,0,0,0],[4,-64,0,0],[7,18,0,0],[14,0,0,0])),
      maul=dict(leg0=sw(1,8),leg1=sw(-1,14),head=K([0,0,0,0],[7,-14,16,0],[10,18,-10,0],[13,-10,-16,0],[16,18,10,0],[22,-24,0,0],[26,22,0,0],[30,0,0,0]),body=K([0,0,0,0],[8,-7,8,4],[14,-7,-8,-4],[21,-9,0,0],[25,6,0,0],[30,0,0,0])),sit=dict(body=K([0,-20,0,0,0,H*.10,0]),head=K([0,18,0,0]),leg2=K([0,-58,0,0,0,H*.18,-2]),leg3=K([0,-58,0,0,0,H*.18,-2]),shin2=K([0,20,0,0]),shin3=K([0,20,0,0]))),tw=256)
bear_('brown_bear',(1.4,1.5),'Бурый медведь','Brown Bear','brb_',4,27,25,46,19,(20,18,15),(11.4,9.4,10.4),('brb_',6),(6.4,6),('brb_',5),('brb_',2),1.06)
bear_('black_bear',(1.2,1.3),'Чёрный медведь','Black Bear','blb_',3,24,22,41,17,(18,16.4,13.4),(9.8,8,9.6),('brb_',5),(6.4,6.6),('blb_',2),('blb_',1),.98,chest=[B(-5,-6,-21.8,3.6,2.4,1,'cream',6,'smooth'),B(1.4,-6,-21.8,3.6,2.4,1,'cream',6,'smooth'),B(-2,-8,-21.6,4,2.6,1,'cream',6,'smooth')])
bear_('white_bear',(1.6,1.7),'Белый медведь','White Bear','whb_',6,29,27,54,22,(18.6,16.4,17),(10.6,8.8,12.6),('whb_',6),(5.4,5),('whb_',7),('whb_',5),1.0)
# ---- whales and their kind
swim('orca',(2.4,1.8),'Косатка','Orca','orc_',3,17,18,64,wt,WH,dorsal=(15,8,5),dz=-2,fins=(13,9,3,34),tail=(14,8,5),flat=1,teeth=1.6,tw=256,wob=7,f=.10,ey=-.04,ez=.58,hx=[B_(q*7.5-.7,.8,-8.4,1.4,3,5.4,'snowy',7) for q in(-1,1)],b1=[B_(-5.6,7.6,6,11.2,1.8,6,'koal',5)],patch=[B_(q*6.2-.9,-3.2,-1,1.8,4.2,8,'snowy',7) for q in(-1,1)])
swim('humpback',(3.4,2.6),'Горбатый кит','Humpback Whale','hbk_',2,27,25,112,('hbk_',6),((.78,.62),(.96,.92),(1,1),(.70,.68),(.34,.32)),dorsal=(4,8,4,1.6),dz=12,fins=(36,9,5,22),tail=(24,11,7),flat=1,tw=512,wob=5,f=.055,ey=-.12,ez=.30,low=.34,hx=[B_(-9+i*5.6,(6.2,7,7,6.2)[i],-22+(i%2)*4+j*6,1.4,1.2,1.4,'hbk_',4) for i in range(4) for j in range(3)],mx=[B_(-7+i*2.8,-6.6,-18,1,1,18,'hbk_',4) for i in range(6)],b1=[B_(-8+i*3.2,-13.4,-20,1.2,1,26,'hbk_',4) for i in range(6)]+[B_(q*13-.8,-4+i*3,-8+i*5,1.8,2,2,'bone',5) for q in(-1,1) for i in range(3)])
swim('sperm_whale',(3.2,2.8),'Кашалот','Sperm Whale','spw_',3,24,27,112,('spw_',4),((1.12,1.12),(1.06,1.06),(.96,.94),(.66,.62),(.32,.30)),dorsal=(3.4,9,4,2),dz=16,fins=(12,9,3,30),tail=(22,11,6),flat=1,tw=512,wob=5,f=.055,ey=-.18,ez=.24,b1=[B_(-7+i*4,(2+i*2)-4,-4+i*7,1,1.4,9,'spw_',1) for i in range(0)],hx=[B_(q*13.4-.3,-3+i*3.4,-20+i*5,.8,.7,8,'spw_',6) for q in(-1,1) for i in range(3)]+[B_(-6,13.4,-25,3.4,1.4,3,'spw_',1)])
swim('narwhal',(1.6,1.2),'Нарвал','Narwhal','nrw_',5,13,13,46,wt,WH,fins=(7,5,2,34),tail=(9,6,3),flat=1,mk=('spot',[('nrw_',2)],4),wob=8,f=.10,ey=.0,ez=.5,tw=256,extra=[('horn','head',(1,1,-11),(-6,0,0),[B(-1+i*.12,-1+i*.12,-5*(i+1),2-i*.26,2-i*.26,5.3,'bone',5+(i%2),'bone') for i in range(7)])])
# ---- sharks
G_=dict(gills=5,teeth=1.4,wob=9,f=.10,tw=256,ey=.12,ez=.62)
swim('great_white',(2.2,1.6),'Белая акула','Great White Shark','gws_',4,15.6,16,62,wt,SH,dorsal=(12,10,6),dz=-1,fins=(17,8,6,24),tail=(14,7,8),anal=(3,3,2),low=.26,snout=(3.4,2.4,1),**G_)
swim('tiger_shark',(2.0,1.4),'Тигровая акула','Tiger Shark','tgs_',4,14.6,14,58,('cream',6),SH,dorsal=(10,9,6),dz=-1,fins=(15,7,6,22),tail=(15,6,9),anal=(3,3,2),low=.24,mk=('mack',[('tgs_',1)],5),snout=(4.4,2,1),**G_)
swim('hammerhead',(1.9,1.2),'Рыба-молот','Hammerhead','hms_',4,12,13,54,('cream',7),SH,dorsal=(13,7,6),dz=-3,fins=(12,6,4,26),tail=(15,6,9),anal=(3,3,2),low=.24,hx=[B_(-14,-1,-13.4,28,2.8,6,'hms_',4),B_(-13,-.4,-14.6,26,1.8,2,'hms_',4),B_(-12,-1.8,-12.8,24,1.2,5,'cream',7)]+[b for q in(-1,1) for b in(B_(q*14.4-.9,-.9,-12.8,1.8,2.6,3.4,'hms_',5),B(q*15.2-.4,-.1,-12,.8,1.4,1.4,'void',0,'smooth'))],**dict(G_,teeth=1.1))
swim('whale_shark',(3.2,2.0),'Китовая акула','Whale Shark','whs_',3,26,20,108,wt,((.90,.62),(1,.92),(1,1),(.66,.70),(.32,.36)),dorsal=(10,11,7),dz=8,fins=(24,11,8,22),tail=(22,8,11),anal=(4,4,2),low=.24,mk=('spot',[('snowy',6)],7),gills=5,wob=6,f=.05,ey=-.02,ez=.80,tw=512)
swim('swordfish',(1.6,1.0),'Рыба-меч','Swordfish','swf_',3,8,10,42,('koal',6),SH,dorsal=(11,6,7),dz=-8,fins=(9,3.4,5,40),tail=(11,3.6,8),anal=(3,2.4,2),ey=.14,ez=.50,eye=('koal',6),wob=9,f=.16,extra=[('horn','head',(0,.4,-9),(0,0,0),[B(-1.1+i*.12,-.6+i*.06,-5.4*(i+1),2.2-i*.3,1.2-i*.14,5.8,'koal',3+(i%2),'smooth') for i in range(5)])])
# ---- fish
swim('tuna',(1,.8),'Тунец','Tuna','tun_',3,7.4,9,27,('koal',7),SH,dorsal=(4,4,2),dz=-3,fins=(6,2.6,3,30),tail=(8,2.6,5),anal=(4,2,3),ez=.55,eye=('koal',6),wob=9,f=.22,extra=[('finlets','tail',(0,2.6,0),(0,0,0),[B(-.3,-.4,i*2,.6,1.4,1,'gold',5,'smooth') for i in range(4)]+[B(-.3,-6,i*2,.6,1.4,1,'gold',5,'smooth') for i in range(4)])])
swim('barracuda',(1.1,.6),'Барракуда','Barracuda','koal',5,4.6,5.6,36,wt,((.76,.72),(1,1),(1,1),(.8,.76),(.42,.44)),dorsal=(3.4,3,2),dz=4,fins=(3,2.4,1,40),tail=(5,3,3),anal=(3,2.6,2),mk=('mack',[('koal',2)],5),teeth=.9,ez=.45,eye=('gold',5),wob=8,f=.18,snout=(1.5,1.3,1.6))
swim('lionfish',(.8,.8),'Крылатка','Lionfish','gore',3,5,7,14,('cream',6),FI,dorsal=(5,7,1),dz=-4,fins=(9,7,2,10),tail=(3.4,4,1),anal=(3,3,1),mk=('mack',[('snowy',7)],3),back2=('gore',4),ez=.45,wob=7,f=.09,extra=[('spines','body',(0,3,-4),(0,0,0),[B(-.25,0,i*1.4,.5,9-abs(i-3),.5,*(('snowy',7) if i%2 else ('gore',4)),'smooth') for i in range(8)]),*pr('ray','body',(2,-.6,-1.6),(0,-14,8),[B(1,-.2,i*1.3,10-i*.8,.5,.5,*(('snowy',7) if i%2 else ('gore',3)),'smooth') for i in range(6)])],idle=[w('rayL',2,10,.09),w('rayR',2,-10,.09)])
swim('clownfish',(.4,.4),'Рыба-клоун','Clownfish','fire',4,3,4.4,8,('fire',5),FI,dorsal=(1.8,4,.6),dz=-2,fins=(2.4,2,.6,30),tail=(2,2,.6),anal=(1.6,2,.4),ez=.5,wob=12,f=.3,b1=[B_(-1.56,-2.1,.7,3.12,4.5,1.,'snowy',7)])
swim('parrotfish',(.7,.7),'Рыба-попугай','Parrotfish','teal',4,4.6,7,17,('pink',4),FI,dorsal=(2.4,9,.8),dz=-5,fins=(4,3,1,26),tail=(4,3.6,1),anal=(2.2,4,.6),mk=('spot',[('lilac',5)],3),back2=('lilac',5),ez=.5,eye=('gold',6),wob=10,f=.2,snout=(1.2,1.3,.6))
swim('blue_tang',(.5,.5),'Синий хирург','Blue Tang','sky_',3,2.8,6,11,('sky_',4),((.6,.7),(1,1),(.96,1),(.6,.62),(.32,.3)),dorsal=(1.6,7,.6),dz=-4,fins=(2.6,2,.6,26),tail=(3,2.6,1),anal=(1.4,4,.4),mk=('patch',[('black',2)],4),back2=('gold',5),ez=.5,wob=11,f=.26)
swim('moorish_idol',(.5,.7),'Мавританский идол','Moorish Idol','snowy',7,2.8,8,10,('gold',6),((.5,.45),(1,.95),(.9,1),(.5,.5),(.3,.3)),dorsal=(9,5,8),dz=-3,fins=(2.4,2,.6,26),tail=(2.6,2.4,.6),anal=(3,3,2),ez=.4,wob=8,f=.2,hx=[B_(-1.5,-3.2,-1.4,3,6.8,1.5,'black',2)],b1=[B_(-1.5,-3.7,2.2,3,7.8,2,'black',2)],snout=(.7,.7,1.2))
swim('piranha',(.5,.5),'Пиранья','Piranha','pir_',4,4,6.4,11,('gore',4),((.8,.86),(1,1),(.9,.92),(.56,.54),(.3,.3)),dorsal=(2,3,1),fins=(2.4,2,.6,30),tail=(3,2.4,1),anal=(1.6,3,.6),low=.36,teeth=.9,ez=.6,eye=('gore',5),wob=12,f=.34,back2=('gore',4))
swim('catfish',(1.2,.8),'Сом','Catfish','cat_',3,10,9,34,('cream',5),((1,.72),(1.04,.96),(.86,.9),(.56,.66),(.3,.5)),dorsal=(3,2.4,1),dz=-4,fins=(5,3.4,1,16),tail=(3.4,4,.6),anal=(2.4,9,.6),mk=('patch',[('cat_',1)],4),ey=.14,ez=.7,eye=('gold',5),wob=9,f=.10,extra=[*pr('barb','head',(4,-1,-7),(24,-50,-14),[B(-.4,-.4,-9,.8,.8,9.4,'cat_',2,'smooth'),B(-.25,-.3,-14,.5,.5,5.4,'cat_',3,'smooth')]),*pr('barb2','head',(2,-2.6,-7),(44,-20,0),[B(-.3,-.3,-5.6,.6,.6,6,'cat_',2,'smooth')])],idle=[w('barbL',1,10,.09),w('barbR',1,-10,.09)])
swim('sunfish',(1.4,2.2),'Рыба-луна','Ocean Sunfish','snf_',5,7,26,24,('snf_',6),((.8,.52),(1,.86),(1,1),(.8,.92),(.5,.80)),dorsal=(17,6,5),dz=4,fins=(4,4,1,20),tail=(6,3,.4),mk=('patch',[('snf_',3)],5),anal=(15,6,5),ez=.6,ey=.04,wob=5,f=.07,tw=256,snout=(1.2,1.4,.8))
swim('anglerfish',(.9,.9),'Удильщик','Anglerfish','ang_',1,11,12,18,('ang_',2),((1.1,1.02),(1,1),(.84,.82),(.5,.5),(.28,.28)),dorsal=(2,3,1),dz=3,fins=(3.4,3,1,20),tail=(4,3.4,1),anal=(2,2,1),teeth=2.2,ez=.72,ey=.22,eye=('ice_',6),wob=8,f=.08,mk=('spot',[('ang_',0)],3),extra=[('lure','head',(0,5,-2),(34,0,0),[B(-.4,-.5,-.5,.8,8,.8,'ang_',2,'smooth')]),('lure2','lure',(0,7.4,0),(62,0,0),[B(-.35,-.4,-.35,.7,6,.7,'ang_',2,'smooth'),B(-1.3,5,-1.3,2.6,2.6,2.6,'ice_',7,'smooth',x='glow')])],idle=[w('lure',0,7,.05),w('lure2',0,14,.07,1)])
# ---- everything with other ideas about a body
def ray_(n,wh,ru,en,r,t,W,D,L,belly,horns=0,tail=14,mk=None,sting=0,fl=(24,.09),eye=('void',0)):
    m=marks(*mk[:2],n,*mk[2:]) if mk else {};m.pop('kf',None);O=lambda *a,**k:B(*[q*2 for q in a[:6]],a[6],a[7],'scale',**k)
    P=[('body',None,(0,D*2,0),(0,0,0),[O(-W*.16,-D*.4,-L*.42,W*.32,D*.8,L*.86,r,t,**m),O(-W*.22,-D*.26,-L*.34,W*.44,D*.5,L*.7,r,t,**m),O(-W*.20,-D*.46,-L*.36,W*.4,D*.24,L*.7,*belly),*[O(q*W*.15-.7,D*.3,-L*.36,1.4,1.4,1.8,r,max(0,t-1)) for q in(-1,1)],*[O(q*W*.15-(.2 if q>0 else .6)+q*.5,D*.3+.4,-L*.35,.8,.8,.9,*eye) for q in(-1,1)],*[O(q*W*.10-W*.03,-D*.48,-L*.16+i*1.6,W*.06,.2,.6,r,max(0,t-2)) for q in(-1,1) for i in range(4)]]),
       ('jaw','body',(0,-D*.4,-L*.6),(0,0,0),[O(-W*.10,-.4,-L*.06,W*.2,.8,2,*belly)])]
    a=W*.30;P+=pr('wing','body',(W*.34,0,0),(0,0,0),[O(-1,-D*.18,-L*.34,a*.52+1,D*.36,L*.64,r,t,**m),O(a*.5,-D*.14,-L*.26,a*.5,D*.28,L*.50,r,t,**m),O(-1,-D*.24,-L*.30,a*.9,D*.1,L*.54,*belly)])
    P+=pr('wingtip','wing',(a*2,0,0),(0,0,0),[O(-.3,-D*.11,-L*.17,a*.4+.3,D*.22,L*.36,r,t,**m),O(a*.38,-D*.08,-L*.06,a*.36,D*.16,L*.24,r,t,**m),O(a*.7,-D*.05,.4,a*.3,D*.1,L*.13,r,max(0,t-1)),O(-.3,-D*.15,-L*.13,a*.66,D*.07,L*.28,*belly)])
    if horns:P+=pr('horn','body',(W*.24,0,-L*.70),(0,8,0),[O(-.8,-1.2,-5,1.6,2.4,6,r,t),O(-.7,-1.5,-5.2,1.4,.8,5,*belly)])
    par,pv='body',(0,0,L*.84)
    for i in range(3):
        q='tail' if i==0 else f'tail{i+1}';s=1.7-.5*i;P.append((q,par,pv,(0,0,0),[O(-s/2,-s/2,-.4,s,s,tail/3+.4,r,max(0,t-1))]+([O(-.3,s*.3,1,.6,.6,4.6,'bone',6)] if sting and i==1 else [])));par,pv=q,(0,0,tail/3*2)
    A,f=fl;mob(n,wh,ru,en,P,idle=[w('wingL',2,A,f),w('wingR',2,-A,f),w('wingtipL',2,A*1.2,f,-1.),w('wingtipR',2,-A*1.2,f,-1.),w('tail',1,8,f),w('tail2',1,10,f,-.8),w('tail3',1,12,f,-1.6),w('body',4,1.,f,1.5)],walk=[],clips=dict(hit=dict(body=K([0,0,0,0],[4,-18,0,0],[8,16,0,0],[14,0,0,0]),tail=K([0,0,0,0],[4,40,0,0],[8,60,0,0],[14,0,0,0]))),tw=256)
ray_('manta',(3.0,.7),'Манта','Manta Ray','mnt_',2,60,7,30,wt,horns=1,tail=24,mk=('patch',[('koal',6)],6))
ray_('stingray',(1.3,.4),'Скат-хвостокол','Stingray','sty_',3,26,4,20,('cream',6),tail=26,mk=('spot',[('sky_',4)],4),sting=1,fl=(16,.16),eye=('gold',5))
def seal_(n,wh,ru,en,r,t,W,H,L,hd,belly,tusk=0,mk=None,wh_=('snowy',7)):
    m=marks(*mk[:2],n,*mk[2:]) if mk else {};m.pop('kf',None);W,H,L=W*2,H*2,L*2;a,b,c=[q*2 for q in hd];TL=lambda q,rr=r,tt=t,**k:tl_(q,rr,tt,m=m,**k);mz=belly
    P=[('body',None,(0,H*.50,0),(0,0,0),TL([(-L*.30,W*.80,H*.84,H*.05),(-L*.16,W*.98,H*1.,0),(0,W,H*.96,0),(L*.14,W*.88,H*.80,-H*.08),(L*.24,W*.70,H*.64,-H*.15)],bel=belly)),
       ('neck','body',(0,H*.12,-L*.26),(16,0,0),TL([(-L*.16,a*1.0,b*1.06,H*.12),(-L*.05,W*.72,H*.76,H*.05),(3,W*.78,H*.82,0)],n=3,bel=belly)),
       ('head','neck',(0,H*.18,-L*.13),(-16,0,0),TL([(-c,a*.72,b*.70,-b*.05),(-c*.66,a*.94,b*.92,0),(-c*.2,a,b,0),(3,a*.94,b*.96,0)],n=4)+tl_([(-c-5,a*.44,b*.36,-b*.18),(-c-2,a*.64,b*.50,-b*.16),(-c+2,a*.70,b*.54,-b*.14)],*mz,n=3,dk=0)
         +[B(-1.6,-b*.08,-c-5.7,3.2,2,1.2,'void',0,'smooth')]+[q for s_ in(-1,1) for q in(B(s_*a*.28-1.5,b*.06,-c-.7,3,3,2.,'void',0,'smooth'),B(s_*a*.28-(.2 if s_>0 else 1.1),b*.06+1.6,-c-.95,1.2,1.1,.5,*wh_,'smooth'))]+[B(s_*a*.20+(0 if s_>0 else -5.4),-b*.30+i*1.4,-c-3.6,5.4,.32,.32,'cream',6,'smooth') for s_ in(-1,1) for i in range(3)]+[B(s_*a*.15-a*.11,-b*.36,-c-5.4,a*.22,b*.24,3,*mz,'fur') for s_ in(-1,1)]
         +([B(s_*a*.17-1.3+j*.18,-b*.36-tusk*.7*(j+1),-c-4.4+j*.4,2.6-j*.5,tusk*.72,2.4-j*.5,'bone',5+j//2,'bone') for s_ in(-1,1) for j in range(3)] if tusk else []))]
    P+=pr('flip','body',(W*.44,-H*.34,-L*.17),(0,-34,-20),[B(i*L*.045,-1.3+i*.16,-L*.045+i*L*.014,L*.05,2.6-i*.32,L*.12-i*L*.012,r,max(0,t-1-(i>2)),'fur') for i in range(5)])
    P+=[('tail','body',(0,-H*.13,L*.22),(-4,0,0),TL([(0,W*.72,H*.66,0),(L*.10,W*.46,H*.44,-H*.05),(L*.16,W*.32,H*.30,-H*.09)],n=4)),('tail2','tail',(0,-H*.10,L*.15),(-2,0,0),TL([(0,W*.32,H*.28,0),(L*.05,W*.24,H*.20,0)],n=2))]+pr('fluke','tail2',(W*.05,0,L*.04),(0,20,0),[B(-W*.07+i*.4,-1.1,i*L*.032,W*.13+i*W*.018,2.2-i*.3,L*.036,r,max(0,t-1-(i>1)),'fur') for i in range(4)])
    mob(n,wh,ru,en,P,idle=[w('head',1,8,.05),w('neck',0,4,.05),w('tail2',0,4,.07),w('body',4,.5,.06)],walk=[w('flipL',1,26,.8),w('flipR',1,-26,.8),w('body',0,4,.8),w('neck',0,-6,.8),w('tail',0,10,.8,1),w('tail2',0,14,.8,.2)],clips=dict(hit=dict(neck=K([0,0,0,0],[4,-24,0,0],[8,20,0,0],[16,0,0,0])),maul=dict(neck=K([0,0,0,0],[7,-30,0,0],[10,26,0,0],[13,-26,8,0],[16,26,0,0],[20,-34,0,0],[24,32,0,0],[30,0,0,0]),body=K([0,0,0,0],[8,-6,0,0],[11,5,0,0],[20,-9,0,0],[24,7,0,0],[30,0,0,0]))),tw=256)
seal_('seal',(1,.8),'Тюлень','Seal','sel_',5,12,11,30,(8,7.6,7.4),('sel_',6),mk=('spot',[('sel_',2)],4))
seal_('walrus',(1.6,1.4),'Морж','Walrus','wal_',4,21,19,42,(11.4,10.4,8.6),('wal_',5),tusk=10)
def tents(n_,par,rad,y,L,th,c,suck,seg=4,down=38,z0=0,lean=13): # arms in a ring, thinner towards the end; returns parts and their motion
    P=[];M=[]
    for i in range(n_):
        a=360/n_*i+180/n_;s=np.radians(a);p_,pv=par,(np.sin(s)*rad,y,z0+np.cos(s)*rad)
        for j in range(seg):
            f=1-(j+.1)/(seg+.3);q=f'arm{i}_{j}';h=th*f;l=L/seg;P.append((q,p_,pv,((-down,a,0) if j==0 else (lean,0,0)),[B(-h/2,-h/2,-.6,h,h,l+1.,c[0],c[1],'plush'),B(-h*.36,-h*.62,0,h*.72,h*.3,l,*suck,'plush'),*[B(-h*.22,-h*.74,l*(k+.3)/3,h*.44,h*.2,l*.17,suck[0],min(7,suck[1]+1),'smooth') for k in range(3)]]));M+=[w(q,0,7+3*j,.07,-j*.9+i*.8),w(q,1,4+2*j,.05,-j*.7+i*1.3)];p_,pv=q,(0,0,l)
    return P,M
def octo(n,wh,ru,en,c,suck,H,Wd,L,arms,eye,mk=None,pt=0,extra=(),glow=0,tw=256,seg=5,down=38):
    m=marks(*mk[:2],n,*mk[2:]) if mk else {};m.pop('kf',None);T_,M=tents(arms,'body',Wd*.30,0,L,Wd*.30,c,suck,seg,down);TL=lambda q,**k:tl_(q,*c,pat='plush',ax='y',m=m,**k)
    P=[('body',None,(0,L*.36,0),(0,0,0),TL([(-Wd*.18,Wd*.72,Wd*.72,0),(Wd*.02,Wd*.98,Wd*.96,0),(Wd*.30,Wd*.72,Wd*.72,0)],n=4)),('mantle','body',(0,Wd*.24,Wd*.06),(-22,0,0),TL([(0,Wd*.72,Wd*.72,0),(H*.22,Wd*1.0,Wd*.94,0),(H*.46,Wd*1.12,Wd*1.04,0),(H*.72,Wd*.96,Wd*.9,0),(H*.90,Wd*.62,Wd*.58,0),(H,Wd*.34,Wd*.32,0)],n=max(6,int(H/4.4)))+list(extra))]+pr('eye','body',(Wd*.40,Wd*.18,-Wd*.26),(0,-24,0),[B(-Wd*.12,-Wd*.14,-Wd*.12,Wd*.22,Wd*.28,Wd*.24,*c,'plush'),B(-Wd*.08,-Wd*.18,-Wd*.09,Wd*.16,Wd*.36,Wd*.18,*c,'plush'),B(Wd*.05,-Wd*.09,-Wd*.09,Wd*.09,Wd*.18,Wd*.18,*eye,'smooth'),B(Wd*.07,-Wd*.022,-Wd*.08,Wd*.08,Wd*.05,Wd*.16,'void',0,'smooth')])+T_
    mob(n,wh,ru,en,P,idle=M+[w('mantle',0,4,.06),w('mantle',2,3,.045),w('body',4,1.4,.06)],walk=[],clips=dict(hit=dict(body=K([0,0,0,0],[4,-30,0,0],[8,16,0,0],[14,0,0,0])),ink=dict(mantle=K([0,0,0,0,0,0,0,1],[6,16,0,0,0,0,0,1.14],[10,-14,0,0,0,0,0,.84],[18,-8,0,0,0,0,0,.92],[26,0,0,0,0,0,0,1]))),tw=tw)
octo('octopus',(1,.9),'Осьминог','Octopus','gore gore'.split()[0] and ('oct_',4),('cream',5),18,14,30,8,('gold',6),mk=('patch',[('oct_',2)],4))
octo('giant_squid',(1.8,2.2),'Гигантский кальмар','Giant Squid',('sqd_',3),('pink',5),56,20,64,8,('gold',6),mk=('spot',[('sqd_',1)],3),extra=[b for q in(-1,1) for b in(B(q*13-7,34,-1,14,16,2,'sqd_',2,'plush'),B(q*21-4,38,-.8,8,9,1.6,'sqd_',2,'plush'))])
def jelly():
    O=lambda *a,**k:B(*a[:6],a[6],a[7],'plush',**k);P=[('body',None,(0,40,0),(0,0,0),[O(-9,4,-9,18,6,18,'lilac',5,x='glow'),O(-12,-2,-12,24,7,24,'lilac',4),O(-6,9,-6,12,3,12,'lilac',6,x='glow'),*[O(-12.6+(i%4)*6.6 if i<8 else (-12.6 if i<12 else 11.4),-4,(-12.6 if i<4 else 11.4) if i<8 else -12.6+(i%4)*6.6,1.2+(3 if i<8 else 0),2.4,1.2+(0 if i<8 else 3),'pink',5) for i in range(16)]])];M=[w('body',4,2.4,.10)]
    for i in range(8):
        a=np.radians(i*45);p_,pv=('body',(np.sin(a)*8,-3,np.cos(a)*8))
        for j in range(4):q=f't{i}_{j}';P.append((q,p_,pv,(0,0,0),[B(-.6+j*.08,-9,-.6+j*.08,1.2-j*.16,9.4,1.2-j*.16,'pink',5,'smooth')]));M+=[w(q,0,8,.08,-j*.8+i),w(q,2,8,.07,-j*.8+i*1.7)];p_,pv=q,(0,-8.8,0)
    P+=[(f'm{i}','body',((-1)**i*2.6,-3,(1 if i>1 else -1)*2.6),(0,0,0),[O(-2,-16,-.6,4,16,1.2,'pink',6,x='fringe'),O(-1.4,-26,-.5,2.8,10.4,1,'pink',7,x='fringe')]) for i in range(4)];M+=[w(f'm{i}',0,6,.07,i) for i in range(4)]
    mob('jellyfish',(.9,1.2),'Медуза','Jellyfish',P,idle=M,walk=[],clips={},tw=256)
jelly()
def horse_():
    O=lambda *a,**k:B(*a[:6],a[6],a[7],'scale',**k);P=[('body',None,(0,16,0),(0,0,0),[O(-2.4,-5,-3.4,4.8,11,6,'gold',4),O(-2,-5,-4.2,4,9,1.2,'cream',6),*[O(-2.7,-4+i*3,-3.6,5.4,.8,6.4,'fire',4) for i in range(4)]]),('neck','body',(0,5.4,0),(-14,0,0),[O(-1.7,0,-2,3.4,6,4,'gold',4),*[O(-.5,1+i*2,1.8,1,1,1.6,'fire',4) for i in range(3)]]),('head','neck',(0,6,0),(30,0,0),[O(-1.9,-1.4,-3.4,3.8,3.8,5.4,'gold',5),O(-.9,-1.2,-8,1.8,1.8,5,'gold',5),*[O(-.4+q*.9,2.2,-1+abs(q)*.6,.8,2.8-abs(q)*.8,.8,'fire',4) for q in(-1,0,1)],*[O(q*1.9-.3,.4,-2.4,.6,1.2,1.2,'void',0) for q in(-1,1)]]),('fin','body',(0,1,2.6),(0,0,0),[O(-.3,-2,0,.6,5,3.4,'cream',6,x='fringe')])]
    p_,pv='body',(0,-4.6,.6)
    for i in range(5):q='tail' if i==0 else f'tail{i+1}';s=3.6-i*.6;P.append((q,p_,pv,((10,-26,-44,-56,-60)[i],0,0),[O(-s/2,-4,-s/2,s,4.4,s,'gold',4 if i%2 else 3)]));p_,pv=q,(0,-3.7,0)
    mob('seahorse',(.4,.7),'Морской конёк','Seahorse',P,idle=[w('fin',1,30,1.2),w('head',0,5,.07),w('tail',0,6,.06),w('tail3',0,8,.06,1),w('body',4,.7,.08)],walk=[],clips={},tw=128)
horse_()
# ---- the megalodon: old, scarred, with every harpoon anybody ever put into it
def mega():
    hp=lambda x,y,z,rz,l:('hp%d'%int(abs(x*7+z*3)),'body',(x*2,y*2+2,z*2),(28,0,rz),X2([B(-.6,0,-.6,1.2,l,1.2,'umber',3,'bone'),B(-1.1,l-4,-1.1,2.2,1.6,2.2,'bone',3,'smooth'),B(-.9,l-7,-.9,1.8,1.,1.8,'cream',4,'smooth')]))
    T_=['tail','tail2','fluke'];sw=lambda a,t0,t1,t2,t3,k=1:{q:K([0,0,0,0],[t0,0,-a*(1+.3*i),0],[t1,0,a*1.2*(1+.3*i)*k,0],[t2,0,a*(1+.3*i)*k,0],[t3,0,0,0]) for i,q in enumerate(T_)}
    C=dict(bite=dict(sw(14,8,13,18,28),head=K([0,0,0,0],[8,-20,12,0],[13,10,-14,0],[28,0,0,0]),jaw=K([0,0,0,0],[8,56,0,0],[13,-4,0,0],[28,0,0,0]),body=K([0,0,0,0],[8,-8,14,0],[13,6,-16,0],[28,0,0,0])),
     breach=dict(sw(22,8,12,20,34,-1),body=K([0,0,0,0,0,0,0],[10,14,0,0,0,8,0],[15,-46,0,0,0,-10,0],[22,18,0,0,0,0,0],[34,0,0,0,0,0,0]),jaw=K([0,0,0,0],[10,10,0,0],[15,62,0,0],[22,-4,0,0],[34,0,0,0]),head=K([0,0,0,0],[15,-16,0,0],[22,8,0,0],[34,0,0,0])),
     charge=dict({q:K([0,0,0,0],[14,0,0,0],[18,0,24+8*i,0],[23,0,-24-8*i,0],[28,0,24+8*i,0],[33,0,-24-8*i,0],[38,0,20,0],[46,0,0,0]) for i,q in enumerate(T_)},jaw=K([0,0,0,0],[14,54,0,0],[34,50,0,0],[37,-4,0,0],[46,0,0,0]),head=K([0,0,0,0],[14,-14,0,0],[34,-12,0,0],[46,0,0,0]),flipL=K([0,0,0,0],[14,0,30,0],[34,0,30,0],[46,0,0,0]),flipR=K([0,0,0,0],[14,0,-30,0],[34,0,-30,0],[46,0,0,0])),
     tail=dict(body=K([0,0,0,0],[8,0,-50,-14],[13,0,120,-18],[21,0,360,0],[30,0,360,0]),tail=K([0,0,0,0],[8,0,-34,0],[13,0,40,0],[21,0,30,0],[30,0,0,0]),tail2=K([0,0,0,0],[8,0,-30,0],[13,0,36,0],[21,0,28,0],[30,0,0,0])),
     pool=dict(body=K([0,0,0,0,0,0,0],[12,20,0,24,0,6,0],[24,20,360,24,0,6,0],[36,20,720,24,0,6,0],[50,20,1080,24,0,6,0],[60,0,1080,0,0,0,0]),jaw=K([0,0,0,0],[12,48,0,0],[50,48,0,0],[60,0,0,0]),tail=K([0,0,0,0],[12,0,34,0],[50,0,34,0],[60,0,0,0]),tail2=K([0,0,0,0],[12,0,30,0],[50,0,30,0],[60,0,0,0])),
     call=dict(head=K([0,0,0,0],[12,-32,0,0],[30,-28,0,0],[44,0,0,0]),jaw=K([0,0,0,0],[12,58,0,0],[20,46,0,0],[30,56,0,0],[44,0,0,0]),body=K([0,0,0,0],[12,-22,0,0],[30,-20,0,0],[44,0,0,0])),
     ram=dict(sw(30,8,16,26,40),body=K([0,0,0,0,0,0,0],[8,24,0,0,0,10,0],[17,46,0,0,0,40,0],[26,-34,0,0,0,30,0],[33,-20,0,0,0,-6,0],[40,0,0,0,0,0,0]),jaw=K([0,0,0,0],[20,10,0,0],[28,60,0,0],[34,-4,0,0],[40,0,0,0])))
    TT=lambda x,y,z,l,up:[B(x-l*.34,y if up else y-l*.5,z-l*.16,l*.68,l*.5,l*.32,'bone',6,'smooth'),B(x-l*.2,(y+l*.45) if up else y-l*.85,z-l*.12,l*.4,l*.4,l*.24,'snowy',7,'smooth'),B(x-l*.08,(y+l*.8) if up else y-l*1.12,z-l*.08,l*.16,l*.3,l*.16,'snowy',7,'smooth')]
    arc=lambda n,W_,z0,z1:[(np.sin(a)*W_,z0+(z1-z0)*np.cos(a)) for a in np.linspace(-1.35,1.35,n)]
    swim('megalodon',(4.4,3.2),'Мегалодон','Megalodon','meg_',3,38,39,160,('nrw_',6),((.74,.66),(.98,.95),(1,1),(.62,.62),(.26,.27)),dorsal=(27,24,19,.8),dz=-3,fins=(44,21,20,20),tail=(38,18,24),anal=(6,7,5),low=.24,gills=5,wob=8,f=.07,tw=512,ey=.10,ez=.52,jr=24,clips=C,
     b1=[B(q*19.1-.3,3-i*3.4,-6+i*5,.6,.8,17,'gore',3,'flesh') for q in(1,) for i in range(4)]+[b for x,y,z,q in((8,18,-4,2.6),(-7,18.6,10,2.),(-11,17,-12,2.4)) for b in(B(x-q,y,z-q*.7,2*q,q,1.4*q,'bone',4,'bone'),B(x-q*.6,y+.3,z-q,1.2*q,q*1.1,2*q,'bone',5,'bone'))])
    P_=MOB['megalodon']['parts'];H_=39*2;W_=38*2;hl=160*2*.24;hh=H_*.66;hw=W_*.74
    for k,p in enumerate(P_):
        if p[0]=='head':p[4].extend([B(-hw*.44,-hh*.25,-hl*.90,hw*.88,hh*.09,hl*.72,'gore',3,'flesh')]+[q for x,z in arc(13,hw*.42,-hl*.34,-hl*.90) for q in TT(x,-hh*.24,z,8.4,0)]+[q for x,z in arc(9,hw*.34,-hl*.34,-hl*.78) for q in TT(x,-hh*.24,z,5.6,0)]+[B(q*(hw*.5+4.4)-.4,2+i*5,-hl*.50+i*3,.9,1.3,24-i*5,'gore',4,'flesh') for q in(-1,) for i in range(3)]+[B(q*6-1.4,hh*.16,-hl-.4,2.8,2,1,'void',0,'smooth') for q in(-1,1)])
        if p[0]=='jaw':
            jl=hl*.74;P_[k]=(p[0],p[1],(0,-hh*.22,-hl*.16),p[3],[q for n_,(f,g) in enumerate(((1,.30),(.97,.55),(.84,.80),(.62,1))) for q in(B(-hw*.45*f,-hh*.24,-jl*g,hw*.9*f,hh*.22,jl*(.30 if n_==0 else .25 if n_<3 else .20)+.3,'nrw_',6,'scale'),B(-hw*.33*f,-hh*.31,-jl*g+.3,hw*.66*f,hh*.12,jl*.25,'nrw_',5,'scale'))]+[B(-hw*.38,-hh*.05,-jl*.86,hw*.76,hh*.09,jl*.84,'gore',3,'flesh'),B(-hw*.20,.02*hh,-jl*.72,hw*.40,hh*.05,jl*.66,'gore',4,'flesh')]+[q for x,z in arc(13,hw*.40,-jl*.30,-jl*.97) for q in TT(x,hh*.02,z,7.6,1)]+[q for x,z in arc(9,hw*.31,-jl*.30,-jl*.82) for q in TT(x,hh*.02,z,5.,1)])
    P_.extend([hp(9,17,-8,-20,26),hp(-10,17,12,24,28)])
mega()
# ---- the kraken: a mountain with a beak, and eight arms above the water
def kraken():
    c=('krk_',2);O=lambda *a,**k:B(*a[:6],a[6],a[7],'plush',**k);m=marks('patch',[('krk_',4)],'kraken',8);m['kf']=.42;suck=('pink',5)
    P=[('body',None,(0,26,0),(0,0,0),[O(-26,-16,-24,52,28,48,*c,**m),O(-21,-24,-20,42,10,40,'krk_',1),O(-22,8,-20,44,8,42,*c,**m)]),
       ('mantle','body',(0,10,8),(-26,0,0),[*tl_([(-2,40,36,0),(8,50,46,0),(20,59,54,0),(34,61,55,0),(46,54,49,1),(56,40,36,2),(64,24,22,2),(70,12,12,2)],*c,pat='plush',ax='y',n=13,m=m),*[O(q*(16+i%2*7)-3.4,16+i*9,-28.4+abs(i-1.6)*1.6,6.8,6.8,5,'krk_',4) for q in(-1,1) for i in range(4)],*[B(q*(8+i*6)-1.6,30+i*7,-29.6+i*2.2,3.2,3.2,3,'fire',5,'smooth',x='glow') for q in(-1,1) for i in range(3)],*[B(q*29.4-1.4,18+i*6,-14+i*9,2.8,3.6,3.6,'bone',5,'bone') for q in(-1,1) for i in range(4)],B(-30,24,-6,60,2.2,2.2,'umber',3,'bone'),*[B(-30-.8,8,-6+i*4,1.6,30,1.2,'cream',3,'smooth') for i in range(2)]])]
    P+=pr('fin','mantle',(27,34,4),(0,-10,-14),[O(0,-8,-1.6,12,18,3.2,'krk_',3),O(11,-5,-1.2,9,12,2.4,'krk_',3),O(19,-1,-.9,6,6,1.8,'krk_',4)])
    P+=pr('eye','body',(21,4,-17),(0,-28,0),[O(-7,-8,-6,14,16,12,'krk_',3),B(4.6,-5,-4.6,4,10,9.2,'gold',6,'smooth',x='glow'),B(5.2,-1.1,-4.2,3.8,2.2,8.4,'void',0,'smooth')]);P+=pr('lid','eye',(1,7,0),(0,0,-16),[O(-7,-1,-6.6,16,4,13.2,'krk_',1)])
    P+=[('beakU','body',(0,-6,-24),(0,0,0),[B(-7,-1,-9,14,9,11,'black',2,'bone'),B(-5,-3,-14,10,8,6,'black',2,'bone'),B(-3,-7,-16.4,6,7,4,'black',3,'bone')]),('jaw','body',(0,-9,-22),(10,0,0),[B(-6,-5,-10,12,5,12,'black',1,'bone'),B(-4,-2.4,-14,8,5,5,'black',2,'bone'),B(-4.4,.0,-9,8.8,.8,10,'gore',4,'flesh'),*[B(-7.6+i*2.2,.6,-3+(i%2),1.2,3,1.2,'bone',6,'smooth') for i in range(7) if 1]])]
    M=[w('mantle',0,3,.045),w('mantle',2,2.4,.03),w('body',4,1.2,.05),w('finL',2,14,.07),w('finR',2,-14,.07),w('jaw',0,8,.06),w('lidL',2,4,.05),w('lidR',2,-4,.05)];SEG=7;L=14.
    for i in range(8):
        a=(22.5+45*i);r=np.radians(a);p_,pv='body',(np.sin(r)*23,-8,-np.cos(r)*21)
        for j in range(SEG):
            f=1-j/(SEG+.6);h=15*f+1.;q=f'arm{i}_{j}';rot=(0,-a,0) if j==0 else ((34,30,18,-6,-26,-40)[j-1]*(1 if i%2 else .8),0,0)
            P.append((q,p_,pv,rot,[O(-h/2,-h/2,-L-1.4,h,h,L+2.4,*c,**m),O(-h*.36,-h*.58,-L-1.2,h*.72,h*.24,L+2,'pink',4),*[B(q2*h*.18-h*.13,-h*.70,-L+1.2+k*6.2,h*.26,h*.16,3.2*f+1,'cream',6,'smooth') for q2 in(-1,1) for k in(0,1)],*[O(-h*.2,h*.42,-L+2+k*6,h*.4,h*.16,3,'krk_',4) for k in(0,1)]]));M+=[w(q,0,3+2.2*j,.055,-j*.8+i*.9),w(q,1,2.4+1.6*j,.04,-j*.6+i*1.7)];p_,pv=q,(0,0,-L)
    A=lambda i,rows:{f'arm{i}_{j}':K(*[[t]+[v*(.6+.2*j) if n else v for n,v in enumerate(r)] for t,*r in rows]) for j in range(1,SEG)}
    fr=(0,7);S2=lambda x:x;lash=lambda i,a,b,t0,t1,t2,t3:{f'arm{i}_{j}':K([0,0,0,0],[t0,a,0,0],[t1,b,0,0],[t2,b*.8,0,0],[t3,0,0,0]) for j in range(1,SEG)}
    side=lambda i,s,t0,t1,t2,t3:{f'arm{i}_{j}':K([0,0,0,0],[t0,4,-s*16,0],[t1,-8,s*20,0],[t2,-6,s*16,0],[t3,0,0,0]) for j in range(1,SEG)}
    hd=lambda t,a,b,e:dict(jaw=K([0,0,0,0],[t,40,0,0],[b,34,0,0],[e,0,0,0]),mantle=K([0,0,0,0],[t,-a,0,0],[b,-a*.8,0,0],[e,0,0,0]))
    C=dict(sweep=dict(side(0,1,8,13,18,28),**side(7,1,8,13,18,28),**side(1,1,8,13,18,28),body=K([0,0,0,0],[8,0,-20,0],[13,0,24,0],[28,0,0,0])),
     slam=dict(lash(0,14,-20,13,17,26,38),**lash(7,14,-20,13,17,26,38),**lash(1,12,-18,14,18,26,38),**lash(6,12,-18,14,18,26,38),body=K([0,0,0,0,0,0,0],[13,-12,0,0,0,-6,0],[17,8,0,0,0,3,0],[38,0,0,0,0,0,0])),
     grab=dict(lash(0,16,-15,9,14,20,38),**hd(14,6,28,38)),burst=dict({k:v for i in range(8) for k,v in lash(i,-10,8,12,17,40,50).items()},**hd(12,10,40,50)),
     pool=dict({k:v for i in range(8) for k,v in side(i,1,12,24,50,60).items()},**hd(12,8,50,60),body=K([0,0,0,0,0,0,0],[12,0,60,0,0,4,0],[52,0,360,0,0,4,0],[60,0,360,0,0,0,0])),
     ink=dict(mantle=K([0,0,0,0,0,0,0,1],[14,20,0,0,0,0,0,1.12],[18,-14,0,0,0,0,0,.86],[30,-10,0,0,0,0,0,.9],[44,0,0,0,0,0,0,1]),jaw=K([0,0,0,0],[14,10,0,0],[18,46,0,0],[32,40,0,0],[44,0,0,0])),
     call=dict({k:v for i in range(0,8,2) for k,v in lash(i,12,10,12,30,34,44).items()},**hd(12,16,30,44)))
    mob('kraken',(5.0,4.6),'Кракен','Kraken',P,idle=M,walk=[],clips=C,tw=512)
kraken()
def karm():
    c=('krk_',2);m=marks('patch',[('krk_',4)],'kraken',8);m['kf']=.42;P=[];M=[];p_,pv=None,(0,-3,0);N=9;L=8.6
    for j in range(N):
        h=15*(1-j/(N+.5))+1.4;q=f's{j}';P.append((q,p_,pv,((0,4,8,10,6,-8,-26,-40,-52)[j],0,0),[B(-h/2,-1.2,-h/2,h,L+2.4,h,*c,'plush',**m),B(-h*.36,-1,h*.40,h*.72,L+2,h*.2,'krk_',4,'plush'),B(-h*.38,-1,-h*.60,h*.76,L+2,h*.22,'pink',4,'plush'),*[B(s_*h*.19-h*.14,1+k*4.4,-h*.70,h*.28,2.6*(.4+h/20)+.6,h*.14,'cream',6,'smooth') for s_ in(-1,1) for k in(0,1)]]));M+=[w(q,0,2+1.1*j,.07,-j*.6),w(q,2,2+1.2*j,.05,-j*.5+1)];p_,pv=q,(0,L,0)
    P[0]=(P[0][0],None,(0,-2,0),(0,0,0),P[0][4]);sl={f's{j}':K([0,0,0,0],[9,-(3+j*1.6),0,0],[13,(10+j*1.8),0,0],[19,(9+j*1.6),0,0],[30,0,0,0]) for j in range(1,N)}
    mob('kraken_arm',(1.0,4.4),'Щупальце Кракена',"Kraken's Arm",P,idle=M,walk=[],clips=dict(hit=sl),tw=256)
karm()
SEA19=['orca','humpback','sperm_whale','narwhal','great_white','tiger_shark','hammerhead','whale_shark','swordfish','tuna','barracuda','lionfish','clownfish','parrotfish','blue_tang','moorish_idol','piranha','catfish','sunfish','anglerfish','manta','stingray','seal','walrus','octopus','giant_squid','jellyfish','seahorse'];BEAR19=['brown_bear','black_bear','white_bear']
BOSS19=['megalodon','kraken','kraken_arm'];NEW19=BEAR19+SEA19+BOSS19;BOSS=BOSS+BOSS19[:2]
def blows():
    has=lambda n:{p[0] for p in MOB[n]['parts']}
    for n in 'bison rhino moose triceratops reindeer elephant okapi bear'.split():
        if n not in MOB:continue
        H_=has(n);a='neck' if 'neck' in H_ else 'head';MOB[n]['clips']['gore']={a:K([0,0,0,0],[6,-10,0,0],[13,34,0,0],[26,30,0,0],[30,-24,0,0],[38,0,0,0]),**({'leg0':K([0,0,0,0],[4,-30,0,0],[7,8,0,0],[10,-30,0,0],[13,0,0,0])} if 'leg0' in H_ else {})}
    for n in 'lion lioness tiger gorilla snow_leopard hyena'.split():
        if n not in MOB:continue
        H_=has(n);sw=lambda t0:K([0,0,0,0],[t0-5,0,0,0],[t0-1,-60,0,0],[t0+2,24,0,0],[t0+6,0,0,0],[30,0,0,0]);MOB[n]['clips']['maul']={k:v for k,v in dict(leg0=sw(8),leg1=sw(14),armL=sw(8),armR=sw(14),head=K([0,0,0,0],[7,-14,14,0],[10,16,-10,0],[13,-10,-14,0],[16,16,8,0],[21,-22,0,0],[25,22,0,0],[30,0,0,0])).items() if k in H_}
    for n in 'ankylosaurus stegosaurus crocodile komodo brachiosaurus spinosaurus'.split():
        if n not in MOB:continue
        T=sorted((q for q in has(n) if q.startswith('tail')),key=lambda q:(len(q),q))[:4];MOB[n]['clips']['tail']={**{q:K([0,0,0,0],[8,0,-26,0],[11,0,34,0],[16,0,26,0],[26,0,0,0]) for q in T},'body':K([0,0,0,0],[8,0,-8,0],[11,0,14,0],[26,0,0,0])}
    for n in SEA19:
        if 'jaw' in has(n) and 'tail2' in has(n):MOB[n]['clips']['dash']=dict(jaw=K([0,0,0,0],[7,44,0,0],[15,40,0,0],[17,-4,0,0],[24,0,0,0]),**({'head':K([0,0,0,0],[7,-14,0,0],[15,-10,0,0],[18,8,0,0],[24,0,0,0])} if 'head' in has(n) else {}))
blows()
if __name__=='__main__':
    A=sys.argv;N=NEW19 if len(A)<2 or A[1]=='all' else A[1].split(',');cl=A[2] if len(A)>2 else None;at=float(A[3]) if len(A)>3 else 0;c=3 if len(N)<4 else 4 if len(N)<13 else 6;z=560 if c==3 else 440 if c==4 else 300
    S=Image.new('RGB',(c*z,-(-len(N)//c)*z),(118,140,150))
    for i,n in enumerate(N):q=preview(n,z,clip=cl,at=at);S.paste(q,(i%c*z,i//c*z),q)
    S.save('/tmp/m.jpg',quality=88)
