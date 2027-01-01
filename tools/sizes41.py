"""2.5: how tall each one stands in the game. TALL is the height in blocks with horns and crowns; the rest stand as drawn. The Wyrm is the head of this arc and stands above all."""
import sys,numpy as np
import king40,giant42,lords43,lords44,lords45,convict32,beasts,lords27,lords27e,lords27h,lords27k,lords27m,lords27n,lords27o,lords27p,lords27q,lords27r
from king40 import MOB,fk
TALL=dict(zq2=9.,zs1=10.5,zs2=14.,knightC=16.,scarablord27=13.5,goblinshaman27=7.5,starkeeper27=13.,sunknight27=13.5,idol27=12.5,dreamflower27=12.5);SIZE=dict() # SIZE goes into Species.size(...), those in TALL are worked out when built
# the user's own fifteen and the mutants he accepted; the seven extra lords (beast, father, volcano, tomb, ooze, knights A and B) are out
WHO=[[('zq2','Мутант-зомби',convict32.q6),('zs1','Мутант-скелет',king40.skeleton2),('zs2','Король скелетов',king40.king)],
 [('knightC','Змей',lords27k.k3),('sunknight27','Великий рыцарь',lords45.knight45),('stockgiant','Великан в колодках',giant42.giant),('scarablord27','Скарабей',lords27r.scarab4)],
 [('idol27','Золотолицый',lords45.idol45),('starkeeper27','Хранитель башни',lords43.keeper43),('goblinshaman27','Гоблин-шаман',lords43.goblin43),('dreamflower27','Цветок кошмаров',lords43.flower43)],
 [('snowape27','Снежная обезьяна',lords27r.ape4),('hollowsnowman27','Снеговик',lords43.snowman43),('rubyrose','Алый краб',lords27h.ruby2),('diamondcrab','Алмазный краб',lords27h.dia2),('pyritecrab27','Золотой краб',lords27q.hoard)]]
def tall(n):
    hi=0
    for p in MOB[n]['parts']:
        if not p[4]:continue
        M,t=fk(MOB[n]['parts'],p[0])
        for b in p[4]:
            B=b['b']
            for c in range(8):hi=max(hi,24-(t+M@np.array([B[0]+(c&1)*B[3],-(B[1]+(c>>1&1)*B[4]),B[2]+(c>>2)*B[5]]))[1])
    return hi/16*SIZE.get(n,1)
if __name__=='__main__':
    from PIL import Image,ImageDraw,ImageFont
    PX=46;F=ImageFont.truetype('DejaVuSans-Bold.ttf',25);strips=[]
    num=0
    for row in WHO:
        # several crabs share the name of their rough draft, so each is built and drawn at once
        lords27.man();beasts.A_='/tmp/prev/';im=[]
        for n,t,f in [('man27','Игрок',None),*row]:
            if f:
                f()
                if n in TALL:SIZE[n]=1;SIZE[n]=TALL[n]/tall(n)
            h=1.8 if n=='man27' else tall(n);q=beasts.preview(n,1500,yaw=-28,k=PX/16*SIZE.get(n,1));a=np.asarray(q)[...,3]>0;r=np.where(a.any(1))[0];c=np.where(a.any(0))[0];im.append((q.crop((c[0],r[0],c[-1]+1,r[-1]+1)),t,h))
            if f:num+=1;im[-1]=(im[-1][0],f'{num}. {t}',h);print(num,t,round(h,1),'size(%.2f)'%SIZE.get(n,1))
        strips.append(im)
    cw=lambda q,t:max(q.width,int(F.getlength(t)))+34;W=max(sum(cw(q,t) for q,t,_ in im) for im in strips)+50;R=[max(q.height for q,_,_ in im)+110 for im in strips];S=Image.new('RGB',(W,sum(R)),(38,43,56));d=ImageDraw.Draw(S);y0=0
    for im,H in zip(strips,R):
        g=y0+H-82;d.rectangle((0,g,W,y0+H),fill=(29,33,43));x=(W-sum(cw(q,t) for q,t,_ in im))//2
        for b in range(0,int((H-90)/PX)+1,2):d.line((0,g-b*PX,W,g-b*PX),fill=(56,63,80),width=2)
        for q,t,h in im:
            w_=cw(q,t);S.paste(q,(x+(w_-q.width)//2,g-q.height+8),q);d.text((x+w_/2,g+27),t,font=F,fill='white',anchor='mm');d.text((x+w_/2,g+58),f'{h:.1f}'.replace('.',',')+' бл.',font=F,fill=(160,172,196),anchor='mm');x+=w_
        y0+=H
    S.save(sys.argv[1],quality=91);print(S.size)
