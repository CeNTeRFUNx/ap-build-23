"""2.5: everything around the new lords that is not their body: names, eggs, trophies, bars, what they leave, pages of the book."""
import sys,json,os;sys.path.insert(0,'/home/claude/work/v3')
import numpy as np
from PIL import Image
import trophy24 as T24,beasts
from pix import Art,R as RP,H,img
R='/home/claude/work/mod/src/main/resources/';M='arachnophobia_nightmare';A=R+f'assets/{M}/';D=R+f'data/{M}/';N=lambda x:x if ':' in x else f'{M}:{x}';V=lambda x:'minecraft:'+x
def J(p,d):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(d,open(p,'w'),ensure_ascii=False,separators=(',',':'))
NAME=dict(mutantzombie=('Мутант-зомби','Mutant Zombie'),mutantskeleton=('Мутант-скелет','Mutant Skeleton'),skeletonking=('Король скелетов','King of Skeletons'),mutantcreeper=('Мутант-крипер','Mutant Creeper'),creeperking=('Король криперов','King of Creepers'),mutantender=('Мутант-эндермен','Mutant Enderman'),enderking=('Король Края','King of the End'),mutantraider=('Мутант-разбойник','Mutant Raider'),
 wyrm=('Змей','The Wyrm'),greatknight=('Великий рыцарь','The Great Knight'),stockgiant=('Великан в колодках','The Giant in Stocks'),scarablord=('Скарабей','The Scarab'),goldface=('Золотолицый','The Golden Face'),towerkeeper=('Хранитель башни','Keeper of the Tower'),goblinshaman=('Гоблин-шаман','Goblin Shaman'),dreamflower=('Цветок кошмаров','Flower of Nightmares'),snowape=('Снежная обезьяна','Snow Ape'),hollowsnowman=('Снеговик','The Snowman'),
 rubycrab=('Алый краб','Scarlet Crab'),diamondcrab=('Алмазный краб','Diamond Crab'),goldcrab=('Золотой краб','Golden Crab'),mutantblaze=('Мутант-ифрит','Mutant Blaze'),blazeking=('Король ифритов','King of Blazes'),piglinking=('Король пиглинов','King of Piglins'),satan=('Сатана','Satan'),mutantangel=('Мутант-ангел','Mutant Angel'),archangel=('Архангел','Archangel'),seraph=('Серафим','Seraph'),skylord=('Бог','God'),
 abysslord=('Ктулху','Cthulhu'),islekaiju=('Остров-кайдзю','The Island Kaiju'),enddragon=('Возрождённый дракон Края','The Reborn Dragon'))
