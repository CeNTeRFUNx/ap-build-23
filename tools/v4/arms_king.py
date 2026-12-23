"""1.0: ten arms of the five kingdoms, and the jewels that go with them. Sculpted, then rendered to pixels."""
import arms_new as Q
from arms_new import *
RP.update(amb=H('2a0e06 5a240c 8c4210 c06a18 e89a30 f8c858 fce898 fffad8'),clay=H('1c0e0a 3c1e14 603222 864a32 a86848 c88c66 e4b890 f8e4c4'),nef=H('081814 12302a 1f4e42 327260 549a80 84c0a0 bce0c0 f0fce4'),scar=H('1a0408 440c12 74161a a42a24 cc4a34 e87a52 f8b080 ffe6c4'),sco=H('140c08 382416 604428 8c683e b4905c d4b684 ecd8b0 fffae0'),sna=H('101a14 243a2a 3c5c40 5e8258 88a874 b4c898 dce4c0 fcfcec'),pet=H('200c24 482048 74386c a05a90 c886b0 e4b4cc f6dce4 ffffff'),duskb=H('0a0c20 1a1e40 303664 4c568c 727eb0 9caace c8d4e8 f6faff'))
am=mat('amb',.05,.5,spec=1.1,bias=.06);amg=mat('amb',0,spec=1.,glow=1,bias=.14);cl=mat('clay',.25,.6,spec=.4);ne=mat('nef',.08,.5,spec=1.,bias=.05);nee=mat('nef',.02,.4,spec=1.2,bias=.24);lacq=mat('scar',.05,.5,spec=1.,bias=-.10);sc=mat('scar',.12,.5,spec=.9,bias=.0);sce=mat('amb',.05,.5,spec=.9,bias=.08)
sn=mat('sco',.1,.5,spec=.7,ring=.25,rfreq=2.2);sg=mat('sna',.1,.5,spec=.7,ring=.3,rfreq=2.6);pe=mat('pet',.06,.5,spec=.5,bias=.08);pee=mat('pet',.02,.4,spec=.8,bias=.26);du=mat('duskb',.1,.5,spec=.6);slk=mat('silk',.1,.6,bias=.05)
def formic_mace(a): # the queen's own abdomen on a stick, with her crown
    a.tube([(-22,0),(18,0)],[1.4,1.8],cl);wrap(a,-19,-6,6,am);a.ball((-23.4,0),2.3,am)
    a.ball((27,0,0),9.4,cl,1.,rz=8);[a.tube([(20.4+k*4.4,-(7.4+[1.2,2.2,1.6,.2][k]),2.4),(21+k*4.4,0,9.2),(20.4+k*4.4,(7.4+[1.2,2.2,1.6,.2][k]),2.4)],[.7,1.5,.7],am,.3,n=14) for k in range(4)]
    [a.tube([(24+x,s*8,1),(25+x*1.5,s*14.6,.6)],[2.,.2],bone,.4) for x in(-4,3,9) for s in(-1,1)];a.cry((35,0,2),(45,0,1),2.6,amg,6);a.ball((18,0,2),3.,am);a.ball((27,0,8.6),2.2,amg)
def formic_shears(a): # two jaws on a hinge
    a.tube([(-18,-3,0),(-6,-1.6,0),(6,2,0)],[1.7,1.7,2.],blk,.4);a.tube([(-18,3,0),(-6,1.6,0),(6,-2,0)],[1.7,1.7,2.],blk,.4);wrap(a,-16,-8,4,am,3.)
    for q in(-1,1):a.tube([(4,q*2,0),(13,q*9.6,0),(25,q*12.4,0),(36,q*8.6,0),(43,q*1.4,0)],[3.,4.6,4.4,3.,.3],cl,.7,n=22,flat=1.8);a.tube([(13,q*6,1.6),(25,q*8.6,1.8),(36,q*5.6,1.4),(42,q*1.2,.6)],[.8,1.5,1.2,.2],am,.2,n=16);[a.tube([(t,q*(s_),.6),(t-1.4,q*(s_-5.4),.4)],[1.7,.2],bone,.3) for t,s_ in((16,8.),(22,9.6),(28,9.6),(34,7.4))]
    a.ball((4.4,0,3.),3.6,am);a.ball((4.4,0,6.),1.7,amg)
