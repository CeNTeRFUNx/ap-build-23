"""3.0: three golems of the kingdoms, the imp and the devil of the Abyss, the triton, the whale of the lava seas, the boring machine. python3 beasts30.py [show]"""
import sys,os
sys.path.insert(0,'/home/claude/work/v3')
import animals52 as AN,beasts19 as S19,beasts,lords43
from lords43 import *
from beasts import MOB,RP
OUT='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
rmp('b_k','0a0a10 16161e 24242e 343440 484856 626272 84848f b0b0b8');rmp('b_g','3a1c04 6a380a 9a5c12 c48422 e4ac3c f6cc68 fee6a4 fffbe0');rmp('b_r','2a0408 4c0a10 74121a 9c2026 c4383a e0645a f09c88 fcd8cc')
rmp('b_o','08060e 120e1e 1e1832 2e264a 443a68 64588c 9088b4 ccc6e4');rmp('b_v','2a0a4a 4c1484 7c26c0 a848e8 c878fc e0a8ff f2d4ff ffffff');rmp('b_s','22241f 34382f 4a4f43 62685a 7c8272 989e8c b8bcaa dcdccc');rmp('b_m','12200c 1e3814 2e541c 447428 5f9438 82b450 aed47c dcf0b4')
rmp('b_d','20060a 3c0c12 5e141a 842024 aa3430 cc5444 e48a6c f8c8a8');rmp('b_h','18120e 2c221a 44362a 60503e 7e6c54 a08c70 c6b496 ece0c8');rmp('b_f','5a1002 a02c04 dc5808 fa8c18 ffbc3c ffdf78 fff4bc ffffff');rmp('b_t','06222a 0c3a44 145864 207c84 38a0a0 64c4bc a0e4d4 e0fcf0');rmp('b_b','0c0808 1a1211 2a1e1b 3d2d28 544038 6f584c 947c6c c4b0a0')
AU,LR='b_g',((1,'L'),(-1,'R'));KK=lambda *k:[list(q) for q in k];z=(0,0,0,0)
o=lambda cx,y,cz,w_,h,d,r,t=4.5,b=.16:bl(cx,y,cz,w_,h,d,r,t,b=b);x=lambda cx,y,cz,w_,h,d,r,t=4.8:X(cx,y,cz,w_,h,d,t,r)
def slit(s,w_,h,g,at,tilt=16):return('ey'+('L' if s>0 else 'R'),'head',at,(0,-8*s,-tilt*s),[Q(-w_*.62,-h*.9,-.5,w_*1.24,h*1.8,1.6,'pit',0),Qg(-w_*.5,-h*.5,-1.1,w_,h,1.4,g,4.6),Qg(-w_*.2,-h*.28,-1.5,w_*.4,h*.56,1,g,6.6)])
W_=lambda p,ax,a,f=1.,ph=0:[p,ax,a,f,ph]
def finish(n,P,wh,ru,en,idle=(),walk=(),clips=None,tw=1024):
    MOB.pop(n,None);lords43.done(n,P,tw);m=MOB[n];H={p[0] for p in m['parts']};ok=lambda L:[i for i in L if i[0] in H];m.update(size=wh,idle=ok(list(idle)+m['idle']),walk=ok(list(walk)),clips={a:{b:c for b,c in q.items() if b in H} for a,q in (clips or {}).items()});WD[n]=(ru,en)
WD={}
WK=lambda a,f=.6:[W_('leg0',0,a,f),W_('leg1',0,a,f,3.14),W_('shin0',0,a*.6,f,1.3),W_('shin1',0,a*.6,f,4.4),W_('armL',0,a*.8,f,3.14),W_('armR',0,a*.5,f),W_('body',2,3,f),W_('body',4,1,2*f)]
SM=dict(hit=dict(armR=KK(z,(6,-155,0,14),(9,-166,0,14),(12,-18,0,-14),(15,-14,0,-14),(22,0,0,0)),foreR=KK(z,(6,-40,0,0),(9,-46,0,0),(12,8,0,0),(22,0,0,0)),armL=KK(z,(6,-40,0,-10),(12,24,0,0),(22,0,0,0)),body=KK(z,(7,-14,-18,0),(12,24,16,0),(15,22,14,0),(22,0,0,0)),head=KK(z,(7,10,12,0),(12,-16,-10,0),(22,0,0,0))))
TWO=dict(hit=dict({q+s:v for s in'LR' for q,v in(('arm',KK(z,(6,-158,0,0),(9,-168,0,0),(12,-10,0,0),(16,-6,0,0),(22,0,0,0))),('fore',KK(z,(8,-26,0,0),(12,8,0,0),(22,0,0,0))))},body=KK(z,(8,-18,0,0),(12,28,0,0),(16,26,0,0),(22,0,0,0)),head=KK(z,(8,-8,0,0),(12,-18,0,0),(22,0,0,0)),jaw=KK(z,(8,26,0,0),(13,30,0,0),(22,0,0,0))))

