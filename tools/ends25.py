"""2.5: how the new ones go. Each in his own way, told with the small stage of ends.py."""
import sys;sys.path.insert(0,'/home/claude/work/v3')
import json
from ends import End,A
from endings import snd,fx,pt,thud,G
from moves25 import Body
G.setdefault('RUBY',0xE0304A);G.setdefault('DIAMOND',0x7CE8F8);G.setdefault('LIGHT',0xFFE9A8);G.setdefault('ENDER',0xB060F0);G.setdefault('GREEN',0x58D048);G.setdefault('DREAM',0xE070D8);G.setdefault('SEA',0x40C8A8)
V=json.load(open('voice25.json')) # whose throat
def has(s,p):return bool(s.f(p))
def drops(s,pat,t,v=(0,-1.2,0),w=(5,3,5),lag=2,out=1.,g=.42):
    for i,p in enumerate(pat.split()):
        if s.f(p):s.drop(p,t+i*lag,v,w,lag=lag,out=out,g=g)
T=lambda s:'chest' if 'chest' in s.P and s.P['chest']['parent']=='body' and s.f('arm[LR]') and s.P['armL']['parent']!='body' else 'body'
def kneel(s,L,way=1,lose='',late='',tone='DUST',hold=None): # hit, one knee, a last look up, down on the face (way 1), on the back (-1) or the side (0)
    t=T(s);s.plant(99 if way==2 else 60).m(t,0,10,r=(-16,8,0),e='o').m('arm[LR]2?',0,10,r=(-20,0,-14),mir=True,e='o').m('head',0,10,r=(-18,0,0),e='o').m(t,10,26,r=(40,-8,0)).m('body',12,28,p=(0,L*.34,0),e='i').m('arm[LR]2?',12,28,r=(34,0,10),mir=True).m('head',14,30,r=(38,0,0)).m('head',34,46,r=(-34,0,0)).m(t,34,46,r=(-10,0,0)).m('jaw|jw',34,44,r=(22,0,0)).shake(t,44,56,1.6,2.1)
    if lose:drops(s,lose,18)
    if way==2:s.m(t,58,78,r=(12,0,4)).m('head',58,78,r=(34,0,6)).m('arm[LR]2?',58,78,r=(20,0,8),mir=True) # stays on his knees
    elif way:s.m('body',58,76,r=(62*way,0,6),p=(0,L*.56,-L*.2*way),e='b')
    else:s.m('body',58,78,r=(8,0,76),p=(0,L*.5,0),e='b')
    if way!=2:s.m('leg[0-3]',60,76,r=(-34*way if way else 20,0,0)).m('arm[LR]2?',60,76,r=(-40*way,0,-30),mir=True).m('head',64,80,r=(-16*way,18,0))
    if late:drops(s,late,74,(0,-1.6,-.4),(6,4,6),lag=1,out=1.2)
    snd(s,2,V[s.n][0]+'_death',1.6,V[s.n][1]);snd(s,26,'heavy_hit',1.2,.6);fx(s,26,'RING',tone,.1,3.4,14);thud(s,71,1.7,tone,6)
def burst(s,L,tone,core='core'): # swells, cracks with light, and there is nothing
    t=T(s);s.plant(50).m(t,0,14,r=(24,0,0)).m('body',0,14,p=(0,L*.25,0)).m('head',0,14,r=(20,0,0)).shake('body|chest',12,56,2.4,2.7).m(core+'|eye',16,54,k=1.7).m('body',20,54,k=1.16).m(t,40,56,r=(-44,0,0),e='o').m('head',40,56,r=(-36,0,0),e='o').m('body',56,60,k=.02,e='i')
    for q in(16,28,38,46):fx(s,q,'BURST',tone,1.6+q*.05,2.6+q*.05,12);snd(s,q,'heavy_lift',1.2,.7+q*.012)
    snd(s,2,V[s.n][0]+'_death',1.4,V[s.n][1]);fx(s,57,'BURST',tone,3.,9,22);fx(s,57,'RING',tone,.2,12,26);pt(s,57,'explosion_emitter',3,2.5,2,.1);pt(s,58,'campfire_cosy_smoke',60,2.,3.,.06);thud(s,57,2.2,tone,8)
