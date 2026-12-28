"""1.9: hides, tusks and scales, fourteen suits and twelve arms made of them, ten jewels, three lairs."""
import json,os,sys,warnings;warnings.filterwarnings('ignore')
sys.path.insert(0,'/home/claude/work/v4')
import numpy as np
from PIL import Image
import gear3 as G
from gear3 import I16,rec,H,icon,shaped,J,D,A,N,M
import home
from home import e,V
T={}
def nm(k,r,en):T[k]=(r,en)
R=dict(
 grave_cloth=('part_fabric_black','2a2c1c 4a4c30 6e7048 949666 babb90 e0e0c0','Саван мертвеца','Grave Cloth'),powder_hide=('mobdrop_hide_horse','12280e 224a18 387226 56983a 80be5a b4e08a','Пороховая шкура','Powder Hide'),
 great_feather=('part_fabric_black','3a2a1a 6a4c2c 9a7446 c6a274 e8d2ac fff8e6','Большое перо','Great Feather'),antler=('mobdrop_hide_horse','3a2a1c 64482e 8e6c48 b6946a d8bc92 f4e4c4','Рог лесного зверя','Wild Antler'),
 bear_pelt=('mobdrop_hide_horse','6a7484 94a0ae b8c4ce d6dee4 ecf1f4 ffffff','Шкура белого медведя','White Bear Pelt'),croc_hide=('mobdrop_hide_horse','1a2c18 304c28 4c703c 6e9454 98b878 c8dca8','Крокодилова кожа','Crocodile Hide'),
 ivory_tusk=('ingot_silver','6e5a44 a08a68 ccb890 e6d8b6 f6eed6 ffffff','Бивень','Ivory Tusk'),dino_scale=('part_plate_small_ceramic','3c1c10 6e341c a05430 c87c4c e4a878 fad8b0','Чешуя ящера','Saurian Scale'),
 ender_hide=('mobdrop_hide_horse','08060e 16101f 2a1f3c 48306a 7c4cb4 c89af6','Шкура края','Ender Hide'),guardian_scale=('part_plate_small_ceramic','10322e 1f564e 357e70 58a694 90ccb8 d0f0e2','Чешуя стража','Guardian Scale'),blaze_plate=('part_plate_small_bronze','5a2c08 94500e cc7e1a eeae38 fcd86c fff6bc','Пластина ифрита','Blaze Plate'),
 winter_antler=('ingot_silver','2a4860 4a7898 78aac8 a8d2e6 d4eef8 ffffff','Рог Снежного лося','Antler of the Snow Moose'),king_scale=('part_plate_small_ceramic','14301a 2c5a2a 5a8c3a a8a83c e6cc58 fff4b0','Чешуя Короля крокодилов','Scale of the Crocodile King'),tyrant_bone=('artifact_bonefigurine','3a2418 6e4a30 a47e56 d0b084 eedcb8 fffaea','Кость Тираннозавра','Bone of the Tyrant'))
def stuff():
    for k,(t,c,ru,en) in R.items():icon(k,rec(I16(t),H(c),.0),.3);nm(f'item.{M}.{k}',ru,en)
