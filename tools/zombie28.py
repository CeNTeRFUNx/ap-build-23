"""2.5: mutant zombies in the manner of the lords the user liked: the Wyrm, the ape, the night beast, the witch-father, the idol. Five bodies, five heads, nothing shared but the rot."""
from styles27 import *
from styles27 import ALL
import lords27k,lords27m,lords27r
rmp('w_g','060f0a 0f231a 1b3b28 2b5938 438049 67a865 9bcb8b d4ebb8');rmp('w_gd','040a08 0a1812 12291d 1d3f2a 2c5a3a 447a4e 6a9e6e a4cba0');rmp('z_sh','02161c 062a33 0b434c 13626a 218688 44a8a6 82ccc4 c6eee6');rmp('z_pt','08081e 121238 1e1e52 2f3170 454994 656bb4 969cd4 ccd0f0');rmp('z_gut','1c0410 420a1e 74142c a6283c cc4c50 e67e70 f6b49e ffe2d0');rmp('w_rst','140a08 2a1610 46281c 663e2a 86583e a67c5c c8a684 e8d4b8')
G,GD,C,J,F,B,E_r='w_g','w_gd','z_sh','z_pt','z_gut','m_bone','q_cor'
def take(mod,fn):
    box_=[];k0=mod.done;mod.done=lambda n,P,tw=0:box_.append([q for p in P for q in(p if isinstance(p,list) else [p])])
    try:fn()
    finally:mod.done=k0;IW.clear()
    return [(*p[:4],[dict(b) for b in p[4]]) for p in box_[0]]
def cut(P,*names): # a part and all that hangs on it
    bad=set()
    for p in P:
        if p[1] in bad or any(p[0]==n or (n.endswith('*') and p[0].startswith(n[:-1])) for n in names):bad.add(p[0])
    return [p for p in P if p[0] not in bad]
def dye(P,m,glow=None,only=None):
    for p in P:
        if only and not p[0].startswith(only):continue
        for b in p[4]:
            if b['N']=='glow':b['r']=glow or b['r']
            else:b['r']=m.get(b['r'],b['r'])
    return P
def sock(s,x,y,z,w_,h,rl,g=E_r,n='ey',par='head'):q='L' if s>0 else 'R';return[(n+q,par,(x*s,y,z),(0,-8*s,rl*s),[Q(-w_*.5,-h*.5,-.6,w_,h,2.4,'pit',0),Qg(-w_*.3,-h*.14,-1.3,w_*.6,h*.3,1.4,g,4),Qg(-h*.14,-h*.1,-1.7,h*.3,h*.22,1,g,7)])]
def row(x0,x1,y,z,n,l,down,a=.62,r=B,seed=3,bow=0):
    o=[]
    for i in range(n):x=x0+(x1-x0)*(i+.5)/n;q=l*(.6+((i*seed)%4)*.16);w_=abs(x1-x0)/n*a;zz=z+bow*(2*(i+.5)/n-1)**2;o+=[Q(x-w_/2,y-q*.62 if down else y,zz,w_,q*.62,w_*1.1,r,5),Q(x-w_*.3,y-q if down else y+q*.6,zz+.2,w_*.6,q*.4,w_*.7,r,6.4)]
    return o
