"""2.6: words, windows, benches, small things, enchantments, loot. After res25.py and land50.py; running it again changes nothing."""
import sys,os,json,glob
sys.path.insert(0,'/home/claude/work/v4')
import numpy as np
from PIL import Image
from jewels import panel,slot,bag,well,A,D,RS,M,N,J
RU,EN={},{}
def nm(k,r,e):RU[k]=r;EN[k]=e
it=lambda n,r,e,tr=None,te=None:(nm(f'item.{M}.{n}',r,e),tr and nm(f'item.{M}.{n}.tip',tr,te))
def tag(path,*v):
    f=RS+f'data/{path}.json';o=json.load(open(f)) if os.path.exists(f) else {'replace':False,'values':[]};have=[x if isinstance(x,str) else x['id'] for x in o['values']];o['values']+= [N(x) for x in v if N(x) not in have];J(f,o)
# ---- words
it('sun_greatsword','Двуручник Золотолицего','Greatsword of the Golden Face');it('serpent_spear','Копьё двух змей','Spear of Two Serpents');it('heaven_mace','Небесная булава','Mace of Heaven');it('scarab_maul','Кувалда Скарабея','Scarab Maul');it('ice_greatsword','Ледниковый двуручник','Glacier Greatsword');it('goblin_cleaver','Тесак шамана',"Shaman's Cleaver");it('star_spear','Копьё звездочёта',"Stargazer's Spear")
it('bone_longbow','Костяной длинный лук','Bone Longbow','Стрела бьёт на 70% сильнее обычной. Принимает чары лука','Arrows hit 70% harder. Takes bow enchantments')
it('twin_bow','Змеиный лук','Serpent Bow','Две стрелы за раз, каждая чуть слабее','Two arrows at once, each a little weaker')
it('star_bow','Звёздный лук','Star Bow','+25% урона; от цели молния бьёт ещё в троих рядом','+25% damage; lightning jumps to three more nearby')
it('siege_crossbow','Осадный арбалет','Siege Crossbow','Вдвое сильнее обычного, отбрасывает и замедляет','Twice as strong, knocks back and slows')
it('hive_crossbow','Арбалет Роя','Hive Crossbow','Три болта веером, жала отравлены','Three bolts in a fan, the stings are poisoned')
it('ember_crossbow','Угольный арбалет','Ember Crossbow','Болт взрывается огнём и поджигает всех рядом','The bolt bursts into fire and lights everyone nearby')
it('tower_shield','Башенный щит','Tower Shield','ПКМ: закрыться. Кто ударил в щит, отлетает','Right click: block. Whoever hits it is thrown back')
it('thorn_shield','Шипастый щит','Thorn Shield','ПКМ: закрыться. Возвращает 40% удара обидчику','Right click: block. Returns 40% of the blow')
it('frost_shield','Ледяной щит','Frost Shield','ПКМ: закрыться. Обидчик замерзает на 3 секунды','Right click: block. The attacker freezes for 3 seconds')
it('sun_shield','Солнечный щит','Sun Shield','ПКМ: закрыться. Каждый пятый принятый удар вспышкой бьёт всех вокруг','Right click: block. Every fifth blow taken bursts around you')
it('twin_pick','Двойная кирка','Twin Pick','Копает 2×2. Крадучись: один блок','Digs 2×2. Sneak for one block');it('luck_pick','Кирка удачи','Pick of Luck','Из руды в 45% случаев выпадает вдвое больше; складывается с «Удачей»','Ore drops twice as much 45% of the time; stacks with Fortune')
it('swift_axe','Быстрый топор','Swift Axe','Рубит вдвое быстрее алмазного','Chops twice as fast as diamond');it('quarry_spade','Карьерная лопата','Quarry Spade','Копает землю, песок и гравий 3×3. Крадучись: один блок','Digs earth, sand and gravel 3×3. Sneak for one block')
FOOD=dict(moon_apple=('Лунное яблоко','Moon Apple','Ночное зрение 5 мин, скорость II 2 мин','Night vision 5 min, Speed II 2 min'),blood_apple=('Кровавое яблоко','Blood Apple','Быстро лечит, +4 жёлтых сердца на 2 мин','Heals fast, +4 yellow hearts for 2 min'),ember_apple=('Угольное яблоко','Ember Apple','Огонь не берёт 5 мин, сила II 2 мин','Fireproof 5 min, Strength II 2 min'),frost_apple=('Ледяное яблоко','Frost Apple','Защита II на 90 секунд','Resistance II for 90 seconds'),void_apple=('Яблоко бездны','Void Apple','Невидимость, высокий прыжок и мягкое падение на 2 мин','Invisibility, high jumps and soft falls for 2 min'),titan_apple=('Яблоко титана','Titan Apple','Перед боссом: +10 жёлтых сердец, сила III, защита II на 4 мин','Before a boss: +10 yellow hearts, Strength III, Resistance II for 4 min'),
 hunter_pie=('Пирог охотника',"Hunter's Pie",'Сытный: 6 окорочков, немного скорости','Filling: 6 drumsticks, a little speed'),dragon_soup=('Огненная похлёбка','Fire Stew','7 окорочков, огонь не берёт 2 мин, сила','7 drumsticks, fireproof for 2 min, strength'),honey_cake=('Медовый пряник','Honey Cake','Лёгкий перекус, лечит','A light snack, heals'),miner_ration=('Паёк шахтёра',"Miner's Ration",'5 окорочков, спешка 3 мин','5 drumsticks, haste for 3 min'))
