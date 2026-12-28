"""1.14: the crew the sea gave back. Coats walk about, and what lives in the collar is no longer theirs."""
from beasts20 import *
import beasts11 as F11
F11.MOB=MOB;F11.NM=NM
ramp_('oil_',150,.022,.10,.50);ramp_('nav_',246,.040,.09,.46);ramp_('brn_',95,.022,.30,.86);ramp_('gfl_',172,.13,.45,.97);ramp_('kel_',138,.055,.14,.52);ramp_('mol_',18,.050,.24,.78);ramp_('brs_',88,.080,.20,.84)
weed=lambda n,x,z,l,p='body',y=8:(n,p,(x,y,z),(6,0,0),[B(-.8,-l,-.3,1.6,l,.6,'kel_',4,'leaf',x='fringe')])
barn=lambda x,y,z:[B(x,y,z,1.6,1.2,1.6,'brn_',5,'rock',x='rim'),B(x+.4,y+1.1,z+.4,.8,.3,.8,'void',0,'smooth')]
glowp=lambda x,y,z,s=.7:B(x,y,z,s,s,s,'gfl_',7,'slime',x='glow')
def deckhand():
    # a whelk where the head was: the lip of the shell opens to the front, points of light far inside
    sh=[('shell','body',(0,9.4,-.2),(-8,0,14),[B(-3.8,0,-3.8,7.6,6,7.6,'brn_',4,'rock',x='bands'),B(-3,6,-2.4,6,2.6,5.4,'brn_',5,'rock',x='bands'),B(-2,8.6,-1.4,4,2.2,3.8,'brn_',5,'rock'),B(-1.1,10.8,-.4,2.2,1.8,2.2,'brn_',6,'rock'),B(-.5,12.6,.2,1,1.6,1,'bone',6,'bone'),
        B(-3,.8,-4.5,6,4.4,1,'void',0,'smooth'),B(-4.1,.2,-5,1.2,5.6,2.2,'mol_',6,'plate'),B(2.9,.2,-5,1.2,5.6,2.2,'mol_',6,'plate'),B(-3.4,5,-5,6.8,1.1,2.2,'mol_',6,'plate'),glowp(-1.9,3.2,-4.8,.6),glowp(-.6,2.4,-4.8,.8),glowp(1,3.4,-4.8,.6),glowp(.2,3.9,-4.8,.4),*barn(1.6,5.8,-2.8)]),
       *[(f'cl{i}','shell',(x,1,-4.6),(28,0,x*-5),[B(-.5,-4.4,-.5,1,4.8,1,'mol_',4,'plate'),B(-.35,-6.2,-.35,.7,2,.7,'mol_',6,'plate')]) for i,x in enumerate((-2,-.7,.7,2))]]
    hook=('gaff','ahR',(0,-5.2,0),(64,0,0),[B(-.5,-10,-.5,1,20,1,'umber',3,'wood'),B(-.7,9.6,-.7,1.4,4,1.4,'iron',3,'plate'),B(-.6,12.6,-2.8,1.2,1.2,2.6,'iron',4,'plate'),B(-.5,10.8,-3.2,1,2.4,.9,'iron',5,'plate')])
    F11.folk('deckhand','Матрос с того света','Deckhand of the Deep','oil_','brs_',arm='nav_',bend=(-30,-40),ex=[*sh,hook,weed('wd0',-3,-2.4,6),weed('wd1',2.4,-2.5,4.4),weed('wd2',0,2.6,7),('barn','body',(0,0,0),(0,0,0),barn(-4.4,7.6,-2.4)+barn(2.6,8.2,.4)+barn(-2.2,3,1.9))],
       idle=[w('shell',2,4,.05),*[w(f'cl{i}',0,12,.16,i*.9) for i in range(4)],w('wd0',0,6,.07),w('wd1',0,7,.06,1),w('wd2',0,6,.08,2)],clips=dict(hit=dict(armR=K([0,0,0,0],[5,-96,0,0],[8,34,0,0],[14,0,0,0]),body=K([0,0,0,0],[5,-10,0,0],[8,16,0,0],[14,0,0,0]))))
    strip('deckhand')
