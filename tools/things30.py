# blocks, things and beasts of 3.0; run from worlds30.py
import beasts30 as BS,beasts
from arms26 import *
import arms26 as X
NM=lambda n:n if ':' in n else 'arachnophobia_nightmare:'+n
def lang(d):
    for i,f in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{f}.json';l=json.load(open(p,encoding='utf8'))
        for k,v in d.items(): l[k]=v[i]
        json.dump(l,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
LG={};MI='arachnophobia_nightmare'
def nm(k,r,e):LG[k]=(r,e)
def it(n,r,e,tr=None,te=None):
    nm(f'item.{MI}.{n}',r,e)
    if tr:nm(f'item.{MI}.{n}.tip',tr,te)
def tag(path,*v):
    f=R+f'data/{path}.json';o=json.load(open(f)) if os.path.exists(f) else {'replace':False,'values':[]};have=[x if isinstance(x,str) else x['id'] for x in o['values']];o['values']+=[NM(x) for x in v if NM(x) not in have];w(f,o)
def flat(n,a):Image.fromarray(np.asarray(a).clip(0,255).astype(np.uint8)).save(A+f'textures/item/{n}.png');w(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':NM(f'item/{n}')}});w(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':NM(f'item/{n}')}})
H_=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
HEART=H_('2a0604 5c1006 9c2408 d84c10 f88c20 ffc44c ffeaa0 ffffff')
def ramp(v,r):v=np.clip(v,0,1)*(len(r)-1);i=np.minimum(v.astype(int),len(r)-2);f=(v-i)[...,None];return r[i]*(1-f)+r[i+1]*f
tx=lambda n:np.asarray(Image.open(A+f'textures/{n}.png').convert('RGBA')).astype(float)
def lum(a):return a[...,:3]@np.array([.3,.59,.11])/255
# heartite: the prism ore's crystals in the core's own stone, glowing
ho,ge=tx('block/prismite_ore')[:16,:16],tx('block/geode_rock')[:16,:16];k=np.abs(ho[...,:3]-ge[...,:3]).sum(-1)>40;bs=tx('block/cinder_rock')[:16,:16].copy();bs[...,:3]*=.8;L_=lum(ho);g=(L_-L_[k].min())/max(.01,np.ptp(L_[k]));bs[k,:3]=ramp(g*.8+.2,HEART)[k];bs[...,3]=255
def svb(n,a):Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A+f'textures/block/{n}.png')
svb('heartite_ore',bs);pb=tx('block/prismite_block')[:16,:16];l=lum(pb);pb[...,:3]=ramp((l-l.min())/max(.01,np.ptp(l))*.82+.1,HEART);svb('heartite_block',pb)
pi=tx('item/prismite');a_=pi[...,3]>0;l=lum(pi);l=(l-l[a_].min())/np.ptp(l[a_]);pi[...,:3]=ramp(l*.85+.12,HEART)*a_[...,None];flat('heartite',pi)
# cloud: soft heaps of white, periodic; its bricks: pale stone with worn gold joints
yy,xx=np.mgrid[0:16,0:16]/16*2*np.pi;rs=np.random.RandomState(4);q=.5+.18*np.sin(xx+1.2*np.sin(yy))+.14*np.sin(2*yy+np.sin(xx)*1.5+2)+.08*np.sin(3*xx+2*yy);q=np.round((q+rs.rand(16,16)*.04)*9)/9
CL=H_('c9d8ee d6e2f4 e4ecf8 eef3fb f7fafe ffffff');c=np.dstack([ramp((q-.15)/.75,CL),np.full((16,16),255.)]);svb('cloud',c)
b=np.zeros((16,16,4));b[...,3]=255
for y in range(16):
    for x in range(16):
        o=(y//8)*8;jy=y%8==7;jx=(x+o)%16==15;v=.62+.10*((x+o)%16<1)+.10*(y%8==0)-.12*((x+o)%16==14)-.1*(y%8==6)+rs.rand()*.07;b[y,x,:3]=np.array([214,176,96])+rs.randint(-10,10) if(jy or jx) else ramp(np.array([v]),H_('b8c0d4 ced6e6 e2e8f2 f2f5fa ffffff'))[0]
svb('cloud_bricks',b)
for n in('heartite_ore','heartite_block','cloud','cloud_bricks'):
    w(A+f'models/block/{n}.json',{'parent':'minecraft:block/cube_all','textures':{'all':NM('block/'+n)}});w(A+f'blockstates/{n}.json',{'variants':{'':{'model':NM('block/'+n)}}});w(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':NM('block/'+n)}})
drop=lambda n,i:w(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[i],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
for n in('heartite_block','cloud','cloud_bricks','drill_rig'):drop(n,{'type':'minecraft:item','name':NM(n)})
drop('heartite_ore',{'type':'minecraft:item','name':NM('heartite'),'functions':[{'function':'minecraft:apply_bonus','enchantment':'minecraft:fortune','formula':'minecraft:ore_drops'}]});w(D+'loot_table/blocks/drill_pipe.json',{'type':'minecraft:block'})
tag('minecraft/tags/block/mineable/pickaxe','heartite_ore','heartite_block','cloud_bricks','drill_rig','drill_pipe');tag('minecraft/tags/block/needs_diamond_tool','heartite_ore','heartite_block');tag('minecraft/tags/block/mineable/shovel','cloud')
# the rig: a derrick three blocks high on four legs, an engine, the head under it
def UV(f,to):
    W_,H,Z=[min(16,abs(b-a)) for a,b in zip(f,to)];o=lambda a,n:max(0,min(16-n,a%16 if 0<=a<16 else 0));r=lambda u,v,a,b:[round(u,3),round(v,3),round(u+a,3),round(v+b,3)];x,y,z=o(f[0],W_),o(16-to[1],H),o(f[2],Z)
    return dict(north=r(x,y,W_,H),south=r(x,y,W_,H),east=r(z,y,Z,H),west=r(z,y,Z,H),up=r(x,z,W_,Z),down=r(x,z,W_,Z))
def E(f,to,t,rot=None):
    uv=UV(f,to);return {'from':f,'to':to,'faces':{d:{'uv':uv[d],'texture':'#'+t} for d in uv},**({'rotation':dict(origin=rot[0],axis=rot[1],angle=rot[2])} if rot else {})}
el=[E([-6,0,-6],[22,3,22],'k'),E([-5,3,-5],[21,4,21],'g')]
for x in(-4.6,18):
    for z in(-4.6,18):el+=[E([x,4,z],[x+2.6,26,z+2.6],'s')]
el+=[E([-5,15,-5],[21,17,21],'b'),E([-5.6,26,-5.6],[21.6,29,21.6],'k'),E([-5.9,27,-5.9],[21.9,28,21.9],'g'),E([4,29,4],[12,32,12],'s'),E([6,-8,6],[10,30,10],'s'),E([4.5,17,4.5],[11.5,25,11.5],'c'),E([4,19,4],[12,20,12],'g'),E([3,4,3],[13,8,13],'s'),E([12.6,17,5],[20,24,11],'c'),E([15,24,7],[17,26,9],'k'),E([13,18.4,11],[19,22,11.6],'f'),E([-4,17,5],[3,21,11],'b')]+[E([-4.4,20,z],[-3.4,31,z+1.4],'s') for z in(-3,17)]
TX=dict(k='minecraft:block/polished_blackstone',s='minecraft:block/iron_block',b='minecraft:block/spruce_planks',c='minecraft:block/cut_copper',g='minecraft:block/gold_block',f='minecraft:block/magma',particle='minecraft:block/iron_block')
GD={'gui':{'rotation':[28,225,0],'translation':[0,-1.6,0],'scale':[.34]*3},'ground':{'translation':[0,3,0],'scale':[.2]*3},'fixed':{'scale':[.35]*3},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.25]*3},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.26]*3},'firstperson_lefthand':{'rotation':[0,225,0],'scale':[.26]*3}}
w(A+'models/block/drill_rig.json',{'parent':'minecraft:block/block','textures':TX,'elements':el,'display':GD})
w(A+'models/block/drill_pipe.json',{'parent':'minecraft:block/block','textures':dict(s='minecraft:block/iron_block',g='minecraft:block/cut_copper',particle='minecraft:block/iron_block'),'elements':[E([6,0,6],[10,16,10],'s'),E([5,0,5],[11,2,11],'g'),E([5,8,5],[11,9.4,11],'g')]})
for n in('drill_rig','drill_pipe'):w(A+f'blockstates/{n}.json',{'variants':{'':{'model':NM('block/'+n)}}});w(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':NM('block/'+n)}})
# icons
def put(n,f):flat(n,S16(lambda s:f(X.Less(s,.84))))
hrt=mat('ember',.05,spec=1.1,glow=1,bias=.1) if 'ember' in RP else gor
def bit(m,t):return lambda s:([s.tube([(0,6.6-i*2.1,0),(0,4.9-i*2.1,0)],[4.9-i*.78,4.5-i*.78],m,.25) for i in range(6)],[s.tube([(-4.6+i*.8,5.6-i*2.1,3),(4.4-i*.8,4.4-i*2.1,3.4)],[.75,.6],t,0) for i in range(5)],s.tube([(0,8.4,0),(0,6.4,0)],[2.4,2.4],t,0))
put('drill_head_iron',bit(iron,mat('dks',.1,.5,spec=1.)));put('drill_head_prism',bit(mat('frz',.1,.5,spec=1.2),wgd));put('drill_head_heart',bit(mat('dks',.1,.5,spec=1.),hrt))
def pick(m,t):return lambda s:(s.tube([(-6.6,-6.6,0),(4.6,4.6,0)],[.95,.95],wd,.15),s.tube([(-5.2,6.2,.6),(.6,7,1),(5.2,5.2,1.2)],[.5,1.7,2],m,.35),s.tube([(5.2,5.2,1.2),(7,.6,1),(6.2,-5.2,.6)],[2,1.7,.5],m,.35),s.ell((4.8,4.8,2),(1.9,1.9,1.4),t,.2))
put('core_pick',pick(mat('dks',.1,.5,spec=1.),hrt))
# beasts
beasts.A_=A
tip=dict(drill_car=('ПКМ углём, стержнем ифрита или ведром лавы: заправить. ПКМ головкой бура: поставить её. Шкала прыжка: включить бур. Копает туда, куда смотришь, вверх и вниз ступенями. Руда в трюме: крадучись + ПКМ','Right click with coal, a blaze rod or a lava bucket: refuel. With a drill head: fit it. Jump bar: start the bit. Digs where you look, in steps up and down. Ore goes to the hold: sneak + right click'))
LOOT=dict(royal_golem=[('minecraft:iron_block',2,4),('minecraft:gold_ingot',4,9)],obsidian_golem=[('minecraft:obsidian',5,11),('minecraft:crying_obsidian',1,4)],moss_golem=[('minecraft:mossy_cobblestone',6,14),('minecraft:moss_block',3,7)],imp=[('minecraft:gunpowder',0,2),('minecraft:blaze_powder',0,1)],devil=[('ichor',2,4),('cinderite_ingot',2,5),('minecraft:netherite_scrap',1,2)],triton=[('minecraft:prismarine_shard',1,3),('minecraft:gold_nugget',0,5)],lava_whale=[('minecraft:magma_cream',3,8),('minecraft:blaze_rod',1,4),('blubber',2,5)],drill_car=[])
for n,(ru,en) in BS.WD.items():
    beasts.build(n);nm(f'entity.{MI}.{n}',ru,en);nm(f'item.{MI}.{n}_spawn_egg','Яйцо призыва: '+ru,en+' Spawn Egg')
    im=beasts.preview(n,256,yaw=-38,ground=False);im=(im if hasattr(im,'convert') else Image.fromarray(im)).convert('RGBA');a=np.asarray(im).copy();bg=a[0,0,:3].astype(int)
    if a[0,0,3]>0:a[(np.abs(a[...,:3].astype(int)-bg).sum(-1)<12),3]=0
    im=Image.fromarray(a);im=im.crop(im.getbbox());k=max(im.size);S=Image.new('RGBA',(k,k));S.paste(im,((k-im.width)//2,(k-im.height)//2));S=S.resize((32,32),Image.BOX);q=np.asarray(S).astype(float).copy();q[...,3]=np.where(q[...,3]>110,255,0);flat(n+'_spawn_egg',q)
    if n=='drill_car':flat(n,q);it(n,ru,en,*tip[n]);nm(f'message.{MI}.{n}','Пробел: включить бур. Копает туда, куда смотришь','Jump: start the bit. It digs where you look')
    w(D+f'loot_table/entities/{n}.json',{'type':'minecraft:entity','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':NM(i),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]}]} for i,a,b in LOOT[n]]})
