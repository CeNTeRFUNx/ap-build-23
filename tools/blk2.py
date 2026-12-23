"""Blocks in the manner of current Minecraft: calm surfaces, soft clusters, light from above, hue-shifted ramps.
Bases by Malcolm Riley (Unused Textures, CC BY 4.0) recoloured and reworked; planks, crystals, silk, eggs and lamps are drawn here."""
import numpy as np,sys,os
from PIL import Image
from blk import rec,over,A_,UT,PP,L,U,H
import blk
P=dict(stone=H('23212e 2c2a39 363446 413f53 4e4c61 5d5b70'),chit=H('2a1220 3d1a2a 532537 6b3344 844652 a16264'),soil=H('2b2027 382a2f 46363a 554446 665452'),moss=H('3a3150 4a4064 5b5079 6e648d 857ba2 a097b8'),bone=H('8a7a68 a69680 bfb098 d3c7ad e4dbc4 f1ebda'),gloam=H('231d38 30284a 40365f 524777 685c90 8276aa'),lilac=H('3b2757 543a78 6f5099 8d6bb8 ad8dd2 cfb4ea'),bloodsoft=H('3f2226 573034 714146 8a5555 a06d68 b48881'),blood=H('3a0f1c 561626 761f2f 98303a b84a48 d56e60'),silk=H('a9a6b4 bdbac4 cdcbd1 dbdadc e7e6e4 f3f2ee'),venom=H('1c3a1a 2f5c22 4c8a2c 74b83c a5dc5a dcf79a'),cry=H('3a1f66 52308c 7048b4 9468d8 ba94f0 e6d2ff'),skull=H('6d5f55 8b7b69 a99a82 c5b89b dbd0b4 ede6d0'),glow=H('2a1a4e 4a2a8c 7a42cc b070f4 dcb0ff fbeaff'))
sv=blk.sv;rs=np.random.default_rng(11);X,Y=np.meshgrid(np.arange(16),np.arange(16))
def px(ix,ramp,al=None):r=P[ramp] if isinstance(ramp,str) else ramp;c=r[np.clip(ix,0,len(r)-1).astype(int)];return np.dstack([c,np.full(ix.shape,255.) if al is None else al*255.])
def soft(n,seed,k=1.): # blobs instead of noise: value clusters of 2-5 pixels, wraps around
    r=np.random.default_rng(seed);v=r.normal(size=(16,16));v=sum(np.roll(np.roll(v,a,0),b,1)*w for a in(-1,0,1) for b in(-2,-1,0,1,2) for w in[np.exp(-(a*a*1.1+b*b*.45)/k)]);v=(v-v.mean())/v.std();return v
def strands(seed,n=7): # thin sagging threads, two tones, tiles
    r=np.random.default_rng(seed);A=np.zeros((16,16))
    for i in range(n):
        x0,y0=r.integers(16,size=2);a=r.choice([.5,1.0,2.1,2.6])+r.uniform(-.2,.2);l=r.uniform(8,16);sag=r.uniform(-3,3)
        for t in np.linspace(0,1,40):x=x0+np.cos(a)*l*t;y=y0+np.sin(a)*l*t+sag*4*t*(1-t);A[int(np.floor(y))%16,int(np.floor(x))%16]=max(A[int(np.floor(y))%16,int(np.floor(x))%16],1. if i%3==1 else .5)
    return A
def web(base,seed,n=7,k=.80):
    a=strands(seed,n);o=base.copy();sh=np.roll(a,1,0)*(a==0);o[...,:3]*=(1-.18*sh)[...,None];c=np.array([214,211,222.]);o[...,:3]=o[...,:3]*(1-a[...,None]*k)+c*a[...,None]*k;return o
