"""1.5: six weapons of a giant's size. Geometry like the box mobs: grip at the origin, up is the head, the edge looks to -z."""
from armor3 import RP
import beasts17 as beasts15
import beasts as BT
from beasts import *
BT.RP.update(RP)
import math
N=lambda x:'arachnophobia_nightmare:'+x
ROOT=(0,24,0);TITAN=['molt_axe','swarm_anvil','harvest_moon','hercules_shear','pede_saw','queen_sting']
def link(n,par,pv,L,mk): # a chain of parts, each bent against the last: (rx, length)
    R=[];p=par;v=pv
    for i,(a,l) in enumerate(L):R.append((f'{n}{i}',p,v,(a,0,0),mk(i,l,len(L))));p=f'{n}{i}';v=(0,l,0)
    return R
def shaft(lo,hi,r,wrap,t=3,w=2.2):
    b=[B(-w/2,lo,-w/2,w,hi-lo,w,r,t,'bark')]
    for y in range(int(lo)+3,int(hi)-1,7):b.append(B(-w/2-.25,y,-w/2-.25,w+.5,2.2,w+.5,wrap,4,'cloth',x='rings'))
    return b
def fan(n,par,pv,angs,mk):return [(f'{n}{i}',par,pv,(a,0,0),mk(i,a)) for i,a in enumerate(angs)]
W_={}
# ---- a moulted shell on a bone: two crescents, the front one like a door
W_['molt_axe']=[('w',None,ROOT,(0,0,0),shaft(-15,37,'umber','rust')+[B(-1.8,-19,-1.8,3.6,4.4,3.6,'bone',4,'bone'),B(-1,-21.4,-1,2,2.8,2,'bone',5,'bone'),B(-2.6,24,-3.4,5.2,13,6.8,'umber',3,'plate',x='rim'),B(-2,37,-2,4,3,4,'umber',4,'plate',x='rim'),B(-1.1,40,-1.1,2.2,7,2.2,'bone',5,'bone'),B(-3.1,28,-1.8,6.2,4.6,3.6,'amber' if 'amber' in RP else 'honeyg',5,'slime',x='glow')])]+\
 fan('b','w',(0,30.4,-1),(-58,-38,-19,0,19,38,58),lambda i,a:[B(-1.3+.13*(i%3),-3.4,-13,2.6-.26*(i%3),6.8,11.5,'umber',3+(i%2),'plate',x='rim'),B(-.9+.1*(i%3),-3.6,-17.4,1.8-.2*(i%3),7.2,5,'umber',5,'plate',x='rim'),B(-.45+.08*(i%2),-3.7,-20.6-(1.6 if i in(0,6) else 0),.9-.16*(i%2),7.4,4,'bone',6,'bone')])+\
 fan('k','w',(0,30.4,1),(146,163,180,197,214),lambda i,a:[B(-1+.11*(i%3),-2.6,-10,2-.22*(i%3),5.2,8.6,'umber',3+(i%2),'plate',x='rim'),B(-.4,-2.7,-12.6,.8,5.4,3.2,'bone',6,'bone')])+\
 [(f'r{i}','w',(0,24-i*1.2,s*1.6),(s*(14+i*8),0,0),[B(-.2,-9-i*2,-.8,.4,9+i*2,1.6,'rust',4,'cloth',x='fringe')]) for i,s in enumerate((1,-1,1))]