def royal(): # the keep's own giant: a suit of black plate with gold at every edge, and nobody inside but fire
    K='b_k';P=[('body',None,(0,30,0),(4,0,0),[*o(0,-5,0,20,10,15,K,4),x(0,3,0,22,4,17,AU,4.6),*o(0,7,0,25,9,17,K,4.4)]),('chest','body',(0,15,0),(4,0,0),[*o(0,0,0,38,19,23,K,4.8,.14),x(0,14,0,39,2.6,24,AU,5),*[x(q*9,3,-11.6,12,10,2,K,5.4) for q in(-1,1)],x(0,1,-12,3,14,2.2,AU,5.2),x(0,8,-12.8,8,8,2,AU,5.4),Qg(-2,10,-14.4,4,4,1,'b_r',5)]),
     ('skirt','body',(0,-4,-8),(-4,0,0),[x(0,-17,0,13,17,2,'b_r',4.4),x(0,-18,-.4,14,2.4,2.4,AU,5),x(0,-11,-1,5,5,1.6,AU,5.4)]),('cape','chest',(0,17,11.6),(7,0,0),[x(0,-16,0,31,16,2,'b_r',4)]),('cape2','cape',(0,-16,0),(4,0,0),[x(0,-20,0,34,20,2,'b_r',3.5),x(0,-21,0,35,2.4,2.4,AU,4.6)]),
     ('head','chest',(0,19,-3),(-4,0,0),[*o(0,0,0,17,16,17,K,4.6),x(0,4.4,-8.6,15,5,1.6,'pit',0),x(0,-1,-9,4,12,2.4,K,5.6),x(0,9.4,-8.8,18,3,3,AU,5.2),x(0,14,0,18.4,3,18.4,AU,5)])]
    P+=[(f'cr{i}','head',(a*7.6,16.6,b*7.6),(-b*-10,0,-a*10),[x(0,0,0,3.2,h_,3.2,AU,5.4),x(0,h_-.4,0,1.8,2.6,1.8,AU,6.4)]) for i,(a,b,h_) in enumerate(((0,-1,9),(-1,-1,5),(1,-1,5),(-1,.9,5),(1,.9,5),(0,1,7)))]
    for s,q in LR:
        P+=[slit(s,5.4,2.2,'b_f',(3.9*s,7,-9),12),('pad'+q,'chest',(21*s,13,0),(0,0,-12*s),[*o(3*s,-4,0,18,11,21,K,5),x(3*s,-5,0,19,2.6,22,AU,5),x(3*s,6.6,0,11,3.6,14,AU,5.2)]),*spike('ps'+q,'pad'+q,(5*s,9,0),(0,0,-24*s),15,5,AU,4.8),
            ('arm'+q,'chest',(22*s,12,0),(0,0,-5*s),[x(0,-17,0,10,18,11,K,4.2)]),('fore'+q,'arm'+q,(0,-16,0),(-14,0,0),[*o(0,-17,0,14,17,14,K,4.8),x(0,-3,0,15,2.6,15,AU,5),x(0,-17.4,0,15,2.4,15,AU,5)]),('hand'+q,'fore'+q,(0,-17,0),(0,0,0),[x(0,-8,0,10.6,9,11,K,5)])]
    for n,s in((0,1),(1,-1)):P+=[(f'leg{n}','body',(6.6*s,-4,0),(-5,0,0),[x(0,-13,0,11,14,13,K,4)]),(f'shin{n}',f'leg{n}',(0,-12.6,0),(6,0,0),[*o(0,-13,0,12.6,13,14,K,4.7),x(0,-2,-1.4,13.4,5,14,AU,5)]),(f'paw{n}',f'shin{n}',(0,-12.4,0),(0,0,0),[x(0,-4,-3,13,5,20,K,4.6),x(0,-4.2,-12,13.6,3.6,3,AU,5)])]
    P+=[('grip','handR',(0,-4,-1),(76,0,0),[x(0,-20,0,4,62,4,'b_h',3.6),x(0,-22,0,6,4,6,AU,5),*o(0,38,0,15,14,26,K,4.8),x(0,42,0,16,3,26.8,AU,5.2),*[x(0,40,g*14.6,11,10,4,AU,5.4) for g in(-1,1)]]),
        ('shield','foreL',(8.6,-8,0),(0,0,0),[x(0,-27,0,4,50,32,K,4.6),x(1.4,-29,0,3,3.4,34,AU,5),x(1.4,22,0,3,3.4,34,AU,5),*[x(1.4,-27,g*16.4,3,50,3,AU,5) for g in(-1,1)],x(2.6,-9,0,3,15,15,AU,5.2),Qg(4,-4,-2.6,1.4,5.4,5.4,'b_r',5)])]
    finish('royal_golem',P,(2.8,6.4),'Королевский исполин','Royal Colossus',[W_('cape',0,2.4,.05),W_('cape2',0,3.4,.05,-.8),W_('skirt',0,2,.06)],WK(20,.5)+[W_('cape',0,5,1.,.4),W_('cape2',0,7,1.,-.4)],SM)

