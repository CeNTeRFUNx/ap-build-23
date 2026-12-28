from pix import *
import os
G='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/gui/bossbar/'
# canvas 288x72, 4 animation frames + fill + trough stacked. One texel = one gui pixel. Health line is thin, the creature is the picture.
CH_=72;YM=40;C=144
TIER={k:t for t,L in enumerate((('emperor','colossus','reaper','thousand','hive','skullback'),('broodmother','twin','abyss','boneking'),('leviathan','sleeper','voidmother'))) for k in L}
TR=[(150,4),(182,4),(220,5)]
R['shell']=H('0e0a14 241a2c 40304a 645070 9484a0 cbbcd0');R['deep']=H('061420 0c2c40 164e60 247c84 54b4a8 b4f0d4');R['ghost']=H('0a3040 146478 28a4b0 6ce0d8 c0fff0 ffffff');R['fire']=H('5a1408 a82c0c ec6414 ffa428 ffe070 fffcd0');R['vio']=H('300c50 641c98 a838dc e070fc fcb8ff ffffff');R['venom']=H('123014 2c6420 54a828 98e038 d8fc78 fcffd8');R['gore']=H('38060e 700c1c b41c28 e84838 ff9070 ffe0c8')
class P:
    """drawing helpers, x is measured from the centre and mirrored"""
    def __init__(s,ph):s.a=Art(288,CH_);s.ph=ph;s.t=ph*np.pi/2
    def m(s,f):
        for sd in(-1,1):f(lambda *q:[(C+sd*x,YM+y) for x,y in q],sd)
    def flame(s,x,y,h,r,k=0,w=1.):
        for sd in(-1,1):
            u=np.linspace(0,1,7);sw=np.sin(u*4.2-s.t*1.+k+sd)*u*2.6*w;s.a.line([(C+sd*x+a_,YM+y-b*h) for a_,b in zip(sw,u)],np.r_[3.4,5.2,4.6,3.4,2.4,1.5,.6]*w,r,gain=-.2,flat=1);s.a.line([(C+sd*x+a_,YM+y+.4-b*h*.6) for a_,b in zip(sw*.8,u)],np.r_[2.,3.,2.4,1.8,1.2,.8,.4]*w,r,gain=1.7,flat=1)
    def drip(s,x,y,l,r,w=2.6):
        l=l+[0,1,2,0][(s.ph+int(abs(x)))%4]*.8;s.a.line([(C+x,YM+y),(C+x,YM+y+l*.6),(C+x,YM+y+l)],[w,w*.62,w*.9],r,curve=False)
    def wing(s,x,y,k,mem,bone,fl=2.):
        f=np.sin(s.t)*fl
        def g(X,sd):
            tip=[(x+16*k,y-17*k-f),(x+34*k,y-15*k-f*1.3),(x+41*k,y-2*k-f*.8),(x+35*k,y+11*k),(x+19*k,y+14*k)];w=(x+13*k,y-14*k-f*.8);B=(x-4*k,y+3)
            pts=[B,w]
            for i,p in enumerate(tip):
                pts.append(p)
                if i<4:q=tip[i+1];pts.append(((p[0]+q[0])/2*.80+w[0]*.20,(p[1]+q[1])/2*.80+(w[1]+6*k)*.20))
            s.a.poly(X(*pts),mem,gain=-.5)
            for p in tip[1:]:s.a.line(X(w,((w[0]+p[0])/2+1.5*k,(w[1]+p[1])/2-1.5*k),p),[1.8,1.5,.6],bone,gain=.2)
            s.a.line(X(B,(x+3*k,y-6*k),w,tip[0]),[4.4*k**.5,3.6*k**.5,3*k**.5,.7],bone,gain=.1)
        s.m(g)
    def eyes(s,L,r='gore'):
        for x,y,z in L:s.a.ball((C+x,YM+y),z,r,gain=.9);s.a.dot(int(C+x-.5),int(YM+y-z*.4),(r,5))
    def skull(s,y,k,r='bone',eye='fire',teeth=5):
        a=s.a;a.poly([(C-5.6*k,YM+y+3*k),(C+5.6*k,YM+y+3*k),(C+4.2*k,YM+y+11*k),(C-4.2*k,YM+y+11*k)],r,gain=-.6);a.ball((C,YM+y),8.6*k,r,ry=8*k);s.m(lambda X,sd:a.ball(X((6.2*k,y+3.4*k))[0],2.8*k,r))
        s.m(lambda X,sd:a.ball(X((3.7*k,y+1.8*k))[0],2.5*k,'void',gain=-4,flat=1));s.m(lambda X,sd:a.ball(X((3.7*k,y+2.1*k))[0],1.35*k,eye,gain=1.6,flat=1))
        a.poly([(C,YM+y+4.6*k),(C-1.5*k,YM+y+7.2*k),(C+1.5*k,YM+y+7.2*k)],'void',gain=-4,flat=1);[a.dot(int(C+(i-teeth/2+.5)*2),int(YM+y+q),(r,0)) for i in range(teeth) for q in(9.4*k,10.4*k)]
