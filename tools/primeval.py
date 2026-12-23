"""1.2: six lands of the ordinary world as they were before anything had bones. Vanilla parameters: mixin/VanillaBiomeParametersMixin.java"""
import json,os
from dusk import D,A,M,N,J,HM
from marvel import C,place
S=lambda L:[dict(type=N(k),weight=w,minCount=a,maxCount=c) for k,w,a,c in L]
RSD='/home/claude/ref/mc-data-json/data/minecraft/worldgen/biome/'
TREES=('trees_','patch_melon','patch_pumpkin','patch_cactus','flower_warm','patch_grass_badlands','kelp','patch_dead')
Q=dict( # source, ru, en, fog, water, grass, growth (feature:how often), flora, marvels, how, monsters, creatures
 fern_lowland=('sparse_jungle','Папоротниковая низина','Fern Lowland',0xB4CDB6,0x3E8A78,0x6F9A4C,'fern_tree:5 flora_fern:5 giant_fern:-5 giant_horsetail:-9',{'primeval_fern':14,'minecraft:fern':10,'minecraft:short_grass':8,'horsetail':4,'cycad_bloom':3,'dawn_lily':2},'drift:3 tree:22 log:34 stump:50 roots:36 boulder:20 pool:40','top',
  [('centipede',20,1,2),('azure_pede',18,1,2),('leaf_mantis',14,1,1),('bullet_ant',22,2,4),('arthropleura',8,1,1),('bark_spider',14,1,2),('mosquito',12,1,3),('zebra_spider',10,1,2)],[('meganeura',14,1,3),('tree_python',10,1,1),('leafcutter_ant',18,3,6),('morpho',10,2,4),('stickbug',8,1,2),('leafinsect',8,1,2)]),
 horsetail_marsh=('swamp','Хвощовые топи','Horsetail Marsh',0xA9BDA2,0x55745A,0x7C8F50,'giant_horsetail:1 flora_fern:3',{'horsetail':18,'primeval_fern':6,'minecraft:short_grass':8,'dawn_lily':4},'drift:4 tar:26 pool:9 sundew:40 pitcher:50 roots:30 log:44','top',
  [('waterscorpion',26,1,3),('bubble_spider',22,1,2),('eurypterid',14,1,2),('mosquito',24,2,4),('leech',18,1,3),('bloodtick',14,1,3),('twohead_snake',8,1,1),('pondspider',18,1,2)],[('meganeura',20,1,3),('divingbeetle',18,1,3),('backswimmer',18,2,5),('waterstrider',14,2,4),('dragonfly',10,1,2)]),
 tar_flats=('savanna','Смоляные равнины','Tar Flats',0xC9BC9E,0x4A4A3C,0x9A8E58,'flora_formic:3',{'sand_grass':16,'formic_sprout':8,'minecraft:short_grass':8,'minecraft:dead_bush':3},'drift:4 tar:7 ribs:26 spine:44 skull:70 hoodoo:40 boulder:18 log:60','top',
  [('termite',24,2,5),('antlion',16,1,2),('spade_spider',14,1,1),('velvet_spider',16,1,2),('bombardier',16,1,2),('stinger',12,1,1),('bone_snake',8,1,1),('twohead_snake',10,1,1)],[('honeypot_ant',14,2,3),('dungbeetle',14,1,2),('locust',14,3,6),('bonesteed',4,1,2),('longhorn',8,1,1)]),
 fungus_wood=('old_growth_pine_taiga','Грибной лес','Fungus Wood',0xB9B2B4,0x5A6E78,0x7A8A58,'dimple_shroom:-2 plump_shroom:-2 toxic_shroom:-3 giant_cap:-3 spores_carpet:2 flora_spores:3',{'glow_sprouts':6,'minecraft:brown_mushroom':8,'minecraft:red_mushroom':6,'primeval_fern':8,'minecraft:fern':8},'drift:4 stump:24 log:30 tubes:44 boulder:14 roots:40','top',
  [('sporeant',20,2,4),('bark_spider',14,1,1),('moss_spider',14,1,2),('tail_spider',14,1,1),('thornling',16,1,3),('harvester',8,1,1),('sporewing',8,1,1)],[('harvestman',14,1,2),('glowsnail',14,1,3),('barkbeetle',16,3,6),('stagbeetle',10,1,1),('glowcrawler',10,1,2)]),
 bone_steppe=('desert','Костяная степь','Bone Steppe',0xD9CFB6,0x6A8C8A,0xB0A06A,'flora_bone:3 bone_tree:-6',{'bone_stalk':10,'sand_grass':14,'minecraft:dead_bush':6},'drift:5 ribs:9 spine:15 skull:34 tusks:40 claw:44 boulder:20 funnel:60','top',
  [('bone_snake',18,1,2),('bone_mantis',10,1,1),('sixeye_spider',18,1,2),('karakurt',18,1,2),('antlion',14,1,2),('bone_spider',14,1,2),('ribcrawler',8,1,1),('scarab',14,2,4)],[('sidewinder',12,1,1),('fogbeetle',14,2,4),('bonesteed',10,1,3),('locust',10,2,5)]),
 trilobite_reef=('lukewarm_ocean','Риф трилобитов','Trilobite Reef',0xB7D2D6,0x38B0A8,0x7C9A6A,'',{},'tubes:7 boulder:9 arch:20 spine:40 ribs:50 eggs:30','floor',
  [('mantisshrimp',20,1,2),('seaspider',20,1,2),('eurypterid',14,1,2),('waterscorpion',10,1,2)],[]))
