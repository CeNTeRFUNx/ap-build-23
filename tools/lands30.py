"""3.0: the places and the plants of the new worlds: structures, sets, biomes they stand in, placements. After worlds30.py."""
import json,os
exec(open('/home/claude/work/v3/worlds30.py').read().split("biome('slate_deep'")[0])
T=lambda n:N+'has_structure/'+n
def rd(p):return json.load(open(p))
def place(n,biomes,y=None):
    o={"type":N+"colossus","biomes":"#"+T(n),"step":"top_layer_modification","spawn_overrides":{"monster":{"bounding_box":"piece","spawns":[]}},"terrain_adaptation":"none","shape":n}
    if y is not None:o["y"]=y
    w(D+f'worldgen/structure/{n}.json',o);w(D+f'tags/worldgen/biome/has_structure/{n}.json',{"values":biomes})
def sset(n,l,sp,se,salt,**k):w(D+f'worldgen/structure_set/{n}.json',{"structures":[{"structure":N+a,"weight":b} for a,b in l],"placement":{"type":"minecraft:random_spread","spacing":sp,"separation":se,"salt":salt,**k}})
m=lambda s:['minecraft:'+x for x in s.split()];o_=lambda s:[N+x for x in s.split()]
place('court_kingdom',m('plains sunflower_plains meadow forest flower_forest birch_forest old_growth_birch_forest savanna taiga snowy_plains cherry_grove snowy_taiga savanna_plateau dark_forest')+o_('pollen_meadow jade_grove moon_steppe fern_lowland webbed_forest scarlet_litter'))
place('court_titan',m('plains meadow forest dark_forest taiga old_growth_pine_taiga old_growth_spruce_taiga windswept_hills windswept_forest savanna birch_forest cherry_grove snowy_taiga swamp')+o_('jade_grove cap_forest fungus_wood fern_lowland'))
place('court_eden',["#minecraft:is_overworld"],392);place('court_atlantis',m('deep_ocean deep_cold_ocean deep_lukewarm_ocean ocean lukewarm_ocean cold_ocean warm_ocean deep_frozen_ocean'))
place('court_voidnest',m('end_highlands end_midlands end_barrens small_end_islands')+o_('crystal_web husk_shores nacre_reef void_orchard silent_molt star_hive'),96)
place('court_hang',rd(D+'tags/worldgen/biome/has_structure/cathedral.json')['values'],84)
sset('kingdoms',[('court_kingdom',3),('court_titan',2)],32,14,70130301);sset('atlantis',[('court_atlantis',1)],20,8,70130302);sset('mother_nest',[('court_voidnest',1)],46,20,70130303);sset('hanging_towns',[('court_hang',1)],22,9,70130304)
sset('sky_courts',[('court_heaven',1),('court_eden',1)],36,15,91300729)
p=D+'worldgen/structure_set/hamlets.json';s=rd(p);s['placement']['exclusion_zone']={"other_set":N+"kingdoms","chunk_count":10};w(p,s)
p=D+'worldgen/structure/court_hell.json';s=rd(p);s['y']=-72;w(p,s)
p=D+'tags/worldgen/structure/feared.json';s=rd(p)
if N+'court_voidnest' not in s['values']:s['values'].append(N+'court_voidnest');w(p,s)
H="heightmap";surf={"type":"minecraft:heightmap","heightmap":"MOTION_BLOCKING_NO_LEAVES"};ground={"type":"minecraft:heightmap","heightmap":"WORLD_SURFACE_WG"}
import re
src=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/world/Greens.java').read()
for t,c in set(re.findall(r'Groves\.Type\.(\w+), (\d+)\)',src)):
    n='grove_'+t.lower();w(D+f'worldgen/configured_feature/{n}.json',{"type":N+n,"config":{}})
    w(D+f'worldgen/placed_feature/{n}_{c}.json',{"feature":N+n,"placement":[*([{"type":"minecraft:rarity_filter","chance":int(c)}] if int(c)>1 else []),{"type":"minecraft:count_on_every_layer","count":1},{"type":"minecraft:biome"}] if t.startswith("HELL") else [*([{"type":"minecraft:rarity_filter","chance":int(c)}] if int(c)>1 else []),{"type":"minecraft:in_square"},ground if t in('SKY_ISLE','ROCK_ARCH','ROCK_SPIRE','BOULDERS') else surf,{"type":"minecraft:biome"}]})
biome('sunless_deep',0x02060c,0x0a2038,{"type":"minecraft:white_ash"},.0006,'minecraft:ambient.underwater.loop',[('minecraft:drowned',6,1,1),('abyssal',6,1,1)],temp=.5)
q=rd(D+'worldgen/biome/sunless_deep.json');q['spawners'].update(monster=spawn([('minecraft:drowned',6,1,1),('seaspider',6,1,2)]),creature=spawn([('isopod',10,1,3)]),water_creature=spawn([('giant_squid',8,1,1),('sperm_whale',3,1,1),('anglerfish',16,1,2),('jellyfish',18,2,4),('abyssal',4,1,1)]),underground_water_creature=spawn([('minecraft:glow_squid',14,2,4)]));q['effects']['water_fog_color']=0x020812;w(D+'worldgen/biome/sunless_deep.json',q)
def lang(d):
    for i,f in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{f}.json';l=json.load(open(p,encoding='utf8'));l.update({k:v[i] for k,v in d.items()});json.dump(l,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
lang({'feud.arachnophobia_nightmare':('Земля дрожит: %s и %s сошлись неподалёку','The ground shakes: %s and %s have met nearby'),'sail.arachnophobia_nightmare.shark':('Шум корабля разбудил Мегалодона. Он идёт за кормой','The noise of the ship has woken the Megalodon. It follows the stern'),'sail.arachnophobia_nightmare.kraken':('Кракен схватил киль и тянет корабль вниз. Бей его, чтобы отпустил','The Kraken has the keel and pulls the ship down. Strike it to make it let go'),'sail.arachnophobia_nightmare.free':('Корабль свободен','The ship is free'),'biome.arachnophobia_nightmare.sunless_deep':('Бессветная глубь','Sunless Deep')})
