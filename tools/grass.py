"""Under the grass: the land of insects at an ant's height. Eight lands, five kingdoms, a sky of blades."""
import json,os
import numpy as np,cv2
from PIL import Image
from dusk import M,R,D,A,N,J,HM
LANDS=dict(
 # name: (ru, en, (t,h), fog, turf, rock, second ground patches, ambient, features, monsters, animals)
 blade_sea=('Море травы','Sea of Blades',(0,0),0x8FA672,'fern_turf','minecraft:dirt',('minecraft:rooted_dirt','minecraft:moss_block','minecraft:coarse_dirt'),'amb_forest',
  [('giant_blade',1),('giant_clover',-3),('giant_pebble',-9),('giant_dandelion',-9),('giant_daisy',-9),('giant_dew',-6),('giant_twig',-18),('flora_fern',4)],
  [('assassinbug',10,1,1),('jumper',22,1,2),('wolfspider',20,1,2),('goldorb',14,1,1),('mantis',12,1,1),('locust',22,2,4),('stickbug',10,1,2),('earwig',16,1,3),('spiderling',20,2,4),('bloodtick',12,2,3),('serpent',4,1,1)],
  [('leafinsect',14,1,3),('barkbeetle',14,3,6),('molecricket',10,1,2),('cicada',14,1,3),('morpho',14,2,4),('leafcrawler',16,1,3),('firefly',14,2,5),('glasswing',10,1,3),('meganeura',8,1,2)]),
 anthill_steppe=('Муравьиная степь','Anthill Steppe',(.44,-.28),0xC09A6C,'formic_moss','formic_rock',('formic_soil','formic_rock','minecraft:coarse_dirt'),'amb_hollow',
  [('giant_dry_blade',1),('giant_pebble',-6),('giant_acorn',-15),('giant_twig',-6),('flora_formic',5),('giant_leaf',-9)],
  [('termite',30,3,6),('bullet_ant',20,2,4),('winged_ant',16,3,5),('ant_spider',12,1,2),('antlion',16,1,2),('fireant',40,3,6),('ant',28,3,6),('scarab',14,1,2),('viper',10,1,1),('stinger',12,1,1),('herculesbeetle',3,1,1),('redrump',12,1,1),('wolfspider',12,1,2)],
  [('honeypot_ant',16,2,3),('fogbeetle',12,2,4),('dungbeetle',16,1,2),('cicada',12,1,3),('spikecrawler',12,1,2)]),
 jade_grove=('Нефритовая роща','Jade Grove',(-.40,.22),0x86AE98,'jade_moss','jade_rock',('jade_gravel','minecraft:moss_block','polished_jade'),'amb_silk',
  [('giant_bell',-6),('giant_blade',-6),('giant_fern',-6),('scale_tree',1),('flora_jade',6),('giant_dew',-6),('giant_pebble',-9)],
  [('leaf_mantis',18,1,1),('bark_spider',10,1,1),('assassinbug',16,1,2),('woodwasp',8,1,1),('orchidmantis',26,1,1),('mantis',22,1,2),('ghostmantis',16,1,1),('peacock',18,1,3),('stickbug',16,1,3),('flowercrab',14,1,2)],
  [('leafinsect',18,2,4),('longhorn',8,1,1),('swallowtail',14,2,4),('glasswing',14,2,4),('firefly',12,2,4),('waterstrider',8,1,2),('pearlcrawler',12,1,2)]),
 scarlet_litter=('Багряный опад','Scarlet Litter',(.30,.36),0x8C5048,'scarlet_moss','scarlet_rock',('scarlet_ash','leaf_dead','minecraft:podzol'),'amb_mire',
  [('giant_leaf',1),('giant_twig',-6),('giant_acorn',-9),('giant_cap',-9),('flora_scarlet',5),('giant_dry_blade',-6)],
  [('azure_pede',18,1,2),('spade_spider',12,1,1),('whipspider',14,1,2),('termite',14,2,5),('centipede',26,1,2),('tigerpede',22,1,2),('housepede',20,1,2),('millipede',16,1,2),('earwig',20,1,3),('gutwalker',8,1,1),('toothworm',10,1,1),('rotcow',6,1,2),('tarantula',14,1,1)],
  [('longhorn',14,1,2),('barkbeetle',18,3,7),('stagbeetle',12,1,2),('emberwing',12,2,4),('woolcrawler',12,1,2)]),
 serpent_dunes=('Змеиные дюны','Serpent Dunes',(.40,.02),0xCDB88A,'serpent_sand','serpent_rock',('serpent_sand','snake_skin','serpent_moss'),'amb_bone',
  [('giant_shell',-12),('giant_pebble',-6),('giant_dry_blade',-6),('flora_serpent',4),('ribs',-18),('giant_twig',-15)],
  [('twohead_snake',22,1,2),('sixeye_spider',16,1,2),('bone_snake',10,1,1),('karakurt',24,1,2),('antlion',18,1,2),('tarantulahawk',12,1,1),('viper',30,1,2),('cobra',24,1,2),('serpent',14,1,1),('stinger',18,1,2),('sand_spider',18,1,3),('scarab',16,1,3),('emperor',2,1,1)],
  [('sidewinder',22,1,2),('fogbeetle',16,2,4),('scarab',10,1,2),('deathhead',12,1,3),('dungbeetle',14,1,2)]),
 pollen_meadow=('Пыльцовые луга','Pollen Meadows',(-.18,-.40),0xCFAFBE,'pollen_moss','pollen_rock',('pollen_dust','pollen_moss','minecraft:moss_block'),'amb_crystal',
  [('giant_rose',-6),('giant_daisy',-6),('giant_dandelion',-12),('giant_bell',-18),('petal_tree',1),('flora_pollen',7),('giant_dew',-6)],
  [('zebra_spider',16,1,2),('velvet_spider',14,1,2),('woodwasp',10,1,2),('hornet',18,2,4),('razorwing',14,1,2),('sporewing',14,1,2),('stareweaver',5,1,1),('flowercrab',22,1,2),('waspspider',16,1,2),('honeyguard',10,2,3)],
  [('leafinsect',10,1,2),('cavecricket',8,1,3),('monarch',18,3,6),('morpho',14,2,4),('peacockeye',14,2,4),('swallowtail',14,2,4),('bumblebee',16,2,4),('woolcrawler',14,1,3),('ladybird',14,2,4)]),
 cap_forest=('Лес шляпок','Forest of Caps',(-.44,-.18),0x7A6A7E,'minecraft:mycelium','minecraft:tuff',('minecraft:podzol','minecraft:moss_block','spore_loam'),'amb_forest',
  [('giant_cap',1),('giant_fern',-12),('giant_twig',-6),('spores_carpet',2),('flora_spores',5),('dimple_shroom',-3),('plump_shroom',-3)],
  [('sporeant',30,2,5),('bloater',18,1,2),('moss_spider',14,1,3),('thornling',22,2,4),('sporewing',16,1,2),('lungbag',9,1,1),('ocular',9,1,1),('rotwalker',12,1,2),('mawcrawler',12,1,1),('widow',12,1,1)],
  [('barkbeetle',12,3,6),('cavecricket',12,1,3),('glowcrawler',18,1,3),('firefly',18,3,6),('glowsnail',14,1,3),('stagbeetle',12,1,1)]),
 amber_bog=('Янтарная топь','Amber Bog',(-.05,.46),0xA88A4E,'fern_turf','trilobite_stone',('tar_block','minecraft:mud','minecraft:packed_mud'),'amb_mire',
  [('giant_horsetail',1),('giant_fern',-6),('fern_tree',1),('flora_fern',6),('giant_shell',-15),('giant_pebble',-9)],
  [('bubble_spider',22,1,2),('bombardier',14,1,2),('waterscorpion',30,1,3),('arthropleura',14,1,1),('eurypterid',14,1,2),('mosquito',26,2,4),('leech',20,2,4),('bloodtick',18,2,4),('hydra',2,1,1),('pondspider',18,1,2),('mirelurk',12,1,2)],
  [('divingbeetle',22,1,3),('backswimmer',22,3,6),('meganeura',22,1,3),('waterstrider',14,1,3),('cicada',10,1,2),('dragonfly',10,1,2)]))