def shapes(): # things that must look like what they are
    import arms_wild as K,tone
    from arms_wild import S16,mat,bone,an,ic,icg,dn,cr,gd
    q0=mat('ant',.15,.7,spec=.2,bias=.12);br=mat('dino',.2,.6)
    def horn(m,tip):return lambda s:(s.tube([(-5.6,-7,0),(-3,-2.4,.6),(-1.6,2.4,.8),(1.6,7.2,.3)],[1.9,1.8,1.5,.25],m,.4,n=16),[s.tube([p,(p[0]+3.2,p[1]+1.6,.8),(p[0]+6.2,p[1]+l,.3)],[1.3,1.1,.2],m,.3,n=10) for p,l in(((-4,-4,.6),4.4),((-2.4,0,.8),4.6))],s.tube([(-2,1.6,.8),(-5,4.4,.5),(-5.4,7,.2)],[1.1,.9,.2],m,.3,n=8),s.tube([(-6.4,-7.6,0),(-4.8,-6.4,.4)],[2.5,2.2],tip,.3))
    F=dict(antler=horn(an,bone),winter_antler=horn(ic,icg),ivory_tusk=lambda s:(s.tube([(-6,-5.6,0),(-1,-5,1),(4,-.6,1),(6.4,6.6,.2)],[2.9,2.7,2.1,.25],bone,.2,n=20),s.tube([(-7,-5.8,0),(-5.2,-5.6,.4)],[3.,3.],gd,.2)),
     great_feather=lambda s:(s.tube([(-6.6,-7,1),(0,0,1.6),(6.4,6.8,1)],[.5,.7,.3],bone,.1,n=16),s.tri((-4,-4.4,0),(0,5,0),(7,7.2,0),q0,1.4,.5),s.tri((-4,-4.4,0),(7,7.2,0),(5,-.4,0),br,1.4,.5)),
     tyrant_bone=lambda s:(s.tube([(-4.6,-4.6,0),(4.6,4.6,0)],[1.9,1.9],bone,.5),[s.ell((q*5.6+d,q*5.6-d,.4),(2.5,2.5,2.1),bone,.5) for q in(-1,1) for d in(-1.7,1.7)],s.tube([(-2,-3,1.6),(1,0,2),(3,3.4,1.6)],[.3,.4,.2],mat('gore',.1),.1)))
    for k,f in F.items():a=S16(f).astype(float);icon(k,a,.25)
PT=G.PT
def arms():
    rc=dict(tyrant_cleaver=([' ##','C# ','S  '],'tyrant_bone','minecraft:netherite_scrap','minecraft:bone'),tyrant_hammer=(['###','#C#',' S '],'tyrant_bone','minecraft:anvil','minecraft:bone'),winter_glaive=([' ##',' SC','S  '],'winter_antler','minecraft:blue_ice','minecraft:stick'),winter_staff=([' C#',' SC','S  '],'winter_antler','minecraft:blue_ice','minecraft:stick'),
     nile_khopesh=([' ##','  #','SC '],'king_scale','minecraft:gold_block','minecraft:blaze_rod'),nile_trident=(['###',' C ',' S '],'king_scale','minecraft:gold_block','minecraft:blaze_rod'),raptor_claws=(['# #','#C#','S S'],'dino_scale','fang','minecraft:leather'),ivory_spear=(['  #',' C#','S  '],'ivory_tusk','minecraft:gold_ingot','minecraft:stick'),
     powder_mace=(['#C#','###',' S '],'powder_hide','minecraft:tnt','minecraft:stick'),ender_blade=(['  #','C# ','SC '],'ender_hide','minecraft:ender_pearl','minecraft:stick'),blaze_rods=([' ##','CS#','SC '],'blaze_plate','minecraft:magma_cream','minecraft:blaze_rod'),guardian_harpoon=([' C#',' S ','S  '],'guardian_scale','minecraft:prismarine_crystals','minecraft:stick'))
    for n,(p,a,c,s) in rc.items():shaped(n,p,{'#':a,'C':c,'S':s})
JW=dict(antler_crown=('Рогатый венец','Antler Crown','+3 сердца, +2 брони','+3 hearts, +2 armour',['# #','#C#'],'antler','minecraft:gold_ingot'),ivory_crown=('Костяной венец','Ivory Crown','+5 брони, +3 стойкости','+5 armour, +3 toughness',['# #','#C#'],'ivory_tusk','minecraft:gold_ingot'),saurian_crown=('Венец ящеров','Saurian Crown','+20% урона','+20% damage',['# #','#C#'],'tyrant_bone','minecraft:diamond'),
 bear_gloves=('Медвежьи лапы','Bear Paws','+12% урона, удар отбрасывает','+12% damage, blows push',['# #','C C'],'bear_pelt','minecraft:leather'),raptor_gloves=('Когти раптора','Raptor Gloves','+20% к скорости удара','+20% attack speed',['# #','C C'],'dino_scale','fang'),feather_cloak=('Плащ из перьев','Feather Cloak','+10% скорости, +12 блоков безопасного падения','+10% speed, 12 more blocks of safe fall',['#C#','###','###'],'great_feather','minecraft:leather'),
 croc_belt=('Крокодилов пояс','Crocodile Belt','+4 брони, дольше держишь дыхание','+4 armour, you hold your breath longer',['###','#C#'],'croc_hide','minecraft:gold_ingot'),fang_amulet=('Амулет охотника',"Hunter's Amulet",'+10% урона, +1 сердце','+10% damage, +1 heart',['###','# #',' C '],'minecraft:string','king_scale'),frost_ring=('Ледяное кольцо','Frost Ring','+2 брони, +1 сердце','+2 armour, +1 heart',[' C ','# #',' # '],'minecraft:gold_ingot','winter_antler'),dino_bracers=('Наручи ящера','Saurian Bracers','+3 брони, +20% к скорости копания','+3 armour, +20% digging speed',['# #','#C#'],'dino_scale','minecraft:iron_ingot'))
