"""2.7: six cats that come of crossing, the white seal, the liger, three siege engines one sits in. python3 animals52.py [show]"""
import sys
sys.path.insert(0,'/home/claude/work/v3')
import beasts16 as C,beasts19 as S9,beasts9 as E9,beasts
from beasts9 import *
from beasts16 import cat,lionish,BK
CROSS=dict(smoke_cat=('Дымчатая кошка','Smoke Cat'),marble_cat=('Мраморная кошка','Marble Cat'),sunset_cat=('Закатная кошка','Sunset Cat'),snowlynx_cat=('Снежная рысёнка','Snow Lynx Cat'),leopard_cat=('Леопардовая кошка','Leopard Cat'),night_cat=('Ночная кошка','Night Cat'))
cat('smoke_cat','','','blug',3,('gold',7),'tabby',BK(2),gap=3,L=12,leg=6.2,W=5.4,hd=5.6,ear='tuft',tail='fluff',ruff=1.2,muz=('snowy',6),belly=('snowy',6),sock=('snowy',7),wt=2)
cat('marble_cat','','','cream',6,('azure',6),'rosette',('brown',2),L=11.4,leg=6,W=4.6,hd=5,ear='big',mask=('brown',3),muz=('cream',7),sock=('brown',2),tip=('brown',1),belly=('snowy',7))
cat('sunset_cat','','','ging',4,('venom',6),'patch',sps=[('black',2),('snowy',7)],L=10.6,W=5,hd=5.6,ear='tri',tail='fluff',ruff=.8,muz=('snowy',7),belly=('snowy',7),sock=('snowy',7),earc=('black',2))
cat('snowlynx_cat','','','snowy',6,('azure',6),'spots',('koal',4),L=11.6,leg=7,W=5.6,hd=6,ear='tuft',tail='bob',ruff=1.4,muz=('snowy',7),belly=('snowy',7),tip=BK(2))
cat('leopard_cat','','','lion',5,('gold',7),'rosette',('black',2),L=12,leg=6.4,W=4.8,hd=5,ear='round',belly=('snowy',7),muz=('snowy',7),tip=('black',2))
cat('night_cat','','','night',2,('venom',7),'spots',('night',4),L=11,leg=6.2,W=4.4,hd=5.2,ear='big',tail='fluff',ruff=.7,muz=('night',4),belly=('night',3),sock=('snowy',6),tip=('snowy',6))
S9.seal_('white_seal',(1,.8),'Бельковый тюлень','White Seal','snowy',6,13,12,28,(9,8.4,7.4),('snowy',7),mk=('spot',[('koal',5)],5))
lionish('liger',(1.5,1.7),'Лигр','Liger',0)
RP.update(oak=H('1c0e06 341c0e 522e18 744424 965e34 b87e4c d8a470 f2cc9c'),stl=H('0c0e12 1c2026 30363e 4a525c 6a747e 929ca4 bec6ca eef2f2'),rop=H('3a2a14 5c4422 806034 a48048 c4a264 dcc086 eed8aa fff2d0'),ban=H('1a0408 3a0a12 62121e 8c1e2c b43440 d45e60 ee9a92 fcd6cc'))
O=lambda x,y,z,w,h,d,t=4,**k:B(x,y,z,w,h,d,'oak',t,'bark' if 0 else 'plate',**k);I=lambda x,y,z,w,h,d,t=4,**k:B(x,y,z,w,h,d,'stl',t,'plate',**k);R=lambda x,y,z,w,h,d,t=5:B(x,y,z,w,h,d,'rop',t,'cloth');F=lambda x,y,z,w,h,d,t=4:B(x,y,z,w,h,d,'ban',t,'cloth')
def wheel(n,x,z,r=7):
    s=1 if x>0 else -1;return[(n,'body',(x,-6+r-7,z),(0,0,0),[*[O(-1.4,-r,-2.4,2.8,2*r,4.8,3),O(-1.4,-2.4,-r,2.8,4.8,2*r,3)],O(-1.3,-r+1.6,-r+1.6,2.6,2*r-3.2,2*r-3.2,2),*[I(-1.6,a*r-(1 if a>0 else 0),-3.4,3.2,1,6.8,4) for a in(-1,1)],*[I(-1.6,-3.4,a*r-(1 if a>0 else 0),3.2,6.8,1,4) for a in(-1,1)],I(s*1.2-1.2,-1.8,-1.8,2.4,3.6,3.6,6)])]