FLORA=dict(fern={'primeval_fern':9,'horsetail':8,'cycad_bloom':3,'dawn_lily':4,'minecraft:short_grass':12},formic={'formic_sprout':20,'sand_grass':6,'cycad_bloom':2},jade={'jade_reed':18,'mantis_orchid':6,'primeval_fern':4},scarlet={'scarlet_whip':18,'serpent_tongue':4,'formic_sprout':4},serpent={'sand_grass':18,'serpent_tongue':6},pollen={'pollen_grass':18,'moth_bell':7,'dawn_lily':5,'minecraft:pink_tulip':3})
REALMS=dict(anthill=('Глиняная крепость','The Clay Fortress','anthill_steppe'),garden=('Театр Крыльев','Theatre of Wings','pollen_meadow'),pagoda=('Стеклянный собор','The Glass Cathedral','jade_grove'),bed=('Литейная Сколопендры','Foundry of the Scolopendra','scarlet_litter'),pit=('Колодец Змей','The Serpent Stepwell','serpent_dunes'))
def go():
    G=['BLADE','DRY_BLADE','ROSE','DAISY','BELL','DANDELION','CAP','CLOVER','PEBBLE','LEAF','FERN','HORSETAIL','SHELL','TWIG','ACORN','DEW']
    for g in G:J(D+f'worldgen/configured_feature/giant_{g.lower()}.json',{'type':N('giant_'+g.lower()),'config':{}})
    for n,w in FLORA.items():
        J(D+f'worldgen/configured_feature/flora_{n}.json',{'type':'minecraft:random_patch','config':{'tries':60,'xz_spread':7,'y_spread':3,'feature':{'feature':{'type':'minecraft:simple_block','config':{'to_place':{'type':'minecraft:weighted_state_provider','entries':[{'data':{'Name':N(k)},'weight':v} for k,v in w.items()]}}},'placement':[{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:matching_blocks','blocks':'minecraft:air'}}]}}})
    pt=lambda t,h:dict(temperature=t,humidity=h,continentalness=0.,erosion=0.,depth=0.,weirdness=0.,offset=0.)
    J(D+'dimension/undergrowth.json',{'type':N('undergrowth'),'generator':{'type':'minecraft:noise','settings':N('undergrowth'),'biome_source':{'type':'minecraft:multi_noise','biomes':[{'biome':N(b),'parameters':pt(*v[2])} for b,v in LANDS.items()]}}})
    base=json.load(open(D+'worldgen/biome/moon_steppe.json'));q=lambda L:[dict(type=N(k),weight=w,minCount=a,maxCount=c) for k,w,a,c in L]
    for b,(ru,en,_,fog,turf,rock,mix,amb,fs,mon,cre) in LANDS.items():
        o=json.loads(json.dumps(base));o['effects'].update(fog_color=fog,sky_color=fog,ambient_sound=N(amb),grass_color=0x6E8A48,foliage_color=0x6E8A48,water_color=0x4E8A86,water_fog_color=0x1E3A38)
        o['features'][9]=[];o['features'][6]=[]
        for f,c in fs:n=f'grass_{b}_{f}';J(D+f'worldgen/placed_feature/{n}.json',{'feature':N(f),'placement':HM(c)});o['features'][9].append(N(n))
        o['features'][7]=[x for x in o['features'][7]]+[N('grass_amber_ore'),N('grass_glow_ore')]
        o['spawners']['monster']=q(mon);o['spawners']['creature']=q(cre);o['creature_spawn_probability']=.16;J(D+f'worldgen/biome/{b}.json',o)
    # amber and lamps in the walls of the tunnels
    hr=lambda a,b:[{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':a},'max_inclusive':{'absolute':b}}},{'type':'minecraft:biome'}]
    host=['minecraft:dirt','formic_rock','jade_rock','scarlet_rock','serpent_rock','pollen_rock','minecraft:tuff','trilobite_stone']
    for n,bk,sz,c in(('grass_amber_ore','amber_fossil',9,10),('grass_glow_ore','formic_lamp',6,8)):J(D+f'worldgen/configured_feature/{n}.json',{'type':'minecraft:ore','config':{'size':sz,'discard_chance_on_air_exposure':0.,'targets':[{'target':{'predicate_type':'minecraft:block_match','block':N(h)},'state':{'Name':N(bk)}} for h in host]}});J(D+f'worldgen/placed_feature/{n}.json',{'feature':N(n),'placement':[{'type':'minecraft:count','count':c}]+hr(-58,90)})
    # ground: hills like cushions, mole tunnels below
    add=lambda a,b:{'type':'minecraft:add','argument1':a,'argument2':b};mul=lambda a,b:{'type':'minecraft:mul','argument1':a,'argument2':b};nz=lambda n,xz,y=0.:{'type':'minecraft:noise','noise':'minecraft:'+n,'xz_scale':xz,'y_scale':y};fn=lambda t,a,**k:{'type':'minecraft:'+t,**({'argument1':a,'argument2':k['b']} if 'b' in k else {'argument':a})}
    ns=json.load(open(D+'worldgen/noise_settings/cinder_wilds.json'))
    hills={'type':'minecraft:flat_cache','argument':{'type':'minecraft:cache_2d','argument':add(mul(.30,nz('continentalness',2.4)),mul(.14,nz('erosion',5.)))}}
    dens=add(add({'type':'minecraft:y_clamped_gradient','from_y':-64,'from_value':2.4,'to_y':208,'to_value':-2.4},add(hills,0.10)),mul(.05,nz('jagged',.6,.9)))
    worm=lambda a,b,s,w:add(fn('max',fn('abs',nz(a,s,s*1.5)),b=fn('abs',nz(b,s,s*1.5))),-w)
    tun=fn('min',worm('spaghetti_3d_1','spaghetti_3d_2',.9,.10),b=worm('ridge','cave_layer',4.,.075)) if False else worm('spaghetti_3d_1','spaghetti_3d_2',.9,.10)
    final=fn('min',mul(.64,{'type':'minecraft:interpolated','argument':{'type':'minecraft:blend_density','argument':dens}}),b=mul(3.,{'type':'minecraft:interpolated','argument':tun}))
    ns['sea_level']=52;ns['default_fluid']={'Name':'minecraft:water','Properties':{'level':'0'}};ns['default_block']={'Name':N('trilobite_stone')};nr=ns['noise_router'];nr['final_density']={'type':'minecraft:squeeze','argument':final};nr['initial_density_without_jaggedness']=dens;nr['temperature']['xz_scale']=.10;nr['vegetation']['xz_scale']=.10
    cond=lambda t,r:{'type':'minecraft:condition','if_true':t,'then_run':r};blk=lambda n:{'type':'minecraft:block','result_state':{'Name':N(n),**({'Properties':{'snowy':'false'}} if n in('minecraft:mycelium','minecraft:podzol') else {})}};seq=lambda *r:{'type':'minecraft:sequence','sequence':list(r)};bio=lambda b:{'type':'minecraft:biome','biome_is':[N(b)]};dep=lambda o,s=False:{'type':'minecraft:stone_depth','add_surface_depth':s,'offset':o,'secondary_depth_range':0,'surface_type':'floor'}
    band=lambda a,b:{'type':'minecraft:noise_threshold','noise':'minecraft:surface','min_threshold':a,'max_threshold':b};wet={'type':'minecraft:water','offset':0,'surface_depth_multiplier':0,'add_stone_depth':False};top={'type':'minecraft:above_preliminary_surface'}
    ns['surface_rule']=seq(cond({'type':'minecraft:vertical_gradient','random_name':'minecraft:bedrock_floor','true_at_and_below':{'above_bottom':0},'false_at_and_above':{'above_bottom':5}},blk('minecraft:bedrock')),
        cond(top,cond(dep(0),cond({'type':'minecraft:not','invert':wet},blk('minecraft:mud')))),
        cond(top,cond(dep(0),seq(*[cond(band(lo,hi),seq(*[cond(bio(b),blk(v[6][i])) for b,v in LANDS.items()])) for i,(lo,hi) in enumerate(((.55,9.),(.28,.55),(-9.,-.60)))],*[cond(bio(b),blk(v[4])) for b,v in LANDS.items()]))),
        cond(top,cond(dep(3),seq(*[cond(bio(b),blk('minecraft:dirt' if 'turf' in v[4] or 'mycelium' in v[4] else v[5] if 'sand' not in v[4] else 'serpent_sand')) for b,v in LANDS.items()]))),
        cond({'type':'minecraft:y_above','anchor':{'absolute':8},'surface_depth_multiplier':3,'add_stone_depth':False},seq(*[cond(bio(b),blk(v[5])) for b,v in LANDS.items()])))
    J(D+'worldgen/noise_settings/undergrowth.json',ns)
    dt=json.load(open(D+'dimension_type/cinder_wilds.json'));dt.update(fixed_time=4600,ambient_light=.10,effects=N('undergrowth'),monster_spawn_light_level=15,monster_spawn_block_light_limit=9);J(D+'dimension_type/undergrowth.json',dt)
    # one kingdom to a land, far apart
    for n,(ru,en,b) in REALMS.items():
        J(D+f'tags/worldgen/biome/has_structure/{n}.json',{'values':[N(b)]});J(D+f'worldgen/structure/{n}.json',{'type':N('colossus'),'biomes':'#'+N(f'has_structure/{n}'),'step':'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none','shape':n})
    J(D+'worldgen/structure_set/realms.json',{'structures':[{'structure':N(n),'weight':1} for n in REALMS],'placement':{'type':'minecraft:random_spread','spacing':18,'separation':10,'salt':91300431}})
    J(D+'recipe/leaf_heart.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':[' M ','MVM',' R '],'key':{'M':'minecraft:moss_block','V':N('venom_heart'),'R':N('royal_chitin')},'result':{'id':N('leaf_heart'),'count':1}})
    a=np.asarray(Image.open(A+'textures/item/venom_heart.png').convert('RGBA')).astype(float);l=a[...,:3].max(-1)/255;K=np.array([[28,40,22],[54,84,40],[98,138,62],[158,190,98],[226,232,166.]]);z=np.stack([np.interp(l,np.linspace(0,1,5),K[:,i]) for i in range(3)],-1);Image.fromarray(np.dstack([z,a[...,3]]).clip(0,255).astype(np.uint8)).save(A+'textures/item/leaf_heart.png');J(A+'items/leaf_heart.json',{'model':{'type':'minecraft:model','model':N('item/leaf_heart')}});J(A+'models/item/leaf_heart.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/leaf_heart')}})
    J(A+'blockstates/portal.json',{'variants':{f'axis={x}':{'model':N(f'block/portal_{x}')} for x in 'xz'}})
    for i,l in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{l}.json';o=json.load(open(p,encoding='utf8'))
        for b,v in LANDS.items():o[f'biome.{M}.{b}']=v[i]
        o[f'item.{M}.leaf_heart']=('Травяное сердце','Heart of Grass')[i];o[f'item.{M}.leaf_heart.tip']=('Нажми на рамку из паутинного камня: ты станешь ростом с муравья','Use on a web frame: you will be as tall as an ant')[i];o[f'message.{M}.leaf_frame']=('Рама проросла. Трава смыкается над головой.','The frame has sprouted. The grass closes overhead.')[i]
        for n,v in REALMS.items():o[f'structure.{M}.{n}']=v[i]
        json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=0)
    loot();sky()
def loot():
    """What the kingdoms pay: the common purse of a throne room, and what grows only there."""
    src=json.load(open(D+'loot_table/chests/throne.json'))
    own=dict(anthill=[('queen_amber',9,1,2),('formic_helmet',2,1,1),('formic_chestplate',1,1,1),('formic_leggings',2,1,1),('formic_boots',2,1,1),('royal_jelly_block',5,1,3),('amber_fossil',6,1,3)],garden=[('moth_silk',9,2,4),('lunamoth_helmet',2,1,1),('lunamoth_chestplate',1,1,1),('lunamoth_leggings',2,1,1),('lunamoth_boots',2,1,1),('wing_silk',6,2,6),('wing_eye',4,1,2)],
        pagoda=[('mantis_blade',9,1,2),('mantid_helmet',2,1,1),('mantid_chestplate',1,1,1),('mantid_leggings',2,1,1),('mantid_boots',2,1,1),('jade_lamp',4,2,4)],bed=[('scolo_plate',9,1,3),('scolo_helmet',2,1,1),('scolo_chestplate',1,1,1),('scolo_leggings',2,1,1),('scolo_boots',2,1,1),('scolo_shell',5,2,5)],pit=[('serpent_scale',9,1,3),('serpentine_helmet',2,1,1),('serpentine_chestplate',1,1,1),('serpentine_leggings',2,1,1),('serpentine_boots',2,1,1),('snake_skin',5,2,6)])
    for n,L in own.items():
        o=json.loads(json.dumps(src));o['pools'].append({'rolls':{'type':'minecraft:uniform','min':2,'max':3},'entries':[{'type':'minecraft:item','name':N(k),'weight':w,**({} if c==1==a else {'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':c}}]})} for k,w,a,c in L]});J(D+f'loot_table/chests/realm_{n}.json',o)
