"""2.3.0: trophies. A shield of dark oak with a metal rim, the head in front of it; the same seen from the side as the icon."""
import json,numpy as np,os
from PIL import Image
W=os.path.dirname(os.path.abspath(__file__));A='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/';M='arachnophobia_nightmare'
GREAT='colossus reaper thousand hive skullback broodmother twin abyss boneking leviathan sleeper voidmother emperor antqueen mantisdragon scolomother serpentmother'.split()
c_,s_=np.cos,np.sin
rx=lambda a:np.array([[1,0,0],[0,c_(a),-s_(a)],[0,s_(a),c_(a)]]);ry=lambda a:np.array([[c_(a),0,s_(a)],[0,1,0],[-s_(a),0,c_(a)]]);rz=lambda a:np.array([[c_(a),-s_(a),0],[s_(a),c_(a),0],[0,0,1]])
def head(n,S,yaw,pitch):
    """The head alone, S pixels at most either way, as an RGBA picture."""
    o=json.load(open(A+f'fauna/{n}.json'));T=np.asarray(Image.open(A+f'textures/entity/fauna/{n}.png').convert('RGBA'));f=T.shape[1]/o['tw'];by={p['name']:p for p in o['parts']};top='body' if n in('rottree','wreckback') else next(x for x in('head','mantle','body') if x in by);V=rx(np.radians(pitch))@ry(np.radians(yaw));tf={};F=[]
    for p in o['parts']:
        if p['name']==top:R=np.eye(3);t=np.zeros(3)
        elif p['parent'] in tf:R0,t0=tf[p['parent']];r=p['rot'];R=R0@rz(r[2])@ry(r[1])@rx(r[0]);t=t0+R0@np.array(p['pivot'],float)
        else:continue
        tf[p['name']]=(R,t)
        for b in p['boxes']:
            x,y,z,w,h,d=b['box'];iw,ih,id_=[int(np.ceil(q-1e-6))*b.get('k',1) for q in(w,h,d)];u,v=b['uv'];c=lambda i,j,k:t+R@np.array([x+w*i,y+h*j,z+d*k])
            for (X,Y,fw,fh),q,ex,ey,sh in(((u+id_,v,iw,id_),c(0,0,1),c(1,0,1),c(0,0,0),1.12),((u+id_+iw,v,iw,id_),c(0,1,0),c(1,1,0),c(0,1,1),.5),((u,v+id_,id_,ih),c(1,0,1),c(1,0,0),c(1,1,1),.66),((u+id_,v+id_,iw,ih),c(1,0,0),c(0,0,0),c(1,1,0),.95),((u+id_+iw,v+id_,id_,ih),c(0,0,0),c(0,0,1),c(0,1,0),.78),((u+2*id_+iw,v+id_,iw,ih),c(0,0,1),c(1,0,1),c(0,1,1),.6)):
                if fw and fh:F.append((q,ex-q,ey-q,(X,Y,fw,fh),sh))
    Q=4;N=S*Q;P=np.array([V@q for a,e1,e2,_,_ in F for q in(a,a+e1,a+e2,a+e1+e2)]);lo,hi=P.min(0),P.max(0);k=(N-Q*2)/max(hi[0]-lo[0],hi[1]-lo[1]);cen=(lo+hi)/2;Z=np.full((N,N),-1e9);I=np.zeros((N,N,4));yy,xx=np.mgrid[0:N,0:N]
    for o_,e1,e2,(X,Y,fw,fh),sh in F:
        a0,a,b=V@o_,V@e1,V@e2;ox,oy=(a0[0]-cen[0])*k+N/2,(a0[1]-cen[1])*k+N/2;ax,ay,bx,by_=a[0]*k,a[1]*k,b[0]*k,b[1]*k;det=ax*by_-ay*bx
        if abs(det)<1e-6:continue
        px=[ox,ox+ax,ox+bx,ox+ax+bx];py=[oy,oy+ay,oy+by_,oy+ay+by_];x0,x1,y0,y1=max(0,int(min(px))),min(N,int(max(px))+2),max(0,int(min(py))),min(N,int(max(py))+2);X_,Y_=xx[y0:y1,x0:x1]+.5-ox,yy[y0:y1,x0:x1]+.5-oy;s=(X_*by_-Y_*bx)/det;t=(ax*Y_-ay*X_)/det;ok=(s>=0)&(s<1)&(t>=0)&(t<1);z=-(a0[2]+a[2]*s+b[2]*t)
        c=T[np.clip(((Y+t*fh)*f).astype(int),0,T.shape[0]-1),np.clip(((X+s*fw)*f).astype(int),0,T.shape[1]-1)];ok&=(c[...,3]>60)&(z>Z[y0:y1,x0:x1]);Z[y0:y1,x0:x1][ok]=z[ok];q=c.astype(float);q[...,:3]=np.clip(q[...,:3]*sh,0,255);q[...,3]=255;I[y0:y1,x0:x1][ok]=q[ok]
    a=I[...,3:]/255;small=(I[...,:3]*a).reshape(S,Q,S,Q,3).sum((1,3));n_=a.reshape(S,Q,S,Q,1).sum((1,3));return np.dstack([small/np.maximum(n_,1),np.where(n_>=Q*Q*.45,255,0)])
