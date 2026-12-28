"""1.5: voices, steps, blows and air from real CC0 recordings (OpenGameArt mirrors), layered, pitched and placed in a room. Synthesis stays only for music."""
import numpy as np,subprocess,glob,os,re,sys,zlib
from scipy.signal import butter,sosfilt,fftconvolve,resample_poly
C='/home/claude/ref/cc0/';O='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/sounds/';BK='/home/claude/work/snd/old/';SR=44100
_f={};_l={};USED=set()
def find(p):
    if p not in _f:
        k=lambda s:[int(t) if t.isdigit() else t.lower() for t in re.split(r'(\d+)',s)]
        q=p if '**' in p else p.replace('/','/**/',1);L=[f for d in glob.glob(C+'r*/') for f in glob.glob(d+q,recursive=True)];L=[f for f in L if f.lower().endswith(('.wav','.ogg','.flac','.mp3'))];b={}
        for f in sorted(L,key=k):b.setdefault(os.path.basename(f).split('.')[0]+'.'+'.'.join(os.path.basename(f).split('.')[1:-1]),f)
        _f[p]=list(b.values());assert _f[p],p
    return _f[p]
def load(f):
    if f not in _l:
        r=subprocess.run(['ffmpeg','-v','error','-i',f,'-f','f32le','-ac','1','-ar',str(SR),'-'],capture_output=True).stdout;a=np.frombuffer(r,np.float32).astype(float);e=np.abs(a);t=e.max()*.02 if len(a) else 0;w=np.flatnonzero(e>t);a=a[w[0]:w[-1]+1] if len(w) else a;_l[f]=a/(np.abs(a).max()+1e-9);USED.add(f[len(C):].split('/')[1])
    return _l[f]
def pit(a,k): # like a slower or faster tape
    n=max(8,int(len(a)/k));return np.interp(np.linspace(0,len(a)-1,n),np.arange(len(a)),a)
def filt(a,hp=0,lp=0):
    if hp:a=sosfilt(butter(2,hp,'hp',fs=SR,output='sos'),a)
    if lp:a=sosfilt(butter(2,min(lp,20000),'lp',fs=SR,output='sos'),a)
    return a
def fade(a,i=.003,o=.03):
    n,m=min(len(a),int(i*SR)),min(len(a),int(o*SR));a=a.copy();a[:n]*=np.linspace(0,1,n);a[len(a)-m:]*=np.linspace(1,0,m)**1.5;return a
def room(a,s,mix,dark=3500,seed=1):
    if mix<=0:return a
    r=np.random.default_rng(seed);n=int(s*SR);ir=r.normal(size=n)*np.exp(-np.arange(n)/SR*6.9/s);ir=filt(ir,120,dark);ir[:int(.012*SR)]=0;ir/=np.sqrt((ir**2).sum());w=fftconvolve(a,ir);d=np.concatenate([a,np.zeros(len(w)-len(a))]);return d+w*mix*np.sqrt((a**2).sum()/((w**2).sum()+1e-9))
def L(p,i=0,k=1.,g=1.,at=0.,hp=0,lp=0,cut=None,off=0.):
    F=find(p);a=load(F[i%len(F)]);a=a[int(off*SR):]
    if cut:a=a[:int(cut*k*SR)]
    return dict(a=fade(filt(pit(a,k),hp,lp)),g=g,at=at)
def raw(a,g=1.,at=0.):return dict(a=a,g=g,at=at)
def mix(*l,rev=0.,size=.8,drive=0.,dark=3500,dur=None):
    n=max(int(q['at']*SR)+len(q['a']) for q in l);o=np.zeros(n)
    for q in l:b=int(q['at']*SR);o[b:b+len(q['a'])]+=q['a']*q['g']/(np.sqrt((q['a']**2).mean())*8+.1)
    if drive:o=np.tanh(o/(np.abs(o).max()+1e-9)*(1+drive*4))
    o=room(o,size,rev,dark)
    if dur:o=fade(o[:int(dur*SR)],0,.12)
    return o
def skit(n,rate=28,k=1.,seed=0,src='bones-rattle/*',jit=.35,swell=True,lp=0): # many hard little feet
    r=np.random.default_rng(seed);T=0;l=[];F=find(src)
    for i in range(n):l.append(dict(a=fade(filt(pit(load(F[r.integers(len(F))]),k*r.uniform(.8,1.25)),150,lp)),g=(np.sin(np.pi*(i+.5)/n)**.6 if swell else 1)*r.uniform(.5,1),at=T));T+=1/rate*r.uniform(1-jit,1+jit)
    return raw(mix(*l))
