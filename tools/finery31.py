"""3.1: the sheet for what the kinds of the game's creatures wear: sixteen stuffs, 32 by 32 each."""
import random
from PIL import Image
S=[('HORN',(214,200,168),'grain'),('FUR',(150,84,40),'hair'),('IRON',(150,154,162),'plate'),('STRAW',(214,178,86),'weave'),('RED',(178,34,30),'soft'),('GREEN',(44,92,52),'hair'),('CLOTH',(112,78,50),'weave'),('MOSS',(86,118,44),'speck'),('CAP',(186,42,36),'dots'),('BONE',(226,220,200),'grain'),('SACK',(168,140,98),'weave'),('CRYSTAL',(168,110,220),'facet'),('GOLD',(238,186,62),'plate'),('WOOD',(104,74,44),'grain'),('EGG',(232,226,208),'speck'),('DARK',(52,42,40),'hair')]
im=Image.new('RGBA',(256,64));px=im.load()
for n,(k,c,t) in enumerate(S):
    R=random.Random(n*31+7);ox,oy=n%8*32,n//8*32;col=[R.uniform(.86,1.1) for _ in range(32)]
    for x in range(32):
        for y in range(32):
            f=R.uniform(.95,1.05)
            if t=='grain':f*=col[y]*(1-.10*(y%5==0))
            elif t=='hair':f*=col[x]*(1.08-.22*((y*3+int(col[x]*40))%9)/9)
            elif t=='plate':f*=1.12-.24*(y%8)/8 if y%8 else .78
            elif t=='weave':f*=.9 if (x//2+y//2)%2 else 1.06
            elif t=='speck':f*=R.choice([.8,1,1,1.12])
            elif t=='facet':f*=.8+.5*((x*2+y)%11)/11
            v=c
            if t=='dots' and (x%7 in(2,3)) and (y%6 in(1,2)):v=(238,230,214)
            px[ox+x,oy+y]=tuple(max(0,min(255,int(q*f))) for q in v)+(255,)
im.save('/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/entity/neighbour/finery.png')
import json
for f,v in(('ru_ru','На %s надет рюкзак. Присядь и нажми пустой рукой, чтобы открыть; снять можно ножницами'),('en_us','%s carries the pack. Crouch and use it with an empty hand to open it; shears take it off')):
    p=f'/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/lang/{f}.json';l=json.load(open(p,encoding='utf8'));l['message.arachnophobia_nightmare.pack_on']=v;json.dump(l,open(p,'w',encoding='utf8'),ensure_ascii=False,separators=(',',':'))
