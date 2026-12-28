"""1.17: everything drawn again or given the new surfaces, in one place."""
from beasts23a import *
import arach23,evolve
from arach23 import KINDS,VAR,CHOSEN
for n_ in KINDS:MOB[n_]=VAR[n_,KINDS[n_][0]]
evolve.run(MOB,evolve.ordinary(MOB,set(CHOSEN)|set(KINDS)))
import oldest
oldest.run()
import isles23
for k_,v_ in isles23.PICK.items():MOB[k_]=isles23.VAR3[k_,v_]
BOSS=BOSS+['keeper','wreckback','fateweaver']
# 1.19: what wears a neighbour. Folded away it is a villager with his back to you; the legs were never his
ramp_('fsk_',62,.040,.34,.80);ramp_('frb_',62,.050,.17,.50);ramp_('flg_',40,.030,.08,.40)
def falseface():
    up=[]
    for s,L in((1,'L'),(-1,'R')):
        for i,(ry,rz_,z,l) in enumerate(((-38,52,-.6,12),(4,58,1.2,13),(44,50,2.4,12))):
            up+=[(f'lg{i}{L}','body',(s*2.6,7.6-i*.8,z),(0,-s*ry,-s*rz_),[N(-.9,0,-.9,1.8,l,1.8,'flg_',3,'chit'),N(-1.2,l-1.6,-1.2,2.4,2.2,2.4,'flg_',5,'chit')]),(f'ls{i}{L}',f'lg{i}{L}',(0,l,0),(0,0,-s*(180-rz_-14)),[N(-.7,0,-.7,1.4,11,1.4,'flg_',4,'chit'),N(-.5,10.6,-.5,1,11,1,'flg_',3,'chit'),N(-.3,21.2,-.3,.6,3.2,.6,'bone',5,'bone')])]
    face=[N(-4,0,-4,8,10,8,'fsk_',4,'skin'),N(-3,5.6,-4.3,2.2,2.2,.5,'pit',1,'cloth'),N(.8,5.6,-4.3,2.2,2.2,.5,'pit',1,'cloth'),N(-1,1.6,-6,2,4.2,2.2,'fsk_',5,'skin'),N(-3.4,8,-4.5,6.8,.8,.8,'umber',3,'fur'),N(-4.1,8.6,-3.4,8.2,1.6,7.6,'umber',3,'fur')]
    mob('falseface',(.8,1.95),'Подражатель','The Mimicker',[
      ('body',None,(0,18,0),(10,0,0),[N(-4,0,-3,8,12,6,'frb_',4,'cloth'),N(-4.4,-5.4,-3.4,8.8,7,6.8,'frb_',3,'cloth',rag=1),N(-1.4,1,-3.5,2.8,10,.7,'umber',4,'cloth'),N(-4.3,3.4,-3.3,8.6,1.2,6.6,'umber',2,'cloth')]),
      ('arms','body',(0,8.6,-1.4),(38,0,0),[N(-6.6,-6,-2,3,7.6,4,'frb_',3,'cloth'),N(3.6,-6,-2,3,7.6,4,'frb_',3,'cloth'),N(-3.8,-6.2,-2,7.6,3.6,4,'frb_',5,'cloth')]),
      ('neck','body',(0,11.6,0),(24,0,0),[N(-1.1,0,-1.1,2.2,6.2,2.2,'flg_',4,'chit'),N(-1.5,1.2,-1.5,3,.9,3,'flg_',5,'chit'),N(-1.5,3.6,-1.5,3,.9,3,'flg_',5,'chit')]),
      ('head','neck',(0,5.6,0),(-30,0,9),face),
      ('jaw','head',(0,1.6,-3),(28,0,0),[N(-3.6,-4.6,-1.1,7.2,4.6,4,'fsk_',3,'skin'),N(-2.8,-3.6,-1.3,5.6,3.8,.5,'pit',1,'cloth'),*[N(-2.6+i*1.3,-1.4-(i%2)*.7,-1.8,.6,2.2,.6,'bone',6,'bone') for i in range(5)]]),
      *[(f'leg{L}','body',(s*2,0,0),(8,0,s*4),[N(-1.7,-11.8,-1.7,3.4,7.6,3.4,'umber',3,'cloth'),N(-1.8,-12.2,-2.4,3.6,1.8,4.4,'black',4,'hide')]) for s,L in((1,'L'),(-1,'R'))],*up],
      idle=[w('body',3,.35,.09),w('head',2,5,.05),w('jaw',0,5,.13),w('legL',0,5,.07),w('legR',0,5,.07,1.4)],
      walk=[*[w(f'lg{i}{L}',1,17,1.5,((i+(L=='R'))%2)*3.14) for i in range(3) for L in 'LR'],*[w(f'ls{i}{L}',2,9,1.5,((i+(L=='R'))%2)*3.14+1.3) for i in range(3) for L in 'LR'],w('head',2,7,.75),w('legL',0,9,.75),w('legR',0,-9,.75)],
      clips=dict(hit=dict(body=K([0,0,0,0],[6,-22,0,0],[9,30,0,0],[15,0,0,0]),jaw=K([0,0,0,0],[6,44,0,0],[9,-20,0,0],[15,0,0,0]),lg0L=K([0,0,0,0],[6,0,0,40],[9,0,0,-34],[15,0,0,0]),lg0R=K([0,0,0,0],[6,0,0,-40],[9,0,0,34],[15,0,0,0])),
        sit=dict(body=K([0,-10,0,0,0,6,0]),arms=K([0,-8,0,0]),neck=K([0,-24,0,0,0,5.2,0]),head=K([0,30,0,-9,0,0,0]),jaw=K([0,-28,0,0,0,-3.2,1.2]),legL=K([0,-8,0,-4]),legR=K([0,-8,0,4]),
          **{f'lg{i}{L}':K([0,(4,0,-4)[i],s*(-38,4,44)[i],s*(52,58,50)[i],s*(.4,-.6,1.2)[i],6+i*.8,(-.4,.6,-1.4)[i]]) for i in range(3) for s,L in((1,'L'),(-1,'R'))},
          **{f'ls{i}{L}':K([0,(-4,0,4)[i],0,-s*((52,58,50)[i]+14)+s*(5,-3,2)[i]]) for i in range(3) for s,L in((1,'L'),(-1,'R'))})),tw=128)
falseface()
def breeds(): # the other builds of a creature: <id>_2.json and on, the renderer picks one by the uuid
    import beasts
    for n,vs in KINDS.items():
        for i,v in enumerate(vs[1:],2):MOB[f'{n}_{i}']=VAR[n,v];beasts.build(f'{n}_{i}');MOB.pop(f'{n}_{i}')
if __name__=='__main__':show(sys.argv)
