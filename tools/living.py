"""1.0: events, mutations, the last boss and his world, the warrens: words, recipes, pictures, data."""
import json,numpy as np
from PIL import Image
from dusk import M,R,D,A,N,J
def lang(ru,en):
    for f,o in(('ru_ru',ru),('en_us',en)):
        p=A+f'lang/{f}.json';s=json.load(open(p,encoding='utf8'));s.update(o);J(p,s)
T=dict( # key: ru, en
 **{f'omen.{M}.{k}':v for k,v in{'swarm':('РОЙ ИДЁТ','THE SWARM IS COMING'),'swarm.hint':('Земля шуршит. До рассвета держись стен.','The ground rustles. Stay by your walls until dawn.'),'blood_moon':('КРОВАВАЯ ЛУНА','BLOOD MOON'),'blood_moon.hint':('Всё живое сегодня голодно и быстро. Доживи до утра.','Everything alive is hungry and fast tonight. Live until morning.'),'spider_rain':('ДОЖДЬ ИЗ ПАУКОВ','A RAIN OF SPIDERS'),'spider_rain.hint':('Они спускаются на нитях. Найди крышу.','They come down on threads. Find a roof.'),'moth_eclipse':('ЗАТМЕНИЕ МОТЫЛЬКОВ','ECLIPSE OF MOTHS'),'moth_eclipse.hint':('Крылья закрыли солнце. Это ненадолго.','Wings have covered the sun. It will not last.'),'great_molt':('ВЕЛИКАЯ ЛИНЬКА','THE GREAT MOLT'),'great_molt.hint':('Насекомые слабы и сбрасывают хитин. Собирай.','Insects are weak and shed their chitin. Gather it.'),'caravan':('Рядом встал караван кочевников','A caravan of nomads has stopped nearby'),'over':('Стихло. Ты дожил.','It is quiet. You lived.')}.items()},
 **{f'message.{M}.{k}':v for k,v in{'gift.1':('%s. Кожа зудит изнутри.','%s. Your skin itches from within.'),'gift.2':('%s. Ты слышишь стены.','%s. You hear the walls.'),'gift.3':('%s. Назад дороги почти нет.','%s. There is hardly a way back.'),'gift.other':('Тело уже выбрало другой путь. Сначала очищающий чай.','Your body has chosen another way. Drink the cleansing tea first.'),'gift.full':('Дальше меняться некуда.','There is nothing left to change.'),'gift.gone':('Ты снова человек. Немного жаль.','You are human again. A little pity.'),'known.1':('Изучено: %s. Урон по нему выше на 5%%.','Known: %s. 5%% more damage to it.'),'known.2':('Хорошо изучено: %s. Урон выше на 10%%.','Well known: %s. 10%% more damage.'),'known.3':('Изучено полностью: %s. Урон выше на 20%%.','Fully known: %s. 20%% more damage.'),'womb.awake':('Прародитель проснулся','The Progenitor is awake'),'womb.hearts':('Он кормится сердцами. Разбей их!','It feeds from its hearts. Break them!'),'womb.over':('Тихо. Внизу больше никто не дышит. Зов вернёт тебя домой.','Silence. Nobody breathes below any more. The call will take you home.')}.items()},
 **{f'item.{M}.{k}':v for k,v in{'mutagen_spider':('Мутаген паука','Spider Mutagen'),'mutagen_beetle':('Мутаген жука','Beetle Mutagen'),'mutagen_moth':('Мутаген мотылька','Moth Mutagen'),'mutagen_scorpion':('Мутаген скорпиона','Scorpion Mutagen'),'cleansing_tea':('Очищающий чай','Cleansing Tea'),'progenitor_call':('Зов Прародителя','Call of the Progenitor')}.items()},
 **{f'effect.{M}.gift_{k}':v for k,v in dict(spider=('Тело паука','Body of a Spider'),beetle=('Тело жука','Body of a Beetle'),moth=('Тело мотылька','Body of a Moth'),scorpion=('Тело скорпиона','Body of a Scorpion')).items()},
 **{f'tooltip.{M}.{k}':v for k,v in{'gift_spider':('Скорость, лазание по стенам, на 2-й ступени зрение в темноте','Speed, climbing walls, sight in the dark from step 2'),'gift_spider.price':('Горишь дольше','You burn longer'),'gift_beetle':('Броня, здоровье, тебя трудно сдвинуть','Armour, health, hard to push'),'gift_beetle.price':('Медленнее ходишь','You walk slower'),'gift_moth':('Высокий прыжок, лёгкость. Со 2-й ступени паришь, если присесть в воздухе','High jumps, lightness. From step 2 you glide while sneaking in the air'),'gift_moth.price':('Меньше здоровья','Less health'),'gift_scorpion':('Урон, дальность, ядовитые удары','Damage, reach, venomous blows'),'gift_scorpion.price':('Быстрее голодаешь','You grow hungry faster'),'cleansing_tea':('Снимает мутацию целиком','Takes the whole mutation away'),'progenitor_call':('Используй, чтобы войти в Чрево. Там же используй, чтобы выйти.','Use it to enter the Womb. Use it there to leave.')}.items()},
 **{'gamerule.arachnophobiaEvents':('Arachnophobia: события (Рой, Кровавая луна и другие)','Arachnophobia: events (Swarm, Blood Moon and others)'),'gamerule.arachnophobiaCaves':('Arachnophobia: норы насекомых в новых чанках','Arachnophobia: insect warrens in new chunks'),f'dimension.{M}.womb':('Чрево Прародителя','Womb of the Progenitor')})