def obsidian(): # poured, not built: it broke while it cooled and light comes out of the breaks
    K,V='b_o','b_v';P=[('body',None,(0,26,0),(14,0,0),[*o(0,-4,0,18,11,14,K,4),Qg(-7,3,-7.6,14,3,15,V,3.6),*o(0,7,0,24,8,18,K,4.4)]),('chest','body',(0,14,-1),(14,0,0),[*o(0,0,0,42,22,26,K,4.6,.2),Qg(-7,5,-13.8,14,10,2,V,4),x(-6,2,-14,7,16,3,K,5.2),x(7,0,-14,6,13,3,K,5),x(1,9,-14.6,4,10,2.4,K,5.6)]),
     ('head','chest',(0,16,-13),(-20,0,0),[*o(0,-3,0,15,14,15,K,5),x(0,6,-7.6,16,4,5,K,5.6)]),('jaw','head',(0,-3,1),(6,0,0),[Qg(-5,-1,-8,10,1.6,10,V,4.6),x(0,-5,-1,13,4.6,14,K,4.4)])]
    for i,(a,b,c,l,t) in enumerate(((-14,18,6,30,-26),(0,20,8,38,-4),(13,18,6,27,24),(-7,19,-2,20,-12),(8,20,-1,18,14),(-3,12,12,24,-40),(7,10,12,20,-46))):P+=spike(f'sh{i}','chest',(a,b,c),(-(18 if i<5 else 60),0,-t if i<5 else t*.3),l,9-i*.5,K if i%3 else V,4.4)
    for s,q in LR:
        P+=[slit(s,5.6,2.6,V,(4*s,3.4,-7.8),18),('arm'+q,'chest',(23*s,14,-1),(-6,0,-12*s),[*o(0,-20,0,14,24,15,K,4.6),Qg(-5.6,-21.6,-5.6,11.2,2.4,11.2,V,4)]),*spike('el'+q,'arm'+q,(4*s,2,2),(10,0,-50*s),17,8,K,4.8),('fore'+q,'arm'+q,(0,-21,0),(-22,0,8*s),[*o(0,-20,0,18,20,18,K,4.9),Qg(-8.4,-12,-9.4,5,7,1.4,V,4.6)]),('hand'+q,'fore'+q,(0,-20,0),(6,0,0),[*o(0,-9,0,20,10,20,K,4.6),*[x(-6+i*6,-13,-7,4.6,6,7,K,5.4) for i in range(3)]])]
    for n,s in((0,1),(1,-1)):P+=[(f'leg{n}','body',(7.6*s,-3,0),(-18,0,-4*s),[x(0,-11,0,12,13,14,K,4.2)]),(f'shin{n}',f'leg{n}',(0,-10.6,0),(8,0,4*s),[Qg(-5,-1.4,-5,10,2,10,V,4),*o(0,-12,0,15,11,16,K,4.6),x(0,-12.6,-3,17,4,21,K,4.9)])]
    finish('obsidian_golem',P,(3.0,5.6),'Обсидиановый страж','Obsidian Warden',[],WK(19,.5),TWO)

