"""Blocks drawn from nothing, the way the game draws them today: few tones, tones that turn cooler as they darken, shapes instead of specks,
light from the upper left. Replaces the recoloured drawings of the stones, soils, turfs, woods and lamps."""
import os,sys,zlib
import numpy as np
from PIL import Image
T='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/block/'
N=16
def oklab(L,C,h):
    a,b=C*np.cos(np.radians(h)),C*np.sin(np.radians(h));l=(L+.3963377774*a+.2158037573*b)**3;m=(L-.1055613458*a-.0638541728*b)**3;s=(L-.0894841775*a-1.2914855480*b)**3
    r=np.array([4.0767416621*l-3.3077115913*m+.2309699292*s,-1.2684380046*l+2.6097574011*m-.3413193965*s,-.0041960863*l-.7034186147*m+1.7076147010*s]);r=np.clip(r,0,1);return 255*np.where(r<=.0031308,12.92*r,1.055*r**(1/2.4)-.055)
def ramp(L,C,h,spread=.17,turn=16,n=7):
    """dark to light: shadows lean to violet-blue, lights to yellow, colour is richest a little below the middle."""
    o=[]
    for i in range(n):
        t=i/(n-1)-.5;l=np.clip(L+spread*2*t*(.55 if t>0 else .62),.05,.97);d=((270 if t<0 else 95)-h+180)%360-180;hh=h+np.sign(d)*min(abs(d),turn*abs(t)*2);o.append(oklab(l,C*(1-.55*max(0,t)*1.2)*(1-.25*max(0,-t)),hh))
    return np.array(o)
rs=lambda k:np.random.default_rng(zlib.crc32(str(k).encode()))
def noise(k,p,q=None): # tileable value noise with p by q cells
    q=q or p;g=rs(k).random((q,p));y,x=np.mgrid[0:N,0:N];u=x*p/N;v=y*q/N;i=np.floor(u).astype(int);j=np.floor(v).astype(int);f=u-i;g_=v-j;f=f*f*(3-2*f);g_=g_*g_*(3-2*g_);G=lambda a,b:g[b%q,a%p];return (G(i,j)*(1-f)+G(i+1,j)*f)*(1-g_)+(G(i,j+1)*(1-f)+G(i+1,j+1)*f)*g_
def rank(a):r=a.ravel().argsort().argsort().reshape(a.shape)/(a.size-1.);return r
def calm(l): # no lonely pixels: one that agrees with none of its four neighbours joins the majority
    o=l.copy();s=[np.roll(l,d,ax) for ax in(0,1) for d in(1,-1)];alone=~np.any([q==l for q in s],axis=0);m=np.sort(np.array(s),0)[1:3].mean(0).round().astype(int);o[alone]=m[alone];return o
def paint(l,R):return R[np.clip(np.round(l).astype(int),0,len(R)-1)]
def save(n,a,al=None):
    a=np.clip(a,0,255);al=np.full((N,N),255.) if al is None else al;Image.fromarray(np.dstack([a,al]).astype(np.uint8)).save(T+n+'.png')
q_=lambda a,cuts,vals:np.array(vals)[np.digitize(rank(a),cuts)]
# ---- kinds of surface; every one answers a map of tones 0..6
def rock(k,dirn=0): # broad soft plates with a few cracks
    a=noise(k,4,5 if dirn else 4)+.55*noise(str(k)+'b',8,8 if not dirn else 4)*1.;l=q_(a,(.10,.38,.78,.95),(2,3,3.4,4,5));l=np.floor(l+.5*(noise(str(k)+'c',8)>.5)).astype(int);l=calm(calm(l));r=rs(str(k)+'cr')
    for _ in range(2):
        x,y=r.integers(16,size=2);dx=1
        for i in range(r.integers(3,6)):l[y%16,x%16]=1 if i%3 else 2;l[(y-1)%16,x%16]=min(5,l[(y-1)%16,x%16]+1);x+=dx;y+=r.integers(-1,2) if i%2 else 0
    return l