def crumble(s,L,tone,order,what='DUST'): # made, not born: it comes apart piece by piece
    t=T(s);s.plant(46).m(t,0,16,r=(-12,10,0),e='o').shake('body',10,44,1.8,2.4).m(t,24,44,r=(30,-10,0)).m('head',20,44,r=(26,0,0))
    drops(s,order,20,(0,-1,0),(3,2,4),lag=4,out=.9,g=.5);s.m('body',50,72,r=(14,0,10),p=(0,L*.9+14,0),e='b')
    snd(s,2,V[s.n][0]+'_death',1.5,V[s.n][1])
    for q in(20,30,40,50):snd(s,q,'heavy_hit',.9,.7+q*.006);fx(s,q,'SMOKE',what,1.5,3,26)
    thud(s,66,1.8,what,6);fx(s,68,'BURST',tone,1.,4,24)
def crab(s,L,tone,late): # the legs let go one after another, then it folds them over itself
    s.m('body',0,12,r=(-12,0,0),p=(0,-8,0),e='o').m('arm[LR]',0,12,r=(-50,0,0),e='o')
    for i in range(8):s.m(f'leg{i}',14+i*3,26+i*3,r=(0,0,24 if i%2 else -24),e='i')
    s.m('body',30,46,r=(10,0,8),p=(0,18,0),e='b').m('arm[LR]',34,48,r=(70,0,0),e='b').shake('body',48,62,1.4,2.).m('hp\\d|leg\\d',60,84,r=(0,0,0)).m('claw[LR]',60,80,r=(-30,0,0));drops(s,late,46,(0,-2,0),(6,5,6),lag=1,out=1.4)
    snd(s,2,V[s.n][0]+'_death',1.6,V[s.n][1]);thud(s,42,1.6,tone,5)
    for q in(46,54,62,70):snd(s,q,'burst',.8,1.5);fx(s,q,'SHARDS',tone,.5,3,26)
def ascend(s,L,tone,lose): # not killed: recalled
    t=T(s);s.m(t,0,20,r=(-22,0,0),e='o').m('head',0,20,r=(-24,0,0),e='o').m('arm[LR]2?',0,20,r=(-30,0,-50),mir=True,e='o').m('w[abi][LR]|[vu]a[LR]',0,26,r=(0,-34,0),mir=True,e='o').m('body',10,50,p=(0,-22,0)).shake('body',30,56,1.2,2.6);drops(s,lose,24,(0,-.6,0),(3,4,3),lag=5,out=.5,g=.2)
    s.m('body',54,80,p=(0,-60,0),k=.02,e='i');snd(s,2,V[s.n][0]+'_death',1.3,V[s.n][1])
    for q in range(6,80,8):fx(s,q,'PILLAR',tone,0,1.4+q*.02,16);pt(s,q,'end_rod',16,2+q*.05,1.6,.05)
    fx(s,78,'BURST',tone,7,9,26);fx(s,78,'RING',tone,.1,10,24);snd(s,78,'nova',1.6,1.4)
def beast(s,L,tone,late=''): # front legs, hind legs, the neck last of all
    for w in s.f('wi[LR]'):s.soft|=set(s.under(w))
    s.plant(34).m('body',0,12,r=(-12,0,0),e='o').m('head',0,12,r=(-26,0,0),e='o').m('jaw',0,12,r=(20,0,0)).m('body',14,32,r=(20,0,0),p=(0,L*.3,0),e='i').m('wi[LR]',0,20,r=(0,-30,0),mir=True,e='o').m('body',40,62,r=(-8,0,26),p=(0,L*.45,0),e='b').m('leg[0-3]',42,62,r=(-30,0,0)).m('wi[LR]',44,70,r=(0,40,24),mir=True).m('nk\\d|neck',44,74,r=(9,7,0)).m('head',50,78,r=(20,0,16)).m('jaw',70,80,r=(-16,0,0)).m('t[la]\\d',44,80,r=(4,5,0))
    if late:drops(s,late,58,(0,-1.6,0),(5,4,5),lag=2,out=1.2)
    snd(s,2,V[s.n][0]+'_death',2.,V[s.n][1]);thud(s,30,1.3,tone,5);thud(s,58,2.2,tone,8)
