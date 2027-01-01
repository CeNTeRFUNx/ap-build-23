"""2.5: the people of heaven. The same gold face with two cuts of light as their lords, in the size of a man."""
import sys
sys.path.insert(0,'/home/claude/work/v3')
import lords48,beasts
from lords48 import *
from lords46 import R_
OUT='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
WHO=('angelguard','angel','cherub')
def body(k):
    w=R_(AW);cub=k=='cherub';G=k=='angelguard';H=20 if cub else 52
    if cub:P=[('body',None,(0,26,0),(6,0,0),[*bl(0,-9,0,22,20,20,AW,4.4,b=.26),X(0,-3,-10,16,4,3,5.4,AU)]),('chest','body',(0,10,0),(4,0,0),[w(0,-2,0,18,9,16,4.7)]),('neck','chest',(0,6,-2),(0,0,0),[])];mask(P,23,(0,1,-2),(-10,0,0))
    else:
        P=[('body',None,(0,H-4,2),(2,0,0),[*bl(0,-7,0,20,10,15,AW,4,b=.18),X(0,-2,0,22,5,17,5.1,AU)]),('chest','body',(0,8,0),(5,0,0),[w(0,-2,0,18,10,13,4.2),*bl(0,7,0,29,15,19,AU if G else AW,4.7,b=.18),X(0,5.6,0,30.4,2.6,20.4,5.2,AW if G else AU)]),('neck','chest',(0,21,-2),(0,0,0),[w(0,-3,0,9,7,9,4)])];mask(P,17,(0,3,-2),(-10,0,0))
        gown(P,'body',-4,8.6,7,42,AW,9,10.4,14.5,start=30,tilt=7);P+=[('tb','body',(0,-4,-9.6),(-8,0,0),[X(0,-34,0,8.6,35,2,4.6,AC),X(0,-36,0,10,2.6,3,5.3,AU)])]
    halo(P,'ha','head',(0,13 if not cub else 17,9),15 if not cub else 15,8 if G else 0,a=3)
    for s,q in LR:
        a,l,h,at=(6.4,8,6,(11*s,5,0)) if cub else (7.4,19,7,(16*s,17,0));arm_(P,AW,q,at,a,l,l,h)
        if G:P+=[('pa'+q,'chest',(16*s,20,0),(0,0,-10*s),[*trim(2*s,-6,0,16,11,17,4.9,AU,AW)]),('br'+q,'fore'+q,(0,-17,0),(0,0,0),trim(0,0,0,11,12,11,5,AU,AU))]
        elif not cub:P+=[('sl'+q,'fore'+q,(0,-19,0),(0,0,0),[X(0,0,0,13,15,13,4.6,AW),X(0,-1,0,14,3,14,5.2,AU)])]
        fw(P,q,'chest',((7 if not cub else 6)*s,15 if not cub else 5,10 if not cub else 9),(-12,20,24),.62 if G else .54 if not cub else .34,nm='w')
    leg_(P,AW,6 if not cub else 5,7.4 if not cub else 7,23 if not cub else 9,23 if not cub else 9,10 if not cub else 9,(((-6,-6,-4),(12,0,2)),((5,6,4),(8,0,-2))),nail=None)
    if G:P+=[('grip','handR',(0,-5,-2),(4,0,0),[X(0,-40,0,3,86,3,4.5,AC),X(0,40,0,8,4,6,5.1,AU),X(0,-43,0,5,5,5,5.1,AU)]),('sp','grip',(0,43,0),(180,0,0),point(9,26,3,AW,AU,1)),('plu','head',(0,16,2),(-16,0,0),[X(0,0,0,3.4,13,15,5,AU),X(0,11,3,2.8,8,11,5.4,AU)])]
    elif not cub: # a harp in the crook of the arm
        P+=[('harp','handL',(0,-5,-4),(70,0,0),[X(0,-8,0,3,30,3.4,5,AU),X(0,20,-8,3,3.4,20,5.3,AU),X(0,-8,-7,3,3.4,16,4.9,AU),*[Qg(-.4,-5+i*.4,-5-i*3.4,.8,25-i*.6,.6,AL,4.6) for i in range(4)]])]
    else:P+=[('tuft','head',(0,21,0),(-10,0,6),[X(0,0,0,7,6,5,5.2,AU),X(2,4,0,4,5,3.4,5.6,AU)])]
    nm=k+'0';beasts.MOB.pop(nm,None);done(nm,order(P),1024);return MOB[nm]
W=lambda p,ax,a,f=1.,ph=0:[p,ax,a,f,ph]
def make(k):
    m=dict(body(k));H={p[0] for p in m['parts']};cub=k=='cherub';G=k=='angelguard'
    fl=8 if not cub else 22;f=.07 if not cub else .5
    m['idle']=[W('body',0,1.2,.06),W('head',2,2.4,.045),W('head',1,7,.021),W('ha',2,5,.03)]+[z for s,q in LR for z in(W('wa'+q,1,fl*s,f),W('wb'+q,2,fl*.5*s,f,-.6),W('arm'+q,2,2*s,.06))]+[W(p,a,b,c) for p,a,b,c in(('tb',0,3,.07),('harp',0,2,.06),('tuft',0,6,.1),('plu',0,3,.08)) if p in H]
    st=30 if not cub else 22;m['walk']=[W('leg0',0,st),W('leg1',0,st,1.,3.14),W('shin0',0,st*.6,1.,1.3),W('shin1',0,st*.6,1.,4.4),W('armL',0,8 if not G else 20,1.,3.14),W('armR',0,6 if G else 20),W('body',2,2.4),W('wbL',2,6,2.),W('wbR',2,-6,2.)]+([W(f'gb{i}',0,5,1.,i*.7) for i in range(9)] if not cub else [])
    K=lambda *q:[list(x) for x in q];z=(0,0,0,0)
    m['clips']={'hit':dict(armR=K(z,(6,-60,0,20),(10,-96,0,-8),(13,-92,0,-8),(20,0,0,0)),foreR=K(z,(6,-70,0,0),(10,0,0,0),(13,0,0,0),(20,0,0,0)),grip=K(z,(5,140,0,0),(10,176,0,0),(13,176,0,0),(20,0,0,0)),body=K(z,(6,-6,-24,0),(10,16,22,0),(13,16,22,0),(20,0,0,0)),waL=K(z,(6,0,-20,0),(10,0,26,0),(20,0,0,0)),waR=K(z,(6,0,20,0),(10,0,-26,0),(20,0,0,0))) if G else dict(armR=K(z,(5,-130,0,18),(9,-30,0,-12),(16,0,0,0)),body=K(z,(5,-8,0,0),(9,14,0,0),(16,0,0,0)),waL=K(z,(5,0,-20,0),(9,0,24,0),(16,0,0,0)),waR=K(z,(5,0,20,0),(9,0,-24,0),(16,0,0,0)))}
    MOB[k]=m;return m
if __name__=='__main__':
    show=len(sys.argv)>1;beasts.A_='/tmp/prev/' if show else OUT
    for k in WHO:make(k);P,T=beasts.build(k);print(k,sum(len(p['boxes']) for p in P),T.shape[:2])
    if show:
        from PIL import Image
        S=Image.new('RGB',(3*500,1500),(70,80,90))
        for i,k in enumerate(WHO):
            for j,(y,c,a) in enumerate(((-30,None,0),(150,None,0),(30,'hit',10))):
                im=beasts.preview(k,500,yaw=y,clip=c,at=a);S.paste(im.convert('RGB') if hasattr(im,'convert') else Image.fromarray(im).convert('RGB'),(i*500,j*500))
        S.save('/tmp/ang.png')
