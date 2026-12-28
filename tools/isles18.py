"""1.18: the lighthouse, the pirates' bay, the hall of the Weaver: where they stand, what lies in them, what they are called."""
import works
from works import *
T=AB.T;T.clear()
V=lambda s:'minecraft:'+s
def it_(n,w=1,a=1,b=1):return {'type':'minecraft:item','name':n if ':' in n else N(n),'weight':w,'functions':[{'function':'minecraft:set_count','count':a if a==b else {'type':'minecraft:uniform','min':a,'max':b}}]}
def pool(r,*q,ch=None):o={'rolls':r if isinstance(r,int) else {'type':'minecraft:uniform','min':r[0],'max':r[1]},'entries':list(q)};return {**o,'conditions':[{'condition':'minecraft:random_chance','chance':ch}]} if ch else o
def places():
    deep=['deep_ocean','deep_cold_ocean','deep_lukewarm_ocean','ocean','cold_ocean','lukewarm_ocean','warm_ocean']
    for n,b in dict(lighthouse=deep+['deep_frozen_ocean'],piratebay=['deep_lukewarm_ocean','lukewarm_ocean','warm_ocean','deep_ocean','ocean']).items():
        J(D+f'tags/worldgen/biome/has_structure/{n}.json',{'values':[V(x) for x in b]});J(D+f'worldgen/structure/{n}.json',{'type':N('colossus'),'biomes':'#'+N(f'has_structure/{n}'),'step':'top_layer_modification','spawn_overrides':{},'terrain_adaptation':'none','shape':n})
    J(D+'worldgen/structure_set/isles.json',{'structures':[{'structure':N(n),'weight':1} for n in('lighthouse','piratebay')],'placement':{'type':'minecraft:random_spread','spacing':22,'separation':9,'salt':318820117,'exclusion_zone':{'other_set':N('open_sea'),'chunk_count':8}}})
    d=json.load(open(D+'dimension_type/womb.json'));d.update(ambient_light=.55);J(D+'dimension_type/loom.json',d);d=json.load(open(D+'dimension/womb.json'));d['type']=N('loom');d['generator']['settings']['biome']=N('loom');J(D+'dimension/loom.json',d);J(D+'worldgen/biome/loom.json',json.load(open(D+'worldgen/biome/womb.json')))
def loot():
    sea=[it_(V('emerald'),9,4,12),it_(V('gold_ingot'),8,4,12),it_(V('iron_ingot'),7,4,10),it_(V('diamond'),5,1,4),it_(V('golden_apple'),5,1,3),it_(V('experience_bottle'),6,4,10),it_(V('nautilus_shell'),4,1,2),it_('moonsilver_ingot',4,1,4)]
    J(D+'loot_table/chests/realm_lighthouse.json',{'type':'minecraft:chest','pools':[pool((6,9),*sea,it_(V('lantern'),7,2,6),it_('blubber',7,3,9),it_(V('glowstone_dust'),6,6,16),it_(V('spyglass'),2),it_(V('compass'),3)),pool(1,it_('keeper_lamp',1),it_('kraken_hide',3,1,3),it_(V('heart_of_the_sea'),2),it_('ichor',4,1,3),ch=.4)]})
    J(D+'loot_table/chests/realm_piratebay.json',{'type':'minecraft:chest','pools':[pool((7,11),*sea,it_(V('gold_block'),5,1,3),it_(V('gunpowder'),8,6,16),it_(V('cooked_cod'),6,3,8),it_(V('raw_gold'),6,4,12),it_('prismite',2,1,2) if ex('prismite') else it_(V('amethyst_shard'),3,3,8),it_('captain_seal',2)),pool(1,it_('wreck_cutlass',1),it_('mega_tooth',3,1,3),it_(V('enchanted_golden_apple'),2),it_(V('netherite_scrap'),4,1,2),ch=.45)]})
    lt=lambda k,*q:J(D+f'loot_table/entities/{k}.json',{'type':'minecraft:entity','pools':[pool(1,q_) if isinstance(q_,dict) else pool(1,q_[0],ch=q_[1]) for q_ in q]})
    lt('keeper',it_('keeper_lamp'),it_('lord_seal'),it_('ichor',1,2,5),it_(V('heart_of_the_sea')),it_(V('glowstone'),1,4,9),it_(V('diamond'),1,3,7),it_(V('experience_bottle'),1,12,20))
    lt('wreckback',it_('wreck_cutlass'),it_('lord_seal'),it_('ichor',1,3,6),it_('chitin',1,14,24),it_(V('gold_block'),1,3,6),it_(V('nautilus_shell'),1,2,5),it_(V('netherite_scrap'),1,1,3),it_(V('experience_bottle'),1,12,20))
    lt('fateweaver',it_('loom_needle'),it_('fate_thread',1,10,14),it_('lord_seal',1,2,2),it_('strong_silk',1,40,64),it_('ichor',1,8,14),it_(V('netherite_ingot'),1,2,4),it_(V('nether_star')),it_(V('enchanted_golden_apple'),1,1,2),it_(V('experience_bottle'),1,32,48))
    f=D+'loot_table/entities/chained_king.json';o=json.load(open(f));o['pools'].append(pool(1,it_('weaver_thread')));J(f,o)
