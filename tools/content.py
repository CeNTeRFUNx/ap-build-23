import os,json,shutil;from lib import *
from PIL import ImageDraw
M='arachnophobia_nightmare';RS='/home/claude/work/mod/src/main/resources/';A_=RS+f'assets/{M}/';D_=RS+f'data/{M}/';W=json.loads and '/home/claude/work/ref/mcmeta-1.21.4-data/data/minecraft/'
def J(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),separators=(',',':'),ensure_ascii=False)
V=lambda p:json.load(open(W+p));N=lambda s:f'{M}:{s}'
for d in('block','item','entity/equipment/humanoid','entity/equipment/humanoid_leggings'):os.makedirs(A_+'textures/'+d,exist_ok=True)
S=32
def sv(n,t,a=None,k='block'):
    t=np.clip(t,0,255);a=np.full(t.shape[:2],255.) if a is None else np.clip(a,0,255);Image.fromarray(np.dstack([t,a]).astype(np.uint8)).save(A_+f'textures/{k}/{n}.png')
def tn(sc,sd,n=S,ax=(1,1)): # tiling noise
    r=np.random.default_rng(sd).normal(size=(n,n)).astype(np.float32);g=cv2.GaussianBlur(np.tile(r,(3,3)),(0,0),sigmaX=sc*ax[1],sigmaY=sc*ax[0])[n:2*n,n:2*n];return (g-g.mean())/g.std()
def base(c,d,sd,amt=.35,fine=.5):t=lerp(c,d,.5+amt*tn(3,sd));return t*(1+.055*fine*2*tn(.6,sd+1))[...,None]
def webs(t,sd,n,o=.6):
    m=Image.new('L',(S*12,S*12));d=ImageDraw.Draw(m);r=np.random.default_rng(sd)
    for i in range(n):
        a,b=r.integers(0,S*4,2),r.integers(0,S*4,2);b=a+r.integers(-S*3,S*3,2)
        for ox in(0,S*4,S*8):
            for oy in(0,S*4,S*8):d.line([a[0]+ox,a[1]+oy,b[0]+ox,b[1]+oy],fill=int(r.uniform(120,255)),width=3)
    m=np.asarray(m.crop((S*4,S*4,S*8,S*8)).resize((S,S),Image.BOX)).astype(np.float32)/255;return lerp(t,(206,204,196),m*o)
def bricks(c,d,sd,crack=0):
    t=base(c,d,sd);h=np.zeros((S,S))
    for r_ in range(4):
        y=r_*8;t[y+7]*=.42;t[y]*=1.22;o=(r_%2)*8
        for x in range(2):q=(x*16+o+15)%32;t[y:y+7,q]*=.45;t[y:y+7,(q+1)%32]*=1.15
    if crack:t=lerp(t,np.array(d)*.35,np.exp(-(tn(3,sd+9)/.10)**2)*.95)
    return t
CH,CHD=(98,44,40),(46,17,20)
sv('silkstone',webs(base((62,58,66),(38,35,43),1),3,3,.35));sv('webbed_soil',webs(base((78,64,54),(48,38,34),4),5,11,.75));sv('silk_block',webs(base((196,192,182),(150,146,138),7,.3),8,14,.6))
sv('chitin_bricks',bricks(CH,CHD,11));sv('cracked_chitin_bricks',bricks(CH,CHD,11,1))
t=base(CH,CHD,14);x=np.arange(S);t*=(.72+.38*np.abs(np.sin((x+.5)*np.pi/8)))[None,:,None];t[[0,1,30,31]]*=.6;t[[2,29]]*=1.35;sv('chitin_pillar',t)
y,x=np.mgrid[0:S,0:S]+.5;r=np.maximum(np.abs(x-16),np.abs(y-16));t=base(CH,CHD,15);t*=np.where((r%5)<1.2,.5,1.1)[...,None];sv('chitin_pillar_top',t)
t=base((44,30,30),(20,12,14),17) # skulls
for cx,cy in((8,8),(24,8),(0,24),(16,24),(32,24)):
    q=np.hypot((x-cx)/6.6,(y-cy+.5)/6.4);t=lerp(t,lerp((206,192,160),(128,108,82),np.clip(q+.12*tn(1.5,18),0,1)),(q<1)*1.);jaw=(np.abs(x-cx)<3.6)&(y-cy>4)&(y-cy<7.6);t[jaw]=np.array((170,152,120))*(1-.45*((x[jaw]-cx)%2<1))[:,None]
    for sd in(-1,1):t[np.hypot(x-cx-sd*2.7,(y-cy-.3))<1.9]=(18,8,8)
    t[np.hypot(x-cx,(y-cy-3.2)*1.2)<1.]=(30,14,12)
sv('skull_wall',t)
q=np.hypot(x-16,y-16);t=base((40,30,28),(18,12,14),20);g=lerp((190,255,110),(60,150,30),np.clip(q/11,0,1)+.18*tn(2,21));t=lerp(t,g,(q<11.5)*1.);t=lerp(t,(40,24,24),((np.abs(x-16)<1.2)|(np.abs(y-16)<1.2))*1.);t[(r>14)]*=.6;sv('venom_lamp',t)
f=np.floor((x+y*.6+3*tn(6,22))/5);t=lerp((180,96,240),(78,26,140),.5+.5*np.sin(f*2.4));t=lerp(t,(240,214,255),(np.abs(((x+y*.6+3*tn(6,22))/5)%1-.1)<.09)*.8);sv('venom_crystal',t)
t=bricks((58,42,72),(24,16,34),24);t=lerp(t,(206,120,255),np.exp(-((r-9)/1.1)**2)*(.75+.25*tn(1.5,25)));t=lerp(t,(222,216,226),((np.abs(np.abs(x-16)-np.abs(y-16))<.8)&(r<9))*.7);sv('web_frame',t)
F=[]
for k in range(16): # swirling passage
    p=k/16*2*np.pi;n1=.5+.5*np.sin(x*2*np.pi/32+p+1.6*np.sin(y*2*np.pi/32+p))*np.sin(y*4*np.pi/32-p);n2=np.exp(-((n1-.5)/.10)**2);t=lerp((46,10,70),(150,46,190),n1);t=lerp(t,(240,210,255),n2*.7);F.append(np.dstack([t,150+60*n1+45*n2]))
Image.fromarray(np.clip(np.vstack(F),0,255).astype(np.uint8)).save(A_+'textures/block/portal.png');J(A_+'textures/block/portal.png.mcmeta',{'animation':{'frametime':3,'interpolate':True}})
t=base(CH,CHD,30);t=lerp(t,(20,6,8),(r>13.5)*.7);a_=np.arctan2(y-16,x-16);t=lerp(t,(230,40,24),np.clip(np.exp(-((q-8.5)/.8)**2)+((np.abs(np.sin(a_*4))<.10)&(q<13)&(q>3))+(q<2.6),0,1));sv('altar_top',t);t2=base(CH,CHD,30);t2=lerp(t2,(20,6,8),(r>13.5)*.7);t2=lerp(t2,(60,34,34),np.clip(np.exp(-((q-8.5)/.8)**2)+((np.abs(np.sin(a_*4))<.10)&(q<13)&(q>3))+(q<2.6),0,1));sv('altar_top_spent',t2)
t=bricks(CH,CHD,31);t=lerp(t,(214,198,164),((np.abs(x%16-8)<1.6)&(y>8)&(y<27))*.9);t=lerp(t,(200,30,22),((np.abs(x%16-8)<.9)&(y>12)&(y<22))*.8);sv('altar_side',t)
t=base((188,184,172),(128,122,112),33,.3)*(.74+.30*np.sin(x/32*np.pi))[...,None];t*=np.where(((y+2*np.sin(x*.5))%5)<1.1,.72,1.06)[...,None];sv('cocoon',webs(t,34,8,.5))
t=lerp((214,206,180),(150,120,96),.4+.3*tn(3,36))
for cx,cy in((8,8),(24,8),(8,24),(24,24)):u=np.hypot(x-cx,y-cy);t=lerp(t,(74,26,22),np.exp(-(u/3.6)**2)*.9);t=lerp(t,(255,246,220),np.exp(-(np.hypot(x-cx+3.5,y-cy+3.5)/1.4)**2)*.8)
sv('egg_sac',t)
# ---- models
def bs(n,v):J(A_+f'blockstates/{n}.json',v)
def bm(n,v):J(A_+f'models/block/{n}.json',v)
def bi(n,m=None):J(A_+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(m or f'block/{n}')}})
T=lambda n:N(f'block/{n}')
for n in('silkstone','webbed_soil','silk_block','chitin_bricks','cracked_chitin_bricks','skull_wall','venom_lamp','venom_crystal','web_frame'):bm(n,{'parent':'minecraft:block/cube_all','textures':{'all':T(n)}});bs(n,{'variants':{'':[{'model':T(n)},{'model':T(n),'y':90},{'model':T(n),'y':180}] if n in('silkstone','webbed_soil','silk_block') else {'model':T(n)}}});bi(n)
b='chitin_bricks';p='chitin_brick';tx={'bottom':T(b),'top':T(b),'side':T(b)}
for s_,pr in(('_stairs','stairs'),('_stairs_inner','inner_stairs'),('_stairs_outer','outer_stairs'),('_slab','slab'),('_slab_top','slab_top')):bm(p+s_,{'parent':f'minecraft:block/{pr}','textures':tx})
st={}
for fi,fc in enumerate(('east','south','west','north')):
    for h in('bottom','top'):
        for sh in('straight','inner_left','inner_right','outer_left','outer_right'):
            m={'straight':p+'_stairs','inner':p+'_stairs_inner','outer':p+'_stairs_outer'}[sh.split('_')[0]];yy=fi*90
            if h=='bottom' and sh.endswith('left'):yy-=90
            if h=='top' and sh.endswith('right'):yy+=90
            v={'model':T(m)};yy%=360
            if h=='top':v['x']=180
            if yy:v['y']=yy
            if len(v)>1:v['uvlock']=True
            st[f'facing={fc},half={h},shape={sh}']=v
