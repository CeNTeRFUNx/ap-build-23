"""The title screen: a pixel sign, carved plates, and the town square taken in the game itself (six faces of a cube)."""
import json,os,sys,numpy as np
from PIL import Image
R='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/gui/';hx=lambda s:np.array([int(s[i:i+2],16) for i in(0,2,4)],float)
def ramp(v,cols):
    c=np.array([hx(x) for x in cols]);t=np.clip(v,0,1)*(len(cols)-1);i=np.minimum(t.astype(int),len(cols)-2);f=(t-i)[...,None];return c[i]*(1-f)+c[i+1]*f
sh=lambda m,x,y:np.roll(np.roll(m,y,0),x,1)
def grain(h,w,seed,cols):
    """Planks: long fibres, two knots, stepped to a few tones so that it reads as pixels."""
    r=np.random.default_rng(seed);a=r.random((h,w));g=sum(np.roll(a,i,1) for i in range(9))/9;g=(g-g.min())/(np.ptp(g));g=np.round(g*4)/4;return ramp(g,cols)
G={'C':'.#####.|#######|###..##|##.....|##.....|##.....|###..##|#######|.#####.','E':'#######|#######|##.....|######.|######.|##.....|##.....|#######|#######','N':'##...##|###..##|####.##|#######|#######|##.####|##..###|##...##|##...##','T':'#######|#######|..###..|..###..|..###..|..###..|..###..|..###..|..###..','R':'######.|#######|##...##|##...##|######.|#####..|##.###.|##..###|##...##','A':'..###..|.#####.|###.###|##...##|##...##|#######|#######|##...##|##...##','I':'####|####|.##.|.##.|.##.|.##.|.##.|####|####'}
def logo():
    k=4;D=7;t='CENTRARIA';w=sum(len(G[c].split('|')[0])+1 for c in t)*k-k+12;h=9*k+D+10;m=np.zeros((h,w),bool);x=6
    for c in t:
        g=G[c].split('|')
        for j,l in enumerate(g):
            for i,b in enumerate(l):
                if b=='#':m[4+j*k:4+j*k+k,x+i*k:x+i*k+k]=1
        x+=(len(g[0])+1)*k
    C=np.zeros((h,w,4));side=np.zeros_like(m)
    for d in range(1,D+1):side|=sh(m,0,d)
    body=m|side;out=np.zeros_like(m)
    for dx in(-2,-1,0,1,2):
        for dy in(-2,-1,0,1,2,3):
            if abs(dx)+abs(dy)<4:out|=sh(body,dx,dy)
    C[out]=[24,14,9,255];y=np.mgrid[:h,:w][0];s=side&~m;q=ramp(np.clip((y-20)/30,0,1),['8f5526','5f3417','3d200f']);C[s,:3]=q[s];C[s,3]=255
    e=s&~sh(side|m,1,0);C[e,:3]*=1.25
    f=ramp(np.round(np.clip((y-4)/(9*k),0,1)*6)/6,['fff3c4','ffe08a','f9bd52','e3923a','c8702c']);n=grain(h,w,5,['d8d8d8','ffffff'])/255;C[m,:3]=(f*(.86+.16*n))[m];C[m,3]=255
    top=m&~sh(m,0,1);lef=m&~sh(m,1,0);bot=m&~sh(m,0,-1);rig=m&~sh(m,-1,0);C[rig,:3]*=.84;C[bot,:3]*=.74;C[lef,:3]=C[lef,:3]*.6+hx('fff6d6')*.4;C[top,:3]=hx('fffbe6')
    Image.fromarray(C.clip(0,255).astype(np.uint8)).save(R+'menu/logo.png');print('LOGO',w,h)
def plate(name,w,h,wood,hi,lo,brass,border,glow=False,panel=False):
    C=np.zeros((h,w,4));C[...,3]=255;C[...,:3]=hx('1a0f08');b=grain(h,w,11,wood)
    if panel:b=ramp(np.full((h,w),.5),wood)
    C[2:h-2,2:w-2,:3]=b[2:h-2,2:w-2];C[2,2:w-2,:3]=hx(hi);C[2:h-2,2,:3]=hx(hi)*.85;C[h-4:h-2,2:w-2,:3]=hx(lo);C[2:h-4,w-3,:3]=hx(lo)*1.1
    if not panel:C[3:h//2-1,3:w-3,:3]*=1.07;C[h//2+1,7:w-7,:3]*=.80 # the seam between two boards
    if glow:C[1,2:w-2,:3]=hx('ffe08a');C[h-2,2:w-2,:3]=hx('a85a1c');C[2:h-2,1,:3]=hx('ffd070');C[2:h-2,w-2,:3]=hx('c8702c')
    A,B,D=[hx(x) for x in brass]
    for X,Y,sx,sy in((0,0,1,1),(w-1,0,-1,1),(0,h-1,1,-1),(w-1,h-1,-1,-1)): # brass corners with a stud
        P=lambda i,j,c:C.__setitem__((Y+sy*j,X+sx*i),[*c,255])
        for i in range(1,7):
            for j in range(1,7):
                if i+j<8 and(i<4 or j<4):P(i,j,A if i==1 or j==1 else B)
        for i in range(1,7):
            j=7-i
            if 1<=j<=6:P(i,j,D)
        P(3,3,A);P(4,3,D);P(3,4,D);C[Y,X]=0;P(1,0,[26,15,8]) if 0 else None;C[Y+sy,X+sx]=[26,15,8,255]
    Image.fromarray(C.clip(0,255).astype(np.uint8)).save(R+f'sprites/menu/{name}.png');json.dump({'gui':{'scaling':{'type':'nine_slice','width':w,'height':h,'border':border}}},open(R+f'sprites/menu/{name}.png.mcmeta','w'))
def faces(src):
    for i in range(6):
        m=Image.open(f'{src}_face{i}.jpg').convert('RGB').resize((1024,1024),Image.LANCZOS);m.quantize(256,method=Image.MEDIANCUT,dither=Image.Dither.FLOYDSTEINBERG).save(R+f'menu/panorama_{i}.png',optimize=True);json.dump({'texture':{'blur':True,'clamp':True}},open(R+f'menu/panorama_{i}.png.mcmeta','w'))
def main():
    os.makedirs(R+'sprites/menu',exist_ok=True);logo();B=('e9b65a','b07a30','5c3a14')
    plate('plate',64,24,['452b18','553720','64432a','704d31'],'94683f','2c1a0d',B,7)
    plate('plate_lit',64,24,['9c5f24','b4722c','c98638','d99845'],'ffdf8c','7a4414',('fff0b0','f0b848','8a5518'),7,True)
    plate('panel',48,48,['2b1c12','2b1c12'],'6b4a2c','160d07',B,8,False,True)
    faces(os.path.dirname(os.path.abspath(__file__))+'/pano/m12350_2')
if __name__=='__main__':main()
