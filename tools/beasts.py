"""Box creatures: one spec -> texture + geometry + animation clips. Surfaces are sampled from Pixel Perfection block art (CC BY-SA 4.0) and recoloured."""
import sys,json,os;sys.path.insert(0,'/home/claude/work/v4')
import numpy as np
from PIL import Image
from sculpt import RP,H
PP='/home/claude/ref/packs/PixelPerfectionCE/assets/minecraft/textures/block/';M='arachnophobia_nightmare';A_='/home/claude/work/mod/src/main/resources/assets/'+M+'/'
RP.update(ash=H('100e14 201e28 343240 4c4a58 6a6874 8c8a90 b0aea8 d8d4c6'),mud=H('0e120e 1e261c 323e28 4a5a36 667848 889a60 b2bc84 dce0b4'),night=H('0a0c1c 151b36 243058 38497e 5469a2 7c94c4 a9c4e0 dcf0fa'),pink=H('2a0c1c 501a30 7e2c44 ac4a5a cc7272 e4a090 f6ccb4 ffeedc'),brown=H('140c10 2a1a1a 442c26 624234 845e46 a8805e ccaa80 ecd4ac'),lilac=H('1c1230 34224e 523874 74539a 9876b8 bc9ed0 dcc6e4 f6ecf8'),rust=H('1a0c0e 38181a 5c2a22 84422c ac6238 cc8a50 e6b67c fadfb0'),leaf=H('0c1a14 163022 264a2c 3e6a34 5e8e40 8ab456 bcd880 e8f4b8'))
_c={}
def patch(n):
    if n not in _c:
        a=np.asarray(Image.open(PP+n+'.png').convert('RGB')).astype(float);w=a.shape[1];a=a[:w,:w];a=np.asarray(Image.fromarray(a.astype(np.uint8)).resize((16,16),Image.NEAREST)).astype(float);l=a@[.3,.59,.11];_c[n]=(l-l.mean())/(l.std()+1e-6)
    return _c[n]
PAT=dict(coat=('snow',.55),plush=('snow',.30),fur=('grass_block_top',.62),wool=('snow',.5),bark=('spruce_log',.75),pale=('bone_block_side',.7),bone=('bone_block_side',.6),scale=('prismarine',.8),stone=('cobblestone',.8),rock=('blackstone',.8),plate=('netherite_block',.6),slime=('honey_block_side',.5),flesh=('nether_wart_block',.7),cloth=('hay_block_side',.6),void=('obsidian',.7),ice=('blue_ice',.8),moss=('podzol_top',.8),wood=('oak_planks',.7),shroom=('red_mushroom_block',.5),wing=('mycelium_top',.4),hide=('dirt',.6),smooth=('stone',.35),lava=('magma',1.),leaf=('oak_leaves',.8))
for k,(n,c) in list(PAT.items()):
    if not os.path.exists(PP+n+'.png'):
        q=[f[:-4] for f in os.listdir(PP) if f.startswith(n.split('_')[0]) and f.endswith('.png')];PAT[k]=(sorted(q)[0] if q else 'stone',c)
def B(x_,y_,z_,w,h,d,ramp,tone=4,pat='fur',**k):return dict(b=(x_,y_,z_,w,h,d),r=ramp,t=tone,p=pat,**k)
PAIRS=set()
def pr(name,parent,pv,rot,boxes): # mirrored pair; L has x>0
    PAIRS.add(name);q=(lambda s:parent+s) if parent in PAIRS else (lambda s:parent);R=[]
    for b in boxes:x,y,z,w,h,d=b['b'];R.append(dict(b,b=(-x-w,y,z,w,h,d),mx=1))
    return[(name+'L',q('L'),pv,rot,boxes),(name+'R',q('R'),(-pv[0],pv[1],pv[2]),(rot[0],-rot[1],-rot[2]),R)]