for k,v in FOOD.items():it(k,*v)
it('old_gear','Древняя шестерня','Ancient Gear','Из сундуков замков, подземелий и дворов. Для механических протезов','From chests of castles, dungeons and courts. For mechanical limbs');it('steam_core','Паровое ядро','Steam Core','Редкая находка в сундуках. Сердце любого протеза','A rare find in chests. The heart of any mechanical limb')
it('house_scroll','Свиток дома','House Scroll','Клик по двум углам постройки, третий клик складывает её в свиток. Клик по земле ставит обратно. До 16×16×16, сундуки едут вместе с вещами. Крадучись в воздух: забыть углы','Click two corners of a building, a third click folds it in. Click the ground to set it up. Up to 16×16×16, chests travel with their contents. Sneak into the air: forget the corners')
MC=dict(ram_arm=('Рука-таран','Ram Arm','+12% урона, удар отбрасывает; раз в 4 секунды бьёт ударной волной','+12% damage, blows push; a shockwave every 4 seconds'),hook_arm=('Рука-гарпун','Hook Arm','+2 блока дальности, удар длиннее; в бою цепью притягивает дальнего врага','+2 blocks of reach, longer blows; in a fight the chain pulls a distant foe'),saw_arm=('Рука-пила','Saw Arm','Копаешь на 35% быстрее, +6% урона; рана кровоточит 2 секунды','Dig 35% faster, +6% damage; wounds bleed for 2 seconds'),
 piston_legs=('Поршневые ноги','Piston Legs','Прыжок на три блока; приземление не ранит, а бьёт всех вокруг','Jump three blocks; landing hurts foes, not you'),wheel_legs=('Ноги-колёса','Wheel Legs','+20% скорости, въезжаешь на целый блок','+20% speed, roll up a full block'),steam_heart=('Паровое сердце','Steam Heart','+4 сердца; раз в 6 минут паром спасает от смерти','+4 hearts; once in 6 minutes a burst of steam saves you from death'))
for k,(r,e,tr,te) in MC.items():it('jewel_'+k,r,e,tr,te)
nm(f'kin.{M}.machine','Механизмы','Machines');nm(f'favour.{M}.machine','Три протеза: спешка II и защита','Three machines: Haste II and Resistance');nm(f'place.{M}.pack','Рюкзак','Backpack');nm(f'place.{M}.limb','Лапы и протезы','Limbs and machines')
nm(f'jewel.{M}.level','Улучшено: %s из 3 (+%s%% к силе)','Raised: %s of 3 (+%s%% power)');nm(f'jewel.{M}.second','Слито с: %s','Melted with: %s')
S_=dict(archon=(('Рогатый венец Архонта','Кираса Архонта','Поножи Архонта','Сабатоны Архонта'),'Archon','Комплект: сила IV, скорость II, защита II, огонь не берёт; раз в 5 секунд удар поднимает столб пламени','Full suit: Strength IV, Speed II, Resistance II, fireproof; every 5 seconds a blow raises a pillar of flame'),seraph=(('Лик Серафима','Шесть крыл Серафима','Подол Серафима','Поступь Серафима'),'Seraph','Комплект: сила II, скорость II, высокий прыжок, планирование; лечит тебя и друзей рядом; раз в 4 секунды с неба бьёт свет','Full suit: Strength II, Speed II, high jumps, gliding; heals you and friends nearby; every 4 seconds light strikes from the sky'))
for s,(r,e,tr,te) in S_.items():
    for p,x,q in zip(('helmet','chestplate','leggings','boots'),r,('Helmet','Chestplate','Leggings','Boots')):nm(f'item.{M}.{s}_{p}',x,f'{e} {q}')
    nm(f'armor.{M}.{s}.tip',tr,te)
    for g,p in(('head','helmet'),('chest','chestplate'),('leg','leggings'),('foot','boots')):tag(f'minecraft/tags/item/{g}_armor',f'{s}_{p}')
