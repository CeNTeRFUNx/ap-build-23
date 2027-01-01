"""2.5: the new lords come into the game: model, skin, how they move, how they die."""
import sys,re,json,os
sys.path.insert(0,'/home/claude/work/v3')
import numpy as np
import roster25,beasts,sizes41
from beasts import MOB
from moves25 import Body,book
ACT=dict(a='arc',s='slam',o='spin',c='charge',l='leap',r='roar',u='call',b='beam',m='meteor',f='breath',k='spikes',x='blink',g='guard',v='vortex',i='shards',h='hours',d='dust',p='pull',t='tongue',y='spit',n='dark',w='roots',e='bomb',z='blast',j='arrows',q='fire')
# id: moves in order
DO=dict(mutantzombie='aslru',mutantskeleton='jaxku',skeletonking='asuonkj',mutantcreeper='acszd',creeperking='asczmr',mutantender='aoxbg',enderking='asxvbu',mutantraider='asctr',
 wyrm='asoclmk',greatknight='asgcbo',stockgiant='asclr',scarablord='aosukdb',goldface='asbhrm',towerkeeper='asmvbn',goblinshaman='aqwxu',dreamflower='awdvy',snowape='alseir',hollowsnowman='aiyse',
 rubycrab='asbov',diamondcrab='asicg',goldcrab='asmco',mutantblaze='aqocf',blazeking='asqfmu',piglinking='asoctur',satan='asfqmkun',mutantangel='acoqg',archangel='asobch',seraph='abqmho',skylord='asbmhvu',
 abysslord='asptwnu',islekaiju='asfrmv',enddragon='asfclbm')
TWO=set('skeletonking wyrm greatknight stockgiant mutantraider piglinking archangel satan'.split());BOW={'mutantskeleton'}
FLOAT=set('mutantblaze blazeking seraph skylord towerkeeper mutantangel dreamflower'.split())
def lighten(m,most): # a crystal of a hundred crumbs is the same crystal from ten steps away
    al=sorted(((sorted(b['b'][3:])[1]*sorted(b['b'][3:])[2],i,j) for i,p in enumerate(m['parts']) for j,b in enumerate(p[4])),reverse=True);keep={(i,j) for _,i,j in al[:most]}
    P=[(*p[:4],[b for j,b in enumerate(p[4]) if (i,j) in keep]) for i,p in enumerate(m['parts'])];ch={p[1] for p in P}
    while True: # nobody needs an empty joint that carries nothing
        Q=[p for p in P if p[4] or p[0] in ch];ch=({q[1] for q in Q})
        if len(Q)==len(P):break
        P=Q
    m['parts']=P
def crablegs(m): # the turn in the hip is a joint of its own: the walker wants thigh and shin next to each other
    nm={}
    for p in m['parts']:
        if re.fullmatch(r'leg\d+t',p[0]):nm[p[0]]=p[0][:-1];nm[p[0][:-1]]='hp'+p[0][3:-1]
    if nm:m['parts']=[(nm.get(p[0],p[0]),nm.get(p[1],p[1]),*p[2:]) for p in m['parts']]