def wilt(s,L): # the stem goes soft, the petals one by one
    s.m('st0',0,40,r=(18,0,0)).m('st1',4,46,r=(26,8,0)).m('st2',8,52,r=(30,10,0)).m('st3',12,58,r=(34,0,0)).m('head',16,62,r=(26,0,0)).m('pa\\d|ka\\d',20,60,r=(26,0,0)).m('lf\\d',30,80,r=(30,0,0));drops(s,'pa[0-6] ka[0-6]',44,(0,-.4,0),(3,4,3),lag=4,out=.9,g=.12);s.m('tn\\d',20,70,r=(20,0,0)).m('body',80,98,k=.7)
    snd(s,2,V[s.n][0]+'_death',1.4,V[s.n][1])
    for q in range(20,90,10):pt(s,q,'cherry_leaves',26,4.-q*.03,2.,.05);fx(s,q,'SMOKE','DREAM',3-q*.02,2.5,24)
HOW=dict(mutantzombie=lambda s,L:kneel(s,L),mutantskeleton=lambda s,L:kneel(s,L,0,'handL','head ri\\d[LR][0-5] handR',tone='DUST'),skeletonking=lambda s,L:kneel(s,L,1,'grip','head coL0 pa[LR]','ENDER'),
 mutantcreeper=lambda s,L:burst(s,L,'GREEN'),creeperking=lambda s,L:burst(s,L,'DIAMOND'),mutantender=lambda s,L:kneel(s,L,1,tone='ENDER'),enderking=lambda s,L:ascend(s,L,'ENDER','grip crn'),
 mutantraider=lambda s,L:kneel(s,L,1,'bp-1 bp1 grip','pa[LR] belt'),wyrm=lambda s,L:kneel(s,L,1,'blad0','sh[LR] hoL hoR','BLOOD'),greatknight=lambda s,L:kneel(s,L,2,'blad0 grip','sh[LR] su','GOLD'),
 stockgiant=lambda s,L:kneel(s,L,1,'blad0','yk'),scarablord=lambda s,L:kneel(s,L,2,'blL blR disc','el[LR] sh[LR]','GOLD'),goldface=lambda s,L:crumble(s,L,'GOLD','hand[LR] ra\\d sh[LR] fore[LR] arm[LR] head co','DUST'),
 towerkeeper=lambda s,L:ascend(s,L,'DIAMOND','fhX fhY grip bk'),goblinshaman=lambda s,L:kneel(s,L,1,'grip blade','hat fe\\d','GREEN'),dreamflower=lambda s,L:wilt(s,L),snowape=lambda s,L:kneel(s,L,1,'','kr\\d','ICE'),
 hollowsnowman=lambda s,L:crumble(s,L,'ICE','hat hand[LR] no0 arm[LR] head sc vs0 vs1','ICE'),rubycrab=lambda s,L:crab(s,L,'RUBY','cy.*1'),diamondcrab=lambda s,L:crab(s,L,'DIAMOND','cy\\d'),goldcrab=lambda s,L:crab(s,L,'GOLD','pile co\\d'),
 mutantblaze=lambda s,L:crumble(s,L,'CINDER','o[0-7] pa[LR] hand[LR] head','CINDER'),blazeking=lambda s,L:crumble(s,L,'CINDER','grip crn o\\d pa[LR] bf hand[LR] head','CINDER'),piglinking=lambda s,L:kneel(s,L,1,'grip blade','crn pa[LR]','GOLD'),
 satan=lambda s,L:kneel(s,L,1,'grip','pa[LR] cr\\d','CINDER'),mutantangel=lambda s,L:ascend(s,L,'LIGHT','grip'),archangel=lambda s,L:ascend(s,L,'LIGHT','grip pa[LR]'),seraph=lambda s,L:ascend(s,L,'LIGHT','wh0 wh1'),
 skylord=lambda s,L:ascend(s,L,'LIGHT','grip st ha hb be'),abysslord=lambda s,L:kneel(s,L,1,tone='SEA'),islekaiju=lambda s,L:beast(s,L,'SEA','ship co\\d'),enddragon=lambda s,L:beast(s,L,'ENDER','core'))
def make(names=None):
    for n in names or HOW:
        s=End(n);L=Body(s.j['parts']).long or 40;HOW[n](s,L);s.run();s.save();print('end',n,flush=True)
if __name__=='__main__':make(sys.argv[1:])
