"""1.15: names of every dungeon for the village signposts, and what the signposts say."""
import json,os,glob
import home
from home import *
R={'ash_citadel':('Пепельная цитадель','The Ash Citadel'),'cathedral':('Собор Тишины','The Cathedral of Silence'),'well_of_mothers':('Колодец Матерей','The Well of Mothers'),'titan_bones':('Кости Титана','The Titan\'s Bones'),'sleeper_hall':('Зал Спящей','The Hall of the Sleeper'),'catacombs':('Катакомбы','The Catacombs'),'wilds_hill':('Проклятый холм','The Cursed Hill'),'wilds_maze':('Лабиринт','The Maze'),'wilds_tower':('Сломанная башня','The Broken Tower'),'wilds_tree':('Великое древо','The Great Tree')}
K={'blood':('Кровавые','Blood'),'bone':('Костяные','Bone'),'comb':('Сотовые','Comb'),'crystal':('Кристальные','Crystal'),'ember':('Тлеющие','Ember'),'end':('Катакомбы Края','End'),'frozen':('Ледяные','Frozen'),'mire':('Топкие','Mire'),'moon':('Лунные','Moon'),'night':('Ночные','Night'),'rust':('Ржавые','Rust'),'spore':('Споровые','Spore'),'sunken':('Затопленные','Sunken'),'web':('Паутинные','Web')}
for k,(r,e) in K.items():R[k+'_catacombs']=(r if k=='end' else r+' катакомбы',e+' Catacombs')
for k,b in (('catacombs_tomb',('Могильные катакомбы','Tomb Catacombs')),('catacombs_blood',R['blood_catacombs']),('catacombs_night',R['night_catacombs'])):R[k]=b
T.clear()
for i,l in enumerate(('ru_ru','en_us')):
    o=json.load(open(A+f'lang/{l}.json',encoding='utf8'))
    for f in glob.glob(D+'worldgen/structure/*.json'):
        n=os.path.basename(f)[:-5];k=f'structure.{M}.{n}'
        if n in R:T[k]=R[n]
        elif k not in o and n not in('grotto','womb'):raise SystemExit('no name '+n+' '+l)
T[f'message.{M}.sign']=('Указатель: %s, шагов %s на %s','The post says: %s, %s steps to the %s')
T[f'message.{M}.sign_none']=('Все стрелки стёрты. Рядом ничего страшного нет','Every arrow is worn off. Nothing evil is near')
for i,w in enumerate((('север','north'),('северо-восток','north-east'),('восток','east'),('юго-восток','south-east'),('юг','south'),('юго-запад','south-west'),('запад','west'),('северо-запад','north-west'))):T[f'way.{M}.{i}']=w
words();print('finish ok',len(T))