def cobble(k,n=9):
    r=rs(k);P=[(x+.5+r.uniform(-.3,.3),y+.5+r.uniform(-.3,.3)) for y in range(3) for x in range(3)][:n];P=[(x*16/3+(y%2 if 0 else 0),y*16/3) for x,y in P];yy,xx=np.mgrid[0:N,0:N]+.5;D=np.array([np.hypot((xx-x+8)%16-8,((yy-y+8)%16-8)*1.12) for x,y in P]);o=np.sort(D,0);i=D.argmin(0);gap=o[1]-o[0]<1.15;t=np.array([r.choice([3,3,4]) for _ in P]);l=t[i]
    up=np.roll(gap,1,0)|np.roll(gap,1,1);dn=np.roll(gap,-1,0)|np.roll(gap,-1,1);l=np.where(up&~dn,l+1,np.where(dn&~up,l-1,l));l=np.where(gap,1,l);return l
def slabs(k,rows,cols,off,chip=0,soft=1): # courses of stones: rows heights, columns per row, shift per row
    l=np.full((N,N),3);r=rs(k);y0=0;inner=noise(str(k)+'i',4,8)
    for j,h in enumerate(rows):
        w=16//cols[j%len(cols)];s=off[j%len(off)]
        for c in range(cols[j%len(cols)]):
            tone=r.choice([3,3,4]) if soft else 3
            for y in range(h):
                for x in range(w):
                    X=(c*w+s+x)%16;Y=(y0+y)%16
                    if y==h-1 or x==w-1:v=1 if y==h-1 else 1
                    elif y==0:v=tone+1+(x in(1,2,3))
                    elif x==0:v=tone+1
                    elif y==h-2 or x==w-2:v=tone-1
                    else:v=tone+(1 if inner[Y,X]>.80 else -1 if inner[Y,X]<.14 else 0)
                    l[Y,X]=v
        y0+=h
    if chip:
        for _ in range(3):
            x,y=r.integers(16,size=2)
            for i in range(r.integers(4,8)):l[y%16,x%16]=1;l[(y+1)%16,x%16]=min(6,l[(y+1)%16,x%16]+1);x+=1;y+=r.integers(-1,2)
    return l
def polished(k):
    a=noise(k,4)+.4*noise(str(k)+'p',8);l=calm(q_(a,(.22,.78),(3,3,4)));l[0,:]=5;l[:,0]=5;l[15,:]=1;l[:,15]=1;l[14,1:15]=np.minimum(l[14,1:15],3)-1;l[1:15,14]=np.minimum(l[1:15,14],3)-1;l[1,1:6]=5;l[1:4,1]=5;l[0,15]=l[15,0]=3;return l
def pillar(k):
    c=[2,4,5,4,3,1,2,4,4,3,1,2,4,5,4,3];l=np.tile(np.array(c),(N,1));a=noise(k,8,4);l=np.where((a>.80)&(l>2),l-1,l);l[0]=np.maximum(l[0]-1,1);l[15]=np.maximum(l[15]-1,1);return l
def pillar_top(k):
    y,x=np.mgrid[0:N,0:N];d=np.minimum(np.minimum(x,15-x),np.minimum(y,15-y));l=np.array([4,2,3,4,4,2,3,4])[d];l[0,:]=5;l[:,0]=5;l[15,:]=2;l[:,15]=2;return l
