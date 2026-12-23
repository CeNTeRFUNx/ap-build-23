"""Voices of the mod. Raw material: CC0 field recordings (credits in CREDITS.md); everything is cut, cleaned, bent and layered here."""
import sys,os,zlib
from aud import *
from functools import lru_cache
OUT='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/sounds/'
REG={} # name -> function
def snd(name,n=1):
    def d(f):
        for i in range(n):REG[f'{name}{i+1}' if n>1 else name]=(f,i)
        return f
    return d
RG=lambda s:np.random.default_rng(zlib.crc32(s.encode()))
@lru_cache(None)
def C(cid,i=0,thr=.12,gap=.09,mn=.06,cl=1.):return cut(cid,i,thr,gap,mn,cl)
@lru_cache(None)
def X(cid,a,b,cl=1.):return cut(cid,sec=(a,b),cl=cl)
P=lambda x,s,l=1.:pitch(x,s,l)
def fit(x,d):return x[:int(d*SR)] if len(x)>d*SR else x
def norm(x,g=1.):return x/(np.percentile(np.abs(x),98)+1e-9)*g*.5
# ---- building bricks
@lru_cache(None)
def ticks(): # hard little sounds: shell, wood, screws, cans
    T=[];x=hp(load('1-103995-A'),60)
    for a,b in events(x,.10,.02,.01):T.append(env(x[a:min(b,a+int(.09*SR))],.0005,.03))
    for cid,k in(('5-251426-B',6),('2-123712-A',3),('3-147342-A',2),('4-215635-A',2),('4-186518-A',5)):
        x=clean(hp(load(cid),200),.8)
        for a,b in events(x,.14,.02,.01)[:k]:T.append(env(x[a:min(b,a+int(.07*SR))],.0005,.03))
    return [norm(t) for t in T if len(t)>300]
def tick(r,p=0,hpf=700):t=ticks()[r.integers(len(ticks()))];return norm(hp(speed(t,2**((p+r.uniform(-2.5,2.5))/12)),hpf))
def patter(r,d,rate,p=0,g=lambda u:1.,hpf=700,jit=.35):
    o=np.zeros(int((d+.2)*SR));t=0
    while t<d:x=tick(r,p,hpf);i=int(t*SR);o[i:i+len(x)]+=x[:len(o)-i]*g(t/d)*r.uniform(.45,1.);t+=r.uniform(1-jit,1+jit)/rate
    return o
def noise(r,d,a,b):return bp(r.normal(size=int(d*SR)),a,b)
def boom(d=1.2,f=52,k=3.4):t=t_(d);return np.sin(2*np.pi*np.cumsum(f*(1+1.6*np.exp(-t*26)))/SR)*np.exp(-t*k)
def hiss(r,d=.7,p=-3): # breath through teeth, shaped by a real one
    b=X('2-54961-A',.6,2.9);c=C('3-166125-A',0);x=norm(P(b,p,d*.9/ (len(b)/SR)*2**(p/12) if 0 else 1.));x=x[:int(d*SR)] if len(x)>d*SR else np.pad(x,(0,int(d*SR)-len(x)));y=hp(x,900);y=tilt(y,3000,7);return env(shape(sat(y,2.2),[(0,0),(.08,1),(.45,.8),(1,0)]),.004,.08)
def rasp(x,f=34,d=.75):return trem(x,f,d,.25)
def snarl(cid,i,p,l=1.,g=2.6,f=31,d=.6,lo=0):x=norm(rasp(sat(P(C(cid,i),p,l),g),f,d));return shelf(x,160,lo) if lo else x
def room(x,w=.12,k='room'):return verb(x,k,w,.35)
def M(*L):return mixdown(*[(norm(x),s,g) for x,s,g in L])
# ================= spiders
@snd('small_idle',4)
def f(i):
    r=RG(f'si{i}');d=(.55,.8,.42,.95)[i];q=[(0,.16),(.24,.3),(.62,.2)];o=patter(r,d,(34,26,42,30)[i],7,lambda u:.35+.65*np.abs(np.sin(u*np.pi*(2,3,1.5,4)[i])))
    c=P(C('2-123712-A',i%3),(9,12,14,7)[i],.7);e=hp(P(C('1-51805-C',1),(17,20,14,19)[i],.5),1800);return room(M((o,0,1),(c,.05,.35),(rasp(e,46,.9),.12,.16)),.1)
@snd('small_hurt',3)
def f(i):r=RG(f'sh{i}');a=P(C('3-233151-A',0),(13,16,11)[i],.22);b=P(C('4-133047-B',1),(9,12,7)[i],.9);return room(M((rasp(sat(a,3),62,.5),0,1),(hp(b,900),0,.4),(patter(r,.14,60,9),0,.5)),.08)
@snd('small_death',2)
def f(i):r=RG(f'sd{i}');a=bend(P(C('3-233151-A',0),12-i*3,.45),1.15,.45,1.4);return room(M((rasp(sat(a,2.5),40,.7),0,1),(patter(r,.9,30,5,lambda u:(1-u)**1.4),.1,.8),(hiss(r,.7,2),.1,.35)),.14)
@snd('small_attack',3)
def f(i):r=RG(f'sa{i}');return room(M((shape(P(C('1-9887-B',2+i),8,.6),[(0,1),(1,0)]),0,.6),(tick(r,2,300),.05,1),(tick(r,5,500),.09,.8),(hiss(r,.28,5),0,.6)),.06)
@snd('large_idle',4)
def f(i):
    r=RG(f'li{i}');g=[snarl('5-234145-A',0,-4,1.1,2.2,24,.5,4),snarl('2-158746-A',0,-9,.8,2.2,27,.6,3),snarl('4-183882-B',0,-6,.9,2.,22,.5,4),snarl('2-158746-B',0,-8,1.6,2.4,29,.6,3)][i]
    return room(M((shape(g,[(0,0),(.12,1),(.7,.8),(1,0)]),0,1),(hiss(r,len(g)/SR*.8,-4),.12,.45),(patter(r,len(g)/SR*.7,17,-4,lambda u:np.sin(u*np.pi),300),.1,.5)),.16,'hall')