def moss(): # a hill that got up: a tree went on growing on his shoulders
    K,M_='b_s','b_m';P=[('body',None,(0,24,0),(8,0,0),[*o(0,-5,0,24,12,20,K,4),*o(0,6,0,33,10,26,K,4.5)]),('chest','body',(0,15,0),(8,0,0),[*o(0,0,0,45,22,30,K,4.7,.18),*o(0,20,1,41,5,28,M_,4.6,.2),x(-16,8,-15,11,13,2.4,M_,4.2),x(-13,2,-15.2,5,7,2,M_,4),x(15,15,-15,10,7,2.4,M_,4.8)]),
     ('head','chest',(0,13,-15),(-14,0,0),[*o(0,-5,-2,20,19,17,K,5.1),x(0,12.6,-2,21,4,18,M_,5),x(0,6.6,-11,20,4,4,K,5.6),x(0,-2,-12,6,9,4,K,5.4)]),('jaw','head',(0,-5,-1),(4,0,0),[*o(0,-6,-1,18,6,15,K,4.7),x(0,-14,-5,13,9,7,M_,4.4),x(0,-20,-5,7,7,5,M_,4)]),
     ('trunk','chest',(9,23,5),(6,0,-12),[x(0,0,0,8,18,8,'b_h',3.8)]),('trunk2','trunk',(0,17,0),(-4,0,18),[x(0,0,0,6,13,6,'b_h',4.2)]),('crown','trunk2',(0,12,0),(0,20,0),[*o(0,-4,0,31,11,31,M_,4.4,.2),*o(1,6,-1,22,8,22,M_,5.2,.2)]),('crown2','trunk',(-2,13,0),(0,0,46),[x(0,0,0,4,13,4,'b_h',4),*o(0,10,0,17,9,17,M_,4.8,.2)])]
    for s,q in LR:
        P+=[slit(s,4.6,3,'b_m',(5*s,4.4,-10.8),8),('arm'+q,'chest',(25*s,15,0),(-4,0,-9*s),[*o(0,-18,0,16,24,18,K,4.5),x(0,4,0,18,5,20,M_,4.8)]),('fore'+q,'arm'+q,(0,-18,0),(-20,0,6*s),[*o(0,-21,0,20,21,20,K,4.9),x(3*s,-16,-9.8,10,12,2.2,M_,4.4)]),('hand'+q,'fore'+q,(0,-21,0),(0,0,0),[*o(0,-10,0,18,11,18,K,4.6),x(-9*s,-9,-4,6,9,8,K,5)])]
    for n,s in((0,1),(1,-1)):P+=[(f'leg{n}','body',(9*s,-3,0),(-8,0,0),[x(0,-10,0,15,12,16,K,4.2)]),(f'shin{n}',f'leg{n}',(0,-9.6,0),(0,0,0),[*o(0,-12,0,18,12,19,K,4.6),x(0,-12.4,-2,19,4,22,M_,4)])]
    finish('moss_golem',P,(3.3,6.0),'Холмовик','Hill Golem',[W_('crown',2,2.6,.05),W_('crown2',2,3.4,.06,1)],WK(17,.45)+[W_('crown',2,4,.9)],TWO)

