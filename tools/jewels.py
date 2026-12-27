"""Jewels, the Hive Bench, the Gene Table, sixteen enchantments, the windows they open."""
import sys,os,json
sys.path.insert(0,'/home/claude/work/v4')
import numpy as np,cv2
from PIL import Image
M='arachnophobia_nightmare';RS='/home/claude/work/mod/src/main/resources/';A=RS+f'assets/{M}/';D=RS+f'data/{M}/';N=lambda s:s if ':' in s else f'{M}:{s}'
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
RU,EN={},{}
def nm(k,r,e):RU[k]=r;EN[k]=e
KIN=dict(formic=('Рой','Swarm','Три вещи Роя: сила муравья, голод отступает','Three of the Swarm: the strength of an ant, hunger recedes'),lunamoth=('Мотыльки','Moths','Три вещи Мотыльков: видишь в темноте, раны затягиваются','Three of the Moths: you see in the dark and heal slowly'),mantid=('Богомолы','Mantises','Три вещи Богомолов: первый удар по целому врагу в полтора раза сильнее','Three of the Mantises: the first blow on an unhurt foe is half again as strong'),scolo=('Сколопендры','Scolopendra','Три вещи Сколопендр: меньше половины жизни, и ты быстр и крепок','Three of the Scolopendra: below half health you are fast and tough'),serpentine=('Змеи','Serpents','Три вещи Змей: каждое убийство лечит','Three of the Serpents: every kill heals'))
JW=dict(ant_ring=('Кольцо рабочего','Worker Ring','+25% к скорости копания','+25% digging speed'),ant_belt=('Пояс легионера','Legion Belt','+2 брони, +2 стойкости','+2 armour, +2 toughness'),ant_jaws=('Жвала на запястье','Wrist Jaws','+15% урона, удар отбрасывает','+15% damage, blows push'),
 moth_amulet=('Амулет лунного мотылька','Moon Moth Amulet','Выше прыжок, +8 блоков безопасного падения, спокойнее рассудок','Higher jumps, 8 more blocks of safe fall, a calmer mind'),moth_cloak=('Плащ из крыльев','Cloak of Wings','Ты легче, 15% ударов проходят мимо','You weigh less, 15% of blows miss'),moth_ring=('Кольцо пыльцы','Pollen Ring','+1,5 удачи','+1.5 luck'),
 mantis_blades=('Наручи-лезвия','Blade Bracers','+0,6 дальности удара, +8% урона','+0.6 reach, +8% damage'),mantis_cloak=('Плащ-лист','Leaf Cloak','Звери замечают вдвое позже. Замри крадучись, и ты исчезнешь','Beasts notice you from half as far. Sneak and stand still to vanish'),mantis_ring=('Кольцо дуэлянта','Duelist Ring','+12% скорости атаки','+12% attack speed'),
 scolo_belt=('Пояс ста ног','Belt of a Hundred Legs','+12% скорости, шагаешь на целый блок','+12% speed, step up a full block'),scolo_legs=('Лапы за спиной','Legs on the Back','Лазаешь по стенам','You climb walls'),scolo_amulet=('Амулет-ядозуб','Venom Tooth Amulet','+2 сердца, яд и медлительность не берут','+2 hearts, no poison, no slowness'),
 snake_ring=('Кольцо змеи','Snake Ring','Удар отравляет','Blows poison'),snake_amulet=('Око кобры','Cobra Eye','8% урона возвращается жизнью','8% of damage returns as health'),snake_belt=('Пояс сброшенной кожи','Shed Skin Belt','Тебя трудно сдвинуть, горишь вдвое меньше','Hard to move, burns half as long'))
