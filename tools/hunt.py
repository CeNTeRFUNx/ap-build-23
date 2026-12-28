"""1.14: the ship without a shore, letters in bottles, what is fitted to a ship."""
import works
from works import *
T=AB.T;T.clear()
def icons():
    def put(n,a):Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
    import arms_wild as AW
    AW.RP.update(cpi=AW.H('2a1008 5a2814 8c4424 b8663a d88a58 eeb084 fad4b0 fff0e0'),gls=AW.H('10241c 1c4034 306450 4c8c70 74b498 a4d8c0 d0f0e2 f4fffa'),hot=AW.H('3a0c04 7a1c08 b83a0c e06414 f4942c fcc454 fee89a fffbe0'),ppr=AW.H('4a3420 7a5a38 a8845a ccaa7c e2c89c f0deba faf0d8 fffcf0'))
    cp=mat('cpi',.12,.5,spec=.9);gl=mat('gls',.08,.4,spec=.9,bias=.08);ht=mat('hot',.2,.4,spec=.6);pp=mat('ppr',.12,.4);wd=mat('ant',.2,.6);pit=mat('pit',.1,.4,spec=1.1,bias=.14)
    F=dict(ship_plating=lambda s:([s.tube([(-5.4,y,0),(0,y-.8,1.4),(5.4,y,0)],[1.6,1.7,1.6],cp,.3) for y in(4.6,1.8,-1,-3.8)],[s.ell((x,y-.2,2.4),(.7,.7,.5),gd,0) for x in(-3.6,3.6) for y in(4.6,1.8,-1,-3.8)]),
     ghost_sails=lambda s:(s.tube([(-6,5.4,0),(6,5.4,0)],[1.1,1.1],wd,.2),[s.tri((x-1.6,5,.6),(x+1.6,5,.6),(x+1.2,-l,.6),gl,1.,.4) for x,l in((-4.4,3),(-1.6,6),(1.4,2.4),(4.2,5.4))],[s.tri((x-1.6,5,.6),(x+1.2,-l,.6),(x-1.4,-l+1,.6),gl,1.,.4) for x,l in((-4.4,3),(-1.6,6),(1.4,2.4),(4.2,5.4))]),
     hot_shot=lambda s:(s.ell((0,0,0),(5.4,5.4,5),pit,.2),s.tube([(-4,1,3.4),(-1.4,2.2,4.6),(.4,-.4,5),(3.6,.8,3.6)],[.8]*4,ht,.1),s.tube([(-1,-3.8,3.4),(.4,-.4,5),(1.4,3.8,3.4)],[.7]*3,ht,.1),s.ell((.2,.2,5),(1.4,1.4,.7),mat('hot',.0,.2,spec=1,bias=.3),0)),
     treasure_note=lambda s:(s.tube([(-4.4,-4.4,0),(1.6,1.6,0)],[3.4,3.4],gl,.2),s.tube([(1.6,1.6,0),(4.2,4.2,0)],[2.6,1.3],gl,.1),s.tube([(4,4,.4),(6,6,.4)],[1.5,1.4],wd,.2),s.tube([(-3.8,-3.4,3),(.6,1,3)],[1.7,1.7],pp,.3),s.tube([(-2.6,-.8,4.6),(-.6,-2.6,4.6)],[.5,.5],mat('gore' if 'gore' in AW.RP else 'cpi',.1,.4),0)))
    class Less:
        def __init__(q,s,k=.9):q.s=s;q.k=k
        def m(q,p):return tuple(v*q.k for v in p)
        def tube(q,P,R,*a,**w):return q.s.tube([q.m(p) for p in P],[r*q.k for r in R],*a,**w)
        def ell(q,c,r,*a,**w):return q.s.ell(q.m(c),q.m(r),*a,**w)
        def tri(q,a,b,c,*r,**w):return q.s.tri(q.m(a),q.m(b),q.m(c),*r,**w)
    for k,f in F.items():put(k,S16(lambda s:f(Less(s))).astype(float))
