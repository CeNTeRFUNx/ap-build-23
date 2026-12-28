import sys,time
from lib import *
def terrain(xr,zr,h,pick,skip=None,depth=2):
    d={}
    for x in range(*xr):
        for z in range(*zr):
            y=h(x,z)
            for k in range(depth):d[(x,y-.5-k,z)]=pick(x,z,k)
    return d
def dtree(d,x,z,h,seed,br=[]):
    r=np.random.default_rng(seed);tips=[];big=h>13;off=[(0,0),(1,0),(0,1),(1,1)] if big else [(0,0)]
    for y in range(h):
        for a,b in off:
            if y<h-2 or (a,b)==(0,0):d[(x+a,y+.5,z+b)]='logw' if r.uniform()<.4 else 'log'
    for a,b in((2,0),(-1,0),(0,2),(1,-1)) if big else((1,0),(-1,0),(0,1),(0,-1)):
        for y in range(r.integers(1,3)):d[(x+a,y+.5,z+b)]='log'
    for y in range(4,h,2):
        dx,dz=[(1,0),(-1,0),(0,1),(0,-1)][r.integers(4)];L=r.integers(2,5 if h<12 else 7);q=(x,y+.5,z)
        for i in range(1,L+1):q=(x+dx*i+(dx>0)*big,y+.5+i//2,z+dz*i+(dz>0)*big);d[q]='logw' if r.uniform()<.5 else 'log'
        tips.append(q)
    return tips
def drape(s,tips,r,n=3,l=(.6,2.2)):
    sg=[]
    for t in tips:
        for _ in range(n):sg.append(((t[0]+r.uniform(-.5,.5),t[1]-.5,t[2]+r.uniform(-.5,.5)),(t[0]+r.uniform(-.6,.6),t[1]-.5-r.uniform(*l),t[2]+r.uniform(-.5,.5)),r.uniform(.5,1.4)))
    s.strands(sg,.010,0,3)
def forest():
    s=Sc(1920,1080,(3.4,1.25,10.4),(-.6,3.7,-3),62);r=np.random.default_rng(4);nz=lambda x,z:np.sin(x*.8+z*.5)+np.cos(z*.7-x*.4)
    d=terrain((-24,25),(-30,13),lambda x,z:int(1*(np.sin(x*.5)+np.cos(z*.45+x*.2)>1.15 and abs(x)>5)),lambda x,z,k:'silk' if nz(x,z)>1.55 else 'soilw' if nz(x,z)>.6 else 'grass' if r.uniform()<.25 else 'soil')
    TR=[(-9,1,14),(8,2,15),(-12,-6,16),(11,-5,14),(-7,-11,15),(7,-13,17),(14,-10,12),(-16,-13,15),(1,-20,16),(-5,-23,17),(10,-22,16),(-18,-3,12),(18,-3,13),(-12,-20,16)];tips=[]
    for i,(x,z,h) in enumerate(TR):tips+=dtree(d,x,z,h,i)
    s.blocks(d);drape(s,tips,r)
    s.web((-9.6,5.6,-2.3),(1,0,1.9),(0,1,0),2.9,1);s.web((9.6,6.2,-1.0),(1,0,-1.9),(0,1,.1),3.2,2);s.web((-6.,9.5,-9.4),(1,.1,0),(0,1,0),3.8,3);s.web((6,9.,-12),(1,0,.2),(0,1,0),4.2,4);s.web((0,12,-15),(1,0,0),(0,1,0),4.5,14)
    sg=[]
    for i in range(110):
        a,b=TR[r.integers(14)],TR[r.integers(14)]
        if a!=b and a[1]<0 and b[1]<0 and np.hypot(a[0]-b[0],a[1]-b[1])<17:sg.append(((a[0]+.5,r.uniform(3,14),a[1]+.5),(b[0]+.5,r.uniform(3,14),b[1]+.5),r.uniform(.6,1.8)))
    s.strands(sg,.014,.13,12)
    for i,(x,z,y) in enumerate(((-5.4,1.2,4.0),(5.4,-2.2,4.4),(-3.9,-9,5),(9.2,-7,3.6),(-13,-1,4))):s.cocoon((x,y,z),13,1.9,i)
    s.sp('colossus',(-.7,0,-6.6),.10,glow=.9,step=1.,chel=.35,pitch=.12,palp=.4)
    s.sp('stalker',(-7.9 ,4.2,2.55),0,1.15,glow=.7,M=wall((0,0,1)),step=.6);s.sp('stalker',(4.6,0,2.6),-.75,1.05,glow=.7,step=.9,chel=.5)
    for i in range(16):s.sp('spiderling',(r.uniform(-5,-1.2),0,r.uniform(1,7)),r.uniform(-.3,1.2),.24,step=r.uniform(.2,1))
    s.human((2.9,0,4.4),np.pi+.45,1.5,head=(-.4,0));h=s.hand
    return s.render([torch_l(h,(-.7,2.6,-6),3.6,2.7),dict(type='dir',pos=(-.45,.75,-.62),at=(0,3,-4),span=20,col=(.42,.62,.95),pow=2.0,vol=1.0),dict(pos=(-1.6,3.0,2.2),at=(-.6,3.0,-5),col=(.80,.86,1),pow=3.6,rad=3.6,sfov=100,vol=.05),dict(pos=(5,3,11),at=(0,0,0),col=(.5,.6,.8),pow=.45,rad=5,sh=False)],amb=(.036,.050,.068),fogc=(.011,.018,.025),fog=.042,expo=1.35,smap=2600,aor=.35)
def cavern(rx_,ry_,rz_,cy,box,mix,seed=8,eye=None,keep=2.2):
    r=np.random.default_rng(seed);d={}
    for x in range(box[0],box[1]):
        for y in range(-2,box[3]):
            for z in range(box[4],box[5]):
                q=np.sqrt((x/rx_)**2+((y-cy)/ry_)**2+(z/rz_)**2)+.07*np.sin(x*1.3+z)+.06*np.cos(z*1.1+y)+.05*np.sin(y*1.7+x*.6)
                fl=y<=-1 and q<1.1
                if(.96<q<1.24 or fl) and (eye is None or np.linalg.norm(np.array([x,y+.5,z])-eye)>keep):d[(x,y+.5,z)]=mix(x,y,z,r)
    return d
def mixl(x,y,z,r):
    n=np.sin(x*.9+z*.6)+np.cos(z*.8-y*.9);return 'silk' if n>1.45 else 'deepw' if n>.4 else 'stone' if r.uniform()<.25 else 'deep'
def lair():
    e=np.array((2.6,1.9,10.4));s=Sc(1920,1080,e,(-.5,2.7,-1.5),60);r=np.random.default_rng(8);d=cavern(12.5,9,12.5,1.5,(-15,16,0,13,-15,15),mixl,eye=e);s.blocks(d);W=np.array([k for k in d if k[1]>4])
    s.sp('broodmother',(-.9,0,-2.6),.38,glow=.9,b=B('broodmother'),step=.6,chel=.75,pitch=-.16,h=.86,feet=THREAT(B('broodmother'),.9),abdp=.12,palp=.6)
    for i,(x,z,n) in enumerate(((-7.4,3,9),(-4.8,6.2,7),(7.2,1.6,10),(5.5,4.7,6),(-7,-5,9),(6,-6,9),(0,-8.5,8),(1.6,7.8,5))):s.eggs((x,0,z),n,i,1.15)
    for i,(x,z,y) in enumerate(((-5.4,1.5,3.8),(6.4,-2.6,4.2),(-4,-7,5),(3.6,-7.4,4.8),(-8.2,-2,4.1),(8.6,2.4,4.6))):s.cocoon((x,y,z),9.6,2.0,i+20)
    sg=[]
    for i in range(170):
        a,b=W[r.integers(len(W))],W[r.integers(len(W))]
        if 4<np.linalg.norm(a-b)<14 and a[2]<6 and b[2]<6:sg.append((a,b,r.uniform(.5,1.7)))
    s.strands(sg,.012,.12,10);s.web((-7.4,5.4,-6.4),(1,0,-1),(0,1,.1),3.2,5);s.web((7.6,5.8,-6.0),(1,0,1),(0,1,0),3.2,6)
    s.sp('widow',(5.6,0,2.4),-2.0,.7,step=.6);s.sp('albino',(-4.9,0,4.3),1.0,.8,step=.7,chel=.6)
    for i in range(26):s.sp('spiderling',(r.uniform(-4.5,3.4),0,r.uniform(1.6,6.4)),r.uniform(-.5,1.2),.23,step=r.uniform(.2,1))
    for i in range(14):x,z=r.uniform(-4,5),r.uniform(2,7.5);s.cubes([(x,.05,z)],'bone',(.09,.07,r.uniform(.3,.6)),ry(r.uniform(0,3)))
    for x,z in((-2.6,5.6),(2.9,5.9)):s.cubes([(x,.17,z)],'bone',.34,ry(.6));Y=ry(.6);s.cubes([np.array([x,.2,z])+Y@np.array([a,0,.171]) for a in(-.08,.08)],'black',(.08,.08,.01),Y)
    s.human((3.3,0,5.3),np.pi+.55,1.5,sword=True,arm2=.8,head=(-.35,0));h=s.hand
    return s.render([torch_l(h,(-1,2.4,-3),3.8,2.7),dict(pos=(-4.5,7.2,-7),at=(-.5,1,0),col=(1,.16,.08),pow=2.2,rad=3.6,sfov=120,vol=1.6),dict(pos=(-3.6,5.2,4.6),at=(-.9,1.8,-2),col=(1,.72,.52),pow=4.4,rad=3.0,sfov=80,vol=.15),dict(pos=(3,3,11),at=(0,0,0),col=(.7,.6,.6),pow=.35,rad=5,sh=False)],amb=(.036,.030,.036),fogc=(.012,.006,.008),fog=.040,expo=1.4,smap=2600,aor=.35)
def caves():
    e=np.array((2.7,1.75,11));s=Sc(1920,1080,e,(1.5,2.6,0),60);r=np.random.default_rng(5);d={}
    for x in range(-10,11):
        for y in range(-2,11):
            for z in range(-26,14):
                cx=2.4*np.sin(z*.16);q=np.hypot((x-cx)/4.9,(y-2.6)/4.5)+.10*np.sin(x*1.1+z*.7)+.08*np.cos(z*.9+y*1.2)
                if (.98<q<1.35 or(y<0 and q<1.3)) and (y<0 or np.linalg.norm(np.array([x,y+.5,z])-e)>3.4):d[(x,y+.5,z)]=mixl(x,y,z,r)
    s.blocks(d);W=[k for k in d if k[1]>1];sg=[]
    for _ in range(3000):
        a,b=W[r.integers(len(W))],W[r.integers(len(W))]
        if len(sg)<230 and abs(a[2]-b[2])<5 and np.hypot(a[0]-b[0],a[1]-b[1])>3 and a[2]<5:sg.append((a,b,r.uniform(.5,1.5)))
    s.strands(sg,.010,.10,8);s.web((1.4,3.6,-7.5),(1,0,.1),(0,1,0),3.9,3,18,14);s.web((-3.6,5.2,1.6),(1,0,1.4),(0,1,0),2.1,8)
    top=7.4;hang=(2.15,2.6,5.0);s.strands([((hang[0],top,hang[2]),(hang[0],hang[1]+.15,hang[2]),1.3)],.012,0)
    b=B('weaver');f={(i,q):np.array([q*(.30+.12*i),(.55 if i<2 else 1.0)-.25*i+(.5 if i>1 else 0),(.95,.55,-.15,-.75)[i]]) for i in range(4) for q in(-1,1)};s.sp('weaver',hang,.0,1.15,b=b,M=ry(-.5)@rx(1.25),h=0.,feet=f,chel=.6,glow=.15)
    s.sp('albino',(-2.35,2.6,4.2),0,.95,M=np.stack([unit(np.cross([1,.15,0],[.1,-.5,.86])),unit(np.array([1,.15,0])),unit(np.array([.1,-.5,.86]))],1)@np.eye(3),step=.8,chel=.8,trans=.25)
    s.sp('albino',(-.9,0,-3.4),.2,1.0,step=.9,chel=.5,trans=.25)
    for i,(x,y,z) in enumerate(((3.4,4.0,-1.5),(-2.6,4.2,-4.5),(4.2,3.9,-9),(.4,4.6,-11))):s.cocoon((x,y,z),7.2,1.8,i+40)
    s.eggs((4.6,0,5.2),9,3,.9);s.eggs((3.2,0,-4),8,6,.9)
    s.human((.55,0,6.6),np.pi-.35,1.3,walk=.35,head=(.0,0));h=s.hand
    return s.render([torch_l(h,(.4,2.2,-4),3.8,2.4),dict(pos=(3.6,3.5,-15),at=(1,2,-2),col=(.25,.75,.9),pow=4.2,rad=3.4,sfov=110,vol=2.6),dict(pos=(3.2,3.6,8.5),at=(1,2.8,3.6),col=(.85,.85,1),pow=1.6,rad=2.2,sfov=80,vol=.1),dict(pos=(-1,2,11),at=(0,0,0),col=(.6,.7,.8),pow=.3,rad=4,sh=False)],amb=(.030,.040,.048),fogc=(.006,.012,.015),fog=.05,expo=1.4,smap=2400,aor=.3)
def bedroom():
    s=Sc(1920,1080,(2.3,1.75,3.9),(-1.75,1.95,-2.2),66);d={}
    for x in range(-5,6):
        for z in range(-5,6):d[(x,-.5,z)]='dplank';d[(x,4.5,z)]='dplank'
        for y in range(4):d[(x,y+.5,-5)]='plank' if y else 'cob'
        for y in range(4):d[(x,y+.5,5)]='plank'
    for z in range(-5,6):
        for y in range(4):d[(-5,y+.5,z)]='plank' if y else 'cob';d[(5,y+.5,z)]='plank'
    for x in(-2,-1,0):
        for y in(1,2):d.pop((x,y+.5,-5))
    for x in(-5,-3,1,5):
        for y in range(4):d[(x,y+.5,-5)]='log'
    s.blocks(d);s.cubes([(-1,2,-5)],'dplank',(3,.09,.12));s.cubes([(-1.5,2,-5),(-.5,2,-5)],'dplank',(.09,2,.12))
    s.cubes([(-3.4,.28,-.6)],'dplank',(1.5,.5,2.7));s.cubes([(-3.4,.62,-.35)],'wool',(1.44,.24,2.1));s.cubes([(-3.4,.66,-1.55)],'white',(1.2,.22,.5))
    L=np.stack([[1,0,0],[0,0,-1.],[0,1,0]],1);s.human((-3.4,.70,1.0),0,0,False,1.6,lie=L);s.cubes([(-3.4,.86,.05)],'wool',(1.42,.34,1.75))
    s.cubes([(3.6,.5,-4)],'plank',(1.6,1,.8));s.cubes([(3.3,1.12,-4)],'lamp',(.2,.24,.2),emis=1.2,sh=False);s.cubes([(-1.9,.35,-4.0)],'plank',(.7,.7,.7))
    s.sp('stalker',(-2.9,3.99,-.4),0,1.15,M=np.stack([[-1,0,0],[0,-1,0],[0,0,1.]],1)@ry(.55),step=.7,chel=.8,pitch=.15,glow=.8,palp=.5)
    s.sp('nightmare',(-1.40,.62,-6.75),.12,1.7,chel=.35,pitch=.02,glow=.35,step=.5)
    r=np.random.default_rng(3)
    for i in range(9):s.sp('spiderling',(r.uniform(-2.4,1.5),0,r.uniform(-3.5,1)),r.uniform(-3,3),.20,step=.7)
    s.sp('spiderling',(-2.95,1.03,.4),2.6,.18,step=.5)
    for c,x,y,q in(((-4.35,3.35,-4.35),(1,0,-1),(0,1,0),1.1),((4.2,3.3,-4.3),(1,0,1),(0,1,0),1.2)):s.web(c,x,y,q,3,13,9,.005)
    s.strands([((r.uniform(-4.4,4),3.98,r.uniform(-4.4,1)),(r.uniform(-4.4,4),r.uniform(2.6,3.98),r.uniform(-4.4,1)),r.uniform(.4,1)) for _ in range(34)],.005,.06,6)
    return s.render([dict(pos=(.9,5.6,-12.),at=(-1.6,1.2,-2),col=(.42,.62,1.),pow=34,rad=2.6,sfov=70,vol=2.4),dict(pos=(3.0,1.6,-3.4),at=(-2.6,2.6,-.2),col=(1,.52,.2),pow=2.0,rad=2.3,sfov=130,vol=.7),dict(pos=(-.4,2.6,-3.6),at=(-3,2.6,0),col=(.45,.62,1),pow=2.2,rad=2.4,sh=False),dict(pos=(-1.4,2.2,-4.3),at=(-1.4,2,-7),col=(.6,.72,1),pow=1.3,rad=1.2,sh=False)],amb=(.030,.038,.055),fogc=(.006,.008,.013),fog=.05,expo=1.5,smap=2600,aor=.22)
def nightmare():
    s=Sc(1920,1080,(0,1.7,13),(0,6.2,-6),64);r=np.random.default_rng(6);d={}
    for z in range(-30,14):
        w=1+int(abs(np.sin(z*.7))*1.6);c=int(round(1.6*np.sin(z*.22)))
        for x in range(c-w,c+w+1):
            d[(x,-.5,z)]='flesh' if r.uniform()<.35 else 'deepw'
            for k in range(1,2+int(r.uniform(0,4))):d[(x,-.5-k,z)]='deep'
    for i in range(34):
        x,y,z=r.uniform(-22,22),r.uniform(-7,15),r.uniform(-28,0)
        if abs(x)>6:
            for _ in range(14):d[tuple(np.round([x+r.normal()*1.2,y+r.normal()*.7,z+r.normal()*1.2]))]='deepw' if r.uniform()<.5 else 'flesh'
    s.blocks(d);s.sp('nightmare',(0,-3.2,-14),.0,8.6,glow=1.1,step=.7,chel=.65,pitch=.42,h=1.05,palp=.5)
    for x,z,y,q in((-14,-20,-6,4.6),(15,-22,-6,4.9)):s.sp('nightmare',(x,y,z),-x*.03,q,glow=1.3,step=.9,chel=.4,pitch=.2,lod=1)
    sg=[]
    for i in range(130):a=np.array([r.uniform(-20,20),r.uniform(6,20),r.uniform(-26,2)]);sg.append((a,a+[r.uniform(-9,9),r.uniform(-14,2),r.uniform(-5,5)],r.uniform(.6,2.4)))
    s.strands(sg,.014,.10,10);s.web((0,12.5,-22),(1,0,0),(0,1,0),13,9,22,16,.03)
    for i in range(8):s.cocoon(((-1)**i*r.uniform(5,11),r.uniform(3.5,8),r.uniform(-11,3)),22,2.,i+60)
    s.human((-1.2,0,6.8),np.pi-.15,1.5,head=(-.6,0));h=s.hand
    return s.render([torch_l(h,(0,3,-6),2.6,2.2),dict(pos=(0,9,-29),at=(0,3,0),col=(1,.10,.05),pow=11,rad=7,sfov=110,vol=1.5),dict(pos=(-9,15,6),at=(0,5,-10),col=(.55,.45,.7),pow=2.6,rad=8,sfov=90,vol=.25),dict(pos=(0,3,13),at=(0,0,0),col=(.8,.55,.6),pow=.5,rad=5,sh=False)],amb=(.042,.018,.021),fogc=(.035,.006,.005),fog=.032,expo=1.35,smap=2400,aor=.5)
def village():
    s=Sc(1920,1080,(1.2,2.0,14),(-.3,3.6,-3),60);r=np.random.default_rng(7);d=terrain((-24,25),(-26,16),lambda x,z:0,lambda x,z,k:('path' if abs(x-round(1.3*np.sin(z*.25)))<=1 else 'silk' if np.sin(x*.6+z*.4)+np.cos(z*.5-x*.3)>1.5 else 'grass' if r.uniform()<.6 else 'soil'))
    def house(x0,z0,w,l,h):
        for x in range(w):
            for z in range(l):
                e=x in(0,w-1) or z in(0,l-1);cn=x in(0,w-1) and z in(0,l-1)
                for y in range(h):
                    if e:
                        win=y==1 and not cn and ((x in(0,w-1) and z==l//2) or (z==l-1 and x==1));door=z==l-1 and x==w//2 and y<2
                        if not win and not door:d[(x0+x,y+.5,z0+z)]='log' if cn else 'cob' if y==0 else 'plank'
        for k in range((w+3)//2):
            for z in range(-1,l+1):
                for x in(k-1,w-k):
                    if r.uniform()>.07:d[(x0+x,h+k+.5,z0+z)]='roof'
                if 0<=z<l and z in(0,l-1):
                    for x in range(k,w-k):d[(x0+x,h+k+.5,z0+z)]='plank'
    house(-10,-3,6,6,4);house(6,-5,6,7,4);house(-9,-15,7,6,4);house(5,-17,7,6,4);tips=dtree(d,-14,2,13,3)+dtree(d,14,4,12,5);s.blocks(d);drape(s,tips,r)
    A=[(-4,7,0),(-4,6,-1),(-7,8,-1),(6,6,-1),(6,7,-3),(9,8,-2),(-3,6,-12),(5,7,-14),(-14,9,2),(14,8,4),(6,3,-1),(-5,3,2)];sg=[]
    for i in range(46):
        a,b=A[r.integers(12)],A[r.integers(12)]
        if a!=b:sg.append((np.array(a)+r.uniform(-1,1,3),np.array(b)+r.uniform(-1,1,3),r.uniform(.6,1.8)))
    s.strands(sg,.012,.42,16)
    for i in range(130):x=r.choice([-10,-4,6,12])+r.uniform(-1,1);sg.append(0);z=r.uniform(-4,3);s.strands([((x,r.uniform(3,7),z),(x+r.uniform(-2.5,2.5),r.uniform(0,1),z+r.uniform(-1,2)),r.uniform(.4,1.2))],.010,.05,4) if i<70 else None
    s.web((.9,5.2,-1.2),(1,0,-.1),(0,1,0),4.2,11,20,14,.011);s.web((-.6,6,-13),(1,0,0),(0,1,0),4.4,12)
    s.sp('tarantula',(9.0,7.9,-1.2),-.5,2.0,M=ry(-.7)@rx(.35),step=.6,chel=.6);s.sp('stalker',(-4.45,2.9,-.2),0,1.2,M=np.stack([unit(np.cross([1,0,0],[0,-.75,.66])),[1,0,0],unit(np.array([0,-.75,.66]))],1),step=.8,chel=.5,glow=.7)
    s.sp('weaver',(.9,5.1,-1.05),0,1.25,M=wall((0,0,1)),step=.3);s.sp('widow',(-7.2,0,4.6),1.3,.8,step=.7);s.sp('jumper',(4.3,0,5.4),-1.1,.75,step=.8);s.sp('tarantula',(-1.8,0,-8.5),.15,1.6,step=.9,chel=.7)
    for i in range(14):s.sp('spiderling',(r.uniform(-3,3),0,r.uniform(-1,8)),r.uniform(-1,1),.24,step=r.uniform(.2,1))
    for i,(x,y,z) in enumerate(((-3.2,3.3,1.4),(3.9,3.6,.4),(4.6,3.4,-9),(-2.4,4,-7),(13.4,4.2,4))):s.cocoon((x,y,z),7.5,1.9,i+80)
    s.cubes([(-4.9,1.45,5.2)],'log',(.3,2.9,.3));s.cubes([(-4.9,3.0,5.2)],'lamp',.34,emis=1.0,sh=False)
    s.human((-1.1,0,8.1),np.pi-.1,1.4,walk=.3,head=(-.2,0));h=s.hand
    return s.render([torch_l(h,(0,2,-3),3.0,2.4),dict(type='dir',pos=(.55,.36,-.75),at=(0,3,-2),span=22,col=(1.,.42,.22),pow=2.0,vol=1.0),dict(pos=(-4.9,3.4,5.2),at=(-5,1,0),col=(1,.6,.25),pow=1.3,rad=2,sfov=130,vol=.8),dict(pos=(2,5,13),at=(0,0,0),col=(.65,.6,.85),pow=.75,rad=7,sh=False)],amb=(.062,.052,.074),fogc=(.040,.022,.022),fog=.030,expo=1.25,smap=2800,aor=.35)
def battle():
    e=np.array((-3.6,1.0,9.6));s=Sc(1920,1080,e,(.2,2.75,-1.0),64);r=np.random.default_rng(18);d=cavern(13,9.5,13,1.5,(-16,17,0,14,-16,16),mixl,eye=e,keep=3);s.blocks(d);b=B('broodmother');p=b['p']
    f=THREAT(b,1.15);f={k:v+[0,.15,0] if k[0]<1 else v for k,v in f.items()};s.sp('broodmother',(2.5,0,-2.2),-.55,b=b,glow=1.2,chel=1.05,pitch=-.20,h=.98,feet=f,abdp=.35,palp=1.1)
    pl=np.array((-4.1,0,3.6));s.human(pl,2.25,1.7,sword=True,arm2=1.9,walk=.45,head=(-.45,0));h=s.hand
    m=np.array((-1.7,2.6,1.5));s.blob(m,(.34,.34,.34),COC,5,.25,18,20,.3);s.strands([(m+r.normal(size=3)*.2,m+np.array([2.4,1.2,-2.0])*r.uniform(.7,1.05)+r.normal(size=3)*.3,r.uniform(.5,1.5)) for _ in range(26)]+[(m,m+r.normal(size=3)*.9,.8) for _ in range(22)],.010,.03,5)
    for i in range(34):q=pl+[r.uniform(-.5,5.5),0,r.uniform(-4.2,2.2)];v=pl-q;s.sp('spiderling',q if i>4 else q+[0,r.uniform(.3,1),0],np.arctan2(v[0],v[2]),.27,step=r.uniform(.3,1.3),pitch=-.2*(i<5))
    s.sp('jumper',(-6.0,1.5,4.9),1.75,.8,feet={(i,q):rest(B('jumper'),i,q)+[0,.35 if i<2 else -.25,.45 if i<2 else -.4] for i in range(4) for q in(-1,1)},pitch=-.35,chel=.9,glow=.3)
    for i,(x,z,n) in enumerate(((7,3,9),(3.5,5.5,7),(-5,-5,9),(5.4,-7,9),(8.5,-2,9))):s.eggs((x,0,z),n,i+30,1.2)
    for i,(x,z,y) in enumerate(((-4.4,-4,4.6),(6.6,-1,4.8),(-1.6,-8,5.4),(5.6,4,4.4))):s.cocoon((x,y,z),9.8,2.,i+90)
    W=np.array([k for k in d if k[1]>4]);sg=[]
    for i in range(190):
        a,c=W[r.integers(len(W))],W[r.integers(len(W))]
        if 4<np.linalg.norm(a-c)<14 and min(np.linalg.norm(a-e),np.linalg.norm(c-e))>6:sg.append((a,c,r.uniform(.5,1.6)))
    s.strands(sg,.012,.12,10);s.web((6,6.4,-7.6),(1,0,.6),(0,1,0),3.6,5)
    return s.render([torch_l(h,(1.8,2.6,-2.6),4.6,2.8),dict(pos=(6.5,7.4,-7.5),at=(0,1,0),col=(1,.15,.07),pow=3.4,rad=3.8,sfov=120,vol=1.7),dict(pos=(-.6,3.6,4.6),at=(2.3,3.0,-1.6),col=(1,.80,.62),pow=8.0,rad=3.0,sfov=80,vol=.15),dict(pos=(-3,3,10),at=(0,0,0),col=(.7,.6,.6),pow=.4,rad=5,sh=False)],amb=(.038,.031,.038),fogc=(.013,.006,.008),fog=.040,expo=1.45,smap=2600,aor=.35)
def widow():
    s=Sc(1920,1080,(1.15,1.45,3.5),(-.12,1.62,0),46);r=np.random.default_rng(2);d={}
    for x in range(-7,8):
        for z in range(-9,3):
            d[(x,-.5,z)]='soilw' if r.uniform()<.4 else 'soil'
    dtree(d,-3,-1,12,3);dtree(d,3,-1,12,8);dtree(d,-5,-6,13,2);dtree(d,5,-7,14,9);dtree(d,0,-9,14,4);s.blocks(d);s.web((0,1.95,-.12),(1,0,0),(0,1,0),2.35,21,26,24,.0042,.05)
    s.sp('widow',(.12,2.1,.0),0,.80,M=wall((0,0,1))@ry(.35),step=.4,chel=.5,feet=None);s.blob((-1.02,1.35,.02),(.17,.34,.17),COC,3,.12,22,20,.2);s.blob((.98,1.18,.02),(.12,.12,.2),COC,4,.12,18,18,.2)
    for i in range(6):s.sp('spiderling',(r.uniform(-1.3,1.3),r.uniform(.7,3),.0),0,.09,M=wall((0,0,1))@ry(r.uniform(-3,3)),step=.4)
    s.strands([((r.uniform(-3,3),r.uniform(2,5),r.uniform(-7,-1)),(r.uniform(-4,4),r.uniform(1,6),r.uniform(-7,-1)),r.uniform(.4,1)) for _ in range(60)],.006,.1,8)
    return s.render([dict(pos=(-1.8,3.6,3.0),at=(0,1.7,0),col=(1,.62,.32),pow=2.6,rad=1.7,sfov=70,vol=.3),dict(pos=(1.2,4.4,-5.5),at=(0,1.6,0),col=(.40,.62,1),pow=11,rad=2.2,sfov=90,vol=1.6)],amb=(.026,.034,.046),fogc=(.008,.012,.018),fog=.055,expo=1.35,smap=2400,aor=.10)
def scream():
    b=B('nightmare');p=b['p'];h=p['h'];Z=p['ceph'][2]*2;r=np.random.default_rng(1);b=build('nightmare',0,1.7);s=Sc(1920,1080,(.06,h-.02,Z+1.02),(0,h-.15,Z*.7),50)
    s.sp('nightmare',(0,0,0),0,1,b=b,glow=.6,chel=.60,pitch=.06,palp=1.5,feet={(0,1):(.78,h+.28,1.42),(0,-1):(-.74,h+.10,1.52),(1,1):(1.25,h-.5,1.2),(1,-1):(-1.3,h-.35,1.1)})
    s.strands([((r.uniform(-1.8,1.8),h+r.uniform(.4,1.2),r.uniform(-1.4,-.1)),(r.uniform(-1.8,1.8),h-r.uniform(.2,1.2),r.uniform(-1.4,-.1)),r.uniform(.3,1.2)) for _ in range(70)],.0028,.08,10)
    return s.render([dict(pos=(-.22,h+.55,Z+.75),at=(0,h,Z*.6),col=(1,.90,.78),pow=3.4,rad=.6,sfov=90),dict(pos=(.9,h+.5,-.6),at=(0,h,Z),col=(1,.10,.05),pow=5,rad=.7,sfov=100,vol=.8),dict(pos=(-.8,h-.6,Z+.2),at=(0,h,Z*.5),col=(.3,.5,1),pow=.9,rad=.6,sh=False)],amb=(.030,.030,.036),fogc=(.006,.003,.003),fog=.35,expo=1.45,vig=.9,aor=.05,smap=2400)
if __name__=='__main__':
    for n in sys.argv[1:]:t=time.time();globals()[n]().save(f's_{n}.png');print(n,round(time.time()-t,1))
