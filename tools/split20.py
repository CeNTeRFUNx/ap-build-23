"""2.0: the lifelike spiders live in another mod. Everything that was theirs alone goes, everything that named them names a box spider."""
import re,glob,os
from works import *
SRC=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Kind.java').read()
def table(fn):
    b=SRC[SRC.index(fn):];b=b[:b.index('default -> null')];o={}
    for ks,sp in re.findall(r'case ([A-Z_, ]+) -> Critter\.Species\.([A-Z_]+);',b):o.update({k.strip().lower():sp.lower() for k in ks.split(',')})
    return o
HEIR=table('heir()');GONE=re.compile(r'arachnophobia_nightmare:('+'|'.join(HEIR)+r')(_spawn_egg)?(?=")')
A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';R='/home/claude/work/mod/src/main/resources/'
def snakes(s): # they lost the legs that were never theirs
    for a,b in (('Чешуя змеепаука','Чешуя рогатого полоза'),('Мать змеепауков','Мать змей'),('Змеепаук','Рогатый полоз'),('змеепауков','рогатых полозов'),('змеепаука','рогатого полоза'),('змеепаук','рогатый полоз'),('Serpent Spider','Horned Serpent')):s=s.replace(a,b)
    return s
def run():
    n=0;J(D+'worldgen/configured_feature/mine_den.json',{'type':N('mine_den'),'config':{}});J(D+'worldgen/placed_feature/mine_den.json',{'feature':N('mine_den'),'placement':[{'type':'minecraft:rarity_filter','chance':3}]})
    for k,h in HEIR.items(): # what only they left behind
        f=D+f'loot_table/entities/{k}.json';g=D+f'loot_table/entities/{h}.json'
        if os.path.exists(f):
            item={'widow':'charm_widow_heart','stalker':'contract'}.get(k)
            if item and os.path.exists(g) and item not in open(g).read():
                o=json.load(open(g));o['pools']+=[p for p in json.load(open(f))['pools'] if item in json.dumps(p)];J(g,o)
            os.remove(f);n+=1
    import kin20 # everybody else is out of boxes now, so no mesh is left
    kin20.export()
    for f in glob.glob(A+'mesh/*.amsh')+[A+f'textures/entity/{k}.png' for k in [*HEIR,*kin20.KIN,'sheen','sick_shell']]:
        if os.path.exists(f):os.remove(f);n+=1
    for k in HEIR:
        for f in (A+f'items/{k}_spawn_egg.json',A+f'models/item/{k}_spawn_egg.json',A+f'textures/item/{k}_spawn_egg.png'):
            if os.path.exists(f):os.remove(f);n+=1
    for f in glob.glob(A+'textures/gui/scare*.png'):os.remove(f)
    for f in glob.glob(R+'data/**/*.json',recursive=True):
        s=open(f).read()
        if GONE.search(s):
            o=json.loads(GONE.sub(lambda m:'arachnophobia_nightmare:'+HEIR[m[1]]+(m[2] or ''),s))
            for l in (o.get('spawners') or {}).values(): # one line an animal
                seen={}
                for e in list(l):
                    q=seen.get(e['type'])
                    if q:q['weight']=max(q['weight'],e['weight']);l.remove(e)
                    else:seen[e['type']]=e
            if isinstance(o.get('values'),list):o['values']=list(dict.fromkeys(map(lambda v:v if isinstance(v,str) else json.dumps(v),o['values'])))
            J(f,o);n+=1
    for f in glob.glob(A+'lang/*.json'):
        o=json.load(open(f))
        for k in HEIR:o.pop('entity.arachnophobia_nightmare.'+k,0);o.pop(f'item.arachnophobia_nightmare.{k}_spawn_egg',0)
        for k,v in o.items():o[k]=re.sub(r'Арахнофоби[яюи]|Arachnophobia','Centraria',v)
        J(f,json.loads(snakes(json.dumps(o,ensure_ascii=False))))
    for f in glob.glob(A+'guide/*.json'):
        o=json.loads(re.sub(r'Арахнофоби[яюи]|Arachnophobia','Centraria',snakes(open(f).read())));ids={N(k) for k in HEIR}
        for ch in o:
            for l in ch['l']:l['x']=[q for q in l['x'] if not (q.get('m') in ids)]
            ch['l']=[l for l in ch['l'] if l['x']]
        J(f,o)
    s=open(R+'fabric.mod.json').read();s=s.replace('"name": "Arachnophobia"','"name": "Centraria"').replace('Хоррор-мод про пауков: реалистичные модели, живая походка, боссы.','Большое приключение: звери, коты, динозавры, море, подземелья, боссы, корабли, броня и оружие.');open(R+'fabric.mod.json','w').write(s)
    return n
if __name__=='__main__':
    print('gone',run());left=[f for f in glob.glob(R+'**/*.json',recursive=True) if GONE.search(open(f).read())];print('still named in',len(left),left[:8])