def y1(): # THE BUTCHER, cut like the Wyrm: blades of bone out of green hide, a cloak of rags, a cleaver as tall as a door
    k=lords27k;o=(k.A,k.T,k.R,k.G);k.A,k.T,k.R,k.G=G,B,C,E_r;k.point.__defaults__=(G,B,1.3,True);k.side.__defaults__=(G,B,1.3);k.blk.__defaults__=(G,4)
    try:P=k.body(1.02,15,1.1,True,((29,22,-46),(27,27,-14),(23,25,20),(17,20,50)),swrot=(20,0,-104),red=(1,))
    finally:k.A,k.T,k.R,k.G=o;k.point.__defaults__=(o[0],o[1],1.3,True);k.side.__defaults__=(o[0],o[1],1.3);k.blk.__defaults__=(o[0],4)
    P=[(*p[:4],[dict(b) for b in p[4]]) for p in P];P=cut(P,'gu*','blade','gem','ab*');dye(P,{'y_blk':G,'z_iron':B,'y_red':C});dye(P,{G:J,B:C},only=('leg','tp','ta','tb'));dye(P,{'z_wood':'w_rst'})
    P+=[('gut','body',(0,10,-8.6),(-8,0,0),[Q(-8,-9,-2,16,13,4,'pit',0),*[Q(-7+(i%2),-8+i*2.9,-3.4-(i%3)*.5,13,2.5,4,F,4.6-i%2*.8) for i in range(4)]])]+hook('gt','gut',(-3,-7,-3),(-160,0,10),[(9,0,0),(9,-14,-20),(8,10,24)],3.4,2.4,F,(5,4))
    P+=[('neck','body',(0,35,-2),(8,0,0),bl(0,-4,0,14,12,13,GD,3.4)),('head','neck',(0,7,-4),(-26,0,6),[*bl(0,0,2,17,14,20,G,4.3,b=.16),*bl(0,13.6,3,12,3.4,15,G,5.2,b=.2),blk(-9.6,7.6,-11,19.2,3.6,9,B,5.6),blk(-5.6,-3,-17,11.2,8,12,G,4.8),Q(-2.6,.4,-17.8,2,3.4,1.6,'pit',0),Q(.6,.4,-17.8,2,3.4,1.6,'pit',0),blk(-7.4,-4.4,-14,14.8,4,13,B,4.6),*row(-5.4,5.4,-4,-17,5,9,True),*[Q(s*6.4-1,-8-j%2*2,-12+j*3.4,2,5+j%2*2,2,B,6) for s in(-1,1) for j in range(3)]]),
       ('jaw','head',(0,-3,0),(40,0,-6),[*[blk(s*6.2-1.5,-5,-16,3,6,18,B,4.4) for s in(-1,1)],blk(-7.6,-6,-19,15.2,5.4,6,B,4.8),*row(-6.6,6.6,-1,-19,5,9,False),Q(-4.6,-3.4,-14,9.2,1.6,15,F,4)])]
    for s,q in LR:P+=sock(s,5.4,5.6,-10.6,7.4,5,-20)+hook('hr'+q,'head',(6.4*s,13,4),(-52,0,24*s),[(11,0,0),(10,16,-6*s),(8,20,-6*s)],5,.9,B,(5,3))+hook('ht'+q,'head',(8.4*s,8,6),(-74,0,50*s),[(9,0,0),(8,14,-8*s)],4,.9,B,(5,3))+[('ck'+q,'head',(8.8*s,8,0),(6,-90*s,0),point(13,18,2.6,G,B,1.1,False))]
    P+=[('blade','blad0',(0,0,0),(0,0,0),[Q(-2.2,-26,-2.2,4.4,44,4.4,'z_wood',3.6),*[Q(-2.8,-22+i*8,-2.8,5.6,3,5.6,'w_rst',4.4) for i in range(5)],*bl(0,-32,0,8,7,8,B,5),*bl(0,16,0,15,7,10,B,5),blk(-8,22,-2.4,25,74,4.8,T,4.2,cut=16),Q(16.6,22,-1.2,5,20,2.4,T,6.6),Q(16.6,46,-1.2,5.6,27,2.4,T,6.6),Q(16.6,77,-1.2,5,19,2.4,T,6.6),blk(-11,26,-3,5,70,6,'w_rst',3.6),Q(13,40,-2.8,6,17,5.6,F,3),Q(9,60,-2.8,10,9,5.6,F,2.6),*bl(3,80,0,8,8,6,'pit',0),blk(-2,95.6,-2.2,19,6,4.4,T,4.8),blk(6,101,-2,11,4,4,T,5.4)])];done('zn1',P,2048)
