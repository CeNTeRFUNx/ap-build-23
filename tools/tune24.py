"""2.3.0: numbers and words that are laid over what the other generators wrote. Can be run again and again."""
import json,glob,os
R='/home/claude/work/mod/src/main/resources/';M='arachnophobia_nightmare'
def rd(p):return json.load(open(p))
def wr(p,d):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(d,open(p,'w'),ensure_ascii=False,separators=(',',':'))
# more ore in the ground
for n,c in dict(arachnite=30,arachnite_deep=8,bloodstone=34,cinderite=34,cinderite_rare=8,cinderite_wilds=16,moonsilver=15,prismite=26,venomite=34,voidsteel=13).items():
    p=R+f'data/{M}/worldgen/placed_feature/ore_{n}.json';d=rd(p);d['placement'][0]['count']=c;wr(p,d)
# every enchantment goes with every other
for n in 'armor boots bow crossbow damage mining riptide'.split():wr(R+f'data/minecraft/tags/enchantment/exclusive_set/{n}.json',{'replace':True,'values':[]})
# the hair of a giant is taken from giants that are still there
for n,a,b in (('colossus',1,2),('sleeper',2,4)):
    p=R+f'data/{M}/loot_table/entities/{n}.json';d=rd(p);s=json.dumps(d)
    if 'giant_bristle' not in s:d['pools'].append({'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:giant_bristle','functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]}]});wr(p,d)
# boxes are seen in the bag
for p in glob.glob(R+f'assets/{M}/models/block/prop_*chest.json'):
    d=rd(p)
    if 'display' in d:d['display']['gui']={'rotation':[30,-135,0],'translation':[0,-.5,0],'scale':[.625]*3};d['display']['ground']['scale']=[.35]*3;wr(p,d)
T={
 'menu.arachnophobia.settings':('Настройки Centraria','Centraria Settings'),
 'menu.arachnophobia.tab.mod':('Настройки мода','Mod Settings'),'menu.arachnophobia.tab.view':('Картинка','Picture'),'menu.arachnophobia.tab.fight':('Бой','Combat'),'menu.arachnophobia.tab.world':('Мир','World'),
 'menu.arachnophobia.sky':('Своё небо','Painted sky'),'menu.arachnophobia.sky.hint':('Закаты, туманности и луны мода','Sunsets, nebulae and moons of the mod'),
 'menu.arachnophobia.clouds.hint':('Живые красивее, рисованные легче для слабого ПК','Living ones look better, painted ones are lighter'),
 'menu.arachnophobia.fog':('Атмосферный туман','Atmospheric fog'),'menu.arachnophobia.fog.hint':('Дымка в биомах, пещерах и в особые ночи','Haze in biomes, caves and on special nights'),
 'menu.arachnophobia.shake':('Тряска камеры','Camera shake'),'menu.arachnophobia.shake.hint':('От тяжёлых ударов и взрывов','From heavy blows and blasts'),
 'menu.arachnophobia.menu':('Своё главное меню','Own title screen'),'menu.arachnophobia.menu.hint':('Город на закате вместо обычной панорамы','The town at sunset instead of the panorama'),
 'menu.arachnophobia.bars':('Полосы здоровья боссов','Boss health bars'),'menu.arachnophobia.bars.hint':('С какого расстояния их видно','From how far they are seen'),
 'menu.arachnophobia.music':('Музыка боссов','Boss music'),'menu.arachnophobia.music.hint':('Своя тема в бою с боссом','Their own theme in a fight'),
 'menu.arachnophobia.gibs':('Мобы разваливаются','Mobs fall apart'),'menu.arachnophobia.gibs.hint':('После смерти рассыпаются на части','After death they crumble into pieces'),
 'menu.arachnophobia.effects':('Предел эффектов','Effect limit'),'menu.arachnophobia.effects.hint':('Меньше: выше FPS в больших боях','Less: higher FPS in big fights'),
 'menu.arachnophobia.hardship':('Сложность мобов','Mob difficulty'),'menu.arachnophobia.hardship.hint':('0%: легко, 100%: как задумано, 200%: очень тяжело','0%: easy, 100%: as meant, 200%: very hard'),
 'menu.arachnophobia.events':('События мира','World events'),'menu.arachnophobia.events.hint':('Кровавая луна, чёрная ночь, затмение','Blood moon, black night, eclipse'),
 'menu.arachnophobia.caves':('Логова в пещерах','Lairs in caves'),'menu.arachnophobia.caves.hint':('Появляются только в новых местах мира','Only in places not visited yet'),
 'menu.arachnophobia.world.none':('Войди в свой мир, чтобы менять его правила','Enter your own world to change its rules'),
 f'key.{M}.roll':('Перекат','Roll'),f'power.{M}.cost':('Сила: %s · отдых: %s с','Force: %s · rest: %s s'),
 f'say.{M}.dodge':('Уклонение!','Dodged!'),f'say.{M}.dry':('Не хватает силы, подожди','Not enough force, wait'),
 f'say.{M}.cracked':('%s: броня расколота, удары проходят, но он стал быстрее','%s: the armour is broken, blows go through, but it is faster now'),
 f'say.{M}.disarmed':('%s: оружие сломано, часть приёмов потеряна','%s: the weapon is broken, some of its blows are gone'),
 f'say.{M}.desperate':('%s бьётся из последних сил','%s fights with all it has left'),
 f'blow.{M}.more':('Shift: приёмы','Shift: special blows'),
 f'blow.{M}.lunge':('Бег + удар: выпад, урон +25%%','Sprint + hit: lunge, damage +25%%'),f'blow.{M}.lunge.pole':('Бег + удар: выпад насквозь, достаёт всех на 5 блоков вперёд','Sprint + hit: a lunge through everybody within 5 blocks ahead'),
 f'blow.{M}.heavy':('Присед + удар: тяжёлый удар, урон +50%%, отбрасывает','Sneak + hit: heavy blow, damage +50%%, throws back'),f'blow.{M}.heavy.axe':('Присед + удар: тяжёлый удар, урон +65%%, раскалывает броню боссов','Sneak + hit: heavy blow, damage +65%%, splits the armour of bosses'),f'blow.{M}.heavy.blunt':('Присед + удар: удар о землю, урон +50%%, замедляет всех вокруг','Sneak + hit: a blow that shakes the ground, damage +50%%, slows all around'),
 f'blow.{M}.spin':('Удар сразу после переката (R): круговой, достаёт всех рядом','Hit right after a roll (R): a spin that reaches all around'),
 f'item.{M}.giant_bristle':('Волос великана','Giant\'s Hair'),
 'gamerule.arachnophobiaEvents':('Centraria: события (Кровавая луна, Чёрная ночь и другие)','Centraria: events (Blood Moon, Black Night and others)'),
 'gamerule.arachnophobiaQuietCommands':('Centraria: команды админа не видны другим','Centraria: operator commands are not shown to others'),
 f'command.{M}.tphere':('Перенесено к тебе: %s','Brought to you: %s'),f'command.{M}.heal':('Вылечено: %s','Healed: %s')}
GONE=[f'omen.{M}.{n}{h}' for n in ('swarm','spider_rain','colossus') for h in ('','.hint')]+['menu.arachnophobia.scares','menu.arachnophobia.bossbars','menu.arachnophobia.detail','menu.arachnophobia.detail.low','menu.arachnophobia.detail.mid','menu.arachnophobia.detail.high']
for i,l in enumerate(('ru_ru','en_us')):
    p=R+f'assets/{M}/lang/{l}.json';d=rd(p)
    for k in GONE:d.pop(k,None)
    d.update({k:v[i] for k,v in T.items()});wr(p,d)
    if i==0:
        for k,v in d.items():
            if any(w in v for w in ('Исполин','исполин','Рой','Ночь Исп','Дождь из пауков','нашестви')):print(k,'=',v[:260])
print('ok')