@snd('large_hurt',3)
def f(i):r=RG(f'lh{i}');a=P(C('3-233151-A',0),(-5,-2,-7)[i],.34);b=P(C('5-194899-A',0),(-3,1,-5)[i],.7);return room(M((rasp(sat(a,3.2),38,.55),0,1),(sat(b,3),0,.7),(P(C('3-103401-A',0),2,.6),0,.4)),.12,'hall')
@snd('large_death',2)
def f(i):r=RG(f'ld{i}');a=bend(P(C('5-194899-C',0),-5-i*2,1.),1.1,.5,1.2);b=bend(P(C('3-233151-A',0),-6,.8),1.05,.4,1.3);return room(M((rasp(sat(a,3),26,.6),0,1),(b,0,.55),(patter(r,1.6,20,-3,lambda u:(1-u),250),.5,.7),(hiss(r,1.5,-7),.7,.5),(boom(.8,48),1.35,.7)),.2,'hall')
@snd('large_attack',3)
def f(i):r=RG(f'la{i}');return room(M((snarl('4-191687-A',i*2,-7,1.2,3.,36,.4,3),0,1),(hiss(r,.4,-1),0,.6),(tick(r,-9,120),.13,1),(P(C('1-37226-A' if i else '3-169907-A',0),-3,.5),.14,.45)),.1)
@snd('haunt_idle',4)
def f(i):
    r=RG(f'hi{i}')
    if i==0:x=bend(P(C('1-51805-C',0),-12,.8),1.,.8);return verb(M((sat(x,1.6),0,1),(P(X('2-54961-A',.5,2.8),-5,1.1),.1,.4)),'hall',.3,1.)
    if i==1:x=P(C('3-151081-A',3),-11,1.15);return verb(M((lp(sat(x,1.5),2600),0,1),(patter(r,1.4,12,-5,lambda u:u,300),.2,.35)),'hall',.35,1.)
    if i==2:x=P(C('3-94355-A',0),-9,.7);return verb(M((x,0,1),(P(C('3-103401-D',0),-6,.4),.1,.5)),'hall',.25,.9)
    x=P(C('5-259514-A',0),-8,1.3);return verb(M((lp(x,3200),0,1),(hiss(r,1.,-5),.1,.4)),'hall',.35,1.)
@snd('haunt_hurt',3)
def f(i):x=P(C('3-94355-A',0),(-2,1,-4)[i],.2);y=P(C('1-211527-C',0),(-6,-3,-8)[i],.55);return verb(M((sat(x,3),0,1),(rasp(sat(y,2),44,.5),0,.8)),'room',.15,.4)
@snd('haunt_death',2)
def f(i):x=bend(P(C('3-152007-D',0),-7-i*3,.7),1.2,.35,1.3);y=bend(P(C('1-51805-G',0),-10,.7),1.,.5);return verb(M((rasp(sat(x,2.),33,.5),0,1),(y,.2,.7),(boom(1.4,40,2.6),1.3,.6)),'cave',.4,1.8)
@snd('haunt_attack',2)
def f(i):r=RG(f'ha{i}');return verb(M((rasp(sat(P(C('4-133047-C',i*2),-4,.7),3.4),55,.5),0,1),(hiss(r,.4,-2),0,.6),(tick(r,-8,150),.12,.9)),'room',.14,.4)
@snd('long_idle',3)
def f(i):
    r=RG(f'loi{i}');o=0;d=(1.1,.8,1.5)[i];w=patter(r,d,(52,64,46)[i],3,lambda u:.3+.7*np.sin(u*np.pi*(3,2,4)[i])**2,500,.15);s=P(C('3-103401-D',0),(5,9,2)[i],d/3.8);return room(M((w,0,1),(hp(s,700),0,.45),(P(C('1-9887-B',1),-2,d*3),0,.25)),.14)
