"""1.0: which great things grow, lie or stand in which land. Shapes: world/Marvel.java, stuff: world/Wonders.java."""
import json,re
from dusk import D,N,J
C=lambda s:[(q.split(':')[0],int(q.split(':')[1]) if ':' in q else None) for q in s.split()]
B=lambda *k:'BiomeSelectors.includeByKey('+', '.join('BiomeKeys.'+q for q in k)+')'
G=dict( # vanilla lands: selector, surface, chance (one in so many chunks for each kind), kinds. What belongs there is common, what one remembers is rare
 plains=(B('PLAINS','SUNFLOWER_PLAINS','MEADOW'),'top',170,'drift:4 boulder:22 pool:55 grove:26 tree:120 ribs'),
 forest=(B('FOREST','BIRCH_FOREST','OLD_GROWTH_BIRCH_FOREST','WINDSWEPT_FOREST'),'top',120,'drift:4 boulder:18 pool:50 tree:26 stump:90 log:70 roots'),
 blossom=(B('FLOWER_FOREST','CHERRY_GROVE'),'top',120,'drift:3 boulder:24 pool:40 tree:34 rafflesia'),
 dark=(B('DARK_FOREST','PALE_GARDEN'),'top',90,'drift:4 boulder:22 tree:22 roots:50 log cocoons'),
 taiga=(B('TAIGA','OLD_GROWTH_PINE_TAIGA','OLD_GROWTH_SPRUCE_TAIGA','SNOWY_TAIGA'),'top',110,'drift:4 boulder:9 pool:50 tree:30 log:60 stump'),
 jungle=(B('JUNGLE','SPARSE_JUNGLE','BAMBOO_JUNGLE'),'top',80,'drift:3 boulder:26 pool:40 tree:22 pitcher flytrap rafflesia'),
 swamp=(B('SWAMP','MANGROVE_SWAMP'),'top',70,'drift:4 tar pitcher sundew roots:36'),
 desert=(B('DESERT'),'top',130,'drift:6 hoodoo:48 boulder:34 arch:90 funnel:60 chimney spine'),
 mesa=(B('BADLANDS','ERODED_BADLANDS','WOODED_BADLANDS'),'top',110,'hoodoo:22 arch:40 boulder:36 spine'),
 savanna=(B('SAVANNA','SAVANNA_PLATEAU','WINDSWEPT_SAVANNA'),'top',130,'drift:4 boulder:16 grove:28 chimney:30 ribs'),
 snow=(B('SNOWY_PLAINS','ICE_SPIKES','GROVE','SNOWY_SLOPES','FROZEN_PEAKS','JAGGED_PEAKS'),'top',110,'drift:6 boulder:16 crystals:70 tusks'),
 stone=(B('WINDSWEPT_HILLS','WINDSWEPT_GRAVELLY_HILLS','STONY_PEAKS','STONY_SHORE'),'top',80,'boulder:8 hoodoo:40 arch:60 crystals'),
 caps=(B('MUSHROOM_FIELDS'),'top',60,'boulder:20 stump tubes'),
 shore=(B('BEACH','SNOWY_BEACH'),'top',130,'boulder:20 arch:90 ribs'),
 sea=('BiomeSelectors.tag(BiomeTags.IS_OCEAN)','floor',130,'boulder:16 tubes:30 arch:60 ribs spine'),
 waste=(B('NETHER_WASTES'),'layers',90,'hoodoo:50 ribs'),fungus=(B('CRIMSON_FOREST','WARPED_FOREST'),'layers',80,'roots tubes'),soul=(B('SOUL_SAND_VALLEY'),'layers',70,'ribs spine'),basalt=(B('BASALT_DELTAS'),'layers',80,'hoodoo'),
 end=(B('END_HIGHLANDS','END_MIDLANDS','END_BARRENS'),'top',90,'crystals:46 hoodoo:60 arch tree'))