def rails(p,W,h,r,th=1.8,over=4,cap=None):
    a=p.a;t,b=YM-h/2-1.2,YM+h/2+1.2;L=W/2+over
    a.line([(C-L,t),(C+L,t)],th,r,curve=False,gain=.4);a.line([(C-L,b),(C+L,b)],th,r,curve=False,gain=-.7)
def vert(p,W,r,n,h,spk=4,down=0):
    for i in range(n):
        x=20+(W/2-24)*i/(n-1);p.m(lambda X,sd:(p.a.line(X((x,-h),(x+1.5,-h-spk*.6),(x+4,-h-spk)),[3,2.2,.6],r),down and p.a.line(X((x,h),(x-1,h+down*.6),(x+2,h+down)),[2.6,1.8,.6],r,gain=-.5)))
def draw(n,ph):
    t=TIER[n];W,Hh=TR[t];p=P(ph);a=p.a;h=Hh/2+1.4;E=W/2;s1=np.sin(p.t);c1=np.cos(p.t)
    if n=='broodmother': # she stands over the line on eight legs
        for i,(kx,ky,fx) in enumerate(((22,-19,36),(38,-23,58),(52,-20,79),(62,-14,97))):
            d=(1.2*s1 if i%2 else -1.2*s1);p.m(lambda X,sd:(a.line(X((8,-6+i),(kx*.6,ky*.7),(kx,ky+d*sd)),[4.6,4,3.6],'royal'),a.line(X((kx,ky+d*sd),(fx*.62+kx*.4,ky*.4),(fx,12-i)),[3.6,2.6,.7],'royal',gain=-.2),a.ball(X((kx,ky+d*sd))[0],2.4,'gold')))
        rails(p,W,Hh,'royal');p.m(lambda X,sd:[(a.line(X((E-q,h),(E-q,h+l*.5)),.9,'silk'),a.ball(X((E-q,h+l))[0],r_,'silk',ry=r_*1.35)) for q,l,r_ in((2,9,3.4),(13,6,2.6),(23,8,2.))])
        a.ball((C,YM-9),13,'royal',ry=10);a.poly([(C-9,YM-15),(C-5,YM-24),(C-2,YM-18),(C,YM-27),(C+2,YM-18),(C+5,YM-24),(C+9,YM-15)],'gold');a.ball((C,YM-17),2,'gore',gain=1.4)
        p.m(lambda X,sd:(a.line(X((4.5,0),(8.5,6),(8,13),(3.4,19+s1*.6)),[7.4,6.4,4.4,.8],'royal' if 0 else 'bone'),a.ball(X((5,0))[0],4.6,'royal')))
        p.eyes([(-4,-9,3.1),(4,-9,3.1),(-9,-11,1.9),(9,-11,1.9),(-3,-14,1.3),(3,-14,1.3),(-10,-6,1.2),(10,-6,1.2)])
    if n=='twin': # two heads looking apart, tied by one web
        p.m(lambda X,sd:[a.line(X((E+4,y),(E+13-abs(y)*.3,y*1.7),(E+22-abs(y)*.6,y*2.2+(1 if y>0 else -1)*2)),[1.8,1.6,.6],'silk') for y in(-9,-4,4,9)]);p.m(lambda X,sd:[a.line(X((E+k_,-9-k_*.7),(E+k_+4,0),(E+k_,9+k_*.7)),.9,'silk') for k_ in(5,11)])
        for i in range(4):p.m(lambda X,sd:a.line(X((24,-3),(32+i*11,-15+i*2.4+s1*sd*(1 if i%2 else -1)),(44+i*14,-5),(48+i*14,3)),[4,3.2,2.2,.6],'purple'))
        rails(p,W,Hh,'purple')
        p.m(lambda X,sd:(a.ball(X((13,-6))[0],11.5,'purple',ry=9.6),a.line(X((17,1),(23,7),(20,15)),[6,5,.7],'bone'),a.line(X((9,2),(12,9),(8,15)),[5,4,.7],'bone'),a.line(X((9,-13),(12,-21),(20,-25)),[4.4,3.2,.7],'bone'),a.line(X((18,-11),(25,-16),(31,-15)),[3.6,2.6,.7],'bone')))
        for q in(-1,1):p.eyes([(q*10,-6,2.4),(q*17,-6,2.4),(q*13.5,-10,1.6),(q*21,-9,1.3),(q*6,-9,1.2)],'gore' if q<0 else 'ghost')
        a.poly([(C,YM-13),(C+3.4,YM-7),(C,YM+2),(C-3.4,YM-7)],'vio',gain=.6)
    if n=='abyss': # crystal growths, one slit eye in the dark
        for x,hh,lean,w in((14,28,2,5),(23,22,6,4.4),(33,14,7,3.6),(48,8,5,3),(E-14,10,-3,3),(E-5,17,1,4),(E+4,23,6,4.6),(E+12,12,12,3.4)):p.m(lambda X,sd:a.poly(X((x-w/2,-2),(x+lean-w*.35,-hh*.8),(x+lean+w*.1,-hh),(x+lean+w*.5,-hh*.74),(x+w/2,-2)),'deep' if x%2 else 'teal',gain=.5+.5*(ph==(int(x)%4))))
        for x,hh in((9,17),(19,11),(30,7),(E-9,9),(E,14)):p.m(lambda X,sd:a.poly(X((x-2,2),(x+.4,hh),(x+2.2,2)),'teal',gain=-.2))
        rails(p,W,Hh,'iron');p.m(lambda X,sd:(a.line(X((4,8),(17,6),(23,-3),(17,-13),(12,-24)),[4,4.4,4,3,.7],'iron'),a.line(X((22,-3),(30,-8),(36,-6)),[3,2,.6],'iron')))
        a.ball((C,YM-2),15.5,'iron',ry=10.5);a.ball((C,YM-2),12,'void',ry=7.4,gain=-3,flat=1);a.ball((C,YM-2),7.4,'ghost',ry=6.8,gain=-.6);a.ball((C,YM-2),4.8,'ghost',ry=4.6,gain=1.2,flat=1);a.line([(C,YM-8),(C,YM-2),(C,YM+4)],[.9,2.6,.9],'void',gain=-4,flat=1);[a.poly([(C+x-1.4,YM+6),(C+x+1.4,YM+6),(C+x,YM+11-abs(x)*.18)],'bone') for x in(-10,-6,-2,2,6,10)]
    if n=='boneking':
        for i in range(6):p.m(lambda X,sd:a.line(X((22+i*12,2),(27+i*12,9-i*.4),(23+i*12,17-i*1.5)),[2.8,2.6,.7],'bone',gain=-.3))
        for i in range(5):p.m(lambda X,sd:a.line(X((26+i*13,-3),(29+i*13,-7),(34+i*13,-10+i*.6)),[3,2,.6],'bone'))
        a.line([(C-E-3,YM-h),(C+E+3,YM-h)],1.8,'bone');a.line([(C-E-3,YM+h),(C+E+3,YM+h)],1.8,'bone',gain=-.6);[p.m(lambda X,sd:a.ball(X((24+i*11.6,0-h))[0],1.9,'bone')) for i in range(7)]
        p.m(lambda X,sd:(a.line(X((E+1,8),(E+2,0),(E+1,-7)),[3.4,2.6,4.4],'gold'),a.poly(X((E-5,-6),(E+7,-6),(E+4,-1),(E-2,-1)),'gold')));p.flame(E+1,-6,15,'fire',0,1.15)
        p.m(lambda X,sd:a.line(X((8,-10),(20,-14),(27,-24),(22,-34)),[6.4,5.6,4,.8],'bone'));p.skull(-9,1.42,'bone','fire',7)
        a.poly([(C-12,YM-18),(C-14,YM-30),(C-7,YM-24),(C,YM-36),(C+7,YM-24),(C+14,YM-30),(C+12,YM-18)],'gold');a.poly([(C-12,YM-20),(C+12,YM-20),(C+11.6,YM-16),(C-11.6,YM-16)],'gold',gain=.8);[a.ball((C+x,YM-18),1.5,'gore',gain=1.5) for x in(-8,0,8)]
    if n=='hive': # dripping comb, somebody lives in it
        p.wing(E-4,-2,.62,'silk','amber',3.4)
        rails(p,W,Hh,'amber',2.6);[p.drip(x,h,6+(x*7%9),'amber',3.) for x in(-66,-57,-46,-37,-27,27,36,47,58,67)];[a.ball((C+x,YM-h),2+(x%3)*.5,'amber',ry=1.8) for x in range(-70,75,9)]
        hx=lambda x,y,r_:[(C+x+r_*np.cos(q),YM+y+r_*np.sin(q)) for q in np.pi/6+np.arange(6)*np.pi/3]
        for x,y in((0,-7),(-11.2,-7),(11.2,-7),(-5.6,-16.7),(5.6,-16.7),(-16.8,2.6),(16.8,2.6),(-5.6,2.6),(5.6,2.6),(0,12),(-22,-7),(22,-7),(0,-26)):a.poly(hx(x,y,6.8),'amber');a.poly(hx(x,y,4.2),'chitin',gain=-2.6,flat=1)
        [p.drip(x,14,8+(x*x%5),'amber',2.8) for x in(-8,0,7)];p.eyes([(-5.6,2.6,2.),(5.6,2.6,2.),(-11.2,-7,2.6),(11.2,-7,2.6),(0,-7,3.2),(-5.6,-16.7,1.8),(5.6,-16.7,1.8)],'fire');a.line([(C,YM-9),(C,YM-5)],1.2,'void',gain=-4,flat=1)
    if n=='skullback': # ram skull
        for i in range(8):x=22+i*7.4;p.m(lambda X,sd:(a.line(X((x,-3),(x+1,-7),(x+3.6,-11+i*.7)),[3,2,.6],'bone'),a.ball(X((x,-h))[0],2.2,'bone')))
        rails(p,W,Hh,'gore',1.8);p.m(lambda X,sd:[a.ball(X((22+i*7.4,h))[0],1.7,'bone',gain=-.5) for i in range(8)]);[p.drip(x,h,5+abs(x)%6,'gore',2.) for x in(-68,-51,-39,40,53,66)]
        p.m(lambda X,sd:(a.line(X((E+1,0),(E+9,-3),(E+15,-10),(E+13,-17)),[5,4.4,3,.7],'bone'),a.line(X((E+1,1),(E+8,5),(E+14,3)),[4,3,.7],'bone',gain=-.4)))
        p.m(lambda X,sd:(a.line(X((6,-15),(17,-23),(28,-18),(30,-7),(22,-1),(16,-5),(18,-10)),[7.6,8,7.4,6.4,5,3.6,.8],'wood' if 0 else 'shell'),[a.line(X((x,y),(x+dx,y+dy)),1.,'bone',curve=False) for x,y,dx,dy in((14,-25,2,6),(21,-26,-.4,6),(29,-20,-4.6,3.6),(33,-11,-6,.6),(27,0,-2.4,-4.6))]))
        a.poly([(C-9,YM-14),(C+9,YM-14),(C+7,YM-1),(C+4.4,YM+12),(C-4.4,YM+12),(C-7,YM-1)],'bone');a.ball((C,YM-13),9.6,'bone',ry=6);p.m(lambda X,sd:(a.poly(X((3,-7),(8.4,-10),(7.6,-3.6),(4,-3)),'void',gain=-4,flat=1),a.ball(X((5.8,-6.4))[0],1.5,'gore',gain=1.6,flat=1),a.line(X((1.8,5),(2.2,8.6)),1.8,'void',gain=-4,flat=1)));a.line([(C,YM-17),(C-1,YM-11),(C+1,YM-6),(C,YM-1)],.9,'bone',gain=-2.4,flat=1);a.poly([(C-3,YM-20),(C,YM-27),(C+3,YM-20)],'bone')
    if n=='colossus': # the hill has a face
        rs=np.random.default_rng(4);rails(p,W,Hh,'stone',2.4)
        for i in range(9):x=24+i*6.8;r_=2.4+rs.random()*2.6;p.m(lambda X,sd:(a.ball(X((x,-3.4))[0],r_,'stone'),a.ball(X((x+3,3.6))[0],r_*.8,'stone',gain=-.5)));p.m(lambda X,sd:a.ball(X((x,-3.8-r_*.5))[0],r_*.95,'moss',ry=r_*.5))
        for x,l in((28,13),(37,8),(47,15),(58,9),(68,12)):p.m(lambda X,sd:a.line(X((x,4),(x+1+s1*.6,4+l*.5),(x-.5+s1*1.4,4+l)),[1.8,1.5,.8],'moss'))
        p.m(lambda X,sd:(a.poly(X((E-4,-8),(E+5,-15),(E+13,-6),(E+12,6),(E+2,10),(E-6,5)),'stone'),a.ball(X((E+4,-10))[0],6.4,'moss',ry=3.),a.line(X((E+4,-13),(E+4,-19)),1.8,'bone'),a.ball(X((E+4,-20))[0],4.4,'gore',ry=2.6)))
        p.m(lambda X,sd:a.line(X((9,-17),(17,-26),(28,-28),(34,-34)),[6,4.6,3,.7],'wood'));p.m(lambda X,sd:a.line(X((19,-27),(20,-34)),[2.6,.7],'wood'))
        a.poly([(C-17,YM-15),(C-9,YM-23),(C+9,YM-23),(C+17,YM-15),(C+18,YM+3),(C+10,YM+15),(C-10,YM+15),(C-18,YM+3)],'stone',gain=-.1);a.poly([(C-17,YM-13),(C-8,YM-24),(C+9,YM-24),(C+17,YM-13),(C+8,YM-15),(C+2,YM-11),(C-6,YM-15)],'moss');p.m(lambda X,sd:(a.poly(X((3.4,-6),(13,-9),(12.4,-2),(4.4,-1.4)),'void',gain=-4,flat=1),a.ball(X((8.4,-4.8))[0],2.3,'venom',gain=1.3)))
        a.poly([(C-10,YM+5),(C+10,YM+5),(C+7,YM+11),(C-7,YM+11)],'void',gain=-4,flat=1);[a.poly([(C+x-2,YM+4.6),(C+x+2,YM+4.6),(C+x,YM+9)],'stone',gain=1) for x in(-7,-2.4,2.4,7)];a.poly([(C-2.4,YM-4),(C+2.4,YM-4),(C+3,YM+3),(C-3,YM+3)],'stone',gain=.7)
    if n=='reaper':
        for q,dy in((0,0),):p.m(lambda X,sd:(a.line(X((-14,17),(20,-6),(52,-20)),[2.6,2.6,2.6],'wood'),a.line(X((47,-22),(62,-23),(78,-14),(86,2),(84,12)),[6,8.4,7.4,4.6,.7],'iron'),a.line(X((52,-19),(64,-19),(76,-10),(83,4)),[1.4,2,1.8,.6],'gore',gain=1),a.ball(X((50,-20))[0],3.4,'bone'),a.line(X((50,-22),(48,-29),(54,-33)),[2.6,2,.7],'iron')))
        rails(p,W,Hh,'iron',1.8);vert(p,W-14,'iron',5,h,4,4);p.flame(E-3,-1,10,'gore',1,.8)
        a.poly([(C-15,YM+9),(C-16,YM-8),(C-10,YM-22),(C,YM-29),(C+10,YM-22),(C+16,YM-8),(C+15,YM+9),(C+9,YM+17),(C+5,YM+13),(C,YM+20),(C-5,YM+13),(C-9,YM+17)],'shell',gain=-.7);a.line([(C-13,YM+6),(C-13,YM-8),(C-7,YM-20),(C,YM-26),(C+7,YM-20),(C+13,YM-8),(C+13,YM+6)],2.2,'shell',gain=.6);a.ball((C,YM-6),11,'void',ry=13,gain=-3,flat=1);p.skull(-7,1.05,'bone','gore',5)
    if n=='thousand': # everything looks at you
        for i,(x,k_,l) in enumerate(((22,1,17),(34,-1,20),(46,1,15),(58,-1,17),(69,1,12))):p.m(lambda X,sd:a.line(X((x-5,0),(x-2,k_*l*.4),(x+5+s1*1.4*k_,k_*l*.75),(x+1+s1*2*k_,k_*l),(x-4+s1*2,k_*l*.9)),[5,4.2,3.4,2.2,.8],'shell'));p.eyes([(sd*(x+1.4),k_*l*.5,1.5) for sd in(-1,1)],'fire')
        rails(p,W,Hh,'shell',2.4);p.m(lambda X,sd:(a.ball(X((E+5,0))[0],7.4,'shell'),a.line(X((E+9,-3),(E+17,-9),(E+15,-17)),[4,3,.7],'shell'),a.line(X((E+9,3),(E+18,6),(E+17,13)),[4,3,.7],'shell')));p.eyes([(sd*(E+5),0,4) for sd in(-1,1)],'gore');[a.line([(C+sd*(E+5),YM-2.6),(C+sd*(E+5),YM+2.6)],1.3,'void',gain=-4,flat=1) for sd in(-1,1)]
        for x,y in((13,-17),(4,-20),(20,-9)):p.m(lambda X,sd:a.line(X((x*.7,-8),(x,y),(x*1.2,y-7-s1*sd)),[4.6,3,.7],'shell'))
        a.ball((C,YM-3),21,'shell',ry=15);a.ball((C,YM-3),16,'bone',ry=10.4,gain=.4);lk=[0,1.5,0,-1.5][ph];a.ball((C+lk,YM-3),8.4,'gore',ry=8.6);a.ball((C+lk,YM-3),5.4,'fire',ry=6.4,gain=.4,flat=1);a.line([(C+lk,YM-9),(C+lk,YM-3),(C+lk,YM+3)],[1,3.6,1],'void',gain=-4,flat=1);a.dot(int(C+lk-4),YM-7,('bone',5));a.dot(int(C+lk-3),YM-7,('bone',5));[a.line([(C+q*14,YM-3+z*2),(C+q*10,YM-3+z*3.4)],.8,'gore',flat=1) for q in(-1,1) for z in(-1,1)]
        p.eyes([(-18,-12,1.7),(18,-12,1.7),(-20,3,1.5),(20,3,1.5),(-11,11,1.6),(11,11,1.6),(0,14,1.9),(-8,-18,1.5),(8,-18,1.5)],'fire')
    if n=='emperor': # scorpion: claws hold the line, the tail hangs above
        cl=1.4*s1
        p.m(lambda X,sd:(a.line(X((E-22,-3),(E-12,-9),(E-1,-3)),[4,4.4,4.6],'iron'),a.ball(X((E+7,-1))[0],8.6,'iron',ry=7),a.line(X((E+11,-5),(E+20,-13-cl),(E+31,-10-cl),(E+34,-3-cl)),[6.6,6,4,.8],'iron'),a.line(X((E+11,3),(E+20,8+cl),(E+29,6+cl),(E+33,0+cl)),[5.4,4.6,3,.8],'iron',gain=-.4),[a.ball(X((x,y))[0],.9,'amber',gain=1) for x,y in((E+19,-8),(E+24,-7),(E+20,4),(E+25,3))]))
        for i in range(4):p.m(lambda X,sd:a.line(X((14+i*2,2),(24+i*9,10-i),(30+i*11,4),(33+i*11,15-i*1.6)),[3,2.6,2,.6],'iron',gain=-.3))
        rails(p,W,Hh,'iron',2.);p.m(lambda X,sd:[a.ball(X((24+i*11,-h))[0],1.7,'amber') for i in range(4)])
        sg=[(15,-12,5.6),(21,-19,5.2),(20,-26,4.8),(13,-31,4.4),(5,-32,4.)];[a.ball((C+x,YM+y),r_,'iron') for x,y,r_ in sg];a.ball((C-2,YM-30),4.8,'amber');a.line([(C-5,YM-30),(C-11,YM-27),(C-11,YM-20)],[4,2.6,.7],'amber');p.drip(-11,-19,3.5,'venom',1.8)
        a.poly([(C-15,YM+4),(C-14,YM-9),(C-6,YM-15),(C+6,YM-15),(C+14,YM-9),(C+15,YM+4),(C+7,YM+10),(C-7,YM+10)],'iron');a.line([(C,YM-14),(C,YM-4)],1.6,'amber',gain=.4);p.m(lambda X,sd:(a.line(X((4,5),(8,11),(4,17)),[5.4,4.4,.8],'amber'),a.line(X((4,-9),(13,-6)),1.6,'iron',gain=1.4)));p.eyes([(-4,-4,2.2),(4,-4,2.2),(-9,-3,1.5),(9,-3,1.5),(-11.6,0,1.1),(11.6,0,1.1)],'fire')
    if n=='leviathan':
        p.wing(E-16,-3,1.02,'deep','teal',1.6)
        for i,x in enumerate((32,45,58,71,84)):p.m(lambda X,sd:(a.poly(X((x+6,-3),(x-2,-13+i*.9),(x-7,-3)),'deep',gain=.3),a.line(X((x-3,4),(x-1+s1*(1 if i%2 else -1),10),(x-4-s1*1.4,17-i),(x-1,20-i*1.3)),[3.4,2.8,2,.7],'deep')))
        rails(p,W,Hh,'teal',2.2);[a.ball((C+sd*x,YM+17-i+3),1.3,'ghost',gain=1) for i,x in enumerate((32,45,58,71,84)) for sd in(-1,1)]
        p.m(lambda X,sd:(a.line(X((10,-16),(21,-25),(33,-26),(38,-20)),[4.4,3.4,2.2,1.2],'deep'),a.ball(X((38,-18+s1))[0],3.4,'ghost',gain=1),a.line(X((16,-8),(27,-15),(34,-13)),[4.4,3,.7],'bone')))
        a.poly([(C-22,YM-6),(C-15,YM-20),(C,YM-26),(C+15,YM-20),(C+22,YM-6),(C+20,YM+9),(C+11,YM+21),(C-11,YM+21),(C-20,YM+9)],'deep');a.poly([(C-16,YM-3),(C-9,YM-7),(C,YM-5),(C+9,YM-7),(C+16,YM-3),(C+13,YM+11),(C+7,YM+17),(C-7,YM+17),(C-13,YM+11)],'void',gain=-4,flat=1);a.ball((C,YM+13),6.4,'gore',ry=3.4,gain=-.7);[a.poly([(C+x-1.9,YM-5.4+abs(x)*.08),(C+x+1.9,YM-5.4+abs(x)*.08),(C+x*.94,YM+l)],'bone',gain=.6) for x,l in((-13,3),(-8.6,7),(-4,3.4),(4,3.4),(8.6,7),(13,3),(0,5))];[a.poly([(C+x-1.6,YM+16-abs(x)*.35),(C+x+1.6,YM+16-abs(x)*.35),(C+x*.96,YM+l)],'bone',gain=.4) for x,l in((-10,5),(-5.6,9),(5.6,9),(10,5),(0,10.6))]
        p.eyes([(-13,-12,2.6),(13,-12,2.6),(-6,-15,1.8),(6,-15,1.8),(-18,-7,1.6),(18,-7,1.6)],'venom');a.poly([(C-3,YM-24),(C,YM-34),(C+3,YM-24)],'teal')
    if n=='sleeper': # asleep under the ridge, stalactites below
        for x,hh,w in((26,11,12),(41,16,14),(57,10,13),(73,14,14),(90,20,16),(106,12,13)):p.m(lambda X,sd:a.poly(X((x-w/2,-2),(x-w*.12,-hh),(x+w*.2,-hh*.76),(x+w/2,-2)),'stone',gain=-.1))
        for x,hh in((30,9),(44,15),(56,8),(69,13),(82,9),(96,16),(106,8)):p.m(lambda X,sd:a.poly(X((x-3.4,2),(x+.4,hh),(x+3.4,2)),'stone',gain=-.6))
        for x,hh,l in((37,20,3),(66,16,-2),(95,27,4),(101,19,7),(87,15,-4)):p.m(lambda X,sd:a.poly(X((x-2,-3),(x+l-1.6,-hh*.85),(x+l,-hh),(x+l+1.8,-hh*.8),(x+2.4,-3)),'ghost',gain=-.4+.7*(ph==int(x)%4)))
        rails(p,W,Hh,'stone',2.4)
        for x,hh,l in((9,33,3),(16,26,8),(23,18,11)):p.m(lambda X,sd:a.poly(X((x-3,-14),(x+l-2.4,-hh*.86),(x+l,-hh),(x+l+2.4,-hh*.8),(x+4,-12)),'ghost',gain=-.4+.6*(ph==int(x)%4)))
        a.poly([(C-27,YM+2),(C-24,YM-12),(C-12,YM-21),(C,YM-24),(C+12,YM-21),(C+24,YM-12),(C+27,YM+2),(C+19,YM+14),(C+8,YM+19),(C-8,YM+19),(C-19,YM+14)],'stone');a.poly([(C-23,YM-11),(C-11,YM-21),(C+11,YM-21),(C+23,YM-11),(C+12,YM-13),(C,YM-9),(C-12,YM-13)],'moss')
        g=[.2,.8,1.4,.8][ph];p.m(lambda X,sd:(a.line(X((5,-1),(12,2),(20,-3)),[3.6,4.4,2.6],'void',gain=-4,flat=1),a.line(X((6,-.6),(12,2),(19,-2.4)),[1.2,1.6,1],'ghost',gain=g,flat=1),a.line(X((5,-5),(13,-4),(22,-8)),[2.6,3.4,2],'stone',gain=.8),a.ball(X((9,-9.4))[0],1.4,'ghost',gain=g),a.ball(X((16,-11))[0],1.1,'ghost',gain=g)))
        p.m(lambda X,sd:a.line(X((5,8),(9,15),(4,24)),[7,5.4,.9],'bone'));a.line([(C-13,YM+8),(C,YM+10),(C+13,YM+8)],1.2,'void',gain=-4,flat=1)
    if n=='voidmother': # hole in the sky with legs
        p.wing(E-14,-2,1.12,'void','shell',2.4)
        for i,(kx,ky,fx,fy) in enumerate(((20,-26,40,-33),(34,-22,60,-22),(46,-14,77,-8),(26,17,47,28),(40,12,66,20))):p.m(lambda X,sd:a.line(X((8,ky*.2),(kx,ky+s1*(1 if i%2 else -1)),(fx,fy+s1*(1 if i%2 else -1))),[5,4,.8],'shell'))
        rails(p,W,Hh,'shell',2.2);p.flame(E-26,-2,13,'vio',0,.85);p.flame(46,-2,10,'vio',2,.75);vert(p,W-30,'shell',7,h,0.1,7)
        q=np.array([0,1,2,3])*np.pi/2+ph*np.pi/8
        a.ball((C,YM-2),20,'shell',ry=18);a.ball((C,YM-2),15.6,'vio',ry=13.8,gain=-1.2);a.ball((C,YM-2),12.6,'void',ry=10.8,gain=-3,flat=1);a.ball((C,YM-2),8.2,'vio',ry=8.6,gain=.2,flat=1);a.ball((C,YM-2),5.8,'vio',ry=6.6,gain=1.4,flat=1);a.line([(C,YM-10),(C,YM-2),(C,YM+6)],[1,4,1],'void',gain=-5,flat=1)
        for i in range(12):u=i*np.pi/6+.26;r1=1.;a.poly([(C+np.cos(u-.13)*15.5,YM-2+np.sin(u-.13)*13.5),(C+np.cos(u)*10.4,YM-2+np.sin(u)*8.6),(C+np.cos(u+.13)*15.5,YM-2+np.sin(u+.13)*13.5)],'bone',gain=.3)
        for sd,x,y in((-1,30,-25),(1,30,-25),(-1,78,-19),(1,78,-19)):
            z=y+[0,1,2,1][(ph+int(x))%4];a.poly([(C+sd*x,YM+z-5),(C+sd*x+3.6,YM+z),(C+sd*x,YM+z+5),(C+sd*x-3.6,YM+z)],'vio',gain=.8);a.dot(int(C+sd*x),int(YM+z),('vio',5))
        p.eyes([(-14,-17,1.8),(14,-17,1.8),(0,-21,2),(-7,-20,1.4),(7,-20,1.4)],'vio')
    rgb,al,_=a.render();return np.dstack([rgb,al*255]).astype(np.uint8)
