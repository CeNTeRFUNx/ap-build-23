"""The Lullaby: words of the journal in two languages, its drawings, icons, the nest. `python3 story.py art` redraws the pictures."""
import json,os,sys
import numpy as np
from PIL import Image
M='arachnophobia_nightmare';R_='/home/claude/work/mod/src/main/resources/';A=R_+f'assets/{M}/';D=R_+f'data/{M}/';N=lambda x:x if ':' in x else f'{M}:{x}'
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
C=[(('Сон','The Dream'),
('Опять этот потолок. Я лежу, а он дышит. За стеной кто-то тихо поёт, и пока звучит песня, они не двигаются.\nСегодня песня сбилась на полуслове.\nУтром на подушке лежала эта тетрадь. Почерк мой. Я её не писал.',
 'That ceiling again. I lie still and it breathes. Someone sings behind the wall, and while the song lasts they do not move.\nTonight the song broke off mid-word.\nIn the morning this notebook lay on my pillow. The handwriting is mine. I never wrote it.'),
('Найди катакомбы под землёй. Шёлковый компас знает дорогу.','Find the catacombs below. A silk compass knows the way.')),
(('Под полом','Under the Floor'),
('Кирпич здесь тёплый. Его не обжигали, его растили. В нишах горят свечи, и кто-то меняет их каждую ночь.\nЯ насчитал двадцать коконов. Потом один из них насчитал меня.\nУ логова есть хозяин. Он сидит и ждёт, пока ему споют. Ему давно никто не поёт.',
 'The brick is warm. Nobody baked it, it was grown. Candles burn in the niches and someone replaces them every night.\nI counted twenty cocoons. Then one of them counted me.\nThe lair has a master. He sits waiting for a song. Nobody has sung to him for a long time.'),
('Убей хозяина на троне и забери ключ логова.','Kill the one on the throne and take the lair key.')),
(('Ключ','The Key'),
('Ключ вырезан из зуба. Он подходит к сундукам с печатью, но это не главное. Главное, что теперь они меня слышат.\nНить не обрывается. Она уходит туда, где её начали. Рама из паутины, яд вместо огня. Шаг, и ты дома. Только дом не твой.',
 'The key is carved from a tooth. It fits the sealed chests, but that is not the point. The point is that now they hear me.\nA thread never breaks. It goes back to where it was started. A frame of web, venom instead of fire. One step and you are home. The home is not yours.'),
('Сложи раму из паутинных блоков и зажги её сердцем яда.','Build a web frame and light it with a venom heart.')),
(('Где начинается нить','Where the Thread Begins'),
('Неба здесь нет. Есть потолок, до которого не долетает свет.\nПевших было трое. Каждому досталась своя земля и своя строчка. Они сошли с ума по очереди, и строчки съели их изнутри.\nПока чудовища держат слова во рту, песню не собрать.',
 'There is no sky here, only a ceiling the light never reaches.\nThree used to sing. Each had a land and a line of the song. They went mad one after another, and the lines ate them from inside.\nWhile monsters hold the words in their mouths, the song cannot be put together.'),
('Убей трёх разных боссов.','Kill three different bosses.')),
(('Хор молчит','The Choir Is Silent'),
('Теперь я знаю слова. Лучше бы не знал.\nЭто колыбельная не для ребёнка. Она для того, что лежит под всеми мирами сразу. Её пели тысячу лет, чтобы оно не вспомнило, что у него есть ноги.\nВнизу спит её первенец. Он проснётся, если подойти. И если не подойти, тоже.',
 'Now I know the words. I wish I did not.\nThis lullaby was never meant for a child. It is for the thing that lies under all the worlds at once. They sang it for a thousand years so that it would not remember it has legs.\nHer firstborn sleeps below. He wakes if you come near. He wakes if you do not.'),
('Найди зал Спящего в мире паутины.','Find the hall of the Sleeper in the web world.')),
(('Спящий','The Sleeper'),
('Он был размером с дом и плакал, когда умирал. Тихо, на два голоса, как старые двери.\nВнутри него я нашёл карту. Остров в пустоте, столбы и чёрный дракон. Дракон обведён. Рядом моим почерком одно слово: «крышка».',
 'He was the size of a house and he wept while he died. Quietly, in two voices, like old doors.\nInside him I found a map. An island in the void, pillars and a black dragon. The dragon is circled. Next to it one word in my own hand: "lid".'),
('Отправляйся в Край и рани дракона.','Go to the End and wound the dragon.')),
(('Крышка','The Lid'),
('Дракон не сторожил остров. Он лежал на дыре.\nОна выбиралась долго. Сначала ноги, потом ещё ноги, потом голос. Она поёт ту же песню, только с другого конца.\nЯ не помню, как звали мою мать. Кажется, она тоже этого не помнит.',
 'The dragon did not guard the island. It lay on the hole.\nShe took a long time to climb out. First the legs, then more legs, then the voice. She sings the same song from the other end.\nI cannot remember my mother\'s name. I think she cannot either.'),
('Усыпи Мать Пустоты навсегда.','Put the Mother of the Void to sleep for good.')),
(('Колыбельная','The Lullaby'),
('Тихо.\nУ неё в груди была шкатулка. В ней вся песня, от первой ноты до последней. Её завели в день, когда я родился.\nКто-то должен крутить ручку. Кто-то должен не спать.\nЕсли ты это читаешь, тетрадь легла и на твою подушку. Прости. У тебя красивый почерк.',
 'Quiet.\nThere was a music box in her chest. The whole song is in it, first note to last. It was wound on the day I was born.\nSomeone has to turn the handle. Someone has to stay awake.\nIf you are reading this, the notebook lay on your pillow too. I am sorry. You have lovely handwriting.'),
('Заведи шкатулку.','Wind the box.'))]
LAST=[('Она больше не поёт.','She does not sing any more.'),('Восемь ног разжались. Нить ослабла.','Eight legs let go. The thread went slack.'),('Наверху кто-то впервые за тысячу лет спит без снов.','Somewhere above, someone sleeps without dreams for the first time in a thousand years.'),('В шкатулке ещё есть завод.','The box has a few turns left.'),('Кто-то должен не спать.','Someone has to stay awake.'),('КОЛЫБЕЛЬНАЯ','THE LULLABY')]
WH=[('не оборачивайся','do not turn around'),('она слышит, как ты дышишь','she hears you breathe'),('посмотри наверх','look up'),('ты уже был здесь','you have been here before'),('их больше, чем ты насчитал','there are more than you counted'),('пой, пока помнишь','sing while you remember'),('это не твои шаги','those are not your steps'),('свет их не пугает','light does not scare them'),('останься','stay'),('одна сидит у тебя на спине','one of them is on your back'),('мама просила не шуметь','mother asked for silence'),('они спали, пока ты не пришёл','they slept until you came'),('восемь','eight'),('чей это почерк','whose handwriting is this')]
NAMES={f'item.{M}.guide':('Справочник арахнолога','Arachnologist\'s Handbook'),f'item.{M}.guide.tip':('Пути, данжи, рецепты','Paths, dungeons, recipes'),f'item.{M}.ember_heart':('Угольное сердце','Ember Heart'),f'item.{M}.ember_heart.tip':('Нажми на рамку из паутинного камня: откроются Тлеющие земли','Use on a web frame: the Smouldering Wilds open'),f'item.{M}.smoke_censer':('Кадило','Smoke Censer'),f'item.{M}.smoke_censer.tip':('По гнезду: погасить. В воздух: усыпить пауков рядом','On a nest: put it out. In the air: spiders nearby fall asleep'),f'item.{M}.silk_bandage':('Шёлковый бинт','Silk Bandage'),f'item.{M}.silk_bandage.tip':('Лечит 3 сердца, снимает яд','Heals 3 hearts, removes poison'),f'message.{M}.need_ember_heart':('Одной искры мало. Нужно угольное сердце','A spark is not enough. It takes an ember heart'),f'item.{M}.journal':('Тетрадь с подушки','The Pillow Notebook'),f'item.{M}.journal.tip':('Почерк твой','The handwriting is yours'),f'item.{M}.lullaby_box':('Шкатулка колыбельной','Lullaby Box'),f'item.{M}.lullaby_box.tip':('Усыпляет пауков рядом на 20 секунд. Королевы не спят','Spiders nearby sleep for 20 seconds. Queens do not'),f'block.{M}.brood_nest':('Выводок','Brood Nest'),'menu.arachnophobia.music':('Музыка боссов','Boss music')}
def lang():
    for i,f in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));k=f'story.{M}.'
        for n,(t,x,g) in enumerate(C,1):o[k+f'{n}.title']=t[i];o[k+f'{n}.text']=x[i];o[k+f'{n}.goal']=g[i]
        for n,l in enumerate(LAST):o[k+f'last.{n}']=l[i]
        for n,l in enumerate(WH):o[k+f'whisper.{n}']=l[i]
        for n,l in NAMES.items():o[n]=l[i]
        json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
