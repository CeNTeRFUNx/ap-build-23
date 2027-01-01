"""2.5: how tall each one stands in the game. Drawn size is game size; only the kings are raised, so that each towers over his own."""
import sys,numpy as np
import king40,zombie28,beasts,lords27,lords27e,lords27h,lords27k,lords27m,lords27n,lords27o,lords27p,lords27q,lords27r
from king40 import MOB,fk
SIZE=dict(zs2=1.28) # the factor for Species.size(...); everyone else stands as drawn
WHO=[[('zn2','Колосс',zombie28.y2),('zs1','Мутант-скелет',king40.skeleton2),('zs2','Король скелетов',king40.king)],
 [('knightC','Змей',lords27k.k3),('knightA','Палач',lords27k.k1),('knightB','Бык',lords27k.k2),('sunknight27','Великий рыцарь',lords27q.knight4),('stockgiant','Великан в колодках',lords27e.g_stocks),('graveking27','Король могил',lords27n.grave2)],
 [('nightbeast27','Ночной зверь',lords27m.beast),('witchfather27','Отец ведьм',lords27m.father),('idol27','Золотолицый',lords27m.idol),('starkeeper27','Хранитель башни',lords27o.star),('ghostridden27','Одержимый ведьмак',lords27o.ridden),('goblinshaman27','Гоблин-шаман',lords27p.goblin)],
 [('snowape27','Снежная обезьяна',lords27r.ape4),('scarablord27','Скарабей',lords27r.scarab4),('hollowsnowman27','Снеговик',lords27n.snow2),('villageooze27','Топь',lords27o.ooze2),('dreamflower27','Цветок кошмаров',lords27o.flower2)],
 [('rubyrose','Алый краб',lords27h.ruby2),('diamondcrab','Алмазный краб',lords27h.dia2),('pyritecrab27','Золотой краб',lords27q.hoard),('volcanocrab27','Краб-вулкан',lords27n.volcano2),('tombdevourer27','Пожиратель гробниц',lords27n.tomb2)]]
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
    for row in WHO:
        # several crabs share the name of their rough draft, so each is built and drawn at once
        lords27.man();beasts.A_='/tmp/prev/';im=[]
        for n,t,f in [('man27','Игрок',None),*row]:
            f and f();h=1.8 if n=='man27' else tall(n);q=beasts.preview(n,1500,yaw=-28,k=PX/16*SIZE.get(n,1));a=np.asarray(q)[...,3]>0;r=np.where(a.any(1))[0];c=np.where(a.any(0))[0];im.append((q.crop((c[0],r[0],c[-1]+1,r[-1]+1)),t,h))
            if f:print(t,round(h,1))
        strips.append(im)
    cw=lambda q,t:max(q.width,int(F.getlength(t)))+34;W=max(sum(cw(q,t) for q,t,_ in im) for im in strips)+50;R=[max(q.height for q,_,_ in im)+110 for im in strips];S=Image.new('RGB',(W,sum(R)),(38,43,56));d=ImageDraw.Draw(S);y0=0
    for im,H in zip(strips,R):
        g=y0+H-82;d.rectangle((0,g,W,y0+H),fill=(29,33,43));x=(W-sum(cw(q,t) for q,t,_ in im))//2
        for b in range(0,int((H-90)/PX)+1,2):d.line((0,g-b*PX,W,g-b*PX),fill=(56,63,80),width=2)
        for q,t,h in im:
            w_=cw(q,t);S.paste(q,(x+(w_-q.width)//2,g-q.height+8),q);d.text((x+w_/2,g+27),t,font=F,fill='white',anchor='mm');d.text((x+w_/2,g+58),f'{h:.1f}'.replace('.',',')+' бл.',font=F,fill=(160,172,196),anchor='mm');x+=w_
        y0+=H
    S.save(sys.argv[1],quality=91);print(S.size)