SIGN=dict(eye=['................','................','.....######.....','...##......##...','..#..######..#..','.#..##....##..#.','#..##..##..##..#','#..#..####..#..#','#..#..####..#..#','#..##..##..##..#','.#..##....##..#.','..#..######..#..','...##......##...','.....######.....','................','................'],
 web=['................','.#.....##.....#.','..#....##....#..','...#..####..#...','....##.##.##....','....#..##..#....','...#.#.##.#.#...','.##############.','.##############.','...#.#.##.#.#...','....#..##..#....','....##.##.##....','...#..####..#...','..#....##....#..','.#.....##.....#.','................'],
 hexa=['................','................','.....######.....','....#......#....','...#..####..#...','..#..#....#..#..','.#..#..##..#..#.','.#..#.####.#..#.','.#..#.####.#..#.','.#..#..##..#..#.','..#..#....#..#..','...#..####..#...','....#......#....','.....######.....','................','................'],
 moth=['................','.##..........##.','.####..##..####.','.#..##.##.##..#.','.#...######...#.','.##..######..##.','..##.######.##..','...##########...','....########....','...##.####.##...','..##..####..##..','..#...####...#..','..##...##...##..','...##..##..##...','................','................'],
 fang=['................','..############..','..#..........#..','..#.##....##.#..','..#.##....##.#..','..#.###..###.#..','..#.###..###.#..','..#..##..##..#..','..#..##..##..#..','..#..##..##..#..','..#...#..#...#..','..#...#..#...#..','..#..........#..','..############..','................','................'],
 leaf=['................','.......##.......','......####......','.....##.###.....','....##..####....','...##.#.#####...','...#...##.###...','..##.#.##.####..','..#...###..###..','..##.#.##.####..','...#...##.###...','...##.#.#####...','....##..####....','.....######.....','.......##.......','................'],
 coil=['................','..##########....','.##........##...','.#..######..##..','.#.##....##..#..','.#.#..##..#..#..','.#.#.#..#.#..#..','.#.#.#.##.#..#..','.#.#.#....#..#..','.#.#..######.#..','.#.##.......##..','.#..#########...','.##.............','..############..','................','................'],
 star=['................','.......##.......','.......##.......','......####......','......####......','..##..####..##..','...##########...','....###..###....','....###..###....','...##########...','..##..####..##..','......####......','......####......','.......##.......','.......##.......','................'])
def chiseled(k,sign):
    l=polished(k);m=np.array([[c=='#' for c in r] for r in SIGN[sign]]);up=np.roll(m,1,0)&~m;l[1:15,1:15]=np.where(m[1:15,1:15],1,l[1:15,1:15]);b=np.zeros_like(m);b[1:15,1:15]=up[1:15,1:15];l=np.where(b,5,l);return l
def tufts(k,den=26): # top of a turf: short strokes in clumps
    l=q_(noise(k,4)+.5*noise(str(k)+'t',8),(.25,.75),(3,3,4)).astype(int);r=rs(str(k)+'s')
    for i in range(den):
        x,y=r.integers(16,size=2);t=r.choice([2,4,5]);
        for j in range(r.integers(2,4)):l[(y+j)%16,x%16]=t
        if t>3:l[(y+j+1)%16,x%16]=2
    return calm(l)
def soil(k):
    l=calm(q_(noise(k,5)+.6*noise(str(k)+'d',8),(.16,.44,.80),(2,3,3,4))).astype(int);r=rs(str(k)+'p')
    for _ in range(5):x,y=r.integers(16,size=2);l[y%16,x%16]=5;l[y%16,(x+1)%16]=4;l[(y+1)%16,x%16]=2;l[(y+1)%16,(x+1)%16]=1
    return l
def sand(k):
    y,x=np.mgrid[0:N,0:N];a=np.sin((y+1.6*np.sin(x*2*np.pi/16+1))*2*np.pi/8)*.5+noise(k,8)*.9;return calm(q_(a,(.12,.55,.9),(3,3,4,5))-0).astype(int)
def gravel(k):
    r=rs(k);yy,xx=np.mgrid[0:N,0:N]+.5;P=r.random((22,2))*16;D=np.array([np.hypot((xx-x+8)%16-8,(yy-y+8)%16-8) for x,y in P]);o=np.sort(D,0);i=D.argmin(0);t=r.choice([2,3,4,4,5],22);l=t[i];l=np.where(o[1]-o[0]<.7,1,l);hi=(np.roll(l,1,0)==1)&(l>1);return np.where(hi,np.minimum(l+1,6),l)
def bark(k):
    r=rs(k);l=np.zeros((N,N),int);h=r.choice([2,3,4],16);
    for x in range(16):l[:,x]=h[x] if x%4 else 1
    for x in range(16):
        y=r.integers(16);n=r.integers(3,8)
        for j in range(n):l[(y+j)%16,x]=max(1,l[(y+j)%16,x]+(1 if x%4!=0 else 1))
    for _ in range(5):
        x,y=r.integers(16,size=2);l[y,x]=1;l[y,(x+1)%16]=1;l[(y+1)%16,x]=np.clip(l[(y+1)%16,x]+1,0,6)
    return l