def ghost_captain():
    tent=[(f'tn{i}','jawb',(x,-.4,z),(r,0,x*-5),[B(-.8,-l*.55,-.8,1.6,l*.6,1.6,'mol_',4,'slime',x='spots',sp=('mol_',7))]) for i,(x,z,l,r) in enumerate(((-2.7,-1.4,7,18),(-1.4,-2.2,9.4,22),(0,-2.6,8,26),(1.4,-2.2,10,20),(2.7,-1.4,6.6,16)))]
    tent+=[(f'tm{i}',f'tn{i}',(0,-l*.5,0),(-26,0,0),[B(-.55,-l*.5,-.55,1.1,l*.54,1.1,'mol_',5,'slime')]) for i,l in enumerate((7,9.4,8,10,6.6))]
    hd=[('nau','body',(0,10.4,-.4),(-4,0,0),[B(-3.4,0,-3.4,6.8,6.4,6.8,'nav_',2,'slime',x='spots',sp=('mol_',3)),B(-3.8,1.6,-3.9,7.6,2.6,1.2,'void',0,'smooth'),glowp(-2.8,2.6,-4.2,.9),glowp(-1.2,2.1,-4.2,.7),glowp(.5,2.8,-4.2,.7),glowp(2,2.3,-4.2,.9),glowp(-.3,3.3,-4.2,.5)]),('jawb','nau',(0,.6,-1.2),(0,0,0),[]),*tent,
        ('hat','nau',(0,6,0),(-6,0,-3),[B(-5.2,0,-5.2,10.4,1.2,10.4,'black',3,'hide',x='rim'),B(-3.2,1,-3.2,6.4,3.4,6.4,'black',3,'hide'),B(-6,.8,-3.4,1.2,3.6,8,'black',4,'hide'),B(4.8,.8,-3.4,1.2,3.6,8,'black',4,'hide'),B(-4,.8,-5.8,8,3.8,1.2,'black',4,'hide'),B(-4.2,4.2,-6,8.4,.7,1.5,'brs_',5,'plate'),B(-6.2,4,-3.4,1.5,.7,8,'brs_',5,'plate'),B(4.7,4,-3.4,1.5,.7,8,'brs_',5,'plate'),B(-1.1,1.6,-6.2,2.2,2.2,.8,'gfl_',6,'slime',x='glow'),*barn(-4,1,2.4)])]
    coat=('coat','body',(0,0,0),(0,0,0),[B(-4.4,.4,-2.9,8.8,9.8,5.8,'nav_',3,'cloth',x='bands'),B(-1.6,.6,-3.3,3.2,9,.8,'oil_',4,'cloth'),*[B(s*2.6-.5,2+i*2.4,-3.5,1,1,.8,'brs_',6,'plate') for s in(-1,1) for i in range(3)],*[B(s*5.2-1.9,8.4,-3,3.8,1.6,6,'brs_',4,'plate',x='rim') for s in(-1,1)],*[B(s*5.2-1.8,6.6,-2.8+i*1.9,3.6,2,.8,'brs_',5,'cloth',x='fringe') for s in(-1,1) for i in range(3)]])
    tail=('tails','body',(0,.6,1.2),(10,0,0),[B(-4.4,-10,-.6,8.8,10.4,2,'nav_',3,'cloth',x='fringe bands')])
    hook=('hook','ahL',(0,-5,0),(0,0,0),[B(-1.4,-1.8,-1.4,2.8,2.2,2.8,'brs_',4,'plate',x='rim'),B(-.6,-5,-.6,1.2,3.4,1.2,'iron',4,'plate'),B(-.55,-6.2,-3.4,1.1,1.3,3.9,'iron',5,'plate'),B(-.5,-5.2,-4,1,2.6,1,'iron',6,'plate')])
    cut=('cutlass','ahR',(0,-5.2,0),(70,0,0),[B(-.6,-3,-.6,1.2,4,1.2,'umber',3,'hide'),B(-1.6,1,-2.4,3.2,1,4.8,'brs_',5,'plate',x='rim'),B(-.5,2,-1.4,1,9,2.8,'iron',4,'plate'),B(-.45,10.6,-.6,.9,5.4,2.6,'iron',5,'plate'),B(-.4,15.6,.6,.8,2.8,1.6,'iron',6,'plate')])
    lamp=('lamp','body',(4.8,1,1),(0,0,-8),[B(-.3,-3.4,-.3,.6,3.6,.6,'black',4,'plate'),B(-1.4,-7,-1.4,2.8,3.4,2.8,'gfl_',7,'slime',x='glow'),B(-1.7,-3.8,-1.7,3.4,.8,3.4,'black',4,'plate'),B(-1.7,-7.6,-1.7,3.4,.8,3.4,'black',4,'plate')])
    F11.folk('ghost_captain','Капитан без берега','The Shoreless Captain','nav_','brs_',arm='oil_',bend=(-20,-34),tall=1.6,ex=[*hd,coat,tail,hook,cut,lamp],idle=[w('nau',2,3,.05),*[w(f'tn{i}',0,9,.10,i*1.1) for i in range(5)],*[w(f'tm{i}',0,14,.10,i*1.1+.8) for i in range(5)],w('tails',0,4,.07),w('lamp',2,9,.06)],
       clips=dict(hit=dict(armR=K([0,0,0,0],[6,-120,0,-10],[9,40,0,10],[15,0,0,0]),body=K([0,0,0,0],[6,-12,-16,0],[9,18,18,0],[15,0,0,0]))))
    strip('ghost_captain')
def strip(n):
    m=MOB[n];q=[]
    for p in m['parts']:
        nm_=p[0]
        if nm_ in('antL','antR'):continue
        q.append(p[:-1]+([],) if nm_=='head' else p)
    m['parts']=q;m['idle']=[a for a in m['idle'] if a[0] not in('antL','antR')]
deckhand();ghost_captain()
if __name__=='__main__':
    S=Image.new('RGB',(1500,1000),(70,84,92))
    for i,(n,y,c,a) in enumerate((('deckhand',-35,None,0),('deckhand',0,None,0),('deckhand',150,None,0),('ghost_captain',-35,None,0),('ghost_captain',0,None,0),('ghost_captain',150,None,0))):q=preview(n,500,yaw=y);S.paste(q,(i%3*500,i//3*500),q)
    S.save('/tmp/m.jpg',quality=90)