def fiend(n,big):
    R,H='b_d','b_h';G='b_f';L=15 if big else 8;k=1 if big else .74;q0=lambda *a:[v*k for v in a]
    wd,dp=(27,17) if big else (15,10);P=[('body',None,(0,2*L+7 if big else 2*L+3,0),(14 if big else 20,0,0),[*o(0,-5,0,wd*.62,9,dp*.9,H if big else R,4),*o(0,3,0,wd*.66,9,dp*.84,R,4.4)]),('chest','body',(0,11,0),(12,0,0),[*o(0,0,0,wd,16 if big else 9,dp,R,4.8),*([x(q*5.8,6,-8.4,10.6,7,2,R,5.6) for q in(-1,1)]+[x(0,-1,-8.2,8,6,1.6,R,5.2),x(0,14,2,18,4,14,'b_b',3.6)] if big else [x(0,1,-5,9,6,1.4,R,5.6)])]),
        ('neck','chest',(0,15 if big else 8,-3),(-6,0,0),[x(0,-2,0,10*k,7*k,10*k,R,4.3)]),('head','neck',(0,4*k,-2*k),(-18,0,0),[*o(0,0,0,16*k if big else 17,13*k if big else 13,15*k if big else 15,R,4.9),x(0,8.6*k if big else 8.6,-7*k-1,17*k if big else 17.6,3,4,R,5.6),x(0,2*k,-9*k,6*k,5*k,4*k,R,5.3)]),
        ('jaw','head',(0,1,-1),(10,0,0),[x(0,-4,-1.6,13*k if big else 14,4,13*k if big else 12,R,4.6),*[tooth(s*(1.6+i*3),-.4,-8.6 if big else -6.6,1.8,(3,5)[i%2]) for s in(-1,1) for i in(0,1)],*([x(0,-11,-5,6,8,4,'b_b',4)] if big else [])])]
    for s,q in LR:
        P+=[slit(s,(4.8 if big else 5.4),(2. if big else 3.2),G,((3.8 if big else 4.2)*s,(7 if big else 6.4),(-8.2 if big else -8)),18),*bend('hn'+q,'head',(lambda u,s=s:(s*(6+15*sin(u*2.3)),12+26*u**1.25,-2-9*u+2)) if big else (lambda u,s=s:(s*(5+9*sin(u*2)),11+17*u**1.2,-3-2*u)),6 if big else 4,7 if big else 4.6,1.6,3.6),
            ('ear'+q,'head',((8*k if big else 8.4)*s,6,1),(0,-18*s,-12*s),[x(5*s,-2,0,(10 if big else 12),5,2.4,R,4.4),x((11 if big else 13)*s,-1,0,5,2.6,1.8,R,5)]),
            ('arm'+q,'chest',((wd/2+2)*s,(13 if big else 7),0),(0,0,-10*s),[*o(0,-15*k,0,9*k,17*k,10*k,R,4.6)]),('fore'+q,'arm'+q,(0,-15*k,0),(-26,0,0),[*o(0,-15*k,0,9.6*k,15*k,10*k,R,4.8),*([x(0,-12,0,11.4,7,12,'b_k',5),x(0,-13,0,12,1.8,12.6,AU,5)] if big else [])]),('hand'+q,'fore'+q,(0,-15*k,0),(10,0,0),[x(0,-7*k,0,8.6*k,8*k,9*k,R,5)]+[x((-3+i*3)*k,-12*k,-2*k,2*k,6*k,2.4*k,'b_b',5) for i in range(3)]),
            ('wa'+q,'chest',(6*s,(12 if big else 6),(8 if big else 5)),(-16,26*s,-34*s),[x((13 if big else 7)*s,-1.6,0,(27 if big else 15),3.4,3.4,R,4)]),('wb'+q,'wa'+q,((26 if big else 14)*s,0,0),(0,10*s,46*s),[x((14 if big else 7)*s,-1.2,0,(29 if big else 15),2.6,2.6,R,4.6)]+[Q(min(0,s*u0),-(l_),.2,abs(u0),l_,1,'b_r',t) for u0,l_,t in(((28,15,3.2),(19,24,2.8),(10,32,2.4)) if big else ((14,8,3.2),(9,13,2.8),(5,17,2.4)))]),
            ('wm'+q,'wa'+q,(0,0,.3),(0,0,0),[Q(min(0,s*(26 if big else 14)),-(20 if big else 11),0,(26 if big else 14),(19 if big else 10),1,'b_r',3)])]
    for m_,s in((0,1),(1,-1)):P+=[(f'leg{m_}','body',((6.6 if big else 3.8)*s,-3,0),(-34,0,0),[*o(0,-L,0,(11 if big else 6),L+3,(12 if big else 7),H if big else R,4.2)]),(f'shin{m_}',f'leg{m_}',(0,-L+1,0),(56,0,0),[x(0,-L+1,0,(8 if big else 4.6),L,(8 if big else 5),H if big else R,4.6)]),(f'paw{m_}',f'shin{m_}',(0,-L+2,0),(-36,0,0),[x(0,-(6 if big else 3),-1.6,(9 if big else 6),(6 if big else 3.4),(12 if big else 9),'b_b',4.6)])]
    P+=lords43.path('tl','body',[(3*sin(i/7*6),-4-10*i/7+15*(i/7)**2,(8 if big else 5)+(34 if big else 22)*i/7) for i in range(8)],[(4.6-i*.4)*k for i in range(7)],R,4.6,(0,1,0),1.)
    if big:P+=[('grip','handR',(0,-4,-1),(78,0,0),[x(0,-26,0,3,66,3,'b_b',3.8),x(0,40,0,17,3,3,'b_k',5),*[x(g*7,42,0,2.8,15,2.8,'b_k',5) for g in(-1,0,1)],*[Qg(g*7-1,57,-1,2,5,2,G,5) for g in(-1,0,1)],x(0,37,0,5,3.4,5,AU,5)])]
    st=34 if big else 42;cl=SM if big else dict(hit=dict(armL=KK(z,(4,-130,0,-20),(7,-20,0,20),(14,0,0,0)),armR=KK(z,(5,-130,0,20),(8,-20,0,-20),(14,0,0,0)),body=KK(z,(4,-14,0,0),(8,20,0,0),(14,0,0,0)),jaw=KK(z,(4,26,0,0),(8,0,0,0),(14,0,0,0))))
    finish(n,P,(1.6,4.4) if big else (.8,1.7),'Дьявол' if big else 'Бес','Devil' if big else 'Imp',[W_('waL',2,-7,.09),W_('waR',2,7,.09),W_('wbL',2,-6,.09,-.7),W_('wbR',2,6,.09,-.7),W_('earL',1,6,.07),W_('earR',1,-6,.07)],WK(st,.8 if big else 1.)+[W_('waL',2,-16,1.2),W_('waR',2,16,1.2)],cl)