@snd('long_hurt',2)
def f(i):r=RG(f'loh{i}');return room(M((sat(P(C('2-123712-A',0),-2+i*4,.7),3),0,1),(P(C('3-233151-A',0),3+i*3,.2),0,.7),(patter(r,.25,70,2),0,.6)),.1)
@snd('long_death',1)
def f(i):r=RG('lod');return room(M((bend(P(C('3-103401-D',0),0,.45),1.1,.5),0,1),(bend(P(C('3-233151-A',0),2,.6),1.1,.45),0,.7),(patter(r,1.7,48,1,lambda u:(1-u)**1.2,400),.1,.9)),.16)
@snd('wing_idle',3)
def f(i):x=P(X('5-195518-A',.2+i,1.9+i),(-9,-5,-12)[i],1.);y=P(X('5-195517-A',.3,1.6),(-7,-3,-10)[i],1.1);return room(shape(M((sat(x,2.),0,1),(y,0,.6)),[(0,0),(.15,1),(.6,.7),(1,0)]),.08)
@snd('wing_hurt',2)
def f(i):return room(M((ring(P(C('3-233151-A',0),9+i*3,.2),210,.4),0,1),(P(X('5-195518-A',4.,4.6),2,.6),0,.8)),.08)
@snd('wing_death',1)
def f(i):r=RG('wd');return room(M((bend(P(X('5-195518-A',.3,2.),-3,1.),1.3,.35,1.5),0,1),(patter(r,.7,26,4,lambda u:1-u),.6,.7)),.12)
# ---- steps, bites, web
@snd('step_small',5)
def f(i):r=RG(f'ss{i}');return M((tick(r,6,1100),0,1),(tick(r,9,1500),r.uniform(.012,.03),.55),(noise(r,.03,2500,9000)*np.exp(-t_(.03)*120),0,.2))
@snd('step_large',5)
def f(i):r=RG(f'sl{i}');return room(M((tick(r,-7,140),0,1),(boom(.16,86,28),0,.8),(tick(r,2,900),.018,.5),(P(C('1-9887-B',i),-6,.3),.01,.18)),.07)
@snd('step_colossal',4)
def f(i):r=RG(f'sc{i}');return verb(M((boom(.9,44+i*3,5.5),0,1),(lp(noise(r,.5,60,900)*np.exp(-t_(.5)*11),700),0,.7),(tick(r,-14,60),.0,.8),(P(C('2-173618-A',0),-20,.12),.03,.14)),'hall',.28,.8)
@snd('bite',3)
def f(i):r=RG(f'bi{i}');return room(M((tick(r,-5,200),0,1),(P(C('5-207836-C',2),-4,.9),.015,.6),(sat(P(C('2-123712-A',i),-7,.4),3),.0,.6)),.06)
@snd('web_shoot',2)
def f(i):r=RG(f'ws{i}');x=noise(r,.34,700,7000)*np.sin(np.pi*np.linspace(0,1,int(.34*SR)))**2.2;return room(M((x,0,1),(P(C('4-188191-B',0),6+i*3,.25),0,.55),(P(C('4-215635-A',0),-4,1.2),.02,.4)),.07)
@snd('splat',4)
def f(i):r=RG(f'sp{i}');w=('3-164595-A','3-164592-A','2-122763-B','5-207836-D')[i];return room(M((P(C(w,0),-6,1.1),0,1),(P(C('5-207836-C',0),-7,.7),.02,.7),(tick(r,-8,120),0,.4)),.09)
@snd('burst',2)
def f(i):r=RG(f'bu{i}');return verb(M((boom(1.,62-i*8,4.6),0,1),(P(C('3-164595-A',0),-12,1.6),0,.9),(noise(r,.5,120,3800)*np.exp(-t_(.5)*9),0,.8),(P(C('5-207836-C',0),-10,1.4),.06,.7),(patter(r,.9,20,-6,lambda u:(1-u)**2,200),.15,.5)),'hall',.2,.8)
@snd('egg_hatch',2)
def f(i):r=RG(f'eg{i}');return room(M((P(C('5-207836-C',1),-1,1.4),0,1),(patter(r,.6,34,10,lambda u:u),.1,.6),(P(C('4-188191-B',2),2,1.),.15,.6)),.1)
@snd('thread',2)
def f(i):x=bend(P(C('1-51805-B',0),5+i*3,1.1),1.,.8);return verb(hp(M((x,0,1),(ring(x,31,.3),0,.4)),500),'cave',.3,1.2)
# ================= bosses
FORM=dict(emperor='fall',colossus='swell',reaper='rise',thousand='swarm',hive='pulse',skullback='double',broodmother='rise',twin='double',abyss='bend',boneking='stutter',leviathan='bend',sleeper='swell',voidmother='triple',mirequeen='pulse',skyqueen='bend',mawking='swell',antqueen='swarm',mantisdragon='triple',scolomother='stutter',serpentmother='bend',gravewarden='stutter',chitinknight='fall',puppeteer='swarm',cinderbull='double')
def roar(name,base,lead,sub=44,d=2.8,grit=3.,rate=27,extra=()):
    r=RG(name);b=[(sat(P(C(*c),p,l),grit),s,g) for c,p,l,s,g in base];x=M(*b);x=x/np.abs(x).max();x=rasp(x,rate,.5);fm=FORM.get(name,'fall')
    ld=[(P(C(*c),p,l),s,g) for c,p,l,s,g in lead];y=M((x,0,1),*ld);y=y/np.abs(y).max()
    if fm=='fall':y=bend(y,1.12,.72,1.3);e=[(0,.3),(.06,1),(.5,.95),(1,0)]
    elif fm=='rise':y=bend(y,.8,1.16,.8);e=[(0,.15),(.25,.7),(.6,1),(.9,.7),(1,0)]
    elif fm=='swell':e=[(0,.05),(.35,1),(.65,.95),(1,0)]
    elif fm=='bend':n=len(y);u=np.linspace(0,1,n);k=.86+.3*np.sin(u*np.pi*1.6+.3);p=np.cumsum(k);y=np.interp(p/p[-1]*(n-1),np.arange(n),y);e=[(0,.1),(.12,1),(.7,.8),(1,0)]
    elif fm=='double':n=len(y);y=mixdown((env(bend(y[:int(n*.42)],1.1,.9),.004,.12),0,.8),(bend(y,1.02,.74,1.2),n*.40/SR,1.));e=[(0,.4),(.04,1),(.24,.8),(.30,.35),(.36,1),(.7,.9),(1,0)]
    elif fm=='triple':n=len(y);y=mixdown((env(y[:int(n*.24)],.004,.1),0,.7),(env(bend(y[:int(n*.3)],.9,1.),.004,.1),n*.25/SR,.85),(bend(y,1.05,.66,1.3),n*.55/SR,1.));e=[(0,.5),(.03,1),(.6,1),(1,0)]
    elif fm=='pulse':t=np.arange(len(y))/SR;y=y*(.45+.55*np.abs(np.sin(2*np.pi*2.6*t)))**1.2;e=[(0,.3),(.1,1),(.8,.9),(1,0)]
    elif fm=='stutter':t=np.arange(len(y))/SR;y=y*(.25+.75*(np.sin(2*np.pi*(6.5-1.1*t)*t)>-.2));y=lp(y,9000);e=[(0,.5),(.05,1),(.7,.8),(1,0)]
    else:q=[(env(P(y,k),.02,.2),abs(k)*.045,.8-.08*abs(k)) for k in(0,3,-4,6)];y=mixdown(*q);e=[(0,.1),(.2,1),(.7,.9),(1,0)] # many throats at once
    y=shape(y,e);y=tilt(shelf(y,130,-4),850,5.5);D_=len(y)/SR;low=shape(sat(noise(r,D_,30,85),2.),e)
    L=[(y,0,1),(low,0,.24),(boom(1.3,sub,2.8),.02,.42),(shape(noise(r,D_,1500,7500),e),0,.10)]+list(extra)
    return verb(comp(M(*L)/1.2,.2,3.),'huge',.26,1.6)