def y2(): # THE COLOSSUS, built like the ape: a fist drawn back, the skull open to the sky
    P=take(lords27r,lords27r.ape4);P=cut(P,'head','fs*','kn*');dye(P,{'r_fur':G,'r_skn':GD,'n_ice':B})
    for p in P:
        if p[0]=='body':
            for b in p[4]:
                if b['r']==G and b['b'][1]>14:b['r']=C
        if p[0].startswith('sh'):
            for b in p[4]:b['r']=C
        if p[0].startswith(('fw','fm')):
            for b in p[4]:b['r']=C
        if p[0].startswith(('leg','shin','fl')):
            for b in p[4]:b['r']=J if b['r']==G else b['r']
        if p[0].startswith('ff'):
            for b in p[4]:b['r']=C if p[0][3]=='L' else B
        if p[0].startswith('fi'):
            for b in p[4]:b['t']+=.3
    for s,q in LR:P+=[(f'ng{i}{q}',f'fi{i}{q}',(0,-9,-5.6),(0,0,0),[Q(-2.6,-4,-1,5.2,5,2,B,5)]) for i in range(4)]
    P+=[('head','neck',(0,6,-11),(-24,0,7),[*bl(0,-4,2,33,22,30,G,4.4,b=.1),*[blk(x,17.6,z,w_,h,d,G,5) for x,z,w_,h,d in((-16.5,-13,10,8,30),(6.5,-4,10,6,20),(-7,10,14,9,7),(-16,-13,8,11,10))],*bl(1,14,1,22,7,22,F,4.4,b=.2),*[z for i,(x,y,z_) in enumerate(((-5,20,-4),(4,20.6,-5),(-2,21,4),(6,19.6,4))) for z in bl(x,y,z_,9,4,9,F,5-i%2*.7,b=.22)],Q(-16.9,16.4,-13.6,33.8,2,31,B,4.6),
       blk(-17.6,8,-16,16,5,9,G,5.6),blk(2,10,-16,15.4,4.4,9,G,5.4),blk(-3.6,-1,-16.6,7.2,7,6,G,4.8),Q(-2.6,-1,-17.2,2,3,1.6,'pit',0),Q(.6,-1,-17.2,2,3,1.6,'pit',0),blk(-14,-7.4,-16,28,6,12,G,4.8),*row(-12.6,12.6,-6.6,-16.4,6,7,True,.72),Q(6,-4,-15.4,10.4,9,4,F,4),Q(8,-3.4,-15.8,7,7.4,3,B,5)]),
       ('jaw','head',(0,-7,0),(46,0,-5),[*bl(0,-8,-7,31,8,26,G,4,b=.12),Q(-12,-.2,-17,24,1.2,20,F,2.6),Q(-5.4,.6,-15,10.8,3,15,F,5.4),*row(-13.6,13.6,-.2,-19.6,6,10,False,.72),*[Q(s*13-1.4,-.2,-13+j*5,2.8,4.4,3.4,B,5) for s in(-1,1) for j in range(3)]])]
    P+=[('eyL','head',(8.4,5.4,-13.4),(0,-6,-16),[Q(-5.6,-3.4,-1,11.2,7,3,'pit',0),Qg(-3.6,-1,-1.8,7.2,2.2,1.4,E_r,4),Qg(-1,-.8,-2.2,2,1.7,1,E_r,7)]),('eyR','head',(-8.6,3.4,-13.4),(0,6,10),[Q(-5.4,-4.6,-1,10.8,8.6,3,'pit',0),Qg(-1.4,-1.4,-1.5,2.8,2.6,1.4,E_r,5)])]
    for i,(x,z,a,l) in enumerate(((-30,16,-34,17),(-14,20,-12,22),(6,20,10,26),(24,17,32,19),(38,8,54,15))):P+=spk(f'bs{i}','body',(x,48-abs(x)*.16,z),(-36,0,a),l,7,B,(5.6,3))
    done('zn2',P,2048)
