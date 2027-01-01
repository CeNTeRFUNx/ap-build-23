"""2.5: how tall each one stands in the game, in blocks; the factor goes into Species as size(...). The king is always half again his mutants."""
import sys,numpy as np
import king40,convict32,zombie28,zombie29
from king40 import MOB,fk
import beasts,lords27
TALL=dict(zs1=5.,zn1=4.6,zq2=4.8,zn2=4.2,zq3=5.,zq4=4.7,zq1=7.,zs2=7.6) # without what is held or worn on the head
HELD=('bow','bw','bl','bg','sg','blade','gd','crn','cs','grip','blad0','gu','orb','of','ball')
def tall(n,all_=False):
    hi=0
    for p in MOB[n]['parts']:
        if p[0].startswith(HELD) and not all_:continue
        M,t=fk(MOB[n]['parts'],p[0])
        for b in p[4]:
            B=b['b']
            for c in range(8):hi=max(hi,24-(t+M@np.array([B[0]+(c&1)*B[3],-(B[1]+(c>>1&1)*B[4]),B[2]+(c>>2)*B[5]]))[1])
    return hi/16
if __name__=='__main__':
    from PIL import Image,ImageDraw,ImageFont
    for f in(zombie28.y1,zombie28.y2,convict32.q6,king40.skeleton2,king40.king,zombie29.ALL['zq1'][1] if 'zq1' in zombie29.ALL else None):f and f()
    if 'zq1' not in MOB:
        import importlib;[v[1]() for v in zombie29.ALL.values() if 'орол' in v[0]]
    lords27.man();beasts.A_='/tmp/prev/'
    if 'zq1' not in MOB:
        fn=[f for k,f in vars(zombie29).items() if callable(f) and getattr(f,'__code__',None) and "'zq1'" in str(f.__code__.co_consts)];fn and fn[0]()
    row=[('man27','Игрок',1.8),*[(n,t,TALL[n]) for n,t in(('zn2','Колосс'),('zn1','Мясник'),('zq2','Каторжник'),('zs1','Скелет'),('zq1','Король зомби'),('zs2','Король скелетов')) if n in MOB]];PX=92;im=[]
    for n,t,h in row:
        f=1 if n=='man27' else h/tall(n);q=beasts.preview(n,1400,yaw=-28,k=PX/16*f);a=np.asarray(q)[...,3]>0;r=np.where(a.any(1))[0];c=np.where(a.any(0))[0];im.append((q.crop((c[0],r[0],c[-1]+1,r[-1]+1)),t,h))
        if n!='man27':print(n,t,'was',round(tall(n),1),'now',h,'with all',round(tall(n,True)*f,1),'size(%.2f)'%f)
    W=sum(i[0].width for i in im)+40*(len(im)+1);H=max(i[0].height for i in im)+190;S=Image.new('RGB',(W,H),(38,43,56));d=ImageDraw.Draw(S);F=ImageFont.truetype('DejaVuSans-Bold.ttf',26);x=40
    for b in range(0,10):y=H-110-b*PX;d.line((0,y,W,y),fill=(56,63,80),width=2);d.text((6,y-30),str(b),font=F,fill=(110,120,140))
    for q,t,h in im:
        S.paste(q,(x,H-100-q.height),q);d.text((x+q.width/2,H-62),t,font=F,fill='white',anchor='mm');d.text((x+q.width/2,H-28),f'{h:g} блока' if h<5 else f'{h:g} блоков',font=F,fill=(160,172,196),anchor='mm');x+=q.width+40
    S.save(sys.argv[1],quality=92);print(S.size)