def icons():
    import arms_king as K
    from arms_king import Sculpt,S16,mat,C,S,am,amg,cl,ne,nee,lacq,sc,sce,sn,sg,pe,pee,du,slk,gold,bone,ven,gor,blk,lea,eye
    si=mat('moon',.05,.5,spec=1.1,bias=.1);pit=mat('pit',0)
    def ring(m,gem,gr=2.3,extra=None):
        def f(s):
            s.tube([(4.4*C(u),-1.8+4.2*S(u),0) for u in np.linspace(0,6.2832,15)],[1.15]*15,m,.2,n=28);s.ell((0,3.8,1),(gr,gr,1.8),gem,.2);s.ell((-.7,4.5,2.6),(.6,.5,.4),mat('silk',0,bias=.3));extra and extra(s)
        return f
    def chain(s,m):s.tube([(-6,7.4,0),(-4.6,2.6,0),(0,.6,0),(4.6,2.6,0),(6,7.4,0)],[.55]*5,m,.1,n=18)
    def belt(m,edge,buckle,extra=None):
        def f(s):
            s.tube([(-7,1.4,0),(-3.4,-.6,1.4),(0,-1.2,2),(3.4,-.6,1.4),(7,1.4,0)],[2.5,2.7,2.8,2.7,2.5],m,.4,n=16);[s.tube([(-7,1.4+d,1.8),(-3.4,-.6+d,3),(0,-1.2+d,3.6),(3.4,-.6+d,3),(7,1.4+d,1.8)],[.4]*5,edge,.1,n=16) for d in(2,-2)];s.ell((0,-1.2,4.2),(2.3,2.5,1.2),buckle);extra and extra(s)
        return f
    def cloak(m,trim,deco):
        def f(s):
            s.tri((0,6,0),(-6.6,-6.4,0),(6.6,-6.4,0),m,1.4,.4);[s.tube([(x*.25,5.6,1.2),(x*.7,0,1.6),(x,-6.4,1.2)],[.9,1.1,.8],m,.6) for x in(-5.6,-2,2,5.6)];s.tube([(-3.4,6.2,1),(0,5.2,2),(3.4,6.2,1)],[1.3,1.5,1.3],trim,.3);deco(s)
        return f
    def jaws(s):s.tube([(-6,-4.6,0),(0,-6,1),(6,-4.6,0)],[1.9,2.2,1.9],lea,.4);[(s.tube([(q*3.6,-4,1),(q*6,.6,1),(q*4.6,5,.8),(q*1,7,.4)],[1.9,1.9,1.4,.2],cl,.5,n=14),s.tube([(q*4.6,1.8,1.6),(q*2.2,1.2,1.4)],[.8,.2],bone,.2)) for q in(-1,1)];s.ell((0,-4.6,2.6),(1.7,1.6,1),am)
    def blades(s):s.tube([(-6.4,-6,0),(-1,-2.6,.6)],[2.1,2.3],lacq,.4);s.tube([(-3,-3.6,1.4),(2.4,1.8,1.4),(5.4,7,.8)],[1.6,1.7,.2],ne,.4,n=12);s.tube([(-1.6,-5.4,1.4),(4,-2.4,1.4),(7.2,1.4,.8)],[1.4,1.5,.2],nee,.4,n=12);s.ell((-3.4,-4.2,2.6),(1.2,1.2,.8),sce)
    def legs(s):s.ell((0,0,1),(2.3,2.7,2),sc);s.ell((0,.4,3),(1,1,.6),amg);[s.tube([(q*1.4,y,.6),(q*5,y+2.4,.6),(q*7,y-1.6+(-1.4 if y<0 else .4),.2)],[.95,.8,.15],sc,.3,n=10) for q in(-1,1) for y in(3.2,.4,-3.)]
    def a_moth(s):chain(s,si);[(s.tri((0,-1,0),(q*6.4,1.6,0),(q*5,-3.4,0),pe,1,.3),s.tri((0,-2,0),(q*4,-3.4,0),(q*2.4,-7.4,0),pee,.9,.3),s.ell((q*4,-.6,1),(1,1,.5),amg)) for q in(-1,1)];s.tube([(0,1.2,1),(0,-5,1)],[1.1,.8],slk,.3)
    def a_scolo(s):chain(s,sce);s.tube([(-2,-.6,0),(-2.2,-4,.4),(-.6,-7.4,0)],[1.9,1.5,.2],bone,.4);s.tube([(2,-.6,0),(2.2,-4,.4),(.6,-7.4,0)],[1.9,1.5,.2],bone,.4);s.ell((0,.2,1.4),(3,1.8,1.4),sc);s.ell((0,.3,2.8),(1,.8,.5),ven)
    def a_snake(s):chain(s,gold);s.ell((0,-3,0),(4.6,4,1.6),gold);s.ell((0,-3,1.6),(3.6,2.9,1.2),am);s.ell((0,-3,2.8),(.8,2.7,.6),pit);s.ell((-1.6,-1.8,2.9),(.6,.5,.4),mat('silk',0,bias=.3))
    F=dict(ant_ring=ring(cl,am),moth_ring=ring(si,pe,2.6),mantis_ring=ring(lacq,ne),snake_ring=ring(sn,mat('venom',.05,spec=1.,bias=.0),1.7,lambda s:(s.tube([(-4,1,.6),(-2.6,3.6,1),(0,4,1.4)],[1.3,1.5,1.7],sn,.3),s.ell((.6,4.2,3),(.5,.5,.4),gor))),
     ant_belt=belt(cl,am,amg),scolo_belt=belt(sc,sce,sce,lambda s:[s.tube([(x,-3.4,1),(x*1.1,-6.6,.6)],[.8,.15],sce,.2) for x in(-5.4,-2.6,2.6,5.4)]),snake_belt=belt(sn,sg,mat('gold',.1,.5)),
     moth_cloak=cloak(pe,slk,lambda s:[(s.ell((q*3.4,-1.6,2.6),(1.5,1.9,.6),du),s.ell((q*3.4,-1.6,3.2),(.8,1,.5),amg)) for q in(-1,1)]),mantis_cloak=cloak(ne,lacq,lambda s:[s.tube([(0,4,2),(0,-6,2.2)],[.6,.5],nee,.1)]+[s.tube([(0,y,2.2),(q*4.4*(4.6-y)/10,y-2.6,2)],[.45,.3],nee,.1) for y in(2,-.6,-3.2) for q in(-1,1)]),
     ant_jaws=jaws,mantis_blades=blades,scolo_legs=legs,moth_amulet=a_moth,scolo_amulet=a_scolo,snake_amulet=a_snake)
    import tone;R=[]
    for k in JW:
        a=S16(F[k]).astype(float);a[...,:3]=np.where(a[...,3:]>20,tone.calm(a[...,:3],.35),a[...,:3]);a=a.clip(0,255).astype(np.uint8);Image.fromarray(a).save(A+f'textures/item/jewel_{k}.png');R.append(a)
        J(A+f'items/jewel_{k}.json',{'model':{'type':'minecraft:model','model':N(f'item/jewel_{k}')}});J(A+f'models/item/jewel_{k}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/jewel_{k}')}})
    return R
