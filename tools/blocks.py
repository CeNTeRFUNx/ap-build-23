from pix import *
A_='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/textures/'
R['soil']=H('201620 382832 584240 7c6050 a08468 c8ae8c')
y,x=np.mgrid[0:16,0:16]
def out(n,rgb,a=None,k='block/'):Image.fromarray(np.dstack([rgb,np.full(rgb.shape[:2],255) if a is None else a]).astype(np.uint8)).save(A_+k+n+'.png')
def c(r,i):return R[r][np.clip(i,0,5)].astype(int)
def strokes(I,rs,n,l,v,horiz=True):
    for _ in range(n):
        a,b,L=rs.integers(16),rs.integers(16),rs.integers(l[0],l[1])
        for k in range(L):I[(a if horiz else a+k)%16,(b+k if horiz else b)%16]=v
def threads(rgb,rs,n):
    for _ in range(n):
        a=rs.uniform(0,16,2);t=rs.uniform(0,np.pi);L=rs.integers(5,12)
        for k in range(L):q=(a+k*np.array([np.sin(t),np.cos(t)])).astype(int)%16;rgb[q[0],q[1]]=R['silk'][2+(k%3==0)+(k in(L//2,))]
def bricks(r,crack=False,sd=1):
    rs=np.random.default_rng(sd);I=np.full((16,16),2)
    for row in range(4):
        o=(row%2)*4;t=row*4
        for col in range(2):
            x0=(col*8+o)%16;v=rs.integers(2,4)
            for dx in range(8):
                X=(x0+dx)%16;I[t:t+3,X]=v;I[t,X]=min(4,v+1)
                if dx==7:I[t:t+3,X]=0
                elif dx==6:I[t+1:t+3,X]=v-1
            I[t+2,(x0+rs.integers(1,5))%16]=v-1
        I[t+3]=0
    if crack:
        for a,b in((1,3),(5,11),(9,6),(12,13)):
            for k in range(4):I[(a+k)%16,(b+(k*(1 if a%2 else -1))//1+rs.integers(-1,1))%16]=0
    return c(r,I)
def go():
    rs=np.random.default_rng(4);I=np.full((16,16),2);strokes(I,rs,13,(3,7),1);strokes(I,rs,8,(2,5),3);strokes(I,rs,4,(2,4),0);t=c('stone',I);threads(t,rs,2);out('silkstone',t)
    rs=np.random.default_rng(6);I=np.full((16,16),2);strokes(I,rs,14,(1,3),3);strokes(I,rs,14,(1,3),1);strokes(I,rs,6,(1,2),0);t=c('soil',I);threads(t,rs,5);out('webbed_soil',t)
    I=np.where((x+y)%4==0,2,np.where((x-y)%4==0,3,4));I=np.where(((x+y)%8==1),5,I);out('silk_block',c('silk',I))
    out('chitin_bricks',bricks('chitin'));out('cracked_chitin_bricks',bricks('chitin',True))
    f=np.array([0,2,3,4,3,2,1,0,0,2,3,4,3,2,1,0]);I=np.tile(f,(16,1));I[[0,15]]=0;I[[1,14]]=np.maximum(I[[1,14]],3);I[[2,13]]=1;out('chitin_pillar',c('chitin',I))
    r=np.maximum(np.abs(x-7.5),np.abs(y-7.5));I=np.choose(np.minimum(r.astype(int),7),[4,3,1,2,3,0,3,1]);I[(y>x)&(r>1)]-=1;out('chitin_pillar_top',c('chitin',I))
    t=c('void',np.full((16,16),0));S=["01111110","12344431","13444432","13004003","12004002","01230321","00233320","00202020"]
    for ox,oy in((0,0),(8,0),(-4,8),(4,8),(12,8)):
        for j,row in enumerate(S):
            for i,ch in enumerate(row):
                if ch!='0' or 0<i<7 and j in(3,4):
                    X=(ox+i)%16
                    if -8<ox+i<16:t[oy+j,X]=R['bone'][int(ch)] if ch!='0' else R['blood'][0]
    out('skull_wall',t)
    q=np.hypot(x-7.5,y-7.5);t=bricks('stone',sd=3);t=c('stone',np.where(r>6,1+(y<2)*2,0));I=np.clip((5.6-q*.62-(x-y)*.0+((7.5-x)+(7.5-y))*.10),1,5).astype(int);t[q<6]=c('green',I)[q<6];m=((x==7)|(x==8)|(y==7)|(y==8))&(q<7)&(q>2.4);t[m]=c('chitin',np.where((x==7)|(y==7),3,1))[m];out('venom_lamp',t)
    I=np.array([[1,2,2,3,4,5,4,3],[2,2,3,4,5,4,3,1],[2,3,4,5,4,3,1,1],[3,4,4,4,3,1,1,2],[4,4,3,3,1,1,2,3],[4,3,3,1,1,2,3,4],[3,2,1,1,2,3,4,5],[2,1,1,2,3,4,5,4]]);out('venom_crystal',c('purple',np.block([[I,np.roll(I,4,0)],[np.roll(I,3,1),I]])))
    t=bricks('void',sd=5);m=r.astype(int)==5;t[m]=c('purple',np.where((x+y)%3==0,5,3+(y<8)))[m];m=(r<5)&((x==y)|(x==15-y));t[m]=c('silk',np.where((x+y)%2==0,3,2))[m];m=r<1;t[m]=R['purple'][5];out('web_frame',t)
    def alt(on):
        t=c('chitin',np.where(r.astype(int)==7,np.where((y<1)|(x<1),4,0),np.where((x*3+y*5)%11<2,1,2)));m=(np.abs(q-4.9)<.55)|((r<7)&(r>1.6)&((np.abs(x-7.5)<1)|(np.abs(y-7.5)<1))&(q<7))|(q<1.5);t[m]=c('blood',np.where(q<1.5,5,3+((x+y)%3==0)))[m] if on else c('void',np.where(q<1.5,0,1))[m];return t
    out('altar_top',alt(1));out('altar_top_spent',alt(0));t=bricks('chitin',sd=8)
    for X in(3,4,11,12):t[4:14,X]=c('bone',np.where(np.arange(10)==9,0,3+(X%8==3)))
    for X in(3,11):t[6:11,X]=R['blood'][3];t[6:11,X+1]=R['blood'][2]
    out('altar_side',t)
    w=np.array([1,2,3,4,4,5,4,4,4,3,3,3,2,2,1,0]);I=np.tile(w,(16,1))-np.where((y+(x//4)%2)%3==2,2,0);out('cocoon',c('silk',I))
    t=c('bone',np.full((16,16),3))
    for a,b in((4,4),(12,4),(4,12),(12,12)):
        u=np.hypot(x+.5-a,y+.5-b);l=np.clip(4.4-u*.7+((a-x)+(b-y))*.22,0,5).astype(int);m=u<4.2;t[m]=c('bone',l)[m];t[b:b+2,a-1:a+1]=c('blood',np.array([[2,1],[1,0]]));t[b-3,a-3+1]=R['bone'][5]
    out('egg_sac',t)
    F=[]
    for k in range(16):
        p=k/16*2*np.pi;v=np.sin((x*2+0*y)*np.pi/8+p+1.7*np.sin(y*np.pi/8+p))+.6*np.sin(y*np.pi/4-p);F.append(np.dstack([c('purple',np.clip((v+1.6)*1.7,0,5).astype(int)),np.where(v>.9,225,175)]))
    Image.fromarray(np.vstack(F).astype(np.uint8)).save(A_+'block/portal.png')
    for k,(r_,g) in dict(chitin=('chitin','bone'),royal=('royal','gold')).items(): # armour, true 64x32
        for lay,parts in(('humanoid',[(8,0,24,8),(0,8,32,16),(20,16,36,20),(16,20,40,32),(44,16,52,20),(40,20,56,27),(4,16,12,20),(0,25,16,32)]),('humanoid_leggings',[(16,27,40,32),(4,16,12,20),(0,20,16,29)])):
            T=np.zeros((32,64,4),np.uint8);yy,xx=np.mgrid[0:32,0:64]
            for x0,y0,x1,y1 in parts:
                h=y1-y0;yl=yy[y0:y1,x0:x1]-y0;xl=xx[y0:y1,x0:x1];I=2+(yl%4==0)-(yl%4==3)*2+((xl*7+yl*3)%13==0);I=np.where((xl%8==0)&(h>4),I-1,I);T[y0:y1,x0:x1,:3]=c(r_,I);T[y0:y1,x0:x1,3]=255
                if h>4:T[y0,x0:x1,:3]=c(g,np.where(xl[0]%4==0,4,3));T[y1-1,x0:x1,:3]=c(r_,0)
            if lay=='humanoid':
                T[11:16,10:14]=0;T[13:16,9:15]=0;T[10,[9,14]]=(*R['blood'][4],255);T[10,[10,13]]=(*R['blood'][3],255);T[21:31,[23,24,25][1]]=(*R[g][3],255);T[24:26,23:26]=(*R[g][4],255)
            Image.fromarray(T).save(A_+f'entity/equipment/{lay}/{k}.png')
    S=Image.new('RGB',(16*5*18,16*5*2));L=sorted(f for f in os.listdir(A_+'block') if f.endswith('.png'))
    for i,f in enumerate(L):
        q=Image.open(A_+'block/'+f).convert('RGB').crop((0,0,16,16));w=Image.new('RGB',(32,32));[w.paste(q,(a*16,b*16)) for a in(0,1) for b in(0,1)];S.paste(w.resize((160,160),Image.NEAREST).crop((0,0,78,158)),(i*80,0))
    S.save('/tmp/blocks.png')
if __name__=='__main__':go()
