"""1.18: the hunter's craft, the companion, the fortress, the walls that move: words, two pictures, recipes."""
import works
from works import *
from PIL import ImageDraw
import random,math
T=AB.T;T.clear()
def picture():
    r=random.Random(9);W,H=300,212;I=Image.new('RGBA',(512,256));d=ImageDraw.Draw(I);d.rectangle((0,0,W-1,H-1),fill='#0d0a10')
    for _ in range(5200):x,y=r.randrange(W),r.randrange(H);v=r.choice(('#15111a','#1a1520','#110d15','#1f1926'));d.rectangle((x,y,x+r.choice((0,1,2)),y),fill=v)
    c=(W//2,30)
    for i in range(22):a=i*math.pi/11;d.line((c[0],c[1],c[0]+math.cos(a)*330,c[1]+math.sin(a)*330),fill='#262030')
    for k in range(26,330,24):
        q=[(c[0]+math.cos(i*math.pi/11)*(k-(i%2)*5),c[1]+math.sin(i*math.pi/11)*(k-(i%2)*5)) for i in range(23)];d.line(q,fill='#241e2d')
    for x in(54,150,246):
        for y in range(48,176):
            if r.random()<.9:d.point((x-13+int(2*math.sin(y*.2)),y),fill='#2c2434');d.point((x+13+int(2*math.sin(y*.23+1)),y),fill='#2c2434')
    for a,b,q in((0,2,'#3b2a20'),(2,5,'#5a4030'),(5,6,'#2a1c14')):
        for k in range(a,b):d.rectangle((k,k,W-1-k,H-1-k),outline=q)
    for x,y in((3,3),(W-8,3),(3,H-8),(W-8,H-8)):d.rectangle((x,y,x+4,y+4),fill='#b08d57');d.point((x+1,y+1),fill='#f0d8a0')
    for i,(a,b,f) in enumerate((('#2a2430','#3a3342','#17131c'),('#8c6a34','#e8c46a','#241c1a'),('#c8b8a0','#fff0d0','#3a2e38'))):
        x=302+i*22;d.rectangle((x+2,0,x+19,21),fill=a);d.rectangle((x,2,x+21,19),fill=a);d.rectangle((x+3,1,x+18,20),fill=b);d.rectangle((x+1,3,x+20,18),fill=b);d.rectangle((x+3,3,x+18,18),fill=f)
    X=lambda b,s:(302+s*16,24+b*16);L=lambda x,y,q,f:d.line([(x+a,y+b) for a,b in q],fill=f)
    G,g_,D='#fff2cc','#d8b45c','#7a5a24'
    for s in range(5): # blades
        x,y=X(0,s);L(x,y,[(3,12),(12,3)],G);L(x,y,[(4,12),(12,4)],g_);L(x,y,[(2,9),(6,13)],D);L(x,y,[(1,14),(3,12)],D)
        if s==1:L(x,y,[(3,3),(12,12)],G);L(x,y,[(3,4),(11,12)],g_);L(x,y,[(13,9),(9,13)],D)
        if s==2:d.ellipse((x+8,y+8,x+14,y+13),fill='#e8e0d0');d.point((x+10,y+10),fill='#201010');d.point((x+12,y+10),fill='#201010')
        if s==3:
            for q in((11,9),(12,10),(10,10),(11,11),(11,12)):d.point((x+q[0],y+q[1]),fill='#e04848')
            d.point((x+11,y+8),fill='#e04848')
        if s==4:
            for a in range(5):L(x,y,[(10+a%2,8+a),(14,8+a)],['#ffe28a','#ffd268','#ffb040','#ffd268','#ffe28a'][a])
    S,s_='#f4eefc','#a89cc0'
    for s in range(5): # webs
        x,y=X(1,s);n=8
        for i in range(n):a=i*math.pi/4;d.line((x+7.5,y+7.5,x+7.5+math.cos(a)*6.4,y+7.5+math.sin(a)*6.4),fill=s_)
        for k in((3,6) if s<4 else (2,4,6)):d.line([(x+7.5+math.cos(i*math.pi/4)*k,y+7.5+math.sin(i*math.pi/4)*k) for i in range(9)],fill=S)
        if s==1:d.rectangle((x+10,y+10,x+15,y+15),fill=(0,0,0,0));d.line((x+12,y+10,x+12,y+14),fill='#ffe28a');d.line((x+10,y+12,x+14,y+12),fill='#ffe28a')
        if s==2:
            for q in((2,2),(12,2),(2,12),(12,12)):d.rectangle((x+q[0],y+q[1],x+q[0]+1,y+q[1]+1),fill='#e06a50')
        if s==3:d.ellipse((x+5,y+5,x+10,y+10),fill='#c04040',outline='#ffb0a0')
    V_,v_,k_='#d8ff90','#8ad040','#3c6a1c'
    for s in range(5): # drops
        x,y=X(2,s);d.polygon([(x+7,y+1),(x+12,y+9),(x+10,y+13),(x+5,y+13),(x+3,y+9)],fill=v_,outline=k_);d.line((x+6,y+8,x+6,y+11),fill=V_)
        if s==1:d.line((x+1,y+14,x+14,y+14),fill=V_)
        if s==2:d.polygon([(x+12,y+2),(x+15,y+6),(x+12,y+8),(x+10,y+6)],fill=v_,outline=k_);d.polygon([(x+3,y+2),(x+5,y+5),(x+3,y+7),(x+1,y+5)],fill=v_,outline=k_)
        if s==3:
            for q in((1,3),(13,3),(0,11),(14,11),(7,15)):d.rectangle((x+q[0],y+q[1]-1,x+q[0]+1,y+q[1]),fill=V_)
        if s==4:d.rectangle((x+5,y+6,x+10,y+9),fill='#f0ecd8');d.rectangle((x+6,y+10,x+9,y+11),fill='#f0ecd8');d.point((x+6,y+8),fill='#182008');d.point((x+9,y+8),fill='#182008')
    I.save(A+'textures/gui/mastery.png')
def lists():
    J(D+'recipe/war_table.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['MSM','LLL','L L'],'key':{'M':'minecraft:map','S':N('banner_steel'),'L':'#minecraft:planks'},'result':{'id':N('war_table'),'count':1}})
def words_():
    t=lambda k,r,e:nm(k.replace('@',M),r,e)
    t('key.@.mastery','Ремесло охотника','Hunter\'s craft');t('key.@.snare','Поставить силок','Lay a snare')
    for k,r,e in(('title','Ремесло охотника','The Hunter\'s Craft'),('points','Очков: %s','Points: %s'),('earned','Очки охотника: +%s, всего %s. Открой ремесло (клавиша K)','Hunter\'s points: +%s, %s in all. Open the craft (key K)'),('later','Сначала шаг выше','First the step above'),('cost','Цена: %s','Costs %s'),
        ('branch.0','Клинок','The Blade'),('branch.1','Силки','The Snare'),('branch.2','Яд','The Venom'),
        ('step.0.0','Верная рука','A sure hand'),('step.0.0.text','Урон +6%','Damage +6%'),('step.0.1','Две стороны','Both edges'),('step.0.1.text','Урон +12%','Damage +12%'),('step.0.2','Добить','Finish it'),('step.0.2.text','Ещё +25% по тем, у кого меньше трети здоровья','+25% more below a third of health'),('step.0.3','Чужая кровь','Their blood'),('step.0.3.text','Убийство лечит на 1,5 сердца','A kill heals 1.5 hearts'),('step.0.4','Пятый удар','The fifth blow'),('step.0.4.text','Каждый пятый удар вдвое сильнее','Every fifth blow is doubled'),
        ('step.1.0','Силок','A snare'),('step.1.0.text','Клавиша Z: паутина под ногами держит врага','Key Z: a web at your feet holds a foe'),('step.1.1','Второй','A second'),('step.1.1.text','Два силка сразу','Two at once'),('step.1.2','Шипы','Barbs'),('step.1.2.text','Больше урона, пойманный слабеет','More damage, the caught grow weak'),('step.1.3','Добыча','Quarry'),('step.1.3.text','По пойманным +25% урона, силок чаще','+25% damage to the caught, faster to lay'),('step.1.4','Сеть','The net'),('step.1.4.text','Три силка, каждый хватает всех вокруг','Three of them, each takes everybody near'),
        ('step.2.0','Смазать лезвие','Oil the edge'),('step.2.0.text','Удар травит на 3 секунды, даже нежить','Blows poison for 3 seconds, the dead too'),('step.2.1','Густой яд','Thick venom'),('step.2.1.text','Травит 5 секунд','Lasts 5 seconds'),('step.2.2','Привычка','Habit'),('step.2.2.text','Яд копится до трёх раз, тебя отравить нельзя','Stacks three times, and none can poison you'),('step.2.3','Зараза','Contagion'),('step.2.3.text','Смерть отравленного травит соседей','A poisoned death poisons those near'),('step.2.4','Немощь','Frailty'),('step.2.4.text','Отравленный бьёт слабее','The poisoned hit softer')):t('mastery.@.'+k,r,e)
    for i,(r,e) in enumerate((('Рух','Rukh'),('Тенна','Tenna'),('Ошш','Osh'),('Мирра','Mirra'),('Кесс','Kess'),('Вол','Vol'),('Сивва','Sivva'),('Дарг','Darg'),('Нить','Thread'),('Аша','Asha'),('Торм','Torm'),('Луми','Lumi'),('Гек','Gek'),('Иссин','Issin'),('Бор','Bor'),('Шелла','Shella'))):t(f'mate.@.name.{i}',r,e)
    for k,r,e in(('title','%s · ур. %s','%s · lvl %s'),('price','Нужно %s изумрудов в руке и чтобы шестиглазые тебя не боялись','It takes %s emeralds in hand, and the six-eyed must not fear you'),('one','У тебя уже есть напарник','You have a companion already'),('hired','%s идёт с тобой','%s goes with you'),('how','Нажми на него: сумка. Присев: ждать или идти. Едой лечить. Погибнет навсегда.','Use: his bag. Crouching: wait or follow. Food heals. He dies for good.'),('other','Он идёт не с тобой','He goes with somebody else'),('stay','%s ждёт здесь','%s waits here'),('follow','%s идёт за тобой','%s follows you'),('level','%s окреп: уровень %s','%s has grown: level %s'),('dead','%s погиб. Крест стоит на %s %s %s','%s is dead. The cross stands at %s %s %s')):t('mate.@.'+k,r,e)
    for k,r,e in(('none','Рядом нет твоей заставы','No outpost of yours is near'),('poor','Не хватает изумрудов или стали Знамени','Not enough emeralds or banner steel')):t('war.@.'+k,r,e)
    for k,r,e in(('head.0','СТЕНЫ','WALLS'),('head.1','БАЛЛИСТЫ','ENGINES'),('head.2','ЛЮДИ','MEN'),('text.0','Кольцо вокруг заставы: частокол, камень, крепость.','A ring round the outpost: stakes, stone, a fortress.'),('text.1','Башня с баллистой. Стреляет сама.','A tower with a ballista. Shoots by itself.'),('text.2','Щитоносец и охотник в гарнизон.','A guard and a trapper for the garrison.'),('full','Готово','Done'),('might','Отбито штурмов: %s. Каждый следующий сильнее.','Assaults beaten off: %s. The next is stronger.'),('wait','Дань через %s мин','Tribute in %s min'),('ready','Дань собрана, спроси щитоносца','The tribute is ready, ask a guard')):t('fort.@.'+k,r,e)
    t('message.@.shift','Там, откуда ты пришёл, теперь стена','Where you came from there is a wall now')
if __name__=='__main__':
    picture();lists();words_();home.T.clear();home.T.update(T);home.words();print('craft ok',len(T))