tag(f'{M}/tags/item/repairs_archon','voidsteel_ingot');tag(f'{M}/tags/item/repairs_seraph','moonsilver_ingot')
for n,r,e in(('salvage_bench','Стол разборки','Salvage Bench'),('rune_altar','Алтарь рун','Rune Altar'),('master_anvil','Наковальня мастера',"Master's Anvil"),('lying_pack','Рюкзак','Backpack')):nm(f'block.{M}.{n}',r,e)
G_=lambda k,r,e:nm(f'gui.{M}.{k}',r,e)
G_('salvage','Разобрать','Take apart');G_('salvage.put','Положи оружие, броню или инструмент','Put in a weapon, armour or tool');G_('salvage.no','Это не разобрать','This cannot be taken apart');G_('salvage.back','Вернётся вот это. Чем целее вещь, тем больше','This comes back. The less worn, the more');G_('salvage.book','Книга снизу заберёт чары себе','A book below keeps the enchantments')
G_('altar.put','Положи вещь или книгу, снизу лазурит. Чары выбираешь сам','Put in a thing or a book, lapis below. You choose the enchantment');G_('altar.no','Здесь больше нечего добавить. Выше обычного уровня поднимает Наковальня мастера',"Nothing more to add here. The Master's Anvil goes above the usual level")
G_('anvil.put','Слева вещь. Справа руда (ступень), книга или такая же вещь (чары), украшение (слияние)','Left the thing. Right ore (stage), a book or a twin (enchantments), a jewel (melting)')
G_('anvil.stage.suit','Ступень %s из %s. Каждая: +0,6 брони, +0,5 стойкости, +полсердца','Stage %s of %s. Each: +0.6 armour, +0.5 toughness, half a heart');G_('anvil.stage.arm','Ступень %s из %s. Каждая: +7%% урона','Stage %s of %s. Each: +7%% damage')
G_('anvil.book','Чары: два равных уровня дают следующий (предел +3)','Enchantments: two equal levels make the next (limit +3)');G_('anvil.jewel','Улучшено %s из 3, по +30%% к силе за раз','Raised %s of 3, +30%% power each');G_('anvil.merge','Можно слить с другим украшением того же места: оно получит обе силы','Can be melted with another jewel of the same place: it gets both powers')
G_('anvil.cost','Цена: %s ур.','Cost: %s levels');G_('anvil.no','Не подходит или не хватает','Does not fit, or too few');G_('anvil.next','Дальше:','Next:')
nm(f'stage.{M}','Ступень %s','Stage %s');nm(f'message.{M}.pack_taken','Рюкзак сейчас открыт другим','Somebody else is looking into it');nm(f'message.{M}.forge26','','')
RU.pop(f'message.{M}.forge26');EN.pop(f'message.{M}.forge26')
F_=lambda k,r,e:nm(f'fold.{M}.{k}',r,e)
F_('first','Первый угол есть. Теперь второй','First corner set. Now the second');F_('second','Постройка %s×%s×%s отмечена. Ещё клик: сложить','Marked %s×%s×%s. One more click folds it');F_('clear','Углы забыты','Corners forgotten');F_('big','%s×%s×%s: слишком велика, предел %s','%s×%s×%s is too big, the limit is %s');F_('far','Часть постройки не загружена, подойди ближе','Part of it is not loaded, come closer');F_('stuck','Мешает блок: %s','This block will not go: %s');F_('empty','Там пусто','There is nothing there');F_('fail','Не вышло, постройка на месте','It did not work, the building is where it was');F_('folded','Сложено блоков: %s','Blocks folded: %s');F_('lost','Свиток пуст: запись пропала из папки мира','The record is gone from the world folder');F_('high','Слишком высоко или низко','Too high or too low');F_('room','Не хватает места, мешает: %s','No room, in the way: %s');F_('alive','Внутри кто-то стоит','Somebody stands inside');F_('set','Дом на месте. Ещё клик: сложить снова','The house stands. One more click folds it again');F_('holds','Внутри %s×%s×%s, блоков: %s','Holds %s×%s×%s, blocks: %s')
# ---- enchantments
lin=lambda b,s:{'type':'minecraft:linear','base':b,'per_level_above_first':s}
at=lambda n,a,v,op='add_value':{'id':N('enchantment.'+n),'attribute':'minecraft:'+a,'amount':v,'operation':op}
W,AR='#minecraft:enchantable/weapon','#minecraft:enchantable/';AT='minecraft:attributes';MH=['mainhand'];E={}
AB=lambda ns,n,r,e:nm(f'about.{M}.{ns}.{n}',r,e)
def e(n,ru,en,items,lv,slots,eff,ar,ae,w=4,cost=(10,10),boss=False):
    J(D+f'enchantment/{n}.json',{'description':{'translate':f'enchantment.{M}.{n}'},'supported_items':items,'weight':w,'max_level':lv,'min_cost':{'base':cost[0],'per_level_above_first':cost[1]},'max_cost':{'base':cost[0]+24,'per_level_above_first':cost[1]},'anvil_cost':max(1,8//w),'slots':slots,'effects':eff});nm(f'enchantment.{M}.{n}',ru,en);AB(M,n,ar,ae);E[n]=boss
slow=lambda t,a:{'enchanted':'attacker','affected':'victim','effect':{'type':'minecraft:apply_mob_effect','to_apply':'minecraft:slowness','min_duration':t,'max_duration':t,'min_amplifier':0.,'max_amplifier':a}}
e('frostbite','Стужа','Frostbite',W,3,MH,{'minecraft:post_attack':[slow(lin(1.5,1.),lin(0.,1.))]},'Каждый удар замедляет врага. Хорошо против быстрых','Every blow slows the foe. Good against the quick')
e('stone_skin','Каменная кожа','Stone Skin',AR+'armor',5,['armor'],{AT:[at('stone_skin','armor_toughness',lin(.5,.5)),at('stone_skin_hold','knockback_resistance',lin(.02,.02))]},'Стойкость брони: тяжёлые удары боссов слабее, меньше отбрасывает','Armour toughness: heavy blows of bosses weaken, less knockback',5)
e('long_arm','Длинная рука','Long Arm','#minecraft:enchantable/mining',3,MH,{AT:[at('long_arm','block_interaction_range',lin(1.,1.))]},'Копаешь и достаёшь блоки дальше, +1 блок за уровень','Reach blocks further, +1 block a level')
e('tailwind','Попутный ветер','Tailwind',AR+'foot_armor',4,['feet'],{AT:[at('tailwind','movement_speed',lin(.04,.04),'add_multiplied_base')]},'Бег быстрее на 4% за уровень','Run 4% faster a level')
e('oak_heart','Сердце дуба','Heart of Oak',AR+'chest_armor',5,['chest'],{AT:[at('oak_heart','max_health',lin(2.,2.))]},'+1 сердце здоровья за уровень','+1 heart of health a level',3,(12,10))
e('springs','Пружины','Springs',AR+'foot_armor',3,['feet'],{AT:[at('springs','jump_strength',lin(.06,.05)),at('springs_fall','safe_fall_distance',lin(2.,2.))]},'Прыжок выше, падать безопаснее','Higher jumps, safer falls')
e('magnet','Магнит','Magnet','#minecraft:enchantable/mining',1,MH,{},'Всё, что выкопал, сразу летит к тебе','Whatever you dig flies straight to you',3,(15,10))
e('smelter','Плавильщик','Smelter','#minecraft:enchantable/mining',1,MH,{},'Руда и камень выпадают уже переплавленными','Ore and stone drop already smelted',2,(18,10))
e('giant_slayer','Убийца великанов','Giant Slayer','#minecraft:enchantable/sharp_weapon',5,MH,{},'Только с боссов. Против тех, у кого от 60 здоровья: ещё 1% его здоровья за уровень, до +3 за уровень','Bosses only. Against those with 60 health or more: 1% of it more a level, up to +3 a level',1,(25,8),True)
e('executioner','Казнь','Executioner','#minecraft:enchantable/sharp_weapon',3,MH,{},'Только с боссов. Врага, у которого меньше трети жизни, бьёт на 15% сильнее за уровень','Bosses only. Foes below a third of health take 15% more a level',1,(25,10),True)
e('chain_storm','Цепная гроза','Chain Storm','#minecraft:enchantable/sharp_weapon',3,MH,{},'Только с боссов. Удар иногда бьёт молнией ещё в 2–4 врагов рядом','Bosses only. A blow sometimes sends lightning into 2–4 more foes',1,(25,10),True)
e('soul_harvest','Жатва душ','Soul Harvest','#minecraft:enchantable/sharp_weapon',3,MH,{},'Только с боссов. Убитый враг лечит тебя и даёт больше опыта','Bosses only. The slain heal you and give more experience',1,(25,10),True)
e('titan_guard','Оплот титана','Titan Guard',AR+'armor',4,['armor'],{'minecraft:damage_protection':[{'effect':{'type':'minecraft:add','value':lin(1.5,1.)}}]},'Только с боссов. Защита от любого урона, складывается с обычной «Защитой»','Bosses only. Protection from everything, adds to ordinary Protection',1,(25,10),True)
com=[n for n,b in E.items() if not b];bos=[n for n,b in E.items() if b]
for f in('in_enchanting_table','non_treasure','tradeable'):tag(f'minecraft/tags/enchantment/{f}',*com)
tag('minecraft/tags/enchantment/on_random_loot',*com);tag('minecraft/tags/enchantment/treasure',*bos);tag(f'{M}/tags/enchantment/boss',*bos)
for l in '''fumigation|Урон по паукам, насекомым и прочим членистоногим|More damage to spiders, insects and their kin
venomous|Удар может отравить|Blows may poison
webbing|Удар может опутать и замедлить|Blows may entangle and slow
bloodthirst|Удар может вылечить тебя|Blows may heal you
contagion|Удар может заразить гнилью|Blows may infect with rot
long_sting|Бьёшь дальше|You strike further
frenzy|Оружие бьёт быстрее|The weapon strikes faster
burrower|Копаешь быстрее и чуть дальше|Dig faster and a little further
chitinous|Больше брони и стойкости|More armour and toughness
web_guard|Меньше урона от пауков и насекомых|Less damage from spiders and insects
nettle_hairs|Обидчик может отравиться и ослабнуть|Attackers may be poisoned and weakened
queen_will|Больше здоровья|More health
hunter_eye|Видишь в темноте|You see in the dark
silent_legs|Быстрее крадёшься и ходишь|Sneak and walk faster
gliding|Падаешь мягче, прыгаешь дальше|Softer falls, longer jumps
last_molt|Тебя трудно сдвинуть, +2 брони|Hard to move, +2 armour'''.split('\n'):n,r,x=l.split('|');AB(M,n,r,x)
for l in '''protection|Меньше любого урона|Less damage of every kind
fire_protection|Меньше урона от огня и лавы|Less damage from fire and lava
feather_falling|Меньше урона от падения|Less damage from falls
blast_protection|Меньше урона от взрывов|Less damage from explosions
projectile_protection|Меньше урона от стрел и снарядов|Less damage from arrows and shots
respiration|Дольше дышишь под водой|Breathe longer under water
aqua_affinity|Под водой копаешь как на суше|Dig under water as on land
thorns|Обидчик ранится сам|Attackers hurt themselves
depth_strider|Быстрее ходишь по дну|Walk faster under water
frost_walker|Вода под ногами замерзает|Water freezes under your feet
binding_curse|Проклятие: вещь не снять до смерти|A curse: it stays on until death
soul_speed|Быстрый бег по песку и почве душ|Run fast on soul sand and soil
swift_sneak|Быстрее ходишь крадучись|Move faster while sneaking
sharpness|Больше урона в ближнем бою всем|More melee damage to everyone
smite|Больше урона нежити: зомби, скелетам|More damage to the undead
bane_of_arthropods|Больше урона паукам и насекомым, замедляет их|More damage to spiders and insects, slows them
knockback|Удар отбрасывает|Blows push back
fire_aspect|Удар поджигает|Blows set on fire
looting|Больше добычи с мобов|More loot from mobs
sweeping_edge|Размашистый удар сильнее бьёт соседей|Sweeps hurt those nearby more
efficiency|Инструмент копает быстрее|The tool digs faster
silk_touch|Блок выпадает целиком, даже стекло и руда|Blocks drop whole, even glass and ore
unbreaking|Вещь служит дольше|The thing lasts longer
fortune|Больше добычи из руды|More from ore
power|Стрелы бьют сильнее|Arrows hit harder
punch|Стрелы отбрасывают|Arrows push back
flame|Стрелы поджигают|Arrows set on fire
infinity|Хватает одной обычной стрелы|One ordinary arrow is enough
luck_of_the_sea|Чаще ловишь сокровища|More treasure when fishing
lure|Рыба клюёт быстрее|Fish bite sooner
loyalty|Трезубец возвращается в руку|The trident returns
impaling|Трезубец сильнее бьёт морских|The trident hurts sea creatures more
riptide|В воде и под дождём трезубец уносит тебя с собой|In water and rain the trident carries you
channeling|В грозу трезубец бьёт молнией|In a storm the trident calls lightning
multishot|Три болта за раз|Three bolts at once
quick_charge|Арбалет заряжается быстрее|The crossbow loads faster
piercing|Болт проходит сквозь нескольких|Bolts pass through several foes
density|Булава бьёт сильнее с большой высоты|The mace hits harder from higher falls
breach|Булава пробивает броню|The mace pierces armour
wind_burst|Удар булавы подбрасывает тебя вверх|A mace blow throws you up
mending|Опыт чинит вещь|Experience repairs it
vanishing_curse|Проклятие: вещь исчезает при смерти|A curse: it vanishes on death'''.split('\n'):n,r,x=l.split('|');AB('minecraft',n,r,x)
nm(f'about.{M}.more','Shift: что дают чары','Shift: what the enchantments do')
# ---- what takes which enchantment
AM='sun_greatsword serpent_spear heaven_mace scarab_maul ice_greatsword goblin_cleaver star_spear'.split();TL='twin_pick luck_pick swift_axe quarry_spade'.split();BW='bone_longbow twin_bow star_bow'.split();XB='siege_crossbow hive_crossbow ember_crossbow'.split();SH='tower_shield thorn_shield frost_shield sun_shield'.split()
T='minecraft/tags/item/'
for g in('sword','sharp_weapon','weapon'):tag(T+'enchantable/'+g,*AM)
tag(T+'enchantable/sharp_weapon','swift_axe');tag(T+'enchantable/weapon','swift_axe');tag(T+'enchantable/durability',*AM,*TL,*BW,*XB,*SH);tag(T+'enchantable/bow',*BW);tag(T+'enchantable/crossbow',*XB);tag(T+'pickaxes','twin_pick','luck_pick');tag(T+'axes','swift_axe');tag(T+'shovels','quarry_spade')
for g in('pickaxe','axe'):tag(f'minecraft/tags/block/mineable/{g}',*(('master_anvil','rune_altar','salvage_bench') if g=='pickaxe' else ()))
# ---- small things
from items import *
import arms26 as X
def put(n,f):
    class L:
        def __init__(q,s,k=.84):q.L=X.Less(s,k)
    a=S16(lambda s:f(X.Less(s,.84)));Image.fromarray(a).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}});return a