ex=lambda n:os.path.exists(A+f'items/{n}.json')
def words_():
    t=lambda k,r,e:nm(k.replace('@',M),r,e)
    t('structure.@.lighthouse','Мёртвый маяк','The Dead Light');t('structure.@.piratebay','Пиратская бухта','The Pirates\' Bay');t('structure.@.loom','Зал Ткачихи','The Weaver\'s Hall')
    t('biome.@.loom','Зал Ткачихи','The Weaver\'s Hall');t('dimension.@.loom','Зал Ткачихи','The Weaver\'s Hall')
    t('entity.@.weaver','Ткач','Weaver')
    t('tooltip.@.weaver_thread','ПКМ: в зал Ткачихи. ПКМ там: домой','Use: to the Weaver\'s hall. Use it there: home')
    t('message.@.loom.awake','Она откладывает иглу','She lays her needle down');t('message.@.loom.bound','Её жизнь намотана на веретёна. Руби их','Her life is wound on the spindles. Cut them down');t('message.@.loom.spools','Удар уходит в нить. Веретён осталось: %s','The blow runs off along the thread. Spindles left: %s');t('message.@.loom.over','Нитей больше нет. Никто никого не держит','There are no more threads. Nobody holds anybody')
def icon():
    I=np.zeros((16,16,4),np.uint8);c=lambda h:(*[int(h[i:i+2],16) for i in(0,2,4)],255)
    for y in range(1,15):
        for x in range(4,12):
            if y in(1,2,13,14):
                if 5<=x<=10:I[y,x]=c(('6a4826','8a6238','a67c4a','8a6238','6a4826','4a3018')[x-5])
            elif 5-(5<y<10)<=x<=10+(5<y<10):I[y,x]=c(('7a1420','b02430','d84a48','f07a68')[min(3,max(0,(11-x)//2))] if (x+y)%3 else '5a0e1a')
    for x,y in((12,8),(13,9),(13,10),(12,11),(12,12),(13,13),(14,14)):I[y,x]=c('f07a68')
    Image.fromarray(I).save(A+'textures/item/weaver_thread.png');J(A+'items/weaver_thread.json',{'model':{'type':'minecraft:model','model':N('item/weaver_thread')}});J(A+'models/item/weaver_thread.json',{'parent':'minecraft:item/generated','textures':{'layer0':N('item/weaver_thread')}});nm(f'item.{M}.weaver_thread','Нить Ткачихи','The Weaver\'s Thread')
if __name__=='__main__':
    places();icon();loot();words_();home.T.clear();home.T.update(T);home.words();print('isles ok',len(T))
