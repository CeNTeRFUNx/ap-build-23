"""2.7: everything for beasts and the home besides the shapes of the beasts. Run animals52.py first; again changes nothing."""
import sys,os,json
sys.path.insert(0,'/home/claude/work/v3');sys.path.insert(0,'/home/claude/work/v4')
import numpy as np
from PIL import Image
import animals52 as AN,beasts
from jewels import A,D,RS,M,N,J
import arms26 as X
from arms26 import *
RU,EN={},{}
def nm(k,r,e):RU[k]=r;EN[k]=e
it=lambda n,r,e,tr=None,te=None:(nm(f'item.{M}.{n}',r,e),tr and nm(f'item.{M}.{n}.tip',tr,te))
def tag(path,*v):
    f=RS+f'data/{path}.json';o=json.load(open(f)) if os.path.exists(f) else {'replace':False,'values':[]};have=[x if isinstance(x,str) else x['id'] for x in o['values']];o['values']+=[N(x) for x in v if N(x) not in have];J(f,o)
def flat(n,a):Image.fromarray(np.asarray(a).clip(0,255).astype(np.uint8)).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
# ---- species
W=dict(AN.CROSS,white_seal=('Белый тюлень','White Seal'),liger=('Лигр','Liger'),siege_ram=('Осадный таран','Siege Ram'),siege_ballista=('Осадная баллиста','Siege Ballista'),siege_catapult=('Осадная катапульта','Siege Catapult'));W['snowlynx_cat']=('Снежный рысёнок','Snow Lynx Cat')
beasts.A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
import warnings;warnings.filterwarnings('ignore')
icons=[]
for n,(r,e) in W.items():
    beasts.build(n);nm(f'entity.{M}.{n}',r,e);nm(f'item.{M}.{n}_spawn_egg','Яйцо призыва: '+r,e+' Spawn Egg')
    im=beasts.preview(n,256,yaw=-38,ground=False);im=(im if hasattr(im,'convert') else Image.fromarray(im)).convert('RGBA');a=np.asarray(im).copy();bg=a[0,0,:3].astype(int)
    if a[0,0,3]>0:a[(np.abs(a[...,:3].astype(int)-bg).sum(-1)<12),3]=0
    im=Image.fromarray(a);im=im.crop(im.getbbox());k=max(im.size);S=Image.new('RGBA',(k,k));S.paste(im,((k-im.width)//2,(k-im.height)//2));q=np.asarray(S.resize((30,30),Image.BOX)).astype(float);al=q[...,3]>110;q=np.pad(np.dstack([q[...,:3]*al[...,None],al*255.]),((1,1),(1,1),(0,0)));al=q[...,3]>0;rim=(np.roll(al,1,0)|np.roll(al,-1,0)|np.roll(al,1,1)|np.roll(al,-1,1))&~al;q[rim]=(14,9,14,255)
    if n.startswith('siege'):flat(n,q);icons.append(q)
    flat(n+'_spawn_egg',q)
    J(D+f'loot_table/entities/{n}.json',{'type':'minecraft:entity','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'minecraft:string' if n.endswith('_cat') else N('blubber') if n=='white_seal' else 'minecraft:leather','functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':0,'max':2}}]}]}]} if not n.startswith('siege') else {'type':'minecraft:entity'})
tag('minecraft/tags/entity_type/can_breathe_under_water','white_seal')
it('siege_ram',*W['siege_ram'],'340 прочности. Шкала прыжка: удар, ломает дерево, стекло, камень послабее и врагов за ними','340 durability. Jump bar: a blow that breaks wood, glass, soft stone and whoever is behind');it('siege_ballista',*W['siege_ballista'],'220 прочности. Шкала прыжка: болт насквозь через всех на 56 блоков','220 durability. Jump bar: a bolt through everyone for 56 blocks');it('siege_catapult',*W['siege_catapult'],'240 прочности. Шкала прыжка: камень по дуге через стену на 48 блоков, постройки не ломает','240 durability. Jump bar: a stone over the wall up to 48 blocks, buildings stay whole')
for k in('siege_ram','siege_ballista','siege_catapult'):nm(f'message.{M}.{k}',RU[f'item.{M}.{k}.tip'],EN[f'item.{M}.{k}.tip'])
# ---- things
it('pet_armor_leather','Кожаная попона','Leather Pet Armour','Броня любому прирученному зверю, садится по его росту: +4. Снять: ножницы крадучись','Armour for any tamed beast, fits its size: +4. Take off: shears while sneaking')
it('pet_armor_chitin','Хитиновая броня зверя','Chitin Pet Armour','+8 брони и стойкость. Подходит всем: от котёнка до слона','+8 armour and toughness. Fits all, from a kitten to an elephant')
it('pet_armor_gilded','Чёрно-золотая броня зверя','Gilded Pet Armour','+13 брони, +3 стойкости','+13 armour, +3 toughness');it('pet_armor_void','Броня зверя из стали бездны','Void Pet Armour','+18 брони, +5 стойкости','+18 armour, +5 toughness')
it('titan_serum','Сыворотка титана','Titan Serum','Дай другу от 5 уровня: вырастет в гиганта, втрое живучее, вдвое сильнее, и на нём можно ездить. Навсегда','Give it to a friend of level 5 or more: it grows into a giant, thrice the health, twice the strength, and you can ride it. Forever')
it('war_howdah','Боевая башня','War Tower','На слона или мамонта: +10 брони, место ещё двоим, сама стреляет по врагам','For an elephant or a mammoth: +10 armour, room for two more, shoots at foes by itself')
it('horse_armor_chitin','Хитиновая конская броня','Chitin Horse Armour','','');it('horse_armor_gilded','Чёрно-золотая конская броня','Gilded Horse Armour','','');it('horse_armor_void','Конская броня бездны','Void Horse Armour','','')
for h in('chitin','gilded','void'):RU.pop(f'item.{M}.horse_armor_{h}.tip',0);EN.pop(f'item.{M}.horse_armor_{h}.tip',0)
it('king_fish','Царь-рыба','King Fish','Трофей за бой с большой рыбой. Из одной выходит 3 стейка','The prize of a fight with a big fish. Makes 3 steaks');it('king_steak','Стейк из царь-рыбы','King Fish Steak','Очень сытный','Very filling')
P_=lambda k,r,e:nm(f'pet.{M}.{k}',r,e)
P_('level','%s: уровень %s. Стал крепче и сильнее','%s: level %s. Tougher and stronger');P_('born','Родился детёныш: %s','A child is born: %s');P_('petted','%s доволен. Уровень %s, опыт %s/%s','%s is happy. Level %s, %s/%s');P_('petted_top','%s доволен. Уровень %s, выше некуда','%s is happy. Level %s, the top');P_('missed','%s соскучился по тебе','%s missed you');P_('giant','%s вырос в гиганта! Пустой рукой: сесть верхом','%s has grown into a giant! Empty hand: ride');P_('giant_already','%s уже гигант','%s is a giant already');P_('giant_no','%s не готов: нужен взрослый нелетающий друг от 5 уровня (сейчас %s)','%s is not ready: a grown, flightless friend of level 5 or more is needed (now %s)');P_('giant_room','Здесь тесно, выйди на открытое место','Too narrow here, go into the open')
F_=lambda k,r,e:nm(f'fish.{M}.{k}',r,e)
F_('hooked','Клюнула большая! Кликай, чтобы тянуть; когда рвётся, жди. Слева натяжение лески, справа сколько осталось','A big one! Click to reel; when it tears, wait. Left the tension, right how close it is');F_('tears','РВЁТСЯ, ЖДИ','IT TEARS, WAIT');F_('tired','Тяни!','Pull!');F_('snapped','Леска лопнула','The line snapped');F_('gone','Ушла','It is gone');F_('caught','Поймана царь-рыба: %s кг','King fish caught: %s kg')
nm(f'message.{M}.tamed_lap','%s теперь с тобой. ПКМ: сидеть. Держи ПКМ: гладить. Крадучись + ПКМ пустой рукой: взять на руки','%s is with you now. Right click: sit. Hold it: stroke. Sneak + right click with an empty hand: pick up')
RP.update(pie=H('3a1a08 6a3410 9c5a20 c8863c e4b068 f4d49c fff0cc ffffff'))
def put(n,f):
    a=S16(lambda s:f(X.Less(s,.84)));flat(n,a);icons.append(a)
gk=mat('dks',.1,.5,spec=1.);cht=mat('chitin',.15,.5,spec=.7,bias=.05);vst=mat('steel',.12,.5,spec=1.1,bias=.02);fsh=mat('frz',.1,.5,spec=1.)
def barding(m,t,gem=None):
    def f(s):
        s.tube([(-6.4,1.6,0),(-3,3.4,1),(2.4,3.4,1),(6.4,1.4,0)],[2.6,3.2,3.2,2.4],m,.5,n=16);[s.box((x,-1.8,1),(2.7,3.2,1.6),m,rd=.5) for x in(-3.8,3.8)];s.tube([(-6.6,-4.8,2),(-1.2,-4.8,2)],[.8,.8],t,0);s.tube([(1.2,-4.8,2),(6.6,-4.8,2)],[.8,.8],t,0);s.tube([(-6.6,4.4,2.4),(0,6.2,3),(6.6,4.2,2.4)],[.8,1,.8],t,.1);gem and s.ell((0,3.4,4.4),(1.6,1.6,.9),gem,0)
    return f
put('pet_armor_leather',barding(lt,iron));put('pet_armor_chitin',barding(cht,amb,gor));put('pet_armor_gilded',barding(gk,wgd,gor));put('pet_armor_void',barding(vst,mat('vio',0,spec=.8,glow=1,bias=.1),prg))
def horse(m,t):return lambda s:(barding(m,t)(s),s.tube([(5.4,2,2),(7.2,6.6,2),(5,7.6,2)],[1.8,1.6,.9],m,.3),s.tube([(6.6,7,3),(7.6,9,3)],[.8,.2],t,0))
put('horse_armor_chitin',horse(cht,amb));put('horse_armor_gilded',horse(gk,wgd));put('horse_armor_void',horse(vst,prg))
gl=mat('venom',.05,spec=1.2,glow=1,bias=.05)
put('titan_serum',lambda s:(s.ell((0,-2.2,0),(5,5,4.4),gl,.3),s.tube([(0,1.6,0),(0,5.4,0)],[2,1.8],fsh,.2),s.tube([(0,5,0),(0,7.4,0)],[2.2,2.2],wood,.1),s.tube([(-4.6,-3,2.6),(0,-4.2,4.6),(4.6,-3,2.6)],[.8]*3,wgd,0),s.ell((-1.8,0,4),(1,1.4,.5),mat('silk',0,bias=.3),0)))
put('war_howdah',lambda s:(s.box((0,-3.6,0),(6.4,2.6,3),wd,rd=.3),s.box((0,-1.2,.6),(7,.8,3.4),wgd,rd=.1),[s.tube([(x,-1,1),(x,4,1)],[.8,.8],wd,0) for x in(-5.4,5.4)],s.tri((-7.4,4,1),(7.4,4,1),(0,8,1),cloth,1.6,.2),s.tube([(-7.4,4,2),(7.4,4,2)],[.8,.8],wgd,0),s.tube([(-2.4,1,3),(2.4,1,3)],[.5,.5],iron,0),s.tube([(0,-1,3),(0,3,3)],[.6,.2],iron,0)))
put('king_fish',lambda s:(s.ell((-.6,0,0),(6.2,3.9,2.8),fsh,.3,0,.5),s.tri((3.6,3,0),(7.8,7.4,0),(7.6,2,0),wgd,.8,.2),s.tri((-1,4.6,0),(2.4,6.4,0),(2.6,3,0),wgd,.7,.2),s.tube([(-4.4,-3.6,2.2),(0,-1.4,3),(3.6,2,2)],[1.2,1.4,.5],mat('silk',.05,.4,bias=.2),.2),s.ell((-4.4,-1,2.6),(.9,.9,.6),mat('black',0),0),s.tri((-1,-3,1),(1.6,-6,1),(2,-2,1),wgd,.6,.2)))
put('king_steak',lambda s:(s.ell((0,0,0),(6.6,4.8,2.6),mat('pie',.15,.6),.3,0,.4),[s.tube([(x-2,-3.4,2.6),(x+2,3.4,2.6)],[.55,.55],mat('black',.1),0) for x in(-2.6,0,2.6)],s.ell((3.6,-3.4,2),(1.8,1.2,1),mat('moss',.1,.6,bias=.2),.1)))
# ---- textures that are worn
rng=np.random.default_rng(5)
def paint(w,h,ramp,lo=2,hi=5,seed=0):
    r=np.random.default_rng(seed);y,x=np.mgrid[0:h,0:w];t=np.clip(np.round((lo+hi)/2+r.normal(size=(h,w))*.5+np.sin(y*.9)*.3),lo,hi).astype(int);return np.dstack([np.array(ramp)[t][...,:3],np.full((h,w),255.)])
R_=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
PAL=dict(leather=(R_('1c0e0a 341c12 52301e 74482c 966440 b8865c d6ac84 f0d4b4'),R_('1a1e24 30363e 4a525c 6a747e 929ca4 bec6ca eef2f2 ffffff')),chitin=(R_('0c0a10 1c1820 302a34 4a4048 6a5a5c 94807a c4aea0 efe2d0'),R_('3a1a02 7a3c04 b86c0c e89a1c fcc44c fce08c fff4c8 ffffff')),gilded=(R_('08060c 141019 241d2c 3a3044 564a62 7a6e88 a89eb4 e0d8e8'),R_('3a1e06 6e3f0c a86a18 dc9c2c f6c850 fde48c fff6cc ffffff')),void=(R_('0a0814 1a1430 2c2250 443678 6450a0 8c78c8 b8a8e8 ece4ff'),R_('083028 0e5a4a 169078 34c6a0 6ce6c4 a4f6de d4fff0 ffffff')))
def face(im,x,y,w,h,pal,kind,seed):
    b,t=pal;a=paint(w,h,b,2,4,seed);a[0]=[*b[5],255];a[-1]=[*t[4],255]
    if kind=='side': # plates over the back, open below
        for c in range(0,w,4):a[:,c,:3]=b[1]
        for c in range(w):
            d=h-4-(c%4 in(1,2))*2;a[d:,c,3]=0;a[d-1,c]=[*t[4],255]
        a[1]=[*t[3],255];a[3,::4]=[*t[5],255]
    elif kind=='top':a[:,w//2-1:w//2+1]=[*t[4],255];a[::4,:,:3]=b[1];a[:,0]=[*t[3],255];a[:,-1]=[*t[3],255]
    elif kind=='front':a[h-4:,:,3]=0;a[h-5]=[*t[4],255];a[3:8,w//2-2:w//2+2]=[*t[4],255];a[4:7,w//2-1:w//2+1]=[*t[6],255]
    im[y:y+h,x:x+w]=a
for k,p in PAL.items(): # a cube of 16: top 16..32,0; bottom 32..48,0; sides in the row below
    im=np.zeros((32,64,4));face(im,16,0,16,16,p,'top',1);face(im,0,16,16,16,p,'side',2);face(im,32,16,16,16,p,'side',3);face(im,16,16,16,16,p,'front',4);face(im,48,16,16,16,p,'front',5);Image.fromarray(im.astype(np.uint8)).save(A+f'textures/entity/fauna/pet_{k}.png')
im=np.zeros((32,64,4));g=paint(40,18,R_('505050 707070 909090 b0b0b0 d0d0d0 e8e8e8 ffffff ffffff'),3,5,7);im[0:18,0:36]=g[:,:36];im[2:18,2:18,3]=0;im[2:18,20:36,3]=0;b=paint(12,6,PAL['gilded'][1],4,6,3);im[0:6,36:48]=b;Image.fromarray(im.astype(np.uint8)).save(A+'textures/entity/fauna/collar.png')
im=np.zeros((128,128,4));oak=R_('1c0e06 341c0e 522e18 744424 965e34 b87e4c d8a470 f2cc9c');red=R_('1a0408 3a0a12 62121e 8c1e2c b43440 d45e60 ee9a92 fcd6cc');gd_=PAL['gilded'][1]
im[0:26,0:96]=paint(96,26,oak,3,5,1);im[0:26:4,0:96,:3]=oak[1];im[26:38,0:52]=paint(52,12,oak,3,5,2);im[28,0:52,:3]=gd_[4];im[36,0:52,:3]=gd_[3];im[38:68,0:44]=paint(44,30,oak,3,5,3);im[59,0:44,:3]=gd_[4];im[26:48,52:60]=paint(8,22,oak,4,6,4);im[68:98,0:112]=paint(112,30,red,3,5,5);im[96:98,0:112,:3]=gd_[4];im[68:96:7,28:84,:3]=gd_[3];im[98:120,0:72]=paint(72,22,red,3,5,6);im[119,0:72,:3]=gd_[4];im[38:66,60:86]=paint(26,28,red,3,5,8);im[64:66,60:86,:3]=gd_[4];im[48,60:86,:3]=gd_[4]
Image.fromarray(im.astype(np.uint8)).save(A+'textures/entity/fauna/howdah.png')
os.makedirs(A+'textures/entity/equipment/horse_body',exist_ok=True)
for k in('chitin','gilded','void'):
    p=PAL[k];b,t=p;im=np.zeros((64,64,4));face(im,22,32,10,22,p,'top',1);face(im,0,54,22,10,p,'side',2);face(im,32,54,22,10,p,'side',3);face(im,22,54,10,10,p,'front',4);face(im,54,54,10,10,p,'front',5)
    face(im,0,42,18,12,p,'side',6);face(im,7,35,4,7,p,'top',7) # neck 4x12x7 at 0,35
    face(im,7,13,6,7,p,'top',8);face(im,0,20,26,5,(b,t),'x',9);im[22:24,8:12]=[*t[5],255];im[21:23,1:3,3]=0;im[21:23,17:19,3]=0
    for c in range(0,26,5):im[20,c,:3]=t[4]
    Image.fromarray(im.astype(np.uint8)).save(A+f'textures/entity/equipment/horse_body/{k}.png');J(A+f'equipment/horse_{k}.json',{'layers':{'horse_body':[{'texture':N(k)}]}})
# ---- chairs
def UV(f,to):
    w,h,d=[min(16,abs(b-a)) for a,b in zip(f,to)];o=lambda a,n:max(0,min(16-n,a%16 if 0<=a<16 else 0));r=lambda u,v,a,b:[round(u,3),round(v,3),round(u+a,3),round(v+b,3)];x,y,z=o(f[0],w),o(16-to[1],h),o(f[2],d)
    return dict(north=r(x,y,w,h),south=r(x,y,w,h),east=r(z,y,d,h),west=r(z,y,d,h),up=r(x,z,w,d),down=r(x,z,w,d))
def B(f,to,tx,rot=None,**k):
    uv=UV(f,to);return {'from':f,'to':to,'faces':{d:{'uv':uv[d],'texture':'#'+k.get(d,tx)} for d in('north','south','east','west','up','down')},**({'rotation':dict(origin=rot[0],axis=rot[1],angle=rot[2])} if rot else {})}
leg=lambda t,h=3:[B([x,0,z],[x+2,h,z+2],t) for x in(1,13) for z in(1,13)]
CH=dict(red=('red_wool','dark_oak_planks','gold_block'),gold=('black_wool','polished_blackstone','gold_block'),cream=('white_wool','stripped_oak_log','stripped_oak_log'))
MO={};RC={}
MO['chair_oak']=(dict(a='stripped_oak_log',b='oak_planks',c='red_wool'),[*[B([x,0,z],[x+2,8 if z<8 else 20,z+2],'a') for x in(2,12) for z in(2,12)],B([2,7,2],[14,8.4,14],'b'),B([3,8.4,3],[13,9.2,12],'c'),B([4,13,12.4],[12,19,13.6],'b'),B([3.4,17,12.2],[12.6,18,13.8],'a')])
MO['chair_bone']=(dict(a='bone_block_side',b='bone_block_top',c='black_wool'),[*[B([x,0,z],[x+2,8 if z<8 else 21,z+2],'a') for x in(2,12) for z in(2,12)],B([1.6,7,1.6],[14.4,8.6,14.4],'b'),B([3,8.6,3],[13,9.4,12],'c'),*[B([2.4,y,12.4],[13.6,y+1.4,13.6],'a') for y in(11.4,14,16.6)],*[B([x,20,11.6],[x+2.4,23,14.4],'b') for x in(1.8,11.8)]])
for c,(w_,f_,t_) in CH.items():
    T=dict(a=w_,b=f_,c=t_)
    MO['armchair_'+c]=(T,[*leg('b',2),B([0,2,0],[16,5,16],'b'),B([2.4,5,1],[13.6,7.4,12.4],'a'),B([0,5,1],[2.6,11,15],'a'),B([13.4,5,1],[16,11,15],'a'),B([-.2,11,.8],[2.8,12,13],'b'),B([13.2,11,.8],[16.2,12,13],'b'),B([1,5,12],[15,20,16],'a'),B([3,8,11.2],[13,17,12],'a'),B([.6,20,11.8],[15.4,21,16.2],'b'),*[B([x,13,10.9],[x+1,14,11.3],'c') for x in(5,10)],*[B([x,7,.7],[x+1.4,8.4,1],'c') for x in(.6,14)]])
    MO['sofa_'+c]=(T,[B([0,0,2],[16,2,15],'b'),B([0,2,0],[16,5,16],'b'),B([0,5,.6],[7.9,7.6,12.4],'a'),B([8.1,5,.6],[16,7.6,12.4],'a'),B([0,5,12],[16,17,16],'a'),B([.4,8,11],[7.7,15.6,12],'a'),B([8.3,8,11],[15.6,15.6,12],'a'),B([0,17,11.8],[16,18,16.2],'b'),B([0,4.2,-.2],[16,4.9,0],'c')])
for c in('red','gold'):
    w_,f_,t_=CH[c];MO['lounge_'+c]=(dict(a=w_,b=f_,c=t_),[*[B([x,0,z],[x+2,2.4,z+2],'b') for x in(1,13) for z in(-13,14)],B([0,2.4,-14],[16,4.6,16.4],'b'),B([.8,4.6,-13.4],[15.2,7,9],'a'),B([.8,4.6,9],[15.2,7,16],'a'),B([1.4,6.6,9.4],[14.6,11.6,12.4],'a',([8,7,12],'x',-22.5)),B([0,2.2,-14.2],[16,3,-14],'c'),B([-.2,2.2,-14],[0,3,16.4],'c'),B([16,2.2,-14],[16.2,3,16.4],'c')])
ro=dict(north=0,east=90,south=180,west=270);DISP={'gui':{'rotation':[30,225,0],'translation':[0,-2,0],'scale':[.52]*3},'ground':{'translation':[0,3,0],'scale':[.25]*3},'fixed':{'scale':[.5]*3},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.375]*3},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.4]*3},'firstperson_lefthand':{'rotation':[0,225,0],'scale':[.4]*3}}
NMS=dict(chair_oak=('Дубовый стул','Oak Chair'),chair_bone=('Костяной стул','Bone Chair'),armchair_red=('Красное кресло','Red Armchair'),armchair_gold=('Чёрно-золотое кресло','Gilded Armchair'),armchair_cream=('Светлое кресло','Cream Armchair'),sofa_red=('Красный диван','Red Sofa'),sofa_gold=('Чёрно-золотой диван','Gilded Sofa'),sofa_cream=('Светлый диван','Cream Sofa'),lounge_red=('Красная кушетка','Red Lounge'),lounge_gold=('Чёрно-золотая кушетка','Gilded Lounge'))
def shape(n,pat,key,c=1):J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pat,'key':{a:(b if b[0]=='#' else N(b)) for a,b in key.items()},'result':{'id':N(n),'count':c}})
for n,(tx,el) in MO.items():
    d=dict(DISP)
    if n.startswith('lounge'):d={**DISP,'gui':{'rotation':[30,225,0],'translation':[1.5,-1,0],'scale':[.38]*3}}
    J(A+f'models/block/{n}.json',{'parent':'minecraft:block/block','textures':{**{k:'minecraft:block/'+v for k,v in tx.items()},'particle':'minecraft:block/'+tx['a']},'elements':el,'display':d});J(A+f'blockstates/{n}.json',{'variants':{f'facing={f}':{'model':N('block/'+n),**({'y':y} if y else {})} for f,y in ro.items()}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N('block/'+n)}});J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]});nm(f'block.{M}.{n}',*NMS[n]);tag('minecraft/tags/block/mineable/axe',n)