RP.update(pie=H('3a1a08 6a3410 9c5a20 c8863c e4b068 f4d49c fff0cc ffffff'),cu=H('2c1008 5c2414 90421e c0683a dc9060 f0b890 fcdcc0 ffffff'))
def apple(m,leaf,extra=None):
    def f(s):
        s.ell((-2.3,-1,0),(4.6,5.6,4.4),m,.9);s.ell((2.3,-1,0),(4.6,5.6,4.4),m,.9);s.tube([(0,4,0),(.5,6,.4),(1.6,8,0)],[.9,.8,.7],wood,.2);s.tube([(1,5.6,.6),(3.6,7.4,.8),(6.4,6.6,.2)],[.5,1.7,.3],leaf,.2);s.ell((-3.2,1.6,3.6),(1.1,1.5,.5),mat('silk',0,bias=.3),.2);extra and extra(s)
    return f
mo_=mat('moon',.05,.5,spec=1.2,bias=.14);ci_=mat('fire',.1,.5,spec=.9);vo_=mat('steel',.15,.5,spec=1.1,bias=.02);lf=mat('moss',.1,.6,bias=.2);wg=X.wgd;fz=X.frz;gm=mat('gold',.1,.5,spec=.9)
pie=mat('pie',.12,.6,spec=.3);cu=mat('cu',.1,.5,spec=1.);bowl=mat('wood',.2,.8,ring=.3,rfreq=1.4)
I=dict(moon_apple=apple(mo_,fz),blood_apple=apple(mat('blood',.1,.5,spec=1.1,bias=.1),mat('black',.1)),ember_apple=apple(ci_,mat('black',.1),lambda s:[s.tube([(-4,-2,3.6),(-1,-3.6,4.4),(2,-1,4.4),(4.4,-3,3.4)],[.6]*4,mat('black',.1),.1)]),frost_apple=apple(fz,X.ice,lambda s:[s.cry((x,-5,1),(x*1.3,-8,1),1.1,X.ice,5) for x in(-3,0,3)]),void_apple=apple(vo_,mat('vio',0,spec=.8,glow=1,bias=.1),lambda s:s.ell((0,-1,4.4),(1.5,2.6,.8),mat('vio',0,spec=.8,glow=1,bias=.1),.1)),titan_apple=apple(wg,lf,lambda s:(s.tube([(-4.6,2.6,2),(0,1.4,4.6),(4.6,2.6,2)],[1.,1.1,1.],mat('dks',.1,.5,spec=1.),.1),s.ell((0,1.4,5.4),(1.5,1.5,.8),gor,0))),
 hunter_pie=lambda s:(s.ell((0,-2.4,0),(7.4,3.6,5),pie,.3),s.ell((0,.6,1),(6.4,3.,4.6),mat('meat' if 'meat' in RP else 'blood',.3,.7,bias=-.05),.3),[s.tube([(x-2.6,-.6,4),(x,2.4,5),(x+2.6,2.,3)],[.8]*3,pie,.1) for x in(-3.2,0,3.2)],s.tube([(-7,.2,2),(0,-1.6,5),(7,.2,2)],[1.2]*3,pie,.1)),
 dragon_soup=lambda s:(s.ell((0,-2,0),(7.2,5.4,5),bowl,.2),s.ell((0,1.6,1.6),(6.2,2.2,4.4),ci_,.1),s.ell((-2,2.2,4),(1.5,1.1,1),mat('blood',.1,.5),.1),s.ell((2.4,1.8,4.4),(1.3,.9,1),lf,.1),s.tube([(0,4.6,1),(1,6.4,1),(-.4,8,1)],[.5,.5,.2],mat('silk',0,bias=.2),0)),
 honey_cake=lambda s:(s.ell((0,-1,0),(6.6,5.8,2.6),pie,.3),[s.ell((3.9*C(u),-1+3.4*S(u),2.4),(1.1,1.1,.8),amb,.1) for u in np.arange(6)*1.047],s.ell((0,-1,2.8),(1.7,1.7,1),mat('amber',.05,spec=1.2,bias=.1),.1)),
 miner_ration=lambda s:(s.box((0,-2,0),(6.4,4.2,3.4),X.lt,rd=.6),s.tube([(-6.6,-1,3.4),(6.6,-1,3.4)],[.8,.8],iron,0),s.ell((-2.6,3.6,1),(2.8,2.4,2.2),pie,.2),s.ell((2.6,3.4,1),(2.5,2.2,2),mat('blood',.2,.5,bias=.05),.2),s.tube([(4,4,1),(6.4,7.4,1)],[1,1],bone,.2)),
 old_gear=lambda s:([s.box((6.4*C(u),6.4*S(u),0),(1.5,1.5,1.5),cu,rot=u,rd=.3) for u in np.arange(8)*.7854],s.tube([(4.6*C(u),4.6*S(u),.4) for u in np.linspace(0,6.2832,17)],[1.8]*17,cu,.2,n=40),s.ell((0,0,.6),(1.9,1.9,1.5),mat('iron',.1,.5,spec=1.),.1),[s.tube([(1.4*C(u),1.4*S(u),.6),(4*C(u),4*S(u),.6)],[.8,.8],cu,0) for u in(.4,2.5,4.6)]),
 steam_core=lambda s:(s.ell((0,0,0),(4.6,4.6,4.2),ci_,.2),[s.tube([(-6,y,0),(0,y*1.1,4.6),(6,y,0)],[1.3]*3,cu,.1) for y in(-3.6,3.6)],s.tube([(0,-7,0),(0,-5,2)],[2.2,2.6],cu,.1),s.tube([(0,7,0),(0,5,2)],[2.2,2.6],cu,.1),[s.ell((x,y,3.6),(.9,.9,.7),gm,0) for x in(-4.6,4.6) for y in(-3.6,3.6)]),
 house_scroll=lambda s:(s.box((0,0,0),(5.2,5.6,1),mat('silk',.08,.5,bias=.12),rd=.3),[s.tube([(-7,y,1),(7,y,1)],[1.7,1.7],gm,.1) for y in(6,-6)],s.tri((-3.6,.4,1.6),(3.6,.4,1.6),(0,3.6,1.6),mat('blood',.05,.4),.5),s.box((0,-1.8,1.4),(2.4,2.,.6),bowl,rd=.1),s.ell((0,-2.4,2.3),(.7,1.1,.4),mat('black',0),0)))
