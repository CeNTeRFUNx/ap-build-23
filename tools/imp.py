"""Blocks, plants and materials based on "Unused Textures" by Malcolm Riley (CC BY 4.0), recoloured and combined for this mod."""
import numpy as np,os,json
from PIL import Image
S_='/home/claude/ref/tex_unused-textures/';A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/'
H=lambda s:np.array([[int(c[i:i+2],16) for i in(0,2,4)] for c in s.split()],float)
P=dict(stone=H('232129 312e38 423e4a 55505e 6b6674 858090'),chitin=H('241519 37211f 4e2e2c 68403b 85564c a57461'),mauve=H('38323f 514958 6e6473 8d8290 aea4ab cfc8c9'),soil=H('241c1e 362b2b 4a3c38 5f4d46 77635a 938074'),silk=H('8d8b93 a5a3a8 bbb9ba cfcdca e0ded8 efeee8'),
 purple=H('2a1840 432764 623c8c 8759b2 b184d0 dcbcea'),teal=H('123038 1c4a50 2c6c6c 459488 74bfa8 b4e4cc'),green=H('1c2c18 2c4420 446428 689038 98bc54 d0e48c'),red=H('2a0c12 4a141a 74201f a4352c cc5c44 ec9c74'),bone=H('5a4c44 7c6c5c a09078 c0b094 dacdb0 f0e8d0'),gold=H('4a2814 744418 a46c20 d09c34 ecc85c fcf0a4'),ember=H('30100c 5c1c10 98340f d0601a f09c30 fcd87c'),
 royal=H('240c20 441430 6c2040 983450 c45c64 eca08c'),gloam=H('1c1830 2c2648 443a68 60548c 8478b0 b4a8d4'))
def L(n,k='blocks'):return Image.open(S_+f'{k}/{n}.png').convert('RGBA').crop((0,0,16,16))
def lum(a):return a[...,:3]@[.3,.59,.11]
def map_(im,r,lo=None,hi=None,mix=1.,g=1.): # gradient map: keeps every tone of the original, changes only the hue
    a=np.asarray(im).astype(float);m=a[...,3]>10;l=lum(a);q=l[m];lo=np.percentile(q,1) if lo is None else lo;hi=np.percentile(q,99) if hi is None else hi;t=np.clip((l-lo)/(hi-lo+1e-6),0,1)**g*5;i=np.clip(t.astype(int),0,4);f=(t-i)[...,None];R=P[r] if isinstance(r,str) else r;c=R[i]*(1-f)+R[i+1]*f;o=a.copy();o[...,:3]=c*mix+a[...,:3]*(1-mix);return Image.fromarray(o.clip(0,255).astype(np.uint8))
def over(a,b,x=0,y=0):a=a.copy();q=Image.new('RGBA',a.size);q.paste(b,(x,y));return Image.alpha_composite(a,q)
def sv(im,n,k='block/'):im.save(A_+k+n+'.png')
def webs(im,sd,n=3,al=150):
    a=np.asarray(im).astype(float).copy();rs=np.random.default_rng(sd)
    for _ in range(n):
        p=rs.uniform(0,16,2);t=rs.uniform(0,np.pi);k=int(rs.integers(6,13))
        for i in range(k):
            x,y=int(p[0]+np.cos(t)*i)%16,int(p[1]+np.sin(t)*i+1.6*np.sin(np.pi*i/k))%16;w=al/255*(1 if i%4 else .6);a[y,x,:3]=a[y,x,:3]*(1-w)+np.array([214,210,206])*w
    return Image.fromarray(a.astype(np.uint8))
