from t3 import *
def face(n,W=640,H=520,ax=.45,ay=.25,d=1.7,fov=40,**k):
    b=B(n);p=b['p'];h=p['h'];Z=p['ceph'][2]*2;s=p['ceph'][0]/.29;v=Sc(W,H,(ax*s,h+ay*s,Z+d*s),(0,h-.12*s,Z*.8),fov);v.spider(b,pose(b,**(dict(chel=.5,pitch=.05,palp=.6)|k)),X(n),glow=5. if n=='thousand' else .1)
    return v.render([dict(pos=(-.7*s,h+1.*s,Z+1.2*s),at=(0,h,Z*.7),col=(1,.90,.78),pow=4,rad=.8*s,sfov=70),dict(pos=(1.3*s,h+.5*s,-.3*s),at=(0,h,0),col=(.4,.6,1),pow=4,rad=.8*s,sh=False),dict(pos=(.6*s,h-.6*s,Z+.6*s),at=(0,h,0),col=(1,.25,.12),pow=1.1,rad=.7*s,sh=False)],amb=(.12,.13,.15),fogc=(.006,.007,.01),fog=.2/s,expo=1.15,aor=.06*s,steps=0)
from t3s import font
import custom as CU
N=dict(nightmare='Кошмар',broodmother='Матка',stalker='Следящий');S_=Image.new('RGB',(1920,520*2+80),(9,9,12))
from PIL import ImageDraw
d=ImageDraw.Draw(S_)
for i,(n,k) in enumerate((('nightmare',dict(palp=-.5,ax=.2)),('broodmother',dict(ax=.2)),('stalker',dict(ax=.2)),('boneking',dict(d=2.4,fov=46)),('twin',dict(ax=0,d=1.5,fov=56)),('abyss',dict(ax=.2)))):
    y=i//3*560;S_.paste(face(n,**k),(i%3*640,y));d.text((i%3*640+320,y+538),N.get(n) or CU.RU[n],font=font(23,1),fill=(238,234,224),anchor='mm')
S_.save('o_heads.png')
