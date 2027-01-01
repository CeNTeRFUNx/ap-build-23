"""2.5: the ape once more, clean and standing up to strike; the scarab in gold from horn to heel."""
from lords27q import *
from lords27q import ALL
import lords27q
rmp('r_gd1','2a1404 5c300a 965414 c88420 eeb434 fcd864 fff0a4 ffffff');rmp('r_gd2','260e02 542a06 8a480a b86e10 d8921c ecb438 fad46c fff0b8');rmp('r_gd3','301a04 663e08 a0680e ce9016 eeb828 fcd650 ffec98 fffce0');rmp('r_gdt','180a04 341808 562a0c 7a4214 9c5e22 be8038 dca860 f4d49c')
rmp('r_fur','2e3c58 50648a 7c92b4 a8bcd4 ccdaea e6eef8 f8fbff ffffff');rmp('r_skn','06080e 0e121c 181e2c 242c3e 343e54 4a566e 66748e 90a0b8')
def scarab4():
    lords27q.scarab3();P=MOB['scarablord27']['parts'] # shades by place: pale on the breast, red gold on the shoulders, green gold on legs and arms
    for p in P:
        n=p[0];g='r_gd1' if n.startswith(('body','br','neck','head','hf','disc','disk')) else 'r_gd2' if n.startswith(('sp','shp','ek','ta','tb')) else 'r_gd3'
        for b in p[4]:
            if b['r']=='p_sca':b['r']=g
            elif b['r']=='m_gld':b['r']='r_gdt' if not n.startswith(('disk','disc')) else 'p_pyr'