# ---- the anvil: a block of the hive's own rock in iron bands, honey burning in the cells
W_['swarm_anvil']=[('w',None,ROOT,(0,0,0),shaft(-14,30,'umber','rust',3,2.6)+[B(-2,-18,-2,4,4.4,4,'basalt',4,'plate',x='rim')]),
 ('h','w',(0,33,0),(0,0,0),[B(-6.5,-6.5,-12,13,13,24,'basalt',3,'rock'),B(-7.2,-7.2,-8.6,14.4,14.4,3,'black',5,'plate',x='rim'),B(-7.2,-7.2,5.6,14.4,14.4,3,'black',5,'plate',x='rim'),B(-7,-7,-14.4,14,14,3,'basalt',5,'plate',x='rim'),B(-7,-7,11.4,14,14,3,'basalt',5,'plate',x='rim'),
  B(-2.4,6.4,-3,4.8,3.4,6,'black',4,'plate',x='rim'),B(-1.2,9.6,-1.2,2.4,3,2.4,'honeyg',5,'slime',x='glow'),*[B(s*6.6-.6,-3.4+j*4.2,-4+k*4.4+(j%2)*1.6,1.2,2.8,2.8,'honeyg',5+(j+k)%2,'slime',x='glow') for s in(-1,1) for j in range(2) for k in range(2)]]),
 *[(f's{i}','h',((-3.6,3.6,-3.6,3.6)[i],(-3.6,-3.6,3.6,3.6)[i],-14),((-10,-10,10,10)[i]*1.,0,0),[B(-1.4,-1.4,-4,2.8,2.8,4.4,'black',5,'bone'),B(-.7,-.7,-6.4,1.4,1.4,2.8,'bone',6,'bone')]) for i in range(4)],
 *[(f't{i}','h',(0,(-3.6,0,3.6)[i],14),(0,0,0),[B(-5.6,-1,0,11.2,2,1.6,'honeyg',4+(i==1),'slime',x='glow')]) for i in range(3)],
 *[(f'c{i}','w',(0,26,s*2.2),(s*18,0,0),[B(-.5,-7-3*i,-.5,1,7+3*i,1,'black',4,'plate',x='rings'),B(-1.3,-9.4-3*i,-1.3,2.6,2.6,2.6,'honeyg',5,'slime',x='glow')]) for i,s in enumerate((1,-1))]]
# ---- a scythe that has eaten the moon
W_['harvest_moon']=[('w',None,ROOT,(4,0,0),shaft(-22,14,'night','lilac',3,2)+[B(-1.5,-25,-1.5,3,3.4,3,'moon',5,'plate',x='rim')]),('w1','w',(0,14,0),(-9,0,0),shaft(-1,20,'night','lilac',3,2)),('w2','w1',(0,19.4,0),(16,0,0),shaft(-1,10,'night','lilac',4,2)+[B(-2,6,-2.6,4,6,5.4,'moon',4,'plate',x='rim'),B(-2.4,7.4,-1.4,4.8,3,2.8,'moon',7,'slime',x='glow')])]+\
 link('b','w2',(0,9.4,-1.6),[(-78,8),(-9,7.6),(-12,7.2),(-14,6.8),(-16,6),(-18,5.2),(-18,4.2),(-16,3.6)],lambda i,l,n:[B(-(1.5-i*.13),-.3,-(1.2),2*(1.5-i*.13),l+.9,(5.8,6.6,6.6,6.2,5.4,4.4,3.2,2)[i]*.62+1.2,'moon',3+i%2,'plate',x='rim'),B(-.45+.09*(i%2),-.4,(5.8,6.6,6.6,6.2,5.4,4.4,3.2,2)[i]*.62-.4,.9-.18*(i%2),l+1.2,(3.4,3.6,3.6,3.4,3,2.4,1.8,1)[i],'moon',7,'ice',x='glow' if i%2 else '')])+\
 fan('m','w2',(0,9.4,2),(160,182,204),lambda i,a:[B(-.8,-1.8,-8,1.6,3.6,8,'moon',4+i%2,'plate',x='rim'),B(-.35,-1.9,-10,.7,3.8,2.6,'moon',7,'ice')])+\
 [(f'v{i}','w2',(s*1.6,8,0),(20,0,s*-(40+22*i)),[B(-.2,0,-2.4,.4,9-2*i,5,'lilac',5-i,'wing',x='spots',sp=('ghost',6))]) for i in range(2) for s in(1,-1)][:0]