def vial(col,glow=None):
    a=np.zeros((16,16,4),np.uint8);O=(34,28,44,255);G=(196,208,216,255);c=np.array(col,float);X=lambda x,y,q:a.__setitem__((y,x),(*np.clip(q[:3],0,255).astype(int),255))
    for y,x0,x1 in((6,6,9),(7,5,10),(8,4,11),(9,3,12),(10,3,12),(11,3,12),(12,3,12),(13,4,11)):
        for x in range(x0,x1+1):X(x,y,O if x in(x0,x1) or y==13 else c*(1.25 if x<=x0+2 and y<11 else .72 if x>=x1-2 or y==12 else 1) if y>7 else G)
    for x in range(5,11):X(x,14,O) if 5<=x<=10 else 0
    for y in(3,4,5):X(6,y,O);X(9,y,O);X(7,y,G);X(8,y,np.array(G)*.8)
    for x in(6,7,8,9):X(x,2,(122,84,52));X(x,1,(150,108,68))
    X(5,9,(255,255,255));X(5,10,np.clip(c*1.6,0,255))
    if glow:[X(x,y,glow) for x,y in glow_]
    return a
glow_=((8,9),(6,11),(9,11),(10,9),(7,10))
def call():
    a=np.zeros((16,16,4),np.uint8);y,x=np.mgrid[0:16,0:16];r=np.hypot((x-7.5)*1.05,y-8);P=np.array([(58,18,28),(104,34,42),(150,58,58),(196,98,84),(228,150,120)]);n=np.random.default_rng(4).random((16,16))
    for j in range(16):
        for i in range(16):
            if r[j,i]<6.3:a[j,i]=(*P[int(np.clip(3.6-(i+j-9)*.24+n[j,i]*.9-(r[j,i]>5.4)*1.6,0,4))],255)
            elif r[j,i]<7.1:a[j,i]=(30,12,20,255)
    for i,j,c in((6,7,(250,240,220)),(7,7,(240,180,60)),(8,7,(20,10,16)),(9,7,(240,180,60)),(10,7,(250,240,220)),(7,6,(250,240,220)),(8,6,(240,180,60)),(9,6,(250,240,220)),(7,8,(250,240,220)),(8,8,(240,180,60)),(9,8,(250,240,220))):a[j,i]=(*c,255)
    for i,j in((5,11),(7,12),(9,12),(11,11)):a[j,i]=(236,222,190,255);a[j+1,i]=(196,176,140,255)
    return a
def go():
    lang({k:v[0] for k,v in T.items()},{k:v[1] for k,v in T.items()})
    P={'mutagen_spider':vial((136,96,190),(210,180,255)),'mutagen_beetle':vial((110,146,70),(200,230,130)),'mutagen_moth':vial((226,160,190),(255,235,245)),'mutagen_scorpion':vial((206,116,48),(255,214,120)),'cleansing_tea':vial((150,196,170)),'progenitor_call':call()}
    for n,a in P.items():
        Image.fromarray(a).save(A+f'textures/item/{n}.png');J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/'+n)}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N('item/'+n)}})
    for g,c in dict(spider=(136,96,190),beetle=(110,146,70),moth=(226,160,190),scorpion=(206,116,48)).items():
        v=vial(c)[1:15,1:15];q=np.zeros((18,18,4),np.uint8);q[2:16,2:16]=v;Image.fromarray(q).save(A+f'textures/mob_effect/gift_{g}.png') if __import__('os').makedirs(A+'textures/mob_effect',exist_ok=True) is None else 0
    sh=lambda n,ing:J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[N(i) for i in ing],'result':{'id':N(n),'count':1}})
    sh('mutagen_spider',['minecraft:glass_bottle','ichor','ichor','strong_silk','strong_silk','fang','minecraft:spider_eye']);sh('mutagen_beetle',['minecraft:glass_bottle','ichor','ichor','chitin','chitin','royal_chitin','minecraft:iron_ingot']);sh('mutagen_moth',['minecraft:glass_bottle','ichor','ichor','moth_silk','moth_silk','minecraft:feather','minecraft:glowstone_dust']);sh('mutagen_scorpion',['minecraft:glass_bottle','ichor','ichor','venom_gland','venom_gland','fang','minecraft:blaze_powder']);sh('cleansing_tea',['minecraft:glass_bottle','minecraft:milk_bucket','calming_tea','minecraft:golden_carrot'])
    J(D+'recipe/progenitor_call.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['SIS','IHI','SIS'],'key':{'S':N('lord_seal'),'I':N('ichor'),'H':N('venom_heart')},'result':{'id':N('progenitor_call'),'count':1}})
    d=json.load(open(D+'dimension_type/web_world.json'));d.update(ambient_light=.45);J(D+'dimension_type/womb.json',d)
    J(D+'dimension/womb.json',{'type':N('womb'),'generator':{'type':'minecraft:flat','settings':{'biome':N('womb'),'lakes':False,'features':False,'layers':[],'structure_overrides':[]}}})
    b=json.load(open(D+'worldgen/biome/web_hollows.json'));b['features']=[];b['carvers']=[] if isinstance(b.get('carvers'),list) else {};b['spawners']={};b['spawn_costs']={};J(D+'worldgen/biome/womb.json',b)
    J(D+'worldgen/configured_feature/warren.json',{'type':N('warren'),'config':{}});J(D+'worldgen/placed_feature/warren.json',{'feature':N('warren'),'placement':[]})
    p=A+'lang/ru_ru.json'
    for f,v in(('ru_ru','Чрево'),('en_us','The Womb')):lang({f'biome.{M}.womb':'Чрево'},{f'biome.{M}.womb':'The Womb'})
    print(len(T),'lines, 6 items')
if __name__=='__main__':go()