BULL=('5-194899-D',0);CALF=('5-194899-C',0);COW=('3-163727-A',0);PIGS=('3-233151-A',0);HINGE=('1-51805-C',0);HINGE2=('1-51805-G',0);KR=('3-103401-D',0);BABY=('3-152007-D',0);CAT=('4-133047-C',1);DOG=('4-183992-A',0);DOGS=('5-234145-A',0);CROW=('1-75162-A',0);LAUGH=('5-259514-A',1);EVIL=('4-167571-A',0);SIREN=('2-70938-A',0);BULLS=('1-202111-A',0);GRUNT=('2-158746-A',0)
ROAR=dict(
 emperor=([(BULL,-7,1.1,0,1.),(KR,-9,.5,.05,.7)],[(PIGS,-10,1.,.1,.5),(CROW,-14,1.6,.2,.35)],50,2.4,3.2,33),
 colossus=([(BULLS,-10,1.5,0,1.),(BULL,-13,1.3,.1,.8)],[(('4-156993-A',0),-5,1.4,0,.6)],36,3.0,2.6,19),
 reaper=([(HINGE,-9,1.0,0,1.),(CAT,-12,1.6,.1,.8)],[(('1-9887-B',2),-6,3.,.2,.4),(PIGS,-4,.9,.2,.4)],46,2.6,3.4,41),
 thousand=([(BABY,-9,.8,0,.9),(LAUGH,-10,1.4,.1,.8),(BABY,-14,.9,.2,.7)],[(('4-164243-A',0),-7,1.3,.3,.5),(EVIL,-6,.9,.5,.5)],44,3.0,2.4,29),
 hive=([(GRUNT,-10,1.1,0,1.),(('5-195518-A',0),-14,2.,0,.8)],[(('4-188191-B',0),-9,2.,.2,.5),(PIGS,-9,1.,.3,.4)],42,2.8,2.6,23),
 skullback=([(DOG,-12,3.,0,1.),(BULL,-9,1.,.05,.9)],[(KR,-4,.5,.1,.6),(DOGS,-6,1.5,.8,.5)],48,2.4,3.4,30),
 broodmother=([(CALF,-8,1.3,0,1.),(COW,-12,1.1,.1,.8)],[(PIGS,-8,1.2,.15,.6),(HINGE,-15,.9,.3,.5)],42,3.0,3.,25),
 twin=([(BULL,-6,1.1,0,.9),(CALF,-13,1.4,.12,.9)],[(CAT,-9,1.6,.1,.6),(CAT,-15,1.7,.3,.6)],44,2.8,3.2,31),
 abyss=([(HINGE,-19,1.1,0,1.),(SIREN,-26,1.1,.1,.7)],[(BABY,-13,1.,.3,.5),(HINGE2,-14,.9,.2,.5)],38,3.2,2.2,17),
 boneking=([(BULLS,-12,1.7,0,.9),(BULL,-10,1.2,.05,.9)],[(KR,-12,.8,0,.9),(CROW,-16,1.8,.3,.4)],40,3.0,3.2,21),
 leviathan=([(HINGE,-22,1.6,0,1.),(COW,-17,1.6,0,.8)],[(HINGE2,-19,1.2,.4,.6),(('2-122763-B',1),-14,2.4,.5,.4)],32,4.0,2.2,13),
 sleeper=([(DOGS,-14,2.4,0,1.),(BULLS,-15,2.,.3,1.)],[(('4-156993-A',2),-7,2.,.2,.7),(KR,-15,.9,.2,.6)],31,4.0,2.8,14),
 voidmother=([(HINGE,-17,1.5,0,.9),(BULL,-14,1.9,.1,.9),(BABY,-17,1.3,.2,.7)],[(CAT,-16,2.6,.3,.6),(SIREN,-30,1.4,.1,.6),(EVIL,-12,1.4,.9,.5)],33,4.4,2.8,16),
 mirequeen=([(('5-207836-C',0),-10,3.,0,.8),(('4-161068-A',0) if 0 else GRUNT,-13,1.1,0,1.)],[(('2-122763-B',1),-11,3.,.2,.7),(COW,-10,.8,.3,.5)],44,2.4,2.4,18),
 gravewarden=([(KR,-11,.6,0,1.),(HINGE2,-12,.9,.1,.9)],[(BULLS,-13,1.4,.2,.7)],38,2.8,2.4,15),
 chitinknight=([(DOG,-14,2.6,0,1.),(CAT,-14,1.4,.05,.6)],[(('2-173618-A',0),-19,.7,.1,.35),(('5-251426-B',0),-14,2.,.1,.6)],50,2.,3.4,28),
 puppeteer=([(LAUGH,-7,1.3,0,1.),(EVIL,-4,1.,.2,.8)],[(HINGE,-6,.8,.1,.6),(('4-181599-A',2),-10,3.,.5,.4)],46,2.6,1.8,9),
 antqueen=([(PIGS,-13,1.6,0,1.),(('2-173618-A',0),-16,.8,.05,.8)],[(KR,-8,.5,.1,.6),(('4-188191-B',0),-11,2.,.3,.5)],42,2.8,2.8,37),
 mantisdragon=([(CAT,-13,1.9,0,1.),(BULLS,-9,1.5,.05,.9)],[(HINGE,-5,.8,.1,.5),(CROW,-13,1.8,.3,.4)],40,3.2,3.3,28),
 scolomother=([(('5-251426-B',0),-12,2.4,0,.9),(BULL,-12,1.4,.05,1.)],[(('2-173618-A',0),-12,.8,.1,.5),(HINGE2,-8,.9,.3,.5)],36,3.2,3.,45),
 serpentmother=([(('4-133047-B',1),-14,2.2,0,.9),(COW,-14,1.4,.1,.9)],[(('5-208761-A',1),-10,1.8,.1,.6),(HINGE,-17,1.2,.4,.5)],36,3.4,2.4,15),
 mawking=([(GRUNT,-15,2.2,0,1.),(BULLS,-15,2.,.05,1.)],[(('5-207836-C',0),-10,3.,.1,.7),(PIGS,-15,1.6,.3,.5)],32,4.0,3.0,19),
 skyqueen=([(CALF,-3,1.8,0,1.),(COW,-7,1.5,.1,.9)],[(HINGE,-3,1.2,.2,.45),(CROW,-9,2.2,.3,.35)],38,3.8,1.8,11),
 cinderbull=([(BULL,-10,1.2,0,1.),(BULLS,-8,1.4,.05,.9)],[(('5-186924-A',0),-9,.4,0,.5),(PIGS,-13,1.2,.2,.4)],44,2.6,3.4,26))
