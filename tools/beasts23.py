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
def breeds(): # the other builds of a creature: <id>_2.json and on, the renderer picks one by the uuid
    import beasts
    for n,vs in KINDS.items():
        for i,v in enumerate(vs[1:],2):MOB[f'{n}_{i}']=VAR[n,v];beasts.build(f'{n}_{i}');MOB.pop(f'{n}_{i}')
if __name__=='__main__':show(sys.argv)