Pk='#minecraft:planks'
shape('chair_oak',['S  ','PPP','S S'],{'S':'minecraft:stick','P':Pk},2);shape('chair_bone',['B  ','BKB','B B'],{'B':'minecraft:bone','K':'minecraft:bone_block'},2)
for c,w_,x in(('red','red_wool','gold_nugget'),('gold','black_wool','gold_ingot'),('cream','white_wool','stick')):
    k={'W':'minecraft:'+w_,'P':Pk,'X':'minecraft:'+x};shape('armchair_'+c,['W X','WWW','P P'],k);shape('sofa_'+c,['WWW','WWW','PXP'],k,2)
    if c!='cream':shape('lounge_'+c,['  X','WWW','P P'],k)
shape('pet_armor_leather',['L L','LLL','LSL'],{'L':'minecraft:leather','S':'strong_silk'});shape('pet_armor_chitin',['C C','CAC','CCC'],{'C':'chitin','A':'pet_armor_leather'});shape('pet_armor_gilded',['G G','RAR','GGG'],{'G':'minecraft:gold_block','R':'royal_chitin','A':'pet_armor_chitin'});shape('pet_armor_void',['V V','VAV','VSV'],{'V':'voidsteel_ingot','S':'lord_seal','A':'pet_armor_gilded'})
shape('horse_armor_chitin',['C  ','CCC','C C'],{'C':'chitin'});shape('horse_armor_gilded',['G  ','RAR','G G'],{'G':'minecraft:gold_block','R':'royal_chitin','A':'horse_armor_chitin'});shape('horse_armor_void',['V  ','VAV','V V'],{'V':'voidsteel_ingot','A':'horse_armor_gilded'})
J(D+'recipe/king_steak.json',{'type':'minecraft:smelting','category':'food','ingredient':N('king_fish'),'result':{'id':N('king_steak'),'count':3},'experience':1.,'cookingtime':200});J(D+'recipe/king_steak_smoking.json',{'type':'minecraft:smoking','category':'food','ingredient':N('king_fish'),'result':{'id':N('king_steak'),'count':3},'experience':1.,'cookingtime':100})
I_=lambda n,w_,a=1,b=1:{'type':'minecraft:item','name':N(n),'weight':w_,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]}
J(D+'loot_table/gameplay/big_catch.json',{'type':'minecraft:chest','pools':[{'rolls':{'type':'minecraft:uniform','min':1,'max':2},'entries':[I_('minecraft:nautilus_shell',12),I_('minecraft:emerald',12,2,6),I_('minecraft:prismarine_crystals',10,2,6),I_('pearl_bubble',10,1,3),I_('minecraft:diamond',6,1,2),I_('old_gear',8,1,3),I_('steam_core',3),I_('minecraft:name_tag',5),I_('minecraft:saddle',4),I_('minecraft:heart_of_the_sea',2),I_('jewel_pearl_ring',1),I_('minecraft:trident',1),{'type':'minecraft:item','name':'minecraft:book','weight':8,'functions':[{'function':'minecraft:enchant_with_levels','levels':{'type':'minecraft:uniform','min':18,'max':34},'options':'#minecraft:on_random_loot'}]}]}]})
for f,Lg in(('ru_ru',RU),('en_us',EN)):p=A+f'lang/{f}.json';d=json.load(open(p,encoding='utf8'));d.update(Lg);json.dump(d,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
sh=Image.new('RGB',(7*100,-(-len(icons)//7)*100),(120,124,132))
for i,a in enumerate(icons):q=Image.fromarray(np.asarray(a).clip(0,255).astype(np.uint8)).resize((96,96),0);sh.paste(q,(i%7*100+2,i//7*100+2),q)
sh.save('/tmp/i27.png');print(len(RU),'words')
