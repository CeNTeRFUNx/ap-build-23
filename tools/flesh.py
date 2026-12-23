"""The skin of the Rot: a mask of threads and pustules over any model, its stalks, and the heart it grows in the dark."""
import json,os,numpy as np
from PIL import Image
RS='/home/claude/work/mod/src/main/resources/';M='arachnophobia_nightmare';A=RS+f'assets/{M}/';D=RS+f'data/{M}/'
H=lambda s:np.array([[int(x[i:i+2],16) for i in(0,2,4)] for x in s.split()],float)
def J(p,o):os.makedirs(os.path.dirname(p),exist_ok=True);json.dump(o,open(p,'w'),ensure_ascii=False,separators=(',',':'))
def noise(n,c,r):
    g=r.uniform(size=(c,c));i=np.arange(n)*c/n;a=np.floor(i).astype(int);f=i-a;f=f*f*(3-2*f);b=(a+1)%c;X,Y=np.meshgrid(np.arange(n),np.arange(n));return (g[a[Y],a[X]]*(1-f[X])+g[a[Y],b[X]]*f[X])*(1-f[Y])+(g[b[Y],a[X]]*(1-f[X])+g[b[Y],b[X]]*f[X])*f[Y]
def skin(n,seed,thr=.60):
    r=np.random.default_rng(seed);a=noise(n,n//8,r)*.55+noise(n,n//4,r)*.45;v=np.abs(noise(n,n//10,r)-.5);G=H('2a331a 46552a 6a7c3c 90a250 b8c676 dce4a6');F=H('4a1420 7c2430 b04444 dc7a60 f4b48c');o=np.zeros((n,n,4),np.uint8)
    m=a>thr;f=np.clip(((a-thr)*26+r.normal(size=(n,n))*.7+1).astype(int),0,5);o[m,:3]=G[f[m]];o[m,3]=255
    th=(v<.022)&~m;o[th,:3]=G[(r.integers(2,5,size=(n,n)))[th]];o[th,3]=255
    for _ in range(n*n//230):
        x,y=r.integers(1,n-3,size=2)
        if m[y,x]:o[y:y+2,x:x+2,:3]=F[[[3,2],[2,1]]];o[y,x,:3]=F[4];o[y:y+2,x:x+2,3]=255
    return o
Image.fromarray(skin(128,7)).save(A+'textures/entity/fauna/sick_skin.png');Image.fromarray(skin(128,11,.585)).resize((256,256),0).save(A+'textures/entity/sick_shell.png')
r=np.random.default_rng(3);s=np.zeros((16,32,4),np.uint8);G=H('4a5a30 6e8444 98ac60 c0cc84 e0e6b0');F=H('7c2430 b04444 dc7a60 f4b48c')
s[:,:8,:3]=G[np.clip(r.integers(1,4,size=(16,8)),0,4)];s[:,:8,3]=255;s[:,8:,:3]=G[np.clip(r.integers(2,5,size=(16,24)),0,4)];s[:,8:,3]=255
for _ in range(16):x,y=r.integers(8,31),r.integers(0,15);s[y,x,:3]=F[r.integers(1,4)]
Image.fromarray(s).save(A+'textures/entity/fauna/sick_stalk.png')
# the heart: veins over wet muscle, a beat in four frames
n=16;r=np.random.default_rng(5);R=H('24080e 48101a 741c26 a43234 cc5648 ec8c6c');a=noise(n,4,r)*.6+noise(n,8,r)*.4;v=np.abs(noise(n,4,r)-.5);fr=[]
for k in range(8):
    b=.5+.5*np.sin(k/8*2*np.pi);f=np.clip(a*4.4+b*.8+.3,0,5);c=R[np.round(f).astype(int)];c[v<.05]=H('7c8a3c')[0]*(.8+.4*b);c[v<.02]=H('c2cc70')[0]*(.7+.3*b);fr.append(c)
Image.fromarray(np.vstack(fr).clip(0,255).astype(np.uint8)).save(A+'textures/block/rot_heart.png');J(A+'textures/block/rot_heart.png.mcmeta',{'animation':{'frametime':4,'interpolate':True}})
T=f'{M}:block/rot_heart';el=lambda a,b,rt=None:{'from':a,'to':b,'faces':{d:{'texture':'#t','uv':[0,0,16,16] if b[0]-a[0]>9 else [2,2,10,10]} for d in('north','south','east','west','up','down')},**({'rotation':rt} if rt else {})}
J(A+'models/block/rot_heart.json',{'parent':'minecraft:block/block','textures':{'t':T,'particle':T},'elements':[el([2,0,2],[14,12,14]),el([4,11,4],[9,16,9]),el([9,11,7],[12,14.6,11]),el([0,0,4],[16,5,12]),el([4,0,0],[12,5,16])]})
J(A+'blockstates/rot_heart.json',{'variants':{'':[{'model':T,**({'y':y} if y else {})} for y in(0,90,180,270)]}});J(A+'items/rot_heart.json',{'model':{'type':'minecraft:model','model':T}})
J(D+'loot_table/blocks/rot_heart.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'{M}:ichor','functions':[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':3}}]}]}]})
for f,L in(('ru_ru',{f'block.{M}.rot_heart':'Сердце Гнили',f'effect.{M}.rot':'Гниль'}),('en_us',{f'block.{M}.rot_heart':'Heart of Rot',f'effect.{M}.rot':'The Rot'})):
    p=A+f'lang/{f}.json';o=json.load(open(p,encoding='utf8'));o.update(L);json.dump(o,open(p,'w',encoding='utf8'),ensure_ascii=False,indent=1)
i=np.zeros((18,18,4),np.uint8);i[1:17,1:17]=np.dstack([c.clip(0,255),np.full((16,16),255)]).astype(np.uint8);yy,xx=np.mgrid[0:18,0:18];i[np.hypot(xx-8.5,yy-8.5)>7.6]=0;os.makedirs(A+'textures/mob_effect',exist_ok=True);Image.fromarray(i).save(A+'textures/mob_effect/rot.png')
# where it grows
cf=lambda k,o:J(D+f'worldgen/configured_feature/{k}.json',o);cf('rot_heart',{'type':'minecraft:simple_block','config':{'to_place':{'type':'minecraft:simple_state_provider','state':{'Name':f'{M}:rot_heart'}}}})
J(D+'worldgen/placed_feature/rot_heart.json',{'feature':f'{M}:rot_heart','placement':[{'type':'minecraft:rarity_filter','chance':9},{'type':'minecraft:in_square'},{'type':'minecraft:height_range','height':{'type':'minecraft:uniform','min_inclusive':{'above_bottom':8},'max_inclusive':{'absolute':46}}},{'type':'minecraft:environment_scan','direction_of_search':'down','target_condition':{'type':'minecraft:solid'},'allowed_search_condition':{'type':'minecraft:matching_blocks','blocks':['minecraft:air','minecraft:cave_air']},'max_steps':12},{'type':'minecraft:random_offset','xz_spread':0,'y_spread':1},{'type':'minecraft:biome'}]})
print('the Rot is ready')