# ---- windows: dark carved chitin with amber seams
def panel(w,h,seed=0):
    r=np.random.default_rng(seed);im=np.zeros((256,256,4),np.float32);n=cv2.GaussianBlur(r.normal(size=(h,w)).astype(np.float32),(0,0),1.1);n/=n.std();big=cv2.GaussianBlur(r.normal(size=(h,w)).astype(np.float32),(0,0),14);big/=big.std()
    y,x=np.mgrid[0:h,0:w];e=np.minimum(np.minimum(x,w-1-x),np.minimum(y,h-1-y));c=np.array([58,42,42.])+n[...,None]*2.2+big[...,None]*3.5;c=np.where((e<5)[...,None],np.array([86,60,48.])+n[...,None]*3,c);c=np.where((e==0)[...,None],(18,11,16),c);c=np.where((e==1)[...,None],np.where(((x<w/2)&(x<=y)|(y<=x)&(y<h/2))[...,None],(142,102,70),(62,42,38)),c);c=np.where((e==5)[...,None],(24,15,20),c);c=np.where((e==4)[...,None],(170,118,58),c)
    im[:h,:w,:3]=c;im[:h,:w,3]=255
    for cx,cy in((0,0),(w-1,0),(0,h-1),(w-1,h-1)):im[cy,cx,3]=0
    for cx,cy in((5,5),(w-6,5),(5,h-6),(w-6,h-6)):cv2.circle(im,(cx,cy),3,(24,14,18,255),-1);cv2.circle(im,(cx,cy),2,(214,150,66,255),-1);im[cy-1,cx-1,:3]=(255,226,160)
    return im
