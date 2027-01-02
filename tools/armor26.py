"""2.6: two suits above all others, and the old machines worn instead of a limb."""
import armor,armor2,armor3,armor4,armor5
from armor5 import *
import json,os
RP.update(obs=Z.H('050508 0c0c12 15151e 20202c 2e2e3e 444458 6c6c86 b0b0c8'),sung=Z.H('2c1404 5a2e08 8e5410 c0801c e8b03c fad470 fff0b8 ffffff'),ivw=Z.H('5a4c44 8a7868 b4a48e d2c6b0 e8e0d0 f6f2e8 fffdf8 ffffff'),brs=Z.H('1c1008 3a2410 5e401c 8a622c b48a44 d8b46c f4dca4 fffae0'),sfl=Z.H('3c0804 7c1a06 c43c08 f4780c ffb02c ffdc70 fff6c4 ffffff'))
S26={}
m='obs';k=key(m,'sung','sfl')
S26['archon']=flat(HEAD([bx(-4.8,-1.4,-4.8,9.6,10,9.6,m,2,art=dict(front=art(['3344444433','3444664443','3334664333','22333333 2'.replace(' ','3'),'#*22662##*'[:0]+'**#2662#**','##**66**##','2222662222','2322662232','.32.66.23.','..2.66.2..'],{'2':(m,2),'3':(m,3),'4':(m,4),'6':('sung',5),'#':P_,'*':('sfl',6,1),'.':P_}))),bx(-5.4,4.6,-5.6,10.8,2,11,'sung',4),*[bx(q*4-1.3,-3.2,-5.5,2.6,4.4,2,m,3,seg=2) for q in(-1,1)],bx(-.9,-2,-6,1.8,11,1.4,'sung',5),*[bx(x-.7,6.4,-5.6+abs(x)*.5,1.4,7.4-abs(x)*1.1,1.4,'sung',5) for x in(-4,-2,0,2,4)],bx(-.8,9,-6.2,1.6,2,.9,'sfl',6,'cry')]),
 *horn('helmet.an','helmet.head',(4.8,5,1),[((-20,0,-62),4.6,2.4),((-8,0,46),5,1.8),((-6,0,10),4.2,1.1)],m,'sung'),
 *core(m,'black','sung',3,body=[bx(-6.2,-3.6,-4.4,12.4,4.6,8.8,m,4,seg=2),bx(-5.6,-6,-4,11.2,1.1,1.2,'sung',5),bx(-2.2,-9,-4.3,4.4,5.4,1.4,'sung',4),bx(-1.2,-8,-4.9,2.4,3.2,.9,'sfl',6,'cry'),*[bx(q*4-.5,-10.6,-3.8,1,5,1,'sung',5) for q in(-1,1)]],arm=[bx(-2.2,-10.9,-3.5,6.4,4.2,7,m,4,seg=2),bx(-2.4,-7.2,-3.7,6.8,1,7.4,'sung',5),bx(3.9,-10.4,-.7,1.6,3.6,1.4,'sung',5)],leg=[bx(-1.8,-7.2,-3.8,4.2,3,1.6,'sung',4)],boot=[bx(-2.4,-12.1,-5.8,5.4,2.6,3.2,m,5),bx(-.5,-11.4,-6.6,1.4,2.6,1.4,'sung',5)],belt=[bx(-2,-13.5,-3.9,4,3.8,1.2,'sung',5),bx(-.8,-12.6,-4.4,1.6,1.8,.7,'sfl',6,'cry')]),
 *plates('chest.p','chest.arm',(2.2,2,0),-6,[(11,4,10.6,0.,0.,0),(9.6,3.2,9.4,1.2,-2.6,-8),(8,2.8,8,2.2,-5,-16)],m,3,'sung'),*pr('chest.sp','chest.arm',(3,3.6,0),(0,0,-30),[bx(-1.1,0,-1.1,2.2,5,2.2,'sung',4),bx(-.6,4.8,-.6,1.2,2.6,1.2,'sung',6)]),
 *cape(21,'crimson',2,13,4,parts=[bx(-6.5,-2.6,.3,13,3,1.6,m,4),bx(-6.5,-21,.4,1.2,20,.9,'sung',4),bx(5.3,-21,.4,1.2,20,.9,'sung',4),bx(-2.6,-13,1,5.2,5.2,.5,'sung',5)]),*skirt(m,3,10,'crimson'))
