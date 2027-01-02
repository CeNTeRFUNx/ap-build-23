"""3.1: three lands of the Nether, two towns of the deep. After lands30.py."""
import json,copy
exec(open('/home/claude/work/v3/worlds30.py').read().split("biome('slate_deep'")[0])
rd=lambda p:json.load(open(p,encoding='utf8'))
T=rd(D+'worldgen/biome/pyre_hive.json')
def hell(n,fog,amb,part,pp,flora,mobs,animals,ru,en):
    b=copy.deepcopy(T);e=b['effects'];e.update(fog_color=fog,sky_color=fog,ambient_sound=amb);e['particle']={"options":{"type":"minecraft:"+part},"probability":pp}
    b['features'][4]=[];b['features'][6]=[];b['features'][9]=["minecraft:spring_lava",N+'flora_'+n]
    if n!='glass_waste':b['features'][7]=[x for x in b['features'][7] if 'patch_fire' not in x]
    b['spawners']['monster']=spawn(mobs);b['spawners']['creature']=spawn(animals);w(D+f'worldgen/biome/{n}.json',b)
    w(D+f'worldgen/configured_feature/flora_{n}.json',{"type":"minecraft:random_patch","config":{"tries":64,"xz_spread":7,"y_spread":3,"feature":{"feature":{"type":"minecraft:simple_block","config":{"to_place":{"type":"minecraft:weighted_state_provider","entries":[{"data":{"Name":k if ':' in k else N+k},"weight":v} for k,v in flora.items()]}}},"placement":[{"type":"minecraft:block_predicate_filter","predicate":{"type":"minecraft:matching_blocks","blocks":"minecraft:air"}}]}}})
    w(D+f'worldgen/placed_feature/flora_{n}.json',{"feature":N+'flora_'+n,"placement":[{"type":"minecraft:count_on_every_layer","count":3},{"type":"minecraft:biome"}]})
    p=R+'data/minecraft/tags/worldgen/biome/is_nether.json';t=rd(p)
    if N+n not in t['values']:t['values'].append(N+n);w(p,t)
    for f,v in(('ru_ru',ru),('en_us',en)):
        p=A+f'lang/{f}.json';l=rd(p);l['biome.arachnophobia_nightmare.'+n]=v;json.dump(l,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
M='minecraft:'
hell('gilded_hollow',0x4a3208,M+'ambient.nether_wastes.loop','wax_on',.0008,{'ember_bloom':10,M+'crimson_roots':8,'pyre_thorn':5,'iron_thorn':4},[(M+'piglin',30,2,4),(M+'piglin_brute',4,1,1),(M+'magma_cube',10,1,3),('imp',10,2,3),('fireant',12,2,4)],[(M+'hoglin',16,2,3),('embertort',12,1,2),('emberwing',12,2,4)],'Золотая ложбина','Gilded Hollow')
hell('ghost_fen',0x0c3a3c,M+'ambient.soul_sand_valley.loop','soul',.006,{M+'warped_roots':12,'bone_stalk':10,'grave_grass':10,M+'nether_sprouts':8,'ghost_lily' if 'ghost_lily' in os.listdir(A+'items') else 'grave_fern':4},[('wraith',16,1,2),('bonehound',14,2,3),(M+'skeleton',14,2,3),('ghost_spider',12,1,2),(M+'ghast',6,1,1),('graveguard',8,1,1)],[('soulmoth',16,2,4),(M+'strider',10,1,2)],'Призрачная топь','Ghost Fen')
hell('glass_waste',0x5a1408,M+'ambient.basalt_deltas.loop','ash',.03,{'pyre_thorn':10,'ember_bloom':8,M+'fire':5,'ember_moss':8},[('magmaroach',20,2,3),('slaggolem',8,1,1),('hellhound',18,2,4),(M+'blaze',12,1,2),('ashknight',8,1,1),('lava_spider',12,1,2)],[('emberwing',14,2,4),('spikecrawler',12,1,2)],'Стеклянная пустошь','Glass Waste')
def place(n,biomes):
    w(D+f'worldgen/structure/{n}.json',{"type":N+"colossus","biomes":"#"+N+'has_structure/'+n,"step":"top_layer_modification","spawn_overrides":{"monster":{"bounding_box":"piece","spawns":[]}},"terrain_adaptation":"none","shape":n});w(D+f'tags/worldgen/biome/has_structure/{n}.json',{"values":biomes})
o=['minecraft:'+x for x in 'deep_ocean deep_cold_ocean deep_lukewarm_ocean ocean lukewarm_ocean cold_ocean warm_ocean'.split()]
place('court_coral',o+[N+'trilobite_reef']);place('court_vents',o+['minecraft:deep_frozen_ocean'])
w(D+'worldgen/structure_set/sea_towns.json',{"structures":[{"structure":N+'court_coral',"weight":1},{"structure":N+'court_vents',"weight":1}],"placement":{"type":"minecraft:random_spread","spacing":12,"separation":5,"salt":70130311,"exclusion_zone":{"other_set":N+"atlantis","chunk_count":15}}})
# the walls of the forts hold no wrong names