# tier, colour of the metal, colour of the life, own prize, what its body gives
T=dict(mutantzombie=(0,'moss','gore','cinder_maul jewel_bear_gloves','rotten_flesh:6:14 iron_ingot:3:8'),mutantskeleton=(0,'wood','silk','moon_ballista charm_bone_idol','bone:8:18 arrow:16:40'),skeletonking=(1,'gold','vio','banner_axe jewel_antler_crown','bone_block:4:9 wither_skeleton_skull:1:2'),mutantcreeper=(0,'green','venom','web_mortar charm_ember_core','gunpowder:10:22 tnt:2:5'),creeperking=(1,'gold','ghost','web_mortar charm_black_star','gunpowder:20:40 tnt:5:10'),
 mutantender=(0,'purple','vio','void_scythe charm_black_star','ender_pearl:4:9 chorus_fruit:4:9'),enderking=(1,'purple','vio','void_staff charm_black_star','ender_pearl:8:16 end_crystal:1:3'),mutantraider=(1,'iron','gore','banner_axe jewel_ivory_crown','emerald:12:30 totem_of_undying:1:1'),wyrm=(2,'chitin','fire','void_reaper jewel_saurian_crown','netherite_scrap:2:4 dragon_breath:3:8'),greatknight=(1,'silk','ghost','web_greatsword jewel_ivory_crown','iron_block:2:5 diamond:4:9'),
 stockgiant=(0,'stone','gore','siege_maul jewel_bear_gloves','oak_log:8:20 iron_ingot:6:14'),scarablord=(1,'gold','amber','nile_khopesh jewel_ant_belt','gold_ingot:12:26 lapis_lazuli:8:20'),goldface=(1,'gold','teal','tyrant_cleaver jewel_saurian_crown','gold_block:2:5 emerald:5:12'),towerkeeper=(1,'iron','ghost','prism_staff charm_moon_locket','lapis_lazuli:12:28 amethyst_shard:8:18'),goblinshaman=(0,'wood','venom','venom_staff charm_bone_idol','slime_ball:5:12 glowstone_dust:5:12'),dreamflower=(1,'green','vio','lunamoth_fan jewel_moth_cloak','pink_petals:12:30 glow_berries:8:16'),
 snowape=(0,'silk','ghost','winter_glaive jewel_frost_ring','packed_ice:8:20 diamond:2:5'),hollowsnowman=(0,'silk','ghost','winter_staff jewel_frost_ring','snow_block:8:20 coal:5:12'),rubycrab=(0,'chitin','gore','wreck_cutlass jewel_coral_crown','redstone:16:36 diamond:2:5'),diamondcrab=(0,'deep','ghost','guardian_harpoon jewel_pearl_ring','diamond:6:14'),goldcrab=(0,'gold','amber','wreck_cutlass jewel_seal_gloves','gold_ingot:12:28 emerald:4:10'),
 mutantblaze=(0,'gold','fire','cinder_staff charm_ember_core','blaze_rod:5:12'),blazeking=(1,'gold','fire','cinder_dragon charm_ember_core','blaze_rod:10:22 magma_cream:5:12'),piglinking=(1,'gold','gore','king_flail jewel_ivory_crown','gold_block:4:9 netherite_scrap:1:3'),satan=(2,'chitin','fire','cinder_greatsword jewel_ivory_crown','netherite_ingot:1:3 nether_star:1:1'),mutantangel=(0,'silk','amber','lunamoth_staff jewel_feather_cloak','feather:12:28 glowstone_dust:8:18'),archangel=(1,'gold','silk','moon_sabre jewel_feather_cloak','feather:16:36 gold_block:2:4'),
 seraph=(1,'gold','amber','prism_lance charm_black_star','glowstone:8:20 enchanted_golden_apple:1:1'),skylord=(2,'gold','silk','prism_mirror jewel_feather_cloak','nether_star:1:2 enchanted_golden_apple:1:3'),abysslord=(2,'teal','venom','kraken_lash jewel_kraken_bracers','heart_of_the_sea:1:2 nautilus_shell:4:9'),islekaiju=(2,'deep','ghost','mega_blade jewel_mega_belt','heart_of_the_sea:1:2 prismarine_crystals:16:40'),enddragon=(2,'purple','vio','void_reaper charm_black_star','dragon_breath:8:16 nether_star:1:1'))
RP.update({k:H(v) for k,v in dict(shell='0e0a14 241a2c 40304a 645070 9484a0 cbbcd0',deep='061420 0c2c40 164e60 247c84 54b4a8 b4f0d4',ghost='0a3040 146478 28a4b0 6ce0d8 c0fff0 ffffff',fire='5a1408 a82c0c ec6414 ffa428 ffe070 fffcd0',vio='300c50 641c98 a838dc e070fc fcb8ff ffffff',venom='123014 2c6420 54a828 98e038 d8fc78 fcffd8',gore='38060e 700c1c b41c28 e84838 ff9070 ffe0c8',amber='3a1c08 70400c b4741c e8ac38 ffdc78 fff8cc').items() if k not in RP})
def egg(n):
    im=beasts.preview(n,300);a=np.asarray(im.convert('RGBA'));y,x=np.where(a[...,3]>0);a=a[y.min():y.max()+1,x.min():x.max()+1];s=max(a.shape[:2])+8;P=np.zeros((s,s,4),np.uint8);oy,ox=(s-a.shape[0])//2,(s-a.shape[1])//2;P[oy:oy+a.shape[0],ox:ox+a.shape[1]]=a
    f=P[...,3:]/255.;q=np.asarray(Image.fromarray(np.dstack([P[...,:3]*f,P[...,3]]).astype(np.uint8)).resize((32,32),Image.BOX)).astype(float);al=q[...,3]>90;rgb=np.where(al[...,None],q[...,:3]/np.maximum(q[...,3:]/255,.1)*1.12,0);B=np.pad(al,1);rg=(B[:-2,1:-1]|B[2:,1:-1]|B[1:-1,:-2]|B[1:-1,2:])&~al;rgb[rg]=(12,8,16)
    Image.fromarray(np.dstack([rgb.clip(0,255),(al|rg)*255]).astype(np.uint8)).save(A+f'textures/item/{n}_spawn_egg.png')