O=dict(blade_sea='drift:2 boulder:16 pool:30 stump:60 roots:50',anthill_steppe='drift:3 boulder:20 chimney:18 funnel:36 hoodoo:44',jade_grove='drift:2 boulder:14 pool:24 pitcher:50 flytrap:70',scarlet_litter='drift:2 boulder:20 log:26 stump:44 grove:9',serpent_dunes='drift:4 hoodoo:20 arch:40 funnel:50 ribs:90',pollen_meadow='drift:2 pool:24 boulder:26 rafflesia:44 grove:8',cap_forest='drift:3 boulder:18 stump:36 log:36',amber_bog='drift:3 tar:20 pool:18 roots:36 tree:26',
 webbed_forest='drift:3 tree:18 boulder:22 roots:36 cocoons:50',web_hollows='drift:3 boulder:16 arch:36 cocoons:40',bone_fields='drift:4 boulder:22 ribs:24 spine:36 grove:14',venom_marsh='drift:3 pool:12 tar:30 roots:36 pitcher:44',crystal_depths='drift:3 crystals:12 boulder:18 arch:44',crystal_web='drift:3 crystals:16 boulder:20 grove:12',ash_barrens='drift:4 boulder:14 hoodoo:18 arch:44',smoulder_canopy='drift:3 tree:18 boulder:20 stump:40',blood_garden='drift:2 grove:8 pool:36 rafflesia:36 flytrap:50',
 rot_thicket='drift:3 grove:7 roots:20 pool:30 stump:44',shard_heath='drift:3 crystals:16 boulder:14 hoodoo:36',frozen_silk='drift:3 boulder:14 crystals:26 grove:9 tusks:60',amber_combs='drift:3 boulder:18 eggs:36 chimney:44',sunken_graves='drift:3 boulder:16 grove:10 roots:30',moon_steppe='drift:3 boulder:12 hoodoo:26 arch:40',night_orchard='drift:2 grove:5 pool:26 tree:24',rust_canyons='drift:4 hoodoo:14 arch:24 boulder:18',spore_lowlands='drift:3 grove:9 tubes:30 stump:44',ember_nest='hoodoo:40')
def place(ch,how):
    h={'type':'minecraft:heightmap','heightmap':'OCEAN_FLOOR_WG' if how=='floor' else 'WORLD_SURFACE_WG'}
    if how=='layers':return[{'type':'minecraft:rarity_filter','chance':max(1,ch//3)},{'type':'minecraft:count_on_every_layer','count':1},{'type':'minecraft:biome'}]
    return[{'type':'minecraft:rarity_filter','chance':ch},{'type':'minecraft:in_square'},h,{'type':'minecraft:biome'}]
def go():
    import glob,os
    for f in glob.glob(D+'worldgen/placed_feature/marvel_*.json'):os.remove(f)
    types={'boulder','pool','hoodoo','grove','drift','crystals','tubes','cocoons','tar','eggs','chimney','ribs','roots','arch','tree','stump','log'}|{t for v in G.values() for t,_ in C(v[3])}|{t for v in O.values() for t,_ in C(v)}
    for t in types:J(D+f'worldgen/configured_feature/marvel_{t}.json',{'type':N('marvel_'+t),'config':{}})
    L=[]
    for g,(sel,how,ch,kinds) in G.items():
        L.append('		marvels(%s, "%s", "%s");'%(sel,g,' '.join(t for t,_ in C(kinds))))
        for t,c in C(kinds):J(D+f'worldgen/placed_feature/marvel_{g}_{t}.json',{'feature':N('marvel_'+t),'placement':place(c or ch,how)})
    for b,kinds in O.items():
        p=D+f'worldgen/biome/{b}.json';o=json.load(open(p));F=o['features']
        while len(F)<5:F.append([])
        F[4]=[q for q in F[4] if ':marvel_' not in q]
        for t,c in C(kinds):J(D+f'worldgen/placed_feature/marvel_{b}_{t}.json',{'feature':N('marvel_'+t),'placement':place(c or 20,'layers' if b=='ember_nest' else 'top')});F[4].append(N(f'marvel_{b}_{t}'))
        json.dump(o,open(p,'w'))
    w='/home/claude/work/mod/src/main/java/dev/center/arachnophobia/world/WorldGen.java';s=open(w).read();s=re.sub(r'(// marvels of the ordinary lands\n).*?(\t\t// end of marvels)',lambda m:m[1]+'\n'.join(L)+'\n'+m[2],s,flags=re.S);open(w,'w').write(s);print(len(types),'marvels in',len(G)+len(O),'lands')
if __name__=='__main__':go()
