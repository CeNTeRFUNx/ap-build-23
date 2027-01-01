"""2.5: voices for the thirty-two lords, out of the same CC0 recordings. python3 lords.py"""
import real
from real import *
from real import rev_
ICE=((RCK,.9,1),(KEY,1.4,.6));B='monster-or-beast-sounds/**/Demon Growl*'
S=lambda *a,**k:lord(*a,**k)
S('mutantzombie',ZB,.5,YUK,.55,SLM,.7,((IMP+'Meat*',.6,1),(DUL,.7,.8)),.4,(.2,1),seed=1);S('mutantskeleton',ZS,.72,BNS,.5,BNS,.8,((BNS,.7,1),(SW,1.1,.7)),.8,(.3,1.4),hurt=BNS,seed=2);S('skeletonking',DEM,.52,ZS,.5,BNS,.5,CUT+((BNS,.6,.7),),.6,(.5,2.6),hurt=BNS,seed=4)
S('mutantcreeper',SIL,.55,SIL,.85,FIR,1.1,((IMP+'Meat*',.7,1),(FIR,1.1,.6)),.5,seed=2);S('creeperking',SIL,.42,BST,.55,FIR,.7,BLUNT,.6,(.35,1.8),seed=4);S('mutantender',ALN,.8,CALL,.9,GV,1.2,((HH,1.1,.7),(SW,.9,.8)),.4,(.5,2.2),seed=3,back=True)
S('enderking',CALL,.5,ALN,.55,GV,.6,((HH,.7,.8),(SWD,.6,.8)),.5,(.65,3),seed=1,back=True);S('mutantraider',ME,.55,ZB,.72,CHN,.7,CUT,.35,seed=5);S('wyrm',SIL,.36,DEM,.48,FIR,.6,((SWD,.5,1),(HV,1.,.9)),.5,(.5,2.6),hurt=SNL,seed=5)
S('greatknight',ZS,.5,GV,.6,MET,.6,((SWD,.5,1),(CLA,.8,.7)),.4,(.5,2.4),hurt=MET,seed=7);S('stockgiant',BEAR,.5,ME,.5,CHN,.5,BLUNT+((CHN,.7,.5),),.5,(.3,1.6),seed=3);S('scarablord',INS,.4,ZM,.55,GRIT,.5,((SWD,.9,.8),(BUG,.6,.8)),.5,(.45,2),seed=3)
S('goldface',BEAR,.42,MET,.45,RCK,.6,((IMP+'Stone*',.5,1),(MET,.6,.8)),.4,(.55,2.6),hurt=MET,seed=2);S('towerkeeper',GV,.72,MOAN,.72,KEY,.9,((HH,1.3,.6),(SW,1.1,.8)),.4,(.6,2.8),seed=6);S('goblinshaman',SNL,1.05,GV,.95,BNS,1.2,((SW,1.2,.8),(WD,1.1,.7)),.4,(.2,1),seed=2)
S('dreamflower',GV,1.25,YUK,.8,WET,.8,((WET,.7,1),(SW,.8,.7)),.4,(.5,2.2),seed=7);S('snowape',BEAR,.62,GRW,.52,RCK,1.2,ICE,.35,(.35,1.8),seed=4);S('hollowsnowman',GV,.5,MOAN,.9,KEY,1.7,ICE,.4,(.5,2.2),seed=8)
S('rubycrab',SNL,.45,BUG,.5,CLA,.7,((CR,.6,1),(CLA,.8,.7)),.5,(.25,1.2),seed=3);S('diamondcrab',SIL,.5,BUG,.45,KEY,1.6,((CR,.55,1),(KEY,1.3,.7)),.5,(.3,1.4),seed=5);S('goldcrab',BST,.5,BUG,.4,MET,.8,((CR,.5,1),(MET,.9,.7)),.5,(.3,1.4),seed=6)
S('mutantblaze',FIR,.6,ANI,.8,FIR,.9,((FIR,.9,1),(HH,1.4,.4)),.6,(.3,1.4),seed=3);S('blazeking',ANI,.52,DEM,.66,FIR,.55,((FIR,.6,1),(SWD,.6,.8)),.7,(.45,2.4),seed=3);S('piglinking','80-cc0-creature-sfx/**/grunt*',.42,ME,.5,CHN,.6,BLUNT+((MET,.7,.6),),.4,(.35,1.8),seed=1)
S('satan',DEM,.4,MV1,.42,FIR,.5,((SWD,.5,1),(HV,1.,1)),.6,(.6,3.2),hurt=DEM,seed=2);S('mutantangel',MOAN,1.35,GV,1.4,FLP,1.1,((SWD,1.3,1),(FLP,1.2,.6)),.5,(.7,3),seed=1);S('archangel',MOAN,.95,MET,.5,FLP,.8,((SWD,.9,1),(MET,1.2,.6)),.5,(.7,3.2),hurt=MET,seed=4)
S('seraph',GV,1.,'ghostmonster-sounds/**/*',1.1,FIR,1.3,((HH,1.2,.8),(FIR,1.3,.8)),.5,(.75,3.4),seed=9,back=True);S('skylord',MOAN,.48,'ghostmonster-sounds/**/*',.6,HM,.7,((HM,.9,.9),(HV,1.1,.9)),.5,(.8,4),seed=5);S('abysslord',MUD,.42,BST,.42,SLM,.5,((SLM,.5,1),(HV,1.1,.9)),.5,(.55,2.8),hurt=YUK,seed=4)
S('islekaiju',BST,.36,'cave-in/*',.8,RCK,.55,((HV,.9,1),(IMP+'Stone*',.45,1)),.5,(.5,2.8),hurt=BEAR,seed=5);S('enddragon',SIL,.42,BST,.48,FLP,.6,(('crunchy-bite/*',.5,1),(HV,1.1,.8)),.5,(.55,2.8),hurt=SNL,seed=1)
if __name__=='__main__':
    new=real.LORD[real.LORD.index('mutantzombie'):];assert len(new)==32,len(new);bad=0
    for n in new:
        for g in(n+'_idle',n+'_hurt',n+'_death',n+'_strike','roar_'+n):
            for i in range(NEWN[g]):
                try:save(f'{g}{i+1}',R[g](i),.26 if g.startswith('roar_') else .2)
                except Exception as e:print('BAD',g,i,repr(e)[:200]);bad+=1
    print(len(new),'bad',bad)
