"""1.18: forty ways to go. Front is -z, y looks down, L is +x."""
from ends import *
G=dict(MOON=0xCFE4FF,WEB=0xE9E2F4,BLOOD=0xE23A3C,VENOM=0x9BE04A,PRISM=0x8FF0E4,CINDER=0xFF8A2C,VOID=0xA060F0,SOUL=0x66F0DE,GOLD=0xFFD268,BONE=0xF0E2C0,ICE=0xA8DCFF,AMBER=0xFFB23E,JADE=0x8FE0AE,SAND=0xE6D08A,DUST=0x8A8070,DARK=0x1C1626,WOOD=0x7A5A36)
fx=lambda s,t,k,c,y=1.,z=2.,l=20:s.cue(t,'fx',k,G[c],y,z,l)
snd=lambda s,t,n,v=1.,p=1.:s.cue(t,'snd',n,v,p)
pt=lambda s,t,n,c=20,y=1.,d=.6,v=.05:s.cue(t,'pt',n,c,y,d,v)
def thud(s,t,k=1.,c='DUST',z=3.):snd(s,t,'heavy_slam',1.4*k,.7+.2*(1-k));s.cue(t,'shake',.9*k);fx(s,t,'SMOKE',c,.2,z,34);fx(s,t,'RING',c,.1,z*1.6,14)
ARMS='arm[LR]|a\\d[LR]';D={}
def d(f):D[f.__name__]=f;return f
# ---- people
@d
def butcher(s): # the hook in his own back takes his weight, he sinks round it, the pots and chains come down after
    s.plant(62).m('body',0,14,r=(-22,0,0),e='o').shake('body',4,18,3).m('body',16,34,r=(48,0,0),p=(0,9,3)).m('head|jaw',14,34,r=(26,0,10)).m('arm[LR]',4,16,r=(-70,0,-20),mir=True,e='o').m('arm[LR]',18,40,r=(66,0,20),mir=True).drop('blade',30,(-1.2,-1.4,-1),(9,2,5)).drop('meat',40,(.8,-1,1),(3,4,6)).m('body',44,60,r=(48,0,-10),p=(0,70,-8),e='b').m('leg0',62,76,r=(18,0,-14)).m('leg1',62,76,r=(10,0,16)).drop('cn\\d',58,(0,-1.5,-1),(8,3,7),lag=3,out=1.4).drop('hc0',64,(1.4,-1,0),(5,5,5))
    snd(s,30,'heavy_hit',1,.8);thud(s,57,1.2,'BLOOD',3.4);pt(s,57,'damage_indicator',14,.6,1.2,.2)
@d
def headsman(s): # the flame goes first; the body has not been told and takes one more step
    s.plant(70).m('fl\\d',0,16,k=.02,e='i').m('head',4,20,k=.02,e='i').drop('skull',10,(1.6,-2.6,-1.2),(7,3,6)).m('body',12,28,r=(0,38,0)).m('body',30,42,r=(0,-46,0)).m('armL',14,30,r=(-60,0,-14)).m('foreL',14,30,r=(-40,0,0)).m('armL',36,50,r=(50,0,10)).drop('blade',46,(-1,-.6,0),(3,0,9)).m('body',50,66,r=(-16,8,0),p=(0,9,0)).m('body',68,84,r=(-68,0,6),p=(0,70,14),e='b').m('leg[01]',70,86,r=(-46,0,8),mir=True).drop('hd\\d|hb\\d',80,(0,-1.4,0),(6,4,5),lag=1,out=1.3)
    snd(s,2,'riftwalker_death',.8,1.4);pt(s,6,'soul_fire_flame',40,3.2,.3,.06);snd(s,20,'bonehound_death',.7,.7);snd(s,48,'heavy_hit',1,1.2);thud(s,81,1.1,'SOUL')
@d
def axe_captain(s): # goes down on the axe like on a post, the banner pole snaps over him
    s.plant(96).m('body',0,18,r=(16,0,0),p=(0,14,0)).m('armR',4,18,r=(-50,0,14)).m('foreR',4,18,r=(-20,0,0)).m('armL',6,20,r=(-46,0,-20)).m('head',20,34,r=(28,0,0)).m('body',20,32,r=(-6,0,0),p=(0,-3,0)).m('body',34,48,r=(18,0,0),p=(0,10,0)).drop('pole',44,(.6,-1.2,1.2),(5,0,3)).drop('hn0[LR]',52,(0,-1.2,-.6),(6,4,4),out=.8).m('head',56,72,r=(24,0,8)).m('cp|cpb',50,80,r=(-26,0,0)).shake('body',50,62,2).m('body',74,88,r=(16,0,14),p=(0,14,-2),e='b')
    snd(s,14,'heavy_hit',1.2,.6);snd(s,46,'h_creak',1.4,.7);thud(s,56,.7,'WOOD',2);thud(s,85,1.1)
@d
def crow_captain(s): # the crows leave him one by one and there was not much else
    s.plant(60).m('body',0,12,r=(-14,0,0)).m('arm[LR]',2,16,r=(-30,0,-70),mir=True,e='o').drop('cr\\d',8,(0,-4.2,1),(0,14,0),g=-.10,lag=9,out=2.2).m('cr\\d',44,64,k=.01).m('wn[LR]',10,40,r=(0,0,-60),mir=True,k=.3).drop('hat',36,(-.6,-1.6,-.4),(2,7,3),g=.12).m('body',34,60,k=.62,p=(0,20,0)).m('head',34,56,r=(50,0,0)).m('arm[LR]',34,58,r=(60,0,56),mir=True).drop('bow',40,(-1,0,-1),(4,2,8)).m('body',62,80,r=(60,0,0),p=(0,60,0),k=.5,e='b').drop('sk\\d',54,(0,-1,0),(8,4,6),lag=2,out=1.2)
    for i in range(4):snd(s,8+i*9,'crow_captain_idle',.9,1.2+i*.12);pt(s,8+i*9,'large_smoke',16,2.,.5,.05)
    fx(s,60,'SMOKE','DARK',.6,3.4,40);thud(s,77,.6,'DARK',2)
