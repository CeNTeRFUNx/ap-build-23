"""1.13: benches, furnaces, chests, ships: recipes, words, windows, icons. The shapes are in ships.py, ware.py and home.py."""
import ships
from ships import block_model,PR,preview
import abyss as AB
from abyss import *
import gear3
from jewels import panel,slot,bag,well
RS='/home/claude/work/mod/src/main/resources/';T=AB.T;T.clear()
def blocks():
    for n in PR:block_model(n)
    V_=lambda n:N('block/prop_'+n);ro=dict(north=0,east=90,south=180,west=270);at=lambda n,y:{'model':V_(n),**({'y':y} if y else {})}
    for n in('great_bench','grand_bench'):J(A+f'blockstates/{n}.json',{'variants':{f'facing={f}':at(n,y) for f,y in ro.items()}})
    for n in('brisk_furnace','infernal_furnace'):J(A+f'blockstates/{n}.json',{'variants':{f'facing={f},lit={l}':at(n+('_lit' if l=='true' else ''),y) for f,y in ro.items() for l in('true','false')}})
    for n,ru,en in(('great_bench','Мастерская','Workshop Bench'),('grand_bench','Верстак корабельщика',"Shipwright's Bench"),('brisk_furnace','Быстрая печь','Brisk Furnace'),('infernal_furnace','Адская печь','Infernal Furnace')):
        J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':V_(n)}});J(D+f'loot_table/blocks/{n}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':N(n)}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]});nm(f'block.{M}.{n}',ru,en)
        f=RS+f'data/minecraft/tags/block/mineable/{"axe" if "bench" in n else "pickaxe"}.json';o=json.load(open(f));o['values']=sorted(set(map(str,o['values']))|{N(n)});J(f,o)