def loot():
    it=lambda i,w_,a=1,b=1:{'type':'minecraft:item','name':i if ':' in i else N(i),'weight':w_,**({'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b}}]} if b>1 else {})}
    pool=lambda r,*q,ch=None:{'rolls':r if isinstance(r,int) else {'type':'minecraft:uniform','min':r[0],'max':r[1]},'entries':list(q),**({'conditions':[{'condition':'minecraft:random_chance','chance':ch}]} if ch else {})}
    rich=[it(V('gold_ingot'),10,4,12),it(V('emerald'),9,3,10),it(V('diamond'),7,1,4),it('pearl_bubble',7,2,5),it(V('gold_block'),4,1,3),it(V('golden_apple'),5,1,3),it('moonsilver_ingot',6,2,5),it('prismite',4,1,3),it(V('experience_bottle'),6,4,10),it('ichor',5,1,3)]
    J(D+'loot_table/chests/pirate_hoard.json',{'type':'minecraft:chest','pools':[pool((7,10),*rich),pool((2,4),it('cannonball',6,8,20),it('hot_shot',4,4,10),it('sailcloth',4,2,6),it(V('gunpowder'),6,4,12)),pool(1,it('sea_medallion' if os.path.exists(A+'items/sea_medallion.json') else V('heart_of_the_sea'),1),it('master_rune',3),it(V('enchanted_golden_apple'),1),it('voidsteel_ingot',2,1,2)),pool(1,it('treasure_note',1),ch=.25)]})
    J(D+'loot_table/chests/ghost_ship.json',{'type':'minecraft:chest','pools':[pool((6,9),*rich),pool((2,3),it('hot_shot',5,6,14),it('cannonball',5,10,24),it('ship_cannon',2,1,2)),pool(1,it('treasure_note',1)),pool(1,it('ghost_sails',1),ch=.5),pool(1,it('master_rune',3,1,2),it('ghost_ingot' if os.path.exists(A+'items/ghost_ingot.json') else 'voidsteel_ingot',2,1,3),it('colossus_heart',1))]})
    J(D+'loot_table/entities/deckhand.json',{'type':'minecraft:entity','pools':[e(V('nautilus_shell'),0,1,.15),e(V('gold_nugget'),1,6),e(V('kelp'),0,2),e('treasure_note',1,1,.04)]})
    J(D+'loot_table/entities/ghost_captain.json',{'type':'minecraft:entity','pools':[e(V('gold_ingot'),3,8),e('ichor',1,3),e('hot_shot',4,8),e('ghost_sails',1,1,.35),e(V('diamond'),1,3)]})
    for n in('seacity','whalers','wrecks'): # a bottle among the rest
        f=D+f'loot_table/chests/realm_{n}.json';o=json.load(open(f));o['pools']=[p for p in o['pools'] if 'treasure_note' not in json.dumps(p)]+[pool(1,it('treasure_note',1),ch=.2)];J(f,o)
    J(D+'recipe/hot_shot.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['CCC','CBC','CCC'],'key':{'C':N('cannonball'),'B':'minecraft:blaze_powder'},'result':{'id':N('hot_shot'),'count':8}})
def breathe():
    f=RS+'data/minecraft/tags/entity_type/can_breathe_under_water.json';o=json.load(open(f)) if os.path.exists(f) else {'replace':False,'values':[]};o['values']=sorted(set(o['values'])|{N('deckhand'),N('ghost_captain')});J(f,o)
def words_():
    for k,r,x in(('ship_plating','Медная обшивка','Copper Plating'),('ghost_sails','Призрачные паруса','Ghost Sails'),('hot_shot','Калёное ядро','Hot Shot'),('treasure_note','Записка в бутылке','Letter in a Bottle')):nm(f'item.{M}.{k}',r,x)
    nm(f'entity.{M}.ghost_ship','Корабль без берега','The Shoreless Ship')
    for k,v in {'ghost.comes':('Из темноты идёт корабль. На нём никто не гребёт','A ship comes out of the dark. Nobody rows it'),'ghost.hull':('Корабль без берега: %s%%','The Shoreless Ship: %s%%'),'ghost.sinks':('Корабль уходит под воду. Добыча всплывёт','The ship goes under. What it carried will float up'),
     'note.read':('Почерк дрожит, но место названо. Держи записку в руке: она укажет путь','The hand shook, but the place is named. Hold the letter: it shows the way'),'note.way':('%s  до клада %s блоков','%s  %s blocks to the treasure'),'note.dig':('Копай здесь: %s блока вниз','Dig here: %s blocks down'),'note.found':('Клад найден','The treasure is found'),'note.elsewhere':('Здесь этих берегов нет','There are no such shores here')}.items():nm(f'message.{M}.{k}',*v)
if __name__=='__main__':
    import ships
    icons();loot();breathe();words_();home.T.clear();home.T.update(T);home.words();print('hunt ok',len(T))