def ape4():
    F,S,I,B='r_fur','r_skn','n_ice','m_bone'
    def hair(w_,l,t=4.6):return[blk(-w_/2,-l*.5,-2.4,w_,l*.5+2,4.8,F,t),blk(-w_*.34,-l*.8,-2,w_*.68,l*.32,4,F,t+.5),blk(-w_*.16,-l,-1.5,w_*.32,l*.22,3,F,t+1)]
    def fringe(n,par,y,a,d,k,l,t=12,arc=(0,360),tt=4.5): # one clean row where the fur ends
        o=[]
        for i in range(k):
            g=arc[0]+(i+.5)*(arc[1]-arc[0])/k;b=np.radians(g);o+=[(f'{n}{i}',par,(a*sin(b),y,-d*cos(b)),(0,float(-g),0),[]),(f'{n}{i}h',f'{n}{i}',(0,0,0),(-t,0,0),hair(2*3.1416*max(a,d)/k*(arc[1]-arc[0])/360*1.3,l*(1,.72,1.2)[i%3],tt+i%2*.3))]
        return o
    P=[('body',None,(0,50,10),(17,0,-4),[*bl(0,-14,0,50,16,38,F,3.6,b=.2),*bl(0,1,2,46,18,36,F,4,b=.2),*bl(0,18,3,74,15,46,F,4.3,b=.18),*bl(0,32,3,82,18,48,F,4.7,b=.18),*bl(0,49.6,3,60,9,38,F,5.2,b=.22),
      *bl(0,-12,-15,34,30,11,S,4,b=.16),*[Q(s*7.4-6.6,-9+j*8.6,-22.6,13.2,7.8,4,S,5,gy=(1,-1.2),e=.7) for s in(-1,1) for j in range(3)]])]
    for s,q in LR:P+=[('pc'+q,'body',(1*s,45,-18),(-4,11*s,3*s),[blk(0 if s>0 else -28,-16,-5,28,16,10,S,5.2),blk(0 if s>0 else -25,-22,-5,25,6.2,10,S,4.6),blk(1 if s>0 else -20,-26,-4,19,4.2,8,S,3.8)])]
    P+=fringe('fw','body',0,26,21,9,24,14,(60,300))+fringe('fm','body',35,39,25,9,34,15,(64,296),4.8)
    P+=[('neck','body',(0,50,-8),(-4,0,3),bl(0,-8,0,40,18,32,F,4.4,b=.2)),('head','neck',(0,7,-10),(-20,0,4),[
      *bl(0,-4,7,42,24,26,F,4.6,b=.2),*bl(0,19.6,8,34,9,26,F,5,b=.22),*bl(0,28,10,22,8,21,F,5.4,b=.24),*bl(0,35.6,12,12,5,15,F,5.8,b=.24), # the peak of the skull
      *bl(0,-3,-6,32,22,14,S,4.2,b=.14),                                                    # the black face
      blk(-7,5,-17,14,10,8,S,5),*bl(0,-7,-18,28,13,18,S,4.6,b=.18),blk(-9,1,-28,18,8,6,S,5.4),  # bridge, muzzle, nose
      Q(-7.4,2,-28.8,5.6,5,1.6,'pit',0),Q(1.8,2,-28.8,5.6,5,1.6,'pit',0),Q(-11.4,-9.4,-26,22.8,3.4,16,'n_maw',3),*[Q(-7.8+i*3.2,-11.4,-26.6,2.7,4,2.4,B,5.8) for i in range(5)]])]
    for s,q in LR:
        P+=[('ey'+q,'head',(8.6*s,10.4,-13.6),(0,-10*s,-12*s),[Q(-5.6,-3.4,-1,11.2,7,3,'pit',0),Qg(-3.2,-1.7,-1.8,6.4,3.4,1.5,I,4.6),Qg(-.9,-1.4,-2.2,1.8,2.6,1,I,7)]),('bwx'+q,'head',(8*s,15,-15),(0,-11*s,-17*s),[blk(-10.4,0,-4,20.8,6,12,S,5.6),blk(-9,5.6,-2,18,3.4,10,S,5)]),
            ('er'+q,'head',(21*s,7,0),(0,-26*s,-6*s),[*bl(0,-6,0,5,13,11,S,5),Q(-1.6,-4,-6,3.2,8,1.6,S,2)]),
            ('uf'+q,'head',(9.6*s,-7.4,-25.6),(3,0,3*s),[Q(-2.9,-8.6,-2.7,5.8,9.6,5.4,B,5.4),Q(-2,-14.4,-1.9,4,6.2,3.8,B,6),Q(-1,-19,-1,2,5,2,B,7)]),('mk'+q,'head',(11.6*s,2,-20.5),(0,-14*s,26*s),[Q(-3.4,-1,-1,6.8,1.4,1.4,'n_maw',4.4),Q(-3.4,-4.4,-1,6.8,1.4,1.4,'n_maw',4)])]
    P+=fringe('be','head',4,22,17,8,26,16,(52,308),5)
    P+=[('jaw','head',(0,-8,-7),(44,0,0),[*bl(0,-8,-11,27,8.4,25,S,4.6,b=.14),Q(-10,0,-21,20,1,20,'n_maw',3),Q(-5,.6,-18,10,2.6,16,'n_maw',5.4),*[Q(-6.6+i*2.9,0,-22.4,2.4,4,2.2,B,5.8) for i in range(5)],*two_(lambda s:Q(s*10-2.5,-.4,-22.4,5,8,5,B,5.4)),*two_(lambda s:Q(s*10-1.3,7.2,-21.4,2.6,5,2.6,B,7)),*[Q(s*10.6-1.2,0,-15+j*4.6,2.4,3.2,3.2,B,5) for s in(-1,1) for j in range(3)]])]
    for i,(x,l) in enumerate(((-9,9),(-4.6,14),(0,19),(4.6,13),(9,8))):P+=[(f'bd{i}','jaw',(x,-7,-20),(-30,0,x*.7),[Q(-2.2,-l*.6,-1.8,4.4,l*.6+1,3.6,I,4.6),Q(-1.1,-l,-.9,2.2,l*.45,1.8,I,6.6)])]
    for i,(l,R_) in enumerate(((17,3.2),(25,4),(36,5),(25,4),(17,3.2))):P+=crystal(f'kr{i}','head',((i-2)*8.4,20-abs(i-2)*3,-3+abs(i-2)*2),(-16,0,(i-2)*17),l,R_,I,None,twist=i*13)
    for s,q in LR: # left fist on the ground, right one drawn back over his head
        r0,r1,r2=((-22,0,-18),(-6,0,17),(6,0,4)) if s>0 else ((-24,0,112),(-44,0,42),(10,0,10))
        P+=[('sh'+q,'body',(44*s,38,2),(0,0,(8 if s>0 else 26)*s),[*bl(0,-16,0,38,26,42,F,4.8,b=.18),*bl(0,9.6,0,28,9,32,F,5.4,b=.22)]),('arm'+q,'body',(48*s,34,0),r0,[*bl(0,-18,0,33,24,35,F,4.4,b=.2),*bl(0,-38,0,27,22,29,F,4,b=.2),*bl(0,-32,-11,18,24,10,S,4.6,b=.2)]),
            ('fore'+q,'arm'+q,(0,-37,0),r1,[*bl(0,-8,0,29,13,30,F,4.2,b=.2),*bl(0,-28,0,37,21,38,F,4.7,b=.18),*bl(0,-41,0,26,14,27,S,4.2,b=.16)]),('hand'+q,'fore'+q,(0,-40,0),r2,[*bl(0,-15,0,36,16,32,S,5 if s<0 else 4.5,b=.12),blk(-16,-4,-18,32,6,8,S,5.4)])]
        P+=fringe('fs'+q,'sh'+q,-13,19,21,7,24,12,((10,230) if s>0 else (130,350)),5)+fringe('ff'+q,'fore'+q,-26,18,19,10,23,9,(0,360),5)
        P+=[(f'fi{i}{q}','hand'+q,(-13+i*8.7,-5,-15),(0,0,0),[*bl(0,-10,0,8,12,11,S,5.4,b=.12),*bl(0,-16,6,7.4,7,13,S,4.4,b=.12)]) for i in range(4)]+[('th'+q,'hand'+q,(-17*s,-4,-6),(-16,0,-12*s),[*bl(0,-13,0,8,15,9,S,5)])]
        n=int(s<0);P+=[(f'leg{n}',None,(20*s,45,14),((-38 if s>0 else -6),0,-17*s),[*bl(0,-25,0,34,31,35,F,4,b=.2)]),(f'shin{n}',f'leg{n}',(0,-22,0),((54 if s>0 else 20),0,11*s),[*bl(0,-20,0,24,25,25,F,4.3,b=.18)])]+fringe(f'fl{n}_',f'shin{n}',-8,13,13.6,7,17,10,(0,360),5)+[(f'paw{n}',f'shin{n}',(0,-18,0),((-16 if s>0 else -14),-16*s,6*s),[*bl(0,-7,-5,24,10,32,S,4.3,b=.14),*[blk(-11.4+j*5.8,-7,-26,5,6.4,8,S,5.4) for j in range(4)],blk(-17 if s>0 else 11,-7,-10,6,6,13,S,5)])]
    for i in range(6):P+=crystal(f'kn{i}','foreR',((-14,0,14,-10,10,0)[i],-20-(i%2)*7,(13,18,13,17,17,-19)[i]),(90 if i<5 else -90,0,(-30,0,30,-20,20,0)[i]),(15,22,15,13,13,18)[i],4,I,None,twist=i*11) # ice has frozen to the arm he strikes with
    done('snowape27',P,2048)
ALL.clear();ALL.update(snowape27=('Король снежных обезьян',ape4,-28),scarablord27=('Повелитель скарабеев',scarab4,-24))
if __name__=='__main__':
    L=sys.argv[2:] or list(ALL)
    for n in L:ALL[n][1]()
    sheet(L,sys.argv[1],cols=len(L),Z=1300)
    print({n:sum(len(p[4]) for p in MOB[n]['parts']) for n in L})