def y3(): # THE HOUND, after the night beast: he runs on his hands, what is left of his hair stands up like blades
    P=take(lords27m,lords27m.beast);P=cut(P,'head','tl0');gl=E_r;dye(P,{'m_fur':G,'m_vio':C},glow=gl);dye(P,{G:J,C:C},only=('leg2','leg3','shin2','shin3','hk'));dye(P,{G:GD},only=('mn','bs'))
    for p in P: # the shirt is still on his back
        if p[0]=='body':
            for b in p[4]:
                if b['r']==G and b['b'][2]<-2 and b['N']!='glow':b['r']=C
    P+=[('head','neck',(0,2,-17),(6,0,-12),[*bl(0,-6,-2,23,21,24,G,4.4,b=.14),*bl(0,14.6,-1,17,4,18,G,5.2,b=.2),blk(-12,7,-15.4,24,4.4,9,G,5.6),blk(-10.4,-6.4,-15.6,20.8,6,10,G,4.9),Q(-2.4,.6,-15,1.8,4,1.6,'pit',0),Q(.6,.6,-15,1.8,4,1.6,'pit',0),*row(-9.6,9.6,-5.8,-16.2,7,11,True,.66),Q(-12.3,-2,-9,2,9,13,F,4),*[Q(-12.9,-1+j*3,-8,2,1.4,11,B,5) for j in range(3)]]),
       ('jaw','head',(0,-5,2),(50,0,7),[*bl(0,-7,-9,21,6.4,24,G,4,b=.12),Q(-8.6,-.8,-18,17.2,1.2,20,F,3),*row(-9.4,9.4,-.8,-20.4,7,12,False,.66),*[Q(s*9-1.2,-.8,-14+j*4,2.4,4.6,2.6,B,5) for s in(-1,1) for j in range(4)]])]+hook('tg','jaw',(0,1,-12),(-106,0,0),[(10,0,0),(10,-10,16),(9,-36,-12),(8,-34,-16),(6,-16,8)],6,1.6,F,(5.4,4))
    for s,q in LR:P+=sock(s,6,4,-14,8.6,5.6,-18)+[('ea'+q,'head',(11.6*s,3,1),(20,-24*s,-20*s),[blk(-1.4,-3,-4,2.8,9,8,G,5)])]
    for i in range(7):P+=ray(f'hr{i}','head',(0,8,2),(i-3)*21,8,150+i%2*12,point(7,24-abs(i-3)*3+i%2*5,2,'n_blk',GD,.8,False))
    P+=hook('en','body',(0,-4,36),(118,0,6),[(13,0,0),(12,-26,16),(12,-30,-20),(11,-20,18),(9,10,10)],5.4,2.6,F,(5,3.6));done('zn3',P,2048)
def y4(): # THE SHEPHERD, after the witch-father: he leads the others, and carries the light they follow
    P=take(lords27m,lords27m.father);P=cut(P,'head','an*','at*','as*');dye(P,{'m_rob':C,'m_mos':'z_sh','m_gld':'w_rst','m_fea':J},glow='s_chg');dye(P,{J:G},only=('fore','hand','fi','th','neck'))
    P+=[('head','neck',(0,11,-3),(-34,0,-9),[*bl(0,-3,0,18,20,18,G,4.4,b=.14),blk(-9.6,8,-11.4,19.2,3.6,7,G,5.6),blk(-3,-1,-12.4,6,8.6,5,G,5),Q(-2.2,-1.4,-12.8,1.6,3,1.2,'pit',0),Q(.6,-1.4,-12.8,1.6,3,1.2,'pit',0),Q(-6.6,-8,-10.4,13.2,6,7,'pit',0),*[Q(-6+i*2.7,-9,-11,.9,8,1,F,3.4) for i in range(5)],*[blk(s*8-1.6,-6,-10.6,3.2,8,8,G,5) for s in(-1,1)],*row(-6,6,-2.4,-10.8,6,4,True)]),('jaw','head',(0,-7,-2),(14,0,5),[*bl(0,-6,-2,16,6,16,G,4,b=.14),*row(-6,6,-.4,-9.8,5,4,False)])]
    for s,q in LR:P+=sock(s,4.8,5,-9.6,7,4.6,-14,'s_chg')+[('hoo'+q,'head',(9.6*s,8,2),(10,-96*s,0),point(21,34,3,C,'z_sh',1)),('hob'+q,'head',(7*s,16,-2),(0,-14*s,-32*s),[blk(-8,-1,-10,16,4,24,C,5)])]
    P+=[('hot','head',(0,17,3),(-20,0,0),[*bl(0,-2,0,18,7,21,C,4.8,b=.2),*bl(0,4.6,3,11,6,13,C,5.2,b=.22),Q(-3,9,5,6,7,6,C,5.4)]),('hok','head',(0,14,11),(6,180,0),point(22,40,3,C,'z_sh',1)),('nl','head',(0,0,0),(0,0,0),[z for i,(x,y) in enumerate(((-6,13),(2,15),(7,11))) for z in(Q(x,y,-13,1.6,1.6,5,'z_iron',5),Q(x-.8,y-.8,-14,3.2,3.2,1.4,'z_iron',6))])]
    for i in range(3):P+=[(f'hg{i}','stf',(0,26-i*13,-3),(-60,0,(i-1)*14),[Q(-.5,-7,-.5,1,8,1,'z_wood',4),*bl(0,-15,0,8,8,8,(G,B,GD)[i],4.8,b=.14),Q(-2.6,-12,-4.6,1.9,2,1,'pit',0),Q(.8,-12,-4.6,1.9,2,1,'pit',0)])]
    done('zn4',P,2048)