def triton(): # a soldier of the drowned city: shell on the shoulders, a crest from the brow to the back
    T,S_='b_t','b_h';P=[('body',None,(0,29,0),(6,0,0),[*o(0,-4,0,15,8,10,T,4),x(0,-4.6,0,17,4,12,AU,5),*o(0,4,0,15,7,10,T,4.6),x(0,4,-5.4,10,9,1.4,'u_b',4.8)]),('chest','body',(0,10,0),(4,0,0),[*o(0,0,0,23,14,13,T,4.9),x(0,4,-6.8,17,8,1.8,AU,5),Qg(-1.8,6.4,-8.4,3.6,3.6,1,'b_t',5.4)]),('skirt','body',(0,-3,0),(0,0,0),[x(0,-11,0,18,11,13,'b_r',4),x(0,-11.6,0,19,2,14,AU,5)]),
      ('head','chest',(0,14,-1),(-4,0,0),[*o(0,0,0,13,13,14,T,5),x(0,7.4,-7,13.6,3,2.6,T,5.8),x(0,1,-7.6,9,3.4,2,T,5.5)]),('crest','head',(0,11,-5),(10,0,0),[x(0,0,0,1.6,11,5,'b_r',5),x(0,0,5,1.6,15,6,'b_r',4.6),x(0,-1,11,1.6,13,6,'b_r',4.2),x(0,-4,16,1.6,10,5,'b_r',3.8)])]
    for s,q in LR:P+=[slit(s,4.2,2.2,'b_f',(3.2*s,5.8,-7.2),14),('fn'+q,'head',(6.6*s,4,1),(0,-30*s,0),[x(4.6*s,-3,0,9,9,1.4,'b_r',4.6),x(9*s,-1,0,4,5,1.2,'b_r',5)]),('pad'+q,'chest',(12.6*s,10,0),(0,0,-14*s),[*o(2*s,-3,0,11,8,13,S_,5.4),x(3*s,4.4,0,7,2.6,9,S_,6)]),('arm'+q,'chest',(13.6*s,10,0),(0,0,-5*s),[x(0,-12,0,6.6,13,7.4,T,4.6)]),('fore'+q,'arm'+q,(0,-12,0),(-22,0,0),[x(0,-12,0,6.6,12,7,T,4.8),x(0,-11,0,8,6,8.4,AU,5),x(3.6*s,-10,3,1.4,11,6,'b_r',4.6)]),('hand'+q,'fore'+q,(0,-12,0),(0,0,0),[x(0,-5,0,6,6,6.6,T,5.2)])]
    for n,s in((0,1),(1,-1)):P+=[(f'leg{n}','body',(4.2*s,-3,0),(-4,0,0),[x(0,-13,0,7.4,14,8.6,T,4.3)]),(f'shin{n}',f'leg{n}',(0,-12.6,0),(4,0,0),[x(0,-12,0,6.6,12,7.4,T,4.6),x(0,-9,-1,8,7,8,AU,5),x(0,-10,5,1.4,10,5,'b_r',4.4)]),(f'paw{n}',f'shin{n}',(0,-11,0),(0,0,0),[x(0,-2.4,-5,9,2.6,14,T,4.9),x(0,-2.4,-13,11,1.8,4,T,5.2)])]
    P+=[('grip','handR',(0,-2,0),(64,0,0),[x(0,-30,0,2.4,66,2.4,AU,4),x(0,34,0,13,2.6,2.6,AU,5),*[x(g*5.4,36,0,2.2,13 if g else 18,2.2,AU,5.4) for g in(-1,0,1)]]),('shield','foreL',(5,-6,0),(0,0,0),[*[x(0,-10+abs(i)*2.4,i*4.4,2.6,20-abs(i)*3.4,4,S_,5.6-abs(i)*.3) for i in range(-2,3)],x(1.6,-3,0,2,6,6,AU,5.4)])]
    finish('triton',P,(1.,2.9),'Тритон-страж','Triton Guard',[W_('crest',1,2,.06),W_('fnL',1,8,.08),W_('fnR',1,-8,.08)],WK(28,.8),SM)