def rings(k):
    y,x=np.mgrid[0:N,0:N];d=np.maximum(np.abs(x-7.5),np.abs(y-7.5));e=.35*np.hypot(x-7.5,y-7.5)+.65*d+.5*noise(k,4);l=np.where(np.floor(e*1.15).astype(int)%2==0,4,3);return l,d
def planks(k):
    l=np.full((N,N),3);r=rs(k)
    for b in range(4):
        y=b*4;t=[4,3,4,3][b];l[y:y+3]=t;l[y]=t+1;l[y+3]=1;s=(b*7+3)%16;l[y:y+3,s]=1;l[y:y+3,(s+1)%16]=t+1
        for _ in range(3):x=r.integers(16);j=y+1+r.integers(2);n=r.integers(3,7);[l.__setitem__((j,(x+i)%16),t-1) for i in range(n) if l[j,(x+i)%16]!=1]
    return l
def leaves(k):
    r=rs(k);l=np.full((N,N),1);al=np.full((N,N),255.);al[rank(noise(k,8)+.3*noise(str(k)+'x',16))<.13]=0
    for i in range(30):
        x,y=r.integers(16,size=2);t=r.choice([3,3,4,5])
        for dx,dy,o in((0,0,1),(1,0,0),(0,1,0),(-1,0,0),(1,1,-1)):l[(y+dy)%16,(x+dx)%16]=t+o;al[(y+dy)%16,(x+dx)%16]=255
    return l,al
def lamp(k):
    y,x=np.mgrid[0:N,0:N];d=np.minimum(np.minimum(x,15-x),np.minimum(y,15-y));a=noise(k,4)*2+d*.62;l=np.clip(np.round(a),0,6).astype(int);l=calm(l);fr=d==0;return l,fr
def threads(k): # wool, silk
    y,x=np.mgrid[0:N,0:N];l=np.where((x+y)%4<2,4,3)+0;l=np.where((x-y)%8==0,l-1,l);l=l+(noise(k,4)>.72)*1-(noise(str(k)+'w',4)<.22)*1;return l
def plates(k,h=5): # chitin: overlapping scales
    l=np.full((N,N),3);
    for j in range(4):
        for i in range(-1,3):
            cx=i*8+(4 if j%2 else 0);cy=j*4
            for y in range(6):
                w=[4,4,4,3,2,1][y]
                for x in range(-w,w):
                    X=(cx+x+4)%16;Y=(cy+y)%16;l[Y,X]=5 if y==0 and abs(x+.5)<3 else 1 if x in(-w,w-1) or y==5 else 4 if x<0 and y<3 else 3
    return l
# ---- colour of every people and land: lightness, richness, hue
FAM=dict(silkstone=(.62,.012,300),chitin=(.40,.045,20),cinder=(.40,.022,35),fossil=(.74,.048,85),geode=(.55,.065,300),mire=(.47,.032,150),sang=(.42,.075,12),rime=(.76,.035,235),honey=(.72,.090,78),tomb=(.52,.022,195),lunar=(.72,.016,270),noct=(.36,.050,285),rust=(.55,.085,48),spore=(.62,.045,350),formic=(.55,.070,55),jade=(.62,.060,165),scarlet=(.43,.072,25),serpent=(.70,.045,100),pollen=(.72,.050,345),husk=(.78,.052,82),nacre=(.80,.032,205),umbral=(.38,.045,300),pyre=(.46,.075,42),brood=(.50,.065,345),silk=(.82,.012,310),bone=(.80,.035,88))
MOTIF=dict(silkstone='web',chitin='fang',cinder='star',fossil='coil',geode='star',mire='leaf',sang='eye',rime='star',honey='hexa',tomb='eye',lunar='moth',noct='moth',rust='hexa',spore='leaf',formic='hexa',jade='leaf',scarlet='fang',serpent='coil',pollen='moth',husk='coil',nacre='star',umbral='eye',pyre='hexa',brood='web')
R_={k:ramp(*v) for k,v in FAM.items()}
def fam(f):
    R=R_[f];S=lambda n,l,RR=R:save(n,paint(l,RR)) if os.path.exists(T+n+'.png') else None
    S(f+'_rock',rock(f));S(f+'stone',rock(f)) if f=='silk' else 0;S(f+'_bricks',slabs(f+'b',(8,8),(1,2),(0,4)) if f not in('silkstone','chitin','umbral','tomb') else slabs(f+'b',(4,4,4,4),(2,2),(0,4)));S(f+'_tiles',slabs(f+'t',(8,8),(2,2),(0,0)) if f not in('jade','formic','umbral') else slabs(f+'t',(4,4,4,4),(2,2),(0,4)))
    S(f'cracked_{f}_bricks',slabs(f+'b',(8,8),(1,2),(0,4),1) if f not in('silkstone','chitin','umbral','tomb') else slabs(f+'b',(4,4,4,4),(2,2),(0,4),1));S('polished_'+f,polished(f));S('chiseled_'+f,chiseled(f,MOTIF.get(f,'web')));S(f+'_pillar',pillar(f));S(f+'_pillar_top',pillar_top(f));S(f+'_cobble',cobble(f+'c'))
