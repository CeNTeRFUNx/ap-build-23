"""1.11: throats for the bears, the sea, deep time and the five new lords. CC0 recordings (ESC-50 clips marked CC0, OpenGameArt) bent and layered; the songs of whales are drawn by hand."""
import sys,numpy as np
import aud as A
from aud import *
import real as Q
BE='bear-growls/**/bear*';BU='40-cc0-water-splash-slime-sfx/**/bubble*';SP='40-cc0-water-splash-slime-sfx/**/splash*';GR='80-cc0-creature-sfx/**/grunt*';RO_='80-cc0-creature-sfx/**/roar*'
S={}
def r_(f,k=1.,c=None,hp_=0,lp_=0,i=0):return Q.L(f,i,k,1,cut=c,hp=hp_,lp=lp_)['a']
_c={}
def C(cid,i=0,cl=1.):
    if (cid,i) not in _c:_c[(cid,i)]=cut(cid,i,cl=cl)
    return _c[(cid,i)]
P=lambda x,s,l=1.:pitch(x,s,l)
N=lambda x,g=1.:x/(max(np.percentile(np.abs(x),98),np.abs(x).max()*.35)+1e-9)*g*.5
R=lambda x,f=30,d=.6:trem(x,f,d,.25)
def M(*l,room=None,wet=.15,dur=None):
    o=mixdown(*[(N(x),s,g) for x,s,g in l]);o=verb(o,room,wet,.6) if room else o;return env(o[:int(dur*SR)],.004,.15) if dur else o
def tone(pts,d,h=(1,.5,.3,.18,.1),vib=(5,.006),br=.0,seed=0,am=None): # a voice drawn as a line of (time, Hz)
    n=int(d*SR);t=np.arange(n)/SR;f=np.interp(t/d,[p[0] for p in pts],[p[1] for p in pts]);k=int(.05*SR);f=np.convolve(np.pad(f,k,mode='edge'),np.ones(k)/k,'same')[k:-k];f=f*(1+vib[1]*np.sin(2*np.pi*vib[0]*t+seed));ph=2*np.pi*np.cumsum(f)/SR
    x=sum(a*np.sin(ph*(i+1)+i) for i,a in enumerate(h));
    if br:x=x+br*bp(np.random.default_rng(seed).normal(size=n),200,2600)*np.abs(x).max()
    if am:x=x*(1-am[1]*.5*(1+np.sin(2*np.pi*am[0]*t)))
    return shape(x,[(0,0),(.08,1),(.75,.8),(1,0)])
def clicks(n,rate,f,seed=0,dec=900,speedup=1.):
    g=np.random.default_rng(seed);d=n/rate+.3;o=np.zeros(int(d*SR));t=.02
    for i in range(n):
        m=int(.012*SR);u=np.arange(m)/SR;c=np.sin(2*np.pi*f*g.uniform(.9,1.1)*u)*np.exp(-u*dec);j=int(t*SR);
        if j+m>=len(o):break
        o[j:j+m]+=c*g.uniform(.6,1);t+=1/rate*(speedup**(i/n))
    return o
def wet(i,k=1.):return r_(BU,k,i=i)
def reg(n,idle,hurt,death,ni=2,nh=2):
    for i in range(ni):S[f'{n}_idle{i+1}' if ni>1 else f'{n}_idle']=(idle,i)
    for i in range(nh):S[f'{n}_hurt{i+1}' if nh>1 else f'{n}_hurt']=(hurt,i)
    S[f'{n}_death']=(death,0)