def whale():
    RP['lvw']=RP['b_b'];L_=[];N_=lambda x_,y,z_,w_,h,d,r,t=4,p='smooth':beasts.B(x_,y,z_,w_,h,d,r,t,p)
    sit=lambda x,w_:(12.0 if max(abs(x),abs(x+w_))<7.9 else 9.5 if max(abs(x),abs(x+w_))<11.6 else 7.0)
    G=[N_(a,sit(a,w_)-.2,c,w_,1.1,d,'b_f',5) for a,c,w_,d in((-10,-16,2,12),(5,-12,2,18),(-3,4,2,14),(8,6,2,10),(-11,10,2,9))]+[N_(s*13.0-.6,b,c,1.2,2,d,'b_f',5) for s in(-1,1) for b,c,d in((2,-16,12),(-4,-10,14),(4,2,14),(-3,12,10))]+[N_(x,10.4,z,6,3.4+k*1.4,7,'b_k',5) for k,(x,z) in enumerate(((-6.4,-18),(.6,-6),(-5.6,5)))]
    S19.swim('lava_whale',(4.2,3.4),'Лавовый кит','Lava Whale','b_b',3,27,25,112,('b_f',3.6),((.78,.62),(.96,.92),(1,1),(.70,.68),(.34,.32)),dorsal=(7,9,5,1.8),dz=12,fins=(30,11,5,22),tail=(26,13,7),flat=1,tw=512,wob=5,f=.05,ey=-.12,ez=.30,low=.3,b1=G,hx=[N_(-9+i*5.6,(2.6,4.6,4.6,2.6)[i],-20+(i%2)*6,3.4,2.6,5,'b_k',5) for i in range(4)],mx=[N_(-7+i*2.8,-6.6,-18,1,1,18,'b_f',5) for i in range(6)])
    WD['lava_whale']=('Лавовый кит','Lava Whale')