SOIL=dict(webbed_soil=(.42,.018,40,'soil'),web_dirt=(.36,.022,40,'soil'),blood_soil=(.32,.050,18,'soil'),rime_sand=(.86,.018,235,'sand'),wax_soil=(.58,.070,75,'soil'),grave_soil=(.38,.018,190,'soil'),lunar_dust=(.80,.012,270,'sand'),noct_soil=(.32,.045,285,'soil'),rust_sand=(.64,.085,52,'sand'),spore_loam=(.46,.040,350,'soil'),rust_gravel=(.52,.060,48,'gravel'),lunar_gravel=(.66,.014,270,'gravel'),grave_gravel=(.50,.018,195,'gravel'),formic_soil=(.48,.065,52,'soil'),jade_gravel=(.60,.045,165,'gravel'),scarlet_ash=(.38,.060,20,'soil'),serpent_sand=(.82,.045,88,'sand'),pollen_dust=(.82,.085,90,'sand'),husk_sand=(.84,.032,82,'sand'),nacre_sand=(.88,.018,200,'sand'),umbral_soil=(.32,.040,300,'soil'),pyre_ash=(.40,.045,42,'soil'),brood_loam=(.42,.055,345,'soil'),fossil_soil=(.62,.040,78,'soil'),rot_loam=(.36,.020,70,'soil'),mire_mud=(.36,.022,70,'soil'),mire_gravel=(.46,.020,90,'gravel'),shard_sand=(.72,.050,305,'sand'),ossuary_sand=(.84,.028,88,'sand'),bone_gravel=(.72,.028,85,'gravel'),charred_soil=(.27,.014,40,'soil'),ember_gravel=(.36,.030,38,'gravel'),smoulder_stone=(.33,.022,38,'rock'),ash_stone=(.46,.010,60,'rock'),ash_block=(.55,.008,60,'sand'),hot_cinder=(.40,.090,40,'rock'),web_dirt1=(.36,.022,40,'soil'),web_dirt2=(.36,.022,40,'soil'),webbed_soil1=(.42,.018,40,'soil'),webbed_soil2=(.42,.018,40,'soil'),silkstone=(.62,.012,300,'rock'),silkstone1=(.62,.012,300,'rock'),silkstone2=(.62,.012,300,'rock'),silkstone3=(.62,.012,300,'rock'),webbed_silkstone=(.70,.010,300,'rock'),grey_silkstone=(.50,.012,290,'rock'),pale_geode=(.78,.030,305,'rock'),geode_cobble=(.55,.060,300,'cobble'),fossil_cobble=(.72,.040,85,'cobble'),red_clay_rock=(.46,.080,28,'rock'),lichen_rock=(.52,.040,130,'cobble'),trilobite_stone=(.60,.026,80,'rock'),pebble_block=(.64,.012,250,'rock'),bone_tiles=(.82,.030,88,'tiles'),seed_shell=(.42,.050,55,'plates'),scolo_shell=(.42,.095,22,'plates'),snake_skin=(.62,.050,95,'plates'),shed_skin=(.84,.030,85,'plates'),
 wax_block=(.80,.070,85,'polished'),paper_wall=(.90,.022,88,'polished'),jade_lacquer=(.42,.110,24,'planks'),wing_silk=(.84,.030,340,'threads'),silk_block=(.90,.008,320,'threads'),black_silk=(.28,.012,300,'threads'),crimson_silk=(.44,.120,20,'threads'),violet_silk=(.46,.090,300,'threads'),teal_silk=(.56,.070,195,'threads'),amber_silk=(.70,.110,75,'threads'),fluff_block=(.94,.006,250,'threads'),petal_rose=(.55,.085,15,'threads'),petal_blush=(.80,.055,5,'threads'),petal_white=(.94,.010,100,'threads'),petal_blue=(.60,.055,255,'threads'),giant_cap=(.50,.075,28,'rock'),spore_cap=(.72,.070,5,'rock'),leaf_dead=(.50,.085,48,'plates'),leaf_gold=(.74,.110,82,'plates'),ant_store=(.55,.055,62,'soil'),tar_block=(.17,.008,300,'polished'),marrow_block=(.46,.100,18,'rock'),toxic_shroom_block=(.60,.090,130,'rock'),dimplecap_block=(.52,.040,310,'rock'),plumpcap_block=(.58,.045,0,'rock'))