def loud(a):
    n=int(.05*SR);k=max(1,len(a)//n);e=[np.sqrt((a[i*n:(i+1)*n]**2).mean()) for i in range(k)];return np.percentile(e,92)+1e-6
def save(n,a,target=None):
    a=fade(filt(a,28),.002,.04);old=BK+n+'.ogg'
    if target is None and os.path.exists(old):
        r=subprocess.run(['ffmpeg','-v','error','-i',old,'-f','f32le','-ac','1','-ar',str(SR),'-'],capture_output=True).stdout;target=loud(np.frombuffer(r,np.float32).astype(float))
    a=a*(target or .16)/loud(a);p=np.abs(a).max()
    if p>.96:a=np.tanh(a/p*1.6)/np.tanh(1.6)*.96 if p>1.6 else a*.96/p
    subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ac','1','-ar',str(SR),'-i','-','-c:a','libvorbis','-q:a','4',O+n+'.ogg'],input=a.astype(np.float32).tobytes(),check=True)
INS='insect-sounds/*';BUG='80-cc0-creature-sfx/**/bug*';G16='16-monster-growls/**/monster*';BST='monster-or-beast-sounds/**/Beast Growl*';YUK='monster-or-beast-sounds/**/Yucky*';MV1='monster-sound-pack-volume-1/**/*onster*';ME='monster-sound-effects-pack/**/monster*';M2='monster-sound-effects-2/**/monster*';BEAR='bear-growls/*';DEM='monster-or-beast-sounds/**/Demon Growl*';CALL='monster-or-beast-sounds/**/Demon Call.*';SIL='silent-beast-growls4/*';SNL='monster-snarls/*';MOAN='ghost-monster-voice-moaning-growling/*Moan*';GV='ghost-voice-pack/**/output*';PEST='small-pest-aliencreature/**/';SCR='insect-or-alien-scream*/*';WET='8-wet-squish-slurp-impacts/**/*';WB='fleshy-bone-breaksnap-sfx/**/*';DB='deep-bone-crackbreak-sfx/**/*';CR='5-break-crunch-impacts/**/*';SW='swish-bamboo-stick-weapon-swhoshes/**/swosh*';MET='33-metal-clang-sounds-cast-iron-pans/**/*';DUL='27-metal-audio-samples-sfx/**/dull*';GRIT='27-metal-audio-samples-sfx/**/metal_grit*';SLM='40-cc0-water-splash-slime-sfx/**/slime*';HB='horror-hit-soundpack-1/**/Bassy*';HV='horror-hit-soundpack-1/**/Very*';HH='horror-hit-soundpack-1/**/High*';HM='horror-hit-soundpack-1/**/Mid*';WD='35-wooden-crackshitsdestructions/**/crack*';IW='35-wooden-crackshitsdestructions/**/impact*';ZB='zombies-sound-pack/**/zombie*';ANI='animal-or-beast-sounds/**/Growl*';BAT='bat-screeches/*';IMP='impact/*';DIE='monster-or-beast-sounds/**/Dieing Beast*';SWD='20-sword-sound-effects-attacks-and-clashes/**/sword.*';CLA='20-sword-sound-effects-attacks-and-clashes/**/sword_clash*'
R={}
def ev(n):
    def d(f):R[n]=f;return f
    return d
# ---- spiders, by size
R.update(
 small_idle=lambda i:mix(L(INS,i,1.35),L(BUG,i,1.3,.5,.04),skit(9,38,1.9,i)|dict(g=.35),rev=.10,size=.4),
 small_hurt=lambda i:mix(L(SCR,i,1.9+.15*i,1,cut=.45),L(SLM,i*3,1.4,.4),rev=.08,size=.3),
 small_death=lambda i:mix(L(PEST+'death*',i,1.45),L(WET,6+i,1.5,.6,.10),skit(12,30,1.8,i,swell=False)|dict(g=.4,at=.2),rev=.10,size=.4),
 small_attack=lambda i:mix(L(INS,i+2,1.7,1,cut=.25),L('crunchy-bite/*',0,1.5-.12*i,.8,.06)),
 large_idle=lambda i:mix(L(G16,(12,5,7,10)[i%4],.78),L(INS,i,.62,.45,.05),skit(10,20,1.05,i)|dict(g=.35,at=.12),rev=.16,size=.7),
 large_hurt=lambda i:mix(L(YUK,i+2,.86),L(WB,i,1.1,.5),rev=.10,size=.5),
 large_death=lambda i:mix(L(DIE,0,.72-.08*i),L(DB,i+3,.8,.7,.35),skit(22,24,.95,i,swell=False)|dict(g=.5,at=.5),L(WET,4,.8,.5,1.1),rev=.18,size=.9),
 large_attack=lambda i:mix(L(MV1,(0,2,10)[i%3],.85),L(CR,i,1.15,.7,.05),L(SW,i,.9,.4)),
 haunt_idle=lambda i:mix(L(MOAN,i,.72,1,cut=2.6),L(SCR,1,.42,.35,.2),L(GV,i*3,.6,.3,.0,cut=2.6),rev=.55,size=2.2,dark=2600,dur=4),
 haunt_hurt=lambda i:mix(L(SCR,i,.78,1,cut=.7),L(GV,i,1.2,.4,cut=.6),rev=.35,size=1.2,dur=1.3),
 haunt_attack=lambda i:mix(L(SCR,i,.9),L(HH,i*3,1.6,.35,cut=.7),L(SW,30+i,.8,.5),rev=.25,size=1),
 haunt_death=lambda i:mix(L(MOAN,2+i,.55),L(SCR,1,.5,.8,.1),L(HM,i,.8,.3,.3,cut=3),rev=.6,size=2.6,dark=2400,dur=5),
 long_idle=lambda i:mix(skit(30+i*6,30+i*4,1.15-.12*i,i),L(INS,i+1,.55,.45,.2),L(GRIT,i,.8,.12),rev=.14,size=.6),
 long_hurt=lambda i:mix(L(SCR,i,1.15,1,cut=.5),L(DB,i,1.25,.6),skit(9,34,1.3,i+7)|dict(g=.5)),
 long_death=lambda i:mix(L(PEST+'death2*',0,.62),L(CR,4,.8,.6,.2),skit(60,34,1,3,swell=False)|dict(g=.7,at=.3),rev=.18,size=.9),
 wing_hurt=lambda i:mix(L(PEST+'pain*',i,1.5),L(INS,i,1.9,.6)),wing_death=lambda i:mix(L(PEST+'death1*',0,1.2),L('dragon-flap-0/*',0,1.5,.5,.1),L(WET,2,1.2,.5,1.2),rev=.12),
 boss_idle=lambda i:mix(L(BST,i+2,.58),L(SIL,i,.6,.6,.1),L(INS,i,.4,.3,.4),rev=.38,size=1.8,dark=2600,dur=4.6),
 boss_hurt=lambda i:mix(L(MV1,i,.55),L(YUK,i,.6,.8),L(DB,i,.75,.6),rev=.28,size=1.4,dur=1.7),
 boss_death=lambda i:mix(L(DEM,0,.62+.1*i),L(DIE,0,.5,.8,.3),L(HV,i,.9,.8,1.6),L('cave-in/*',0,.8,.6,2.4),skit(50,16,.7,i,swell=False)|dict(g=.4,at=1.4),rev=.45,size=3,dark=2600,dur=8),
 bite=lambda i:mix(L('crunchy-bite/*',0,1-.1*i),L(SLM,i*2,1.2,.6),L(DB,i,1.5,.3,cut=.2)),
 burst=lambda i:mix(L(WET,i*4,.8),L(SLM,i+4,.6,.6,.05),L('80-cc0-creature-sfx/**/burble*',i,.9,.4,.2),L(HB,i,1.6,.4,cut=.8),rev=.12),
 splat=lambda i:mix(L(WET,i,1.1),L(SLM,i*2,1,.4)),egg_hatch=lambda i:mix(L(WD,i,1.9,.7,cut=.5),L(SLM,i+7,1.1,.8,.18),L(INS,i,1.9,.5,.4)),
 web_shoot=lambda i:mix(L(SW,(4,14)[i%2],1.2),L(SLM,i+9,1.5,.6),hp:=raw(np.zeros(10))),
 slam=lambda i:mix(L(HV,i,1.15,1,cut=2.4),L('cave-in/*',0,1.1,.7,.03,cut=2.2),L(IMP+'Stone*',0,.6,1.2),L(IW,i*5,.7,.5,.02),rev=.3,size=1.8,dark=2600,dur=2.9),
 step_small=lambda i:mix(L('bones-rattle/*',i,1.8),L('bones-rattle/*',i+3,2.1,.5,.03)),
 step_large=lambda i:mix(L('bones-rattle/*',i,.95),L('different-steps-on-wood-stone-leaves-gravel-and-mud/**/*',i,1.1,.5,cut=.2),L('bones-rattle/*',i+4,1.2,.4,.045)),
 step_colossal=lambda i:mix(L(HV,i,1.6,1,cut=.9),L(IMP+'Stone*',0,.5,1),L(CR,i,.55,.5,.03),L('cave-in/*',0,1.4,.25,.05,cut=.7),rev=.25,size=1.2,dark=2200,dur=1.3))
# ---- roars: a low body, a throat, something shrill on top; no two alike
RO=dict(abyss=(CALL,0,.62,SIL,0,.7,GV,3,.5),antqueen=(SNL,0,.8,G16,8,.7,INS,2,.7),boneking=(DEM,0,.7,ZB,16,.55,DB,3,.6),broodmother=(BST,4,.6,SNL,1,.8,SCR,1,.6),chitinknight=(BEAR,0,.6,ZB,5,.6,CLA,3,.6),cinderbull=(ANI,0,.62,BEAR,1,.55,'fire-crackling/*',0,.8),colossus=(BST,3,.45,DEM,0,.6,'cave-in/*',0,.8),emperor=(BST,2,.62,G16,10,.6,GRIT,1,.7),gravewarden=(MOAN,3,.6,BST,5,.7,WD,2,.6),hive=(CALL,0,.9,INS,0,.5,INS,3,.9),leviathan=(ANI,1,.5,CALL,0,.75,'10-slimewater-monsterwater/**/*',2,.6),mantisdragon=('cc0-deep-monster-roar/*',0,.9,SNL,2,.9,SCR,1,.8),mawking=(YUK,5,.5,SNL,3,.7,WET,4,.6),mirequeen=(BST,1,.7,'80-cc0-creature-sfx/**/burble*',0,.5,SCR,0,.7),puppeteer=(GV,8,.7,MOAN,1,.7,'100-cc0-metal-and-wood-sfx/**/metal_spring*',0,.6),reaper=(SCR,1,.45,BST,2,.55,SWD,9,.6),scolomother=(SNL,4,.6,G16,14,.55,GRIT,0,.6),serpentmother=(ANI,2,.8,SIL,2,.6,SCR,1,.5),skullback=(DEM,0,.85,DB,2,.5,BEAR,0,.7),skyqueen=(SCR,1,.62,'dragon-flap-0/*',0,.8,BAT,1,.6),sleeper=(BST,3,.38,CALL,0,.5,'cave-in/*',0,.6),thousand=(SNL,1,.55,GV,5,.8,ZB,17,.6),twin=(BST,2,.8,BST,4,.62,G16,7,.7),voidmother=(CALL,0,.45,MOAN,2,.5,HH,4,.6))
for n,(a,ai,ak,b,bi,bk,c,ci,ck) in RO.items():
    R['roar_'+n]=(lambda a=a,ai=ai,ak=ak,b=b,bi=bi,bk=bk,c=c,ci=ci,ck=ck:lambda i:mix(L(a,ai,ak,1,cut=3.2),L(b,bi,bk,.75,.08,cut=2.8),L(c,ci,ck,.42,.15,cut=2.4,hp=300),L(HB,(ai+bi)%11,.9,.35,0,cut=2.6,lp=400),rev=.42,size=2.2,dark=2800,drive=.25,dur=5.4))()
# ---- the box mobs, each a throat of its own: idle, hurt, death source, pitch, and a rustle on top
def beast(n,idle,k,extra=None,ek=1.,eg=.4,hurt=None,rev=.12,size=.6,death=None):
    h=hurt or idle
    R[n+'_idle']=lambda i:mix(L(idle,i,k,cut=2.6),*([L(extra,i,ek,eg,.05,cut=1.6)] if extra else []),rev=rev,size=size,dur=4,drive=.35 if n in('crystalback','marionette') else 0)
    R[n+'_hurt']=lambda i:mix(L(h,i+3,k*1.16,1,cut=.6),L(WB if n not in('crystalback','chitinknight','cicada') else DUL,i,1.2,.35,cut=.4),rev=rev*.6,size=size,dur=1.5,drive=.3 if n=='crystalback' else 0)
    R[n+'_death']=lambda i:mix(L(death or h,5,k*.8,1,cut=1.5),L(WET,3,.95,.5,.5),*([L(extra,2,ek*.8,eg,.3,cut=1.4)] if extra else []),rev=rev,size=size)
beast('bonehound',SNL,1.12,'bones-rattle/*',1.,.5,hurt=G16);beast('chitinknight',ZB,.62,DUL,.8,.5);beast('cinderbull',BEAR,.72,'fire-crackling/*',1,.35,hurt=ANI);beast('cocooned',ZB,.85,SLM,.8,.5);beast('crystalback','31-pings*/**/*' if 0 else MET,1.7,'100-cc0-metal-and-wood-sfx/**/keys*',1.5,.4,hurt=MET,rev=.35,size=1.6,death=MET)
beast('drifter',MOAN,1.1,'wind/Wind3*',1.2,.3,rev=.5,size=2);beast('emberling',M2,1.35,'fire-crackling/*',1.3,.5);beast('embertort',SIL,.8,'breaking-rock/*',.8,.3,hurt=YUK);beast('glowsnail','80-cc0-creature-sfx/**/burble*',1.1,SLM,1.2,.5);beast('gnawer',PEST+'pain*',1.35,'80-cc0-creature-sfx/**/eat*',1.4,.5);beast('gravewarden',MOAN,.62,WD,.7,.5,hurt=BST)
beast('heartroot','80-cc0-creature-sfx/**/monster*',.85,WET,.7,.5);beast('hoodsnake','silent-beast-growls4/*',1.7,INS,.9,.4,hurt=SCR);beast('lungbag','80-cc0-creature-sfx/**/breath*',.7,'80-cc0-creature-sfx/**/burble*',.7,.6,hurt='80-cc0-creature-sfx/**/hurt*');beast('marionette','100-cc0-metal-and-wood-sfx/**/metal_spring*',.8,WD,1.6,.4,hurt=WD);beast('mawking',YUK,.5,SNL,.62,.6,rev=.25,size=1.2);beast('mimic','80-cc0-creature-sfx/**/troll*',.85,WD,1.4,.5)
beast('mirelurk','10-slimewater-monsterwater/**/*',.9,'80-cc0-creature-sfx/**/burble*',.8,.4,hurt='80-cc0-creature-sfx/**/hurt*');beast('mirequeen',BST,.8,'10-slimewater-monsterwater/**/*',.7,.5,rev=.25,size=1.2);beast('puppeteer',GV,.8,'100-cc0-metal-and-wood-sfx/**/metal_spring*',.6,.4,rev=.35,size=1.6);beast('riftwalker',CALL,1.2,HH,1.3,.25,rev=.5,size=2)
beast('rotcow',ZB,.55,SLM,.6,.6);beast('rotpig',ME,.72,SLM,.8,.6);beast('rotwalker',ZB,.82,WET,.8,.35);beast('shrieker',SCR,1.0,BAT,1,.5,rev=.2);beast('skullcrab','bones-rattle/*',.7,'80-cc0-creature-sfx/**/bug*',.9,.6,hurt=DB,death=DB);beast('skyqueen',SCR,.7,'dragon-flap-0/*',.9,.6,rev=.3,size=1.6);beast('spinebill',BAT,.75,'80-cc0-creature-sfx/**/barking*',.9,.4)
beast('splitjaw',SNL,.9,WET,1,.4,hurt=G16);beast('sporeback',SIL,1.05,SLM,.7,.4,hurt=YUK);beast('thornboar',ME,.85,'80-cc0-creature-sfx/**/grunt*',.8,.6);beast('voidray',GV,.5,'wind/Wind3*',.7,.4,rev=.6,size=2.6);beast('webpriest',GV,.72,MOAN,.8,.4,rev=.5,size=2)
# ---- what goes bump
R.update(h_whisper=lambda i:mix(L(GV,i*4+1,1.15,1,cut=2.2,hp=900),L(GV,i*4+2,1.3,.5,.4,cut=1.4,hp=1200),rev=.45,size=1.8),h_breath=lambda i:mix(L('horror-breathing/*',0,.92-.1*i,1,cut=2.6,off=i*3.),rev=.12,size=.5),h_moan=lambda i:mix(L(MOAN,i+1,.62),rev=.7,size=3,dark=1800),
 h_laugh=lambda i:mix(L('tiny-creatures-sounds/**/laugh*',0,(.62,.8,.5)[i%3]),L(GV,i,1,.3),rev=.6,size=2.6,dark=2200),h_scream=lambda i:mix(L(('high-pitch-scream-sounds2/*scream.*','horror-scream1/*',SCR)[i%3],1,(.8,.9,.7)[i%3],1,cut=2.4),rev=.7,size=3.2,dark=2600,dur=4),
 h_scratch=lambda i:mix(L(GRIT,i,(1.1,.8,1.4)[i%3]),L(WD,i,1.3,.4,.3,cut=1.2),rev=.25,size=1),h_knock=lambda i:mix(*[L(IW,i*3+j,.9,1-.15*j,j*(.42-.08*i),cut=.4) for j in range(3)],rev=.4,size=1.6,dark=2400),h_run=lambda i:mix(skit(26+6*i,13+3*i,.62,i,lp=2600),rev=.35,size=1.4,dark=2000),h_creak=lambda i:mix(L('chain-winch-sounds/**/*',i*2,(.7,.55,.9,.45)[i%4]),L(WD,i,.7,.4,.6),rev=.45,size=2.4,dark=2200),
 scare=lambda i:mix(L(HH,i*3,1,.9,cut=2.2),L(SCR,i,.8+.1*i,1.2,.02),L(HB,i,1,.8,cut=2),L(ME,i,.7,.6,.04),rev=.3,size=1.6,drive=.35,dur=2.4),
 pw_slash=lambda i:mix(L(SWD,i,.95),L(SW,2+i*10,.8,.6)),
 heavy_lift=lambda i:mix(L('chain-winch-sounds/**/*',i,1.5,.5,cut=.45),L(SW,(5,16,18)[i%3],.6,.8),L('100-cc0-metal-and-wood-sfx/**/keys*',i,.7,.35)),
 heavy_swing=lambda i:mix(L(SW,(27,30,34,37)[i%4],.62),L(SW,(2,12,23,28)[i%4],.5,.8,.02,cut=.7),L(HB,i,1.5,.4,.04,cut=.5,lp=500)),
 heavy_hit=lambda i:mix(L(IMP+'Meat*',i,.7),L(DUL,i*2,.75,.7),L(WB,i,.85,.8,.01),L('150-combat-sound-effects/**/impact_punch_heavy*',i,.8,1),rev=.08),
 heavy_slam=lambda i:mix(L(HV,i+1,1.2,1,cut=1.8),L(IMP+'Stone*',0,.55,1.2),L(MET,i*4,.55,.55,.01,cut=1.6),L('breaking-rock/*',0,.8,.7,.05),L('cave-in/*',0,1.25,.45,.12,cut=1.8),rev=.28,size=1.6,dark=2800,dur=2.8))
NEWN=dict(heavy_lift=3,heavy_swing=4,heavy_hit=4,heavy_slam=3)
# ---- 1.17: every lord a throat of its own. body, throat, and the thing it is made of; then what its blow sounds like
SPR='100-cc0-metal-and-wood-sfx/**/metal_spring*';KEY='100-cc0-metal-and-wood-sfx/**/keys*';CHN='chain-winch-sounds/**/*';FIR='fire-crackling/*';MUD='10-slimewater-monsterwater/**/*';BNS='bones-rattle/*';FLP='dragon-flap-0/*';RCK='breaking-rock/*';GRW='growl/**/*';ZM='zombie-moans/**/*';ZS='zombie-skeleton-monster-voice-effects/**/*';ALN='alien-animal-sounds/**/*'
def rev_(q):return dict(q,a=q['a'][::-1])
def lord(n,A,ak,B,bk,X,xk,hit,xg=.4,room_=(.28,1.4),hurt=None,seed=0,back=False,buzz=False):
    f=lambda q:rev_(q) if back else q;H=hurt or B
    R[n+'_idle']=lambda i:mix(f(L(A,i+seed,ak*(1-.08*i),1,cut=2.8)),L(B,i*2+seed,bk,.45,.12,cut=2.),L(X,i+seed,xk,xg,.05+.2*i,cut=1.8),rev=room_[0],size=room_[1],dark=2800,dur=4.2,drive=.45 if n in('mirrorknight','tidelord','clockmaker','elderpede') else 0)
    R[n+'_hurt']=lambda i:mix(L(H,i+3+seed,bk*1.12,1,cut=.7),L(X,i+2,xk*1.2,xg*1.1,.02,cut=.5),L(WB,i+seed,.9,.3,cut=.35),rev=room_[0]*.6,size=.8,dur=1.6)
    R[n+'_death']=lambda i:mix(L(A,1+seed,ak*.68,1,cut=2.2),L(B,4+seed,bk*.62,.8,.35,cut=2.4),L(X,3,xk*.7,xg*1.4,.9,cut=2.),L(HV,seed,.8,.7,1.7,cut=2.6),rev=room_[0]+.15,size=room_[1]*1.7,dark=2600,dur=6.5,drive=.35 if n in('tidelord','elderpede') else 0)
    R[n+'_strike']=lambda i:mix(L(A,i+5+seed,ak*1.18,.8,cut=.8),*[L(h,i*3+seed,k*(1+.08*i),g,.05+.05*j,cut=1.1) for j,(h,k,g) in enumerate(hit)],rev=.15,size=1.,dur=1.8)
    R['roar_'+n]=lambda i:mix(f(L(A,seed+2,ak*.82,1,cut=3.4)),L(B,seed+1,bk*.8,.8,.1,cut=3.),L(X,seed,xk*.8,xg*1.3,.2,cut=2.6),L(HB,seed%11,.85,.4,0,cut=2.8,lp=420),rev=.44,size=2.4,dark=2800,drive=.22,dur=5.6)
    NEWN.update({n+'_idle':2,n+'_hurt':2,n+'_death':1,n+'_strike':2,'roar_'+n:1});LORD.append(n)
LORD=[]
CUT=((SWD,.8,.8),(IMP+'Meat*',.8,.7));BLUNT=((SW,.55,.8),(DUL,.7,.8),(IMP+'Stone*',.6,.8))
lord('butcher',ME,.62,ZB,.6,CHN,.8,CUT+((CR,.8,.6),),seed=1);lord('bride',MOAN,1.25,'high-pitch-scream-sounds2/*',.72,GV,1.3,((SW,1.2,.8),(SCR,.9,.5)),.35,(.6,2.6),seed=0)
lord('headsman',ZS,.6,DEM,.8,GRIT,.7,((SWD,.55,1),(SW,.5,.8),(IMP+'Stone*',.7,.6)),.35,seed=2);lord('ashlich',GV,.62,ZS,.8,FIR,.8,((FIR,.7,1),(HH,1.2,.4)),.6,(.5,2.2),seed=5)
lord('clockmaker',SPR,.55,GV,.8,KEY,.7,((SPR,.9,1),(MET,1.1,.5)),.7,(.35,1.6),hurt=MET,seed=1);lord('mothqueen',FLP,.6,BAT,.42,GV,1.5,((FLP,.9,1),(SW,.8,.6)),.3,(.45,2),seed=0)
lord('icegiant',BEAR,.5,G16,.55,KEY,1.9,((RCK,.9,1),(HV,1.2,.8)),.35,(.4,2),seed=1);lord('hydra',SIL,.7,SNL,.75,SIL,1.15,(('crunchy-bite/*',.7,1),(SLM,.8,.6)),.6,seed=0)
lord('mirrorknight',MET,.42,GV,.7,KEY,2.2,((SWD,1.1,1),(CLA,1.2,.6)),.4,(.55,2.4),hurt=MET,seed=3);lord('rottree',WD,.42,MOAN,.45,'cave-in/*',1.3,((IW,.6,1),(WD,.7,.8)),.3,(.35,1.8),hurt=WD,seed=2)
lord('voidherald',CALL,.62,GV,.45,ALN,.6,((HH,.8,.7),(SW,.5,.8)),.4,(.65,3),seed=0,back=True);lord('organist','ghostmonster-sounds/**/*',.7,GV,.55,MOAN,.42,((HM,.8,.8),(MET,.5,.5)),.5,(.65,3.2),seed=1)
lord('pharaoh',ZM,.6,INS,.42,BNS,.6,((SW,.55,.8),(IMP+'Stone*',.8,.8),(BUG,.8,.4)),.4,(.5,2.4),seed=1);lord('swarmqueen',INS,.55,SCR,.7,BUG,.6,((SW,1.1,.8),(SLM,1.2,.6)),.6,seed=3)
lord('tidelord',MUD,.6,SIL,.6,BNS,.55,((SLM,.6,1),(CR,.8,.8)),.4,(.4,1.8),hurt=YUK,seed=1);lord('deadlamp',ALN,.75,INS,.5,SPR,.9,((SW,1.2,.7),(KEY,.7,.8)),.45,(.4,1.8),seed=2)
lord('elderpede',SNL,.5,GRW,.6,BNS,.8,(('crunchy-bite/*',.62,1),(CR,.7,.8)),.6,seed=1);lord('pyremarshal',ANI,.72,SCR,.6,FIR,.75,((SWD,.62,1),(FIR,.8,.8)),.6,seed=1)
lord('jungle_king',BEAR,.78,ANI,.8,GRW,.7,((SW,.8,.8),(IMP+'Meat*',.7,.9)),.4,seed=2);lord('titanoboa',SIL,.48,'ghost-breath/**/*',.7,GRIT,.6,(('crunchy-bite/*',.55,1),(HV,1.3,.7)),.3,seed=3)
lord('axe_captain',ZB,.92,ME,.9,KEY,.8,CUT,.3,(.15,.7),seed=4);lord('crow_captain',ZB,1.12,BAT,.8,FLP,1.5,((SW,1.4,.9),(SWD,1.2,.7)),.3,(.15,.7),seed=9);lord('noose_captain',ZS,.95,ZB,.75,'100-cc0-metal-and-wood-sfx/**/*',.6,((SW,.7,1),(WD,1.3,.5)),.25,(.18,.8),seed=6)
lord('siegebreaker',BEAR,.58,ZB,.5,CHN,.6,BLUNT,.45,(.25,1.2),seed=0);lord('chained_king',DEM,.55,ZS,.55,CHN,.5,BLUNT+((MET,.6,.5),),.6,(.5,2.4),seed=1);lord('progenitor',BST,.42,MV1,.4,WET,.55,((WET,.6,1),(HV,1.,.9),(CR,.6,.7)),.5,(.45,2.6),hurt=YUK,seed=3)
lord('keeper',MOAN,.6,GV,.62,KEY,.55,((SW,.6,.8),(MET,.7,.6)),.45,(.6,3),seed=2);lord('wreckback',MUD,.5,SIL,.5,WD,.5,((WD,.6,1),(IMP+'Stone*',.6,.9),(CR,.7,.6)),.6,(.35,1.8),hurt=WD,seed=3)
lord('fateweaver',SIL,.55,GV,.8,INS,.45,((SW,1.2,.9),(SWD,1.3,.5),(BUG,.7,.6)),.5,(.6,3),hurt=SCR,seed=4)
# ---- the air of each land: a bed, a wind, something now and then; the end runs into the beginning
AT='4-atmospheric-ghostly-loops/**/*';WI='wind1/**/*'
def bed(seed,base,k,wind,wk,wg,now,T=44,lp=0):
    r=np.random.default_rng(seed);N=int((T+4)*SR);o=np.zeros(N)
    def tile(a,g):
        x=4*SR;p=0;a=np.asarray(a);a=np.tile(a,1+N//max(1,len(a)-0)) if len(a)<6*SR else a;w=np.minimum(1,np.minimum(np.arange(len(a)),np.arange(len(a))[::-1])/min(x,len(a)//3))
        while p<N:e=min(N-p,len(a));o[p:p+e]+=(a*w)[:e]*g/(loud(a)*6);p+=len(a)-min(x,len(a)//3)
    tile(filt(pit(load(find(base)[k%len(find(base))]),.7+.06*(seed%4)),40,lp or 5000),1.);tile(filt(pit(load(find(wind)[wk%len(find(wind))]),.8),60,3000),wg)
    for p,i,kk,g,every in now:
        t=r.uniform(1,every)
        while t<T-3:
            F=find(p);a=room(fade(filt(pit(load(F[(i+r.integers(9))%len(F)])[:int(3*SR)],kk*r.uniform(.85,1.15)),100,3200)),2.4,1.2,2200,seed);a=a[:max(0,N-int(t*SR))];o[int(t*SR):int(t*SR)+len(a)]+=a*g/(loud(a)*6);t+=every*r.uniform(.6,1.5)
    n=int(T*SR);h=o[n:n+4*SR];w=np.linspace(0,1,len(h));o=o[:n];o[:len(h)]=o[:len(h)]*np.sqrt(w)+h*np.sqrt(1-w);return o
AMB=dict(amb_lair=(1,AT,0,WI,0,.35,[('bones-rattle/*',0,.5,.25,5),('chain-winch-sounds/**/*',0,.5,.22,14),(MOAN,0,.5,.16,17)]),amb_forest=(2,'crickets-ambient-noise-loopable/*',0,WI,1,.6,[(INS,0,.6,.18,6),(BAT,0,.6,.10,19),(WD,0,.6,.16,15)]),amb_hollow=(3,AT,1,WI,2,.5,[(INS,0,.45,.2,8),(GV,0,.6,.14,18)]),amb_mire=(4,AT,2,'40-cc0-water-splash-slime-sfx/**/loop_water*',0,.4,[('40-cc0-water-splash-slime-sfx/**/bubble*',0,.6,.3,3.5),('80-cc0-creature-sfx/**/burble*',0,.5,.18,11)]),amb_crystal=(5,AT,3,WI,3,.35,[(MET,3,1.8,.12,5),('100-cc0-metal-and-wood-sfx/**/keys*',0,.6,.12,8)]),amb_ember=(6,'ambient-horror/*',0,'fire-crackling/*',0,.5,[('breaking-rock/*',0,.6,.2,12),(HV,0,.8,.14,16)]),amb_bone=(7,'loopable-dungeon-ambience/*',0,WI,4,.6,[('bones-rattle/*',0,.45,.3,4),(DB,0,.5,.14,16)]),amb_silk=(8,AT,1,WI,0,.45,[(SW,30,.4,.16,7),(GV,4,.7,.12,15),(INS,0,.7,.12,9)]))
if __name__=='__main__':
    import concurrent.futures as F
    if not os.path.isdir(BK):import shutil;shutil.copytree(O,BK)
    want=sys.argv[1:];J=[]
    have=sorted(f[:-4] for f in os.listdir(BK))
    for g,f in R.items():
        names=[n for n in have if re.sub(r'\d+$','',n)==g] or [f'{g}{i+1}' for i in range(NEWN.get(g,0))]
        if not names:print('nobody',g)
        J+=[(n,g,i) for i,n in enumerate(names)]
    if want:J=[j for j in J if any(j[1].startswith(w) for w in want)]
    def one(j):n,g,i=j;save(n,R[g](i),(.26 if g.startswith('roar_') else .2) if g in NEWN else None);return n
    bad=0
    for j in J:
        try:one(j)
        except Exception as e:print('BAD',j,repr(e)[:160]);bad+=1
    if not want or 'amb' in want:
        for n,(sd,b,k,w,wk,wg,now) in AMB.items():save(n,bed(sd,b,k,w,wk,wg,now))
    print(len(J),'sounds, bad',bad);open('/tmp/used.txt','w').write('\n'.join(sorted(USED)))