bs(p+'_stairs',{'variants':st});bi(p+'_stairs');bs(p+'_slab',{'variants':{'type=bottom':{'model':T(p+'_slab')},'type=top':{'model':T(p+'_slab_top')},'type=double':{'model':T(b)}}});bi(p+'_slab')
for s_,pr in(('_wall_post','template_wall_post'),('_wall_side','template_wall_side'),('_wall_side_tall','template_wall_side_tall'),('_wall_inventory','wall_inventory')):bm(p+s_,{'parent':f'minecraft:block/{pr}','textures':{'wall':T(b)}})
mp=[{'when':{'up':'true'},'apply':{'model':T(p+'_wall_post')}}]
for i,fc in enumerate(('north','east','south','west')):
    for h,m in(('low','_wall_side'),('tall','_wall_side_tall')):mp.append({'when':{fc:h},'apply':{'model':T(p+m),'uvlock':True,**({'y':i*90} if i else {})}})
bs(p+'_wall',{'multipart':mp});bi(p+'_wall',f'block/{p}_wall_inventory')
bm('chitin_pillar',{'parent':'minecraft:block/cube_column','textures':{'end':T('chitin_pillar_top'),'side':T('chitin_pillar')}});bs('chitin_pillar',{'variants':{'axis=y':{'model':T('chitin_pillar')},'axis=z':{'model':T('chitin_pillar'),'x':90},'axis=x':{'model':T('chitin_pillar'),'x':90,'y':90}}});bi('chitin_pillar')
def box(a,b_,f='#t',rot=None):
    uv=lambda k:{'up':[a[0],a[2],b_[0],b_[2]],'down':[a[0],a[2],b_[0],b_[2]]}.get(k,[a[0] if k in('north','south') else a[2],16-b_[1],b_[0] if k in('north','south') else b_[2],16-a[1]])
    e={'from':a,'to':b_,'faces':{k:{'uv':uv(k),'texture':f} for k in('north','south','east','west','up','down')}}
    if rot:e['rotation']=rot
    return e
bm('cocoon',{'parent':'minecraft:block/block','textures':{'t':T('cocoon'),'particle':T('cocoon')},'elements':[box([5,14,5],[11,16,11]),box([4,11,4],[12,14,12]),box([3,3,3],[13,11,13]),box([4,1,4],[12,3,12]),box([6,0,6],[10,1,10]),box([4,4,2],[12,10,3]),box([4,4,13],[12,10,14])]});bs('cocoon',{'variants':{'':[{'model':T('cocoon')},{'model':T('cocoon'),'y':90}]}});bi('cocoon')
bm('egg_sac',{'parent':'minecraft:block/block','textures':{'t':T('egg_sac'),'particle':T('egg_sac')},'elements':[box([2,0,3],[8,7,9]),box([3,0,2],[7,8,10]),box([8,0,8],[14,8,14]),box([9,0,7],[13,9,15]),box([9,0,2],[13,5,6]),box([3,0,10],[7,6,14]),box([5,6,6],[11,12,12]),box([6,7,5],[10,13,13])]});bs('egg_sac',{'variants':{'':[{'model':T('egg_sac'),'y':a} for a in(0,90,180,270)]}});bi('egg_sac')
for s_ in('','_spent'):bm('altar'+s_,{'parent':'minecraft:block/block','textures':{'t':T('altar_top'+s_),'s':T('altar_side'),'particle':T('altar_side')},'elements':[box([0,0,0],[16,4,16],'#s'),box([2,4,2],[14,10,14],'#s'),box([0,10,0],[16,14,16],'#t'),box([1,14,1],[3,18,3],'#s'),box([13,14,1],[15,18,3],'#s'),box([1,14,13],[3,18,15],'#s'),box([13,14,13],[15,18,15],'#s')]})
bs('altar',{'variants':{'spent=false':{'model':T('altar')},'spent=true':{'model':T('altar_spent')}}});bi('altar')
for ax,a,b_ in(('x',[0,0,6],[16,16,10]),('z',[6,0,0],[10,16,16])):
    fs=('north','south') if ax=='x' else('east','west');bm('portal_'+ax,{'textures':{'t':T('portal'),'particle':T('portal')},'elements':[{'from':a,'to':b_,'faces':{k:{'uv':[0,0,16,16],'texture':'#t'} for k in fs}}]})
bs('portal',{'variants':{'axis=x':{'model':T('portal_x')},'axis=z':{'model':T('portal_z')}}})
# ---- items, drawn on a 32 grid x8 and reduced
HAND=('chitin_sword','chitin_pickaxe','chitin_axe','chitin_shovel','fang_dagger','reaper_scythe','bone_lance','royal_blade','colossus_bane')
def it(n,fn):
    K=8;im=Image.new('RGBA',(S*K,S*K));d=ImageDraw.Draw(im)
    class P:
        def poly(s,pts,c):d.polygon([(a*K,b*K) for a,b in pts],fill=tuple(c)+(255,))
        def line(s,pts,w,c):
            pts=[(a*K,b*K) for a,b in pts];d.line(pts,fill=tuple(c)+(255,),width=int(w*K),joint='curve')
            for a,b in(pts[0],pts[-1]):d.ellipse([a-w*K/2,b-w*K/2,a+w*K/2,b+w*K/2],fill=tuple(c)+(255,))
        def ball(s,x,y,r,c,ry=None):ry=ry or r;d.ellipse([(x-r)*K,(y-ry)*K,(x+r)*K,(y+ry)*K],fill=tuple(c)+(255,))
    fn(P());a=np.asarray(im.resize((S,S),Image.BOX)).astype(np.float32);al=(a[...,3]>120);c=a[...,:3]/np.maximum(a[...,3:]/255,.2)*1.;c=np.where(al[...,None],np.clip(a[...,:3]*1.0,0,255),0);c=np.where(al[...,None],np.asarray(im.convert('RGBA').resize((S,S),Image.NEAREST)).astype(np.float32)[...,:3]*.5+c*.5,0);yy,xx=np.mgrid[0:S,0:S]
    sh=np.zeros((S,S));pad=np.pad(al,1);sh+=(~pad[:-2,1:-1]|~pad[1:-1,:-2])*26.;sh-=(~pad[2:,1:-1]|~pad[1:-1,2:])*30.;c=c+sh[...,None]+tn(.7,len(n))[...,None]*5;o=al.copy();ring=(pad[:-2,1:-1]|pad[2:,1:-1]|pad[1:-1,:-2]|pad[1:-1,2:])&~al;c=np.where(ring[...,None],np.array([20,10,12.]),c);sv(n,np.where((al|ring)[...,None],c,0),(al|ring)*255.,'item')
    J(A_+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A_+f'models/item/{n}.json',{'parent':'minecraft:item/handheld' if n in HAND else 'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
C1,C2,C3=(118,50,44),(74,28,28),(178,96,78);BN,BD=(222,208,174),(160,138,104);GR,GD=(150,220,70),(78,140,34);PU,PD=(184,96,240),(92,36,150);SI=(222,218,208);RY,RD=(150,34,60),(86,14,38);GO=(222,168,72);WD=(70,46,40);LV,LD=(255,150,40),(220,60,10);TE=(110,220,214)
AC={'chitin':(C1,C2,C3,BN),'royal':(RY,RD,(214,70,100),GO)}
for k,(a,b_,c,g) in AC.items():
    def layer(parts,sd):
        h,w=64,128;t=np.zeros((h,w,3),np.float32);al=np.zeros((h,w),np.float32);n1=np.tile(tn(3,sd,64),(1,2));yy,xx=np.mgrid[0:h,0:w]
        for x0,y0,x1,y1 in parts:
            q=lerp(a,b_,.45+.3*n1[y0*2:y1*2,x0*2:x1*2]);Y=yy[y0*2:y1*2,x0*2:x1*2]-y0*2;q*=np.where(Y%8==0,.45,np.where(Y%8==1,1.45,1.))[...,None];X_=xx[y0*2:y1*2,x0*2:x1*2];q=lerp(q,g,((X_%16==7)|(X_%16==8))&(Y%8>5)) if 1 else q;t[y0*2:y1*2,x0*2:x1*2]=q;al[y0*2:y1*2,x0*2:x1*2]=255
        return t,al
    t,al=layer([(8,0,24,8),(0,8,32,16),(20,16,36,20),(16,20,40,32),(44,16,52,20),(40,20,56,27),(4,16,12,20),(0,25,16,32)],5+len(k));al[22:32,20:28]=0;al[22:26,18:30]=0
    for ex,ey in((19,18),(22,17),(25,17),(28,18)):t[ey:ey+2,ex:ex+2]=(236,44,28)
    sv(k,t,al,'entity/equipment/humanoid');t,al=layer([(16,27,40,32),(4,16,12,20),(0,20,16,29)],9);sv(k,t,al,'entity/equipment/humanoid_leggings')
    J(A_+f'equipment/{k}.json',{'layers':{'humanoid':[{'texture':N(k)}],'humanoid_leggings':[{'texture':N(k)}]}})
# ================= data
def tag(p,v,ns=None):J(RS+f'data/{ns or M}/tags/{p}.json',{'replace':False,'values':v})
BLK=['silkstone','webbed_soil','silk_block','chitin_bricks','cracked_chitin_bricks','chitin_brick_stairs','chitin_brick_slab','chitin_brick_wall','chitin_pillar','skull_wall','venom_lamp','venom_crystal','cocoon','egg_sac','web_frame','altar']
tag('block/mineable/pickaxe',[N(x) for x in BLK if x not in('webbed_soil','silk_block','cocoon','egg_sac')],'minecraft');tag('block/mineable/shovel',[N('webbed_soil')],'minecraft');tag('block/mineable/hoe',[N('silk_block'),N('cocoon'),N('egg_sac')],'minecraft');tag('block/walls',[N('chitin_brick_wall')],'minecraft');tag('block/needs_diamond_tool',[N('altar'),N('web_frame')],'minecraft');tag('block/dragon_immune',[N('altar'),N('web_frame')],'minecraft');tag('block/wither_immune',[N('altar'),N('portal')],'minecraft')
tag('item/colossus_slayers',[N('colossus_bane'),N('royal_blade')]);tag('item/repairs_chitin',[N('chitin')]);tag('item/repairs_royal',[N('royal_chitin')])
for t_,v in(('swords',['chitin_sword','royal_blade']),('pickaxes',['chitin_pickaxe']),('axes',['chitin_axe']),('shovels',['chitin_shovel'])):tag('item/'+t_,[N(x) for x in v],'minecraft')
W3=['fang_dagger','reaper_scythe','bone_lance','colossus_bane'];tag('item/enchantable/sword',[N(x) for x in W3],'minecraft');tag('item/enchantable/sharp_weapon',[N(x) for x in W3],'minecraft');tag('item/enchantable/weapon',[N(x) for x in W3],'minecraft');tag('item/enchantable/durability',[N(x) for x in W3+['web_caster','venom_caster','silk_grapple']],'minecraft')
for i,s_ in enumerate(('head','chest','leg','foot')):tag(f'item/{s_}_armor',[N(f'{k}_'+('helmet','chestplate','leggings','boots')[i]) for k in AC],'minecraft')
import species as SPc
KN=list(SPc.SP);tag('entity_type/arthropod',[N(x) for x in KN],'minecraft');tag('entity_type/can_breathe_under_water',[N('leviathan'),N('diver')],'minecraft');tag('entity_type/fall_damage_immune',[N(x) for x in KN],'minecraft')
def lt(p,pools,ty):J(D_+f'loot_table/{p}.json',{'type':f'minecraft:{ty}','pools':pools})
for b_ in BLK:
    if b_ in('cocoon','egg_sac'):lt(f'blocks/{b_}',[{'rolls':1,'entries':[{'type':'minecraft:item','name':'minecraft:string','functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':4}}]}]}]+([{'rolls':1,'entries':[{'type':'minecraft:item','name':x,'weight':w} for x,w in(('minecraft:bone',10),('minecraft:rotten_flesh',8),(N('strong_silk'),6),('minecraft:iron_ingot',4),('minecraft:emerald',2),(N('ichor'),1),('minecraft:name_tag',1))]+[{'type':'minecraft:empty','weight':8}]}] if b_=='cocoon' else []),'block');continue
    e={'type':'minecraft:item','name':N(b_)}
    if b_.endswith('slab'):e['functions']=[{'function':'minecraft:set_count','add':False,'count':2,'conditions':[{'condition':'minecraft:block_state_property','block':N(b_),'properties':{'type':'double'}}]}]
    if b_=='venom_crystal':e={'type':'minecraft:item','name':N('crystal_shard'),'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':3}}]}
    lt(f'blocks/{b_}',[{'rolls':1,'entries':[e],'conditions':[{'condition':'minecraft:survives_explosion'}]}],'block')