def slot(im,x,y,w=16,h=16,tint=(34,24,30)):
    im[y-1:y+h+1,x-1:x+w+1,:3]=(98,70,58);im[y-1,x-1:x+w,:3]=(16,10,14);im[y-1:y+h,x-1,:3]=(16,10,14);im[y:y+h,x:x+w,:3]=tint
def bag(im,x,y):
    for r in range(3):
        for c in range(9):slot(im,x+c*18,y+r*18)
    for c in range(9):slot(im,x+c*18,y+58)
def well(im,x,y,w,h,tint=(28,19,26)):
    slot(im,x,y,w,h,tint);g=np.linspace(1.25,.8,h)[:,None,None];im[y:y+h,x:x+w,:3]*=g
def windows():
    G=A+'textures/gui/';im=panel(236,210,1);bag(im,8,128);[slot(im,8 if i<3 else 80 if i<6 else 8+(i-6)*22,20+i%3*22 if i<6 else 90) for i in range(12)];well(im,27,19,50,68);well(im,101,17,126,69,(40,28,34));im[86:100,141:227,:3]=(40,28,34)
    sil=['..#....#..|.#......#.|..#....#..|...####...|....##....|...#..#...|...#..#...|....##....','...####...|..######..|.########.|.########.|.########.|.########.|##########|#..####..#','##########|##########|#..#..#..#|##########|..........|..........|..........|..........','....##....|...#..#...|....##....|..##..##..|.#......#.|.#......#.|..##..##..|....##....','....##....|...#..#...|....##....|..##..##..|.#......#.|.#......#.|..##..##..|....##....','#..#..#..#|.#..##..#.|..#.##.#..|...####...|...####...|..#.##.#..|.#..##..#.|#..#..#..#']
    sil+=['#...##...#|##..##..##|###.##.###|##########|##########|.########.|..........|..........','..#.#.#...|..#.#.#.#.|..#####.#.|..######..|..#####...|..#####...|...###....|..#####...',sil[0],sil[3],sil[3],sil[5]]
    for i,s in enumerate(sil):
        for yy,row in enumerate(s.split('|')):
            for xx,q in enumerate(row):
                if q=='#':im[214+4+yy,i*16+3+xx]=(74,54,56,255)
    Image.fromarray(im.clip(0,255).astype(np.uint8)).save(G+'jewels.png')
    im=panel(256,224,2);bag(im,48,142);well(im,10,19,98,109);well(im,116,20,48,48,(46,32,34));cv2.circle(im,(140,44),20,(74,50,40,255),1,cv2.LINE_AA);well(im,116,71,132,36,(38,26,32));Image.fromarray(im.clip(0,255).astype(np.uint8)).save(G+'hive_bench.png')
    im=panel(176,170,3);bag(im,8,88);slot(im,26,36);slot(im,62,20);slot(im,62,52);slot(im,122,32,24,24,(52,28,30));well(im,82,34,36,22,(30,14,20))
    for a,b in(((44,44),(60,30)),((44,44),(60,58)),((79,30),(82,42)),((79,58),(82,48))):cv2.line(im,a,b,(150,58,50,255),1)
    Image.fromarray(im.clip(0,255).astype(np.uint8)).save(G+'gene_table.png')
    d=np.zeros((36,18,4),np.uint8)
    for k in(0,1):
        p=panel(18,18,4)[:18,:18].copy();p[4:14,4:14,:3]=(30,20,26);b=d[k*18:k*18+18];b[:]=p.clip(0,255).astype(np.uint8);c=(255,214,130,255) if k else (214,156,74,255)
        for x,y in((8,6),(9,6),(7,7),(10,7),(6,9),(11,9),(6,10),(11,10),(7,12),(10,12),(8,13),(9,13),(6,11),(11,11),(7,8),(10,8)):b[y,x]=c
        b[4:6,8:10]=(210,70,60,255)
    Image.fromarray(d).save(G+'door.png')