def chair(y,z):return[O(-5,y,z-5,10,1.6,10,4),O(-5,y+1.6,z+4,10,11,1.6,3),F(-4,y+1.6,z-4,8,1,8,4),F(-4,y+3,z+3.4,8,8,.8,4),*[O(q*5-.8,y+1.6,z-4,1.6,4,9,5) for q in(-1,1)]]
def engine(n,wh,ru,en,body,extra,idle=(),clips=None):
    w_=[q for i,(x,z) in enumerate(((13,-12),(-13,-12),(13,12),(-13,12))) for q in wheel(f'wheel{i}',x,z)]
    mob(n,wh,ru,en,[('body',None,(0,13,0),(0,0,0),[*[O(q*9-1.6,-2,-20,3.2,4,40,4) for q in(-1,1)],*[O(-10.6,-1.4,z,21.2,3,3.4,3) for z in(-18,-1.7,15)],O(-8,1.4,2,16,1.4,16,5),*[I(q*9-2,-2.4,z,4,4.8,2.4,5) for q in(-1,1) for z in(-20.4,18)],*body]),*w_,*extra],idle=list(idle),walk=[],clips=clips or {},tw=256)
ck=lambda **k:{a:k for a in('hit','maul')}
engine('siege_ram',(2.4,2.6),'Осадный таран','Siege Ram',[*chair(3,12),*[O(q*9-1.2,2,z,2.4,24,2.4,4) for q in(-1,1) for z in(-18,-1,16)],*[O(q*9-1.4,24,-20,2.8,2.6,40,5) for q in(-1,1)],*[B(q*(5.6-i*.1)-(5.4 if q>0 else 5.4),26+i*.0+(1-abs(q))*3,-21+i*8.4,10.8,2.4,8.2,'ban' if i%2 else 'oak',3+i%2,'cloth' if i%2 else 'plate') for q in(-1,1) for i in range(5)],O(-1.4,28,-22,2.8,2.4,44,5),*[I(-11,25.4,z,22,1.2,1.6,5) for z in(-21.4,20)]],
 [('ropes','body',(0,24,0),(0,0,0),[R(q*4-.5,-14,z,1,14,1) for q in(-1,1) for z in(-12,8)]),('beam','ropes',(0,-14,0),(0,0,0),[O(-3.6,-3.6,-24,7.2,7.2,38,4),*[I(-4,-4,z,8,8,2.2,4) for z in(-20,-8,6)]]),('ramhead','beam',(0,0,-24),(0,0,0),[I(-5,-5,-6,10,10,7,4),I(-3.6,-4.4,-10,7.2,7.6,5,5),*[I(q*6-1.8,1,-5,3.6,4,5,6) for q in(-1,1)],*[I(q*7.6-1.4,-3.4,-7,2.8,5,4,6) for q in(-1,1)],*[B(q*2.2-.9,-.6,-10.4,1.8,1.4,.6,'fire',6,'slime',x='glow') for q in(-1,1)]])],
 idle=[w('ropes',0,1.4,.05)],clips=ck(ropes=K([0,0,0,0],[5,26,0,0],[9,-44,0,0],[13,-20,0,0],[22,0,0,0])))