def go():
    for b,(src,ru,en,fog,water,grass,grow,flora,mv,how,mon,cre) in Q.items():
        o=json.load(open(RSD+src+'.json'));e=o['effects'];e.update(fog_color=fog,water_color=water,water_fog_color=((water>>2)&0x3F3F3F),grass_color=grass,foliage_color=grass);e.pop('grass_color_modifier',None);F=o['features']
        while len(F)<11:F.append([])
        F[9]=[x for x in F[9] if not any(q in x for q in TREES)]
        if how!='floor':F[0]=[N('turf')]+F[0]
        if flora:
            J(D+f'worldgen/configured_feature/flora_{b}.json',{'type':'minecraft:random_patch','config':{'tries':56,'xz_spread':7,'y_spread':3,'feature':{'feature':{'type':'minecraft:simple_block','config':{'to_place':{'type':'minecraft:weighted_state_provider','entries':[{'data':{'Name':N(k)},'weight':w} for k,w in flora.items()]}}},'placement':[{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:matching_blocks','blocks':'minecraft:air'}}]}}})
            J(D+f'worldgen/placed_feature/flora_{b}.json',{'feature':N(f'flora_{b}'),'placement':HM(5)});F[9].append(N(f'flora_{b}'))
        for t,c in C(grow):J(D+f'worldgen/placed_feature/old_{b}_{t}.json',{'feature':N(t),'placement':HM(c)});F[9].append(N(f'old_{b}_{t}'))
        for t,c in C(mv):
            J(D+f'worldgen/configured_feature/marvel_{t}.json',{'type':N('marvel_'+t),'config':{}});J(D+f'worldgen/placed_feature/marvel_{b}_{t}.json',{'feature':N('marvel_'+t),'placement':place(c or 20,how)});F[4].append(N(f'marvel_{b}_{t}'))
        o['spawners']['monster']=S(mon)+[x for x in o['spawners']['monster'] if x['type'] in('minecraft:zombie','minecraft:skeleton','minecraft:creeper','minecraft:enderman','minecraft:slime','minecraft:drowned')]
        o['spawners']['creature']=S(cre)+[x for x in o['spawners'].get('creature',[]) if x['type'] in('minecraft:frog','minecraft:rabbit','minecraft:fox','minecraft:horse')];J(D+f'worldgen/biome/{b}.json',o)
    T=dict(is_overworld=list(Q),is_ocean=['trilobite_reef'],is_jungle=['fern_lowland'],is_savanna=['tar_flats'],is_taiga=['fungus_wood'],stronghold_biased_to=['fern_lowland','fungus_wood','tar_flats'],has_closer_water_fog=['horsetail_marsh'])
    for t,L in T.items():
        p=D.replace(M,'minecraft')+f'tags/worldgen/biome/{t}.json';o=json.load(open(p)) if os.path.exists(p) else {'replace':False,'values':[]};o['values']=sorted(set(o['values'])|{N(b) for b in L});J(p,o)
    for i,l in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{l}.json';o=json.load(open(p,encoding='utf8'))
        for b,v in Q.items():o[f'biome.{M}.{b}']=v[1+i]
        json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=0)
    # the wild halls may stand here too
    for n,L in dict(mastaba=['tar_flats','bone_steppe'],hamlet=['fern_lowland','tar_flats']).items():
        p=D+f'tags/worldgen/biome/has_structure/{n}.json';o=json.load(open(p));o['values']=sorted(set(o['values'])|{N(b) for b in L});J(p,o)
    depths()
def depths():
    """A pack one may switch on when a world is made: sixty four more blocks of stone below."""
    import shutil;P='/home/claude/work/mod/src/main/resources/resourcepacks/depths/';shutil.rmtree(P,ignore_errors=True);V='/home/claude/ref/mc-data-json/data/minecraft/'
    J(P+'pack.mcmeta',{'pack':{'pack_format':61,'description':{'translate':f'pack.{M}.depths.tip'}}})
    d=json.load(open(V+'dimension_type/overworld.json'));d.update(min_y=-128,height=448,logical_height=448);J(P+'data/minecraft/dimension_type/overworld.json',d)
    s=json.load(open(V+'worldgen/noise_settings/overworld.json'));s['noise'].update(min_y=-128,height=448)
    def low(o):
        if isinstance(o,dict):
            if o.get('type')=='minecraft:y_clamped_gradient' and o.get('from_y')==-64 and o.get('to_y')==-40:o.update(from_y=-128,to_y=-104)
            [low(v) for v in o.values()]
        elif isinstance(o,list):[low(v) for v in o]
    low(s['noise_router']);J(P+'data/minecraft/worldgen/noise_settings/overworld.json',s)
    # what one goes there for: the veins of the deep, thicker than above
    tg=lambda b:[{'target':{'predicate_type':'minecraft:tag_match','tag':'minecraft:deepslate_ore_replaceables'},'state':{'Name':N(b)}}];K=[]
    for n,b,sz,c in(('gold','minecraft:deepslate_gold_ore',9,8),('diamond','minecraft:deepslate_diamond_ore',7,5),('arachnite','deepslate_arachnite_ore',8,6),('amber','amber_fossil',14,5),('jelly','royal_jelly_block',12,2),('marrow','marrow_block',26,3)):
        J(D+f'worldgen/configured_feature/depth_{n}.json',{'type':'minecraft:ore','config':{'size':sz,'discard_chance_on_air_exposure':0.,'targets':tg(b)}});K.append(n)
        J(D+f'worldgen/placed_feature/depth_{n}.json',{'feature':N(f'depth_{n}'),'placement':[{'type':'minecraft:count','count':c},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':-124},'max_inclusive':{'absolute':-66}}},{'type':'minecraft:biome'}]})
if __name__=='__main__':go()
