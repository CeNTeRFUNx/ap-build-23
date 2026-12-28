"""Chests of eight kinds, machines, spikes and webs."""
from props import *
import props as PP
import beasts10
PR.clear();VAR={}
def ware(n,ru,en,*states):
    """states: (suffix, parts); every state is a model of its own."""
    VAR[n]=(ru,en,[s for s,_ in states])
    for s,parts in states:prop(n+s,ru,en,parts,tw=128 if n in('great_chest','vault_chest') else 64)
# ------------------------------------------------------------ chests
def chest(n,ru,en,body,lid,extra=lambda:[],inner='gold',hinge=(0,9,6.6),ropen=45):
    m=max((q['b'] for q in body if q['b'][3]>9 and q['b'][5]>9),key=lambda q:q[1]+q[4]);d=m[1]+m[4]-9 # a dark hollow with a rim, the hoard in it
    hoard=[B(m[0]+1.3,8.9+d,m[2]+1.3,m[3]-2.6,.3,m[5]-2.6,'void',0,'void'),B(-5,7+d,-5,10,2.5,10,inner,3,'scale',x='spots'),B(-3,9+d,-3,3,1.4,3,inner,6,'plate'),B(1,9+d,0,2.4,2,2.4,'ghost',6,'ice',x='glow')]
    ware(n,ru,en,('',[V('a',P0,P0,*body,*extra(),*lid)]),('_open',[V('a',P0,P0,*body,*hoard,*extra()),V('lid',(ropen,0,0),hinge,*lid)]))
