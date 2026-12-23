"""1.1: mannequin, weapon cradle, glass bell, pin."""
from jewels import *
import json,os,numpy as np
from PIL import Image
T=lambda n:N('block/'+n)
def go():
    B=lambda f,t,tex,**k:{'from':f,'to':t,'faces':{d:{'texture':k.get(d,tex)} for d in('north','south','east','west','up','down')},**({'rotation':k['rot']} if 'rot' in k else {})}
    tx=dict(w=T('stripped_gloamwood_log'),p=T('gloamwood_planks'),g=T('polished_honey'),s=T('silk_block'),particle=T('gloamwood_planks'))
    man={'parent':'minecraft:block/block','textures':tx,'elements':[B([2,0,2],[14,1.6,14],'#p'),B([3,1.6,3],[13,2.4,13],'#g'),B([7,2.4,7],[9,12,9],'#w'),B([5,11.5,6.6],[11,13,9.4],'#w'),B([4.6,13,6.2],[11.4,23,9.8],'#s'),B([4.2,17.6,6],[11.8,18.6,10],'#p'),B([2.4,21.6,7],[13.6,23,9],'#w'),B([7.2,23,7.2],[8.8,25,8.8],'#w'),B([5.4,25,5.4],[10.6,30.4,10.6],'#s'),B([5.2,27.2,5.2],[10.8,28,10.8],'#g')]}
    rack={'parent':'minecraft:block/block','textures':tx,'elements':[B([1,0,3],[15,2,13],'#p'),B([2,2,4.4],[14,2.8,11.6],'#g'),*[q for x in(2.4,12) for q in(B([x,2.8,7],[x+1.6,9.4,9],'#w'),B([x-.2,9.4,5.8],[x+1.8,10.6,10.2],'#p'),B([x,10.6,5.8],[x+1.6,12,6.8],'#g'),B([x,10.6,9.2],[x+1.6,12,10.2],'#g'))],B([4,4.6,7.5],[12,5.6,8.5],'#w')]}
    gl={'gl':'minecraft:block/glass'};dome={'parent':'minecraft:block/block','textures':{**tx,**gl},'elements':[B([1,0,1],[15,2,15],'#p'),B([2,2,2],[14,3,14],'#g'),B([3,3,3],[13,3.2,13],'#s'),B([2.4,3,2.4],[13.6,15,13.6],'#gl'),*[B([x,3,z],[x+.9,15,z+.9],'#g') for x in(2.2,12.9) for z in(2.2,12.9)],B([2,14.6,2],[14,15.4,14],'#gl',up='#gl'),*[B(a,b,'#g') for a,b in(([2,14.4,2],[14,15.2,3]),([2,14.4,13],[14,15.2,14]),([2,14.4,3],[3,15.2,13]),([13,14.4,3],[14,15.2,13]))],B([5,15,5],[11,15.6,11],'#g'),B([7,15.6,7],[9,16.8,9],'#g')]}
    for n,m,ru,en in(('mannequin',man,'Манекен для доспехов','Armour Mannequin'),('weapon_cradle',rack,'Ложе для оружия','Weapon Cradle'),('specimen_dome',dome,'Стеклянный колпак','Specimen Dome')):
        m['display']={'gui':{'rotation':[24,45,0],'translation':[0,-3.2 if n=='mannequin' else 0,0],'scale':[.42]*3 if n=='mannequin' else [.62]*3},'ground':{'scale':[.3]*3},'thirdperson_righthand':{'rotation':[75,45,0],'scale':[.34]*3},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.36]*3}}
        J(A+f'models/block/{n}.json',m);J(A+f'blockstates/{n}.json',{'variants':{f'facing={d}':{'model':T(n),**({'y':r} if r else {})} for d,r in(('north',0),('east',90),('south',180),('west',270))}});J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':T(n)}});nm(f'block.{M}.{n}',ru,en)
        J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
    f=RS+'data/minecraft/tags/block/mineable/axe.json';o=json.load(open(f)) if os.path.exists(f) else {'values':[]};o['values']=sorted(set(o['values'])|{N('mannequin'),N('weapon_cradle')});J(f,o)
    sh=lambda n,p,k,c=1:J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':p,'key':{a:(b if b[0]=='#' else N(b)) for a,b in k.items()},'result':{'id':N(n),'count':c}})
    sh('mannequin',[' S ','CWC',' P '],{'S':'strong_silk','C':'chitin','W':'#minecraft:logs','P':'#minecraft:planks'});sh('weapon_cradle',['C C','PPP'],{'C':'chitin','P':'#minecraft:planks'});sh('specimen_dome',['GGG','G G','PCP'],{'G':'minecraft:glass','C':'chitin','P':'#minecraft:planks'});sh('specimen_pin',['  I',' I ','F  '],{'I':'minecraft:iron_nugget','F':'fang'},2)
    P={'o':(24,14,20),'i':(176,186,200),'I':(232,238,246),'d':(110,118,134),'r':(196,48,56),'R':(240,104,96),'g':(224,168,72),'G':(250,216,130),'w':(96,70,54),'W':(134,100,74),'b':(150,190,206),'B':(214,238,244),'k':(60,40,48),'v':(98,74,110)}
    pin='''................
............ooo.
...........orRRo
...........orrRo
..........odorro
.........odIoo..
........odIo....
.......odIo.....
......odIo......
.....odIo.......
....odIo........
...odIo.........
..odIo..........
..oIo...........
..oo............
................'''
    spe='''......oggo......
.....oGggGo.....
...ooBBBBBboo...
..oBB......bbo..
..oB...oo...bo..
.oB...okvo...bo.
.oB.o.okvo.o.bo.
.oB..ovkkvo..bo.
.oB.ookvvkoo.bo.
.oB...okko...bo.
.oB..oo..oo..bo.
.oB..........bo.
.oggggggggggggo.
.oWWWWWWWWWWWwo.
.owwwwwwwwwwwwo.
..oooooooooooo..'''
    for n,s in(('specimen_pin',pin),('specimen',spe)):
        a=np.zeros((16,16,4),np.uint8)
        for y,r in enumerate(s.split('\n')):
            for x,c in enumerate(r):
                if c!='.':a[y,x]=(*P[c],255)
        Image.fromarray(a).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
    nm(f'item.{M}.specimen_pin','Энтомологическая булавка','Entomologist\'s Pin');nm(f'item.{M}.specimen','Образец','Specimen');nm(f'item.{M}.specimen.of','Образец: %s','Specimen: %s');nm(f'tooltip.{M}.specimen_pin','Приколи крошечное или израненное насекомое и поставь под колпак','Pin a tiny or badly hurt insect and put it under a dome')
    nm(f'message.{M}.pin.big','Слишком велик для булавки','Too big for a pin');nm(f'message.{M}.pin.strong','Ещё полон сил. Сначала ослабь его','Still too strong. Weaken it first')
