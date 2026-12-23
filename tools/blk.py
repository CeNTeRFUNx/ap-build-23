"""Blocks and plants. Base drawings: Pixel Perfection (CE) by XSSheep and contributors, CC BY-SA 4.0; a few plants from Unused Textures by Malcolm Riley, CC BY 4.0. Recoloured and combined."""
import numpy as np,os,sys
from PIL import Image
sys.path.insert(0,'/home/claude/work/v4')
PP='/home/claude/ref/packs/PixelPerfectionCE/assets/minecraft/textures/';UT='/home/claude/ref/tex_unused-textures/blocks/'
A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/block/'
H=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
Q=dict(lilacsoft=H('473b53 5a4b68 705f80 897698 a28fb0 bcacc6'),bloodsoft=H('3f2226 573034 714146 8a5555 a06d68 b48881'),silkstone=H('2b2833 38343f 46424c 55515a 67636b'),chitin=H('24141a 381f24 4e2c2d 663d3a 7f534a 9a6d5d'),chitinhi=H('2a171b 44262a 613835 7f4f46 9d6c5a bd8f74'),soil=H('2a2124 372c2d 463936 564842 685a50'),silk=H('8f8b90 a5a1a4 bab7b7 cecbc8 dfdcd5 ecebe3'),mauve=H('3d3547 50475a 645a6c 7c7180 978c96 b5abae'),bone=H('6a5c50 84755f a08f74 b9a88a cfc0a2 e2d7bb'),blood=H('2e1016 471820 66232a 853436 a54d47 c46f5c'),gloam=H('1f1b2c 2e2840 403858 554b70 6d628a 8c82a6'),lilac=H('38284c 513a68 6d5088 8c6ca6 ac8dc2 cdb3dc'),venom=H('1f2c1c 304626 476531 638a3e 8bb352 bcd878'),crystal=H('2c1c48 432b6c 624193 8762b6 ad8ad2 d8bdee'),fire=H('3a1614 5e2018 8d341b be5a22 e08b38 f4c468'),teal=H('1b2f36 27484c 366668 4d8884 6fab9f a2d0bd'))
def L(n,b=PP+'block/'):
    im=Image.open(b+n+'.png').convert('RGBA');w=im.size[0];im=im.crop((0,0,w,w));return np.asarray(im if w==16 else im.resize((16,16),Image.NEAREST)).astype(float)
U=lambda n:L(n,UT)
def rec(a,r,keep=.18,lo=None,hi=None,g=1.): # follow the artist's light and dark exactly, take only the colour from our palette
    a=a.copy();m=a[...,3]>20;l=a[...,:3]@[.3,.59,.11];q=l[m]
    if not q.size:return a
    lo=q.min() if lo is None else lo;hi=q.max() if hi is None else hi;t=np.clip((l-lo)/(hi-lo+1e-6),0,1)**g*(len(r)-1);i=np.clip(t.astype(int),0,len(r)-2);f=(t-i)[...,None];c=r[i]*(1-f)+r[i+1]*f;d=a[...,:3]-l[...,None];a[...,:3]=np.clip(c+d*keep,0,255);return a
def over(a,b,al=1.):m=(b[...,3:]/255*al);o=a.copy();o[...,:3]=a[...,:3]*(1-m)+b[...,:3]*m;o[...,3]=np.maximum(a[...,3],b[...,3]*al);return o
OUT={}
def sap():
    a=U('sapling_bonetree');m=a[...,0]>a[...,1]*1.8;b=rec(a,Q['bone'],0.);r=rec(a,Q['blood'],0.,0,120);b[m]=r[m];b[...,3]=a[...,3];sv(b,'bonewood_sapling')
import tone
SOFT=1. # how much of the calm palette is applied on the way out
def finish(a,k=None,glow=False):
    k=SOFT if k is None else k;a=a.astype(float).copy();op=a[...,3]>20;c=a[...,:3];w=op[...,None].astype(float);S=lambda x:sum(np.roll(np.roll(x,i,0),j,1) for i in(-1,0,1) for j in(-1,0,1));m=S(c*w)/np.maximum(S(w),1)
    d=c-m;l=np.abs(d@[.3,.59,.11])[...,None];q=m+d*(1-.24*k*np.clip(l/40,0,1)) # lone bright and dark specks step back, the drawing stays
    a[...,:3]=np.where(op[...,None],tone.calm(q,k,glow),c);return a