bx=lambda r,t,p,x='',h=9:[B(-7,0,-6.6,14,h,13.2,r,t,p,x=x)]
chest('bone_chest','Костяной ларь','Bone Chest',bx('oldbone',3,'bone','ribs')+[B(x,0,z,2,10,2,'bone',5,'bone') for x in(-7.6,5.6) for z in(-7.2,5.2)],[B(-7.4,9,-7,14.8,3,14,'bone',4,'bone',x='bands'),skull(0,8.4,-7.8,5,'gore'),*[B(x,12,-1,1.4,1.8,1.4,'bone',5,'bone') for x in(-6,-2,2,5)]])
chest('cocoon_chest','Сундук в коконе','Cocooned Chest',bx('wood',2,'wood','bands')+[B(-7.6,0,-7.2,6,10,14.4,'silk',5,'cloth',x='web'),B(3,0,-7.4,4.8,7,14.8,'silk',4,'cloth',x='web'),B(-8,0,-8,16,1.6,16,'silk',5,'wool',x='fringe')],[B(-7,9,-6.6,14,4,13.2,'wood',3,'wood',x='rim'),B(-7.6,9.6,-7.2,8,4,14.4,'silk',5,'cloth',x='web'),B(-1.4,7,-7.6,2.8,3.4,1.4,'silk',6,'wool'),B(3,12.6,-3,3.4,2.4,3.4,'amber',5,'slime',x='glow')],inner='silk')
chest('ember_chest','Пепельный сундук','Ember Chest',bx('ash',3,'plate','cracks')+[B(x,0,z,2.4,9.6,2.4,'black',4,'plate') for x in(-7.8,5.4) for z in(-7.4,5)]+[B(-4,2,-7,8,1.4,1,'fire',5,'lava',x='glow'),B(-4,5,-7,8,1.4,1,'fire',5,'lava',x='glow')],[B(-7.6,9,-7.2,15.2,3,14.4,'black',4,'plate',x='rim'),B(-5,12,-5,10,1.6,10,'ash',4,'plate',x='cracks',sp=('fire',6)),B(-2,7.4,-8,4,4,1.4,'gold',4,'plate',front=[E(1,1,'fire',7),E(2,1,'fire',7),E(1,2,'void',0),E(2,2,'void',0)]),*[B(s,12,-7,1.6,3.4,1.6,'horn',4,'bone') for s in(-7.4,5.8)]],inner='fire')
chest('mire_chest','Трясинный сундук','Mire Chest',bx('mud',3,'wood','bands')+[B(-7.8,0,-7.4,15.6,2,14.8,'moss',3,'moss',x='fringe'),B(5,2,-7.8,2.6,5,3,'moss',4,'moss'),B(-7.8,3,2,2,4,4,'gore',4,'shroom'),B(-8.4,6.4,1.2,3,1.4,5.4,'gore',5,'shroom',x='spots')],[B(-7.4,9,-7,14.8,3.4,14,'mud',4,'wood',x='rim'),B(-6,12.2,-5,8,1.2,9,'moss',4,'moss',x='fringe'),B(-1.6,7.6,-7.8,3.2,3.6,1.4,'rust',4,'plate',front=[E(1,1,'void',0),E(1,2,'void',0)]),B(3,12,1,2.4,2,2.4,'venom',5,'slime',x='glow')],inner='venom')
chest('geode_chest','Сундук-жеода','Geode Chest',bx('night',3,'rock','rim')+[B(x,0,z,2.6,7,2.6,'vio',4,'ice',x='glow') for x,z in((-8,-7.6),(5.4,-7.6),(-8,5),(5.4,5))],[B(-7.4,9,-7,14.8,3,14,'night',4,'rock',x='rim'),*[B(x,11.6,z,w,h,w,'vio',5,'ice',x='glow') for x,z,w,h in((-5,-4,2.6,4),(-1,0,3,6),(3,-3,2.4,3),(2.4,2.6,2.2,4.4),(-5,3,2,3))],B(-1.6,7.6,-7.8,3.2,3.2,1.4,'ghost',6,'ice',x='glow')],inner='vio')
chest('royal_chest','Королевский сундук','Royal Chest',bx('wine',3,'wood','bands')+[B(x,0,-7,2,9.4,14,'gold',4,'plate') for x in(-7.4,-1,5.4)]+[B(-7.8,0,-7.4,15.6,1.6,14.8,'gold',3,'plate',x='rim')],[B(-7.2,9,-6.8,14.4,3,13.6,'wine',4,'wood'),B(-6.4,12,-5.4,12.8,1.8,10.8,'wine',5,'wood'),*[B(x,8.8,-7.2,2,4,14.4,'gold',5,'plate') for x in(-7.4,5.4)],B(-1,12,-6,2,2.4,12,'gold',5,'plate'),B(-2,7,-8,4,4.4,1.4,'gold',6,'plate',front=[E(1,1,'gore',7),E(2,1,'gore',7),E(1,2,'void',0),E(2,2,'void',0)]),*[b for s in(-1,1) for b in(B(s*3.4-1.6 if s>0 else -5,13,-6.4,3.2,1.2,1.2,'gold',5,'plate'),)]])
chest('arms_chest','Окованный сундук','Ironbound Chest',bx('wood',3,'wood','bands')+[B(-7.4,0,-7,14.8,2,14,'iron',3,'plate',x='rim'),*[B(x,0,z,2.4,9.4,2.4,'iron',4,'plate') for x in(-7.6,5.2) for z in(-7.2,4.8)],B(7,3,-2,1.4,2,4,'iron',5,'plate'),B(-8.4,3,-2,1.4,2,4,'iron',5,'plate')],[B(-7,9,-6.6,14,4,13.2,'wood',4,'wood',x='bands'),*[B(x,8.8,-7,2.4,4.8,14,'iron',4,'plate',x='rim') for x in(-7.2,4.8)],B(-2,6.6,-7.8,4,4.6,1.4,'iron',5,'plate',front=[E(1,1,'void',0),E(2,1,'void',0),E(2,2,'void',0)]),B(-7,12.6,-1,14,1,2,'iron',4,'plate')],inner='iron')
chest('coffin_chest','Детский гробик','Small Coffin',[B(-6,0,-7,12,8,14,'black',3,'wood',x='rim'),B(-7,0,-4,14,7,7,'black',3,'wood'),B(-6.6,0,-7.6,13.2,1.4,15.2,'wood',2,'wood')],[B(-6.4,8.4,-7.2,12.8,2,14.4,'black',4,'wood',x='rim'),B(-7.2,8.4,-4,14.4,2,7,'black',4,'wood'),B(-1,10.4,-5.4,2,.8,10.8,'silk',5,'plate'),B(-3.4,10.4,-3,6.8,.8,2,'silk',5,'plate'),B(-6,10,4,2,1.6,2,'wine',5,'shroom'),B(-1.4,6.6,-7.8,2.8,3,1,'gold',4,'plate')],inner='ghost',hinge=(0,8.4,7))
RP.update(oakw=H('2a1a0e 4a3018 6a4826 8a6238 a67c4a c09a66 d8b88a eed8b2'),hayr=H('4a3408 6e5010 94701a b89028 d0ac40 e2c666 f0de98 faf0c8'),pnk=H('4a1a30 7c3252 a85078 cc7298 e094b2 eeb6cc f8d6e2 fef0f4'),red_=H('3a0a0c 661418 942226 b83632 cc5246 dc7c6c ecaea0 f8dcd4'),blu=H('101a38 1c2e5c 2c4884 4066a4 5e88c0 88acd6 b6cee8 e2eef8'),whi=H('5c5c62 80808a a2a2aa c0c0c6 d6d6da e6e6ea f2f2f4 fefefe'),grn=H('12240e 1e3c16 2e5820 42782e 5c9a40 82b862 aed492 dcf0cc'),fsh=H('1c2a34 304552 4a6676 688898 8caab6 b0c8d0 d2e2e6 f0f8fa'))
chest('basket_chest','Плетёная корзина','Wicker Hamper',bx('hayr',3,'cloth','bands')+[B(-7.6,7.4,-7.2,15.2,1.6,14.4,'hayr',4,'cloth')],[B(-7.4,9,-7,14.8,2.4,14,'hayr',4,'cloth',x='bands'),B(-6,11.4,-5.6,12,1.4,11.2,'hayr',5,'cloth',x='bands'),B(-1.4,7,-7.8,2.8,3.6,1.2,'pnk',4,'wool'),B(-7.7,10.6,-1.4,15.4,1.2,2.8,'pnk',4,'cloth')])
chest('caravan_chest','Караванный сундук','Caravan Chest',bx('red_',3,'cloth','bands')+[B(x,0,z,2,9.6,2,'gold',4,'plate') for x in(-7.6,5.6) for z in(-7.2,5.2)]+[B(-7.4,3,-7,14.8,2,13.8,'gold',3,'plate'),B(-7.6,0,-7.2,15.2,1.2,14.4,'oakw',2,'wood')],[B(-7.4,9,-7,14.8,2,14,'oakw',3,'wood',x='rim'),B(-6.4,11,-6,12.8,2,12,'red_',4,'cloth'),B(-4.6,13,-4.6,9.2,1.2,9.2,'red_',5,'cloth'),B(-1.6,7,-8,3.2,3.6,1.4,'gold',5,'plate',front=[E(1,2,'void',0)]),*[B(x,9,-7.3,1.6,4.4,14.6,'gold',5,'plate') for x in(-5,3.4)]])
chest('creel_chest','Рыбацкий короб','Fishing Creel',bx('oakw',3,'wood','bands')+[B(-7.8,1,-7.4,15.6,6,.8,'hayr',3,'cloth',x='web'),B(-8,5,-3,1.2,3,3,'red_',5,'smooth'),B(6.8,4,1,1.4,3,3,'whi',6,'smooth')],[B(-7.4,9,-7,14.8,2,14,'oakw',4,'wood',x='bands'),B(-6.4,11,-6,12.8,1.4,12,'oakw',5,'wood'),B(-5,12.4,-1.6,8,1.6,3.4,'fsh',5,'scale'),B(3,12.6,-1.2,2.4,1.2,2.6,'fsh',4,'scale'),B(-1.4,7.4,-7.8,2.8,3,1.2,'iron',4,'plate')])
chest('fur_chest','Сундук в мехах','Fur Chest',bx('oakw',2,'wood','bands')+[B(-7.6,0,-7.2,15.2,2,14.4,'iron',3,'plate',x='rim')],[B(-7.4,9,-7,14.8,2.6,14,'oakw',3,'wood',x='rim'),B(-7.8,10,-6,15.6,2.4,12,'whi',6,'wool',x='fringe'),B(-6,12.2,-5,12,1.4,10,'whi',7,'wool'),B(-2,6.4,-8,4,4.4,1.4,'iron',5,'plate',front=[E(1,2,'void',0),E(2,2,'void',0)])])
chest('painted_chest','Расписной сундук','Painted Chest',bx('blu',3,'wood','rim')+[B(-7.4,0,-7,14.8,1.6,14,'oakw',3,'wood')]+[b for i,x in enumerate((-4,0,4)) for b in(B(x-1,3.4,-7.1,2,2,.6,('red_','whi','red_')[i],5,'smooth'),B(x-.5,1.8,-7,1,1.8,.5,'grn',5,'smooth'))],[B(-7.4,9,-7,14.8,1.8,14,'oakw',4,'wood',x='rim'),B(-6.8,10.8,-6,13.6,2,12,'blu',4,'wood'),B(-5.4,12.8,-4.4,10.8,1.4,8.8,'blu',5,'wood'),B(-1.6,7,-7.8,3.2,3.8,1.3,'gold',5,'plate',front=[E(1,2,'void',0)]),*[B(x-1,14,-1,2,.5,2,c,5,'smooth') for x,c in((-3.4,'red_'),(0,'whi'),(3.4,'red_'))]])
chest('big_chest','Большой сундук','Big Chest',[B(-7.8,0,-7.4,15.6,10,14.8,'oakw',4,'wood',x='bands')]+[B(x,0,z,2.6,10.4,2.6,'iron',4,'plate',x='rim') for x in(-8,5.4) for z in(-7.8,5.2)],[B(-7.8,10,-7.4,15.6,4,14.8,'oakw',5,'wood',x='bands'),*[B(x,9.8,-7.7,2.2,4.6,15.4,'iron',4,'plate',x='rim') for x in(-6.4,4.2)],B(-1.8,8,-8.2,3.6,4,1.2,'iron',5,'plate',front=[E(1,2,'void',0),E(2,2,'void',0)])],inner='iron')
chest('great_chest','Огромный сундук','Great Chest',[B(-8,0,-7.6,16,10,15.2,'umber',4,'wood',x='bands'),B(-8.2,0,-7.8,16.4,2,15.6,'iron',3,'plate',x='rim'),B(-8.2,5,-7.8,16.4,1.6,15.6,'iron',4,'plate')]+[B(x,0,z,3,10.6,3,'iron',5,'plate',x='rim') for x in(-8.3,5.3) for z in(-8,5)]+[B(s,5,-2.4,1.4,3.4,4.8,'gold',4,'plate') for s in(-9.2,7.8)],[B(-8,10,-7.6,16,3.4,15.2,'umber',4,'wood',x='bands'),B(-7,13.4,-6.4,14,1.8,12.8,'umber',5,'wood',x='bands'),*[B(x,9.8,-7.9,2.6,5.8,15.8,'iron',5,'plate',x='rim') for x in(-7.2,-1.3,4.6)],B(-2.6,7,-8.6,5.2,5,1.4,'gold',5,'plate',front=[E(1,1,'gore',6),E(3,1,'gore',6),E(2,2,'void',0),E(2,3,'void',0)])],inner='gold')
chest('vault_chest','Сокровищница','Vault',[B(-8,0,-7.8,16,10,15.6,'black',4,'plate',x='rim'),B(-8.3,0,-8.1,16.6,2,16.2,'gold',3,'plate',x='rim'),B(-8.2,8,-8,16.4,2,16,'gold',4,'plate')]+[B(x,0,z,3.2,10.8,3.2,'gold',4,'plate',x='rim') for x in(-8.4,5.2) for z in(-8.2,5)]+[B(x,3,-8.3,2.6,3.6,1.2,'gore',5,'ice',x='glow') for x in(-4.2,1.6)],[B(-8,10,-7.8,16,3,15.6,'black',4,'plate',x='rim'),B(-7,13,-6.6,14,2,13.2,'black',5,'plate',x='rim'),*[B(x,9.8,-8.1,2.8,5.8,16.2,'gold',5,'plate',x='rim') for x in(-7.6,4.8)],B(-3.4,6.4,-8.9,6.8,6.8,1.6,'gold',5,'plate',x='rim'),B(-1.6,8.2,-9.4,3.2,3.2,1.2,'gore',6,'ice',x='glow'),B(-2,15,-2,4,1.4,4,'gold',6,'plate')],inner='gold')
# ------------------------------------------------------------ machines
tile=lambda r,t,p,x='rim':B(-8,0,-8,16,16,16,r,t,p,x=x)
holes=[E(x,y,'void',0) for x in(3,7,12) for y in(3,7,12)]
def spikes(r,y,h,p='bone',t=5,w=2):return[b for x in(-4.6,0,4.6) for z in(-4.6,0,4.6) for b in(B(x-w/2,y,z-w/2,w,h*.6,w,r,t-1,p),B(x-w/4,y+h*.6,z-w/4,w/2,h*.4,w/2,r,t+1,p))]
def top(b,L):b=dict(b);b['top']=L;return b
for n,ru,en,r,rp,s,sp in(('spike_floor','Плита с шипами','Spike Tile','stone','rock','iron','plate'),('bone_spike_floor','Костяная плита с шипами','Bone Spike Tile','oldbone','bone','bone','bone'),('ember_spike_floor','Раскалённая плита с шипами','Ember Spike Tile','ash','rock','fire','lava'),('geode_spike_floor','Кристальная плита с шипами','Geode Spike Tile','night','rock','vio','ice')):
    base=[tile(r,3,rp)]+[B(x-1.6,15.6,z-1.6,3.2,.6,3.2,'void',0,'smooth') for x in(-4.6,0,4.6) for z in(-4.6,0,4.6)]
    ware(n,ru,en,('',[V('a',P0,P0,*base,*[B(x-.6,16,z-.6,1.2,.8,1.2,s,5,sp) for x in(-4.6,0,4.6) for z in(-4.6,0,4.6)])]),('_up',[V('a',P0,P0,*base,*spikes(s,16,13,sp))]))
