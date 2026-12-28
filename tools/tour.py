"""Cuts the films of ten machines into one review: captions, chapters, music."""
import re,json,subprocess,os,sys,glob
import numpy as np,cv2
from PIL import Image,ImageDraw,ImageFont
R='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';L=json.load(open(R+'lang/ru_ru.json'));T='/home/claude/work/tour/';M='arachnophobia_nightmare'
FT=lambda s,b=True:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf' if b else '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',s)
ROOM=dict(a='Зал босса',b='Коридор',d='Склеп',e='Гнездо',g='Библиотека',h='Тюрьма',i='Кузница',j='Сокровищница',k='Святилище',l='Сад',m='Кладовая',n='Ловушки',o='Колодец',p='Казарма',q='Шахта',r='Тронный зал',s='Оружейная',t='Алхимия',x='Спуск')
THEME=dict(catacombs='катакомбы',nether='логово Незера',web='логово паутины',crystal='кристальное логово',bone='костяное логово',mire='болотное логово',end='логово Края')
def key(f):
    f=f.strip().rsplit('.',1)[0];m=re.search(r'((?:m\d{3}|h\d\d|w\d\d|[gxy]\d?)_[a-z_]+|zzz_end|zzzz_phase\d)',f);return m.group(1).rstrip('_') if m else None
LAIR=dict(catacombs='Катакомбы',web_catacombs='Логово паутинного мира',sleeper_hall='Зал Спящего',bone_catacombs='Костяные катакомбы',mire_catacombs='Болотные катакомбы',crystal_catacombs='Кристальные катакомбы',ember_catacombs='Логово Незера',end_catacombs='Логово Края')
MARK=dict(tree='Древо-великан',tower='Башня коконов',hill='Полый холм',maze='Лабиринт')
WH=lambda b:'обычный мир' if b in('webbed_forest','silk_caves') else 'Незер' if b=='ember_nest' else 'Край' if b=='crystal_web' else 'мир паутины' if b in('web_hollows','bone_fields','venom_marsh','crystal_depths') else 'Тлеющие земли'
def cap(k):
    if k=='zzz_end':return 'Финал: Мать Пустоты',''
    if k.startswith('zzzz'):return 'Мать Пустоты','бой'
    a,b=k.split('_',1)
    if a[0]=='y' and re.search(r'_[a-z]$',b):t,q=b.rsplit('_',1);return ROOM.get(q,'Комната'),THEME.get(t,t)
    if a[0] in'mh':return L.get(f'entity.{M}.{b}',b),('бой' if a[0]=='h' else '')
    if a[0]=='g':return dict(g0='Броня: 18 комплектов',g1='Броня: вид сзади',g2='Оружие')[a],''
    if a[0]=='w':return L.get(f'biome.{M}.{b}',b),WH(b)
    if a[0]=='x':return MARK[b],'Тлеющие земли'
    return LAIR.get(b,b),'данж'
CH=lambda k:'Мобы' if k[0]=='m' else 'Броня и оружие' if k[0]=='g' else 'Боссы и мини-боссы' if k[0]=='h' else 'Биомы' if k[0]=='w' else 'Тлеющие земли' if k[0]=='x' else 'Данжи' if k[0]=='y' else 'Финал'
def card(t,s,big=False):
    I=Image.new('RGBA',(1280,720));D=ImageDraw.Draw(I)
    if big:f=FT(64);w=D.textlength(t,f);D.text((640-w/2,300),t,(236,228,216,255),f);D.line((640-w/2,392,640+w/2,392),(176,70,40,255),2)
    else:
        f=FT(32);w=D.textlength(t,f);D.rounded_rectangle((28,632,28+w+36+(D.textlength(s,FT(18,0))+22 if s else 0),688),8,(8,6,10,150));D.text((46,640),t,(240,232,220,255),f)
        if s:D.text((46+w+20,653),s,(214,150,110,255),FT(18,0))
    return np.asarray(I).astype(np.float32)
def go(parts,out,only=None):
    ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','bgr24','-s','1280x720','-r','60','-i','-','-c:v','libx264','-crf',os.environ.get('CRF','23'),'-preset','faster','-pix_fmt','yuv420p',out],stdin=subprocess.PIPE);ch=None;tot=0;tab=[]
    for p in parts:
        K=[key(x) for x in open(T+p+'.txt')];c=cv2.VideoCapture(T+p+'.mp4');i=0
        while i<len(K):
            j=i
            while j<len(K) and K[j]==K[i]:j+=1
            k=K[i]
            use=k and 'voidmother' not in k and not(k[0]=='m' and 0)
            if use and CH(k)!=ch:
                ch=CH(k);C=card(ch,'',True)[...,:3][:,:,::-1]
                for q in range(66):a=min(1,q/14,(65-q)/14);ff.stdin.write((C*a).astype(np.uint8).tobytes())
                tot+=66
            if use:C=card(*cap(k));al=C[...,3:]/255;co=C[...,:3][:,:,::-1];tab.append((round(tot/60,1),cap(k)[0]));y0=620;alc,coc=al[y0:],co[y0:]
            for f in range(i,j):
                ok,im=c.read()
                if not ok:break
                if use:
                    a=min(1,(f-i)/10,(j-1-f)/8);q=im[y0:].astype(np.float32);im[y0:]=q*(1-alc*a)+coc*alc*a
                    if (f-i)<6 and k!='zzz_end':im=(im*((f-i+1)/7)).astype(np.uint8)
                    ff.stdin.write(im.tobytes());tot+=1
            i=j
    ff.stdin.close();ff.wait();return tab,tot/60
if __name__=='__main__':
    t,d=go(sys.argv[2].split(','),sys.argv[1]);print(d);json.dump(t,open(sys.argv[1]+'.json','w'),ensure_ascii=False)