def drop(i,a,b_,ch=None,ns=True):
    p={'rolls':1,'entries':[{'type':'minecraft:item','name':N(i) if ns else 'minecraft:'+i,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b_}},{'function':'minecraft:enchanted_count_increase','enchantment':'minecraft:looting','count':{'type':'minecraft:uniform','min':0,'max':1}}]}]}
    if ch:p['conditions']=[{'condition':'minecraft:random_chance','chance':ch}]
    return p
MINI=['emperor','colossus','reaper','thousand','hive','skullback'];BOSS=['broodmother','twin','abyss','boneking','antqueen','mantisdragon','scolomother','serpentmother'];COL=['leviathan','sleeper','voidmother']
EX=dict(antqueen=[drop('queen_amber',8,14)],mantisdragon=[drop('mantis_blade',8,14)],scolomother=[drop('scolo_plate',8,14)],serpentmother=[drop('serpent_scale',8,14),drop('fang',4,8)],serpent=[drop('venom_gland',0,1,.5)],viper=[drop('venom_gland',0,1,.4)],cobra=[drop('venom_gland',0,2)],tigerpede=[drop('venom_gland',0,1,.6)],honeyguard=[drop('honeycomb',0,2,.5,False)],bumblebee=[drop('honeycomb',0,1,.3,False)],scarab=[drop('chitin',2,4)],stagbeetle=[drop('chitin',3,6)],goldorb=[drop('strong_silk',0,2)],waspspider=[drop('strong_silk',0,1)],emperor=[drop('venom_gland',3,6),drop('fang',2,4)],centipede=[drop('venom_gland',0,1,.5)],hornet=[drop('venom_gland',0,1,.4),drop('honeycomb',0,1,.3,False)],beetle=[drop('chitin',2,5)],widow=[drop('venom_gland',0,1,.5)],stinger=[drop('venom_gland',0,1,.6)],pustule=[drop('venom_gland',0,2)],lantern=[drop('venom_gland',1,1,.5)],weaver=[drop('strong_silk',0,2)],ember=[drop('ember_glob',0,2)],crystal=[drop('crystal_shard',0,2)],duskwing=[drop('dusk_wing',0,2)],diver=[drop('pearl_bubble',0,1,.6)],nightmare=[drop('ichor',1,1,.15)],bulwark=[drop('chitin',2,4)],
 reaper=[drop('fang',2,4)],hive=[drop('strong_silk',4,8)],twin=[drop('venom_gland',4,8)],broodmother=[drop('strong_silk',6,10)],boneking=[drop('bone_block',4,8,None,False)],abyss=[drop('crystal_shard',4,8)],leviathan=[drop('pearl_bubble',6,12)],voidmother=[drop('crystal_shard',10,18)])
for k in KN:
    p=[drop('string',0,2,None,False)] if k=='spiderling' else [drop('chitin',0,2),drop('fang',0,1,.35),drop('string',0,3,None,False)]
    if k in MINI:p=[drop('chitin',4,8),drop('ichor',1,2)]
    if k in BOSS:p=[drop('royal_chitin',4,7),drop('ichor',2,4),drop('chitin',6,12)]
    if k in COL:p=[drop('colossus_heart',1,1),drop('royal_chitin',8,14),drop('ichor',4,8)]
    lt(f'entities/{k}',p+EX.get(k,[]),'entity')
FA=['silkworm','moonstag','sporeback','embertort','voidray','bonehound','mirelurk','shrieker']
for k,L_ in dict(silkworm=[drop('strong_silk',0,2)],moonstag=[drop('leather',0,2,None,False),drop('venison',1,3),drop('glowstone_dust',0,2,None,False)],sporeback=[drop('red_mushroom',0,3,None,False),drop('venison',1,2)],embertort=[drop('ember_glob',1,3),drop('magma_cream',0,1,.4,False)],voidray=[drop('phantom_membrane',0,2,None,False),drop('crystal_shard',0,1,.4)],bonehound=[drop('bone',1,4,None,False),drop('fang',0,1,.3)],mirelurk=[drop('slime_ball',0,3,None,False),drop('venom_gland',0,1,.3)],shrieker=[drop('dusk_wing',0,1,.4),drop('leather',0,1,None,False)]).items():lt(f'entities/{k}',L_,'entity')
for k,L_ in dict(silkworm=[drop('strong_silk',1,3)],glowsnail=[drop('slime_ball',0,2,None,False),drop('glowstone_dust',0,2,None,False)],drifter=[drop('pearl_bubble',0,1,.5),drop('slime_ball',0,1,None,False)],skullcrab=[drop('chitin',0,2),drop('bone',0,2,None,False)],thornboar=[drop('venison',1,3),drop('leather',0,2,None,False)],spinebill=[drop('feather',1,4,None,False),drop('venison',0,1)],crystalback=[drop('crystal_shard',2,5),drop('silkstone',2,6)],cocooned=[drop('strong_silk',0,2),drop('rotten_flesh',0,2,None,False),drop('fang',0,1,.3)],marionette=[drop('stick',1,4,None,False),drop('string',1,3,None,False),drop('iron_ingot',0,1,.3,False)],webpriest=[drop('strong_silk',1,3),drop('ichor',1,1,.2),drop('venom_gland',0,2)],hoodsnake=[drop('venom_gland',0,2),drop('fang',0,2)],emberling=[drop('ember_glob',0,2),drop('coal',0,2,None,False)],riftwalker=[drop('crystal_shard',0,2),drop('ender_pearl',0,1,.5,False)],mimic=[drop('gold_ingot',1,4,None,False),drop('emerald',1,3,None,False),drop('ichor',1,1,.5),drop('diamond',1,2,.5,False)],gnawer=[drop('leather',0,1,.3,False)],
 mirequeen=[drop('venom_gland',4,8),drop('slime_ball',6,14,None,False),drop('ichor',1,3),drop('chitin',3,6)],gravewarden=[drop('bone',6,12,None,False),drop('bonewood_log',4,10),drop('ichor',1,3),drop('fang',2,5)],chitinknight=[drop('chitin',8,14),drop('royal_chitin',1,3),drop('gold_ingot',2,6,None,False),drop('ichor',1,2)],puppeteer=[drop('strong_silk',6,12),drop('ichor',2,3),drop('emerald',2,6,None,False)],cinderbull=[drop('ember_glob',5,10),drop('ichor',1,3),drop('magma_cream',2,6,None,False),drop('blaze_powder',2,6,None,False)]).items():lt(f'entities/{k}',L_,'entity')
def ch(n,r_,L):
    E=[]
    for i,w,a,b_ in L:E.append({'type':'minecraft:item','name':i if ':' in i else N(i),'weight':w,'functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':a,'max':b_}}]} if b_>1 else {'type':'minecraft:item','name':i if ':' in i else N(i),'weight':w})
    lt(f'chests/{n}',[{'rolls':{'type':'minecraft:uniform','min':r_[0],'max':r_[1]},'entries':E}],'chest')