for n,ru,en,r,p,x in(('iron_spikes','Железные шипы','Iron Spikes','iron','plate',''),('bone_spikes','Костяные шипы','Bone Spikes','bone','bone',''),('thorn_spikes','Терновые шипы','Thorn Spikes','horn','bark',''),('geode_spikes','Кристальные шипы','Geode Spikes','vio','ice','glow'),('obsidian_spikes','Обсидиановые шипы','Obsidian Spikes','black','ice','')):
    q=[(-5,-4,9,0),(0,-5,13,1),(5,-3,8,2),(-4,1,12,1),(1,0,15,0),(5.4,2,11,2),(-5,5.4,8,2),(0,5,11,0),(4.6,6,7,1)];R=[(0,0,0),(0,0,22.5),(22.5,0,0),(0,0,-22.5),(-22.5,0,0)]
    ware(n,ru,en,('',[V('p',P0,P0,B(-7,0,-7,14,1.2,14,'stone' if r!='horn' else 'wood',3,'rock',x='fringe'))]+[V(f's{i}',R[i%5],(a,1,c),B(a-1.3,.6,c-1.3,2.6,h*.5,2.6,r,3,p,x=x),B(a-.8,h*.5,c-.8,1.6,h*.32,1.6,r,5,p,x=x),B(a-.4,h*.82,c-.4,.8,h*.18+.6,.8,r,7,p,x=x)) for i,(a,c,h,_) in enumerate(q)]))