W_['harvest_moon']+=[(f'v{i}{"L" if s>0 else "R"}','w2',(s*1.6,8,1),(24,0,-s*(38+24*i)),[B(-.2,0,-2.4,.4,10-2.6*i,5.4,'lilac',5-i,'wing',x='rim')]) for i in range(2) for s in(1,-1)]
# ---- the jaws of a stag beetle, as they were, on a pole
W_['hercules_shear']=[('w',None,ROOT,(0,0,0),shaft(-20,20,'umber','moss',3,2.4)+[B(-1.8,-24,-1.8,3.6,4.4,3.6,'lacq',5,'plate',x='rim'),B(-1,-28,-1,2,4.4,2,'bone',5,'bone'),B(-3,17,-6,6,10,12,'lacq',3,'plate',x='rim'),B(-3.6,19,-3,7.2,5,6,'honeyg',5,'slime',x='glow'),B(-2.4,26,-4.6,4.8,3,9.2,'lacq',5,'plate',x='rim')])]+\
 [q for s,L in((1,'F'),(-1,'K')) for q in link('j'+L,'w',(0,26,s*4.4),[(s*46,8),(s*-8,8),(s*-22,7.4),(s*-26,6.6),(s*-24,5.6),(s*-18,4.6)],lambda i,l,n,s=s:[B(-(2.4-i*.3),-.6,-(2.8-i*.34),2*(2.4-i*.3),l+1,2*(2.8-i*.34),'lacq',3+i%2+(i==5),'plate',x='rim'),*([B(-.9,l*.35,(-s)*(2.4-i*.3)-(4.4 if s>0 else 0) if 0 else (s*(2.2-i*.3)-(0 if s>0 else 4.6)),1.8,2.6,4.6,'bone',6,'bone')] if i in(1,2,3,4) else []),*([B(-.8,l,-.9,1.6,3.4,1.8,'bone',6,'bone')] if i==5 else [])])]
# ---- a spine that did not stop crawling
W_['pede_saw']=[('w',None,ROOT,(0,0,0),shaft(-13,8,'black','scol',3,2.4)+[B(-1.9,-17,-1.9,3.8,4.4,3.8,'scol',4,'plate',x='rim'),B(-2,8,-7,4,3.4,14,'scol',3,'plate',x='rim'),B(-1.4,9,-10,2.8,2.4,3.6,'fire',5,'bone'),B(-1.4,9,6.4,2.8,2.4,3.6,'fire',5,'bone')])]+\
 link('s','w',(0,11,0),[(3,5)]+[((4,-4,-4,4,5,-5,-4,4)[i%8],5) for i in range(8)]+[(0,4)],lambda i,l,n:[B(-(1.9-i*.08),0,-(5-i*.28),2*(1.9-i*.08),l+.3,2*(5-i*.28),'scol',3+i%2,'plate',x='rim'),B(-1.1,.6,-(6.4-i*.28),2.2,l-1.4,2*(6.4-i*.28),'black',3,'plate'),B(-(2.3-i*.08),1.4,-1.1,2*(2.3-i*.08),1.8,2.2,'fire',5,'slime',x='glow')])+\
 [(f't{i}{"F" if s<0 else "K"}',f's{i}',(0,2.6,s*(5.8-i*.28)),(s*-0+s*62*1.,0,0) if 0 else (-s*60.,0,0),[B(-.8,.6,-1,1.6,5.4-i*.25,2,'fire',4,'bone'),B(-.5,5.6-i*.25,-.7,1,3,1.4,'bone',6,'bone')]) for i in range(9) for s in(-1,1)]+\
 [('tip','s9',(0,3.6,0),(0,0,0),[B(-1,0,-1.8,2,4,3.6,'scol',5,'plate'),B(-.6,3.4,-1,1.2,5,2,'bone',6,'bone')])]