m_='minecraft:'
ch('crypt',(4,8),[('chitin',18,1,4),('strong_silk',14,1,3),(m_+'bone',14,2,6),(m_+'iron_ingot',12,1,5),(m_+'gold_ingot',8,1,4),('venom_gland',9,1,2),('fang',9,1,3),(m_+'diamond',3,1,2),(m_+'torch',10,3,9),(m_+'bread',10,1,4),('calming_tea',6,1,1),(m_+'experience_bottle',6,1,4),('ichor',2,1,1),('silk_compass',2,1,1)])
ch('arena',(6,10),[('chitin',14,3,8),('ichor',8,1,2),(m_+'diamond',8,1,4),(m_+'golden_apple',6,1,2),('venom_gland',8,2,4),('strong_silk',10,2,6),(m_+'emerald',8,2,8),('web_frame',7,2,5),('royal_chitin',3,1,1),('silk_grapple',2,1,1),(m_+'ender_pearl',6,1,3),(m_+'experience_bottle',10,3,8)])
def rec(n,pat,key,res=None,cnt=1,cat='equipment'):J(D_+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','category':cat,'pattern':pat,'key':{k:(v if ':' in v or v[0]=='#' else N(v)) for k,v in key.items()},'result':{'id':N(res or n),'count':cnt}})
def less(n,ing,res=None,cnt=1):J(D_+f'recipe/{n}.json',{'type':'minecraft:crafting_shapeless','category':'misc','ingredients':[v if ':' in v else N(v) for v in ing],'result':{'id':N(res or n),'count':cnt}})
SK=m_+'stick';
for ty,tm in(('smelting',200),('smoking',100),('campfire_cooking',600)):J(D_+f'recipe/cooked_venison_{ty}.json',{'type':f'minecraft:{ty}','category':'food','ingredient':N('venison'),'result':{'id':N('cooked_venison')},'experience':.35,'cookingtime':tm})
less('strong_silk',[m_+'string']*4);less('web_ball',[m_+'string',m_+'string','strong_silk'],cnt=4);rec('silk_block',['##','##'],{'#':'strong_silk'},cat='building')
for k,mt in(('chitin','chitin'),('royal','royal_chitin')):
    q={'#':mt} if k=='chitin' else {'#':mt,'C':None}
    if k=='chitin':rec('chitin_helmet',['###','# #'],q);rec('chitin_chestplate',['# #','###','###'],q);rec('chitin_leggings',['###','# #','# #'],q);rec('chitin_boots',['# #','# #'],q)
    else:
        for s_,pt in(('helmet',['###','#C#']),('chestplate',['#C#','###','###']),('leggings',['###','#C#','# #']),('boots',['#C#','# #'])):rec('royal_'+s_,pt,{'#':mt,'C':'chitin_'+s_})
rec('chitin_sword',['#','#','/'],{'#':'chitin','/':SK});rec('chitin_pickaxe',['###',' / ',' / '],{'#':'chitin','/':SK});rec('chitin_axe',['##','#/',' /'],{'#':'chitin','/':SK});rec('chitin_shovel',['#','/','/'],{'#':'chitin','/':SK})
rec('fang_dagger',['F','V','/'],{'F':'fang','V':'venom_gland','/':SK});rec('reaper_scythe',['RRF',' /I','/  '],{'R':'royal_chitin','F':'fang','I':'ichor','/':SK});rec('bone_lance',['  F',' B ','R  '],{'F':'fang','B':m_+'bone_block','R':'royal_chitin'});rec('royal_blade',[' R ','RIR',' S '],{'R':'royal_chitin','I':'ichor','S':'chitin_sword'})
rec('colossus_bane',['CHC','RBR',' / '],{'C':'crystal_shard','H':'colossus_heart','R':'royal_chitin','B':'royal_blade','/':m_+'blaze_rod'});rec('web_caster',['S C','CSI','/  '],{'S':'strong_silk','C':'chitin','I':m_+'iron_ingot','/':SK});rec('venom_caster',['VRV','RWI'],{'V':'venom_gland','R':'royal_chitin','W':'web_caster','I':'ichor'});rec('silk_grapple',['F F',' I ',' S '],{'F':'fang','I':m_+'iron_ingot','S':'strong_silk'})
rec('venom_heart',['VCV','CEC','VCV'],{'V':'venom_gland','C':'chitin','E':m_+'ender_pearl'},cat='misc');rec('abyssal_lure',[' P ','PLP',' I '],{'P':'pearl_bubble','L':m_+'glow_ink_sac','I':'ichor'},cat='misc');less('calming_tea',[m_+'bowl',m_+'sugar',m_+'brown_mushroom',m_+'glow_berries']);rec('silk_compass',['SFS','FCF','SFS'],{'S':'strong_silk','F':'fang','C':m_+'compass'},cat='misc')
rec('web_frame',['OSO','SCS','OSO'],{'O':m_+'obsidian','S':'strong_silk','C':'chitin'},cnt=4,cat='building');rec('chitin_bricks',['CS','SC'],{'C':'chitin','S':m_+'deepslate_bricks'},cnt=4,cat='building');rec('venom_lamp',[' B ','BVB',' B '],{'B':'chitin_bricks','V':'venom_gland'},cnt=2,cat='building');rec('chitin_pillar',['#','#'],{'#':'chitin_bricks'},cnt=2,cat='building');rec('chitin_brick_stairs',['#  ','## ','###'],{'#':'chitin_bricks'},cnt=4,cat='building');rec('chitin_brick_slab',['###'],{'#':'chitin_bricks'},cnt=6,cat='building');rec('chitin_brick_wall',['###','###'],{'#':'chitin_bricks'},cnt=6,cat='building')
rec('altar',['IHI','CCC','CCC'],{'I':'ichor','H':'royal_chitin','C':'chitin_bricks'},cat='misc')
# features
FT=['web_strands','hanging_cocoons','egg_patch','crystal_cluster','ribs','web_tree','soil_patch'];cave=lambda lo,hi:[{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'absolute':lo},'max_inclusive':{'absolute':hi}}},{'type':'minecraft:biome'}];surf_=[{'type':'minecraft:in_square'},{'type':'minecraft:heightmap','heightmap':'WORLD_SURFACE_WG'},{'type':'minecraft:biome'}]
for f_ in FT:J(D_+f'worldgen/configured_feature/{f_}.json',{'type':N(f_),'config':{}})
def pf(n,f_,c,pl,rare=0):J(D_+f'worldgen/placed_feature/{n}.json',{'feature':N(f_),'placement':([{'type':'minecraft:rarity_filter','chance':rare}] if rare else [{'type':'minecraft:count','count':c}])+pl})
for t_,lo,hi in(('deep',-60,50),('nether',30,120),('web',-58,116)):
    k=1 if t_=='deep' else 1.3
    pf(f'{t_}_strands','web_strands',int(22*k),cave(lo,hi));pf(f'{t_}_cocoons','hanging_cocoons',int(16*k),cave(lo,hi));pf(f'{t_}_eggs','egg_patch',int(5*k),cave(lo,hi));pf(f'{t_}_soil','soil_patch',int(24*k),cave(lo,hi));pf(f'{t_}_crystals','crystal_cluster',int(11*k),cave(lo,hi));pf(f'{t_}_ribs','ribs',0,cave(lo,hi),3 if t_=='web' else 6)
pf('bone_ribs','ribs',4,cave(-58,110));pf('few_crystals','crystal_cluster',3,cave(-58,110))
pf('surface_trees','web_tree',5,surf_);pf('surface_soil','soil_patch',4,surf_);pf('surface_eggs','egg_patch',0,surf_,3);pf('surface_ribs','ribs',0,surf_,14);pf('end_crystals','crystal_cluster',2,surf_);pf('end_eggs','egg_patch',0,surf_,3);pf('end_soil','soil_patch',4,surf_)
# trees and plants of our own
import flora
flora.world(pf,cave,surf_,J,D_,N)
# biomes
def biome(n,src,sky,fog,grass,sp,feats,cost=None,water=(4020182,329011),life=()):
    b_=V(f'worldgen/biome/{src}.json');e=b_['effects'];e.update(sky_color=sky,fog_color=fog,water_color=water[0],water_fog_color=water[1]);e.pop('music',None);e['ambient_sound']=N(dict(webbed_forest='amb_forest',silk_caves='amb_silk',ember_nest='amb_ember',crystal_web='amb_crystal',crystal_depths='amb_crystal',bone_fields='amb_bone',venom_marsh='amb_mire').get(n,'amb_hollow'));e['mood_sound']={'sound':N('h_whisper'),'tick_delay':4200,'block_search_extent':8,'offset':2.0};e['additions_sound']={'sound':N(dict(venom_marsh='h_drip',silk_caves='h_drip',bone_fields='h_moan',ember_nest='h_moan').get(n,'h_creak')),'tick_chance':.0022}
    if grass:e['grass_color']=grass;e['foliage_color']=grass;e.pop('grass_color_modifier',None)
    f_=b_['features']
    while len(f_)<10:f_.append([])
    f_[9]=[x for x in f_[9] if not any(q in x for q in('lush','azalea','spore','cave_vines','flower','clay'))]+[N(x) for x in feats];b_['spawners']['monster']=[{'type':N(k),'weight':w,'minCount':a,'maxCount':c} for k,w,a,c in sp]
    b_['spawners']['creature']=[{'type':N(k),'weight':w,'minCount':a,'maxCount':c} for k,w,a,c in life];b_['creature_spawn_probability']=.14
    J(D_+f'worldgen/biome/{n}.json',b_)