for n,ru,en,r,p in(('crumbling_bricks','Шаткая кладка','Crumbling Bricks','stone','rock'),('crumbling_bone','Шаткая кость','Crumbling Bone','oldbone','bone'),('crumbling_cinder','Шаткий пепел','Crumbling Cinder','ash','rock')):
    bl=lambda t,gap:[B(x+gap/2,y+gap/2,z+gap/2,8-gap,8-gap,8-gap,r,t+(i%3==0),p,x='cracks' if i%2 else 'rim',sp=('void',1)) for i,(x,y,z) in enumerate((a,b,c) for a in(-8,0) for b in(0,8) for c in(-8,0))]
    ware(n,ru,en,('',[V('a',P0,P0,*bl(3,.0))]),('_crack',[V('a',P0,P0,*bl(2,1.6),B(-6,1,-6,12,13,12,'void',0,'smooth'))]))
ware('swinging_blade','Маятник','Swinging Blade',('',[V('a',P0,P0,B(-8,10,-8,16,6,16,'stone',3,'rock',x='rim'),B(-5,6,-3,2,5,6,'iron',4,'plate',x='rim'),B(3,6,-3,2,5,6,'iron',4,'plate',x='rim'),B(-6,7,-1.2,12,2.4,2.4,'iron',5,'plate'))]),('_part',[V('a',P0,P0,B(-1,6,-1,2,10,2,'iron',4,'plate',x='bands'),B(-3,3,-1.6,6,4,3.2,'black',4,'plate',x='rim'),B(-11,-2,-.8,22,5,1.6,'iron',4,'plate',x='rim'),B(-9,-5,-.6,18,3,1.2,'iron',5,'plate'),B(-6.4,-7,-.5,12.8,2,1,'iron',6,'plate'),B(-3,-8.2,-.4,6,1.4,.8,'silk',7,'plate'),B(-13,1,-.7,3,5,1.4,'iron',5,'plate'),B(10,1,-.7,3,5,1.4,'iron',5,'plate'),B(-4,-6,-.9,3,4,1.8,'gore',3,'slime'),B(3,-4.6,-.9,2,3,1.8,'gore',3,'slime'))]))
ware('floor_saw','Напольная пила','Floor Saw',('',[V('a',P0,P0,B(-8,0,-8,6.6,16,16,'stone',3,'rock',x='rim'),B(1.4,0,-8,6.6,16,16,'stone',3,'rock',x='rim'),B(-1.4,0,-8,2.8,13,16,'void',0,'smooth'),B(-2,15.4,-8,1.2,.8,16,'iron',4,'plate'),B(.8,15.4,-8,1.2,.8,16,'iron',4,'plate'))]),('_part',[V(f'd{i}',(a,0,0),(0,8,0),B(-.5,0.6,-3.2,1,14.8,6.4,'iron',4+i%2,'plate'),B(-.45,-1.4,-1.2,.9,18.8,2.4,'iron',6,'plate')) for i,a in enumerate((0,45,-45))]+[V('e',P0,P0,B(-.5,4.8,-7.4,1,6.4,14.8,'iron',4,'plate'),B(-.45,6.8,-9.4,.9,2.4,18.8,'iron',6,'plate'),B(-1.2,6,-2,2.4,4,4,'rust',4,'plate',x='rim'),B(-.6,3,3,1.2,3,3,'gore',3,'slime'))]))
ware('crusher','Давилка','Crusher',('',[V('a',P0,P0,B(-8,6,-8,16,10,16,'stone',3,'rock',x='rim'),B(-7,2,-7,14,4,14,'black',3,'plate'),B(-2,0,-2,4,3,4,'iron',4,'plate',x='bands'))]),('_part',[V('a',P0,P0,B(-7.4,5,-7.4,14.8,11,14.8,'stone',4,'rock',x='rim cracks',front=[E(3,4,'gore',6),E(4,4,'gore',6),E(10,4,'gore',6),E(11,4,'gore',6)]+[E(x,8,'void',0) for x in range(3,12)]+[E(x,9,'bone',6) for x in range(3,12,2)]),B(-7.8,7,-7.8,15.6,2,15.6,'iron',4,'plate',x='rim'),B(-7.8,13,-7.8,15.6,2,15.6,'iron',4,'plate',x='rim'),*[B(x-1.4,1.4,z-1.4,2.8,4,2.8,'iron',4,'plate') for x in(-4.6,0,4.6) for z in(-4.6,0,4.6)],*[B(x-.7,0,z-.7,1.4,1.6,1.4,'gore',3,'plate') for x in(-4.6,0,4.6) for z in(-4.6,0,4.6)])]))
face=lambda e,g:[V('a',P0,P0,B(-8,0,-7,16,16,15,'stone',3,'rock',x='rim'),B(-6,2,-8.4,12,12,2,'stone',5,'stone'),B(-5,9,-9.4,4,1.6,1.6,'stone',6,'stone'),B(1,9,-9.4,4,1.6,1.6,'stone',6,'stone'),B(-4.4,7,-8.8,3,2,1,e,6 if g else 1,'slime',x='glow' if g else ''),B(1.4,7,-8.8,3,2,1,e,6 if g else 1,'slime',x='glow' if g else ''),B(-1,5.4,-9.6,2,3.6,1.6,'stone',5,'stone'),B(-3,2.4,-8.8,6,3,1,'void',0,'smooth'),*[B(x,4.2,-9.2,1,1.6,1,'bone',6,'bone') for x in(-3,2)],*[B(x,2,-9.2,1,1.4,1,'bone',5,'bone') for x in(-1.4,.6)],B(-7,13,-8,2.4,3,3,'horn',4,'bone'),B(4.6,13,-8,2.4,3,3,'horn',4,'bone'))]
ware('spitting_face','Плюющийся лик','Spitting Face',('',face('black',False)),('_hot',face('venom',True)))
vent=lambda h:[V('a',P0,P0,B(-8,0,-8,16,14,16,'ash',3,'rock',x='rim'),B(-8,14,-8,16,2,3,'black',4,'plate'),B(-8,14,5,16,2,3,'black',4,'plate'),B(-8,14,-5,3,2,10,'black',4,'plate'),B(5,14,-5,3,2,10,'black',4,'plate'),B(-5,14,-5,10,1.4 if h else .6,10,'fire' if h else 'crimson',6 if h else 1,'lava',x='glow' if h else ''),*[B(x-.7,14.6,-5,1.4,1,10,'iron',4,'plate') for x in(-2.6,0,2.6)])]
ware('flame_vent','Огненная решётка','Flame Vent',('',vent(0)),('_hot',vent(1)))
# ------------------------------------------------------------ flat things: threads and signs
def cv(s=16):return np.zeros((s,s,4),np.uint8)
def line(a,p,q,c,w=0):
    n=int(max(abs(q[0]-p[0]),abs(q[1]-p[1]))*2)+1
    for i in range(n+1):
        t=i/n;x=int(round(p[0]+(q[0]-p[0])*t));y=int(round(p[1]+(q[1]-p[1])*t))
        if 0<=x<a.shape[1] and 0<=y<a.shape[0]:a[y,x]=(*c,255)