def planks(r,seed):
    g=np.random.default_rng(seed);ix=np.zeros((16,16))
    for b in range(4):
        y=b*4;ix[y]=4;ix[y+1]=3;ix[y+2]=3;ix[y+3]=1;j=(5,13,2,10)[b]
        for _ in range(3):x=g.integers(16);l=g.integers(3,7);yy=y+g.integers(0,3);ix[yy,(x+np.arange(l))%16]-=1
        for _ in range(2):x=g.integers(16);l=g.integers(2,4);ix[y+1,(x+np.arange(l))%16]+=1
        ix[y:y+3,j]=1;ix[y:y+3,(j+1)%16]=np.maximum(ix[y:y+3,(j+1)%16],4)
    return px(ix,r)
def stripped(r,seed):
    g=np.random.default_rng(seed);ix=np.full((16,16),3.);c=g.choice([2,3,3,3,4,4],16);ix[:]=c
    for _ in range(12):x,y=g.integers(16,size=2);l=g.integers(3,8);ix[(y+np.arange(l))%16,x]+=g.choice([-1,1])
    ix[:,0]=np.minimum(ix[:,0],2);ix[:,15]=np.minimum(ix[:,15],2);return px(ix.clip(1,5),r)
def logtop(bark,r,seed):
    d=np.maximum(np.abs(X-7.5),np.abs(Y-7.5));g=np.random.default_rng(seed);ix=np.array([4,2,4,3,4,2,3,3])[(7.5-d).astype(int)];ix=ix+1.*(g.normal(size=(16,16))>1.5)-1.*(g.normal(size=(16,16))>1.5);o=px(ix,r);e=d>7;o[e]=bark[Y[e],X[e]];return o
def facets(r,seed): # large clean crystal faces with bright ridges
    g=np.random.default_rng(seed);c=g.uniform(0,16,(9,2));D=np.stack([np.minimum.reduce([np.abs((X-a+dx)*.8+(Y-b+dy)*.55)+np.abs((Y-b+dy)*.8-(X-a+dx)*.55)*.62 for dx in(-16,0,16) for dy in(-16,0,16)]) for a,b in c],-1);s=np.sort(D,-1);i=D.argmin(-1);ix=np.array([1,2,2,3,3,4,2,3,1])[i].astype(float)
    n=np.roll(i,-1,1);m=np.roll(i,-1,0);ix+=1.6*(i!=np.roll(i,1,0));ix-=1.2*(i!=m);sp=(i!=np.roll(i,1,0))&(i!=np.roll(i,1,1));ix[sp]=5;return px(ix.round(),r)