m='ivw';k=key(m,'sung','sfl')
def swing(i,y,a,l,t):return pr(f'chest.w{i}','chest.body',(1.6,y,4.6),(8,-16,a),[bx(-1,-.9,-.5,2,l*.86,1.3,'sung',4),*[bx(.8+j*1.9,l*.12+j*.4,.12*j,2.,l*.9-j*1.9,.6,m,t-(j%2),'cloth') for j in range(4)]])
S26['seraph']=flat(HEAD([bx(-4.7,-1.2,-4.7,9.4,9.8,9.4,m,4,art=dict(front=art(['6666666666','6666666666','.66666666.','*..6666..*','.**.66.**.','..**66**..','....66....','6...66...6','66.5665.66','6655555566'],{'6':(m,6),'5':(m,5),'4':(m,4),'#':('sung',3),'*':('sfl',6,1),'.':P_}))),bx(-5.4,-4,-3.6,10.8,13,9.4,m,5,'cloth',fringe=1),bx(-5.2,5.8,-5.4,10.4,1.8,1.2,'sung',5)]),
 one('helmet.halo','helmet.head',(0,8.5,5.6),(0,0,0),[bx(-7.5,-5,0,1.2,10,1,'sung',5),bx(6.3,-5,0,1.2,10,1,'sung',5),bx(-5,6.3,0,10,1.2,1,'sung',5),*[bx(q*5.9-.9,4.8,0,1.8,1.8,1,'sung',5) for q in(-1,1)],bx(-.8,7.4,-.1,1.6,4,1.2,'sung',6),*[bx(q*4-.6,7.2,0,1.2,2.6,1,'sung',5) for q in(-1,1)],*[bx(q*8.2-.5,-1,0,2,1.4,1,'sung',5) for q in(-1,1)]]),
 *core(m,'umber','sung',5,body=[bx(-5.9,-3.2,-4.1,11.8,4.2,8.2,m,6,trim=('sung',5,'b')),bx(-.8,-10.6,-4.1,1.6,9,1,'sung',5),bx(-3,-6.4,-4.1,6,1.5,1,'sung',5),bx(-1.1,-6.8,-4.7,2.2,2.4,.9,'sfl',6,'cry')],arm=[bx(-2.1,-10.8,-3.3,6.2,3,6.6,m,6,trim=('sung',5,'b'))],boot=[bx(-2.3,-7,-3,5.2,1,6.2,'sung',5)]),
 *plates('chest.p','chest.arm',(1.9,1.8,0),-10,[(9,3.4,8.8,0.,0.,0),(7.8,2.6,7.6,1.,-2.2,-10)],m,5,'sung'),*swing(0,-1,-50,25,6),*swing(1,-4,-84,21,5),*swing(2,-8,-116,16,6),*skirt(m,5,12,'sung'))
