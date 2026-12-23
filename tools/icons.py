"""Item pictures of odd sizes switch mipmaps off for the whole block atlas; give every one a side that divides by 16, pixels stay whole."""
import glob
from PIL import Image
n=0
for p in glob.glob('/home/claude/work/mod/src/main/resources/**/textures/item/*.png',recursive=True):
    im=Image.open(p).convert('RGBA');w,h=im.size;s=max(w,h)
    if w%16==0 and h%16==0:continue
    f,t=max(((f,-(-s*f//16)*16) for f in range(1,5)),key=lambda q:(round(s*q[0]/q[1],2),-q[1]));im=im.resize((w*f,h*f),0);o=Image.new('RGBA',(t,t));o.paste(im,((t-w*f)//2,(t-h*f)//2));o.save(p);n+=1
print(n,'icons fitted')
