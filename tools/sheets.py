import time
from lib import *;import t1;from PIL import ImageDraw,ImageFont
font=lambda z,b=0:ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans%s.ttf'%('-Bold' if b else ''),z)
RU=dict(widow='Чёрная вдова',tarantula='Птицеед',stalker='Следящий',jumper='Скакун',weaver='Ткач',albino='Альбинос',spiderling='Паучонок',nightmare='Кошмар',colossus='Колосс',broodmother='Матка (босс)')
def vanilla(n,W,H,lod=0,az=40,el=17,zoom=1.,lm=.92):
    """approximation of stock entity lighting: 0.4 ambient + 2 fixed lights, no spec, no shadows, no normal map, nearest texture"""
    import ctypes,eng
    b=B(n,lod);p=b['p'];ext=max(p['reach']);a,e=np.radians(az),np.radians(el);look=np.array([.0,p['h']*.75,.05]);D_=(ext*2.55+.35)/zoom;v=View(W,H,look+D_*np.array([np.sin(a)*np.cos(e),np.sin(e),np.cos(a)*np.cos(e)]),look,34);v.spider(b,pose(b,step=.5,chel=.3),(X(n)[0],None))
    out=np.zeros((v.h,v.w,3));z=np.zeros((v.h,v.w),np.float32);G=np.zeros((v.h,v.w,9),np.float32)
    for V,N,U,C,Q,tex,nt,*_ in v.items:
        P=(V-v.eye)@v.V.T;P[:,2]*=-1;A=np.column_stack([P,N@v.V.T,U,C]).astype(np.float32).copy();T_=np.concatenate([Q[:,[0,1,2]],Q[:,[0,2,3]]]).astype(np.int32).copy();m=np.ones((len(T_),3),np.float32);eng.lib.gbuf(eng.fp(A),eng.ip(T_),eng.fp(m),len(T_),eng.bp(np.ascontiguousarray(tex)),None,1024,1024,ctypes.c_float(0),eng.fp(G),eng.fp(z),v.w,v.h,ctypes.c_float(v.f))
    al=G[...,:3];s=np.clip(np.sqrt(np.maximum(al,0)/.9),0,1);Nw=G[...,3:6]@v.V;l1,l2=unit(np.array([.2,1,-.7])),unit(np.array([-.2,1,.7]));sh=np.minimum(1,.4+.6*(np.maximum(0,Nw@l1)+np.maximum(0,Nw@l2)));o=s*sh[...,None]*lm*255;bg=np.zeros_like(o)+np.array([24,26,31]);o=np.where((z>0)[...,None],o,bg);return Image.fromarray(np.clip(cv2.resize(o.astype(np.float32),(W,H),interpolation=cv2.INTER_AREA),0,255).astype(np.uint8))
def label(d,x,y,a,b,z=26):d.text((x,y),a,font=font(z,1),fill=(238,234,224),anchor='mm');b and d.text((x,y+30),b,font=font(18),fill=(172,174,182),anchor='mm')
def species_():
    W,H=640,470;S_=Image.new('RGB',(W*3,H*4),(9,9,12));I=dict(spiderling='стая из яиц',jumper='прыжок из засады',widow='яд и паутинные ловушки',albino='безглазый, охотится на звук',weaver='спускается на нити',stalker='движется, пока не смотришь',tarantula='танк, жгучие волоски',nightmare='лицо-череп и пальцы на щупальцах',broodmother='яйца на спине, три фазы',colossus='мох, шрамы, стрелы в спине');d=ImageDraw.Draw(S_)
    for i,n in enumerate(RU):x,y=(i%3*W,i//3*H) if i<9 else (W,3*H);S_.paste(t1.studio(n,W,H-70,zoom=.97),(x,y));label(d,x+W/2,y+H-52,RU[n],I[n])
    S_.save('o_species.png')
def compare():
    W,H=640,460;L=['broodmother','nightmare','tarantula','albino'];S_=Image.new('RGB',(W*3,H*4+60),(9,9,12));d=ImageDraw.Draw(S_)
    for i,t in enumerate(('Обычный Minecraft (имитация света)','С шейдерами (имитация)','Издалека: упрощённая LOD-модель')):d.text((i*W+W/2,30),t,font=font(24,1),fill=(238,234,224),anchor='mm')
    for j,n in enumerate(L):
        q=[quads(B(n,l)) for l in(0,1,2)];S_.paste(vanilla(n,W,H-40),(0,60+j*H));S_.paste(t1.studio(n,W,H-40),(W,60+j*H));S_.paste(vanilla(n,W,H-40,2),(2*W,60+j*H))
        d.text((W/2,60+j*H+H-22),f'{RU[n]}: {q[0]} четырёхугольников',font=font(18),fill=(180,182,190),anchor='mm');d.text((2*W+W/2,60+j*H+H-22),f'{q[2]} четырёхугольников',font=font(18),fill=(180,182,190),anchor='mm')
    S_.save('o_compare.png')
species_();compare()