for n_ in ROAR:
    def mk(n):
        def f(i):b,l,s,d,g,r=ROAR[n];return roar(n,b,l,s,d,g,r)
        return f
    REG['roar_'+n_]=(mk(n_),0)
@snd('boss_idle',3)
def f(i):g=[(DOGS,-9,1.7),(GRUNT,-13,1.),(('4-183882-B',0),-12,1.4)][i];x=sat(P(C(*g[0]),g[1],g[2]),2.4);r=RG(f'boi{i}');return verb(M((shape(rasp(x,19,.55),[(0,0),(.15,1),(.7,.8),(1,0)]),0,1),(P(C(*KR),-9,.35),.2,.45),(noise(r,1.4,30,90),0,.5)),'hall',.25,.8)
@snd('boss_hurt',3)
def f(i):x=sat(P(C(*(BULL,CALF,PIGS)[i]),(-9,-11,-12)[i],(.4,.5,.5)[i]),3.4);return verb(M((rasp(x,33,.5),0,1),(P(C('2-173618-A',0),-14,.12),0,.25),(boom(.5,58,8),0,.6)),'hall',.2,.7)
@snd('boss_death',2)
def f(i):
    r=RG(f'bod{i}');a=bend(P(C(*(BULL,HINGE)[i]),(-11,-15)[i],2.2),1.1,.45,1.1);b=bend(P(C(*(PIGS,BABY)[i]),(-9,-12)[i],1.8),1.,.35,1.2);return verb(comp(M((rasp(sat(a,3),21,.6),0,1),(sat(b,2),.2,.7),(patter(r,3.2,18,-9,lambda u:(1-u)*u*4,120),.6,.6),(boom(2.,36,1.8),2.6,1.),(noise(r,1.6,40,700)*np.exp(-t_(1.6)*3),2.62,.7)),.2,3),'huge',.35,2.4)