@d
def noose_captain(s): # his own rope and hook drag him backwards and flat
    s.plant(40).m('body',0,14,r=(20,0,0),p=(0,4,0)).m('arm[LR]',4,18,r=(-120,0,16),mir=True,e='o').m('fore[LR]',4,18,r=(-60,0,0)).shake('body',14,36,4,2.).m('head',12,36,r=(-34,0,0)).m('body',36,46,r=(-104,0,0),p=(0,30,24),e='i').m('body',46,54,p=(0,60,8),e='i').m('leg[01]',38,54,r=(-70,0,6),mir=True).m('body',58,90,p=(0,0,26),e='l').m('leg[01]',58,90,p=(0,0,26),e='l').m('arm[LR]',46,60,r=(-40,0,-40),mir=True).drop('ring',50,(0,-3,1),(7,2,0))
    snd(s,8,'h_creak',1.3,.6);snd(s,34,'charge',1.2,1.4);thud(s,52,1.2);fx(s,74,'SMOKE','DUST',.2,2.4,30);snd(s,70,'h_scratch',1.2,.6)
@d
def siegebreaker(s): # the tower goes before the beast does
    s.plant(74).m('body',0,16,r=(-10,0,6)).drop('fl0|bal',12,(1.2,-2,1),(5,3,7)).m('tower',10,34,r=(0,0,30),e='i').drop('tower',34,(3.,-1.6,.6),(1,0,5),g=.34).m('body',20,40,r=(16,0,-12),p=(0,4,0)).m('neck',24,46,r=(-30,16,0),e='o').m('jaw',24,40,r=(24,0,0)).m('body',52,70,r=(-2,0,-54),p=(0,60,0),e='b').m('neck',54,76,r=(56,-16,0)).m('jaw',60,76,r=(-18,0,0)).m('leg[0-3]',74,86,r=(-24,0,0)).drop('ram',60,(0,-1.4,-2),(6,0,4))
    snd(s,8,'h_creak',1.6,.5);snd(s,30,'h_creak',1.6,.7);thud(s,44,1.2,'WOOD',4);thud(s,66,1.6,'DUST',5)
@d
def chained_king(s): # the chains he hated hold him up a while longer
    s.plant(88).m('body',0,16,r=(-26,0,0),e='o').m('arm[LR]',0,14,r=(-60,0,-46),mir=True,e='o').shake('arm[LR]',12,40,7,1.9).m('head',4,18,r=(-26,0,0)).drop('cw\\d',26,(0,-1.6,-.8),(9,5,7),lag=2,out=1.).m('jaw',8,30,r=(28,0,0)).m('body',44,60,r=(66,0,0),p=(0,6,0)).m('arm[LR]',44,58,r=(80,0,46),mir=True).m('head',44,62,r=(60,0,0)).m('abd',62,82,p=(0,40,0),e='b').m('body',66,86,r=(26,0,10)).drop('ball',44,(-1.2,-1,-1),(3,0,5)).m('bulb',64,96,k=.7)
    snd(s,14,'chained_king_hurt',1.4,.6);
    for i in range(6):snd(s,26+i*3,'heavy_hit',.5,1.7+i*.06)
    thud(s,54,.9,'DUST',2.4);thud(s,77,1.4,'WEB',4);pt(s,78,'item_cobweb',30,1.,1.6,.1)
@d
def chitinknight(s): # salutes, and the armour stands there after what was inside has gone
    s.plant(100).m('armR',2,18,r=(-40,0,20)).m('foreR',2,18,r=(-86,0,0)).m('body',2,18,r=(-5,0,0)).m('head',34,48,r=(34,0,0)).drop('blade',44,(-.4,-.2,-.8),(4,0,0)).m('armR',44,58,r=(44,0,-20)).m('foreR',44,58,r=(80,0,0)).drop('head',60,(.2,-1.6,-.7),(6,0,2)).drop('shield',66,(1,-.2,0),(0,0,6)).m('body',70,92,r=(9,0,0),p=(0,16,0),e='b')
    snd(s,18,'heavy_hit',.7,1.6);pt(s,54,'soul',16,2.6,.2,.05);snd(s,60,'riftwalker_death',.6,1.2);snd(s,68,'heavy_hit',1.2,.9);thud(s,90,.8)
@d
def puppeteer(s): # somebody cuts his strings
    s.plant(74);order=['a0L','a1R','a2L','a0R','a1L','a2R']
    s.m('a\\d[LR]',0,8,r=(-30,0,-22),mir=True,e='o')
    for i,a in enumerate(order):s.m(a,12+i*8,20+i*8,r=(64,0,22 if a[2]=='L' else -22),e='b').shake(a,20+i*8,34+i*8,14,.7,0);snd(s,12+i*8,'pw_slash',.5,1.7+i*.05);fx(s,12+i*8,'THREAD','WEB',3.2,.1,14)
    s.m('head',58,66,r=(70,0,22),e='b').drop('hat',64,(.3,-1.2,-.8),(4,2,3),g=.2).m('body',72,88,r=(26,0,16),p=(0,60,0),e='b').m('robe',74,92,k=.75).shake('head',66,80,10,.6,2)
    snd(s,58,'h_laugh',.7,.6);thud(s,85,.7,'WEB',2.4)
@d
def bride(s): # lifts, unwinds, and only the dress is left
    s.plant(0).m('body',0,40,p=(0,-22,0)).m('arm[LR]',0,26,r=(-20,0,-80),mir=True,e='o').m('a\\d[LR]',6,34,r=(0,0,-50),mir=True).m('head',4,30,r=(-40,0,0)).m('body',10,64,r=(0,540,0),e='i').m('cape|train',10,60,r=(-50,0,0)).m('a\\d[LR]|arm[LR]',50,74,k=.02).m('head',56,76,k=.02).m('body',66,92,r=(0,30,8),p=(0,70,0),e='i').m('robe',70,94,k=.8).m('leg\\d',30,60,k=.02)
    snd(s,2,'bride_idle',1.3,.7);snd(s,40,'h_scream',1.,1.);fx(s,62,'NOVA' if 0 else 'BURST','WEB',2.6,3,24)
    for t in range(16,70,9):pt(s,t,'item_cobweb',14,2.4,.8,.12)
    fx(s,90,'SMOKE','WEB',.2,2.6,36)