ic=[(n,put(n,f)) for n,f in I.items()]
sh=Image.new('RGB',(len(ic)*84,84),(120,124,132))
for i,(n,a) in enumerate(ic):q=Image.fromarray(a).resize((80,80),0);sh.paste(q,(i*84+2,2),q)
sh.save('/tmp/i26.png')
for k in MC:J(A+f'items/jewel_{k}.json',{'model':{'type':'minecraft:model','model':N(f'item/jewel_{k}')}});J(A+f'models/item/jewel_{k}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/jewel_{k}')}})
# ---- windows, in the wood and gold of the others
P=np.array(Image.open(A+'textures/gui/sprites/menu/panel.png').convert('RGBA'))
def save(n,im):Image.fromarray(im.clip(0,255).astype(np.uint8)).save(A+f'textures/gui/{n}.png')
im=panel(256,224,31);bag(im,48,142);slot(im,17,32);slot(im,17,74);well(im,80,22,76,82);[slot(im,84+i%3*24,30+i//3*24) for i in range(9)];save('salvage_bench',im)
im=panel(256,224,32);bag(im,48,142);slot(im,17,32);slot(im,17,74);well(im,42,20,206,107);save('rune_altar',im)
im=panel(256,224,33);bag(im,48,142);slot(im,62,62);slot(im,116,62);slot(im,172,58,24,24,(52,34,30));im[68:72,88:106,:3]=(190,140,70);im[60:80,95:99,:3]=(190,140,70);im[68:72,142:160,:3]=(190,140,70);[im.__setitem__((slice(64+i,76-i),160+i,slice(0,3)),(190,140,70)) for i in range(6)];save('master_anvil',im)
p=A+'textures/gui/jewels.png';j=np.array(Image.open(p).convert('RGBA'))
if (j[214:230,192:208,3]>0).sum()==0:
    j[88:108,138:158]=j[88:108,116:136];c=j[214:230,0:192].reshape(-1,4);c=c[c[:,3]>0][0]
    for y,r in enumerate('...####...|..#....#..|.########.|##########|#.######.#|##########|##......##|##.####.##|##......##|.########.'.split('|')):
        for x,q in enumerate(r):
            if q=='#':j[217+y,195+x]=c
    Image.fromarray(j).save(p)
# ---- the benches themselves
t=dict(s='minecraft:block/polished_blackstone',b='minecraft:block/polished_blackstone_bricks',g='minecraft:block/gold_block',n='minecraft:block/netherite_block',i='minecraft:block/iron_block',w='minecraft:block/dark_oak_planks',l='minecraft:block/stripped_dark_oak_log',d='minecraft:block/obsidian',p='minecraft:block/purple_stained_glass',a='minecraft:block/amethyst_block',k='minecraft:block/smooth_stone',c='minecraft:block/copper_block',e='minecraft:block/shroomlight',particle='minecraft:block/polished_blackstone')
def UV(f,to):
    w,h,d=[min(16,abs(b-a)) for a,b in zip(f,to)];o=lambda a,n:max(0,min(16-n,a%16 if 0<=a<16 else 0));r=lambda u,v,a,b:[round(u,3),round(v,3),round(u+a,3),round(v+b,3)];x,y,z=o(f[0],w),o(16-to[1],h),o(f[2],d)
    return dict(north=r(x,y,w,h),south=r(x,y,w,h),east=r(z,y,d,h),west=r(z,y,d,h),up=r(x,z,w,d),down=r(x,z,w,d))
def B(f,to,tx,rot=None,**k):
    uv=UV(f,to);return {'from':f,'to':to,'faces':{d:{'uv':uv[d],'texture':'#'+k.get(d,tx)} for d in('north','south','east','west','up','down')},**({'rotation':dict(origin=rot[0],axis=rot[1],angle=rot[2])} if rot else {})}
MO=dict(
 salvage_bench=[B([x,0,z],[x+3,10,z+3],'l') for x in(0,13) for z in(0,13)]+[B([1,3,1],[15,4.5,15],'w'),B([0,10,0],[16,13,16],'w'),B([-.3,11,-.3],[16.3,12,16.3],'i'),B([6.9,8,3],[9.1,19,14],'k'),B([6.7,9.4,1.4],[9.3,17.6,15.6],'k'),B([4.6,13,7.2],[6.6,15.6,9.8],'i'),B([9.4,13,7.2],[11.4,15.6,9.8],'i'),B([3.4,13.8,8],[13,14.8,9],'i'),B([12.6,13.2,7.6],[13.6,17.4,9.4],'c'),B([1,13,2],[4,13.6,7],'i'),B([1.6,13,10],[3,15,14],'c',([2,13,12],'y',22.5))],
 rune_altar=[B([1,0,1],[15,2,15],'b'),B([2.5,2,2.5],[13.5,3.5,13.5],'g'),B([4,3.5,4],[12,10,12],'d'),B([1,10,1],[15,12.5,15],'s',up='b'),B([.6,11,.6],[15.4,12,15.4],'g'),B([4,12.5,5],[12,13.6,11],'w'),B([4.4,13.6,5.4],[7.8,14.4,10.6],'k',([8,13.6,8],'z',-22.5)),B([8.2,13.6,5.4],[11.6,14.4,10.6],'k',([8,13.6,8],'z',22.5))]+[B([x,12.5,z],[x+2,17-abs(x-7)*.1,z+2],'a') for x in(1.4,12.6) for z in(1.4,12.6)]+[B([x+.4,17,z+.4],[x+1.6,19,z+1.6],'e') for x in(1.4,12.6) for z in(1.4,12.6)]+[B([7.4,4.5,3.6],[8.6,9,4],'e'),B([7.4,4.5,12],[8.6,9,12.4],'e')],
 master_anvil=[B([1,0,1],[15,3,15],'n'),B([.7,.8,.7],[15.3,1.8,15.3],'g'),B([3,3,4],[13,5,12],'s'),B([5,5,5.6],[11,9.4,10.4],'n'),B([4.7,6.6,5.3],[11.3,7.8,10.7],'g'),B([1,9.4,3.4],[15,15,12.6],'n'),B([.8,13.2,3.2],[15.2,14.2,12.8],'g'),B([-4,11,5.6],[1,14.4,10.4],'n'),B([-7,12.4,6.8],[-4,14.2,9.2],'n'),B([15,11.6,4.6],[18,14.8,11.4],'n'),B([6.6,10.4,3],[9.4,13,3.4],'e'),B([6.6,10.4,12.6],[9.4,13,13],'e'),B([9,15,6.4],[13,16.8,9.4],'i'),B([4.6,15.4,7.4],[9,16.4,8.4],'l')])
ro=dict(north=0,east=90,south=180,west=270)
DISP={'gui':{'rotation':[30,225,0],'translation':[0,-.6,0],'scale':[.56]*3},'ground':{'translation':[0,3,0],'scale':[.25]*3},'fixed':{'scale':[.5]*3},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.375]*3},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.4]*3},'firstperson_lefthand':{'rotation':[0,225,0],'scale':[.4]*3}}
def state(n,mk):J(A+f'blockstates/{n}.json',mk)
for n,el in MO.items():
    used={f['texture'][1:] for q in el for f in q['faces'].values()}|{'particle'};J(A+f'models/block/{n}.json',{'parent':'minecraft:block/block','textures':{k:v for k,v in t.items() if k in used},'elements':el,'display':DISP});state(n,{'variants':{f'facing={f}':{'model':N('block/'+n),**({'y':y} if y else {})} for f,y in ro.items()}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N('block/'+n)}})
    J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