def blocks():
    sv(webs(map_(L('slade_normal'),'stone'),3,1,90),'silkstone');sv(webs(map_(L('earth_loam'),'soil'),5,3,130),'webbed_soil');sv(map_(L('cloth_dry'),'silk'),'silk_block')
    sv(map_(L('brooding_brick'),'chitin'),'chitin_bricks');sv(map_(L('terracotta_bricks_cracked') if os.path.exists(S_+'blocks/terracotta_bricks_cracked.png') else L('brick_adobe'),'chitin',g=1.25),'cracked_chitin_bricks')
    sv(map_(L('jade_column'),'chitin'),'chitin_pillar');sv(map_(L('jade_carved'),'chitin'),'chitin_pillar_top')
    b=map_(L('brooding_brick_large'),'chitin',g=1.1);sv(map_(L('ore_slade_bones_1'),'bone',g=1.35),'skull_wall')
    q=np.asarray(L('ore_slade_bones_1')).astype(float);sat=q[...,0]-q[...,2]>22;st=np.asarray(map_(L('slade_brick'),'stone')).astype(float);bn=np.asarray(map_(L('ore_slade_bones_1'),'bone')).astype(float);o=np.where(sat[...,None],bn,st);sv(Image.fromarray(o.astype(np.uint8)),'skull_wall')
    w=np.asarray(L('glass_bronze_window_middle')).astype(float);y,x=np.mgrid[0:16,0:16];d=np.hypot(x-7.5,y-7.5);gl=P['green'][np.clip((5.4-d*.36+((x*7+y*5)%5==0)*.5),2,5).astype(int)];l=lum(w);fr=np.asarray(map_(L('glass_bronze_window_middle'),'stone')).astype(float);m=(l>np.median(l)-1)&(w[...,3]>0);o=np.dstack([np.where(m[...,None],gl,fr[...,:3]),np.full((16,16),255)]);sv(Image.fromarray(o.astype(np.uint8)),'venom_lamp')
    sv(map_(L('jade_plain'),'purple'),'venom_crystal');sv(L('brooding_brick_empowered'),'web_frame')
    rn=np.asarray(L('overlay_rune_7')).astype(float)
    for nm,r_ in(('altar_top','red'),('altar_top_spent','stone')):
        a=np.asarray(map_(L('slade_carved'),'chitin')).astype(float).copy();y,x=np.mgrid[0:16,0:16];d=np.hypot(x-7.5,y-7.5);m=((np.abs(d-5)<.62)|((d<5)&((x==y)|(x==15-y))&(d>1.5))|(d<1.2));a[m,:3]=P[r_][np.where(d<1.2,5,3+((x+y)%3==0))][m];sv(Image.fromarray(a.astype(np.uint8)),nm)
    a=over(map_(L('brooding_brick_large'),'chitin'),Image.new('RGBA',(16,16)));sv(a,'altar_side');sv(map_(L('packed_feathers_side'),'silk'),'cocoon')
    a=np.asarray(map_(L('packed_feathers_end'),'bone',g=.8)).astype(float).copy()
    for cx,cy in((4,4),(12,5),(5,12),(12,12)):
        y,x=np.mgrid[0:16,0:16];d=np.hypot(x-cx,y-cy);a[d<3.6,:3]=P['bone'][np.clip(4.6-d*.75+((cx-x)+(cy-y))*.2,1,5).astype(int)][d<3.6];a[d<1.3,:3]=P['red'][2]
    sv(Image.fromarray(a.astype(np.uint8)),'egg_sac')
    # living things
    so=map_(L('earth_loam'),'soil');sv(so,'web_dirt');top=map_(L('earth_loam_grass_top'),'mauve');sv(top,'web_grass_top');sd=np.asarray(L('earth_loam_grass')).astype(float);sv(over(so,map_(L('earth_loam_grass'),'mauve')),'web_grass_side')
    for n,lg,lv,lr in(('bonewood','bonetree','bonetree','red'),('gloamwood','gloamblossom','gloamblossom','purple')):
        a,b=L(f'log_{lg}_sides'),L(f'log_{lg}_inner')
        if n=='gloamwood':a,b=map_(a,'gloam'),map_(b,'gloam')
        sv(a,n+'_log');sv(b,n+'_log_top');sv(map_(L(f'leaves_{lv}'),lr,g=.9),n+'_leaves');sv(map_(L('device_workbench_bottom'),'bone' if n=='bonewood' else 'gloam',g=1.1),n+'_planks')
    sv(L('sapling_bonetree'),'bonewood_sapling');sv(map_(L('sapling_goldenwood'),'purple'),'gloamwood_sapling')
    g=lambda s:[f for f in sorted(os.listdir(S_+'blocks')) if f.startswith(s) and f.endswith('.png')]
    sv(map_(L('plant_dead_grass_4'),'mauve'),'gloom_grass');sv(map_(L('plant_dead_bush_3'),'gloam'),'thorn_bush');sv(map_(L('plant_dead_stalk_3'),'bone'),'bone_stalk')
    cr=lambda p:L(g(p)[-1][:-4]);sv(cr('crop_dimplecup'),'dimplecup');sv(cr('crop_plumphelmet'),'plumphelm');sv(map_(cr('crop_cavewheat'),'silk',mix=.7),'silk_reed');sv(map_(cr('crop_sweetpod'),'green'),'venom_pod');sv(map_(L('crop_pigtail_3'),'ember'),'ember_vine')
if __name__=='__main__':
    blocks();N='silkstone webbed_soil silk_block chitin_bricks cracked_chitin_bricks chitin_pillar chitin_pillar_top skull_wall venom_lamp venom_crystal web_frame altar_top altar_side cocoon egg_sac web_grass_top web_grass_side bonewood_log bonewood_log_top bonewood_leaves bonewood_planks gloamwood_log gloamwood_log_top gloamwood_leaves gloamwood_planks bonewood_sapling gloamwood_sapling gloom_grass thorn_bush bone_stalk dimplecup plumphelm silk_reed venom_pod ember_vine'.split();S=Image.new('RGB',(9*170,4*170),(110,130,140))
    for i,n in enumerate(N):
        q=Image.open(A_+'block/'+n+'.png').convert('RGBA');plant=i>=25
        w=Image.new('RGBA',(32,32));[w.paste(q,(a*16,b*16)) for a in(0,1) for b in(0,1)];q=(q if plant else w).resize((160,160),Image.NEAREST);S.paste(q,(i%9*170,i//9*170),q)
    S.save('/tmp/imp.png')
