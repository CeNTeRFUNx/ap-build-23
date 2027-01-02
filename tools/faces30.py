"""3.0: fourteen faces for the villagers, all painted here."""
import random,os
from PIL import Image
O='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/entity/neighbour/';os.makedirs(O,exist_ok=True)
SK=[(222,170,134),(240,200,168),(198,140,100),(150,98,66),(110,70,48),(232,184,146)]
HR={'black':(38,32,36),'brown':(92,58,34),'red':(168,74,34),'blond':(206,164,86),'grey':(150,148,146),'white':(222,220,214),'dark':(62,42,30)}
# skin, hair colour, style of hair, beard, eyes, cloth
F=[(0,'brown','short','','4a7a3a'),(1,'blond','long','','3a6aa8'),(2,'black','short','full','5a3a20'),(3,'black','bun','','4a2c18'),(4,'black','curls','','3a2414'),(5,'red','short','full','3a7a5a'),(1,'grey','bald','full','5a6a7a'),(0,'dark','long','','6a4a24'),(5,'white','bald','tache','4a6a8a'),(4,'grey','curls','full','3a2414'),(2,'dark','fringe','','4a6a2a'),(1,'red','long','','2a7a4a'),(3,'dark','short','tache','4a2c18'),(0,'blond','fringe','','3a6aa8')]
for n,(s,h,st,bd,ey) in enumerate(F):
    R=random.Random(n*77+5);im=Image.new('RGBA',(64,64));px=im.load()
    def box(x,y,w,g,c,a=7,f=1):
        for i in range(x,x+w):
            for j in range(y,y+g):
                d=R.randint(-a,a);px[i,j]=tuple(max(0,min(255,int(v*f+d))) for v in c)+(255,)
    sk,hr=SK[s],HR[h];cl=[(112,84,62),(96,92,84),(122,100,70),(88,74,70)][n%4]
    box(8,0,16,8,sk,4);box(0,8,32,10,sk,4);box(16,0,8,8,sk,4,.82)               # the head
    for x in(0,16,24):box(x,8,8,10,sk,4,.94)
    box(8,16,8,2,sk,3,.93)
    hairy=st!='bald'
    if hairy:
        box(8,0,8,8,hr,9)
        deep={'short':4,'long':10,'bun':5,'curls':5,'fringe':6}[st]
        for x in(0,16,24):box(x,8,8,deep if x!=24 else min(10,deep+2),hr,9,.92)
        for x in(0,16):                                                          # ears and temples
            for j in range(11,8+deep):
                for i in range(2):
                    if st!='long':px[(x+5+i if x==0 else x+1+i),j]=px[x+4,17][:3]+(255,) if j>=12 else px[x+4,j]
        box(8,8,8,1,hr,8)
        for i in range(8):
            g={'short':1+(i in(0,7)),'long':1+2*(i in(0,7))+(i in(1,6)),'bun':1,'curls':1+R.randint(0,1),'fringe':2+(i>4)}[st]
            box(8+i,8,1,g,hr,9)
        if st=='long':box(8,8,1,10,hr,8,.95);box(15,8,1,10,hr,8,.95)
    else:
        for x in(0,16,24):box(x,11,8,4,hr,8,.95)
    br=tuple(int(v*.72) for v in hr);old=h in('grey','white')
    for a,b in((9,11),(13,15)):box(a,11,b-a,1,br if not old else hr,3)
    e=tuple(int(ey[i:i+2],16) for i in(0,2,4))
    for x,c in((9,(238,236,230)),(10,e),(13,e),(14,(238,236,230))):px[x,12]=c+(255,)
    box(9,13,2,1,sk,2,.9);box(13,13,2,1,sk,2,.9)
    if bd=='full':
        box(8,15,8,3,hr,9);box(4,14,4,4,hr,8,.95);box(16,14,4,4,hr,8,.95);box(16,0,8,8,hr,6,.8)
    if bd=='tache':box(9,15,6,1,hr,8)
    box(24,0,8,6,sk,4,.97);box(26,5,2,1,sk,2,.86)                                 # the nose
    box(16,20,28,18,cl,6);box(44,22,16,12,cl,6,.95);box(40,38,24,8,cl,6,.95)        # clothes under the clothes
    box(44,22,4,4,cl,5);box(40,42,4,4,sk,4);box(52,42,4,4,sk,4)
    box(0,22,16,16,(74,62,54),5);box(0,34,16,4,(46,36,32),4)
    im.save(O+f'{n}.png')
