"""3.0: biomes, chests and words of the depths."""
import json,os,sys
sys.path.insert(0,'/home/claude/work/v3');sys.path.insert(0,'/home/claude/work/v4')
import numpy as np
from PIL import Image
import warnings;warnings.filterwarnings('ignore')
R='/home/claude/work/mod/src/main/resources/';D=R+'data/arachnophobia_nightmare/';A=R+'assets/arachnophobia_nightmare/';N='arachnophobia_nightmare:'
def w(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),separators=(',',':'),ensure_ascii=False)
def spawn(l): return [{"type":(a if ':' in a else N+a),"weight":b,"minCount":c,"maxCount":d} for a,b,c,d in l]
CR=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Critter.java').read();KD=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Arachnophobia.java').read()
def hostile(n): # the game counts a creature by its own group: in the wrong list it is born without end
    if n.startswith('minecraft:'):return True
    import re
    m=re.search(r'\b'+n.upper()+r'\((true|false|[\d.]+),',CR);assert m,n
    return m.group(1)!='false'
def biome(name,fog,water,part,pp,amb,mobs,animals=(),temp=.8):
    w(D+f'worldgen/biome/{name}.json',{"carvers":[],"downfall":0.0,"has_precipitation":False,"temperature":temp,"features":[],"spawn_costs":{},
     "effects":{"fog_color":fog,"sky_color":fog,"water_color":water,"water_fog_color":fog,"ambient_sound":amb,"particle":{"options":part,"probability":pp},"mood_sound":{"sound":N+"h_whisper","tick_delay":4200,"block_search_extent":8,"offset":2.0},"music_volume":1.0},
     "spawners":{"monster":spawn([m for m in mobs if hostile(m[0])]),"creature":spawn([m for m in (*mobs,*animals) if not hostile(m[0])]),"ambient":[],"axolotls":[],"misc":[],"underground_water_creature":[],"water_ambient":[],"water_creature":[]}})
P=lambda t:{"type":"minecraft:"+t}
biome('slate_deep',0x0b0d14,0x2c4a66,P('ash'),.004,'minecraft:ambient.cave',[('minecraft:zombie',20,2,3),('minecraft:skeleton',20,2,3),('cavecricket',16,1,3),('whipspider',14,1,2),('blindmole',10,1,2),('lurker',6,1,1),('longneck',4,1,1),('gnawer',12,2,4)],[('dreadbat',6,1,1)])
biome('crystal_deep',0x2a1a3e,0x7a5ad0,P('end_rod'),.0016,N+'amb_mire',[('amethyst_spider',26,1,3),('crystalback',12,1,1),('crystalman',8,1,1),('ghost_spider',10,1,2),('stonecrab',12,1,2),('minecraft:skeleton',8,1,2)],[('glowcrawler',8,1,2)])
biome('ember_deep',0x2a120a,0x803010,P('white_ash'),.02,'minecraft:ambient.basalt_deltas.loop',[('magmaroach',20,2,3),('lava_spider',16,1,2),('slaggolem',9,1,1),('emberling',14,1,3),('hellhound',10,1,3),('minecraft:magma_cube',10,1,2),('lavaslug',10,1,2)],temp=2.0)
biome('earth_core',0x6b2408,0xa04010,P('flame'),.0028,'minecraft:ambient.basalt_deltas.loop',[('slaggolem',14,1,1),('hellhound',16,2,3),('emberdrake',8,1,1),('ember_pede',10,1,1),('minecraft:blaze',16,1,3),('minecraft:magma_cube',10,1,2),('ashknight',8,1,1)],temp=2.0)
biome('abyss_flesh',0x3c070a,0x600810,P('crimson_spore'),.03,N+'amb_mire',[('devil',3,1,1),('imp',20,2,4),('gutwalker',16,1,2),('handbeast',14,1,2),('toothbeast',14,1,3),('headcrawler',12,1,3),('twohead',8,1,1),('ocular',10,1,1),('ribcrawler',12,1,2),('toothworm',8,1,1),('hellhound',8,1,2)],temp=2.0)
biome('abyss_bone',0x1d2426,0x304048,P('soul'),.01,'minecraft:ambient.soul_sand_valley.loop',[('imp',8,1,3),('bonehound',16,2,3),('bone_spider',12,1,2),('ashlich',6,1,1),('graveguard',10,1,1),('wraith',8,1,1),('invert',10,1,1),('minecraft:wither_skeleton',18,1,3),('headsman',5,1,1)],[('soulmoth',10,1,3)],temp=2.0)
biome('abyss_fire',0x5a1a06,0x802008,P('ash'),.06,'minecraft:ambient.basalt_deltas.loop',[('devil',4,1,1),('imp',24,2,4),('hellhound',18,2,4),('ashknight',12,1,2),('slaggolem',8,1,1),('nether_spider',12,1,2),('magmaroach',12,1,3),('minecraft:blaze',12,1,2),('emberling',12,2,3),('bloodbat',8,1,3)],temp=2.0)
exec(open('/home/claude/work/v3/things30.py').read())
T=json.load(open(D+'loot_table/chests/treasury.json'));items={f[:-5] for f in os.listdir(A+'items')}
def loot(name,rolls,l):
    e=[]
    for i,wt,a,b in l:
        if ':' not in i and i not in items: raise SystemExit('no item '+i)
        x={"type":"minecraft:item","name":i if ':' in i else N+i,"weight":wt};f=[]
        if b>1: f.append({"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":a,"max":b}})
        if i=='minecraft:book': f.append({"function":"minecraft:enchant_randomly"})
        if f: x["functions"]=f
        e.append(x)
    w(D+f'loot_table/chests/{name}.json',{"type":"minecraft:chest","pools":[{"rolls":{"type":"minecraft:uniform","min":rolls[0],"max":rolls[1]},"entries":e}]})