KIND=dict(soil=soil,sand=sand,gravel=gravel,rock=rock,cobble=cobble,polished=polished,plates=plates,planks=planks,threads=threads,tiles=lambda k:slabs(k,(8,8),(2,2),(0,0)))
SPR=dict(sand=.09,soil=.15,threads=.10,rock=.13,gravel=.17)
TURF=dict(blood_moss=(.46,.120,18,'blood_soil'),rime_moss=(.86,.022,225,'silkstone'),comb_moss=(.72,.120,82,'wax_soil'),grave_moss=(.52,.050,175,'grave_soil'),lunar_moss=(.80,.020,255,'lunar_dust'),noct_moss=(.44,.090,290,'noct_soil'),rust_moss=(.62,.100,62,'rust_sand'),spore_moss=(.66,.080,350,'spore_loam'),formic_moss=(.64,.090,70,'formic_soil'),jade_moss=(.55,.085,150,'web_dirt'),scarlet_moss=(.42,.085,38,'scarlet_ash'),serpent_moss=(.62,.070,170,'serpent_sand'),pollen_moss=(.62,.050,110,'web_dirt'),fern_turf=(.56,.105,128,'web_dirt'),husk_moss=(.76,.050,88,'husk_sand'),nacre_moss=(.78,.045,195,'nacre_sand'),umbral_moss=(.48,.085,298,'umbral_soil'),pyre_moss=(.60,.120,50,'pyre_ash'),brood_moss=(.56,.100,345,'brood_loam'),web_grass=(.60,.030,310,'web_dirt'),silk_moss=(.80,.012,310,'web_dirt'),dusk_moss=(.52,.050,285,'web_dirt'),crystal_moss=(.66,.070,300,'shard_sand'),ember_moss=(.46,.110,42,'charred_soil'),frost_moss=(.86,.025,230,'rime_sand'),marrow_moss=(.52,.105,20,'web_dirt'),mire_moss=(.52,.075,125,'mire_mud'))
def turf(n):
    L,C,h,under=TURF[n];C=C if C<.06 else .06+(C-.06)*.45;R=ramp(L,C,h,.12,20);a=tufts(n);save(n+'_top',paint(a,R));u=SOIL.get(under,(.36,.022,40,'soil'));US=ramp(*u[:3],SPR.get(u[3],.15));s=paint(KIND[u[3]](under),US);r=rs(n+'side');dep=[3]*16
    for x in range(16):dep[x]=int(np.clip(3+round(1.6*np.sin(x*2*np.pi/16*3+r.random())+r.uniform(-.9,.9)),2,6))
    b=tufts(n+'side')
    for x in range(16):
        for y in range(dep[x]):s[y,x]=R[int(np.clip(b[y,x]+(1 if y==0 else 0)-(y==dep[x]-1),1,6))]
        s[dep[x],x]=s[dep[x],x]*.80
    save(n+'_side',s)
