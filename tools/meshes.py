import struct,json,os,subprocess,io
from lib import *;from centi import *;from centi import _seg,_cseg
import t3,custom as CU,more as MO
R='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
RU=dict(widow='Чёрная вдова',tarantula='Птицеед',stalker='Следящий',jumper='Скакун',weaver='Ткач',albino='Альбинос',spiderling='Паучонок',nightmare='Кошмар',colossus='Колосс',broodmother='Матка',**CU.RU,**MO.RU);RU.update(colossus='Громила')
EN=dict(widow='Black Widow',tarantula='Tarantula',stalker='Stalker',jumper='Jumper',weaver='Weaver',albino='Albino',spiderling='Spiderling',nightmare='Nightmare',colossus='Colossus',broodmother='Broodmother',reaper='Reaper',bellymaw='Bellymaw',spine='Spine Crawler',pustule='Pustule',thousand='Thousand Eyes',boneking='Bone King',twin='Twinhead',abyss='Abyss Weaver',hive='The Hive',**MO.EN);EN.update(colossus='Brute')
import real as RE;RU.update(RE.RU);EN.update(RE.EN)
LAST=[None];import eng;_r=eng.View.render
def _rr(s,*a,**k):LAST[0]=s;return _r(s,*a,**k)
eng.View.render=_rr
class O:
    def __init__(s):s.b=io.BytesIO()
    def f(s,*v):s.b.write(struct.pack('>%df'%len(v),*map(float,v)))
    def i(s,*v):s.b.write(struct.pack('>%di'%len(v),*map(int,v)))
    def s_(s,t):t=t.encode();s.i(len(t));s.b.write(t)
def part(o,g):
    o.s_(g.name);o.f(*g.pivot);fr=getattr(g,'fr',None);o.i(fr is not None)
    if fr is not None:o.f(*fr.ravel())
    o.f(*getattr(g,'dir',(0,0,0)),getattr(g,'open',0),getattr(g,'em',0));n=len(g.V);o.i(n)
    N=np.clip(np.round(unit(g.N)*127),-127,127).astype(np.int8);o.b.write(g.V.astype('>f4').tobytes());o.b.write(N.tobytes());o.b.write(g.U.astype('>f4').tobytes());o.b.write(np.clip(g.C*255,0,255).astype(np.uint8).tobytes());o.i(len(g.Q));o.b.write(np.asarray(g.Q).astype('>i4').tobytes())
lang_r={};lang_e=dict(lang_r)
import sys
for n in (sys.argv[1].split(',') if len(sys.argv)>1 else SP):
    b=build(n);p=b['p'];o=O();o.i(0x414D5348);o.f(p['h'],SCALE[n],p['ceph'][2],p['abdy']);o.i(len(p['legs']));arms=p.get('arms',())
    for i,L in enumerate(p['legs']):o.f(*b['att'][i],*L,np.radians(p['ang'][i]),p['reach'][i]);o.i(i in arms)
    o.f(*p.get('armrest',(0,0,0)),*p.get('armd',(0,-.8,.6)));o.i(3);qs=[]
    for l in range(3):
        bl=build(n,l);P=bl['parts']+([RE.seg(p['chain'],n)(k,l) for k in range(13)] if p.get('chain') else [_seg(k,l) for k in range(13)] if n=='spine' else [_cseg(k,l) for k in range(13)] if n=='centipede' else []);o.i(len(P));[part(o,g) for g in P];qs.append(sum(len(g.Q) for g in P))
    open(R+f'mesh/{n}.amsh','wb').write(o.b.getvalue());tx_=X(n)[0].copy()
    if n=='voidmother':Image.fromarray(tx_[...,:3]).save(R+f'textures/entity/{n}.png')
    else:
        ks=2.4 if n=='thousand' else 1.7 if n in('nightmare','broodmother','boneking','twin','abyss','hive','spine','bellymaw','reaper','leviathan','sleeper','voidmother','skullback','crystal','emperor') else 1.3 if n in MO.SCL else 1.;e_=tx_[512:768,768:896,:3].astype(float);tx_[512:768,768:896,:3]=np.clip(e_*ks,0,255);T=Image.fromarray(tx_);a=T.getchannel('A').point(lambda v:255 if v>90 else 0);T.putalpha(a);T.quantize(256,method=Image.Quantize.FASTOCTREE,dither=Image.Dither.FLOYDSTEINBERG).save(R+f'textures/entity/{n}.png',optimize=False)
    im=t3.studio(n,256,256,zoom=.80 if n=='voidmother' else .9 if n in('sleeper','abyss','thousand') else 1.05);A=np.asarray(im).astype(float);al=cv2.resize((LAST[0].z>0).astype(np.float32)*255,(256,256),interpolation=cv2.INTER_AREA);ic=np.dstack([np.clip(A*1.35,0,255),al]).astype(np.uint8);Image.fromarray(ic).resize((64,64),Image.LANCZOS).save(R+f'textures/item/{n}_spawn_egg.png')
    json.dump({'model':{'type':'minecraft:model','model':f'arachnophobia_nightmare:item/{n}_spawn_egg'}},open(R+f'items/{n}_spawn_egg.json','w'));json.dump({'parent':'minecraft:item/generated','textures':{'layer0':f'arachnophobia_nightmare:item/{n}_spawn_egg'}},open(R+f'models/item/{n}_spawn_egg.json','w'))
    for L,D_,w in((lang_r,RU,'Яйцо призыва: '),(lang_e,EN,'Spawn Egg: ')):L[f'entity.arachnophobia_nightmare.{n}']=D_[n];L[f'item.arachnophobia_nightmare.{n}_spawn_egg']=w+D_[n]
    print(n,os.path.getsize(R+f'mesh/{n}.amsh')//1024,os.path.getsize(R+f'textures/entity/{n}.png')//1024)
