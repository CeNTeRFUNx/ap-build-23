"""1.2: the anthill of one's own, the elder's tasks, the siege, the chronicles of the five queens, the deep world."""
from jewels import *
import json,os
T=lambda n:N('block/'+n)
def go():
    fc=lambda t,ds=('north','south','east','west','up','down'):{d:{'texture':t} for d in ds}
    B=lambda a,b,s,u='#g':{'from':a,'to':b,'faces':{**fc(s,('north','south','east','west','down')),'up':{'texture':u}}}
    m={'parent':'minecraft:block/block','textures':{'s':T('formic_soil'),'r':T('formic_rock'),'g':T('formic_soil'),'c':T('nursery_comb'),'l':T('formic_lamp'),'k':'minecraft:block/black_concrete','particle':T('formic_soil')},'elements':[
        B([0,0,0],[16,4,16],'#s'),B([1.5,4,1],[14.5,7.4,14.6],'#r'),B([3,7.4,3],[13,10.6,13.4],'#s'),B([4.6,10.6,4.4],[11.6,13.2,11.4],'#r'),B([6,13.2,6],[10,14.6,10],'#s','#k'),
        B([11,7.4,10.6],[14.6,9.2,14.2],'#c','#c'),B([1.2,4,10],[4.6,6.6,13.4],'#c','#c'),B([12,4,2],[14.9,6,5],'#l','#l'),
        {'from':[5.4,.6,-.05],'to':[10.6,3.6,0],'faces':{'north':{'texture':'#k'}}},{'from':[5.4,8,2.95],'to':[8.4,10,3],'faces':{'north':{'texture':'#k'}}},{'from':[14.5,4.4,7],'to':[14.55,6.6,10],'faces':{'east':{'texture':'#k'}}},{'from':[6.8,8,13.4],'to':[9.6,10,13.45],'faces':{'south':{'texture':'#k'}}}]}
    n='colony_nest';J(A+f'models/block/{n}.json',m);J(A+f'blockstates/{n}.json',{'variants':{'':[{'model':T(n),**({'y':r} if r else {})} for r in(0,90,180,270)]}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':T(n)}})
    J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['SCS','CIC','SCS'],'key':{'S':N('formic_soil'),'C':N('chitin'),'I':N('ichor')},'result':{'id':N(n),'count':1}})
    f=RS+'data/minecraft/tags/block/mineable/shovel.json';o=json.load(open(f)) if os.path.exists(f) else {'values':[]};o['values']=sorted(set(o['values'])|{N(n)});J(f,o)
    nm(f'block.{M}.{n}','Своя колония','A Colony of One\'s Own');nm(f'message.{M}.colony.full','Кладовая еды полна','The larder is full');nm(f'message.{M}.colony.state','Еда %s, рабочих %s из %s','Food %s, workers %s of %s')
    nm(f'task.{M}.kill','Убей: %1$s, %2$s из %3$s','Kill: %1$s, %2$s of %3$s');nm(f'task.{M}.bring','Принеси: %1$s, %2$s из %3$s','Bring: %1$s, %2$s of %3$s');nm(f'task.{M}.new','Старейшина просит. ','The elder asks. ');nm(f'task.{M}.done','Старейшина благодарит и платит','The elder thanks you and pays')
    for k_,r_,e_ in (('back','Назад','Back'),('next','Дальше','Next'),('start','В начало','Contents'),('hint','Листать: стрелки ← →, колёсико или кнопки. Цветные закладки справа: главы','Turn pages: arrow keys, wheel or the buttons. Ribbons on the right are chapters'),('hint2','Листать: стрелки ← →, колёсико или кнопки','Turn pages: arrow keys, wheel or the buttons'),('more','Следующая запись появится, когда выполнишь задание внизу страницы','The next entry appears once you have done what is asked below')):nm(f'guide.{M}.{k_}',r_,e_)
    nm(f'bench.{M}.alone','Замер идёт только в одиночном мире, по одному за раз','Works in a singleplayer world, one at a time');nm(f'bench.{M}.run','Замер %s из %s, не двигайся','Part %s of %s, stand still');nm(f'bench.{M}.done','Готово. Результат в файле arachnophobia-bench.txt','Done. The result is in arachnophobia-bench.txt')
    nm(f'siege.{M}','Осада деревни: волна %s','The village is besieged: wave %s');nm(f'siege.{M}.begins','Рой идёт на деревню!','The swarm is marching on the village!');nm(f'siege.{M}.won','Деревня выстояла','The village stands');nm(f'siege.{M}.lost','Рой ушёл сам','The swarm has gone')
    nm(f'crown.{M}.taken','Корон собрано: %s из 5','Crowns taken: %s of 5');nm(f'crown.{M}.all','Смена царств','The realms have changed hands');nm(f'crown.{M}.all.hint','Под травой тебя больше не трогают первыми','Under the grass they no longer strike you first')
    nm(f'menu.arachnophobia.effects','Предел эффектов','Effect limit');nm('menu.arachnophobia.detail','Детализация пауков','Spider detail');nm('menu.arachnophobia.detail.low','низкая','low');nm('menu.arachnophobia.detail.mid','средняя','medium');nm('menu.arachnophobia.detail.high','высокая','high');nm('menu.arachnophobia.gibs','Мобы разваливаются','Mobs fall apart');nm('menu.arachnophobia.events','События мира','World events');nm('menu.arachnophobia.caves','Норы в пещерах','Burrows in caves');nm(f'pack.{M}.depths','Arachnophobia: глубина −128','Arachnophobia: depth −128')
    BOOK=[('Хроника первая: Мать','First Chronicle: the Mother',['Она была обычной муравьиной царицей, пока трава не выросла выше деревьев.','Ей принесли сердце, найденное внизу. Она съела его. Дети с тех пор рождались старше неё.','Внизу лежит ещё одно. Она знала. Поэтому рыла вбок, а не вниз.'],
        ['She was an ordinary ant queen until the grass outgrew the trees.','They brought her a heart found below. She ate it. Her children were born older than she was ever since.','There is another one down there. She knew. That is why she dug sideways and never down.']),
      ('Хроника вторая: Стекло','Second Chronicle: the Glass',['Собор строили люди. Они растили под стеклом траву для скота.','Богомол влез через фонарь. Он был с палец. Его пожалели.','Последняя запись садовника: «Он кланяется, прежде чем есть».'],
        ['People built the cathedral. They grew grass for cattle under the glass.','The mantis came in through the lantern. It was a finger long. They took pity on it.','The gardener\'s last note: "It bows before it eats."']),
      ('Хроника третья: Печь','Third Chronicle: the Furnace',['В литейной плавили панцири. Металл выходил живой и стыл неохотно.','Отливку в сто звеньев заказали для цепи моста. Ночью она уползла.','Мост так и не достроили. По нему никто не хотел ходить.'],
        ['Shells were melted in the foundry. The metal came out alive and cooled unwillingly.','A casting of a hundred links was ordered for a bridge chain. At night it crawled away.','The bridge was never finished. Nobody wished to walk on it.']),
      ('Хроника четвёртая: Вода','Fourth Chronicle: the Water',['Колодец копали семь поколений. Вода уходила ниже с каждым.','На дне нашли кладку. Яйца были тёплые. Мастер велел копать дальше.','Змея не злая. Она пьёт то, что у неё отняли.'],
        ['Seven generations dug the well. The water sank lower with each.','They found a clutch at the bottom. The eggs were warm. The master told them to keep digging.','The serpent is not wicked. She drinks what was taken from her.']),
      ('Хроника пятая: Небо','Fifth Chronicle: the Sky',['Театр Крыльев давал одно представление в год, в самую короткую ночь.','Бабочек держали в темноте, чтобы они летели на огонь. Одна не полетела.','Она погасила огонь. С тех пор представление идёт каждую ночь.'],
        ['The Garden of Wings gave one show a year, on the shortest night.','They kept the moths in the dark so that they would fly to the flame. One of them did not.','She put the flame out. Since then the show goes on every night.']),
      ('Хроника последняя: Чрево','Last Chronicle: the Womb',['Пять сердец были одним. Его разбили, чтобы никто не вырос слишком большим.','Ты собрал все пять. Царства это чуют и отступают с дороги.','Но сердце билось для кого-то. Он всё ещё ждёт внизу. Зов у тебя в руках.'],
        ['The five hearts were one. It was broken so that nobody would grow too large.','You have gathered all five. The realms feel it and step out of your way.','But the heart was beating for someone. He is still waiting below. The call is in your hands.'])]
    for i,(r,e,rp,ep) in enumerate(BOOK):
        nm(f'chronicle.{M}.{i}',r,e)
        for j in range(3):nm(f'chronicle.{M}.{i}.{j+1}',rp[j],ep[j])