def mantid_katana(a): # one long curve of jade, red lacquer hilt
    a.tube([(-20,1,0),(-8,-.4,0),(2,0,0)],[1.7,1.6,1.7],lacq,.3);[a.tube([(t,-1.6,1.),(t+1.8,1.6,1.)],[.5,.5],nee,.05) for t in np.arange(-18,0,2.6)];a.ball((-21,1.2),2.,sce)
    a.tube([(3,-6.4,0),(3.4,0,1.6),(3,6.4,0)],[1.2,3.4,1.2],sce,.5,n=12);a.tube([(5,0,0),(18,-2.6,0),(32,-1.8,0),(45,3.4,0),(50,7.4,0)],[2.9,3.1,3.,2.2,.2],ne,.5,n=28,flat=2.2);a.tube([(6,2.,.8),(18,-.2,.9),(32,.8,.9),(45,5.2,.6),(49.6,8.,.3)],[.5,.9,.9,.6,.2],nee,.1,n=24);a.tube([(8,-1.4,1.6),(30,-3.2,1.4)],[.35,.35],lacq,0)
    a.tube([(-20,1,1),(-24,-3,1),(-25,-8,.6),(-23,-12,.4)],[.6,.6,.7,.9],lacq,.1,n=12)
def mantid_fans(a): # a pair of folding fans: jade ribs, orchid leaves
    for off,q,sz in((0,1,1.),(-9,-1,.72)):
        c=(-4+off*.4,q*5.5);U=np.linspace(-1.02,1.02,9)+q*.35
        for i,u in enumerate(U):r=27*sz;p=(c[0]+r*C(u),c[1]+r*S(u));a.tube([(*c,.8+off*.1),(*p,.4+off*.1)],[.7,1.1],ne if i%2 else nee,.05);a.cry((*p,.3),(p[0]+5*C(u)*sz,p[1]+5*S(u)*sz,.2),1.2,nee,4)
        for u,v in zip(U,U[1:]):f=lambda r,w:(c[0]+r*sz*C(w),c[1]+r*sz*S(w));a.plate([f(9,u),f(24,u),f(25.6,(u+v)/2),f(24,v),f(9,v)],pe if q>0 else pee,1.4)
        a.ball((*c,2),2.4,sce);a.tube([(*c,1),(c[0]-8,c[1]+q*3,1),(c[0]-13,c[1]+q*1,.6)],[.7,.6,1.1],lacq,.1)
def scolo_chain(a): # a centipede for a whip: every plate has two hooks
    a.tube([(-24,-4,0),(-12,-1,0),(0,0,0)],[1.8,1.8,2.2],blk,.3);wrap(a,-20,-6,5,sce);a.ball((1,0,1),3.,sce)
    P=[(4,1),(12,6),(22,6.6),(30,0),(33,-9),(27,-17),(16,-19),(7,-15),(4,-7.6)];from scipy.interpolate import splprep,splev
    k,_=splprep(np.array(P,float).T,s=0);T=np.array(splev(np.linspace(0,1,15),k)).T
    for i,(p,n) in enumerate(zip(T,T[1:])):
        d=(n-p)/np.linalg.norm(n-p);e=np.array([-d[1],d[0]]);r=3.3-.10*i;a.ball((*p,1),r,sc,.4);a.tube([tuple(p+e*r*.8)+(2.6,),tuple(p)+(4.2-.1*i,),tuple(p-e*r*.8)+(2.6,)],[.4,.8,.4],sce,.1,n=8)
        for q in(-1,1):a.tube([tuple(p+e*q*r*.7)+(.6,),tuple(p+e*q*(r+3.)-d*1.2)+(.4,),tuple(p+e*q*(r+4.)-d*3.6)+(.2,)],[.9,.6,.15],sce,.2,n=7)
    h=T[-1];a.ball((h[0]+.6,h[1]+3,1.6),3.6,sc,.4);[a.tube([(h[0]+q*2,h[1]+5,2),(h[0]+q*4,h[1]+8.4,1.6),(h[0]+q*1,h[1]+11,1)],[1.2,.9,.15],bone,.2) for q in(-1,1)];[a.ball((h[0]+q*1.6,h[1]+3.6,4.6),.8,ven) for q in(-1,1)]
