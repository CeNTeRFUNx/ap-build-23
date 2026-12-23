"""Blockstates, models, loot, tags, recipes and names of the plants and woods, plus their world features."""
import json,os
M='arachnophobia_nightmare';RS='/home/claude/work/mod/src/main/resources/';A=RS+f'assets/{M}/';D=RS+f'data/{M}/';N=lambda s:s if ':' in s else f'{M}:{s}'
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),separators=(',',':'),ensure_ascii=False)
T=lambda n:N('block/'+n)
WOOD=('bonewood','gloamwood')
FL=dict(web_fern=('Паутинный папоротник','Web Fern'),thorn_bush=('Терновый куст','Thorn Bush'),bone_stalk=('Костяной побег','Bone Stalk'),widow_rose=('Роза вдовы','Widow Rose'),moon_bells=('Лунные колокольцы','Moon Bells'),ember_bloom=('Угольный цвет','Ember Bloom'),dimplecup=('Чашегриб','Dimplecup'),plumphelm=('Толстошлемник','Plump Helmet'),crystal_roots=('Хрустальные корни','Crystal Roots'),glow_sprouts=('Светлые побеги','Glow Sprouts'),silk_reed=('Шёлковый тростник','Silk Reed'),ember_vine=('Тлеющая лоза','Ember Vine'),gloom_grass=('Сумрачная трава','Gloom Grass'))
CUBE=dict(web_grass=('Паутинный дёрн','Web Grass'),web_dirt=('Мёртвая земля','Dead Dirt'),webbed_silkstone=('Опутанный шелкокамень','Webbed Silkstone'),chiseled_chitin=('Резной хитин','Chiseled Chitin'),silk_planks=('Шёлковый настил','Silk Planks'))
WN=dict(bonewood=('костедрева','Bonewood'),gloamwood=('сумеречника','Gloamwood'))
def go():
    LR=json.load(open(A+'lang/ru_ru.json'));LE=json.load(open(A+'lang/en_us.json'))
    def name(n,r,e):LR[f'block.{M}.{n}']=r;LE[f'block.{M}.{n}']=e
    def item(n,m=None,flat=None):
        if flat:J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':T(flat)}})
        J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}') if flat else T(m or n)}})
    def cube(n):J(A+f'models/block/{n}.json',{'parent':'minecraft:block/cube_all','textures':{'all':T(n)}})
    def loot(n,o=None,fn=None):J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':o or [{'type':'minecraft:item','name':N(n)}],'conditions':fn or [{'condition':'minecraft:survives_explosion'}]}]})
    rot=lambda ms:[{'model':T(m),**({'y':a} if a else {})} for m in ms for a in(0,90,180,270)]
    # random variants, as the original artist intended
    for n,v in(('silkstone',['silkstone','silkstone1','silkstone2','silkstone3']),('webbed_soil',['webbed_soil','webbed_soil1','webbed_soil2']),('web_dirt',['web_dirt','web_dirt1','web_dirt2'])):
        for m in v:cube(m)
        J(A+f'blockstates/{n}.json',{'variants':{'':rot(v)}});item(n)
    for m in('chitin_bricks','chitin_bricks1','chitin_bricks2'):cube(m)
    J(A+'blockstates/chitin_bricks.json',{'variants':{'':[{'model':T('chitin_bricks'),'weight':3},{'model':T('chitin_bricks1'),'weight':2},{'model':T('chitin_bricks2'),'weight':2}]}})
    for n in('webbed_silkstone','chiseled_chitin','silk_planks'):cube(n);J(A+f'blockstates/{n}.json',{'variants':{'':{'model':T(n)}}});item(n)
    J(A+'models/block/web_grass.json',{'parent':'minecraft:block/cube_bottom_top','textures':{'top':T('web_grass_top'),'side':T('web_grass_side'),'bottom':T('web_dirt')}});J(A+'blockstates/web_grass.json',{'variants':{'':rot(['web_grass'])}});item('web_grass')
    for n,(r,e) in CUBE.items():name(n,r,e);loot(n) if n!='web_grass' else loot(n,[{'type':'minecraft:alternatives','children':[{'type':'minecraft:item','name':N('web_grass'),'conditions':[{'condition':'minecraft:match_tool','predicate':{'predicates':{'minecraft:enchantments':[{'enchantments':'minecraft:silk_touch','levels':{'min':1}}]}}}]},{'type':'minecraft:item','name':N('web_dirt')}]}])
    for w in WOOD:
        r,e=WN[w]
        for n,s,t in((w+'_log',w+'_log',w+'_log_top'),('stripped_'+w+'_log','stripped_'+w+'_log','stripped_'+w+'_log_top')):
            J(A+f'models/block/{n}.json',{'parent':'minecraft:block/cube_column','textures':{'end':T(t),'side':T(s)}});J(A+f'blockstates/{n}.json',{'variants':{'axis=y':{'model':T(n)},'axis=z':{'model':T(n),'x':90},'axis=x':{'model':T(n),'x':90,'y':90}}});item(n);loot(n)
        for n in(w+'_planks',w+'_leaves'):cube(n);J(A+f'blockstates/{n}.json',{'variants':{'':{'model':T(n)}}});item(n)
        loot(w+'_planks');st=[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}];loot(w+'_leaves',[{'type':'minecraft:alternatives','children':[{'type':'minecraft:item','name':N(w+'_leaves'),'conditions':st},{'type':'minecraft:item','name':N(w+'_sapling'),'conditions':[{'condition':'minecraft:random_chance','chance':.06}]},{'type':'minecraft:item','name':'minecraft:stick','conditions':[{'condition':'minecraft:random_chance','chance':.03}]}]}])
        n=w+'_sapling';J(A+f'models/block/{n}.json',{'parent':'minecraft:block/cross','render_type':'cutout','textures':{'cross':T(n)}});J(A+f'blockstates/{n}.json',{'variants':{'':{'model':T(n)}}});item(n,flat=n);loot(n)
        name(w+'_log','Бревно '+r,e+' Log');name('stripped_'+w+'_log','Обтёсанное бревно '+r,'Stripped '+e+' Log');name(w+'_planks','Доски '+r,e+' Planks');name(w+'_leaves','Листва '+r,e+' Leaves');name(w+'_sapling','Саженец '+r,e+' Sapling')
        for s in('logs','logs_that_burn')[:1]:pass
        J(D+f'recipe/{w}_planks.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':[[N(w+'_log'),N('stripped_'+w+'_log')]],'result':{'id':N(w+'_planks'),'count':4}})
    for n,(r,e) in FL.items():
        ms=[n]+([n+'1',n+'2'] if n=='gloom_grass' else [])
        for m in ms:J(A+f'models/block/{m}.json',{'parent':'minecraft:block/cross','textures':{'cross':T(m)}})
        J(A+f'blockstates/{n}.json',{'variants':{'':[{'model':T(m)} for m in ms]}});item(n,flat=ms[-1]);name(n,r,e)
        if n in('gloom_grass','web_fern'):loot(n,[{'type':'minecraft:item','name':N(n)}],[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}}])
        else:loot(n)
    for h in('bottom','top'):J(A+f'models/block/tall_gloom_grass_{h}.json',{'parent':'minecraft:block/cross','textures':{'cross':T(f'tall_gloom_grass_{h}')}})
    J(A+'blockstates/tall_gloom_grass.json',{'variants':{'half=lower':{'model':T('tall_gloom_grass_bottom')},'half=upper':{'model':T('tall_gloom_grass_top')}}});item('tall_gloom_grass',flat='tall_gloom_grass_top');name('tall_gloom_grass','Высокая сумрачная трава','Tall Gloom Grass');loot('tall_gloom_grass',None,[{'condition':'minecraft:match_tool','predicate':{'items':'minecraft:shears'}},{'condition':'minecraft:block_state_property','block':N('tall_gloom_grass'),'properties':{'half':'lower'}}])
    for m in('silk_vines','silk_vines_plant'):J(A+f'models/block/{m}.json',{'parent':'minecraft:block/cross','textures':{'cross':T(m)}})
    J(A+'blockstates/silk_vines.json',{'variants':{'tip=true':{'model':T('silk_vines')},'tip=false':{'model':T('silk_vines_plant')}}});item('silk_vines',flat='silk_vines_plant');name('silk_vines','Шёлковые лианы','Silk Vines');loot('silk_vines')
    J(A+'models/block/altar_x.json',{'textures':{}}) if 0 else None
    def tag(p,v,ns='minecraft'):
        f=RS+f'data/{ns}/tags/{p}.json';o=json.load(open(f)) if os.path.exists(f) else {'replace':False,'values':[]};o['values']=sorted(set(map(str,o['values']))|{N(x) for x in v});J(f,o)
    logs=[a+w+'_log' for w in WOOD for a in('','stripped_')]
    for k in('block','item'):tag(k+'/logs',logs);tag(k+'/logs_that_burn',logs);tag(k+'/planks',[w+'_planks' for w in WOOD]+['silk_planks']);tag(k+'/leaves',[w+'_leaves' for w in WOOD]);tag(k+'/saplings',[w+'_sapling' for w in WOOD])
    tag('block/mineable/pickaxe',['webbed_silkstone','chiseled_chitin']);tag('block/mineable/shovel',['web_grass','web_dirt']);tag('block/mineable/axe',['silk_planks','silk_vines']);tag('block/dirt',['web_grass','web_dirt','webbed_soil']);tag('block/small_flowers',['widow_rose','moon_bells','ember_bloom']);tag('block/climbable',['silk_vines'])
    tag('block/flora_ground',['web_grass','web_dirt','webbed_soil','silkstone','webbed_silkstone','#minecraft:dirt','#minecraft:nylium','minecraft:calcite','minecraft:smooth_basalt','minecraft:mud','minecraft:clay','minecraft:gravel','minecraft:end_stone','minecraft:netherrack','minecraft:soul_sand','minecraft:soul_soil','minecraft:deepslate','minecraft:stone','minecraft:moss_block'],M)
    sh=lambda n,pat,key,c=1:J(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':'building','pattern':pat,'key':{k:N(v) for k,v in key.items()},'result':{'id':N(n),'count':c}})
    sh('silk_planks',['SP','PS'],{'S':'strong_silk','P':'gloamwood_planks'},4);sh('chiseled_chitin',['#','#'],{'#':'chitin_brick_slab'});J(D+'recipe/webbed_silkstone.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':[N('silkstone'),'minecraft:string'],'result':{'id':N('webbed_silkstone'),'count':1}})
    for f in('widow_rose','moon_bells','ember_bloom'):J(D+f'recipe/dye_from_{f}.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[N(f)],'result':{'id':{'widow_rose':'minecraft:red_dye','moon_bells':'minecraft:light_blue_dye','ember_bloom':'minecraft:orange_dye'}[f],'count':1}})
    json.dump(LR,open(A+'lang/ru_ru.json','w',encoding='utf8'),ensure_ascii=False,indent=1);json.dump(LE,open(A+'lang/en_us.json','w'),indent=1)
def world(pf,cave,surf,J_,D_,N_):
    for f in('bone_tree','gloam_tree'):J_(D_+f'worldgen/configured_feature/{f}.json',{'type':N(f),'config':{}})
    pf('surface_bone_trees','bone_tree',2,surf);pf('surface_gloam_trees','gloam_tree',3,surf);pf('end_gloam_trees','gloam_tree',1,surf)
    pf('deep_gloam_trees','gloam_tree',18,cave(-60,50));pf('web_gloam_trees','gloam_tree',40,cave(-58,116));pf('web_bone_trees','bone_tree',34,cave(-58,116));pf('deep_vines','silk_vine_patch',26,cave(-60,50));pf('web_vines','silk_vine_patch',40,cave(-58,116))
    J_(D_+'worldgen/configured_feature/silk_vine_patch.json',{'type':N('silk_vine_patch'),'config':{}})
    def patch(n,w,tries=40,xz=6,y=3):
        J_(D_+f'worldgen/configured_feature/{n}.json',{'type':'minecraft:random_patch','config':{'tries':tries,'xz_spread':xz,'y_spread':y,'feature':{'feature':{'type':'minecraft:simple_block','config':{'to_place':{'type':'minecraft:weighted_state_provider','entries':[{'data':{'Name':N(k)},'weight':v} for k,v in w.items()]}}},'placement':[{'type':'minecraft:block_predicate_filter','predicate':{'type':'minecraft:all_of','predicates':[{'type':'minecraft:matching_blocks','blocks':'minecraft:air'},{'type':'minecraft:matching_block_tag','offset':[0,-1,0],'tag':N('flora_ground')}]}}]}}})
    fl=lambda lo,hi:cave(lo,hi)[:2]+[{'type':'minecraft:environment_scan','direction_of_search':'down','target_condition':{'type':'minecraft:solid'},'allowed_search_condition':{'type':'minecraft:matching_blocks','blocks':'minecraft:air'},'max_steps':12},{'type':'minecraft:random_offset','xz_spread':0,'y_spread':1},{'type':'minecraft:biome'}]
    patch('flora_forest',dict(gloom_grass=30,web_fern=10,widow_rose=4,moon_bells=3,plumphelm=3,thorn_bush=3));patch('flora_cave',dict(gloom_grass=20,glow_sprouts=14,dimplecup=6,moon_bells=5,plumphelm=6,web_fern=8,silk_reed=5));patch('flora_marsh',dict(silk_reed=20,gloom_grass=18,dimplecup=9,plumphelm=8,glow_sprouts=8));patch('flora_bone',dict(bone_stalk=16,thorn_bush=10,widow_rose=5,gloom_grass=6),20,7);patch('flora_crystal',dict(crystal_roots=18,glow_sprouts=10,moon_bells=4),30);patch('flora_ember',dict(ember_vine=16,ember_bloom=9,thorn_bush=6),30)
    pf('surface_flora','flora_forest',7,surf);pf('deep_flora','flora_cave',70,fl(-60,50));pf('web_flora','flora_cave',90,fl(-58,116));pf('marsh_flora','flora_marsh',90,fl(-58,116));pf('bone_flora','flora_bone',70,fl(-58,116));pf('crystal_flora','flora_crystal',80,fl(-58,116));pf('nether_flora','flora_ember',30,fl(30,120));pf('end_flora','flora_crystal',5,surf)
