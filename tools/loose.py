"""Which boxes of a model hang in the air: groups of boxes that touch nothing of the rest."""
import json,glob,os,sys,math,multiprocessing as mp
import numpy as np
F='/home/claude/work/mod/src/main/resources/assets/arachnophobia_nightmare/fauna/'
def R(r):
    a,b,c=r;ca,sa,cb,sb,cc,sc=math.cos(a),math.sin(a),math.cos(b),math.sin(b),math.cos(c),math.sin(c)
    X=np.array([[1,0,0],[0,ca,-sa],[0,sa,ca]]);Y=np.array([[cb,0,sb],[0,1,0],[-sb,0,cb]]);Z=np.array([[cc,-sc,0],[sc,cc,0],[0,0,1]]);return Z@Y@X
def load(n):
    d=json.load(open(F+n+'.json'));W={};B=[]
    for p in d['parts']:
        o,M=W.get(p.get('parent') or '',(np.zeros(3),np.eye(3)));q=o+M@np.array(p['pivot'],float);r=p.get('rot',[0,0,0]);N=M@R(r);W[p['name']]=(q,N)
        for b in p['boxes']:
            x,y,z,w,h,l=b['box'];c=q+N@np.array([x+w/2,y+h/2,z+l/2]);B.append((p['name'],c,N,np.array([w,h,l])/2))
    return B
def sat(a,b,g):
    _,ca,Ma,ha=a;_,cb,Mb,hb=b;ha=ha+g/2;hb=hb+g/2;t=Ma.T@(cb-ca);C=Ma.T@Mb;A=np.abs(C)+1e-6
    if np.any(np.abs(t)>ha+A@hb):return False
    u=C.T@t
    if np.any(np.abs(u)>hb+A.T@ha):return False
    for i in range(3):
        for j in range(3):
            i1,i2,j1,j2=(i+1)%3,(i+2)%3,(j+1)%3,(j+2)%3
            if abs(t[i2]*C[i1,j]-t[i1]*C[i2,j])>ha[i1]*A[i2,j]+ha[i2]*A[i1,j]+hb[j1]*A[i,j2]+hb[j2]*A[i,j1]:return False
    return True
def one(n):
    try:B=load(n)
    except Exception as e:return n,str(e)[:60],0,0
    k=len(B)
    if k<2:return n,[],k,0
    C=np.array([b[1] for b in B]);H=np.array([np.linalg.norm(b[3]) for b in B]);big=max(H.max(),1);span=float((C.max(0)-C.min(0)).max());g=max(.35,span*.006);P=list(range(k))
    def f(i):
        while P[i]!=i:P[i]=P[P[i]];i=P[i]
        return i
    for i in range(k):
        D=np.linalg.norm(C[i+1:]-C[i],axis=1)
        for j in np.nonzero(D<=H[i]+H[i+1:]+g)[0]+i+1:
            if f(i)!=f(j) and sat(B[i],B[j],g):P[f(i)]=f(j)
    G={}
    for i in range(k):G.setdefault(f(i),[]).append(i)
    L=sorted(G.values(),key=lambda q:-sum(float(np.prod(B[i][3])) for i in q));o=[]
    for q in L[1:]:
        v=sum(float(np.prod(B[i][3]))*8 for i in q);o.append((sorted({B[i][0] for i in q})[:3],len(q),round(v,1)))
    return n,o,k,round(span,1)
if __name__=='__main__':
    N=sys.argv[1:] or sorted(f[:-5] for f in os.listdir(F))
    with mp.Pool() as p:
        r=p.map(one,N,chunksize=4)
    r=[q for q in r if q[1]];r.sort(key=lambda q:-len(q[1]))
    for n,o,k,s in r:print(n,k,s,len(o),str(o)[:150])
    print(len(r),'of',len(N))