tag('arachnophobia_nightmare/tags/entity_type/mini','devil');tag('minecraft/tags/entity_type/can_breathe_under_water','triton','lava_whale')
tag('minecraft/tags/item/pickaxes','core_pick')
it('heartite','Сердцевит','Heartite','Растёт только у ядра земли, ниже −206. Из него головка бура и кирка, которым поддаётся всё','Grows only by the core of the earth, below −206. Makes a drill head and a pick nothing withstands')
it('core_pick','Кирка ядра','Core Pick','Копает 2×2, обсидиан берёт за секунду. Крадучись: один блок','Digs 2×2, takes obsidian in a second. Sneak for one block')
it('drill_head_iron','Железная головка бура','Iron Drill Head','Берёт камень и сланец до высоты −112','Takes stone and slate down to −112');it('drill_head_prism','Призмитовая головка бура','Prismite Drill Head','Берёт всё, кроме обсидиана, до высоты −212','Takes all but obsidian down to −212');it('drill_head_heart','Сердцевитная головка бура','Heartite Drill Head','Берёт всё, до самого дна мира','Takes everything, to the very bottom of the world')
for n,r,e in(('heartite_ore','Сердцевитовая руда','Heartite Ore'),('heartite_block','Блок сердцевита','Block of Heartite'),('cloud','Облако','Cloud'),('cloud_bricks','Небесный кирпич','Sky Bricks'),('drill_rig','Буровая установка','Drilling Rig'),('drill_pipe','Буровая труба','Drill Pipe')):nm(f'block.{MI}.{n}',r,e)
Q_=lambda k,r,e:nm(f'drill.{MI}.{k}',r,e)
Q_('rig','Забой %s, топливо %s%%: %s','Bottom %s, fuel %s%%: %s');Q_('ok','бурит','drilling');Q_('off','стоит, включить: крадучись + ПКМ','stopped, sneak + right click to start');Q_('head','нужна головка бура в первый слот','needs a drill head in the first slot');Q_('fuel','нужно топливо во второй слот','needs fuel in the second slot');Q_('done','дно мира','the bottom of the world');Q_('hard','головка не берёт эту породу','the head cannot bite this rock');Q_('block','упёрлась в чей-то сундук или станок','stopped by a chest or a machine');Q_('full','хранилище полно','the store is full')
Q_('car','Высота %s, топливо %s%%, %s %s%%','Height %s, fuel %s%%, %s %s%%')
NEED_HARD=None
nm(f'drill.{MI}.hard','Эта порода не по зубам головке. Глубже нужна лучше','This rock is too much for the head. Deeper needs a better one')
lang(LG)