def windows():
    import cv2
    def wide(w,h,seed):
        # the frame of jewels.panel is 256 at most: two halves are laid side by side
        im=np.zeros((256,512,4),np.float32);a=panel(256,h,seed);b=panel(256,h,seed+7);c=panel(256,h,seed+13);im[:h,:200]=a[:h,:200]
        for x in range(200,w-60,190):im[:h,x:min(x+190,w)]=c[:h,30:30+min(190,w-x)]
        im[:h,w-60:w]=b[:h,196:256];return im
    save=lambda im,n:Image.fromarray(im.clip(0,255).astype(np.uint8)).save(A+f'textures/gui/{n}.png')
    for k in(4,5):
        im=wide(260,216,20+k);bag(im,48,132);well(im,10,19,92,91);o=(5-k)*9
        for r in range(k):
            for c in range(k):slot(im,118+o+c*18,20+o+r*18)
        for i in range(9):im[62-i//2:66+i//2+0,213+(8-i):214+(8-i),:3]=(150,112,78)
        slot(im,228,52,24,24,(52,34,30));im[63:65,210:214,:3]=(150,112,78);save(im,f'bench_{k}')
    for k in(14,18):
        im=wide(14+k*18,224,40+k);bag(im,8+(k-9)*9,140)
        for r in range(6):
            for c in range(k):slot(im,8+c*18,18+r*18)
        save(im,f'hoard_{k}')
def icons():
    def small(n,yaw,out,s=16):
        im=preview('titan_'+n,512,yaw=yaw);im=im.crop(im.getbbox());k=max(im.size);S=Image.new('RGBA',(k,k));S.paste(im,((k-im.width)//2,(k-im.height)//2));a=np.asarray(S).astype(float);f=a[...,3:]/255;q=np.asarray(Image.fromarray(np.dstack([a[...,:3]*f,a[...,3]]).astype(np.uint8)).resize((s-2,s-2),Image.BOX)).astype(float);q=np.pad(q,((1,1),(1,1),(0,0)));al=q[...,3]>96;rgb=np.where(al[...,None],q[...,:3]/np.maximum(q[...,3:]/255,.1)*1.14,0);b=np.pad(al,1);rg=(b[:-2,1:-1]|b[2:,1:-1]|b[1:-1,:-2]|b[1:-1,2:])&~al;rgb[rg]=(14,9,14);put(out,np.dstack([rgb.clip(0,255),(al|rg)*255]))
    def put(n,a):Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A+f'textures/item/{n}.png');J(A+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
    [ships.build('titan_'+q) for q in('ball','ghostship','ghostsails')];small('ship',-62,'ship',32);small('sailboat',-70,'sailboat',32)
    ir=mat('iron',.12,.5,spec=.9);wd=mat('ant',.2,.6);cl=mat('silk',.1,.4,bias=.1)
    F=dict(cannonball=lambda s:(s.ell((0,0,0),(5.8,5.8,5.2),mat('pit',.1,.4,spec=1.2,bias=.16),.2),s.ell((-2,2,4.4),(1.3,1.1,.6),ir,0)),
     master_rune=lambda s:(s.tri((-6,-1,0),(6,-1,0),(0,-7.6,0),mat('pit',.1,.4,bias=.1),2.4,.6),s.tri((-6,0,0),(6,0,0),(0,7.6,0),mat('pit',.1,.4,bias=.1),2.4,.6),s.tube([(-3,-3,3),(0,-5,3),(3,-3,3),(3,3,3),(0,5,3),(-3,3,3),(-3,-3,3)],[.6]*7,gd,.1,n=30),s.tube([(0,-3.4,3.4),(0,3.4,3.4)],[.6,.6],fi,0),s.tube([(-2,1,3.4),(2,1,3.4)],[.6,.6],fi,0)),
     sailcloth=lambda s:(s.tube([(-6,4.6,0),(6,4.6,0)],[2.4,2.4],cl,.4),s.tri((-6.4,4,.6),(6.4,4,.6),(6,-6.6,.6),cl,1.,.4),s.tri((-6.4,4,.6),(6,-6.6,.6),(-5.6,-6,.6),cl,1.,.4),s.tube([(-7,6.4,1),(7,6.4,1)],[1,1],wd,.2)),
     ship_hull=lambda s:([s.tube([(-6.6,y,0),(0,y-1.4,2),(6.6,y,0)],[1.7,1.9,1.7],wd,.5) for y in(4.6,1.2,-2.2,-5.4)],[s.tube([(x,6,2.4+(3-abs(x))*.2),(x,-6.4,2.4+(3-abs(x))*.2)],[1.1,1.1],ir,.2) for x in(-4,4)]),
     ship_cannon=lambda s:(s.tube([(-5.6,-1,0),(6.4,4.6,1)],[3.,2.1],mat('pit',.1,.4,spec=1.1,bias=.14),.2),s.tube([(5.4,4.1,1),(6.8,4.8,1)],[2.8,2.8],mat('pit',.1,.4,spec=1.1,bias=.2),.1),s.ell((-3.4,-4.4,2),(2.7,2.7,1.4),wd,.3),s.ell((3,-4.4,2),(2.5,2.5,1.4),wd,.3),s.ell((-3.4,-4.4,3.4),(.9,.9,.6),gd,0),s.ell((3,-4.4,3.4),(.9,.9,.6),gd,0)))
    class Less: # everything a fifth smaller, so that it does not touch the frame
        def __init__(q,s,k=.84):q.s=s;q.k=k
        def m(q,p):return tuple(v*q.k for v in p)
        def tube(q,P,R,*a,**w):return q.s.tube([q.m(p) for p in P],[r*q.k for r in R],*a,**w)
        def ell(q,c,r,*a,**w):return q.s.ell(q.m(c),q.m(r),*a,**w)
        def tri(q,a,b,c,*r,**w):return q.s.tri(q.m(a),q.m(b),q.m(c),*r,**w)
    for k,f in F.items():put(k,S16(lambda s:f(Less(s))).astype(float))
UPG=[('chitin','royal','royal_chitin'),('minecraft:iron','moon','moonsilver_ingot'),('minecraft:diamond','prism','prismite'),('minecraft:netherite','void','voidsteel_ingot'),('silk','lunamoth','moth_silk'),('bone','grave','grave_cloth'),('moon','arachnite','arachnite_ingot'),('arachnite','cinder','cinderite_ingot'),('blood','headsman','soul_dust'),('venom','scolo','scolo_plate'),('cinder','void','voidsteel_ingot'),
 ('croc','nile','king_scale'),('raptor','tyrant','tyrant_bone'),('bear','winter','winter_antler'),('shark','mega','mega_tooth'),('orca','kraken','kraken_hide'),('wolf','stag','antler'),('ember','blaze','blaze_plate')]
def smith():
    n=0
    for a,b,m in UPG:
        for p in gear3.PT:
            src=f'{a}_{p}' if ':' in a else N(f'{a}_{p}');q=b+'_'+p
            assert ':' in a or os.path.exists(A+f'items/{a}_{p}.json'),(a,p);assert os.path.exists(A+f'items/{q}.json'),q;assert os.path.exists(A+f'items/{m}.json'),m
            J(D+f'recipe/smith_{a.split(":")[-1]}_to_{q}.json',{'type':'minecraft:smithing_transform','template':N('master_rune'),'base':src,'addition':N(m),'result':{'id':N(q),'count':1}});n+=1
    for a,b,m in(('lord','voyager',N('great_chest')),('voyager','titan',N('vault_chest'))):J(D+f'recipe/smith_pack_{b}.json',{'type':'minecraft:smithing_transform','template':N('master_rune'),'base':N('pack_'+a),'addition':m,'result':{'id':N('pack_'+b),'count':1}})
    J(D+'recipe/great_bench.json',{'type':'minecraft:crafting_shaped','category':'misc','pattern':['IPI','CTC','P P'],'key':{'I':'minecraft:iron_ingot','P':'#minecraft:planks','C':N('chitin'),'T':'minecraft:crafting_table'},'result':{'id':N('great_bench'),'count':1}})
    J(D+'tags/item/repairs_lord.json',{'replace':False,'values':[N('voidsteel_ingot')]})
    for t_,i in(('pickaxes','quarry_pick'),('axes','timber_axe')):f=RS+f'data/minecraft/tags/item/{t_}.json';o=json.load(open(f));o['values']=sorted(set(o['values'])|{N(i)});J(f,o)
    f=RS+'data/minecraft/tags/item/enchantable/sword.json';o=json.load(open(f));o['values']=[x for x in o['values'] if x not in(N('quarry_pick'),N('timber_axe'))];J(f,o);return n
def words_():
    for k,r,x in(('ship','Корабль','Ship'),('sailboat','Парусная лодка','Sail Boat'),('cannonball','Пушечное ядро','Cannonball'),('master_rune','Руна мастера',"Master's Rune"),('sailcloth','Парусина','Sailcloth'),('ship_hull','Борт корабля','Ship Planking'),('ship_cannon','Корабельная пушка',"Ship's Cannon")):nm(f'item.{M}.{k}',r,x)
    for k,r,x in(('ship','Корабль','Ship'),('sailboat','Парусная лодка','Sail Boat'),('cannonball','Ядро','Cannonball')):nm(f'entity.{M}.{k}',r,x)
    nm(f'message.{M}.hull','Борт: %s%%','Hull: %s%%');nm(f'message.{M}.no_ship','Ядрами стреляют с борта корабля','Cannonballs are fired from aboard a ship')
def main():
    blocks();windows();icons();n=smith();words_();home.T.clear();home.T.update(T);home.words()
    # every plan of the benches must name things that exist
    import re
    src=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Works.java').read();src=src[src.index('PLANS = List.of('):src.index('/** The ones this bench')];bad=[]
    for m in re.finditer(r'plan\((\d), "(\w+)", \d+, "([^"]+)", (.*)\)',src):
        s,mk,rows,key=int(m[1]),m[2],m[3].split('/'),m[4];ks=set(re.findall(r"'(.)'",key));use=set(''.join(rows))-{' '}
        if len(rows)!=s or any(len(r)!=s for r in rows) or use!=ks:bad.append((mk,rows,use^ks))
        for i in [mk]+[x for x in re.findall(r'"([a-z_:#/]+)"',key) if ':' not in x]:
            if i!='ship_plating' and not os.path.exists(A+f'items/{i}.json'):bad # that one is drawn by hunt.py.append((mk,i))
    assert not bad,bad;print('works ok',n,'upgrades')
if __name__=='__main__':main()
