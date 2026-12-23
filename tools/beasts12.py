"""1.0: the one at the end. Everything the mothers ever swallowed grew together into it."""
from beasts11 import *
P=[('body',None,(0,30,4),(-6,0,0),[B(-20,-16,-16,40,34,34,'fles',3,'flesh',x='spots',sp=('nerv',5)),B(-16,17,-12,32,7,26,'fles',4,'flesh',x='spots',sp=('gore',4)),*[B(-2.4,23,-9+i*6,4.8,7+(i*5%7),3.6,'bone',5,'bone') for i in range(5)],*MK(-12,-10,-16.8,11,8,6),*MK(13,1,-16.8,9,7,5),*MK(-2,-15,-16.6,8,5,5),*[eyeball(x,y,z,s,r) for x,y,z,s,r in((-13,10,-16,8,'gold'),(15,-9,-16,6,'venom'),(9,14,-14,7,'gore'),(-5,17,-12,5,'teal'),(18,10,-8,6,'vio'),(-19,3,-6,6,'gold'),(-19,-8,6,5,'gore'))]]),
 ('head','body',(0,4,-16),(0,0,0),[B(-12,3,-10,24,9,11,'fles',5,'flesh',x='spots',sp=('nerv',6)),*TEETH(-11,11,.2,-10,11,4.4),*TEETH(-9,9,1.4,-6.6,9,3.6),B(-10,-8,-2.2,20,13,2,'void',1,'smooth',front=[E(x,y,'gore',3) for x in range(6,14) for y in range(5,10)]),*[B(-9+i*4.5-1.4,12,-6,2.8,6+(i%2)*5,2.8,'gold',5,'plate') for i in range(5)],eyeball(-7.4,8.4,-10,4.4,'gore'),eyeball(7.4,8.4,-10,4.4,'gore'),eyeball(0,9.6,-10.4,5.4,'gold')]),
 ('jaw','head',(0,-5,0),(12,0,0),[B(-12.6,-7,-12,25.2,7.4,13,'fles',4,'flesh',x='spots',sp=('gore',4)),*TEETH(-11.4,11.4,.2,-11.6,11,4.2),*TEETH(-9,9,.2,-8,9,3.4)]),
 ('tongue','jaw',(0,.6,-3),(-6,0,0),[B(-3.2,-1.4,-16,6.4,2.4,16,'pink',4,'slime'),B(-2.4,-1,-23,4.8,2,7.4,'pink',5,'slime')]),
 *arms(21,8,23,25,'fles','flesh',9),
 *[(f'ten{i}','body',(8*(i-2),13,17),(-46,0,9*(2-i)),[B(-1.9,0,-1.9,3.8,14,3.8,'gore',4,'slime')]) for i in range(5)],*[(f'tez{i}',f'ten{i}',(0,13.4,0),(44,0,0),[B(-1.3,0,-1.3,2.6,14,2.6,'gore',5,'slime'),B(-.9,14,-.9,1.8,5,1.8,'bone',6,'bone')]) for i in range(5)]]
L_=[]
for i in range(8):
    s=1 if i%2==0 else -1;j=i//2;y=26;a=25;e=34;tl=14;L=(y+a*math.sin(math.radians(e)))/math.cos(math.radians(tl))
    L_+=[(f'leg{i}',None,(14*s,y,-10+j*9),(0,(30-20*j)*s,e*s),[B(0 if s>0 else -a,-2.6,-2.6,a,5.2,5.2,'fles',4,'flesh',x='spots',sp=('gore',4)),B((3 if s>0 else -a+3),2.2,-1.2,a-6,2.2,2.4,'bone',5,'bone')]),(f'shin{i}',f'leg{i}',((a-.8)*s,0,0),(0,0,-(e-tl)*s),[B(-2,-L*.55,-2,4,L*.55+2,4,'fles',3,'flesh',x='rings'),B(-1.4,-L,-1.4,2.8,L*.5,2.8,'bone',5,'bone'),*[B(-1.9*s-.6,-L*.3-k*5,-2.8,1.2,1.2,2,'bone',6,'bone') for k in range(3)]])]
SW2=dict(head=K([0,0,0,0],[14,-26,0,0],[17,18,0,0],[44,0,0,0]),jaw=K([0,0,0,0],[14,50,0,0],[40,34,0,0],[56,0,0,0]),body=K([0,0,0,0],[14,-12,0,0],[18,8,0,0],[44,4,0,0],[56,0,0,0]))
mob('progenitor',(4.6,4.6),'Прародитель','The Progenitor',P+L_,idle=[w('body',4,.6,.05),w('head',0,4,.05),w('jaw',0,8,.05,.6)]+[w(f'ten{i}',2,10,.08,i*1.1) for i in range(5)]+[w(f'tez{i}',0,16,.09,i*.8) for i in range(5)],walk=JW(8,18,.5)+[w('body',4,.8,1.)],
 clips=dict(arc=ARC(),tongue=dict(head=K([0,0,0,0],[10,-24,0,0],[14,16,0,0],[26,6,0,0],[38,0,0,0]),jaw=K([0,0,0,0],[10,44,0,0],[28,40,0,0],[38,0,0,0]),tongue=K([0,0,0,0,0,0,0,1],[10,0,0,0,0,0,0,1],[14,0,0,0,0,0,-4,5.5],[26,0,0,0,0,0,-4,5.0],[34,0,0,0,0,0,0,1],[38,0,0,0,0,0,0,1])),slam=SLAM(38),call=CALL(),breath=SW2,roots=SLAM(50),meteor=CALL(),beam=SW2,vortex=SW2),tw=512)
BOSS=BOSS+['progenitor'];NEW12=['progenitor']
if __name__=='__main__':q=preview('progenitor',900);S=Image.new('RGB',q.size,(66,68,74));S.paste(q,(0,0),q);S.save('/tmp/m.jpg',quality=90)