def shield(S,great):
    """A heater shield; the rim is gold for the great lords, iron for the lesser."""
    yy,xx=np.mgrid[0:S,0:S]+.5;u=np.abs(xx-S/2)/S;v=yy/S;w=np.where(v<.52,.40,.40*np.sqrt(np.clip(1-((v-.52)/.45)**2,0,1)));top=.05+.035*np.cos(u*2*np.pi/.8*1.0);inn=(u<w)&(v>top)
    def shrink(m,n):
        for _ in range(n):m=m&np.roll(m,1,0)&np.roll(m,-1,0)&np.roll(m,1,1)&np.roll(m,-1,1)
        return m
    a=shrink(inn,1);b=shrink(inn,4);r=np.random.default_rng(3);wood=np.array([74,48,30.])+(r.random((S,S,1))-.5)*9;wood=wood*(1-.28*((xx%9)<1))[...,None]*(1.12-.45*v)[...,None];rim=np.array([232,176,70.] if great else [150,158,172.]);lit=(1.18-.55*v-.22*((xx-S/2)/S))[...,None];C=np.zeros((S,S,4));C[inn]=[24,15,16,255];C[a]=np.dstack([rim*lit,np.full((S,S),255.)])[a];C[shrink(inn,3)&~b]=[46,28,22,255];C[b]=np.dstack([wood,np.full((S,S),255.)])[b];return np.clip(C,0,255)
def icon(n,S=64):
    C=shield(S,n in GREAT);h=head(n,50,-28,14);H,_=h.shape[:2];o=h[...,3]>0;y0,x0=(S-H)//2-2,(S-H)//2;E=np.pad(o,1);e=E[1:-1,1:-1];out=(E[:-2,1:-1]|E[2:,1:-1]|E[1:-1,:-2]|E[1:-1,2:])&~e
    sh=np.zeros((S,S),bool);sh[y0+3:y0+3+H,x0+3:x0+3+H]=o;C[sh&(C[...,3]>0)]*=[.55,.55,.55,1];V=C[y0:y0+H,x0:x0+H];V[out]=[18,12,16,255];V[o]=h[o];return Image.fromarray(C.astype(np.uint8))
def board():
    L='minecraft:block/';f=('north','south','east','west','up','down');E=[]
    def box(a,b,t):E.append({'from':a,'to':b,'faces':{k:{'texture':t} for k in f}})
    rows=[(-2,1,3.2),(1,3,5.2),(3,6,7),(6,17,8.6)] # from the point up, half widths
    for y0,y1,w in rows:box([8-w,y0,14.6],[8+w,y1,16],'#g');box([8-w+.9,y0+(.9 if y0==-2 else 0),14.1],[8+w-.9,y1 if y1<17 else 16.1,14.7],'#w')
    box([3.4,17,14.6],[12.6,18,16],'#g');box([4.3,16,14.1],[11.7,17.1,14.7],'#w');box([5.2,-.6,13.6],[10.8,1.4,14.3],'#g')
    for x in(.2,14.6):box([x,14.6,13.7],[x+1.2,15.8,14.3],'#g')
    d={'parent':'minecraft:block/block','textures':{'w':L+'dark_oak_planks','g':L+'gold_block','particle':L+'dark_oak_planks'},'elements':E,'display':{'gui':{'rotation':[0,0,0],'translation':[0,0,0],'scale':[.8]*3}}};json.dump(d,open(A+'models/block/boss_trophy.json','w'),separators=(',',':'))
if __name__=='__main__':
    board();N=[c['when'] for c in json.load(open(A+'items/boss_trophy.json'))['model']['cases']];z=0;S=Image.new('RGB',(12*132,5*132),(139,139,139))
    for i,n in enumerate(N):
        g=icon(n);g.save(A+f'textures/item/trophy_{n}.png');S.paste(g.resize((128,128),0),(i%12*132,i//12*132),g.resize((128,128),0))
        J=dict(parent='minecraft:item/generated',textures=dict(layer0=f'{M}:item/trophy_{n}'),display=dict(gui=dict(scale=[1.12]*3)));json.dump(J,open(A+f'models/item/trophy_{n}.json','w'),separators=(',',':'))
    S.save('/tmp/m.jpg',quality=90);print('trophies',len(N))