def orb(r,cx,cy,rad,sp,rings,ramp,sag=.12,S=16,miss=.1,lit=(5,4,3)):
    """An orb web: spokes from the hub, rings that sag between them."""
    a=cv(S);A=np.sort(np.arange(sp)*2*np.pi/sp+r.normal(size=sp)*.12);c=lambda k:tuple(int(v) for v in RP[ramp][k]);P=[[(cx+np.cos(u)*rad*(k+1)/rings,cy+np.sin(u)*rad*(k+1)/rings) for k in range(rings)] for u in A]
    for k in range(rings):
        for i in range(sp):
            if r.random()<miss:continue
            p=P[i][k];q=P[(i+1)%sp][k];m=((p[0]+q[0])/2*(1-sag)+cx*sag,(p[1]+q[1])/2*(1-sag)+cy*sag);line(a,p,m,c(lit[1] if k%2 else lit[2]));line(a,m,q,c(lit[1]))
    for i,u in enumerate(A):line(a,(cx,cy),(cx+np.cos(u)*rad*1.15,cy+np.sin(u)*rad*1.15),c(lit[0]))
    return a
WEBR=dict(web_veil='silk',web_torn='silk',web_thick='silk',web_eggs='silk',web_dew='silk',ember_web='ash',venom_web='moss',geode_web='lilac',blood_web='wine',web_curtain='silk',web_corner='silk',web_sheet='silk')
WNAME=dict(web_veil=('Паутинная вуаль','Web Veil'),web_torn=('Рваная паутина','Torn Web'),web_thick=('Плотная паутина','Thick Web'),web_eggs=('Паутина с яйцами','Egg Web'),web_dew=('Росистая паутина','Dewy Web'),ember_web=('Тлеющая паутина','Smouldering Web'),venom_web=('Ядовитая паутина','Venom Web'),geode_web=('Кристальная паутина','Crystal Web'),blood_web=('Кровавая паутина','Blood Web'),web_curtain=('Паутинные лохмотья','Web Rags'),web_corner=('Угловая паутина','Corner Web'),web_sheet=('Паутинный настил','Web Sheet'))
def web(n):
    r=np.random.default_rng(sum(map(ord,n))*7);g=WEBR[n];C=lambda q,k:(*[int(v) for v in RP[q][k]],255)
    if n=='web_corner':
        a=cv(32);A=np.linspace(0,np.pi/2,6)+np.r_[0,r.normal(size=4)*.05,0];RR=(5,10,15.5,21.5,28)
        for k,R_ in enumerate(RR):
            for i in range(5):
                if k>2 and r.random()<.2:continue
                p=(np.cos(A[i])*R_,np.sin(A[i])*R_);q=(np.cos(A[i+1])*R_,np.sin(A[i+1])*R_);m=((p[0]+q[0])*.43,(p[1]+q[1])*.43);line(a,p,m,C(g,5-(k>2))[:3]);line(a,m,q,C(g,4)[:3])
        for u in A:line(a,(0,0),(np.cos(u)*32,np.sin(u)*32),C(g,6)[:3])
        return a
    if n=='web_curtain':
        a=cv(32);x=0
        while x<32: # ropes of silk with loose lace between them
            l=int(12+9*abs(np.sin(x*.4+1))+r.integers(0,9));k=int(r.integers(4,7));px=x
            for y in range(l):
                if r.random()<.12:px+=int(r.integers(-1,2))
                if 0<=px<32:a[y,px]=C(g,max(3,k-(y>l*.7)))
            for y in range(3,l-4,int(r.integers(4,7))):line(a,(px,y),(px+4,y+int(r.integers(-1,4))),C(g,4)[:3])
            x+=int(r.integers(2,5))
        a[0]=C(g,6);a[1,r.random(32)<.8]=C(g,5);return a
    if n=='web_sheet':
        a=orb(r,14,17,17,11,6,g,miss=.06,S=32)
        for _ in range(60):x,y=r.integers(0,31,2);a[y,x:x+2]=C(g,int(r.integers(4,6)))
        return a
    if n=='web_thick':
        a=cv(32)
        for _ in range(3):b=orb(r,r.integers(11,21),r.integers(11,21),19,9,6,g,miss=.05,S=32,lit=(6,5-_,4-_));a=np.where(a[...,3:]>0,a,b)
        e=a[...,3]==0;a[e&(r.random((32,32))<.55)]=C(g,2);return a
    t=n=='web_torn';a=orb(r,15+r.integers(-2,3),15+r.integers(-2,3),16.5,9 if not t else 8,6 if not t else 5,g,miss=.07 if not t else .4,S=32,sag=.14)
    if t:
        for x in range(32):
            for y in range(32):
                if x+y>44+3*np.sin(x*1.3) or y-x>19:a[y,x]=0
    if n=='web_eggs':
        for x,y in((7,9),(20,7),(15,19),(6,22),(23,21),(13,8)):
            for q in range(6):
                w=(1,2,2,2,2,1)[q];a[y+q,x+2-w:x+2+w]=C('amber',4 if q>3 else 5)
            a[y+1:y+3,x+1]=C('amber',7);a[y+4,x+2]=C('amber',2)
    sp={'web_dew':('ghost',7,22),'ember_web':('fire',6,30),'venom_web':('venom',6,24),'geode_web':('ghost',7,16),'blood_web':('gore',6,20)}.get(n)
    if sp:
        L=np.argwhere(a[...,3]>0)
        for i in r.choice(len(L),sp[2],replace=False):y,x=L[i];a[y,x]=C(sp[0],sp[1]);y<31 and n in('web_dew','venom_web','blood_web') and a.__setitem__((y+1,x),C(sp[0],sp[1]-2))
    return a