PALI={'.':(0,0,0,0),'#':(30,18,22,255),'a':(86,44,40,255),'b':(124,66,54,255),'c':(160,92,70,255),'p':(226,212,182,255),'q':(192,174,142,255),'g':(206,162,84,255),'h':(244,216,142,255),'d':(140,98,46,255),'r':(178,50,46,255),'v':(92,70,110,255),'w':(214,208,222,255)}
def icon(n,rows):
    a=np.array([[PALI[c] for c in r.ljust(16,'.')] for r in rows],np.uint8);assert a.shape==(16,16,4),(n,a.shape);Image.fromarray(a).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
def items():
    icon('journal',['................','..##########....','.#aabbbbbbbb#...','.#abccccccbb##..','.#abc#..#cbb#q#.','.#abc.##.cbb#p#.','.#ab#####cbb#q#.','.#abc.##.cbb#p#.','.#ab##..##bb#q#.','.#abccccccbb#p#.','.#abbbbbbbbb#q#.','.#aaaaaaaaaa#p#.','.##pqpqpqpqpq##.','..#qpqpqpqpqp#..','...###########..','................'])
    icon('lullaby_box',['................','....######......','...#gddddg#..##.','..#gdvvvvdg##hg#','..#dvw##wvd#.#g#','..#dv#rr#vd#.#d#','..#dvw##wvd##dg#','..#gdvvvvdgggd#.','.##########d##..','.#hggggggggh#...','.#gd#dhhd#dg#...','.#gd##hh##dg#...','.#gddddddddg#...','.#hggggggggh#...','..##########....','................'])
    icon('guide',['................','..##########....','.#vvvvvvvvvv#...','.#v########v##..','.#v#gg##gg#v#q#.','.#v##gggg##v#p#.','.#v#gghhgg#v#q#.','.#v##ghhg##v#p#.','.#v#gghhgg#v#q#.','.#v##gggg##v#p#.','.#v#g#gg#g#v#q#.','.#v########v#p#.','.#vvvvvvvvvv#q#.','.##pqpqpqpqpq##.','..###########...','................'])
    icon('smoke_censer',['.....##.........','....#g##........','....##.#........','.....#..#.......','....#...#.......','...#..w..#......','..#..w...#......','..##.w..##......','..#g####g#......','.#gdhhhhdg#.....','.#ddrrrrdd#.....','.#gdrhhrdg#.....','.#gddrrddg#.....','..#gddddg#......','...######.......','................'])
    icon('silk_bandage',['................','................','....########....','...#pppppppp#...','..#pqppppppqp#..','.#pp#wwwwww#pp#.','.#p#wqqqqqqw#p#.','.#p#wqrrrrqw#p#.','.#p#wqqrrqqw#p#.','.#p#wqqqqqqw#p#.','.#pp#wwwwww#ppp#','..#pqppppppqp#p#','...#pppppppp##p#','....########.#q#','..............#.','................'])
    a=np.asarray(Image.open(A+'textures/item/venom_heart.png').convert('RGBA')).astype(float);l=a[...,:3].max(-1)/255;K=np.array([[46,20,18],[104,38,24],[178,74,34],[226,132,58],[250,206,130.]]);q=np.stack([np.interp(l,np.linspace(0,1,5),K[:,i]) for i in range(3)],-1);Image.fromarray(np.dstack([q,a[...,3]]).clip(0,255).astype(np.uint8)).save(A+'textures/item/ember_heart.png');J(A+'items/ember_heart.json',{'model':{'type':'minecraft:model','model':N('item/ember_heart')}});J(A+'models/item/ember_heart.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/ember_heart')}})
    R=lambda n,o:J(D+f'recipe/{n}.json',o);sl=lambda n,i,c=1:R(n,{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[N(x) for x in i],'result':{'id':N(n),'count':c}});sp=lambda n,pt,k,c=1:R(n,{'type':'minecraft:crafting_shaped','category':'misc','pattern':pt,'key':{a:N(b) for a,b in k.items()},'result':{'id':N(n),'count':c}})
    sl('guide',['minecraft:book','chitin']);sl('silk_bandage',['strong_silk','strong_silk','minecraft:paper'],2);sp('ember_heart',[' E ','EVE',' R '],{'E':'ember_glob','V':'venom_heart','R':'royal_chitin'});sp('smoke_censer',[' C ','IBI',' I '],{'C':'minecraft:chain','I':'minecraft:iron_ingot','B':'moon_bells'})