COW=('4-181955-A','4-181955-C','3-163727-A','2-104877-A','1-202111-A');PIG=('1-260640-A','1-260640-B','1-260640-C');DOG=('1-100032-A','2-114587-A','3-144028-A');GRN=('2-158746-A','2-158746-B','2-158746-D')
reg('bear',lambda i:M((r_(BE,(.92,1.04,.85)[i],2.4,i=i%2),0,1),(R(P(C(GRN[i]),-8,1.1),26),.1,.35),room='room',wet=.08),lambda i:M((r_(BE,1.2+.1*i,.7,i=i),0,1),(P(C(GRN[i]),-3,.7),0,.4)),lambda i:M((bend(r_(BE,.9,2.4,i=1),1.,.55),0,1),(P(C(GRN[1]),-10,1.6),.6,.4)),3)
reg('bigcat',lambda i:M((r_(Q.BST,(.86,.74,.95)[i],2.2,i=(2,0,4)[i]),0,1),(R(P(C(GRN[i]),-10,1.3),22,.7),.08,.5),(r_(BE,.72,1.8,i=i%2),.05,.4),room='room',wet=.10),lambda i:M((r_(Q.SNL,.85,.6,i=i),0,1),(r_(Q.BST,1.2,.5,i=i),0,.6)),lambda i:M((bend(r_(Q.BST,.8,2.4,i=2),1.,.5),0,1),(R(P(C(GRN[0]),-12,1.8),18),.4,.4)),3)
trum=lambda i,p=0,l=1.:M((bp(sat(P(C(PIG[i%3]),-7+p,1.5*l),2.4),260,3800),0,1),(tone([(0,300),(.2,520+40*i),(.7,560),(1,260)],1.3*l,(1,.8,.7,.5,.35,.2),(7,.02),.15,i),0,.7),(P(C(COW[i%4]),-7,.8),0,.35))
reg('tusker',lambda i:M((trum(i) if i<2 else R(P(C(COW[2]),-14,1.2),17,.6),0,1),room='hall',wet=.12,dur=2.6),lambda i:M((trum(i+1,3,.5),0,1),dur=1.),lambda i:M((bend(trum(0,-2,1.5),1.,.5),0,1),(P(C(COW[1]),-14,1.4),.3,.5)),3)
reg('ape',lambda i:M(*[(r_(GR,.72+.05*j,i=i*2+j),j*(.34-.05*i),1-.1*j) for j in range(3)],(R(P(C(GRN[i]),-7),20),0,.3)),lambda i:M((r_(GR,1.,i=i+4),0,1),(r_(Q.ANI,1.2,.5,i=i),0,.5)),lambda i:M((r_(GR,.6,i=1),0,1),(bend(r_(Q.ANI,.8,1.6,i=2),1.,.5),.2,.7)))
reg('seal',lambda i:M(*[(R(sat(P(C(DOG[(i+j)%3]),-5-j,1.25),2.),24,.7),j*.42,1-.12*j) for j in range(2+i)],(wet(i,1.2),0,.12)),lambda i:M((R(P(C(DOG[i]),1,.9),34,.6),0,1)),lambda i:M((bend(R(P(C(DOG[1]),-6,2.),20),1.,.5),0,1)))
reg('walrus',lambda i:M((R(sat(P(C(GRN[i%3]),-9,1.4),2.4),15,.8),0,1),(P(C(COW[i]),-12,.8),.05,.6),*[(clicks(1,1,520,j,120),.9+j*.16,.3) for j in range(3)]),lambda i:M((R(P(C(DOG[i]),-9,1.2),20),0,1),(P(C(GRN[i]),-6,.7),0,.6)),lambda i:M((bend(R(P(C(COW[0]),-12,1.3),14),1.,.5),0,1)))
reg('orca',lambda i:M((tone([[(0,620),(.35,1250),(.7,1100),(1,2100)],[(0,1500),(.3,900),(.6,1500),(1,800)],[(0,700),(.5,760),(.55,1500),(1,1400)]][i],(.9,1.2,.8)[i],(1,.7,.55,.35,.25,.15),(9,.01),.03,i,(70+20*i,.35)),.35,1),(clicks(14+i*8,26,2600,i,700,.4),0,.5),room='huge',wet=.45,dur=3.),lambda i:M((tone([(0,1900),(.3,2600),(1,900)],.4,(1,.6,.3),(12,.02),0,i),0,1),room='huge',wet=.3,dur=1.2),lambda i:M((tone([(0,1500),(.4,900),(1,240)],2.,(1,.7,.4,.2),(6,.02),.05,2),0,1),room='huge',wet=.5,dur=4),3)
reg('whale',lambda i:M((tone([[(0,95),(.3,170),(.6,150),(1,210)],[(0,320),(.4,240),(.7,410),(1,300)],[(0,140),(.5,90),(1,120)]][i],(3.4,2.8,4.)[i],(1,.8,.55,.35,.2,.1),(3.2,.012),.02,i,(11,.25)),0,1),(tone([(0,60),(.5,72),(1,55)],3.4,(1,.5,.2),(2,.01),.02,i+5),.2,.5),room='huge',wet=.7,dur=6),lambda i:M((tone([(0,260),(.4,430),(1,180)],.9,(1,.7,.5,.3),(8,.02),.03,i),0,1),room='huge',wet=.4,dur=2),lambda i:M((tone([(0,240),(.5,120),(1,48)],4.,(1,.8,.5,.3),(3,.02),.04,3),0,1),room='huge',wet=.7,dur=6.5),3)
reg('sperm',lambda i:M((clicks(9+i*4,(4,9)[i],1300,i,260,(1.,.35)[i]),0,1),(tone([(0,52),(1,46)],2.2,(1,.5),(2,.01),.02,i),0,.2),room='huge',wet=.35,dur=4),lambda i:M((clicks(8,30,900,i,200),0,1),(tone([(0,130),(1,70)],.6,(1,.7,.4)),0,.6),dur=1.4),lambda i:M((clicks(16,8,1000,3,200,3.),0,.8),(tone([(0,120),(1,38)],3.4,(1,.7,.4),(3,.02),.04,2),0,1),room='huge',wet=.6,dur=5.5))
reg('shark',lambda i:M((lp(r_(SP,.42,1.6,i=i*3),900),0,.9),(lp(r_(Q.BST,.5,1.8,i=i),420),.05,.8),(wet(i,.6),.3,.3)),lambda i:M((r_(Q.WET,.7,i=i*2),0,1),(lp(r_(Q.BST,.8,.6,i=i+2),900),0,.8)),lambda i:M((bend(lp(r_(Q.BST,.6,2.,i=3),700),1.,.5),0,1),(r_(SP,.5,1.6,i=5),.2,.6),(wet(1,.5),.7,.4)))
reg('squid',lambda i:M((r_('80-cc0-creature-sfx/**/burble*',.6,1.8,i=i),0,1),(r_(Q.SLM,.6,i=i*2),.2,.6),(R(P(C('4-183882-B' if 0 else GRN[i]),-14,1.3),13),0,.3)),lambda i:M((r_(Q.SLM,.9,i=i+3),0,1),(r_(Q.SCR,.7,.4,i=i),0,.35)),lambda i:M((r_('80-cc0-creature-sfx/**/burble*',.45,2.,i=1),0,1),(r_(Q.WET,.6,i=4),.4,.7)))
reg('fish',lambda i:M((wet(i,1.3),0,1)),lambda i:M((r_(SP,1.8,.25,i=i+6),0,1),(r_(Q.WET,1.9,.2,i=i),0,.5)),lambda i:M((r_(SP,1.5,.35,i=8),0,1),(r_(Q.WET,1.5,.3,i=3),.05,.6)))
reg('raptor',lambda i:M((sat(P(C('3-129264-A' if i==0 else '4-138344-A' if i==1 else '1-75162-A'),-4-i,1.1),2.2),0,1),(r_(Q.SCR,1.1,.5,i=i),.04,.4),(clicks(6+i,22,700,i,240),.45,.35)),lambda i:M((r_(Q.SCR,1.25,.4,i=i),0,1),(P(C('1-75162-A'),0,.7),0,.5)),lambda i:M((bend(sat(P(C('3-129264-A'),-6,1.6),2),1.1,.5),0,1)),3)
reg('horned',lambda i:M((R(P(C(COW[(0,2)[i]]),-10,.95),19,.5),0,1),(P(C(GRN[i]),-6,.8),.1,.4),room='room',wet=.08),lambda i:M((P(C(COW[3]),-5,.4),0,1),(P(C(GRN[i]),-3,.6),0,.6)),lambda i:M((bend(P(C(COW[1]),-10,1.2),1.,.5),0,1)))
reg('longneck',lambda i:M((P(C(COW[(1,3)[i]]),-16,1.5),0,1),(tone([(0,75),(.4,110),(1,70)],2.6,(1,.7,.5,.3),(3,.02),.05,i),.1,.7),room='huge',wet=.3,dur=4.4),lambda i:M((P(C(COW[2]),-12,.7),0,1)),lambda i:M((bend(P(C(COW[1]),-15,1.8),1.,.5),0,1),room='huge',wet=.3,dur=5))
reg('croc',lambda i:M((R(sat(P(C('5-234145-A'),-12-3*i,1.2),2.6),13,.85),0,1),(hp(r_('horror-breathing/*',1.3,1.2),900),.15,.4)),lambda i:M((r_(Q.SNL,.7,.6,i=i+1),0,1),(hp(r_('horror-breathing/*',1.8,.5),1200),0,.5)),lambda i:M((bend(R(P(C('5-234145-A'),-13,1.8),11,.8),1.,.5),0,1)))
# ---- the five lords
reg('megalodon',lambda i:M((r_(Q.BST,.44,3.,i=i),0,1),(lp(r_(SP,.35,2.6,i=i*4),700),.1,.6),(tone([(0,58),(.5,44),(1,52)],3.,(1,.6,.3),(3,.03),.04,i),0,.5),room='cave',wet=.2,dur=4.4),lambda i:M((r_(Q.YUK,.6,1.,i=i),0,1),(r_(Q.WB,.8,i=i),0,.6)),lambda i:M((bend(r_(Q.BST,.5,4.,i=2),1.,.45),0,1),(r_(SP,.4,3.,i=9),.5,.6),room='cave',wet=.3,dur=7))
reg('kraken',lambda i:M((r_('80-cc0-creature-sfx/**/burble*',.38,3.,i=i),0,1),(tone([(0,70),(.3,120),(.7,66),(1,90)],3.4,(1,.8,.6,.4,.2),(4,.03),.06,i,(17,.5)),.1,.9),(r_(Q.SLM,.4,i=i),.4,.5),room='cave',wet=.25,dur=4.6),lambda i:M((r_(Q.SCR,.45,.9,i=i),0,1),(r_(Q.SLM,.6,i=i+2),0,.7)),lambda i:M((bend(r_(Q.SCR,.42,3.,i=1),1.,.45),0,1),(r_('80-cc0-creature-sfx/**/burble*',.35,3.,i=2),.6,.9),room='cave',wet=.35,dur=7))
reg('tyrant',lambda i:M((r_(Q.BST,.62,2.6,i=i+1),0,1),(R(P(C(COW[0]),-15,1.),16),.05,.6),(R(P(C(GRN[1]),-13,1.6),12),0,.4),room='hall',wet=.15,dur=3.6),lambda i:M((r_(Q.BST,.9,.8,i=i+2),0,1),(P(C(PIG[i]),-10,.6),0,.4)),lambda i:M((bend(r_(Q.BST,.62,4.,i=3),1.,.45),0,1),(bend(trum(1,-9,1.6),1.,.5),.3,.6),room='hall',wet=.2,dur=6))
reg('nileking',lambda i:M((R(sat(P(C('5-234145-A'),-17+3*i,1.8),3.),9,.9),0,1),(hp(r_('horror-breathing/*',.9,2.),700),.2,.4),room='hall',wet=.14,dur=4),lambda i:M((r_(Q.SNL,.5,.9,i=i+1),0,1),(r_(Q.WB,.9,i=i),0,.4)),lambda i:M((bend(R(P(C('5-234145-A'),-17,3.),8,.8),1.,.5),0,1),room='hall',wet=.2,dur=6))
reg('wintermoose',lambda i:M((R(P(C(COW[(4,2)[i]]),-7,1.3),23,.5),0,1),(r_(Q.MOAN,.7,2.4,i=i),.1,.6),room='huge',wet=.4,dur=5),lambda i:M((P(C(COW[3]),-3,.5),0,1),(r_('breaking-rock/*',1.6,.5),0,.4)),lambda i:M((bend(P(C(COW[0]),-8,1.9),1.,.45),0,1),(r_(Q.MOAN,.5,4.,i=2),.4,.8),room='huge',wet=.5,dur=7))
S.update(roar_megalodon=(lambda i:M((sat(r_(Q.BST,.52,3.4,i=4),1.8),0,1),(r_(RO_,.55,3.,i=1),.05,.7),(lp(r_(SP,.4,3.,i=2),1600),0,.7),(tone([(0,62),(.3,90),(1,40)],3.2,(1,.7,.5),(5,.03),.05),0,.6),room='cave',wet=.35,dur=5.4),0),
 roar_kraken=(lambda i:M((r_(Q.CALL,.48,3.4),0,1),(tone([(0,90),(.25,260),(.6,170),(1,70)],3.6,(1,.9,.8,.6,.4,.3),(6,.04),.10,1,(21,.6)),0,.9),(r_('80-cc0-creature-sfx/**/burble*',.4,3.,i=3),.2,.6),room='cave',wet=.4,dur=5.6),0),
 roar_tyrant=(lambda i:M((sat(r_(Q.BST,.60,3.4,i=2),2.),0,1),(trum(0,-8,1.8),.04,.8),(R(P(C(COW[0]),-14,1.7),19),0,.7),(r_(BE,.55,3.,i=0),.05,.6),room='huge',wet=.35,dur=5.4),0),
 roar_nileking=(lambda i:M((R(sat(P(C('5-234145-A'),-14,2.2),3.4),11,.8),0,1),(sat(r_(Q.BST,.66,3.,i=1),2.),.1,.9),(hp(r_('horror-breathing/*',.8,2.6),600),.1,.5),room='hall',wet=.3,dur=5.),0),
 roar_wintermoose=(lambda i:M((sat(P(C(COW[4]),-6,2.1),1.8),0,1),(tone([(0,130),(.2,340),(.7,410),(1,160)],3.4,(1,.8,.6,.5,.3,.2),(5,.03),.12,4),.05,.7),(r_(Q.MOAN,.6,3.2,i=0),0,.6),room='huge',wet=.55,dur=6.),0))
LD=dict(roar=.24,megalodon=.2,kraken=.2,tyrant=.2,nileking=.2,wintermoose=.2,fish=.10)
if __name__=='__main__':
    want=sys.argv[1:];bad=0;it=[]
    for n,(f,i) in S.items():
        if want and not any(n.startswith(w) for w in want):continue
        try:x=finish(f(i),next((v for k,v in LD.items() if n.startswith(k)),.16));save(x,Q.O+n+'.ogg',4);it.append((n,x))
        except Exception as e:bad+=1;print('BAD',n,repr(e)[:200])
    print(len(it),'bad',bad);picture(it,'/tmp/snd.png');[print(n,round(len(x)/SR,2),int(cent(x)),end=' | ') for n,x in it]
    used=sorted({c for c in USED});open('/tmp/used_esc.txt','w').write('\n'.join(used))
