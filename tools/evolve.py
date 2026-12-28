"""1.17: the ordinary creatures, everything not drawn by hand in arach23. The outline stays; blocks become bodies: stepped backs and bellies, thighs and shanks, toes, knees, crests, torn hems, wings with ribs. Cats and the six he likes old are not touched."""
import re
import numpy as np
import reskin
from beasts22 import N,GL
OLDKEEP='cragram bonesteed quillhare mudling wendigo leech'.split()
HUM='faceless blacknun surgeon sailor cultist ashknight jester longneck candlehead emptyarmor frostwight gravedigger moonpriest rotwalker rotvillager deckhand spinner chitinsmith herbalist trapper elder silkguard nomad sporehermit'.split()
ROT='rotcow rotpig rotsheep rotwolf rothorse rothen splitjaw gutwalker toothbeast hellhound twohead bloater handbeast fleshpillar'.split()
STARE=dict(eyebat='fire',ocular='amber',heartroot='gore',lungbag='gore',fleshpillar='gore',wombfly='gore',lavaslug='fire',cursedbook='fire') # white eyeballs with a pupil read as a man's: now a dark hole and a coal
SMALL=re.compile(r'(\d+|[LR])$')
base=lambda k:SMALL.sub('',k)
cb=lambda b,x0,y0,z0,w,h,d,dt=0,**k:dict({q:v for q,v in b.items() if q not in('front','side','back','top','noface')},b=(x0,y0,z0,w,h,d),t=int(np.clip(b['t']+dt,1,7)),**k)
marked=lambda b:any(b.get(k) for k in('front','side','back','top')) or any(q in b.get('x','') for q in('jaw','maw','teeth','net','web','fly','feather','glow')) or 'img' in b
def split(b): # one crate -> belly, flanks and a narrower back
    x,y,z,w,h,d=[float(v) for v in b['b']];i=max(.5,min(1.6,w*.1));q=.3 if d<4 else .5
    return[cb(b,x,y+h*.16,z,w,h*.58,d),cb(b,x+i,y+h*.70,z+q,w-2*i,h*.30,d-2*q,1),cb(b,x+i,y,z+q,w-2*i,h*.20,d-2*q,-1)]
def limb(b,foot): # thigh and shank
    x,y,z,w,h,d=[float(v) for v in b['b']];g=min(.5,w*.12)
    return[cb(b,x-g,y+h*.46,z-g,w+2*g,h*.54,d+2*g),cb(b,x+g*.4,y,z+g*.4,w-g*.8,h*.52,d-g*.8,-1)]
def toes(b,claw='horn'):
    x,y,z,w,h,d=[float(v) for v in b['b']];n=3 if w>=3 else 2;a=(w-.3*(n-1))/n;hh=min(h*.8,2.4);o=[cb(b,x,y,z+d*.22,w,h,d*.78)]
    for i in range(n):
        X=x+i*(a+.3);o+=[cb(b,X,y,z-.2,a,hh,d*.34,1),N(X+a*.22,y,z-1.1,a*.56,hh*.5,1.4,claw,5,'bone')]
    return o