@d
def ashlich(s): # burns down like a candle, from the top
    s.plant(60).m('armR',0,14,r=(-60,0,10)).drop('staff',30,(-1,-.5,-1),(2,0,5)).m('orb\\d',0,30,p=(0,-14,0),k=.01).m('head',14,46,p=(0,8,0),k=.45).m('arm[LR]',26,56,p=(0,8,0),k=.35).m('body',20,88,p=(0,70,0),k=.08).m('robe',40,86,k=.8).shake('body',6,60,2.4,.9).m('leg\\d',56,86,k=.1).m('cape',10,60,r=(-46,0,0))
    for t in range(4,90,9):pt(s,t,'flame',18,2.8-t*.024,.4,.05);pt(s,t+3,'ash',24,2.4-t*.02,.6,.02)
    snd(s,6,'pw_fire',1.1,.7);snd(s,48,'pw_fire',1.,.5);fx(s,84,'SMOKE','CINDER',.4,2.4,40)
@d
def clockmaker(s): # runs backwards, faster and faster, then strikes once
    s.plant(76).m('hh',0,46,r=(0,0,-1440),e='i').m('hk|pn',0,46,r=(0,0,-2880),e='i').m('gear.*',0,48,r=(0,0,-1080),e='i').shake('body',20,50,3,2.6).m('arm[LR]',0,40,r=(-50,0,-50),mir=True,e='i').m('body',48,51,r=(-16,0,0),e='o').m('body',52,80,r=(14,0,0),p=(0,70,0),e='b').m('arm[LR]',51,60,r=(66,0,50),mir=True,e='b').drop('gear.*',50,(.4,-3.6,-1.4),(0,0,14),lag=3,out=1.6).drop('head',62,(-.4,-2,-1.2),(6,2,3)).drop('hh|hk',54,(0,-2,-2),(9,6,9),lag=2)
    for i,t in enumerate((2,11,19,26,32,37,41,44,46,48)):snd(s,t,'h_knock',.6,1.2+i*.09)
    snd(s,51,'clockmaker_death',1.2,.6);fx(s,51,'RING','GOLD',1.8,4,18);thud(s,76,.9,'GOLD')
@d
def organist(s): # plays the last chord on himself: the pipes fall out one row at a time
    s.plant(80).m('body',0,16,r=(18,0,0)).m('arm[LR]',0,16,r=(-86,0,12),mir=True,e='o').shake('fore[LR]',14,44,18,1.4,0).m('head',14,44,r=(-28,0,0)).m('body',42,52,r=(-30,0,0),e='o').m('arm[LR]',42,52,r=(-40,0,-40),mir=True,e='o').m('pipes',46,60,r=(-30,0,0),e='i').drop('pipes',58,(0,-1.2,1.6),(-4,0,0)).m('body',64,84,r=(76,0,0),p=(0,70,-4),e='b').m('leg[01]',80,92,r=(20,0,0)).m('arm[LR]',62,80,r=(-20,0,20),mir=True)
    for i,t in enumerate((14,22,30,38)):snd(s,t,'organist_strike',.9,(1.,.84,.75,.63)[i])
    snd(s,46,'roar_organist' if 0 else 'organist_death',1.3,.7);thud(s,66,1.,'GOLD',3);thud(s,81,.9)
@d
def mirrorknight(s): # cracks, and comes apart along the cracks
    s.plant(56).m('body',0,10,r=(-8,18,0),e='o').shake('body',10,16,3,3.).shake('body',26,32,4,3.).m('armR',2,14,r=(-70,0,0)).drop('sx\\d',16,(0,-1.4,-.6),(7,9,5),lag=3,out=1.8).drop('shield',24,(1.4,-.6,-.6),(0,6,8)).drop('armL',34,(1.2,-1,0),(3,2,6)).drop('padR|padL',30,(0,-1.6,0),(8,4,6),out=1.4,lag=6).drop('head',46,(0,-2.4,-.8),(5,8,2)).drop('armR',52,(-1.2,-1,0),(3,2,6)).m('body',56,72,r=(18,0,24),p=(0,70,0),e='b').m('leg0',58,72,r=(0,0,-60)).m('leg1',58,72,r=(-50,0,20))
    for t in(10,26,34,46,52):snd(s,t,'burst',.6,1.8);fx(s,t,'SHARDS','ICE',2.,1.4,20)
    thud(s,69,.8,'ICE')
@d
def voidherald(s): # his rings close on him
    s.plant(0).m('body',0,36,p=(0,-16,0)).m('ring\\d',0,30,k=2.2,e='o').m('ring0',0,80,r=(720,0,0),e='i').m('ring1',0,80,r=(0,900,0),e='i').m('ring2',0,80,r=(0,0,-720),e='i').m('ring\\d',46,78,k=.03,e='i').m('arm[LR]',0,24,r=(0,0,-86),mir=True,e='o').m('head',0,24,r=(-40,0,0)).m('body',52,82,r=(0,0,180),k=.02,e='i').m('leg\\d',52,80,k=.02,e='i').m('orb',0,60,k=2.4).m('orb',70,84,k=.02)
    snd(s,2,'pw_void',1.2,.6);snd(s,50,'charge',1.3,.7);fx(s,50,'VORTEX','VOID',2.6,4,34);fx(s,84,'BURST','VOID',3.,5,24);snd(s,84,'nova',1.4,.7);s.cue(84,'shake',1.6)