FILL=dict(broodmother='gore',twin='purple',abyss='teal',boneking='fire',hive='amber',skullback='gore',colossus='green',reaper='gore',thousand='fire',leviathan='ghost',sleeper='teal',voidmother='vio',emperor='venom')
FRONT=26 # the creature in the middle covers the line
def bar(n):
    W,Hh=TR[TIER[n]];y0=YM-Hh//2;y1=y0+Hh;x0=C-W//2;x1=x0+W;fr=[]
    for ph in range(4):
        I=draw(n,ph);line=I[y0:y1,x0:x1];cover=np.zeros((Hh,W),bool);cover[:,W//2-FRONT:W//2+FRONT]=True;keep=cover&(line[...,3]>0);line[~keep]=0;fr.append(I)
    F=np.zeros((CH_,288,4),np.uint8);b=np.zeros_like(F);bands={4:[4,3,3,2],5:[4,5,3,3,2]}[Hh];r=R[FILL[n]]
    for k,q in enumerate(bands):F[y0+k,x0:x1]=np.r_[r[q],255]
    for i in range(x0,x1):
        k=(i-x0)%11
        if k in(3,4,5):F[y0+1,i,:3]=r[min(5,bands[1]+1)]
        if k in(8,9):F[y0+2,i,:3]=r[bands[2]-1]
    b[y0:y1,x0:x1]=(14,10,18,255);b[y0,x0:x1]=(5,3,8,255)
    for g in range(1,10):b[y0+1:y1,x0+g*W//10]=(34,26,40,255)
    Image.fromarray(np.vstack(fr+[F,b])).save(G+n+'.png');return fr[0],F,b,x0,W
if __name__=='__main__':
    import sys;from multiprocessing import Pool;os.makedirs(G,exist_ok=True);N=[n for n in TIER if len(sys.argv)<2 or n in sys.argv[1:]];Z=3
    with Pool(2) as po:Q=po.map(bar,N)
    S=Image.new('RGB',(288*Z*2,(len(N)+1)//2*CH_*Z),(104,132,150))
    for i,(w,f,b,x0,W) in enumerate(Q):
        L=Image.fromarray(b);L.alpha_composite(Image.fromarray(f).crop((x0,0,x0+int(W*.8),CH_)),(x0,0));L.alpha_composite(Image.fromarray(w));q=L.resize((288*Z,CH_*Z),Image.NEAREST);S.paste(q,(i%2*288*Z,i//2*CH_*Z),q)
    S.save('/tmp/bars.png')