def jewels():
    import arms_wild as K
    from arms_wild import S16,mat,C,S,gd,ic,icg,dn,cr,an,slk,bone,fi,ven,gor
    fe=mat('ant',.2,.7,spec=.2,bias=.06);wh=mat('silk',.35,.8,bias=.12)
    def crown(m,f):
        def g(s):s.tube([(5.8*C(u),-3.4+2.*S(u),2*S(-u)) for u in np.linspace(0,6.2832,15)],[1.5]*15,m,.3,n=28);f(s)
        return g
    def band(m,edge,f=None):
        def g(s):s.tube([(-7,1.4,0),(-3.4,-.6,1.4),(0,-1.2,2),(3.4,-.6,1.4),(7,1.4,0)],[2.6,2.8,2.9,2.8,2.6],m,.6,n=16);[s.tube([(-7,1.4+d,1.8),(0,-1.2+d,3.6),(7,1.4+d,1.8)],[.45]*3,edge,.1,n=16) for d in(2,-2)];s.ell((0,-1.2,4.2),(2.2,2.3,1.2),gd);f and f(s)
        return g
    def glove(m,claw,cuff):
        def g(s):s.ell((0,-1,0),(4.4,4,2.6),m,.8);s.tube([(-3.6,-5.6,1),(3.6,-5.6,1)],[2.1,2.1],cuff,.5);[(s.tube([(x,1,1),(x*1.15,4.4,1.4)],[1.5,1.2],m,.5),s.tube([(x*1.15,4.6,1.8),(x*1.2+.6,7.6,1.2)],[.8,.15],claw,.1)) for x in(-3.2,-1.1,1.1,3.2)];s.tube([(4,-1.6,1),(6.4,1,1)],[1.4,1.],m,.4)
        return g
    F=dict(antler_crown=crown(an,lambda s:[(s.tube([(q*4.6,-2.6,1),(q*6,2.4,.6),(q*4.4,7.2,.2)],[1.2,.9,.2],an,.3),s.tube([(q*5.8,2,.6),(q*7.6,4.6,.2)],[.8,.2],an,.2),s.tube([(q*5.4,0,.8),(q*2.6,2.6,.6)],[.8,.2],an,.2)) for q in(-1,1)]+[s.ell((0,-4.8,4),(1.4,1.4,1),ven)]),
     ivory_crown=crown(gd,lambda s:[s.tube([(x,-2.8,2-abs(x)*.2),(x*1.12,4.6-abs(x)*.5,1)],[1.2,.2],bone,.2) for x in(-5,-2.5,0,2.5,5)]+[s.ell((0,-5,4),(1.3,1.3,1),gor)]),saurian_crown=crown(dn,lambda s:[s.tube([(x,-3,2-abs(x)*.2),(x*1.3,5.6-abs(x)*.7,1)],[1.5,.2],bone,.3) for x in(-5,-2.5,0,2.5,5)]+[s.ell((x,-4.8,3.6),(1.,1.,.8),fi) for x in(-3,0,3)]),
     bear_gloves=glove(wh,mat('black' if 'black' in K.RP else 'dino',.1,.4),wh),raptor_gloves=glove(dn,bone,fe),
     feather_cloak=lambda s:([s.tube([(x*.4,5.4,1.4),(x*.8,-1,1.6),(x,-7+abs(x)*.25,1)],[1.1,1.5,.4],fe if i%2 else wh,.6) for i,x in enumerate((-6,-4,-2,0,2,4,6))],s.tube([(-3.6,6.2,1),(0,5.2,2.4),(3.6,6.2,1)],[1.4,1.6,1.4],gd,.3)),croc_belt=band(cr,gd,lambda s:[s.tube([(x,1.6,2.6),(x*1.05,4,2)],[1.,.2],cr,.3) for x in(-5,-2.6,2.6,5)]),
     fang_amulet=lambda s:(s.tube([(-6,7.4,0),(-4.6,2.6,0),(0,.4,0),(4.6,2.6,0),(6,7.4,0)],[.6]*5,slk,.1,n=18),[s.tube([(x,.8+abs(x)*.5,.8),(x*.8,-6+abs(x),.4)],[1.4,.2],bone,.2) for x in(-3.4,0,3.4)],s.ell((0,.6,2),(1.7,1.5,1.1),cr)),
     frost_ring=lambda s:(s.tube([(4.4*C(u),-1.8+4.2*S(u),0) for u in np.linspace(0,6.2832,15)],[1.15]*15,gd,.2,n=28),[s.tube([(x,2.6,1),(x*1.5,7.4-abs(x),1)],[1.4,.2],icg if x==0 else ic,.1) for x in(-1.8,0,1.8)]),
     dino_bracers=lambda s:([s.tube([(-5+i*3.2,-5+i*2.6,0),(-1.4+i*3.2,-7.4+i*2.6,1.6),(1.6+i*3.2,-3.6+i*2.6,0)],[1.6,2.2,1.6],dn,.6) for i in range(3)],[s.tube([(-2+i*3,-3.6+i*2.8,2),(-4+i*3,1+i*2.6,1)],[1.,.2],bone,.2) for i in range(3)]))
    import tone
    for k,(ru,en,tr,te,pat,a,c) in JW.items():
        q=S16(F[k]).astype(float);q[...,:3]=np.where(q[...,3:]>20,tone.calm(q[...,:3],.3),q[...,:3]);Image.fromarray(q.clip(0,255).astype(np.uint8)).save(A+f'textures/item/jewel_{k}.png');J(A+f'items/jewel_{k}.json',{'model':{'type':'minecraft:model','model':N(f'item/jewel_{k}')}});J(A+f'models/item/jewel_{k}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/jewel_{k}')}})
        nm(f'item.{M}.jewel_{k}',ru,en);nm(f'item.{M}.jewel_{k}.tip',tr,te);shaped('jewel_'+k,pat,{'#':a,'C':c})
    nm(f'place.{M}.crown','Венец','Crown');nm(f'place.{M}.gloves','Перчатки','Gloves');nm(f'kin.{M}.wild','Дикие','The Wild');nm(f'favour.{M}.wild','Три вещи Диких: сила, скорость, раны затягиваются','Three of the Wild: strength, speed, and you heal slowly')