def rune(on):
    a=cv(16);r,k=('gore',6) if on else ('crimson',4);C=lambda q:(*[int(v) for v in RP[r][q]],255);yy,xx=np.mgrid[:16,:16]-7.5;d=np.hypot(xx,yy);a[(d>6.4)&(d<7.6)]=C(k);a[(d>4.2)&(d<5)]=C(k-1)
    for s in(-1,1):
        for j in range(4):y=3+j*3;line(a,(7.5+s*1.5,7.5),(7.5+s*6,y),C(k)[:3])
    a[6:10,6:10]=C(k+1);a[7:9,7:9]=C(7);return a
def flat():
    T=A0+'textures/block/ware/';os.makedirs(T,exist_ok=True);im=lambda n,a:Image.fromarray(a).save(T+n+'.png');M='arachnophobia_nightmare:block/ware/'
    for n in WEBR:
        im(n,web(n));t={'t':M+n,'particle':M+n};f=lambda:{s:{'uv':[0,0,16,16],'texture':'#t'} for s in('north','south')}
        if n=='web_curtain':e=[{'from':[0,0,15.6],'to':[16,16,15.6],'shade':False,'faces':f()},{'from':[0,2,14],'to':[16,16,14],'shade':False,'faces':{s:{'uv':[16,0,0,14],'texture':'#t'} for s in('north','south')}}]
        elif n=='web_corner':e=[{'from':[-3,0,8],'to':[19,16,8],'shade':False,'rotation':{'origin':[8,8,8],'axis':'y','angle':45},'faces':{'north':{'uv':[0,0,16,16],'texture':'#t'},'south':{'uv':[16,0,0,16],'texture':'#t'}}},{'from':[0,15.8,0],'to':[16,15.8,16],'shade':False,'faces':{'up':{'uv':[0,0,16,16],'texture':'#t'},'down':{'uv':[0,16,16,0],'texture':'#t'}}}]
        elif n=='web_sheet':e=[{'from':[0,.4,0],'to':[16,.4,16],'shade':False,'faces':{s:{'uv':[0,0,16,16],'texture':'#t'} for s in('up','down')}}]
        else:e=[{'from':[.8,0,8],'to':[15.2,16,8],'shade':False,'rotation':{'origin':[8,8,8],'axis':'y','angle':a,'rescale':True},'faces':f()} for a in(45,-45)]+([{'from':[0,8,0],'to':[16,8,16],'shade':False,'faces':{s:{'uv':[0,0,16,16],'texture':'#t'} for s in('up','down')}}] if n in('web_thick','web_eggs') else [])
        json.dump({'ambientocclusion':False,'textures':t,'elements':e},open(A0+f'models/block/{n}.json','w'));fl(n,M+n)
        turns(n,{'':lambda s:n},LR_(n,*WNAME[n]))
    im('doom_rune',rune(0));im('doom_rune_on',rune(1));im('web_snare',web('web_sheet'));q=web('web_sheet');q[...,3]=np.where((np.indices((32,32)).sum(0)%3)==0,0,q[...,3]);im('web_snare_on',q)
    for n,ru,en in(('doom_rune','Руна погибели','Doom Rune'),('web_snare','Сигнальная паутина','Web Snare')):
        for s in('','_on'):json.dump({'textures':{'t':M+n+s,'particle':M+n+s},'elements':[{'from':[0,.3,0],'to':[16,.3,16],'shade':False,'light_emission':12 if n=='doom_rune' else 0,'faces':{q:{'uv':[0,0,16,16],'texture':'#t'} for q in('up','down')}}]},open(A0+f'models/block/{n}{s}.json','w'))
        json.dump({'variants':{'on=false':{'model':f'{ID_}:block/{n}'},'on=true':{'model':f'{ID_}:block/{n}_on'}}},open(A0+f'blockstates/{n}.json','w'));fl(n,M+n);LR_(n,ru,en)
