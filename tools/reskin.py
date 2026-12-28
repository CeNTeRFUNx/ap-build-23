"""1.17: every monster drawn before 1.16 gets the new surfaces. Shape, marks, eyes and moves stay; soft coats and all the cats are left alone."""
import numpy as np
BUG=dict(smooth='chit',scale='chit',plate='chit',wing='chit');HIDE=dict(smooth='skin',scale='scale',plate='metal',wing='skin')
MAT=dict(fur='fur',wool='fur',bone='bone',pale='bone',hide='skin',cloth='cloth',slime='skin',flesh='skin',ice='ice',rock='stone',stone='stone',void='stone',lava='stone',moss='leaf',leaf='leaf',bark='bark',wood='wood',shroom='skin')
METAL={'iron','gold','black','copper','royal','azure','ash','night'}
def bug(n,P):
    import re
    k=sum(1 for p in P if re.match(r'(leg|sl|l)\d',p[0]));return k>=6 or any(w in n for w in('spider','ant','mantis','moth','wing','beetle','crawler','pede','cicada','locust','wasp','cricket','roach','termite','bug','tick','fly','scorpion','weta','hopper','isopod','lion' if n=='antlion' else '~~','crab','monarch','morpho','swallowtail','peacockeye','deathhead','queen' if n in('swarmqueen','skyqueen','mothqueen') else '~~','eurypterid','shrimp','longhorn','bombardier','karakurt','exo_','strider','swimmer','hawk'))
CATS='tabby_cat ginger_cat siamese_cat maine_coon sphynx_cat scottish_fold munchkin_cat bengal_cat calico_cat persian_cat black_cat russian_blue bobtail_cat manul forest_lynx caracal shlepa serval bone_cat ghost_cat moss_cat moth_cat nekomata spider_cat bee_cat shroom_cat axolotl_cat dragon_cat slime_cat magma_cat star_cat bat_cat snail_cat scorpion_cat cactus_cat long_cat chonk_cat toast_cat loaf_cat donut_cat banana_cat crying_cat pop_cat boss_cat cool_cat lion_cub'.split()
def skin(b,T): # one box, new surface
    t=T.get(b['p']);x=b.get('x','')
    if 'img' in b or t is None:return b # soft coat stays soft
    if b['p']=='plate' and t=='metal' and b['r'] in('bone','oldbone','horn'):t='bone'
    if b['p']=='plate' and t=='metal' and b['r'] in('crimson','chitin','purple'):t='chit'
    q=dict(b,NX=t or 'skin')
    if 'fringe' in x and t in('cloth','fur','leaf','skin'):q['rag']=1;q['x']=x.replace('fringe','')
    elif t in('fur','leaf'):q['solid']=1
    if b['p']=='lava':q['g']=('fire',4);q['gm']=.3
    if 'glow' in x:q['NX']='glow' if min(b['b'][3:])>0 else t or 'skin'
    if t=='metal' and b['r'] in('iron','rust'):q['rust']=1.4
    if t in('stone',):q['cell']=26
    if t=='skin' and b['p']=='flesh':q['sp2']=('gore',2,1.5)
    return q
KEEP=set()
def run(MOB,keep=()):
    KEEP.clear();KEEP.update(keep);done=[]
    for n,m in MOB.items():
        P=m['parts'];B=[b for p in P for b in p[4]]
        if any('N' in b for b in B) or n in CATS or n in KEEP:continue
        T=dict(MAT,**(BUG if bug(n,P) else HIDE))
        m['parts']=[(*p[:4],[skin(b,T) for b in p[4]]) for p in P];done.append(n)
    return done