# ---- what the queen left in the wall when she flew
W_['queen_sting']=[('w',None,ROOT,(0,0,0),shaft(-20,10,'black','honeyg',3,2.4)+[B(-2,-24,-2,4,4.4,4,'honeyg',4,'plate',x='rim'),B(-3.4,8,-3.4,6.8,5,6.8,'black',4,'plate',x='rim rings'),B(-4.4,12.4,-4.4,8.8,4,8.8,'honeyg',4,'plate',x='rim')]),
 *[(f'g{i}','w',(0,10,0),(0,i*90+45,0),[]) for i in range(4)],*[(f'q{i}',f'g{i}',(0,0,-3.4),(-58,0,0),[B(-2.4,0,-.5,4.8,9,1,'black',4,'plate',x='rim'),B(-1.4,8.4,-.4,2.8,3.6,.8,'honeyg',5,'plate')]) for i in range(4)],
 ('s0','w',(0,16,0),(0,45,0),[B(-3.4,0,-3.4,6.8,7,6.8,'black',3,'plate',x='rim'),B(-3.7,2.4,-3.7,7.4,2,7.4,'honeyg',5,'plate')]),('s1','s0',(0,7,0),(0,0,0),[B(-2.8,0,-2.8,5.6,8,5.6,'honeyg',4,'plate',x='rim'),B(-3,3,-3,6,1.6,6,'black',3,'plate')]),('s2','s1',(0,8,0),(0,0,0),[B(-2.2,0,-2.2,4.4,9,4.4,'black',4,'plate',x='rim'),B(-2.4,3.4,-2.4,4.8,1.4,4.8,'tox',6,'slime',x='glow')]),
 ('s3','s2',(0,9,0),(0,0,0),[B(-1.6,0,-1.6,3.2,9,3.2,'honeyg',5,'plate',x='rim')]),('s4','s3',(0,9,0),(0,0,0),[B(-1,0,-1,2,8,2,'black',5,'plate'),B(-.5,7.6,-.5,1,5,1,'tox',7,'slime',x='glow')]),
 *[(f'b{i}',('s1','s2','s2','s3')[i],((2,-2,2,-1.4)[i],(5,2,6,4)[i],(-2,2,2,-1.4)[i]),(0,(45,225,135,45)[i],0),[B(-.5,-.4,-3,1,1.2,3.4,'bone',5,'bone'),B(-.4,-2.2,-3.4,.8,2.4,.8,'bone',6,'bone')]) for i in range(4)]]
def shots(S=430):
    I=[]
    for n in TITAN:
        for y in(-78,-35):I.append(preview('titan_'+n,S,yaw=y))
    return I
for n in TITAN:MOB['titan_'+n]=dict(size=(1,1),parts=W_[n],idle=[],walk=[],clips={},tw=256)
DATA=dict(
 molt_axe=('Секира Линьки','Moltcleaver','Щит из сброшенного панциря, насаженный на кость','A door of shed chitin on a bone','Вихрь: крутишься на месте и рубишь всех вокруг','Whirlwind: spin and cut down everyone around',['RAR','RSR',' S '],dict(R='molt_husk',A='amber_fossil',S='mother_bone'),'emperor'),
 swarm_anvil=('Наковальня Роя','Swarm Anvil','Кусок муравейника в железе. Мёд внутри ещё горит','A piece of the anthill in iron. The honey inside still burns','Обвал: прыжок и удар, от которого трескается земля','Cave-in: leap and break the ground where you land',['PFP','PAP',' S '],dict(P='polished_formic',F='queen_amber',A='minecraft:anvil',S='minecraft:blaze_rod'),'antqueen'),
 harvest_moon=('Серп Жатвы','Harvest Moon','Лезвие отросло за одно полнолуние','The blade grew in a single full moon','Жатва: притягивает всех перед тобой под лезвие','Reaping: draws everyone before you under the blade',['MMS','M S','  S'],dict(M='moonsilver_block',S='wing_silk'),'skyqueen'),
 hercules_shear=('Жвала Геркулеса','Hercules Shears','Им было тесно на голове','They had outgrown the head','Таран: несёшься вперёд и сносишь всё на пути','Charge: rush ahead and carry off whatever stands there',['J J','JRJ',' S '],dict(J='mantis_blade',R='royal_chitin',S='minecraft:blaze_rod'),'mantisdragon'),
 pede_saw=('Хребет Артроплевры','Arthropleura Spine','Звенья всё ещё пытаются ползти','The links still try to crawl','Мясорубка: широкий вихрь, раны кровоточат','Meat grinder: a wide whirl, the wounds keep bleeding',[' P ','PIP',' S '],dict(P='scolo_plate',I='colossus_heart',S='minecraft:blaze_rod'),'scolomother'),
 queen_sting=('Жало Царицы','Queen\'s Sting','Она оставила его в стене и улетела','She left it in the wall and flew away','Прокол: выпад сквозь ряды, яд расходится волной','Piercing: a lunge through the ranks, venom spreads in a wave',['V  ',' B ','  S'],dict(V='venom_crystal',B='voidsteel_block',S='royal_chitin'),'swarmqueen'))