WOOD=dict(bonewood=((.80,.030,85),(.84,.030,85),(.52,.110,18)),gloamwood=((.34,.030,300),(.58,.040,320),(.60,.070,310)),emberwood=((.28,.020,40),(.52,.085,45),(.62,.130,55)),shardwood=((.50,.050,300),(.72,.045,310),(.66,.080,200)),rotwood=((.34,.025,80),(.52,.040,85),(.48,.060,115)),bloodwood=((.32,.050,15),(.50,.095,20),(.46,.130,18)),frostwood=((.66,.020,230),(.84,.018,220),(.84,.040,215)),mournwood=((.38,.020,190),(.56,.030,180),(.50,.050,180)),palewood=((.74,.012,90),(.88,.018,90),(.84,.030,130)),nightwood=((.26,.035,285),(.42,.055,290),(.42,.090,285)),ironwood=((.44,.045,45),(.62,.070,55),(.60,.100,60)),fernwood=((.40,.040,65),(.60,.060,75),(.52,.100,135)),scaleswood=((.40,.035,60),(.62,.050,80),(.56,.080,155)),petalwood=((.62,.025,20),(.82,.035,40),(.80,.080,350)))
def wood(w):
    b,p,l=WOOD[w];RB,RP=ramp(*b,.15),ramp(*p,.12);save(w+'_log',paint(bark(w),RB));t,d=rings(w);c=paint(t,RP);c[d>7]=paint(bark(w+'e'),RB)[d>7];save(w+'_log_top',c);save(w+'_planks',paint(planks(w),RP));st=np.tile(rs(w+'st').choice([3,3,4,4,5],16),(N,1));st=np.where(noise(w+'n',8,2)<.22,st-1,st);save(f'stripped_{w}_log',paint(st,RP));c=paint(t,RP);c[d>7]=RP[2];save(f'stripped_{w}_log_top',c);v,al=leaves(w);save(w+'_leaves',paint(v,ramp(l[0]-.03,l[1]*.82,l[2],.13,14)),al)
LAMP=dict(ember=(.72,.170,55,'cinder'),prism=(.80,.100,310,'geode'),marrow=(.78,.120,60,'fossil'),mire=(.80,.130,125,'mire'),silk=(.88,.060,90,'silk'),blood=(.62,.180,25,'sang'),rime=(.88,.060,220,'rime'),honey=(.82,.140,80,'honey'),grave=(.78,.070,180,'tomb'),lunar=(.90,.035,260,'lunar'),noct=(.70,.130,295,'noct'),rust=(.76,.140,65,'rust'),spore=(.78,.100,5,'spore'),formic=(.80,.145,75,'formic'),jade=(.84,.090,165,'jade'),scarlet=(.68,.170,40,'scarlet'),serpent=(.82,.090,175,'serpent'),pollen=(.86,.120,90,'pollen'),husk=(.84,.120,82,'husk'),nacre=(.92,.040,200,'nacre'),umbral=(.72,.130,300,'umbral'),pyre=(.76,.165,55,'pyre'),brood=(.74,.130,350,'brood'),venom=(.80,.170,130,'mire'))
def lamps(n):
    L,C,h,f=LAMP[n];l,fr=lamp(n);R=ramp(L,C,h,.20,26);a=paint(l,R);F=R_[f];y,x=np.mgrid[0:N,0:N];a[fr]=F[2];a[(y==0)|(x==0)]=F[4];a[(y==15)|(x==15)]=F[1]
    for i in(4,11) if n not in('venom','lunar','nacre') else():pass
    save(n+'_lamp',a)
def go():
    for f in FAM:fam(f)
    for n,(L,C,h,k) in SOIL.items():
        if os.path.exists(T+n+'.png'):save(n,paint(KIND[k](n),ramp(L,C,h,SPR.get(k,.15))))
    for i in(1,2):
        if os.path.exists(T+f'chitin_bricks{i}.png'):save(f'chitin_bricks{i}',paint(slabs(f'chitinb{i}',(4,4,4,4),(2,2),(0,4)),R_['chitin']))
    [turf(n) for n in TURF if os.path.exists(T+n+'_top.png')];[wood(w) for w in WOOD if os.path.exists(T+w+'_log.png')];[lamps(n) for n in LAMP if os.path.exists(T+n+'_lamp.png')]
    print('neo ok')
if __name__=='__main__':go()
