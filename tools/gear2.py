"""Data of the armour sets: tags, recipes, names, equipment assets; also the variants of the bone wall."""
import json,os
M='arachnophobia_nightmare';RS='/home/claude/work/mod/src/main/resources/';A=RS+f'assets/{M}/';D=RS+f'data/{M}/';N=lambda s:s if ':' in s or s[0]=='#' else f'{M}:{s}'
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),separators=(',',':'),ensure_ascii=False)
PT=('helmet','chestplate','leggings','boots');SETS=('chitin','royal','silk','bone','ember','crystal')
for i,s in enumerate(('head','chest','leg','foot')):J(RS+f'data/minecraft/tags/item/{s}_armor.json',{'replace':False,'values':[N(f'{k}_{PT[i]}') for k in SETS]})
REP=dict(silk='strong_silk',bone='fang',ember='ember_glob',crystal='crystal_shard')
for k,v in REP.items():J(D+f'tags/item/repairs_{k}.json',{'replace':False,'values':[N(v)]})
def rec(n,p,key):J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'equipment','pattern':p,'key':{a:N(b) for a,b in key.items()},'result':{'id':N(n),'count':1}})
SH=dict(helmet=['###','#C#'],chestplate=['#C#','###','###'],leggings=['###','#C#','# #'],boots=['#C#','# #'])
for k,core in dict(silk='minecraft:amethyst_shard',bone='minecraft:leather',ember='minecraft:netherite_scrap',crystal='minecraft:diamond').items():
    mt=dict(silk='strong_silk',bone='minecraft:bone_block',ember='ember_glob',crystal='crystal_shard')[k]
    for p in PT:rec(f'{k}_{p}',SH[p],{'#':mt,'C':'fang' if k=='bone' and p in('helmet','boots') else core if k!='ember' else 'minecraft:magma_cream'})
for k in SETS:
    J(A+f'equipment/{k}.json',{'layers':{'humanoid':[{'texture':'minecraft:netherite'}],'humanoid_leggings':[{'texture':'minecraft:netherite'}]}})
    for p in PT:J(A+f'items/{k}_{p}.json',{'model':{'type':'minecraft:model','model':N(f'item/{k}_{p}')}});J(A+f'models/item/{k}_{p}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{k}_{p}')}})
for f in('humanoid','humanoid_leggings'):
    for k in('chitin','royal'):
        q=A+f'textures/entity/equipment/{f}/{k}.png'
        if os.path.exists(q):os.remove(q)
RU=dict(silk=('Капюшон ткача','Мантия ткача','Подол ткача','Обмотки ткача'),bone=('Череп зверобоя','Рёбра зверобоя','Поножи зверобоя','Лапы зверобоя'),ember=('Базальтовый рогач','Базальтовая грудь','Базальтовые поножи','Базальтовые ступни'),crystal=('Кристальный венец','Кристальный панцирь','Кристальные поножи','Кристальные сапоги'))
EN=dict(silk=("Weaver's Hood","Weaver's Robe","Weaver's Skirts","Weaver's Wraps"),bone=("Hunter's Skull","Hunter's Ribs","Hunter's Leggings","Hunter's Paws"),ember=('Basalt Horns','Basalt Chest','Basalt Leggings','Basalt Boots'),crystal=('Crystal Crown','Crystal Carapace','Crystal Leggings','Crystal Boots'))
TR=dict(chitin='Комплект: паутина и яд не держат',royal='Комплект: паутина не держит, стены — как лестница',silk='Комплект: мягкое падение и спокойный разум',bone='Комплект: ярость, когда здоровья меньше половины',ember='Комплект: огонь не страшен, обидчик загорается',crystal='Комплект: видишь во тьме, осколки ранят обидчика')
TE=dict(chitin='Full set: webs and venom do not hold you',royal='Full set: webs do not hold you, walls are ladders',silk='Full set: soft landings and a calm mind',bone='Full set: rage below half health',ember='Full set: fire is harmless, attackers burn',crystal='Full set: see in the dark, shards hurt attackers')
for f,L,T,b,o in(('ru_ru',RU,TR,'Удар в прыжке раскалывает землю. Двойной урон колоссам','Осколок'),('en_us',EN,TE,'A falling blow splits the ground. Double damage to colossi','')):
    p=A+f'lang/{f}.json';d=json.load(open(p,encoding='utf8'))
    for k,v in L.items():
        for q,n in zip(PT,v):d[f'item.{M}.{k}_{q}']=n
    for k,v in T.items():d[f'armor.{M}.{k}.tip']=v
    d[f'item.{M}.colossus_bane.tip']=b;json.dump(d,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
T=lambda n:N('block/'+n)
for i in(1,2):
    q=A+f'models/block/skull_wall{i}.json'
    if os.path.exists(q):os.remove(q)
J(A+'blockstates/skull_wall.json',{'variants':{'':{'model':T('skull_wall')}}})