def data():
    import jewels as JW
    A,D,M,J=JW.A,JW.D,JW.M,JW.J;q=lambda x:x if ':' in x else N(x);LANG={'ru_ru':{},'en_us':{}}
    def say(k,r,e):LANG['ru_ru'][k]=r;LANG['en_us'][k]=e
    for n,(r,e,tr,te,sr,se,pat,key,boss) in DATA.items():
        build('titan_'+n)
        im=preview('titan_'+n,560,yaw=-82).rotate(-45 if n!='harvest_moon' else -38,Image.BICUBIC,expand=False);bb=im.getbbox();im=im.crop(bb);k=max(im.size);S=Image.new('RGBA',(k,k));S.paste(im,((k-im.width)//2,(k-im.height)//2));a=np.asarray(S.resize((32,32),Image.LANCZOS)).copy();a[...,3]=np.where(a[...,3]>96,255,0)
        al=a[...,3]>0;p=np.pad(al,1);edge=~al&(p[:-2,1:-1]|p[2:,1:-1]|p[1:-1,:-2]|p[1:-1,2:]);a[edge]=(18,12,18,255);Image.fromarray(a).save(A+f'textures/item/{n}.png')
        J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/'+n)}})
        J(A+f'items/{n}.json',{'model':{'type':'minecraft:select','property':'minecraft:display_context','cases':[{'when':['gui','ground','fixed','head'],'model':{'type':'minecraft:model','model':N('item/'+n)}}],'fallback':{'type':'minecraft:empty'}}})
        J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'equipment','pattern':pat,'key':{a_:q(b) for a_,b in key.items()},'result':{'id':N(n),'count':1}})
        say(f'item.{M}.{n}',r,e);say(f'titan.{M}.{n}',tr,te);say(f'titan.{M}.{n}.special',sr,se)
        f=D+f'loot_table/entities/{boss}.json';o=json.load(open(f));o['pools']=[p_ for p_ in o.get('pools',[]) if p_.get('entries',[{}])[0].get('name')!=N(n)]+[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:random_chance','chance':.5}]}];J(f,o)
    say(f'titan.{M}.how','ЛКМ: три удара подряд, каждый свой','Left click: three blows in a row, each of its own');say(f'titan.{M}.special','ПКМ: ','Right click: ')
    T=JW.RS+'data/minecraft/tags/item/enchantable/'
    for t in('sword','sharp_weapon','fire_aspect','durability','vanishing'):
        f=T+t+'.json';o=json.load(open(f)) if os.path.exists(f) else {'values':[]};o['values']=list(dict.fromkeys(o['values']+[N(n) for n in DATA]));J(f,o)
    for f,L in LANG.items():
        p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
    print(len(DATA),'titans')
if __name__=='__main__':
    if len(sys.argv)>1:
        I=shots();T=Image.new('RGB',(4*430,3*430),(120,130,145))
        for i,q in enumerate(I):T.paste(q,(i%4*430,i//4*430),q)
        T.save('/tmp/titan.png')
    else:data()