def sky():
    H,W=1024,2048;v,u=np.mgrid[0:H,0:W].astype(np.float32);el=90-v/(H-1)*115;sx,sy=1330,250
    L=lambda a,b,t:np.asarray(a,np.float32)*(1-t[...,None])+np.asarray(b,np.float32)*t[...,None]
    c=L((204,212,164),(150,186,150),np.clip(el/60,0,1));d=np.hypot((u-sx)*np.cos(np.radians(np.clip(el,0,80))),v-sy);c=c+np.exp(-d/150)[...,None]*np.array([70,60,26],np.float32)+np.exp(-d/34)[...,None]*np.array([60,60,46],np.float32)
    r=np.random.default_rng(12);y0=int(90/115*H);img=np.clip(c,0,255).astype(np.uint8)
    def blade(im,x,h,w,lean,col):
        t=np.linspace(0,1,40);y=y0+60-h*np.sin(t*1.75)/np.sin(1.571);xx=x+lean*t**2.2;ww=w*(1-t)**.6;P=np.concatenate([np.stack([xx-ww,y],1),np.stack([xx+ww,y],1)[::-1]]).astype(np.float32)
        for o in(-W,0,W):cv2.fillPoly(im,[np.int32((P+[o,0])*8)],col,cv2.LINE_AA,3);cv2.polylines(im,[np.int32((np.stack([xx,y],1)+[o,0])*8)],False,tuple(int(min(255,q*1.13)) for q in col),1,cv2.LINE_AA,3)
    haze=np.array([176,192,138.]);near=np.array([92,124,66.])
    for k,(n,hh,w) in enumerate(((260,200,3.4),(200,290,5.),(130,390,8.),(54,500,13))):
        f=k/3;col=haze*(1-f)*.94+near*f+0
        for _ in range(n):blade(img,r.uniform(0,W),hh*r.uniform(.55,1.1),w*r.uniform(.6,1.2),r.uniform(-1,1)*hh*.5,tuple(int(np.clip(q*r.uniform(.92,1.08),0,255)) for q in col))
        img=cv2.GaussianBlur(img,(0,0),(3.2,2.2,1.6,2.4)[k]) if k<3 else img
        glow=np.exp(-d/(300-k*40))[...,None]*np.array([46,42,16],np.float32)*(1-f*.4);img=np.clip(img+glow,0,255).astype(np.uint8)
    # shafts of light
    ray=np.zeros((H,W),np.float32)
    for _ in range(26):a=r.uniform(.2,2.9);w=r.uniform(.006,.03);P=np.array([[sx,sy],[sx+1700*np.cos(a-w),sy+1700*np.sin(a-w)],[sx+1700*np.cos(a+w),sy+1700*np.sin(a+w)]]);cv2.fillPoly(ray,[np.int32(P)],float(r.uniform(.4,1)))
    ray=cv2.GaussianBlur(ray,(0,0),9)*np.exp(-d/620);out=img+ray[...,None]*np.array([64,58,30],np.float32);out=out*np.clip(1-np.clip(-el/25,0,1)*.5,0,1)[...,None]
    os.makedirs(A+'textures/environment',exist_ok=True);out=out.clip(0,255).astype(np.uint8);out[:,:24]=(out[:,:24]*np.linspace(.5,1,24)[None,:,None]+out[:,-24:][:,::-1]*np.linspace(.5,0,24)[None,:,None]).astype(np.uint8);out[:,-24:]=(out[:,-24:]*np.linspace(1,.5,24)[None,:,None]+out[:,:24][:,::-1]*np.linspace(0,.5,24)[None,:,None]).astype(np.uint8);Image.fromarray(out).save(A+'textures/environment/grass_sky.png')
    m=np.zeros((512,1024),np.float32)
    for _ in range(700):cv2.circle(m,(int(r.integers(0,1024)),int(r.uniform(20,440))),int(r.integers(1,3)),float(r.uniform(.2,.8)),-1,cv2.LINE_AA)
    m=cv2.GaussianBlur(m,(0,0),.8)+cv2.GaussianBlur(m,(0,0),4)*.6;Image.fromarray(np.dstack([np.full(m.shape,250),np.full(m.shape,242),np.full(m.shape,190),np.clip(m,0,1)*150]).astype(np.uint8)).save(A+'textures/environment/grass_motes.png')
if __name__=='__main__':go()