ID_='arachnophobia_nightmare';LG={}
def LR_(n,ru,en):LG[n]=(ru,en)
def fl(n,t):json.dump({'parent':'minecraft:item/generated','textures':{'layer0':t}},open(A0+f'models/item/{n}.json','w'));json.dump({'model':{'type':'minecraft:model','model':f'{ID_}:item/{n}'}},open(A0+f'items/{n}.json','w'))
def turns(n,st,_=None):
    V_={}
    for k,m in st.items():
        for f,y in(('north',0),('east',90),('south',180),('west',270)):V_[f'facing={f}'+(','+k if k else '')]=dict(model=f'{ID_}:block/{m(k)}',**({'y':y} if y else {}))
    json.dump({'variants':V_},open(A0+f'blockstates/{n}.json','w'))
HG=(8,9,14.6)
def halves(n):
    """From the closed and the open model: base and lid apart, and each of them as the left and the right half of a double chest."""
    P=A0+'models/block/prop_';shut=json.load(open(P+n+'.json'));op=json.load(open(P+n+'_open.json'))
    base=[e for e in op['elements'] if not e.get('rotation')];lid=[{k:v for k,v in e.items() if k!='rotation'} for e in op['elements'] if e.get('rotation')]
    def half(E,side): # side 1: the neighbour stands at x=16
        o=[]
        for e in E:
            a,b=list(e['from']),list(e['to']);m=(a[0]+b[0])/2;w=b[0]-a[0]
            if side<0:a[0],b[0],m=16-b[0],16-a[0],16-m
            if w>9:b[0]=16.
            elif m>11.4:continue # corners and handles where the two meet
            elif abs(m-8)<1.8 and b[2]<3.2:
                if side<0:continue
                a[0]+=8;b[0]+=8 # one lock for both, on the seam
            elif b[0]>16:b[0]=16.
            if side<0:a[0],b[0]=16-b[0],16-a[0]
            o.append({**e,'from':a,'to':b})
        return o
    def out(k,src,E):json.dump({**{q:v for q,v in src.items() if q!='display'},'elements':E},open(P+n+k+'.json','w'))
    drop=lambda E:[{**e,'from':[round(e['from'][i]-HG[i]+8,3) for i in range(3)],'to':[round(e['to'][i]-HG[i]+8,3) for i in range(3)]} for e in E]
    for k,f in(('',lambda E:E),('_l',lambda E:half(E,1)),('_r',lambda E:half(E,-1))):
        if k:out(k,shut,f(shut['elements']))
        out('_base'+k,op,f(base));out('_lid'+k,op,drop(f(lid)))
    turns(n,{f'open={o},lid={l},type={t}':(lambda _,m=('_lid' if l=='true' else '_base' if o=='true' else '')+q:'prop_'+n+m) for o in('false','true') for l in('false','true') for t,q in(('single',''),('left','_l'),('right','_r'))})