@snd('charge',2)
def f(i):r=RG(f'ch{i}');d=.8;n=shape(noise(r,d,70,1400+900*i),[(0,0),(.9,1),(1,.2)]);return room(M((bend(n,.6,1.6),0,.8),(shape(rasp(sat(P(C(*DOGS),-7,.9),2.6),30,.6),[(0,.2),(.8,1),(1,0)]),0,1)),.12,'hall')
@snd('slam',2)
def f(i):r=RG(f'sm{i}');return verb(M((boom(1.8,40-i*4,2.4),0,1.1),(noise(r,.9,60,2400)*np.exp(-t_(.9)*6.5),0,1),(P(C('4-156993-A',0),-8,.6),0,.7),(patter(r,1.4,24,-10,lambda u:(1-u)**1.5,100),.12,.6)),'huge',.3,1.4)
@snd('void_blink',2)
def f(i):x=P(C('3-203375-A' if i else '3-203373-A',0),-14,2.2);h=P(C(*HINGE),-7,.35);return verb(M((x[::-1],0,.7),(h[::-1],0,.8),(boom(.8,50,5),len(x)/SR*.9,1)),'cave',.4,1.4)
@snd('nova',1)
def f(i):r=RG('nova');x=P(C(*SIREN),-19,1.3);return verb(M((shape(sat(x,2),[(0,0),(.5,1),(1,.6)]),0,1),(shape(bend(noise(r,2.4,200,5000),.6,1.7),[(0,0),(.95,1),(1,0)]),0,.35),(boom(2.2,38,1.8),2.2,1.2),(P(C('2-112213-B',0),-9,1.),2.2,.5)),'huge',.4,2.)
# ================= the rest of the food chain: idle, hurt, death from two sources each
CR=dict( # species: (idle sources), pitch, (hurt source, pitch), extra
 silkworm=([('4-204202-A',0,6,.9),('5-207836-D',0,9,.7)],('5-207836-C',1,8)),moonstag=([('3-163727-A',0,7,.8),('5-194899-A',1,6,.9)],('5-194899-A',0,8)),sporeback=([('2-158746-B',0,-2,1.),('2-158746-C',0,-3,1.)],('1-260640-A',0,-5)),embertort=([('1-20545-A',0,-6,1.1),('5-233312-A',1,-7,.9)],('2-158746-A',1,-10)),
 voidray=([('1-51805-C',0,-5,1.1),('1-51805-A',1,-7,1.)],('1-51805-B',0,-2)),bonehound=([('5-234145-A',0,2,.8),('4-191687-A',0,-4,1.3)],('4-199261-A',2,-3)),mirelurk=([('2-122763-B',1,-3,1.6),('5-207836-D',1,-4,1.4)],('5-207836-D',3,1)),shrieker=([('4-120160-A',0,7,.6),('5-214759-A',0,9,.5)],('4-133047-B',2,7)),
 glowsnail=([('4-188191-C',0,3,.5),('4-188191-A',0,5,.9)],('5-207836-C',1,4)),drifter=([('3-166326-A',2,-4,3.),('3-166326-A',4,-7,3.5)],('3-166324-A',1,5)),skullcrab=([('5-251426-B',1,5,1.2),('2-123712-A',1,4,1.2)],('2-123712-A',0,6)),thornboar=([('3-257858-A',0,-3,1.3),('2-166644-B',0,-4,1.)],('1-260640-A',3,-3)),
 spinebill=([('1-75162-A',1,-3,1.),('4-138344-A',0,-6,1.4)],('1-75162-A',2,2)),crystalback=([('3-94355-A',0,-14,.5),('1-51805-H',0,-13,.9)],('4-204777-B',1,-6)),cocooned=([('5-208761-A',1,-5,1.2),('5-208761-A',2,-7,1.2)],('4-154443-A',0,-6)),marionette=([('1-51805-F',1,2,.7),('1-51805-F',2,5,1.)],('3-103401-A',0,5)),
 webpriest=([('2-54962-A',0,-6,.8),('3-151081-B',0,-9,.9)],('1-211527-A',1,-9)),hoodsnake=([('1-69165-A',0,-5,2.6),('5-250753-A',1,-6,1.4)],('4-133047-B',1,3)),emberling=([('5-259514-A',0,7,.7),('4-181599-A',1,6,2.2)],('4-164243-A',2,6)),riftwalker=([('3-152007-B',2,-13,1.5),('3-152007-C',1,-14,1.1)],('3-152007-A',1,-9)),
 mimic=([('1-51805-E',2,-6,.8),('2-91912-A',0,-4,1.2)],('4-251645-A',1,-5)),gnawer=([('3-187549-B',0,6,.7),('1-9886-A',2,5,.8)],('3-187549-B',1,10)),mirequeen=([('2-122763-B',1,-9,2.4),('5-207836-D',1,-10,2.2)],('2-158746-C',0,-9)),gravewarden=([('3-103401-D',0,-10,.4),('5-191497-A',2,-9,1.3)],('3-103401-A',3,-8)),chitinknight=([('4-183882-B',0,-8,1.),('5-234145-A',0,-8,1.2)],('4-183992-A',0,-9)),
 puppeteer=([('5-259514-A',0,-3,1.3),('1-51805-D',1,-6,.8)],('5-259514-A',1,2)),rotcow=([('3-163727-A',0,-8,1.5),('2-158746-C',0,-7,1.4)],('5-194899-D',1,-4)),rotpig=([('3-233151-A',0,-7,1.2),('1-260640-A',0,-6,1.)],('3-233151-A',0,-2)),rotwalker=([('5-208761-A',2,-9,1.6),('5-250753-A',1,-8,1.4)],('4-154443-A',0,-8)),splitjaw=([('4-191687-A',0,-9,1.6),('5-207836-D',0,-6,1.2)],('4-199261-A',2,-7)),
 lungbag=([('5-250753-A',1,-10,2.6),('5-208761-A',1,-9,2.4)],('5-207836-C',1,-5)),heartroot=([('5-207836-D',1,-9,1.6),('2-122763-B',1,-10,1.4)],('5-207836-D',3,-4)),mawking=([('2-158746-A',1,-12,2.4),('5-194899-D',1,-12,2.2)],('3-163727-A',0,-10)),cicada=([('3-104761-A',0,2,.9),('5-197446-A',0,0,1.)],('5-195517-A',0,6)),skyqueen=([('3-163727-A',0,-3,1.6),('3-166326-A',2,-6,3.)],('5-194899-A',0,-4)),
 cinderbull=([('1-202111-A',0,-5,1.),('2-158746-A',1,-9,1.1)],('5-194899-D',1,-6)))