def brews():
    I=dict(small=((185,212,106),'..o..|.ooo.|ooooo|..o..|..o..','Мелкая кровь','Small Blood','уменьшения','Shrinking'),large=((196,106,60),'..o..|..o..|ooooo|.ooo.|..o..','Крупная кровь','Great Blood','роста','Growth'),clear_blood=((190,226,206),'..o..|.ooo.|ooooo|ooooo|.ooo.','Чистая кровь','Clear Blood','чистой крови','Clear Blood'),silk_step=((214,206,232),'o...o|.o.o.|..o..|.o.o.|o...o','Шёлковый шаг','Silk Step','шёлкового шага','Silk Step'),spider_sense=((224,90,106),'.ooo.|o...o|o.o.o|o...o|.ooo.','Чутьё паука','Spider Sense','паучьего чутья','Spider Sense'),hush=((106,118,140),'o....|oo...|ooo..|oooo.|ooooo','Мягкая поступь','Hush','тишины','Hush'))
    for n,(c,g,ru,en,ru2,en2) in I.items():
        a=np.zeros((18,18,4),np.uint8);y,x=np.mgrid[0:18,0:18];r=np.hypot(x-8.5,y-8.5)
        for k,q in((8,.32),(7,.62),(6,.82)):a[r<k]=(*[int(v*q) for v in c],255)
        for j,row in enumerate(g.split('|')):
            for i,ch in enumerate(row):
                if ch=='o':a[4+j*2:6+j*2,4+i*2:6+i*2]=(*[min(255,int(v*1.25+30)) for v in c],255)
        Image.fromarray(a).save(A+f'textures/mob_effect/{n}.png');nm(f'effect.{M}.{n}',ru,en)
        for it,r_,e_ in(('potion','Зелье','Potion of'),('splash_potion','Взрывное зелье','Splash Potion of'),('lingering_potion','Туманное зелье','Lingering Potion of'),('tipped_arrow','Стрела','Arrow of')):nm(f'item.minecraft.{it}.effect.{M}.{n}',f'{r_} {ru2}',f'{e_} {en2}')
if __name__=='__main__':
    RU.clear();EN.clear();go();brews()
    for f,L in(('ru_ru',RU),('en_us',EN)):p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=0)