def drops():
    p=lambda k:D+f'loot_table/entities/{k}.json';B='bear_pelt'
    def add(ks,item,a,b):
        for k in ks.split():
            o=json.load(open(p(k)));o.setdefault('pools',[]);o['pools']=[q for q in o['pools'] if q['entries'][0]['name']!=N(item)]+[e(item,a,b)];J(p(k),o)
    lt=lambda k,q:J(p(k),{'type':'minecraft:entity','pools':q});S=lambda a,b:e('dino_scale',a,b);meat=lambda a,b:e(V('beef'),a,b);bn=lambda a,b:e(V('bone'),a,b)
    for k,q in dict(velociraptor=[S(1,2),e('fang',0,2)],dilophosaurus=[S(1,3),e('venom_gland',1,2)],spinosaurus=[S(4,8),e('fang',2,5),meat(3,8)],compsognathus=[S(0,1)],parasaurolophus=[S(1,3),meat(3,6)],triceratops=[S(3,6),bn(2,4),meat(3,7)],stegosaurus=[S(3,6),bn(1,3),meat(3,6)],ankylosaurus=[S(4,8),bn(2,4)],brachiosaurus=[S(5,10),meat(8,16),bn(3,6)],pteranodon=[S(0,2),e(V('leather'),1,3)],
        snow_moose=[e('winter_antler',9,14),e(V('blue_ice'),6,14),e('ichor',2,4),e('lord_seal',1,1),e(V('diamond'),4,8),e(V('experience_bottle'),12,20)],croc_king=[e('king_scale',9,14),e(V('gold_block'),2,5),e('ichor',2,4),e('lord_seal',1,1),e(V('emerald'),8,16),e(V('experience_bottle'),12,20)],tyrant_rex=[e('tyrant_bone',9,14),S(8,16),e('ichor',2,5),e('lord_seal',1,1),e(V('netherite_scrap'),2,4),e(V('experience_bottle'),12,20)]).items():lt(k,q)
    add('elephant','ivory_tusk',2,2);add('rhino hippo','ivory_tusk',1,2);add('moose reindeer gazelle okapi','antler',1,2);add('crocodile komodo','croc_hide',1,3);add('eagle falcon barn_owl snowy_owl','great_feather',1,3);add('crow stork crane heron swan goose pelican macaw toucan turkey pheasant ostrich peafowl flamingo seagull','great_feather',0,2)