def wing2(b): # a butterfly's wing out of ribs and panes instead of one sheet of paper
    x,y,z,w,_,d=[float(v) for v in b['b']];how,gr,ve,rim,mk,li=b['wg'];hind=b.get('hind');s=1 if x>=-.01 else -1;n=max(4,int(round(w/3.6)));bw=w/n;o=[]
    p=[.42,.66,.84,.97,1.,.86,.66] if not hind else [.62,.92,1.,.96,.78,.5,.4];r=np.interp(np.linspace(0,1,n),np.linspace(0,1,7),p)
    if how=='tail' and hind:r[n//2]=1.45
    al='ice' if how=='glass' else 'skin'
    def P(x0,z0,w_,d_,r_,t_,y0=-.25,h=.5,m=None):
        if w_>.2 and d_>.2:o.append(N(x0 if s>0 else -x0-w_,y0,z0,w_,h,d_,r_,t_,m or al))
    for i in range(n):
        D=d*r[i];z0=(0 if hind else d*.05*max(0,i-n*.55)**1.3);e=max(1.,D*.16)
        P(i*bw,z+z0,bw+.02,D-e,gr[0],int(np.clip(gr[1]+(i%2)*.6+.5,1,6)));P(i*bw,z+z0+D-e,bw+.02,e*(1+.35*(i%2)),rim[0],max(1,rim[1]+1))
        P(i*bw-.3,z+z0,.6,D*.92,ve[0],max(1,ve[1]),-.4,.8,'chit')
        if i%2 and how!='glass':P(i*bw+bw*.26,z+z0+D-e+.2,bw*.4,e*.45,li[0],li[1],-.35,.7)
        if how in('eyes','stare') and i==int(n*.62):
            q=min(bw*1.7,D*.4);P(i*bw-q*.1,z+z0+D*.32,q,q,rim[0],rim[1],-.4,.8);P(i*bw+q*.1,z+z0+D*.32+q*.2,q*.6,q*.6,mk[0],mk[1],-.5,1.);P(i*bw+q*.28,z+z0+D*.32+q*.38,q*.25,q*.25,'void',1,-.6,1.2)
        elif how not in('glass','bones') and i in(1,3):P(i*bw+.3,z+z0+D*.3,bw-.6,D*.24,mk[0],mk[1],-.35,.7,'glow' if how in('ember','plague') else None)
    if not hind:P(0,z-.5,w*.97,1.1,ve[0],max(2,ve[1]+1),-.5,1.,'chit')
    tail_=o[-1];P(w-bw*.4,z+d*.12,bw*.7,d*r[-1]*.6,rim[0],max(1,rim[1]+1))
    return o
def membrane(b): # any other flat sheet gets a little thickness and a rib or three
    x,y,z,w,h,d=[float(v) for v in b['b']];s=1 if x>=-.01 else -1;n=max(2,int(w/5));r='black' if b['r'] in('black','night','void','ash') else b['r'];q=dict(b,b=(x,y,z,w,0,d))
    o=[q,N(x if s>0 else x,y-.35,z-.4,w,.7,.9,r,max(1,b['t']-2),'chit')]
    for i in range(1,n):
        l=d*(.9-.35*abs(i/n-.5));o.append(N(x+i*w/n-.2,y-.2,z,.4,.4,l,r,max(1,b['t']-2),'chit'))
    return o
def spine(b,r='bone',k=1.): # vertebrae along the back of a box
    x,y,z,w,h,d=[float(v) for v in b['b']];n=max(2,int(d/3.2));o=[]
    for i in range(n):
        q=(1.3+(i%2)*.8)*k;zz=z+.6+i*(d-1.2)/n;o+=[N(x+w/2-.7*k,y+h-.2,zz,1.4*k,q,1.6*k,r,4,'bone'),N(x+w/2-.4*k,y+h+q-.4,zz+.3,.8*k,q*.7,1.*k,r,6,'bone')]
    return o
def hem(b,l=3.): # strips at the foot of a robe
    x,y,z,w,h,d=[float(v) for v in b['b']];n=max(3,int(w/1.8));a=w/n;o=[]
    for zz in(z-.25,z+d-.45):
        for i in range(n):q=l*(.55+.45*((i*5+int(zz>0)*2)%4)/3);o.append(cb(b,x+i*a+.1,y-q,zz,a-.2,q+.8,.7,(i%2)-.0))
    return o
def fringe(b,l=2.): # long hair under the belly
    x,y,z,w,h,d=[float(v) for v in b['b']];n=max(3,int(d/2.4));a=d/n;o=[]
    for s in(0,1):
        for i in range(n):q=l*(.5+.5*((i*3+s)%4)/3);o.append(cb(b,x+(w-.8 if s else -.0),y-q,z+i*a+.15,.8,q+1,a-.3,-(i%2),x='',solid=1))
    return o
HAIRY='mammoth bogbara moose bison reindeer alpaca sloth gorilla hyena badger skunk anteater rotsheep rotwolf rothorse hellhound'.split()
CREST='gecko komodo crocodile chameleon velociraptor dilophosaurus compsognathus parasaurolophus brachiosaurus emberdrake stonecrab mudling catfish anaconda tree_python twohead_snake sidewinder'.split()
def evolve(n,m):
    P=[];parts=m['parts'];hum=n in HUM;tot=sum(len(p[4]) for p in parts);low={p[0] for p in parts};fishy=tot>90
    for p in parts:
        k,B=p[0],p[4];s=base(k);o=[];big=max(B,key=lambda b:b['b'][3]*b['b'][4]*b['b'][5]) if B else None
        for b in B:
            x,y,z,w,h,d=[float(v) for v in b['b']];t=b['p'];mn=min(w,h,d)
            if 'wg' in b and 'fly' in b.get('x',''):o+=wing2(b);continue
            if h==0 and w>3 and d>3 and 'img' not in b:o+=membrane(b);continue
            if marked(b) or fishy or mn<=0:o.append(b);continue
            if s in('paw','foot') and w>=2.2 and d>=3 and h<4.5 and 'hoof' not in b.get('x','') and t!='cloth':
                o+=toes(dict(b,x=b.get('x','').replace('claw','')));continue
            if s in('leg','shin','arm','fore','lg','lh') and h>w*1.7 and w>=1.5 and h>5 and y<-h*.5:
                q=dict(b,x=b.get('x',''));o+=limb(q,0)
                if 'claw' in q['x'] and w>=2.4: # a leg that ends in painted claws gets real ones
                    for v in o[-2:]:v['x']=v['x'].replace('claw','')
                    o+=[N(x+.2+i*(w-.4)/3,y,z-1.1,(w-.4)/3-.3,1.2,1.7,'horn',5,'bone') for i in range(3)]
                continue
            if mn>=3.4 and s not in('leg','shin') and w*h*d>60:o+=split(b)
            else:o.append(b)
        if big is not None and not fishy:
            w,h,d=[float(v) for v in big['b'][3:]];mt=big['p']
            if hum and (k=='skirt' or k=='body' and 'skirt' not in low) and mt in('cloth','wool','fur','plush') and w>=5:o+=hem(big,3.2 if k=='skirt' else 2.4)
            if hum and k=='body' and w>=5 and n not in('ashknight','emptyarmor'): # collar and belt, or he is a plank
                x,y,z,_,_,_=[float(v) for v in big['b']];o+=[cb(big,x-.7,y+h-2,z-.6,w+1.4,1.9,d+1.2,1),cb(big,x-1.1,y+h-3.4,z+.2,2.2,1.8,d-.4,0),cb(big,x+w-1.1,y+h-3.4,z+.2,2.2,1.8,d-.4,0),N(x-.35,y+h*.3,z-.35,w+.7,1.1,d+.7,'umber',3,'metal')]
            if n in ROT and s in('body','tail','neck') and h>=3 and d>=4:o+=spine(big)
            if n in HAIRY and k=='body' and w>=5:o+=fringe(big,min(4,h*.3))
            if n in CREST and s in('body','tail','neck','seg') and w>=1.6 and d>=3:
                x,y,z=[float(v) for v in big['b'][:3]];q=max(1,int(d/2.6));o+=[cb(big,x+w/2-.4,y+h-.1,z+.4+i*d/q,.8,min(1.8,w*.24)+(i%2)*.5,min(1.4,d/q*.6),-1,x='') for i in range(q)]
        P.append((*p[:4],o))
    m=dict(m,parts=P)
    if n in STARE:
        for p in P:
            for i,b in enumerate(p[4]):
                if b['r'] in('silk','snowy') and 'N' not in b and b['p'] in('smooth','slime','plush','flesh'):
                    b=p[4][i]=dict(b,r='pit',t=2)
                    x,y,z,w,h,d=[float(v) for v in b['b']]
                    if min(w,h,d)>1.6:p[4].append(GL(x+w*.3,y+h*.3,z-.3,w*.4,h*.4,.6,STARE[n],4))
                for f in('front','side'):
                    if b.get(f) and b['r']=='pit':b[f]=[]
    return m
def run(MOB,names):
    reskin.MAT.update(coat='fur',plush='fur')
    for n in names:MOB[n]=evolve(n,MOB[n])
    keep=[n for n in MOB if n not in names]
    # boxes drawn here already say what they are made of; the rest take the new surface where they stand
    for n in names:
        P=MOB[n]['parts'];T=dict(reskin.MAT,**(reskin.BUG if reskin.bug(n,P) else reskin.HIDE))
        MOB[n]['parts']=[(*p[:4],[b if 'N' in b else reskin.skin(b,T) for b in p[4]]) for p in P]
        MOB[n]['tw']=max(MOB[n]['tw'],128 if sum(b['b'][3]*b['b'][4]+b['b'][4]*b['b'][5]+b['b'][3]*b['b'][5] for p in MOB[n]['parts'] for b in p[4])*2<14000 else 256)
def ordinary(MOB,taken):return[n for n,m in MOB.items() if n not in reskin.CATS and n not in OLDKEEP and n not in taken and not any('N' in b for p in m['parts'] for b in p[4])]
