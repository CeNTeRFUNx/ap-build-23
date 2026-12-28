"""1.12: the hunter who remembers you, and what goes by in the dark below."""
from beasts19 import *
ramp_('hnt_',284,.020,.10,.52);ramp_('hnb_',250,.018,.13,.44);ramp_('aby_',232,.034,.07,.50);ramp_('abl_',196,.085,.34,.95)
def hunter():
    # the skull of a stag, worn over what is behind it; the horns are broken, and nobody looks out of the sockets but eight points
    skull=[('mask','head',(0,1.4,-6.6),(26,0,0),[B(-3.9,-2,-2.6,7.8,5,4,'bone',4,'bone'),B(-3.1,-2.2,-6.2,6.2,4.2,3.8,'bone',5,'bone'),B(-2.4,-2.2,-10,4.8,3.4,4,'bone',5,'bone'),B(-1.9,-2.2,-13.4,3.8,2.6,3.6,'bone',6,'bone'),B(-1.,.1,-13.1,2,.8,3.4,'void',0,'smooth'),B(-2.9,2.7,-2,5.8,1.2,3.2,'bone',6,'bone'),B(-.4,1.6,-9.6,.8,.7,7,'oldbone',3,'bone'),
        *[B(s*3.35-.55,-.9,-5.4,1.1,2.8,3,'void',0,'smooth') for s in(-1,1)],*[B(s*3.5-.5,y,z,1.05,.6,.6,'gore',6,'smooth') for s in(-1,1) for y,z in((1,-4.9),(.9,-3.5),(-.1,-4.4),(-.5,-3.3))],*[B(s*1.65-.3,-3.3+(i%2)*.3,-12.6+i*1.5,.6,1.5,.7,'bone',7,'bone') for s in(-1,1) for i in range(5)]]),
       *pr('an0','mask',(2.6,3,-.6),(-18,0,38),[B(-.8,0,-.8,1.6,7,1.6,'oldbone',4,'bone')]),*[(n,'an0'+q,(0,6.6,0),(6,0,(-34 if q=="L" else 34)),[B(-.65,0,-.65,1.3,l,1.3,'oldbone',5,'bone'),B(-.4,l-.4,-.4,.8,1.6,.8,'bone',6,'bone')]) for n,q,l in(('an1a','L',7),('an1b','R',2.6))],*[(f'an2{q}','an0'+q,(0,3.6,0),(-50,0,0),[B(-.5,0,-.5,1,3.6,1,'oldbone',5,'bone'),B(-.3,3.4,-.3,.6,1.4,.6,'bone',6,'bone')]) for q in 'LR']]
    rope=lambda n,x,z,h,k:[(n,'tail',(x,1.6,z),(14,0,-16 if x>0 else 16),[B(-.35,-h,-.35,.7,h,.7,'oldbone',2,'bone'),*( [B(-1.9,-h-3,-1.7,3.8,3.2,3.6,'bone',5,'bone'),B(-1.3,-h-4,-1.7,2.6,1.2,2.4,'bone',4,'bone'),B(-1.2,-h-1.9,-4.4,2.4,1.9,3,'bone',5,'bone'),*[B(s*1.8-.3,-h-1.6,-1.2,.6,1,1,'void',0,'smooth') for s in(-1,1)]] if k else [B(-.7,-h-4.4,-.7,1.4,4.6,1.4,'bone',5,'bone'),B(-1.1,-h-5,-1.1,2.2,1,2.2,'bone',6,'bone')])])]
    hair=[(f'hr{i}','tail',(x,4.6-abs(x)*.35,z),(-46-i%3*9,0,x*-9),[B(-.35,0,-.35,.7,5.4+i%4*1.2,.7,'hnt_',2,'fur'),B(-.22,5+i%4*1.2,-.22,.45,2.2,.45,'hnt_',5,'fur')]) for i,(x,z) in enumerate([(a,b) for b in(1.5,4.5,7.5,10.5) for a in(-3.2,0,3.2)])]
    fang=pr('fg','head',(1.7,-3.2,-7.4),(16,0,-6),[B(-.9,-3.6,-.9,1.8,4.2,1.8,'hnb_',4,'plate'),B(-.55,-6.8,-.55,1.1,3.4,1.1,'oldbone',3,'bone'),B(-.3,-8.2,-.3,.6,1.6,.6,'bone',6,'bone')])
    spider('hunter','Охотник','The Hunter','hnt_','hnt_','hnt_','hnb_',pat='fur',eye='void',size=1.5,ei=0,abd=(10,8,14),tone=2,longl=30,legt=3,lp='fur',brow=False,abx='ribs',ex=skull+rope('rp0',5.2,3,2.4,1)+rope('rp1',-5.2,6,3.4,1)+rope('rp2',5,9.5,2,0)+rope('rp3',-4.6,1.4,2,0)+hair+fang,idle=[w('rp0',2,7,.06),w('rp1',2,6,.05,1),w('rp2',2,8,.07,2),w('rp3',2,7,.055),w('mask',2,3,.03)],tw=256)
    t0=lambda a,b,c,d:K([0,0,0,0],[a,0,0,0],[b,-64,0,0],[c,30,0,0],[d,0,0,0],[30,0,0,0])
    MOB['hunter']['clips']['maul']=dict(leg0=t0(3,7,10,14),leg1=t0(9,13,16,20),body=K([0,0,0,0],[7,-14,8,0],[10,10,-4,0],[13,-14,-8,0],[16,10,4,0],[21,-30,0,0],[25,20,0,0],[30,0,0,0]),head=K([0,0,0,0],[21,-18,0,0],[25,26,0,0],[30,0,0,0]))
hunter()
def abyssal():
    lure=[('lure0','head',(0,7,-6),(-38,0,0),[B(-.7,0,-.7,1.4,11,1.4,'aby_',4,'smooth')]),('lure1','lure0',(0,11,0),(-52,0,0),[B(-.5,0,-.5,1,9,1,'aby_',5,'smooth')]),('lure2','lure1',(0,9,0),(-30,0,0),[B(-1.7,0,-1.7,3.4,3.4,3.4,'abl_',7,'slime',x='glow'),B(-2.3,.6,-1.1,4.6,2.2,2.2,'abl_',5,'slime',x='glow')])]
    swim('abyssal',(2.6,1.9),'Бездонник','The Fathomless','aby_',2,21,24,150,('aby_',4),((1.05,1.16),(.80,.82),(.52,.50),(.30,.30),(.13,.14)),dorsal=(9,60,16,.6),dz=2,fins=(17,9,11,6),tail=(16,8,12),anal=(6,20,8),low=.34,gills=4,wob=13,f=.05,tw=512,ey=.24,ez=.70,eye=('abl_',7),mouth='shark',jr=20,teeth=5,mk=('spot',[('abl_',4)],5),extra=lure)
try:abyssal()
except TypeError as e:print('ABY',e)
NEW20=['hunter','abyssal']
if __name__=='__main__':
    S=Image.new('RGB',(1350,900),(70,84,92))
    for i,(n,y,c,a) in enumerate((('hunter',-35,None,0),('hunter',0,None,0),('hunter',140,None,0),('abyssal',-40,None,0),('abyssal',-90,None,0),('hunter',-50,'maul',21))):
        if n in MOB:q=preview(n,450,yaw=y,clip=c,at=a) if c else preview(n,450,yaw=y);S.paste(q,(i%3*450,i//3*450),q if q.mode=='RGBA' else None)
    S.save('/tmp/m.jpg',quality=90)