def y5(): # THE WALL, laid like the idol: a cemetery gate of meat, too wide for any street
    P=take(lords27m,lords27m.idol);P=cut(P,'head','eye','pk*','mr*')
    for p in P:
        if p[0].startswith('fore'):p[4][:]=[b for b in p[4] if not(b['N']=='glow' and b['b'][2]<-15)]
    dye(P,{'m_sto':G,'m_gld':C,'m_mos':C},glow=E_r);dye(P,{G:J},only=('leg','shin','ap','as'));dye(P,{G:C},only=('ch',))
    for p in P:
        if p[0]=='body':
            for b in p[4]:
                if b['r']==G and b['b'][1]>16:b['r']=C
                if b['r']==C and b['b'][1]>54:b['r']=G
    K='n_grv';P+=[('head','neck',(0,-3,-9),(-18,0,-4),[*bl(0,-8,0,40,24,26,G,4.3,b=.08),*bl(0,15.6,1,33,4,20,G,5,b=.14),blk(-21,7,-16,42,4.6,9,G,5.6),blk(-3.4,0,-16.6,6.8,6.4,5,G,5),Q(-2.6,0,-17,1.8,2.8,1.4,'pit',0),Q(.8,0,-17,1.8,2.8,1.4,'pit',0),Q(-17,-6,-14.2,34,5,6,'pit',0),*row(-16.4,16.4,-1,-14.8,8,5,True,.76),Q(-9,14,-13.4,2,6,14,F,4),*[Q(-12+i*0,9.6+i*3,-14,8,1.2,1.6,'n_blk',4) for i in range(3)],*[Q(10+i*3,-10,-14.4,1.2,7,1.6,'n_blk',4) for i in range(3)]]),
       ('jaw','head',(0,-6,-1),(16,0,0),[*bl(0,-10,-3,45,10,26,G,4.5,b=.08),*row(-19,19,-.4,-16,6,9,False,.6),blk(-9,-13,-18,18,7,8,G,5)])]
    for s,q in LR:P+=sock(s,10.6,4.4,-13.4,11,5,-10)
    for i,(x,z,a,h,w_) in enumerate(((-30,10,-22,34,18),(-9,17,-6,44,21),(14,16,9,38,20),(34,9,26,29,17))):P+=[(f'gr{i}','body',(x,50,z),(-20,(i-1.5)*-9,a*-1*-1),[*bl(0,-6,0,w_,h,7,K,4.2,b=.05),*bl(0,h-6.2,0,w_*.72,4.4,7,K,5,b=.1),Q(-1,h*.24,-4.4,2,h*.44,1.4,'pit',0),Q(-w_*.26,h*.5,-4.4,w_*.52,2,1.4,'pit',0)])]
    for s,q in LR:P+=[(f'rb{j}{q}','body',(14*s,10+j*6,-15),(0,-18*s,-8*s),[Q(0 if s>0 else -13,-1.4,-2,13,2.8,3.4,B,5)]) for j in range(0)]+[(f'nl{i}{q}',f'fi{i}{q}',(0,-9,-5.4),(0,0,0),[Q(-2.4,-4.4,-1,4.8,5,2,B,5)]) for i in range(4)]
    P+=[('ga','body',(0,6,-17),(0,0,-10),[Q(-14,-6,-1,28,13,3,'pit',0),*[Q(-13+(i%2)*1.4,-5+i*3.6,-2.4,25,3,4,F,4.8-i%2) for i in range(3)],*[Q(-12+i*6,-8,-2.8,1.6,17,3,B,5.4) for i in range(5)]])];done('zn5',P,2048)
ALL.clear();ALL.update(zn1=('1. Мясник',y1,-24),zn2=('2. Колосс',y2,-28),zn3=('3. Гончая',y3,-38),zn4=('4. Пастырь',y4,-26),zn5=('5. Стена',y5,-26))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=min(3,len(L)),Z=1150)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