# a pack on the ground: the same shape for the six, each in its own stuff
ST=[('brown_wool','stripped_oak_log','iron_block'),('white_wool','light_gray_wool','iron_block'),('black_wool','polished_blackstone','gold_block'),('red_wool','netherite_block','gold_block'),('blue_wool','dark_oak_planks','gold_block'),('gray_wool','netherite_block','diamond_block')];va={}
for i,(a,b,c) in enumerate(ST):
    w=i*.2;J(A+f'models/block/lying_pack_{i}.json',{'parent':'minecraft:block/block','textures':{'a':'minecraft:block/'+a,'b':'minecraft:block/'+b,'c':'minecraft:block/'+c,'particle':'minecraft:block/'+a},'elements':[B([3-w,0,4],[13+w,10,12],'a'),B([2.6-w,8,3.4],[13.4+w,12+w,12.4],'b'),B([4,1,2],[12,6.5,4],'a'),B([4,5.5,1.6],[12,7.2,4],'b'),B([7.3,4.6,1.2],[8.7,6.6,1.7],'c'),B([7,7.4,3],[9,9.6,3.5],'c'),B([1.4-w,1,5.5],[3-w,6,10.5],'b'),B([13+w,1,5.5],[14.6+w,6,10.5],'b'),B([5,0,12],[6.4,11,12.7],'b'),B([9.6,0,12],[11,11,12.7],'b'),B([6,12+w,7],[10,13+w,8],'b')]})
    for f,y in ro.items():va[f'facing={f},size={i}']={'model':N(f'block/lying_pack_{i}'),**({'y':y} if y else {})}