def go():
    sl=U('slade_normal');base=lambda k:np.roll(np.roll(sl,k*5,0),k*7,1)
    S=[]
    for i in range(4):a=rec(base(i),P['stone'],0.,g=1.)
    for i in range(4):
        v=soft(16,20+i,1.6)+.45*soft(16,40+i,.6);ix=np.digitize(v,(-1.25,-.35,.75,1.65))+1.;ly=(np.abs((Y+np.round(1.2*np.sin(X*.39+i)))%8-7)<.5)&(soft(16,60+i)>-.3);ix[ly]-=1;ix[np.roll(ly,1,0)&~ly]+=.6;S.append(px(ix.round(),'stone'));sv(S[-1],'silkstone'+(str(i) if i else ''))
    sv(web(S[1],5,8),'webbed_silkstone')
    for i in range(3):
        a=rec(U(f'contaminated_soil_{(1,4,8)[i]}'),P['soil'],.0,g=.95);v=soft(16,80+i,1.2);a2=px(np.digitize(v,(-1.3,-.4,.8,1.7)),'soil');a=a*.45+a2*.55;a[...,3]=255;q=np.random.default_rng(i+5)
        for _ in range(4):x,y=q.integers(16,size=2);a[y,x,:3]=P['soil'][4];a[(y+1)%16,x,:3]=P['soil'][0]
        sv(a,'web_dirt'+(str(i) if i else ''));sv(web(a,31+i,(6,3,9)[i]),'webbed_soil'+(str(i) if i else ''))
        if i==0:soil=a
    # chitin masonry: glazed, bevelled
    def bricks(seed,crack=0):
        ix=np.full((16,16),3.);g=np.random.default_rng(seed)
        for b in range(4):
            y=b*4;o=(0,4,0,4)[b];ix[y+3]=0
            for x0 in(0,8):
                x=(x0+o)%16;t=g.choice([-1,0,0,0]);xs=(x+np.arange(7))%16;ix[y:y+3][:,xs]+=t;ix[y,xs]+=1;ix[y+2,xs]-=1;ix[y:y+3,(x+7)%16]=0;ix[y,(x+1)%16]=5;ix[y+1,(x+np.arange(2,5))%16]+=g.choice([0,1])
        if crack:
            for _ in range(3):
                x,y=g.integers(16,size=2)
                for _ in range(9):ix[y%16,x%16]=0;ix[(y+1)%16,x%16]=min(5,ix[(y+1)%16,x%16]+1);x+=g.choice([-1,0,1]);y+=g.choice([0,1])
        return px(ix,'chit')
    sv(bricks(1),'chitin_bricks');sv(bricks(2),'chitin_bricks1');sv(bricks(3),'chitin_bricks2');sv(bricks(1,1),'cracked_chitin_bricks')
    c=np.array([0,3,5,4,3,2,1,0,0,3,5,4,3,2,1,0],float);ix=np.tile(c,(16,1));q=soft(16,9);ix+=1.*(q>1.4)-1.*(q<-1.4);ix[0]=np.minimum(ix[0]+1,5);ix[15]=1;ix[1]=np.maximum(ix[1]-1,0);sv(px(ix,'chit'),'chitin_pillar')
    d=np.maximum(np.abs(X-7.5),np.abs(Y-7.5));ix=np.array([4,4,1,3,3,1,4,5])[(7.5-d).astype(int)].astype(float);ix-=((X>8)&(Y>8))*1.;ix+=((X<7)&(Y<7)&(ix>1))*.6;sv(px(ix.round(),'chit'),'chitin_pillar_top')
    E=['5555555555555554','5433333333333331','5311111111111131','5313333443333131','5313111331113131','5313144444413131','5314414334144131','5333404334043331','5333143333413331','5314414444144131','5313141111413131','5313311331133131','5313333333333131','5311111111111131','5333333333333331','4111111111111110'];ix=np.array([[int(k) for k in r] for r in E]);o=px(ix,'chit')
    for x,y in((5,7),(10,7)):o[y,x,:3]=(246,120,70)
    sv(o,'chiseled_chitin')
    # silk
    v=soft(16,3,2.2);ix=np.digitize(v,(-1.4,-.4,.6,1.5))+1.;t=((X+Y)%8==0)&(soft(16,8)>-.2);ix[t]=5;ix[np.roll(t,1,0)&~t]-=1;sv(px(ix,'silk'),'silk_block');sv(planks('silk',4),'silk_planks')
    # wall of skulls: three niches worth of bone
    a=U('ore_slade_bones_1');b=U('ore_slade_bones_0');st=rec(sl,P['stone'],0.)
    def bones(a):m=(a[...,0]-a[...,2])>18;o=S[0].copy();q=rec(np.where(m[...,None],a,0*a+np.array([0,0,0,255])),P['skull'],0.,40,200,g=.85);o[m]=q[m];e=m&~np.roll(m,1,0);o[e]=P['skull'][5].tolist()+[255];sh=~m&np.roll(m,1,0);o[sh,:3]*=.55;return o
    sv(bones(a),'skull_wall');sv(bones(b),'skull_wall1');sv(bones(U('ore_slade_bones_2')),'skull_wall2')
    # lamp: a jar of light in a chitin frame
    r=np.hypot(X-7.5,Y-7.5);v=5.4-r*.62+.45*soft(16,14,1.5);o=px(v.clip(1,5).round(),'venom');fr=bricks(1);e=(X<1)|(X>14)|(Y<1)|(Y>14)|((X<3)&(Y<3))|((X>12)&(Y<3))|((X<3)&(Y>12))|((X>12)&(Y>12));f=px(np.where((Y==0)|(X==0),4,np.where((Y==15)|(X==15),1,3)),'chit');o[e]=f[e]
    for x,y in((5,10),(6,5),(10,8),(9,12),(11,4)):o[y,x,:3]=P['venom'][5];o[(y+1),x,:3]=P['venom'][3]
    sv(o,'venom_lamp');sv(facets('cry',5),'venom_crystal')
    a=U('brooding_brick_empowered');m=(a[...,2]-a[...,1])>30;b=rec(U('brooding_brick'),P['gloam'],0.,g=1.);q=rec(a,P['glow'],0.,30,200,g=.9);b[m]=q[m];sv(b,'web_frame')
    # altar
    r=np.hypot(X-7.5,Y-7.5);ix=np.array([3]*256).reshape(16,16).astype(float);ix+=(soft(16,33)>1.1);ix[d>6.6]=4;ix[(d>5.6)&(d<6.6)]=1
    def alt(hot):
        o=px(ix,'chit');ring=np.abs(r-4.2)<.62;ray=((np.abs(X-7.5)<.6)|(np.abs(Y-7.5)<.6))&(r>2.4)&(r<5.6);dg=(np.abs(np.abs(X-7.5)-np.abs(Y-7.5))<.6)&(r<2.9);k=ring|ray|dg;c=np.array([[120,14,26],[214,42,36],[255,150,84]],float) if hot else P['chit'][[0,1,1]];o[k,:3]=c[1];o[r<1.2,:3]=c[2];o[(np.abs(r-3.2)<.5)&~k,:3]=c[0];return o
    sv(alt(1),'altar_top');sv(alt(0),'altar_top_spent');sv(o:=px(np.array([[int(k) for k in r] for r in E]),'chit'),'altar_side')
    # cocoon, eggs
    v=soft(16,51,1.);ix=3+1.2*np.sin((Y+.35*X)*np.pi/2.6)+.5*v;ix+=1.*(X<3)-1.2*(X>12);sv(px(ix.clip(0,5).round(),'silk'),'cocoon')
    o=px(np.full((16,16),1.),H('6a4a58 86606a a67c80 caa49c e8ccb8 fff2dc'))
    for cx,cy in((3.5,3.5),(11.5,3.5),(7.5,11.5),(15.5,11.5),(-.5,11.5)):
        q=np.hypot((X-cx)/4.1,(Y-cy)/4.3);v=4.6-2.6*q-.5*((X-cx)+(Y-cy))/4;m=q<1;o[m]=px(v.clip(1,5).round(),H('6a4a58 86606a a67c80 caa49c e8ccb8 fff2dc'))[m];e=np.hypot((X-cx-.4)/1.9,(Y-cy-.6)/1.7)<1;o[e,:3]=np.array([112,40,52])
        for a,b in((-1.5,-1.5),(-.5,-2.5)):x,y=int(cx+a),int(cy+b);o[y%16,x%16,:3]=(255,250,238)
        x,y=int(cx+.4),int(cy+.4);o[y%16,x%16,:3]=(206,74,66)
    sv(o,'egg_sac')
    # ground cover
    v=soft(16,71,1.1);ix=np.digitize(v,(-1.3,-.45,.55,1.4))+1.;q=np.random.default_rng(3)
    for _ in range(9):x,y=q.integers(16,size=2);ix[y,x]=5;ix[(y+1)%16,x]=3;ix[(y+2)%16,x]=1
    top=px(ix,'moss');sv(top,'web_grass_top');h=np.array([3,4,3,5,6,4,3,3,5,4,6,5,3,4,5,4]);m=Y<h[X];o=soil.copy();o[m]=top[m];o[(Y==h[X]-1),:3]=P['moss'][1];o[(Y==h[X]),:3]*=.72;o[0,:,:3]=np.minimum(255,o[0,:,:3]*1.10);sv(o,'web_grass_side')
    # woods
    a=U('log_bonetree_sides');bark=rec(a,P['bone'],0.,60,240);rd=(a[...,0]>a[...,1]*1.7);bark[rd,:3]=P['blood'][3];sv(bark,'bonewood_log');t=U('log_bonetree_inner');q=rec(t,P['blood'],0.,g=.9);w=t[...,1]>90;q[w]=rec(t,P['bone'],0.,60,240)[w];sv(q,'bonewood_log_top');sv(planks('bone',8),'bonewood_planks');s_=stripped('bone',2);sv(s_,'stripped_bonewood_log');sv(logtop(s_,'bone',3),'stripped_bonewood_log_top')
    a=U('log_gloamblossom_sides');g=rec(a,P['gloam'],0.,g=.85);v=soft(16,90,.7);z=(v>1.5);g[z,:3]=P['lilac'][3];sv(g,'gloamwood_log');sv(logtop(g,'gloam',5),'gloamwood_log_top');sv(planks('gloam',12),'gloamwood_planks');s_=stripped('gloam',6);sv(s_,'stripped_gloamwood_log');sv(logtop(s_,'gloam',7),'stripped_gloamwood_log_top')
    def leaves(src,r,seed):
        v=soft(16,seed,.75)+.35*soft(16,seed+1,.4);ix=np.digitize(v,(-.95,-.35,.3,.95,1.7)).astype(float);al=(v>-.95)*1.;up=(al>0)&(np.roll(al,1,0)==0);ix[up]+=1;return px(ix.clip(0,5),r,al)
    sv(leaves(None,'bloodsoft',101),'bonewood_leaves');sv(leaves(None,'lilac',131),'gloamwood_leaves')
    # plants whose old drawings looked their age
    M=P['moss'];a=lambda n:U(n);sv(rec(a('plant_dead_grass_3'),M[1:],0.),'gloom_grass1');sv(rec(a('plant_dead_grass_4'),M[1:],0.),'gloom_grass2');sv(rec(a('plant_dead_bush_3'),P['gloam'][1:],0.),'thorn_bush');sv(rec(a('plant_dead_stalk_3'),P['bone'],0.),'bone_stalk')
    s=a('sapling_goldenwood');y_=s[...,1]>s[...,2]*2.2;y_&=s[...,0]>150;o=rec(s,P['gloam'][1:],0.);q=rec(s,P['lilac'][1:],0.,120,240);o[y_]=q[y_];o[...,3]=s[...,3];sv(o,'gloamwood_sapling')
    s=a('crop_sweetpod_5');o=rec(s,P['gloam'][1:],0.);f=(s[...,0]>180)&(s[...,1]>140);F=H('8a2c18 c8481c f07e28 ffb84a ffe694');q=rec(s,F,0.,150,240);o[f]=q[f];o[...,3]=s[...,3];sv(o,'ember_bloom')
    return
def sheet(out='/tmp/b.png'):
    import glob;G=[n for n in sorted(os.listdir(A_)) if n.endswith('.png') and not n.startswith('portal')];C=12;W=Image.new('RGB',(C*118,((len(G)-1)//C+1)*118),(118,130,138))
    for i,n in enumerate(G):
        q=Image.open(A_+n).convert('RGBA').crop((0,0,16,16));t=np.asarray(q)[...,3].min()<10 and 'leaves' not in n
        if t:q=q.resize((112,112),0)
        else:w=Image.new('RGBA',(32,32));[w.paste(q,(a,b)) for a in(0,16) for b in(0,16)];q=w.resize((112,112),0)
        W.paste(q,(i%C*118+3,i//C*118+3),q)
    W.save(out)
if __name__=='__main__':go();sheet()