biome('webbed_forest','dark_forest',7237230,8750469,5592384,[('spiderling',60,2,4),('tarantula',30,1,2),('duskwing',40,1,3),('jumper',30,1,2),('weaver',26,1,1),('widow',20,1,1),('stalker',14,1,1),('harvester',10,1,1),('beetle',12,1,2),('mantis',10,1,1),('hornet',16,2,3),('reaper',2,1,1),('cocooned', 22, 1, 2),('webpriest', 8, 1, 1),('marionette', 10, 1, 2),('gravewarden', 2, 1, 1),('gnawer', 14, 2, 4)],['surface_trees','surface_soil','surface_eggs','surface_ribs','surface_bone_trees','surface_gloam_trees','surface_flora'],water=(3427909,658452),life=[('thornboar', 6, 1, 3),('glowsnail', 6, 1, 2),('spinebill', 6, 1, 2),('silkworm',14,2,4),('moonstag',10,1,3),('sporeback',5,1,2)])
biome('silk_caves','lush_caves',7907327,1776414,None,[('spiderling',60,2,4),('albino',40,1,2),('widow',30,1,2),('lantern',26,1,1),('spine',22,1,1),('stalker',14,1,1),('centipede',26,1,2),('ant',26,3,5),('shrieker',26,1,3),('hive',2,1,1),('cocooned', 16, 1, 2),('gnawer', 16, 2, 4),('mimic', 3, 1, 1),('puppeteer', 1, 1, 1)],['deep_strands','deep_cocoons','deep_eggs','deep_soil','deep_gloam_trees','deep_flora','deep_vines'],life=[('glowsnail', 14, 1, 3),('drifter', 8, 1, 2),('skullcrab', 8, 1, 2),('silkworm',12,2,3),('sporeback',8,1,2)])
biome('ember_nest','nether_wastes',7254527,5905162,None,[('ember',70,1,3),('emperor',2,1,1),('spiderling',30,2,3),('bellymaw',16,1,1),('skullback',2,1,1),('emberling', 40, 2, 4),('cinderbull', 2, 1, 1)],['nether_strands','nether_cocoons','nether_eggs','nether_flora'],life=[('embertort',14,1,3)])
biome('crystal_web','end_highlands',0,2494010,None,[('crystal',14,1,2),('spiderling',10,1,3),('minecraft:enderman',10,1,2),('riftwalker', 12, 1, 1)],['end_crystals','end_eggs','end_soil','end_flora','end_gloam_trees'],life=[('crystalback', 5, 1, 1),('drifter', 8, 1, 3),('voidray',12,1,3)])
p_=RS+'data/'+M+'/worldgen/biome/crystal_web.json';b_=json.load(open(p_))
for q in b_['spawners']['monster']:q['type']=q['type'].replace(N('minecraft:'),'minecraft:')
json.dump(b_,open(p_,'w'))
base_=V('worldgen/biome/deep_dark.json');base_['features']=[[] for _ in range(11)];base_['carvers']=[];os.makedirs(W+'worldgen/biome',exist_ok=True);json.dump(base_,open(W+'worldgen/biome/_empty.json','w'))
COMM=[('spiderling',50,2,4)]
biome('web_hollows','_empty',1184274,3288124,None,COMM+[('mantis',14,1,1),('ant',24,3,5),('shrieker',24,1,3),('weaver',30,1,2),('widow',24,1,2),('stalker',20,1,1),('spine',18,1,1),('duskwing',24,1,2),('hive',3,1,1),('cocooned', 26, 1, 3),('webpriest', 14, 1, 1),('marionette', 18, 1, 2),('mimic', 4, 1, 1),('puppeteer', 2, 1, 1),('chitinknight', 2, 1, 1)],['web_strands','web_cocoons','web_eggs','web_soil','few_crystals','web_gloam_trees','web_flora','web_vines'],life=[('glowsnail', 10, 1, 3),('drifter', 10, 1, 3),('silkworm',12,2,4)])
biome('bone_fields','_empty',1184274,4866614,None,COMM+[('bellymaw',24,1,1),('bonehound',50,2,4),('centipede',20,1,1),('nightmare',12,1,1),('bulwark',16,1,1),('reaper',4,1,1),('skullback',4,1,1),('chitinknight', 3, 1, 1),('gravewarden', 3, 1, 1),('gnawer', 20, 2, 5),('marionette', 12, 1, 2)],['web_strands','web_soil','bone_ribs','web_bone_trees','bone_flora'],life=[('skullcrab', 10, 1, 3),('thornboar', 8, 1, 3),('embertort',5,1,2)])
biome('venom_marsh','_empty',1184274,2902574,None,COMM+[('mirelurk',44,1,3),('hornet',22,2,3),('pustule',36,1,3),('stinger',24,1,1),('lantern',26,1,2),('thousand',3,1,1),('hoodsnake', 26, 1, 2),('mirequeen', 3, 1, 1),('webpriest', 10, 1, 1)],['web_strands','web_eggs','web_soil','marsh_flora','web_vines'],water=(5938220,1587723),life=[('spinebill', 10, 1, 2),('glowsnail', 10, 1, 3),('sporeback',12,1,3)])
biome('crystal_depths','_empty',1184274,3810390,None,COMM+[('crystal',36,1,2),('albino',26,1,2),('thousand',4,1,1),('colossus',3,1,1),('riftwalker', 22, 1, 1),('mimic', 4, 1, 1)],['web_strands','web_crystals','web_cocoons','crystal_flora','web_gloam_trees'],life=[('crystalback', 8, 1, 1),('drifter', 12, 1, 3),('voidray',10,1,3),('moonstag',6,1,2)])
os.remove(W+'worldgen/biome/_empty.json')
ns=V('worldgen/noise_settings/caves.json');ns['default_block']={'Name':N('silkstone')};ns['sea_level']=-46
on=lambda b_,blk,off=0:{'type':'minecraft:condition','if_true':{'type':'minecraft:biome','biome_is':[N(b_)]},'then_run':{'type':'minecraft:block','result_state':blk}}
B=ns['surface_rule']['sequence'][:2];ns['surface_rule']={'type':'minecraft:sequence','sequence':B+[{'type':'minecraft:condition','if_true':{'type':'minecraft:stone_depth','add_surface_depth':True,'offset':0,'secondary_depth_range':0,'surface_type':'floor'},'then_run':{'type':'minecraft:sequence','sequence':[on('bone_fields',{'Name':'minecraft:bone_block','Properties':{'axis':'y'}}) if 0 else on('bone_fields',{'Name':'minecraft:calcite'}),on('venom_marsh',{'Name':'minecraft:mud'}),on('crystal_depths',{'Name':'minecraft:smooth_basalt'}),on('web_hollows',{'Name':N('web_grass')}),{'type':'minecraft:block','result_state':{'Name':N('webbed_soil')}}]}}]}
J(D_+'worldgen/noise_settings/web_world.json',ns)
dt=V('dimension_type/overworld_caves.json');dt.update(min_y=-64,height=192,logical_height=192,has_ceiling=True,has_skylight=False,ambient_light=.13,fixed_time=18000,natural=False,bed_works=False,has_raids=False,effects='minecraft:the_nether');J(D_+'dimension_type/web_world.json',dt)
pt=lambda t_,h_:{'temperature':t_,'humidity':h_,'continentalness':0.0,'erosion':0.0,'depth':0.0,'weirdness':0.0,'offset':0.0}
J(D_+'dimension/web_world.json',{'type':N('web_world'),'generator':{'type':'minecraft:noise','settings':N('web_world'),'biome_source':{'type':'minecraft:multi_noise','biomes':[{'biome':N(b_),'parameters':pt(*q)} for b_,q in(('web_hollows',(0.,0.)),('bone_fields',(.45,-.2)),('venom_marsh',(-.1,.5)),('crystal_depths',(-.45,-.15)))]}}})
no={k:{'bounding_box':'piece','spawns':[]} for k in('monster',)}
def stc(n,th,bio,lo,hi,rooms,stairs,sp,se,salt,step='underground_structures'):
    tag(f'worldgen/biome/has_structure/{n}',bio);J(D_+f'worldgen/structure/{n}.json',{'type':N('lair'),'biomes':'#'+N(f'has_structure/{n}'),'step':step,'spawn_overrides':{},'terrain_adaptation':'none','theme':th,'min_y':lo,'max_y':hi,'rooms':rooms,'stairs':stairs});J(D_+f'worldgen/structure_set/{n}.json',{'structures':[{'structure':N(n),'weight':1}],'placement':{'type':'minecraft:random_spread','spacing':sp,'separation':se,'salt':salt}})
stc('catacombs','catacombs',['#minecraft:is_forest','#minecraft:is_taiga','#minecraft:is_hill','#minecraft:is_savanna','#minecraft:is_jungle','minecraft:plains','minecraft:sunflower_plains','minecraft:desert','minecraft:swamp',N('webbed_forest'),N('silk_caves')],-42,-8,6,True,30,11,71400311)
stc('sleeper_hall','sleeper',[N('web_hollows'),N('bone_fields'),N('venom_marsh'),N('crystal_depths')],-20,30,4,False,30,13,71400312);stc('web_catacombs','web',[N('web_hollows'),N('bone_fields'),N('venom_marsh'),N('crystal_depths')],-30,60,6,False,18,7,71400313);stc('ember_catacombs','nether',['#minecraft:is_nether'],34,70,5,False,24,9,71400314);stc('end_catacombs','end',['minecraft:end_highlands','minecraft:end_midlands',N('crystal_web')],20,50,5,False,20,8,71400315)
tag('worldgen/structure/lairs',[N(x) for x in('catacombs','sleeper_hall','web_catacombs','ember_catacombs','end_catacombs')])
for t_,v in(('is_forest',['webbed_forest']),('is_overworld',['webbed_forest','silk_caves']),('is_nether',['ember_nest']),('is_end',['crystal_web']),('has_structure/end_city',['crystal_web']),('has_structure/nether_fortress',['ember_nest'])):tag('worldgen/biome/'+t_,[N(x) for x in v],'minecraft')
# advancements
def adv(n,par,icon,ru,en,crit,frame='task'):
    global LR,LE;LR[f'advancement.{M}.{n}']=ru[0];LE[f'advancement.{M}.{n}']=en[0];LR[f'advancement.{M}.{n}.desc']=ru[1];LE[f'advancement.{M}.{n}.desc']=en[1]
    o={'display':{'icon':{'id':N(icon)},'title':{'translate':f'advancement.{M}.{n}'},'description':{'translate':f'advancement.{M}.{n}.desc'},'frame':frame},'criteria':{'a':crit}}
    if par:o['parent']=N(par)
    else:o['display']['background']='minecraft:textures/block/deepslate_bricks.png'
    J(D_+f'advancement/{n}.json',o)
LR=json.load(open(A_+'lang/ru_ru.json'));LE=json.load(open(A_+'lang/en_us.json'))
import real as RL_
for L_,D__,w_ in((LR,RL_.RU,'Яйцо призыва: '),(LE,RL_.EN,'Spawn Egg: ')):
    for n_,q_ in D__.items():L_[f'entity.{M}.{n_}']=q_;L_[f'item.{M}.{n_}_spawn_egg']=w_+q_