state('lying_pack',{'variants':va})
# ---- recipes of the kitchen
def shape(n,pat,key,c=1):J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':pat,'key':{a:(b if b[0]=='#' else N(b)) for a,b in key.items()},'result':{'id':N(n),'count':c}})
for n,m in(('moon','moonsilver_ingot'),('blood','bloodstone'),('ember','cinderite_ingot'),('frost','minecraft:blue_ice'),('void','voidsteel_ingot')):shape(n+'_apple',[' # ','#A#',' # '],{'#':m,'A':'minecraft:golden_apple'})
shape('titan_apple',['HSH','SAS','HSH'],{'S':'lord_seal','H':'minecraft:gold_block','A':'minecraft:enchanted_golden_apple'})
def less(n,*g,c=1):J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shapeless','category':'food','ingredients':[N(x) for x in g],'result':{'id':N(n),'count':c}})
less('hunter_pie','minecraft:cooked_beef','minecraft:cooked_mutton','minecraft:brown_mushroom','minecraft:egg','minecraft:wheat','minecraft:wheat');less('dragon_soup','minecraft:bowl','minecraft:cooked_porkchop','minecraft:blaze_powder','minecraft:carrot','minecraft:potato');less('honey_cake','minecraft:honey_bottle','minecraft:wheat','minecraft:wheat','minecraft:sugar',c=3);less('miner_ration','minecraft:bread','minecraft:cooked_chicken','minecraft:dried_kelp','minecraft:apple',c=2)
# ---- loot: gears in the chests of the places, the enchantments of lords in their prizes
for n in 'armory forge treasury sealed mine realm_clockwork realm_organ realm_outpost realm_blackkeep realm_pyrefort barracks'.split():
    f=D+f'loot_table/chests/{n}.json';o=json.load(open(f))
    if 'old_gear' not in json.dumps(o):o['pools'].append({'rolls':1,'entries':[{'type':'minecraft:item','name':N('old_gear'),'weight':6,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':3}}]},{'type':'minecraft:item','name':N('steam_core'),'weight':2},{'type':'minecraft:empty','weight':8 if n not in('realm_clockwork','sealed') else 1}]});J(f,o)
bk=lambda w:{'type':'minecraft:item','name':'minecraft:book','weight':w,'functions':[{'function':'minecraft:enchant_randomly','options':'#'+N('boss')}]}
for n,w,em in(('great',1,1),('mini',1,5)):
    f=D+f'loot_table/spoils/{n}.json';o=json.load(open(f))
    if ':boss' not in json.dumps(o):o['pools'].append({'rolls':1,'entries':[bk(w),{'type':'minecraft:empty','weight':em}]});J(f,o)
for l,a in RU.items():assert l in EN
for f,Lg in(('ru_ru',RU),('en_us',EN)):p=A+f'lang/{f}.json';d=json.load(open(p,encoding='utf8'));d.update(Lg);json.dump(d,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
if __name__=='__main__':
    import re
    src=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Works.java').read();src=src[src.index('PLANS = List.of('):src.index('/** The ones this bench')];bad=[]
    for m in re.finditer(r'plan\((\d), "(\w+)", \d+, "([^"]+)", (.*)\)',src):
        s,mk,rows,key=int(m[1]),m[2],m[3].split('/'),m[4];ks=set(re.findall(r"'(.)'",key));use=set(''.join(rows))-{' '}
        if len(rows)!=s or any(len(r)!=s for r in rows) or not use<=ks or (ks-use):bad.append((mk,rows,use^ks))
        for i in [mk]+[x for x in re.findall(r'"([a-z_:#/]+)"',key) if ':' not in x]:
            if not os.path.exists(A+f'items/{i}.json'):bad.append((mk,i))
    print('bad',bad);print(len(E),'enchantments',len(RU),'words')
