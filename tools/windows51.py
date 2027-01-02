"""2.5: the working windows in the wood and gold of the menu. Takes the old pictures once: the marble becomes dark wood, the rim that of the menu panel."""
import sys,os,numpy as np
from PIL import Image
G=os.path.join(os.environ.get('GUI','/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/gui'),'')
P=np.array(Image.open(G+'sprites/menu/panel.png').convert('RGBA')).astype(float)
SIZE=dict(jewels=(236,210),hive_bench=(256,224),gene_table=(176,170),bench_4=(260,216),bench_5=(260,216),hoard_14=(266,224),hoard_18=(338,224),salvage_bench=(256,224),rune_altar=(256,224),master_anvil=(256,224))
def wood(w,h,seed):
    r=np.random.default_rng(seed);o=np.zeros((h,w));
    for s in(64,24):
        a=r.random((h//3+2,w//s+3));o+=np.array(Image.fromarray((a*255).astype('uint8')).resize((w,h),Image.BICUBIC)).astype(float)/255/2
    y=np.arange(h);return o-.5-.12*(y%18==17)[:,None]
WELL=dict(jewels=[(99,16,229,87)],hive_bench=[(114,18,167,69),(114,70,255,108)],gene_table=[(119,29,147,58)],bench_4=[(226,50,254,78)],bench_5=[(226,50,254,78)],master_anvil=[(168,54,200,86)]) # sunk panels, not ground
def dress(n,w,h):
    im=np.array(Image.open(G+n+'.png').convert('RGBA')).astype(float)
    if tuple(im[2,20,:3])==tuple(P[2,20,:3]):return print(n,'is done already')
    a=im[:h,:w,:3];hi,lo=a.max(2),a.min(2);lum=a@[.3,.59,.11];warm=(hi-lo)>70 # gold, red: as they were
    t=np.clip((lum-14)/90,0,1)[...,None];new=np.array([15,10,6])*(1-t)+np.array([122,82,44])*t
    flat=(lum>33)&(lum<76)&~warm # the ground between the slots
    for x0,y0,x1,y1 in WELL.get(n,()):flat[y0:y1,x0:x1]=False
    g=wood(w,h,len(n))[...,None];new=np.where(flat[...,None],np.array([66,45,27])*(1+.55*g),new);a=np.where(warm[...,None],a,new);im[:h,:w,:3]=a
    b=8;K=P.shape[0]
    for y in range(h):
        sy=y if y<b else K-(h-y) if y>=h-b else b+(y-b)%(K-2*b)
        for x in list(range(b if b<=y<h-b else w)) + (list(range(w-b,w)) if b<=y<h-b else []):
            sx=x if x<b else K-(w-x) if x>=w-b else b+(x-b)%(K-2*b)
            ring=min(x,y,w-1-x,h-1-y)
            if ring<4 or (min(x,w-1-x)<7 and min(y,h-1-y)<7):im[y,x]=P[sy,sx]
    Image.fromarray(im.clip(0,255).astype('uint8')).save(G+n+'.png')
for n,(w,h) in SIZE.items():dress(n,w,h)