M='minecraft:'
loot('deep',(5,8),[(M+'torch',14,8,20),(M+'golden_carrot',12,3,8),(M+'iron_ingot',12,4,10),(M+'diamond',8,1,3),(M+'lapis_lazuli',8,6,16),(M+'book',8,1,1),('moonsilver_ingot',7,1,3),('ichor',5,1,2),(M+'experience_bottle',8,2,6),(M+'tnt',6,1,4)])
loot('deep_core',(5,8),[('cinderite_ingot',12,1,4),('prismite',10,1,4),('heartite',5,1,1),(M+'diamond',12,2,5),(M+'ancient_debris',4,1,1),(M+'fire_charge',8,3,8),(M+'enchanted_golden_apple',2,1,1),(M+'golden_apple',8,1,2),(M+'book',12,1,1),('ichor',9,1,3)])
loot('abyss',(5,8),[(M+'gold_block',12,1,3),(M+'ancient_debris',8,1,2),(M+'blaze_rod',10,2,6),('ichor',12,2,4),('cinderite_ingot',10,2,4),('heartite',5,1,1),(M+'netherite_scrap',8,1,2),(M+'golden_apple',9,1,2),(M+'book',12,1,1),(M+'wither_skeleton_skull',3,1,1)])
w(D+'worldgen/configured_feature/hole.json',{"type":N+"hole","config":{}});w(D+'worldgen/placed_feature/hole.json',{"feature":N+"hole","placement":[]})
def lang(d):
    for i,f in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{f}.json';l=json.load(open(p))
        for k,v in d.items(): l[k]=v[i]
        json.dump(l,open(p,'w'),ensure_ascii=False,separators=(',',':'))
B='biome.arachnophobia_nightmare.'
lang({B+'slate_deep':('Сланцевая глубь','Slate Deep'),B+'crystal_deep':('Кристальный пояс','Crystal Belt'),B+'ember_deep':('Тлеющая глубь','Ember Deep'),B+'earth_core':('Ядро земли','Core of the Earth'),B+'abyss_flesh':('Бездна: Плоть','Abyss: Flesh'),B+'abyss_bone':('Бездна: Кости','Abyss: Bones'),B+'abyss_fire':('Бездна: Пламя','Abyss: Fire')})