# ---- the two tables
def tables():
    T=lambda n:N('block/'+n);B=lambda f,t,tex,**k:{'from':f,'to':t,'faces':{d:{'texture':k.get(d,tex)} for d in('north','south','east','west','up','down')},**({'rotation':k['rot']} if 'rot' in k else {})}
    leg=lambda x,z,tex:[B([x,0,z],[x+3,3,z+3],tex),B([x+.5,3,z+.5],[x+2.5,10,z+2.5],tex)]
    a={'parent':'minecraft:block/block','render_type':'cutout','textures':{'c':T('formic_bricks'),'t':T('nursery_comb'),'g':T('formic_lamp'),'b':T('bone_wall') if os.path.exists(A+'textures/block/bone_wall.png') else T('polished_formic'),'particle':T('formic_bricks')},
     'elements':[*leg(0,0,'#c'),*leg(13,0,'#c'),*leg(0,13,'#c'),*leg(13,13,'#c'),B([0,10,0],[16,14,16],'#c',up='#t'),B([3,4,3],[13,10,13],'#t'),B([5.5,1,5.5],[10.5,4,10.5],'#g'),B([1,14,1],[6,15,5],'#b'),B([10,14,2],[14,17,6],'#g'),B([2,14,9],[12,14.6,10.4],'#b',rot={'origin':[7,14,10],'axis':'y','angle':22.5}),B([11.5,14,10.5],[13.5,18,12.5],'#c'),B([11,18,8],[14,20,14],'#b')]}
    b={'parent':'minecraft:block/block','textures':{'c':T('scarlet_bricks'),'t':T('scarlet_tiles'),'g':T('royal_jelly_block'),'m':T('marrow_block'),'e':T('scarlet_lamp'),'particle':T('scarlet_bricks')},
     'elements':[B([1,0,1],[15,4,15],'#c'),B([3,4,3],[13,10,13],'#m'),B([0,10,0],[16,13,16],'#c',up='#t'),B([5,13,5],[11,14,11],'#e'),B([6,14,6],[10,20,10],'#g'),B([5.5,20,5.5],[10.5,21,10.5],'#c'),B([1,13,1],[3,17,3],'#m'),B([13,13,13],[15,18,15],'#m'),B([1,13,12],[4,14,15],'#e'),B([12,13,1],[15,13.6,4],'#e')]}
    for n,m,ru,en in(('hive_bench',a,'Верстак Роя','Hive Bench'),('gene_table',b,'Стол мутаций','Gene Table')):
        m.pop('render_type',0);J(A+f'models/block/{n}.json',m);J(A+f'blockstates/{n}.json',{'variants':{f'facing={d}':{'model':T(n),**({'y':r} if r else {})} for d,r in(('north',0),('east',90),('south',180),('west',270))}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':T(n)}});nm(f'block.{M}.{n}',ru,en)
        J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
        f=RS+'data/minecraft/tags/block/mineable/pickaxe.json';o=json.load(open(f));o['values']=sorted(set(o['values'])|{N(n)});J(f,o)
    sh=lambda n,p,k:J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':p,'key':{a:N(b) for a,b in k.items()},'result':{'id':N(n),'count':1}})
    sh('hive_bench',['RSR','CTC','C C'],{'R':'royal_chitin','S':'strong_silk','C':'chitin','T':'minecraft:smithing_table'});sh('gene_table',['IVI','CMC','CCC'],{'I':'ichor','V':'venom_heart','C':'royal_chitin','M':'minecraft:enchanting_table'})
# ---- enchantments, data only
def enchant():
    lin=lambda b,s:{'type':'minecraft:linear','base':b,'per_level_above_first':s};E={}
    mob=lambda what,t0,t1,who='victim',ch=None,amp=0.,by='attacker':{'enchanted':by,'affected':who,'effect':{'type':'minecraft:apply_mob_effect','to_apply':what,'min_duration':t0,'max_duration':t1,'min_amplifier':0.,'max_amplifier':amp},**({'requirements':{'condition':'minecraft:random_chance','chance':{'type':'minecraft:enchantment_level','amount':ch}}} if ch else {})}
    at=lambda n,a,v,op='add_value':{'id':N('enchantment.'+n),'attribute':'minecraft:'+a,'amount':v,'operation':op}
    W,AR='#minecraft:enchantable/weapon','#minecraft:enchantable/'
    ar={'condition':'minecraft:entity_properties','entity':'this','predicate':{'type':'#minecraft:arthropod'}}
    def e(n,ru,en,items,lv,slots,eff,w=5,cost=(8,10),excl=None,treasure=False):
        J(D+f'enchantment/{n}.json',{'description':{'translate':f'enchantment.{M}.{n}'},'supported_items':items,'weight':w,'max_level':lv,'min_cost':{'base':cost[0],'per_level_above_first':cost[1]},'max_cost':{'base':cost[0]+22,'per_level_above_first':cost[1]},'anvil_cost':max(1,8//w),'slots':slots,'effects':eff,**({'exclusive_set':excl} if excl else {})});nm(f'enchantment.{M}.{n}',ru,en);E[n]=treasure
    P='minecraft:post_attack';AT='minecraft:attributes';DM='minecraft:damage';MH=['mainhand']
    e('fumigation','Дезинсекция','Fumigation',W,5,MH,{DM:[{'effect':{'type':'minecraft:add','value':lin(3.,3.)},'requirements':ar}]},5,(5,8),'#minecraft:exclusive_set/damage')
    e('venomous','Ядовитость','Venomous',W,3,MH,{P:[mob('minecraft:poison',lin(3.,1.5),lin(4.,2.),ch=lin(.35,.15),amp=lin(0.,.5))]},4)
    e('webbing','Опутывание','Webbing',W,3,MH,{P:[mob('minecraft:slowness',lin(1.5,.5),lin(2.5,1.),ch=lin(.3,.15),amp=lin(1.,1.))]},5)
    e('bloodthirst','Кровопийца','Bloodthirst',W,3,MH,{P:[mob('minecraft:regeneration',lin(2.,1.),lin(3.,1.),'attacker',ch=lin(.15,.1),amp=lin(0.,.5))]},2,(14,10))
    e('contagion','Заражение','Contagion',W,2,MH,{P:[mob(N('rot'),lin(6.,4.),lin(9.,4.),ch=lin(.12,.08))]},1,(18,14),treasure=True)
    e('long_sting','Длинное жало','Long Sting',W,3,MH,{AT:[at('long_sting','entity_interaction_range',lin(.4,.3))]},3,(12,10))
    e('frenzy','Исступление','Frenzy',W,3,MH,{AT:[at('frenzy','attack_speed',lin(.08,.06),'add_multiplied_base')]},3,(12,10))
    e('burrower','Землерой','Burrower','#minecraft:enchantable/mining',3,MH,{AT:[at('burrower','block_break_speed',lin(.15,.12),'add_multiplied_base'),at('burrower_reach','block_interaction_range',lin(.5,.5))]},4)
    e('chitinous','Хитиновый слой','Chitinous',AR+'armor',3,['armor'],{AT:[at('chitinous','armor',lin(.5,.5)),at('chitinous_tough','armor_toughness',lin(.25,.25))]},6)
    e('web_guard','Защита от лап','Leg Guard',AR+'armor',4,['armor'],{'minecraft:damage_protection':[{'effect':{'type':'minecraft:add','value':lin(1.5,1.5)},'requirements':{'condition':'minecraft:entity_properties','entity':'attacker','predicate':{'type':'#minecraft:arthropod'}}}]},6,(5,8),'#minecraft:exclusive_set/armor')
    e('nettle_hairs','Жгучие волоски','Nettle Hairs',AR+'chest_armor',3,['chest'],{P:[mob('minecraft:poison',lin(2.,1.),lin(3.,1.5),'attacker',ch=lin(.25,.15),by='victim'),mob('minecraft:weakness',lin(2.,1.),lin(3.,1.),'attacker',ch=lin(.25,.15),by='victim')]},3,(12,10))
    e('queen_will','Воля королевы','Will of the Queen',AR+'head_armor',3,['head'],{AT:[at('queen_will','max_health',lin(2.,1.))]},2,(16,12))
    e('hunter_eye','Глаз охотника','Hunter Eye',AR+'head_armor',1,['head'],{'minecraft:tick':[{'effect':{'type':'minecraft:apply_mob_effect','to_apply':'minecraft:night_vision','min_duration':12.,'max_duration':12.,'min_amplifier':0.,'max_amplifier':0.},'requirements':{'condition':'minecraft:all_of','terms':[{'condition':'minecraft:entity_properties','entity':'this','predicate':{'periodic_tick':20}},{'condition':'minecraft:entity_properties','entity':'this','predicate':{'location':{'light':{'light':{'max':5}}}}}]}}]},2,(18,10))
    e('silent_legs','Бесшумные лапы','Silent Legs',AR+'leg_armor',3,['legs'],{AT:[at('silent_legs','sneaking_speed',lin(.15,.15)),at('silent_legs_speed','movement_speed',lin(.02,.02),'add_multiplied_base')]},3)
    e('gliding','Надкрылья','Wing Cases',AR+'foot_armor',3,['feet'],{AT:[at('gliding','gravity',lin(-.08,-.06),'add_multiplied_base'),at('gliding_fall','safe_fall_distance',lin(3.,2.))]},3,(12,10))
    e('last_molt','Последняя линька','Last Molt',AR+'chest_armor',1,['chest'],{AT:[at('last_molt','knockback_resistance',.4),at('last_molt_armor','armor',2.)]},1,(25,0),treasure=True)
    tg=lambda f,v:J(RS+f'data/minecraft/tags/enchantment/{f}.json',{'replace':False,'values':sorted(N(x) for x in v)})
    common=[n for n,t in E.items() if not t];tg('in_enchanting_table',common);tg('non_treasure',common);tg('tradeable',common);tg('treasure',[n for n,t in E.items() if t]);tg('on_random_loot',list(E));tg('exclusive_set/damage',['fumigation']);tg('exclusive_set/armor',['web_guard']);print(len(E),'enchantments')
def loot():
    kin=dict(anthill='ant',garden='moth',pagoda='mantis',bed='scolo',pit='snake')
    for n,k in kin.items():
        p=D+f'loot_table/chests/realm_{n}.json';o=json.load(open(p));mine=[x for x in JW if x.startswith(k)];o['pools'].append({'rolls':1,'entries':[{'type':'minecraft:item','name':N('jewel_'+x)} for x in mine]+[{'type':'minecraft:empty','weight':3}]});o['pools'].append({'rolls':1,'entries':[{'type':'minecraft:item','name':'minecraft:book','functions':[{'function':'minecraft:enchant_randomly','options':[N(e) for e in('last_molt','contagion','queen_will','bloodthirst','long_sting')]}]},{'type':'minecraft:empty','weight':1}]});J(p,o)
def words():
    for k,(ru,en,tr,te) in JW.items():nm(f'item.{M}.jewel_{k}',ru,en);nm(f'item.{M}.jewel_{k}.tip',tr,te)
    for k,(ru,en,fr,fe) in KIN.items():nm(f'kin.{M}.{k}',ru,en);nm(f'favour.{M}.{k}',fr,fe)
    for k,v in dict(amulet=('Амулет','Amulet'),cloak=('Плащ','Cloak'),belt=('Пояс','Belt'),ring=('Кольцо','Ring'),limb=('Лапы','Limbs')).items():nm(f'place.{M}.{k}',*v)
    for k,v in dict(jewels=('Украшения','Jewels'),hive_bench=('Верстак Роя','Hive Bench'),gene_table=('Стол мутаций','Gene Table')).items():nm(f'container.{M}.{k}',*v)
    for k,v in dict(jewels=('Украшения (B)','Jewels (B)'),make=('Создать','Make'),thing=('Броня или оружие. Каждая мутация отнимает десятую часть прочности, больше двух вещь не выдержит','Armour or a weapon. Each mutation costs a tenth of its durability, two at most'),gene=('Ген: янтарь королевы, нефритовое лезвие, багровая пластина, змеиная чешуя, крыло мотылька, печать владыки, синдерит, пустотная сталь','A gene: queen amber, jade blade, crimson plate, serpent scale, moth wing, lord seal, cinderite, voidsteel'),ichor=('Сгусток ихора','A clot of ichor')).items():nm(f'gui.{M}.{k}',*v)
    nm(f'key.{M}.jewels','Украшения','Jewels')
    for k,v in dict(swarm=('Мутация: сила роя','Mutation: strength of the swarm'),blade=('Мутация: быстрые лезвия','Mutation: quick blades'),legs=('Мутация: лишние ноги','Mutation: spare legs'),shed=('Мутация: вторая кожа','Mutation: second skin'),wing=('Мутация: крыло','Mutation: a wing'),lord=('Мутация: кровь владыки','Mutation: blood of a lord'),coal=('Мутация: уголь под панцирем','Mutation: coal under the shell'),void=('Мутация: пустота','Mutation: the void')).items():nm(f'gene.{M}.{k}',*v)
    for f,L in(('ru_ru',RU),('en_us',EN)):p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=0)
def frames_():
    """The five frames folded into icons, their words and what is left of a broken one."""
    import beasts9 as B9
    T=dict(exo_spider=('Экзоскелет паука','Spider Exoskeleton','Лазает по стенам и висит под потолком. Прыжок: отцепиться','Climbs walls and hangs under ceilings. Jump: let go'),exo_beetle=('Экзоскелет жука','Beetle Exoskeleton','260 прочности. Шкала прыжка: таран','260 hull. Jump bar: a ram'),exo_dragonfly=('Экзоскелет стрекозы','Dragonfly Exoskeleton','Летает туда, куда смотришь. Шкала прыжка: рывок','Flies where you look. Jump bar: a dash'),exo_scorpion=('Экзоскелет скорпиона','Scorpion Exoskeleton','Шкала прыжка: удар хвостом туда, куда смотришь, яд III','Jump bar: the tail strikes where you look, Poison III'),exo_mantis=('Экзоскелет богомола','Mantis Exoskeleton','Самый быстрый. Шкала прыжка: рывок с лезвиями','The fastest. Jump bar: a dash with blades'))
    for n,(ru,en,tr,te) in T.items():
        a=np.asarray(B9.preview(n,300).convert('RGBA')).astype(np.uint8).copy();bg=(np.abs(a[...,:3].astype(int)-a[2,2,:3]).sum(-1)<14);a[bg,3]=0;y,x=np.where(a[...,3]>0);q=a[y.min():y.max()+1,x.min():x.max()+1];k=30/max(q.shape[:2]);al=cv2.resize(q[...,3].astype(np.float32),None,fx=k,fy=k,interpolation=cv2.INTER_AREA);rgb=cv2.resize(q[...,:3].astype(np.float32)*(q[...,3:]>0),None,fx=k,fy=k,interpolation=cv2.INTER_AREA)/np.maximum(al/255,.01)[...,None]
        o=np.zeros((32,32,4),np.uint8);h,w=al.shape;Y,X=(32-h)//2,(32-w)//2;m=al>110;o[Y:Y+h,X:X+w][m]=np.dstack([np.clip(rgb*1.08,0,255),np.full((h,w),255)])[m].astype(np.uint8);A_=o[...,3]>0;p=np.pad(A_,1);ring=(p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:])&~A_;o[ring]=(14,9,16,255);Image.fromarray(o).save(A+f'textures/item/{n}.png')
        J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}});nm(f'item.{M}.{n}',ru,en);nm(f'item.{M}.{n}.tip',tr,te);nm(f'message.{M}.{n}',tr,te);J(D+f'loot_table/entities/{n}.json',{'type':'minecraft:entity','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N('royal_chitin'),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':2,'max':4}}]}]},{'rolls':1,'entries':[{'type':'minecraft:item','name':N('chitin'),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':4,'max':9}}]}]}]})
    nm(f'item.{M}.exo.tip','Крадучись с пустой рукой: сложить. Хитин чинит. Удары по тебе принимает каркас','Sneak with an empty hand: fold it up. Chitin mends it. It takes the blows meant for you')
def go():
    frames_();    R=icons();windows();tables();enchant();loot();words();return R
if __name__=='__main__':
    R=go()
    if len(sys.argv)>1:
        S_=Image.new('RGB',(1500,900),(120,124,132));[S_.paste(q,(10+i%8*130,10+i//8*130),q) for i,q in enumerate(Image.fromarray(r).resize((120,120),0) for r in R)]
        for i,(n,w,h) in enumerate((('jewels',236,220),('hive_bench',256,224),('gene_table',176,170))):q=Image.open(A+f'textures/gui/{n}.png').crop((0,0,w,h)).resize((w*2,h*2),0);S_.paste(q,(10+i*500,300),q)
        S_.save('/tmp/m.jpg',quality=92)
