import struct,json,os,subprocess,io
from lib import *;from centi import *;from centi import _seg,_cseg
import t3,custom as CU,more as MO
R='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
RU=dict(widow='Чёрная вдова',tarantula='Птицеед',stalker='Следящий',jumper='Скакун',weaver='Ткач',albino='Альбинос',spiderling='Паучонок',nightmare='Кошмар',colossus='Колосс',broodmother='Матка',**CU.RU,**MO.RU);RU.update(colossus='Громила')
EN=dict(widow='Black Widow',tarantula='Tarantula',stalker='Stalker',jumper='Jumper',weaver='Weaver',albino='Albino',spiderling='Spiderling',nightmare='Nightmare',colossus='Colossus',broodmother='Broodmother',reaper='Reaper',bellymaw='Bellymaw',spine='Spine Crawler',pustule='Pustule',thousand='Thousand Eyes',boneking='Bone King',twin='Twinhead',abyss='Abyss Weaver',hive='The Hive',**MO.EN);EN.update(colossus='Brute')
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
for n in SP:
    b=build(n);p=b['p'];o=O();o.i(0x414D5348);o.f(p['h'],SCALE[n],p['ceph'][2],p['abdy']);o.i(len(p['legs']));arms=p.get('arms',())
    for i,L in enumerate(p['legs']):o.f(*b['att'][i],*L,np.radians(p['ang'][i]),p['reach'][i]);o.i(i in arms)
    o.f(*p.get('armrest',(0,0,0)),*p.get('armd',(0,-.8,.6)));o.i(3);qs=[]
    for l in range(3):
        bl=build(n,l);P=bl['parts']+([_seg(k,l) for k in range(13)] if n=='spine' else [_cseg(k,l) for k in range(13)] if n=='centipede' else []);o.i(len(P));[part(o,g) for g in P];qs.append(sum(len(g.Q) for g in P))
    open(R+f'mesh/{n}.amsh','wb').write(o.b.getvalue());tx_=X(n)[0].copy();ks=2.4 if n=='thousand' else 1.7 if n in('nightmare','broodmother','boneking','twin','abyss','hive','spine','bellymaw','reaper','leviathan','sleeper','voidmother','skullback','crystal','emperor') else 1.3 if n in MO.SCL else 1.;e_=tx_[512:768,768:896,:3].astype(float);tx_[512:768,768:896,:3]=np.clip(e_*ks,0,255);T=Image.fromarray(tx_);a=T.getchannel('A').point(lambda v:255 if v>90 else 0);T.putalpha(a);T.quantize(256,method=Image.Quantize.FASTOCTREE,dither=Image.Dither.FLOYDSTEINBERG).save(R+f'textures/entity/{n}.png',optimize=False)
    im=t3.studio(n,256,256,zoom=.62 if n=='voidmother' else .9 if n in('sleeper','abyss','thousand') else 1.05);A=np.asarray(im).astype(float);al=cv2.resize((LAST[0].z>0).astype(np.float32)*255,(256,256),interpolation=cv2.INTER_AREA);ic=np.dstack([np.clip(A*1.35,0,255),al]).astype(np.uint8);Image.fromarray(ic).resize((64,64),Image.LANCZOS).save(R+f'textures/item/{n}_spawn_egg.png')
    json.dump({'model':{'type':'minecraft:model','model':f'arachnophobia_nightmare:item/{n}_spawn_egg'}},open(R+f'items/{n}_spawn_egg.json','w'));json.dump({'parent':'minecraft:item/generated','textures':{'layer0':f'arachnophobia_nightmare:item/{n}_spawn_egg'}},open(R+f'models/item/{n}_spawn_egg.json','w'))
    for L,D_,w in((lang_r,RU,'Яйцо призыва: '),(lang_e,EN,'Spawn Egg: ')):L[f'entity.arachnophobia_nightmare.{n}']=D_[n];L[f'item.arachnophobia_nightmare.{n}_spawn_egg']=w+D_[n]
    print(n,os.path.getsize(R+f'mesh/{n}.amsh')//1024,os.path.getsize(R+f'textures/entity/{n}.png')//1024)
# sounds
src=open('snd3.py').read();src=src[:src.index("for i,f in enumerate((39")]+src[src.index("def whoosh"):src.index("for i,f in enumerate((39")]*0;ns={};exec(src,ns);nm,bp,lp,nz,tt,hiss,growl,shriek,squelch,tap,SR=[ns[k] for k in('nm','bp','lp','nz','tt','hiss','growl','shriek','squelch','tap','SR')]
def wr(n,x):
    from scipy.io import wavfile
    x=np.concatenate([x,np.zeros(int(.05*SR))]);k=min(len(x),int(.02*SR));x[-k:]*=np.linspace(1,0,k);wavfile.write('/tmp/x.wav',SR,(nm(x)*.85*32767).astype(np.int16));subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/x.wav','-ac','1','-c:a','libvorbis','-q:a','4',R+f'sounds/{n}.ogg'],check=True)
def seq(d,L):
    o=np.zeros(int(d*SR))
    for t,x,g in L:i=int(t*SR);x=x[:len(o)-i];o[i:i+len(x)]+=x*g
    return o
r=np.random.default_rng(1);J={}
R2=np.random.default_rng(8)
def whisper(d):
    t=tt(d);o=np.zeros(len(t))
    for k in range(4):
        e=np.clip(np.sin(2*np.pi*R2.uniform(2.2,4.5)*t+R2.uniform(0,6))+.2,0,1)**1.5*np.clip(np.sin(np.pi*t/d),0,1);o+=bp(nz(d),R2.uniform(900,2200),R2.uniform(3500,7000))*e
    return nm(o)
wr('whisper1',whisper(2.2));wr('whisper2',whisper(3.0));wr('splat',seq(.5,[(0,squelch(),1.),(.05,squelch(),.6)]))
wr('scare',np.tanh(1.8*seq(1.4,[(0,shriek(1.3),1.),(0,ns['boom'](1.2,85),1.),(0,hiss(1.0),.7),(.03,growl(1.2,90),.8)]))) 
def loop(n,d,f):
    x=f(d+2.);k=int(2*SR);w=np.linspace(0,1,k);x[:k]=x[:k]*w+x[-k:]*(1-w);x=x[:-k];from scipy.io import wavfile;wavfile.write('/tmp/x.wav',SR,(nm(x)*.6*32767).astype(np.int16));subprocess.run(['ffmpeg','-y','-loglevel','error','-i','/tmp/x.wav','-ac','1','-c:a','libvorbis','-q:a','3',R+f'sounds/{n}.ogg'],check=True)
def amb(d,notes,g):
    t=tt(d);o=np.zeros(len(t))
    for i,f in enumerate((41,55,61.7,82.4)):o+=np.sin(2*np.pi*f*t+2.2*np.sin(2*np.pi*t*(i+1)/d*3))*(.5+.5*np.sin(2*np.pi*t*(i+2)/d))/(1+i*.4)
    o=nm(o)*.7+nm(bp(nz(d),70,420)*(1+.6*np.sin(2*np.pi*t*4/d)))*.22
    for k in range(notes):
        i=int(R2.uniform(0,d-6)*SR);L=int(5.5*SR);tq=np.arange(L)/SR;f=R2.choice([311.1,329.6,466.2,622.3,155.6,164.8]);q=np.sin(2*np.pi*f*tq*(1+.0015*np.sin(tq*5)))*np.exp(-tq*.9)*np.minimum(1,tq*3)+.4*np.sin(2*np.pi*f*2.76*tq)*np.exp(-tq*2.2);o[i:i+L]+=q[:len(o[i:i+L])]*g
    for k in range(int(d/9)):
        i=int(R2.uniform(0,d-2)*SR)
        for j in range(9):q=tap(R2.uniform(2200,4200));a=i+int(j*.075*SR);o[a:a+len(q)]+=q[:len(o[a:a+len(q)])]*.05*(1-j/12)
    return o
loop('menu',64.,lambda d:amb(d,16,.16));loop('cave',40.,lambda d:amb(d,3,.05))
for k in range(3):
    wr(f'ambient{k+1}',seq(1.5,[(0,hiss(.7+.2*k),.6)]+[(.2+.06*j+r.uniform(0,.04),tap(3200),.35) for j in range(14)]));wr(f'step{k+1}',seq(.25,[(0,tap(1700),.8),(.05+.02*k,tap(2400),.5),(.11,tap(2000),.4)]));wr(f'hurt{k+1}',seq(.6,[(0,squelch(),.8),(0,shriek(.4),.5)]))
wr('death',seq(1.8,[(0,shriek(1.0),.7),(.2,squelch(),.6),(.5,hiss(1.0),.4)]+[(.7+.08*j,tap(3000),.4) for j in range(9)]));wr('attack',seq(.6,[(0,hiss(.45),.7),(.12,squelch(),.8)]));wr('boss_roar',seq(3.,[(0,growl(2.8,42),1.),(.2,shriek(2.),.35)]));wr('burst',seq(1.2,[(0,ns['boom'](1.1,95),1.)]+[(.04*j,squelch(),.5) for j in range(14)]))
for e,f in(('ambient',['ambient1','ambient2','ambient3']),('step',['step1','step2','step3']),('hurt',['hurt1','hurt2','hurt3']),('death',['death']),('attack',['attack']),('boss_roar',['boss_roar']),('burst',['burst']),('splat',['splat']),('whisper',['whisper1','whisper2']),('scare',['scare']),('menu',['menu']),('cave',['cave'])):
    J[e]={'subtitle':f'subtitles.arachnophobia_nightmare.{e}','sounds':[({'name':f'arachnophobia_nightmare:{x}','stream':True} if x in('menu','cave') else f'arachnophobia_nightmare:{x}') for x in f]}
S_={'ambient':('Паук шипит','Spider hisses'),'step':('Стучат лапы','Legs skitter'),'hurt':('Паук ранен','Spider hurts'),'death':('Паук умирает','Spider dies'),'attack':('Паук кусает','Spider bites'),'boss_roar':('Рык босса','Boss roars'),'burst':('Лопается нарыв','Pustule bursts'),'splat':('Шлепок','Splat'),'whisper':('Шёпот','Whispering'),'scare':('Визг','Shriek'),'menu':('Гул пещеры','Cave hum'),'cave':('Гул пещеры','Cave hum')}
for e,(a,b_) in S_.items():lang_r[f'subtitles.arachnophobia_nightmare.{e}']=a;lang_e[f'subtitles.arachnophobia_nightmare.{e}']=b_
exec(open('lang_more.py').read())
json.dump(J,open(R+'sounds.json','w'),indent=1);json.dump(lang_r,open(R+'lang/ru_ru.json','w',encoding='utf8'),ensure_ascii=False,indent=1);json.dump(lang_e,open(R+'lang/en_us.json','w'),indent=1)