# ---- the old machines; an arm is 4 wide and hangs from its shoulder, a leg likewise
def L_(*p):return flat(*p)
def R1(slot,limb,bo):return [(f'{slot}.{limb}','',None,None,bo)]
m='brs'
def arm_r(parts):A=ARM(parts);return [q for q in(A if isinstance(A,list) else [A]) if q[0].endswith('armR') or q[0].endswith('R')]
ARMR=lambda b:[q for q in flat(ARM(b)) if q[0].startswith('chest.armR')]
LEGS=lambda b:flat(LEG(b))
LIMBS=dict(
 ram_arm=ARMR([bx(-1.9,-4.6,-2.9,5.8,6.4,5.8,m,3,seg=2),bx(-1.5,-9,-2.4,5,4.8,4.8,'iron',3),bx(-2.4,-13.4,-3.4,6.8,5,6.8,m,4,seg=2),bx(-1.6,-14.6,-2.6,5.2,1.6,5.2,'iron',5),bx(3.6,-9.4,-1,1.4,8,2,'iron',5),bx(-.4,-3.4,-3.5,2.8,2.8,1,'sfl',5,'cry'),bx(1.6,.6,2,1.4,4,1.4,'iron',3)]),
 hook_arm=ARMR([bx(-1.7,-4.6,-2.7,5.4,6,5.4,'iron',3),bx(-1.5,-9.6,-2.5,5,5.4,5,m,3,seg=2),bx(-.6,-7.6,-4.4,3.2,3.2,2.4,m,5),bx(.4,-12.6,-.7,1.4,3.6,1.4,'iron',5),bx(-1.4,-13.6,-.7,5,1.4,1.4,'iron',5),bx(-2,-13.4,-.7,1.2,3,1.2,'iron',6),bx(3.2,-13.4,-.7,1.2,3,1.2,'iron',6),bx(-1.2,-4.8,-3.3,4.4,1,6.6,'sung',5)]),
 saw_arm=ARMR([bx(-1.8,-4.6,-2.8,5.6,6.2,5.6,m,3),bx(-1.5,-10.6,-2.4,5,6.4,4.8,'iron',2,seg=2),bx(3.6,-13,-4,.9,8,8,'iron',6),bx(3.4,-10,-1,1.4,2,2,'sung',5),*[bx(3.7,y,z,.7,1.6,1.6,'iron',7) for y,z in((-14,-.8),(-5.4,-.8),(-9.8,-5),(-9.8,3.4))]]),
 piston_legs=LEGS([bx(-2.1,-6.8,-2.6,4.8,6.6,5.2,m,3,seg=2),bx(-1.5,-10.6,-1.9,3.6,4.2,3.8,'iron',3),bx(2.2,-10.4,-.8,1.3,8.4,1.6,'iron',6),bx(-1,-6.6,-3.5,2.6,2.2,1.2,'sung',5),bx(-2.4,-12.2,-4,5.4,2,7,m,4)]),
 wheel_legs=LEGS([bx(-2,-5.4,-2.5,4.6,5.2,5,'iron',3),bx(-1.5,-9.6,-1.9,3.6,4.6,3.8,m,3),bx(2.5,-12.2,-3,1,6,6,m,5),bx(2.4,-10.2,-1,1.5,2,2,'iron',6),bx(-2.2,-12.1,-4.4,4.8,2.2,7.2,'iron',4),bx(-.8,-5,-3.2,2.2,2.2,1,'sfl',5,'cry')]),
 steam_heart=flat(BODY([bx(-3.4,-8.6,-4.4,6.8,6.8,2,m,3),bx(-2.2,-7.4,-5.1,4.4,4.4,1,'sfl',5,'cry'),bx(-.5,-8,-5.4,1,5.6,.7,'sung',5),bx(-5.2,-2.4,-3.3,10.4,1,6.6,'umber',3,'leather'),bx(-3,-7,3,2.4,8,2.4,'iron',4),bx(.6,-7,3,2.4,8,2.4,m,4),bx(-2.6,1,3.4,1.6,2,1.6,'iron',6),bx(1,1,3.4,1.6,2,1.6,'iron',6)])))
if __name__=='__main__':
    import sys;armor.SET.clear();armor.SET.update(S26);armor.go('/tmp/arm26.png')
    for a in LIMBS.values():assert a
    keep={f:open(A_+f'textures/item/archon_{f}.png','rb').read() for f in SLOT} if 'SLOT' in globals() else {}
    armor.SET.clear();armor.SET.update({'limb_'+n:p for n,p in LIMBS.items()});armor.go('/tmp/limb26.png')
    for n in LIMBS:
        for s in('helmet','chestplate','leggings','boots'):
            f=A_+f'textures/item/limb_{n}_{s}.png'
            if os.path.exists(f):
                if s==('leggings' if 'legs' in n else 'chestplate'):os.replace(f,A_+f'textures/item/jewel_{n}.png')
                else:os.remove(f)
    for n in S26:
        for s in('helmet','chestplate','leggings','boots'):
            for d in(f'items',f'models/item'):t=open(A_+f'{d}/fate_{s}.json').read().replace('fate_',n+'_');open(A_+f'{d}/{n}_{s}.json','w').write(t)
        open(A_+f'equipment/{n}.json','w').write(open(A_+'equipment/fate.json').read().replace('fate',n))