kill=lambda t_:{'trigger':'minecraft:player_killed_entity','conditions':{'entity':{'type':t_}}};got=lambda i:{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':N(i)}]}}
tag('entity_type/mini',[N(x) for x in MINI]);tag('entity_type/bosses',[N(x) for x in BOSS])
adv('root',None,'chitin',('Арахнофобия','Подбери хитин'),('Arachnophobia','Pick up chitin'),got('chitin'));adv('mini','root','ichor',('Первый страх','Убей мини-босса'),('First Fear','Kill a miniboss'),kill('#'+N('mini')));adv('boss','mini','royal_chitin',('Восемь лап короны','Убей босса'),('Eight-Legged Crown','Kill a boss'),kill('#'+N('bosses')),'goal');adv('world','root','venom_heart',('По ту сторону паутины','Войди в Паутинный мир'),('Behind the Web','Enter the Web World'),{'trigger':'minecraft:changed_dimension','conditions':{'to':N('web_world')}})
for k,ru,en in(('leviathan',('Глубже дна','Убей Левиафана'),('Below the Bottom','Kill the Leviathan')),('sleeper',('Не буди','Убей Спящего под горой'),('Do Not Wake It','Kill the Sleeper Below')),('voidmother',('Мать Пустоты','Отбери у неё Энд'),('Mother of the Void','Take the End back from her'))):adv(k,'boss','colossus_heart',ru,en,kill(N(k)),'challenge')
json.dump(LR,open(A_+'lang/ru_ru.json','w',encoding='utf8'),ensure_ascii=False,indent=1);json.dump(LE,open(A_+'lang/en_us.json','w'),indent=1)
# ---- pixel art pass: blocks to 16x16 flat tones, items and bars from hand.py
from pix import R as RP
import blk
for f_ in os.listdir(blk.A_):
    if not f_.startswith('portal') and os.path.isfile(blk.A_+f_):os.remove(blk.A_+f_)
blk.go();blk.portal();import flora;flora.go()
import hand,fauna
print({n:hand.model(n) for n in hand.WEAP})
for n in hand.FLAT:J(A_+f'items/{n}.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}')}});J(A_+f'models/item/{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}')}})
hand.save_icons();import armor;armor.go()
# boss bars: v4/bosses.py
LR=json.load(open(A_+'lang/ru_ru.json'));LE=json.load(open(A_+'lang/en_us.json'))
import beasts23 as BE,warnings;warnings.filterwarnings('ignore')
for q_ in [q for q in BE.MOB if q.startswith('gear_') or q=='tmp_']:BE.MOB.pop(q_)
FA=[n for n in fauna.MOB if n not in BE.MOB]
for n in FA+list(BE.MOB):
    im=(fauna if n in FA else BE).preview(n) if n in FA else BE.preview(n,300);a=np.asarray(im.convert('RGBA'))
    if n in FA:a=a.copy();a[...,3]=(np.abs(a[...,:3].astype(int)-[120,150,140]).sum(-1)>6)*255
    y,x=np.where(a[...,3]>0);cx,cy=(x.min()+x.max())//2,(y.min()+y.max())//2;r=max(x.max()-x.min(),y.max()-y.min())//2+4;P_=np.zeros((2*r,2*r,4),np.uint8);ys=np.arange(cy-r,cy+r).clip(0,a.shape[0]-1);xs=np.arange(cx-r,cx+r).clip(0,a.shape[1]-1);P_=a[ys][:,xs].copy();P_[(np.arange(cy-r,cy+r)<0)|(np.arange(cy-r,cy+r)>=a.shape[0])]=0;P_[:,(np.arange(cx-r,cx+r)<0)|(np.arange(cx-r,cx+r)>=a.shape[1])]=0
    f=P_[...,3:]/255.;q=np.asarray(Image.fromarray(np.dstack([P_[...,:3]*f,P_[...,3]]).astype(np.uint8)).resize((32,32),Image.BOX)).astype(float);al=q[...,3]>105;rgb=np.where(al[...,None],q[...,:3]/np.maximum(q[...,3:]/255,.1)*1.12,0);A2=np.pad(al,1);rg=(A2[:-2,1:-1]|A2[2:,1:-1]|A2[1:-1,:-2]|A2[1:-1,2:])&~al;rgb[rg]=(12,8,16);Image.fromarray(np.dstack([rgb.clip(0,255),(al|rg)*255]).astype(np.uint8)).save(A_+f'textures/item/{n}_spawn_egg.png')
    J(A_+f'items/{n}_spawn_egg.json',{'model':{'type':'minecraft:model','model':N(f'item/{n}_spawn_egg')}});J(A_+f'models/item/{n}_spawn_egg.json',{'parent':'minecraft:item/generated','textures':{'layer0':N(f'item/{n}_spawn_egg')}})
    for L_,i,w in((LR,0,'Яйцо призыва: '),(LE,1,'Spawn Egg: ')):nm=(fauna.FN[n] if n in FA else BE.NM[n])[i];L_[f'entity.{M}.{n}']=nm;L_[f'item.{M}.{n}_spawn_egg']=w+nm

BE.breeds()
# ---- 0.6: loot of the second generation
_d=lambda *a:drop(*a)
def _v(i,a,b,c=None):return drop(i,a,b,c,False)
for k,L_ in dict(dust_spider=[_v('string',0,1)],ender_spider=[_v('string',0,2),_v('ender_pearl',0,1,.5),_d('crystal_shard',0,1,.3)],nether_spider=[_v('string',0,2),_d('ember_glob',0,2),_v('nether_wart',0,2,.4)],blood_spider=[_v('string',0,2),_v('spider_eye',0,1),_d('bloodstone',0,1,.2)],venom_spider=[_v('string',0,2),_d('venom_gland',0,2)],rad_spider=[_v('string',0,2),_v('slime_ball',1,3),_v('glowstone_dust',0,2),_d('raw_venomite',0,1,.25)],lava_spider=[_v('magma_cream',1,2),_d('ember_glob',1,3),_d('raw_cinderite',0,1,.25)],frost_spider=[_v('string',0,2),_v('snowball',1,4),_v('packed_ice',0,2,.5)],shadow_spider=[_v('string',0,2),_v('ink_sac',0,2),_v('echo_shard',0,1,.1)],bone_spider=[_v('bone',1,3),_v('bone_meal',0,3)],amethyst_spider=[_v('amethyst_shard',1,4),_d('crystal_shard',0,2)],gilded_spider=[_v('gold_nugget',6,18),_v('gold_ingot',1,4),_v('emerald',0,2),_v('diamond',0,1,.15)],moss_spider=[_v('string',0,2),_v('moss_block',1,2),_v('red_mushroom',0,2)],sand_spider=[_v('string',0,2),_v('sand',1,3),_d('fang',0,1,.2)],storm_spider=[_v('string',0,2),_v('copper_ingot',0,3),_v('lightning_rod',0,1,.1),_d('raw_moonsilver',0,1,.25)],silk_spider=[_d('strong_silk',1,3),_v('string',1,3)],ghost_spider=[_v('string',0,2),_v('phantom_membrane',0,1,.4),_d('soul_dust',0,1,.4)],titan_spider=[_d('chitin',4,9),_d('fang',1,3),_v('string',3,7),_d('ichor',1,1,.4)],sculk_spider=[_v('sculk',1,3),_v('echo_shard',0,1,.2),_v('experience_bottle',0,2)],steed_spider=[_d('chitin',1,3),_v('string',1,3)],
 direwolf=[_d('beast_pelt',1,2),_v('bone',0,2)],cragram=[_d('beast_pelt',1,1),_v('mutton',2,4),_v('goat_horn',0,1,.2)],bonesteed=[_v('bone',2,5),_d('soul_dust',1,2)],wyvern=[_v('phantom_membrane',2,5),_d('fang',1,3),_d('venison',2,4)],dreadbat=[_v('phantom_membrane',1,3),_d('beast_pelt',0,1)],moonmoth=[_d('strong_silk',1,4),_v('glowstone_dust',1,3)],
 quillhare=[_v('rabbit',0,1),_v('rabbit_hide',0,1),_v('arrow',0,2)],glimmerfox=[_v('glowstone_dust',0,2),_d('beast_pelt',0,1,.5)],woolback=[_d('strong_silk',1,3),_v('mutton',1,2),_d('silk_block',0,1,.5)],ashcrow=[_v('feather',0,2),_v('coal',0,1)],mudling=[_v('clay_ball',1,4),_v('brown_mushroom',0,2)],
 wendigo=[_v('bone',2,5),_d('beast_pelt',1,3),_d('soul_dust',1,2),_d('ichor',1,1,.35)],scarecrow=[_v('wheat',1,4),_v('stick',0,3),_v('pumpkin',0,1,.3)],ghoul=[_v('rotten_flesh',1,3),_v('bone',0,2),_v('iron_ingot',0,1,.15)],lurker=[_v('ink_sac',0,2),_d('soul_dust',0,1,.5)],plaguemonk=[_d('plague_cloth',0,2),_v('glass_bottle',0,2),_d('venom_gland',0,2),_v('glowstone_dust',0,2)],gargoyle=[_v('cobblestone',2,6),_d('grave_stone',1,2),_v('flint',0,2)],graveguard=[_v('bone',1,3),_v('iron_ingot',0,2,.6),_v('iron_sword',0,1,.08)],wraith=[_d('soul_dust',1,2),_v('white_wool',0,1)],watcher=[_v('ender_eye',0,1,.3),_v('spider_eye',1,3),_d('ichor',1,1,.15)],slaggolem=[_d('raw_cinderite',1,3),_v('iron_ingot',2,5),_v('magma_cream',1,3)],leech=[_v('slime_ball',0,1)],bloodbat=[_v('phantom_membrane',0,1,.2)],
 butcher=[_d('butcher_steel',1,1),_v('rotten_flesh',4,9),_v('iron_ingot',4,9),_d('ichor',1,3),_v('chain',2,5)],bride=[_d('bride_veil',2,4),_d('strong_silk',5,10),_v('gold_ingot',3,8),_d('ichor',1,3)],headsman=[_d('soul_dust',4,8),_d('grave_stone',3,6),_v('iron_ingot',4,9),_d('ichor',1,3)],ashlich=[_d('lich_ember',2,4),_d('ember_glob',3,8),_v('blaze_rod',2,5),_d('ichor',2,3),_v('experience_bottle',6,14)]).items():lt(f'entities/{k}',L_,'entity')
def _add(b,mon=(),cre=()):
    p=RS+'data/'+M+f'/worldgen/biome/{b}.json';o=json.load(open(p))
    o['spawners']['monster']+=[dict(type=N(k),weight=w,minCount=a,maxCount=c) for k,w,a,c in mon];o['spawners']['creature']+=[dict(type=N(k),weight=w,minCount=a,maxCount=c) for k,w,a,c in cre];json.dump(o,open(p,'w'))