def sv(a,n):OUT[n]=1;a=finish(a,glow=any(g in n for g in tone.GL));Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A_+n+'.png')
def rows(a,b,y):o=a.copy();o[y:]=b[y:];return o
def go():
    web=L('cobweb');web[...,:3]=web[...,:3]*.25+np.array([206,203,205])*.75;c=lambda f=0,r=0:np.rot90(web[:,::-1] if f else web,r)
    for i,n in enumerate(('stone','stone3','stone5','stone7')):sv(rec(L(n),Q['silkstone'],.05,g=1.05),'silkstone'+(str(i) if i else ''))
    sv(over(rec(L('stone1'),Q['silkstone'],.05),c(),.42),'webbed_silkstone')
    for i,n in enumerate(('dirt','dirt2','dirt3')):
        a=rec(L(n),Q['soil'],.1);sv(over(a,c(i%2,i),(.30,.0,.46)[i]),'webbed_soil'+(str(i) if i else ''));sv(a,'web_dirt'+(str(i) if i else ''))
    for i,n in enumerate(('polished_blackstone_bricks','polished_blackstone_bricks1','polished_blackstone_bricks2')):
        n=n if os.path.exists(PP+f'block/{n}.png') else 'polished_blackstone_bricks';sv(rec(L(n),Q['chitin'],.05,g=.9),'chitin_bricks'+(str(i) if i else ''))
    sv(rec(L('cracked_polished_blackstone_bricks'),Q['chitin'],.05,g=.9),'cracked_chitin_bricks');sv(rec(L('chiseled_polished_blackstone'),Q['chitinhi'],.05,g=.9),'chiseled_chitin')
    sv(rec(L('quartz_pillar'),Q['chitin'],.0,g=1.1),'chitin_pillar');sv(rec(L('quartz_pillar_top'),Q['chitin'],.0,g=1.1),'chitin_pillar_top')
    sv(rec(L('birch_planks'),Q['silk'],.05),'silk_planks');wool=L('white_wool') if os.path.exists(PP+'block/white_wool.png') else L('snow');sv(rec(wool,Q['silk'],.1),'silk_block')
    # skulls: the pack's skeleton face in a carved niche
    sk=np.asarray(Image.open(PP+'entity/skeleton/skeleton.png').convert('RGBA')).astype(float);k=sk.shape[1]//64;face=np.asarray(Image.fromarray(sk[8*k:16*k,8*k:16*k].astype(np.uint8)).resize((8,8),Image.BOX)).astype(float);f=rec(face,Q['bone'],.1,g=.8);b=rec(L('chiseled_stone_bricks'),Q['chitin'],.05)
    b=rec(L('stone_bricks'),Q['silkstone'],.05);o=b.copy()
    o[:]=np.where((np.add.outer(np.arange(16)//8,np.arange(16)//8)%2==1)[...,None],b,b);o[...,:3]=b[...,:3]
    for x,y in((0,0),(8,8)):
        for j in range(8):
            for i in range(8):
                X=(x+i)%16;Y=(y+j)%16;ed=(i in(0,7) and j in(0,7)) or (j==7 and i in(1,6));o[Y,X]=b[Y,X]*.55 if ed else f[j,i]
        o[(y+7)%16,[(x+i)%16 for i in range(8)],:3]*=.72
    o[...,3]=255;sv(o,'skull_wall')
    sv(rec(L('sea_lantern'),Q['venom'],.05,g=.9),'venom_lamp');sv(rec(L('blue_ice'),Q['crystal'],.1),'venom_crystal');sv(rec(L('crying_obsidian'),np.vstack([Q['gloam'][:3],Q['crystal'][2:]]),.1,g=.85),'web_frame')
    et=L('enchanting_table_top');sv(rec(et,np.vstack([Q['chitin'][:4],Q['blood'][3:]]),.35),'altar_top');sv(rec(et,Q['silkstone'],.0),'altar_top_spent');sv(rec(L('chiseled_polished_blackstone'),Q['chitinhi'],.05),'altar_side')
    h=L('hay_block_side') if os.path.exists(PP+'block/hay_block_side.png') else L('hay_block_side1');sv(rec(np.rot90(h) if 0 else h,Q['silk'],.0,g=1.1),'cocoon');sv(rec(L('sponge'),np.vstack([Q['blood'][1:3],Q['bone'][2:]]),.0,g=.8),'egg_sac')
    # ground
    my=L('mycelium_top');soft=H('4c4355 554b5e 5e5467 685d70 73677a 807385');sv(rec(my,soft,.05),'web_grass_top');sd=L('mycelium_side');di=rec(L('dirt'),Q['soil'],.1);g=rec(sd,soft,.05);mask=(np.abs(sd[...,:3]-L('dirt')[...,:3]).sum(-1)>40)
    pu=(sd[...,2]>sd[...,1]+4);o=di.copy();o[pu]=g[pu];sv(o,'web_grass_side')
    # woods
    for n,lg,tp,pl,lr,lv,st,r in(('bonewood','birch_log','birch_log_top','birch_planks','bloodsoft','birch_leaves','stripped_birch_log','bone'),('gloamwood','dark_oak_log','dark_oak_log_top','dark_oak_planks','lilacsoft','oak_leaves','stripped_dark_oak_log','gloam')):
        a=L(lg);sv(rec(a,np.vstack([Q['blood'][1:2],Q['bone'][1:]]) if n=='bonewood' else Q[r],.05),n+'_log');sv(rec(L(tp),Q[r],.05),n+'_log_top');sv(rec(L(pl),Q[r],.05),n+'_planks');sv(rec(L(st),Q[r],.05),'stripped_'+n+'_log');sv(rec(L(st+'_top'),Q[r],.05),'stripped_'+n+'_log_top');sv(rec(L(lv),Q[lr],.05,g=.95),n+'_leaves')
    sv(rec(L('birch_sapling'),np.vstack([Q['bone'][1:3],Q['blood'][2:]]),.1),'bonewood_sapling') if 0 else sap()
    a=L('dark_oak_sapling');sv(rec(a,np.vstack([Q['gloam'][1:3],Q['lilac'][2:]]),.0),'gloamwood_sapling')
    # plants
    sv(rec(L('grass3'),Q['mauve'],.2),'gloom_grass');sv(rec(L('grass1'),Q['mauve'],.1),'gloom_grass1');sv(rec(L('grass2'),Q['mauve'],.1),'gloom_grass2');sv(rec(L('tall_grass_bottom'),Q['mauve'],.1),'tall_gloom_grass_bottom');sv(rec(L('tall_grass_top'),Q['mauve'],.1),'tall_gloom_grass_top')
    sv(rec(L('fern'),Q['gloam'],.1),'web_fern');sv(rec(L('dead_bush'),Q['gloam'],.1),'thorn_bush');sv(rec(L('dead_bush'),Q['bone'],.1),'bone_stalk')
    sv(L('wither_rose'),'widow_rose');a=L('wither_rose');m=(a[...,0]>a[...,1]*1.1) if 0 else None
    a=L('red_tulip');m=a[...,0]>a[...,1]*1.25;b=a.copy();gr=rec(a,Q['gloam'],.0);b=gr;b[m]=a[m];sv(b,'widow_rose')
    a=L('lily_of_the_valley');m=a[...,:3].min(-1)>120;b=rec(a,Q['teal'],.0);b[m&(a[...,3]>0)]=np.r_[214,246,226,255];sv(b,'moon_bells')
    a=L('allium');m=a[...,2]>a[...,1]*1.1;b=rec(a,Q['gloam'],0.);r=rec(a,np.vstack([Q['fire'][2:]]),0.);b[m&(a[...,3]>0)]=r[m&(a[...,3]>0)];sv(b,'ember_bloom')
    cr=lambda p:U(sorted(f for f in os.listdir(UT) if f.startswith(p) and f.endswith('.png'))[-1][:-4]);a=cr('crop_dimplecup');b=rec(a,Q['teal'],.12);m=(a[...,2]>a[...,0]*1.15);c2=a.copy();c2[m]=b[m];sv(c2,'dimplecup');sv(cr('crop_plumphelmet'),'plumphelm')
    sv(rec(L('warped_roots'),Q['crystal'],.2),'crystal_roots');sv(rec(L('nether_sprouts'),Q['teal'],.1),'glow_sprouts');sv(rec(L('weeping_vines_plant') if os.path.exists(PP+'block/weeping_vines_plant.png') else L('weeping_vines'),Q['silk'],.05),'silk_vines_plant');sv(rec(L('weeping_vines'),Q['silk'],.05),'silk_vines')
    sv(rec(L('reeds'),Q['silk'],.05),'silk_reed');sv(rec(L('twisting_vines'),Q['fire'],.05),'ember_vine')
if __name__=='__main__':
    for f in os.listdir(A_):
        if f not in('portal.png','portal.png.mcmeta'):os.remove(A_+f)
    go();N=list(OUT);print(len(N));C_=11;S=Image.new('RGB',(C_*146,((len(N)+C_-1)//C_)*146),(112,124,130));rs=np.random.default_rng(1)
    for i,n in enumerate(N):
        q=Image.open(A_+n+'.png');pl=np.asarray(q)[...,3].min()<10 and 'leaves' not in n
        if pl:q=q.resize((136,136),Image.NEAREST)
        else:
            w=Image.new('RGBA',(32,32));V=[m for m in N if m==n or (m[:-1]==n and m[-1].isdigit())];[w.paste(Image.open(A_+V[rs.integers(len(V))]+'.png'),(a*16,b*16)) for a in(0,1) for b in(0,1)];q=w.resize((136,136),Image.NEAREST)
        S.paste(q,(i%C_*146+5,i//C_*146+5),q)
    S.save('/tmp/blk.png')
def portal():
    im=Image.open(PP+'block/portal.png').convert('RGBA');w=im.size[0];n=im.size[1]//w;F=[]
    for i in range(n):a=np.asarray(im.crop((0,i*w,w,i*w+w)).resize((16,16),Image.NEAREST)).astype(float);F.append(rec(a,Q['crystal'],.1))
    a=np.vstack(F);a[...,3]=np.maximum(a[...,3],190);Image.fromarray(a.clip(0,255).astype(np.uint8)).save(A_+'portal.png');import json;json.dump({'animation':{'frametime':2}},open(A_+'portal.png.mcmeta','w'));return n