def lairs():
    src=json.load(open(D+'loot_table/chests/throne.json'));m=lambda s:[V(x) for x in s.split()]
    for n,bs,L in(('icering',m('snowy_plains snowy_taiga taiga ice_spikes grove snowy_slopes old_growth_spruce_taiga old_growth_pine_taiga'),[('antler',8,3,8),('bear_pelt',7,3,7),(V('diamond'),7,2,6),(V('blue_ice'),6,4,10),('winter_antler',2,1,2),(V('golden_apple'),5,1,3)]),('drowned',m('desert savanna savanna_plateau badlands swamp mangrove_swamp'),[('croc_hide',9,3,8),(V('gold_ingot'),9,6,14),(V('emerald'),7,4,10),(V('lapis_lazuli'),7,8,18),('king_scale',2,1,2),(V('golden_apple'),5,1,3)]),('crater',m('jungle sparse_jungle bamboo_jungle savanna savanna_plateau windswept_savanna wooded_badlands')+[N('fern_lowland'),N('bone_steppe')],[('dino_scale',10,4,10),(V('sniffer_egg'),4,1,2),(V('diamond'),7,2,6),('fang',7,3,8),('tyrant_bone',2,1,2),('beast_saddle',5,1,1)])):
        J(D+f'tags/worldgen/biome/has_structure/{n}.json',{'values':bs});J(D+f'worldgen/structure/{n}.json',{'type':N('colossus'),'biomes':'#'+N(f'has_structure/{n}'),'step':'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none','shape':n})
        o=json.loads(json.dumps(src));o['pools'].append({'rolls':{'type':'minecraft:uniform','min':3,'max':5},'entries':[{'type':'minecraft:item','name':N(k),'weight':w_,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':c}}]} for k,w_,a,c in L]});J(D+f'loot_table/chests/realm_{n}.json',o)
    p=D+'worldgen/structure_set/wild_courts.json';o=json.load(open(p));o['structures']=[{'structure':N(n),'weight':2 if n in('pride','coil') else 3} for n in('pride','coil','icering','drowned','crater')];o['placement'].update(spacing=18,separation=8);J(p,o)
    for b,L in dict(fern_lowland=[('velociraptor',14,2,3),('brachiosaurus',6,1,1),('parasaurolophus',12,2,3),('compsognathus',14,3,5),('dilophosaurus',8,1,1)],tar_flats=[('triceratops',10,1,2),('ankylosaurus',10,1,1),('stegosaurus',8,1,1)],horsetail_marsh=[('spinosaurus',10,1,1),('parasaurolophus',10,1,2)],bone_steppe=[('velociraptor',12,2,3),('triceratops',8,1,2),('pteranodon',8,1,2)]).items():
        p=D+f'worldgen/biome/{b}.json'
        if not os.path.exists(p):print('no biome',b);continue
        o=json.load(open(p));K={N(k) for k,*_ in L};c=[x for x in o['spawners'].get('creature',[]) if x['type'] not in K];o['spawners']['creature']=c+[dict(type=N(k),weight=w_,minCount=a,maxCount=q) for k,w_,a,q in L];json.dump(o,open(p,'w'))
    for k,v in dict(icering=('Ледяной круг','Ring of Ice'),drowned=('Затопленный храм','The Drowned Temple'),crater=('Кратер ящеров','Crater of the Saurians')).items():nm(f'structure.{M}.{k}',*v)
if __name__=='__main__':
    stuff();shapes();arms();jewels();drops();lairs();home.T.clear();home.T.update(T);home.words();print('wild ok',len(T))