def bar(n): # his own face over the line; metal and ends by what he is
    tier,met,life,_,_=T[n];W=(150,182,220)[tier];h=4 if tier<2 else 5;X=160;Y=46;FR=[];HD=T24.head(n,(38,44,52)[tier],-18,8);al=HD[...,3]>0;ys,xs=np.where(al);HD=HD[ys.min():ys.max()+1,xs.min():xs.max()+1]
    for f in range(8):
        t=f*np.pi/4;a=Art(320,84);E=W/2;s=np.sin(t)
        for yy,g in((Y-h/2-1.6,.5),(Y+h/2+1.6,-.6)):a.line([(X-E-4,yy),(X+E+4,yy)],1.9+tier*.3,met,curve=False,gain=g)
        for q in(-1,1):
            e=X+q*(E+3)
            if tier==0:a.line([(e,Y-9),(e+q*3,Y),(e,Y+9)],[1,4.4,1],met);a.line([(e+q*2,Y),(e+q*11,Y-5)],[3.4,.6],met)
            elif tier==1:
                a.line([(e,Y+2),(e+q*9,Y-4),(e+q*8,Y-15)],[6,5,.7],met);a.line([(e,Y-1),(e+q*8,Y+6),(e+q*16,Y+3)],[5,4,.6],met,gain=-.4);a.ball((e+q*1,Y),4.6,life,gain=.4+.4*s)
                for i in range(4):x=X+q*(36+i*12);a.line([(x,Y-h),(x+q*2,Y-h-6)],[3,.6],met)
            else:
                for k,(dx,dy) in enumerate(((10,-22),(20,-13),(25,0),(18,11))):a.line([(e-q*2,Y),(e+q*dx*.6,Y+dy*.7),(e+q*dx,Y+dy+s*(1 if k%2 else -1))],[6.4,5,.7],met,gain=.2*(k<2))
                a.ball((e,Y),6.4,met);a.ball((e,Y),4.2,life,gain=.6+.6*s)
                for i in range(6):x=X+q*(38+i*11);a.line([(x,Y-h),(x+q*3,Y-h-8+i*.6)],[3.4,.6],met);a.line([(x+q*3,Y+h),(x+q*2,Y+h+5)],[2.6,.6],met,gain=-.5)
        a.ball((X,Y-4),(17,20,25)[tier],met,ry=(11,13,16)[tier],gain=-.9)
        rgb,o,_=a.render();P=np.dstack([rgb,o*255]).astype(np.uint8);hy=int(round(Y+(8,9,10)[tier]-HD.shape[0]+(s>.5)));hx=X-HD.shape[1]//2;y0=max(0,hy);H_=HD[y0-hy:];H_=H_[:84-y0];m=H_[...,3]>0;B=np.pad(m,1);rg=(B[:-2,1:-1]|B[2:,1:-1]|B[1:-1,:-2]|B[1:-1,2:])&~m;sub=P[y0:y0+H_.shape[0],hx:hx+H_.shape[1]];sub[rg]=(14,9,16,255);sub[m]=np.dstack([H_[...,:3],np.full(m.shape,255)])[m].astype(np.uint8)
        line=P[Y-h//2:Y-h//2+h];k=np.ones((h,320),bool);k[:,int(X-E):int(X+E)]=False;k|=(np.abs(np.arange(320)-X)<HD.shape[1]//2)[None];line[~k]=0;FR.append(P)
    F=np.zeros((84,320,4),np.uint8);b=F.copy();y0=Y-h//2;x0=X-W//2;r=RP[life]
    for k,q in enumerate([4,3,3,2] if h==4 else [4,5,3,3,2]):F[y0+k,x0:x0+W]=np.r_[r[q],255]
    F[y0+1,[i for i in range(x0,x0+W) if (i-x0)%11 in(3,4,5)],:3]=r[5];b[y0:y0+h,x0:x0+W]=(14,10,18,255);b[y0,x0:x0+W]=(5,3,8,255);Image.fromarray(np.vstack(FR+[F,b])).save(A+f'textures/gui/bossbar/{n}.png')
def item(k,w,c=None,lv=None):
    f=([{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':c[0],'max':c[1]}}] if c else [])+([{'function':'minecraft:enchant_with_levels','levels':{'type':'minecraft:uniform','min':lv[0],'max':lv[1]},'options':'#minecraft:on_random_loot'}] if lv else [])
    if k.startswith(M):assert os.path.exists(A+f'items/{k.split(":")[1]}.json'),k
    return {'type':'minecraft:item','name':k,'weight':w,**({'functions':f} if f else {})}
def loot(n):
    tier,_,_,own,body=T[n];w,j=own.split();gem='moonsilver_ingot arachnite_ingot bloodstone venomite_ingot prismite cinderite_ingot'.split();lv=(28,38) if tier else (15,25)
    J(D+f'loot_table/spoils/{n}.json',{'type':'minecraft:chest','pools':[{'rolls':1+(tier==2),'entries':[item(N(w),20,None,lv),item(N(j),18),item(V('book'),20,None,lv),*[item(N(x),5,(3,7) if tier else (2,4)) for x in gem]]}]})
    P=[{'rolls':1,'entries':[item(V(a),1,(int(b),int(c)))]} for a,b,c in(q.split(':') for q in body.split())]+[{'rolls':1,'entries':[item(N('ichor'),1,(2+tier*2,4+tier*3))]},{'rolls':1,'entries':[item(V('experience_bottle'),1,(6+8*tier,14+14*tier))]}]
    if tier:P.append({'rolls':1,'entries':[item(N('lord_seal'),1,(tier,tier))]})
    J(D+f'loot_table/entities/{n}.json',{'type':'minecraft:entity','pools':P})
WORDS={f'item.{M}.titan_call':('Зов','The Call'),f'item.{M}.titan_call.of':('Зов: %s','The Call: %s'),f'tooltip.{M}.titan_call':('Приложи к земле, и он придёт. Место нужно широкое','Put it to the ground and he will come. He needs room'),
 f'message.{M}.titan.near':('Земля дрожит. Идёт %s','The ground shakes. %s is coming'),f'message.{M}.titan.called':('%s услышал зов','%s has heard the call'),f'message.{M}.titan.raid':('За обломками встаёт %s','Behind the wreck rises %s'),f'message.{M}.titan.room':('Здесь ему не встать: нужно открытое место','There is no room for him here: find open ground'),
 f'itemGroup.arachnophobia.titans':('Centraria: владыки','Centraria: Lords')}
WHERE=dict(skeletonking=('Зов отдаёт мутант-скелет','The mutant skeleton leaves his call'),creeperking=('Зов отдаёт мутант-крипер','The mutant creeper leaves his call'),enderking=('Зов отдаёт мутант-эндермен','The mutant enderman leaves his call'),greatknight=('Зов отдаёт великан в колодках','The giant in stocks leaves his call'),scarablord=('Пустыня: Двор скарабея','Desert: the Court of the Scarab'),goldface=('Джунгли: Двор золотого лица','Jungle: the Court of the Golden Face'),towerkeeper=('Равнины и холмы: Звёздная башня','Plains and hills: the Tower of Stars'),
 blazeking=('Незер: зов отдаёт мутант-ифрит','Nether: the mutant blaze leaves his call'),piglinking=('Налёт: зов отдаёт мутант-разбойник','A raid: the mutant raider leaves his call'),wyrm=('Зов отдают Король скелетов и Великий рыцарь','The King of Skeletons and the Great Knight leave his call'),satan=('Зов отдают короли Незера','The kings of the Nether leave his call'),skylord=('Зов отдаёт Серафим','The Seraph leaves his call'),abysslord=('Зов отдают Змей и алый краб','The Wyrm and the scarlet crab leave his call'),islekaiju=('Зов отдают алмазный и золотой крабы','The diamond and golden crabs leave his call'),enddragon=('Зов отдаёт Король Края','The King of the End leaves his call'))
m=lambda k,r,e:('m',N(k),(r,e));t=lambda r,e:('t',None,(r,e));w=lambda k,r,e:('w',N(k),(r,e));g=lambda r,e:('g',None,(r,e))
BOOK=('titan_call',('Мутанты и короли','Mutants and Kings'),0x6A2C34,[
 (('Земля дрожит','The ground shakes'),[t('С третьего дня к тебе может прийти мутант. Ночью в обычном мире, днём на пляже, в снегах и в горах, всегда в Незере и Краю.','From the third day a mutant may come for you. At night in the Overworld, by day on beaches, in snow and on peaks, at any time in the Nether and the End.'),w('titan_call','С мутанта падает зов. Приложи его к земле на открытом месте, и придёт король.','A mutant leaves a call. Put it to open ground and the king comes.'),g('Деревья их не держат. Стены дома держат недолго.','Trees do not stop them. Walls of a house do not stop them for long.')]),
 (('Ночные','Those of the night'),[m('mutantzombie','Дерётся кулаками и прыгает. Отдаёт зов великана.','Fights with his fists and leaps. Leaves the call of the giant.'),m('mutantskeleton','Залпы стрел. Подойди вплотную или спрячься за стену.','Volleys of arrows. Come close or hide behind a wall.'),m('mutantcreeper','Раздулся: беги из круга или за стену.','He swells: run out of the ring or behind a wall.'),m('mutantender','Четыре руки. Исчезает и бьёт из-за спины.','Four arms. Vanishes and strikes from behind.')]),
 (('Короли ночи','Kings of the night'),[m('skeletonking','Зовёт скелетов, гасит свет, крутит мечом.','Calls skeletons, puts out the light, whirls his sword.'),m('creeperking','Бочка на хвосте тоже взрывается. Сломай её.','The keg on his tail explodes too. Break it.'),m('enderking','Чёрная дыра, луч, левитация.','A black hole, a beam, levitation.')]),
 (('Рыцари','Knights'),[m('stockgiant','Бьёт якорем с цепи. Колодки можно разбить.','Swings an anchor. The stocks can be broken.'),m('greatknight','Закрывается мечом спереди. Бей сзади.','Guards his front with the sword. Strike from behind.'),m('wyrm','Самый высокий в этой части пути. Огонь по кругу, рывки, крест.','The tallest of this part of the road. Fire in a circle, dashes, leaps.')]),
 None,
 (('Снег, лес, берег','Snow, woods, shore'),[m('snowape','Кидает глыбы, три волны льда: прыгай.','Throws rocks; three waves of ice: jump.'),m('hollowsnowman','Второй рот на животе.','There is a second mouth in the belly.'),m('goblinshaman','Корни и зелёный огонь. Отдаёт зов цветка.','Roots and green fire. Leaves the call of the flower.'),m('dreamflower','Стоит на месте. Пыльца слепит, вихрь тянет.','Stands still. Pollen blinds, the whirl pulls.'),m('diamondcrab','Три краба живут на пляжах: алый, алмазный, золотой.','Three crabs live on beaches: scarlet, diamond, golden.')]),
 (('Ад','Hell'),[m('mutantblaze','Бросает огонь двумя руками.','Throws fire with both hands.'),m('blazeking','Зовёт ифритов, дышит огнём.','Calls blazes, breathes fire.'),m('piglinking','Булава на полкруга. Его зов отдаёт мутант-разбойник.','A mace that sweeps half a circle. The mutant raider leaves his call.'),m('satan','Восемь ударов и огонь по спирали.','Eight moves and a spiral of fire.')]),
 (('Небо','Heaven'),[t('Днём выше 130-го блока может прийти мутант-ангел. Дальше по зовам: Архангел, Серафим, Бог.','By day above block 130 a mutant angel may come. Then, call by call: the Archangel, the Seraph, God.'),m('archangel','Щит, крылья и круг часов.','A shield, wings and the circle of hours.'),m('seraph','Шесть крыльев и два колеса. Колесо можно сбить.','Six wings and two wheels. A wheel can be knocked off.'),m('skylord','Лица у него нет. Бей, когда он опускает посох.','He has no face. Strike when he lowers the staff.')]),
 (('Глубина и Край','The deep and the End'),[m('abysslord','Тянет к себе и гасит свет. Бей по рукам, пока он замахивается.','Pulls you in and puts out the light. Strike as he swings.'),m('islekaiju','На спине остров и корабль. Корабль можно сбить.','An island and a ship on his back. The ship can be knocked off.'),m('enddragon','Ходит, прыгает, дышит. Держись у хвоста.','Walks, leaps, breathes. Stay by the tail.')]),
 (('После налёта','After the raid'),[m('siegebreaker','Сломай осадную машину в конце налёта.','Break the siege engine at the end of a raid.'),m('mutantraider','Через несколько секунд из-за обломков выйдет он.','A few seconds later he steps out from behind the wreck.')])])
def guide():
    for i in(0,1):
        p=A+f'guide/{("ru_ru","en_us")[i]}.json';B=[b for b in json.load(open(p)) if b['i']!=N('titan_call')];B.insert(3,{'i':N(BOOK[0]),'n':BOOK[1][i],'c':BOOK[2],'l':[{'h':h[i],'x':[{'t':q[2][i]} if q[0]=='t' else {'g':q[2][i]} if q[0]=='g' else {q[0]:q[1],'t':q[2][i]} for q in P]} for h,P in [v or PAGE for v in BOOK[3]]]})
        s=json.dumps(B,ensure_ascii=False,separators=(',',':')).replace('из семи ступеней','из девяти ступеней').replace('seven steps','nine steps');open(p,'w',encoding='utf8').write(s)
def main():
    beasts.A_='/tmp/prev/'
    import arrive25
    lang=[json.load(open(A+f'lang/{l}.json')) for l in('ru_ru','en_us')]
    for n in NAME:
        arrive25.make(n);egg(n);T24.icon(n).save(A+f'textures/item/trophy_{n}.png');bar(n);loot(n);tx=lambda q:{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{q}')}}
        J(A+f'items/{n}_spawn_egg.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}_spawn_egg')}});J(A+f'models/item/{n}_spawn_egg.json',tx(n+'_spawn_egg'));J(A+f'models/item/trophy_{n}.json',dict(tx('trophy_'+n),display=dict(gui=dict(scale=[1.12]*3))));print(n,flush=True)
    for i,L in enumerate(lang):
        for n,v in NAME.items():L[f'entity.{M}.{n}']=v[i];L[f'item.{M}.{n}_spawn_egg']=('Яйцо призыва: ','Spawn Egg: ')[i]+v[i]
        for k,v in WHERE.items():L[f'lord.{M}.{k}']=v[i]
        for k,v in WORDS.items():L[k]=v[i]
        json.dump(L,open(A+f'lang/{("ru_ru","en_us")[i]}.json','w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
    guide()
    p=A+'items/boss_trophy.json';d=json.load(open(p));c=d['model']['cases'];d['model']['cases']=sorted([q for q in c if q['when'] not in NAME]+[{'when':n,'model':{'type':'minecraft:model','model':N(f'item/trophy_{n}')}} for n in NAME],key=lambda q:q['when']);J(p,d)
    p=D+'tags/entity_type/mini.json';d=json.load(open(p));d['values']=sorted(set(d['values'])|{N(n) for n in NAME});J(p,d)
    a=Art(16);a.line([(2.5,12.5),(6,13),(10.5,10.5),(13,4.5),(12.5,1.5)],[2.,3.4,4.6,5.2,5.4],'chitin');a.line([(5.6,13.4),(5.2,11.6)],1.5,'gold');a.line([(10.6,11.6),(8.6,9)],1.6,'gold');a.line([(10.2,2.6),(15,3.6)],1.8,'gold');a.ball((12.6,1.8),1.5,'gore',gain=1.2);a.line([(3,13.5),(4.5,15),(8,14.6)],.8,'gold');rgb,al,_=a.render();img(rgb,al).save(A+'textures/item/titan_call.png')
    J(A+'items/titan_call.json',{'model':{'type':'minecraft:model','model':N('item/titan_call')}});J(A+'models/item/titan_call.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/titan_call')}})
# name: ru, en, biomes, set, floor in a world with a roof, lies on the land
COURT=dict(sand=('Мёртвый город Скарабея','The Dead City of the Scarab','desert badlands eroded_badlands','courts',0,1),gold=('Храм Золотого лица','The Temple of the Golden Face','jungle sparse_jungle bamboo_jungle mangrove_swamp savanna','courts',0,0),star=('Звёздная башня','The Tower of Stars','meadow cherry_grove windswept_hills windswept_forest stony_peaks','courts',0,0),
 knight=('Замок Великого рыцаря','The Castle of the Great Knight','plains sunflower_plains birch_forest old_growth_birch_forest','courts',0,0),bone=('Долина рёбер','The Valley of Ribs','dark_forest taiga old_growth_pine_taiga old_growth_spruce_taiga','courts',0,1),goblin=('Деревня гоблинов','The Goblin Village','swamp dark_forest forest old_growth_pine_taiga mangrove_swamp','courts',0,1),
 ice=('Ледяное ущелье','The Gorge of Ice','snowy_plains snowy_taiga ice_spikes grove snowy_slopes','courts',0,1),flower=('Стеклянный сад','The Glasshouse','flower_forest forest plains meadow sunflower_plains cherry_grove','courts',0,1),
 snow=('Брошенный каток','The Forsaken Rink','snowy_plains snowy_taiga ice_spikes grove','small_courts',0,1),stocks=('Разбитый острог','The Broken Gaol','plains forest taiga birch_forest savanna windswept_hills','small_courts',0,1),
 forge=('Горнило короля ифритов','The Forge of the Blaze King','nether_wastes basalt_deltas crimson_forest warped_forest soul_sand_valley','hell_courts',34,0),hell=('Девятый круг','The Ninth Ring','nether_wastes crimson_forest soul_sand_valley','hell_courts',58,0))
SETS=dict(courts=(22,9,91300725,'hamlets'),small_courts=(18,7,91300726,'courts'),hell_courts=(20,9,91300727,None))
LORD=dict(skeletonking=('Тёмный лес и тайга: Долина рёбер. Или зов мутанта-скелета','Dark forest and taiga: the Valley of Ribs. Or the call of a mutant skeleton'),greatknight=('Равнины: замок. Или зов великана в колодках','Plains: the castle. Or the call of the giant in stocks'),towerkeeper=('Луга и холмы: Звёздная башня','Meadows and hills: the Tower of Stars'),scarablord=('Пустыня: Мёртвый город','Desert: the Dead City'),goldface=('Джунгли: площадь перед Золотым лицом','Jungle: the place before the Golden Face'),
 goblinshaman=('Болото и тёмный лес: деревня гоблинов','Swamp and dark forest: the goblin village'),snowape=('Снега: Ледяное ущелье','Snow: the Gorge of Ice'),dreamflower=('Цветочный лес: Стеклянный сад. Или зов шамана','Flower forest: the Glasshouse. Or the call of the shaman'),hollowsnowman=('Снега: брошенный каток','Snow: the forsaken rink'),stockgiant=('Равнины и леса: разбитый острог. Или зов мутанта-зомби','Plains and woods: the broken gaol. Or the call of the mutant zombie'),
 blazeking=('Незер: Горнило. Или зов мутанта-ифрита','Nether: the Forge. Or the call of the mutant blaze'),satan=('Незер: Девятый круг. Или зов королей Незера','Nether: the Ninth Ring. Or the call of the kings of the Nether'))
PAGE=(('Где они живут','Where they live'),[t('Алтарь стоит там, где будет бой. Нажми на него с ихором в руке.','The altar stands where the fight will be. Use ichor on it.'),
 m('scarablord','Мёртвый город в пустыне. Бой во дворе, под храмом лабиринт из тринадцати гробниц.','The dead city in the desert. You fight in the court; under the temple lies a maze of thirteen tombs.'),m('goldface','Джунгли. Площадь перед золотой маской, внутри пять комнат. Разбей венец, и луча не будет.','Jungle. The place before the golden mask, five rooms within. Break the crown and the beam is gone.'),
 m('towerkeeper','Башня на холмах. Четыре этажа, он на последнем.','A tower in the hills. Four floors, and he is on the last.'),m('greatknight','Замок на равнине: ров, стены, много комнат.','A castle on the plains: a moat, walls, many rooms.'),m('skeletonking','Долина рёбер в тайге. Вход через пасть черепа, в двух склепах лестницы вниз.','The Valley of Ribs in the taiga. Walk in through the jaws; two of the crypts have stairs down.'),
 m('goblinshaman','Деревня на болоте. Гоблины не нападают первыми. Дай им слиток золота, и они что-нибудь дадут взамен.','A village in the swamp. Goblins do not strike first. Give them a gold ingot and they give something back.'),m('snowape','Ледяное ущелье. Логово за застывшим водопадом.','The gorge of ice. The den is behind the frozen fall.'),m('dreamflower','Стеклянный сад в цветочном лесу.','The glasshouse in the flower forest.'),
 m('hollowsnowman','Брошенный каток в снегах.','A forsaken rink in the snow.'),m('stockgiant','Разбитый острог на равнинах и в лесах.','A broken gaol on plains and in woods.'),m('blazeking','Горнило в Незере.','The forge in the Nether.'),m('satan','Девятый круг: яма в Незере, глубже всех.','The ninth ring: the deepest pit of the Nether.')])
FOLK=dict(goblinguard=('Гоблин-страж','Goblin Guard'),goblinhunter=('Гоблин-охотник','Goblin Hunter'),goblincook=('Гоблин-повар','Goblin Cook'),goblinelder=('Старый гоблин','Goblin Elder'),goblincub=('Гоблинёнок','Goblin Cub'))
def courts():
    for n,(_,_,b,_,y,land) in COURT.items():
        d={'type':N('colossus'),'biomes':'#'+N(f'has_structure/court_{n}'),'step':'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'beard_thin' if land else 'none','shape':f'court_{n}'}
        if y:d['y']=y
        J(D+f'worldgen/structure/court_{n}.json',d);J(D+f'tags/worldgen/biome/has_structure/court_{n}.json',{'values':[V(x) for x in b.split()]})
    for k,(a,b,z,ex) in SETS.items():
        q={'type':'minecraft:random_spread','spacing':a,'separation':b,'salt':z}
        if ex:q['exclusion_zone']={'other_set':N(ex),'chunk_count':8}
        J(D+f'worldgen/structure_set/{k}.json',{'structures':[{'structure':N(f'court_{n}'),'weight':1} for n,v in COURT.items() if v[3]==k],'placement':q})
    for q in('lairs','feared'):p=D+f'tags/worldgen/structure/{q}.json';d=json.load(open(p));d['values']=[v for v in d['values'] if ':court_' not in v]+[N(f'court_{n}') for n in COURT];J(p,d)
    for i,l in enumerate(('ru_ru','en_us')):
        p=A+f'lang/{l}.json';L=json.load(open(p))
        for n,v in COURT.items():L[f'structure.{M}.court_{n}']=v[i]
        for n,v in LORD.items():L[f'lord.{M}.{n}']=v[i]
        for n,v in FOLK.items():L[f'entity.{M}.{n}']=v[i];L[f'item.{M}.{n}_spawn_egg']=('Яйцо призыва: ','Spawn Egg: ')[i]+v[i]
        L[f'block.{M}.gilt']=('Позолота','Gilt')[i];json.dump(L,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
    # one block that looks like gold and is worth nothing
    J(A+'blockstates/gilt.json',{'variants':{'':{'model':N('block/gilt')}}});J(A+'models/block/gilt.json',{'parent':'minecraft:block/cube_all','textures':{'all':'minecraft:block/gold_block'}});J(A+'items/gilt.json',{'model':{'type':'minecraft:model','model':N('block/gilt')}})
    J(D+'loot_table/blocks/gilt.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N('gilt')}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    p=D[:-len(M)-1]+'minecraft/tags/block/mineable/pickaxe.json';d=json.load(open(p));d['values']=d['values']+([N('gilt')] if N('gilt') not in d['values'] else []);J(p,d)
def people():
    import goblins50;beasts.A_=goblins50.OUT
    for n in FOLK:goblins50.make(n);beasts.build(n)
    beasts.A_='/tmp/prev/'
    for n in FOLK:
        egg(n);J(A+f'items/{n}_spawn_egg.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}_spawn_egg')}});J(A+f'models/item/{n}_spawn_egg.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}_spawn_egg')}})
        J(D+f'loot_table/entities/{n}.json',{'type':'minecraft:entity','pools':[{'rolls':1,'entries':[item(V('gold_nugget'),3,(1,4)),item(V('leather'),2,(1,2)),item(V('bone'),2,(1,2)),item(V('bread'),2)]}] if n!='goblincub' else []})
if __name__=='__main__':
    if 'courts' not in sys.argv:main()
    courts()
    guide()
    if 'people' in sys.argv or 'courts' not in sys.argv:people()