def drill(): # a cabin, a boiler, tracks, and a cone that turns
    O,I,F=AN.O,AN.I,AN.F;B=beasts.B;C=lambda *a,**k:B(*a[:6],'copper',a[6] if len(a)>6 else 4,'plate',**k);b=[]
    for q in(-1,1):b+=[B(q*12-4,-12,-20,8,11,42,'b_k',3,'plate'),B(q*12-4.4,-10,-22,8.8,7,46,'b_k',2,'plate'),*[I(q*12-4.7,-12.4,-19+i*7,9.4,1.2,4,5) for i in range(6)],*[I(q*12-4.7,-.8,-19+i*7,9.4,1.2,4,5) for i in range(6)],*[I(q*16.2-.6,-9,-15+i*10,1.2,5,5,6) for i in range(4)]]
    b+=[O(-9,-5,-18,18,5,38,3),I(-10,0,-19,20,2,40,4),C(-9,2,8,18,14,13,4),I(-9.6,5,7.6,19.2,2,13.8,5),I(-9.6,12,7.6,19.2,2,13.8,5),C(-5,16,10,4,12,4,5),I(-5.6,26,9.4,5.2,3,5.2,4),C(3,16,12,3,7,3,5),B(-4,5,20.6,8,6,1,'b_f',4,'smooth'),I(-5,4,20.4,10,1.4,1.6,5),I(-10.4,2,-19,20.8,9,2.4,4),*[I(q*9.6-.8,2,-18,1.6,24,1.6,5) for q in(-1,1)],*[I(q*9.6-.8,2,5,1.6,24,1.6,5) for q in(-1,1)],F(-11,26,-20,22,2,27,4),B(-11.4,25.4,-20.4,22.8,1.2,27.8,'b_g',5,'plate'),*AN.chair(2,0),*[B(q*7-2,12,-20.6,4,4,2.4,'b_f',6,'smooth') for q in(-1,1)],I(-6,11,-15,12,1.6,5,5)]
    parts=[('body',None,(0,14,0),(0,0,0),b),('neckd','body',(0,1,-20),(0,0,0),[I(-7,-7,-5,14,14,6,4),B(-7.6,-7.6,-3,15.2,15.2,1.6,'b_g',5,'plate')]),('bit','neckd',(0,0,-5),(0,0,0),[I(-9+i*1.5,-9+i*1.5,-4-i*4.4,18-i*3,18-i*3,4.6,4+i%2) for i in range(6)]+[B(-1.2,-1.2,-31,2.4,2.4,5,'b_g',6,'plate')]+[B((9.2-i*1.5)*a-1.2,(9.2-i*1.5)*c-1.2,-4-i*4.4,2.4,2.4,4.6,'b_g',5,'plate') for i in range(5) for a,c in((cos(i*.7+k*2.09),sin(i*.7+k*2.09)) for k in range(3))]),('lever','body',(5,12,-13),(-20,0,0),[I(-.6,0,-.6,1.2,6,1.2,5),B(-1.1,5.4,-1.1,2.2,2.2,2.2,'b_r',5,'plate')])]
    beasts.mob('drill_car',(2.5,2.6),'Буровая машина','Boring Machine',parts,idle=[AN.w('lever',0,4,.07)],walk=[],clips=dict(hit=dict(bit=KK(z,(20,0,0,360)),lever=KK(z,(4,34,0,0),(20,0,0,0)))),tw=256);WD['drill_car']=('Буровая машина','Boring Machine')
ALL_=dict(royal_golem=royal,obsidian_golem=obsidian,moss_golem=moss,imp=lambda:fiend('imp',False),devil=lambda:fiend('devil',True),triton=triton,lava_whale=whale,drill_car=drill)
for f in ALL_.values():f()
if __name__=='__main__':
    show=len(sys.argv)>1;beasts.A_='/tmp/prev/' if show else OUT
    for k in ALL_:P,T=beasts.build(k);print(k,len(P),sum(len(p['boxes']) for p in P),T.shape[:2])
    if show:
        from PIL import Image
        S=Image.new('RGB',(4*420,4*380),(84,92,100))
        for i,k in enumerate(ALL_):
            for j,(y,c,a) in enumerate(((-32,None,0),(28,'hit',9))):im=beasts.preview(k,420,yaw=y,clip=c,at=a);im=(im if hasattr(im,'convert') else Image.fromarray(im)).convert('RGB').resize((380,380));S.paste(im,(i%4*420,(i//4*2+j)*380))
        S.save('/tmp/b30.jpg',quality=85)