def scolo_spear(a): # legs all the way up the shaft, a jaw for a head
    a.tube([(-26,0),(26,0)],[1.3,1.5],sc);[a.ball((t,0,.4),2.0,sc,.3) for t in np.arange(-24,26,4.6)];[a.tube([(t,q*1.4,.6),(t+2,q*4.6,.4),(t-1.2,q*7.2,.2)],[.8,.6,.15],sce,.2,n=7) for t in np.arange(-6,26,4.6) for q in(-1,1)]
    a.ball((29,0,1),4.2,sc);a.tube([(30,0,0),(40,0,0),(53,0,0)],[3.4,3.,.2],bone,.4,flat=1.6);[a.tube([(28,q*3,1),(34,q*9,1),(43,q*7,.6),(48,q*2.6,.2)],[1.8,2.2,1.5,.2],sc,.4,n=16) for q in(-1,1)];[a.tube([(32,q*8,2),(42,q*6.6,1.6)],[.6,.4],ven,.1) for q in(-1,1)];[a.ball((30,q*1.7,4.6),.9,ven) for q in(-1,1)];a.tube([(-26,0),(-33,0)],[1.7,.2],sce)
def serpentine_staff(a): # two snakes climbing one another towards an eye
    a.tube([(-27,0),(26,0)],[1.3,1.4],mat('gold',.15,.5,spec=.7,bias=-.06))
    for ph,m in((0,sn),(np.pi,sg)):U=np.linspace(0,1,34);a.tube([(-18+u*44,np.sin(u*15+ph)*(3.+u*1.6),np.cos(u*15+ph)*3.2+.6) for u in U],[.5,1.6,1.9,2.],m,.2,n=60)
    for q,m in((1,sn),(-1,sg)):a.tube([(26,q*3.6,1),(33,q*9.6,1),(41,q*9.6,1),(45,q*4.6,1.4)],[2.,2.1,2.3,2.6],m,.6,n=18);a.tube([(35,q*13,0),(39,q*9.4,.4),(42,q*13.6,0)],[.3,2.4,.3],m,.5,n=12);a.ball((45,q*4,2.6),2.6,m,.4);a.ball((45.8,q*4.6,4.8),.8,gor);a.tube([(46,q*2,2.4),(44.6,q*.4,2.4)],[.8,.15],bone,.1)
    a.ball((37,0,1),5.,am);a.ball((37,0,4.4),2.6,eye('amber' if 'amber' in RP else 'fire',.8));a.tube([(34.8,0,7),(39.2,0,7)],[.6,.6],mat('pit',0),0)
def serpentine_bow(a): # one snake, drawn by its own tail
    P=[(-25,11,0),(-21,3,0),(-12,-4,0),(-2,-7.6,0),(8,-6,0),(18,-7.6,0),(28,-4,0),(37,3,0),(41,10,0)];a.tube(P,[.5,1.7,2.4,2.8,2.5,2.8,2.5,2.1,2.2],sn,.4,n=34);a.tube([(p[0],p[1]-1.4,1.4) for p in P[1:-1]],[.5,.8,.9,.8,.9,.8,.5],sg,.1,n=24)
    a.ball((41.6,11.4,.8),3.1,sn,.6);[a.tube([(42.6,12.6+q*1.2,1.6),(45,14.4+q*1.8,1.4)],[.8,.15],bone,.1) for q in(-1,1)];a.ball((42,10.4,3.4),.8,gor);a.tube([(-25,11,1),(8,11,1),(40,11,1)],[.62,.62,.62],slk,0);wrap(a,4,12,4,am);a.tube([(5,-6.4,1),(11,-6.4,1)],[2.9,2.9],mat('gold',.12,.5,bias=-.05),.2);[a.tube([(t,-9.4,0),(t+(3 if t>8 else -3),-14,0)],[1.2,.15],bone,.3) for t in(-4,20)]