def saddle():
    r=np.random.default_rng(4);a=np.zeros((48,64,4));n=r.normal(size=(48,64))*7
    def f(x,y,w,h,c,edge=.72):
        z=np.ones((h,w,3))*np.array(c,float);z[0]*=1.18;z[-1]*=edge;z[:,0]*=1.06;z[:,-1]*=.86;a[y:y+h,x:x+w,:3]=z+n[y:y+h,x:x+w,None];a[y:y+h,x:x+w,3]=255
    def cube(u,v,w,h,d,c,top=None):
        f(u+d,v,w,d,top or c);f(u+d+w,v,w,d,[q*.6 for q in c]);f(u,v+d,d,h,[q*.86 for q in c]);f(u+d,v+d,w,h,c);f(u+d+w,v+d,d,h,[q*.8 for q in c]);f(u+2*d+w,v+d,w,h,[q*.92 for q in c])
    le=(112,66,42);red=(134,44,42);bone=(206,190,150);me=(150,146,140)
    cube(0,0,11,1,14,red);cube(0,15,7,2,9,le,(132,80,50));cube(32,15,5,3,2,bone);cube(32,20,7,4,2,le);cube(0,26,1,7,7,red);cube(16,26,1,7,7,red);cube(32,26,1,3,3,me);cube(40,26,1,3,3,me)
    a[1:14,14:25:10,:3]=(202,164,96);a[1,15:24,:3]=(202,164,96);a[13,15:24,:3]=(202,164,96) # gold hem of the cloth
    Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A+'textures/entity/fauna/saddle.png')
