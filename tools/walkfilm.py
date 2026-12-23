"""Film of what Gait really outputs at 60 fps: python3 walkfilm.py out.mp4 [first last] kinds…  (reads /tmp/walk_<kind>.bin)"""
import sys,struct,subprocess,numpy as np,multiprocessing as mp
from lib import *
R='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/'
def amsh(n,lod=0):
    f=open(R+f'mesh/{n}.amsh','rb');i=lambda:struct.unpack('>i',f.read(4))[0];v=lambda k:np.array(struct.unpack('>%df'%k,f.read(4*k)))
    i();h=v(4);L=[]
    for _ in range(i()):v(3),v(3),v(2),i()
    v(6);out=[]
    for l in range(i()):
        ps=[]
        for _ in range(i()):
            nm=f.read(i()).decode();pv=v(3)
            if i():v(9)
            v(3);op,gl=v(2);k=i();V=np.frombuffer(f.read(k*12),'>f4').reshape(-1,3).astype(float);N=np.frombuffer(f.read(k*3),np.int8).reshape(-1,3)/127.;U=np.frombuffer(f.read(k*8),'>f4').reshape(-1,2).astype(float);C=np.frombuffer(f.read(k),np.uint8)/255.;Q=np.frombuffer(f.read(i()*16),'>i4').reshape(-1,4).astype(np.int32);ps.append((nm,V,N,U,C,Q,gl))
        out.append(ps)
    return out[lod]
def bones(n):
    f=open(f'/tmp/walk_{n}.bin','rb').read();p=0;F=[]
    while p<len(f):
        k,=struct.unpack_from('>i',f,p);pos=np.array(struct.unpack_from('>3f',f,p+4));p+=16;B=[]
        for _ in range(k):pt,=struct.unpack_from('>i',f,p);m=np.array(struct.unpack_from('>13f',f,p+4));p+=56;B.append((pt,m[:9].reshape(3,3),m[9:12],m[12]))
        F.append((pos,B))
    return F
def hgt(x,z):
    if z<3:return 0
    if z<7:return z-2
    if z<11:return 5
    if z<14:return 3
    if z<26:s=(x*73856093)^(z*19349663);return 3+(((s>>3)*31+z*7+x*13)%2)+(1 if (x*5+z*3)%11==0 else 0)
    return 3 if z<30 else 9
W,H=960,540
import os;SIDE=os.environ.get('SIDE')
def init(n):
    global P,BB,TX,ID_;P=amsh(n);BB=bones(n);t=np.array(Image.open(R+f'textures/entity/{n}.png').convert('RGBA'));TX=(np.ascontiguousarray(t),None);ID_=n
def frame(f):
    pos,B=BB[f];a=[BB[j][0] for j in range(max(0,f-40),min(len(BB),f+41))];c=np.mean(a,0)
    ext=max(1.2,max(np.linalg.norm(b[2]) for b in B));eye=c+(np.array([ext*3.+1.6,ext*.35+.3,0]) if SIDE else np.array([ext*2.2+1.2,ext*.75+.9,ext*.9]));v=Sc(W,H,eye,c+np.array([0,.25,0. if SIDE else .3]),42,1.5);d={}
    x0,z0=int(np.floor(c[0])),int(np.floor(c[2]));rr=int(ext*2.4)+4
    for x in range(x0-rr,x0+(2 if SIDE else 3)+int(ext*(.6 if SIDE else 1))):
        for z in range(z0-rr,z0+rr+1):
            y=hgt(x,z);lo=min(hgt(x,z-1),hgt(x,z+1),hgt(x+1,z),hgt(x-1,z),y-1)
            for q in range(lo,y):d[(x+.5,q+.5,z+.5)]='soilw' if (x*7+z*3+q)%5<2 else 'soil'
    v.blocks(d)
    for pt,r,t,k in B:
        nm,V,N,U,C,Q,gl=P[pt];v.raw((V@r.T)*k+t+pos,N@r.T,U,C,Q,TX[0],None,.8,.5 if nm.startswith('eyes') else gl*.8,0,1.)
    s=ext;return np.asarray(v.render([dict(pos=(c[0]+3.5*s,c[1]+5*s,c[2]+3*s),at=tuple(c),col=(1,.93,.82),pow=8,rad=3.4*s,sfov=70),dict(type='dir',pos=(-.5,.7,-.6),at=tuple(c),span=10,col=(.5,.65,1),pow=1.6,sh=False)],amb=(.30,.32,.38),fogc=(.05,.06,.08),fog=.02,expo=1.2,steps=0,aor=.2,vig=.3,grain=0,smap=1024,bloom=.2))
if __name__=='__main__':
    out,a,b=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]);ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r','60','-i','-','-c:v','libx264','-crf','20','-preset','fast','-pix_fmt','yuv420p',out],stdin=subprocess.PIPE)
    for n in sys.argv[4:]:
        with mp.Pool(2,init,(n,)) as p:
            init(n);[ff.stdin.write(x.tobytes()) for x in p.imap(frame,range(a,min(b,len(BB))),8)]
    ff.stdin.close();ff.wait()