engine('siege_ballista',(2.4,2.2),'Осадная баллиста','Siege Ballista',[*chair(3,13),O(-3,3,-8,6,11,6,3),I(-4,13,-9,8,2,8,5)],
 [('bow','body',(0,17,-5),(0,0,0),[O(-2.6,-2,-20,5.2,4,36,5),I(-1.2,2,-20,2.4,1,34,5),O(-4,-3,-16,8,6,6,3),I(-4.4,-3.4,-14,8.8,1.4,2.4,6),I(-4.4,2.2,-14,8.8,1.4,2.4,6)]),*pr('limb','bow',(4,0,-13),(0,-24,0),[O(0,-1.6,-1.6,14,3.2,3.2,4),I(5,-2,-2,2,4,4,5)]),*pr('limbt','limb'if 0 else 'bow',(16.6,0,-7.4),(0,-50,0),[O(0,-1.2,-1.2,8,2.4,2.4,5),I(7,-1.6,-1.6,1.8,3.2,3.2,6)]),('string','bow',(0,1,2),(0,0,0),[R(-18,-.5,-.5,36,1,1)]),('bolt','bow',(0,3.4,0),(0,0,0),[O(-.9,-.9,-22,1.8,1.8,28,6),I(-2,-2,-27,4,4,5,6),I(-1,-1,-30,2,2,3,7),F(-2.6,-.4,3,5.2,.8,4,5),F(-.4,-2.6,3,.8,5.2,4,5)])],
 clips=ck(string=K([0,0,0,0],[2,0,0,0],[20,0,0,0]),bow=K([0,0,0,0],[2,-12,0,0],[6,3,0,0],[14,0,0,0]),limbL=K([0,0,0,0],[2,0,16,0],[8,0,-5,0],[14,0,0,0]),limbR=K([0,0,0,0],[2,0,-16,0],[8,0,5,0],[14,0,0,0])))
engine('siege_catapult',(2.5,2.6),'Осадная катапульта','Siege Catapult',[*chair(3,20),*[O(q*9-1.4,2,-16,2.8,20,3.4,4) for q in(-1,1)],*[O(q*9-1.2,8,-15,2.4,2.4,18,3) for q in(-1,1)],O(-10.4,20,-16.4,20.8,4,4.4,5),F(-7,19.4,-12.2,14,5,2,4),*[I(q*9-2,18,-17,4,3,4.6,5) for q in(-1,1)],R(-8,3,-13,16,4,4)],
 [('arm','body',(0,5,-11),(-50,0,0),[O(-1.8,0,-1.8,3.6,30,3.6,5),*[I(-2.2,y,-2.2,4.4,1.8,4.4,5) for y in(6,16,25)]]),('spoon','arm',(0,30,0),(0,0,0),[O(-5,0,-3,10,2,8,4),*[O(q*5-.8,0,-3,1.6,8,8,4) for q in(-1,1)],O(-5,7,-3,10,1.6,8,4),O(-5,0,4,10,8.6,1.6,3)]),('shot','spoon',(0,4.4,.4),(0,0,0),[B(-3.4,-3.4,-3,6.8,6.8,6.4,'stone' if 'stone' in RP else 'stl',4,'bone')])],
 clips=ck(arm=K([0,0,0,0],[3,-6,0,0],[6,58,0,0],[9,52,0,0],[24,18,0,0],[34,0,0,0])))
WHO=[*CROSS,'white_seal','liger','siege_ram','siege_ballista','siege_catapult']
if __name__=='__main__':
    show=len(sys.argv)>1
    if show:beasts.A_='/tmp/prev/'
    for k in WHO:P,T=beasts.build(k);print(k,len(P),T.shape[:2])
    if show:
        from PIL import Image
        L=[(k,-35,None,0) for k in WHO]+[(k,-35,'hit',a) for k,a in(('siege_ram',9),('siege_ballista',2),('siege_catapult',6))];S=Image.new('RGB',(5*330,3*330),(80,90,96))
        for i,(k,y,c,a) in enumerate(L):im=beasts.preview(k,330,yaw=y,clip=c,at=a);im=im if hasattr(im,'convert') else Image.fromarray(im);S.paste(im,(i%5*330,i//5*330),im if im.mode=='RGBA' else None)
        S.save('/tmp/an.jpg',quality=82)