def nest():
    T=lambda x:N('block/'+x)
    s=Image.open(A+'textures/block/egg_sac.png').convert('RGBA');a=np.asarray(s).astype(float)
    if a.shape[0]!=a.shape[1]:a=a[:a.shape[1]]
    n=a.shape[0];y,x=np.mgrid[0:n,0:n]/(n-1);v=np.zeros((n,n))
    for k,(cx,cy) in enumerate(((.25,.28),(.72,.30),(.48,.70),(.12,.82),(.88,.80))):v=np.maximum(v,np.clip(1-np.hypot(x-cx,y-cy)/.17,0,1))
    core=a.copy();core[...,:3]=core[...,:3]*(1-.55*v[...,None])+np.array([150,52,44.])*.55*v[...,None];core[...,3]=255;dry=a.copy();g=dry[...,:3].mean(-1,keepdims=True);dry[...,:3]=(dry[...,:3]*.35+g*.65)*np.array([.74,.68,.64]);dry[...,3]=255
    ripe=a.copy();ripe[...,:3]=ripe[...,:3]*(1-.8*v[...,None])*.92+np.array([216,72,44.])*.8*v[...,None];ripe[...,3]=255
    for nm,t in(('brood_nest',core),('brood_nest_dry',dry),('brood_nest_ripe',ripe)):Image.fromarray(t.clip(0,255).astype(np.uint8)).save(A+f'textures/block/{nm}.png')
    B=lambda f,t,tx='#t':{'from':f,'to':t,'faces':{d:{'texture':tx} for d in('north','south','east','west','up','down')}}
    full=[B([3,0,3],[13,9,13]),B([1,0,5],[5,6,11]),B([11,0,4],[15,7,10]),B([5,0,11],[11,6,15]),B([5,0,1],[10,5,5]),B([5,9,5],[11,13,11]),B([2,0,2],[4,3,4],'#s'),B([12,0,12],[14,4,14],'#s'),B([1,0,12],[4,2,15],'#s'),B([12,0,1],[15,2,4],'#s')]
    torn=[B([3,0,3],[13,4,13]),B([1,0,5],[5,5,11]),B([11,0,4],[15,3,10]),B([5,0,11],[11,6,15]),B([5,0,1],[10,2,5]),B([3,4,3],[5,8,6]),B([11,4,9],[13,9,13]),B([2,0,2],[4,3,4],'#s'),B([12,0,12],[14,4,14],'#s')]
    for nm,e,t in(('brood_nest',full,'brood_nest'),('brood_nest_dry',torn,'brood_nest_dry')):J(A+f'models/block/{nm}.json',{'parent':'minecraft:block/block','ambientocclusion':True,'textures':{'t':T(t),'s':T('silk_block'),'particle':T(t)},'elements':e})
    big=[{**q,'from':[max(-1,round(8+(q['from'][0]-8)*1.16,2)),q['from'][1],max(-1,round(8+(q['from'][2]-8)*1.16,2))],'to':[min(17,round(8+(q['to'][0]-8)*1.16,2)),round(q['to'][1]*1.2,2),min(17,round(8+(q['to'][2]-8)*1.16,2))]} for q in full]
    J(A+'models/block/brood_nest_ripe.json',{'parent':'minecraft:block/block','ambientocclusion':True,'textures':{'t':T('brood_nest_ripe'),'s':T('silk_block'),'particle':T('brood_nest_ripe')},'elements':big})
    J(A+'blockstates/brood_nest.json',{'variants':{f'left={i},ripe={r}':{'model':T('brood_nest_dry' if not i else 'brood_nest_ripe' if r=='true' else 'brood_nest')} for i in range(4) for r in('false','true')}});J(A+'items/brood_nest.json',{'model':{'type':'minecraft:model','model':T('brood_nest')}})
    J(D+'loot_table/blocks/brood_nest.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N('strong_silk'),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':2,'max':5}}]}]},{'rolls':1,'entries':[{'type':'minecraft:item','name':N('venom_gland')}],'conditions':[{'condition':'minecraft:random_chance','chance':.5}]},{'rolls':1,'entries':[{'type':'minecraft:item','name':N('lullaby_egg')}],'conditions':[{'condition':'minecraft:random_chance','chance':.03}]}]})
