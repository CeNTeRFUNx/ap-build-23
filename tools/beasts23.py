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
# 1.20: more of those who haul out on the shore, and one who never does
ramp_('fsl_',52,.045,.13,.56);ramp_('lps_',240,.018,.22,.78);ramp_('els_',60,.030,.26,.66);ramp_('scw_',95,.020,.28,.70)
def put(n,part,*bx):
    P=MOB[n]['parts']
    for i,q in enumerate(P):
        if q[0]==part:P[i]=(*q[:4],[*q[4],*bx]);return
    raise KeyError(part)
def turn(n,**r):
    P=MOB[n]['parts']
    for i,q in enumerate(P):
        if q[0] in r:P[i]=(q[0],q[1],q[2],r[q[0]],q[4])
def fins(n,ramp,t,l,rot): # broad fore flippers that show from every side
    P=MOB[n]['parts']
    for i,q in enumerate(P):
        if q[0] in('flipL','flipR'):
            s=1 if q[0]=='flipL' else -1;s=1 if q[2][0]>0 else -1
            P[i]=(q[0],q[1],q[2],(rot[0],s*rot[1],s*rot[2]),[N(min(0,s*(j*l/5+l/5)) if s<0 else j*l/5,-1.4+j*.12,-4.6+j*1.1,l/5+.3,2.8-j*.3,9.6-j*1.1,ramp,max(0,t-(j>2)),'skin') for j in range(5)])
def shore():
    f2=lambda f:[q for s in(-1,1) for q in f(s)]
    seal_('fur_seal',(1.1,1.0),'Морской котик','Fur Seal','fsl_',4,10.6,11,29,(7,7,7.4),('fsl_',6))
    put('fur_seal','head',*f2(lambda s:[N(s*8-1.2,-.6,-3,2.4,5,2.4,'fsl_',6,'fur'),N(s*8-.6,-2.4,-2.6,1.4,2.4,1.6,'fsl_',5,'fur')]));turn('fur_seal',neck=(-14,0,0),head=(6,0,0),body=(-14,0,0),tail=(12,0,0));fins('fur_seal','fsl_',2,17,(-20,-26,-30));put('fur_seal','neck',*f2(lambda s:[N(s*7-1,-7,-3+i*2.2,2,14,1.6,'fsl_',3+i%2,'fur') for i in range(3)]))
    seal_('leopard_seal',(1.5,1.0),'Морской леопард','Leopard Seal','lps_',3,12,10.4,44,(9,7.6,11),('lps_',7),mk=('spot',[('lps_',1)],5),wh_=('gold',5))
    put('leopard_seal','head',N(-6,-8.4,-27.6,12,2.2,20,'gore',1,'skin'),*[N(-5.2+i*2.8,-8.6-(i%2)*.8,-28,1.5,2.8,1.2,'bone',6,'bone') for i in range(4)],*f2(lambda s:[N(s*6.1-.7,-8.6,-25+i*3.4,1.4,2.6,1.6,'bone',6,'bone') for i in range(5)]));MOB['leopard_seal']['parts'].append(('jaw','head',(0,-8,-8),(13,0,0),[N(-6.4,-3.4,-20,12.8,3,21,'lps_',6,'skin'),N(-5.4,-.6,-19,10.8,.8,18,'gore',2,'skin'),*[N(-4.6+i*2.6,-.4,-19.8,1.3,2.4,1.1,'bone',6,'bone') for i in range(4)],*f2(lambda s:[N(s*5.6-.6,-.4,-16.6+i*3.4,1.2,2.2,1.4,'bone',5,'bone') for i in range(4)])]));turn('leopard_seal',neck=(-6,0,0),head=(4,0,0));fins('leopard_seal','lps_',2,18,(-10,-34,-26))
    seal_('elephant_seal',(2.4,1.8),'Морской слон','Elephant Seal','els_',4,28,25,56,(15,14,12),('els_',6),mk=('patch',[('els_',2)],6))
    put('elephant_seal','head',N(-6,-4,-34,12,11,11,'els_',4,'skin'),N(-5.6,-9,-39.6,11.2,15,7,'els_',5,'skin'),N(-5,-16,-39,10,8,6,'els_',6,'skin'),*[N(-6,3-i*4,-40,12,1,6,'els_',2,'skin') for i in range(4)],*f2(lambda s:[N(s*2.6-1.2,-16.4,-38.6,2.4,1.2,3,'pit',0,'chit')]));turn('elephant_seal',body=(-16,0,0),neck=(-18,0,0),head=(18,0,0),tail=(14,0,0));fins('elephant_seal','els_',2,26,(-16,-30,-30))
    seal_('sea_cow',(1.8,1.3),'Морская корова','Sea Cow','scw_',4,19,18,44,(10.4,10,9),('scw_',5),mk=('patch',[('scw_',3)],5))
    P=MOB['sea_cow']['parts'];P[:]=[q for q in P if not q[0].startswith('fluke')]
    put('sea_cow','tail2',*[N(-w_/2,-1.5+i*.1,4+i*3.6,w_,3-i*.3,3.8,'scw_',4-(i>2),'skin') for i,w_ in enumerate((13,20,24,25,22,15))])
    fins('sea_cow','scw_',3,17,(-16,-24,-34));put('sea_cow','head',N(-8.4,-9,-25,16.8,8,5,'scw_',5,'skin'),N(-7,-10.6,-23,14,3,7,'scw_',5,'skin'),*f2(lambda s:[N(s*3.4-1.2,-2.2,-25.6,2.4,1.6,1,'pit',0,'chit')]),*[N(-7+i*2.6,-7.4-(i%2)*1.4,-26,.6,.6,1.2,'bone',6,'bone') for i in range(6)])
shore()
def breeds(): # the other builds of a creature: <id>_2.json and on, the renderer picks one by the uuid
    import beasts
    for n,vs in KINDS.items():
        for i,v in enumerate(vs[1:],2):MOB[f'{n}_{i}']=VAR[n,v];beasts.build(f'{n}_{i}');MOB.pop(f'{n}_{i}')
if __name__=='__main__':show(sys.argv)