@d
def icegiant(s): # freezes from the feet, stands, breaks at the waist
    s.held=64;s.plant(62).m('body',0,20,r=(-12,14,0),e='o').m('armL',0,20,r=(-100,0,-10),e='o').m('foreL',0,20,r=(-40,0,0),e='o').m('head',2,20,r=(-24,0,0)).drop('club',12,(-1,-.6,-.6),(4,0,3)).shake('body',44,54,2.4,2.8).m('body',54,64,r=(12,-10,16),e='i').drop('body',64,(1.6,-1.,-.8),(2,1,3.4),g=.5,b=.12).drop('armL',76,(1.4,-1.6,-.4),(4,3,4)).drop('head',78,(-.6,-1.8,-1.4),(5,2,4)).drop('bd\\d|hm[LR]',70,(0,-1.6,0),(6,6,6),lag=2,out=1.4)
    for t in(6,16,26):snd(s,t,'burst',.7,1.9);fx(s,t,'SHARDS','ICE',.6+t*.05,2.,30)
    snd(s,54,'h_creak',1.6,.5);thud(s,76,1.6,'ICE',5);fx(s,76,'SHARDS','ICE',.8,4,34)
@d
def rottree(s): # a tree falls like a tree
    s.plant(46).m('body',0,30,r=(0,0,-9)).shake('body',4,30,1.6,1.1).m('arm[LR]',0,30,r=(-40,0,-60),mir=True).drop('b\\d+',10,(0,-.8,0),(5,5,5),lag=4,out=.9,g=.3).m('body',40,72,r=(0,0,112),p=(26,70,0),e='i').m('leg0',46,72,r=(0,0,60)).m('leg1',46,72,r=(0,0,84),p=(6,-6,0)).m('body',72,78,r=(0,0,-6),e='o').m('body',78,84,r=(0,0,6),e='i').m('arm[LR]',68,78,r=(40,0,30),mir=True).drop('nr',74,(1,-2,-1),(6,6,6))
    snd(s,2,'h_creak',1.5,.6);snd(s,24,'h_creak',1.6,.45);snd(s,44,'h_creak',1.8,.7);thud(s,71,1.6,'WOOD',5);pt(s,72,'spore_blossom_air' if 0 else 'cherry_leaves',1,1.);pt(s,72,'mycelium',60,1.,2.4,.1)
@d
def gravewarden(s): # kneels, roots go down, he becomes what he guarded: a green hill with antlers
    s.plant(100).m('body',4,34,r=(30,0,0),p=(0,18,0)).m('arm[LR]',4,30,r=(-60,0,-24),mir=True).m('fore[LR]',14,36,r=(-30,0,0)).m('head|neck',8,40,r=(20,0,0)).m('body',44,78,r=(16,0,0),p=(0,16,-3)).m('head',50,80,r=(-46,0,0)).m('jaw|jm.*',20,60,r=(12,0,0)).m('mb\\d.*',30,90,k=1.35).m('ant.*|a[tbcde][LR]',50,90,k=1.12)
    snd(s,2,'gravewarden_death',1.2,.6);snd(s,34,'h_creak',1.5,.5);thud(s,30,.9)
    for t in range(40,96,8):pt(s,t,'composter',22,.6+(t-40)*.02,1.2,.04)
    fx(s,60,'RING','JADE',.1,5,40);snd(s,78,'heart',1.2,.5)