def lunamoth_fan(a): # two whole wings of a moon moth on a grip
    a.tube([(-20,0),(4,0)],[1.5,1.8],du);wrap(a,-17,-3,5,pe);a.ball((-21,0),2.1,pee);a.tube([(4,0,1),(16,0,1.4),(24,0,.6)],[2.8,3.2,.8],slk,.4)
    for q in(-1,1):
        a.plate([(8,q*1),(14,q*15),(26,q*22),(39,q*20),(41,q*13),(32,q*7),(20,q*1)],pe,1.8);a.plate([(8,q*1),(3,q*9),(-3,q*17),(-12,q*20),(-8,q*13),(-2,q*7)],pee,1.4);a.tube([(10,q*2,1.4),(20,q*13,1.4),(38,q*19.4,1)],[.9,.7,.3],du,.1,n=12);a.tube([(14,q*15,1),(26,q*22,1),(39,q*20,1),(41,q*13,1)],[.7,1.1,1.,.3],du,.1,n=16)
        a.ball((28,q*14.6,1.6),3.4,du,0,rz=1.8);a.ball((28,q*14.6,3),2.,amg,0,rz=1.2);a.ball((-3,q*12.6,1.6),1.5,du,0,rz=1.2);a.tube([(23,q*1,1),(30,q*3,1),(35,q*7,.6)],[.7,.5,.2],slk,.1)
def lunamoth_staff(a): # a moth asleep on a crescent
    staff(a,du,.9);wrap(a,-9,1,5,pe);a.tube([(*p,0) for p in arc((36,0),11,55,305,14)],[.3,1.7,2.6,3.,2.6,1.7,.3],mat('silver' if 'silver' in RP else 'moon',.05,.5,spec=1.1,bias=.12),.3,n=28)
    for q in(-1,1):a.plate([(36,q*1),(41,q*8),(47,q*9.6),(48,q*4),(42,q*.6)],pe,1.6);a.plate([(36,q*1),(33,q*7),(28,q*8.6),(30,q*3)],pee,1.3);a.ball((43.4,q*6,1.8),1.4,amg,0,rz=1.);a.tube([(45,q*1,2),(49,q*2.4,2),(51,q*5,1.4)],[.6,.4,.15],slk,.1)
    a.tube([(31,0,2),(38,0,3),(45,0,2.4)],[1.2,2.3,1.8],slk,.4);[a.tube([(25,q*10,1),(22,q*13,1),(19,q*13.4,.4)],[.4,.35,.9],pee,.1) for q in(-1,1)];a.ball((27,0,2.2),2.,prg)
KING=dict(formic_mace=formic_mace,formic_shears=formic_shears,mantid_katana=mantid_katana,mantid_fans=mantid_fans,scolo_chain=scolo_chain,scolo_spear=scolo_spear,serpentine_staff=serpentine_staff,serpentine_bow=serpentine_bow,lunamoth_fan=lunamoth_fan,lunamoth_staff=lunamoth_staff)
if __name__=='__main__':
    import pickle
    WE.update(KING);r={}
    for n in KING:r[('i',n)]=icon(n);r[('h',n)]=draw(WE[n],48,.60 if n!='mantid_fans' else .72,0,(-3,3) if n=='mantid_fans' else (-5,5))
    f='/home/claude/work/v4/arms.pkl';src=f if os.path.exists(f) else '/tmp/arms.pkl';old=pickle.load(open(src,'rb'));old.update(r);pickle.dump(old,open(f,'wb'))
    S_=Image.new('RGB',(5*300,2*300),(120,124,132))
    for i,n in enumerate(KING):q=Image.fromarray(r[('h',n)][0]).resize((288,288),0);S_.paste(q,(i%5*300+6,i//5*300+6),q);q=Image.fromarray(r[('i',n)]);q=q.resize((96,96),0);S_.paste(q,(i%5*300,i//5*300),q)
    S_.save('/tmp/m.jpg',quality=92)