def main():
    D=A0.replace('assets','data');q=lambda n:'prop_'+n
    for n in PR:block_model(n)
    for n,(ru,en,s) in VAR.items():
        LR_(n,ru,en);json.dump({'model':{'type':'minecraft:model','model':f'{ID_}:block/prop_{n}'}},open(A0+f'items/{n}.json','w'))
        if n.endswith('_chest'):halves(n)
        elif n in('swinging_blade','floor_saw','crusher','spitting_face','flame_vent'):
            P=n+('_part' if '_part' in s else '');H=n+('_hot' if '_hot' in s else '');turns(n,{f'part={p},hot={h}':(lambda k,m=(P if p=='true' and '_part' in s else H if h=='true' else n):q(m)) for p in('false','true') for h in('false','true')})
        else:json.dump({'variants':{'extended=false':{'model':f'{ID_}:block/{q(n)}'},'extended=true':{'model':f'{ID_}:block/{q(n+"_up")}'}} if '_up' in s else {'stage=0':{'model':f'{ID_}:block/{q(n)}'},'stage=1':{'model':f'{ID_}:block/{q(n+"_crack")}'},'stage=2':{'model':f'{ID_}:block/{q(n+"_crack")}'}} if '_crack' in s else {'':[dict(model=f'{ID_}:block/{q(n)}',**({'y':y} if y else {})) for y in(0,90,180,270)]}},open(A0+f'blockstates/{n}.json','w'))
    flat();R=json.load(open(A0+'lang/ru_ru.json'));E_=json.load(open(A0+'lang/en_us.json'))
    for n,(ru,en) in LG.items():
        R[f'block.{ID_}.{n}']=ru;E_[f'block.{ID_}.{n}']=en;it='minecraft:string' if n in WEBR else f'{ID_}:{n}'
        json.dump({'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':it}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]},open(D+f'loot_table/blocks/{n}.json','w'))
    json.dump(R,open(A0+'lang/ru_ru.json','w',encoding='utf8'),ensure_ascii=False,indent=1);json.dump(E_,open(A0+'lang/en_us.json','w'),indent=1)
    def tag(p,L):p=D.replace(ID_,'minecraft')+f'tags/block/{p}.json';o=json.load(open(p)) if os.path.exists(p) else {'replace':False,'values':[]};o['values']+=[f'{ID_}:{n}' for n in L if f'{ID_}:{n}' not in o['values']];os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'))
    tag('mineable/pickaxe',[n for n in LG if n not in WEBR]);tag('sword_efficient',list(WEBR));tag('mineable/axe',['cocoon_chest','arms_chest','coffin_chest','royal_chest','basket_chest','caravan_chest','creel_chest','fur_chest','painted_chest','big_chest','great_chest'])
    # what one can build oneself
    rec=lambda n,pat,key,k=1:json.dump({'type':'minecraft:crafting_shaped','category':'misc','pattern':pat,'key':{a:(b if ':' in b else f'{ID_}:{b}') for a,b in key.items()},'result':{'id':f'{ID_}:{n}','count':k}},open(D+f'recipe/{n}.json','w'))
    for n,m in dict(bone_chest='minecraft:bone_block',cocoon_chest='silk_block',ember_chest='cinder_bricks',mire_chest='rotwood_planks',geode_chest='geode_bricks',royal_chest='minecraft:gold_ingot',arms_chest='minecraft:iron_ingot',coffin_chest='gloamwood_planks',basket_chest='minecraft:hay_block',caravan_chest='minecraft:red_wool',creel_chest='minecraft:cod',fur_chest='minecraft:leather',painted_chest='minecraft:lapis_lazuli').items():rec(n,['MMM','MCM','MMM'],dict(M=m,C='minecraft:chest'))
    I='minecraft:iron_ingot';rec('big_chest',['ICI','P P','ICI'],dict(I=I,C='minecraft:chest',P='minecraft:barrel'));rec('iron_spikes',['I I','III'],dict(I=I),4);rec('bone_spikes',['B B','BBB'],dict(B='minecraft:bone'),4);rec('geode_spikes',['B B','BBB'],dict(B='crystal_shard'),4)
    for n,s,b in(('spike_floor','iron_spikes','minecraft:stone_bricks'),('bone_spike_floor','bone_spikes','fossil_bricks'),('ember_spike_floor','iron_spikes','cinder_bricks'),('geode_spike_floor','geode_spikes','geode_bricks')):rec(n,['S','P','B'],dict(S=s,P='minecraft:piston',B=b))
    rec('swinging_blade',['SCS',' A ','III'],dict(S='minecraft:stone_bricks',C='minecraft:clock',A='minecraft:chain',I=I));rec('floor_saw',[' I ','IRI','SSS'],dict(I=I,R='minecraft:redstone_block',S='minecraft:stone_bricks'));rec('crusher',['SPS','SAS',' B '],dict(S='minecraft:stone_bricks',P='minecraft:piston',A='minecraft:chain',B='minecraft:iron_block'))
    rec('spitting_face',['SSS','VDV','SSS'],dict(S='minecraft:stone_bricks',V='venom_gland',D='minecraft:dispenser'));rec('flame_vent',['III','BGB','BBB'],dict(I='minecraft:iron_bars',B='cinder_bricks',G='minecraft:blaze_powder'));rec('web_snare',['S S',' T ','S S'],dict(S='minecraft:string',T='minecraft:tripwire_hook'),4);rec('doom_rune',[' D ','SGS',' D '],dict(D='minecraft:redstone',S='soul_dust',G='minecraft:gunpowder'),4)
    for n,m in(('crumbling_bricks','minecraft:stone_bricks'),('crumbling_bone','fossil_bricks'),('crumbling_cinder','cinder_bricks')):rec(n,['BG','GB'],dict(B=m,G='minecraft:gravel'),4)
    for n,pat in(('web_veil',['S S',' S ','S S']),('web_curtain',['SSS','S S']),('web_sheet',['SS','SS']),('web_corner',['SS','S '])):rec(n,pat,dict(S='minecraft:string'),3)
    print(len(LG),'ware')
if __name__=='__main__':
    if len(sys.argv)>1:
        C=9;W_=220;N=list(PR);wn=list(WEBR);S=Image.new('RGB',(C*W_,-(-(len(N)+len(wn)+2)//C)*W_),(66,68,74))
        for i,n in enumerate(N):q=preview('prop_'+n,W_-10,k=9.);S.paste(q,(i%C*W_+5,i//C*W_+5),q)
        for j,n in enumerate(wn+[0,1]):i=len(N)+j;q=Image.fromarray(web(n) if isinstance(n,str) else rune(n)).resize((176,176),Image.NEAREST);S.paste(q,(i%C*W_+20,i//C*W_+20),q)
        S.save('/tmp/m.jpg',quality=90)
        for n in N:
            for p in(A0+f'textures/entity/fauna/prop_{n}.png',A0+f'textures/entity/fauna/prop_{n}_glow.png',A0+f'fauna/prop_{n}.json'):os.remove(p)
    else:main()