def cr(n,kind,i):
    idle,h=CR[n];r=RG(n+kind+str(i));wet=dict(voidray=.35,drifter=.4,webpriest=.35,riftwalker=.35,crystalback=.25).get(n,.1);rm='cave' if wet>.2 else 'room'
    crisp=dict(emberling='5-186924-A',cinderbull='5-186924-A',embertort='5-186924-A')
    if kind=='idle':c,k,p,l=idle[i];x=P(C(c,k),p,l);x=shape(x,[(0,.3),(.1,1),(.7,.9),(1,0)]);L=[(sat(x,1.6),0,1)]
    elif kind=='hurt':c,k,p=h;x=P(C(c,k),p+i*2,1.);x=fit(x,.55);L=[(env(rasp(sat(x,2.6),41,.35),.002,.08),0,1)]
    else:c,k,p=h;x=bend(P(C(c,k),p-3,1.8),1.1,.45,1.2);x=fit(x,1.8);L=[(env(rasp(sat(x,2.2),24,.45),.002,.25),0,1),(boom(.4,62,9),min(len(x)/SR*.8,1.1),.4)]
    d=max(len(q)/SR for q,_,_ in L)
    if n in('skullcrab','bonehound','gravewarden','chitinknight'):L.append((patter(r,min(d,.8),20,-1 if n!='skullcrab' else 5,lambda u:np.sin(u*np.pi)+.2,300),.03,.5))
    if n in('marionette','puppeteer'):L.append((patter(r,min(d,.7),9,1,lambda u:.8,350),0,.5))
    if n=='riftwalker':L=[(q[::-1] if kind=='idle' else q,s,g) for q,s,g in L]
    if n in('webpriest',):L.append((hiss(r,min(d,1.1),-3),.05,.5))
    if n in crisp:L.append((fit(P(X(crisp[n],.5,2.5),-2,1.),max(.5,d)),0,.4))
    return verb(M(*L),rm,wet,1. if wet>.2 else .3)
for s_ in CR:
    for k_,m_ in(('idle',2),('hurt',2),('death',1)):
        for j_ in range(m_):
            def mk(s,k,j):return lambda i:cr(s,k,j)
            REG[f'{s_}_{k_}'+(str(j_+1) if m_>1 else '')]=(mk(s_,k_,j_),0)
# ================= what you hear when nobody is there
def far(x,w=.6,cut_=2600):return verb(lp(x,cut_),'cave',w,2.2)
@snd('h_whisper',4)
def f(i):
    src=[X('2-54962-A',.2,2.1),C('3-166125-B',0),X('3-112557-A',2.5,4.2),X('3-112557-B',0.,1.8)][i];x=P(src,(3,-2,0,4)[i],(.9,1.4,1.,1.1)[i]);r=RG(f'w{i}');n=len(x);t=np.arange(n)/SR
    # consonants out of breath: moving vowel filters and little stops
    v=0
    for a,b,g in((500,900,1.),(1100,1900,.9),(2400,3600,.7),(5000,8500,.5)):q=np.interp(t,np.linspace(0,t[-1],9),r.uniform(.0,1.,9))**1.4;v=v+bp(x,a,b)*q*g
    st=np.interp(t,np.linspace(0,t[-1],15),(r.uniform(size=15)>.28)*1.);return verb(M((v*st,0,1),(P(v*st,-5)[:n],.03,.5)),'room',.22,.7)
@snd('h_breath',2)
def f(i):x=X('2-54961-A',.55,3.) if i==0 else X('1-30709-A',0.,2.6);return M((lp(tilt(P(x,-3,1.),2500,3),7000),0,1),(noise(RG('b'),1.,30,80),0,.12))
@snd('h_laugh',3)
def f(i):return far(P(C(*(LAUGH,('4-164243-A',0),('1-36164-A',2))[i]),(-3,-1,-6)[i],(1.1,1.2,1.6)[i]),.8,3000)
@snd('h_cry',3)
def f(i):return far(P(C(*(BABY,('4-185575-C',0),('3-151081-A',3))[i]),(-2,-4,-3)[i],1.15),.9,2400)
@snd('h_knock',3)
def f(i):c=('2-133889-A','1-81001-B','5-235644-A')[i];x=load(c);x=clean(hp(x,40),.6);E=events(x,.15,.05,.03);x=env(x[E[0][0]:E[min(3-i%2,len(E)-1)][1]],.002,.05);return verb(tilt(M((P(x,-1),0,1)),400,6),'hall',.3,1.)
@snd('h_scratch',3)
def f(i):r=RG(f'sc{i}');o=[(P(C('1-9887-B',k+i),(-3,1,-6)[i],1.3),.32*k+r.uniform(0,.08),r.uniform(.6,1)) for k in range(4)];return verb(hp(M(*o),300),'hall',.22,.8)
@snd('h_run',3)
def f(i): # someone with eight feet runs over the ceiling
    r=RG(f'ru{i}');d=(1.8,1.3,2.3)[i];return far(patter(r,d,(22,30,18)[i],-2,lambda u:np.sin(np.pi*u)**.7,250,.2),.35,4200)
@snd('h_creak',4)
def f(i):return far(P(C(*(HINGE,('3-94355-A',0),('5-191497-A',2),('2-91912-B',1))[i]),(-6,-5,-7,-4)[i],(1.2,1.,1.3,1.2)[i]),.6,3000)
@snd('h_scream',3)
def f(i):return far(P(C(*(PIGS,BABY,CAT)[i]),(-1,2,-5)[i],(1.1,.9,1.6)[i]),1.3,1900)
@snd('h_moan',3)
def f(i):return far(P(C(*(BULLS,('3-152007-B',2),HINGE2)[i]),(-9,-10,-16)[i],(1.7,1.8,1.)[i]),1.,1400)
@snd('h_drip',3)
def f(i):return verb(P(C('3-166326-A',i*2),-2,1.3),'cave',.8,1.6)
@snd('heart',1)
def f(i):t=t_(.34);a=np.sin(2*np.pi*np.cumsum(58*np.exp(-t*3)+20)/SR)*np.exp(-t*15);b=np.sin(2*np.pi*np.cumsum(66*np.exp(-t*3)+22)/SR)*np.exp(-t*19);n=lp(RG('hb').normal(size=len(t)),180)*np.exp(-t*24);return M((a+n*.6,0,1),(b+n*.4,.23,.72))
def sting(i):
    r=RG(f'sc{i}');h=[(PIGS,3,.6),(BABY,4,.5),(CAT,1,1.),(('1-51805-A',0),6,.8),(CALF,5,.6),(CROW,2,1.3)][i];x=sat(P(C(*h[0]),h[1],h[2]),4.);y=sat(P(C(*(CALF,PIGS,BABY,PIGS,BABY,CAT)[i]),-5,.8),3.);t=t_(1.5)
    st=0
    for f in(523,554,587,622,740,784):f*=r.uniform(.99,1.01);st=st+np.sin(2*np.pi*(f*2*t+.004*f*np.sin(2*np.pi*6.4*t+r.uniform(0,6))))+.6*np.sign(np.sin(2*np.pi*f*2*t))*.4
    st=bp(st,700,9000)*np.minimum(1,t*300)*np.exp(-t*2.1);return verb(comp(M((rasp(x,47,.4),0,1),(y,0,.8),(st,0,.55),(boom(1.4,46,2.4),0,1.),(noise(r,.25,900,9000)*np.exp(-t_(.25)*22),0,.7)),.16,4.),'hall',.25,1.4)