def art():
    import cv2;sys.path.insert(0,'/home/claude/work/v3');os.chdir('/home/claude/work/v3');import gui as G
    os.makedirs(A+'textures/gui/journal',exist_ok=True);r=np.random.default_rng(5);W,H=1152,720
    y,x=np.mgrid[0:H,0:W].astype(np.float32);q=lambda *a:np.clip((G.noise(*a)-G.noise(*a).mean())/G.noise(*a).std(),-2,2);n=.05*q(H,W,70,1)+.022*q(H,W,14,2)+.022*q(H,W,3,3)
    half=np.abs(x-W/2)/(W/2);edge=np.minimum(np.minimum(x-26,W-26-x),np.minimum(y-22,H-26-y))+14*(G.noise(H,W,22,7)-.5)+5*(G.noise(H,W,5,8)-.5);pa=np.clip(edge/2.,0,1);cover=np.clip(np.minimum(np.minimum(x-8,W-8-x),np.minimum(y-8,H-8-y))/2.,0,1)
    base=np.array([214,196,160.])*(.95+n)[...,None];gut=np.exp(-(half/.07)**2);base*=(1-.42*gut)[...,None];age=np.clip(1-edge/90,0,1)**2;base=base*(1-.55*age[...,None])+np.array([104,70,42.])*.55*age[...,None]
    for cx,cy,rr in((250,610,64),(930,96,44),(1010,560,86)):d=np.hypot(x-cx,y-cy)+9*G.noise(H,W,16,int(cx));k=np.clip(1-np.abs(d-rr)/7,0,1)*.35+np.clip(1-d/rr,0,1)**.3*.10*(d<rr);base=base*(1-k[...,None])+np.array([112,72,44.])*k[...,None]
    lin=((y-66)%27<1.4)&(y>60)&(y<H-90)&(half>.12)&(half<.93)&(x>W/2);base[lin]*=.90
    hide=np.array([64,30,30.])*(.95+.16*q(H,W,10,9))[...,None];o=hide*(1-pa[...,None])+base*pa[...,None];sh=np.clip(1-np.abs(edge+4)/12,0,1)*(1-pa);o*=(1-.6*sh)[...,None]
    im=np.dstack([o.clip(0,255),cover*255]).astype(np.uint8);im=Image.fromarray(im);from PIL import ImageDraw;ov=Image.new('RGBA',im.size,(0,0,0,0));G.web(ImageDraw.Draw(ov),W-26,22,190,1.62,3.1,8,7,3,(60,40,34,80),2);im=Image.alpha_composite(im,ov);im.resize((768,480),Image.LANCZOS).save(A+'textures/gui/journal/book.png')
    S=576
    def ink(rgb,al,seed,scribble):
        g=cv2.GaussianBlur(rgb.mean(-1)/255.,(0,0),1.2);g=np.clip(g/max(.05,np.percentile(g[al>.5],96)),0,1)**.62;yy,xx=np.mgrid[0:S,0:S].astype(np.float32);wob=6*G.noise(S,S,40,seed)
        h=lambda ang,p,w:(np.abs(((xx*np.cos(ang)+yy*np.sin(ang)+wob)%p)-p/2)<w);t=np.zeros((S,S));t[(g<.78)&h(.8,9,1.3)]=1;t[(g<.55)&h(-.7,8,1.4)]=1;t[(g<.36)&h(.1,6,1.7)]=1;t[g<.17]=1;t*=al>.4
        e=cv2.Canny((g*255*(al>.3)).astype(np.uint8),40,110)/255.;e=np.maximum(e,cv2.Canny((al*255).astype(np.uint8),60,160)/255.);t=np.maximum(t,cv2.dilate(e,np.ones((2,2))));sm=np.clip(cv2.GaussianBlur((al>.3).astype(np.float32),(0,0),26)*1.1-.1*0,0,1)*(1-al)*.28*(.5+G.noise(S,S,18,seed+3));t=np.maximum(cv2.GaussianBlur(t.astype(np.float32),(0,0),.8)*.92,sm)
        L=Image.new('L',(S,S),0);d=ImageDraw.Draw(L);scribble(d);t=np.maximum(t,cv2.GaussianBlur(np.asarray(L).astype(np.float32)/255,(0,0),.7)*.85);t*=np.clip(np.minimum(np.minimum(xx,S-xx),np.minimum(yy,S-yy))/50,0,1);return np.dstack([np.full((S,S),52),np.full((S,S),34),np.full((S,S),28),t*255]).clip(0,255).astype(np.uint8)
    def rays(d):
        for i in range(26):a=i/26*6.283;d.line([(288+np.cos(a)*230,288+np.sin(a)*230),(288+np.cos(a)*275,288+np.sin(a)*275)],fill=150,width=2)
    def thr(d):d.line([(336,0),(342,262)],fill=230,width=3);[d.line([(60+i*70,8),(60+i*70+30,2)],fill=160,width=3) for i in range(7)]
    def web(d):
        for i in range(12):a=i/12*6.283;d.line([(288,288),(288+np.cos(a)*400,288+np.sin(a)*400)],fill=120,width=2)
        for q in range(70,400,42):d.line([(288+np.cos(i/12*6.283)*q*(1 if i%1==0 else .9),288+np.sin(i/12*6.283)*q) for i in range(13)],fill=105,width=2)
    def bricks(d):
        for j in range(12):
            for i in range(9):
                if (i*7+j*3)%4:d.rectangle([i*72-(j%2)*36,j*48,i*72+68-(j%2)*36,j*48+44],outline=70)
    def eyes(d):
        rr=np.random.default_rng(2)
        for _ in range(46):q=rr.uniform(20,556,2);z=rr.uniform(3,9);d.ellipse([q[0]-z,q[1]-z*.6,q[0]+z,q[1]+z*.6],outline=190,width=2);d.ellipse([q[0]-z*.3,q[1]-z*.3,q[0]+z*.3,q[1]+z*.3],fill=220)
    def ring(d):[d.arc([60-q,60-q,516+q,516+q],10+q*3,340-q*5,fill=150,width=3) for q in(0,9,17)]
    def notes(d):
        rr=np.random.default_rng(8)
        for j in range(4):
            for q in range(5):d.line([(0,40+j*140+q*11),(576,30+j*140+q*11)],fill=66,width=1)
            for i in range(9):px,py=30+i*62+rr.uniform(-9,9),38+j*140+rr.integers(0,5)*10;d.ellipse([px-7,py-5,px+7,py+5],fill=150);d.line([(px+6,py),(px+6,py-34)],fill=150,width=2)
    for i,(k,z,fn,kw) in enumerate((('widow',.80,thr,{}),('tarantula',.74,bricks,{}),('reaper',.74,rays,{}),('stalker',.80,web,{}),('twin',.74,eyes,{}),('sleeper',.70,ring,{}),('voidmother',.62,rays,{}),('spiderling',.70,notes,{})),1):
        rgb,al=G.cut(k,S,S,1.7,zoom=z,**kw)
        if i==1:rgb,al=rgb[::-1],al[::-1]
        Image.fromarray(ink(rgb,al,i,fn)).resize((288,288),Image.LANCZOS).save(A+f'textures/gui/journal/page{i}.png');print(k,flush=True)
if __name__=='__main__':
    if 'art' in sys.argv:art()
    lang();items();saddle();nest();print('story ok')