def legs4(px,py,zf,zb,mk):return[(f'leg{i}',None,(px*(1 if i%2==0 else -1),py,zf if i<2 else zb),(0,0,0),mk(i)) for i in range(4)]
E=lambda x,y,r='gore',i=6:(x,y,(r,i))
def eyes2(w,y,r='gore',i=6,inn=1,rows=1):return[E(x,y+j,r,max(0,i-j*2)) for j in range(rows) for x in(inn,w-1-inn)]
D=(('void',1),)
MOB={};NM={}
def mob(n,size,ru,en,parts,idle=(),walk=(),clips=None,tw=128,**k):
    P=[]
    for p in parts:P+=p if isinstance(p,list) else [p]
    MOB[n]=dict(size=size,parts=P,idle=list(idle),walk=list(walk),clips=clips or {},tw=tw,**k);NM[n]=(ru,en)
def flywing(w,h,b,side,v,rs): # root on the left, leading edge at the top; wg=(how, ground, veins, rim, mark, light)
    how,gr,ve,rim,mk,li=b['wg'];hind=b.get('hind',0);yy,xx=np.mgrid[0:h,0:w];u=(xx+.5)/w;t=(yy+.5)/h
    if hind:edge=1-.42*np.clip((t-.45)/.55,0,1)**1.5-.10*(t<.12);bot=.30+.72*np.sin(np.pi*np.clip(u*.92+.06,0,1))**.6+(0 if how!='tail' else .5*np.exp(-((u-.62)/.09)**2));A=(u<edge)&(t<bot)
    else:edge=.99-.20*t-.16*(t>.72);low=.42+.62*np.clip(u*1.35,0,1)**.8;A=(u<edge)&(t<low)&(t>.16*np.clip(1-u*2.2,0,1))&(t>.10*np.clip((u-.8)/.2,0,1))
    A&=~((A)&(np.roll(~A,-1,1)|(xx==w-1))&(yy%3==1)&(u>.6))
    C=np.zeros((h,w,3));put=lambda m,c:C.__setitem__(m,RP[c[0]][c[1]]);G=np.zeros((h,w),bool)
    f=np.clip(np.round(gr[1]+v*.6+1.3*(u<.3)-.9*(t>.75)),0,7).astype(int);C[:]=RP[gr[0]][f]
    a=np.arctan2(t-(.30 if not hind else .10),u+.06);k=np.abs(((a*(5.2 if w>12 else 3.4))+.35)%1-.5);vein=(k>.5-.5/np.maximum(1,np.hypot(u*w,t*h)*.42))|(yy==0)&(not hind);R=np.zeros((h,w),bool);n=1 if how=='glass' else max(1,round(w*.10))
    B_=~A;P=B_.copy()
    for _ in range(n):P|=np.roll(P,1,0)|np.roll(P,-1,0)|np.roll(P,-1,1)
    P[:, -n:]=True;R=P&A&(u>.18)
    d=lambda x,y,r=1.:np.hypot((u-x)*w,(t-y)*h)/(w*r)
    if how=='bands':
        q=(u*1.15+t*.55)*w*.42+np.sin(t*9)*.9;put(q%3<1.1,mk);put((q%3>=1.1)&(q%3<1.6),ve)
    if how in('tail','bands2'):put(((u*1.2-t*.35)*4.2%1)<.34,ve)
    if how=='script':put((yy%3==1)&(((xx*7+yy*13)%11)<7)&(u>.16),ve)
    if how=='blood':put((np.sin(u*13+t*4)+np.sin(t*15-u*3)>.95),mk)
    if how not in('script','bands','bands2'):put(vein,ve)
    put(R,rim)
    if how in('monarch','tail','eyes'):put(R&((xx*3+yy*5)%7<2)&(np.roll(P,1,1)),li)
    if how in('eyes','stare'):
        for x,y,r in(((.66,.36,.17),(.30,.62,.0)) if not hind else ((.55,.48,.20),)) if how=='eyes' else (((.70,.28,.13),(.42,.52,.12),(.74,.60,.10),(.24,.34,.09)) if not hind else ((.58,.30,.15),(.34,.60,.12),(.68,.62,.09))):
            if r==0:continue
            e=d(x,y);put(e<r,rim);put(e<r*.80,mk);put(e<r*.50,li);put(e<r*.26,('void',0));G|=(e<r*.80)&(e>=r*.26)&(how=='stare')
    if how=='glass':A&=vein|R|((xx+yy)%4==0)|((u<.12)&(t<.6))
    if how=='bones':A&=vein|(yy<=1)&(not hind)|((xx+2*yy)%9<3)&(u<.75);put(vein,ve)
    if how=='ember':G|=vein;put(vein&((xx+yy)%3==0),li)
    if how=='shine':put((d(.45,.30)<.20)&((xx+yy)%2==0),li);
    if how=='plague':
        for i in range(max(2,w//4)):x,y=rs.uniform(.2,.85),rs.uniform(.15,.75);e=d(x,y);put(e<.10,mk);put(e<.05,li);G|=e<.05
    return C.astype(np.uint8),G&A,A
def face(w,h,b,side,rs):
    if 'N' in b:import neoskin;return neoskin.neo(w,h,b,side,rs)
    if 'NX' in b: # old drawing, new surface: the marks stay where they were, everything between them is made anew
        import neoskin
        if 'fly' in b.get('x',''):return face_(w,h,b,side,rs)[:3]
        K_=b.get('k',1);w=max(1,int(w));h=max(1,int(h));c,g,a,m,d=face_(-(-w//K_),-(-h//K_),b,side,rs);up=lambda q:np.repeat(np.repeat(q,K_,0),K_,1)[:h,:w]
        c,g,a,m,d=map(up,(c,g,a,m,d));q=dict(b,N=b['NX'],add=d);q.pop('k',0);C,G,A=neoskin.neo(w,h,q,side,rs);sh=np.ones((h,w))
        C=np.where(m[...,None],(c*np.where(g,1,sh)[...,None]).clip(0,255),C).astype(np.uint8);return C,(G&~m)|g,A&a
    return face_(w,h,b,side,rs)[:3]
def face_(w,h,b,side,rs):
    w=max(1,int(np.ceil(w)));h=max(1,int(np.ceil(h)));n,c=PAT[b['p']];q=patch(n);q=np.rot90(q) if b.get('rot') else q;ox,oy=rs.integers(16,size=2);yy,xx=np.mgrid[0:h,0:w];v=q[(yy+oy)%16,(xx+ox)%16]*c;base=b['t']+dict(top=.8,down=-1.3,front=.1,back=-.2,side=0)[side];f=base+v;A=np.ones((h,w),bool);G=np.zeros((h,w),bool);al={}
    if side not in('top','down') and h>3:f+=np.linspace(.55,-.75,h)[:,None];f[0]+=.5;f[-1]-=.7
    if w>4 and side!='down':f[:,0]-=.55;f[:,-1]-=.55
    p=b.get('x','')
    if b['p'] in('plush','coat'): # soft short coat: hardly any noise, no dark borders, so rounded shapes read as one
        f=b['t']+dict(top=.45,down=-.9,front=.15,back=-.1,side=0.)[side]+v+(np.linspace(.2,-.3,h)[:,None] if side not in('top','down') and h>3 and b['p']!='coat' else np.linspace(-.25,.85,h)[:,None] if side not in('top','down') and h>3 else 0)
    if 'K3' in b: # markings that follow the body and not the box
        X0,Y0,Z0,bw,bh,bd=b['b'];kind,k,sd=b['K3'][0],b['K3'][1],b['K3'][2];zz=Z0+(h-1-yy if side in('top',) else yy if side=='down' else xx if side=='side' else 0 if side=='front' else bd);zz=np.round(zz+0.*xx).astype(int);yv=np.round((Y0+bh-yy) if side not in('top','down') else (Y0+bh if side=='top' else Y0)+0.*yy).astype(int);xv=np.round((X0+bw-1-xx) if side=='front' else X0+xx if side!='side' else (X0+bw)+0.*xx).astype(int);yv=yv+0*xx;xv=xv+0*yy;g_=b.get('gap',4);Yc=b.get('yc',0)
        if kind=='mack':
            m=(zz%g_==0)&((side=='top')|(side in('side','front','back'))&(yv>Yc+((zz//g_)%2)*1.6)) if side not in('front','back') else (np.abs(xv+.5)%g_<1)&(yv>Yc+3);m|=(side=='top')&(np.abs(xv+.5)<1.1)
            if side=='down':m=np.zeros((h,w),bool)
            al[k[0]]=m
        if kind=='patch':
            for j,c_ in enumerate(k):q3=np.sin(xv*.42*b.get('kf',1)+sd+j*2.1)+np.sin(yv*.36*b.get('kf',1)+sd*1.7+j*4.)+np.sin(zz*.40*b.get('kf',1)**.6+sd*2.3+j*3.3);al[c_]=q3>(.75 if j==0 else 1.05)
        if kind in('spot','ros') and side!='down':
            u3=zz;v3=xv if side in('top','front','back') else yv;u3=u3 if side not in('front','back') else yv;cu,cv=u3//g_,v3//g_;hsh=(cu*7+cv*13+sd*5)%6;du,dv=u3%g_-hsh%2,v3%g_-(hsh//2)%2
            m=(du>=0)&(du<2)&(dv>=0)&(dv<2)&(hsh!=5);al[k[0]]=m&((du+dv+hsh)%4!=0) if kind=='ros' else m&((du+dv)<2)
        if b.get('noface') and side=='front':
            for c_ in k:al[c_]=al[c_]&(yy<h*.30)
    f0=f+0.
    if 'rings' in p:f-=1.5*((xx if side in('side',) else yy)%4==3)
    if 'bands' in p:f-=1.3*(yy%4==3);f+=.7*(yy%4==0)
    if 'ribs' in p and side!='top':f=np.where((yy%2==0),b['t']+1+(.0*v),0)
    if 'belly' in p and side in('front','side') :f[h*2//3:]+=1.2
    if 'hoof' in p and h>5 and side not in('top',):f[-2:]=.6
    if 'claw' in p and side=='front':al[('bone',6)]=(yy==h-1)&(xx%2==0)
    if 'teeth' in p and side in('front','side'):al[('bone',7)]=(yy==(0 if 'up' in p else h-1))&(xx%2==0);al[('bone',5)]=(yy==(1 if 'up' in p else h-2))&(xx%4==0)
    if 'maw' in p and side==('top' if 'jaw' in p else 'down'):f=np.where((xx>0)&(xx<w-1)&(yy>0),1.6+.5*v,f);al[('gore',3)]=(xx>w*.3)&(xx<w*.7)&(yy<h*.8)
    if 'spots' in p:
        for _ in range(w*h//34+1):x,y=rs.integers(w),rs.integers(h);al.setdefault(b.get('sp',('bone',6)),np.zeros((h,w),bool))[y:y+1+rs.integers(2),x:x+1+rs.integers(2)]=True
    if 'gspots' in p:
        k=b.get('sp',('ghost',6))
        for _ in range(w*h//30+1):x,y=rs.integers(w),rs.integers(h);al.setdefault(k,np.zeros((h,w),bool))[y,x]=True;G[y,x]=True
    if 'cracks' in p:
        m=q[(yy+oy+5)%16,(xx+ox+3)%16]<-.95;k=b.get('sp',('fire',4));al[k]=m;G|=m;m2=q[(yy+oy+5)%16,(xx+ox+3)%16]<-1.6;al[(k[0],min(7,k[1]+2))]=m2
    if 'tabby' in p and side!='down': # ragged stripes across the body, rings round a leg
        q2=(yy if h>w*1.6 and side!='top' else xx if side in('side',) else yy) if side!='front' else xx;m=((q2*1.+np.round(.9*np.sin((yy if q2 is xx else xx)*.8+ox)))%b.get('gap',4)==0)&(rs.random((h,w))>.10);al[b.get('sp',('black',3))]=m
    if 'patch' in p: # big blots of other colours
        for r2 in b['sps']:
            for _ in range(max(1,round(w*h/55))):
                px_,py_,rr=rs.uniform(0,w),rs.uniform(0,h),rs.uniform(1.6,3.2);al[r2]=al.get(r2,np.zeros((h,w),bool))|(np.hypot(xx-px_,(yy-py_)*1.15)<rr)
    if 'rosette' in p and side not in('down',):
        m=np.zeros((h,w),bool)
        for gx_ in range(-1,w//4+1):
            for gy_ in range(-1,h//4+1):
                cx_,cy_=gx_*4+1+2*(gy_%2)+rs.integers(2),gy_*4+1+rs.integers(2)
                for dx_,dy_ in((0,0),(1,0),(0,1),(2,1)):
                    if rs.random()<.82 and 0<=cx_+dx_<w and 0<=cy_+dy_<h:m[cy_+dy_,cx_+dx_]=True
        al[b.get('sp',('black',2))]=m
    if 'net' in p: # brown fields, pale lines between them
        sx_,sy_=[rs.uniform(-1,w+1,max(4,w*h//13)),rs.uniform(-1,h+1,max(4,w*h//13))];D2=np.sort(np.hypot(xx[...,None]-sx_,yy[...,None]-sy_),-1);al[b.get('sp',('cream',5))]=(D2[...,1]-D2[...,0]<.85)
    if 'diamond' in p and side in('top','side','front'): # the back of a great snake
        u_=xx if side!='side' else yy;v_=yy if side!='side' else xx;W2=w if side!='side' else h;k_=np.abs((v_+ox)%10-5)/5.;c_=np.abs(u_-(W2-1)/2)/max(1,(W2-1)/2) if side!='side' else np.where(u_<W2*.5,1-u_/max(1,W2*.5),2)
        al[('boa',1)]=np.abs(c_-(1-k_))<.22;al[('boay',5)]=(c_<(1-k_)-.22)
        if side=='side':al[('boay',6)]=(yy>=h-2)
    if 'glow' in p:G[:]=True;f=f*.4+3.4
    if 'fringe' in p and side not in('top','down'):A&=~((yy==h-1)&((xx*5+ox)%3!=0)|(yy==h-2)&((xx*5+ox)%5==0))
    if 'mem' in p: # membrane with fingers and a scalloped rim; flat boxes only
        u=(xx if not 0 else xx)/max(1,w-1);t=yy/max(1,h-1);fin=np.zeros((h,w),bool)
        for a_ in b.get('fingers',(0.,.33,.66,1.)):fin|=np.abs(u-a_*(.35+.65*t))<.55/w*1.0
        f=np.where(fin,b['t']+1.6,b['t']-.5+.6*v);A&=t<1-.20*np.abs(np.sin(u*np.pi*b.get('sc',3)))*(1)-.02;f=np.where(yy==0,b['t']+2,f)
    if 'moth' in p: # soft wing with an eye spot
        u=(xx+.5)/w;t=(yy+.5)/h;A&=((u-.42)/.60)**2+((t-.48)/.54)**2<1;d=np.hypot((u-.62)*w,(t-.42)*h);f=b['t']+v+1.4*(u<.25)-1.1*(np.sin((u*1.2+t*.4)*18)>.75);al[('gore',4)]=(d<3.4)&(d>=2.4);al[('gold',6)]=(d<2.4)&(d>=1.3);al[('void',1)]=d<1.3
    if 'fly' in p:return (*flywing(w,h,b,side,v,rs),None,None)
    if 'feather' in p:u=np.abs(xx-(w-1)/2);A&=(u<.6)|(((yy+u.astype(int))%2==0)&(u<w/2*(1-abs(yy/h-.45))));f=np.where(u<.6,b['t']+1.6,b['t'])
    if 'web' in p:A&=((xx%4==0)|(yy%4==0)|((xx+yy)%7==0));f=b['t']+v
    if 'crater' in p and side=='top':d=np.maximum(np.abs(xx-(w-1)/2)/w,np.abs(yy-(h-1)/2)/h);m=d<.34;al[('fire',4)]=m;al[('fire',6)]=(d<.2);G|=m
    if 'rim' in p and side not in('top','down'):f[-1]=1;f[0]+=1
    c=RP[b['r']][np.clip(np.round(f),0,7).astype(int)];mk_=np.zeros((h,w),bool);d_=np.zeros((h,w))+(f-f0)
    for (r_,i),m in al.items():c=np.where(m[...,None],RP[r_][i],c);mk_=mk_|m
    if b.get('mx') and side in('top','down','front','back'):c,G,A,mk_,d_=c[:,::-1],G[:,::-1],A[:,::-1],mk_[:,::-1],d_[:,::-1]
    mk_=mk_.copy();c=c.copy();G=G.copy();A=A.copy()
    for x,y,(r_,i) in b.get(side,[]):
        i=5 if r_=='gore' and i>5 else i
        if 0<=y<h and 0<=x<w:c[y,x]=RP[r_][i];mk_[y,x]=True;A[y,x]=True;G[y,x]=i>=5 and r_ in('gore','fire','venom','vio','ghost','gold')
    return c.astype(np.uint8),G,A,mk_,d_
def build(n):
    m=MOB[n];rs=np.random.default_rng(sum(map(ord,n)));TW=m['tw'];x=y=rowh=0;al=[b for p in m['parts'] for b in p[4]]
    for b in sorted(al,key=lambda b:-(b['b'][4]+b['b'][5])):
        q=b.get('k',1);w,h,d=[int(np.ceil(v-1e-6))*q for v in b['b'][3:]];W_,H_=2*(w+d),h+d;x=-(-x//q)*q
        if x+W_>TW:x=0;y+=rowh;rowh=0
        if y%q:y=-(-(y+rowh)//q)*q;x=rowh=0
        assert W_<=TW,(n,W_);b['uv']=(x,y);x+=W_;rowh=max(rowh,H_)
    TH=64
    while TH<y+rowh:TH*=2
    T=np.zeros((TH,TW,4),np.uint8);G=np.zeros((TH,TW,4),np.uint8)
    for b in al:
        w,h,d=[int(np.ceil(v-1e-6))*b.get('k',1) for v in b['b'][3:]];u,v=b['uv']
        for s_,X,Y,fw,fh in(('top',u+d,v,w,d),('down',u+d+w,v,w,d),('side',u,v+d,d,h),('front',u+d,v+d,w,h),('side',u+d+w,v+d,d,h),('back',u+2*d+w,v+d,w,h)):
            if not fw or not fh:continue
            if 'img' in b:
                if s_=='front':T[Y:Y+fh,X:X+fw]=b['img']
                continue
            c,g,a=face(fw,fh,b,s_,rs)
            if s_=='side' and X==u:c,g,a=c[:,::-1],g[:,::-1],a[:,::-1]
            T[Y:Y+fh,X:X+fw,:3]=c;T[Y:Y+fh,X:X+fw,3]=a*255;G[Y:Y+fh,X:X+fw,:3]=c;G[Y:Y+fh,X:X+fw,3]=(g&a)*255
    G[G[...,3]==0]=0;os.makedirs(A_+'textures/entity/fauna',exist_ok=True);os.makedirs(A_+'fauna',exist_ok=True);Image.fromarray(T).save(A_+f'textures/entity/fauna/{n}.png');Image.fromarray(G).save(A_+f'textures/entity/fauna/{n}_glow.png');P=[]
    for nm,par,pv,rot,bx in m['parts']:P.append(dict(name=nm,parent=par or '',pivot=[pv[0],(24-pv[1]) if par is None else -pv[1],pv[2]],rot=[float(np.radians(r)) for r in rot],boxes=[dict(uv=list(b['uv']),box=[b['b'][0],-(b['b'][1]+b['b'][4]),b['b'][2]]+list(b['b'][3:]),**({'k':b['k']} if 'k' in b else {})) for b in bx]))
    json.dump(dict(tw=TW,th=TH,parts=P,idle=m['idle'],walk=m['walk'],clips=m['clips']),open(A_+f'fauna/{n}.json','w'));return P,T
rx=lambda a:np.array([[1,0,0],[0,np.cos(a),-np.sin(a)],[0,np.sin(a),np.cos(a)]]);ry=lambda a:np.array([[np.cos(a),0,np.sin(a)],[0,1,0],[-np.sin(a),0,np.cos(a)]]);rz=lambda a:np.array([[np.cos(a),-np.sin(a),0],[np.sin(a),np.cos(a),0],[0,0,1]])
def preview(n,S=420,yaw=-38,clip=None,at=0,ground=True,k=None,cen0=None):
    P,T=build(n);m=MOB[n];tf={};F=[];V=rx(np.radians(20))@ry(np.radians(yaw));cl=m['clips'].get(clip,{}) if clip else {}
    for p in P:
        R0,t0=tf.get(p['parent'],(np.eye(3),np.zeros(3)));r=np.array(p['rot']);mv=np.zeros(3);sz=1.
        if p['name'] in cl:
            K=np.array(cl[p['name']],float);r=r+np.radians([np.interp(at,K[:,0],K[:,i]) for i in(1,2,3)]);mv=np.array([np.interp(at,K[:,0],K[:,i]) for i in(4,5,6)]) if K.shape[1]>4 else mv;sz=np.interp(at,K[:,0],K[:,7]) if K.shape[1]>7 else 1.
        Rm=R0@rz(r[2])@ry(r[1])@rx(r[0])@np.diag([sz,sz,sz] if clip=='end' else [1,1,sz]);t=t0+R0@(np.array(p['pivot'],float)+mv);tf[p['name']]=(Rm,t)
        for b in p['boxes']:
            x,y,z,w,h,d=b['box'];iw,ih,id_=[int(np.ceil(q-1e-6))*b.get('k',1) for q in(w,h,d)];u,v=b['uv'];c=lambda i,j,k_:t+Rm@np.array([x+w*i,y+h*j,z+d*k_])
            for (X,Y,fw,fh),o,ex,ey,sh in(((u+id_,v,iw,id_),c(0,0,1),c(1,0,1),c(0,0,0),1.),((u+id_+iw,v,iw,id_),c(0,1,0),c(1,1,0),c(0,1,1),.5),((u,v+id_,id_,ih),c(1,0,1),c(1,0,0),c(1,1,1),.68),((u+id_,v+id_,iw,ih),c(1,0,0),c(0,0,0),c(1,1,0),.84),((u+id_+iw,v+id_,id_,ih),c(0,0,0),c(0,0,1),c(0,1,0),.68),((u+2*id_+iw,v+id_,iw,ih),c(0,0,1),c(1,0,1),c(0,1,1),.84)):
                if fw and fh:F.append((o,ex-o,ey-o,(X,Y,fw,fh),sh))
    A=[];Pt=np.array([V@q for o,e1,e2,_,_ in F for q in(o,o+e1,o+e2,o+e1+e2)]);lo,hi=Pt.min(0),Pt.max(0);k=k or (S-24)/max(hi[0]-lo[0],hi[1]-lo[1]);globals().__setitem__('LASTK',k);cen=(lo+hi)/2 if cen0 is None else V@np.array(cen0,float);Z=np.full((S,S),-1e9);I=np.zeros((S,S,4),np.uint8)
    yy,xx=np.mgrid[0:S,0:S]
    for o,e1,e2,(X,Y,fw,fh),sh in F:
        o2,a,b=V@o,V@e1,V@e2;ox,oy=(o2[0]-cen[0])*k+S/2,(o2[1]-cen[1])*k+S/2;ax,ay,bx,by=a[0]*k,a[1]*k,b[0]*k,b[1]*k;det=ax*by-ay*bx
        if abs(det)<1e-6:continue
        px=np.array([ox,ox+ax,ox+bx,ox+ax+bx]);py=np.array([oy,oy+ay,oy+by,oy+ay+by]);x0,x1,y0,y1=max(0,int(px.min())),min(S,int(px.max())+2),max(0,int(py.min())),min(S,int(py.max())+2);X_,Y_=xx[y0:y1,x0:x1]+.5-ox,yy[y0:y1,x0:x1]+.5-oy;s=(X_*by-Y_*bx)/det;t=(ax*Y_-ay*X_)/det;ok=(s>=0)&(s<1)&(t>=0)&(t<1);z=-(o2[2]+a[2]*s+b[2]*t);c=T[Y+np.clip((t*fh).astype(int),0,fh-1),X+np.clip((s*fw).astype(int),0,fw-1)];ok&=(c[...,3]>0)&(z>Z[y0:y1,x0:x1]);Z[y0:y1,x0:x1][ok]=z[ok];q=c.copy();q[...,:3]=(c[...,:3]*sh).astype(np.uint8);I[y0:y1,x0:x1][ok]=q[ok]
    return Image.fromarray(I)