_add('webbed_forest',[('blood_spider',18,1,2),('moss_spider',10,1,2),('shadow_spider',14,1,1),('silk_spider',22,1,2),('dust_spider',26,3,6),('titan_spider',3,1,1),('wendigo',5,1,1),('scarecrow',8,1,1),('ghoul',14,2,3),('bloodbat',16,2,4),('lurker',8,1,1),('bride',1,1,1),('headsman',1,1,1)],[('quillhare',12,2,4),('glimmerfox',8,1,2),('woolback',10,2,3),('direwolf',6,1,3),('moonmoth',5,1,2),('ashcrow',10,2,4),('mudling',6,1,2),('steed_spider',4,1,1)])
_add('silk_caves',[('silk_spider',30,1,2),('venom_spider',22,1,2),('dust_spider',30,3,6),('ghost_spider',14,1,1),('gilded_spider',4,1,1),('lurker',14,1,1),('watcher',8,1,1),('leech',14,2,4),('titan_spider',3,1,1)],[('woolback',8,1,2),('dreadbat',6,1,2),('steed_spider',4,1,1),('mudling',8,1,3)])
_add('ember_nest',[('nether_spider',40,1,3),('lava_spider',20,1,2),('slaggolem',8,1,1),('ashlich',1,1,1)],[('ashcrow',8,2,4),('bonesteed',4,1,2)])
_add('crystal_web',[('ender_spider',10,1,2),('amethyst_spider',8,1,2),('watcher',5,1,1)],[('wyvern',4,1,1),('moonmoth',6,1,2)])
_add('web_hollows',[('silk_spider',30,1,2),('shadow_spider',24,1,2),('ghost_spider',20,1,2),('blood_spider',20,1,2),('dust_spider',34,3,6),('titan_spider',5,1,1),('wraith',14,1,2),('lurker',14,1,2),('wendigo',5,1,1),('bride',2,1,1)],[('steed_spider',8,1,2),('dreadbat',7,1,2),('woolback',8,1,3),('moonmoth',6,1,2)])
_add('bone_fields',[('bone_spider',40,2,3),('ghoul',30,2,4),('graveguard',28,1,3),('gargoyle',14,1,2),('wraith',14,1,2),('ghost_spider',14,1,1),('headsman',2,1,1),('butcher',2,1,1)],[('bonesteed',10,1,3),('direwolf',6,1,3),('ashcrow',12,2,5)])
_add('venom_marsh',[('venom_spider',36,1,3),('rad_spider',26,1,2),('leech',30,2,5),('plaguemonk',14,1,1),('ghoul',12,1,3),('moss_spider',10,1,1),('butcher',2,1,1)],[('mudling',14,1,3),('quillhare',8,1,3)])
_add('crystal_depths',[('amethyst_spider',34,1,2),('ender_spider',24,1,2),('frost_spider',20,1,2),('sculk_spider',12,1,1),('watcher',14,1,2),('gilded_spider',4,1,1),('storm_spider',14,1,1)],[('wyvern',5,1,1),('glimmerfox',10,1,2),('moonmoth',8,1,2)])
tag('entity_type/arthropod',[N(x) for x in KN+list(BE.SP)+['moonmoth','leech','dragonfly','mosquito','candlebug','stonecrab']],'minecraft')

