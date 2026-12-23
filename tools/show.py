"""Sheets of all suits and all items, straight from the models and icons of the mod."""
import sys,json,os,pickle
import warnings;warnings.filterwarnings('ignore')
import numpy as np
from PIL import Image,ImageDraw,ImageFont
import armor2 as A,armor as R
Z=A.Z;A_=R.A_;M='arachnophobia_nightmare';LR=json.load(open(A_+'lang/ru_ru.json'))
import glob
fp=[f for f in glob.glob('/usr/share/fonts/**/*.ttf',recursive=True) if 'DejaVuSans-Bold' in f or 'DejaVuSans.ttf' in f];F=lambda s,b=0:ImageFont.truetype(next((f for f in fp if ('Bold' in f)==bool(b)),fp[0]),s)
O='/mnt/user-data/outputs/obzor/';NEW=set(sys.argv[1].split(',')) if len(sys.argv)>1 else set()
def wrap(d,t,f,w):
    o=[];l=''
    for q in t.split():
        if d.textlength(l+' '+q,font=f)>w and l:o.append(l);l=q
        else:l=(l+' '+q).strip()
    return o+[l]
def suits(names,out):
    old=Z.face;Z.face=R.face;C=3;W_,H_=470,430;S=Image.new('RGB',(C*W_+20,-(-len(names)//C)*H_+20),(40,38,46));d=ImageDraw.Draw(S)
    for i,n in enumerate(names):
        Z.MOB['tmp_']=dict(size=(1,2),parts=R.STEVE+R.SET[n],idle=[],walk=[],clips={},tw=128);P,T=Z.build('tmp_');x,y=10+i%C*W_,10+i//C*H_;d.rectangle((x+4,y+4,x+W_-4,y+H_-4),fill=(66,68,80))
        for k,yaw in enumerate((28,205)):q=Image.fromarray(R.ortho(P,T,lambda q:True,300,yaw=yaw,pitch=10,k=7.8,pad=4));S.paste(q,(x-34+k*225,y+8),q)
        nm=LR[f'item.{M}.{n}_chestplate'];tip=LR.get(f'armor.{M}.{n}.tip','').split(':',1)[-1].strip();d.text((x+16,y+312),nm,font=F(20,1),fill=(244,226,184))
        for j,l in enumerate(wrap(d,tip,F(15),W_-40)[:3]):d.text((x+16,y+342+j*20),l,font=F(15),fill=(206,204,214))
    Z.face=old
    for f in('textures/entity/fauna/tmp_.png','textures/entity/fauna/tmp__glow.png','fauna/tmp_.json'):
        if os.path.exists(A_+f):os.remove(A_+f)
    S.save(out,quality=92)
def items(names,out):
    C=4;W_,H_=380,190;S=Image.new('RGB',(C*W_+20,-(-len(names)//C)*H_+20),(40,38,46));d=ImageDraw.Draw(S)
    P=PW
    for i,n in enumerate(names):
        x,y=10+i%C*W_,10+i//C*H_;d.rectangle((x+4,y+4,x+W_-4,y+H_-4),fill=(66,68,80));f=A_+f'textures/item/{n}_hand.png';f=f if os.path.exists(f) else A_+f'textures/item/{n}.png';q=Image.open(f).convert('RGBA');q=q.crop((0,0,q.width,q.width)).resize((144,144),0);S.paste(q,(x+10,y+22),q)
        yy=y+16
        for l in wrap(d,LR.get(f'item.{M}.{n}',n),F(18,1),W_-175):d.text((x+164,yy),l,font=F(18,1),fill=(244,226,184));yy+=23
        t=P.get(n,'')
        for l in wrap(d,t,F(14),W_-178)[:6]:d.text((x+164,yy+4),l,font=F(14),fill=(206,204,214));yy+=18
    S.save(out,quality=92)
import re
J=open('/home/claude/work/mod/src/main/java/dev/center/arachnophobia/Arsenal.java').read();PW={a:LR.get(f'power.{M}.{b.lower()}','') for a,b in re.findall(r'new Arm\("(\w+)".*?Power\.(\w+)\)',J)}
if __name__=='__main__':
    L=[n for n in list(R.SET)]
    suits(L[:12],O+'bronya_1.jpg');suits(L[12:],O+'bronya_2.jpg')
    W=list(PW);items(W[:20],O+'oruzhie_1.jpg');items(W[20:],O+'oruzhie_2.jpg');print(len(L),len(W))
    rest=[k.split('.')[2] for k in LR if re.fullmatch(rf'item\.{M}\.\w+',k)];rest=[k for k in rest if k not in W and 'spawn_egg' not in k and not re.search('_(helmet|chestplate|leggings|boots)$',k) and os.path.exists(A_+f'textures/item/{k}.png')]
    PW.update({k:LR.get(f'item.{M}.{k}.tip','') for k in rest});items(rest,O+'predmety.jpg');print(len(rest))