def apart():
    # how often the large ones stand, and that none grows through another
    P=D+'worldgen/structure_set/';g=lambda n:json.load(open(P+n+'.json'))
    for n,o,k in(('catacombs','hamlets',8),('sleeper_hall','vast_web',8),('end_catacombs','void_halls',8)):j=g(n);j['placement']['exclusion_zone']={'other_set':N(o),'chunk_count':k};J(P+n+'.json',j)
    j=g('void_halls');j['placement']['exclusion_zone']={'other_set':'minecraft:end_cities','chunk_count':6};J(P+'void_halls.json',j)
    mc=lambda *q:['minecraft:'+x for x in q]
    more=dict(lanternmine=mc('dark_forest','forest','birch_forest','old_growth_birch_forest','meadow','grove','snowy_slopes'),viaduct=mc('desert','plains','sunflower_plains','sparse_jungle'),mastaba=mc('savanna_plateau','wooded_badlands'),apiary=mc('savanna','old_growth_birch_forest')+[N('fern_lowland')],hamlet=[N('bone_steppe'),N('fungus_wood')],organ=[N('crystal_web'),N('star_hive')])
    for n,q in more.items():p=D+f'tags/worldgen/biome/has_structure/{n}.json';o=json.load(open(p));o['values']=sorted(set(o['values'])|set(q));J(p,o)
    j=g('hamlets');j['placement'].update(spacing=20,separation=9)
    for q in j['structures']:q['weight']={N('hamlet'):3,N('mastaba'):6}.get(q['structure'],2)
    J(P+'hamlets.json',j)
    j=g('sunken_halls');j['placement'].update(spacing=13,separation=7);J(P+'sunken_halls.json',j)
    j=g('ember_catacombs');j['structures']=[{'structure':N('ember_catacombs'),'weight':3},{'structure':N('pyrefort'),'weight':2}];j['placement'].update(spacing=16,separation=10,exclusion_zone={'other_set':'minecraft:nether_complexes','chunk_count':11});J(P+'ember_catacombs.json',j)
    if os.path.exists(P+'ember_bastions.json'):os.remove(P+'ember_bastions.json')
if __name__=='__main__':
    RU.clear();EN.clear();go();apart()
    for f,L in(('ru_ru',RU),('en_us',EN)):
        p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
