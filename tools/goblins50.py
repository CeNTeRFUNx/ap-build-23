"""2.5: the people of the goblin village. Small, big-headed, all ears; the same skin and eyes as their shaman."""
import sys,json,os
sys.path.insert(0,'/home/claude/work/v3')
import lords43,beasts
from lords43 import *
from beasts import MOB
OUT='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
def body(kind):
    o=lambda cx,y,cz,w,h,d,t=4.5,b=.16,r=GR:bl(cx,y,cz,w,h,d,r,t,b=b);x=lambda *a,r=GR:X(*a[:6],*(a[6:] or (4.8,)),r)
    cub=kind=='goblincub';old=kind=='goblinelder';cook=kind=='goblincook';L=9 if cub else 14;cl={'goblinguard':LE,'goblinhunter':'u_f','goblincook':'t_r','goblinelder':FI,'goblincub':LE}[kind]
    P=[('body',None,(0,2*L+3,0),(10 if not old else 22,0,0),[*o(0,-4,0,19,9,14,4,.16,cl),*o(0,4,0,18 if not cook else 24,8,14 if not cook else 20,4.3),X(0,3,-7.4 if not cook else -10.6,12,7,2.4,4.6,UB)]),
       ('chest','body',(0,11,0),(12 if not old else 30,0,0),[*o(0,0,0,24,11,16,4.6),*([X(0,-2,0,25.4,8,17.4,4.2,cl)] if kind in('goblinguard','goblinhunter') else [])])]
    P+=[('neck','chest',(0,11,-3),(-8,0,0),[x(0,-3,0,9,7,9,4.2)]),('head','neck',(0,3,-3),(-16 if not old else -40,0,0),[*o(0,0,0,28,17,22,4.6),x(0,-3,-2,23,5,18,4.4)]),
        ('ns0','head',(0,8,-10.4),(100,0,0),[x(0,-2,0,7,9,6.4,5)]),('ns1','ns0',(0,7,0),(28,0,0),[x(0,0,0,5,7 if not old else 11,4.6,5.2)]),
        ('jaw','head',(0,-2,0),(8,0,0),[x(0,-5,-1.6,24,5,19,4.7),*[tooth(s*(4+i*5),-1,-10.6,2.4,(6,3.4)[i],6) for s in(-1,1) for i in(0,1)]])]
    for s,q in LR:
        P+=[('bw'+q,'head',(.6*s,11.4,-10.6),(0,-8*s,(-16 if kind in('goblinguard','goblinhunter') else 12 if cub else -4)*s),[x(6.6*s,0,0,12,3.4,4.4,5.3)]),('ey'+q,'head',(7*s,7.6,-10.8),(0,-6*s,-8*s),[Q(-4.4,-2.6,-.4,8.8,5.8,1.6,'pit',0),Qg(-3.2,-1.6,-1,6.4,3.6,1.2,VY,4.4),Q(-1,-1.8,-1.5,1.8,4,1,'pit',0)])]
        P+=[('er'+q,'head',(13*s,7,1),(0,-22*s,-10*s),[x(8*s,-5,0,17,11,3.6,4.7),x(8*s,-3.4,-1.6,13,7,1.8,3.4,r=VC)]),('es'+q,'er'+q,(15.6*s,0,0),(0,-8*s,12*s),[x(6*s,-3,0,13,7,3,5),x(5*s,-1.6,-1.4,9,3.6,1.6,3.4,r=VC)]),('et'+q,'es'+q,(12*s,1,0),(0,0,14*s),[x(4*s,-1.6,0,9,3.6,2.4,5.5)])]
        P+=[('arm'+q,'chest',(13.6*s,9,0),(0,0,-8*s),[x(0,-13,0,7.4,15,8,4.5),*([X(0,-4,0,11,7,11,4.6,IR)] if kind=='goblinguard' else [])]),('fore'+q,'arm'+q,(0,-13,0),(-18,0,0),[x(0,-13,0,8.4,14,8.4,4.6),X(0,-11,0,9.6,4,9.6,4.2,cl)]),('hand'+q,'fore'+q,(0,-13,0),(0,0,0),[x(0,-6.6,0,9,7,7.4,5)])]
    for n,s in((0,1),(1,-1)):P+=[(f'leg{n}','body',(5.6*s,-2,0),(-10 if not old else -22,0,0),[x(0,-L,0,8.4,L+2,9,4.4)]),(f'shin{n}',f'leg{n}',(0,-L+.4,0),(0,0,0),[x(0,-L+1,0,7.4,L+1,7.6,4.6),X(0,-L*.55,0,8.8,L*.4,9,4,LE)]),(f'paw{n}',f'shin{n}',(0,-L+1,0),(0,0,0),[x(0,-3.4,-2.6,9.4,4,14,4.7),*[X(-3+i*3,-3.4,-10,2.2,2.6,3,5.4,UB) for i in range(3)]])]
    if kind=='goblinguard':
        P+=[('helm','head',(0,16,0),(-6,0,0),[X(0,-2,0,30,6,24,4.3,IR),X(0,3,0,23,5,19,4.9,IR),X(0,-3,-12.4,5,9,2,5.2,AU),X(0,-3.4,0,31,2.4,25,5,AU)])]+[z for s,q in LR for z in bend('hr'+q,'helm',lambda u,s=s:(s*(12+9*sin(u*2)),3+13*u**1.3,-2*u),4,5.4,2,4.8,up=(0,0,1))]
        P+=[('grip','handR',(0,-4,-2),(80,0,0),[X(0,-16,0,3.6,44,3.6,4.4,WO),X(0,24,0,8,8,8,4.4,WO),X(0,31,0,10.6,9,10.6,4.6,WO),*[X(a*6.4,33,b*6.4,2.4 if b else 4,2.4,2.4 if a else 4,6,IR) for a,b in((1,0),(-1,0),(0,1),(0,-1))],X(0,39.6,0,3,4,3,6,IR),X(0,22,0,9,2,9,5,AU)]),('shield','foreL',(6,-8,0),(0,0,0),[X(1.4,-14,0,3,28,26,4.3,WO),X(3,-14,0,1.6,28,3,4.9,IR),X(3,-1.5,0,1.6,3,26,4.9,IR),X(4,-4,0,3,8,8,5.3,AU)])]
    if kind=='goblinhunter':
        P+=[('hood','head',(0,0,0),(0,0,0),[X(0,14,1,30,6,24,4.2,UF),X(0,-3,12,30,20,4,3.8,UF),X(0,19,4,20,4,16,4.5,UF)]),('fe0','hood',(9,20,4),(-24,0,-16),[X(0,0,0,4,15,1.6,4.6,FI)]),('fe1','hood',(5,21,6),(-30,0,-4),[X(0,0,0,4,19,1.6,4.2,'v_c')]),('quiver','chest',(4,2,10),(0,0,-24),[X(0,-6,0,9,20,8,4.2,LE),X(0,13,0,10,2,9,5,AU),*[X(-2.6+i*2.6,15,(i%2)*2-1,1.4,5,1.4,5.4,FI) for i in range(3)]])]
        P+=[('bow','handL',(0,-4,-1),(70,0,0),[X(0,-5,0,3.4,10,3.6,4.8,LE)])]+[z for s,q in((1,'U'),(-1,'D')) for z in[('bo'+q,'bow',(0,5*s,0),(-20*s,0,0),[X(0,0 if s>0 else -12,0,2.8,12,3,4.6,WO)]),('bp'+q,'bo'+q,(0,12*s,0),(38*s,0,0),[X(0,0 if s>0 else -11,0,2.2,11,2.4,5,WO),X(0,9 if s>0 else -11,0,3,2,3,5.4,AU)])]]
    if kind=='goblincook':P+=[('cap','head',(0,15,1),(-8,0,6),[X(0,0,0,26,5,21,5.4,'t_r'),X(0,4,1,19,6,16,5.8,'t_r')]),('apron','body',(0,7,-11),(4,0,0),[X(0,-17,0,20,20,1.8,5.6,UB),X(0,-9,-.8,9,5,1.4,4.6,UB)]),('ladle','handR',(0,-4,-2),(60,0,0),[X(0,-6,0,2.2,30,2.2,4.6,WO),X(0,23,0,8,4,8,4.8,IR),X(0,24,0,5.6,3.4,5.6,3.4,VC)])]
    if kind=='goblinelder':P+=[('wrap','chest',(0,10,0),(0,0,0),[X(0,-3,0,28,7,20,4.2,FI),X(0,-11,8,25,13,4,3.9,FI)]),('beard','jaw',(0,-5,-9),(-14,0,0),[X(0,-9,0,15,10,4,6.4,UB),X(0,-16,.6,10,8,3,6.8,UB),X(0,-21,1,5,6,2.4,7,UB)]),('cap','head',(0,15,1),(-10,0,0),[X(0,0,0,20,4,16,4.2,LE),X(0,3,0,6,4,6,5,'u_b')]),('stick','handR',(0,-4,-2),(24,0,0),[X(0,-26,0,3.2,54,3.2,4.5,WO),X(0,26,0,9,4,4,4.7,WO)]),('lamp','stick',(0,27,-5),(-24,0,0),[X(0,-9,0,6,7,6,4.8,IR),Qg(-2,-8,-3.4,4,4,1,GE,5.6),X(0,-2,0,1.2,4,1.2,5,IR)])]
    if kind=='goblincub':P+=[('tuft','head',(0,16,1),(-14,0,8),[X(0,0,0,7,8,4,4.6,UF),X(2,6,0,4,7,3,5,UF)])]
    nm=kind+'0';mn=min(24-0,0);beasts.MOB.pop(nm,None);done(nm,order(P),1024);return MOB[nm]