# ---- 0.7: the third generation
_m=dict(meat=_v('beef',1,3),bone=_v('bone',1,3),pelt=_d('beast_pelt',1,2),soul=_d('soul_dust',0,2),cloth=_v('white_wool',0,1),iron=_v('iron_ingot',0,2,.5),rot=_v('rotten_flesh',1,3),ember=_d('ember_glob',1,2),venom=_d('venom_gland',0,2),fang=_d('fang',0,1,.4),ichor=_d('ichor',1,1,.2),shard=_d('crystal_shard',1,3),silk=_d('strong_silk',0,2),gold=_v('gold_nugget',1,6),wood=_v('stick',1,4),paper=_v('book',0,2),slime=_v('slime_ball',0,2),feather=_v('feather',1,4))
for k,q_ in dict(panther='pelt fang',mammoth='meat pelt bone',gecko='venom slime',griffin='feather gold',emberdrake='ember fang',dragonfly='silk slime',lanterntoad='slime',blindmole='meat',owlcat='feather',bogbara='meat',treeling='wood',sootcat='ember',stonecrab='shard',kiteeel='slime',candlebug='gold',faceless='soul ichor',blacknun='soul cloth gold',surgeon='iron rot venom',sailor='rot iron gold',bloater='rot venom slime',cultist='gold cloth paper',ashknight='iron ember ichor',dollgirl='cloth silk gold',jester='gold cloth',twohead='meat bone rot',invert='bone rot',handbeast='rot bone',headcrawler='rot',toothbeast='fang meat',longneck='rot soul',candlehead='ember gold',emptyarmor='iron soul',frostwight='rot soul',crystalman='shard ichor',gravedigger='bone wood gold',ratking='meat rot gold',hellhound='ember fang bone',mosquito='venom',eyebat='soul',cursedbook='paper soul',rootwalker='wood soul',thornling='wood',lavaslug='ember',voidworm='shard soul ichor',harpy='feather fang',moonpriest='soul gold paper').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
for k,q_ in dict(clockmaker='gold iron',mothqueen='silk cloth',icegiant='shard bone',hydra='venom fang',mirrorknight='shard iron',rottree='wood venom',voidherald='soul shard',organist='gold paper',pharaoh='gold shard ichor',swarmqueen='venom silk ichor',tidelord='fang shard ichor',deadlamp='ember soul ichor',elderpede='bone fang ichor',pyremarshal='ember gold ichor').items():lt(f'entities/{k}',[_m[x] for x in q_.split()]+[_d('lord_seal',1,1),_d('ichor',1,3),_v('diamond',1,3),_v('experience_bottle',4,10)],'entity')
_add('webbed_forest',[('faceless',5,1,1),('longneck',7,1,1),('rootwalker',7,1,1),('thornling',16,2,4),('toothbeast',12,2,3),('cultist',12,2,4),('dollgirl',8,1,2),('headcrawler',12,2,3),('rottree',1,1,1),('mothqueen',1,1,1)],[('panther',5,1,2),('griffin',3,1,1),('owlcat',10,1,3),('treeling',10,2,4),('mammoth',2,1,1),('dragonfly',4,1,2)])
_add('silk_caves',[('invert',12,1,2),('handbeast',14,1,2),('candlehead',10,1,2),('eyebat',12,1,3),('headcrawler',14,2,3),('cursedbook',8,1,2)],[('gecko',9,1,2),('blindmole',10,1,3),('candlebug',12,1,3),('lanterntoad',10,1,3)])
_add('ember_nest',[('hellhound',26,2,3),('lavaslug',26,1,3),('ashknight',12,1,1)],[('emberdrake',6,1,1),('sootcat',8,1,2)])
_add('crystal_web',[('voidworm',6,1,1),('crystalman',4,1,1),('voidherald',1,1,1)],[('kiteeel',8,1,3)])
_add('web_hollows',[('faceless',8,1,1),('blacknun',14,1,1),('jester',12,1,1),('dollgirl',14,2,3),('cursedbook',16,1,3),('cultist',16,2,4),('invert',16,1,2),('organist',1,1,1),('mothqueen',2,1,1),('clockmaker',1,1,1)],[('kiteeel',12,1,4),('candlebug',10,1,3),('panther',5,1,2)])
_add('bone_fields',[('twohead',10,1,1),('gravedigger',14,1,1),('emptyarmor',14,1,2),('handbeast',16,1,2),('ratking',8,1,1),('harpy',16,1,3)],[('mammoth',6,1,2),('stonecrab',10,1,3)])
_add('venom_marsh',[('bloater',18,1,2),('sailor',20,1,2),('surgeon',10,1,1),('mosquito',26,2,4),('hydra',2,1,1)],[('bogbara',14,2,4),('lanterntoad',16,1,4),('dragonfly',8,1,2)])
_add('crystal_depths',[('crystalman',18,1,1),('frostwight',22,1,3),('voidworm',14,1,1),('moonpriest',14,1,1),('eyebat',14,1,2),('icegiant',2,1,1),('mirrorknight',2,1,1)],[('kiteeel',14,1,4),('griffin',6,1,1),('stonecrab',12,1,3)])
# ---- 1.0: wings, caterpillars, the small folk, the giants, the Queen of the Sky
_m.update(moth=_d('moth_silk',0,1,.35),chitin=_d('chitin',0,2),jelly=_v('slime_ball',0,1),dye=_v('orange_dye',0,1,.4),silkball=_v('string',0,2),shell=_d('chitin',3,7),plate=_d('scolo_plate',1,3))
for k,q_ in dict(monarch='dye',morpho='dye',swallowtail='dye',glasswing='shard',peacockeye='dye',deathhead='soul',emberwing='ember',paperwing='paper',razorwing='moth iron',ribwing='moth bone',stareweaver='moth soul',sporewing='moth venom',leafcrawler='silkball',woolcrawler='silkball cloth',glowcrawler='silkball',spikecrawler='silkball ember',pearlcrawler='silkball',chrysaling='silk',mawcrawler='silk meat ichor',cicada='chitin',locust='chitin',stickbug='wood',waterstrider='jelly',dungbeetle='chitin',earwig='chitin',bloodtick='chitin ichor',firefly='jelly',meganeura='chitin moth',arthropleura='shell plate',herculesbeetle='shell',eurypterid='shell venom').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
lt('entities/skyqueen',[_d('moth_silk',10,16),_d('lord_seal',1,1),_d('ichor',2,5),_d('colossus_heart',1,1),_v('diamond',3,8),_v('experience_bottle',10,20)],'entity')
_add('webbed_forest',[('razorwing',8,1,2),('stareweaver',6,1,1),('mawcrawler',6,1,1),('earwig',14,1,3),('bloodtick',12,1,3),('wolfspider',14,1,2),('serpent',8,1,1),('housepede',8,1,1)],[('deathhead',12,1,3),('woolcrawler',10,1,2),('firefly',16,2,5),('meganeura',2,1,1),('arthropleura',3,1,1),('herculesbeetle',4,1,1)])
_add('silk_caves',[('bloodtick',16,1,3),('earwig',18,2,4),('tigerpede',12,1,1),('housepede',14,1,2),('ribwing',8,1,1)],[('glowcrawler',14,1,3),('firefly',18,2,6),('paperwing',10,1,2),('millipede',10,1,2)])
_add('ember_nest',[('fireant',34,3,6),('scarab',8,1,2)],[('emberwing',18,2,5),('spikecrawler',12,1,3)])
_add('crystal_web',[('stareweaver',6,1,1)],[('glasswing',12,2,4)])
_add('web_hollows',[('ribwing',16,1,2),('stareweaver',16,1,2),('mawcrawler',10,1,1),('earwig',22,2,4),('goldorb',18,1,2),('serpent',12,1,1),('skyqueen',1,1,1)],[('deathhead',14,1,3),('arthropleura',6,1,1),('paperwing',12,1,3),('firefly',18,2,6)])
_add('bone_fields',[('ribwing',22,1,3),('tigerpede',18,1,2),('scarab',14,1,3)],[('herculesbeetle',6,1,2),('dungbeetle',10,1,2)])
_add('venom_marsh',[('sporewing',24,1,3),('eurypterid',18,1,2),('pondspider',22,1,2),('cobra',18,1,2),('bloodtick',20,2,4)],[('meganeura',8,1,2),('waterstrider',18,2,5),('peacockeye',10,1,3),('glowcrawler',12,1,3)])
_add('crystal_depths',[('stareweaver',18,1,2),('razorwing',18,1,3)],[('glasswing',18,2,5),('morpho',16,1,4),('pearlcrawler',12,1,3)])
tag('entity_type/arthropod',[N(x) for x in KN+list(BE.SP)+['moonmoth','leech','dragonfly','mosquito','candlebug','stonecrab']+BE.NEW7],'minecraft')
for k,q_ in dict(divingbeetle='chitin jelly',backswimmer='jelly',waterscorpion='chitin venom',seastrider='chitin jelly',isopod='shell',seaspider='chitin slime',mantisshrimp='shell shard',antlion='chitin fang',tarantulahawk='moth venom',fogbeetle='chitin',karakurt='venom silk',sidewinder='venom fang',icecrawler='chitin',giantweta='shell meat',cavecricket='chitin',chorushopper='chitin shard',molecricket='chitin',snowfly='jelly',frostmoth='moth silk',soulmoth='soul',voidmoth='moth soul shard',longhorn='shell wood',barkbeetle='wood',woodwasp='moth wood',termite='chitin wood',assassinbug='chitin venom',leafinsect='wood',whipspider='chitin fang silk',sculkroach='soul chitin',magmaroach='ember chitin',sporeant='chitin slime',sandhopper='jelly').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
_add('webbed_forest',[('assassinbug',10,1,2),('karakurt',14,1,2),('woodwasp',6,1,2)],[('barkbeetle',14,3,6),('longhorn',8,1,1),('leafinsect',8,1,2)])
_add('silk_caves',[('whipspider',22,1,2)],[('cavecricket',18,2,4)])
_add('ember_nest',[('magmaroach',26,2,4)],[('soulmoth',12,2,4)])
_add('crystal_web',[('voidmoth',6,1,1)],[('chorushopper',12,2,4)])
_add('web_hollows',[('whipspider',22,1,2),('sculkroach',16,2,4)],[('cavecricket',16,2,4),('soulmoth',12,2,4)])
_add('bone_fields',[('karakurt',18,1,2),('antlion',14,1,2),('tarantulahawk',12,1,2)],[('fogbeetle',12,2,4),('sidewinder',10,1,1)])
_add('venom_marsh',[('waterscorpion',26,1,3),('assassinbug',14,1,2)],[('divingbeetle',18,1,3),('backswimmer',18,2,5)])
_add('crystal_depths',[('voidmoth',10,1,1),('whipspider',16,1,2)],[('chorushopper',14,2,4),('icecrawler',14,2,4)])
tag('entity_type/arthropod',[N(x) for x in KN+list(BE.SP)+['moonmoth','leech','dragonfly','mosquito','candlebug','stonecrab']+BE.NEW7+BE.NEW10+BE.NEW11+BE.NEW14+BE.NEW15A],'minecraft')
tag('entity_type/can_breathe_under_water',[N(x) for x in('divingbeetle','backswimmer','waterscorpion','seastrider','isopod','seaspider','mantisshrimp','waterstrider','bubble_spider','tidelord','megalodon','kraken','seal','walrus','fur_seal','leopard_seal','elephant_seal','sea_cow',*BE.SEA19,'abyssal')],'minecraft')
for k,q_ in dict(zebra_spider='silk venom',harvestman='silk',spade_spider='chitin silk fang',bubble_spider='silk jelly',sixeye_spider='venom silk',ant_spider='silk chitin',velvet_spider='silk venom',bark_spider='silk fang',tail_spider='silk venom',tree_python='meat fang',twohead_snake='meat venom fang',bone_snake='bone soul',azure_pede='chitin venom',ember_pede='ember chitin',snow_pede='chitin',leaf_mantis='chitin fang',bone_mantis='bone chitin',honeypot_ant='jelly jelly',bullet_ant='chitin venom',winged_ant='chitin moth',bombardier='chitin venom shell',leafcutter_ant='chitin wood').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
_add('webbed_forest',[('bark_spider',12,1,1),('leaf_mantis',8,1,1),('ant_spider',12,1,2)],[('harvestman',10,1,2)])
_add('silk_caves',[('tail_spider',16,1,2),('bone_snake',8,1,1)],[('harvestman',12,1,2)])
_add('ember_nest',[('ember_pede',26,1,3)],[])
_add('bone_fields',[('bone_snake',22,1,2),('bone_mantis',16,1,1),('sixeye_spider',14,1,2)],[])
_add('venom_marsh',[('bubble_spider',22,1,2),('twohead_snake',14,1,1),('azure_pede',14,1,2)],[])
_add('crystal_depths',[('snow_pede',18,1,2),('zebra_spider',14,1,2)],[])
# ---- the people of the thread
lt('entities/progenitor',[_d('ichor',16,24),_d('lord_seal',3,5),_d('royal_chitin',4,8),_v('netherite_ingot',2,4),_v('diamond',12,20),_v('enchanted_golden_apple',1,2)],'entity')
for k,q_ in dict(spinner='cloth',chitinsmith='iron',herbalist='meat',trapper='fang',elder='gold',silkguard='iron cloth',nomad='cloth',sporehermit='meat').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
for k,r_,e_ in [('fame.foe','Прядильщики считают тебя врагом.','The Spinners call you an enemy.'),('fame.stranger','Для Прядильщиков ты снова чужак.','To the Spinners you are a stranger again.'),('fame.guest','Прядильщики зовут тебя гостем. Цены ниже.','The Spinners call you a guest. Prices drop.'),('fame.friend','Прядильщики зовут тебя другом.','The Spinners call you a friend.'),('fame.kin','Ты свой среди Прядильщиков.','You are one of the Spinners now.'),
 ('folk.angry','Уходи. Нить тебя помнит.','Leave. The thread remembers you.'),('folk.silkguard.0','Ночью за нити не ходи.','Do not go past the threads at night.'),('folk.silkguard.1','Рой уже слышно. Держи меч ближе.','You can hear the swarm. Keep your blade close.'),('folk.silkguard.2','Тронешь наших, будешь висеть в коконе.','Touch our people and you will hang in a cocoon.'),('folk.silkguard.3','Стена крепкая. Пока.','The wall holds. For now.'),
 ('folk.elder.0','Мы были людьми. Потом научились прясть.','We were people once. Then we learned to spin.'),('folk.elder.1','У каждой матери под землёй своё сердце. Вырви все.','Every mother below has a heart. Tear out them all.'),('folk.elder.2','Под корнями мира спит Прародитель. Не буди его голодным.','Under the roots of the world sleeps the Progenitor. Do not wake him hungry.'),('folk.elder.3','Принеси мне печати владык. Я дам хорошую цену.','Bring me the seals of the lords. I pay well.')]:LR[f'message.{M}.{k}']=r_;LE[f'message.{M}.{k}']=e_
# ---- the Rot
for k,q_ in dict(rotcow='rot meat',rotpig='rot meat',rotsheep='rot cloth',rotwolf='rot fang',rothorse='rot bone',rothen='rot feather',rotwalker='rot iron',rotvillager='rot gold',splitjaw='fang meat ichor',gutwalker='rot meat ichor',ocular='soul slime',toothworm='fang bone',lungbag='rot slime',heartroot='ichor rot',ribcrawler='bone fang',fleshpillar='rot meat ichor bone',wombfly='rot slime').items():lt(f'entities/{k}',[_m[x] for x in q_.split()],'entity')
lt('entities/mawking',[_d('ichor',6,10),_d('lord_seal',1,1),_d('fang',6,12),_v('diamond',3,8),_v('netherite_scrap',1,2),_v('experience_bottle',10,20)],'entity')
_add('webbed_forest',[('rotwalker',10,1,3),('rotwolf',8,1,3),('splitjaw',7,1,2),('ribcrawler',8,1,1)])
_add('silk_caves',[('rotwalker',12,2,4),('toothworm',12,1,1),('heartroot',8,1,1),('ocular',8,1,1),('ribcrawler',12,1,2),('fleshpillar',3,1,1)])
_add('web_hollows',[('splitjaw',18,1,3),('ocular',14,1,2),('lungbag',12,1,2),('ribcrawler',20,1,2)])
_add('bone_fields',[('ribcrawler',34,1,3),('splitjaw',20,1,3),('gutwalker',14,1,1)])
_add('venom_marsh',[('lungbag',18,1,2),('wombfly',24,1,3),('gutwalker',14,1,1),('heartroot',14,1,1)])
_add('ember_nest',[('fleshpillar',4,1,1)])
tag('entity_type/mini',[N(x) for x in MINI+BE.BOSS])
tag('entity_type/fall_damage_immune',[N(x) for x in KN],'minecraft')
json.dump(LR,open(A_+'lang/ru_ru.json','w',encoding='utf8'),ensure_ascii=False,indent=1);json.dump(LE,open(A_+'lang/en_us.json','w'),indent=1)
import gear2
# preview
im=Image.new('RGB',(1560,860),(70,78,84));X_=Y_=8
for k in('block','item'):
    for f_ in sorted(os.listdir(A_+f'textures/{k}')):
        if not f_.endswith('.png') or 'spawn_egg' in f_:continue
        q=Image.open(A_+f'textures/{k}/{f_}').convert('RGBA').crop((0,0,32,32)).resize((104,104),Image.NEAREST);im.paste(q,(X_,Y_),q);X_+=110
        if X_>1450:X_=8;Y_+=110
im.save('/tmp/items.png')