@d
def pyremarshal(s): # the fire inside asks to be let out
    s.plant(86).m('body',0,12,r=(-20,0,0),e='o').shake('body',10,58,3,2.2).m('abd',8,58,k=1.5).m('arm[LR]',6,20,r=(-30,0,-50),mir=True,e='o').drop('halberd',22,(-1,-1,-1),(5,0,4)).m('abd',58,62,k=.35,e='o').drop('cp\\d.*|cpe',58,(0,-2.4,1.4),(8,6,5),out=1.8,lag=1).m('body',60,76,r=(66,0,0),p=(0,40,-4),e='b').m('head',60,76,r=(20,0,14)).m('arm[LR]',62,76,r=(-40,0,40),mir=True)
    for t in range(8,58,7):pt(s,t,'lava',4+t//10,1.6,.8,.1);snd(s,t,'pw_fire',.4+t*.012,.6+t*.012)
    fx(s,59,'BURST','CINDER',1.6,5.5,26);fx(s,59,'PILLAR','CINDER',.1,2.4,40);snd(s,59,'nova',1.6,.6);s.cue(59,'shake',2.);thud(s,73,1.,'CINDER')
@d
def cinderbull(s): # goes out: from fire to coal, on its knees like at a trough
    s.plant(100).m('body',0,10,r=(10,0,0),e='o').shake('neck',4,26,6,1.2,1).m('body',18,36,r=(16,0,0),p=(0,8,-1)).m('neck',18,40,r=(24,0,0)).m('body',52,68,r=(-20,0,14),p=(0,30,0),e='b').m('neck',54,74,r=(12,18,20)).m('jaw',60,76,r=(18,0,0)).m('mn\\d|sp\\d',20,90,k=.2).drop('horn[LR]',70,(0,-1.6,-1),(5,4,3),out=1.).m('tail',30,60,r=(-40,0,0))
    snd(s,8,'cinderbull_hurt',1.2,.6);thud(s,33,.9,'CINDER')
    for t in range(20,96,8):pt(s,t,'campfire_cosy_smoke',5,1.6,.9,.02)
    thud(s,65,1.3,'DARK',4);snd(s,72,'pw_fire',.8,.4)
@d
def ghost_captain(s): # the sea takes him back through the deck
    s.plant(0).m('hat',0,20,p=(0,-6,0)).drop('hat',20,(.2,-.4,0),(0,5,2),g=.05).m('arm[LR]',0,20,r=(-150,0,-14),mir=True,e='o').m('body',0,16,r=(-18,0,0)).shake('body',16,70,3,.8).m('body',20,92,p=(0,64,0),e='i').drop('lamp',34,(.8,-1.2,-1),(3,3,3)).drop('cutlass',46,(-.6,-2.4,-.4),(8,0,2)).m('nau',30,70,r=(-40,0,0));s.floor=999
    snd(s,2,'riftwalker_idle',1.,.6);
    for t in range(14,96,9):pt(s,t,'splash',40,.1,1.,.2);pt(s,t+4,'bubble_pop',10,.4,.8,.05)
    fx(s,30,'RING','SOUL',.05,4,60);snd(s,60,'h_moan',1.2,.6)
# ---- crowns with many legs
@d
def pharaoh(s): # opens the wings once more, the sun goes out in his hand, he folds himself into a scarab
    s.plant(100).m('body',0,20,r=(-34,0,0),p=(0,-6,0),e='o').m('wing[LR]',0,20,r=(0,-30,-60),mir=True,e='o').m('sun',0,24,p=(0,-10,0),k=1.8,e='o').m('sun',34,46,k=.02,e='i').drop('staff',38,(-1,-1,-1),(4,0,4)).m('wing[LR]',46,62,r=(0,30,60),mir=True).m('body',46,72,r=(48,0,0),p=(0,60,0),e='b').m('head',50,74,r=(56,0,0)).m('arm[LR]',48,74,r=(-20,0,34),mir=True).m('fore[LR]',48,74,r=(-60,0,0))
    snd(s,2,'pharaoh_idle',1.2,.6);fx(s,22,'RUNE','GOLD',3.4,4,26);snd(s,44,'pw_hole',1.,.6);fx(s,45,'BURST','GOLD',3.4,2.4,20);thud(s,68,1.2,'SAND',4);pt(s,68,'white_ash',60,1,2,.05)
@d
def deadlamp(s): # flickers three times
    s.plant(0).m('body',0,30,p=(0,-10,0)).m('lamp|lantern',4,8,k=.3).m('lamp|lantern',9,13,k=4).m('lamp|lantern',22,26,k=.3).m('lamp|lantern',27,31,k=3.6).m('lamp|lantern',44,48,k=.02).m('wing[LR]|case[LR]',0,30,r=(0,0,-30),mir=True,e='o').shake('body',0,46,5,.7).m('body',46,66,r=(24,0,150),p=(4,80,0),e='i').m('wing[LR]|case[LR]',50,70,r=(0,0,50),mir=True).m('leg\\d',66,88,r=(-50,0,0)).m('shin\\d',66,88,r=(70,0,0)).m('arm[LR]',62,86,r=(-70,0,20),mir=True)
    for t in(4,22,44):snd(s,t,'pw_hole',.7,1.5);pt(s,t,'smoke',12,2.,.4,.03)
    for t in(9,27):snd(s,t,'burst',.5,1.9);fx(s,t,'BURST','AMBER',2.,1.6,10)
    thud(s,64,.9,'DARK')
@d
def mothqueen(s): # climbs toward a light that is not there, her wings turn to dust on the way
    s.plant(0).m('body',0,54,p=(0,-34,0),e='io').shake('wing[LR]',0,56,30,1.5,1).shake('hind[LR]',0,56,24,1.5,1).m('head',0,30,r=(-50,0,0)).m('arm[LR]',4,34,r=(-150,0,-10),mir=True).m('wing[LR]',30,60,k=.05,e='i').m('hind[LR]',38,62,k=.05,e='i').m('tr\\d.*',30,62,k=.2).m('body',62,86,r=(-80,30,0),p=(0,110,6),e='i').m('leg\\d',62,84,r=(-60,0,0),e='i').m('arm[LR]',62,80,r=(40,0,-40),mir=True)
    snd(s,0,'mothqueen_idle',1.2,.7)
    for t in range(6,64,6):pt(s,t,'white_ash',40,2.4+t*.03,1.4,.05)
    fx(s,60,'BURST','MOON',5.,3,30);thud(s,84,.8,'MOON',2.6)
@d
def skyqueen(s): # a wing tears and she comes down in a spiral
    s.plant(0).m('body',0,14,r=(-16,0,0),p=(0,-12,0),e='o').shake('wing[LR]|hind[LR]',0,24,30,2.,2).drop('wingR',18,(-1.4,-1.8,1.2),(0,4,2),g=.05).shake('wingL|hindL',24,58,34,2.2,2).m('body',18,64,r=(24,760,-34),p=(0,56,0),e='i').m('ab\\d',18,60,r=(14,0,0)).m('body',64,72,r=(-10,0,-100),p=(0,30,0),e='b').m('leg\\d',62,86,r=(-30,0,0),lag=1).drop('gem',66,(.4,-3,-1),(4,5,3)).m('wingL|hind[LR]',64,80,r=(0,0,26))
    snd(s,16,'pw_slash',1.2,.7);snd(s,20,'skyqueen_death' if 0 else 'mothqueen_death',1.2,1.3);thud(s,64,1.5,'GOLD',5);snd(s,70,'burst',.8,1.6)
@d
def swarmqueen(s): # her brood carries on moving after she has stopped
    s.plant(56).m('body',0,14,r=(-26,0,0),e='o').m('jaw[LR]',2,14,r=(0,-30,0),mir=True).shake('seg\\d',10,96,7,1.1,1).m('seg\\d',20,56,k=1.05,r=(15,0,0)).m('body',40,56,r=(34,0,0),p=(0,60,0),e='b').m('head',40,58,r=(30,0,12)).m('leg\\d',58,84,r=(0,0,0)).m('wing[LR]|hind[LR]',30,56,r=(0,0,40),mir=True).drop('wingL',60,(1,-1.2,1),(0,3,3),g=.12)
    snd(s,10,'swarmqueen_death',1.2,.6);thud(s,54,1.3,'AMBER',4)
    for t in range(62,98,7):snd(s,t,'egg_hatch',.7,.9);pt(s,t,'item_slime',14,.6,1.6,.1)
@d
def tidelord(s): # turns over and the tide goes out of him
    s.plant(16).m('body',0,12,p=(0,-8,0),r=(-20,0,0),e='o').shake('leg\\d',10,60,14,2.4,1).m('body',12,34,r=(10,0,172),p=(0,60,0),e='b').m('arm[LR]',30,60,r=(0,30,0),mir=True).m('seg\\d',34,70,r=(-16,0,0)).m('leg\\d',56,84,r=(0,0,0)).m('shin\\d',56,84,r=(0,0,-60),mir=False)
    snd(s,10,'tidelord_death',1.2,.6);thud(s,31,1.4,'ICE',4)
    for t in range(30,96,8):pt(s,t,'splash',50,.3,1.6,.2);pt(s,t,'bubble_pop',8,.8,1.,.05)
@d
def elderpede(s): # the wave that always ran down it runs once more, and each ring stays where the wave leaves it
    s.plant(0).m('body',0,16,p=(0,-10,0),r=(-50,0,0),e='o').m('head',0,16,r=(20,0,0)).shake('body',4,18,4);n=len(s.f('seg\\d+'))
    s.m('seg0',0,16,r=(46,0,0),e='o').m('body',20,32,r=(50,0,26),p=(0,30,0),e='b').m('seg0',20,32,r=(-46,0,0),e='b')
    for i in range(n):s.m(f'seg{i}',30+i*5,40+i*5,r=(0,13*(-1)**(i//3),24*(1 if i==1 else 0)),e='o');s.m(f'leg{i}',30+i*4,40+i*4,r=(0,0,0))
    s.shake('leg\\d+',0,90,20,2.,1)
    for i in range(8):snd(s,30+i*6,'elderpede_strike',.5,1.4-i*.07);fx(s,30+i*6,'SMOKE','DUST',.2,1.4,20)
    thud(s,29,1.,'DUST',3)
@d
def hydra(s): # the outer heads die first and the middle one watches
    s.plant(100).m('n1',4,22,r=(-40,20,0),e='o').m('m1',4,22,r=(-20,0,0)).m('n1',24,38,r=(86,16,0),e='b').m('m1|h1',24,42,r=(24,0,16)).m('n2',20,38,r=(-44,-20,0),e='o').m('n2',42,56,r=(90,-16,0),e='b').m('m2|h2',42,60,r=(24,0,-16)).m('n0',24,30,r=(0,40,0)).m('n0',40,46,r=(0,-80,0)).m('n0',60,74,r=(-36,40,0),e='o').m('jaw',62,74,r=(40,0,0)).m('n0',76,90,r=(84,0,0),e='b').m('m0|head',76,92,r=(14,0,10)).m('jaw',88,96,r=(-26,0,0)).m('body',44,90,p=(0,22,0)).m('wi\\d.*|wl',40,90,r=(0,0,0),k=.8)
    snd(s,8,'hydra_hurt',1.1,.9);thud(s,35,.9,'VENOM',3);snd(s,24,'hydra_hurt',1.1,.75);thud(s,53,.9,'VENOM',3);snd(s,62,'hydra_death',1.5,.6);thud(s,87,1.4,'VENOM',4)
@d
def mirequeen(s): # swells, thinks better of it, and is a puddle
    s.soft|=set(s.under('jaw'));s.m('body|head',0,20,k=1.24,e='o').m('jaw',4,20,r=(-6,0,0)).shake('body|head',8,24,3,2.6).m('jaw',24,30,r=(46,0,0),e='o').m('tongue',24,34,r=(20,0,0),p=(0,0,-6)).m('body',28,84,k=.42,p=(0,60,0)).m('head',28,84,k=.55).m('leg.*',26,70,r=(0,0,0),k=.7).drop('crown',50,(.2,-1.4,-1.2),(5,2,3)).m('ut',30,60,k=.2)
    snd(s,2,'mirequeen_idle',1.2,.6);snd(s,24,'mirequeen_death',1.4,.6);fx(s,26,'SPLASH','VENOM',.6,4,24)
    for t in range(28,92,8):pt(s,t,'item_slime',26,.8,1.6,.12);snd(s,t,'burst',.4,.7)
    fx(s,60,'RING','VENOM',.05,5,60)
@d
def mawking(s): # the mouth closes on itself
    s.plant(60).m('jaw',0,18,r=(46,0,0),e='o').m('head',0,18,r=(-24,0,0),e='o').m('body',0,18,r=(-16,0,0)).m('ten\\d|tez\\d',0,30,r=(-30,0,0),lag=1).shake('jaw',18,40,5,2.6,0).m('tongue',14,40,p=(0,0,-8)).m('jaw',42,46,r=(-70,0,0),e='i').m('head',42,46,r=(40,0,0),e='i').m('head',50,86,k=.5,r=(30,0,0),e='i').m('body',50,88,k=.62,r=(26,0,0),p=(0,70,0),e='i').m('arm[LR]',40,60,r=(-60,0,24),mir=True).m('ten\\d',50,86,r=(60,0,0),k=.4)
    snd(s,4,'roar_mawking',1.3,.7);snd(s,45,'heavy_hit',1.6,.5);s.cue(45,'shake',1.4);snd(s,60,'mawking_death',1.1,.5);fx(s,84,'SMOKE','BLOOD',.4,3,40)
@d
def progenitor(s): # one leg after another, and the heart is the last thing to stop
    s.plant(100);O=[0,5,2,7,1,4,3,6]
    s.m('body',0,14,r=(-16,0,0),p=(0,-8,0),e='o').m('arm[LR]',0,16,r=(-70,0,-30),mir=True,e='o').m('jaw',2,16,r=(34,0,0))
    for i,q in enumerate(O):s.cue(16+i*6,'snd','heavy_hit',.7,.8);s.m('body',16+i*6,23+i*6,r=(1.5,0,(5 if q%2 else -5)),p=(0,7,0),e='b')
    s.m('hrt',10,16,k=1.4).m('hrt',30,36,k=.8).m('hrt',44,50,k=1.35).m('hrt',84,96,k=.4).m('head',40,74,r=(14,0,0)).m('arm[LR]',44,70,r=(70,0,30),mir=True).m('ten\\d|tez\\d',30,80,r=(24,0,0)).m('body',70,84,r=(12,0,0),p=(0,40,0),e='b')
    snd(s,2,'progenitor_death',1.6,.6)
    for t in(12,24,38,54,72,90):snd(s,t,'heart',1.6,.8-t*.003);fx(s,t,'RING','BLOOD',1.4,3.4,16)
    thud(s,80,2.,'BLOOD',7)
# ---- beasts
@d
def jungle_king(s): # sits down first, like a king, and only then lies
    s.plant(100).m('neck',0,14,r=(-26,0,0),e='o').m('jaw',0,14,r=(30,0,0)).m('body',14,34,r=(-26,0,0),p=(0,6,2)).m('neck',22,40,r=(34,0,0)).m('jaw',16,30,r=(-26,0,0)).drop('crown',44,(.3,-1.6,-1.2),(4,1,3)).m('body',50,72,r=(27,0,0),p=(0,40,0)).m('neck',56,80,r=(30,0,0)).m('neck|head',78,92,r=(4,10,16)).m('tail',20,70,r=(-20,24,0)).shake('tail2|tail',60,84,8,.5,1)
    snd(s,2,'jungle_king_death',1.3,.7);snd(s,52,'jungle_king_idle',1.,.5);snd(s,56,'heavy_hit',.8,1.6);thud(s,68,1.2)
@d
def snow_moose(s): # legs give, the antlers catch the ground and hold the head up
    s.plant(60).m('neck',0,14,r=(-30,0,0),e='o').m('body',10,30,r=(18,0,0),p=(0,16,0)).m('neck',16,34,r=(40,0,0)).shake('body',30,44,2.4).m('body',44,62,r=(-14,0,-62),p=(0,70,0),e='b').m('neck',46,66,r=(10,0,-14)).m('head',50,66,r=(0,0,34)).m('leg0|leg2',60,78,r=(-14,0,20)).m('leg1|leg3',60,78,r=(16,0,-6)).drop('antR',62,(-1,-1.6,-1),(2,3,5))
    snd(s,2,'moonstag_death',1.4,.6);thud(s,28,.9,'ICE');thud(s,58,1.5,'ICE',5);snd(s,62,'heavy_hit',1.,.7);pt(s,58,'snowflake',80,1.,2.4,.1)
@d
def croc_king(s): # the death roll
    s.plant(8).m('jaw',0,12,r=(40,0,0),e='o').m('neck|head',0,12,r=(-20,0,0),e='o').m('body',10,62,r=(0,0,720),p=(0,8,0)).m('body',10,16,p=(0,-14,0)).m('jaw',40,62,r=(-30,0,0)).m('body',62,76,r=(0,0,178),p=(0,30,0),e='b').m('tail|tail\\d',10,60,r=(0,16,0)).m('tail\\d',60,80,r=(0,-10,0)).m('leg\\d',62,86,r=(-20,0,0)).drop('crown',34,(1.6,-2,-1),(6,3,4))
    snd(s,2,'croc_death',1.4,.6)
    for t in(24,38,52):thud(s,t,.7,'DUST',3)
    thud(s,72,1.4,'DUST',5)
@d
def tyrant_rex(s): # staggers three steps, then the whole length of him
    s.plant(62).m('neck',0,12,r=(-34,0,0),e='o').m('jaw',0,12,r=(36,0,0)).m('body',12,24,r=(6,12,10)).m('body',26,38,r=(0,-24,-20)).m('body',40,52,r=(4,12,16)).m('neck',14,40,r=(40,0,0)).m('jaw',30,50,r=(-24,0,0)).m('body',54,72,r=(6,0,76),p=(0,90,0),e='b').m('neck|neck2',60,76,r=(-6,0,8)).m('jaw',72,84,r=(20,0,0)).m('leg0',62,80,r=(-20,0,-20)).m('leg1',62,80,r=(24,0,-30)).m('tail\\d?',56,80,r=(0,6,0)).shake('tail\\d',74,92,3,.8,1).m('arm[LR]',60,80,r=(30,0,0))
    snd(s,2,'large_death',1.8,.7)
    for t in(24,38,52):snd(s,t,'heavy_slam',1.1,.8);s.cue(t,'shake',.7)
    thud(s,69,2.4,'DUST',8)
@d
def titanoboa(s): # tightens round nothing
    n=len(s.f('seg\\d+'));s.m('neck',0,14,r=(-30,0,0),e='o').m('jaw',0,14,r=(46,0,0),e='o').m('seg\\d+',12,56,r=(0,19,0),lag=.6).shake('neck',12,50,10,.7,1).m('neck',52,68,r=(66,0,18),p=(0,2,0),e='b').m('neck2',52,68,r=(24,0,0),e='b').m('head',52,70,r=(-28,0,60),e='b').m('jaw',60,76,r=(-20,0,0)).m('seg\\d+',62,96,r=(0,-7,0),lag=.4).m('tongue',60,76,p=(0,0,-5))
    snd(s,2,'hoodsnake_death',1.6,.5);snd(s,30,'h_creak',1.2,.5);thud(s,65,1.4,'DUST',4)
# ---- the sea
SEA=lambda s,c='ICE':[pt(s,t,'bubble',40,1.5,2.4,.2) for t in range(4,98,8)]
@d
def megalodon(s): # rolls belly up and the light leaves with it
    s.floor=999;s.m('jaw',0,14,r=(26,0,0),e='o').m('body',0,14,r=(-16,0,0),e='o').shake('tail|tail2|fluke',0,50,16,.9,1).m('body',20,76,r=(20,30,176)).m('body',56,100,p=(0,60,0),e='i').m('tail|tail2',50,96,r=(12,0,0)).m('jaw',60,90,r=(-14,0,0))
    snd(s,2,'megalodon_death',1.8,.6);SEA(s);fx(s,30,'SMOKE','BLOOD',1.6,6,60);snd(s,60,'h_moan',1.6,.4)
@d
def kraken(s): # every arm lets go of what it held
    s.floor=999;s.m('mantle',0,16,k=1.16,e='o').m('mantle',22,80,k=.66).m('lid[LR]',30,70,r=(60,0,0)).m('arm\\d_[1-6]',0,20,r=(-16,0,0),e='o').m('arm\\d_[1-6]',26,84,r=(30,0,0)).shake('arm\\d_[2-5]',4,60,10,1.1,2).m('body',40,100,p=(0,40,0),r=(0,60,16),e='i')
    snd(s,2,'kraken_death',1.8,.6);SEA(s);fx(s,24,'SMOKE','DARK',2.,8,70);fx(s,40,'SMOKE','DARK',1.,8,70);snd(s,70,'heart',1.4,.5)
@d
def abyssal(s): # the lure is the last to go out
    s.floor=999;s.m('jaw',0,20,r=(40,0,0)).m('jaw',34,60,r=(-34,0,0)).shake('tail|tail2|fluke',0,40,14,1.2,1).m('body',16,80,r=(50,0,70),p=(0,40,0),e='i').m('lure0|lure1',30,70,r=(20,0,0)).m('lure2',40,46,k=.4).m('lure2',50,56,k=2.2).m('lure2',84,92,k=.02)
    snd(s,2,'orca_death',1.4,.5);SEA(s);snd(s,88,'pw_hole',1.,.6)
@d
def hunter(s): # the mask comes off and there is no face to remember
    s.plant(48).m('body',0,16,r=(-24,0,0),p=(0,-4,0),e='o').shake('mask',10,26,8,2.6).drop('mask',28,(0,-2.2,-1.6),(6,2,3)).m('head',30,44,r=(-30,0,0)).m('body',44,58,r=(24,0,160),p=(0,60,0),e='b').m('leg\\d',56,82,r=(0,0,0)).m('shin\\d',54,84,r=(0,0,0),k=.9).shake('leg\\d',58,84,8,2.2,0).m('tail',50,80,r=(-20,0,0))
    snd(s,4,'large_death',1.2,.8);snd(s,28,'burst',.8,1.3);pt(s,30,'large_smoke',24,1.2,.3,.04);thud(s,56,1.)
@d
def keeper(s): # the light turns once more; then the tower that he is comes down stone by stone
    s.plant(0).m('head',0,30,r=(0,360,0),e='io').m('arm[LR]',0,16,r=(-60,0,-30),mir=True,e='o').shake('body',20,46,2.6,2.4).drop('pole',26,(-.8,-.6,-.6),(3,0,4)).m('body',30,48,r=(0,0,-10)).drop('head',46,(1.6,-2.2,-1),(3,2,5)).drop('armL',52,(1.2,-1,0),(4,2,5)).drop('ar2L|ar2R',56,(0,-1,-.6),(5,3,4),out=1.).m('body',50,74,r=(66,0,-20),p=(0,70,0),e='b').m('h\\d|g\\d',46,72,k=.1)
    snd(s,2,'keeper_idle',1.4,.7)
    for t in(4,14,24):fx(s,t,'BURST','CINDER',4.,2.4,14)
    snd(s,46,'h_creak',1.6,.5);thud(s,68,1.6,'DUST',5);fx(s,70,'BURST','CINDER',.6,2,30);snd(s,86,'pw_hole',1.2,.5)
@d
def wreckback(s): # the ship he stole goes down at last, with him under it
    s.plant(72).m('body',0,14,r=(-14,0,0),p=(0,-6,0),e='o').m('arm[LR]',0,14,r=(-40,0,0),e='o').m('claw[LR]',0,14,r=(0,-30,0),mir=True).drop('mast',22,(1.8,-1.4,1),(1,0,4)).m('body',20,36,r=(8,0,12),p=(0,8,0)).m('body',38,54,r=(8,0,-22),p=(0,8,0)).m('ship',40,60,r=(-6,0,-26),e='i').drop('ship',60,(-1.6,-1.8,.6),(1,0,3)).m('body',60,76,r=(-2,0,10),p=(0,60,0),e='b').m('arm[LR]',60,78,r=(50,0,0),e='b').m('eye[LR]',70,88,r=(40,0,20),mir=True).shake('mp\\d',10,96,16,.8,0)
    snd(s,2,'wreckback_death',1.6,.8);snd(s,20,'h_creak',1.8,.5);thud(s,38,1.2,'WOOD',5);thud(s,73,2.,'DUST',8);pt(s,74,'splash',120,.6,3,.3)
@d
def fateweaver(s): # unravels: thread by thread, leg by leg, until only the mask looks up
    O=[2,5,0,7,3,4,1,6];s.plant(100).m('torso',0,16,r=(-16,0,0),e='o').m('head',0,16,r=(-30,0,0),e='o').m('ar[LR]|as[LR]',0,18,r=(-60,0,40),mir=True,e='o').shake('torso|head',12,60,5,1.7)
    for i,q in enumerate(O):s.m(f'leg{q}',18+i*5,32+i*5,k=.04,e='i');snd(s,18+i*5,'pw_slash',.7,1.5+i*.05);fx(s,18+i*5,'THREAD','WEB',3.4,.2,20);s.m('body',18+i*5,28+i*5,r=(1.4,0,4 if q%2 else -4),p=(0,3,0))
    s.m('v\\d',20,70,k=.1).m('tail',24,76,k=.3).m('ar[LR]|as[LR]|arf[LR]|asf[LR]',50,78,k=.2).m('body',60,82,p=(0,80,0),r=(10,0,0),e='b').drop('head',70,(0,-1.4,-1.6),(2,1,3)).m('torso|body',72,92,k=.3)
    snd(s,2,'fateweaver_death',1.8,.8);snd(s,60,'h_scream',1.3,.8)
    for t in range(20,96,6):pt(s,t,'item_cobweb',24,2.6-t*.02,1.6,.1)
    thud(s,79,1.2,'WEB',6);fx(s,90,'RING','WEB',.1,9,40)
def make(names=None):
    for n,f in D.items():
        if names and n not in names:continue
        if not os.path.exists(A+n+'.json'):print('no',n);continue
        s=End(n);f(s);s.run();s.save()
if __name__=='__main__':
    make(sys.argv[1:]);print(len(D),'endings')