W=lambda p,ax,a,f=1.,ph=0:[p,ax,a,f,ph]
def habits(n,m):
    have=[p[0] for p in m['parts']];H=set(have);I=[list(i) for i in m['idle'] if i[0] in H];own={(i[0],i[1]) for i in I}
    def add(p,ax,a,f,ph=0):
        if p in H and (p,ax) not in own:I.append(W(p,ax,a,f,ph));own.add((p,ax))
    add('chest',0,1.6,.06,.5)
    for q in have:
        g=re.fullmatch(r'(tl|ta|tail|tn)(\d)',q)
        if g and n!='goblinshaman':k=int(g[2]);add(q,1,4+k*1.4,.055,-k*.7);add(q,0,2+k,.04,-k*.5)
        g=re.fullmatch(r'(te)(\d+)([b-e]?)',q)
        if g:k='  bcde'.index(g[3]) if g[3] else 0;add(q,0,4+k*2,.07,int(g[2])*1.3-k*.8);add(q,2,3+k,.05,int(g[2])*.9-k*.7)
        g=re.fullmatch(r'(ck|cp|ga|gb|gc|fr)(\d*)([a-e])',q)
        if g:add(q,0,1.6+'abcde'.index(g[3])*.8,.05,(int(g[2]) if g[2] else 0)*.8-'abcde'.index(g[3])*.6)
        g=re.fullmatch(r'(wa|va|ua|wi|br_)([LR])',q)
        if g and g[1]!='br_':s=1 if g[2]=='L' else -1;add(q,1,(9 if n in FLOAT or n=='enddragon' else 4)*s,.09 if n in FLOAT else .05,{'wa':0,'wi':0,'va':.8,'ua':1.6}[g[1]]);add(q,2,(6 if n in FLOAT else 2.4)*s,.09 if n in FLOAT else .05,.9)
        g=re.fullmatch(r'(wb|vb|ub|wj)([LR])',q)
        if g:s=1 if g[2]=='L' else -1;add(q,1,(7 if n in FLOAT else 3)*s,.09 if n in FLOAT else .05,-.8)
        g=re.fullmatch(r'o(\d+)',q)
        if g:k=int(g[1]);add(q,4,1.6,.08,k*.9);add(q,1,10,.05,k*1.7)
        g=re.fullmatch(r'(sk|cl|mo|ws)(\d+)',q)
        if g and n in('blazeking','skylord','mutantcreeper'):add(q,4,.8,.06,int(g[2]))
        g=re.fullmatch(r'(pa|ka|lf)(\d+)',q)
        if g and n=='dreamflower':add(q,0,3.4,.05,int(g[2])*.9);add(q,2,1.6,.04,int(g[2]))
    for q,ax,a,f in(('wh0',2,30,.012),('wh1',0,30,.011),('ha',2,2.4,.03),('su',2,2,.03),('disc',1,3,.03),('orb',4,1.4,.07),('st1',2,2.4,.035),('st2',2,2.8,.035),('st3',0,2.6,.03),('sail',0,2,.04),('lu1',0,4,.05),('lu2',0,5,.05),('lamp',0,8,.05),('core',4,.3,.16)):add(q,ax,a,f)
    if n in FLOAT and n!='dreamflower':I=[i for i in I if (i[0],i[1])!=('body',4)]+[W('body',4,2.6,.06)]
    k=[W(a,0,6 if i%2 else -6,1.,0) for i,a in enumerate(q for q in('armL','armR') if q in H)]+([W('chest',1,3,1.,0)] if 'chest' in H else [])
    if n in FLOAT or n in('rubycrab','diamondcrab','goldcrab','scarablord'):k=[]
    return I,k
def make(n):
    k,f,tall=roster25.WHO[n];f();m=MOB[k];m=dict(m,parts=list(m['parts']));sizes41.SIZE.pop(k,None);MOB[k]=m
    if n in('rubycrab','diamondcrab'):lighten(m,820)
    crablegs(m);h=sizes41.tall(k);MOB[n]=m;m['idle'],m['walk']=habits(n,m);m['clips']={};P,T=beasts.build(n);B=Body(P);bk=book(n in TWO,n in BOW);m['clips']={ACT[c]:B.clip(bk[ACT[c]]) for c in DO[n]};return m,P,T,tall/h
if __name__=='__main__':
    OUT='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';beasts.A_=OUT;size={}
    if os.path.exists('size25.json'):size=json.load(open('size25.json'))
    for n in sys.argv[1:] or DO:
        m,P,T,k=make(n);beasts.build(n);size[n]=round(k,3);print(n,'size %.2f'%k,'boxes',sum(len(p['boxes']) for p in P),'parts',len(P),'skin',T.shape[:2],'json %dK'%(os.path.getsize(OUT+f'fauna/{n}.json')//1024),'png %dK'%(os.path.getsize(OUT+f'textures/entity/fauna/{n}.png')//1024),flush=True)
    json.dump(size,open('size25.json','w'),indent=0)