for i_ in range(6):REG[f'scare{i_+1}']=(lambda j:(lambda i:sting(j)))(i_),0
# ================= weapons and things
@snd('pw_moon',1)
def f(i):t=t_(1.8);x=sum(np.sin(2*np.pi*f*t)*np.exp(-t*k)*g for f,k,g in((659,2.,1),(988,2.6,.8),(1319,3.,.6),(1976,4.,.4),(2637,5.,.25)));return verb(M((x*np.minimum(1,t*60),0,1),(hp(P(C('1-48298-A',0),12,.4),900),0,.2)),'cave',.6,1.8)
@snd('pw_slash',2)
def f(i):r=RG(f'sl{i}');n=noise(r,.36,900,11000)*np.sin(np.pi*np.linspace(0,1,int(.36*SR))**.6)**2;return room(M((bend(n,1.3,.7),0,1),(hp(P(C('5-251426-B',0),14,1.),2500),.05,.2),(P(C('2-173618-A',0),-3,.12),.06,.12)),.12)
@snd('pw_blood',1)
def f(i):return verb(M((REG['heart'][0](0),0,1),(P(C('4-188191-B',0),-7,1.1),.1,.7),(P(X('2-54961-A',.6,2.),-7,1.),.05,.35)),'room',.18,.5)
@snd('pw_venom',1)
def f(i):r=RG('pv');return room(M((P(C('3-164595-A',0),-4,1.3),0,1),(P(X('1-17808-A',.3,1.6) if 0 else C('1-69165-A',0),-7,3.),.05,.7),(P(C('2-122763-B',2),-2,1.4),.12,.6)),.12)
@snd('pw_prism',1)
def f(i):t=t_(.9);x=sum(np.sin(2*np.pi*f*t*(1+.6*np.exp(-t*9)))*np.exp(-t*4.5)/(j+1) for j,f in enumerate((1480,2217,2960,4435)));return verb(M((sat(x,2),0,1),(P(C('5-233605-A',0),5,1.4),0,.4)),'hall',.35,1.)
@snd('pw_fire',2)
def f(i):r=RG(f'pf{i}');return verb(M((shape(noise(r,1.,90,2600),[(0,0),(.1,1),(1,0)]),0,1),(P(X('5-186924-A',.5,2.3),-3,1.),.05,.7),(boom(.9,52,4),0,.8)),'hall',.18,.6)
@snd('pw_void',1)
def f(i):return REG['void_blink1'][0](0)
@snd('pw_hole',1)
def f(i):r=RG('ph');d=4.2;t=t_(d);x=noise(r,d,30,260)*(1+.6*np.sin(2*np.pi*(1.5+t*1.1)*t));return verb(M((shape(sat(x,2.4),[(0,0),(.15,1),(.9,.9),(1,0)]),0,1),(shape(P(C(*HINGE2),-21,1.3)[::-1],[(0,0),(.9,1),(1,0)]),0,.6),(boom(1.6,34,2.),3.9,1.2)),'huge',.3,1.2)
@snd('quest',1)
def f(i):return verb(M((P(C('1-48298-A',0),-5,.9),0,1),(P(C('3-166326-A',1),-9,3.),.1,.4)),'cave',.4,2.)
@snd('altar',1)
def f(i):r=RG('al');return verb(M((P(C(*BULLS),-16,2.4),0,1),(P(C(*KR),-12,.6),.1,.6),(boom(2.4,34,1.5),.05,1),(REG['h_whisper2'][0](1),.6,.5)),'huge',.5,2.2)
def one(n):
    try:
        f,i=REG[n];x=finish(f(i),{'step_small':.10,'step_large':.14,'h_drip':.08,'h_breath':.10,'h_whisper':.10}.get(n.rstrip('0123456789'),.2 if n.startswith(('roar','boss','scare','slam','nova')) else .16));save(x,OUT+n+'.ogg',4 if n.startswith(('roar','boss_d','scare')) else 3);return n,len(x)/SR,cent(x),rms(x),None
    except Exception as e:
        import traceback;return n,0,0,0,traceback.format_exc()[-300:]
if __name__=='__main__':
    from multiprocessing import Pool
    N=[n for n in REG if len(sys.argv)<2 or any(w in n for w in sys.argv[1].split(','))]
    with Pool(2) as p:R=p.map(one,N,chunksize=2)
    B=[r for r in R if r[4]];print(len(R),'made',sum(r[1] for r in R),'s; failed',len(B))
    for b in B[:12]:print(b[0],b[4])
    if '-v' in sys.argv:
        for r in R:print(f'{r[0]:18s} {r[1]:.2f}s c{r[2]:.0f} rms{r[3]:.3f}')