W=lambda p,ax,a,f=1.,ph=0:[p,ax,a,f,ph]
def make(kind):
    m=dict(body(kind));H={p[0] for p in m['parts']};cub=kind=='goblincub'
    m['idle']=[W('body',0,1.6,.06),W('head',2,3.4,.05),W('head',1,7,.023),W('jaw',0,4,.08),W('erL',1,7,.07),W('erR',1,-7,.07,.6),W('esL',1,6,.07,-.6),W('esR',1,-6,.07),W('armL',2,2,.06),W('armR',2,-2,.06)]+[W(p,a,b,c) for p,a,b,c in(('lamp',0,9,.06),('apron',0,2,.07),('beard',0,3,.06),('fe0',0,4,.08),('fe1',0,5,.07),('tuft',0,6,.1)) if p in H]
    st=40 if cub else 32;m['walk']=[W('leg0',0,st),W('leg1',0,st,1.,3.14),W('shin0',0,st*.75,1.,1.3),W('shin1',0,st*.75,1.,4.4),W('armL',0,24,1.,3.14),W('armR',0,8 if kind in('goblinelder','goblinguard') else 24),W('body',2,4),W('body',4,1.4,2.),W('erL',2,8,2.),W('erR',2,-8,2.),W('head',2,-3)]
    K=lambda *k:[list(q) for q in k];z=(0,0,0,0)
    m['clips']={'hit':{'goblinguard':dict(armR=K(z,(5,-150,0,16),(9,-30,0,-20),(12,-20,0,-22),(18,0,0,0)),foreR=K(z,(5,-44,0,0),(9,6,0,0),(18,0,0,0)),body=K(z,(5,-10,-26,0),(9,18,26,0),(12,18,26,0),(18,0,0,0)),armL=K(z,(5,-60,0,0),(18,0,0,0))),
        'goblinhunter':dict(armL=K(z,(4,-84,0,0),(14,-84,0,0),(20,0,0,0)),foreL=K(z,(4,18,0,0),(14,18,0,0),(20,0,0,0)),armR=K(z,(4,-80,-30,0),(10,-84,30,0),(12,-84,-10,0),(20,0,0,0)),foreR=K(z,(4,-30,0,0),(10,-96,0,0),(12,-20,0,0),(20,0,0,0)),chest=K(z,(4,0,-26,0),(14,0,-26,0),(20,0,0,0)),head=K(z,(4,0,24,0),(14,0,24,0),(20,0,0,0)))}.get(kind,dict(armR=K(z,(4,-130,0,18),(8,-24,0,-14),(16,0,0,0)),armL=K(z,(5,-110,0,-18),(9,-24,0,14),(16,0,0,0)),body=K(z,(4,-8,0,0),(8,16,0,0),(16,0,0,0))))}
    MOB[kind]=m;return m
if __name__=='__main__':
    show=len(sys.argv)>1
    beasts.A_='/tmp/prev/' if show else OUT
    for k in('goblinguard','goblinhunter','goblincook','goblinelder','goblincub'):make(k);P,T=beasts.build(k);print(k,sum(len(p['boxes']) for p in P),T.shape[:2])
    if show:
        from PIL import Image
        S=Image.new('RGB',(5*420,840),(70,80,70))
        for i,k in enumerate(('goblinguard','goblinhunter','goblincook','goblinelder','goblincub')):
            for j,(y,c,a) in enumerate(((-32,None,0),(30,'hit',9))):
                im=beasts.preview(k,420,yaw=y,clip=c,at=a);S.paste(im.convert('RGB') if hasattr(im,'convert') else Image.fromarray(im).convert('RGB'),(i*420,j*420))
        S.save('/tmp/gob.png')
